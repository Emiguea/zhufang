package com.zhufang.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zhufang.common.PageQuery;
import com.zhufang.common.Result;
import com.zhufang.common.UserContext;
import com.zhufang.entity.LeaseContract;
import com.zhufang.service.LeaseContractService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "租约管理")
@RestController
@RequestMapping("/api/lease")
@RequiredArgsConstructor
public class LeaseContractController {

    private final LeaseContractService leaseContractService;

    @ApiOperation("分页查询租约列表")
    @GetMapping("/page")
    public Result<IPage<LeaseContract>> page(PageQuery pageQuery, LeaseContract contract) {
        IPage<LeaseContract> page = leaseContractService.pageList(pageQuery, contract);
        return Result.success(page.getRecords(), page.getTotal());
    }

    @ApiOperation("获取当前用户的租约列表")
    @GetMapping("/my")
    public Result<List<LeaseContract>> getMyContracts() {
        Long userId = UserContext.getUserId();
        List<LeaseContract> list = leaseContractService.getByUserId(userId);
        return Result.success(list);
    }

    @ApiOperation("获取租约详情")
    @GetMapping("/{id}")
    public Result<LeaseContract> getById(@PathVariable Long id) {
        LeaseContract contract = leaseContractService.getDetail(id);
        return Result.success(contract);
    }

    @ApiOperation("生成合同编号")
    @GetMapping("/generateNo")
    public Result<String> generateContractNo() {
        String no = leaseContractService.generateContractNo();
        return Result.success(no);
    }

    @ApiOperation("创建租约")
    @PostMapping
    public Result<Boolean> create(@RequestBody LeaseContract contract) {
        boolean result = leaseContractService.createContract(contract);
        return Result.success(result);
    }

    @ApiOperation("审批通过租约")
    @PutMapping("/approve/{id}")
    public Result<Boolean> approve(@PathVariable Long id, @RequestParam(required = false) String auditRemark) {
        Long auditBy = UserContext.getUserId();
        boolean result = leaseContractService.approveContract(id, auditBy, auditRemark);
        return Result.success(result);
    }

    @ApiOperation("拒绝租约")
    @PutMapping("/reject/{id}")
    public Result<Boolean> reject(@PathVariable Long id, @RequestParam(required = false) String auditRemark) {
        Long auditBy = UserContext.getUserId();
        boolean result = leaseContractService.rejectContract(id, auditBy, auditRemark);
        return Result.success(result);
    }

    @ApiOperation("续约申请")
    @PostMapping("/renew/{id}")
    public Result<Boolean> renew(@PathVariable Long id, @RequestBody LeaseContract renewInfo) {
        boolean result = leaseContractService.renewContract(id, renewInfo);
        return Result.success(result);
    }

    @ApiOperation("申请退租")
    @PutMapping("/terminate/apply/{id}")
    public Result<Boolean> applyTermination(@PathVariable Long id) {
        boolean result = leaseContractService.applyTermination(id);
        return Result.success(result);
    }

    @ApiOperation("审批退租")
    @PutMapping("/terminate/approve/{id}")
    public Result<Boolean> approveTermination(@PathVariable Long id, @RequestParam(required = false) String auditRemark) {
        Long auditBy = UserContext.getUserId();
        boolean result = leaseContractService.approveTermination(id, auditBy, auditRemark);
        return Result.success(result);
    }

    @ApiOperation("完成租约")
    @PutMapping("/complete/{id}")
    public Result<Boolean> complete(@PathVariable Long id) {
        boolean result = leaseContractService.completeContract(id);
        return Result.success(result);
    }
}