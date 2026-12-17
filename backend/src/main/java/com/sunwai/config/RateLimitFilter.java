package com.sunwai.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lightweight per-IP rate limiter for anonymous credential endpoints.
 *
 * Limits: 20 requests per IP per minute on /api/track and /api/chamber/enter.
 * Exceeding the limit returns 429.  Counters reset every 60 seconds.
 *
 * This is a defence-in-depth measure.  Production deployments should also
 * configure rate limiting at the reverse-proxy layer (nginx/APIGW).
 */
@Configuration
public class RateLimitFilter {

    private static final int MAX_REQUESTS = 20;
    private static final long WINDOW_MS   = 60_000L;

    @Bean
    public FilterRegistrationBean<Filter> rateLimitFilterBean() {
        FilterRegistrationBean<Filter> bean = new FilterRegistrationBean<>();
        bean.setFilter(new PerIpRateLimitFilter());
        bean.addUrlPatterns("/api/track", "/api/chamber/enter");
        bean.setOrder(2); // after security headers filter
        return bean;
    }

    static class PerIpRateLimitFilter implements Filter {

        // Key: IP address. Value: [count, windowStartEpochMs]
        private final ConcurrentHashMap<String, long[]> counters = new ConcurrentHashMap<>();

        @Override
        public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
                throws IOException, ServletException {

            HttpServletRequest  httpReq = (HttpServletRequest)  req;
            HttpServletResponse httpRes = (HttpServletResponse) res;

            String ip = httpReq.getRemoteAddr();
            long   now = Instant.now().toEpochMilli();

            counters.compute(ip, (k, v) -> {
                if (v == null || now - v[1] > WINDOW_MS) return new long[]{1, now};
                v[0]++;
                return v;
            });

            long[] entry = counters.get(ip);
            if (entry != null && entry[0] > MAX_REQUESTS) {
                httpRes.setStatus(429);
                httpRes.setContentType("application/json");
                httpRes.getWriter().write("{\"error\":\"Too many requests. Please wait before trying again.\"}");
                return;
            }

            chain.doFilter(req, res);
        }
    }
}
