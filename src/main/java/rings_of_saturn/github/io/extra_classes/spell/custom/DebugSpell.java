package rings_of_saturn.github.io.extra_classes.spell.custom;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import rings_of_saturn.github.io.extra_classes.spell.Click;
import rings_of_saturn.github.io.extra_classes.spell.Spell;

import java.util.List;

public class DebugSpell extends Spell {
    public DebugSpell(Identifier id, List<Click> inputs, int manaCost) {
        super(id, inputs, manaCost);
    }

    @Override
    public void cast(ServerPlayerEntity caster) {
        super.cast(caster);
        caster.sendMessage(Text.literal("Fuck you Minecraft"), false);
    }
}
