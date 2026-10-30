package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.config.model.PricingPolicy;
import com.hogiabao7725.barofy.dto.config.response.PricingConfigResponse;
import com.hogiabao7725.barofy.entity.SystemSetting;
import com.hogiabao7725.barofy.repository.SystemSettingRepository;
import com.hogiabao7725.barofy.service.SystemSettingService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SystemSettingServiceImpl implements SystemSettingService {

    public static final String GROUP_PRICING = "PRICING";

    public static final String KEY_VAT_RATE = "VAT_RATE";
    public static final String KEY_FREE_SHIPPING_THRESHOLD = "FREE_SHIPPING_THRESHOLD";
    public static final String KEY_DISCOUNTED_SHIPPING_THRESHOLD = "DISCOUNTED_SHIPPING_THRESHOLD";
    public static final String KEY_BASE_SHIPPING_FEE = "BASE_SHIPPING_FEE";
    public static final String KEY_DISCOUNTED_SHIPPING_FEE = "DISCOUNTED_SHIPPING_FEE";

    private final SystemSettingRepository systemSettingRepository;
    private volatile PricingPolicy currentPolicy = PricingPolicy.DEFAULT;

    @PostConstruct
    public void init() {
        refreshPricingPolicy();
    }

    @Override
    public PricingPolicy getPricingPolicy() {
        return currentPolicy;
    }

    @Override
    public PricingConfigResponse getPricingConfig() {
        return PricingConfigResponse.from(currentPolicy);
    }

    @Override
    public void refreshPricingPolicy() {
        try {
            Map<String, String> settings = systemSettingRepository.findByGroupNameAndIsPublicTrue(GROUP_PRICING)
                    .stream()
                    .collect(Collectors.toMap(SystemSetting::getKey, SystemSetting::getValue));

            BigDecimal vatRate = parseBigDecimal(settings.get(KEY_VAT_RATE), PricingPolicy.DEFAULT.vatRate());
            BigDecimal freeShippingThreshold = parseBigDecimal(settings.get(KEY_FREE_SHIPPING_THRESHOLD), PricingPolicy.DEFAULT.freeShippingThreshold());
            BigDecimal discountedShippingThreshold = parseBigDecimal(settings.get(KEY_DISCOUNTED_SHIPPING_THRESHOLD), PricingPolicy.DEFAULT.discountedShippingThreshold());
            BigDecimal baseShippingFee = parseBigDecimal(settings.get(KEY_BASE_SHIPPING_FEE), PricingPolicy.DEFAULT.baseShippingFee());
            BigDecimal discountedShippingFee = parseBigDecimal(settings.get(KEY_DISCOUNTED_SHIPPING_FEE), PricingPolicy.DEFAULT.discountedShippingFee());

            this.currentPolicy = new PricingPolicy(
                    vatRate,
                    freeShippingThreshold,
                    discountedShippingThreshold,
                    baseShippingFee,
                    discountedShippingFee
            );
            log.info("SystemSettingService: PricingPolicy initialized/refreshed from DB: {}", currentPolicy);
        } catch (Exception ex) {
            log.error("Failed to load pricing policy from DB. Falling back to default policy.", ex);
        }
    }

    private BigDecimal parseBigDecimal(String value, BigDecimal defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException ex) {
            log.warn("Invalid numeric format [value={}]. Falling back to default: {}", value, defaultValue);
            return defaultValue;
        }
    }
}
