package com.hazchem.supervision.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hazchem.supervision.entity.enterprise.Enterprise;
import com.hazchem.supervision.entity.system.SysUser;
import com.hazchem.supervision.entity.vehicle.Personnel;
import com.hazchem.supervision.entity.vehicle.Vehicle;
import com.hazchem.supervision.mapper.enterprise.EnterpriseMapper;
import com.hazchem.supervision.mapper.system.SysUserMapper;
import com.hazchem.supervision.mapper.vehicle.PersonnelMapper;
import com.hazchem.supervision.mapper.vehicle.VehicleMapper;
import com.hazchem.supervision.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class QualificationTask {

    private final PersonnelMapper personnelMapper;
    private final VehicleMapper vehicleMapper;
    private final EnterpriseMapper enterpriseMapper;
    private final SysUserMapper sysUserMapper;
    private final MessageService messageService;

    private static final int PERSONNEL_STATUS_VALID = 1;
    private static final int PERSONNEL_STATUS_EXPIRED = 2;
    private static final int VEHICLE_STATUS_VALID = 1;
    private static final int VEHICLE_STATUS_EXPIRED = 2;
    private static final int PERSONNEL_TYPE_DRIVER = 1;
    private static final int PERSONNEL_TYPE_ESCORTER = 2;
    private static final int REMIND_DAYS_30 = 30;
    private static final int REMIND_DAYS_7 = 7;

    @Scheduled(cron = "0 0 9 * * ?")
    @Async("taskExecutor")
    public void qualificationExpiryReminder() {
        log.info("开始执行资质有效期提醒定时任务");
        long startTime = System.currentTimeMillis();

        try {
            LocalDate today = LocalDate.now();

            int personnel30Count = checkPersonnelQualification(today, REMIND_DAYS_30, false);
            int personnel7Count = checkPersonnelQualification(today, REMIND_DAYS_7, true);
            int personnelExpiredCount = expirePersonnelQualification(today);

            int vehicleInsurance30Count = checkVehicleInsurance(today, REMIND_DAYS_30, false);
            int vehicleInsurance7Count = checkVehicleInsurance(today, REMIND_DAYS_7, true);
            int vehicleInsuranceExpiredCount = expireVehicleInsurance(today);

            int vehicleInspection30Count = checkVehicleInspection(today, REMIND_DAYS_30, false);
            int vehicleInspection7Count = checkVehicleInspection(today, REMIND_DAYS_7, true);
            int vehicleInspectionExpiredCount = expireVehicleInspection(today);

            long costTime = System.currentTimeMillis() - startTime;
            log.info("资质有效期提醒定时任务执行完成。人员资质：30天提醒{}个，7天提醒{}个，过期{}个；车辆保险：30天提醒{}个，7天提醒{}个，过期{}个；车辆年检：30天提醒{}个，7天提醒{}个，过期{}个。耗时：{}ms",
                    personnel30Count, personnel7Count, personnelExpiredCount,
                    vehicleInsurance30Count, vehicleInsurance7Count, vehicleInsuranceExpiredCount,
                    vehicleInspection30Count, vehicleInspection7Count, vehicleInspectionExpiredCount,
                    costTime);
        } catch (Exception e) {
            log.error("资质有效期提醒定时任务执行异常", e);
        }
    }

    private int checkPersonnelQualification(LocalDate today, int days, boolean isUrgent) {
        LocalDate remindDate = today.plusDays(days);
        LocalDate startDate = isUrgent ? today : today.plusDays(REMIND_DAYS_7 + 1);

        LambdaQueryWrapper<Personnel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Personnel::getStatus, PERSONNEL_STATUS_VALID)
                .isNotNull(Personnel::getQualificationExpireDate)
                .gt(Personnel::getQualificationExpireDate, startDate)
                .le(Personnel::getQualificationExpireDate, remindDate);

        List<Personnel> personnelList = personnelMapper.selectList(wrapper);
        if (personnelList.isEmpty()) {
            log.info("没有{}天内人员资质到期记录", days);
            return 0;
        }

        log.info("找到 {} 个{}天内人员资质到期记录", personnelList.size(), days);

        int count = 0;
        for (Personnel personnel : personnelList) {
            try {
                Enterprise enterprise = enterpriseMapper.selectById(personnel.getEnterpriseId());
                if (enterprise == null) {
                    continue;
                }

                long daysUntilExpiry = ChronoUnit.DAYS.between(today, personnel.getQualificationExpireDate());
                String typeName = personnel.getType() == PERSONNEL_TYPE_DRIVER ? "驾驶员" :
                        personnel.getType() == PERSONNEL_TYPE_ESCORTER ? "押运员" : "人员";

                String title = isUrgent ? "【紧急】人员资质即将到期提醒" : "人员资质即将到期提醒";
                String content = String.format("%s企业 %s 的%s %s（证件号：%s）资质将在 %d 天后到期（有效期至：%s），请及时办理换证手续。",
                        isUrgent ? "紧急提醒：" : "",
                        enterprise.getName(), typeName, personnel.getName(),
                        personnel.getQualificationNo(), daysUntilExpiry, personnel.getQualificationExpireDate());

                List<Long> receiverIds = getEnterpriseReceiverIds(enterprise);

                messageService.pushByBusinessType("qualification", personnel.getId(), title, content, receiverIds);

                count++;
                log.info("已发送人员资质{}天到期提醒，人员ID：{}，姓名：{}", days, personnel.getId(), personnel.getName());
            } catch (Exception e) {
                log.error("发送人员资质{}天到期提醒失败，人员ID：{}", days, personnel.getId(), e);
            }
        }

        return count;
    }

    private int expirePersonnelQualification(LocalDate today) {
        LambdaQueryWrapper<Personnel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Personnel::getStatus, PERSONNEL_STATUS_VALID)
                .isNotNull(Personnel::getQualificationExpireDate)
                .lt(Personnel::getQualificationExpireDate, today);

        List<Personnel> personnelList = personnelMapper.selectList(wrapper);
        if (personnelList.isEmpty()) {
            log.info("没有过期的人员资质需要处理");
            return 0;
        }

        log.info("找到 {} 个已过期的人员资质", personnelList.size());

        LambdaUpdateWrapper<Personnel> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Personnel::getStatus, PERSONNEL_STATUS_VALID)
                .isNotNull(Personnel::getQualificationExpireDate)
                .lt(Personnel::getQualificationExpireDate, today)
                .set(Personnel::getStatus, PERSONNEL_STATUS_EXPIRED);

        int count = personnelMapper.update(null, updateWrapper);

        for (Personnel personnel : personnelList) {
            try {
                Enterprise enterprise = enterpriseMapper.selectById(personnel.getEnterpriseId());
                if (enterprise == null) {
                    continue;
                }

                String typeName = personnel.getType() == PERSONNEL_TYPE_DRIVER ? "驾驶员" :
                        personnel.getType() == PERSONNEL_TYPE_ESCORTER ? "押运员" : "人员";

                String title = "人员资质已过期提醒";
                String content = String.format("企业 %s 的%s %s（证件号：%s）资质已过期（有效期至：%s），请立即安排该人员停止相关作业并尽快办理换证手续。",
                        enterprise.getName(), typeName, personnel.getName(),
                        personnel.getQualificationNo(), personnel.getQualificationExpireDate());

                List<Long> receiverIds = getEnterpriseReceiverIds(enterprise);

                messageService.pushByBusinessType("qualification", personnel.getId(), title, content, receiverIds);

                log.info("已发送人员资质过期提醒，人员ID：{}，姓名：{}", personnel.getId(), personnel.getName());
            } catch (Exception e) {
                log.error("发送人员资质过期提醒失败，人员ID：{}", personnel.getId(), e);
            }
        }

        return count;
    }

    private int checkVehicleInsurance(LocalDate today, int days, boolean isUrgent) {
        LocalDate remindDate = today.plusDays(days);
        LocalDate startDate = isUrgent ? today : today.plusDays(REMIND_DAYS_7 + 1);

        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Vehicle::getStatus, VEHICLE_STATUS_VALID)
                .isNotNull(Vehicle::getInsuranceExpire)
                .gt(Vehicle::getInsuranceExpire, startDate)
                .le(Vehicle::getInsuranceExpire, remindDate);

        List<Vehicle> vehicleList = vehicleMapper.selectList(wrapper);
        if (vehicleList.isEmpty()) {
            log.info("没有{}天内车辆保险到期记录", days);
            return 0;
        }

        log.info("找到 {} 个{}天内车辆保险到期记录", vehicleList.size(), days);

        int count = 0;
        for (Vehicle vehicle : vehicleList) {
            try {
                Enterprise enterprise = enterpriseMapper.selectById(vehicle.getEnterpriseId());
                if (enterprise == null) {
                    continue;
                }

                long daysUntilExpiry = ChronoUnit.DAYS.between(today, vehicle.getInsuranceExpire());

                String title = isUrgent ? "【紧急】车辆保险即将到期提醒" : "车辆保险即将到期提醒";
                String content = String.format("%s企业 %s 的车辆 %s 保险将在 %d 天后到期（有效期至：%s），请及时办理续保手续。",
                        isUrgent ? "紧急提醒：" : "",
                        enterprise.getName(), vehicle.getPlateNo(), daysUntilExpiry, vehicle.getInsuranceExpire());

                List<Long> receiverIds = getEnterpriseReceiverIds(enterprise);

                messageService.pushByBusinessType("vehicle_insurance", vehicle.getId(), title, content, receiverIds);

                count++;
                log.info("已发送车辆保险{}天到期提醒，车辆ID：{}，车牌号：{}", days, vehicle.getId(), vehicle.getPlateNo());
            } catch (Exception e) {
                log.error("发送车辆保险{}天到期提醒失败，车辆ID：{}", days, vehicle.getId(), e);
            }
        }

        return count;
    }

    private int expireVehicleInsurance(LocalDate today) {
        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Vehicle::getStatus, VEHICLE_STATUS_VALID)
                .isNotNull(Vehicle::getInsuranceExpire)
                .lt(Vehicle::getInsuranceExpire, today);

        List<Vehicle> vehicleList = vehicleMapper.selectList(wrapper);
        if (vehicleList.isEmpty()) {
            log.info("没有过期的车辆保险需要处理");
            return 0;
        }

        log.info("找到 {} 个已过期的车辆保险", vehicleList.size());

        LambdaUpdateWrapper<Vehicle> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Vehicle::getStatus, VEHICLE_STATUS_VALID)
                .isNotNull(Vehicle::getInsuranceExpire)
                .lt(Vehicle::getInsuranceExpire, today)
                .set(Vehicle::getStatus, VEHICLE_STATUS_EXPIRED);

        int count = vehicleMapper.update(null, updateWrapper);

        for (Vehicle vehicle : vehicleList) {
            try {
                Enterprise enterprise = enterpriseMapper.selectById(vehicle.getEnterpriseId());
                if (enterprise == null) {
                    continue;
                }

                String title = "车辆保险已过期提醒";
                String content = String.format("企业 %s 的车辆 %s 保险已过期（有效期至：%s），请立即停止该车辆的运输作业并尽快办理续保手续。",
                        enterprise.getName(), vehicle.getPlateNo(), vehicle.getInsuranceExpire());

                List<Long> receiverIds = getEnterpriseReceiverIds(enterprise);

                messageService.pushByBusinessType("vehicle_insurance", vehicle.getId(), title, content, receiverIds);

                log.info("已发送车辆保险过期提醒，车辆ID：{}，车牌号：{}", vehicle.getId(), vehicle.getPlateNo());
            } catch (Exception e) {
                log.error("发送车辆保险过期提醒失败，车辆ID：{}", vehicle.getId(), e);
            }
        }

        return count;
    }

    private int checkVehicleInspection(LocalDate today, int days, boolean isUrgent) {
        LocalDate remindDate = today.plusDays(days);
        LocalDate startDate = isUrgent ? today : today.plusDays(REMIND_DAYS_7 + 1);

        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Vehicle::getStatus, VEHICLE_STATUS_VALID)
                .isNotNull(Vehicle::getInspectionExpire)
                .gt(Vehicle::getInspectionExpire, startDate)
                .le(Vehicle::getInspectionExpire, remindDate);

        List<Vehicle> vehicleList = vehicleMapper.selectList(wrapper);
        if (vehicleList.isEmpty()) {
            log.info("没有{}天内车辆年检到期记录", days);
            return 0;
        }

        log.info("找到 {} 个{}天内车辆年检到期记录", vehicleList.size(), days);

        int count = 0;
        for (Vehicle vehicle : vehicleList) {
            try {
                Enterprise enterprise = enterpriseMapper.selectById(vehicle.getEnterpriseId());
                if (enterprise == null) {
                    continue;
                }

                long daysUntilExpiry = ChronoUnit.DAYS.between(today, vehicle.getInspectionExpire());

                String title = isUrgent ? "【紧急】车辆年检即将到期提醒" : "车辆年检即将到期提醒";
                String content = String.format("%s企业 %s 的车辆 %s 年检将在 %d 天后到期（有效期至：%s），请及时办理年检手续。",
                        isUrgent ? "紧急提醒：" : "",
                        enterprise.getName(), vehicle.getPlateNo(), daysUntilExpiry, vehicle.getInspectionExpire());

                List<Long> receiverIds = getEnterpriseReceiverIds(enterprise);

                messageService.pushByBusinessType("vehicle_inspection", vehicle.getId(), title, content, receiverIds);

                count++;
                log.info("已发送车辆年检{}天到期提醒，车辆ID：{}，车牌号：{}", days, vehicle.getId(), vehicle.getPlateNo());
            } catch (Exception e) {
                log.error("发送车辆年检{}天到期提醒失败，车辆ID：{}", days, vehicle.getId(), e);
            }
        }

        return count;
    }

    private int expireVehicleInspection(LocalDate today) {
        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Vehicle::getStatus, VEHICLE_STATUS_VALID)
                .isNotNull(Vehicle::getInspectionExpire)
                .lt(Vehicle::getInspectionExpire, today);

        List<Vehicle> vehicleList = vehicleMapper.selectList(wrapper);
        if (vehicleList.isEmpty()) {
            log.info("没有过期的车辆年检需要处理");
            return 0;
        }

        log.info("找到 {} 个已过期的车辆年检", vehicleList.size());

        for (Vehicle vehicle : vehicleList) {
            try {
                Enterprise enterprise = enterpriseMapper.selectById(vehicle.getEnterpriseId());
                if (enterprise == null) {
                    continue;
                }

                String title = "车辆年检已过期提醒";
                String content = String.format("企业 %s 的车辆 %s 年检已过期（有效期至：%s），请立即停止该车辆的运输作业并尽快办理年检手续。",
                        enterprise.getName(), vehicle.getPlateNo(), vehicle.getInspectionExpire());

                List<Long> receiverIds = getEnterpriseReceiverIds(enterprise);

                messageService.pushByBusinessType("vehicle_inspection", vehicle.getId(), title, content, receiverIds);

                log.info("已发送车辆年检过期提醒，车辆ID：{}，车牌号：{}", vehicle.getId(), vehicle.getPlateNo());
            } catch (Exception e) {
                log.error("发送车辆年检过期提醒失败，车辆ID：{}", vehicle.getId(), e);
            }
        }

        return vehicleList.size();
    }

    private List<Long> getEnterpriseReceiverIds(Enterprise enterprise) {
        List<Long> receiverIds = new ArrayList<>();

        if (enterprise.getSafetyManager() != null) {
            LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.eq(SysUser::getRealName, enterprise.getSafetyManager())
                    .eq(SysUser::getStatus, 1)
                    .last("LIMIT 1");
            SysUser user = sysUserMapper.selectOne(userWrapper);
            if (user != null) {
                receiverIds.add(user.getId());
            }
        }

        if (receiverIds.isEmpty() && enterprise.getEmergencyManager() != null) {
            LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.eq(SysUser::getRealName, enterprise.getEmergencyManager())
                    .eq(SysUser::getStatus, 1)
                    .last("LIMIT 1");
            SysUser user = sysUserMapper.selectOne(userWrapper);
            if (user != null) {
                receiverIds.add(user.getId());
            }
        }

        if (receiverIds.isEmpty()) {
            LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.inSql(SysUser::getId, "SELECT user_id FROM sys_user_role WHERE role_id IN (2, 3, 4)")
                    .eq(SysUser::getStatus, 1);
            List<SysUser> users = sysUserMapper.selectList(userWrapper);
            for (SysUser user : users) {
                receiverIds.add(user.getId());
            }
        }

        return receiverIds;
    }
}
