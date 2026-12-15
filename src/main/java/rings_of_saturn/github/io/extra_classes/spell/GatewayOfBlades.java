package rings_of_saturn.github.io.extra_classes.spell;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import rings_of_saturn.github.io.extra_classes.entity.ModEntities;
import rings_of_saturn.github.io.extra_classes.entity.spell.WeaponPortal;

import java.util.List;
import java.util.Random;

public class GatewayOfBlades extends  Spell {
    private final int portalCount;
    private final float damageMultiplier;
    private final List<ThrownWeaponType> allowedTypes;
    private final float areaRadius;
    private final float portalDistance;
    private final int portalShotsMin;
    private final int portalShotsMax;

    public GatewayOfBlades(Identifier id, List<Click> inputs, int manaCost, int cooldown,
                           int portalCount, float damageMultiplier,
                           List<ThrownWeaponType> allowedTypes, float areaRadius, float portalDistance,
                           int portalShotsMin, int portalShotsMax) {
        super(id, inputs, manaCost, cooldown);
        this.portalCount = portalCount;
        this.damageMultiplier = damageMultiplier;
        this.allowedTypes = allowedTypes;
        this.areaRadius = areaRadius;
        this.portalDistance = portalDistance;
        this.portalShotsMin = portalShotsMin;
        this.portalShotsMax = portalShotsMax;
    }


    @Override
    public void cast(ServerPlayerEntity caster) {
        super.cast(caster);

        ServerWorld world = caster.getEntityWorld();
        Vec3d rot = caster.getRotationVector();
        Vec3d targetPos = caster.getEyePos().add(rot.multiply(24.0));

        Vec3d flat = new Vec3d(rot.x, 0.0, rot.z);
        if (flat.lengthSquared() < 1.0E-4) {
            flat = new Vec3d(0.0, 0.0, 1.0);
        }
        flat = flat.normalize();
        Vec3d right = new Vec3d(-flat.z, 0.0, flat.x);

        float portalPitch = (float) (MathHelper.atan2(rot.horizontalLength(), rot.y) * (180.0 / Math.PI)) - 90.0f;
        float portalYaw = (float) (MathHelper.atan2(rot.z, rot.x) * (180.0 / Math.PI)) - 90.0f;

        double halfAngle = Math.atan2(this.areaRadius, this.portalDistance);
        int shotsMin = this.portalShotsMin;
        int shotsMax = this.portalShotsMax;
        if (shotsMax < shotsMin) {
            shotsMax = shotsMin;
        }
        int shotsRange = shotsMax - shotsMin + 1;

        Random random = new Random();

        for (int i = 0; i < this.portalCount; i++) {
            double t = 0.5;
            if (this.portalCount > 1) {
                t = (double) i / (this.portalCount - 1);
            }

            double angle = -halfAngle + 2.0 * halfAngle * t;
            double lateral = Math.sin(angle) * this.portalDistance;
            double depth = Math.cos(angle) * this.portalDistance;

            double px = caster.getX() + right.x * lateral + flat.x * depth;
            double pz = caster.getZ() + right.z * lateral + flat.z * depth;
            double py = caster.getY() + 1.0 + random.nextDouble() * 2.0;

            Box portalBox = new Box(px - 0.3, py - 0.3, pz - 0.3, px + 0.3, py + 0.3, pz + 0.3);
            int attempts = 0;
            while (!world.isSpaceEmpty(portalBox) && attempts < 8) {
                py = py + 0.5;
                portalBox = portalBox.offset(0.0, 0.5, 0.0);
                attempts = attempts + 1;
            }

            WeaponPortal portal = new WeaponPortal(ModEntities.WEAPON_PORTAL, world);
            portal.setOwner(caster);
            portal.setDamageMultiplier(this.damageMultiplier);
            portal.setAllowedTypes(this.allowedTypes);
            portal.setTotalProjectiles(shotsMin + random.nextInt(shotsRange));
            portal.setFireInterval(20);
            portal.setFireDelay(10 + i);
            portal.setPosition(px, py, pz);
            portal.setTarget(targetPos.x, targetPos.y, targetPos.z);
            portal.setYaw(portalYaw);
            portal.setPitch(portalPitch);
            world.spawnEntity(portal);
        }
    }

}
