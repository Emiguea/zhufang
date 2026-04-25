package com.zhufang.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zhufang.common.PageQuery;
import com.zhufang.common.Result;
import com.zhufang.entity.Apartment;
import com.zhufang.service.ApartmentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "公寓管理")
@RestController
@RequestMapping("/api/apartment")
@RequiredArgsConstructor
public class ApartmentController {

    private final ApartmentService apartmentService;

    @ApiOperation("分页查询公寓列表")
    @GetMapping("/page")
    public Result<IPage<Apartment>> page(PageQuery pageQuery, Apartment apartment) {
        IPage<Apartment> page = apartmentService.pageList(pageQuery, apartment);
        return Result.success(page.getRecords(), page.getTotal());
    }

    @ApiOperation("获取可用公寓列表")
    @GetMapping("/available")
    public Result<List<Apartment>> available() {
        List<Apartment> list = apartmentService.getAvailableList();
        return Result.success(list);
    }

    @ApiOperation("获取公寓详情")
    @GetMapping("/{id}")
    public Result<Apartment> getById(@PathVariable Long id) {
        Apartment apartment = apartmentService.getDetail(id);
        return Result.success(apartment);
    }

    @ApiOperation("新增公寓")
    @PostMapping
    public Result<Boolean> save(@RequestBody Apartment apartment) {
        boolean result = apartmentService.save(apartment);
        return Result.success(result);
    }

    @ApiOperation("更新公寓")
    @PutMapping
    public Result<Boolean> update(@RequestBody Apartment apartment) {
        boolean result = apartmentService.updateById(apartment);
        return Result.success(result);
    }

    @ApiOperation("更新公寓状态")
    @PutMapping("/status/{id}")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean result = apartmentService.updateStatus(id, status);
        return Result.success(result);
    }

    @ApiOperation("删除公寓")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = apartmentService.removeById(id);
        return Result.success(result);
    }
}