package com.lord.op_wow_mod_port;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod.EventBusSubscriber(modid = OpWowModPort.ID)
public final class ArmorProtection {
    private static final String FLIGHT_GRANTED = "op_wow_mod_port.flightGranted";

    private ArmorProtection() {}

    static boolean hasFullSet(EntityPlayer player) {
        return Content.helmet != null && Content.chestplate != null && Content.leggings != null && Content.boots != null
                && player.getItemStackFromSlot(EntityEquipmentSlot.HEAD).getItem() == Content.helmet
                && player.getItemStackFromSlot(EntityEquipmentSlot.CHEST).getItem() == Content.chestplate
                && player.getItemStackFromSlot(EntityEquipmentSlot.LEGS).getItem() == Content.leggings
                && player.getItemStackFromSlot(EntityEquipmentSlot.FEET).getItem() == Content.boots;
    }

    private static boolean immortal(EntityLivingBase entity) {
        return entity instanceof EntityPlayer && hasFullSet((EntityPlayer) entity);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void attack(LivingAttackEvent event) {
        if (immortal(event.getEntityLiving())) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void protect(LivingHurtEvent event) {
        if (immortal(event.getEntityLiving())) {
            event.setCanceled(true);
            return;
        }
        if (!PortConfig.legacyArmor || event.getSource().isUnblockable()) return;
        long raw = 0;
        for (ItemStack stack : event.getEntityLiving().getArmorInventoryList()) {
            if (stack.getItem() instanceof LegendaryArmor) {
                raw += ((LegendaryArmor) stack.getItem()).rawProtection;
            }
        }
        if (raw >= 25) event.setAmount(0F);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void damage(LivingDamageEvent event) {
        if (immortal(event.getEntityLiving())) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void death(LivingDeathEvent event) {
        if (immortal(event.getEntityLiving())) {
            event.setCanceled(true);
            EntityLivingBase entity = event.getEntityLiving();
            entity.setHealth(entity.getMaxHealth());
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (event.phase != TickEvent.Phase.END || player.world.isRemote) return;
        NBTTagCompound data = player.getEntityData();
        boolean fullSet = hasFullSet(player);
        boolean nativeFlight = player.capabilities.isCreativeMode || player.isSpectator();
        boolean changed = false;
        if (fullSet) {
            if (player.getHealth() < player.getMaxHealth()) player.setHealth(player.getMaxHealth());
            player.fallDistance = 0F;
            if (!nativeFlight && !player.capabilities.allowFlying) {
                data.setBoolean(FLIGHT_GRANTED, true);
                player.capabilities.allowFlying = true;
                changed = true;
            }
        } else if (data.getBoolean(FLIGHT_GRANTED)) {
            data.removeTag(FLIGHT_GRANTED);
            if (!nativeFlight) {
                player.capabilities.allowFlying = false;
                player.capabilities.isFlying = false;
                changed = true;
            }
        }
        if (changed) player.sendPlayerAbilities();
    }
}
