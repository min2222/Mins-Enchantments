package com.min01.minsenchantments.network;

import java.util.UUID;
import java.util.function.Supplier;

import com.min01.minsenchantments.util.MEUtil;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;

public class RemoveMEnchantmentPacket 
{
	private final UUID entityUUID;
	private final Enchantment enchantment;
	
	public RemoveMEnchantmentPacket(UUID entityUUID, Enchantment enchantment) 
	{
		this.entityUUID = entityUUID;
		this.enchantment = enchantment;
	}

	public static RemoveMEnchantmentPacket read(FriendlyByteBuf buf)
	{
		return new RemoveMEnchantmentPacket(buf.readUUID(), ForgeRegistries.ENCHANTMENTS.getValue(buf.readResourceLocation()));
	}

	public void write(FriendlyByteBuf buf)
	{
		buf.writeUUID(this.entityUUID);
		buf.writeResourceLocation(ForgeRegistries.ENCHANTMENTS.getKey(this.enchantment));
	}
	
	public static boolean handle(RemoveMEnchantmentPacket message, Supplier<NetworkEvent.Context> supplier) 
	{
		NetworkEvent.Context ctx = supplier.get();
		ctx.enqueueWork(() ->
		{
			MEUtil.getClientLevel(t -> 
			{
				Entity entity = MEUtil.getEntityByUUID(t, message.entityUUID);
				MEUtil.removeEnchantmentData(entity, message.enchantment);
			});
		});
		ctx.setPacketHandled(true);
		return true;
	}
}
