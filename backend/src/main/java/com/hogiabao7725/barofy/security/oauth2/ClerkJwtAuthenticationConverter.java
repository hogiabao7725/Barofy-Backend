package com.hogiabao7725.barofy.security.oauth2;

import com.hogiabao7725.barofy.service.UserService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ClerkJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken>{

    private final UserService userService;

    @Override
    public AbstractAuthenticationToken convert(@NotNull Jwt jwt) {
        // 'jwt' is already verified (signature, exp,...)
        // by Spring OAuth2 Resource Server before reaching here
        String clerkId = jwt.getSubject();

        if (clerkId == null || clerkId.isBlank()) {
            log.warn("JWT token does not contain a valid subject (clerkId)");
            return new JwtAuthenticationToken(jwt, Collections.emptyList(), "");
        }

        Collection<GrantedAuthority> authorities = extractAuthorities(clerkId);

        // return a Authentication that is verified
        return new JwtAuthenticationToken(jwt, authorities, clerkId);
    }

    private Collection<GrantedAuthority> extractAuthorities(String clerkId) {
        return userService.findUserRoleByClerkId(clerkId)
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority(role.name()))
                .map(List::of)
                .orElseGet(() -> {
                    log.warn("User with Clerk ID '{}' not found in database. Assigning empty authorities.", clerkId);
                    return Collections.emptyList();
                });
    }
}
