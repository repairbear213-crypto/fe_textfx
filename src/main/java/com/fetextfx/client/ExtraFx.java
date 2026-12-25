package com.fetextfx.client;

import com.repair.textmeta.api.effect.GlyphState;
import net.minecraft.Util;

/** この mod 独自の装飾。apply内でのオブジェクト生成は避ける。 */
final class ExtraFx {
    private static final int GOLD = 0xFFAA00;
    private static final int[] SET_FANTASY = {0xBFEFFF, 0xFFD6F0, 0xD9B8FF};
    private static final int[] SET_DREAM = {0x82B2FF, 0xB49BFF, 0x6FD0FF};
    private static final int[] SET_NETHER = {0xFFF4C8, 0xFFD98A, 0xFFFFFF};
    private static final int[] GRIMOIRE = {0x5A6BFF, 0x6FD0FF, 0xE8F8FF, 0x8A7BFF};
    private static final int[] STAR = {0xCFE3FF, 0xFFF8E0, 0x9CC2FF};
    private static final int[] TIME = {0xE0F0FF, 0x9FB8FF, 0xFFD98A};
    private static final int[] ELDRITCH = {0x8A4DE8, 0xC98AE0, 0x6B3EC9};
    private static final int[] SHIELD = {0x6FD0FF, 0x9CC2FF, 0x4FA8E8};
    private static final int[] ORDER = {0xFFF4C8, 0xD9C8FF, 0xFFFFFF};
    private static final int[] COLLAPSE = {0xE0285A, 0x8A3DE0, 0xFF5A7A, 0x9A1840};
    private static final int[] COLLAPSE_OUTLINE = {0x2A0010, 0x2E1466};
    private static final int[] PROSPER = {0xFFD84A, 0xFFF2A8, 0xFFB028};
    private static final int[] SET_DOMAIN_LORE = {0xD9B8FF, 0xBFEFFF, 0xFFD6F0};
    private static final int[] TEAL = {0x5FE0D0, 0xB8FFF0, 0x4FB8C8};
    private static final int[] FADED = {0xB8B0C8, 0x9FB4C4, 0xC8B4B8, 0xD8D4C8};
    private static final String RUNES = "\u16a0\u16a2\u16a6\u16a8\u16b1\u16b2\u16b7\u16b9\u16c7\u16c9\u16cf\u16d2";
    /** 夢幻終焉 */
    private static final String COLLAPSE_WORD = "\u5922\u5e7b\u7d42\u7109";
    /** 泡沫崩壊 */
    private static final String END_WORD = "\u6ce1\u6cab\u5d29\u58ca";

    private ExtraFx() {
    }

    static void register() {
        TextFx.add("fe_set", (o, g, t, d) -> {
            if (o.baseColor == GOLD) {
                return; // 数値は金色のまま
            }
            switch (TooltipHooks.tier) {
                case DREAM -> o.color = TextFx.cycle(t / 7.0 - g * 0.06, SET_DREAM);
                case NETHER -> {
                    o.color = TextFx.cycle(t / 6.0 - g * 0.06, SET_NETHER);
                    double spark = Math.max(0.0, Math.sin(t * 2.0 + g * 2.6) * Math.sin(t * 0.7 + g * 5.1));
                    o.color = TextFx.lerp(o.color, 0xFFFFFF, spark * spark * spark);
                }
                default -> {
                    o.color = TextFx.cycle(t / 8.0 - g * 0.07, SET_FANTASY);
                    TextFx.sweep(o, g, t, 0xFFFFFF);
                }
            }
        });
        TextFx.add("fe_grimoire", (o, g, t, d) -> {
            grimoire(o, g, t);
            long time = SpellbookGlitch.time(Util.getMillis());
            if (time < 0L) {
                // ツールチップ外では、ときどきルーン文字がちらつくだけ
                if (t % 5.0 < 0.35 && (g + (long) (t / 5.0)) % 4L == 0L) {
                    rune(o, g, t);
                }
            } else if (time >= SpellbookGlitch.OMEN_START && time < SpellbookGlitch.GLITCH_START) {
                // 予兆: 震えと紫色が強まり、ルーン文字が増えて、最後に砕ける
                double k = (time - SpellbookGlitch.OMEN_START)
                        / (double) (SpellbookGlitch.GLITCH_START - SpellbookGlitch.OMEN_START);
                unrest(o, g, t, k);
                if ((hash((int) (t * 8.0), g) & 15) < k * 8.0) {
                    rune(o, g, t);
                }
                long left = SpellbookGlitch.GLITCH_START - time;
                if (left < 200L) {
                    shatter(o, g, (200L - left) / 400.0, 2.0f);
                }
            } else if (time >= SpellbookGlitch.GLITCH_END) {
                // 余韻: 組み直りながら揺れが収まる
                long since = time - SpellbookGlitch.GLITCH_END;
                unrest(o, g, t, Math.max(0.0, 1.0 - since / 1000.0));
                if (since < 200L) {
                    shatter(o, g, 0.5 + since / 400.0, 2.0f);
                }
            }
        });
        TextFx.add("fe_grimoire_true", (o, g, t, d) -> {
            grimoire(o, g, t);
            o.outline = 0x3A0A4A;
            o.dx += (float) (((hash((int) (t * 20.0), g) & 3) - 1.5) * 0.25);
            long time = SpellbookGlitch.time(Util.getMillis());
            if (time >= SpellbookGlitch.GLITCH_START && time < SpellbookGlitch.GLITCH_START + 200L) {
                shatter(o, g, 0.5 + (time - SpellbookGlitch.GLITCH_START) / 400.0, 2.0f);
            } else if (time >= SpellbookGlitch.GLITCH_END - 200L && time < SpellbookGlitch.GLITCH_END) {
                shatter(o, g, (time - SpellbookGlitch.GLITCH_END + 200L) / 400.0, 2.0f);
            }
        });
        TextFx.add("fe_soul", (o, g, t, d) -> {
            double flame = 0.5 + 0.5 * Math.sin(t * 2.2 + g * 0.7) * Math.sin(t * 1.3 - g * 0.4);
            o.color = TextFx.lerp(0x7A4FB0, 0xE6C8FF, flame);
            o.dy += (float) (Math.sin(t * 1.8 + g * 0.8) * 0.5);
        });
        TextFx.add("fe_uom_egg", (o, g, t, d) -> {
            o.color = TextFx.cycle(t / 8.0 - g * 0.05, ORDER);
            TextFx.sweep(o, g, t, 0xD9C8FF);
        });
        TextFx.add("fe_attr_fantasy", (o, g, t, d) -> o.color = TextFx.cycle(t / 6.0 - g * 0.08, SET_FANTASY));
        TextFx.add("fe_attr_dream", (o, g, t, d) -> o.color = TextFx.cycle(t / 6.0 - g * 0.08, SET_DREAM));
        TextFx.add("fe_attr_magic", (o, g, t, d) -> {
            o.color = TextFx.cycle(t / 5.0 + g * 0.1, TEAL);
            o.dy += (float) (Math.sin(t * 2.0 + g * 0.8) * 0.5);
        });
        TextFx.add("fe_attr_evasion", (o, g, t, d) -> {
            double wind = Math.sin(t * 2.4 - g * 0.6);
            o.color = TextFx.lerp(0x8FE8A8, 0xE8FFF0, 0.5 + 0.5 * wind);
            o.dx += (float) (wind * 0.7);
        });
        TextFx.add("fe_attr_spell", (o, g, t, d) -> o.color = TextFx.cycle(t / 7.0 - g * 0.09, GRIMOIRE));
        TextFx.add("fe_lore_domain", (o, g, t, d) -> {
            o.color = TextFx.cycle(t / 9.0 - g * 0.07, SET_DOMAIN_LORE);
            TextFx.sweep(o, g, t, 0xFFFFFF);
        });
        TextFx.add("fe_bone", (o, g, t, d) -> {
            o.color = 0xEDE6D6;
            double pos = t * 9.0 % 30.0 - g;
            if (pos > 0.0 && pos < 6.0) {
                o.color = TextFx.lerp(o.color, TextFx.cycle(t + g * 0.2, SET_FANTASY),
                        Math.sin(pos / 6.0 * Math.PI));
            }
        });
        TextFx.add("fe_prosper", (o, g, t, d) -> {
            o.color = TextFx.cycle(t / 4.0 - g * 0.1, PROSPER);
            double spark = Math.max(0.0, Math.sin(t * 2.6 + g * 2.2) * Math.sin(t * 1.1 + g * 4.7));
            o.color = TextFx.lerp(o.color, 0xFFFFFF, spark * spark);
            o.dy -= (float) (spark * 1.2);
        });
        TextFx.add("fe_faded", (o, g, t, d) -> {
            o.color = TextFx.cycle(t / 10.0 - g * 0.06, FADED);
            o.dy += (float) (Math.sin(t * 1.1 + g * 0.5) * 0.6);
        });
        TextFx.add("fe_spell_star", (o, g, t, d) -> star(o, g, t));
        TextFx.add("fe_spell_multistar", (o, g, t, d) -> {
            star(o, g, t);
            TextFx.sweep(o, g, t * 1.7, 0xFFFFFF);
            TextFx.sweep(o, g, t * 1.7 + 2.0, 0xFFD6F0);
        });
        TextFx.add("fe_spell_timestop", (o, g, t, d) -> {
            double p = t % 5.0;
            boolean stopped = p > 3.5;
            double time = stopped ? t - (p - 3.5) : t; // 停止中は時刻を固定する
            o.color = TextFx.cycle(time / 3.0 + g * 0.12, TIME);
            o.dy += (float) Math.sin(time * 3.0 + g * 0.9);
            if (stopped) {
                o.color = TextFx.lerp(o.color, 0x8890A0, 0.6);
            }
        });
        TextFx.add("fe_spell_eldritch", (o, g, t, d) -> {
            o.color = TextFx.cycle(t / 4.0 + g * 0.1, ELDRITCH);
            o.outline = 0x1A0A2E;
            double pos = t * 9.0 % 24.0 - g;
            if (pos > 0.0 && pos < 4.0) {
                double k = Math.sin(pos / 4.0 * Math.PI);
                o.dx += (float) (Math.sin(t * 18.0 + g * 2.0) * 0.9 * k);
                o.scale *= (float) (1.0 + 0.12 * k);
            }
        });
        TextFx.add("fe_spell_shield", (o, g, t, d) -> {
            o.color = TextFx.cycle(t / 6.0 - g * 0.05, SHIELD);
            o.outline = 0x1E2A55;
            double pos = t * 6.0 % 22.0 - g;
            if (pos > 0.0 && pos < 5.0) {
                o.color = TextFx.lerp(o.color, 0xFFFFFF, Math.sin(pos / 5.0 * Math.PI));
            }
        });
        TextFx.add("fe_uom", (o, g, t, d) -> uom(o, g, t, d));
    }

    private static void grimoire(GlyphState o, int g, double t) {
        o.color = TextFx.cycle(t / 7.0 - g * 0.09, GRIMOIRE);
        o.outline = 0x14163A;
        o.dy += (float) (Math.sin(t * 1.6 + g * 0.6) * 0.8);
        double page = t * 8.0 % 26.0 - g;
        if (page > 0.0 && page < 3.0) {
            double k = Math.sin(page / 3.0 * Math.PI);
            o.color = TextFx.lerp(o.color, 0xFFFFFF, k);
            o.dy -= (float) (1.4 * k);
        }
    }

    private static void star(GlyphState o, int g, double t) {
        o.color = TextFx.cycle(t / 6.0 + g * 0.1, STAR);
        double spark = Math.max(0.0, Math.sin(t * 2.4 + g * 2.6) * Math.sin(t * 0.9 + g * 5.1));
        o.color = TextFx.lerp(o.color, 0xFFFFFF, spark * spark);
    }

    /** 剣の装飾(fe_apex)を土台に、形態ごとの表現を重ねる。 */
    private static void uom(GlyphState o, int g, double t, double d) {
        long now = Util.getMillis();
        UomState.update(now);
        switch (UomState.state) {
            case UomState.COLLAPSE -> {
                TextFx.apex(o, g, t * 1.6, d);
                o.outline = TextFx.cycle(t / 2.0 + g * 0.3, COLLAPSE_OUTLINE);
                int h = hash((int) (t * 14.0), g);
                o.dx += ((h & 7) - 3.5f) * 0.16f;
                o.dy += ((h >> 3 & 7) - 3.5f) * 0.2f;
                double p = t % 5.0;
                if (p < 0.5) {
                    shatter(o, g, p / 0.5, 2.5f);
                }
                word(o, g, t % 3.5, 0.55, COLLAPSE_WORD);
            }
            case UomState.END -> {
                TextFx.apex(o, g, t * 2.5, d);
                double beat = 0.5 - 0.5 * Math.cos(UomState.pulsePhase * Math.PI * 2.0);
                o.color = TextFx.lerp(o.color, 0xFFFFFF, beat * beat);
                o.outline = TextFx.lerp(0x2A0A3A, 0xC98AE0, beat);
                o.scale *= (float) (1.0 + 0.12 * beat);
                int h = hash((int) (t * 18.0), g);
                float shake = 0.1f + 0.25f * UomState.progress;
                o.dx += ((h & 7) - 3.5f) * shake;
                o.dy += ((h >> 3 & 7) - 3.5f) * shake;
                double p = t % 3.0;
                if (p < 0.8) {
                    shatter(o, g, p / 0.8, 3.0f);
                }
                word(o, g, (t + 1.2) % 2.5, 0.7, END_WORD);
            }
            default -> {
                TextFx.apex(o, g, t, d);
                o.color = TextFx.cycle(t / 8.0 - g * 0.05, ORDER);
                o.outline = 0x3A2A6E;
                double pos = t * 10.0 % 16.0 - g;
                if (pos > 0.0 && pos < 3.0) {
                    double k = Math.sin(pos / 3.0 * Math.PI);
                    o.color = TextFx.lerp(o.color, 0xFFFFFF, k);
                    o.scale *= (float) (1.0 + 0.14 * k);
                    o.dy -= (float) k;
                }
            }
        }
        long since = now - UomState.changedAt;
        if (since < 700L) {
            shatter(o, g, since / 700.0, 3.5f); // 形態が変わる瞬間に砕けて組み直す
        }
    }

    /** かな・漢字だけを指定の言葉に化けさせる。括弧はそのまま。 */
    private static void word(GlyphState o, int g, double phase, double length, String word) {
        if (phase < length && o.origCp >= 0x3040 && o.origCp < 0xFF00) {
            o.cp = word.charAt((g + word.length() - 1) % word.length());
        }
    }

    private static void rune(GlyphState o, int g, double t) {
        o.cp = RUNES.charAt((int) ((g * 5 + (long) (t * 14.0)) % RUNES.length()));
    }

    private static void unrest(GlyphState o, int g, double t, double k) {
        o.color = TextFx.lerp(o.color, 0x9A3DDB, k);
        int h = hash((int) (t * 24.0), g);
        o.dx += (float) (((h & 7) - 3.5) * 0.25 * k);
        o.dy += (float) (((h >> 3 & 7) - 3.5) * 0.25 * k);
    }

    private static void shatter(GlyphState o, int g, double x, float spread) {
        float s = (float) Math.sin(x * Math.PI);
        o.shatter = s;
        o.shatterSpread = s * spread;
        o.shatterGrid = 2;
        o.shatterSeed = g;
    }

    private static double bump(double x, double center) {
        double v = (x - center) / 0.07;
        return Math.exp(-v * v);
    }

    static int hash(int a, int b) {
        int h = a * 73856093 ^ b * 19349663;
        h ^= h >>> 13;
        h *= 1540483477;
        return h ^ h >>> 15;
    }
}
