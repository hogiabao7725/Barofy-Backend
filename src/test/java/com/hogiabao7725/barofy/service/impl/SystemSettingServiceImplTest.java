package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.config.model.PricingPolicy;
import com.hogiabao7725.barofy.dto.config.response.PricingConfigResponse;
import com.hogiabao7725.barofy.entity.SystemSetting;
import com.hogiabao7725.barofy.repository.SystemSettingRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SystemSettingServiceImplTest {

    @Mock
    private SystemSettingRepository systemSettingRepository;

    @InjectMocks
    private SystemSettingServiceImpl systemSettingService;

    @Test
    @DisplayName("init/refreshPricingPolicy should load settings from DB into PricingPolicy")
    void refreshPricingPolicy_ShouldLoadSettingsFromDb() {
        when(systemSettingRepository.findByGroupNameAndIsPublicTrue("PRICING")).thenReturn(List.of(
                SystemSetting.builder().key("VAT_RATE").value("0.08").groupName("PRICING").isPublic(true).build(),
                SystemSetting.builder().key("FREE_SHIPPING_THRESHOLD").value("2500000").groupName("PRICING").isPublic(true).build(),
                SystemSetting.builder().key("DISCOUNTED_SHIPPING_THRESHOLD").value("1500000").groupName("PRICING").isPublic(true).build(),
                SystemSetting.builder().key("BASE_SHIPPING_FEE").value("35000").groupName("PRICING").isPublic(true).build(),
                SystemSetting.builder().key("DISCOUNTED_SHIPPING_FEE").value("18000").groupName("PRICING").isPublic(true).build()
        ));

        systemSettingService.init();
        PricingPolicy policy = systemSettingService.getPricingPolicy();

        assertThat(policy.vatRate()).isEqualByComparingTo("0.08");
        assertThat(policy.freeShippingThreshold()).isEqualByComparingTo("2500000");
        assertThat(policy.discountedShippingThreshold()).isEqualByComparingTo("1500000");
        assertThat(policy.baseShippingFee()).isEqualByComparingTo("35000");
        assertThat(policy.discountedShippingFee()).isEqualByComparingTo("18000");

        PricingConfigResponse response = systemSettingService.getPricingConfig();
        assertThat(response.vatRate()).isEqualByComparingTo("0.08");
        assertThat(response.freeShippingThreshold()).isEqualByComparingTo("2500000");
    }

    @Test
    @DisplayName("refreshPricingPolicy should fallback to default policy when DB fails")
    void refreshPricingPolicy_WhenDbFails_ShouldKeepDefaultPolicy() {
        when(systemSettingRepository.findByGroupNameAndIsPublicTrue("PRICING"))
                .thenThrow(new RuntimeException("DB Connection timeout"));

        systemSettingService.refreshPricingPolicy();
        PricingPolicy policy = systemSettingService.getPricingPolicy();

        assertThat(policy).isEqualTo(PricingPolicy.DEFAULT);
    }
}
