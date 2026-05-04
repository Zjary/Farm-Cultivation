package org.zajry.farm_cultivation_user.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 人员统一视图对象。
 */
@Data
public class PersonView implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long personId;
    private Long userId;
    private Long employeeId;
    private String username;
    private String realName;
    private String nickname;
    private String phone;
    private String email;
    private String gender;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date entryDate;
    private String department;
    private String postName;
    private Long[] roleIds;
    private String status;
    private String linkStatus;
    private Date loginDate;
    private Date createTime;
    private Date updateTime;
    private String remark;
}
