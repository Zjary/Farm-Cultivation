package org.zajry.farm_cultivation_common.domain.base;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 地块信息对象 base_plot
 */
@Data
public class BasePlot implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long plotId;
    @NotBlank(message = "地块编号不能为空")
    private String plotNo;
    @NotBlank(message = "地块位置不能为空")
    private String location;
    @NotNull(message = "地块面积不能为空")
    private BigDecimal area;
    @NotNull(message = "地块中心经度不能为空")
    private BigDecimal centerLng;
    @NotNull(message = "地块中心纬度不能为空")
    private BigDecimal centerLat;
    @NotBlank(message = "地块边界不能为空")
    private String boundaryPoints;
    @NotBlank(message = "地块GeoJSON不能为空")
    private String geoJson;
    private String soilType;
    private String fertilityLevel;
    private String status;
    private String fillColor;
    private String strokeColor;
    private BigDecimal fillOpacity;
    private BigDecimal strokeOpacity;
    private Integer strokeWeight;
    private String delFlag;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private String remark;
    private Integer pageNum;
    private Integer pageSize;
}
