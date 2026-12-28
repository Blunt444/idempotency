package com.idempotency.cli;

import com.idempotency.ClaimResult;
import com.idempotency.IdempotencyStore;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "claim")
public class Claim implements Runnable {

    @Option(names = { "-k", "--key" }, required = true)
    private String key;
    @Option(names = {"-b", "--body"}, required = true)
    private String body;
    @Option(names = {"-u", "--user"}, required = true)
    private String user;

    @Override
    public void run() {
        ClaimResult result = IdempotencyStore.claim(key, body, user);

        System.out.println("Status: " + result.keyStatus() + " ,Result: "
                + (result.result().isBlank() && !(result.keyStatus() == ClaimResult.KeyStatus.COMPLETED)
                        ? "Not yet completed"
                        : result.result())
                + " ,Token: "
                + (result.id().isBlank() && !(result.keyStatus() == ClaimResult.KeyStatus.FRESH) ? "No Token"
                        : result.id()));
    }
}
