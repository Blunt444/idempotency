package com.idempotency.cli;

import com.idempotency.IdempotencyStore;
import com.idempotency.UserStore;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "complete")
public class Complete implements Runnable {

    @Option(names = { "-k", "--key" }, required = true)
    String key;
    @Option(names = { "-r", "--result" }, required = true)
    String result;
    @Option(names = { "-t", "--token" }, required = true)
    String token;
    @Option(names = { "-s", "--session" }, required = true)
    String sessionToken;

    @Override
    public void run() {
        
        String user = UserStore.getSessionUser(sessionToken);

        if(user == null || user.isBlank()){
                System.out.println("Session Token is invalid");
                return;
        }

        boolean isCompleted = IdempotencyStore.complete(key, result, token, user);

        System.out.println("Status: " + isCompleted);
    }
}
