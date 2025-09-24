package com.qa.tests.clients;

import com.qa.tests.dto.Player;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class PlayerClient {

    private RequestSpecification getRequestSpecification() {
        return given()
                .filters(new AllureRestAssured(), new RequestLoggingFilter(), new ResponseLoggingFilter())
                .contentType(ContentType.JSON);
    }

    @Step("GET /player/create/{editor} - Create a new player")
    public Response createPlayer(String editor, Player player) {
        return getRequestSpecification()
                .pathParam("editor", editor)
                .queryParam("age", player.getAge())
                .queryParam("gender", player.getGender())
                .queryParam("login", player.getLogin())
                .queryParam("password", player.getPassword())
                .queryParam("role", player.getRole())
                .queryParam("screenName", player.getScreenName())
                .get("/player/create/{editor}");
    }

    @Step("POST /player/get - Get player by ID: {playerId}")
    public Response getPlayerById(long playerId) {
        return getRequestSpecification()
                .body(Map.of("playerId", playerId))
                .post("/player/get");
    }

    @Step("GET /player/get/all - Get all players")
    public Response getAllPlayers() {
        return getRequestSpecification()
                .get("/player/get/all");
    }

    @Step("PATCH /player/update/{editor}/{id} - Update player")
    public Response updatePlayer(String editor, long playerId, Player playerUpdateRequest) {
        return getRequestSpecification()
                .pathParam("editor", editor)
                .pathParam("id", playerId)
                .body(playerUpdateRequest)
                .patch("/player/update/{editor}/{id}");
    }

    @Step("DELETE /player/delete/{editor} - Delete player with ID: {playerId}")
    public Response deletePlayer(String editor, long playerId) {
        return getRequestSpecification()
                .pathParam("editor", editor)
                .body(Map.of("playerId", playerId))
                .delete("/player/delete/{editor}");
    }
}
