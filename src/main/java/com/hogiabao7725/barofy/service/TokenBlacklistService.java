package com.hogiabao7725.barofy.service;

import java.time.Duration;

public interface TokenBlacklistService {
    void add(String token, Duration remainingTtl);

    boolean contains(String token);
}
