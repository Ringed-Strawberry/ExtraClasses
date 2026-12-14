package rings_of_saturn.github.io.extra_classes.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rings_of_saturn.github.io.extra_classes.item.ModItems;
import rings_of_saturn.github.io.extra_classes.util.*;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
    @Unique
    PlayerEntity entity = (PlayerEntity) (Object) this;

    @Inject(method = "tick", at=@At("TAIL"))
    private void tickCooldowns(CallbackInfo ci){
        if(!entity.getEntityWorld().isClient()){
            CooldownsUtil.decrementCooldowns(entity);
        }
    }

    @Inject(method = "tick", at=@At("TAIL"))
    private void tickAbilities(CallbackInfo ci){
        if(ClassesUtil.isEyeWarlock(entity)){
            if(entity.isSneaking() && entity.fallDistance > 0){
                if(entity.getEntityWorld() instanceof ServerWorld world){
                    entity.fallDistance = 0;
                }
                else {
                    entity.addVelocity(0, -0.15, 0);

                }
            }
            if(entity.getEntityWorld() instanceof ServerWorld world) {
                double speed = Math.abs(entity.getMovement().x)+Math.abs(entity.getMovement().z);
                if (speed >= 0.35) {
                    AttributeUtil.activateModifier(entity, 0.4, "eye_warlock.sprinting_stepheight");
                } else {
                    AttributeUtil.deactivateModifier(entity, "eye_warlock.sprinting_stepheight");
                }
            }
        }
    }

    @Unique
    private boolean shouldPhase(PlayerEntity player) {
        return player.isSpectator() || PhasingUtil.isPhaseActive(player);
    }


    @Unique
    double y = 1.25;

    @Unique
    int postPhaseTicks = 0;

    @Inject(method = "tick", at=@At("TAIL"))
    private void phase(CallbackInfo ci){
        PhasingUtil.decrementPhaseTicks(entity);
        if(PhasingUtil.isPhaseActive(entity) && postPhaseTicks == 0){
            double up = 0;
            boolean canStop =PhasingUtil.canStopPhasing(entity);
            if(canStop) {
                PhasingUtil.setPhaseTicks(entity, 0);
                postPhaseTicks = ModConstants.PHASE_POST_TICKS;
            }
            if(PhasingUtil.phaseTicks(entity) == 1 && !canStop) {
                PhasingUtil.setPhaseTicks(entity, 2);
                y = Math.max(0.05, y-0.05);
                up = 2;
            } else {
                y = 1.25;
            }



            entity.setVelocity(entity.getRotationVec(1.0F).multiply(1.25, y, 1.25).add(0, up, 0));
            entity.useRiptide(1, 0, ModItems.PHASER.getDefaultStack());
        } else {
            if(postPhaseTicks > 0){
                entity.fallDistance = 0;
                entity.stopGliding();
                if(postPhaseTicks > ModConstants.PHASE_POST_TICKS/3) {
                    entity.startGliding();
                    entity.useRiptide(1, 0, ModItems.PHASER.getDefaultStack());
                }
                postPhaseTicks--;
            }
            y = 1.25;
        }
    }

    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;isSpectator()Z"))
    private boolean canClipTroughWorld(PlayerEntity player) {
        return this.shouldPhase(player);
    }

    @Redirect(method = "tickMovement", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;isSpectator()Z"))
    private boolean collidesWithEntities(PlayerEntity player) {
        return this.shouldPhase(player);
    }

    @Redirect(method = "updatePose", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;isSpectator()Z"))
    private boolean spectatorsDontPose(PlayerEntity player) {
        return this.shouldPhase(player);
    }
}
