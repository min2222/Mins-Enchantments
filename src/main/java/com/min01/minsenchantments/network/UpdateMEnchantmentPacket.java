package com.min01.minsenchantments.network;

import java.util.UUID;
import java.util.function.Supplier;

import com.min01.minsenchantments.api.EnchantmentData;
import com.min01.minsenchantments.util.MEUtil;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

public class UpdateMEnchantmentPacket 
{
	private final UUID entityUUID;
	private final EnchantmentData data;
	
	public UpdateMEnchantmentPacket(UUID entityUUID, EnchantmentData data) 
	{
		this.entityUUID = entityUUID;
		this.data = data;
	}

	public static UpdateMEnchantmentPacket read(FriendlyByteBuf buf)
	{
		return new UpdateMEnchantmentPacket(buf.readUUID(), EnchantmentData.read(buf));
	}

	public void write(FriendlyByteBuf buf)
	{
		buf.writeUUID(this.entityUUID);
		this.data.write(buf);
	}
	
	public static boolean handle(UpdateMEnchantmentPacket message, Supplier<NetworkEvent.Context> supplier) 
	{
		NetworkEvent.Context ctx = supplier.get();
		ctx.enqueueWork(() ->
		{
			MEUtil.getClientLevel(t -> 
			{
				Entity entity = MEUtil.getEntityByUUID(t, message.entityUUID);
				MEUtil.addEnchantmentData(entity, message.data);
			});
		});
		ctx.setPacketHandled(true);
		return true;
	}
}
