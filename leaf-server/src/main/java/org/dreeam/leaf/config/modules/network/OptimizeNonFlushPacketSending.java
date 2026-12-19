package org.dreeam.leaf.config.modules.network;

import org.dreeam.leaf.config.ConfigModule;
import org.dreeam.leaf.config.ConfigCategory;

public class OptimizeNonFlushPacketSending extends ConfigModule {

    public String basePath() {
        return ConfigCategory.NETWORK.basePath();
    }

    public static boolean enabled = false;
    public static volatile boolean batchTrackerMovementPackets;

    @Override
    public void onLoaded() {
        enabled = globalConfig.getBoolean(basePath() + ".OptimizeNonFlushPacketSending", enabled, globalConfig.pickStringRegionBased("""
                WARNING: This option is NOT compatible with ProtocolLib and may cause
                issues with other plugins that modify packet handling.
                
                Optimizes non-flush packet sending by using Netty's lazyExecute method to avoid
                expensive thread wakeup calls when scheduling packet operations.
                
                Requires server restart to take effect.""",
            """           
                警告: 此选项与 ProtocolLib 不兼容, 并可能导致与其他修改数据包
                处理的插件出现问题.
                
                通过使用 Netty 的 lazyExecute 方法来优化非刷新数据包的发送,
                避免在调度数据包操作时进行昂贵的线程唤醒调用.
                
                需要重启服务器才能生效."""));
        enabled |= org.dreeam.leaf.config.modules.async.AsyncHighScaleProfile.optimizeNonFlushPacketSending;
        batchTrackerMovementPackets = globalConfig.getBoolean(basePath() + ".batch-tracker-movement-packets", false,
            globalConfig.pickStringRegionBased(
                "Queue consecutive entity movement packets in one Netty task per recipient. Leave disabled when plugins depend on intercepting individual send calls.",
                "将同一接收者的连续实体移动包放入一个 Netty 任务。依赖逐次拦截发送的插件应保持此功能关闭。"));
    }
}
