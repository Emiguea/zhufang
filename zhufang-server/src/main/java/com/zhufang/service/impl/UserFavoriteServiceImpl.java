package com.zhufang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhufang.common.PageQuery;
import com.zhufang.entity.Apartment;
import com.zhufang.entity.Room;
import com.zhufang.entity.UserFavorite;
import com.zhufang.mapper.ApartmentMapper;
import com.zhufang.mapper.RoomMapper;
import com.zhufang.mapper.UserFavoriteMapper;
import com.zhufang.service.UserFavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserFavoriteServiceImpl extends ServiceImpl<UserFavoriteMapper, UserFavorite> implements UserFavoriteService {

    private final ApartmentMapper apartmentMapper;
    private final RoomMapper roomMapper;

    @Override
    public IPage<UserFavorite> pageList(PageQuery pageQuery, Long userId) {
        Page<UserFavorite> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        
        LambdaQueryWrapper<UserFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFavorite::getUserId, userId)
                .eq(UserFavorite::getDeleted, 0)
                .orderByDesc(UserFavorite::getCreateTime);
        
        IPage<UserFavorite> favoritePage = page(page, wrapper);
        
        for (UserFavorite f : favoritePage.getRecords()) {
            fillExtraInfo(f);
        }
        
        return favoritePage;
    }

    @Override
    public List<UserFavorite> getByUserId(Long userId) {
        List<UserFavorite> list = list(new LambdaQueryWrapper<UserFavorite>()
                .eq(UserFavorite::getUserId, userId)
                .eq(UserFavorite::getDeleted, 0)
                .orderByDesc(UserFavorite::getCreateTime));
        
        for (UserFavorite f : list) {
            fillExtraInfo(f);
        }
        
        return list;
    }

    @Override
    public Boolean toggleFavorite(Long userId, Long roomId, Long apartmentId) {
        UserFavorite exist = getOne(new LambdaQueryWrapper<UserFavorite>()
                .eq(UserFavorite::getUserId, userId)
                .eq(UserFavorite::getRoomId, roomId)
                .eq(UserFavorite::getDeleted, 0));
        
        if (exist != null) {
            return removeById(exist.getId());
        } else {
            UserFavorite favorite = new UserFavorite();
            favorite.setUserId(userId);
            favorite.setRoomId(roomId);
            favorite.setApartmentId(apartmentId);
            favorite.setCreateTime(LocalDateTime.now());
            return save(favorite);
        }
    }

    @Override
    public Boolean isFavorited(Long userId, Long roomId) {
        Long count = count(new LambdaQueryWrapper<UserFavorite>()
                .eq(UserFavorite::getUserId, userId)
                .eq(UserFavorite::getRoomId, roomId)
                .eq(UserFavorite::getDeleted, 0));
        return count > 0;
    }

    @Override
    public Boolean removeFavorite(Long id, Long userId) {
        UserFavorite favorite = getById(id);
        if (favorite != null && favorite.getUserId().equals(userId)) {
            return removeById(id);
        }
        return false;
    }

    private void fillExtraInfo(UserFavorite favorite) {
        if (favorite.getApartmentId() != null) {
            Apartment apartment = apartmentMapper.selectById(favorite.getApartmentId());
            if (apartment != null) {
                favorite.setApartmentName(apartment.getApartmentName());
            }
        }
        if (favorite.getRoomId() != null) {
            Room room = roomMapper.selectById(favorite.getRoomId());
            if (room != null) {
                favorite.setRoomNumber(room.getRoomNumber());
                favorite.setCoverImage(room.getCoverImage());
                favorite.setPrice(room.getPrice());
            }
        }
    }
}