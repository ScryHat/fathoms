package com.scryhat.fathoms.creature;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * /fathoms creature (name) shows its settings, with a setting after it shows that one, and with a number changes it at once, also for
 * the ones that are already there. "reset" in place of the number or the setting brings back what is usual.
 */
public final class CreatureCommand {
	private CreatureCommand() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> creatures = Commands.literal("creature");
		for (String name : Setting.ALL.stream().map(setting -> setting.creature).distinct().toList()) {
			List<Setting> settings = Setting.ALL.stream().filter(setting -> setting.creature.equals(name)).toList();
			LiteralArgumentBuilder<CommandSourceStack> creature = Commands.literal(name).executes(context -> {
				settings.forEach(setting -> show(context.getSource(), setting));
				return settings.size();
			}).then(Commands.literal("reset").executes(context -> {
				settings.forEach(setting -> change(context.getSource(), setting, setting.usual));
				return settings.size();
			}));
			for (Setting setting : settings) {
				creature.then(Commands.literal(setting.name).executes(context -> show(context.getSource(), setting))
						.then(Commands.literal("reset").executes(context -> change(context.getSource(), setting, setting.usual)))
						.then(Commands.argument("value", CreatureVersioned.number(setting.lowest, setting.highest))
								.executes(context -> change(context.getSource(), setting, context.getArgument("value", Double.class)))));
			}
			creatures.then(creature);
		}
		dispatcher.register(Commands.literal("fathoms").requires(CreatureVersioned.mayChange()).then(creatures));
	}

	private static int show(CommandSourceStack source, Setting setting) {
		source.sendSuccess(() -> Component.translatable("commands.scryhatfathoms.creature.show", setting.creature, setting.name,
				number(setting.get()), number(setting.usual)), false);
		return (int) setting.get();
	}

	private static int change(CommandSourceStack source, Setting setting, double value) {
		setting.set(value);
		source.sendSuccess(() -> Component.translatable("commands.scryhatfathoms.creature.change", setting.creature, setting.name,
				number(setting.get())), true);
		return 1;
	}

	private static String number(double value) {
		return value == (long) value ? Long.toString((long) value) : Double.toString(value);
	}
}
