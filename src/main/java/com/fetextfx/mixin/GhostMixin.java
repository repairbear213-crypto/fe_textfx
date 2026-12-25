package com.fetextfx.mixin;

import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.RandomSource;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** textmetaの描画に虹色の残像を追加する。 */
@Mixin(targets = "com.repair.textmeta.client.LayeredTextRenderer$Renderer", remap = false)
public abstract class GhostMixin {
    @Shadow
    @Final
    private Font font;
    @Shadow
    @Final
    private MultiBufferSource buf;
    @Shadow
    @Final
    private Font.DisplayMode mode;
    @Shadow
    @Final
    private int light;
    @Shadow
    @Final
    private boolean outline;

    @Inject(method={"drawPiece(Lnet/minecraft/util/FormattedCharSequence;FFILorg/joml/Matrix4f;IZ)V"}, at={@At(value="HEAD")}, cancellable=true, remap=false)
    private void fetextfx$ghost(FormattedCharSequence seq, float px, float py, int col, Matrix4f m, int outlineCol, boolean shadow, CallbackInfo ci) {
        int rgb = col & 0xFFFFFF;
        if (this.outline || rgb >> 16 != 254) {
            return;
        }
        int alpha = col >>> 24;
        int r = (rgb >> 11 & 0x1F) << 3;
        int g = (rgb >> 5 & 0x3F) << 2;
        int b = (rgb & 0x1F) << 3;
        int base = alpha << 24 | (r | r >> 5) << 16 | (g | g >> 6) << 8 | (b | b >> 5);
        RandomSource random = RandomSource.create(Util.getMillis() / 16L);
        int ghostAlpha = 130 * alpha / 255 << 24;
        for (int i = 0; i < 2; ++i) {
            this.font.drawInBatch(seq, px + 0.35f, py + 0.35f, ghostAlpha | random.nextInt(0x1000000), false, m, this.buf, this.mode, 0, this.light);
            this.font.drawInBatch(seq, px - 0.3f, py - 0.3f, ghostAlpha | random.nextInt(0x1000000), false, m, this.buf, this.mode, 0, this.light);
        }
        this.font.drawInBatch(seq, px, py, base, shadow, m, this.buf, this.mode, 0, this.light);
        ci.cancel();
    }
}
