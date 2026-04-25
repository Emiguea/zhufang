package com.zhufang.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zhufang.common.PageQuery;
import com.zhufang.common.Result;
import com.zhufang.entity.Room;
import com.zhufang.service.RoomService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Api(tags = "房间管理")
@RestController
@RequestMapping("/api/room")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    @ApiOperation("分页查询房间列表")
    @GetMapping("/page")
    public Result<IPage<Room>> page(
            PageQuery pageQuery,
            Room room,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {
        IPage<Room> page = roomService.pageList(pageQuery, room, minPrice, maxPrice);
        return Result.success(page.getRecords(), page.getTotal());
    }

    @ApiOperation("根据公寓获取房间列表")
    @GetMapping("/byApartment/{apartmentId}")
    public Result<List<Room>> getByApartmentId(@PathVariable Long apartmentId) {
        List<Room> list = roomService.getByApartmentId(apartmentId);
        return Result.success(list);
    }

    @ApiOperation("获取可用房间列表")
    @GetMapping("/available")
    public Result<List<Room>> available() {
        List<Room> list = roomService.getAvailableRooms();
        return Result.success(list);
    }

    @ApiOperation("获取房间详情")
    @GetMapping("/{id}")
    public Result<Room> getById(@PathVariable Long id) {
        Room room = roomService.getDetail(id);
        return Result.success(room);
    }

    @ApiOperation("新增房间")
    @PostMapping
    public Result<Boolean> save(@RequestBody Room room) {
        boolean result = roomService.save(room);
        return Result.success(result);
    }

    @ApiOperation("更新房间")
    @PutMapping
    public Result<Boolean> update(@RequestBody Room room) {
        boolean result = roomService.updateById(room);
        return Result.success(result);
    }

    @ApiOperation("更新房间状态")
    @PutMapping("/status/{id}")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean result = roomService.updateStatus(id, status);
        return Result.success(result);
    }

    @ApiOperation("删除房间")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = roomService.removeById(id);
        return Result.success(result);
    }
}