package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.dto.config.response.PricingConfigResponse;
import com.hogiabao7725.barofy.service.SystemSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/configs")
@RequiredArgsConstructor
public class ConfigController {

    private final SystemSettingService systemSettingService;

    @GetMapping("/pricing")
    public ApiResponse<PricingConfigResponse> getPricingConfig() {
        PricingConfigResponse response = systemSettingService.getPricingConfig();
        return ApiResponse.success("Pricing configuration fetched successfully", response);
    }
}
