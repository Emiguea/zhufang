package com.zhufang.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zhufang.common.PageQuery;
import com.zhufang.common.Result;
import com.zhufang.common.UserContext;
import com.zhufang.entity.RentPayment;
import com.zhufang.service.RentPaymentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "租金支付管理")
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class RentPaymentController {

    private final RentPaymentService rentPaymentService;

    @ApiOperation("分页查询支付记录")
    @GetMapping("/page")
    public Result<IPage<RentPayment>> page(PageQuery pageQuery, RentPayment payment) {
        IPage<RentPayment> page = rentPaymentService.pageList(pageQuery, payment);
        return Result.success(page.getRecords(), page.getTotal());
    }

    @ApiOperation("获取当前用户的支付记录")
    @GetMapping("/my")
    public Result<List<RentPayment>> getMyPayments() {
        Long userId = UserContext.getUserId();
        List<RentPayment> list = rentPaymentService.getByUserId(userId);
        return Result.success(list);
    }

    @ApiOperation("根据合同获取支付记录")
    @GetMapping("/byContract/{contractId}")
    public Result<List<RentPayment>> getByContractId(@PathVariable Long contractId) {
        List<RentPayment> list = rentPaymentService.getByContractId(contractId);
        return Result.success(list);
    }

    @ApiOperation("支付租金")
    @PutMapping("/pay/{id}")
    public Result<Boolean> payRent(@PathVariable Long id, @RequestParam String paymentMethod) {
        boolean result = rentPaymentService.payRent(id, paymentMethod);
        return Result.success(result);
    }
}