package com.fetextfx;

import com.fetextfx.client.ClientSetup;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(FeTextFx.MOD_ID)
public final class FeTextFx {
    public static final String MOD_ID = "fe_textfx";

    public FeTextFx() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientSetup.init();
        }
    }
}
