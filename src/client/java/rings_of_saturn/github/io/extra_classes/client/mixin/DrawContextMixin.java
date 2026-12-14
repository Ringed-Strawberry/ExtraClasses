package rings_of_saturn.github.io.extra_classes.client.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rings_of_saturn.github.io.extra_classes.ExtraClasses;
import rings_of_saturn.github.io.extra_classes.client.ExtraClassesClient;
import rings_of_saturn.github.io.extra_classes.item.custom.FakeItem;
import rings_of_saturn.github.io.extra_classes.util.ClassesUtil;

@Mixin(DrawContext.class)
public abstract class DrawContextMixin {

    @Shadow
    public abstract void drawTexture(RenderPipeline pipeline, Identifier sprite, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight);

    @Unique
    Identifier susItemTexture = ExtraClasses.id("textures/hud/suspicious_item.png");

    @Inject(method = "drawStackOverlay(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V", at = @At("HEAD"), cancellable = true)
    private void changeTooltip(TextRenderer textRenderer, ItemStack stack, int x, int y, String stackCountText, CallbackInfo ci){
        if(ExtraClassesClient.client.player != null) {
            if (stack.getItem() instanceof FakeItem && ClassesUtil.isEndWizard(ExtraClassesClient.client.player)) {
                this.drawTexture(RenderPipelines.GUI_TEXTURED, susItemTexture, x, y, 0, 0, 16, 16, 16, 16);
            }
        }
    }

}
