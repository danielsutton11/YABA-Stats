package com.dsuttz.yaba.web;

import com.dsuttz.yaba.config.YabaProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.List;

/**
 * Every /public/** call (the city-map userscript) must carry X-Map-Token = one of YABA_MAP_TOKENS.
 * Fails closed if no tokens are set. Several tokens can be live at once, so one can be swapped out
 * (e.g. after a leak) without cutting everyone off at the same moment.
 */
@Component
public class MapTokenFilter extends OncePerRequestFilter {

    private final List<byte[]> tokens;

    public MapTokenFilter(YabaProperties props) {
        String s = props.mapTokens();
        this.tokens = s == null ? List.of() : Arrays.stream(s.split(",")).map(String::trim).filter(t -> t.length() >= 12)
                .map(t -> t.getBytes(StandardCharsets.UTF_8)).toList();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/public/") || "OPTIONS".equals(request.getMethod());   // CORS preflight
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String given = req.getHeader("X-Map-Token");
        byte[] g = given == null ? null : given.trim().getBytes(StandardCharsets.UTF_8);
        boolean ok = g != null && tokens.stream().anyMatch(t -> MessageDigest.isEqual(t, g));
        if (!ok) {
            res.setStatus(401);
            res.setContentType("application/json");
            res.setHeader("Access-Control-Allow-Origin", "https://www.torn.com");
            res.getWriter().write(tokens.isEmpty()
                    ? "{\"error\":\"YABA_MAP_TOKENS is not set on the server\"}"
                    : "{\"error\":\"Missing or wrong map token\"}");
            return;
        }
        chain.doFilter(req, res);
    }
}
