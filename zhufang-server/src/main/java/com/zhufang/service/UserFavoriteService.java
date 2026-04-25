package com.zhufang.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhufang.common.PageQuery;
import com.zhufang.entity.UserFavorite;

import java.util.List;

public interface UserFavoriteService extends IService<UserFavorite> {

    IPage<UserFavorite> pageList(PageQuery pageQuery, Long userId);

    List<UserFavorite> getByUserId(Long userId);

    Boolean toggleFavorite(Long userId, Long roomId, Long apartmentId);

    Boolean isFavorited(Long userId, Long roomId);

    Boolean removeFavorite(Long id, Long userId);
}