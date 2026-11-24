package com.hogiabao7725.barofy.event;

import java.util.UUID;

public record ProductUpdatedEvent(
        UUID productId,
        Action action
) {

    public enum Action {
        CREATED,
        UPDATED
    }
}
