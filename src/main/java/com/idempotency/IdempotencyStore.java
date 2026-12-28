package com.idempotency;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

import com.idempotency.ClaimResult.KeyStatus;
import com.idempotency.redis.RedisClient;

import redis.clients.jedis.Jedis;

public class IdempotencyStore {
    public static final String prefixKey = "idem:key:";
    private static final int claimExpireIn = 20;
    private static final int completeExpireIn = 2000;

    private static final String claimScript = LoadScript.loadScript("/lua/claim.lua");
    private static final String completeScript = LoadScript.loadScript("/lua/complete.lua");
    private static final String releaseScript = LoadScript.loadScript("/lua/release.lua");

    public static ClaimResult claim(String key, String body, String user) {
        try (Jedis j = RedisClient.get()) {
            String redisKey = prefixKey + user + ":" + key;
            String id = UUID.randomUUID().toString();

            MessageDigest digest;

            try {
                digest = MessageDigest.getInstance("SHA-256");
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException("No Such algorithm ", e);
            }

            byte[] hashBytes = digest.digest(body.getBytes(StandardCharsets.UTF_8));

            String result = (String) j.eval(claimScript, List.of(redisKey),
                    List.of(String.valueOf(claimExpireIn), id, HexFormat.of().formatHex(hashBytes)));

            String[] parts = result.split("\t", 2);

            long code = Long.parseLong(parts[0]);

            KeyStatus status = code == 1 ? KeyStatus.COMPLETED
                    : (code == -1 ? KeyStatus.IN_PROGRESS : (code == -2 ? KeyStatus.MISMATCH : KeyStatus.FRESH));
            return new ClaimResult(status, code == 1 ? parts[1] : "", code == 0 ? id : "");
        }
    }

    public static boolean complete(String key, String output, String id, String user) {
        try (Jedis j = RedisClient.get()) {
            String redisKey = prefixKey + user + ":" + key;
            Number result = (Number) j.eval(completeScript, List.of(redisKey),
                    List.of(output, String.valueOf(completeExpireIn), id));

            return result.longValue() == 1;
        }
    }

    public static boolean release(String key, String id, String user) {
        try (Jedis j = RedisClient.get()) {
            String redisKey = prefixKey + user + ":" + key;
            Number result = (Number) j.eval(releaseScript, List.of(redisKey), List.of(id));

            return result.longValue() == 1;
        }
    }
}
