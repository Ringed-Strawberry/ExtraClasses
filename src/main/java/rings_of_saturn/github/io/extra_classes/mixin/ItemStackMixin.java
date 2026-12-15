package rings_of_saturn.github.io.extra_classes.mixin;

import com.google.common.collect.Lists;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.component.type.WrittenBookContentComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Rarity;
import net.minecraft.util.StringHelper;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rings_of_saturn.github.io.extra_classes.item.ModItems;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

import static rings_of_saturn.github.io.extra_classes.item.custom.FakeItem.fakeStack;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    ItemStack stack = (ItemStack) (Object) this;

    @Shadow
    public abstract Item getItem();

    @Shadow
    public abstract void appendTooltip(Item.TooltipContext context, TooltipDisplayComponent displayComponent, @Nullable PlayerEntity player, TooltipType type, Consumer<Text> textConsumer);

    @Shadow
    public abstract Text getFormattedName();

    @Shadow
    @Final
    private static List<Text> OPERATOR_WARNINGS;

    @Inject(method = "getTooltip", at = @At("HEAD"), cancellable = true)
    private void fakeTooltip(Item.TooltipContext context, @Nullable PlayerEntity player, TooltipType type, CallbackInfoReturnable<List<Text>> cir) {
        if (stack.getItem().equals(ModItems.FAKE_ITEM)) {
            cir.cancel();
            TooltipDisplayComponent tooltipDisplayComponent = (TooltipDisplayComponent) fakeStack(stack).getOrDefault(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplayComponent.DEFAULT);
            if (!type.isCreative() && tooltipDisplayComponent.hideTooltip()) {
                boolean bl = fakeStack(stack).getItem().shouldShowOperatorBlockWarnings(fakeStack(stack), player);
                cir.setReturnValue(bl ? OPERATOR_WARNINGS : List.of());
            } else {
                List<Text> list = Lists.newArrayList();
                list.add(fakeStack(stack).getFormattedName());
                Objects.requireNonNull(list);
                fakeStack(stack).appendTooltip(context, tooltipDisplayComponent, player, type, list::add);
                cir.setReturnValue(list);
            }
        }
    }


    @Inject(method = "hasGlint", at = @At("HEAD"), cancellable = true)
    private void fakeGlint(CallbackInfoReturnable<Boolean> cir) {
        if (stack.getItem().equals(ModItems.FAKE_ITEM)) {
            cir.cancel();
            Boolean boolean_ = fakeStack(stack).get(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE);
            cir.setReturnValue(boolean_ != null ? boolean_ : fakeStack(stack).getItem().hasGlint(fakeStack(stack)));
        }
    }

    @Inject(method = "getFormattedName", at = @At("HEAD"), cancellable = true)
    private void fakeFormattedName(CallbackInfoReturnable<Text> cir) {
        if (stack.getItem().equals(ModItems.FAKE_ITEM)) {
            cir.cancel();
            MutableText mutableText = Text.empty().append(fakeStack(stack).getName()).formatted(fakeStack(stack).getRarity().getFormatting());
            if (fakeStack(stack).contains(DataComponentTypes.CUSTOM_NAME)) {
                mutableText.formatted(Formatting.ITALIC);
            }

            cir.setReturnValue(mutableText);
        }
    }

    @Inject(method = "getName", at = @At("HEAD"), cancellable = true)
    private void fakeName(CallbackInfoReturnable<Text> cir) {
        if (stack.getItem().equals(ModItems.FAKE_ITEM)) {
            cir.cancel();
            Text text = fakeStack(stack).getCustomName();
            cir.setReturnValue(text != null ? text : fakeStack(stack).getItemName());
        }
    }

    @Inject(method = "getItemName", at = @At("HEAD"), cancellable = true)
    private void fakeItemName(CallbackInfoReturnable<Text> cir) {
        if (stack.getItem().equals(ModItems.FAKE_ITEM)) {
            cir.cancel();
            cir.setReturnValue(fakeStack(stack).getItem().getName(fakeStack(stack)));
        }
    }

    @Inject(method = "getCustomName", at = @At("HEAD"), cancellable = true)
    private void fakeCustomName(CallbackInfoReturnable<Text> cir) {
        if (stack.getItem().equals(ModItems.FAKE_ITEM)) {
            cir.cancel();
            Text text = fakeStack(stack).get(DataComponentTypes.CUSTOM_NAME);
            if (text != null) {
                cir.setReturnValue(text);
            } else {
                WrittenBookContentComponent writtenBookContentComponent = fakeStack(stack).get(DataComponentTypes.WRITTEN_BOOK_CONTENT);
                if (writtenBookContentComponent != null) {
                    String string = writtenBookContentComponent.title().raw();
                    if (!StringHelper.isBlank(string)) {
                        cir.setReturnValue(Text.literal(string));
                    }
                }

                cir.setReturnValue(null);
            }
        }
    }

    @Inject(method = "getRarity", at = @At("HEAD"), cancellable = true)
    private void fakeRarity(CallbackInfoReturnable<Rarity> cir) {
        if (stack.getItem().equals(ModItems.FAKE_ITEM)) {
            cir.cancel();
            Rarity rarity = fakeStack(stack).getOrDefault(DataComponentTypes.RARITY, Rarity.COMMON);
            if (!fakeStack(stack).hasEnchantments()) {
                cir.setReturnValue(rarity);
            } else {
                Rarity returnValue;
                switch (rarity) {
                    case COMMON:
                    case UNCOMMON:
                        returnValue = Rarity.RARE;
                        break;
                    case RARE:
                        returnValue = Rarity.EPIC;
                        break;
                    default:
                        returnValue = rarity;
                }

                cir.setReturnValue(returnValue);
            }
        }
    }

    @Inject(method = "shouldSkipHandAnimationOnSwap", at = @At("HEAD"), cancellable = true)
    private static void fakeShouldSkipHandAnimationOnSwap(ItemStack from, ItemStack to, Predicate<ComponentType<?>> skippedComponent, CallbackInfoReturnable<Boolean> cir) {
        if (from.getItem().equals(ModItems.FAKE_ITEM) && to.getItem().equals(ModItems.FAKE_ITEM)) {
            cir.cancel();
            ItemStack fakeFrom = fakeStack(from);
            ItemStack fakeTo = fakeStack(to);
            if (fakeFrom == fakeTo) {
                cir.setReturnValue(true);
            } else if (fakeFrom.getCount() != fakeTo.getCount()) {
                cir.setReturnValue(false);
            } else if (!fakeFrom.isOf(fakeTo.getItem())) {
                cir.setReturnValue(false);
            } else if (fakeFrom.getComponents().size() != fakeTo.getComponents().size()) {
                cir.setReturnValue(false);
            }
        }
    }
}
