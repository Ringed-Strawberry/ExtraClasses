package rings_of_saturn.github.io.extra_classes.spell;


import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.world.ServerWorld;

public enum ThrownWeaponPower {
    NONE,
    SLOWING,
    POISON,
    BURNING;

    public void onHit(LivingEntity target) {
        if (this == SLOWING) {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 1));
        }
        if (this == POISON) {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 80, 1));
        }
        if (this == BURNING) {
            target.setOnFireFor(3.0f);
        }
    }

    public DamageSource createDamageSource(ServerWorld world, Entity projectile, Entity owner) {
        return world.getDamageSources().thrown(projectile, owner);
    }
}
