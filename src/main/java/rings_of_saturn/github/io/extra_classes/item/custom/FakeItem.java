package rings_of_saturn.github.io.extra_classes.item.custom;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipData;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jspecify.annotations.Nullable;
import rings_of_saturn.github.io.extra_classes.item.ModItems;
import rings_of_saturn.github.io.extra_classes.item.component.ModItemComponents;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FakeItem extends Item {
    public FakeItem(Settings settings) {
        super(settings);
    }

    public static Identifier idFromStack(ItemStack stack){
        return stack.get(DataComponentTypes.ITEM_MODEL);
    }

    public static Text nameFromStack(ItemStack stack){
        return stack.get(DataComponentTypes.ITEM_NAME);
    }

    public static ItemStack fromItem(Item item) {
        ItemStack returnStack = new ItemStack(ModItems.FAKE_ITEM);
        returnStack.set(ModItemComponents.STACK_TO_FAKE, item.getDefaultStack());
        returnStack.set(DataComponentTypes.ITEM_MODEL, idFromStack(item.getDefaultStack()));
        returnStack.set(DataComponentTypes.ITEM_NAME, nameFromStack(item.getDefaultStack()));

        AttributeModifiersComponent component = item.getDefaultStack().getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, null);
        if(component != null) {
            List<AttributeModifiersComponent.Entry> modifiers = component.modifiers();
            modifiers.removeIf((entry -> entry.attribute().equals(EntityAttributes.ATTACK_SPEED)));
            if (!modifiers.isEmpty()) {
                AttributeModifiersComponent appliedComponent = new AttributeModifiersComponent(modifiers);
                returnStack.set(DataComponentTypes.ATTRIBUTE_MODIFIERS,
                        appliedComponent
                );
            }
        }

        float charge = item.getDefaultStack().getOrDefault(DataComponentTypes.MINIMUM_ATTACK_CHARGE, 0).floatValue();
        if(charge != 0) {
            returnStack.set(DataComponentTypes.MINIMUM_ATTACK_CHARGE, charge);
        }

        int maxSize = item.getDefaultStack().getOrDefault(DataComponentTypes.MAX_STACK_SIZE, 64);
        returnStack.set(DataComponentTypes.MAX_STACK_SIZE, maxSize);

        return returnStack;
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        return super.hasGlint(fakeStack(stack));
    }

    @Override
    public int getItemBarColor(ItemStack stack) {
        return super.getItemBarColor(fakeStack(stack));
    }

    @Override
    public int getItemBarStep(ItemStack stack) {
        return super.getItemBarStep(fakeStack(stack));
    }

    @Override
    public boolean isItemBarVisible(ItemStack stack) {
        return super.isItemBarVisible(fakeStack(stack));
    }

    public static ItemStack fromStack(ItemStack stack) {
        ItemStack returnStack = new ItemStack(ModItems.FAKE_ITEM, stack.getCount());
        returnStack.set(ModItemComponents.STACK_TO_FAKE, stack);
        returnStack.set(DataComponentTypes.ITEM_MODEL, idFromStack(stack));
        returnStack.set(DataComponentTypes.ITEM_NAME, nameFromStack(stack));

        AttributeModifiersComponent component = stack.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
        if(component != AttributeModifiersComponent.DEFAULT) {
            List<AttributeModifiersComponent.Entry> modifiers = component.modifiers();
            List<AttributeModifiersComponent.Entry> appliedModifiers = new ArrayList<>(List.of());
            modifiers.forEach(entry -> {
                if(entry.attribute() == EntityAttributes.ATTACK_SPEED)
                    appliedModifiers.add(entry);
            });
            if (!modifiers.isEmpty()) {
                AttributeModifiersComponent appliedComponent = new AttributeModifiersComponent(appliedModifiers);
                returnStack.set(DataComponentTypes.ATTRIBUTE_MODIFIERS,
                        appliedComponent
                );
            }
        }

        float charge = stack.getOrDefault(DataComponentTypes.MINIMUM_ATTACK_CHARGE, 0).floatValue();
        if(charge != 0) {
            returnStack.set(DataComponentTypes.MINIMUM_ATTACK_CHARGE, charge);
        }

        int maxSize = stack.getOrDefault(DataComponentTypes.MAX_STACK_SIZE, 64);
        returnStack.set(DataComponentTypes.MAX_STACK_SIZE, maxSize);

        return returnStack;
    }

    public static ItemStack fakeStack(ItemStack stack){
        return stack.getOrDefault(ModItemComponents.STACK_TO_FAKE, Items.STICK.getDefaultStack());
    }

    @Override
    public Optional<TooltipData> getTooltipData(ItemStack stack) {
        return super.getTooltipData(fakeStack(stack));
    }

    @Override
    public ItemStack getDefaultStack() {
        return fromItem(Items.STICK);
    }

    @Override
    public boolean shouldShowOperatorBlockWarnings(ItemStack stack, @Nullable PlayerEntity player) {
        return super.shouldShowOperatorBlockWarnings(stack, player);
    }
}
