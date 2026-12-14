package rings_of_saturn.github.io.extra_classes.util;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import rings_of_saturn.github.io.extra_classes.entity.components.ModEntityComponents;

public class PhasingUtil {

    public static boolean canStopPhasing(PlayerEntity player) {
        return player.getEntityWorld().isSkyVisible(player.getSteppingPos()) && player.getEntityWorld().getStatesInBox(player.getBoundingBox().expand(2,0,2)).allMatch(BlockState::isAir);
    }

    public static void decrementPhaseTicks(PlayerEntity player) {
        decrementPhaseTicks(player, 1);
    }

    public static void decrementPhaseTicks(PlayerEntity player, int value) {
        setPhaseTicks(player, phaseTicks(player)-value);
    }

    public static void addPhaseTicks(PlayerEntity player, int value) {
        setPhaseTicks(player, phaseTicks(player)+value);
    }

    public static void setPhaseTicks(PlayerEntity player, int value) {
        ModEntityComponents.SHOULD_PHASE.get(player).setValue(value);
    }

    public static boolean isPhaseActive(PlayerEntity player) {
        return ModEntityComponents.SHOULD_PHASE.get(player).getValue() > 0;
    }

    public static int phaseTicks(PlayerEntity player) {
        return ModEntityComponents.SHOULD_PHASE.get(player).getValue();
    }
}
