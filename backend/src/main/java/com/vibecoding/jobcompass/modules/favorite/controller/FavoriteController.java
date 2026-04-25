package com.vibecoding.jobcompass.modules.favorite.controller;

import com.vibecoding.jobcompass.common.api.ApiResponse;
import com.vibecoding.jobcompass.common.security.SecurityUtils;
import com.vibecoding.jobcompass.modules.favorite.service.FavoriteService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/favorites/jobs")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @PostMapping("/{jobId}")
    public ApiResponse<FavoriteService.FavoriteResult> addFavorite(@PathVariable Long jobId) {
        Long userId = SecurityUtils.getCurrentUserIdOrThrow();
        return ApiResponse.success(favoriteService.addFavorite(userId, jobId));
    }

    @DeleteMapping("/{jobId}")
    public ApiResponse<Void> cancelFavorite(@PathVariable Long jobId) {
        Long userId = SecurityUtils.getCurrentUserIdOrThrow();
        favoriteService.cancelFavorite(userId, jobId);
        return ApiResponse.success();
    }

    @GetMapping
    public ApiResponse<FavoriteService.FavoritePageData> listFavorite(
        @RequestParam(defaultValue = "1") Integer pageNo,
        @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        Long userId = SecurityUtils.getCurrentUserIdOrThrow();
        return ApiResponse.success(favoriteService.listFavorites(userId, pageNo, pageSize));
    }
}
