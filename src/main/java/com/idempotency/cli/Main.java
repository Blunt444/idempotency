package com.idempotency.cli;

import java.util.Scanner;
import java.util.regex.Pattern;

import com.idempotency.redis.RedisClient;

import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(name = "Idempotency", subcommands = {Claim.class, Complete.class, Release.class})
public class Main {
    public final static Scanner sc = new Scanner(System.in);
    private final static Pattern pattern = Pattern.compile("\\s+");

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

                cmd.execute(pattern.split(command));
            }

        } finally {
            RedisClient.close();
        }
    }
}
