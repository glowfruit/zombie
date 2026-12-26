package dev.zerohour;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class SuppressantItem extends Item {
    public SuppressantItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            if (player.entityTags().contains("zh_infected")) {
                player.addTag("zh_suppressed");
                for (String tag : new java.util.ArrayList<>(player.entityTags())) {
                    if (tag.startsWith("zh_suppress_until_")) player.removeTag(tag);
                }
                player.addTag("zh_suppress_until_" + (level.getGameTime() + 36000L));
                stack.shrink(1);
                player.sendSystemMessage(Component.literal("감염 억제제가 작용한다. 침식 진행이 30분 동안 멈춘다. 기존 증상은 남아 있다."));
            } else {
                player.sendSystemMessage(Component.literal("감염 상태가 아니므로 억제제를 사용할 필요가 없다."));
            }
        }
        return InteractionResult.SUCCESS;
    }
}
