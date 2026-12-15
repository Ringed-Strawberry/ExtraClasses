package rings_of_saturn.github.io.extra_classes.spell.custom;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import rings_of_saturn.github.io.extra_classes.spell.Click;
import rings_of_saturn.github.io.extra_classes.spell.Spell;

import java.util.List;

public class FakeItemSpell extends Spell {

    public FakeItemSpell(Identifier id, List<Click> inputs, int manaCost, int cooldown) {
        super(id, inputs, manaCost, cooldown);
    }

    @Override
    public void cast(ServerPlayerEntity caster) {

        super.cast(caster);
    }
}
