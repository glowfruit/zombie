package dev.zerohour;

import dev.zerohour.client.CityMapItemOpener;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Opens the in-game Ashfall route map on the client. */
public final class RouteMapItem extends Item {
    public RouteMapItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            CityMapItemOpener.open();
        }
        return InteractionResult.SUCCESS;
    }
}
