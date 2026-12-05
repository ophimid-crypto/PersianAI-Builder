package ir.orimind.paibuilder.llm;

import com.google.gson.*;
import ir.orimind.paibuilder.PAIBuilderMod;
import ir.orimind.paibuilder.engine.BuildJob;
import ir.orimind.paibuilder.parser.BlockDictionary;
import ir.orimind.paibuilder.parser.PersianParser;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class AIBrain {
    private String key = System.getenv().getOrDefault("OPENAI_API_KEY", "");
    private String endpoint = System.getenv().getOrDefault("AI_ENDPOINT", "https://api.openai.com/v1/chat/completions");
    private String model = System.getenv().getOrDefault("AI_MODEL", "gpt-4o-mini");
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();
    private final Gson gson = new Gson();

    public void setKey(String key) { this.key = key == null ? "" : key.trim(); }
    public void setEndpoint(String endpoint) { if (endpoint != null && !endpoint.isBlank()) this.endpoint = endpoint.trim(); }
    public void setModel(String model) { if (model != null && !model.isBlank()) this.model = model.trim(); }

    public PersianParser.Result plan(String prompt, ServerPlayer player) {
        if (key == null || key.isBlank()) return null;

        try {
            String system = "تو Builder AI برای Minecraft هستی. فقط JSON خام بده با این قالب: "
                + "{\"desc\":\"...\",\"ops\":[{\"x\":0,\"y\":0,\"z\":0,\"b\":\"چوب\"}]}. "
                + "مختصات نسبی به بازیکن است و y ارتفاع است. "
                + "بلاک‌های مجاز: چوب، تخته سدار، تخته توس، سنگ، کوبل، آجر، شیشه، آهن، طلا، الماس، بتن، بتن قرمز، بتن آبی، "
                + "بتن سبز، بتن مشکی، کوارتز، ابسیدین، مرمر، شن، خاک، چمن، برگ، تنه، آب، هوا، مشعل، ریل، ریل قدرت، "
                + "چرخ دنده، شفت، براس، براس کیسینگ، اندزیت، ریل کریت. حداکثر 12000 بلاک. هیچ متن اضافه ننویس.";

            JsonObject root = new JsonObject();
            root.addProperty("model", model);
            root.addProperty("temperature", 0.25);

            JsonArray msgs = new JsonArray();
            JsonObject s = new JsonObject();
            s.addProperty("role", "system");
            s.addProperty("content", system);
            msgs.add(s);
            JsonObject u = new JsonObject();
            u.addProperty("role", "user");
            u.addProperty("content", prompt);
            msgs.add(u);
            root.add("messages", msgs);

            HttpRequest req = HttpRequest.newBuilder(URI.create(endpoint))
                .header("content-type", "application/json")
                .header("Authorization", "Bearer " + key)
                .timeout(Duration.ofSeconds(120))
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(root)))
                .build();

            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() >= 400) {
                PAIBuilderMod.LOG.warn("AI HTTP {}: {}", res.statusCode(), res.body());
                return null;
            }

            JsonObject out = JsonParser.parseString(res.body()).getAsJsonObject();
            String txt = out.getAsJsonArray("choices").get(0).getAsJsonObject()
                .getAsJsonObject("message").get("content").getAsString();

            BuildJob job = parse(txt, player);
            if (job == null || job.blocks.isEmpty()) return null;

            PersianParser.Result r = new PersianParser.Result();
            r.job = job;
            return r;
        } catch (Exception ex) {
            PAIBuilderMod.LOG.warn("AI failed: {}", ex.toString());
            return null;
        }
    }

    private BuildJob parse(String text, ServerPlayer p) {
        int a = text.indexOf('{');
        int b = text.lastIndexOf('}');
        if (a < 0 || b <= a) return null;

        JsonObject root = JsonParser.parseString(text.substring(a, b + 1)).getAsJsonObject();
        JsonArray ops = root.getAsJsonArray("ops");
        if (ops == null || ops.size() == 0) return null;

        BuildJob job = new BuildJob(root.has("desc") ? root.get("desc").getAsString() : "AI Build");
        BlockPos base = p.blockPosition();

        for (JsonElement el : ops) {
            if (job.blocks.size() >= 12000) break;
            try {
                JsonObject o = el.getAsJsonObject();
                int x = o.get("x").getAsInt();
                int y = o.get("y").getAsInt();
                int z = o.get("z").getAsInt();
                BlockState bs = BlockDictionary.find(o.get("b").getAsString());
                if (bs != null) job.put(base.offset(x,y,z), bs);
            } catch (Exception ignored) {}
        }
        return job;
    }
}
