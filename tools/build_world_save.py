#!/usr/bin/env python3
"""Create a real Minecraft 26.4.1 Fabric save, not a loose datapack ZIP."""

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


def main() -> None:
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
        raise FileNotFoundError("Gradle did not produce build/libs/zero-hour-0.2.0.jar")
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
    datapack_target = SERVER_DIR / WORLD_NAME / "datapacks" / "zombie"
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

    log_path = SERVER_DIR / "world-build-server.log"
    with log_path.open("w", encoding="utf-8") as log:
        process = subprocess.Popen(
            ["java", "-Xms2G", "-Xmx7G", "-XX:+UseG1GC", "-XX:MaxGCPauseMillis=200", "-jar", str(launch_jar), "nogui"],
            cwd=SERVER_DIR, stdout=log, stderr=subprocess.STDOUT
        )
        try:
            deadline = time.time() + 240
            while time.time() < deadline:
                if process.poll() is not None:
                    raise RuntimeError(f"Fabric server exited early with code {process.returncode}")
                text = log_path.read_text(encoding="utf-8", errors="replace") if log_path.exists() else ""
                if "Done (" in text and "For help, type" in text:
                    break
                time.sleep(2)
            else:
                raise TimeoutError("Fabric server did not finish startup in 240 seconds")

            sock = rcon_connect()
            try:
                result = rcon_command(sock, "function zombie:setup/start", 72)
                if any(marker in result for marker in ("Unknown function", "Failed", "Unknown or incomplete command", "Incorrect argument")):
                    raise RuntimeError("World setup function did not run: " + result)
                time.sleep(2)
                result = rcon_command(sock, "function zombie:world/city_start_haven", 80)
                if any(marker in result for marker in ("Unknown function", "Failed", "Unknown or incomplete command", "Incorrect argument")):
                    raise RuntimeError("City generation failed (start_haven): " + result)
                result = rcon_command(sock, "function zombie:world/city_maple_junction", 81)
                if any(marker in result for marker in ("Unknown function", "Failed", "Unknown or incomplete command", "Incorrect argument")):
                    raise RuntimeError("City generation failed (maple_junction): " + result)
                result = rcon_command(sock, "function zombie:world/city_riverbend", 82)
                if any(marker in result for marker in ("Unknown function", "Failed", "Unknown or incomplete command", "Incorrect argument")):
                    raise RuntimeError("City generation failed (riverbend): " + result)
                rcon_command(sock, "save-all flush", 83)
                time.sleep(1)
                result = rcon_command(sock, "function zombie:world/city_quarrytown", 84)
                if any(marker in result for marker in ("Unknown function", "Failed", "Unknown or incomplete command", "Incorrect argument")):
                    raise RuntimeError("City generation failed (quarrytown): " + result)
                result = rcon_command(sock, "function zombie:world/city_pinecrest", 85)
                if any(marker in result for marker in ("Unknown function", "Failed", "Unknown or incomplete command", "Incorrect argument")):
                    raise RuntimeError("City generation failed (pinecrest): " + result)
                result = rcon_command(sock, "function zombie:world/city_redfield", 86)
                if any(marker in result for marker in ("Unknown function", "Failed", "Unknown or incomplete command", "Incorrect argument")):
                    raise RuntimeError("City generation failed (redfield): " + result)
                rcon_command(sock, "save-all flush", 87)
                time.sleep(1)
                result = rcon_command(sock, "function zombie:world/city_lakeside", 88)
                if any(marker in result for marker in ("Unknown function", "Failed", "Unknown or incomplete command", "Incorrect argument")):
                    raise RuntimeError("City generation failed (lakeside): " + result)
                result = rcon_command(sock, "function zombie:world/city_dry_creek", 89)
                if any(marker in result for marker in ("Unknown function", "Failed", "Unknown or incomplete command", "Incorrect argument")):
                    raise RuntimeError("City generation failed (dry_creek): " + result)
                result = rcon_command(sock, "function zombie:world/city_industrial_district", 90)
                if any(marker in result for marker in ("Unknown function", "Failed", "Unknown or incomplete command", "Incorrect argument")):
                    raise RuntimeError("City generation failed (industrial_district): " + result)
                rcon_command(sock, "save-all flush", 91)
                time.sleep(1)
                result = rcon_command(sock, "function zombie:world/city_port_garrison", 92)
                if any(marker in result for marker in ("Unknown function", "Failed", "Unknown or incomplete command", "Incorrect argument")):
                    raise RuntimeError("City generation failed (port_garrison): " + result)
                result = rcon_command(sock, "function zombie:world/city_airport_metro", 93)
                if any(marker in result for marker in ("Unknown function", "Failed", "Unknown or incomplete command", "Incorrect argument")):
                    raise RuntimeError("City generation failed (airport_metro): " + result)
                result = rcon_command(sock, "function zombie:world/city_west_borough", 94)
                if any(marker in result for marker in ("Unknown function", "Failed", "Unknown or incomplete command", "Incorrect argument")):
                    raise RuntimeError("City generation failed (west_borough): " + result)
                rcon_command(sock, "save-all flush", 95)
                time.sleep(1)
                result = rcon_command(sock, "function zombie:world/city_central_metro", 96)
                if any(marker in result for marker in ("Unknown function", "Failed", "Unknown or incomplete command", "Incorrect argument")):
                    raise RuntimeError("City generation failed (central_metro): " + result)
                result = rcon_command(sock, "function zombie:world/city_west_metro", 97)
                if any(marker in result for marker in ("Unknown function", "Failed", "Unknown or incomplete command", "Incorrect argument")):
                    raise RuntimeError("City generation failed (west_metro): " + result)
                result = rcon_command(sock, "function zombie:world/city_east_metro", 98)
                if any(marker in result for marker in ("Unknown function", "Failed", "Unknown or incomplete command", "Incorrect argument")):
                    raise RuntimeError("City generation failed (east_metro): " + result)
                rcon_command(sock, "save-all flush", 99)
                time.sleep(1)
                # Keep the heaviest final pass split into individual function calls.
                # This limits one command chain's transient memory and flushes chunks
                # between roads, terrain and the five story facilities.
                for label, command, request_id in (
                    ("roads 1/4", "function zombie:world/roads_01", 100),
                    ("roads 2/4", "function zombie:world/roads_02", 101),
                    ("roads 3/4", "function zombie:world/roads_03", 102),
                    ("roads 4/4", "function zombie:world/roads_04", 103),
                    ("terrain", "function zombie:world/terrain", 104),
                    ("story facilities", "function zombie:world/build_story", 105),
                    ("building interiors 1/3", "function zombie:world/interiors_01", 106),
                    ("building interiors 2/3", "function zombie:world/interiors_02", 107),
                    ("building interiors 3/3", "function zombie:world/interiors_03", 108),
                ):
                    result = rcon_command(sock, command, request_id)
                    if any(marker in result for marker in ("Unknown function", "Failed", "Unknown or incomplete command", "Incorrect argument")):
                        raise RuntimeError(f"World finalization failed ({label}): " + result)
                    rcon_command(sock, "save-all flush", request_id + 20)
                    time.sleep(2)
                # Furnish the remaining shells in each settlement and metro hub.
                for index in range(1, 16):
                    label = f"building interiors {index}/15"
                    request_id = 200 + index
                    result = rcon_command(sock, f"function zombie:world/buildings_{index:02d}", request_id)
                    if any(marker in result for marker in ("Unknown function", "Failed", "Unknown or incomplete command", "Incorrect argument")):
                        raise RuntimeError(f"World building pass failed ({label}): " + result)
                    rcon_command(sock, "save-all flush", request_id + 20)
                    time.sleep(1)
                rcon_command(sock, "scoreboard players set #mapbuilt zh_quest 1", 110)
                rcon_command(sock, "save-all flush", 111)
                time.sleep(5)
                rcon_command(sock, "stop", 112)
            finally:
                sock.close()
            process.wait(timeout=180)
        except Exception:
            if process.poll() is None:
                process.terminate()
                try:
                    process.wait(timeout=15)
                except subprocess.TimeoutExpired:
                    process.kill()
            if log_path.exists():
                print(log_path.read_text(encoding="utf-8", errors="replace")[-12000:], file=sys.stderr)
            raise

    world_dir = SERVER_DIR / WORLD_NAME
    level_dat = world_dir / "level.dat"
    region_dir = world_dir / "region"
    if not level_dat.is_file():
        raise FileNotFoundError("World save was not created: level.dat is missing")
    if not region_dir.is_dir() or not list(region_dir.glob("*.mca")):
        raise FileNotFoundError("World save has no generated region files")
    if not (world_dir / "datapacks" / "zombie" / "pack.mcmeta").is_file():
        raise FileNotFoundError("Companion datapack is missing from the save")

    world_zip = DIST / f"{WORLD_NAME}_World_26.4.1.zip"
    if world_zip.exists():
        world_zip.unlink()
    with zipfile.ZipFile(world_zip, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=8) as archive:
        for path in sorted(world_dir.rglob("*")):
            if path.is_file():
                arcname = f"{WORLD_NAME}/{path.relative_to(world_dir).as_posix()}"
                archive.write(path, arcname)

    # A second archive is laid out exactly like .minecraft/saves.
    # Extract it directly into the saves directory; the result is
    # saves/ZERO_HOUR_Ashfall/level.dat, which appears in Singleplayer.
    saves_zip = DIST / "ZERO_HOUR_26.4.1_SAVES_INSTALL.zip"
    if saves_zip.exists():
        saves_zip.unlink()
    with zipfile.ZipFile(saves_zip, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=8) as archive:
        for path in sorted(world_dir.rglob("*")):
            if path.is_file():
                arcname = f"{WORLD_NAME}/{path.relative_to(world_dir).as_posix()}"
                archive.write(path, arcname)

    complete_zip = DIST / "ZeroHour_26.4.1_Complete_Pack.zip"
    with zipfile.ZipFile(complete_zip, "a", compression=zipfile.ZIP_DEFLATED, compresslevel=8) as archive:
        archive.write(world_zip, "worlds/" + world_zip.name)
        archive.write(saves_zip, "worlds/" + saves_zip.name)

    for candidate in (world_zip, saves_zip):
        with zipfile.ZipFile(candidate) as archive:
            names = archive.namelist()
            assert f"{WORLD_NAME}/level.dat" in names
            assert any(name.startswith(f"{WORLD_NAME}/region/") and name.endswith(".mca") for name in names)
            assert f"{WORLD_NAME}/datapacks/zombie/pack.mcmeta" in names

    print(f"Created real world save: {world_zip} ({world_zip.stat().st_size} bytes)", flush=True)
    print(f"Created direct saves install ZIP: {saves_zip} ({saves_zip.stat().st_size} bytes)", flush=True)
    print(f"Mod used: {mod_jar.name}; Fabric API: {api_jar.name}", flush=True)


if __name__ == "__main__":
    main()
