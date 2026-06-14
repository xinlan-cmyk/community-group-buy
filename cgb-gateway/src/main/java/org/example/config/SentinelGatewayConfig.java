package org.example.config;

import com.alibaba.csp.sentinel.adapter.gateway.common.rule.GatewayFlowRule;
import com.alibaba.csp.sentinel.adapter.gateway.common.rule.GatewayRuleManager;
import com.alibaba.csp.sentinel.adapter.gateway.sc.SentinelGatewayFilter;
import com.alibaba.csp.sentinel.adapter.gateway.sc.callback.BlockRequestHandler;
import com.alibaba.csp.sentinel.adapter.gateway.sc.callback.GatewayCallbackManager;
import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import jakarta.annotation.PostConstruct;
import java.util.HashSet;
import java.util.Set;

/**
 * Sentinel 网关配置类
 * 实现网关层限流、熔断、降级
 */
@Configuration
public class SentinelGatewayConfig {

    @Value("${sentinel.gateway-rules[0].resource-name:user-route}")
    private String userRouteName;

    @Value("${sentinel.gateway-rules[0].count:100}")
    private int userRouteCount;

    @Value("${sentinel.gateway-rules[1].resource-name:product-route}")
    private String productRouteName;

    @Value("${sentinel.gateway-rules[1].count:200}")
    private int productRouteCount;

    @Value("${sentinel.gateway-rules[2].resource-name:order-route}")
    private String orderRouteName;

    @Value("${sentinel.gateway-rules[2].count:150}")
    private int orderRouteCount;

    /**
     * 初始化网关限流规则
     */
    @PostConstruct
    public void initGatewayRules() {
        Set<GatewayFlowRule> rules = new HashSet<>();

        // 用户服务限流规则
        rules.add(new GatewayFlowRule(userRouteName)
                .setResourceMode(0) // ROUTE_ID
                .setGrade(RuleConstant.FLOW_GRADE_QPS)
                .setCount(userRouteCount)
                .setIntervalSec(1)
                .setControlBehavior(RuleConstant.CONTROL_BEHAVIOR_RATE_LIMITER)
                .setMaxQueueingTimeoutMs(500));

        // 商品服务限流规则
        rules.add(new GatewayFlowRule(productRouteName)
                .setResourceMode(0)
                .setGrade(RuleConstant.FLOW_GRADE_QPS)
                .setCount(productRouteCount)
                .setIntervalSec(1)
                .setControlBehavior(RuleConstant.CONTROL_BEHAVIOR_RATE_LIMITER)
                .setMaxQueueingTimeoutMs(500));

        // 订单服务限流规则
        rules.add(new GatewayFlowRule(orderRouteName)
                .setResourceMode(0)
                .setGrade(RuleConstant.FLOW_GRADE_QPS)
                .setCount(orderRouteCount)
                .setIntervalSec(1)
                .setControlBehavior(RuleConstant.CONTROL_BEHAVIOR_RATE_LIMITER)
                .setMaxQueueingTimeoutMs(500));

        GatewayRuleManager.loadRules(rules);
    }


    /**
     * 配置限流降级响应
     */
    @PostConstruct
    public void initBlockHandler() {
        BlockRequestHandler blockRequestHandler = new BlockRequestHandler() {
            @Override
            public Mono<ServerResponse> handleRequest(ServerWebExchange exchange, Throwable t) {
                return ServerResponse.status(HttpStatus.TOO_MANY_REQUESTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(BodyInserters.fromValue("{\"code\": 429, \"message\": \"请求过于频繁，请稍后重试\", \"timestamp\": " + System.currentTimeMillis() + "}"));
            }
        };
        GatewayCallbackManager.setBlockHandler(blockRequestHandler);
    }
}