package com.zhufang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhufang.common.PageQuery;
import com.zhufang.common.UserContext;
import com.zhufang.entity.Apartment;
import com.zhufang.entity.Room;
import com.zhufang.entity.SysUser;
import com.zhufang.entity.ViewingAppointment;
import com.zhufang.mapper.ApartmentMapper;
import com.zhufang.mapper.RoomMapper;
import com.zhufang.mapper.SysUserMapper;
import com.zhufang.mapper.ViewingAppointmentMapper;
import com.zhufang.service.ViewingAppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ViewingAppointmentServiceImpl extends ServiceImpl<ViewingAppointmentMapper, ViewingAppointment> implements ViewingAppointmentService {

    private final ApartmentMapper apartmentMapper;
    private final RoomMapper roomMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    public IPage<ViewingAppointment> pageList(PageQuery pageQuery, ViewingAppointment appointment) {
        Page<ViewingAppointment> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        
        LambdaQueryWrapper<ViewingAppointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(appointment.getUserId() != null, ViewingAppointment::getUserId, appointment.getUserId())
                .eq(appointment.getApartmentId() != null, ViewingAppointment::getApartmentId, appointment.getApartmentId())
                .eq(appointment.getRoomId() != null, ViewingAppointment::getRoomId, appointment.getRoomId())
                .eq(appointment.getStatus() != null, ViewingAppointment::getStatus, appointment.getStatus())
                .eq(ViewingAppointment::getDeleted, 0)
                .orderByDesc(ViewingAppointment::getCreateTime);
        
        IPage<ViewingAppointment> appointmentPage = page(page, wrapper);
        
        for (ViewingAppointment a : appointmentPage.getRecords()) {
            fillExtraInfo(a);
        }
        
        return appointmentPage;
    }

    @Override
    public List<ViewingAppointment> getByUserId(Long userId) {
        List<ViewingAppointment> list = list(new LambdaQueryWrapper<ViewingAppointment>()
                .eq(ViewingAppointment::getUserId, userId)
                .eq(ViewingAppointment::getDeleted, 0)
                .orderByDesc(ViewingAppointment::getCreateTime));
        
        for (ViewingAppointment a : list) {
            fillExtraInfo(a);
        }
        
        return list;
    }

    @Override
    public Boolean createAppointment(ViewingAppointment appointment) {
        Long userId = UserContext.getUserId();
        appointment.setUserId(userId);
        appointment.setStatus(0);
        appointment.setCreateTime(LocalDateTime.now());
        appointment.setUpdateTime(LocalDateTime.now());
        
        return save(appointment);
    }

    @Override
    public Boolean confirmAppointment(Long id) {
        ViewingAppointment appointment = getById(id);
        if (appointment == null || appointment.getStatus() != 0) {
            throw new RuntimeException("预约状态不正确");
        }
        appointment.setStatus(1);
        appointment.setUpdateTime(LocalDateTime.now());
        return updateById(appointment);
    }

    @Override
    public Boolean completeAppointment(Long id) {
        ViewingAppointment appointment = getById(id);
        if (appointment == null || appointment.getStatus() != 1) {
            throw new RuntimeException("预约状态不正确");
        }
        appointment.setStatus(2);
        appointment.setUpdateTime(LocalDateTime.now());
        return updateById(appointment);
    }

    @Override
    public Boolean cancelAppointment(Long id, String reason) {
        ViewingAppointment appointment = getById(id);
        if (appointment == null || appointment.getStatus() == 2 || appointment.getStatus() == 3) {
            throw new RuntimeException("预约状态不正确");
        }
        appointment.setStatus(3);
        appointment.setCancelReason(reason);
        appointment.setUpdateTime(LocalDateTime.now());
        return updateById(appointment);
    }

    private void fillExtraInfo(ViewingAppointment appointment) {
        if (appointment.getApartmentId() != null) {
            Apartment apartment = apartmentMapper.selectById(appointment.getApartmentId());
            if (apartment != null) {
                appointment.setApartmentName(apartment.getApartmentName());
            }
        }
        if (appointment.getRoomId() != null) {
            Room room = roomMapper.selectById(appointment.getRoomId());
            if (room != null) {
                appointment.setRoomNumber(room.getRoomNumber());
            }
        }
        if (appointment.getUserId() != null) {
            SysUser user = sysUserMapper.selectById(appointment.getUserId());
            if (user != null) {
                appointment.setUsername(user.getNickname());
                appointment.setPhone(user.getPhone());
            }
        }
    }
}