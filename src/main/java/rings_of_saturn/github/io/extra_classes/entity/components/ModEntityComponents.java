package rings_of_saturn.github.io.extra_classes.entity.components;

import net.minecraft.util.Identifier;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentInitializer;
import org.ladysnake.cca.api.v3.entity.RespawnCopyStrategy;
import rings_of_saturn.github.io.extra_classes.entity.components.types.CastComponent;
import rings_of_saturn.github.io.extra_classes.entity.components.types.ClassComponent;
import rings_of_saturn.github.io.extra_classes.entity.components.types.CooldownComponent;
import rings_of_saturn.github.io.extra_classes.entity.components.types.ManaComponent;
import rings_of_saturn.github.io.extra_classes.entity.components.types.PhasingTicksComponent;

import static rings_of_saturn.github.io.extra_classes.ExtraClasses.MOD_ID;

public class ModEntityComponents implements EntityComponentInitializer {
        public static final ComponentKey<ClassComponent> CLASS =
                ComponentRegistry.getOrCreate(Identifier.of(MOD_ID, "class"), ClassComponent.class);
        public static final ComponentKey<ManaComponent> MANA =
                ComponentRegistry.getOrCreate(Identifier.of(MOD_ID, "mana"), ManaComponent.class);
    public static final ComponentKey<CooldownComponent> COOLDOWNS =
            ComponentRegistry.getOrCreate(Identifier.of(MOD_ID, "cooldowns"), CooldownComponent.class);
    public static final ComponentKey<PhasingTicksComponent> SHOULD_PHASE =
            ComponentRegistry.getOrCreate(Identifier.of(MOD_ID, "should_phase"), PhasingTicksComponent.class);
    public static final ComponentKey<CastComponent> CAST =
            ComponentRegistry.getOrCreate(Identifier.of(MOD_ID, "cast"), CastComponent.class);

    @Override
    public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
        registry.registerForPlayers(CLASS, ClassComponent::new, RespawnCopyStrategy.ALWAYS_COPY);
        registry.registerForPlayers(MANA, ManaComponent::new, RespawnCopyStrategy.ALWAYS_COPY);
        registry.registerForPlayers(SHOULD_PHASE, PhasingTicksComponent::new, RespawnCopyStrategy.ALWAYS_COPY);
        registry.registerForPlayers(COOLDOWNS, CooldownComponent::new, RespawnCopyStrategy.ALWAYS_COPY);
        registry.registerForPlayers(CAST, CastComponent::new, RespawnCopyStrategy.ALWAYS_COPY);
    }
}
