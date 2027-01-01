package com.scryhat.fathoms.creature;

import com.mojang.brigadier.arguments.ArgumentType;
import java.util.function.Predicate;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

/** What differs between Minecraft versions. This is for 26.4. */
public final class CreatureVersioned {
	private CreatureVersioned() {
	}

	/** For operators, and with cheats. */
	public static Predicate<CommandSourceStack> mayChange() {
		return Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS);
	}

	public static ArgumentType<Double> number(double lowest, double highest) {
		return DoubleArgument.doubleArg(lowest, highest);
	}

	static void makeVulnerable(LivingEntity entity) {
		entity.damageCooldownTime = 0;
	}

	static Item.Properties egg(Item.Properties properties, EntityType<?> type) {
		return properties.spawns(type);
	}
}
