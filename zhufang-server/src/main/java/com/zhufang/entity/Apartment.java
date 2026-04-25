package com.zhufang.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("apartment")
public class Apartment implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String apartmentName;

    private String address;

    private String province;

    private String city;

    private String district;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private Integer totalRooms;

    private Integer availableRooms;

    private BigDecimal minPrice;

    private BigDecimal maxPrice;

    private String description;

    private String coverImage;

    private String images;

    private String facilities;

    private String traffic;

    private Integer status;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    private Long createBy;
}