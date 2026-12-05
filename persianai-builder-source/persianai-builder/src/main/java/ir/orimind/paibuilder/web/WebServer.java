package ir.orimind.paibuilder.web;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import ir.orimind.paibuilder.PAIBuilderMod;
import ir.orimind.paibuilder.parser.PersianParser;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class WebServer {
    private final int port;
    private final MinecraftServer server;
    private HttpServer http;

    public WebServer(int port, MinecraftServer server) {
        this.port = port;
        this.server = server;
    }

    public void start() throws IOException {
        http = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        http.createContext("/", this::home);
        http.createContext("/api/status", this::status);
        http.createContext("/api/build", this::build);
        http.createContext("/api/pause", h -> { PAIBuilderMod.ENGINE.pauseAll(); json(h, "{\"ok\":true}"); });
        http.createContext("/api/resume", h -> { PAIBuilderMod.ENGINE.resumeAll(); json(h, "{\"ok\":true}"); });
        http.createContext("/api/cancel", h -> { PAIBuilderMod.ENGINE.cancelAll(); json(h, "{\"ok\":true}"); });
        http.createContext("/api/key", this::key);
        http.start();
    }

    public void stop() {
        if (http != null) http.stop(0);
    }

    private void home(HttpExchange h) throws IOException {
        String html = "<!doctype html><html lang='fa' dir='rtl'><head><meta charset='utf-8'><title>PersianAI Builder</title>"
            + "<style>body{font-family:tahoma;background:#111827;color:#e5e7eb;padding:30px}"
            + "input,textarea,button{width:100%;padding:12px;margin:6px 0;border-radius:10px;border:0;font-family:tahoma}"
            + "button{background:#6B3FE7;color:white;font-weight:bold;cursor:pointer}.box{max-width:720px;margin:auto;background:#1f2937;padding:22px;border-radius:18px}</style></head>"
            + "<body><div class='box'><h1>PersianAI Builder</h1><p id='s'>...</p>"
            + "<textarea id='p' rows='3' placeholder='خونه چوبی 8 در 8'></textarea>"
            + "<button onclick='build()'>بساز</button><button onclick='act(\"pause\")'>مکث</button>"
            + "<button onclick='act(\"resume\")'>ادامه</button><button onclick='act(\"cancel\")'>لغو همه</button>"
            + "<input id='k' placeholder='AI API Key'><button onclick='saveKey()'>ذخیره کلید</button><pre id='lg'></pre></div>"
            + "<scr" + "ipt>"
            + "function l(x){document.getElementById('lg').textContent+=x+'\\n'}"
            + "async function build(){var v=document.getElementById('p').value;await fetch('/api/build',{method:'POST',body:JSON.stringify({prompt:v})});l('sent: '+v)}"
            + "async function act(a){await fetch('/api/'+a,{method:'POST'});l(a)}"
            + "async function saveKey(){await fetch('/api/key',{method:'POST',body:JSON.stringify({key:document.getElementById('k').value})});l('key saved')}"
            + "async function poll(){try{var r=await fetch('/api/status');var j=await r.json();document.getElementById('s').textContent='online | queue: '+j.queue+' | players: '+j.players}catch(e){document.getElementById('s').textContent='offline'}}"
            + "setInterval(poll,2000);poll();"
            + "</scr" + "ipt></body></html>";
        byte[] b = html.getBytes(StandardCharsets.UTF_8);
        h.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
        h.sendResponseHeaders(200, b.length);
        h.getResponseBody().write(b);
        h.close();
    }

    private void status(HttpExchange h) throws IOException {
        json(h, "{\"ok\":true,\"queue\":" + PAIBuilderMod.ENGINE.queueSize() + ",\"players\":" + server.getPlayerList().getPlayerCount() + "}");
    }

    private void build(HttpExchange h) throws IOException {
        String body = new String(h.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        JsonObject req = JsonParser.parseString(body).getAsJsonObject();
        String prompt = req.get("prompt").getAsString();

        ServerPlayer p = server.getPlayerList().getPlayers().stream().findFirst().orElse(null);
        if (p == null) {
            json(h, "{\"ok\":false,\"error\":\"no player online\"}");
            return;
        }

        new Thread(() -> {
            PersianParser.Result r = PersianParser.parse(prompt, p);
            if (r == null) r = PAIBuilderMod.AI.plan(prompt, p);
            if (r != null && r.job != null) {
                r.job.owner = p.getUUID();
                PAIBuilderMod.ENGINE.enqueue(r.job);
                p.sendSystemMessage(Component.literal("§b[Panel] §aشروع ساخت: " + r.job.description));
            }
        }, "PersianAI-Web").start();

        json(h, "{\"ok\":true}");
    }

    private void key(HttpExchange h) throws IOException {
        String body = new String(h.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        JsonObject req = JsonParser.parseString(body).getAsJsonObject();
        if (req.has("key")) PAIBuilderMod.AI.setKey(req.get("key").getAsString());
        json(h, "{\"ok\":true}");
    }

    private void json(HttpExchange h, String s) throws IOException {
        byte[] b = s.getBytes(StandardCharsets.UTF_8);
        h.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        h.sendResponseHeaders(200, b.length);
        h.getResponseBody().write(b);
        h.close();
    }
}
