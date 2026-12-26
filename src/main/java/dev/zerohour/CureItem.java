package dev.zerohour;

import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        if (player.entityTags().contains("zh_infected")) {
            for (String tag : new ArrayList<>(player.entityTags())) {
                if (tag.startsWith("zh_infected") || tag.startsWith("zh_suppressed")
                        || tag.startsWith("zh_exposure_") || tag.startsWith("zh_contamination_")
                        || tag.startsWith("zh_suppress_until_")) {
                    player.removeTag(tag);
                }
            }
            player.removeEffect(MobEffects.DARKNESS);
            player.removeEffect(MobEffects.NAUSEA);
            player.removeEffect(MobEffects.POISON);
            player.removeEffect(MobEffects.HUNGER);
            player.removeEffect(MobEffects.WEAKNESS);
            player.removeEffect(MobEffects.SLOWNESS);
            player.sendSystemMessage(Component.literal("최종 치료제가 감염을 제거했다. 혈액의 침식이 멈췄다."));
        }

        // The antidote is also the survivor's proof-of-cure for the extraction ending.
        player.addTag("zh_cure_used");
        stack.shrink(1);
        player.sendSystemMessage(Component.literal(
                "치료 기록이 등록되었다. 다섯 시설의 보스를 모두 처치했다면 공항 메트로 활주로의 구조 신호로 이동하라."
        ));
        return InteractionResult.SUCCESS;
    }
}
