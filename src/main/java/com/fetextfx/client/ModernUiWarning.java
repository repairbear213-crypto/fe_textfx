package com.fetextfx.client;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoader;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.ModLoadingStage;
import net.minecraftforge.fml.ModLoadingWarning;

/** Modern UI がない場合、Forge の起動時警告画面で知らせる。 */
final class ModernUiWarning {
    private ModernUiWarning() {
    }

    static void addIfMissing() {
        if (!ModList.get().isLoaded("modernui")) {
            ModLoader.get().addWarning(new ModLoadingWarning(
                    ModLoadingContext.get().getActiveContainer().getModInfo(),
                    ModLoadingStage.CONSTRUCT, "fe_textfx.warning.modernui"));
        }
    }
}
