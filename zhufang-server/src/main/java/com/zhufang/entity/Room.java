package com.zhufang.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("room")
public class Room implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long apartmentId;

    private String roomNumber;

    private Integer floor;

    private BigDecimal area;

    private BigDecimal price;

    private BigDecimal deposit;

    private String roomType;

    private String orientation;

    private String decoration;

    private String facilities;

    private String description;

    private String coverImage;

    private String images;

    private Integer status;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String apartmentName;

    @TableField(exist = false)
    private String apartmentAddress;
}