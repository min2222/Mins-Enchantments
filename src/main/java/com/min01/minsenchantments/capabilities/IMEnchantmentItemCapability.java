package com.min01.minsenchantments.capabilities;

import com.min01.minsenchantments.MinsEnchantments;
import com.min01.minsenchantments.api.EnchantmentData;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.util.INBTSerializable;

@AutoRegisterCapability
public interface IMEnchantmentItemCapability extends INBTSerializable<CompoundTag>
{
	ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(MinsEnchantments.MODID, "menchantment_item");

	void setItemStack(ItemStack stack);
	
	void addEnchantmentData(Entity entity, EnchantmentData data);
	
	void removeEnchantmentData(Entity entity, Enchantment enchantment);
	
	boolean hasEnchantmentData(Enchantment enchantment);
	
	EnchantmentData getEnchantmentData(Enchantment enchantment);
}
