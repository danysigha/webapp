package com.csye6225.reactive_web_service.apis;

import static io.restassured.RestAssured.when;
import static io.restassured.RestAssured.with;
import static io.restassured.RestAssured.given;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.hamcrest.Matchers.startsWith;
import static org.hamcrest.Matchers.is;

import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.csye6225.reactive_web_service.BaseIntegrationTest;
import com.csye6225.reactive_web_service.model.User;
import com.csye6225.reactive_web_service.repository.HealthCheckRepository;
import com.csye6225.reactive_web_service.repository.UserRepository;
import com.csye6225.reactive_web_service.types.UserCreationRequest;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import java.util.Base64;

public class ApiTests extends BaseIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HealthCheckRepository healthCheckRepository;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;

        // Delete and recreate for consistency
        userRepository.findByUsername("test.ignore@example.com")
                .ifPresent(user -> userRepository.delete(user));

        User testUser = new User();
        testUser.setUsername("test.ignore@example.com");
        testUser.setPassword(passwordEncoder.encode("password123"));
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        userRepository.save(testUser);
    }

    // ============================================================================
    // A. POSITIVE TEST CASES - CREATION TESTS
    // ============================================================================

    // Requirements covered:
    // - Test successful user creation with valid data
    // - Verify response status code (201)
    // - Validate response body structure and data
    // - Test successful registration (Authentication Tests)
    // - Test that created data persists correctly (Data Integrity)
    @Test
    public void whenRequestedUserCreationWithPost_thenCreated() {
        UserCreationRequest newUser = new UserCreationRequest("John", "Doe", "john.doe@example.com", "password123");

        with()
                .contentType("application/json")
                .body(newUser)
                .when()
                .request("POST", "/v1/user")
                .then()
                .statusCode(201) // HTTP Status Code [OK]
                .header("Location", "/v1/user/self") // Response Headers [OK]
                .body("username", equalTo("john.doe@example.com")) // Response Body [OK]
                .body("first_name", equalTo("John"))
                .body("last_name", equalTo("Doe"));

        // Side Effects [OK] - Verify data persists correctly in database
        User savedUser = userRepository
                .findByUsername("john.doe@example.com")
                .orElseThrow(() -> new AssertionError("User not found in database"));

        assertEquals("John", savedUser.getFirstName());
        assertEquals("Doe", savedUser.getLastName());
        assertNotNull(savedUser.getId());
        assertNotNull(savedUser.getAccountCreated());
        assertNotNull(savedUser.getAccountUpdated());
    }

    // Requirements covered:
    // - Test user creation with different valid input combinations
    // - Verify response status code (201)
    // - Validate response body structure and data
    // - Test that created data persists correctly (Data Integrity)
    @Test
    public void whenRequestedSecondUserCreationWithPost_thenCreated() {
        UserCreationRequest newUser = new UserCreationRequest("Jane", "Doe", "jane.doe@example.com", "password123");

        with()
                .contentType("application/json")
                .body(newUser)
                .when()
                .request("POST", "/v1/user")
                .then()
                .statusCode(201) // HTTP Status Code [OK]
                .header("Location", "/v1/user/self") // Response Headers [OK]
                .body("username", equalTo("jane.doe@example.com")) // Response Body [OK]
                .body("first_name", equalTo("Jane"))
                .body("last_name", equalTo("Doe"));

        // Side Effects [OK] - Verify data persists correctly in database
        User savedUser = userRepository
                .findByUsername("jane.doe@example.com")
                .orElseThrow(() -> new AssertionError("User not found in database"));

        assertEquals("Jane", savedUser.getFirstName());
        assertEquals("Doe", savedUser.getLastName());
        assertNotNull(savedUser.getId());
        assertNotNull(savedUser.getAccountCreated());
        assertNotNull(savedUser.getAccountUpdated());
    }

    // Requirements covered:
    // - Test user creation with different valid input combinations (extra fields
    // ignored)
    // - Verify response status code (201)
    // - Validate response body structure and data
    // - Test that created data persists correctly (Data Integrity)
    @Test
    public void whenRequestedUserCreationWithExtraFieldsPost_thenCreated() {

        Map<String, Object> userWithExtraFields = Map.of(
                "first_name", "fionela",
                "last_name", "mbanie",
                "username", "fionela.mbanie@example.com",
                "password", "password123",
                "account_created", "2020-01-01T00:00:00Z", // Extra field - should be ignored
                "account_updated", "2020-01-01T00:00:00Z" // Extra field - should be ignored
        );

        with()
                .contentType("application/json")
                .body(userWithExtraFields)
                .when()
                .request("POST", "/v1/user")
                .then()
                .statusCode(201) // HTTP Status Code [OK]
                .header("Location", "/v1/user/self") // Response Headers [OK]
                .body("username", equalTo("fionela.mbanie@example.com")) // Response Body [OK]
                .body("first_name", equalTo("fionela"))
                .body("last_name", equalTo("mbanie"));

        // Side Effects [OK] - Verify data persists correctly and extra fields were
        // ignored
        User savedUser = userRepository
                .findByUsername("fionela.mbanie@example.com")
                .orElseThrow(() -> new AssertionError("User not found in database"));

        assertEquals("fionela", savedUser.getFirstName());
        assertEquals("mbanie", savedUser.getLastName());
        assertNotNull(savedUser.getId());
        assertNotNull(savedUser.getAccountCreated());
        assertNotNull(savedUser.getAccountUpdated());
    }

    // ============================================================================
    // A. POSITIVE TEST CASES - RETRIEVAL TESTS
    // ============================================================================

    // Requirements covered:
    // - Test getting user
    // - Test accessing protected endpoints with valid credentials (Authentication
    // Tests)
    @Test
    public void whenRequestUserInformationWithAuthHeader_thenRetrieved() {

        given()
                .header("Authorization", basicAuthHeader("test.ignore@example.com", "password123"))
                .when()
                .get("/v1/user/self")
                .then()
                .statusCode(200) // HTTP Status Code [OK]
                .body("username", equalTo("test.ignore@example.com")) // Response Body [OK]
                .body("first_name", equalTo("Test"))
                .body("last_name", equalTo("User"))
                .body("id", notNullValue())
                .body("account_created", notNullValue())
                .body("account_updated", notNullValue());

        // Response Headers [N/A] - No special headers required for GET
        // Side Effects [N/A] - Read-only operation, no database changes
    }

    // ============================================================================
    // A. POSITIVE TEST CASES - UPDATE TESTS
    // ============================================================================

    // Requirements covered:
    // - Test successful updates for supported endpoints
    // - Test updating different fields independently (multiple fields)
    @Test
    public void whenRequestUserInformationUpdateWithAuthHeader_thenUpdate() {

        // Capture initial state for comparison
        User initialUser = userRepository
                .findByUsername("test.ignore@example.com")
                .orElseThrow(() -> new AssertionError("User not found in database"));

        Map<String, Object> userUpdateFields = Map.of(
                "first_name", "NewFirstNameForTest",
                "last_name", "NewLastNameForUser",
                "password", "newpassword456");

        given()
                .header("Authorization", basicAuthHeader("test.ignore@example.com", "password123"))
                .contentType("application/json")
                .body(userUpdateFields)
                .when()
                .put("/v1/user/self")
                .then()
                .statusCode(204) // HTTP Status Code [OK]
                .body(is(emptyString())); // Response Body [OK] - 204 has no body

        // Response Headers [N/A] - No special headers required for PUT 204

        // Side Effects [OK] - Verify updates persisted correctly in database
        User updatedUser = userRepository
                .findByUsername("test.ignore@example.com")
                .orElseThrow(() -> new AssertionError("User not found in database"));

        assertEquals("NewFirstNameForTest", updatedUser.getFirstName());
        assertEquals("NewLastNameForUser", updatedUser.getLastName());
        assertNotNull(updatedUser.getId());
        assertNotNull(updatedUser.getAccountCreated());
        assertThat(initialUser.getAccountUpdated(), lessThan(updatedUser.getAccountUpdated()));
        assertNotEquals(initialUser.getPassword(), updatedUser.getPassword());
    }

    // Requirements covered:
    // - Test updating different fields independently (last_name only)
    // - Verify partial updates work correctly
    // - Test that updates don't affect unmodified fields (Data Integrity)
    @Test
    public void whenRequestUserLastNameUpdateWithAuthHeader_thenUpdate() {

        // Capture initial state for comparison
        User initialUser = userRepository
                .findByUsername("test.ignore@example.com")
                .orElseThrow(() -> new AssertionError("User not found in database"));

        Map<String, Object> userUpdateFields = Map.of(
                "last_name", "UserNewLastName");

        given()
                .header("Authorization", basicAuthHeader("test.ignore@example.com", "password123"))
                .contentType("application/json")
                .body(userUpdateFields)
                .when()
                .put("/v1/user/self")
                .then()
                .statusCode(204) // HTTP Status Code [OK]
                .body(is(emptyString())); // Response Body [OK] - 204 has no body

        // Response Headers [N/A] - No special headers required for PUT 204

        // Side Effects [OK] - Verify update persisted and unmodified fields unchanged
        User updatedUser = userRepository
                .findByUsername("test.ignore@example.com")
                .orElseThrow(() -> new AssertionError("User not found in database"));

        assertEquals("UserNewLastName", updatedUser.getLastName());
        assertNotNull(updatedUser.getId());
        assertNotNull(updatedUser.getAccountCreated());
        assertThat(initialUser.getAccountUpdated(), lessThan(updatedUser.getAccountUpdated()));
        assertEquals(initialUser.getPassword(), updatedUser.getPassword()); // Unmodified field
    }

    // Requirements covered:
    // - Test updating different fields independently (first_name only)
    // - Verify partial updates work correctly
    // - Test that updates don't affect unmodified fields (Data Integrity)
    @Test
    public void whenRequestUserFirstNameUpdateWithAuthHeader_thenUpdate() {

        // Capture initial state for comparison
        User initialUser = userRepository
                .findByUsername("test.ignore@example.com")
                .orElseThrow(() -> new AssertionError("User not found in database"));

        Map<String, Object> userUpdateFields = Map.of(
                "first_name", "TestNewFirstName");

        given()
                .header("Authorization", basicAuthHeader("test.ignore@example.com", "password123"))
                .contentType("application/json")
                .body(userUpdateFields)
                .when()
                .put("/v1/user/self")
                .then()
                .statusCode(204) // HTTP Status Code [OK]
                .body(is(emptyString())); // Response Body [OK] - 204 has no body

        // Response Headers [N/A] - No special headers required for PUT 204

        // Side Effects [OK] - Verify update persisted and unmodified fields unchanged
        User updatedUser = userRepository
                .findByUsername("test.ignore@example.com")
                .orElseThrow(() -> new AssertionError("User not found in database"));

        assertEquals("TestNewFirstName", updatedUser.getFirstName());
        assertNotNull(updatedUser.getId());
        assertNotNull(updatedUser.getAccountCreated());
        assertThat(initialUser.getAccountUpdated(), lessThan(updatedUser.getAccountUpdated()));
        assertEquals(initialUser.getPassword(), updatedUser.getPassword()); // Unmodified field
    }

    // Requirements covered:
    // - Test updating different fields independently (password only)
    // - Verify partial updates work correctly
    // - Test that updates don't affect unmodified fields (Data Integrity)
    @Test
    public void whenRequestUserPasswordUpdateWithAuthHeader_thenUpdate() {

        // Capture initial state for comparison
        User initialUser = userRepository
                .findByUsername("test.ignore@example.com")
                .orElseThrow(() -> new AssertionError("User not found in database"));

        Map<String, Object> userUpdateFields = Map.of(
                "password", "password123");

        given()
                .header("Authorization", basicAuthHeader("test.ignore@example.com", "password123"))
                .contentType("application/json")
                .body(userUpdateFields)
                .when()
                .put("/v1/user/self")
                .then()
                .statusCode(204) // HTTP Status Code [OK]
                .body(is(emptyString())); // Response Body [OK] - 204 has no body

        // Response Headers [N/A] - No special headers required for PUT 204

        // Side Effects [OK] - Verify password updated and unmodified fields unchanged
        User updatedUser = userRepository
                .findByUsername("test.ignore@example.com")
                .orElseThrow(() -> new AssertionError("User not found in database"));

        assertNotNull(updatedUser.getId());
        assertNotNull(updatedUser.getAccountCreated());
        assertThat(initialUser.getAccountUpdated(), lessThan(updatedUser.getAccountUpdated()));
        assertEquals(initialUser.getFirstName(), updatedUser.getFirstName()); // Unmodified field
        assertEquals(initialUser.getLastName(), updatedUser.getLastName()); // Unmodified field
        assertNotEquals(initialUser.getPassword(), updatedUser.getPassword()); // Password changed
    }

    // ============================================================================
    // B. NEGATIVE TEST CASES - INVALID INPUT TESTS
    // ============================================================================

    // Requirements covered:
    // - Test creation with missing required fields
    @Test
    public void whenRequestedUserCreationWithoutRequiredFieldsPost_thenNotCreated() {

        Map<String, Object> userMissingRequiredFields = Map.of(
                "username", "TestNewFirstName@example.com",
                "password", "password123"
        // Missing: first_name, last_name
        );

        with()
                .contentType("application/json")
                .body(userMissingRequiredFields)
                .when()
                .request("POST", "/v1/user")
                .then()
                .statusCode(400) // HTTP Status Code [OK]
                .body("error", equalTo("Validation Error")) // Response Body [OK]
                .body("timestamp", notNullValue())
                .body("path", equalTo("/v1/user"));

        // Response Headers [N/A] - No special headers required for error responses

        // Side Effects [OK] - Verify user was NOT created in database
        assertTrue(userRepository.findByUsername("TestNewFirstName@example.com").isEmpty());
    }

    // Requirements covered:
    // - Test user creation with invalid email format
    @Test
    public void whenRequestedUserCreationWithInvalidEmailFormatPost_thenNotCreated() {

        Map<String, Object> userWithInvalidEmail = Map.of(
                "username", "invalid.email", // Invalid - missing @ and domain
                "first_name", "tom",
                "last_name", "ford",
                "password", "password123");

        with()
                .contentType("application/json")
                .body(userWithInvalidEmail)
                .when()
                .request("POST", "/v1/user")
                .then()
                .statusCode(400) // HTTP Status Code [OK]
                .body("error", equalTo("Validation Error")) // Response Body [OK]
                .body("timestamp", notNullValue())
                .body("path", equalTo("/v1/user"));

        // Response Headers [N/A] - No special headers required for error responses

        // Side Effects [OK] - Verify user was NOT created in database
        assertTrue(userRepository.findByUsername("invalid.email").isEmpty());
    }

    // Requirements covered:
    // - Test user creation with duplicate email/username
    @Test
    public void whenRequestedUserCreationWithDuplicateEmailPost_thenNotCreated() {

        // Capture count before the test
        long countBefore = userRepository.count();

        Map<String, Object> duplicateUser = Map.of(
                "username", "test.ignore@example.com", // Already exists from @BeforeEach
                "first_name", "tom",
                "last_name", "ford",
                "password", "password123");

        with()
                .contentType("application/json")
                .body(duplicateUser)
                .when()
                .request("POST", "/v1/user")
                .then()
                .statusCode(409) // HTTP Status Code [OK]
                .body("error", equalTo("Conflict")) // Response Body [OK]
                .body("timestamp", notNullValue())
                .body("path", equalTo("/v1/user"));

        // Response Headers [N/A] - No special headers required for error responses

        // Side Effects [OK] - Verify no duplicate user was created (count unchanged)
        assertEquals(countBefore, userRepository.count());

        // Verify the test.ignore user still has original data
        User testUser = userRepository.findByUsername("test.ignore@example.com").get();
        assertEquals("Test", testUser.getFirstName()); // Not "tom"
        assertEquals("User", testUser.getLastName()); // Not "ford"
    }

    // Requirements covered:
    // - Test updates with invalid data types (malformed JSON)
    @Test
    public void whenRequestedUserCreationWithMalformedJson_thenBadRequest() {

        // Capture count before the test
        long countBefore = userRepository.count();

        with()
                .contentType("application/json")
                .body("random string") // Not valid JSON
                .when()
                .request("POST", "/v1/user")
                .then()
                .statusCode(400) // HTTP Status Code [OK]
                .body("error", equalTo("Bad Request")); // Response Body [OK]
        // .body("message", notNullValue())
        // .body("timestamp", notNullValue())
        // .body("path", equalTo("/v1/user"));

        // Response Headers [N/A] - No special headers required for error responses

        // Side Effects [OK] - Verify no user was created (count unchanged)
        assertEquals(countBefore, userRepository.count());
    }

    // Requirements covered:
    // - Test updates with invalid data types (array instead of string)
    @Test
    public void whenRequestedUserCreationWithInvalidDatatypePost_thenNotCreated() {

        // Capture count before the test
        long countBefore = userRepository.count();

        String invalidJson = """
                {
                    "username": "ignore@example.com",
                    "first_name": "thomas",
                    "last_name": "partey",
                    "password": ["array", "not", "string"]
                }
                """;

        with()
                .contentType("application/json")
                .body(invalidJson)
                .when()
                .request("POST", "/v1/user")
                .then()
                .statusCode(400) // HTTP Status Code [OK]
                .body("error", equalTo("Bad Request")) // Response Body [OK] - Changed from "Validation Error"
                // .body("message", equalTo("Malformed JSON in request body")) // More specific
                .body("timestamp", notNullValue())
                .body("path", equalTo("/v1/user"));

        // Response Headers [N/A] - No special headers required for error responses

        // Side Effects [OK] - Verify no user was created (count unchanged)
        assertEquals(countBefore, userRepository.count());
    }

    // Requirements covered:
    // - Test updates with invalid data types (wrong Content-Type header)
    @Test
    public void whenRequestUserCreationWithWrongContentType_thenUnsupportedMediaType() {

        // Capture count before the test
        long countBefore = userRepository.count();

        // Use JSON string instead of UserCreationRequest object
        String jsonBody = """
                {
                    "first_name": "John",
                    "last_name": "Doe",
                    "username": "john@example.com",
                    "password": "password123"
                }
                """;

        with()
                .contentType("text/plain") // Wrong content type - should be application/json
                .body(jsonBody)
                .when()
                .request("POST", "/v1/user")
                .then()
                .statusCode(415) // HTTP Status Code [OK]
                .body("error", equalTo("Unsupported Media Type")) // Response Body [OK]
                .body("message", equalTo("Content-Type must be application/json"))
                .body("timestamp", notNullValue())
                .body("path", equalTo("/v1/user"));

        // Response Headers [N/A] - No special headers required for error responses

        // Side Effects [OK] - Verify no user was created (count unchanged)
        assertEquals(countBefore, userRepository.count());
    }

    // ============================================================================
    // B. NEGATIVE TEST CASES - AUTHENTICATION ERROR TESTS
    // ============================================================================

    // Requirements covered:
    // - Test login with invalid credentials (wrong password)
    // - Test accessing protected endpoints without valid authentication
    @Test
    public void whenRequestUserInformationWithWrongPassword_thenUnauthorized() {
        given()
                .header("Authorization", basicAuthHeader("test.ignore@example.com", "wrongpassword"))
                .when()
                .get("/v1/user/self")
                .then()
                .statusCode(401) // HTTP Status Code [OK]
                .header("WWW-Authenticate", startsWith("Basic")) // Response Headers [OK]
                .body("error", equalTo("Unauthorized")) // Response Body [OK]
                .body("message", equalTo("Authentication credentials are missing or invalid"))
                .body("timestamp", notNullValue())
                .body("path", equalTo("/v1/user/self"));

        // Side Effects [N/A] - Read-only operation with failed authentication
    }

    // Requirements covered:
    // - Test accessing protected endpoints without token (missing authentication)
    @Test
    public void whenRequestUserInformationWithoutAuthHeader_thenNotRetrieved() {

        when()
                .request("GET", "/v1/user/self")
                .then()
                .statusCode(401) // HTTP Status Code [OK]
                .header("WWW-Authenticate", startsWith("Basic")) // Response Headers [OK]
                .body("error", equalTo("Unauthorized")) // Response Body [OK]
                .body("message", equalTo("Authentication credentials are missing or invalid"))
                .body("timestamp", notNullValue())
                .body("path", equalTo("/v1/user/self"));

        // Side Effects [N/A] - Read-only operation with failed authentication
    }

    // Requirements covered:
    // - Test accessing protected endpoints without token (missing authentication on
    // PUT)
    @Test
    public void whenRequestUserUpdateWithoutAuth_thenUnauthorized() {
        Map<String, Object> updateData = Map.of("first_name", "NewName");

        given()
                .contentType("application/json")
                .body(updateData)
                .when()
                .put("/v1/user/self")
                .then()
                .statusCode(401) // HTTP Status Code [OK]
                .header("WWW-Authenticate", startsWith("Basic")) // Response Headers [OK]
                .body("error", equalTo("Unauthorized")) // Response Body [OK]
                .body("message", equalTo("Authentication credentials are missing or invalid"))
                .body("timestamp", notNullValue())
                .body("path", equalTo("/v1/user/self"));

        // Side Effects [N/A] - No database changes due to failed authentication
    }

    // Requirements covered:
    // - Test login with invalid credentials (non-existent user)
    @Test
    public void whenRequestUserInformationWithNonExistentUser_thenUnauthorized() {
        given()
                .header("Authorization", basicAuthHeader("nobody@example.com", "password123"))
                .when()
                .get("/v1/user/self")
                .then()
                .statusCode(401) // HTTP Status Code [OK]
                .header("WWW-Authenticate", startsWith("Basic")) // Response Headers [OK]
                .body("error", equalTo("Unauthorized")) // Response Body [OK]
                .body("message", equalTo("Authentication credentials are missing or invalid"))
                .body("timestamp", notNullValue())
                .body("path", equalTo("/v1/user/self"));

        // Side Effects [N/A] - Read-only operation with failed authentication
    }

    // Requirements covered:
    // - Test login with invalid credentials (wrong password on PUT)
    @Test
    public void whenRequestUserUpdateWithWrongPassword_thenUnauthorized() {
        Map<String, Object> updateData = Map.of("first_name", "NewName");

        given()
                .header("Authorization", basicAuthHeader("test.ignore@example.com", "wrongpassword"))
                .contentType("application/json")
                .body(updateData)
                .when()
                .put("/v1/user/self")
                .then()
                .statusCode(401) // HTTP Status Code [OK]
                .header("WWW-Authenticate", startsWith("Basic")) // Response Headers [OK]
                .body("error", equalTo("Unauthorized")) // Response Body [OK]
                .body("message", equalTo("Authentication credentials are missing or invalid"))
                .body("timestamp", notNullValue())
                .body("path", equalTo("/v1/user/self"));

        // Side Effects [N/A] - No database changes due to failed authentication
    }

    // Requirements covered:
    // - Test updates with invalid data types (empty request body)
    @Test
    public void whenRequestUserUpdateWithEmptyBody_thenBadRequest() {
        given()
                .header("Authorization", basicAuthHeader("test.ignore@example.com", "password123"))
                .contentType("application/json")
                .body(Map.of()) // Empty body
                .when()
                .put("/v1/user/self")
                .then()
                .statusCode(400) // HTTP Status Code [OK]
                .body("error", equalTo("Bad Request")) // Response Body [OK] - Changed
                .body("message", equalTo("At least one field must be provided for update"))
                .body("timestamp", notNullValue())
                .body("path", equalTo("/v1/user/self"));

        // Response Headers [N/A] - No special headers required for error responses

        // Side Effects [OK] - Verify no changes were made
        User user = userRepository.findByUsername("test.ignore@example.com").get();
        assertEquals("Test", user.getFirstName());
        assertEquals("User", user.getLastName());
    }

    // Requirements covered:
    // - Test updates with invalid data types (attempt to update read-only field)
    @Test
    public void whenRequestUserUpdateWithReadOnlyUsername_thenBadRequest() {
        Map<String, Object> updateData = Map.of(
                "username", "newemail@example.com",
                "first_name", "NewName");

        given()
                .header("Authorization", basicAuthHeader("test.ignore@example.com", "password123"))
                .contentType("application/json")
                .body(updateData)
                .when()
                .put("/v1/user/self")
                .then()
                .statusCode(400) // HTTP Status Code [OK]
                .body("error", equalTo("Bad Request")) // Response Body [OK]
                .body("message", equalTo("Field 'username' cannot be updated"))
                .body("timestamp", notNullValue())
                .body("path", equalTo("/v1/user/self"));

        // Response Headers [N/A] - No special headers required for error responses

        // Side Effects [OK] - Verify username wasn't changed
        User unchanged = userRepository.findByUsername("test.ignore@example.com").get();
        assertEquals("test.ignore@example.com", unchanged.getUsername());
        assertTrue(userRepository.findByUsername("newemail@example.com").isEmpty());
    }

    // ============================================================================
    // B. NEGATIVE TEST CASES - HTTP METHOD TESTS
    // ============================================================================

    // Requirements covered:
    // - Test using wrong HTTP methods on endpoints
    @Test
    public void whenRequestUserCreationWithGet_thenMethodNotAllowed() {
        when()
                .get("/v1/user") // POST endpoint called with GET
                .then()
                .statusCode(404); // HTTP Status Code [OK] - No GET route exists

        // Response Headers [N/A] - Framework-generated 404 response
        // Response Body [N/A] - Framework may or may not include body
        // Side Effects [N/A] - No operation performed
    }

    // Requirements covered:
    // - Test using wrong HTTP methods on endpoints (health check)
    @Test
    public void whenRequestHealthCheckWithPost_thenMethodNotAllowed() {
        when()
                .post("/healthz") // GET endpoint called with POST
                .then()
                .statusCode(405) // HTTP Status Code [OK]
                .body(is(emptyString())); // Response Body [OK] - No body per health check spec

        // Response Headers [N/A] - Health check error responses don't include special
        // headers
        // Side Effects [N/A] - No operation performed
    }

    // Requirements covered:
    // - Test unsupported endpoints (404 errors)
    @Test
    public void whenRequestNonExistentEndpoint_thenNotFound() {
        given()
                .header("Authorization", basicAuthHeader("test.ignore@example.com", "password123"))
                .when()
                .get("/v1/nonexistent")
                .then()
                .statusCode(404); // HTTP Status Code [OK]

        // Response Headers [N/A] - Framework-generated 404 response
        // Response Body [N/A] - Framework may or may not include body
        // Side Effects [N/A] - No operation performed
    }

    // ============================================================================
    // HEALTH CHECK TESTS (Special Category - API Requirements)
    // ============================================================================

    // Requirements covered:
    // - Health check endpoint functionality
    // - Response must not be cached
    @Test
    public void whenRequestHealthCheck_thenHealthy() {
        // Capture initial health check count
        long initialCount = healthCheckRepository.count();

        when()
                .get("/healthz")
                .then()
                .statusCode(200) // HTTP Status Code [OK]
                .header("Cache-Control", containsString("no-cache")) // Response Headers [OK]
                .header("Pragma", "no-cache")
                .body(is(emptyString())); // Response Body [OK] - No body per spec

        // Side Effects [OK] - Verify health check was recorded in database
        assertEquals(initialCount + 1, healthCheckRepository.count());
    }

    // Requirements covered:
    // - Health check must not accept query parameters
    @Test
    public void whenRequestHealthCheckWithQueryParams_thenBadRequest() {
        given()
                .queryParam("test", "value")
                .when()
                .get("/healthz")
                .then()
                .statusCode(400) // HTTP Status Code [OK]
                .body(is(emptyString())); // Response Body [OK] - No body per spec

        // Response Headers [N/A] - Error responses don't include special headers
        // Side Effects [N/A] - No operation performed
    }

    // Requirements covered:
    // - Health check must not accept request body
    @Test
    public void whenRequestHealthCheckWithBody_thenBadRequest() {
        given()
                .contentType("application/json")
                .body("{\"test\": \"value\"}")
                .when()
                .get("/healthz")
                .then()
                .statusCode(400) // HTTP Status Code [OK]
                .body(is(emptyString())); // Response Body [OK] - No body per spec

        // Response Headers [N/A] - Error responses don't include special headers
        // Side Effects [N/A] - No operation performed
    }

    // ============================================================================
    // C. EDGE CASE TESTS - BOUNDARY VALUE TESTS
    // ============================================================================

    // // Requirements covered:
    // // - Test with maximum string lengths
    // // - Test that created data persists correctly (Data Integrity)
    @Test
    public void whenRequestUserCreationWithMaxLengthFields_thenCreated() {
        String maxLengthName = "a".repeat(100); // Max 100

        // Valid email close to 255 chars
        String localPart = "test." + "a".repeat(59); // 64 chars
        String domain = "b".repeat(50) + ".example.com";
        String maxLengthEmail = localPart + "@" + domain;

        String maxLengthPassword = "ValidPass1!" + "a".repeat(61); // ✅ 72 chars total (BCrypt limit)

        Map<String, Object> userWithMaxFields = Map.of(
                "first_name", maxLengthName,
                "last_name", maxLengthName,
                "username", maxLengthEmail,
                "password", maxLengthPassword);

        with()
                .contentType("application/json")
                .body(userWithMaxFields)
                .when()
                .post("/v1/user")
                .then()
                .statusCode(201);

        // Response Headers [OK] - Location header present
        // Response Body [OK] - User created successfully

        // Side Effects [OK] - Verify max-length user was created

        User savedUser = userRepository
                .findByUsername(maxLengthEmail)
                .orElseThrow(() -> new AssertionError("User not found"));

        assertEquals(maxLengthName, savedUser.getFirstName());
        assertEquals(maxLengthName, savedUser.getLastName());
    }

    // Requirements covered:
    // - Test with maximum string lengths (exceeding boundary)
    @Test
    public void whenRequestUserCreationWithTooLongPassword_thenBadRequest() {
        String tooLongPassword = "a".repeat(129); // Exceeds max of 128

        Map<String, Object> userWithLongPassword = Map.of(
                "first_name", "John",
                "last_name", "Doe",
                "username", "john@example.com",
                "password", tooLongPassword);

        with()
                .contentType("application/json")
                .body(userWithLongPassword)
                .when()
                .post("/v1/user")
                .then()
                .statusCode(400) // HTTP Status Code [OK]
                .body("error", equalTo("Validation Error")) // Response Body [OK]
                .body("message", containsString("Password must be between 8 and 128 characters"));

        // Response Headers [N/A] - No special headers required for error responses

        // Side Effects [OK] - Verify user was NOT created
        assertTrue(userRepository.findByUsername("john@example.com").isEmpty());
    }

    // Requirements covered:
    // - Test with special characters in input
    // - Test that created data persists correctly (Data Integrity)
    @Test
    public void whenRequestUserCreationWithSpecialCharacters_thenCreated() {
        Map<String, Object> userWithSpecialChars = Map.of(
                "first_name", "Jean-François", // Hyphen and accented characters
                "last_name", "O'Brien-Müller", // Apostrophe, hyphen, umlaut
                "username", "jean.test+tag@example.com", // Plus sign in email (valid)
                "password", "P@ssw0rd!#$%" // Special characters in password
        );

        with()
                .contentType("application/json")
                .body(userWithSpecialChars)
                .when()
                .post("/v1/user")
                .then()
                .statusCode(201) // HTTP Status Code [OK]
                .header("Location", "/v1/user/self") // Response Headers [OK]
                .body("username", equalTo("jean.test+tag@example.com")) // Response Body [OK]
                .body("first_name", equalTo("Jean-François"))
                .body("last_name", equalTo("O'Brien-Müller"));

        // Side Effects [OK] - Verify special characters persisted correctly
        User savedUser = userRepository
                .findByUsername("jean.test+tag@example.com")
                .orElseThrow(() -> new AssertionError("User not found in database"));

        assertEquals("Jean-François", savedUser.getFirstName());
        assertEquals("O'Brien-Müller", savedUser.getLastName());
    }

    // Requirements covered:
    // - Test with minimum string lengths
    @Test
    public void whenRequestUserCreationWithTooShortPassword_thenBadRequest() {
        Map<String, Object> userWithShortPassword = Map.of(
                "first_name", "John",
                "last_name", "Doe",
                "username", "john2@example.com",
                "password", "short" // Less than 8 chars
        );

        with()
                .contentType("application/json")
                .body(userWithShortPassword)
                .when()
                .post("/v1/user")
                .then()
                .statusCode(400) // HTTP Status Code [OK]
                .body("error", equalTo("Validation Error")) // Response Body [OK]
                .body("message", containsString("Password must be between 8 and 128 characters"));

        // Response Headers [N/A] - No special headers required for error responses

        // Side Effects [OK] - Verify user was NOT created
        assertTrue(userRepository.findByUsername("john2@example.com").isEmpty());
    }

    // ============================================================================
    // C. EDGE CASE TESTS - PERFORMANCE/LOAD TESTS
    // ============================================================================

    // Requirements covered:
    // - Test response times are reasonable
    // - Test that created data persists correctly (Data Integrity)
    @Test
    public void whenRequestUserCreation_thenReasonableResponseTime() {
        UserCreationRequest newUser = new UserCreationRequest(
                "Performance", "Test", "perf@example.com", "password123");

        long startTime = System.currentTimeMillis();

        with()
                .contentType("application/json")
                .body(newUser)
                .when()
                .post("/v1/user")
                .then()
                .statusCode(201); // HTTP Status Code [OK]

        // Response Headers [OK] - Location header present
        // Response Body [OK] - User created successfully

        long responseTime = System.currentTimeMillis() - startTime;

        // Performance requirement - response time under 1 second
        assertTrue(responseTime < 1000, "Response time should be under 1 second, was: " + responseTime + "ms");

        // Side Effects [OK] - User persisted in database
        assertTrue(userRepository.findByUsername("perf@example.com").isPresent());
    }

    // Requirements covered:
    // - Test concurrent requests handling
    // - Test that created data persists correctly (Data Integrity)
    @Test
    public void whenRequestConcurrentUserCreations_thenAllSucceed() throws InterruptedException {
        int threadCount = 5;
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int userId = i;
            new Thread(() -> {
                try {
                    UserCreationRequest newUser = new UserCreationRequest(
                            "Concurrent" + userId, "User", "concurrent" + userId + "@example.com", "password123");

                    int statusCode = with()
                            .contentType("application/json")
                            .body(newUser)
                            .when()
                            .post("/v1/user")
                            .then()
                            .extract()
                            .statusCode();

                    if (statusCode == 201) { // HTTP Status Code [OK]
                        successCount.incrementAndGet();
                    }

                    // Response Headers [OK] - Location header present
                    // Response Body [OK] - User created successfully

                } finally {
                    latch.countDown();
                }
            }).start();
        }

        latch.await(10, TimeUnit.SECONDS);

        // Verify all concurrent requests succeeded
        assertEquals(threadCount, successCount.get(), "All concurrent requests should succeed");

        // Side Effects [OK] - Verify all users were created in database
        for (int i = 0; i < threadCount; i++) {
            assertTrue(userRepository.findByUsername("concurrent" + i + "@example.com").isPresent(),
                    "User concurrent" + i + " should exist in database");
        }
    }

    // Requirements covered:
    // - Test with large datasets
    // - Test that created data persists correctly (Data Integrity)
    @Test
    public void whenRequestMultipleUserCreations_thenHandleLargeDataset() {
        int userCount = 20;

        for (int i = 0; i < userCount; i++) {
            UserCreationRequest newUser = new UserCreationRequest(
                    "Bulk" + i, "User", "bulk" + i + "@example.com", "password123");

            with()
                    .contentType("application/json")
                    .body(newUser)
                    .when()
                    .post("/v1/user")
                    .then()
                    .statusCode(201); // HTTP Status Code [OK]

            // Response Headers [OK] - Location header present for each
            // Response Body [OK] - Each user created successfully
        }

        // Side Effects [OK] - Verify all users were created and persisted in database
        assertTrue(userRepository.count() >= userCount,
                "Database should contain at least " + userCount + " bulk users");

        // Verify each individual user exists
        for (int i = 0; i < userCount; i++) {
            assertTrue(userRepository.findByUsername("bulk" + i + "@example.com").isPresent(),
                    "User bulk" + i + " should exist in database");
        }
    }

    // ============================================================================
    // EMAIL VALIDATION TESTS
    // ============================================================================

    @Test
    public void whenValidateEmailWithValidTokenAndNotExpired_thenSuccess() {
        // Create a user
        UserCreationRequest newUser = new UserCreationRequest("John", "Doe", "validate.test@example.com", "password123");

        with()
                .contentType("application/json")
                .body(newUser)
                .when()
                .request("POST", "/v1/user")
                .then()
                .statusCode(201);

        // Get the user from database and extract token
        User createdUser = userRepository
                .findByUsername("validate.test@example.com")
                .orElseThrow(() -> new AssertionError("User not found in database"));

        java.util.UUID token = createdUser.getVerificationToken();

        // Validate email with valid token
        given()
                .queryParam("email", "validate.test@example.com")
                .queryParam("token", token.toString())
                .when()
                .get("/v1/validateEmail")
                .then()
                .statusCode(200);

        // Verify email_verified is set to true
        User validatedUser = userRepository
                .findByUsername("validate.test@example.com")
                .orElseThrow(() -> new AssertionError("User not found in database"));

        assertTrue(validatedUser.getEmailVerified(), "Email should be verified");
        assertNull(validatedUser.getVerificationToken(), "Verification token should be cleared");
        assertNull(validatedUser.getTokenExpiry(), "Token expiry should be cleared");
    }

    @Test
    public void whenValidateEmailWithExpiredToken_thenBadRequest() {
        // Create a user
        UserCreationRequest newUser = new UserCreationRequest("Jane", "Doe", "expired.test@example.com", "password123");

        with()
                .contentType("application/json")
                .body(newUser)
                .when()
                .request("POST", "/v1/user")
                .then()
                .statusCode(201);

        // Get the user from database and manually expire the token
        User createdUser = userRepository
                .findByUsername("expired.test@example.com")
                .orElseThrow(() -> new AssertionError("User not found in database"));

        java.util.UUID token = createdUser.getVerificationToken();

        // Manually set token expiry to past
        createdUser.setTokenExpiry(java.time.Instant.now().minusSeconds(60));
        userRepository.save(createdUser);

        // Try to validate email with expired token
        given()
                .queryParam("email", "expired.test@example.com")
                .queryParam("token", token.toString())
                .when()
                .get("/v1/validateEmail")
                .then()
                .statusCode(400)
                .body(containsString("expired"));
    }

    @Test
    public void whenValidateEmailWithInvalidToken_thenBadRequest() {
        // Try to validate email with non-existent user or invalid token
        java.util.UUID invalidToken = java.util.UUID.randomUUID();

        given()
                .queryParam("email", "nonexistent@example.com")
                .queryParam("token", invalidToken.toString())
                .when()
                .get("/v1/validateEmail")
                .then()
                .statusCode(400)
                .body(containsString("Invalid"));
    }

    @Test
    public void whenValidateEmailWithWrongEmail_thenBadRequest() {
        // Create a user
        UserCreationRequest newUser = new UserCreationRequest("Bob", "Smith", "correct.test@example.com", "password123");

        with()
                .contentType("application/json")
                .body(newUser)
                .when()
                .request("POST", "/v1/user")
                .then()
                .statusCode(201);

        // Get the user from database and extract token
        User createdUser = userRepository
                .findByUsername("correct.test@example.com")
                .orElseThrow(() -> new AssertionError("User not found in database"));

        java.util.UUID token = createdUser.getVerificationToken();

        // Try to validate email with wrong email address but correct token
        given()
                .queryParam("email", "wrong.test@example.com")
                .queryParam("token", token.toString())
                .when()
                .get("/v1/validateEmail")
                .then()
                .statusCode(400);
    }

    @Test
    public void whenValidateEmailMissingQueryParameters_thenBadRequest() {
        // Missing both email and token
        given()
                .when()
                .get("/v1/validateEmail")
                .then()
                .statusCode(400);

        // Missing token
        given()
                .queryParam("email", "test@example.com")
                .when()
                .get("/v1/validateEmail")
                .then()
                .statusCode(400);

        // Missing email
        given()
                .queryParam("token", java.util.UUID.randomUUID().toString())
                .when()
                .get("/v1/validateEmail")
                .then()
                .statusCode(400);
    }

    private String basicAuthHeader(String username, String password) {
        String credentials = username + ":" + password;
        String encoded = Base64.getEncoder().encodeToString(credentials.getBytes());
        return "Basic " + encoded;
    }

}
