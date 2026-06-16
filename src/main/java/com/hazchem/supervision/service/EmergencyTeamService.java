package com.hazchem.supervision.service;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.dto.emergency.EmergencyTeamAddDTO;
import com.hazchem.supervision.dto.emergency.EmergencyTeamPageQueryDTO;
import com.hazchem.supervision.dto.emergency.EmergencyTeamUpdateDTO;
import com.hazchem.supervision.vo.emergency.EmergencyTeamVO;

import java.math.BigDecimal;
import java.util.List;

public interface EmergencyTeamService {

    PageResult<EmergencyTeamVO> pageList(EmergencyTeamPageQueryDTO queryDTO);

    EmergencyTeamVO getById(Long id);

    void add(EmergencyTeamAddDTO addDTO);

    void update(EmergencyTeamUpdateDTO updateDTO);

    void delete(Long id);

    List<EmergencyTeamVO> listByType(Integer type);

    List<EmergencyTeamVO> findNearestTeams(BigDecimal longitude, BigDecimal latitude, Integer type, Integer limit);

    EmergencyTeamVO findNearestTeam(BigDecimal longitude, BigDecimal latitude, Integer type);
}
