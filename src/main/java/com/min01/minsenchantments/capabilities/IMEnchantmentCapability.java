package com.min01.minsenchantments.capabilities;

import com.min01.minsenchantments.MinsEnchantments;
import com.min01.minsenchantments.api.EnchantmentData;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.util.INBTSerializable;

@AutoRegisterCapability
public interface IMEnchantmentCapability extends INBTSerializable<CompoundTag>
{
	ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(MinsEnchantments.MODID, "menchantment");

	void setEntity(Entity entity);
	
	void addEnchantmentData(EnchantmentData data);
	
	void removeEnchantmentData(Enchantment enchantment);
	
	boolean hasEnchantmentData(Enchantment enchantment);
	
	EnchantmentData getEnchantmentData(Enchantment enchantment);
}
