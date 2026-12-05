package ir.orimind.paibuilder.chat;

import ir.orimind.paibuilder.PAIBuilderMod;
import ir.orimind.paibuilder.parser.PersianParser;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ChatHandler {
    @SubscribeEvent
    public void onChat(ServerChatEvent e) {
        String msg = e.getRawText().trim();
        if (!(msg.startsWith("!") || msg.startsWith("ai "))) return;

        String text = msg.replaceFirst("^(!|ai )", "").trim();
        ServerPlayer p = e.getPlayer();
        e.setCanceled(true);

        p.sendSystemMessage(Component.literal("§7[§bPersianAI§7] §fدرخواست: §e" + text));

        new Thread(() -> {
            try {
                PersianParser.Result r = PersianParser.parse(text, p);
                if (r == null) r = PAIBuilderMod.AI.plan(text, p);

                if (r == null || r.job == null || r.job.blocks.isEmpty()) {
                    p.sendSystemMessage(Component.literal("§cنفهمیدم. مثال: !بساز خونه چوبی 8 در 8"));
                    return;
                }

                r.job.owner = p.getUUID();
                PAIBuilderMod.ENGINE.enqueue(r.job);
                p.sendSystemMessage(Component.literal("§aشروع ساخت: " + r.job.description + " §7(" + r.job.blocks.size() + " بلاک)"));
            } catch (Exception ex) {
                PAIBuilderMod.LOG.error("Chat build failed", ex);
                p.sendSystemMessage(Component.literal("§cخطا: " + ex.getMessage()));
            }
        }, "PersianAI-Parser").start();
    }
}
