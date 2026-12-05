package ir.orimind.paibuilder.parser;

import ir.orimind.paibuilder.engine.BuildJob;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PersianParser {
    public static class Result { public BuildJob job; }

    private static final Pattern DIM3 = Pattern.compile("(\\d{1,3})\\s*(?:در|x|\\*|×)\\s*(\\d{1,3})\\s*(?:در|x|\\*|×)\\s*(\\d{1,3})");
    private static final Pattern DIM2 = Pattern.compile("(\\d{1,3})\\s*(?:در|x|\\*|×)\\s*(\\d{1,3})");
    private static final Pattern NUM = Pattern.compile("(\\d{1,3})");

    public static Result parse(String raw, ServerPlayer p) {
        String t = normalizeDigits(BlockDictionary.norm(raw));
        BlockPos o = p.blockPosition();
        BlockState b = BlockDictionary.findInText(t);
        if (b == null || b.isAir()) b = Blocks.OAK_PLANKS.defaultBlockState();

        int[] d = dims(t);
        int a = Math.min(d[0], 120), h = Math.min(d[1], 120), c = Math.min(d[2], 120);
        BuildJob job = null;

        if (has(t,"خانه","خونه","کلبه")) job = Structures.house(o, Math.max(6,a), Math.max(6,c), Math.max(4,h), b);
        else if (has(t,"قلعه","کسل")) job = Structures.castle(o, Math.max(18,a), Math.max(18,c), b);
        else if (has(t,"برج","تاور")) job = Structures.tower(o, Math.max(5,a), Math.max(12,c > 0 ? c : h), b);
        else if (has(t,"تونل")) job = Structures.tunnel(o, Math.max(20,a), b);
        else if (has(t,"کره","گنبد")) job = Structures.sphere(o, Math.max(4,Math.min(a,40)), b, has(t,"گنبد"));
        else if (has(t,"هرم")) job = Structures.pyramid(o, Math.max(9,a), b);
        else if (has(t,"فواره")) job = Structures.fountain(o, Math.max(7,a), b);
        else if (has(t,"چاه")) job = Structures.well(o, b);
        else if (has(t,"ریل","خط آهن")) job = Structures.rail(o, Math.max(30,a), has(t,"برقی","قدرت","پاور"));
        else if (has(t,"پل")) job = Structures.bridge(o, Math.max(12,a), Math.max(3,c), b);
        else if (has(t,"دیوار","حصار")) job = Structures.wall(o, Math.max(10,a), Math.max(4,c > 0 ? c : h), b);
        else if (has(t,"سکو","کف","صفحه")) job = Structures.platform(o, Math.max(8,a), Math.max(8,c), b);
        else if (has(t,"مکعب","کیوب")) job = Structures.cube(o, Math.max(4,a), Math.max(4,h), Math.max(4,c), b, has(t,"توخالی"));
        else if (has(t,"پاک","حذف","خراب","نابود")) {
            job = Structures.cube(o, Math.max(5,a), Math.max(5,h), Math.max(5,c), Blocks.AIR.defaultBlockState(), false);
            job.description = "پاکسازی";
        }

        if (job == null) return null;
        Result r = new Result();
        r.job = job;
        return r;
    }

    private static boolean has(String t, String... keys) {
        for (String k : keys) if (t.contains(k)) return true;
        return false;
    }

    private static int[] dims(String t) {
        Matcher m3 = DIM3.matcher(t);
        if (m3.find()) return new int[]{i(m3.group(1)), i(m3.group(2)), i(m3.group(3))};
        Matcher m2 = DIM2.matcher(t);
        if (m2.find()) return new int[]{i(m2.group(1)), 0, i(m2.group(2))};
        Matcher m = NUM.matcher(t);
        int[] out = {0,0,0}; int n = 0;
        while (m.find() && n < 3) out[n++] = i(m.group(1));
        return out;
    }

    private static int i(String s) { return Integer.parseInt(s); }

    public static String normalizeDigits(String s) {
        String fa = "۰۱۲۳۴۵۶۷۸۹";
        String ar = "٠١٢٣٤٥٦٧٨٩";
        for (int n = 0; n < 10; n++) {
            s = s.replace(fa.charAt(n), (char)('0' + n)).replace(ar.charAt(n), (char)('0' + n));
        }
        return s;
    }
}
