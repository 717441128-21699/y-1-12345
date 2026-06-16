package com.hazchem.supervision.vo.report;

import lombok.Data;

@Data
public class ExportResultVO {

    private String fileName;

    private String fileUrl;

    private Long fileSize;

    private String exportTime;
}
