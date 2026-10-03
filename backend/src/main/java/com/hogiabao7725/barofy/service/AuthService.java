package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.auth.request.RegisterRequest;
import com.hogiabao7725.barofy.dto.auth.response.RegisterResponse;

public interface AuthService {

    RegisterResponse register(RegisterRequest request);
}
