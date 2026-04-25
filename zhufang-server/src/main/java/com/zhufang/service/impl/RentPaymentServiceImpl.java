package com.zhufang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhufang.common.PageQuery;
import com.zhufang.entity.LeaseContract;
import com.zhufang.entity.RentPayment;
import com.zhufang.entity.Room;
import com.zhufang.entity.SysUser;
import com.zhufang.mapper.LeaseContractMapper;
import com.zhufang.mapper.RentPaymentMapper;
import com.zhufang.mapper.RoomMapper;
import com.zhufang.mapper.SysUserMapper;
import com.zhufang.service.RentPaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RentPaymentServiceImpl extends ServiceImpl<RentPaymentMapper, RentPayment> implements RentPaymentService {

    private final LeaseContractMapper leaseContractMapper;
    private final RoomMapper roomMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    public IPage<RentPayment> pageList(PageQuery pageQuery, RentPayment payment) {
        Page<RentPayment> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        
        LambdaQueryWrapper<RentPayment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(payment.getContractId() != null, RentPayment::getContractId, payment.getContractId())
                .eq(payment.getUserId() != null, RentPayment::getUserId, payment.getUserId())
                .eq(payment.getStatus() != null, RentPayment::getStatus, payment.getStatus())
                .eq(RentPayment::getDeleted, 0)
                .orderByDesc(RentPayment::getCreateTime);
        
        IPage<RentPayment> paymentPage = page(page, wrapper);
        
        for (RentPayment p : paymentPage.getRecords()) {
            fillExtraInfo(p);
        }
        
        return paymentPage;
    }

    @Override
    public List<RentPayment> getByContractId(Long contractId) {
        List<RentPayment> list = list(new LambdaQueryWrapper<RentPayment>()
                .eq(RentPayment::getContractId, contractId)
                .eq(RentPayment::getDeleted, 0)
                .orderByAsc(RentPayment::getPeriodStart));
        
        for (RentPayment p : list) {
            fillExtraInfo(p);
        }
        
        return list;
    }

    @Override
    public List<RentPayment> getByUserId(Long userId) {
        List<RentPayment> list = list(new LambdaQueryWrapper<RentPayment>()
                .eq(RentPayment::getUserId, userId)
                .eq(RentPayment::getDeleted, 0)
                .orderByDesc(RentPayment::getCreateTime));
        
        for (RentPayment p : list) {
            fillExtraInfo(p);
        }
        
        return list;
    }

    @Override
    public Boolean payRent(Long id, String paymentMethod) {
        RentPayment payment = getById(id);
        if (payment == null || payment.getStatus() == 1) {
            throw new RuntimeException("支付状态不正确");
        }
        
        payment.setStatus(1);
        payment.setPaidAmount(payment.getAmount());
        payment.setPaidTime(LocalDateTime.now());
        payment.setPaymentMethod(paymentMethod);
        payment.setUpdateTime(LocalDateTime.now());
        
        return updateById(payment);
    }

    private void fillExtraInfo(RentPayment payment) {
        if (payment.getContractId() != null) {
            LeaseContract contract = leaseContractMapper.selectById(payment.getContractId());
            if (contract != null) {
                payment.setContractNo(contract.getContractNo());
                if (contract.getRoomId() != null) {
                    Room room = roomMapper.selectById(contract.getRoomId());
                    if (room != null) {
                        payment.setRoomNumber(room.getRoomNumber());
                    }
                }
            }
        }
        if (payment.getUserId() != null) {
            SysUser user = sysUserMapper.selectById(payment.getUserId());
            if (user != null) {
                payment.setUsername(user.getNickname());
            }
        }
    }
}