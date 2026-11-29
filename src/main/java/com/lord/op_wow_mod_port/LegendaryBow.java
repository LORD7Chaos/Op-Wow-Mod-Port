package com.lord.op_wow_mod_port;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemArrow;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

final class LegendaryBow extends ItemBow {
    LegendaryBow() {
        setMaxStackSize(1);
        setMaxDamage(Math.max(0, PortConfig.bowDurability));
        setFull3D();
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityLivingBase living, int timeLeft) {
        if (!(living instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) living;
        boolean freeShot = player.capabilities.isCreativeMode
                || EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, stack) > 0;
        ItemStack ammo = findAmmo(player);
        int charge = ForgeEventFactory.onArrowLoose(stack, world, player, 20, !ammo.isEmpty() || freeShot);
        if (charge < 0 || (ammo.isEmpty() && !freeShot)) return;
        if (ammo.isEmpty()) ammo = new ItemStack(Items.ARROW);
        ItemArrow arrowItem = ammo.getItem() instanceof ItemArrow ? (ItemArrow) ammo.getItem() : (ItemArrow) Items.ARROW;
        boolean infinite = player.capabilities.isCreativeMode || arrowItem.isInfinite(ammo, stack, player);
        if (world.isRemote) return;

        EntityArrow arrow = arrowItem.createArrow(world, ammo, player);
        Vec3d aim = player.getLookVec();
        arrow.setPosition(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        arrow.shoot(aim.x, aim.y, aim.z, PortConfig.bowArrowSpeed, 0F);
        arrow.setNoGravity(true);
        arrow.setIsCritical(true);
        int power = EnchantmentHelper.getEnchantmentLevel(Enchantments.POWER, stack);
        if (power > 0) arrow.setDamage(arrow.getDamage() + power * 0.5D + 0.5D);
        int punch = EnchantmentHelper.getEnchantmentLevel(Enchantments.PUNCH, stack);
        if (punch > 0) arrow.setKnockbackStrength(punch);
        if (EnchantmentHelper.getEnchantmentLevel(Enchantments.FLAME, stack) > 0) arrow.setFire(100);
        if (infinite) arrow.pickupStatus = EntityArrow.PickupStatus.CREATIVE_ONLY;
        if (!world.spawnEntity(arrow)) return;
        if (stack.getMaxDamage() > 0) stack.damageItem(1, player);
        if (!infinite) {
            ammo.shrink(1);
            if (ammo.isEmpty()) player.inventory.deleteStack(ammo);
        }
        world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_ARROW_SHOOT,
                SoundCategory.PLAYERS, 1F, 1F / (itemRand.nextFloat() * 0.4F + 1.2F) + 0.5F);
        player.addStat(StatList.getObjectUseStats(this));
    }
}
