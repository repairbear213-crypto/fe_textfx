package com.fetextfx.client;

/** スペルブックの文字化けの時間割。ツールチップを開いた時点から数える。 */
final class SpellbookGlitch {
    static final long OMEN_START = 3500L;
    static final long GLITCH_START = 4700L;
    static final long GLITCH_END = 5400L;
    private static final long CYCLE = 6500L;

    private static long openedAt;
    private static long seenAt;

    private SpellbookGlitch() {
    }

    /** ツールチップの表示ごとに呼ぶ。名前を差し替える時間なら true。 */
    static boolean onTooltip(long now) {
        if (now - seenAt > 200L) {
            openedAt = now;
        }
        seenAt = now;
        long time = (now - openedAt) % CYCLE;
        return time >= GLITCH_START && time < GLITCH_END;
    }

    /** 周期内の経過ミリ秒。ツールチップを開いていなければ -1。 */
    static long time(long now) {
        return now - seenAt > 200L ? -1L : (now - openedAt) % CYCLE;
    }
}
