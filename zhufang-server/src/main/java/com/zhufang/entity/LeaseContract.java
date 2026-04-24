package com.zhufang.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("lease_contract")
public class LeaseContract implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String contractNo;

    private Long userId;

    private Long roomId;

    private Long apartmentId;

    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal monthlyRent;

    private BigDecimal deposit;

    private Integer paymentCycle;

    private String contractContent;

    private Integer status;

    private Long auditBy;

    private LocalDateTime auditTime;

    private String auditRemark;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String apartmentName;

    @TableField(exist = false)
    private String roomNumber;

    @TableField(exist = false)
    private String username;

    @TableField(exist = false)
    private String userPhone;

    @TableField(exist = false)
    private String auditName;
}