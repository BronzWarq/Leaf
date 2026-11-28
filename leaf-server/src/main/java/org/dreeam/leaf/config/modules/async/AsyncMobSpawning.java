package org.dreeam.leaf.config.modules.async;

import org.dreeam.leaf.config.ConfigModule;
import org.dreeam.leaf.config.ConfigCategory;

public class AsyncMobSpawning extends ConfigModule {

    public String basePath() {
        return ConfigCategory.ASYNC.basePath() + ".async-mob-spawning";
    }

    public static boolean enabled = true;
    public static int maxQueuedTasks = 256;
    public static boolean deferWhenFull = true;
    private static boolean asyncMobSpawningInitialized;

    @Override
    public void onLoaded() {
        globalConfig.addCommentRegionBased(basePath(), """
                Whether or not asynchronous mob spawning should be enabled.
                On servers with many entities, this can improve performance by up to 15%. You must have
                paper's per-player-mob-spawns setting set to true for this to work.
                One quick note - this does not actually spawn mobs async (that would be very unsafe).
                This just offloads some expensive calculations that are required for mob spawning.
                max-queued-tasks bounds stale async spawn-count work. When full, the submitting
                work is deferred by default and retried on a later tick to avoid running the
                calculation on the server thread. This can delay mob spawning while the queue
                is saturated. Set defer-when-full to false to allow inline fallback.""",
            """
                是否异步化生物生成.
                在实体较多的服务器上, 异步生成可最高带来 15% 的性能提升.
                须在Paper配置文件中打开 per-player-mob-spawns 才能生效.
                max-queued-tasks 限制过期的异步生成计数任务. 队列满时默认延迟到之后的 tick 重试，避免在服务器线程执行计算，但队列拥塞时会推迟生物生成. 可将 defer-when-full 设为 false 允许在队列满时回退到服务器线程执行.""");

        // This prevents us from changing the value during a reload.
        if (asyncMobSpawningInitialized) {
            globalConfig.getConfigSection(basePath());
            return;
        }
        asyncMobSpawningInitialized = true;

        enabled = globalConfig.getBoolean(basePath() + ".enabled", enabled);
        maxQueuedTasks = Math.max(1, Math.min(4096,
            globalConfig.getInt(basePath() + ".max-queued-tasks", maxQueuedTasks)));
        deferWhenFull = globalConfig.getBoolean(basePath() + ".defer-when-full", true);
        enabled |= AsyncHighScaleProfile.enabled;
    }
}
