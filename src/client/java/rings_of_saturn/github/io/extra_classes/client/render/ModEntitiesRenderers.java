package rings_of_saturn.github.io.extra_classes.client.render;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.entity.EntityType;
import rings_of_saturn.github.io.extra_classes.entity.ModEntities;
import rings_of_saturn.github.io.extra_classes.entity.spell.ThrownWeaponEntity;
import rings_of_saturn.github.io.extra_classes.entity.spell.WeaponPortal;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.specialty.DirectionalProjectileRenderer;

public class ModEntitiesRenderers {
    public static void register() {
        EntityRendererRegistry.register(ModEntities.WEAPON_PORTAL,
                (EntityRendererFactory<WeaponPortal>) context -> new GeoEntityRenderer<>(context, ModEntities.WEAPON_PORTAL));

        for (EntityType<ThrownWeaponEntity> type : ModEntities.THROWN_WEAPONS.values()) {
            EntityRendererRegistry.register(type,
                    (EntityRendererFactory<ThrownWeaponEntity>) context -> new DirectionalProjectileRenderer<>(context, type));
        }
    }
}
