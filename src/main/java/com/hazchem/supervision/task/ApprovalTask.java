package com.hazchem.supervision.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hazchem.supervision.entity.permit.ApprovalRecord;
import com.hazchem.supervision.entity.permit.PermitApplication;
import com.hazchem.supervision.mapper.permit.ApprovalRecordMapper;
import com.hazchem.supervision.mapper.permit.PermitApplicationMapper;
import com.hazchem.supervision.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApprovalTask {

    private final ApprovalRecordMapper approvalRecordMapper;
    private final PermitApplicationMapper permitApplicationMapper;
    private final MessageService messageService;

    private static final int APPROVE_RESULT_PENDING = 0;
    private static final int REMIND_THRESHOLD_HOURS = 2;
    private static final int MSG_TYPE_APPROVAL = 2;
    private static final int PRIORITY_HIGH = 1;

    @Scheduled(fixedRate = 1800000)
    @Async("taskExecutor")
    public void approvalReminder() {
        log.info("开始执行审批催办定时任务");
        long startTime = System.currentTimeMillis();

        try {
            LocalDateTime thresholdTime = LocalDateTime.now().minus(REMIND_THRESHOLD_HOURS, ChronoUnit.HOURS);

            LambdaQueryWrapper<ApprovalRecord> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ApprovalRecord::getApproveResult, APPROVE_RESULT_PENDING)
                    .lt(ApprovalRecord::getCreateTime, thresholdTime)
                    .isNotNull(ApprovalRecord::getApproverId);

            List<ApprovalRecord> records = approvalRecordMapper.selectList(wrapper);

            if (records.isEmpty()) {
                log.info("没有需要催办的审批记录");
                return;
            }

            log.info("找到 {} 条需要催办的审批记录", records.size());

            int remindCount = 0;
            for (ApprovalRecord record : records) {
                try {
                    PermitApplication application = permitApplicationMapper.selectById(record.getApplicationId());
                    if (application == null) {
                        continue;
                    }

                    String title = "审批催办通知";
                    String content = String.format("您有一条待审批的申请需要处理：%s（申请单号：%s），已超过%d小时未处理，请尽快审批。",
                            application.getChemicalName(), application.getApplicationNo(), REMIND_THRESHOLD_HOURS);

                    List<Long> receiverIds = new ArrayList<>();
                    receiverIds.add(record.getApproverId());

                    messageService.pushByBusinessType("approval", record.getId(), title, content, receiverIds);

                    LambdaUpdateWrapper<ApprovalRecord> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(ApprovalRecord::getId, record.getId())
                            .set(ApprovalRecord::getIsReminded, 1)
                            .set(ApprovalRecord::getRemindCount, record.getRemindCount() == null ? 1 : record.getRemindCount() + 1)
                            .set(ApprovalRecord::getUpdateTime, LocalDateTime.now());
                    approvalRecordMapper.update(null, updateWrapper);

                    remindCount++;
                    log.info("已发送审批催办通知，审批记录ID：{}，审批人ID：{}", record.getId(), record.getApproverId());
                } catch (Exception e) {
                    log.error("处理审批催办记录失败，记录ID：{}", record.getId(), e);
                }
            }

            long costTime = System.currentTimeMillis() - startTime;
            log.info("审批催办定时任务执行完成，共催办 {} 条记录，耗时：{}ms", remindCount, costTime);
        } catch (Exception e) {
            log.error("审批催办定时任务执行异常", e);
        }
    }
}
