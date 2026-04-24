package com.zhufang.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhufang.common.PageQuery;
import com.zhufang.common.UserContext;
import com.zhufang.entity.*;
import com.zhufang.mapper.*;
import com.zhufang.service.LeaseContractService;
import com.zhufang.service.RentPaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaseContractServiceImpl extends ServiceImpl<LeaseContractMapper, LeaseContract> implements LeaseContractService {

    private final ApartmentMapper apartmentMapper;
    private final RoomMapper roomMapper;
    private final SysUserMapper sysUserMapper;
    private final RentPaymentService rentPaymentService;

    @Override
    public IPage<LeaseContract> pageList(PageQuery pageQuery, LeaseContract contract) {
        Page<LeaseContract> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        
        LambdaQueryWrapper<LeaseContract> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(contract.getUserId() != null, LeaseContract::getUserId, contract.getUserId())
                .eq(contract.getApartmentId() != null, LeaseContract::getApartmentId, contract.getApartmentId())
                .eq(contract.getRoomId() != null, LeaseContract::getRoomId, contract.getRoomId())
                .eq(contract.getStatus() != null, LeaseContract::getStatus, contract.getStatus())
                .eq(LeaseContract::getDeleted, 0)
                .orderByDesc(LeaseContract::getCreateTime);
        
        IPage<LeaseContract> contractPage = page(page, wrapper);
        
        for (LeaseContract c : contractPage.getRecords()) {
            fillExtraInfo(c);
        }
        
        return contractPage;
    }

    @Override
    public List<LeaseContract> getByUserId(Long userId) {
        List<LeaseContract> list = list(new LambdaQueryWrapper<LeaseContract>()
                .eq(LeaseContract::getUserId, userId)
                .eq(LeaseContract::getDeleted, 0)
                .orderByDesc(LeaseContract::getCreateTime));
        
        for (LeaseContract c : list) {
            fillExtraInfo(c);
        }
        
        return list;
    }

    @Override
    public LeaseContract getDetail(Long id) {
        LeaseContract contract = getById(id);
        if (contract != null) {
            fillExtraInfo(contract);
        }
        return contract;
    }

    @Override
    public String generateContractNo() {
        String date = DateTimeFormatter.ofPattern("yyyyMMdd").format(LocalDate.now());
        long count = count(new LambdaQueryWrapper<LeaseContract>()
                .like(LeaseContract::getContractNo, "HT" + date));
        return "HT" + date + String.format("%04d", count + 1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean createContract(LeaseContract contract) {
        Long userId = UserContext.getUserId();
        
        Room room = roomMapper.selectById(contract.getRoomId());
        if (room == null || room.getStatus() != 1) {
            throw new RuntimeException("房间不可租");
        }
        
        contract.setUserId(userId);
        contract.setContractNo(generateContractNo());
        contract.setStatus(0);
        contract.setCreateTime(LocalDateTime.now());
        contract.setUpdateTime(LocalDateTime.now());
        
        return save(contract);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean approveContract(Long id, Long auditBy, String auditRemark) {
        LeaseContract contract = getById(id);
        if (contract == null || contract.getStatus() != 0) {
            throw new RuntimeException("合同状态不正确");
        }
        
        contract.setStatus(2);
        contract.setAuditBy(auditBy);
        contract.setAuditTime(LocalDateTime.now());
        contract.setAuditRemark(auditRemark);
        contract.setUpdateTime(LocalDateTime.now());
        
        boolean result = updateById(contract);
        
        if (result) {
            roomMapper.updateById(new Room()
                    .setId(contract.getRoomId())
                    .setStatus(2)
                    .setUpdateTime(LocalDateTime.now()));
            
            generateRentPayments(contract);
        }
        
        return result;
    }

    @Override
    public Boolean rejectContract(Long id, Long auditBy, String auditRemark) {
        LeaseContract contract = getById(id);
        if (contract == null || contract.getStatus() != 0) {
            throw new RuntimeException("合同状态不正确");
        }
        
        contract.setStatus(7);
        contract.setAuditBy(auditBy);
        contract.setAuditTime(LocalDateTime.now());
        contract.setAuditRemark(auditRemark);
        contract.setUpdateTime(LocalDateTime.now());
        
        return updateById(contract);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean renewContract(Long id, LeaseContract renewInfo) {
        LeaseContract oldContract = getById(id);
        if (oldContract == null || oldContract.getStatus() != 2) {
            throw new RuntimeException("合同状态不正确");
        }
        
        LeaseContract newContract = new LeaseContract();
        newContract.setUserId(oldContract.getUserId());
        newContract.setRoomId(oldContract.getRoomId());
        newContract.setApartmentId(oldContract.getApartmentId());
        newContract.setStartDate(renewInfo.getStartDate());
        newContract.setEndDate(renewInfo.getEndDate());
        newContract.setMonthlyRent(renewInfo.getMonthlyRent());
        newContract.setDeposit(renewInfo.getDeposit());
        newContract.setPaymentCycle(renewInfo.getPaymentCycle());
        newContract.setContractNo(generateContractNo());
        newContract.setStatus(0);
        newContract.setCreateTime(LocalDateTime.now());
        newContract.setUpdateTime(LocalDateTime.now());
        
        save(newContract);
        
        oldContract.setStatus(3);
        oldContract.setUpdateTime(LocalDateTime.now());
        updateById(oldContract);
        
        return true;
    }

    @Override
    public Boolean applyTermination(Long id) {
        LeaseContract contract = getById(id);
        if (contract == null || contract.getStatus() != 2) {
            throw new RuntimeException("合同状态不正确");
        }
        
        contract.setStatus(4);
        contract.setUpdateTime(LocalDateTime.now());
        
        return updateById(contract);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean approveTermination(Long id, Long auditBy, String auditRemark) {
        LeaseContract contract = getById(id);
        if (contract == null || contract.getStatus() != 4) {
            throw new RuntimeException("合同状态不正确");
        }
        
        contract.setStatus(6);
        contract.setAuditBy(auditBy);
        contract.setAuditTime(LocalDateTime.now());
        contract.setAuditRemark(auditRemark);
        contract.setUpdateTime(LocalDateTime.now());
        
        boolean result = updateById(contract);
        
        if (result) {
            roomMapper.updateById(new Room()
                    .setId(contract.getRoomId())
                    .setStatus(1)
                    .setUpdateTime(LocalDateTime.now()));
        }
        
        return result;
    }

    @Override
    public Boolean completeContract(Long id) {
        LeaseContract contract = getById(id);
        if (contract == null) {
            throw new RuntimeException("合同不存在");
        }
        
        contract.setStatus(6);
        contract.setUpdateTime(LocalDateTime.now());
        
        boolean result = updateById(contract);
        
        if (result) {
            roomMapper.updateById(new Room()
                    .setId(contract.getRoomId())
                    .setStatus(1)
                    .setUpdateTime(LocalDateTime.now()));
        }
        
        return result;
    }

    private void fillExtraInfo(LeaseContract contract) {
        if (contract.getApartmentId() != null) {
            Apartment apartment = apartmentMapper.selectById(contract.getApartmentId());
            if (apartment != null) {
                contract.setApartmentName(apartment.getApartmentName());
            }
        }
        if (contract.getRoomId() != null) {
            Room room = roomMapper.selectById(contract.getRoomId());
            if (room != null) {
                contract.setRoomNumber(room.getRoomNumber());
            }
        }
        if (contract.getUserId() != null) {
            SysUser user = sysUserMapper.selectById(contract.getUserId());
            if (user != null) {
                contract.setUsername(user.getNickname());
                contract.setUserPhone(user.getPhone());
            }
        }
        if (contract.getAuditBy() != null) {
            SysUser auditUser = sysUserMapper.selectById(contract.getAuditBy());
            if (auditUser != null) {
                contract.setAuditName(auditUser.getNickname());
            }
        }
    }

    private void generateRentPayments(LeaseContract contract) {
        LocalDate startDate = contract.getStartDate();
        LocalDate endDate = contract.getEndDate();
        int paymentCycle = contract.getPaymentCycle() != null ? contract.getPaymentCycle() : 1;
        
        LocalDate current = startDate;
        int index = 1;
        
        while (current.isBefore(endDate) || current.isEqual(endDate)) {
            LocalDate periodStart = current;
            LocalDate periodEnd = current.plusMonths(paymentCycle).minusDays(1);
            if (periodEnd.isAfter(endDate)) {
                periodEnd = endDate;
            }
            
            RentPayment payment = new RentPayment();
            payment.setContractId(contract.getId());
            payment.setUserId(contract.getUserId());
            payment.setPaymentNo("ZF" + DateTimeFormatter.ofPattern("yyyyMMdd").format(LocalDate.now()) + String.format("%04d", index));
            payment.setPeriodStart(periodStart);
            payment.setPeriodEnd(periodEnd);
            payment.setAmount(contract.getMonthlyRent().multiply(new BigDecimal(paymentCycle)));
            payment.setPaidAmount(BigDecimal.ZERO);
            payment.setDueDate(periodStart);
            payment.setStatus(0);
            payment.setCreateTime(LocalDateTime.now());
            payment.setUpdateTime(LocalDateTime.now());
            
            rentPaymentService.save(payment);
            
            current = current.plusMonths(paymentCycle);
            index++;
        }
    }
}