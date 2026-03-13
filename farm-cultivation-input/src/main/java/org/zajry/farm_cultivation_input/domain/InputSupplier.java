package org.zajry.farm_cultivation_input.domain;

import lombok.Data;
import java.util.Date;

/**
 * 供应商对象 input_supplier
 */
@Data
public class InputSupplier {
    private Long supplierId;
    private String supplierName;
    private String contactPerson;
    private String contactPhone;
    private String address;
    private String qualification;
    private Integer rating;
    private String status;
    private String delFlag;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private String remark;
}
