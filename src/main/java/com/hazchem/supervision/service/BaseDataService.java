package com.hazchem.supervision.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hazchem.supervision.entity.base.Chemical;
import com.hazchem.supervision.entity.base.SensitivePoint;

import java.util.List;

public interface BaseDataService {

    Page<Chemical> getChemicalPage(Long pageNum, Long pageSize, String name, String casNo);

    Chemical getChemicalById(Long id);

    void addChemical(Chemical chemical);

    void updateChemical(Chemical chemical);

    void deleteChemical(Long id);

    List<Chemical> getAllChemicals();

    Page<SensitivePoint> getSensitivePointPage(Long pageNum, Long pageSize, String name, Integer type);

    SensitivePoint getSensitivePointById(Long id);

    void addSensitivePoint(SensitivePoint point);

    void updateSensitivePoint(SensitivePoint point);

    void deleteSensitivePoint(Long id);

    List<SensitivePoint> getSensitivePointsByLocation(double longitude, double latitude, double radius);
}
