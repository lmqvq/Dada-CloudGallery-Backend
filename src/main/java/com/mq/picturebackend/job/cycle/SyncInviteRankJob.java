package com.mq.picturebackend.job.cycle;

import com.mq.picturebackend.service.InviteRankService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * ClassName：SyncInviteRankJob
 * Package:com.mq.picturebackend.job.cycle
 * Description: 同步邀请排行榜数据到 Redis 定时任务
 * Author：MQQQ
 *
 * @Create:2025/3/30 - 20:30
 * @Version:v1.0
 */
@Component
@Slf4j
public class SyncInviteRankJob {

    @Resource
    private InviteRankService inviteRankService;

    /**
     * 每小时执行一次，同步用户邀请分数到 Redis
     * Cron 表达式: 0 0 * * * ? (每小时的整点执行)
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void syncInviteRank() {
        log.info("开始执行邀请排行榜同步定时任务");
        try {
            inviteRankService.syncAllUserInviteCount();
            log.info("邀请排行榜同步定时任务执行成功");
        } catch (Exception e) {
            log.error("邀请排行榜同步定时任务执行失败", e);
        }
    }
}
