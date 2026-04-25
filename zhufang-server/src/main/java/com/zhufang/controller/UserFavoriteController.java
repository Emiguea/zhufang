package com.zhufang.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zhufang.common.PageQuery;
import com.zhufang.common.Result;
import com.zhufang.common.UserContext;
import com.zhufang.entity.UserFavorite;
import com.zhufang.service.UserFavoriteService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "收藏管理")
@RestController
@RequestMapping("/api/favorite")
@RequiredArgsConstructor
public class UserFavoriteController {

    private final UserFavoriteService userFavoriteService;

    @ApiOperation("分页查询收藏列表")
    @GetMapping("/page")
    public Result<IPage<UserFavorite>> page(PageQuery pageQuery) {
        Long userId = UserContext.getUserId();
        IPage<UserFavorite> page = userFavoriteService.pageList(pageQuery, userId);
        return Result.success(page.getRecords(), page.getTotal());
    }

    @ApiOperation("获取当前用户的收藏列表")
    @GetMapping("/my")
    public Result<List<UserFavorite>> getMyFavorites() {
        Long userId = UserContext.getUserId();
        List<UserFavorite> list = userFavoriteService.getByUserId(userId);
        return Result.success(list);
    }

    @ApiOperation("切换收藏状态")
    @PostMapping("/toggle")
    public Result<Boolean> toggle(@RequestParam Long roomId, @RequestParam Long apartmentId) {
        Long userId = UserContext.getUserId();
        boolean result = userFavoriteService.toggleFavorite(userId, roomId, apartmentId);
        return Result.success(result);
    }

    @ApiOperation("检查是否已收藏")
    @GetMapping("/check")
    public Result<Boolean> check(@RequestParam Long roomId) {
        Long userId = UserContext.getUserId();
        boolean result = userFavoriteService.isFavorited(userId, roomId);
        return Result.success(result);
    }

    @ApiOperation("取消收藏")
    @DeleteMapping("/{id}")
    public Result<Boolean> remove(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        boolean result = userFavoriteService.removeFavorite(id, userId);
        return Result.success(result);
    }
}