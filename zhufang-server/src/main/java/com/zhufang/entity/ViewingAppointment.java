package com.zhufang.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("viewing_appointment")
public class ViewingAppointment implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long roomId;

    private Long apartmentId;

    private LocalDate appointmentDate;

    private String appointmentTime;

    private String contactName;

    private String contactPhone;

    private String remark;

    private Integer status;

    private String cancelReason;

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
    private String phone;
}