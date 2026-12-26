package net.hfstack.rallyguard.demo;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.io.IOException;

/**
 * F669: {@code /rally demo} (builds the scene and starts the guide), {@code siguiente} (skip the step), {@code repetir}
 * (set the step up again), {@code limpiar} (remove exactly what the demo put) and {@code nota <step> bien|mal} (the
 * end-of-demo chat buttons). Hangs under {@code /rally}, so it needs permission 2 like every other {@code /rally}.
 */
public final class DemoCommands {
    private DemoCommands() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("demo")
                .executes(DemoCommands::start)
                .then(Commands.literal("siguiente").executes(c -> withScene(c, Action.SKIP)))
                .then(Commands.literal("repetir").executes(c -> withScene(c, Action.REPEAT)))
                .then(Commands.literal("limpiar").executes(c -> withScene(c, Action.CLEAN)))
                .then(Commands.literal("nota")
                        .then(Commands.argument("paso", IntegerArgumentType.integer(1, DemoState.STEPS))
                                .then(Commands.literal("bien").executes(c -> note(c, "bien")))
                                .then(Commands.literal("mal").executes(c -> note(c, "mal")))));
    }

    private enum Action { SKIP, REPEAT, CLEAN }

    private static int start(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Component error = DemoScene.build(p);
        if (error != null) {
            c.getSource().sendFailure(error);
            return 0;
        }
        DemoGuide.start(p, DemoState.get(p.serverLevel()).scene(p.getUUID()));
        return 1;
    }

    private static int withScene(CommandContext<CommandSourceStack> c, Action action) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        ServerLevel level = p.serverLevel();
        DemoState state = DemoState.get(level);
        DemoState.Scene s = state.scene(p.getUUID());
        if (s == null) {
            c.getSource().sendFailure(Component.translatable("gui.rallyguard.demo.none"));
            return 0;
        }
        switch (action) {
            case SKIP -> {
                if (s.step > DemoState.STEPS) c.getSource().sendFailure(Component.translatable("gui.rallyguard.demo.finished"));
                else DemoGuide.skip(p, s);
            }
            case REPEAT -> {
                if (s.step > DemoState.STEPS) c.getSource().sendFailure(Component.translatable("gui.rallyguard.demo.finished"));
                else DemoGuide.repeat(p, s);
            }
            case CLEAN -> clean(c, level, state, s);
        }
        return 1;
    }

    /** Shared by the command and the CI rehearsal: removes the scene and reports what could not be put back. */
    public static DemoScene.Cleanup clean(ServerLevel level, DemoState state, DemoState.Scene s) {
        DemoScene.cleanup(level, s);
        DemoScene.Cleanup result = DemoScene.verify(level, s);
        state.remove(s.owner);
        return result;
    }

    private static void clean(CommandContext<CommandSourceStack> c, ServerLevel level, DemoState state, DemoState.Scene s) {
        int entities = s.allEntities().size();
        DemoScene.Cleanup r = clean(level, state, s);
        c.getSource().sendSuccess(() -> Component.translatable("gui.rallyguard.demo.cleaned", r.blocks(), entities), false);
        if (!r.clean()) {
            c.getSource().sendFailure(Component.translatable("gui.rallyguard.demo.clean_left", r.wrongBlocks().size(),
                    r.leftEntities().size()));
        }
    }

    private static int note(CommandContext<CommandSourceStack> c, String value) {
        int step = IntegerArgumentType.getInteger(c, "paso");
        try {
            DemoGuide.note(step, value);
        } catch (IOException e) {
            c.getSource().sendFailure(Component.translatable("gui.rallyguard.demo.note_error", e.toString()));
            return 0;
        }
        c.getSource().sendSuccess(() -> Component.translatable("gui.rallyguard.demo.noted", step, value), false);
        return 1;
    }
}
