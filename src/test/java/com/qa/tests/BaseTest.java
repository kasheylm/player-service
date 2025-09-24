package com.qa.tests;

import com.qa.tests.clients.PlayerClient;
import com.qa.tests.utils.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.parsing.Parser;
import org.testng.annotations.BeforeSuite;

public class BaseTest {
    protected PlayerClient playerClient;

    @BeforeSuite(alwaysRun = true)
    public void setUp() {
        RestAssured.baseURI = ConfigManager.getProperty("app.url");
        RestAssured.defaultParser = Parser.JSON;
        playerClient = new PlayerClient();
    }
}