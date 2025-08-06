package com.muse_eum.app.common.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedissonConfig {
    @Value("${data.redis.host}")
    private String redisHost;

    @Value("${data.redis.port}")
    private String redisPort;

    @Value("${data.redis.password}")
    private String redisPassword;

    // redis://i13e204.p.ssafy.io:6379

    @Bean
    public RedissonClient redissonClient() {
        Config config = new Config();
        String address = "redis://" + redisHost + ":" + redisPort;
        config.useSingleServer()
                .setAddress(address)
                .setConnectionPoolSize(10)
                .setConnectionMinimumIdleSize(5)
                .setPassword(redisPassword);

        return Redisson.create(config);
    }
}
