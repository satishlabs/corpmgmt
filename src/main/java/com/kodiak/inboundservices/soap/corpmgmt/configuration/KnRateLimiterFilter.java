package com.kodiak.inboundservices.soap.corpmgmt.configuration;

import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpSoapPropConf;
import com.kodiak.microservices.platform.framework.ratelimiter.KnTokenBucketRateLimiterService;
import com.kodiak.microservices.platform.framework.ratelimiter.exception.KnTokenBucketRateLimiterException;
import com.kodiak.microservices.platform.logger.KnLogger;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;
import lombok.Setter;
import org.apache.hc.core5.http.HttpStatus;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;

import java.io.IOException;

@Configuration
@Getter
@Setter
@DependsOn("knCorpSoapPropConf")
public class KnRateLimiterFilter implements Filter {
    private static final KnLogger logger = KnLogger.getLogger(KnRateLimiterFilter.class);

    public static final String HEALTH_CHECK = "health";
    private static final String CORPMGMT_BUCKET = "CORPMGMT_BUCKET";

    @Autowired
    private KnTokenBucketRateLimiterService tokenBucketRateLimiter;

    private static KnRateLimiterFilter instance;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        Filter.super.init(filterConfig);
    }

    @PostConstruct
    public void registerInstance() {
        logger.info("[KnRateLimiterFilter] Bean initialized. Calling refreshRateLimiter().");
        instance = this;
        logger.info("[KnRateLimiterFilter] tokenBucketRateLimiter injected? {}", (tokenBucketRateLimiter != null));
        logger.info("[KnRateLimiterFilter] KnCorpSoapPropConf.getInstance() null? {}", (KnCorpSoapPropConf.getInstance() == null));
        try {
            refreshRateLimiter();
            logger.info("[KnRateLimiterFilter] refreshRateLimiter() completed successfully.");
        } catch (Exception e) {
            logger.error("[KnRateLimiterFilter] refreshRateLimiter() threw exception during startup", e);
            throw e;
        }
    }

    /**
     * Re-initializes the rate limiter bucket with the latest config values.
     * Call this after properties are refreshed.
     */
    public void refreshRateLimiter() {
        String methodName = "refreshRateLimiter()";
        KnCorpSoapPropConf corpSoapPropConf = KnCorpSoapPropConf.getInstance();
        logger.info(methodName + ": Enter. corpSoapPropConf is null? " + (corpSoapPropConf == null));
        logger.info(methodName + ": tokenBucketRateLimiter is null? " + (tokenBucketRateLimiter == null));

        int capacity = corpSoapPropConf.getRateCapacity();
        int refill = corpSoapPropConf.getRateLimitRefillIntervalInSeconds();
        logger.info(methodName + ": Config values: capacity=" + capacity + ", refill=" + refill + ", enabled=" + corpSoapPropConf.getRateLimitEnabled());
        try {
            logger.info(methodName + ": hasBucket(" + CORPMGMT_BUCKET + ") call starting");
            boolean hasBucket = tokenBucketRateLimiter.hasBucket(CORPMGMT_BUCKET);
            logger.info(methodName + ": hasBucket(" + CORPMGMT_BUCKET + ") returned " + hasBucket);
            if (hasBucket) {
                logger.info(methodName + ": updateBucket(" + CORPMGMT_BUCKET + ") starting");
                tokenBucketRateLimiter.updateBucket(CORPMGMT_BUCKET, capacity, refill);
                logger.info(methodName + ": updateBucket(" + CORPMGMT_BUCKET + ") completed");
            } else {
                logger.info(methodName + ": addBucket(" + CORPMGMT_BUCKET + ") starting");
                tokenBucketRateLimiter.addBucket(CORPMGMT_BUCKET, capacity, refill);
                logger.info(methodName + ": addBucket(" + CORPMGMT_BUCKET + ") completed");
            }
        } catch (KnTokenBucketRateLimiterException e) {
            logger.error(methodName + ": KnTokenBucketRateLimiterException while updating/adding rate limiter", e);
        } catch (RuntimeException e) {
            logger.error(methodName + ": RuntimeException while updating/adding rate limiter", e);
            throw e;
        }
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        final String methodName = "doFilter(ServletRequest, ServletResponse, FilterChain)";
        try {
            if (!isRateLimitEnabled()) {
                logger.debug(methodName + ": Rate limiting is disabled, passing through.");
                filterChain.doFilter(servletRequest, servletResponse);
                return;
            }
            HttpServletRequest httpServletRequest = (HttpServletRequest) servletRequest;
            HttpServletResponse httpServletResponse = (HttpServletResponse) servletResponse;
            String requestURI = httpServletRequest.getRequestURI();
            logger.debug(methodName, "Request URI: ", requestURI);

            // Skip rate limiting for health checks and UI requests
            if (isHealthCheckRequest(requestURI) || isStaticOrUIResource(requestURI)) {
                logger.debug(methodName, "Skipping rate limiting for: ", requestURI);
                filterChain.doFilter(servletRequest, servletResponse);
                return;
            }
            // returns 429 if the rate limit is exceeded
            if (!tokenBucketRateLimiter.tryConsume(CORPMGMT_BUCKET)) {
                logger.debug(methodName, "Rate limit exceeded for request: ", requestURI);
                httpServletResponse.setContentType("application/json");
                httpServletResponse.setCharacterEncoding("UTF-8");
                httpServletResponse.setStatus(HttpStatus.SC_TOO_MANY_REQUESTS);
                httpServletResponse.getWriter().write(getFailureResponse().toJSONString());
                return;
            }
            filterChain.doFilter(servletRequest, servletResponse);
        } catch (KnTokenBucketRateLimiterException e) {
            logger.error(methodName, "Error while consuming token: ", e);
            filterChain.doFilter(servletRequest, servletResponse);
        } catch (Exception e) {
            logger.error(methodName, "Unexpected error: ", e);
            filterChain.doFilter(servletRequest, servletResponse);
        }
    }

    public static void refreshRateLimiterConfigs() {
        logger.info("[KnRateLimiterFilter] Static refreshRateLimiterConfigs() called.");
        if (instance != null) {
            instance.refreshRateLimiter();
        } else {
            logger.warn("[KnRateLimiterFilter] Static refreshRateLimiterConfigs() called but instance is null!");
        }
    }

    public boolean isRateLimitEnabled() {
        int enabled = KnCorpSoapPropConf.getInstance().getRateLimitEnabled();
        logger.debug("isRateLimitEnabled() called. Current value: " + enabled);
        return enabled == 1;
    }



    /**
     * Determines if a request is for a health check endpoint that should bypass rate limiting.
     * Add all health check endpoints here.
     */
    private boolean isHealthCheckRequest(String requestURI) {
        return "/healthcheckstatus".equals(requestURI)
                || "/healthcheckstatus/".equals(requestURI)
                || "/RestPoCCorp/isAlive".equals(requestURI);
    }

    /**
     * Determines if a request is for a static or UI resource that should bypass rate limiting.
     * This includes static files (js, css, images, fonts, etc.) and UI-specific paths.
     */
    private boolean isStaticOrUIResource(String requestURI) {
        // Check for static resource extensions
        if (requestURI.endsWith(".js") || requestURI.endsWith(".css") ||
                requestURI.endsWith(".html") || requestURI.endsWith(".png") ||
                requestURI.endsWith(".jpg") || requestURI.endsWith(".gif") ||
                requestURI.endsWith(".svg") || requestURI.endsWith(".ico") ||
                requestURI.endsWith(".woff") || requestURI.endsWith(".woff2") ||
                requestURI.endsWith(".ttf")) {
            return true;
        }
        // Check for UI-specific or websocket paths
        return requestURI.startsWith("/static/") || requestURI.startsWith("/assets/") || requestURI.startsWith("/ws/");
    }

    @Bean
    public FilterRegistrationBean<KnRateLimiterFilter> rateLimiterFilter() {
        FilterRegistrationBean<KnRateLimiterFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(this);
        registrationBean.addUrlPatterns("/*");
        registrationBean.setName("rateLimiterFilter");
        registrationBean.setOrder(1);
        return registrationBean;
    }

    /**
     * Returns a JSON response for rate limit exceeded.
     */
    private JSONObject getFailureResponse() {
        JSONObject errorObj = new JSONObject();
        JSONObject innerError = new JSONObject();
        innerError.put("code", 1429);
        innerError.put("msg", "CORPMGMT Server is currently busy. Please try again later.");
        errorObj.put("error", innerError);
        return errorObj;
    }


}
