#!/usr/bin/env python3
"""Create a real Minecraft 26.4.1 Fabric save, not a loose datapack ZIP."""

import gzip
import json
import os
import shutil
import socket
import struct
import subprocess
import sys
import time
import urllib.request
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BUILD = ROOT / "build"
DIST = BUILD / "distributions"
SERVER_DIR = BUILD / "world-server"
WORLD_NAME = "ZERO_HOUR_Ashfall"
MC_VERSION = "26.4.1"
LOADER_VERSION = "0.20.1"
API_VERSION = "0.170.1+26.4.1"
RCON_PASSWORD = "zero-hour-world-builder-only"
RCON_PORT = 25575


def download(url: str, destination: Path) -> None:
    destination.parent.mkdir(parents=True, exist_ok=True)
    if destination.exists() and destination.stat().st_size > 0:
        return
    print(f"Downloading {url}", flush=True)
    request = urllib.request.Request(url, headers={"User-Agent": "ZERO-HOUR-WorldBuilder/1.0"})
    with urllib.request.urlopen(request, timeout=90) as response, destination.open("wb") as output:
        shutil.copyfileobj(response, output)


def fetch_json(url: str):
    request = urllib.request.Request(url, headers={"User-Agent": "ZERO-HOUR-WorldBuilder/1.0"})
    with urllib.request.urlopen(request, timeout=45) as response:
        return json.loads(response.read().decode("utf-8"))


def recv_exact(sock: socket.socket, length: int) -> bytes:
    chunks = []
    remaining = length
    while remaining:
        chunk = sock.recv(remaining)
        if not chunk:
            raise ConnectionError("RCON connection closed")
        chunks.append(chunk)
        remaining -= len(chunk)
    return b"".join(chunks)


def receive_packet(sock: socket.socket):
    size = struct.unpack("<i", recv_exact(sock, 4))[0]
    if size < 10 or size > 8 * 1024 * 1024:
        raise ValueError(f"Invalid RCON packet size: {size}")
    packet = recv_exact(sock, size)
    request_id, packet_type = struct.unpack("<ii", packet[:8])
    payload = packet[8:-2].decode("utf-8", errors="replace")
    return request_id, packet_type, payload


def send_packet(sock: socket.socket, request_id: int, packet_type: int, text: str = ""):
    body = struct.pack("<ii", request_id, packet_type) + text.encode("utf-8") + b"\x00\x00"
    sock.sendall(struct.pack("<i", len(body)) + body)


def rcon_connect():
    last_error = None
    for _ in range(60):
        try:
            sock = socket.create_connection(("127.0.0.1", RCON_PORT), timeout=5)
            sock.settimeout(1800)
            send_packet(sock, 71, 3, RCON_PASSWORD)
            response_id, _, message = receive_packet(sock)
            if response_id == -1:
                sock.close()
                raise PermissionError("RCON authentication failed: " + message)
            return sock
        except (OSError, ConnectionError) as exc:
            last_error = exc
            time.sleep(1)
    raise RuntimeError(f"RCON did not become available: {last_error}")


def rcon_command(sock: socket.socket, command: str, request_id: int) -> str:
    send_packet(sock, request_id, 2, command)
    response_id, _, response = receive_packet(sock)
    if response_id != request_id:
        raise RuntimeError(f"Unexpected RCON response for {command!r}: {response_id} {response}")
    print(f"RCON> {command}\n{response[:500]}", flush=True)
    return response



def run_server_batch(launch_jar: Path, batch_name: str, commands: list[tuple[str, str, int]]) -> None:
    """Run a small set of world edits, flush them, then restart to release chunk memory."""
    log_path = SERVER_DIR / f"world-build-{batch_name}.log"
    with log_path.open("w", encoding="utf-8") as log:
        process = subprocess.Popen(
            ["java", "-Xms1G", f"-Xmx{os.environ.get('ZERO_HOUR_SERVER_XMX', '6G')}", "-XX:+UseG1GC", "-XX:MaxGCPauseMillis=150",
             "-XX:+ParallelRefProcEnabled", "-jar", str(launch_jar), "nogui"],
            cwd=SERVER_DIR, stdout=log, stderr=subprocess.STDOUT
        )
        sock = None
        try:
            deadline = time.time() + 300
            while time.time() < deadline:
                if process.poll() is not None:
                    raise RuntimeError(f"Fabric server exited early in {batch_name} with code {process.returncode}")
                server_log = log_path.read_text(encoding="utf-8", errors="replace")
                if "Done (" in server_log and "For help, type" in server_log:
                    break
                time.sleep(2)
            else:
                raise TimeoutError(f"Fabric server did not start for batch {batch_name} in 300 seconds")

            sock = rcon_connect()
            for label, command, request_id in commands:
                result = rcon_command(sock, command, request_id)
                if any(marker in result for marker in (
                    "Unknown function", "Failed", "Unknown or incomplete command", "Incorrect argument"
                )):
                    raise RuntimeError(f"World generation failed ({batch_name}/{label}): {result}")
            rcon_command(sock, "save-all flush", 900)
            time.sleep(2)
            rcon_command(sock, "stop", 901)
            sock.close()
            sock = None
            process.wait(timeout=240)
            if process.returncode != 0:
                raise RuntimeError(f"Fabric server stopped with code {process.returncode} after {batch_name}")
        except Exception:
            if sock is not None:
                try:
                    sock.close()
                except OSError:
                    pass
            if process.poll() is None:
                process.terminate()
                try:
                    process.wait(timeout=20)
                except subprocess.TimeoutExpired:
                    process.kill()
                    process.wait(timeout=20)
            if log_path.exists():
                print(log_path.read_text(encoding="utf-8", errors="replace")[-16000:], file=sys.stderr)
            raise


def main() -> None:
    subprocess.run([sys.executable, str(ROOT / "tools" / "complete_world.py")], check=True)
    DIST.mkdir(parents=True, exist_ok=True)
    SERVER_DIR.mkdir(parents=True, exist_ok=True)

    manifest = fetch_json("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json")
    version_entry = next((entry for entry in manifest["versions"] if entry["id"] == MC_VERSION), None)
    if version_entry is None:
        raise RuntimeError(f"Minecraft server manifest does not list {MC_VERSION}")
    version_json = fetch_json(version_entry["url"])
    server_url = version_json["downloads"]["server"]["url"]
    server_jar = BUILD / "minecraft-server" / f"minecraft-{MC_VERSION}-server.jar"
    download(server_url, server_jar)

    installer_versions = fetch_json("https://meta.fabricmc.net/v2/versions/installer")
    installer_version = next((v["version"] for v in installer_versions if v.get("stable")), installer_versions[0]["version"])
    installer = BUILD / "fabric-installer" / f"fabric-installer-{installer_version}.jar"
    download(f"https://maven.fabricmc.net/net/fabricmc/fabric-installer/{installer_version}/fabric-installer-{installer_version}.jar", installer)

    api_jar = BUILD / "fabric-api" / f"fabric-api-{API_VERSION}.jar"
    download(f"https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/{API_VERSION}/fabric-api-{API_VERSION}.jar", api_jar)

    mod_candidates = sorted((BUILD / "libs").glob("zero-hour-*.jar"))
    mod_candidates = [p for p in mod_candidates if not p.name.endswith("-sources.jar")]
    if not mod_candidates:
        raise FileNotFoundError("Gradle did not produce a zero-hour-0.2.1.jar build")
    mod_jar = mod_candidates[0]

    eula = SERVER_DIR / "eula.txt"
    eula.write_text("eula=true\n", encoding="utf-8")
    subprocess.run(
        ["java", "-jar", str(installer), "server", "-mcversion", MC_VERSION,
         "-loader", LOADER_VERSION, "-downloadMinecraft"],
        cwd=SERVER_DIR, check=True, timeout=600
    )

    mods_dir = SERVER_DIR / "mods"
    mods_dir.mkdir(exist_ok=True)
    shutil.copy2(mod_jar, mods_dir / mod_jar.name)
    shutil.copy2(api_jar, mods_dir / api_jar.name)

    world_datapack = ROOT / "world-template" / "datapacks" / "zombie"
    # Never reuse a half-generated world from an earlier interrupted attempt.
    # A clean save prevents stale chunks or missing regions from surviving a retry.
    previous_world = SERVER_DIR / WORLD_NAME
    if previous_world.exists():
        shutil.rmtree(previous_world)
    datapack_target = previous_world / "datapacks" / "zombie"
    datapack_target.parent.mkdir(parents=True, exist_ok=True)
    if datapack_target.exists():
        shutil.rmtree(datapack_target)
    shutil.copytree(world_datapack, datapack_target)

    properties = {
        "server-ip": "127.0.0.1",
        "server-port": "25566",
        "enable-rcon": "true",
        "rcon.password": RCON_PASSWORD,
        "rcon.port": str(RCON_PORT),
        "online-mode": "false",
        "spawn-protection": "0",
        "level-name": WORLD_NAME,
        "level-seed": "2604262026",
        "difficulty": "normal",
        "gamemode": "survival",
        "view-distance": "4",
        "simulation-distance": "3",
        "pause-when-empty-seconds": "-1",
        "max-tick-time": "-1",
        "enable-command-block": "true",
        "motd": "ZERO HOUR • ASHFALL"
    }
    (SERVER_DIR / "server.properties").write_text(
        "\n".join(f"{key}={value}" for key, value in properties.items()) + "\n",
        encoding="utf-8"
    )

    launch_jar = SERVER_DIR / "fabric-server-launch.jar"
    if not launch_jar.exists():
        candidates = list(SERVER_DIR.glob("*fabric*server*.jar"))
        if not candidates:
            raise FileNotFoundError("Fabric installer did not create fabric-server-launch.jar")
        launch_jar = candidates[0]


    # Generate settlements in one pass. The previous failure occurred only after
    # the long road pass, so the roads are now divided into small batches with a
    # clean server restart after every batch to release cached chunks.
    city_names = [
        "start_haven", "maple_junction", "riverbend", "quarrytown", "pinecrest",
        "redfield", "lakeside", "dry_creek", "industrial_district", "port_garrison",
        "airport_metro", "west_borough", "central_metro", "west_metro", "east_metro",
    ]
    initial_commands = [("campaign setup", "function zombie:setup/start", 72)]
    initial_commands += [
        (f"city {name}", f"function zombie:world/city_{name}", 80 + index)
        for index, name in enumerate(city_names, start=1)
    ]
    run_server_batch(launch_jar, "settlements", initial_commands)

    road_batches = []
    for road_name, part_count in (("roads_01", 4), ("roads_02", 4), ("roads_03", 5), ("roads_04", 5)):
        for part in range(1, part_count + 1):
            road_batches.append(
                (f"{road_name}_{part:02d}", f"function zombie:world/{road_name}_{part:02d}", 100 + len(road_batches))
            )
    # Each road function adds and removes its own forceload area. Run three
    # adjacent segments per server session to cut cold-start overhead while still
    # flushing frequently enough to release cached chunks between groups.
    for batch_index in range(0, len(road_batches), 3):
        batch = road_batches[batch_index:batch_index + 3]
        commands = [
            (label, command, request_id)
            for label, command, request_id in batch
        ]
        run_server_batch(launch_jar, f"roads_{batch_index // 3 + 1:02d}", commands)

    final_functions = [
        ("terrain", "function zombie:world/terrain"),
        ("story facilities and extraction beacon", "function zombie:world/build_story"),
        ("regional landmarks and roadside points of interest", "function zombie:world/landmarks"),
        ("key interiors 1/3", "function zombie:world/interiors_01"),
        ("key interiors 2/3", "function zombie:world/interiors_02"),
        ("key interiors 3/3", "function zombie:world/interiors_03"),
    ]
    final_functions += [
        (f"building interiors {index:02d}/15", f"function zombie:world/buildings_{index:02d}")
        for index in range(1, 16)
    ]
    for batch_index in range(0, len(final_functions), 3):
        batch = final_functions[batch_index:batch_index + 3]
        commands = [
            (label, command, 300 + batch_index + offset)
            for offset, (label, command) in enumerate(batch)
        ]
        run_server_batch(launch_jar, f"final_{batch_index // 3 + 1:02d}", commands)

    run_server_batch(
        launch_jar, "complete",
        [("mark map complete", "scoreboard players set #mapbuilt zh_quest 1", 700)]
    )

    world_dir = SERVER_DIR / WORLD_NAME
    level_dat = world_dir / "level.dat"
    # Minecraft 26.1+ stores Overworld chunks under dimensions/minecraft/overworld.
    region_dirs = [world_dir / "dimensions" / "minecraft" / "overworld" / "region", world_dir / "region"]
    region_files = [region_file for directory in region_dirs if directory.is_dir() for region_file in directory.glob("*.mca")]
    if not level_dat.is_file() or level_dat.stat().st_size < 64:
        raise FileNotFoundError("World save was not created correctly: level.dat is missing or truncated")
    # A valid Minecraft level.dat is gzip-compressed NBT. Read it before archiving
    # so a zero-byte or incomplete server save cannot be mistaken for a finished map.
    try:
        with gzip.open(level_dat, "rb") as level_stream:
            if len(level_stream.read(32)) < 16:
                raise ValueError("level.dat contains too little NBT data")
    except (OSError, EOFError) as exc:
        raise RuntimeError(f"World save level.dat failed gzip/NBT validation: {exc}") from exc

    if not region_files:
        raise FileNotFoundError("World save has no generated Overworld region files in either 26.1+ or legacy location")
    # An MCA region must contain both 4 KiB header tables and at least one
    # allocated chunk sector. This catches empty placeholder files.
    valid_regions = []
    for region_file in region_files:
        if region_file.stat().st_size < 8192:
            continue
        has_chunk = False
        with region_file.open("rb") as region_stream:
            locations = region_stream.read(4096)
            for offset in range(0, 4096, 4):
                entry = int.from_bytes(locations[offset:offset + 4], "big")
                sector_offset = entry >> 8
                sector_count = entry & 0xFF
                if sector_offset < 2 or sector_count == 0:
                    continue
                region_stream.seek(sector_offset * 4096)
                chunk_header = region_stream.read(5)
                if len(chunk_header) != 5:
                    continue
                chunk_length = int.from_bytes(chunk_header[:4], "big")
                if 1 <= chunk_length <= sector_count * 4096 - 4 and chunk_header[4] in (1, 2, 3, 4):
                    has_chunk = True
                    break
        if has_chunk:
            valid_regions.append(region_file)
    if not valid_regions:
        raise RuntimeError("World save contains no non-empty MCA region with allocated chunks")
    datapack_root = world_dir / "datapacks" / "zombie"
    if not (datapack_root / "pack.mcmeta").is_file():
        raise FileNotFoundError("Companion datapack pack.mcmeta is missing from the save")
    if not (datapack_root / "data" / "zombie" / "function" / "setup" / "start.mcfunction").is_file():
        raise FileNotFoundError("Companion datapack functions are missing from the save")

    world_zip = DIST / f"{WORLD_NAME}_World_26.4.1.zip"
    if world_zip.exists():
        world_zip.unlink()
    with zipfile.ZipFile(world_zip, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=8) as archive:
        for path in sorted(world_dir.rglob("*")):
            if path.is_file():
                arcname = f"{WORLD_NAME}/{path.relative_to(world_dir).as_posix()}"
                archive.write(path, arcname)

    # This second archive extracts directly into .minecraft/saves and creates
    # saves/ZERO_HOUR_Ashfall/level.dat (not a ZIP nested inside the saves folder).
    saves_zip = DIST / "ZERO_HOUR_26.4.1_SAVES_INSTALL.zip"
    if saves_zip.exists():
        saves_zip.unlink()
    with zipfile.ZipFile(saves_zip, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=8) as archive:
        for path in sorted(world_dir.rglob("*")):
            if path.is_file():
                arcname = f"{WORLD_NAME}/{path.relative_to(world_dir).as_posix()}"
                archive.write(path, arcname)

    # CI publishes a base bundle only. The Windows world build combines that base
    # with the verified world archives; it never appends duplicate entries to an
    # old ZIP or labels a world-less artifact as the complete pack.
    base_zip = DIST / "ZeroHour_26.4.1_Base_Pack.zip"
    if not base_zip.is_file():
        raise FileNotFoundError("Base install bundle is missing; run the Gradle build before world generation")
    complete_zip = DIST / "ZeroHour_26.4.1_Complete_Pack.zip"
    temporary_zip = DIST / "ZeroHour_26.4.1_Complete_Pack.tmp"
    if temporary_zip.exists():
        temporary_zip.unlink()
    with zipfile.ZipFile(temporary_zip, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=8) as output:
        with zipfile.ZipFile(base_zip, "r") as base:
            bad_entry = base.testzip()
            if bad_entry:
                raise RuntimeError(f"Base bundle is corrupt at {bad_entry}")
            for info in base.infolist():
                output.writestr(info, base.read(info.filename))
        output.write(world_zip, "worlds/" + world_zip.name)
        output.write(saves_zip, "worlds/" + saves_zip.name)
    temporary_zip.replace(complete_zip)

    for candidate in (world_zip, saves_zip):
        with zipfile.ZipFile(candidate) as archive:
            bad_entry = archive.testzip()
            if bad_entry:
                raise RuntimeError(f"World archive is corrupt at {bad_entry}")
            names = set(archive.namelist())
            assert f"{WORLD_NAME}/level.dat" in names
            assert any(name.startswith(f"{WORLD_NAME}/dimensions/minecraft/overworld/region/") and name.endswith(".mca") for name in names) or any(name.startswith(f"{WORLD_NAME}/region/") and name.endswith(".mca") for name in names)
            assert f"{WORLD_NAME}/datapacks/zombie/pack.mcmeta" in names
            assert f"{WORLD_NAME}/datapacks/zombie/data/zombie/function/setup/start.mcfunction" in names

    with zipfile.ZipFile(complete_zip) as archive:
        bad_entry = archive.testzip()
        if bad_entry:
            raise RuntimeError(f"Complete install bundle is corrupt at {bad_entry}")
        names = set(archive.namelist())
        required = {
            "mods/zero-hour-0.2.1.jar",
            "mods/fabric-api-0.170.1+26.4.1.jar",
            "resourcepacks/ZeroHour_Resource_Pack_26.4.1.zip",
            "data-packs/ZeroHour_Data_Pack_26.4.1.zip",
            "worlds/" + world_zip.name,
            "worlds/" + saves_zip.name,
        }
        missing = sorted(required - names)
        if missing:
            raise RuntimeError("Complete install bundle is missing: " + ", ".join(missing))

    print(f"Created real world save: {world_zip} ({world_zip.stat().st_size} bytes)", flush=True)
    print(f"Created direct saves install ZIP: {saves_zip} ({saves_zip.stat().st_size} bytes)", flush=True)
    print(f"Created verified complete package: {complete_zip} ({complete_zip.stat().st_size} bytes)", flush=True)
    print(f"Mod used: {mod_jar.name}; Fabric API: {api_jar.name}", flush=True)


if __name__ == "__main__":
    main()
