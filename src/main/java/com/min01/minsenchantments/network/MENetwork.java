package com.min01.minsenchantments.network;


import com.min01.minsenchantments.MinsEnchantments;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class MENetwork 
{
	private static final String PROTOCOL_VERSION = "1";
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(ResourceLocation.fromNamespaceAndPath(MinsEnchantments.MODID, "main"), () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);
	
	public static void registerMessages()
	{
		int id = 0;
		CHANNEL.registerMessage(id++, UpdateMEnchantmentPacket.class, UpdateMEnchantmentPacket::write, UpdateMEnchantmentPacket::read, UpdateMEnchantmentPacket::handle);
		CHANNEL.registerMessage(id++, RemoveMEnchantmentPacket.class, RemoveMEnchantmentPacket::write, RemoveMEnchantmentPacket::read, RemoveMEnchantmentPacket::handle);
		CHANNEL.registerMessage(id++, UpdateItemMEnchantmentPacket.class, UpdateItemMEnchantmentPacket::write, UpdateItemMEnchantmentPacket::read, UpdateItemMEnchantmentPacket::handle);
		CHANNEL.registerMessage(id++, RemoveItemMEnchantmentPacket.class, RemoveItemMEnchantmentPacket::write, RemoveItemMEnchantmentPacket::read, RemoveItemMEnchantmentPacket::handle);
	}
}
