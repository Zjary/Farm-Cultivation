package org.zajry.farm_cultivation_file.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 文件与业务对象关联。
 */
@Data
public class SysFileBizLink implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long linkId;
    private Long fileId;
    private String bizType;
    private Long bizId;
    private String bizSubType;
    private Integer sortNo;
    private String remark;
    private Date createTime;
    private Date updateTime;
}
