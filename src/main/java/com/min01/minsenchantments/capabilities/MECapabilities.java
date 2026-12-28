package com.min01.minsenchantments.capabilities;

import javax.annotation.Nullable;

import org.jetbrains.annotations.NotNull;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;

public class MECapabilities
{
	public static final Capability<MEnchantmentItemCapability> MENCHANTMENT_ITEM = CapabilityManager.get(new CapabilityToken<>() {});
	public static final Capability<MEnchantmentCapability> MENCHANTMENT = CapabilityManager.get(new CapabilityToken<>() {});
	
	public static void onAttachItemStackCapabilities(AttachCapabilitiesEvent<ItemStack> event)
	{
		event.addCapability(MEnchantmentItemCapability.ID, new ICapabilitySerializable<CompoundTag>()
		{
			private final LazyOptional<MEnchantmentItemCapability> inst = LazyOptional.of(() ->
			{
				MEnchantmentItemCapability cap = new MEnchantmentItemCapability();
				cap.setItemStack(event.getObject());
				return cap;
			});

			@NotNull
			@Override
			public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side)
			{
				return MENCHANTMENT_ITEM.orEmpty(cap, this.inst.cast());
			}

			@Override
			public CompoundTag serializeNBT()
			{
				return this.inst.orElseThrow(NullPointerException::new).serializeNBT();
			}

			@Override
			public void deserializeNBT(CompoundTag nbt)
			{
				this.inst.orElseThrow(NullPointerException::new).deserializeNBT(nbt);
			}
		});
	}
	
	public static void onAttachEntityCapabilities(AttachCapabilitiesEvent<Entity> event)
	{
		event.addCapability(MEnchantmentCapability.ID, new ICapabilitySerializable<CompoundTag>()
		{
			private final LazyOptional<MEnchantmentCapability> inst = LazyOptional.of(() ->
			{
				MEnchantmentCapability cap = new MEnchantmentCapability();
				cap.setEntity(event.getObject());
				return cap;
			});

			@NotNull
			@Override
			public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side)
			{
				return MENCHANTMENT.orEmpty(cap, this.inst.cast());
			}

			@Override
			public CompoundTag serializeNBT()
			{
				return this.inst.orElseThrow(NullPointerException::new).serializeNBT();
			}

			@Override
			public void deserializeNBT(CompoundTag nbt)
			{
				this.inst.orElseThrow(NullPointerException::new).deserializeNBT(nbt);
			}
		});
	}
}
