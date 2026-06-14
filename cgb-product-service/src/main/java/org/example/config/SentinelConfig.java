package org.example.config;

import com.alibaba.csp.sentinel.annotation.aspectj.SentinelResourceAspect;
import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRule;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRuleManager;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

/**
 * Sentinel 商品服务配置类
 */
@Configuration
public class SentinelConfig {

    @Bean
    public SentinelResourceAspect sentinelResourceAspect() {
        return new SentinelResourceAspect();
    }

    @PostConstruct
    public void initFlowRules() {
        List<FlowRule> rules = new ArrayList<>();

        // 查询商品列表限流
        FlowRule queryListRule = new FlowRule();
        queryListRule.setResource("findAllProducts");
        queryListRule.setCount(200);
        queryListRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        rules.add(queryListRule);

        // 查询商品详情限流
        FlowRule queryDetailRule = new FlowRule();
        queryDetailRule.setResource("findProductById");
        queryDetailRule.setCount(150);
        queryDetailRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        rules.add(queryDetailRule);

        // 扣减库存限流
        FlowRule decreaseStockRule = new FlowRule();
        decreaseStockRule.setResource("decreaseStock");
        decreaseStockRule.setCount(50);
        decreaseStockRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        rules.add(decreaseStockRule);

        FlowRuleManager.loadRules(rules);
    }

    @PostConstruct
    public void initDegradeRules() {
        List<DegradeRule> rules = new ArrayList<>();

        // 扣减库存熔断 - 基于异常比例
        DegradeRule decreaseStockDegrade = new DegradeRule();
        decreaseStockDegrade.setResource("decreaseStock");
        decreaseStockDegrade.setGrade(RuleConstant.DEGRADE_GRADE_EXCEPTION_RATIO);
        decreaseStockDegrade.setCount(0.3);
        decreaseStockDegrade.setTimeWindow(15);
        decreaseStockDegrade.setMinRequestAmount(5);
        rules.add(decreaseStockDegrade);

        DegradeRuleManager.loadRules(rules);
    }

    public static String fallbackHandler(String resourceName, Throwable e) {
        return "{\"code\": 503, \"message\": \"服务暂时不可用\", \"resource\": \"" + resourceName + "\"}";
    }

    public static String blockHandler(String resourceName) {
        return "{\"code\": 429, \"message\": \"请求被限流\", \"resource\": \"" + resourceName + "\"}";
    }
}