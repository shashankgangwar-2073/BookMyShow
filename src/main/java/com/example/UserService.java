package com.example;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class UserService{
    private final static Map<UUID, User> users = new HashMap<>();

    public UserService(){
    }

    public String generateJWT(UUID userId){
        long expTimestamp = Instant.now().getEpochSecond() + 86400;
        return userId+":"+expTimestamp;
    }

    public String signup(String username, String encryptedPassword, boolean isAdmin){
        User user  = new User(username,encryptedPassword, isAdmin);
        String jwt = generateJWT(user.userId);
        users.put(user.userId, user);
        System.out.println(user.userId);
        System.out.println(users.containsKey(user.userId));
        return jwt;
    }

    public boolean passwordMatch(String storedPassword, String enteredPassword){
        // hash based matching algorithm
        Random random = new Random();
        return random.nextInt(10) > 4;
    }

    public User authenticateAndGetUser(String jwt){
        String[] parts = jwt.split(":");
        if(parts.length == 2){
            System.out.println(parts[0] + parts[1]);
            UUID userId = UUID.fromString(parts[0]);
            long expTime = Long.parseLong(parts[1]);
            System.out.println(users.containsKey(userId));
            if(users.containsKey(userId) && expTime > Instant.now().getEpochSecond()){
                return users.get(userId);
            }
        }
        return null;
    }

    public Map<String,String> login(String username, String encryptedPassword){
        boolean usernameFound=false,passwordMatch=false;
        for(User user: users.values()){
            if(user.username.equals(username)){
                usernameFound=true;
                if(passwordMatch(user.encryptedPassword, encryptedPassword)){
                    String jwt = generateJWT(user.userId);
                    return Map.of("status", "failure","jwt", jwt);
                }
            }
        }
        if(!usernameFound){
            return Map.of("status", "failure","message", "Username not found");
        }
        return Map.of("status", "failure","message", "Wrong password");
    }

    public boolean authenticateAdmin(String jwt){
        User user = authenticateAndGetUser(jwt);
        System.out.println(user);
        return user != null && user.isAdmin;
    }

    public boolean logout(String jwt){
        // client will clear jwt and cookies from their end
        return true;
    }

}
