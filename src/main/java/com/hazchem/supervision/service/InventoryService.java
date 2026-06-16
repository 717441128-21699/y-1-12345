package com.hazchem.supervision.service;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.dto.inventory.*;
import com.hazchem.supervision.vo.inventory.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface InventoryService {

    Long addWarehouse(WarehouseAddDTO addDTO);

    void updateWarehouse(WarehouseUpdateDTO updateDTO);

    void deleteWarehouse(Long id);

    WarehouseVO getWarehouseById(Long id);

    PageResult<WarehouseVO> pageWarehouseList(WarehousePageQueryDTO queryDTO);

    List<WarehouseVO> listWarehouse(WarehouseQueryDTO queryDTO);

    PageResult<InventoryVO> pageInventoryList(InventoryPageQueryDTO queryDTO);

    List<InventoryVO> listInventory(InventoryQueryDTO queryDTO);

    InventoryVO getInventoryById(Long id);

    BigDecimal getInventoryQuantity(Long warehouseId, Long chemicalId);

    Long inbound(InboundAddDTO addDTO);

    PageResult<InboundVO> pageInboundList(InboundPageQueryDTO queryDTO);

    InboundVO getInboundById(Long id);

    Long outbound(OutboundAddDTO addDTO);

    PageResult<OutboundVO> pageOutboundList(OutboundPageQueryDTO queryDTO);

    OutboundVO getOutboundById(Long id);

    void stockCheck(Long warehouseId, Long chemicalId, String batchNo, BigDecimal actualQuantity, String remark);

    Long submitUsageApplication(UsageApplicationSubmitDTO submitDTO);

    PageResult<UsageApplicationVO> pageUsageApplicationList(UsageApplicationPageQueryDTO queryDTO);

    UsageApplicationVO getUsageApplicationById(Long id);

    void approveUsageApplication(UsageApprovalDTO approvalDTO);

    void rejectUsageApplication(UsageApprovalDTO approvalDTO);

    void cancelUsageApplication(Long id);

    BigDecimal getHistoricalAvgUsage(Long enterpriseId, Long chemicalId, int months);

    Map<String, BigDecimal> getUsageStatistics(Long enterpriseId, Long chemicalId, int months);
}
