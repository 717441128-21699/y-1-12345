package com.hazchem.supervision.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.dto.inventory.*;
import com.hazchem.supervision.entity.enterprise.Enterprise;
import com.hazchem.supervision.entity.inventory.*;
import com.hazchem.supervision.exception.BusinessException;
import com.hazchem.supervision.mapper.enterprise.EnterpriseMapper;
import com.hazchem.supervision.mapper.inventory.*;
import com.hazchem.supervision.service.InventoryService;
import com.hazchem.supervision.util.SecurityUtils;
import com.hazchem.supervision.vo.inventory.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final WarehouseMapper warehouseMapper;
    private final InventoryMapper inventoryMapper;
    private final InboundMapper inboundMapper;
    private final OutboundMapper outboundMapper;
    private final UsageApplicationMapper usageApplicationMapper;
    private final EnterpriseMapper enterpriseMapper;

    private static final int STATUS_DRAFT = 0;
    private static final int STATUS_PENDING = 1;
    private static final int STATUS_APPROVED = 2;
    private static final int STATUS_REJECTED = 3;
    private static final int STATUS_OUTBOUND = 4;
    private static final int STATUS_CANCELLED = 5;

    private static final int SOURCE_TYPE_PURCHASE = 1;
    private static final int SOURCE_TYPE_PRODUCTION = 2;
    private static final int SOURCE_TYPE_TRANSFER = 3;
    private static final int SOURCE_TYPE_USAGE = 4;

    private static final BigDecimal OVER_LIMIT_RATIO = new BigDecimal("1.5");

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addWarehouse(WarehouseAddDTO addDTO) {
        if (StrUtil.isNotBlank(addDTO.getCode())) {
            LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Warehouse::getCode, addDTO.getCode());
            if (warehouseMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("仓库编码已存在");
            }
        }

        Warehouse warehouse = BeanUtil.copyProperties(addDTO, Warehouse.class);
        if (warehouse.getStatus() == null) {
            warehouse.setStatus(1);
        }
        warehouseMapper.insert(warehouse);
        return warehouse.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateWarehouse(WarehouseUpdateDTO updateDTO) {
        Warehouse warehouse = warehouseMapper.selectById(updateDTO.getId());
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }

        if (StrUtil.isNotBlank(updateDTO.getCode())) {
            LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Warehouse::getCode, updateDTO.getCode());
            wrapper.ne(Warehouse::getId, updateDTO.getId());
            if (warehouseMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("仓库编码已存在");
            }
        }

        BeanUtil.copyProperties(updateDTO, warehouse);
        warehouseMapper.updateById(warehouse);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteWarehouse(Long id) {
        Warehouse warehouse = warehouseMapper.selectById(id);
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }

        LambdaQueryWrapper<Inventory> invWrapper = new LambdaQueryWrapper<>();
        invWrapper.eq(Inventory::getWarehouseId, id);
        if (inventoryMapper.selectCount(invWrapper) > 0) {
            throw new BusinessException("仓库下存在库存，无法删除");
        }

        warehouseMapper.deleteById(id);
    }

    @Override
    public WarehouseVO getWarehouseById(Long id) {
        Warehouse warehouse = warehouseMapper.selectById(id);
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }
        return convertToWarehouseVO(warehouse);
    }

    @Override
    public PageResult<WarehouseVO> pageWarehouseList(WarehousePageQueryDTO queryDTO) {
        Page<Warehouse> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<Warehouse> wrapper = buildWarehouseQueryWrapper(queryDTO);
        wrapper.orderByDesc(Warehouse::getCreateTime);
        warehouseMapper.selectPage(page, wrapper);

        List<WarehouseVO> records = new ArrayList<>();
        for (Warehouse warehouse : page.getRecords()) {
            records.add(convertToWarehouseVO(warehouse));
        }

        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public List<WarehouseVO> listWarehouse(WarehouseQueryDTO queryDTO) {
        LambdaQueryWrapper<Warehouse> wrapper = buildWarehouseQueryWrapper(queryDTO);
        wrapper.orderByDesc(Warehouse::getCreateTime);
        List<Warehouse> list = warehouseMapper.selectList(wrapper);

        List<WarehouseVO> result = new ArrayList<>();
        for (Warehouse warehouse : list) {
            result.add(convertToWarehouseVO(warehouse));
        }
        return result;
    }

    @Override
    public PageResult<InventoryVO> pageInventoryList(InventoryPageQueryDTO queryDTO) {
        Page<Inventory> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<Inventory> wrapper = buildInventoryQueryWrapper(queryDTO);
        wrapper.orderByDesc(Inventory::getCreateTime);
        inventoryMapper.selectPage(page, wrapper);

        List<InventoryVO> records = new ArrayList<>();
        for (Inventory inventory : page.getRecords()) {
            records.add(convertToInventoryVO(inventory));
        }

        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public List<InventoryVO> listInventory(InventoryQueryDTO queryDTO) {
        LambdaQueryWrapper<Inventory> wrapper = buildInventoryQueryWrapper(queryDTO);
        wrapper.orderByDesc(Inventory::getCreateTime);
        List<Inventory> list = inventoryMapper.selectList(wrapper);

        List<InventoryVO> result = new ArrayList<>();
        for (Inventory inventory : list) {
            result.add(convertToInventoryVO(inventory));
        }
        return result;
    }

    @Override
    public InventoryVO getInventoryById(Long id) {
        Inventory inventory = inventoryMapper.selectById(id);
        if (inventory == null) {
            throw new BusinessException("库存记录不存在");
        }
        return convertToInventoryVO(inventory);
    }

    @Override
    public BigDecimal getInventoryQuantity(Long warehouseId, Long chemicalId) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Inventory::getWarehouseId, warehouseId);
        wrapper.eq(Inventory::getChemicalId, chemicalId);
        wrapper.eq(Inventory::getStatus, 1);
        List<Inventory> list = inventoryMapper.selectList(wrapper);

        BigDecimal total = BigDecimal.ZERO;
        for (Inventory inv : list) {
            if (inv.getQuantity() != null) {
                total = total.add(inv.getQuantity());
            }
        }
        return total;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long inbound(InboundAddDTO addDTO) {
        Warehouse warehouse = warehouseMapper.selectById(addDTO.getWarehouseId());
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }

        LambdaQueryWrapper<Inventory> invWrapper = new LambdaQueryWrapper<>();
        invWrapper.eq(Inventory::getWarehouseId, addDTO.getWarehouseId());
        invWrapper.eq(Inventory::getChemicalId, addDTO.getChemicalId());
        invWrapper.eq(Inventory::getBatchNo, addDTO.getBatchNo() != null ? addDTO.getBatchNo() : "");
        Inventory inventory = inventoryMapper.selectOne(invWrapper);

        if (inventory != null) {
            inventory.setQuantity(inventory.getQuantity().add(addDTO.getQuantity()));
            inventory.setLastCheckTime(LocalDateTime.now());
            inventoryMapper.updateById(inventory);
        } else {
            inventory = new Inventory();
            inventory.setWarehouseId(addDTO.getWarehouseId());
            inventory.setChemicalId(addDTO.getChemicalId());
            inventory.setChemicalName(addDTO.getChemicalName());
            inventory.setBatchNo(addDTO.getBatchNo());
            inventory.setQuantity(addDTO.getQuantity());
            inventory.setUnit(addDTO.getUnit());
            inventory.setProductionDate(addDTO.getProductionDate());
            inventory.setExpireDate(addDTO.getExpireDate());
            inventory.setStatus(1);
            inventory.setLastCheckTime(LocalDateTime.now());
            inventoryMapper.insert(inventory);
        }

        Inbound inbound = new Inbound();
        inbound.setInboundNo(generateInboundNo());
        inbound.setWarehouseId(addDTO.getWarehouseId());
        inbound.setEnterpriseId(addDTO.getEnterpriseId());
        inbound.setSourceType(addDTO.getSourceType());
        inbound.setSourceId(addDTO.getSourceId());
        inbound.setChemicalId(addDTO.getChemicalId());
        inbound.setChemicalName(addDTO.getChemicalName());
        inbound.setBatchNo(addDTO.getBatchNo());
        inbound.setQuantity(addDTO.getQuantity());
        inbound.setUnit(addDTO.getUnit());
        inbound.setProductionDate(addDTO.getProductionDate());
        inbound.setExpireDate(addDTO.getExpireDate());
        inbound.setOperatorId(SecurityUtils.getCurrentUserId());
        inbound.setOperatorName(SecurityUtils.getCurrentUsername());
        inbound.setInboundTime(LocalDateTime.now());
        inbound.setStatus(1);
        inbound.setRemark(addDTO.getRemark());
        inboundMapper.insert(inbound);

        return inbound.getId();
    }

    @Override
    public PageResult<InboundVO> pageInboundList(InboundPageQueryDTO queryDTO) {
        Page<Inbound> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<Inbound> wrapper = buildInboundQueryWrapper(queryDTO);
        wrapper.orderByDesc(Inbound::getCreateTime);
        inboundMapper.selectPage(page, wrapper);

        List<InboundVO> records = new ArrayList<>();
        for (Inbound inbound : page.getRecords()) {
            records.add(convertToInboundVO(inbound));
        }

        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public InboundVO getInboundById(Long id) {
        Inbound inbound = inboundMapper.selectById(id);
        if (inbound == null) {
            throw new BusinessException("入库单不存在");
        }
        return convertToInboundVO(inbound);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long outbound(OutboundAddDTO addDTO) {
        Warehouse warehouse = warehouseMapper.selectById(addDTO.getWarehouseId());
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }

        BigDecimal totalInventory = getInventoryQuantity(addDTO.getWarehouseId(), addDTO.getChemicalId());
        if (totalInventory.compareTo(addDTO.getQuantity()) < 0) {
            throw new BusinessException("库存不足，无法出库");
        }

        List<Inventory> inventoryList = getInventoryListSorted(addDTO.getWarehouseId(), addDTO.getChemicalId());
        BigDecimal remainQuantity = addDTO.getQuantity();

        for (Inventory inventory : inventoryList) {
            if (remainQuantity.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            if (inventory.getQuantity().compareTo(remainQuantity) <= 0) {
                remainQuantity = remainQuantity.subtract(inventory.getQuantity());
                inventory.setQuantity(BigDecimal.ZERO);
                inventory.setStatus(0);
            } else {
                inventory.setQuantity(inventory.getQuantity().subtract(remainQuantity));
                remainQuantity = BigDecimal.ZERO;
            }
            inventory.setLastCheckTime(LocalDateTime.now());
            inventoryMapper.updateById(inventory);
        }

        Outbound outbound = new Outbound();
        outbound.setOutboundNo(generateOutboundNo());
        outbound.setWarehouseId(addDTO.getWarehouseId());
        outbound.setEnterpriseId(addDTO.getEnterpriseId());
        outbound.setSourceType(addDTO.getSourceType());
        outbound.setSourceId(addDTO.getSourceId());
        outbound.setChemicalId(addDTO.getChemicalId());
        outbound.setChemicalName(addDTO.getChemicalName());
        outbound.setBatchNo(addDTO.getBatchNo());
        outbound.setQuantity(addDTO.getQuantity());
        outbound.setUnit(addDTO.getUnit());
        outbound.setReceiver(addDTO.getReceiver());
        outbound.setReceiverPhone(addDTO.getReceiverPhone());
        outbound.setOperatorId(SecurityUtils.getCurrentUserId());
        outbound.setOperatorName(SecurityUtils.getCurrentUsername());
        outbound.setOutboundTime(LocalDateTime.now());
        outbound.setStatus(1);
        outbound.setRemark(addDTO.getRemark());
        outboundMapper.insert(outbound);

        return outbound.getId();
    }

    @Override
    public PageResult<OutboundVO> pageOutboundList(OutboundPageQueryDTO queryDTO) {
        Page<Outbound> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<Outbound> wrapper = buildOutboundQueryWrapper(queryDTO);
        wrapper.orderByDesc(Outbound::getCreateTime);
        outboundMapper.selectPage(page, wrapper);

        List<OutboundVO> records = new ArrayList<>();
        for (Outbound outbound : page.getRecords()) {
            records.add(convertToOutboundVO(outbound));
        }

        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public OutboundVO getOutboundById(Long id) {
        Outbound outbound = outboundMapper.selectById(id);
        if (outbound == null) {
            throw new BusinessException("出库单不存在");
        }
        return convertToOutboundVO(outbound);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void stockCheck(Long warehouseId, Long chemicalId, String batchNo, BigDecimal actualQuantity, String remark) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Inventory::getWarehouseId, warehouseId);
        wrapper.eq(Inventory::getChemicalId, chemicalId);
        if (StrUtil.isNotBlank(batchNo)) {
            wrapper.eq(Inventory::getBatchNo, batchNo);
        }
        Inventory inventory = inventoryMapper.selectOne(wrapper);

        if (inventory == null) {
            throw new BusinessException("库存记录不存在");
        }

        inventory.setQuantity(actualQuantity);
        inventory.setLastCheckTime(LocalDateTime.now());
        inventoryMapper.updateById(inventory);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitUsageApplication(UsageApplicationSubmitDTO submitDTO) {
        BigDecimal historicalAvgUsage = getHistoricalAvgUsage(
                submitDTO.getEnterpriseId(),
                submitDTO.getChemicalId(),
                6
        );

        BigDecimal currentInventory = BigDecimal.ZERO;
        if (submitDTO.getWarehouseId() != null) {
            currentInventory = getInventoryQuantity(submitDTO.getWarehouseId(), submitDTO.getChemicalId());
        }

        boolean isOverLimit = false;
        String limitReason = null;

        if (historicalAvgUsage.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal limitQuantity = historicalAvgUsage.multiply(OVER_LIMIT_RATIO);
            if (submitDTO.getApplyQuantity().compareTo(limitQuantity) > 0) {
                isOverLimit = true;
                limitReason = "申请数量超过历史月均用量的1.5倍";
            }
        }

        if (currentInventory.compareTo(submitDTO.getApplyQuantity()) < 0) {
            throw new BusinessException("库存不足，当前库存：" + currentInventory);
        }

        UsageApplication application = new UsageApplication();
        application.setApplicationNo(generateUsageApplicationNo());
        application.setEnterpriseId(submitDTO.getEnterpriseId());
        application.setWarehouseId(submitDTO.getWarehouseId());
        application.setApplicantId(SecurityUtils.getCurrentUserId());
        application.setApplicantName(SecurityUtils.getCurrentUsername());
        application.setApplicantDept(submitDTO.getApplicantDept());
        application.setChemicalId(submitDTO.getChemicalId());
        application.setChemicalName(submitDTO.getChemicalName());
        application.setApplyQuantity(submitDTO.getApplyQuantity());
        application.setUnit(submitDTO.getUnit());
        application.setUsagePurpose(submitDTO.getUsagePurpose());
        application.setUsageDate(submitDTO.getUsageDate());
        application.setHistoricalAvgUsage(historicalAvgUsage);
        application.setCurrentInventory(currentInventory);
        application.setIsOverLimit(isOverLimit ? 1 : 0);
        application.setLimitReason(limitReason);
        application.setStatus(STATUS_PENDING);

        usageApplicationMapper.insert(application);

        return application.getId();
    }

    @Override
    public PageResult<UsageApplicationVO> pageUsageApplicationList(UsageApplicationPageQueryDTO queryDTO) {
        Page<UsageApplication> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<UsageApplication> wrapper = buildUsageApplicationQueryWrapper(queryDTO);
        wrapper.orderByDesc(UsageApplication::getCreateTime);
        usageApplicationMapper.selectPage(page, wrapper);

        List<UsageApplicationVO> records = new ArrayList<>();
        for (UsageApplication application : page.getRecords()) {
            records.add(convertToUsageApplicationVO(application));
        }

        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public UsageApplicationVO getUsageApplicationById(Long id) {
        UsageApplication application = usageApplicationMapper.selectById(id);
        if (application == null) {
            throw new BusinessException("领用申请不存在");
        }
        return convertToUsageApplicationVO(application);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveUsageApplication(UsageApprovalDTO approvalDTO) {
        UsageApplication application = usageApplicationMapper.selectById(approvalDTO.getApplicationId());
        if (application == null) {
            throw new BusinessException("领用申请不存在");
        }

        if (application.getStatus() != STATUS_PENDING) {
            throw new BusinessException("当前状态不允许审批");
        }

        application.setStatus(STATUS_APPROVED);
        application.setApproverId(SecurityUtils.getCurrentUserId());
        application.setApproverName(SecurityUtils.getCurrentUsername());
        application.setApproveOpinion(approvalDTO.getApproveOpinion());
        application.setApproveTime(LocalDateTime.now());
        usageApplicationMapper.updateById(application);

        processOutboundForApplication(application);
    }

    private void processOutboundForApplication(UsageApplication application) {
        if (application.getWarehouseId() == null) {
            return;
        }

        BigDecimal totalInventory = getInventoryQuantity(
                application.getWarehouseId(),
                application.getChemicalId()
        );

        BigDecimal actualQuantity = application.getApplyQuantity();
        if (totalInventory.compareTo(actualQuantity) < 0) {
            actualQuantity = totalInventory;
        }

        if (actualQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        List<Inventory> inventoryList = getInventoryListSorted(
                application.getWarehouseId(),
                application.getChemicalId()
        );
        BigDecimal remainQuantity = actualQuantity;

        for (Inventory inventory : inventoryList) {
            if (remainQuantity.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            if (inventory.getQuantity().compareTo(remainQuantity) <= 0) {
                remainQuantity = remainQuantity.subtract(inventory.getQuantity());
                inventory.setQuantity(BigDecimal.ZERO);
                inventory.setStatus(0);
            } else {
                inventory.setQuantity(inventory.getQuantity().subtract(remainQuantity));
                remainQuantity = BigDecimal.ZERO;
            }
            inventory.setLastCheckTime(LocalDateTime.now());
            inventoryMapper.updateById(inventory);
        }

        Outbound outbound = new Outbound();
        outbound.setOutboundNo(generateOutboundNo());
        outbound.setWarehouseId(application.getWarehouseId());
        outbound.setEnterpriseId(application.getEnterpriseId());
        outbound.setSourceType(SOURCE_TYPE_USAGE);
        outbound.setSourceId(application.getId());
        outbound.setChemicalId(application.getChemicalId());
        outbound.setChemicalName(application.getChemicalName());
        outbound.setQuantity(actualQuantity);
        outbound.setUnit(application.getUnit());
        outbound.setReceiver(application.getApplicantName());
        outbound.setOperatorId(SecurityUtils.getCurrentUserId());
        outbound.setOperatorName(SecurityUtils.getCurrentUsername());
        outbound.setOutboundTime(LocalDateTime.now());
        outbound.setStatus(1);
        outbound.setRemark("领用申请自动出库");
        outboundMapper.insert(outbound);

        application.setActualQuantity(actualQuantity);
        application.setOutboundTime(LocalDateTime.now());
        application.setOperatorId(SecurityUtils.getCurrentUserId());
        application.setOperatorName(SecurityUtils.getCurrentUsername());
        application.setStatus(STATUS_OUTBOUND);
        usageApplicationMapper.updateById(application);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectUsageApplication(UsageApprovalDTO approvalDTO) {
        UsageApplication application = usageApplicationMapper.selectById(approvalDTO.getApplicationId());
        if (application == null) {
            throw new BusinessException("领用申请不存在");
        }

        if (application.getStatus() != STATUS_PENDING) {
            throw new BusinessException("当前状态不允许审批");
        }

        application.setStatus(STATUS_REJECTED);
        application.setApproverId(SecurityUtils.getCurrentUserId());
        application.setApproverName(SecurityUtils.getCurrentUsername());
        application.setApproveOpinion(approvalDTO.getApproveOpinion());
        application.setApproveTime(LocalDateTime.now());
        usageApplicationMapper.updateById(application);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelUsageApplication(Long id) {
        UsageApplication application = usageApplicationMapper.selectById(id);
        if (application == null) {
            throw new BusinessException("领用申请不存在");
        }

        if (application.getStatus() != STATUS_DRAFT && application.getStatus() != STATUS_PENDING) {
            throw new BusinessException("当前状态不允许取消");
        }

        application.setStatus(STATUS_CANCELLED);
        usageApplicationMapper.updateById(application);
    }

    @Override
    public BigDecimal getHistoricalAvgUsage(Long enterpriseId, Long chemicalId, int months) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(months);

        LambdaQueryWrapper<Outbound> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(enterpriseId != null, Outbound::getEnterpriseId, enterpriseId);
        wrapper.eq(chemicalId != null, Outbound::getChemicalId, chemicalId);
        wrapper.eq(Outbound::getSourceType, SOURCE_TYPE_USAGE);
        wrapper.ge(Outbound::getOutboundTime, startDate.atStartOfDay());
        wrapper.lt(Outbound::getOutboundTime, endDate.plusDays(1).atStartOfDay());
        List<Outbound> list = outboundMapper.selectList(wrapper);

        BigDecimal totalUsage = BigDecimal.ZERO;
        for (Outbound outbound : list) {
            if (outbound.getQuantity() != null) {
                totalUsage = totalUsage.add(outbound.getQuantity());
            }
        }

        if (months <= 0) {
            return BigDecimal.ZERO;
        }

        return totalUsage.divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP);
    }

    @Override
    public Map<String, BigDecimal> getUsageStatistics(Long enterpriseId, Long chemicalId, int months) {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        LocalDate endDate = LocalDate.now();

        for (int i = months - 1; i >= 0; i--) {
            LocalDate monthDate = endDate.minusMonths(i);
            String monthKey = monthDate.format(DateTimeFormatter.ofPattern("yyyy-MM"));

            LocalDate monthStart = monthDate.withDayOfMonth(1);
            LocalDate monthEnd = monthDate.withDayOfMonth(monthDate.lengthOfMonth());

            LambdaQueryWrapper<Outbound> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(enterpriseId != null, Outbound::getEnterpriseId, enterpriseId);
            wrapper.eq(chemicalId != null, Outbound::getChemicalId, chemicalId);
            wrapper.eq(Outbound::getSourceType, SOURCE_TYPE_USAGE);
            wrapper.ge(Outbound::getOutboundTime, monthStart.atStartOfDay());
            wrapper.lt(Outbound::getOutboundTime, monthEnd.plusDays(1).atStartOfDay());
            List<Outbound> list = outboundMapper.selectList(wrapper);

            BigDecimal monthUsage = BigDecimal.ZERO;
            for (Outbound outbound : list) {
                if (outbound.getQuantity() != null) {
                    monthUsage = monthUsage.add(outbound.getQuantity());
                }
            }

            result.put(monthKey, monthUsage);
        }

        return result;
    }

    private List<Inventory> getInventoryListSorted(Long warehouseId, Long chemicalId) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Inventory::getWarehouseId, warehouseId);
        wrapper.eq(Inventory::getChemicalId, chemicalId);
        wrapper.eq(Inventory::getStatus, 1);
        wrapper.orderByAsc(Inventory::getExpireDate);
        return inventoryMapper.selectList(wrapper);
    }

    private WarehouseVO convertToWarehouseVO(Warehouse warehouse) {
        WarehouseVO vo = BeanUtil.copyProperties(warehouse, WarehouseVO.class);
        vo.setStorageTypeName(getStorageTypeName(warehouse.getStorageType()));
        vo.setHazardLevelName(getHazardLevelName(warehouse.getHazardLevel()));
        vo.setStatusName(getStatusName(warehouse.getStatus()));

        if (warehouse.getEnterpriseId() != null) {
            Enterprise enterprise = enterpriseMapper.selectById(warehouse.getEnterpriseId());
            if (enterprise != null) {
                vo.setEnterpriseName(enterprise.getName());
            }
        }

        return vo;
    }

    private InventoryVO convertToInventoryVO(Inventory inventory) {
        InventoryVO vo = BeanUtil.copyProperties(inventory, InventoryVO.class);
        vo.setStatusName(getInventoryStatusName(inventory.getStatus()));

        if (inventory.getWarehouseId() != null) {
            Warehouse warehouse = warehouseMapper.selectById(inventory.getWarehouseId());
            if (warehouse != null) {
                vo.setWarehouseName(warehouse.getName());
            }
        }

        return vo;
    }

    private InboundVO convertToInboundVO(Inbound inbound) {
        InboundVO vo = BeanUtil.copyProperties(inbound, InboundVO.class);
        vo.setSourceTypeName(getSourceTypeName(inbound.getSourceType()));
        vo.setStatusName(getInboundStatusName(inbound.getStatus()));

        if (inbound.getWarehouseId() != null) {
            Warehouse warehouse = warehouseMapper.selectById(inbound.getWarehouseId());
            if (warehouse != null) {
                vo.setWarehouseName(warehouse.getName());
            }
        }

        if (inbound.getEnterpriseId() != null) {
            Enterprise enterprise = enterpriseMapper.selectById(inbound.getEnterpriseId());
            if (enterprise != null) {
                vo.setEnterpriseName(enterprise.getName());
            }
        }

        return vo;
    }

    private OutboundVO convertToOutboundVO(Outbound outbound) {
        OutboundVO vo = BeanUtil.copyProperties(outbound, OutboundVO.class);
        vo.setSourceTypeName(getSourceTypeName(outbound.getSourceType()));
        vo.setStatusName(getOutboundStatusName(outbound.getStatus()));

        if (outbound.getWarehouseId() != null) {
            Warehouse warehouse = warehouseMapper.selectById(outbound.getWarehouseId());
            if (warehouse != null) {
                vo.setWarehouseName(warehouse.getName());
            }
        }

        if (outbound.getEnterpriseId() != null) {
            Enterprise enterprise = enterpriseMapper.selectById(outbound.getEnterpriseId());
            if (enterprise != null) {
                vo.setEnterpriseName(enterprise.getName());
            }
        }

        return vo;
    }

    private UsageApplicationVO convertToUsageApplicationVO(UsageApplication application) {
        UsageApplicationVO vo = BeanUtil.copyProperties(application, UsageApplicationVO.class);
        vo.setStatusName(getUsageStatusName(application.getStatus()));

        if (application.getEnterpriseId() != null) {
            Enterprise enterprise = enterpriseMapper.selectById(application.getEnterpriseId());
            if (enterprise != null) {
                vo.setEnterpriseName(enterprise.getName());
            }
        }

        if (application.getWarehouseId() != null) {
            Warehouse warehouse = warehouseMapper.selectById(application.getWarehouseId());
            if (warehouse != null) {
                vo.setWarehouseName(warehouse.getName());
            }
        }

        return vo;
    }

    private LambdaQueryWrapper<Warehouse> buildWarehouseQueryWrapper(WarehouseQueryDTO queryDTO) {
        LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(queryDTO.getName())) {
            wrapper.like(Warehouse::getName, queryDTO.getName());
        }
        if (StrUtil.isNotBlank(queryDTO.getCode())) {
            wrapper.like(Warehouse::getCode, queryDTO.getCode());
        }
        if (queryDTO.getEnterpriseId() != null) {
            wrapper.eq(Warehouse::getEnterpriseId, queryDTO.getEnterpriseId());
        }
        if (queryDTO.getStorageType() != null) {
            wrapper.eq(Warehouse::getStorageType, queryDTO.getStorageType());
        }
        if (queryDTO.getHazardLevel() != null) {
            wrapper.eq(Warehouse::getHazardLevel, queryDTO.getHazardLevel());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Warehouse::getStatus, queryDTO.getStatus());
        }
        return wrapper;
    }

    private LambdaQueryWrapper<Inventory> buildInventoryQueryWrapper(InventoryQueryDTO queryDTO) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        if (queryDTO.getWarehouseId() != null) {
            wrapper.eq(Inventory::getWarehouseId, queryDTO.getWarehouseId());
        }
        if (queryDTO.getChemicalId() != null) {
            wrapper.eq(Inventory::getChemicalId, queryDTO.getChemicalId());
        }
        if (StrUtil.isNotBlank(queryDTO.getChemicalName())) {
            wrapper.like(Inventory::getChemicalName, queryDTO.getChemicalName());
        }
        if (StrUtil.isNotBlank(queryDTO.getBatchNo())) {
            wrapper.like(Inventory::getBatchNo, queryDTO.getBatchNo());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Inventory::getStatus, queryDTO.getStatus());
        }
        return wrapper;
    }

    private LambdaQueryWrapper<Inbound> buildInboundQueryWrapper(InboundQueryDTO queryDTO) {
        LambdaQueryWrapper<Inbound> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(queryDTO.getInboundNo())) {
            wrapper.like(Inbound::getInboundNo, queryDTO.getInboundNo());
        }
        if (queryDTO.getWarehouseId() != null) {
            wrapper.eq(Inbound::getWarehouseId, queryDTO.getWarehouseId());
        }
        if (queryDTO.getEnterpriseId() != null) {
            wrapper.eq(Inbound::getEnterpriseId, queryDTO.getEnterpriseId());
        }
        if (queryDTO.getSourceType() != null) {
            wrapper.eq(Inbound::getSourceType, queryDTO.getSourceType());
        }
        if (queryDTO.getChemicalId() != null) {
            wrapper.eq(Inbound::getChemicalId, queryDTO.getChemicalId());
        }
        if (StrUtil.isNotBlank(queryDTO.getChemicalName())) {
            wrapper.like(Inbound::getChemicalName, queryDTO.getChemicalName());
        }
        if (StrUtil.isNotBlank(queryDTO.getBatchNo())) {
            wrapper.like(Inbound::getBatchNo, queryDTO.getBatchNo());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Inbound::getStatus, queryDTO.getStatus());
        }
        return wrapper;
    }

    private LambdaQueryWrapper<Outbound> buildOutboundQueryWrapper(OutboundQueryDTO queryDTO) {
        LambdaQueryWrapper<Outbound> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(queryDTO.getOutboundNo())) {
            wrapper.like(Outbound::getOutboundNo, queryDTO.getOutboundNo());
        }
        if (queryDTO.getWarehouseId() != null) {
            wrapper.eq(Outbound::getWarehouseId, queryDTO.getWarehouseId());
        }
        if (queryDTO.getEnterpriseId() != null) {
            wrapper.eq(Outbound::getEnterpriseId, queryDTO.getEnterpriseId());
        }
        if (queryDTO.getSourceType() != null) {
            wrapper.eq(Outbound::getSourceType, queryDTO.getSourceType());
        }
        if (queryDTO.getChemicalId() != null) {
            wrapper.eq(Outbound::getChemicalId, queryDTO.getChemicalId());
        }
        if (StrUtil.isNotBlank(queryDTO.getChemicalName())) {
            wrapper.like(Outbound::getChemicalName, queryDTO.getChemicalName());
        }
        if (StrUtil.isNotBlank(queryDTO.getBatchNo())) {
            wrapper.like(Outbound::getBatchNo, queryDTO.getBatchNo());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Outbound::getStatus, queryDTO.getStatus());
        }
        return wrapper;
    }

    private LambdaQueryWrapper<UsageApplication> buildUsageApplicationQueryWrapper(UsageApplicationQueryDTO queryDTO) {
        LambdaQueryWrapper<UsageApplication> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(queryDTO.getApplicationNo())) {
            wrapper.like(UsageApplication::getApplicationNo, queryDTO.getApplicationNo());
        }
        if (queryDTO.getEnterpriseId() != null) {
            wrapper.eq(UsageApplication::getEnterpriseId, queryDTO.getEnterpriseId());
        }
        if (queryDTO.getWarehouseId() != null) {
            wrapper.eq(UsageApplication::getWarehouseId, queryDTO.getWarehouseId());
        }
        if (queryDTO.getApplicantId() != null) {
            wrapper.eq(UsageApplication::getApplicantId, queryDTO.getApplicantId());
        }
        if (queryDTO.getChemicalId() != null) {
            wrapper.eq(UsageApplication::getChemicalId, queryDTO.getChemicalId());
        }
        if (StrUtil.isNotBlank(queryDTO.getChemicalName())) {
            wrapper.like(UsageApplication::getChemicalName, queryDTO.getChemicalName());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(UsageApplication::getStatus, queryDTO.getStatus());
        }
        if (queryDTO.getIsOverLimit() != null) {
            wrapper.eq(UsageApplication::getIsOverLimit, queryDTO.getIsOverLimit());
        }
        return wrapper;
    }

    private String generateInboundNo() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(7);
        return "RK" + dateStr + timestamp;
    }

    private String generateOutboundNo() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(7);
        return "CK" + dateStr + timestamp;
    }

    private String generateUsageApplicationNo() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(7);
        return "LY" + dateStr + timestamp;
    }

    private String getStorageTypeName(Integer storageType) {
        if (storageType == null) {
            return null;
        }
        return switch (storageType) {
            case 1 -> "常温库";
            case 2 -> "冷藏库";
            case 3 -> "防爆库";
            case 4 -> "危化品专用库";
            default -> "未知";
        };
    }

    private String getHazardLevelName(Integer hazardLevel) {
        if (hazardLevel == null) {
            return null;
        }
        return switch (hazardLevel) {
            case 1 -> "低";
            case 2 -> "中";
            case 3 -> "高";
            case 4 -> "极高";
            default -> "未知";
        };
    }

    private String getStatusName(Integer status) {
        if (status == null) {
            return null;
        }
        return status == 1 ? "启用" : "停用";
    }

    private String getInventoryStatusName(Integer status) {
        if (status == null) {
            return null;
        }
        return status == 1 ? "正常" : "耗尽";
    }

    private String getSourceTypeName(Integer sourceType) {
        if (sourceType == null) {
            return null;
        }
        return switch (sourceType) {
            case 1 -> "采购入库";
            case 2 -> "生产入库";
            case 3 -> "调拨入库";
            case 4 -> "领用出库";
            default -> "未知";
        };
    }

    private String getInboundStatusName(Integer status) {
        if (status == null) {
            return null;
        }
        return status == 1 ? "已入库" : "已取消";
    }

    private String getOutboundStatusName(Integer status) {
        if (status == null) {
            return null;
        }
        return status == 1 ? "已出库" : "已取消";
    }

    private String getUsageStatusName(Integer status) {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case 0 -> "草稿";
            case 1 -> "待审批";
            case 2 -> "审批通过";
            case 3 -> "审批驳回";
            case 4 -> "已出库";
            case 5 -> "已取消";
            default -> "未知";
        };
    }
}
