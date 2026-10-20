package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.payment.response.PaymentIntentResponse;
import com.hogiabao7725.barofy.dto.payment.response.PaymentStatusResponse;
import com.hogiabao7725.barofy.enums.OrderStatus;
import com.hogiabao7725.barofy.enums.PaymentStatus;
import com.hogiabao7725.barofy.security.jwt.UserPrincipal;
import com.hogiabao7725.barofy.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PaymentControllerTest {

    @Mock
    private PaymentService paymentService;

    @InjectMocks
    private PaymentController paymentController;

    private MockMvc mockMvc;
    private UUID userId;
    private UUID orderId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        orderId = UUID.randomUUID();

        HandlerMethodArgumentResolver authenticationPrincipalResolver = new HandlerMethodArgumentResolver() {
            @Override
            public boolean supportsParameter(MethodParameter parameter) {
                return parameter.getParameterType().isAssignableFrom(UserPrincipal.class);
            }

            @Override
            public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                          NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
                return new UserPrincipal(userId, "customer@example.com");
            }
        };

        mockMvc = MockMvcBuilders.standaloneSetup(paymentController)
                .setCustomArgumentResolvers(authenticationPrincipalResolver)
                .build();
    }

    @Test
    @DisplayName("POST /payments/{orderId}/intent should delegate to PaymentService and return 200 with response")
    void shouldCreatePaymentIntentSuccessfully() throws Exception {
        PaymentIntentResponse expectedResponse = new PaymentIntentResponse(
                "pi_test_123_secret_abc"
        );

        when(paymentService.createPaymentIntent(userId, orderId)).thenReturn(expectedResponse);

        mockMvc.perform(post("/payments/{orderId}/intent", orderId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.clientSecret").value("pi_test_123_secret_abc"));

        verify(paymentService).createPaymentIntent(userId, orderId);
    }

    @Test
    @DisplayName("GET /payments/{orderId}/status should delegate to PaymentService and return 200 with status response")
    void shouldGetPaymentStatusSuccessfully() throws Exception {
        PaymentStatusResponse expectedResponse = new PaymentStatusResponse(
                OrderStatus.CONFIRMED,
                PaymentStatus.PAID,
                true
        );

        when(paymentService.getPaymentStatus(userId, orderId)).thenReturn(expectedResponse);

        mockMvc.perform(get("/payments/{orderId}/status", orderId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.data.paymentStatus").value("PAID"))
                .andExpect(jsonPath("$.data.isPaid").value(true));

        verify(paymentService).getPaymentStatus(userId, orderId);
    }
}
