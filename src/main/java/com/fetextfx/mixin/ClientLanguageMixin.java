package com.fetextfx.mixin;

import com.fetextfx.client.LangStyles;
import net.minecraft.client.resources.language.ClientLanguage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 翻訳を取り出すときに、装飾指定を加える。 */
@Mixin(ClientLanguage.class)
public abstract class ClientLanguageMixin {
    // m_118919_ = getOrDefault(String, String)
    @Inject(method = "m_118919_(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;",
            at = @At("RETURN"), cancellable = true, remap = false)
    private void fetextfx$style(String key, String fallback, CallbackInfoReturnable<String> cir) {
        String value = cir.getReturnValue();
        String styled = LangStyles.apply(key, value);
        if (styled != value) {
            cir.setReturnValue(styled);
        }
    }
}
