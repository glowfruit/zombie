package dev.zerohour;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class SuppressantItem extends Item {
    public SuppressantItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            if (player.getTags().contains("zh_infected")) {
                player.addTag("zh_suppressed");
                stack.shrink(1);
                player.sendSystemMessage(Component.literal("감염 억제제가 작용한다. 침식 진행이 멈췄다. 감염 증상은 남아 있다."));
            } else {
                player.sendSystemMessage(Component.literal("감염 상태가 아니므로 억제제를 사용할 필요가 없다."));
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
