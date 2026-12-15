package rings_of_saturn.github.io.extra_classes.entity.components.types;

import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.Identifier;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.ServerTickingComponent;
import rings_of_saturn.github.io.extra_classes.components.types.IntIdentifierMapComponent;
import rings_of_saturn.github.io.extra_classes.entity.components.ModEntityComponents;

import java.util.LinkedHashMap;
import java.util.Map;

public class CooldownComponent implements IntIdentifierMapComponent, AutoSyncedComponent, ServerTickingComponent {
    private LinkedHashMap<Identifier, Integer> value = LinkedHashMap.newLinkedHashMap(0);
    private final Object provider;

    public CooldownComponent(Object provider) {
        this.provider = provider;
    }

    @Override
    public LinkedHashMap<Identifier, Integer> getValue() {
        return this.value;
    }

    @Override
    public void setValue(LinkedHashMap<Identifier, Integer> value) {
        this.value = value;
        ModEntityComponents.COOLDOWNS.sync(this.provider);
    }

    @Override
    public void serverTick() {
        boolean changed = false;
        for (Map.Entry<Identifier, Integer> entry : this.value.entrySet()) {
            int remaining = entry.getValue();
            if (remaining > 0) {
                entry.setValue(remaining - 1);
                changed = true;
            }
        }
        if (changed) {
            ModEntityComponents.COOLDOWNS.sync(this.provider);
        }
    }


    @Override
    public void readData(ReadView readView) {
        this.value.clear();
        int length = readView.getInt("list_length", 0);
        for (int i = 0; i < length; i++) {
            String key = readView.getString("key" + i, "");
            if (!key.isEmpty()) {
                this.value.put(Identifier.of(key), readView.getInt("value" + i, 0));
            }
        }
    }


    @Override
    public void writeData(WriteView writeView) {
        writeView.putInt("list_length", this.value.size());
        int i = 0;
        for (Map.Entry<Identifier, Integer> entry : this.value.entrySet()) {
            writeView.putString("key" + i, entry.getKey().toString());
            writeView.putInt("value" + i, entry.getValue());
            i = i + 1;
        }
    }

    public boolean isOnCooldown(Identifier spellId) {
        Integer remaining = this.value.get(spellId);
        if (remaining != null) {
            return remaining > 0;
        }
        return false;
    }

}
