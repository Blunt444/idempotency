package com.idempotency.cli;

import com.idempotency.IdempotencyStore;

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
    @Option(names = {"-u", "--user"}, required=true)
    String user;

    @Override
    public void run() {

        boolean isCompleted = IdempotencyStore.complete(key, result, token, user);

        System.out.println("Status: " + isCompleted);
    }
}
