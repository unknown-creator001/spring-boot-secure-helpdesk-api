package learning.helpdesk;

import java.util.*;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;

/** Authentication checks identity; authorization checks what that identity may do. */
@Configuration
class SecurityConfig {
    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        // This API accepts bearer tokens, not browser session cookies. No HTTP session is created.
        return http.csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST,"/tickets").hasRole("CUSTOMER")
                .requestMatchers(HttpMethod.POST,"/tickets/*/resolve").hasRole("AGENT")
                .requestMatchers(HttpMethod.GET,"/tickets","/tickets/*").hasAnyRole("CUSTOMER","AGENT")
                .anyRequest().denyAll())
            .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(converter())))
            .build();
    }

    /** Translate the issuer's realm role names to Spring Security's ROLE_ authorities. */
    JwtAuthenticationConverter converter() {
        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(this::roles);
        return converter;
    }

    Collection<org.springframework.security.core.GrantedAuthority> roles(Jwt token) {
        // Claims can be missing or of an unexpected shape. Fail closed, never grant a default role.
        Object claim = token.getClaims().get("realm_access");
        if (!(claim instanceof Map<?,?> realm) || !(realm.get("roles") instanceof Collection<?> values))
            return List.of();
        return values.stream().filter(role -> "CUSTOMER".equals(role) || "AGENT".equals(role))
            .map(role -> (org.springframework.security.core.GrantedAuthority)new SimpleGrantedAuthority("ROLE_"+role))
            .toList();
    }
}
