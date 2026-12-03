package com.lord.op_wow_mod_port;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

final class LegendaryArmor extends ItemArmor {
    private static final UUID[] TOUGHNESS_IDS = {
            UUID.fromString("62ad731f-71c1-48df-8f4f-2f738063e082"),
            UUID.fromString("62ad731f-71c1-48df-8f4f-2f738063e083"),
            UUID.fromString("62ad731f-71c1-48df-8f4f-2f738063e084"),
            UUID.fromString("62ad731f-71c1-48df-8f4f-2f738063e085")
    };
    final int rawProtection;
    private final EntityEquipmentSlot slot;

    LegendaryArmor(ArmorMaterial material, EntityEquipmentSlot slot, int rawProtection) {
        super(material, 0, slot);
        this.slot = slot;
        this.rawProtection = rawProtection;
    }

    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot equipmentSlot, ItemStack stack) {
        Multimap<String, AttributeModifier> modifiers = HashMultimap.create(super.getAttributeModifiers(equipmentSlot, stack));
        if (equipmentSlot == slot) {
            String toughness = SharedMonsterAttributes.ARMOR_TOUGHNESS.getName();
            modifiers.removeAll(toughness);
            modifiers.put(toughness, new AttributeModifier(TOUGHNESS_IDS[slot.getIndex()], "Armor toughness", getRawToughness(), 0));
        }
        return modifiers;
    }

    private double getRawToughness() {
        switch (slot) {
            case HEAD: return 27450000D;
            case CHEST: return 71280000D;
            case LEGS: return 54630000D;
            case FEET: return 19870000D;
            default: return 0D;
        }
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EntityEquipmentSlot slot, String type) {
        return OpWowModPort.ID + ":textures/armor/tutorial_" + (this.slot == EntityEquipmentSlot.LEGS ? 2 : 1) + ".png";
    }
}
