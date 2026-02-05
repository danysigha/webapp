package com.csye6225.reactive_web_service.apis;

import static io.restassured.RestAssured.get;
import static io.restassured.RestAssured.when;
import static io.restassured.RestAssured.with;
import static io.restassured.RestAssured.given;
import io.restassured.http.Cookie;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;

import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class ApiTestsBis {
    
    @Test
    public void givenUrl_whenSuccessOnGetsResponseAndJsonHasRequiredKV_thenCorrect() {
        get("/events?id=390").then().statusCode(200)
        .assertThat().body("data.leagueId", equalTo(35));
    }

    @Test
    public void givenUrl_whenJsonResponseHasArrayWithGivenValuesUnderKey_thenCorrect() {
        get("/events?id=390").then().assertThat()
        .body("odds.price", hasItems("1.30f", "5.25f"));
    }

    @Test
    public void whenRequestGet_thenOk() {
        when().request("GET", "/users/eugenp").then().statusCode(200);
    }

    @Test
    public void whenRequestHead_thenOK() {
        when().request("HEAD", "/users/eugenp").then().statusCode(200);
    }

    class Odd {
        private float para1;
        private int para2;
        private float para3;
        private String para4;

        Odd(float first, int second, float third, String fourth) {
            this.para1 = first;
            this.para2 = second;
            this.para3 = third;
            this.para4 = fourth;
        }
    }

    @Test
    public void whenRequestedPost_thenCreated() {
        with().body(new Odd(5.25f, 1, 13.1f, "X"))
        .when()
        .request("POST", "/odds/new")
        .then()
        .statusCode(201);
    }

    @BeforeEach
    public void setup() {
        RestAssured.baseURI = "https://api.github.com";
        RestAssured.port = 443;
    }

    @Test
    public void whenMeasureResponseTime_thenOK() {
        Response response = RestAssured.get("/users/eugenp");
        long timeInMS = response.time();
        long timeInS = response.timeIn(TimeUnit.SECONDS);

        assertThat(timeInS, equalTo(timeInMS/1000));
    }

    @Test
    public void whenValidateResponseTime_thenSuccess() {
        when().get("/users/eugenp").then().time(lessThan(5000L));
    }

    @Test
    public void whenValidateResponseTimeInSeconds_thenSuccess() {
        when().get("/users/eugenp").then().time(lessThan(5L), TimeUnit.SECONDS);
    }

    // only use to log the initial request

    @Test
    public void whenLogRequest_thenOk() {
        given().log().all().when().get("/users.eugenp").then().statusCode(200);
    }

    @Test
    public void whenLogRequestSpecific_thenOk() {
        given().log().params().when().get("/users/eugenp").then().statusCode(200);
    }

    @Test
    public void whenLogResponse_thenOK() {
        when().get("/repos/eugenp/tutorials").then().log().body().statusCode(200);
    }

    @Test
    public void whenLogResponseIfErrorOccured_thenSuccess() {
        when().get("/users/eugenp").then().log().ifError();
        when().get("/users/eugenp").then().log().ifStatusCodeMatches(greaterThan(200));
        when().get("/users/eugenp").then().log().ifStatusCodeMatches(greaterThan(200));
    }

    @Test
    public void whenLogOnlyIfValidationFailed_thenSuccess() {
        when().get("/users/eugenp").then().log().ifValidationFails().statusCode(200);

        given().log().ifValidationFails().when().get("/users/eugenp").then().statusCode(200);
    }

    // setting path parameter

    @Test
    public void whenUsePathParam_thenOk() {
        given().pathParam("user", "eugenp")
        .when().get("/users/{user}/repos")
        .then().statusCode(200);
    }


    @Test
    public void whenUseMultiplePathParam_thenOK() {
        given().pathParams("owner", "eugenp", "repo", "tutorials")
        .when().get("/repos/{owner}/{repo}", "tutorials")
        .then().statusCode(200);
    }

    // we’ve used named path parameters, 
    // but we can also add unnamed parameters, 
    // and even combine the two
    // Note that the unnamed parameters are index-based.

    @Test
    public void whenUseMultiplePathParam_thenOK_bis() {
        given().pathParams("owner", "eugenp")
        .when().get("/repos/{owner}/{repo}", "tutorials")
        .then().statusCode(200);
    }

    // setting query parameters

    // The param() method will act like queryParam() with GET requests.

    @Test
    public void whenUseQueryParam_thenOK() {
        given().queryParam("q", "john")
        .when().get("/search/users").then()
        .statusCode(200);
    }

    @Test
    public void whenUseMultipleQueryParam_thenOK() {

        int perPage = 20;
        given().queryParam("q", "john")
        .queryParam("per_page", perPage)
        .when().get("/search/users").then().body("items.size()", is(perPage));

        given().queryParams("q", "john", "per_page", 
        perPage).when().get("/search/users").then().body("items.size()", is(perPage));
    }


    // setting form parameters

    @Test
    public void whenUseFormParam_thenSuccess() {

        // ormParam() adds a Content-Type header with the value 
        // “application/x-www-form-urlencoded

        given().formParams("username", "john",
         "password", "1234").post("/");

        // The param() method will act life formParam() for POST requests.

        given().params("username", 
        "john", "password", 
        "1234").post("/");
    }


    // setting headers

    @Test
    public void whenUseCustomeHeader_thenOK() {
        given().header("User-Agent",
            "MyAppName").when().get("/users/eugenp")
            .then().statusCode(200);
    }

    @Test
    public void whenUseMultipleHeaderValues_thenOK() {
        given().header("My-Header", "val1", "val2")
        .when().get("/users/eugenp").then().statusCode(200);
    }

    @Test
    public void whenMultipleHeaders_thenOK() {
        given().headers("User-Agent", "MyAppName",
         "Accept-Charset", "utf-8")
         .when().get("/users/eugenp")
         .then().statusCode(200);
    }


    // adding cookies

    @Test
    public void whenUseCookie_thenOK() {
        given().cookie("session_id", "1234")
        .when().get("/users/eugenp").then()
        .statusCode(200);
    }

    @Test
    public void whenUseCookieBuilder_thenOK() {
        Cookie myCookie = new Cookie.Builder("session_id", "1234")
        .setSecured(true)
        .setComment("session id cookie")
        .build();

        given().cookie(myCookie)
        .when().get("/users/eugenp")
        .then().statusCode(200);
    }
}
