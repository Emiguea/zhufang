package com.zhufang.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhufang.common.PageQuery;
import com.zhufang.entity.Room;

import java.math.BigDecimal;
import java.util.List;

public interface RoomService extends IService<Room> {

    IPage<Room> pageList(PageQuery pageQuery, Room room, BigDecimal minPrice, BigDecimal maxPrice);

    List<Room> getByApartmentId(Long apartmentId);

    List<Room> getAvailableRooms();

    Room getDetail(Long id);

    Boolean updateStatus(Long id, Integer status);

    void updateApartmentStats(Long apartmentId);
}