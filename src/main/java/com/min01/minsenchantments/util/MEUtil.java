package com.min01.minsenchantments.util;

import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

import com.min01.minsenchantments.api.EnchantmentData;
import com.min01.minsenchantments.api.IMEnchantment;
import com.min01.minsenchantments.api.context.CooldownContext;
import com.min01.minsenchantments.api.context.SummonContext;
import com.min01.minsenchantments.capabilities.MECapabilities;
import com.min01.minsenchantments.capabilities.MEnchantmentItemCapability;
import com.min01.minsenchantments.mixin.LevelInvoker;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.LogicalSidedProvider;
import net.minecraftforge.fml.LogicalSide;

public class MEUtil 
{
	public static final Set<IMEnchantment> MENCHANTMENTS = new HashSet<>();
	
	public static void getClientLevel(Consumer<Level> consumer)
	{
		LogicalSidedProvider.CLIENTWORLD.get(LogicalSide.CLIENT).filter(ClientLevel.class::isInstance).ifPresent(level -> 
		{
			consumer.accept(level);
		});
	}
	
	public static LevelEntityGetter<Entity> getEntityGetter(Level level)
	{
		return ((LevelInvoker) level).minsenchantments$invoke_getEntities();
	}
	
	public static Entity getEntityByUUID(Level level, UUID uuid)
	{
		LevelEntityGetter<Entity> getter = getEntityGetter(level);
		return getter.get(uuid);
	}
	
	public static void getMEnchantment(Consumer<IMEnchantment> consumer)
	{
		for(IMEnchantment enchantment : MENCHANTMENTS)
		{
			consumer.accept(enchantment);
		}
	}
	
	public static void addEnchantmentData(Entity entity, Enchantment enchantment, CompoundTag tag, int level)
	{
		EnchantmentInstance instance = new EnchantmentInstance(enchantment, level);
		addEnchantmentData(entity, new EnchantmentData(instance, tag));
	}
	
	public static void addEnchantmentData(Entity entity, EnchantmentData data)
	{
		entity.getCapability(MECapabilities.MENCHANTMENT).ifPresent(cap ->
		{
			cap.addEnchantmentData(data);
		});
	}
	
	public static void removeEnchantmentData(Entity entity, Enchantment enchantment)
	{
		entity.getCapability(MECapabilities.MENCHANTMENT).ifPresent(cap ->
		{
			cap.removeEnchantmentData(enchantment);
		});
	}
	
	public static EnchantmentData getEnchantmentData(Entity entity, Enchantment enchantment)
	{
		Optional<MEnchantmentItemCapability> optional = entity.getCapability(MECapabilities.MENCHANTMENT_ITEM).resolve();
    	if(optional.isPresent())
    	{
    		MEnchantmentItemCapability cap = optional.get();
    		return cap.getEnchantmentData(enchantment);
    	}
		return null;
	}
	
	public static boolean hasEnchantmentData(Entity entity, Enchantment enchantment)
	{
		return entity.getCapability(MECapabilities.MENCHANTMENT).map(t -> t.hasEnchantmentData(enchantment)).orElse(false);
	}
	
	public static void addEnchantmentData(Entity entity, ItemStack stack, Enchantment enchantment, CompoundTag tag, int level)
	{
		EnchantmentInstance instance = new EnchantmentInstance(enchantment, level);
		addEnchantmentData(entity, stack, new EnchantmentData(instance, tag));
	}
	
	public static void addEnchantmentData(Entity entity, ItemStack stack, EnchantmentData data)
	{
		stack.getCapability(MECapabilities.MENCHANTMENT_ITEM).ifPresent(cap ->
		{
			cap.addEnchantmentData(entity, data);
		});
	}
	
	public static void removeEnchantmentData(Entity entity, ItemStack stack, Enchantment enchantment)
	{
		stack.getCapability(MECapabilities.MENCHANTMENT_ITEM).ifPresent(cap ->
		{
			cap.removeEnchantmentData(entity, enchantment);
		});
	}
	
	public static EnchantmentData getEnchantmentData(ItemStack stack, Enchantment enchantment)
	{
		Optional<MEnchantmentItemCapability> optional = stack.getCapability(MECapabilities.MENCHANTMENT_ITEM).resolve();
    	if(optional.isPresent())
    	{
    		MEnchantmentItemCapability cap = optional.get();
    		return cap.getEnchantmentData(enchantment);
    	}
		return null;
	}
	
	public static boolean hasEnchantmentData(ItemStack stack, Enchantment enchantment)
	{
		return stack.getCapability(MECapabilities.MENCHANTMENT_ITEM).map(t -> t.hasEnchantmentData(enchantment)).orElse(false);
	}
	
	public static void pushContext(ItemStack stack)
	{
		CooldownContext.push(stack);
		SummonContext.push(stack);
	}
	
	public static void popContext()
	{
		CooldownContext.poll();
		SummonContext.poll();
	}
	
	public static int getSlot(Entity entity, ItemStack stack)
	{
		if(entity instanceof Player player)
		{
			Inventory inventory = player.getInventory();
			return inventory.findSlotMatchingItem(stack);
		}
		return 0;
	}
	
	public static ItemStack getItemStack(LivingEntity entity, ItemStack stack, int slotIndex)
	{
		if(entity instanceof Player player)
		{
			return player.getSlot(slotIndex).get();
		}
		EquipmentSlot slot = LivingEntity.getEquipmentSlotForItem(stack);
	    return entity.getItemBySlot(slot);
	}
	
	public static boolean canHitEntity(Entity target, Projectile projectile)
	{
		if(!target.canBeHitByProjectile())
		{
			return false;
		}
		Entity owner = getOwner(projectile);
		if(owner != null)
		{
			return owner != target && !target.isAlliedTo(owner);
		}
		return true;
	}

	//Projectile#getOwner is only return owner on server side, which cause visual desync sometimes;
	public static Entity getOwner(Projectile projectile)
	{
		UUID ownerUUID = projectile.ownerUUID;
		if(ownerUUID != null)
		{
			return getEntityByUUID(projectile.level, ownerUUID);
		}
		return null;
	}
	
	//copied from MobEffect;
	public static boolean isDurationEffectTickWither(int pDuration, int pAmplifier, int interval)
	{
		int i = interval >> pAmplifier;
		if(i > 0)
		{
			return pDuration % i == 0;
		}
		else 
		{
			return true;
		}
	}
	
	//copied from ExperienceOrb;
	public static int repairPlayerItems(Player player, int repairAmount, int value) 
	{
		Map.Entry<EquipmentSlot, ItemStack> entry = EnchantmentHelper.getRandomItemWith(Enchantments.MENDING, player, ItemStack::isDamaged);
		if(entry != null) 
		{
			ItemStack itemStack = entry.getValue();
			int i = Math.min((int) (value * itemStack.getXpRepairRatio()), itemStack.getDamageValue());
			itemStack.setDamageValue(itemStack.getDamageValue() - i);
			int j = repairAmount - durabilityToXp(i);
			return j > 0 ? repairPlayerItems(player, j, value) : 0;
		}
		else
		{
			return repairAmount;
		}
	}
	
	public static int durabilityToXp(int durability) 
	{
		return durability / 2;
	}
	
	public static Vec3 getRandomPositionAABB(AABB box, RandomSource rand, double radius) 
	{
		double x = Mth.lerp(rand.nextDouble(), box.minX, box.maxX) + (rand.nextDouble() - 0.5) * radius;
		double y = Mth.lerp(rand.nextDouble(), box.minY, box.maxY) + (rand.nextDouble() - 0.5) * radius;
		double z = Mth.lerp(rand.nextDouble(), box.minZ, box.maxZ) + (rand.nextDouble() - 0.5) * radius;
		return new Vec3(x, y, z);
	}
	
	public static Vec3 getVectorToward(Vec3 from, Vec3 to, float speed)
	{
		Vec3 motion = to.subtract(from).normalize();
		return motion.scale(speed);
	}
	
	public static float percent(float baseValue, float percent)
	{
		return baseValue * percent / 100.0F;
	}
}
