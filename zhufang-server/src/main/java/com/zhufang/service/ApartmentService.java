package com.zhufang.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhufang.common.PageQuery;
import com.zhufang.entity.Apartment;

import java.util.List;

public interface ApartmentService extends IService<Apartment> {

    IPage<Apartment> pageList(PageQuery pageQuery, Apartment apartment);

    List<Apartment> getAvailableList();

    Boolean updateStatus(Long id, Integer status);

    Apartment getDetail(Long id);
}