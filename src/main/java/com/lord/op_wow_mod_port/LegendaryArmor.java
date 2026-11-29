package com.lord.op_wow_mod_port;

import net.minecraft.entity.Entity;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

final class LegendaryArmor extends ItemArmor {
    final int rawProtection;
    private final EntityEquipmentSlot slot;

    LegendaryArmor(ArmorMaterial material, EntityEquipmentSlot slot, int rawProtection) {
        super(material, 0, slot);
        this.slot = slot;
        this.rawProtection = rawProtection;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EntityEquipmentSlot slot, String type) {
        return OpWowModPort.ID + ":textures/armor/tutorial_" + (this.slot == EntityEquipmentSlot.LEGS ? 2 : 1) + ".png";
    }
}
