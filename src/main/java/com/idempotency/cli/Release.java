package com.idempotency.cli;

import com.idempotency.IdempotencyStore;
import com.idempotency.UserStore;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "release")
public class Release implements Runnable {

    @Option(names = { "-k", "--key" }, required = true)
    private String key;
    @Option(names = { "-t", "--token" }, required = true)
    private String token;
    @Option(names = { "-s", "--session" }, required = true)
    String sessionToken;

    @Override
    public void run() {

        String user = UserStore.getSessionUser(sessionToken);

        if (user == null || user.isBlank()) {
            System.out.println("Session Token is invalid");
            return;
        }

        boolean isRelesed = IdempotencyStore.release(key, token, user);
        System.out.println((!isRelesed ? "Failed to release" : "Released the key"));
    }
}
