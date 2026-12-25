package dev.zerohour;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class RouteMapItem extends Item {
    public RouteMapItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            player.sendSystemMessage(Component.literal("ZERO HOUR 도시 지도 — 좌표는 X / Z 기준"));
            player.sendSystemMessage(Component.literal("마을: Start Haven (-8000, 2000), Maple Junction (-6500, -6500)"));
            player.sendSystemMessage(Component.literal("소도시: Riverbend (-6000, 0), Quarrytown (-4500, 4500), Pinecrest (-2500, -4500)"));
            player.sendSystemMessage(Component.literal("소도시: Redfield (2500, 6000), Lakeside (5500, 3500), Dry Creek (6500, -2500)"));
            player.sendSystemMessage(Component.literal("중도시: Industrial (-4500, -2500), Port Garrison (-500, -7500), Airport Metro (4500, -5000), West Borough (6000, 0)"));
            player.sendSystemMessage(Component.literal("대도시: Central Metro (0, 0), West Metro (-7500, -4000), East Metro (7500, 6500)"));
            player.sendSystemMessage(Component.literal("스토리 시설: 군사기지 (-4500,-2500), 약품공장 (2500,6000), 연구소 (-500,-7500), 국회의사당 (0,0), 병원 (6000,0)"));
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
