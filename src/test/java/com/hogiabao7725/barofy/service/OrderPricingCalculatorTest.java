package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.config.model.PricingPolicy;
import com.hogiabao7725.barofy.dto.order.model.OrderPricing;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderPricingCalculatorTest {

    @Mock
    private SystemSettingService systemSettingService;

    private OrderPricingCalculator calculator;

    @BeforeEach
    void setUp() {
        lenient().when(systemSettingService.getPricingPolicy()).thenReturn(PricingPolicy.DEFAULT);
        calculator = new OrderPricingCalculator(systemSettingService);
    }

    @Nested
    @DisplayName("calculate() - Tiered Shipping")
    class TieredShippingTests {

        @Test
        @DisplayName("Should apply base shipping fee (30.000) when subtotal is below discounted threshold (< 1.000.000)")
        void calculate_WhenSubtotalBelowTier1_ShouldApplyBaseShipping() {
            BigDecimal subtotal = new BigDecimal("500000");

            OrderPricing pricing = calculator.calculate(subtotal);

            assertThat(pricing.subtotalAmount()).isEqualByComparingTo("500000");
            assertThat(pricing.shippingFee()).isEqualByComparingTo(PricingPolicy.DEFAULT.baseShippingFee());
            assertThat(pricing.taxAmount()).isEqualByComparingTo("35000"); // 500k * 7%
            assertThat(pricing.totalAmount()).isEqualByComparingTo("565000"); // 500k + 30k + 35k
        }

        @Test
        @DisplayName("Should apply discounted shipping fee (15.000) when subtotal equals discounted threshold (1.000.000)")
        void calculate_WhenSubtotalEqualsTier1_ShouldApplyDiscountedShipping() {
            BigDecimal subtotal = new BigDecimal("1000000");

            OrderPricing pricing = calculator.calculate(subtotal);

            assertThat(pricing.subtotalAmount()).isEqualByComparingTo("1000000");
            assertThat(pricing.shippingFee()).isEqualByComparingTo(PricingPolicy.DEFAULT.discountedShippingFee());
            assertThat(pricing.taxAmount()).isEqualByComparingTo("70000"); // 1M * 7%
            assertThat(pricing.totalAmount()).isEqualByComparingTo("1085000"); // 1M + 15k + 70k
        }

        @Test
        @DisplayName("Should apply discounted shipping fee (15.000) when subtotal is between discounted and free threshold (1.500.000)")
        void calculate_WhenSubtotalBetweenTier1AndFree_ShouldApplyDiscountedShipping() {
            BigDecimal subtotal = new BigDecimal("1500000");

            OrderPricing pricing = calculator.calculate(subtotal);

            assertThat(pricing.subtotalAmount()).isEqualByComparingTo("1500000");
            assertThat(pricing.shippingFee()).isEqualByComparingTo(PricingPolicy.DEFAULT.discountedShippingFee());
            assertThat(pricing.taxAmount()).isEqualByComparingTo("105000"); // 1.5M * 7%
            assertThat(pricing.totalAmount()).isEqualByComparingTo("1620000"); // 1.5M + 15k + 105k
        }

        @Test
        @DisplayName("Should apply free shipping fee (0) when subtotal equals free threshold (2.000.000)")
        void calculate_WhenSubtotalEqualsFreeThreshold_ShouldApplyFreeShipping() {
            BigDecimal subtotal = new BigDecimal("2000000");

            OrderPricing pricing = calculator.calculate(subtotal);

            assertThat(pricing.subtotalAmount()).isEqualByComparingTo("2000000");
            assertThat(pricing.shippingFee()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(pricing.taxAmount()).isEqualByComparingTo("140000"); // 2M * 7%
            assertThat(pricing.totalAmount()).isEqualByComparingTo("2140000"); // 2M + 0 + 140k
        }

        @Test
        @DisplayName("Should apply free shipping fee (0) when subtotal exceeds free threshold (5.000.000)")
        void calculate_WhenSubtotalExceedsFreeThreshold_ShouldApplyFreeShipping() {
            BigDecimal subtotal = new BigDecimal("5000000");

            OrderPricing pricing = calculator.calculate(subtotal);

            assertThat(pricing.subtotalAmount()).isEqualByComparingTo("5000000");
            assertThat(pricing.shippingFee()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(pricing.taxAmount()).isEqualByComparingTo("350000"); // 5M * 7%
            assertThat(pricing.totalAmount()).isEqualByComparingTo("5350000"); // 5M + 0 + 350k
        }

        @Test
        @DisplayName("Should apply base shipping fee (30.000) when subtotal is 0")
        void calculate_WhenSubtotalIsZero_ShouldApplyBaseShipping() {
            BigDecimal subtotal = BigDecimal.ZERO;

            OrderPricing pricing = calculator.calculate(subtotal);

            assertThat(pricing.subtotalAmount()).isEqualByComparingTo("0");
            assertThat(pricing.shippingFee()).isEqualByComparingTo(PricingPolicy.DEFAULT.baseShippingFee());
            assertThat(pricing.taxAmount()).isEqualByComparingTo("0");
            assertThat(pricing.totalAmount()).isEqualByComparingTo("30000");
        }
    }

    @Nested
    @DisplayName("calculate() - Validation & Rounding")
    class ValidationAndRoundingTests {

        @Test
        @DisplayName("Should throw NullPointerException when subtotal is null")
        void calculate_WhenSubtotalIsNull_ShouldThrowNullPointerException() {
            assertThatThrownBy(() -> calculator.calculate(null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("Subtotal must not be null");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when subtotal is negative")
        void calculate_WhenSubtotalIsNegative_ShouldThrowIllegalArgumentException() {
            assertThatThrownBy(() -> calculator.calculate(new BigDecimal("-1000")))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Subtotal must not be negative");
        }

        @ParameterizedTest(name = "subtotal={0} -> expectedTax={1}")
        @CsvSource({
                "125555, 8789",  // 125555 * 0.07 = 8788.85 -> rounds up to 8789
                "125545, 8788"   // 125545 * 0.07 = 8788.15 -> rounds down to 8788
        })
        @DisplayName("Should round tax amount with HALF_UP scale 0")
        void calculate_ShouldRoundTaxAmountProperly(String subtotalStr, String expectedTaxStr) {
            BigDecimal subtotal = new BigDecimal(subtotalStr);
            OrderPricing pricing = calculator.calculate(subtotal);

            assertThat(pricing.taxAmount()).isEqualByComparingTo(expectedTaxStr);
        }
    }
}
