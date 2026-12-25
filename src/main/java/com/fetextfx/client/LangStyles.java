package com.fetextfx.client;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Fantasy Ending の翻訳文に装飾指定を加える。
 * 言語ファイルの上書きは読み込み順に左右されるため、翻訳を取り出す時点で加工する。
 */
public final class LangStyles {
    private static final String ATTR = "attribute.name.fantasy_ending.";
    private static final String DOMAIN = "item.fantasy_ending.the_domain_of_fade.desc";
    private static final String DOMAIN_REDUCTION = DOMAIN + "2";
    private static final String TWIST = "item.fantasy_ending.twisted_soul_ring.desc_0";

    private static final Map<String, String> STYLES = Map.ofEntries(
            Map.entry(ATTR + "fantasy_ending_damage", "color=#D9B8FF,fx=\"fe_attr_fantasy+fe_rgb_ghost\""),
            Map.entry(ATTR + "fantasy_ending_damage_resistance", "color=#D9B8FF,fx=\"fe_attr_fantasy+fe_rgb_ghost\""),
            Map.entry(ATTR + "dream_shadow_damage", "color=#82B2FF,fx=\"fe_attr_dream+fe_rgb_ghost\""),
            Map.entry(ATTR + "dream_shadow_damage_resistance", "color=#82B2FF,fx=\"fe_attr_dream+fe_rgb_ghost\""),
            Map.entry(ATTR + "outofworld_damage_resistance", "color=#5555FF,fx=\"fe_rgb_ghost\""),
            Map.entry(ATTR + "magic_damage_resistance", "color=#5FE0D0,fx=\"fe_attr_magic\""),
            Map.entry(ATTR + "evasion", "color=#8FE8A8,fx=\"fe_attr_evasion\""),
            Map.entry("attribute.fantasy_ending.fantasy_magic_resist", "color=#6FD0FF,fx=\"fe_attr_spell\""),
            Map.entry("attribute.fantasy_ending.fantasy_spell_power", "color=#6FD0FF,fx=\"fe_attr_spell\""),
            Map.entry(TWIST, "color=#C98AE0,fx=\"fe_twist_name\""));

    private static final Map<String, String> CACHE = new ConcurrentHashMap<>();

    private LangStyles() {
    }

    /** 対象外のキーはそのまま返す。翻訳の取得は頻繁なので、判定は文字列比較だけにする。 */
    public static String apply(String key, String value) {
        String style = STYLES.get(key);
        if (style == null && !key.startsWith(DOMAIN)) {
            return value;
        }
        if (value.contains("{{")) {
            return value;
        }
        if (style != null) {
            return CACHE.computeIfAbsent(key + '\0' + value, k -> wrap(value, style));
        }
        if (key.equals(DOMAIN)) {
            // 行全体に薄紫の流れを付け、「夢幻終焉」だけを強い装飾にする
            return CACHE.computeIfAbsent(key + '\0' + value, k -> "{{" + value
                    .replace("夢幻終焉", "{{夢幻終焉}fx=fe_word_mugen}")
                    .replace("Fantasy Ending", "{{Fantasy Ending}fx=fe_word_mugen}")
                    + "}color=#D9B8FF,fx=\"fe_lore_domain\"}");
        }
        if (key.equals(DOMAIN_REDUCTION) && (value.endsWith(":%s") || value.endsWith("：%s"))) {
            return value.substring(0, value.length() - 3);
        }
        return value;
    }

    /** 先頭の空白は装飾の外に残す。 */
    private static String wrap(String value, String style) {
        String text = value.stripLeading();
        String indent = value.substring(0, value.length() - text.length());
        return indent + "{{" + text.replace("\\", "\\\\").replace("}", "\\}") + "}" + style + "}";
    }
}
