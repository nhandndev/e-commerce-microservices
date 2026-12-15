package com.example.shopcore.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Slf4j
@Component
@Profile("Local")
@RequiredArgsConstructor
public class RedisDtoDemo implements CommandLineRunner {
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    @Override
    public void run(String... args) throws Exception {
        ProductDemo product = new ProductDemo("Bàn phím", 250000L);
        String key = "shopcore:lab:product:demo";
        String productJson = objectMapper.writeValueAsString(product);
        stringRedisTemplate.opsForValue().set(key, productJson, Duration.ofSeconds(30));
        String savedJson = stringRedisTemplate.opsForValue().get(key);
        ProductDemo savedProduct = objectMapper.readValue(savedJson, ProductDemo.class);
        log.info("Read from Redis: {} - {} VND", savedProduct.name(), savedProduct.priceVnd());
    }

}
