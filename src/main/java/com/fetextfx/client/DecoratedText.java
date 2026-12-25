package com.fetextfx.client;

import com.repair.textmeta.api.TextMetaCodec;
import net.minecraft.util.FormattedCharSequence;

public final class DecoratedText {
    private DecoratedText() {
    }

    /** textmetaの装飾が付いた文字列かどうか。最初の装飾文字が見つかった時点で走査を終える。 */
    public static boolean isDecorated(FormattedCharSequence text) {
        return !text.accept((index, style, codePoint) ->
                style.getInsertion() == null || TextMetaCodec.decodeStack(style.getInsertion()) == null);
    }
}
