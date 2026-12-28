package com.min01.minsenchantments.network;

import java.util.UUID;
import java.util.function.Supplier;

import com.min01.minsenchantments.util.MEUtil;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;

public class RemoveItemMEnchantmentPacket 
{
	private final UUID entityUUID;
	private final Enchantment enchantment;
    private final ItemStack stack;
    private final int slot;
	
	public RemoveItemMEnchantmentPacket(UUID entityUUID, Enchantment enchantment, ItemStack stack, int slot) 
	{
		this.entityUUID = entityUUID;
		this.enchantment = enchantment;
		this.stack = stack;
		this.slot = slot;
	}

	public static RemoveItemMEnchantmentPacket read(FriendlyByteBuf buf)
	{
		return new RemoveItemMEnchantmentPacket(buf.readUUID(), ForgeRegistries.ENCHANTMENTS.getValue(buf.readResourceLocation()), buf.readItem(), buf.readInt());
	}

	public void write(FriendlyByteBuf buf)
	{
		buf.writeUUID(this.entityUUID);
		buf.writeResourceLocation(ForgeRegistries.ENCHANTMENTS.getKey(this.enchantment));
		buf.writeItem(this.stack);
		buf.writeInt(this.slot);
	}
	
	public static boolean handle(RemoveItemMEnchantmentPacket message, Supplier<NetworkEvent.Context> supplier) 
	{
		NetworkEvent.Context ctx = supplier.get();
		ctx.enqueueWork(() ->
		{
			MEUtil.getClientLevel(t -> 
			{
				Entity entity = MEUtil.getEntityByUUID(t, message.entityUUID);
				if(entity instanceof LivingEntity living)
				{
					MEUtil.removeEnchantmentData(entity, MEUtil.getItemStack(living, message.stack, message.slot), message.enchantment);
				}
			});
		});
		ctx.setPacketHandled(true);
		return true;
	}
}
