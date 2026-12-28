package com.min01.minsenchantments.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.min01.minsenchantments.api.context.SummonContext;
import com.min01.minsenchantments.util.MEUtil;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

@Mixin(ServerLevel.class)
public class MixinServerLevel
{
	@WrapMethod(method = "addFreshEntity")
	private boolean minsenchantments$addFreshEntity(Entity pEntity, Operation<Boolean> original)
	{
		SummonContext.peek().ifPresent(ctx -> 
		{
			Enchantment enchantment = ctx.enchantment();
			ItemStack stack = ctx.stack();
			if(enchantment != null)
			{
				MEUtil.addEnchantmentData(pEntity, enchantment, new CompoundTag(), stack.getEnchantmentLevel(enchantment));
			}
		});
		return original.call(pEntity);
	}
}
