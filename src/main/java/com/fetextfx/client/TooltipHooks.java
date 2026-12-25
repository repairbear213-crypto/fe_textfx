package com.fetextfx.client;

import java.util.List;
import net.minecraft.Util;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.registries.ForgeRegistries;

public final class TooltipHooks {
    private static final String CONCENTRATION = "item.irons_spellbooks.concentration_amulet.desc";

    enum Tier { FANTASY, DREAM, NETHER }

    /** 表示中のツールチップの装備の系統。セットボーナスの配色に使う。 */
    static Tier tier = Tier.FANTASY;

    private TooltipHooks() {
    }

    public static void onRender(RenderTooltipEvent.Pre event) {
        String path = path(event.getItemStack());
        if (path == null) {
            return;
        }
        if (path.startsWith("dream_shadow_")) {
            tier = Tier.DREAM;
        } else if (path.startsWith("nether_star_")) {
            tier = Tier.NETHER;
        } else {
            tier = Tier.FANTASY;
        }
    }

    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        String path = path(stack);
        List<Component> lines = event.getToolTip();
        if (path == null || lines.isEmpty()) {
            return;
        }
        switch (path) {
            case "star_particle_sword", "star_particle_bow", "star_particle_helmet", "star_particle_chestplate",
                    "star_particle_leggings", "star_particle_boots" -> lines.add(1,
                    Component.translatable("fe_textfx.star_particle_common_lore").withStyle(ChatFormatting.GRAY));
            case "ultimate_magic_spell_book" -> {
                for (int i = 0; i < lines.size(); i++) {
                    lines.set(i, decorateConcentration(lines.get(i)));
                }
                // 予兆のあとに0.7秒だけ、名前が別の名前に化ける
                if (!stack.hasCustomHoverName() && SpellbookGlitch.onTooltip(Util.getMillis())) {
                    lines.set(0, Component.translatable("fe_textfx.spellbook_glitched")
                            .withStyle(lines.get(0).getStyle()));
                }
            }
            default -> {
            }
        }
    }

    /**
     * 「長い詠唱が中断されなくなる」はアミュレットと共通の文章なので、スペルブックの表示だけを
     * 装飾用のキーで包む。元の翻訳はそのまま使う。
     */
    private static Component decorateConcentration(Component line) {
        if (line.getContents() instanceof TranslatableContents contents && CONCENTRATION.equals(contents.getKey())) {
            return Component.translatable("fe_textfx.spellbook_concentration", line);
        }
        List<Component> siblings = line.getSiblings();
        for (int i = 0; i < siblings.size(); i++) {
            Component child = siblings.get(i);
            Component decorated = decorateConcentration(child);
            if (decorated != child) {
                siblings.set(i, decorated);
            }
        }
        return line;
    }

    private static String path(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return id != null && "fantasy_ending".equals(id.getNamespace()) ? id.getPath() : null;
    }
}
