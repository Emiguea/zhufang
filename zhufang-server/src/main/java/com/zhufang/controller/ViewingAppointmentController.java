package com.zhufang.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zhufang.common.PageQuery;
import com.zhufang.common.Result;
import com.zhufang.common.UserContext;
import com.zhufang.entity.ViewingAppointment;
import com.zhufang.service.ViewingAppointmentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "看房预约管理")
@RestController
@RequestMapping("/api/appointment")
@RequiredArgsConstructor
public class ViewingAppointmentController {

    private final ViewingAppointmentService viewingAppointmentService;

    @ApiOperation("分页查询预约列表")
    @GetMapping("/page")
    public Result<IPage<ViewingAppointment>> page(PageQuery pageQuery, ViewingAppointment appointment) {
        IPage<ViewingAppointment> page = viewingAppointmentService.pageList(pageQuery, appointment);
        return Result.success(page.getRecords(), page.getTotal());
    }

    @ApiOperation("获取当前用户的预约列表")
    @GetMapping("/my")
    public Result<List<ViewingAppointment>> getMyAppointments() {
        Long userId = UserContext.getUserId();
        List<ViewingAppointment> list = viewingAppointmentService.getByUserId(userId);
        return Result.success(list);
    }

    @ApiOperation("获取预约详情")
    @GetMapping("/{id}")
    public Result<ViewingAppointment> getById(@PathVariable Long id) {
        ViewingAppointment appointment = viewingAppointmentService.getById(id);
        return Result.success(appointment);
    }

    @ApiOperation("创建预约")
    @PostMapping
    public Result<Boolean> create(@RequestBody ViewingAppointment appointment) {
        boolean result = viewingAppointmentService.createAppointment(appointment);
        return Result.success(result);
    }

    @ApiOperation("确认预约")
    @PutMapping("/confirm/{id}")
    public Result<Boolean> confirm(@PathVariable Long id) {
        boolean result = viewingAppointmentService.confirmAppointment(id);
        return Result.success(result);
    }

    @ApiOperation("完成预约")
    @PutMapping("/complete/{id}")
    public Result<Boolean> complete(@PathVariable Long id) {
        boolean result = viewingAppointmentService.completeAppointment(id);
        return Result.success(result);
    }

    @ApiOperation("取消预约")
    @PutMapping("/cancel/{id}")
    public Result<Boolean> cancel(@PathVariable Long id, @RequestParam(required = false) String reason) {
        boolean result = viewingAppointmentService.cancelAppointment(id, reason);
        return Result.success(result);
    }

    @ApiOperation("删除预约")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = viewingAppointmentService.removeById(id);
        return Result.success(result);
    }
}