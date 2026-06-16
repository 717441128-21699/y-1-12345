package com.hazchem.supervision.service;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.dto.alert.AlertAssignDTO;
import com.hazchem.supervision.dto.alert.AlertHandleDTO;
import com.hazchem.supervision.dto.alert.AlertPageQueryDTO;
import com.hazchem.supervision.vo.alert.AlertHandleRecordVO;
import com.hazchem.supervision.vo.alert.AlertVO;
import com.hazchem.supervision.vo.alert.AlertListVO;

import java.util.List;

public interface AlertService {

    PageResult<AlertListVO> pageList(AlertPageQueryDTO queryDTO);

    AlertVO getById(Long id);

    void assignAlert(AlertAssignDTO assignDTO);

    void acceptAlert(Long alertId);

    void arriveScene(Long alertId);

    void handleComplete(AlertHandleDTO handleDTO);

    void closeAlert(Long alertId);

    void upgradeAlert(Long alertId);

    List<AlertHandleRecordVO> getHandleRecords(Long alertId);

    void autoUpgradeAlerts();
}
