package com.idempotency;

import java.util.List;
import java.util.UUID;

import com.idempotency.redis.RedisClient;

import at.favre.lib.crypto.bcrypt.BCrypt;
import redis.clients.jedis.Jedis;

public class UserStore {

    private static final String registerScript = LoadScript.loadScript("/lua/register.lua");
    public final static String prefixKey = "idem:users:";
    public final static String sessionPrefixKey = "idem:session:";

    public static boolean register(String username, String password) {

        if (!validateUsername(username)) {
            return false;
        }

        String cryted = BCrypt.withDefaults().hashToString(12, password.toCharArray());

        try (Jedis j = RedisClient.get()) {
            String key = prefixKey + username;
            Number result = (Number) j.eval(registerScript, List.of(key), List.of(cryted));

            return result.longValue() == 1;
        }
    }

    public static String login(String username, String password) {

        if (!validateUsername(username)) {
            return null;
        }

        try (Jedis j = RedisClient.get()) {
            String key = prefixKey + username;

            String cryted = j.get(key);

            if (cryted == null || cryted.isBlank()) {
                return null;
            }

            BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), cryted);

            if (result.verified) {
                String sessionToken = UUID.randomUUID().toString();
                j.setex(sessionPrefixKey + sessionToken, 300, username);
                return sessionToken;
            }
            return null;
        }
    }

    public static boolean validateUsername(String username) {
        if (username == null || username.isBlank())
            return false;
        return !username.contains(":");
    }

    public static boolean validateSessionToken(String token) {
        try (Jedis j = RedisClient.get()) {
            String key = sessionPrefixKey + token;
            boolean exists = j.exists(key);

            return exists;
        }
    }

    public static String getSessionUser(String token) {
        try (Jedis j = RedisClient.get()) {
            String key = sessionPrefixKey + token;
            return j.get(key);
        }
    }
}
