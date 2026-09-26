package com.hogiabao7725.barofy.dto.webhook;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ClerkUserEvent(
        String type,
        Data data
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Data(
            String id,

            @JsonProperty("first_name")
            String firstName,

            @JsonProperty("last_name")
            String lastName,

            @JsonProperty("image_url")
            String imageUrl,

            @JsonProperty("primary_email_address_id")
            String primaryEmailAddressId,

            @JsonProperty("email_addresses")
            List<EmailAddress> emailAddresses
    ) {
        public String extractPrimaryEmail() {
            if (emailAddresses == null || primaryEmailAddressId == null) {
                return null;
            }

            return emailAddresses.stream()
                    .filter(Objects::nonNull)
                    .filter(email -> Objects.equals(email.id(), primaryEmailAddressId))
                    .map(EmailAddress::emailAddress)
                    .filter(email -> email != null && !email.isBlank())
                    .findFirst()
                    .orElse(null);
        }

        public String buildFullName() {
            String first = firstName == null ? "" : firstName.trim();
            String last = lastName == null ? "" : lastName.trim();

            String fullName = (first + " " + last).trim();

            return fullName.isEmpty() ? "Unknown User" : fullName;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EmailAddress(
            String id,
            @JsonProperty("email_address")
            String emailAddress
    ) {}
}
