package com.fetextfx.mixin;

import com.fetextfx.client.SpellNames;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** スペルホイールで Fantasy Ending のスペル名の下線を消す。 */
@Mixin(targets = "io.redspace.ironsspellbooks.gui.overlays.SpellWheelOverlay", remap = false)
public abstract class SpellWheelMixin {
    @Redirect(method = "render", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/network/chat/MutableComponent;m_130948_(Lnet/minecraft/network/chat/Style;)Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent fetextfx$noUnderline(MutableComponent name, Style style) {
        return name.withStyle(SpellNames.isFantasyEnding(name) ? style.withUnderlined(false) : style);
    }
}
