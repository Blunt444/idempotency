package com.idempotency;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class LoadScript {
    public static String loadScript(String path) {
        try (InputStream stream = LoadScript.class.getResourceAsStream(path);) {
            if (stream == null) {
                throw new IllegalStateException("Lua script isn't reachable in " + path);
            }
            String res = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            return res;

        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

}
