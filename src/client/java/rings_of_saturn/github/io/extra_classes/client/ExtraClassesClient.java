package rings_of_saturn.github.io.extra_classes.client;

import net.fabricmc.api.ClientModInitializer;
import rings_of_saturn.github.io.extra_classes.client.render.ModEntitiesRenderers;
import net.minecraft.client.MinecraftClient;
import rings_of_saturn.github.io.extra_classes.client.spell.WandInputsTracker;

public class ExtraClassesClient implements ClientModInitializer {

    public static final MinecraftClient client = MinecraftClient.getInstance();

    @Override
    public void onInitializeClient() {
        WandInputsTracker.registerInputs();
        ModEntitiesRenderers.register();
    }
}
