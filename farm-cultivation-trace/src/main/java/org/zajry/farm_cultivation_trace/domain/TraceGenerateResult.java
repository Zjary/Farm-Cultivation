package org.zajry.farm_cultivation_trace.domain;

import lombok.Data;

import java.io.Serializable;

/**
 * 溯源生成结果。
 */
@Data
public class TraceGenerateResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long traceId;
    private String traceNo;
    private Long reportFileId;
    private Long qrFileId;
    private String reportFileUrl;
    private String qrFileUrl;
}
