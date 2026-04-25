package com.zhufang.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhufang.common.PageQuery;
import com.zhufang.entity.LeaseContract;

import java.util.List;

public interface LeaseContractService extends IService<LeaseContract> {

    IPage<LeaseContract> pageList(PageQuery pageQuery, LeaseContract contract);

    List<LeaseContract> getByUserId(Long userId);

    LeaseContract getDetail(Long id);

    String generateContractNo();

    Boolean createContract(LeaseContract contract);

    Boolean approveContract(Long id, Long auditBy, String auditRemark);

    Boolean rejectContract(Long id, Long auditBy, String auditRemark);

    Boolean renewContract(Long id, LeaseContract renewInfo);

    Boolean applyTermination(Long id);

    Boolean approveTermination(Long id, Long auditBy, String auditRemark);

    Boolean completeContract(Long id);
}