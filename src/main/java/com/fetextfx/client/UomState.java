package com.fetextfx.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;

/**
 * 終焉の守護者の状態(第1形態・第2形態・自爆)を追跡する。
 * ワールド内の全エンティティは走査せず、参加・退出イベントで対象だけを保持する。
 */
public final class UomState {
    static final int ORDER = 0;
    static final int COLLAPSE = 1;
    static final int END = 2;

    private static final String TYPE_ID = "entity.fantasy_ending.ultimate_order_manager";
    private static final int DEATH_TICKS = 1860;
    private static final List<Entity> TRACKED = new ArrayList<>(2);

    private static Entity selected;
    private static long lastUpdate;
    private static Method finalSkill;
    private static Method deathTime;
    private static boolean reflectionFailed;
    private static EntityDataAccessor<Boolean> secondPhase;
    private static boolean phaseUnavailable;

    static int state = ORDER;
    static long changedAt;
    static double pulsePhase;
    static float progress;

    private UomState() {
    }

    public static void onJoin(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        if (event.getLevel().isClientSide() && TYPE_ID.equals(entity.getType().getDescriptionId())) {
            TRACKED.add(entity);
        }
    }

    public static void onLeave(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide() && TRACKED.remove(event.getEntity()) && selected == event.getEntity()) {
            selected = null;
        }
    }

    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        TRACKED.clear();
        selected = null;
        state = ORDER;
    }

    /** 体力バーを描く直前に、そのバーの守護者を選ぶ。 */
    public static void onBossBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
        if (TRACKED.isEmpty()) {
            return;
        }
        UUID id = event.getBossEvent().getId();
        for (Entity entity : TRACKED) {
            if (entity.getUUID().equals(id)) {
                if (selected != entity) {
                    selected = entity;
                    lastUpdate = 0L;
                }
                return;
            }
        }
    }

    /** 状態の再計算は最大でも50ミリ秒に1回。 */
    static void update(long now) {
        if (now - lastUpdate < 50L) {
            return;
        }
        double seconds = Math.min(now - lastUpdate, 100L) / 1000.0;
        lastUpdate = now;
        Entity entity = selected != null ? selected : TRACKED.isEmpty() ? null : TRACKED.get(0);
        int next = ORDER;
        if (entity != null) {
            int left = remaining(entity);
            if (left >= 0) {
                next = END;
                progress = Math.max(0.0f, Math.min(1.0f, 1.0f - left / (float) DEATH_TICKS));
                // 点滅は1秒に2.5回まで
                pulsePhase = (pulsePhase + seconds * (1.0 + 1.5 * progress)) % 1.0;
            } else if (isSecondPhase(entity)) {
                next = COLLAPSE;
            }
        }
        if (next != state) {
            state = next;
            changedAt = Util.getMillis();
        }
    }

    /**
     * 本体が同期している「第2形態になった」記録を読む。
     * HPの割合と違い、自動回復しても戻らない。
     */
    @SuppressWarnings("unchecked")
    private static boolean isSecondPhase(Entity entity) {
        if (phaseUnavailable) {
            return false;
        }
        try {
            if (secondPhase == null) {
                Class<?> type = entity.getClass();
                while (!type.getSimpleName().equals("UomWither")) {
                    type = type.getSuperclass();
                }
                Field field = type.getDeclaredField("SECOND_PHASE");
                field.setAccessible(true);
                secondPhase = (EntityDataAccessor<Boolean>) field.get(null);
            }
            return entity.getEntityData().get(secondPhase);
        } catch (ReflectiveOperationException | RuntimeException e) {
            phaseUnavailable = true;
            return false;
        }
    }

    /** 頭上の名札には装飾を付けない(描画負荷を抑えるため)。 */
    public static void onNameTag(RenderNameTagEvent event) {
        if (TYPE_ID.equals(event.getEntity().getType().getDescriptionId())
                && event.getContent().getContents() instanceof TranslatableContents contents
                && TYPE_ID.equals(contents.getKey())) {
            event.setContent(Component.literal(event.getContent().getString()));
        }
    }

    /** 自爆中なら残り時間(tick)、そうでなければ -1。 */
    private static int remaining(Entity entity) {
        if (reflectionFailed) {
            return -1;
        }
        try {
            if (finalSkill == null) {
                finalSkill = entity.getClass().getMethod("finalSkillComing");
                deathTime = entity.getClass().getMethod("getFinallyDeathTime");
            }
            return (Boolean) finalSkill.invoke(entity) ? Math.max(0, (Integer) deathTime.invoke(entity)) : -1;
        } catch (ReflectiveOperationException | IllegalArgumentException e) {
            reflectionFailed = true;
            return -1;
        }
    }
}
