package com.min01.minsenchantments.capabilities;

import java.util.HashSet;
import java.util.Set;

import com.min01.minsenchantments.MinsEnchantments;
import com.min01.minsenchantments.api.EnchantmentData;
import com.min01.minsenchantments.network.MENetwork;
import com.min01.minsenchantments.network.RemoveItemMEnchantmentPacket;
import com.min01.minsenchantments.network.UpdateItemMEnchantmentPacket;
import com.min01.minsenchantments.util.MEUtil;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.network.PacketDistributor;

@AutoRegisterCapability
public class MEnchantmentItemCapability implements INBTSerializable<CompoundTag>
{
	public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(MinsEnchantments.MODID, "menchantment_item");
	
	private final Set<EnchantmentData> data = new HashSet<>();
	private ItemStack stack;
	
	@Override
	public CompoundTag serializeNBT() 
	{
		CompoundTag nbt = new CompoundTag();
		ListTag list = new ListTag();
		for(EnchantmentData data : this.data)
		{
			list.add(data.write());
		}
		nbt.put("EnchantmentData", list);
		return nbt;
	}

	@Override
	public void deserializeNBT(CompoundTag nbt)
	{
		ListTag list = nbt.getList("EnchantmentData", Tag.TAG_COMPOUND);
		for(int i = 0; i < list.size(); i++)
		{
			CompoundTag tag = list.getCompound(i);
			this.data.add(EnchantmentData.read(tag));
		}
	}

	public void setItemStack(ItemStack stack)
	{
		this.stack = stack;
	}
	
	public void addEnchantmentData(Entity entity, EnchantmentData data)
	{
		if(this.data.add(data))
		{
			this.sendUpdatePacket(entity, data);
		}
	}

	public void removeEnchantmentData(Entity entity, Enchantment enchantment)
	{
		if(this.data.removeIf(t -> t.instance().enchantment.equals(enchantment)))
		{
			this.sendRemovePacket(entity, enchantment);
		}
	}
	
	public EnchantmentData getEnchantmentData(Enchantment enchantment)
	{
		for(EnchantmentData data : this.data)
		{
			if(data.instance().enchantment.equals(enchantment))
			{
				return data;
			}
		}
		return null;
	}
	
	public boolean hasEnchantmentData(Enchantment enchantment)
	{
		return this.getEnchantmentData(enchantment) != null;
	}
	
	private void sendUpdatePacket(Entity entity, EnchantmentData data)
	{
		if(!entity.level.isClientSide)
		{
			MENetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), new UpdateItemMEnchantmentPacket(entity.getUUID(), data, this.stack, MEUtil.getSlot(entity, this.stack)));
		}
	}
	
	private void sendRemovePacket(Entity entity, Enchantment enchantment)
	{
		if(!entity.level.isClientSide)
		{
			MENetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), new RemoveItemMEnchantmentPacket(entity.getUUID(), enchantment, this.stack, MEUtil.getSlot(entity, this.stack)));
		}
	}
}
