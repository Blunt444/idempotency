package com.idempotency.cli;

import java.util.Scanner;

import com.idempotency.Tokenizer;
import com.idempotency.redis.RedisClient;

import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(name = "Idempotency", subcommands = {Claim.class, Complete.class, Release.class, Login.class, Register.class})
public class Main {
    public final static Scanner sc = new Scanner(System.in);
    

    public static void main(String[] args) {
        CommandLine cmd = new CommandLine(new Main());
        try {
            while (true) {

                System.out.print("idempotency> ");

                if (!sc.hasNextLine())
                    break;

                String command = sc.nextLine().trim();

                if (command.isBlank())
                    continue;

                if (command.equalsIgnoreCase("exit") || command.equalsIgnoreCase("quit"))
                    break;

                String[] tokens = Tokenizer.tokenize(command).toArray(new String[0]);

                cmd.execute(tokens);
            }

        } finally {
            RedisClient.close();
        }
    }
}
