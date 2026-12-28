package com.min01.minsenchantments.capabilities;

import java.util.HashSet;
import java.util.Set;

import com.min01.minsenchantments.api.EnchantmentData;
import com.min01.minsenchantments.network.MENetwork;
import com.min01.minsenchantments.network.RemoveMEnchantmentPacket;
import com.min01.minsenchantments.network.UpdateMEnchantmentPacket;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.network.PacketDistributor;

public class MEnchantmentCapabilityImpl implements IMEnchantmentCapability
{
	private final Set<EnchantmentData> data = new HashSet<>();
	private Entity entity;
	
	@Override
	public void setEntity(Entity entity)
	{
		this.entity = entity;
	}
	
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

	@Override
	public void addEnchantmentData(EnchantmentData data)
	{
		if(this.data.add(data))
		{
			this.sendUpdatePacket(data);
		}
	}

	@Override
	public void removeEnchantmentData(Enchantment enchantment)
	{
		if(this.data.removeIf(t -> t.instance().enchantment.equals(enchantment)))
		{
			this.sendRemovePacket(enchantment);
		}
	}
	
	@Override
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
	
	@Override
	public boolean hasEnchantmentData(Enchantment enchantment)
	{
		return this.getEnchantmentData(enchantment) != null;
	}
	
	private void sendUpdatePacket(EnchantmentData data)
	{
		if(!this.entity.level.isClientSide)
		{
			MENetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> this.entity), new UpdateMEnchantmentPacket(this.entity.getUUID(), data));
		}
	}
	
	private void sendRemovePacket(Enchantment enchantment)
	{
		if(!this.entity.level.isClientSide)
		{
			MENetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> this.entity), new RemoveMEnchantmentPacket(this.entity.getUUID(), enchantment));
		}
	}
}
