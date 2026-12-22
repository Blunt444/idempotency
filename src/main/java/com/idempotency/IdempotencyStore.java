package com.idempotency;

import java.util.List;

import com.idempotency.ClaimResult.KeyStatus;
import com.idempotency.redis.RedisClient;

import redis.clients.jedis.Jedis;

public class IdempotencyStore {
    public static final String prefixKey = "idem:key:";
    private static final int expireIn = 10;

    private static final String claimScript = LoadScript.loadScript("/lua/claim.lua");

    public static ClaimResult claim(String key) {
        try (Jedis j = RedisClient.get()) {
            String redisKey = prefixKey + key;
            Number result = (Number) j.eval(claimScript, List.of(redisKey), List.of(String.valueOf(expireIn)));

            KeyStatus status = result.longValue() == 1? KeyStatus.REPEATED : KeyStatus.FRESH;
            return new ClaimResult(status);
        }
    }
}
