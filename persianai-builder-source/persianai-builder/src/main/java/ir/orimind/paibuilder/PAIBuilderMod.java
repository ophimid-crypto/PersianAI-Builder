package ir.orimind.paibuilder;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import ir.orimind.paibuilder.chat.ChatHandler;
import ir.orimind.paibuilder.engine.BuildEngine;
import ir.orimind.paibuilder.llm.AIBrain;
import ir.orimind.paibuilder.web.WebServer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(PAIBuilderMod.MODID)
public class PAIBuilderMod {
    public static final String MODID = "paibuilder";
    public static final Logger LOG = LoggerFactory.getLogger("PersianAI");
    public static BuildEngine ENGINE;
    public static WebServer WEB;
    public static AIBrain AI;

    public PAIBuilderMod() {
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new ChatHandler());
        AI = new AIBrain();
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent e) {
        ENGINE = new BuildEngine(e.getServer());
        MinecraftForge.EVENT_BUS.register(ENGINE);
        WEB = new WebServer(25566, e.getServer());
        try {
            WEB.start();
            LOG.info("PersianAI panel: http://localhost:25566");
        } catch (Exception ex) {
            LOG.error("Web panel failed", ex);
        }
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent e) {
        if (WEB != null) WEB.stop();
        if (ENGINE != null) {
            ENGINE.cancelAll();
            MinecraftForge.EVENT_BUS.unregister(ENGINE);
        }
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent e) {
        CommandDispatcher<CommandSourceStack> d = e.getDispatcher();

        d.register(Commands.literal("aibuilder")
            .requires(s -> s.hasPermission(2))
            .then(Commands.literal("pause").executes(c -> {
                ENGINE.pauseAll();
                c.getSource().sendSuccess(() -> Component.literal("§eAI Builder paused"), false);
                return 1;
            }))
            .then(Commands.literal("resume").executes(c -> {
                ENGINE.resumeAll();
                c.getSource().sendSuccess(() -> Component.literal("§aAI Builder resumed"), false);
                return 1;
            }))
            .then(Commands.literal("cancel").executes(c -> {
                ENGINE.cancelAll();
                c.getSource().sendSuccess(() -> Component.literal("§cAI Builder cancelled all jobs"), false);
                return 1;
            }))
            .then(Commands.literal("key").then(Commands.argument("key", StringArgumentType.greedyString()).executes(c -> {
                AI.setKey(StringArgumentType.getString(c, "key"));
                c.getSource().sendSuccess(() -> Component.literal("§aAI key saved"), false);
                return 1;
            })))
            .then(Commands.literal("model").then(Commands.argument("model", StringArgumentType.greedyString()).executes(c -> {
                AI.setModel(StringArgumentType.getString(c, "model"));
                c.getSource().sendSuccess(() -> Component.literal("§aAI model saved"), false);
                return 1;
            })))
            .then(Commands.literal("endpoint").then(Commands.argument("endpoint", StringArgumentType.greedyString()).executes(c -> {
                AI.setEndpoint(StringArgumentType.getString(c, "endpoint"));
                c.getSource().sendSuccess(() -> Component.literal("§aAI endpoint saved"), false);
                return 1;
            })))
        );
    }
}
