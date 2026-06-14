package org.example.config;

import com.alibaba.csp.sentinel.annotation.aspectj.SentinelResourceAspect;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRule;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRuleManager;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

/**
 * Sentinel 服务端配置类
 * 实现服务降级、熔断、限流
 */
@Configuration
public class SentinelConfig {

    @Value("${spring.application.name:cgb-order-service}")
    private String serviceName;

    /**
     * Sentinel 注解支持
     */
    @Bean
    public SentinelResourceAspect sentinelResourceAspect() {
        return new SentinelResourceAspect();
    }

    /**
     * 初始化限流规则
     */
    @PostConstruct
    public void initFlowRules() {
        List<FlowRule> rules = new ArrayList<>();

        // 创建订单限流
        FlowRule createOrderRule = new FlowRule();
        createOrderRule.setResource("createOrder");
        createOrderRule.setCount(50);
        createOrderRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        createOrderRule.setLimitApp("default");
        rules.add(createOrderRule);

        // 查询订单限流
        FlowRule queryOrderRule = new FlowRule();
        queryOrderRule.setResource("findByUserId");
        queryOrderRule.setCount(100);
        queryOrderRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        queryOrderRule.setLimitApp("default");
        rules.add(queryOrderRule);

        FlowRuleManager.loadRules(rules);
    }

    /**
     * 初始化降级规则（熔断）
     */
    @PostConstruct
    public void initDegradeRules() {
        List<DegradeRule> rules = new ArrayList<>();

        // 创建订单服务降级 - 基于异常比例
        DegradeRule createOrderDegrade = new DegradeRule();
        createOrderDegrade.setResource("createOrder");
        createOrderDegrade.setGrade(RuleConstant.DEGRADE_GRADE_EXCEPTION_RATIO);
        createOrderDegrade.setCount(0.5); // 异常比例阈值 50%
        createOrderDegrade.setTimeWindow(10); // 熔断时长 10秒
        createOrderDegrade.setMinRequestAmount(10); // 最小请求数
        createOrderDegrade.setStatIntervalMs(1000); // 统计间隔
        rules.add(createOrderDegrade);

        // 查询订单服务降级 - 基于响应时间
        DegradeRule queryOrderDegrade = new DegradeRule();
        queryOrderDegrade.setResource("findByUserId");
        queryOrderDegrade.setGrade(RuleConstant.DEGRADE_GRADE_RT);
        queryOrderDegrade.setCount(500); // 响应时间阈值 500ms
        queryOrderDegrade.setTimeWindow(10); // 熔断时长 10秒
        queryOrderDegrade.setMinRequestAmount(5); // 最小请求数
        rules.add(queryOrderDegrade);

        DegradeRuleManager.loadRules(rules);
    }

    /**
     * 通用降级处理方法
     */
    public static String fallbackHandler(String resourceName, Throwable e) {
        return "{\"code\": 503, \"message\": \"服务暂时不可用\", \"resource\": \"" + resourceName + "\", \"error\": \"" + e.getMessage() + "\"}";
    }

    /**
     * 通用限流处理方法
     */
    public static String blockHandler(String resourceName, BlockException e) {
        return "{\"code\": 429, \"message\": \"请求被限流\", \"resource\": \"" + resourceName + "\", \"blockType\": \"" + e.getClass().getSimpleName() + "\"}";
    }
}