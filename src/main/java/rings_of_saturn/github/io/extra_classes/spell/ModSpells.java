package rings_of_saturn.github.io.extra_classes.spell;

import net.minecraft.util.Identifier;
import rings_of_saturn.github.io.extra_classes.spell.custom.CooldownDebugSpell;
import rings_of_saturn.github.io.extra_classes.spell.custom.DebugSpell;
import rings_of_saturn.github.io.extra_classes.spell.custom.FakeItemSpell;

import java.util.*;

import static rings_of_saturn.github.io.extra_classes.ExtraClasses.MOD_ID;
import static rings_of_saturn.github.io.extra_classes.util.ModConstants.*;

public class ModSpells {

    private static final Map<Identifier, Spell> SPELLS = new LinkedHashMap<>();

    public static void registerModSpells() {
        register(new DebugSpell(Identifier.of(MOD_ID, DEBUG_SPELL_NAME),
                List.of(Click.RIGHT,Click.LEFT, Click.LEFT), DEBUG_SPELL_MANA_COST));
        register(new CooldownDebugSpell(Identifier.of(MOD_ID, DEBUG_COOLDOWN_SPELL_NAME),
                List.of(Click.LEFT,Click.RIGHT,Click.LEFT), DEBUG_COOLDOWN_SPELL_MANA_COST, DEBUG_COOLDOWN_SPELL_COOLDOWN));
        register(new FakeItemSpell(Identifier.of(MOD_ID, FAKE_ITEM_SPELL_NAME),
                List.of(Click.RIGHT,Click.RIGHT,Click.LEFT), FAKE_ITEM_SPELL_MANA_COST, FAKE_ITEM_SPELL_COOLDOWN));
        register(new GatewayOfBlades(
                Identifier.of(MOD_ID, GATEWAY_OF_BLADES_SPELL_NAME),
                List.of(Click.RIGHT, Click.RIGHT, Click.RIGHT),
                GATEWAY_OF_BLADES_SPELL_MANA_COST,
                GATEWAY_OF_BLADES_SPELL_COOLDOWN,
                GATEWAY_OF_BLADES_PORTALS_LEVEL_1,
                GATEWAY_OF_BLADES_DAMAGE_MULT_LEVEL_1,
                List.of(ThrownWeaponType.SWORD, ThrownWeaponType.TRIDENT),
                GATEWAY_OF_BLADES_AREA_RADIUS_LEVEL_1,
                GATEWAY_OF_BLADES_PORTAL_DISTANCE_LEVEL_1,
                GATEWAY_OF_BLADES_PORTAL_SHOTS_MIN_LEVEL_1,
                GATEWAY_OF_BLADES_PORTAL_SHOTS_MAX_LEVEL_1));

    }

    public static void register(Spell spell) {
        SPELLS.put(spell.getId(), spell);
    }

    public static Optional<Spell> get(Identifier id) {
        return Optional.ofNullable(SPELLS.get(id));
    }

    public static List<Spell> getByIds(Collection<Identifier> ids) {
        List<Spell> spells = new ArrayList<>();
        for (Identifier id : ids) {
            Spell spell = SPELLS.get(id);
            if (spell != null) {
                spells.add(spell);
            }
        }
        return spells;
    }

    public static boolean anyStartsWith(List<Spell> spells, List<Click> buffer) {
        for (Spell spell : spells) {
            List<Click> inputs = spell.getInputs();
            if (inputs.size() >= buffer.size()
                    && inputs.subList(0, buffer.size()).equals(buffer)) {
                return true;
            }
        }
        return false;
    }

    public static Optional<Spell> findComplete(List<Spell> spells, List<Click> buffer) {
        for (Spell spell : spells) {
            if (spell.getInputs().equals(buffer)) {
                return Optional.of(spell);
            }
        }
        return Optional.empty();
    }
}
