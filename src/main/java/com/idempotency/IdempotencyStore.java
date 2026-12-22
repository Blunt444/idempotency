package com.idempotency;

import com.idempotency.redis.RedisClient;

import redis.clients.jedis.Jedis;

public class IdempotencyStore {
    public static final String prefixKey = "idem:key:";
    private static final int expireIn = 10;

    public static ClaimResult claim(String key) {
        try (Jedis j = RedisClient.get()) {
            String redisKey = prefixKey + key;
            boolean keyExists = j.exists(redisKey);

            if(keyExists){
                return new ClaimResult(ClaimResult.KeyStatus.REPEATED);
            }
            else{
                j.setex(redisKey, expireIn, "");
                return new ClaimResult(ClaimResult.KeyStatus.FRESH);
            }
            // throw new UnsupportedOperationException("Not yet implemented");
        }
    }
}
