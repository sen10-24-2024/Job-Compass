package com.vibecoding.jobcompass.modules.favorite.service;

import java.time.LocalDateTime;
import java.util.List;

public interface FavoriteService {

    FavoriteResult addFavorite(Long userId, Long jobId);

    void cancelFavorite(Long userId, Long jobId);

    FavoritePageData listFavorites(Long userId, Integer pageNo, Integer pageSize);

    record FavoriteResult(
        Long jobId
    ) {
    }

    record FavoriteListItem(
        Long jobId,
        String title,
        String companyName,
        String city,
        String salaryRange,
        String experienceLevel,
        String sourcePlatform,
        LocalDateTime updatedAt,
        LocalDateTime createdAt
    ) {
    }

    record FavoritePageData(
        List<FavoriteListItem> list,
        long pageNo,
        long pageSize,
        long total
    ) {
    }
}
