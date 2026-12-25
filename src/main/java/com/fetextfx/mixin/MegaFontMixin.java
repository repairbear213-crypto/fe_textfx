package com.fetextfx.mixin;

import com.fetextfx.client.DecoratedText;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 本体の独自フォントが装飾を上書きしないよう、装飾済みの文字は通常のフォントで描画する。 */
@Mixin(targets = "com.mega.uom.client.component.MegaFont", remap = false)
public abstract class MegaFontMixin {
    @Inject(method = "m_272191_(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void fetextfx$keepDecoration(FormattedCharSequence text, float x, float y, int color, boolean shadow,
            Matrix4f matrix, MultiBufferSource buffer, Font.DisplayMode mode, int background, int light,
            CallbackInfoReturnable<Integer> cir) {
        if (DecoratedText.isDecorated(text)) {
            cir.setReturnValue(Minecraft.getInstance().font.drawInBatch(text, x, y, color, shadow, matrix,
                    buffer, mode, background, light));
        }
    }
}
