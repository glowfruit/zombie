package dev.zerohour;

import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.effect.MobEffects;

public final class CureItem extends Item {
    public CureItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player.getTags().contains("zh_infected")) {
            for (String tag : new ArrayList<>(player.getTags())) {
                if (tag.startsWith("zh_infected") || tag.startsWith("zh_suppressed")
                        || tag.startsWith("zh_exposure_") || tag.startsWith("zh_contamination_")) {
                    player.removeTag(tag);
                }
            }
            player.removeEffect(MobEffects.DARKNESS);
            player.removeEffect(MobEffects.NAUSEA);
            player.removeEffect(MobEffects.POISON);
            stack.shrink(1);
            player.sendSystemMessage(Component.literal("치료제가 감염을 제거했다. 몸이 정상으로 돌아온다."));
        } else if (!level.isClientSide) {
            player.sendSystemMessage(Component.literal("감염 상태가 아니다."));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
