package com.fetextfx.mixin;

import com.fetextfx.client.DecoratedText;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 本体の独自カラーの再描画が、装飾済みの文字に重ならないようにする。 */
@Mixin(targets = "com.mega.uom.client.component.MinecraftFont", remap = false)
public abstract class MinecraftFontMixin {
    @Inject(method = "m_272191_(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void fetextfx$keepDecoration(FormattedCharSequence text, float x, float y, int color, boolean shadow,
            Matrix4f matrix, MultiBufferSource buffer, Font.DisplayMode mode, int background, int light,
            CallbackInfoReturnable<Integer> cir) {
        if (DecoratedText.isDecorated(text)) {
            cir.setReturnValue((int) (x + ((Font) (Object) this).width(text)) + (shadow ? 1 : 0));
        }
    }
}
