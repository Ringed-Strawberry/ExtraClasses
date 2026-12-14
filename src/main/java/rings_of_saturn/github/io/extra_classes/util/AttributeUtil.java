package rings_of_saturn.github.io.extra_classes.util;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.util.Identifier;

public class AttributeUtil {

    public static void deactivateModifier(LivingEntity entity, String name){
        entity.getAttributeInstance(EntityAttributes.STEP_HEIGHT).removeModifier(ModConstants.modID(name));
    }

    public static void activateModifier(LivingEntity entity, double value, String name){
        entity.getAttributeInstance(EntityAttributes.STEP_HEIGHT).overwritePersistentModifier(AttributeUtil.addModifier(value, ModConstants.modID(name)));
    }

    public static void deactivateModifier(LivingEntity entity, Identifier id){
        entity.getAttributeInstance(EntityAttributes.STEP_HEIGHT).removeModifier(id);
    }

    public static void activateModifier(LivingEntity entity, double value, Identifier id){
        entity.getAttributeInstance(EntityAttributes.STEP_HEIGHT).overwritePersistentModifier(AttributeUtil.addModifier(value, id));
    }

    public static EntityAttributeModifier setModifier(double value, Identifier id, int baseValue){
        return new EntityAttributeModifier(id, value-baseValue, EntityAttributeModifier.Operation.ADD_VALUE);
    }

    public static EntityAttributeModifier addModifier(double value, Identifier id){
        return new EntityAttributeModifier(id, value, EntityAttributeModifier.Operation.ADD_VALUE);
    }
}
