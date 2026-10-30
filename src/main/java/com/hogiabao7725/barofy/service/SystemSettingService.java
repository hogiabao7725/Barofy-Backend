package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.config.model.PricingPolicy;
import com.hogiabao7725.barofy.dto.config.response.PricingConfigResponse;

public interface SystemSettingService {

    PricingPolicy getPricingPolicy();

    PricingConfigResponse getPricingConfig();

    void refreshPricingPolicy();
}
