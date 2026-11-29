package com.lord.op_wow_mod_port;

import com.google.common.collect.Multimap;
import com.google.common.collect.HashMultimap;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

final class LegendarySword extends ItemSword {
    private final double legacyDamage;

    LegendarySword(ToolMaterial material, float damage) {
        super(material);
        legacyDamage = 4F + damage;
        setMaxDamage(PortConfig.weaponDurability);
    }

    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
        Multimap<String, AttributeModifier> modifiers = HashMultimap.create(super.getAttributeModifiers(slot, stack));
        if (slot == EntityEquipmentSlot.MAINHAND) {
            String damage = SharedMonsterAttributes.ATTACK_DAMAGE.getName();
            modifiers.removeAll(damage);
            modifiers.put(damage, new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Weapon modifier", legacyDamage, 0));
            if (PortConfig.classicSwing) {
                String speed = SharedMonsterAttributes.ATTACK_SPEED.getName();
                modifiers.removeAll(speed);
                modifiers.put(speed, new AttributeModifier(ATTACK_SPEED_MODIFIER, "Weapon modifier", 1020D, 0));
            }
        }
        return modifiers;
    }
}
