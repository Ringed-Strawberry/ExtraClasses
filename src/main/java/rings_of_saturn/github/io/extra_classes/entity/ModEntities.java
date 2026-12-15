package rings_of_saturn.github.io.extra_classes.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import rings_of_saturn.github.io.extra_classes.entity.spell.ThrownWeaponEntity;
import rings_of_saturn.github.io.extra_classes.entity.spell.WeaponPortal;
import rings_of_saturn.github.io.extra_classes.spell.ThrownWeaponType;

import java.util.EnumMap;
import java.util.Map;

import static rings_of_saturn.github.io.extra_classes.ExtraClasses.MOD_ID;

public class ModEntities {
    public static EntityType<WeaponPortal> WEAPON_PORTAL;
    public static final Map<ThrownWeaponType, EntityType<ThrownWeaponEntity>> THROWN_WEAPONS =
            new EnumMap<>(ThrownWeaponType.class);

    public static void registerModEntites() {
        WEAPON_PORTAL = register("weapon_portal", EntityType.Builder.create(WeaponPortal::new, SpawnGroup.MISC)
                .dimensions(0.6f, 0.6f)
                .maxTrackingRange(80)
                .disableSaving()
                .spawnableFarFromPlayer());

        for (ThrownWeaponType type : ThrownWeaponType.values()) {
            EntityType<ThrownWeaponEntity> entityType = register(type.getName(),
                    EntityType.Builder.create(ThrownWeaponEntity::new, SpawnGroup.MISC)
                            .dimensions(0.4f, 0.4f)
                            .maxTrackingRange(80)
                            .disableSaving()
                            .spawnableFarFromPlayer()
                            .makeFireImmune());
            THROWN_WEAPONS.put(type, entityType);
        }
    }
    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(MOD_ID, name));
        return Registry.register(Registries.ENTITY_TYPE, key, builder.build(key));
    }

}
