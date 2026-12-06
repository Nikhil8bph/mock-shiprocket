package com.woodmistri.shiprocketmock.security;

import com.woodmistri.shiprocketmock.dtos.common.ApiUserDto;
import com.woodmistri.shiprocketmock.dtos.common.AuthTokenDto;
import com.woodmistri.shiprocketmock.facade.AuthFacade;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BearerTokenAuthFilter extends OncePerRequestFilter {

    private final AuthFacade authFacade;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String token = extractToken(request);
        if (StringUtils.hasText(token)) {
            Optional<AuthTokenDto> tokenOpt = authFacade.findValidToken(token);
            if (tokenOpt.isPresent()) {
                ApiUserDto user = tokenOpt.get().getUser();
                String fullName = ((user.getFirstName() != null ? user.getFirstName() : "")
                        + " "
                        + (user.getLastName() != null ? user.getLastName() : "")).trim();
                AuthUserPrincipal principal = new AuthUserPrincipal(
                        user.getId(),
                        user.getCompanyId(),
                        user.getCompanyName(),
                        user.getEmail(),
                        fullName.isEmpty() ? "API User" : fullName,
                        token
                );
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(principal, token, principal.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }
        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            String bearer = authHeader.substring(7).trim();
            if (StringUtils.hasText(bearer)) {
                return bearer;
            }
        }
        String queryToken = request.getParameter("token");
        if (StringUtils.hasText(queryToken)) {
            return queryToken.trim();
        }
        return null;
    }
}
