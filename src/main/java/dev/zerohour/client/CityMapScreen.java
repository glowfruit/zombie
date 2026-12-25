package dev.zerohour.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** A compact field map showing all fifteen hubs, road links and five story facilities. */
public final class CityMapScreen extends Screen {
    private record Hub(String name, int x, int z, String kind, int color) {}
    private record Site(String name, int x, int z) {}

    private static final List<Hub> HUBS = List.of(
            new Hub("START HAVEN", -8000, 2000, "VILLAGE", 0xFFE1C58D),
            new Hub("MAPLE JUNCTION", -6500, -6500, "VILLAGE", 0xFFE1C58D),
            new Hub("RIVERBEND", -6000, 0, "SMALL", 0xFF91B6A0),
            new Hub("QUARRYTOWN", -4500, 4500, "SMALL", 0xFF91B6A0),
            new Hub("PINECREST", -2500, -4500, "SMALL", 0xFF91B6A0),
            new Hub("REDFIELD", 2500, 6000, "SMALL", 0xFF91B6A0),
            new Hub("LAKESIDE", 5500, 3500, "SMALL", 0xFF91B6A0),
            new Hub("DRY CREEK", 6500, -2500, "SMALL", 0xFF91B6A0),
            new Hub("INDUSTRIAL", -4500, -2500, "MEDIUM", 0xFFD1A36D),
            new Hub("PORT GARRISON", -500, -7500, "MEDIUM", 0xFFD1A36D),
            new Hub("AIRPORT METRO", 4500, -5000, "MEDIUM", 0xFFD1A36D),
            new Hub("WEST BOROUGH", 6000, 0, "MEDIUM", 0xFFD1A36D),
            new Hub("CENTRAL METRO", 0, 0, "METRO", 0xFFFFC85A),
            new Hub("WEST METRO", -7500, -4000, "METRO", 0xFFFFC85A),
            new Hub("EAST METRO", 7500, 6500, "METRO", 0xFFFFC85A)
    );

    private static final List<Site> SITES = List.of(
            new Site("MILITARY", -4500, -2500),
            new Site("PHARMA", 2500, 6000),
            new Site("RESEARCH", -500, -7500),
            new Site("CAPITOL", 0, 0),
            new Site("HOSPITAL", 6000, 0)
    );

    // Road network links, by hub index. The map is schematic but coordinates match the world.
    private static final int[][] ROADS = {
            {0, 3}, {0, 2}, {2, 8}, {3, 8}, {3, 5}, {1, 4}, {4, 8}, {4, 13},
            {8, 13}, {8, 12}, {12, 9}, {12, 10}, {12, 11}, {10, 14}, {11, 14},
            {5, 14}, {5, 6}, {6, 7}, {7, 10}, {9, 1}, {9, 10}
    };

    public CityMapScreen() {
        super(Component.literal("ZERO HOUR // ASHFALL ROUTE MAP"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);

        int panelW = Math.min(590, width - 16);
        int panelH = Math.min(390, height - 16);
        int panelX = (width - panelW) / 2;
        int panelY = (height - panelH) / 2;

        graphics.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xF0181A1B);
        graphics.outline(panelX, panelY, panelW, panelH, 0xFF9A3930);
        graphics.fill(panelX + 1, panelY + 1, panelX + panelW - 1, panelY + 3, 0xFF6E2925);
        graphics.text(font, "ZERO HOUR  /  ASHFALL", panelX + 14, panelY + 12, 0xFFFFD6A0);
        graphics.text(font, "FIELD ROUTE MAP  •  NORTH UP  •  X / Z COORDINATES", panelX + 14, panelY + 26, 0xFF9B9B91);

        int legendW = Math.min(190, Math.max(132, panelW / 3));
        int mapX = panelX + 12;
        int mapY = panelY + 48;
        int mapW = panelW - legendW - 34;
        int mapH = panelH - 68;

        graphics.fill(mapX, mapY, mapX + mapW, mapY + mapH, 0xFF222A29);
        graphics.outline(mapX, mapY, mapW, mapH, 0xFF5A6259);

        int cx = mapX + mapW / 2;
        int cy = mapY + mapH / 2;
        double scale = Math.min((mapW - 24) / 16000.0, (mapH - 24) / 16000.0);

        // Grid and centre meridians.
        for (int step = -8000; step <= 8000; step += 4000) {
            int gx = (int) Math.round(cx + step * scale);
            int gy = (int) Math.round(cy + step * scale);
            graphics.fill(gx, mapY + 2, gx + 1, mapY + mapH - 2, 0x303D504B);
            graphics.fill(mapX + 2, gy, mapX + mapW - 2, gy + 1, 0x303D504B);
        }
        graphics.fill(cx, mapY + 3, cx + 1, mapY + mapH - 3, 0x805C7166);
        graphics.fill(mapX + 3, cy, mapX + mapW - 3, cy + 1, 0x805C7166);
        graphics.text(font, "N", cx - 2, mapY + 5, 0xFFD0D0C1);

        // Roads are drawn before hubs so route lines remain underneath the labels.
        for (int[] road : ROADS) {
            Hub a = HUBS.get(road[0]);
            Hub b = HUBS.get(road[1]);
            int x1 = (int) Math.round(cx + a.x() * scale);
            int y1 = (int) Math.round(cy + a.z() * scale);
            int x2 = (int) Math.round(cx + b.x() * scale);
            int y2 = (int) Math.round(cy + b.z() * scale);
            drawRoad(graphics, x1, y1, x2, y2);
        }

        for (Hub hub : HUBS) {
            int x = (int) Math.round(cx + hub.x() * scale);
            int y = (int) Math.round(cy + hub.z() * scale);
            int size = hub.kind().equals("METRO") ? 8 : (hub.kind().equals("MEDIUM") ? 6 : 4);
            graphics.fill(x - size / 2, y - size / 2, x + (size + 1) / 2, y + (size + 1) / 2, hub.color());
            graphics.outline(x - size / 2 - 1, y - size / 2 - 1, size + 2, size + 2, 0xFF121514);
            graphics.text(font, hub.name(), x + size / 2 + 3, y - 4, 0xFFE4E3D8);
        }

        // The five story targets use an oversized red cross marker.
        for (Site site : SITES) {
            int x = (int) Math.round(cx + site.x() * scale);
            int y = (int) Math.round(cy + site.z() * scale);
            graphics.fill(x - 5, y - 1, x + 6, y + 2, 0xFFB83B32);
            graphics.fill(x - 1, y - 5, x + 2, y + 6, 0xFFB83B32);
            graphics.outline(x - 5, y - 5, 11, 11, 0xFFFFD9B0);
        }

        // Player marker.
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            int px = (int) Math.round(cx + mc.player.getX() * scale);
            int pz = (int) Math.round(cy + mc.player.getZ() * scale);
            if (px >= mapX && px <= mapX + mapW && pz >= mapY && pz <= mapY + mapH) {
                graphics.fill(px - 3, pz - 3, px + 4, pz + 4, 0xFF52D8F2);
                graphics.outline(px - 5, pz - 5, 10, 10, 0xFFFFFFFF);
            }
        }

        int lx = mapX + mapW + 14;
        int ly = mapY + 4;
        graphics.text(font, "STORY SITES", lx, ly, 0xFFFF7867);
        String[] siteLabels = {"MILITARY", "PHARMA", "RESEARCH", "CAPITOL", "HOSPITAL"};
        for (int i = 0; i < siteLabels.length; i++) {
            graphics.fill(lx, ly + 15 + i * 13, lx + 6, ly + 21 + i * 13, 0xFFB83B32);
            graphics.text(font, siteLabels[i], lx + 11, ly + 14 + i * 13, 0xFFE6DCCB);
        }

        int dividerY = ly + 91;
        graphics.fill(lx, dividerY, panelX + panelW - 12, dividerY + 1, 0xFF50564E);
        graphics.text(font, "SETTLEMENTS", lx, dividerY + 9, 0xFFD9C493);
        for (int i = 0; i < HUBS.size(); i++) {
            Hub hub = HUBS.get(i);
            int y = dividerY + 23 + i * 12;
            if (y + 8 > panelY + panelH - 12) break;
            graphics.fill(lx, y + 2, lx + 5, y + 7, hub.color());
            graphics.text(font, hub.name(), lx + 9, y, 0xFFD5D6CD);
        }

        graphics.text(font, "BLUE = YOU   •   RED = STORY TARGET", panelX + 14, panelY + panelH - 14, 0xFF9BACA7);
    }

    private static void drawRoad(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2) {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        if (steps == 0) return;
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            int x = (int) Math.round(x1 + (x2 - x1) * t);
            int y = (int) Math.round(y1 + (y2 - y1) * t);
            graphics.fill(x, y, x + 2, y + 2, 0xFF6A7168);
        }
    }
}
