package com.idempotency.cli;

import com.idempotency.UserStore;

import picocli.CommandLine;
import picocli.CommandLine.Option;

@CommandLine.Command(name = "login")
public class Login implements Runnable{

    @Option(names= {"-u", "--user"}, required=true)
    String username;
    @Option(names={"-p", "--password"}, required=true)
    String password;

    @Override
    public void run(){
        String result = UserStore.login(username, password);

        if(result == null || result.isBlank()){
            System.out.println("Failed to login. username is not registered or password is wrong");
        }
        else{
            System.out.println("Login successfull. Here is the Session Token: " + result);
        }
    }
    
}
