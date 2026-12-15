package rings_of_saturn.github.io.extra_classes.item;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import ringed_strawberry.github.io.spacelib.item.ItemGen;
import rings_of_saturn.github.io.extra_classes.item.component.ModItemComponents;
import rings_of_saturn.github.io.extra_classes.item.custom.FakeItem;
import rings_of_saturn.github.io.extra_classes.item.custom.PhaserItem;
import rings_of_saturn.github.io.extra_classes.item.custom.WandItem;
import rings_of_saturn.github.io.extra_classes.util.ModConstants;

import java.util.List;

import static rings_of_saturn.github.io.extra_classes.ExtraClasses.MOD_ID;
import static rings_of_saturn.github.io.extra_classes.util.ModConstants.*;

public class ModItems {

    public static final Item WAND = ItemGen.createItem(Identifier.of(MOD_ID, WAND_ITEM_NAME),
            WandItem::new, new Item.Settings().component(ModItemComponents.WAND_SPELLS,
                            List.of(ModConstants.modID(DEBUG_SPELL_NAME),
                                    ModConstants.modID(DEBUG_COOLDOWN_SPELL_NAME),
                                    ModConstants.modID(GATEWAY_OF_BLADES_SPELL_NAME)
                            ))
                    .component(ModItemComponents.REQUIRED_CLASS, END_WIZARD_ID)
    );

    public static final Item FAKE_ITEM = ItemGen.createItem(Identifier.of(MOD_ID, FAKE_ITEM_NAME),
            FakeItem::new, new Item.Settings()
                    .component(DataComponentTypes.ITEM_MODEL,
                            Identifier.ofVanilla("stick"))
    );

    public static final Item PHASER = ItemGen.createItem(modID(PHASER_ITEM_NAME), PhaserItem::new,
            new Item.Settings().maxCount(1)
                    .component(ModItemComponents.REQUIRED_CLASS, EYE_WARLOCK_ID));

    public static void registerModItems() {

    }
}