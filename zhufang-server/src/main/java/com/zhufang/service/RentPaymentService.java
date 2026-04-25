package com.zhufang.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhufang.common.PageQuery;
import com.zhufang.entity.RentPayment;

import java.util.List;

public interface RentPaymentService extends IService<RentPayment> {

    IPage<RentPayment> pageList(PageQuery pageQuery, RentPayment payment);

    List<RentPayment> getByContractId(Long contractId);

    List<RentPayment> getByUserId(Long userId);

    Boolean payRent(Long id, String paymentMethod);
}