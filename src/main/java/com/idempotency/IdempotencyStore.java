package com.idempotency;

import java.util.List;

import com.idempotency.ClaimResult.KeyStatus;
import com.idempotency.redis.RedisClient;

import redis.clients.jedis.Jedis;

public class IdempotencyStore {
    public static final String prefixKey = "idem:key:";
    private static final int claimExpireIn = 10;
    private static final int completeExpireIn = 2000;

    private static final String claimScript = LoadScript.loadScript("/lua/claim.lua");
    private static final String completeScript = LoadScript.loadScript("/lua/complete.lua");

    public static ClaimResult claim(String key) {
        try (Jedis j = RedisClient.get()) {
            String redisKey = prefixKey + key;
            Number result = (Number) j.eval(claimScript, List.of(redisKey), List.of(String.valueOf(claimExpireIn)));

            KeyStatus status = result.longValue() == 1 ? KeyStatus.REPEATED : KeyStatus.FRESH;
            return new ClaimResult(status);
        }
    }

    public static boolean complete(String key, String output) {
        try (Jedis j = RedisClient.get()) {
            String redisKey = prefixKey + key;
            Number result = (Number) j.eval(completeScript, List.of(redisKey),
                    List.of(output, String.valueOf(completeExpireIn)));

            return result.longValue() == 1;
        }
    }
}
