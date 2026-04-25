package com.zhufang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhufang.common.PageQuery;
import com.zhufang.entity.Apartment;
import com.zhufang.entity.BrowseHistory;
import com.zhufang.entity.Room;
import com.zhufang.mapper.ApartmentMapper;
import com.zhufang.mapper.BrowseHistoryMapper;
import com.zhufang.mapper.RoomMapper;
import com.zhufang.service.BrowseHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BrowseHistoryServiceImpl extends ServiceImpl<BrowseHistoryMapper, BrowseHistory> implements BrowseHistoryService {

    private final ApartmentMapper apartmentMapper;
    private final RoomMapper roomMapper;

    @Override
    public IPage<BrowseHistory> pageList(PageQuery pageQuery, Long userId) {
        Page<BrowseHistory> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        
        LambdaQueryWrapper<BrowseHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BrowseHistory::getUserId, userId)
                .eq(BrowseHistory::getDeleted, 0)
                .orderByDesc(BrowseHistory::getBrowseTime);
        
        IPage<BrowseHistory> historyPage = page(page, wrapper);
        
        for (BrowseHistory h : historyPage.getRecords()) {
            fillExtraInfo(h);
        }
        
        return historyPage;
    }

    @Override
    public List<BrowseHistory> getByUserId(Long userId) {
        List<BrowseHistory> list = list(new LambdaQueryWrapper<BrowseHistory>()
                .eq(BrowseHistory::getUserId, userId)
                .eq(BrowseHistory::getDeleted, 0)
                .orderByDesc(BrowseHistory::getBrowseTime));
        
        for (BrowseHistory h : list) {
            fillExtraInfo(h);
        }
        
        return list;
    }

    @Override
    public void addBrowseHistory(Long userId, Long roomId, Long apartmentId) {
        BrowseHistory exist = getOne(new LambdaQueryWrapper<BrowseHistory>()
                .eq(BrowseHistory::getUserId, userId)
                .eq(BrowseHistory::getRoomId, roomId)
                .eq(BrowseHistory::getDeleted, 0));
        
        if (exist != null) {
            exist.setBrowseTime(LocalDateTime.now());
            updateById(exist);
        } else {
            BrowseHistory history = new BrowseHistory();
            history.setUserId(userId);
            history.setRoomId(roomId);
            history.setApartmentId(apartmentId);
            history.setBrowseTime(LocalDateTime.now());
            save(history);
        }
    }

    @Override
    public Boolean deleteHistory(Long id, Long userId) {
        BrowseHistory history = getById(id);
        if (history != null && history.getUserId().equals(userId)) {
            return removeById(id);
        }
        return false;
    }

    @Override
    public Boolean clearHistory(Long userId) {
        return remove(new LambdaQueryWrapper<BrowseHistory>()
                .eq(BrowseHistory::getUserId, userId));
    }

    private void fillExtraInfo(BrowseHistory history) {
        if (history.getApartmentId() != null) {
            Apartment apartment = apartmentMapper.selectById(history.getApartmentId());
            if (apartment != null) {
                history.setApartmentName(apartment.getApartmentName());
            }
        }
        if (history.getRoomId() != null) {
            Room room = roomMapper.selectById(history.getRoomId());
            if (room != null) {
                history.setRoomNumber(room.getRoomNumber());
                history.setCoverImage(room.getCoverImage());
                history.setPrice(room.getPrice());
            }
        }
    }
}