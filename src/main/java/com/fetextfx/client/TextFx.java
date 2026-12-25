package com.fetextfx.client;

import com.repair.textmeta.api.effect.GlyphState;
import com.repair.textmeta.api.effect.TextEffect;
import com.repair.textmeta.api.effect.TextEffects;
import java.lang.reflect.Method;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;

/** 文字エフェクトの定義と登録。毎フレーム1文字ごとに呼ばれるため、apply内でのオブジェクト生成は避ける。 */
public final class TextFx {
    private static final int[] BRIGHT_COSMIC = {0xB8C9FF, 0xE0B8FF, 0x9FD4FF};
    private static final int[] COSMIC_OUTLINE = {0x8A4DE8, 0x4A2E9E, 0x5A6FD0};
    private static final int[] APEX = {0xBFEFFF, 0xFFD6A0, 0xF5CFFF, 0xCFE3FF, 0xFFF8E0, 0xE8FFF8};
    private static final int[] APEX_OUTLINE = {0x2A3A55, 0x2A0A3A, 0x4A2E9E};
    private static final String KANJI = "\u6b6a\u9b42\u637b\u72c2\u88c2\u865a";
    private static final int[] PAL_0 = {0x9DB0F0, 0xB89CEB, 0xA8A8C8};
    private static final int[] PAL_1 = {0xBFEFFF, 0xFFD6F0, 0xE8FFF8};
    private static final int[] PAL_2 = {0xB56CFF, 0x8A7BFF, 0xC98AE0};
    private static final int[] PAL_4 = {0xFF6A3C, 0xFFC45A};
    private static final int[] PAL_5 = {0x9FB8FF, 0xC8A8FF, 0x7FA0E0};
    private static final int[] PAL_6 = {0xFFD6A8, 0xFFB8D0, 0xFFE8C8};
    private static final int[] PAL_7 = {0x8A4DE8, 0xE0406A, 0x5A8CFF};
    private static final int[] PAL_STAR_LORE = {0xD8D0B0, 0xB0C4E8, 0xD4B8E0};
    private static Boolean ghost;
    private static boolean modernUi;

    private TextFx() {
    }

    public static void register() {
        modernUi = ModList.get().isLoaded("modernui");
        add("fe_nether", flow(new int[]{0xFFF4C8, 0xFFD98A, 0xFFFFFF}, 3.0, null, 0x3A2A10, 0.3f, 0.6f, 0.12f, false, false, 0.0));
        add("fe_dream", flow(new int[]{0x82B2FF, 0xB49BFF, 0x6FD0FF}, 3.0, null, 0x6B1EBD, 0.5f, 0.9f, 0.0f, false, false, 0.0));
        add("fe_mugen", flow(new int[]{0x9CC2FF, 0xD59BFF, 0xFFB0DC}, 2.5, null, 0x6B1EBD, 0.5f, 1.1f, 0.08f, false, false, 0.0));
        add("fe_end", flow(BRIGHT_COSMIC, 6.0, COSMIC_OUTLINE, -1, 0.8f, 1.3f, 0.0f, true, false, 0.0));
        add("fe_star", flow(new int[]{0xFFF8E0, 0xCFE3FF, 0xF5D0FF}, 4.0, null, 0x2A0A3A, 0.3f, 1.4f, 0.12f, true, false, 0.0));
        add("fe_feather_gold", flow(new int[]{0xFFE08A, 0xFFF4C8, 0xFFC94D}, 5.0, null, 0x5A3A00, 0.2f, 0.5f, 0.0f, false, false, 0.0));
        add("fe_feather_magic", flow(new int[]{0xFFFFFF, 0xDCD0FF, 0xB8C8FF}, 4.0, null, 0x4A3E8A, 0.6f, 0.8f, 0.0f, false, false, 0.0));
        add("fe_flower", flow(new int[]{0x8E7FA8, 0x5A4B70, 0x3A3050}, 7.0, null, 0x1A1426, 0.0f, 0.0f, 0.1f, false, false, 0.0));
        add("fe_wither", flow(new int[]{0x6B7A8F, 0x4A5568, 0x3A4252}, 5.0, null, 0x1B1F28, 0.2f, 0.2f, 0.0f, false, true, 0.0));
        add("fe_domain", flow(new int[]{0xBFEFFF, 0xFFD6F0, 0xE8FFF8}, 3.0, null, 0x2A3A55, 0.4f, 1.3f, 0.0f, false, false, 9.0));
        add("fe_disc_a", flow(new int[]{0x9FB8FF, 0xC8A8FF, 0x7FA0E0}, 6.0, null, 0x1E2A55, 0.3f, 0.6f, 0.0f, false, false, 0.0));
        add("fe_disc_w", flow(new int[]{0xFFD6A8, 0xFFB8D0, 0xFFE8C8}, 6.0, null, 0x55301E, 0.3f, 0.6f, 0.0f, false, false, 0.0));
        add("fe_drink", flow(new int[]{0xE8F8FF, 0xCFE8FF, 0xFFFFFF}, 5.0, null, 0x2A3A55, 0.2f, 0.5f, 0.0f, false, false, 0.0));
        add("fe_ban", flow(new int[]{0xC84B4B, 0xE08A8A}, 3.0, null, 0x3A0A0A, 0.0f, 0.0f, 0.06f, false, false, 0.0));
        add("fe_over", flow(new int[]{0x8A8FA8, 0xB0B5C8}, 5.0, null, 0x20243A, 0.0f, 0.0f, 0.0f, false, true, 0.0));
        add("fe_life", flow(new int[]{0x7FFFB0, 0xE8FFF0, 0x5FE0A0}, 3.0, null, 0x0A3A22, 0.2f, 0.6f, 0.0f, false, false, 0.0));
        add("fe_blade", TextFx::blade);
        add("fe_apex", TextFx::apex);
        add("fe_jitter", (o, g, t, d) -> {
            o.color = cycle(t / 8.0 - g * 0.05, PAL_0);
            if (t % 5.0 < 0.2) {
                o.dx = o.dx + (((long)(t * 30.0) + g) % 2L == 0L ? 0.3f : -0.3f);
            }
        });
        add("fe_lore_bubble", (o, g, t, d) -> {
            o.color = cycle(t / 9.0 - g * 0.07, PAL_1);
            o.alpha *= (float)(0.82 + 0.18 * Math.sin(t * 1.6 + g * 1.9));
        });
        add("fe_lore_armor", (o, g, t, d) -> {
            o.color = cycle(t / 8.0 - g * 0.06, PAL_2);
            if ((int)(t / 0.8) * 7 % 23 == g) {
                o.color = lerp(o.color, 0x20102F, 0.7);
            }
        });
        add("fe_word_mugen", (o, g, t, d) -> {
            o.color = cycle(t / 5.0 - g * 0.16, APEX);
            o.outline = cycle(t / 8.0 + g * 0.1, APEX_OUTLINE);
            sweep(o, g, t * 1.6, 0xFFFFFF);
        });
        add("fe_lore_nether", (o, g, t, d) -> {
            o.color = 0x777777;
            sweep(o, g, t * 0.6, cycle(t / 6.0, PAL_4));
        });
        add("fe_lore_disc_a", (o, g, t, d) -> {
            o.color = cycle(t / 8.0 - g * 0.05, PAL_5);
        });
        add("fe_lore_disc_w", (o, g, t, d) -> {
            o.color = cycle(t / 8.0 - g * 0.05, PAL_6);
        });
        add("fe_lore_blink", (o, g, t, d) -> {
            o.color = 0xAAAAAA;
            o.alpha *= (float)(0.75 + 0.25 * Math.sin(t * 2.0));
        });
        add("fe_twist_name", (o, g, t, d) -> {
            o.color = cycle(t / 6.0 - g * 0.09, PAL_7);
            o.color = lerp(o.color, 0xFFFFFF, 0.2 + 0.2 * Math.sin(t * 2.4));
            sweep(o, g, t, 0xFFFFFF);
            long step = (long)(t / 6.0);
            if (t % 6.0 < 0.4 && (g + step) % 3L == 0L) {
                o.cp = KANJI.charAt((int)((g + step + (long)(t * 12.0)) % (long)KANJI.length()));
            }
        });
        add("fe_lore_star", (o, g, t, d) -> {
            double spark = Math.pow(Math.max(0.0, Math.sin(t * 1.7 + g * 2.4) * Math.sin(t * 0.6 + g * 4.3)), 3.0);
            o.color = lerp(cycle(t / 8.0 - g * 0.05, PAL_STAR_LORE), 0xFFFFFF, spark);
        });
        add("fe_rgb_ghost", (o, g, t, d) -> {
            int base = o.color >= 0 ? o.color : o.baseColor & 0xFFFFFF;
            if (modernUi && ghostApplied()) {
                // GhostMixin が読み取る目印付きの色(RGB565)
                o.color = 0xFE0000 | (base >> 19 & 0x1F) << 11 | (base >> 10 & 0x3F) << 5 | (base >> 3 & 0x1F);
                return;
            }
            // Modern UI がない環境では、毎フレーム色が変わる細いにじみで表現する
            int h = ExtraFx.hash((int) (Util.getMillis() / 16L), g);
            o.color = base;
            o.outline = h & 0xFFFFFF;
            o.outlineAlpha = 0.5f;
            o.outlineWidth = 0.4f;
            o.dx += (h >>> 28 & 1) == 0 ? 0.12f : -0.12f;
        });
    }

    static void add(String name, TextEffect effect) {
        TextEffects.register(new ResourceLocation("textmeta", name), params -> effect);
    }

    private static boolean ghostApplied() {
        if (ghost == null) {
            ghost = false;
            try {
                Class<?> c = Class.forName("com.repair.textmeta.client.LayeredTextRenderer$Renderer");
                for (Method m : c.getDeclaredMethods()) {
                    if (m.getName().contains("fetextfx$ghost")) {
                        ghost = true;
                        break;
                    }
                }
            } catch (ClassNotFoundException e) {
                ghost = false;
            }
        }
        return ghost;
    }

    static void sweep(GlyphState o, int g, double t, int light) {
        double pos = t * 7.0 % 30.0 - (double)g;
        if (pos > 0.0 && pos < 3.0) {
            o.color = lerp(o.color, light, Math.sin(pos / 3.0 * Math.PI));
        }
    }

    static void apex(GlyphState o, int g, double t, double d) {
        double p;
        o.color = cycle(t / 8.0 - g * 0.11, APEX);
        double spark = Math.pow(Math.max(0.0, Math.sin(t * 1.3 + g * 2.6) * Math.sin(t * 0.45 + g * 5.1)), 3.0);
        o.color = lerp(o.color, 0xFFFFFF, spark * 0.8);
        o.outline = cycle(t / 10.0 + g * 0.08, APEX_OUTLINE);
        o.blur = (float)(0.35 + 0.25 * Math.sin(t * 1.1 - g * 0.6));
        o.dx += (float)(Math.sin(t * 0.85 + g * 1.3) * 0.6);
        o.dy += (float)(Math.sin(t * 1.5 - g * 0.7) * 1.3);
        double sweep = t * 4.5 % 24.0 - g;
        if (sweep > 0.0 && sweep < 2.0) {
            double k = Math.sin(sweep / 2.0 * Math.PI);
            o.color = lerp(o.color, 0xFFFFFF, k);
            o.dy -= (float)(1.6 * k);
            o.scale *= (float)(1.0 + 0.16 * k);
        }
        if ((p = t % 16.0) < 0.45) {
            float s;
            o.shatter = s = (float)Math.sin(p / 0.45 * Math.PI);
            o.shatterSpread = s * 1.8f;
            o.shatterGrid = 2;
            o.shatterSeed = g;
        }
    }

    private static Flow flow(int[] pal, double cycle, int[] outlineCycle, int outline, float sx, float sy, float pulse, boolean sparkle, boolean flicker, double shatter) {
        return new Flow(pal, cycle, outlineCycle, outline, sx, sy, pulse, sparkle, flicker, shatter);
    }

    private static void blade(GlyphState o, int g, double t, double d) {
        apex(o, g, t, d);
        o.blur = (float)(0.55 + 0.35 * Math.sin(t * 1.5 - g * 0.8));
        if ((o.origCp == 22818 || o.origCp == 24187) && t % 12.0 < 0.7) {
            o.cp = o.origCp == 22818 ? 27873 : 24433;
        }
    }

    static int cycle(double phase, int[] colors) {
        double x = (phase - Math.floor(phase)) * colors.length;
        int i = (int)x % colors.length;
        return lerp(colors[i], colors[(i + 1) % colors.length], x - Math.floor(x));
    }

    static int lerp(int a, int b, double f) {
        int out = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            int from = a >> shift & 0xFF;
            int to = b >> shift & 0xFF;
            out |= (int)((double)from + (double)(to - from) * f) << shift;
        }
        return out;
    }

    private record Flow(int[] pal, double cycle, int[] outlineCycle, int outline, float swayX, float swayY, float pulse, boolean sparkle, boolean flicker, double shatterEvery) implements TextEffect
    {
        public void apply(GlyphState o, int g, double t, double d) {
            double p;
            o.color = TextFx.cycle(t / this.cycle + g * 0.12, this.pal);
            if (this.sparkle) {
                double sp = Math.pow(Math.max(0.0, Math.sin(t * 2.0 + g * 2.6) * Math.sin(t * 0.7 + g * 5.1)), 3.0);
                o.color = lerp(o.color, 0xFFFFFF, sp * 0.8);
            }
            if (this.outlineCycle != null) {
                o.outline = TextFx.cycle(t / 3.0 + g * 0.1, this.outlineCycle);
            } else if (this.outline >= 0) {
                o.outline = this.outline;
            }
            o.dx += (float)(Math.sin(t * 2.3 + g * 1.7) * (double)this.swayX);
            o.dy += (float)(Math.sin(t * 3.1 + g * 0.9) * (double)this.swayY);
            if (this.pulse > 0.0f) {
                o.scale *= (float)(1.0 + (double)this.pulse * Math.sin(t * 2.0 + g * 0.5));
            }
            if (this.flicker && Math.sin(t * 9.0 + (double)(g * 7)) * Math.sin(t * 3.3 + g) > 0.8) {
                o.alpha *= 0.45f;
            }
            if (this.shatterEvery > 0.0 && (p = t % this.shatterEvery) < 0.5) {
                float s;
                o.shatter = s = (float)Math.sin(p / 0.5 * Math.PI);
                o.shatterSpread = s * 2.0f;
                o.shatterGrid = 2;
                o.shatterSeed = g;
            }
        }
    }
}
