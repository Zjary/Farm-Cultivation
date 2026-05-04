package org.zajry.farm_cultivation_file.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 统一附件文件记录。
 */
@Data
public class SysFileRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long fileId;
    private String fileName;
    private String originalName;
    private String filePath;
    private String fileUrl;
    private String fileExt;
    private Long fileSize;
    private String contentType;
    private String bizType;
    private Long uploadUserId;
    private String uploadUserName;
    private String status;
    private String delFlag;
    private Date createTime;
    private Date updateTime;

    public String getFileType() {
        return fileExt;
    }
}
