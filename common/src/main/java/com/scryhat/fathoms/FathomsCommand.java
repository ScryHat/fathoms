package com.scryhat.fathoms;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.scryhat.fathoms.creature.CreatureVersioned;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * /fathoms creature (name) and /fathoms diving (gear) show their settings, with a setting after it shows that one, and with a number changes it at once, also for
 * the creatures that are already there. "reset" in place of the number or the setting brings back what is usual.
 */
public final class FathomsCommand {
	private FathomsCommand() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> fathoms = Commands.literal("fathoms").requires(CreatureVersioned.mayChange());
		for (Setting.Kind kind : Setting.Kind.values()) {
			fathoms.then(of(kind));
		}
		dispatcher.register(fathoms);
	}

	private static LiteralArgumentBuilder<CommandSourceStack> of(Setting.Kind kind) {
		LiteralArgumentBuilder<CommandSourceStack> all = Commands.literal(kind.command);
		for (String name : Setting.of(kind).stream().map(setting -> setting.owner).distinct().toList()) {
			List<Setting> settings = Setting.of(kind).stream().filter(setting -> setting.owner.equals(name)).toList();
			LiteralArgumentBuilder<CommandSourceStack> owner = Commands.literal(name).executes(context -> {
				settings.forEach(setting -> show(context.getSource(), setting));
				return settings.size();
			}).then(Commands.literal("reset").executes(context -> {
				settings.forEach(setting -> change(context.getSource(), setting, setting.usual));
				return settings.size();
			}));
			for (Setting setting : settings) {
				owner.then(Commands.literal(setting.name).executes(context -> show(context.getSource(), setting))
						.then(Commands.literal("reset").executes(context -> change(context.getSource(), setting, setting.usual)))
						.then(Commands.argument("value", CreatureVersioned.number(setting.lowest, setting.highest))
								.executes(context -> change(context.getSource(), setting, context.getArgument("value", Double.class)))));
			}
			all.then(owner);
		}
		return all;
	}

	private static int show(CommandSourceStack source, Setting setting) {
		source.sendSuccess(() -> Component.translatable("commands.scryhatfathoms.creature.show", setting.owner, setting.name,
				number(setting.get()), number(setting.usual)), false);
		return (int) setting.get();
	}

	private static int change(CommandSourceStack source, Setting setting, double value) {
		setting.set(value);
		source.sendSuccess(() -> Component.translatable("commands.scryhatfathoms.creature.change", setting.owner, setting.name,
				number(setting.get())), true);
		return 1;
	}

	private static String number(double value) {
		return value == (long) value ? Long.toString((long) value) : Double.toString(value);
	}
}
