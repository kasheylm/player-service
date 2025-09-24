package com.qa.tests.utils;

import com.qa.tests.dto.Player;

public class TestDataGenerator {

    public static Player createValidPlayer(String role) {
        Player player = new Player();
        player.setLogin("user" + System.nanoTime());
        player.setPassword("Password123");
        player.setScreenName("screen" + System.nanoTime());
        player.setGender("male");
        player.setAge(25);
        player.setRole(role);
        return player;
    }
}