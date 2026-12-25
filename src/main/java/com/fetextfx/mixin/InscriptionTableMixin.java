package com.fetextfx.mixin;

import com.fetextfx.client.SpellNames;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** 銘刻台で Fantasy Ending のスペル名の下線を消す。 */
@Mixin(targets = "io.redspace.ironsspellbooks.gui.inscription_table.InscriptionTableScreen", remap = false)
public abstract class InscriptionTableMixin {
    @Redirect(method = "renderLorePage", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/network/chat/MutableComponent;m_130940_(Lnet/minecraft/ChatFormatting;)Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent fetextfx$noUnderline(MutableComponent name, ChatFormatting format) {
        return format == ChatFormatting.UNDERLINE && SpellNames.isFantasyEnding(name) ? name : name.withStyle(format);
    }
}
