package rings_of_saturn.github.io.extra_classes.spell;

import net.minecraft.util.Identifier;

import static rings_of_saturn.github.io.extra_classes.ExtraClasses.MOD_ID;

public enum ThrownWeaponType {
    SWORD(0, "thrown_sword", 6.0f,1.5f,100,2, ThrownWeaponPower.NONE),
    AXE(1, "thrown_axe", 10.0f,0.5f,50, 2,ThrownWeaponPower.BURNING),
    TRIDENT(2, "thrown_trident", 3.0f,2.5f,150,2, ThrownWeaponPower.POISON),
    SPEAR(3, "thrown_spear", 8.0f,1.0f,200,2, ThrownWeaponPower.SLOWING);

    private final byte id;
    private final String name;
    private final float damage;
    private final float speed;
    private final int lifetime;
    private final int damageStart;
    private final ThrownWeaponPower power;

    ThrownWeaponType(int id, String name, float damage, float speed, int lifetime,int damageStart, ThrownWeaponPower power) {
        this.id = (byte) id;
        this.name = name;
        this.damage = damage;
        this.speed = speed;
        this.lifetime = lifetime;
        this.damageStart = damageStart;
        this.power = power;
    }

    public byte getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public float getDamage() {
        return damage;
    }

    public int getDamageStart() {
        return damageStart;
    }

    public float getSpeed() {
        return speed;
    }

    public ThrownWeaponPower getPower() {
        return power;
    }

    public int getLifetime() {
        return lifetime;
    }

    public static ThrownWeaponType getById(byte id) {
        for (ThrownWeaponType type : values()) {
            if (type.id == id) {
                return type;
            }
        }
        return SWORD;
    }
}
