package com.lord.op_wow_mod_port;

import com.google.common.collect.Multimap;
import com.google.common.collect.HashMultimap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

final class LegendarySword extends ItemSword {
    private final double legacyDamage;

    private final boolean areaAttack;
    private final boolean trueDamage;

    LegendarySword(ToolMaterial material, float damage, boolean unbreakable, boolean areaAttack) {
        super(material);
        legacyDamage = 4F + damage;
        this.areaAttack = areaAttack;
        this.trueDamage = unbreakable;
        setMaxDamage(unbreakable ? 0 : PortConfig.weaponDurability);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity target) {
        if (!trueDamage) return super.onLeftClickEntity(stack, player, target);
        if (player.world.isRemote) return true;
        if (player.isSpectator() || target == player || !target.isEntityAlive() || !target.canBeAttackedWithItem()) return true;
        if (target instanceof EntityPlayer && !player.canAttackPlayer((EntityPlayer) target)) return true;
        if (player.getCooledAttackStrength(0.5F) < 0.99F) return true;
        if (target.hitByEntity(player)) return true;
        player.resetCooldown();
        float amount = (float) Math.min(Float.MAX_VALUE, legacyDamage + player.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getBaseValue());
        if (amount <= 0F) return true;
        DamageSource source = DamageSource.causePlayerDamage(player).setDamageBypassesArmor().setDamageIsAbsolute();
        if (target instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase) target;
            float absorption = living.getAbsorptionAmount();
            int previousResistance = living.hurtResistantTime;
            living.setAbsorptionAmount(0F);
            living.hurtResistantTime = 0;
            boolean accepted = false;
            try {
                accepted = living.attackEntityFrom(source, amount);
            } finally {
                if (!accepted) living.hurtResistantTime = previousResistance;
                if (living.isEntityAlive()) living.setAbsorptionAmount(Math.max(absorption, living.getAbsorptionAmount()));
            }
        } else {
            target.attackEntityFrom(source, amount);
        }
        return true;
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        if (areaAttack && !attacker.world.isRemote && attacker instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) attacker;
            double x = target.posX, y = target.posY, z = target.posZ;
            AxisAlignedBB area = new AxisAlignedBB(x - 4.5D, y - 2.5D, z - 4.5D,
                    x + 4.5D, y + 2.5D, z + 4.5D);
            float damage = (float) player.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
            for (EntityLivingBase other : player.world.getEntitiesWithinAABB(EntityLivingBase.class, area)) {
                if (other == player || other == target || !other.isEntityAlive() || player.isOnSameTeam(other)) continue;
                if (Math.abs(other.posX - x) > 4.5D || Math.abs(other.posY - y) > 2.5D || Math.abs(other.posZ - z) > 4.5D) continue;
                if (other instanceof EntityPlayer && !player.canAttackPlayer((EntityPlayer) other)) continue;
                other.attackEntityFrom(DamageSource.causePlayerDamage(player), damage);
            }
        }
        return super.hitEntity(stack, target, attacker);
    }

    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
        Multimap<String, AttributeModifier> modifiers = HashMultimap.create(super.getAttributeModifiers(slot, stack));
        if (slot == EntityEquipmentSlot.MAINHAND) {
            String damage = SharedMonsterAttributes.ATTACK_DAMAGE.getName();
            modifiers.removeAll(damage);
            modifiers.put(damage, new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Weapon modifier", legacyDamage, 0));
            String speed = SharedMonsterAttributes.ATTACK_SPEED.getName();
            modifiers.removeAll(speed);
            modifiers.put(speed, new AttributeModifier(ATTACK_SPEED_MODIFIER, "Weapon modifier", PortConfig.attackSpeed - 4D, 0));
        }
        return modifiers;
    }
}
