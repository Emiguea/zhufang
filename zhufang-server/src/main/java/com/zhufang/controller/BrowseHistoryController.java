package com.zhufang.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zhufang.common.PageQuery;
import com.zhufang.common.Result;
import com.zhufang.common.UserContext;
import com.zhufang.entity.BrowseHistory;
import com.zhufang.service.BrowseHistoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "浏览历史管理")
@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
public class BrowseHistoryController {

    private final BrowseHistoryService browseHistoryService;

    @ApiOperation("分页查询浏览历史")
    @GetMapping("/page")
    public Result<IPage<BrowseHistory>> page(PageQuery pageQuery) {
        Long userId = UserContext.getUserId();
        IPage<BrowseHistory> page = browseHistoryService.pageList(pageQuery, userId);
        return Result.success(page.getRecords(), page.getTotal());
    }

    @ApiOperation("获取当前用户的浏览历史")
    @GetMapping("/my")
    public Result<List<BrowseHistory>> getMyHistory() {
        Long userId = UserContext.getUserId();
        List<BrowseHistory> list = browseHistoryService.getByUserId(userId);
        return Result.success(list);
    }

    @ApiOperation("添加浏览历史")
    @PostMapping
    public Result<Void> addHistory(@RequestParam Long roomId, @RequestParam Long apartmentId) {
        Long userId = UserContext.getUserId();
        browseHistoryService.addBrowseHistory(userId, roomId, apartmentId);
        return Result.success();
    }

    @ApiOperation("删除浏览历史")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        boolean result = browseHistoryService.deleteHistory(id, userId);
        return Result.success(result);
    }

    @ApiOperation("清空浏览历史")
    @DeleteMapping("/clear")
    public Result<Boolean> clear() {
        Long userId = UserContext.getUserId();
        boolean result = browseHistoryService.clearHistory(userId);
        return Result.success(result);
    }
}