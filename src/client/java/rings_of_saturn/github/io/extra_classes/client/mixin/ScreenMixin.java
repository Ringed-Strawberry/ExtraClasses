package rings_of_saturn.github.io.extra_classes.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rings_of_saturn.github.io.extra_classes.item.custom.FakeItem;

import java.util.List;

@Mixin(Screen.class)
public abstract class ScreenMixin {

    @Inject(method = "getTooltipFromItem", at = @At("HEAD"), cancellable = true)
    private static void changeTooltip(MinecraftClient client, ItemStack stack, CallbackInfoReturnable<List<Text>> cir){
        if(stack.getItem() instanceof FakeItem) {
            Item item = Registries.ITEM.get(stack.get(DataComponentTypes.ITEM_MODEL));
            cir.cancel();
            cir.setReturnValue(item.getDefaultStack().getTooltip(Item.TooltipContext.create(client.world), client.player, client.options.advancedItemTooltips ? TooltipType.Default.ADVANCED : TooltipType.Default.BASIC));
        }
    }

}
