package com.moneyworks4me.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Reads users from src/test/resources/testdata/users.json by key (e.g. "OMEGA"). */
public final class TestDataReader {

    private static final String USERS_FILE = "src/test/resources/testdata/users.json";
    private static JsonNode users;

    private TestDataReader() { }

    public record User(String key, String email, String password, String plan,
                       String accountType, List<String> expectedPlans) { }

    public static synchronized User getUser(String key) {
        if (users == null) {
            try {
                users = new ObjectMapper().readTree(new File(USERS_FILE));
            } catch (IOException e) {
                throw new RuntimeException("Cannot read " + USERS_FILE
                        + " - copy users.example.json to users.json and fill it in", e);
            }
        }
        JsonNode u = users.get(key);
        if (u == null) {
            throw new IllegalArgumentException("No user '" + key + "' in " + USERS_FILE);
        }
        List<String> plans = new ArrayList<>();
        if (u.has("expectedPlans")) {
            u.get("expectedPlans").forEach(p -> plans.add(p.asText()));
        }
        return new User(key, u.get("email").asText(), u.get("password").asText(), u.get("plan").asText(),
                u.path("accountType").asText(""), plans);
    }
}
