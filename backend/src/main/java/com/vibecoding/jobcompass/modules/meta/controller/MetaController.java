package com.vibecoding.jobcompass.modules.meta.controller;

import com.vibecoding.jobcompass.common.api.ApiResponse;
import com.vibecoding.jobcompass.modules.meta.service.MetaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/meta")
public class MetaController {

    private final MetaService metaService;

    public MetaController(MetaService metaService) {
        this.metaService = metaService;
    }

    @GetMapping("/enums")
    public ApiResponse<MetaService.MetaEnumsData> enums() {
        return ApiResponse.success(metaService.getEnums());
    }
}
