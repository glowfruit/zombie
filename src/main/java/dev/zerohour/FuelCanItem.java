package dev.zerohour;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class FuelCanItem extends Item {
    public FuelCanItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        Horse bike = player.getVehicle() instanceof Horse ridden
                && ridden.entityTags().contains("zh_motorcycle") ? ridden : null;
        if (bike == null) {
            bike = level.getEntitiesOfClass(Horse.class, player.getBoundingBox().inflate(5.0D),
                    entity -> entity.entityTags().contains("zh_motorcycle")).stream().findFirst().orElse(null);
        }
        if (bike == null) {
            player.sendSystemMessage(Component.literal("연료를 주입할 오토바이가 가까이에 없다."));
            return InteractionResult.FAIL;
        }
        if (!MotorcycleItem.addFuel(bike, 7200)) {
            player.sendSystemMessage(Component.literal("연료가 이미 가득 차 있다."));
            return InteractionResult.FAIL;
        }
        stack.shrink(1);
        player.sendSystemMessage(Component.literal("연료통을 사용했다. 오토바이 연료가 6분 보충되었다."));
        return InteractionResult.SUCCESS;
    }
}
