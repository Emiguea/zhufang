package com.zhufang.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhufang.common.Result;
import com.zhufang.entity.RoomAttribute;
import com.zhufang.mapper.RoomAttributeMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "房间属性管理")
@RestController
@RequestMapping("/api/attribute")
@RequiredArgsConstructor
public class RoomAttributeController {

    private final RoomAttributeMapper roomAttributeMapper;

    @ApiOperation("获取所有属性列表")
    @GetMapping("/list")
    public Result<List<RoomAttribute>> list() {
        List<RoomAttribute> list = roomAttributeMapper.selectList(
                new LambdaQueryWrapper<RoomAttribute>()
                        .eq(RoomAttribute::getStatus, 1)
                        .eq(RoomAttribute::getDeleted, 0)
                        .orderByAsc(RoomAttribute::getAttrType)
                        .orderByAsc(RoomAttribute::getSort)
        );
        return Result.success(list);
    }

    @ApiOperation("根据类型获取属性列表")
    @GetMapping("/byType/{attrType}")
    public Result<List<RoomAttribute>> getByType(@PathVariable String attrType) {
        List<RoomAttribute> list = roomAttributeMapper.selectList(
                new LambdaQueryWrapper<RoomAttribute>()
                        .eq(RoomAttribute::getAttrType, attrType)
                        .eq(RoomAttribute::getStatus, 1)
                        .eq(RoomAttribute::getDeleted, 0)
                        .orderByAsc(RoomAttribute::getSort)
        );
        return Result.success(list);
    }

    @ApiOperation("新增属性")
    @PostMapping
    public Result<Boolean> save(@RequestBody RoomAttribute attribute) {
        int result = roomAttributeMapper.insert(attribute);
        return Result.success(result > 0);
    }

    @ApiOperation("更新属性")
    @PutMapping
    public Result<Boolean> update(@RequestBody RoomAttribute attribute) {
        int result = roomAttributeMapper.updateById(attribute);
        return Result.success(result > 0);
    }

    @ApiOperation("删除属性")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        int result = roomAttributeMapper.deleteById(id);
        return Result.success(result > 0);
    }
}