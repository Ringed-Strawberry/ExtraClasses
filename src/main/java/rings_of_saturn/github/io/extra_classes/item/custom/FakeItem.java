package rings_of_saturn.github.io.extra_classes.item.custom;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jspecify.annotations.Nullable;
import rings_of_saturn.github.io.extra_classes.item.ModItems;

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
        returnStack.set(DataComponentTypes.ITEM_MODEL, idFromStack(item.getDefaultStack()));
        returnStack.set(DataComponentTypes.ITEM_NAME, nameFromStack(item.getDefaultStack()));
        return returnStack;
    }

    public static ItemStack fromStack(ItemStack stack) {
        ItemStack returnStack = new ItemStack(ModItems.FAKE_ITEM);
        returnStack.set(DataComponentTypes.ITEM_MODEL, idFromStack(stack));
        returnStack.set(DataComponentTypes.ITEM_NAME, nameFromStack(stack));
        return returnStack;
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
