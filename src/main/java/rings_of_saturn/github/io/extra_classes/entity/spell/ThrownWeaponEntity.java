package rings_of_saturn.github.io.extra_classes.entity.spell;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageSources;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import rings_of_saturn.github.io.extra_classes.spell.ThrownWeaponType;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

public class ThrownWeaponEntity extends ThrownEntity implements GeoEntity {
    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private byte weaponType = 0;
    private float damage = 0.0f;
    private Vec3d origin = null;


    public ThrownWeaponEntity(EntityType<? extends ThrownWeaponEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {

    }

    @Override
    public void registerControllers(final AnimatableManager.ControllerRegistrar controllers) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }

    public void setWeaponType(byte type) {
        this.weaponType = type;
    }

    public byte getWeaponType() {
        return this.weaponType;
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    public float getDamage() {
        return this.damage;
    }


    @Override
    protected void onEntityHit(EntityHitResult result) {
        if (this.getEntityWorld().isClient()) {
            return;
        }
        if (!(result.getEntity() instanceof LivingEntity target)) {
            return;
        }
        ThrownWeaponType type = ThrownWeaponType.getById(this.weaponType);
        if (this.age < type.getDamageStart()) {
            return;
        }
        ServerWorld world = (ServerWorld) this.getEntityWorld();
        Entity owner = this.getOwner();
        if (owner == null) {
            owner = this;
        }
        DamageSource source = type.getPower().createDamageSource(world, this, owner);
        target.damage(world, source, this.damage);
        type.getPower().onHit(target);
        this.discard();
    }


    @Override
    protected void onBlockHit(BlockHitResult result) {
        if (this.getEntityWorld().isClient()) {
            return;
        }
        this.discard();
    }
    @Override
    public boolean canHit(Entity entity) {
        if (!(entity instanceof LivingEntity)) {
            return false;
        }
        if (entity == this.getOwner()) {
            return false;
        }
        return super.canHit(entity);
    }


    @Override
    public void tick() {
        if (this.origin == null) {
            this.origin = this.getEntityPos();
        }
        super.tick();
        if (this.getEntityWorld().isClient()) {
            return;
        }
        ThrownWeaponType type = ThrownWeaponType.getById(this.weaponType);
        if (this.age > type.getLifetime()) {
            this.discard();
            return;
        }
        Vec3d velocity = this.getVelocity();
        if (velocity.lengthSquared() > 0.0) {
            this.setVelocity(velocity.normalize().multiply(type.getSpeed()));
        }
    }


    @Override
    protected void writeCustomData(WriteView writeView) {
        writeView.putByte("weaponType", this.weaponType);
        writeView.putFloat("damage", this.damage);
    }

    @Override
    protected void readCustomData(ReadView readView) {
        this.weaponType = readView.getByte("weaponType", (byte) 0);
        this.damage = readView.getFloat("damage", 0.0f);
    }



}
