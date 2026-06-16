package com.hazchem.supervision.service;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.dto.enterprise.EnterpriseAddDTO;
import com.hazchem.supervision.dto.enterprise.EnterprisePageQueryDTO;
import com.hazchem.supervision.dto.enterprise.EnterpriseQueryDTO;
import com.hazchem.supervision.dto.enterprise.EnterpriseUpdateDTO;
import com.hazchem.supervision.vo.enterprise.EnterpriseListVO;
import com.hazchem.supervision.vo.enterprise.EnterpriseVO;

import java.util.List;
import java.util.Map;

public interface EnterpriseService {

    PageResult<EnterpriseListVO> pageList(EnterprisePageQueryDTO queryDTO);

    EnterpriseVO getById(Long id);

    void add(EnterpriseAddDTO addDTO);

    void update(EnterpriseUpdateDTO updateDTO);

    void delete(Long id);

    List<EnterpriseListVO> listByType(Integer type);

    List<Map<String, Object>> countByRegion(String regionCode);
}
