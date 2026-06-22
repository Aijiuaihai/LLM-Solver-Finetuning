package com.spongebob.magic_conch_backend.filter;

import com.spongebob.magic_conch_backend.config.SecurityConfig;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Autowired;
// 补充Claims类导入
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final SecurityConfig.JwtSecretKeyProvider secretKeyProvider;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(SecurityConfig.JwtSecretKeyProvider secretKeyProvider, UserDetailsService userDetailsService) {
        this.secretKeyProvider = secretKeyProvider;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String uri = request.getRequestURI();
        String authHeader = request.getHeader("Authorization");
        System.out.println(">> JwtFilter ENTER, URI=" + uri + ", Authorization header=" + authHeader);


        if ("/api/user/login".equals(uri) || "/api/user/register".equals(uri)) {
            filterChain.doFilter(request, response);
            return;
        }


        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println(">> JwtFilter: no valid Authorization header, skip authentication");
            filterChain.doFilter(request, response);
            return;
        }


        String jwt = authHeader.substring(7);
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(secretKeyProvider.getSecretKey())
                    .build()
                    .parseClaimsJws(jwt)
                    .getBody();

            String username = claims.getSubject();
            System.out.println(">> JwtFilter: parsed subject = " + username);

            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            System.out.println(">> JwtFilter: loaded UserDetails = " + userDetails);
            System.out.println(">> JwtFilter: authorities = " + userDetails.getAuthorities());

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid JWT token: " + e.getMessage());
            return;
        }

        filterChain.doFilter(request, response);
    }

}