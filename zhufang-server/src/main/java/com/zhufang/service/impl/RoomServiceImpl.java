package com.zhufang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhufang.common.PageQuery;
import com.zhufang.entity.Apartment;
import com.zhufang.entity.Room;
import com.zhufang.mapper.ApartmentMapper;
import com.zhufang.mapper.RoomMapper;
import com.zhufang.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl extends ServiceImpl<RoomMapper, Room> implements RoomService {

    private final ApartmentMapper apartmentMapper;

    @Override
    public IPage<Room> pageList(PageQuery pageQuery, Room room, BigDecimal minPrice, BigDecimal maxPrice) {
        Page<Room> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(room.getApartmentId() != null, Room::getApartmentId, room.getApartmentId())
                .eq(room.getStatus() != null, Room::getStatus, room.getStatus())
                .like(StringUtils.hasText(room.getRoomNumber()), Room::getRoomNumber, room.getRoomNumber())
                .like(StringUtils.hasText(room.getRoomType()), Room::getRoomType, room.getRoomType())
                .like(StringUtils.hasText(room.getOrientation()), Room::getOrientation, room.getOrientation())
                .like(StringUtils.hasText(room.getDecoration()), Room::getDecoration, room.getDecoration())
                .ge(minPrice != null, Room::getPrice, minPrice)
                .le(maxPrice != null, Room::getPrice, maxPrice)
                .eq(Room::getDeleted, 0)
                .orderByDesc(Room::getCreateTime);
        
        IPage<Room> roomPage = page(page, wrapper);
        
        for (Room r : roomPage.getRecords()) {
            Apartment apartment = apartmentMapper.selectById(r.getApartmentId());
            if (apartment != null) {
                r.setApartmentName(apartment.getApartmentName());
                r.setApartmentAddress(apartment.getAddress());
            }
        }
        
        return roomPage;
    }

    @Override
    public List<Room> getByApartmentId(Long apartmentId) {
        return list(new LambdaQueryWrapper<Room>()
                .eq(Room::getApartmentId, apartmentId)
                .eq(Room::getDeleted, 0)
                .orderByAsc(Room::getRoomNumber));
    }

    @Override
    public List<Room> getAvailableRooms() {
        return list(new LambdaQueryWrapper<Room>()
                .eq(Room::getStatus, 1)
                .eq(Room::getDeleted, 0)
                .orderByDesc(Room::getCreateTime));
    }

    @Override
    public Room getDetail(Long id) {
        Room room = getById(id);
        if (room != null) {
            Apartment apartment = apartmentMapper.selectById(room.getApartmentId());
            if (apartment != null) {
                room.setApartmentName(apartment.getApartmentName());
                room.setApartmentAddress(apartment.getAddress());
            }
        }
        return room;
    }

    @Override
    public Boolean updateStatus(Long id, Integer status) {
        Room room = getById(id);
        if (room == null) {
            throw new RuntimeException("房间不存在");
        }
        room.setStatus(status);
        room.setUpdateTime(LocalDateTime.now());
        boolean result = updateById(room);
        
        if (result) {
            updateApartmentStats(room.getApartmentId());
        }
        
        return result;
    }

    @Override
    public void updateApartmentStats(Long apartmentId) {
        if (apartmentId == null) return;
        
        List<Room> rooms = list(new LambdaQueryWrapper<Room>()
                .eq(Room::getApartmentId, apartmentId)
                .eq(Room::getDeleted, 0));
        
        int totalRooms = rooms.size();
        long availableRooms = rooms.stream().filter(r -> r.getStatus() == 1).count();
        
        BigDecimal minPrice = rooms.stream()
                .map(Room::getPrice)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        
        BigDecimal maxPrice = rooms.stream()
                .map(Room::getPrice)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        
        Apartment apartment = apartmentMapper.selectById(apartmentId);
        if (apartment != null) {
            apartment.setTotalRooms(totalRooms);
            apartment.setAvailableRooms((int) availableRooms);
            apartment.setMinPrice(minPrice);
            apartment.setMaxPrice(maxPrice);
            apartment.setUpdateTime(LocalDateTime.now());
            apartmentMapper.updateById(apartment);
        }
    }

    @Override
    public boolean save(Room entity) {
        entity.setCreateTime(LocalDateTime.now());
        entity.setUpdateTime(LocalDateTime.now());
        boolean result = super.save(entity);
        
        if (result) {
            updateApartmentStats(entity.getApartmentId());
        }
        
        return result;
    }

    @Override
    public boolean updateById(Room entity) {
        entity.setUpdateTime(LocalDateTime.now());
        boolean result = super.updateById(entity);
        
        if (result) {
            updateApartmentStats(entity.getApartmentId());
        }
        
        return result;
    }
}