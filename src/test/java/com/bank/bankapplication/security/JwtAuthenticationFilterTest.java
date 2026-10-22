
package com.bank.bankapplication.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void cleanUp() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void testNoAuthorizationHeader()
            throws ServletException, IOException {

        when(request.getHeader("Authorization")).thenReturn(null);

        jwtAuthenticationFilter.doFilterInternal(
                request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService, userDetailsService);
    }

    @Test
    void testAuthorizationHeaderWithoutBearer()
            throws ServletException, IOException {

        when(request.getHeader("Authorization"))
                .thenReturn("Basic abc123");

        jwtAuthenticationFilter.doFilterInternal(
                request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService, userDetailsService);
    }

    @Test
    void testValidToken()
            throws ServletException, IOException {

        String token = "valid-token";
        String email = "jyoti@gmail.com";

        UserDetails userDetails = User.withUsername(email)
                .password("encoded-password")
                .authorities("ROLE_CUSTOMER")
                .build();

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + token);

        when(jwtService.extractEmail(token)).thenReturn(email);
        when(userDetailsService.loadUserByUsername(email))
                .thenReturn(userDetails);
        when(jwtService.isTokenValid(token)).thenReturn(true);

        jwtAuthenticationFilter.doFilterInternal(
                request, response, filterChain);

        assertNotNull(
                SecurityContextHolder.getContext().getAuthentication());

        assertEquals(
                userDetails,
                SecurityContextHolder.getContext()
                        .getAuthentication().getPrincipal());

        verify(userDetailsService).loadUserByUsername(email);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testEmailIsNull()
            throws ServletException, IOException {

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer token");

        when(jwtService.extractEmail("token")).thenReturn(null);

        jwtAuthenticationFilter.doFilterInternal(
                request, response, filterChain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication());

        verifyNoInteractions(userDetailsService);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testInvalidToken()
            throws ServletException, IOException {

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer invalid-token");

        when(jwtService.extractEmail("invalid-token"))
                .thenReturn("jyoti@gmail.com");

        when(userDetailsService.loadUserByUsername("jyoti@gmail.com"))
                .thenReturn(User.withUsername("jyoti@gmail.com")
                        .password("password")
                        .authorities("ROLE_CUSTOMER")
                        .build());

        when(jwtService.isTokenValid("invalid-token"))
                .thenReturn(false);

        jwtAuthenticationFilter.doFilterInternal(
                request, response, filterChain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication());

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testAlreadyAuthenticated()
            throws ServletException, IOException {

        SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.authentication
                        .UsernamePasswordAuthenticationToken(
                        "existing-user", null, List.of())
        );

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer token");

        when(jwtService.extractEmail("token"))
                .thenReturn("jyoti@gmail.com");

        jwtAuthenticationFilter.doFilterInternal(
                request, response, filterChain);

        verifyNoInteractions(userDetailsService);
        verify(jwtService, never()).isTokenValid("token");
        verify(filterChain).doFilter(request, response);
    }
}
