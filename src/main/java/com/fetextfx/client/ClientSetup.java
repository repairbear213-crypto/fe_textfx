package com.fetextfx.client;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;

public final class ClientSetup {
    private ClientSetup() {
    }

    public static void init() {
        ModernUiWarning.addIfMissing();
        TextFx.register();
        ExtraFx.register();
        MinecraftForge.EVENT_BUS.addListener(TooltipHooks::onRender);
        // 他の処理が説明文を追加した後に受け取る
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, TooltipHooks::onTooltip);
        MinecraftForge.EVENT_BUS.addListener(UomState::onJoin);
        MinecraftForge.EVENT_BUS.addListener(UomState::onLeave);
        MinecraftForge.EVENT_BUS.addListener(UomState::onLogout);
        MinecraftForge.EVENT_BUS.addListener(UomState::onNameTag);
        // 本体が体力バーを描き直す前に受け取る
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, UomState::onBossBar);
    }
}
