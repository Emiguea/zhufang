package com.zhufang.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("browse_history")
public class BrowseHistory implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long roomId;

    private Long apartmentId;

    private LocalDateTime browseTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String apartmentName;

    @TableField(exist = false)
    private String roomNumber;

    @TableField(exist = false)
    private String coverImage;

    @TableField(exist = false)
    private java.math.BigDecimal price;
}