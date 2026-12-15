package rings_of_saturn.github.io.extra_classes.util;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;

import java.util.List;

public class ItemDataUtil {
    public static List<Text> itemToStrings(ItemStack stack, PlayerEntity player, TooltipType type){
        return stack.getTooltip(Item.TooltipContext.DEFAULT, player, type);
    }
}
