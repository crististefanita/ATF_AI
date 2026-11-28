package com.api.client;

import com.support.config.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;

import static io.restassured.http.ContentType.JSON;

public final class ApiClient {
    private ApiClient() {
    }

    public static synchronized void init() {
        ConfigManager.require("base.url.api");
    }

    public static RequestSpecification request() {
        RequestSpecification req = requestWithoutAuth();

        String token = ConfigManager.require("auth.token");
        if (!token.isBlank()) {
            req.header("Authorization", "Bearer " + token);
        }
        return req;
    }

    public static RequestSpecification requestWithoutAuth() {
        return RestAssured.given()
                .baseUri(ConfigManager.require("base.url.api"))
                .contentType(JSON)
                .accept(JSON);
    }
}
