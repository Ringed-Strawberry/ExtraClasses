package rings_of_saturn.github.io.extra_classes.util;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import rings_of_saturn.github.io.extra_classes.entity.components.ModEntityComponents;
import rings_of_saturn.github.io.extra_classes.spell.Spell;

import java.util.LinkedHashMap;

public class CooldownsUtil {
    public static boolean isCooldownFinished(Spell spell, PlayerEntity player){
        if(spell.getCooldown() != 0)
            return isCooldownFinished(spell.getId(), player);
        else
            return true;
    }

    public static boolean isCooldownFinished(Identifier spell, PlayerEntity player) {
        Integer remaining = getPlayerCooldowns(player).get(spell);
        if (remaining == null) {
            return true;
        }
        return remaining <= 0;
    }

    public static void setCooldown(Identifier spell, PlayerEntity player, int amount) {
        getPlayerCooldowns(player).put(spell, amount);
        ModEntityComponents.COOLDOWNS.sync(player);
    }

    public static void resetCooldown(Spell spell, PlayerEntity player) {
        setCooldown(spell.getId(), player, spell.getCooldown());
    }

    private static LinkedHashMap<Identifier, Integer> getPlayerCooldowns(PlayerEntity player) {
        if (ModEntityComponents.COOLDOWNS.get(player).getValue() == null) {
            ModEntityComponents.COOLDOWNS.get(player).setValue(LinkedHashMap.newLinkedHashMap(0));
        }
        return ModEntityComponents.COOLDOWNS.get(player).getValue();
    }


}
