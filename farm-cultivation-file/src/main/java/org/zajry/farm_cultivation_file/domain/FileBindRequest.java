package org.zajry.farm_cultivation_file.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 批量绑定业务附件请求。
 */
@Data
public class FileBindRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Long> fileIds;
    private String bizType;
    private Long bizId;
    private String bizSubType;
    private String remark;
}
