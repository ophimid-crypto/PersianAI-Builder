package ir.orimind.paibuilder.parser;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import java.util.HashMap;
import java.util.Map;

public class BlockDictionary {
    private static final Map<String, BlockState> MAP = new HashMap<>();

    static {
        add("چوب|چوبی|تخته", Blocks.OAK_PLANKS);
        add("تخته سدار|سدار|صنوبر", Blocks.SPRUCE_PLANKS);
        add("تخته توس|توس", Blocks.BIRCH_PLANKS);
        add("سنگ|سنگی", Blocks.STONE);
        add("کوبل|کوبل استون|قلوه سنگ", Blocks.COBBLESTONE);
        add("آجر|آجری", Blocks.BRICKS);
        add("شیشه|شیشه ای", Blocks.GLASS);
        add("آهن|آهنی", Blocks.IRON_BLOCK);
        add("طلا|طلایی", Blocks.GOLD_BLOCK);
        add("الماس", Blocks.DIAMOND_BLOCK);
        add("بتن|بتن سفید", Blocks.WHITE_CONCRETE);
        add("بتن قرمز", Blocks.RED_CONCRETE);
        add("بتن آبی", Blocks.BLUE_CONCRETE);
        add("بتن سبز", Blocks.GREEN_CONCRETE);
        add("بتن مشکی|بتن سیاه", Blocks.BLACK_CONCRETE);
        add("کوارتز", Blocks.QUARTZ_BLOCK);
        add("ابسیدین", Blocks.OBSIDIAN);
        add("مرمر", Blocks.CALCITE);
        add("شن|ماسه", Blocks.SAND);
        add("خاک", Blocks.DIRT);
        add("چمن", Blocks.GRASS_BLOCK);
        add("برگ", Blocks.OAK_LEAVES);
        add("تنه", Blocks.OAK_LOG);
        add("آب", Blocks.WATER);
        add("هوا|خالی", Blocks.AIR);
        add("مشعل|تورچ", Blocks.TORCH);
        add("ریل", Blocks.RAIL);
        add("ریل قدرت|ریل برقی|پاور ریل", Blocks.POWERED_RAIL);
        tryAdd("چرخ دنده|گیر", "create:cogwheel");
        tryAdd("شفت|محور", "create:shaft");
        tryAdd("براس|برنج", "create:brass_block");
        tryAdd("براس کیسینگ", "create:brass_casing");
        tryAdd("اندزیت|آندزیت", "create:andesite_casing");
        tryAdd("ریل کریت|ریل ترین", "create:track");
    }

    private static void add(String aliases, Block b) {
        for (String s : aliases.split("\\|")) MAP.put(norm(s), b.defaultBlockState());
    }

    private static void tryAdd(String aliases, String id) {
        try {
            ResourceLocation rl = new ResourceLocation(id);
            if (!BuiltInRegistries.BLOCK.containsKey(rl)) return;
            Block b = BuiltInRegistries.BLOCK.get(rl);
            if (b != null && b != Blocks.AIR) add(aliases, b);
        } catch (Exception ignored) {}
    }

    public static BlockState find(String s) {
        if (s == null) return null;
        return MAP.get(norm(s));
    }

    public static BlockState findInText(String text) {
        String t = norm(text);
        String best = null;
        for (String k : MAP.keySet()) {
            if (t.contains(k) && (best == null || k.length() > best.length())) best = k;
        }
        return best == null ? null : MAP.get(best);
    }

    public static String norm(String s) {
        return s.replace('ي','ی').replace('ك','ک').replace('ة','ه').replace('ۀ','ه')
            .replace('\u200c',' ').replace('\u200f',' ').replace('‌',' ')
            .trim().toLowerCase();
    }
}
