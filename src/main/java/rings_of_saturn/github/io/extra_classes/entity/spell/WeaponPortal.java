package rings_of_saturn.github.io.extra_classes.entity.spell;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import rings_of_saturn.github.io.extra_classes.entity.ModEntities;
import rings_of_saturn.github.io.extra_classes.spell.ThrownWeaponType;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.Random;

public class WeaponPortal extends Entity implements GeoEntity {
    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private final Random random = new Random();
    private Entity owner = null;
    private int totalProjectiles = 0;
    private int projectilesFired = 0;
    private int fireInterval = 20;
    private int fireDelay = 0;
    private float damageMultiplier = 1.0f;
    private List<ThrownWeaponType> allowedTypes = List.of();
    private double targetX = 0.0;
    private double targetY = 0.0;
    private double targetZ = 0.0;


    public WeaponPortal(EntityType<? extends WeaponPortal> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readCustomData(ReadView readView) {
        this.damageMultiplier = readView.getFloat("damageMultiplier", 1.0f);
        this.totalProjectiles = readView.getInt("totalProjectiles", 0);
        this.projectilesFired = readView.getInt("projectilesFired", 0);
        this.fireInterval = readView.getInt("fireInterval", 20);
        this.fireDelay = readView.getInt("fireDelay", 0);
        this.targetX = readView.getDouble("targetX", 0.0);
        this.targetY = readView.getDouble("targetY", 0.0);
        this.targetZ = readView.getDouble("targetZ", 0.0);
    }

    @Override
    protected void writeCustomData(WriteView writeView) {
        writeView.putFloat("damageMultiplier", this.damageMultiplier);
        writeView.putInt("totalProjectiles", this.totalProjectiles);
        writeView.putInt("projectilesFired", this.projectilesFired);
        writeView.putInt("fireInterval", this.fireInterval);
        writeView.putInt("fireDelay", this.fireDelay);
        writeView.putDouble("targetX", this.targetX);
        writeView.putDouble("targetY", this.targetY);
        writeView.putDouble("targetZ", this.targetZ);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {

    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }


    public Entity getOwner() {
        return owner;
    }

    public void setOwner(Entity owner) {
        this.owner = owner;
    }

    public int getTotalProjectiles() {
        return totalProjectiles;
    }

    public void setTotalProjectiles(int totalProjectiles) {
        this.totalProjectiles = totalProjectiles;
    }

    public int getProjectilesFired() {
        return projectilesFired;
    }

    public void setProjectilesFired(int projectilesFired) {
        this.projectilesFired = projectilesFired;
    }

    public int getFireInterval() {
        return fireInterval;
    }

    public void setFireInterval(int fireInterval) {
        this.fireInterval = fireInterval;
    }

    public List<ThrownWeaponType> getAllowedTypes() {
        return allowedTypes;
    }

    public void setAllowedTypes(List<ThrownWeaponType> allowedTypes) {
        this.allowedTypes = allowedTypes;
    }

    public double getTargetX() {
        return targetX;
    }

    public void setTargetX(double targetX) {
        this.targetX = targetX;
    }

    public double getTargetY() {
        return targetY;
    }

    public void setTarget(double x, double y, double z) {
        this.targetX = x;
        this.targetY = y;
        this.targetZ = z;
    }

    public int getFireDelay() {
        return fireDelay;
    }

    public void setFireDelay(int fireDelay) {
        this.fireDelay = fireDelay;
    }

    public float getDamageMultiplier() {
        return damageMultiplier;
    }

    public void setDamageMultiplier(float damageMultiplier) {
        this.damageMultiplier = damageMultiplier;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getEntityWorld().isClient()) {
            return;
        }
        if (this.owner == null) {
            this.discard();
            return;
        }
        if (this.projectilesFired >= this.totalProjectiles) {
            this.discard();
            return;
        }
        if (this.allowedTypes.isEmpty()) {
            this.discard();
            return;
        }
        if (this.age < this.fireDelay) {
            return;
        }
        if ((this.age - this.fireDelay) % this.fireInterval != 0) {
            return;
        }
        ThrownWeaponType type = this.allowedTypes.get(this.random.nextInt(this.allowedTypes.size()));
        ThrownWeaponEntity weapon = new ThrownWeaponEntity(ModEntities.THROWN_WEAPONS.get(type), this.getEntityWorld());
        weapon.setPosition(this.getX(), this.getY(), this.getZ());
        weapon.setDamage(type.getDamage() * this.damageMultiplier);
        weapon.setWeaponType(type.getId());
        weapon.setOwner(this.owner);
        Vec3d dir = new Vec3d(this.targetX - this.getX(), this.targetY - this.getY(), this.targetZ - this.getZ());
        if (dir.lengthSquared() > 0.0) {
            dir = dir.normalize();
        }
        double speed = type.getSpeed();
        weapon.setVelocity(dir.x * speed, dir.y * speed, dir.z * speed, 1.0f, 0.0f);
        this.getEntityWorld().spawnEntity(weapon);
        this.projectilesFired = this.projectilesFired + 1;
        if (this.projectilesFired >= this.totalProjectiles) {
            this.discard();
        }
    }
}
