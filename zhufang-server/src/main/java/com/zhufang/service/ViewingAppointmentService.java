package com.zhufang.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhufang.common.PageQuery;
import com.zhufang.entity.ViewingAppointment;

import java.util.List;

public interface ViewingAppointmentService extends IService<ViewingAppointment> {

    IPage<ViewingAppointment> pageList(PageQuery pageQuery, ViewingAppointment appointment);

    List<ViewingAppointment> getByUserId(Long userId);

    Boolean createAppointment(ViewingAppointment appointment);

    Boolean confirmAppointment(Long id);

    Boolean completeAppointment(Long id);

    Boolean cancelAppointment(Long id, String reason);
}