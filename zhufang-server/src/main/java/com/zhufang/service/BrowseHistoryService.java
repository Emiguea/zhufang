package com.zhufang.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhufang.common.PageQuery;
import com.zhufang.entity.BrowseHistory;

import java.util.List;

public interface BrowseHistoryService extends IService<BrowseHistory> {

    IPage<BrowseHistory> pageList(PageQuery pageQuery, Long userId);

    List<BrowseHistory> getByUserId(Long userId);

    void addBrowseHistory(Long userId, Long roomId, Long apartmentId);

    Boolean deleteHistory(Long id, Long userId);

    Boolean clearHistory(Long userId);
}