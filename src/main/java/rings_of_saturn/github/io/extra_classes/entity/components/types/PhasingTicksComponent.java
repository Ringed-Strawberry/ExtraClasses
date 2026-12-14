package rings_of_saturn.github.io.extra_classes.entity.components.types;

import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import rings_of_saturn.github.io.extra_classes.components.types.IntComponent;
import rings_of_saturn.github.io.extra_classes.entity.components.ModEntityComponents;

public class PhasingTicksComponent implements IntComponent, AutoSyncedComponent {
    private int value = 0;
    private final Object provider;
    public PhasingTicksComponent(Object provider) {
        this.provider = provider;
    }

    @Override
    public int getValue() {
        return this.value;
    }

    @Override
    public void setValue(int value) {
        this.value = Math.max(value, 0);
        ModEntityComponents.SHOULD_PHASE.sync(this.provider);
    }

    @Override
    public void readData(ReadView readView) {
        this.value = readView.getInt("value", 0);
    }

    @Override
    public void writeData(WriteView writeView) {
        writeView.putInt("value", this.value);
    }
}
