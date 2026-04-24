package com.zhufang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhufang.common.PageQuery;
import com.zhufang.common.UserContext;
import com.zhufang.entity.Apartment;
import com.zhufang.mapper.ApartmentMapper;
import com.zhufang.service.ApartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApartmentServiceImpl extends ServiceImpl<ApartmentMapper, Apartment> implements ApartmentService {

    @Override
    public IPage<Apartment> pageList(PageQuery pageQuery, Apartment apartment) {
        Page<Apartment> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        
        LambdaQueryWrapper<Apartment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(apartment.getStatus() != null, Apartment::getStatus, apartment.getStatus())
                .like(StringUtils.hasText(apartment.getApartmentName()), Apartment::getApartmentName, apartment.getApartmentName())
                .like(StringUtils.hasText(apartment.getCity()), Apartment::getCity, apartment.getCity())
                .like(StringUtils.hasText(apartment.getDistrict()), Apartment::getDistrict, apartment.getDistrict())
                .eq(Apartment::getDeleted, 0)
                .orderByDesc(Apartment::getCreateTime);
        
        return page(page, wrapper);
    }

    @Override
    public List<Apartment> getAvailableList() {
        return list(new LambdaQueryWrapper<Apartment>()
                .eq(Apartment::getStatus, 1)
                .eq(Apartment::getDeleted, 0)
                .orderByDesc(Apartment::getCreateTime));
    }

    @Override
    public Boolean updateStatus(Long id, Integer status) {
        Apartment apartment = getById(id);
        if (apartment == null) {
            throw new RuntimeException("公寓不存在");
        }
        apartment.setStatus(status);
        apartment.setUpdateTime(LocalDateTime.now());
        return updateById(apartment);
    }

    @Override
    public Apartment getDetail(Long id) {
        return getById(id);
    }

    @Override
    public boolean save(Apartment entity) {
        entity.setCreateBy(UserContext.getUserId());
        entity.setCreateTime(LocalDateTime.now());
        entity.setUpdateTime(LocalDateTime.now());
        return super.save(entity);
    }

    @Override
    public boolean updateById(Apartment entity) {
        entity.setUpdateTime(LocalDateTime.now());
        return super.updateById(entity);
    }
}