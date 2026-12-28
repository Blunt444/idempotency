package com.idempotency.cli;

import com.idempotency.UserStore;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "register")
public class Register implements Runnable {

    @Option(names = { "-u", "--user" }, required = true)
    String username;
    @Option(names = { "-p", "--password" }, required = true)
    String password;

    @Override
    public void run() {
        boolean result = UserStore.register(username, password);

        if(!result){
            System.out.println("username is taken or username is blank");
        }
        else{
            System.out.println("Registered successfully, Login to continue");
        }
    }
}
