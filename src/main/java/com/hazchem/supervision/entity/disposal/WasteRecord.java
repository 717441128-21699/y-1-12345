package com.hazchem.supervision.entity.disposal;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dis_waste_record")
public class WasteRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String recordNo;

    private Long enterpriseId;

    private Long chemicalId;

    private String chemicalName;

    private Integer wasteType;

    private BigDecimal quantity;

    private String unit;

    private String hazardCategory;

    private String wasteDescription;

    private LocalDate generateDate;

    private String storageLocation;

    private Integer status;
}
