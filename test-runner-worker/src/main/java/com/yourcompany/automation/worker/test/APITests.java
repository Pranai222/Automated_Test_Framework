package com.yourcompany.automation.worker.test;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;

public class APITests {

    private static String baseUrl;
    private static String apiKey;

    @BeforeSuite(alwaysRun = true)
    public static void initBaseUrl() {
        String prop = System.getProperty("TARGET_API_URL");
        String env  = System.getenv("TARGET_API_URL");

        baseUrl = (prop != null && !prop.isBlank()) ? prop : env;
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "https://reqres.in/api";
        }
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }

        apiKey = System.getenv("REQRES_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            apiKey = System.getProperty("REQRES_API_KEY", "reqres-free-v1");
        }

        RestAssured.baseURI = baseUrl;

        System.out.println("TARGET_API_URL property = " + prop);
        System.out.println("TARGET_API_URL env      = " + env);
        System.out.println("Effective Base API URL  = " + baseUrl);
        System.out.println("Using API Key: " + apiKey);
    }

    @Test(groups = {"api", "smoke"})
    public void testGetUsers() {
        String path = "/users?page=2";
        System.out.println("GET " + baseUrl + path);

        Response res = RestAssured
                .given()
                .baseUri(baseUrl)
                .header("x-api-key", apiKey)
                .when()
                .get(path);

        System.out.println("Status: " + res.getStatusCode());
        res.getBody().prettyPrint();

        Assert.assertEquals(res.getStatusCode(), 200,
                "Expected HTTP 200 from " + baseUrl + path);
    }

    @Test(groups = {"api", "smoke"})
    public void testCreateUser() {
        String path = "/users";
        String payload = "{ \"name\": \"John Doe\", \"job\": \"leader\" }";
        System.out.println("POST " + baseUrl + path);
        System.out.println("Using API Key: " + apiKey);

        Response res = RestAssured
                .given()
                .baseUri(baseUrl)
                .header("Content-Type", "application/json")
                .header("x-api-key", apiKey)
                .body(payload)
                .when()
                .post(path);

        System.out.println("Status: " + res.getStatusCode());
        res.getBody().prettyPrint();

        Assert.assertEquals(res.getStatusCode(), 201,
                "Expected HTTP 201 from " + baseUrl + path);
    }
}
