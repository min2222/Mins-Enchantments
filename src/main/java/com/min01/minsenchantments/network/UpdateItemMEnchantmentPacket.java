package com.min01.minsenchantments.network;

import java.util.UUID;
import java.util.function.Supplier;

import com.min01.minsenchantments.api.EnchantmentData;
import com.min01.minsenchantments.util.MEUtil;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

public class UpdateItemMEnchantmentPacket 
{
	private final UUID entityUUID;
	private final EnchantmentData data;
    private final ItemStack stack;
    private final int slot;
	
	public UpdateItemMEnchantmentPacket(UUID entityUUID, EnchantmentData data, ItemStack stack, int slot) 
	{
		this.entityUUID = entityUUID;
		this.data = data;
		this.stack = stack;
		this.slot = slot;
	}

	public static UpdateItemMEnchantmentPacket read(FriendlyByteBuf buf)
	{
		return new UpdateItemMEnchantmentPacket(buf.readUUID(), EnchantmentData.read(buf), buf.readItem(), buf.readInt());
	}

	public void write(FriendlyByteBuf buf)
	{
		buf.writeUUID(this.entityUUID);
		this.data.write(buf);
		buf.writeItem(this.stack);
		buf.writeInt(this.slot);
	}
	
	public static boolean handle(UpdateItemMEnchantmentPacket message, Supplier<NetworkEvent.Context> supplier) 
	{
		NetworkEvent.Context ctx = supplier.get();
		ctx.enqueueWork(() ->
		{
			MEUtil.getClientLevel(t -> 
			{
				Entity entity = MEUtil.getEntityByUUID(t, message.entityUUID);
				if(entity instanceof LivingEntity living)
				{
					MEUtil.addEnchantmentData(entity, MEUtil.getItemStack(living, message.stack, message.slot), message.data);
				}
			});
		});
		ctx.setPacketHandled(true);
		return true;
	}
}
