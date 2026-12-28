package com.min01.minsenchantments.api.context;

import java.util.Deque;
import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedDeque;

import com.min01.minsenchantments.enchantment.MEnchantments;

import net.minecraft.world.item.ItemStack;

public class CooldownContext
{
	public static final Deque<ItemStack> STACK = new ConcurrentLinkedDeque<>();

    public static void push(ItemStack stack)
    {
    	ItemStack toPush = ItemStack.EMPTY;
    	if(stack != null && !stack.isEmpty())
    	{
        	int level = stack.getEnchantmentLevel(MEnchantments.MASTER_TOUCH.get());
        	if(level > 0)
        	{
        		toPush = stack.copy();
        	}
    	}
		STACK.push(toPush);
    }

    public static Optional<ItemStack> peek()
    {
        ItemStack stack = STACK.peek();
        if(stack != null && !stack.isEmpty())
        {
        	return Optional.of(stack);
        }
        return Optional.empty();
    }

    public static void poll()
    {
    	if(!STACK.isEmpty())
    	{
    		STACK.poll();
    	}
    }
}
