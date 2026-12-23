package com.idempotency.cli;

import com.idempotency.IdempotencyStore;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "release")
public class Release implements Runnable{

    @Option(names = {"-k", "--key"}, required = true)
    private String key;
    @Option(names = {"-t", "--token"}, required = true)
    private String token;

    @Override
    public void run(){
        boolean isRelesed = IdempotencyStore.release(key, token);
        System.out.println((!isRelesed ? "Failed to release" : "Released the key"));
    }
}
