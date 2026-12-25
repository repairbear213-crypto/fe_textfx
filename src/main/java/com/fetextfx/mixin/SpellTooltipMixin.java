package com.fetextfx.mixin;

import com.fetextfx.client.SpellNames;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 銘刻台のスペル説明の見出しを、下線なしの装飾付きの名前にする。 */
@Mixin(targets = "io.redspace.ironsspellbooks.util.TooltipsUtils", remap = false)
public abstract class SpellTooltipMixin {
    @Inject(method = "createSpellDescriptionTooltip", at = @At("RETURN"), remap = false)
    private static void fetextfx$title(@Coerce Object spell, Font font,
            CallbackInfoReturnable<List<FormattedCharSequence>> cir) {
        String id;
        try {
            id = (String) spell.getClass().getMethod("getComponentId").invoke(spell);
        } catch (ReflectiveOperationException e) {
            return;
        }
        List<FormattedCharSequence> lines = cir.getReturnValue();
        if (!id.startsWith(SpellNames.PREFIX) || lines.isEmpty()) {
            return;
        }
        Component name = Component.translatable(id);
        StringBuilder shown = new StringBuilder();
        lines.get(0).accept((index, style, codePoint) -> {
            shown.appendCodePoint(codePoint);
            return true;
        });
        // 未習得で名前が伏せられている場合はそのままにする
        if (shown.toString().equals(name.getString())) {
            lines.set(0, name.getVisualOrderText());
        }
    }
}
