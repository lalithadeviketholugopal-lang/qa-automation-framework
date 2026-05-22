package com.qaframework.api;

import com.qaframework.utils.ExtentReportManager;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;
import com.qaframework.retry.RetryAnalyzer;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

/**
 * UserApiTest - REST Assured API tests using JSONPlaceholder (free, stable API).
 * Base URL: https://jsonplaceholder.typicode.com
 */
public class UserApiTest {
	
	private static final String BASE_URL = "https://jsonplaceholder.typicode.com";

	@Test(description = "GET /posts", groups = {"smoke","api"}, retryAnalyzer = RetryAnalyzer.class)
	public void testGetPosts() {
	    given()
	    .when()
	        .get(BASE_URL + "/posts")
	    .then()
	        .statusCode(200)
	        .body("$", not(empty()))
	        .body("[0].id", notNullValue())
	        .body("[0].title", notNullValue());
	    ExtentReportManager.getTest().pass("GET /posts -> 200 OK");
	}

	@Test(description = "GET /posts/1", groups = {"regression","api"}, retryAnalyzer = RetryAnalyzer.class)
	public void testGetSinglePost() {
	    given()
	    .when()
	        .get(BASE_URL + "/posts/1")
	    .then()
	        .statusCode(200)
	        .body("id", equalTo(1))
	        .body("title", notNullValue());
	    ExtentReportManager.getTest().pass("GET /posts/1 -> 200 OK");
	}

	@Test(description = "GET /posts/9999 - not found", groups = {"regression","api","negative"}, retryAnalyzer = RetryAnalyzer.class)
	public void testGetNonExistentPost() {
	    given()
	    .when()
	        .get(BASE_URL + "/posts/9999")
	    .then()
	        .statusCode(404);
	    ExtentReportManager.getTest().pass("GET /posts/9999 -> 404");
	}

	@Test(description = "GET /users", groups = {"smoke","api"}, retryAnalyzer = RetryAnalyzer.class)
	public void testGetUsers() {
	    given()
	    .when()
	        .get(BASE_URL + "/users")
	    .then()
	        .statusCode(200)
	        .body("$", not(empty()))
	        .body("[0].id", notNullValue())
	        .body("[0].email", containsString("@"));
	    ExtentReportManager.getTest().pass("GET /users -> 200 OK");
	}

	@Test(description = "GET /users/1", groups = {"regression","api"}, retryAnalyzer = RetryAnalyzer.class)
	public void testGetSingleUser() {
	    Response response = given()
	    .when()
	        .get(BASE_URL + "/users/1")
	    .then()
	        .statusCode(200)
	        .body("id", equalTo(1))
	        .extract().response();

	    String email = response.jsonPath().getString("email");
	    Assert.assertFalse(email.isEmpty(), "Email should not be empty");
	    ExtentReportManager.getTest().pass("GET /users/1 -> email: " + email);
	}

	@Test(description = "POST /posts - create", groups = {"smoke","api"}, retryAnalyzer = RetryAnalyzer.class)
	public void testCreatePost() {
	    String body = "{ \"title\": \"QA Test Post\", \"body\": \"Automation test\", \"userId\": 1 }";

	    Response response = given()
	        .contentType(ContentType.JSON)
	        .body(body)
	    .when()
	        .post(BASE_URL + "/posts")
	    .then()
	        .statusCode(201)
	        .body("title", equalTo("QA Test Post"))
	        .body("id", notNullValue())
	        .extract().response();

	    Assert.assertNotNull(response.jsonPath().getString("id"));
	    ExtentReportManager.getTest().pass("POST /posts -> 201 Created");
	}

	@Test(description = "PUT /posts/1 - full update", groups = {"regression","api"}, retryAnalyzer = RetryAnalyzer.class)
	public void testUpdatePost() {
	    String body = "{ \"id\": 1, \"title\": \"Updated\", \"body\": \"Updated body\", \"userId\": 1 }";

	    given()
	        .contentType(ContentType.JSON)
	        .body(body)
	    .when()
	        .put(BASE_URL + "/posts/1")
	    .then()
	        .statusCode(200)
	        .body("title", equalTo("Updated"));
	    ExtentReportManager.getTest().pass("PUT /posts/1 -> 200 Updated");
	}

	@Test(description = "PATCH /posts/1 - partial update", groups = {"regression","api"}, retryAnalyzer = RetryAnalyzer.class)
	public void testPatchPost() {
	    String body = "{ \"title\": \"Patched Title\" }";

	    given()
	        .contentType(ContentType.JSON)
	        .body(body)
	    .when()
	        .patch(BASE_URL + "/posts/1")
	    .then()
	        .statusCode(200)
	        .body("title", equalTo("Patched Title"));
	    ExtentReportManager.getTest().pass("PATCH /posts/1 -> 200 Patched");
	}

	@Test(description = "DELETE /posts/1", groups = {"smoke","api"}, retryAnalyzer = RetryAnalyzer.class)
	public void testDeletePost() {
	    given()
	    .when()
	        .delete(BASE_URL + "/posts/1")
	    .then()
	        .statusCode(200);
	    ExtentReportManager.getTest().pass("DELETE /posts/1 -> 200 OK");
	}

	@Test(description = "GET /posts?userId=1 - filter", groups = {"regression","api"}, retryAnalyzer = RetryAnalyzer.class)
	public void testGetPostsByUser() {
	    given()
	        .queryParam("userId", 1)
	    .when()
	        .get(BASE_URL + "/posts")
	    .then()
	        .statusCode(200)
	        .body("$", not(empty()))
	        .body("[0].userId", equalTo(1));
	    ExtentReportManager.getTest().pass("GET /posts?userId=1 -> filtered");
	}
}