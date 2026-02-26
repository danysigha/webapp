package com.csye6225.reactive_web_service.apis;

import com.csye6225.reactive_web_service.BaseIntegrationTest;
import com.csye6225.reactive_web_service.model.Course;
import com.csye6225.reactive_web_service.model.CourseClassification;
import com.csye6225.reactive_web_service.model.User;
import com.csye6225.reactive_web_service.repository.CourseRepository;
import com.csye6225.reactive_web_service.repository.SyllabusRepository;
import com.csye6225.reactive_web_service.repository.UserRepository;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

class CourseApiTests extends BaseIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private SyllabusRepository syllabusRepository;

    @Autowired
    private S3Client s3Client;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    private static final String TEST_USER = "course.tester@example.com";
    private static final String TEST_PASS = "Password123!";

    @BeforeEach
    void setUp() {
        RestAssured.port = port;

        // Clean repositories
        syllabusRepository.deleteAll();
        courseRepository.deleteAll();

        // Ensure test user exists
        userRepository.findByUsername(TEST_USER)
                .ifPresent(u -> userRepository.delete(u));
        User user = new User();
        user.setUsername(TEST_USER);
        user.setPassword(passwordEncoder.encode(TEST_PASS));
        user.setFirstName("Course");
        user.setLastName("Tester");
        userRepository.save(user);
    }

    // ============================================================================
    // COURSE CREATION TESTS
    // ============================================================================

    @Test
    void whenCreateCourseWithValidData_thenCreated() {
        // Test 1: POST /v1/courses with valid data returns 201 Created
        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body(validCourseBody("CS", "6200"))
                .when()
                .post("/v1/courses")
                .then()
                .statusCode(201)
                .header("Location", containsString("/v1/courses/"))
                .body("id", notNullValue())
                .body("department_code", equalTo("CS"))
                .body("number", equalTo("6200"))
                .body("title", equalTo("Foundation of AI"))
                .body("credit_hours", equalTo(4))
                .body("classification", equalTo("core"))
                .body("has_syllabus", equalTo(false))
                .body("date_created", notNullValue())
                .body("date_updated", notNullValue());
    }

    @Test
    void whenCreateCourseWithDuplicateDeptAndNumber_thenConflict() {
        // Test 2: POST /v1/courses with duplicate department_code + number returns 409
        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body(validCourseBody("CS", "6200"))
                .when().post("/v1/courses").then().statusCode(201);

        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body(validCourseBody("CS", "6200"))
                .when()
                .post("/v1/courses")
                .then()
                .statusCode(409);
    }

    @Test
    void whenCreateCourseWithInvalidCreditHours_thenBadRequest() {
        // Test 3: POST /v1/courses with invalid credit_hours (e.g., 0 or 9) returns 400
        // credit_hours = 0
        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body(Map.of("department_code", "CS", "number", "6200",
                        "title", "Test", "credit_hours", 0, "classification", "core"))
                .when().post("/v1/courses").then().statusCode(400);

        // credit_hours = 9
        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body(Map.of("department_code", "CS", "number", "6201",
                        "title", "Test", "credit_hours", 9, "classification", "core"))
                .when().post("/v1/courses").then().statusCode(400);
    }

    @Test
    void whenCreateCourseWithInvalidDepartmentCode_thenBadRequest() {
        // Test 4: POST /v1/courses with invalid department_code (lowercase, too long) returns 400
        // lowercase
        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body(Map.of("department_code", "cs", "number", "6200",
                        "title", "Test", "credit_hours", 3, "classification", "core"))
                .when().post("/v1/courses").then().statusCode(400);

        // too long (7 chars)
        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body(Map.of("department_code", "TOOLONG", "number", "6200",
                        "title", "Test", "credit_hours", 3, "classification", "core"))
                .when().post("/v1/courses").then().statusCode(400);
    }

    @Test
    void whenCreateCourseWithMissingRequiredFields_thenBadRequest() {
        // Test 5: POST /v1/courses with missing required fields returns 400
        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body(Map.of("department_code", "CS", "number", "6200"))
                .when().post("/v1/courses").then().statusCode(400);
    }

    @Test
    void whenAllCourseEndpointsWithoutAuth_thenUnauthorized() {
        // Test 14: All course endpoints without authentication return 401
        String id = createCourse("CS", "6200");

        given()
                .contentType("application/json")
                .body(validCourseBody("CS", "6201"))
                .when().post("/v1/courses").then().statusCode(401);

        given().when().get("/v1/courses").then().statusCode(401);

        given().when().get("/v1/courses/" + id).then().statusCode(401);

        given()
                .contentType("application/json")
                .body(Map.of("title", "New Title"))
                .when().put("/v1/courses/" + id).then().statusCode(401);

        given().when().delete("/v1/courses/" + id).then().statusCode(401);
    }

    // ============================================================================
    // COURSE RETRIEVAL TESTS
    // ============================================================================

    @Test
    void whenGetAllCourses_thenReturnsSortedList() {
        // Test 6: GET /v1/courses returns all courses sorted by department_code and number
        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body(validCourseBody("MATH", "1000"))
                .when().post("/v1/courses").then().statusCode(201);
        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body(validCourseBody("CS", "6200"))
                .when().post("/v1/courses").then().statusCode(201);
        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body(validCourseBody("CS", "5100"))
                .when().post("/v1/courses").then().statusCode(201);

        Response response = given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .when().get("/v1/courses").then().statusCode(200).extract().response();

        List<String> deptCodes = response.jsonPath().getList("department_code");
        List<String> numbers = response.jsonPath().getList("number");

        // Verify sorted: CS 5100, CS 6200, MATH 1000
        assertEquals("CS", deptCodes.get(0));
        assertEquals("5100", numbers.get(0));
        assertEquals("CS", deptCodes.get(1));
        assertEquals("6200", numbers.get(1));
        assertEquals("MATH", deptCodes.get(2));
        assertEquals("1000", numbers.get(2));
    }

    @Test
    void whenGetCourseByValidId_thenReturnsCourse() {
        // Test 7: GET /v1/courses/{course_id} with a valid ID returns 200 OK
        String id = given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body(validCourseBody("CS", "6200"))
                .when().post("/v1/courses").then().statusCode(201)
                .extract().path("id");

        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .when().get("/v1/courses/" + id)
                .then()
                .statusCode(200)
                .body("id", equalTo(id))
                .body("department_code", equalTo("CS"))
                .body("number", equalTo("6200"));
    }

    @Test
    void whenGetCourseByNonExistentId_thenNotFound() {
        // Test 8: GET /v1/courses/{course_id} with a non-existent ID returns 404
        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .when().get("/v1/courses/00000000-0000-0000-0000-000000000000")
                .then().statusCode(404);
    }

    // ============================================================================
    // COURSE UPDATE TESTS
    // ============================================================================

    @Test
    void whenUpdateCourseWithValidData_thenReturnsUpdatedCourse() throws InterruptedException {
        // Test 9: PUT /v1/courses/{course_id} updates only provided fields and returns 200 OK with updated date_updated
        Response createResponse = given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body(validCourseBody("CS", "6200"))
                .when().post("/v1/courses").then().statusCode(201)
                .extract().response();

        String id = createResponse.path("id");
        String originalDateUpdated = createResponse.path("date_updated");

        Thread.sleep(50); // ensure timestamp advances before the update

        String updatedDateUpdated = given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body(Map.of("title", "Updated Title", "credit_hours", 3))
                .when().put("/v1/courses/" + id)
                .then()
                .statusCode(200)
                .body("title", equalTo("Updated Title"))
                .body("credit_hours", equalTo(3))
                .body("department_code", equalTo("CS")) // unchanged
                .body("number", equalTo("6200"))        // unchanged
                .body("date_updated", notNullValue())
                .extract().path("date_updated");

        assertNotEquals(originalDateUpdated, updatedDateUpdated,
                "date_updated must change after a PUT update");
    }

    @Test
    void whenUpdateCourseWithImmutableField_thenBadRequest() {
        // Test 10: PUT with immutable field (e.g., department_code) returns 400
        String id = given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body(validCourseBody("CS", "6200"))
                .when().post("/v1/courses").then().statusCode(201)
                .extract().path("id");

        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body(Map.of("department_code", "MATH"))
                .when().put("/v1/courses/" + id)
                .then().statusCode(400);
    }

    @Test
    void whenUpdateCourseWithEmptyBody_thenBadRequest() {
        // Test 11: PUT with empty body returns 400
        String id = given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body(validCourseBody("CS", "6200"))
                .when().post("/v1/courses").then().statusCode(201)
                .extract().path("id");

        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body("{}")
                .when().put("/v1/courses/" + id)
                .then().statusCode(400);
    }

    // ============================================================================
    // COURSE DELETION TESTS
    // ============================================================================

    @Test
    void whenDeleteCourseWithoutSyllabus_thenNoContent() {
        // Test 12: DELETE /v1/courses/{course_id} without a syllabus returns 204 No Content
        String id = given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body(validCourseBody("CS", "6200"))
                .when().post("/v1/courses").then().statusCode(201)
                .extract().path("id");

        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .when().delete("/v1/courses/" + id)
                .then().statusCode(204);

        // Verify deleted
        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .when().get("/v1/courses/" + id)
                .then().statusCode(404);
    }

    @Test
    void whenDeleteCourseWithSyllabus_thenConflict() {
        // Test 13: DELETE /v1/courses/{course_id} with a syllabus attached returns 409
        String id = createCourse("CS", "6200");
        uploadSyllabus(id, "test syllabus content".getBytes(StandardCharsets.UTF_8), "test.pdf");

        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .when().delete("/v1/courses/" + id)
                .then().statusCode(409);
    }

    // ============================================================================
    // SYLLABUS TESTS
    // ============================================================================

    @Test
    void whenUploadSyllabusWithValidFile_thenCreated() {
        // Test 15: POST /v1/courses/{course_id}/syllabus with valid file returns 201
        String id = createCourse("CS", "6200");
        byte[] fileContent = "This is the syllabus content.".getBytes(StandardCharsets.UTF_8);

        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .multiPart("file", "syllabus.pdf", fileContent, "application/pdf")
                .when().post("/v1/courses/" + id + "/syllabus")
                .then()
                .statusCode(201)
                .header("Location", containsString("/v1/courses/" + id + "/syllabus"))
                .body("id", notNullValue())
                .body("course_id", equalTo(id))
                .body("file_name", equalTo("syllabus.pdf"))
                .body("content_type", equalTo("application/pdf"))
                .body("file_size", equalTo((int) fileContent.length))
                .body("s3_bucket_name", equalTo(bucketName))
                .body("s3_object_key", containsString(id))
                .body("url", notNullValue())
                .body("date_created", notNullValue());

        // Verify has_syllabus is now true
        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .when().get("/v1/courses/" + id)
                .then().body("has_syllabus", equalTo(true));
    }

    @Test
    void whenUploadSyllabusWhenAlreadyExists_thenConflict() {
        // Test 16: POST /v1/courses/{course_id}/syllabus when syllabus already exists returns 409
        String id = createCourse("CS", "6200");
        byte[] content = "content".getBytes(StandardCharsets.UTF_8);
        uploadSyllabus(id, content, "s1.pdf");

        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .multiPart("file", "s2.pdf", content, "application/pdf")
                .when().post("/v1/courses/" + id + "/syllabus")
                .then().statusCode(409);
    }

    @Test
    void whenUploadSyllabusWithNoFile_thenBadRequest() {
        // Test 17: POST /v1/courses/{course_id}/syllabus without a file returns 400
        String id = createCourse("CS", "6200");

        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("multipart/form-data")
                .when().post("/v1/courses/" + id + "/syllabus")
                .then().statusCode(400);
    }

    @Test
    void whenUploadSyllabusWithEmptyFile_thenBadRequest() {
        // Test 18: POST /v1/courses/{course_id}/syllabus with an empty file returns 400
        String id = createCourse("CS", "6200");

        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .multiPart("file", "empty.pdf", new byte[0], "application/pdf")
                .when().post("/v1/courses/" + id + "/syllabus")
                .then().statusCode(400);
    }

    @Test
    void whenUploadSyllabusForNonExistentCourse_thenNotFound() {
        // Test 19: POST /v1/courses/{course_id}/syllabus with non-existent course_id returns 404
        byte[] content = "content".getBytes(StandardCharsets.UTF_8);
        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .multiPart("file", "s.pdf", content, "application/pdf")
                .when().post("/v1/courses/00000000-0000-0000-0000-000000000000/syllabus")
                .then().statusCode(404);
    }

    @Test
    void whenUploadSameFileTwoDifferentCourses_thenUniqueObjectKeys() {
        // Test 20: Uploading files with the same name to two different courses uses unique S3 keys
        String id1 = createCourse("CS", "6200");
        String id2 = createCourse("CS", "6210");
        byte[] content = "syllabus content".getBytes(StandardCharsets.UTF_8);

        String key1 = given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .multiPart("file", "syllabus.pdf", content, "application/pdf")
                .when().post("/v1/courses/" + id1 + "/syllabus")
                .then().statusCode(201)
                .extract().path("s3_object_key");

        String key2 = given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .multiPart("file", "syllabus.pdf", content, "application/pdf")
                .when().post("/v1/courses/" + id2 + "/syllabus")
                .then().statusCode(201)
                .extract().path("s3_object_key");

        assertNotEquals(key1, key2, "S3 object keys must be unique for different courses");
    }

    @Test
    void whenGetSyllabusWhenExists_thenReturnsSyllabusResponse() {
        // Test 21: GET /v1/courses/{course_id}/syllabus returns SyllabusResponse with all metadata fields
        String id = createCourse("CS", "6200");
        byte[] content = "syllabus".getBytes(StandardCharsets.UTF_8);
        uploadSyllabus(id, content, "syllabus.pdf");

        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .when().get("/v1/courses/" + id + "/syllabus")
                .then()
                .statusCode(200)
                .body("id", notNullValue())
                .body("course_id", equalTo(id))
                .body("file_name", equalTo("syllabus.pdf"))
                .body("content_type", equalTo("application/pdf"))
                .body("file_size", equalTo((int) content.length))
                .body("s3_bucket_name", equalTo(bucketName))
                .body("s3_object_key", notNullValue())
                .body("url", notNullValue())
                .body("date_created", notNullValue());
    }

    @Test
    void whenGetSyllabusWhenNotAttached_thenNotFound() {
        // Test 22: GET /v1/courses/{course_id}/syllabus returns 404 when no syllabus is attached
        String id = createCourse("CS", "6200");

        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .when().get("/v1/courses/" + id + "/syllabus")
                .then().statusCode(404);
    }

    @Test
    void whenDeleteSyllabus_thenRemovedFromS3AndDbAndHasSyllabusFalse() {
        // Test 23: DELETE /v1/courses/{course_id}/syllabus removes file from S3, metadata from DB,
        //          and sets has_syllabus to false
        String id = createCourse("CS", "6200");
        byte[] content = "syllabus to delete".getBytes(StandardCharsets.UTF_8);
        String objectKey = given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .multiPart("file", "del.pdf", content, "application/pdf")
                .when().post("/v1/courses/" + id + "/syllabus")
                .then().statusCode(201)
                .extract().path("s3_object_key");

        // Delete the syllabus
        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .when().delete("/v1/courses/" + id + "/syllabus")
                .then().statusCode(204);

        // Verify has_syllabus is false
        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .when().get("/v1/courses/" + id)
                .then().body("has_syllabus", equalTo(false));

        // Verify metadata is removed from DB
        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .when().get("/v1/courses/" + id + "/syllabus")
                .then().statusCode(404);

        // Verify S3 object is actually gone
        boolean s3ObjectGone = false;
        try {
            s3Client.getObject(GetObjectRequest.builder().bucket(bucketName).key(objectKey).build())
                    .close();
        } catch (Exception e) {
            s3ObjectGone = true;
        }
        assertTrue(s3ObjectGone, "S3 object should be deleted after syllabus deletion");
    }

    @Test
    void whenDeleteSyllabusWhenNotAttached_thenNotFound() {
        // Test 24: DELETE /v1/courses/{course_id}/syllabus when no syllabus exists returns 404
        String id = createCourse("CS", "6200");

        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .when().delete("/v1/courses/" + id + "/syllabus")
                .then().statusCode(404);
    }

    @Test
    void whenSyllabusEndpointsWithoutAuth_thenUnauthorized() {
        // Test 26: All syllabus endpoints without authentication return 401
        String id = createCourse("CS", "6200");

        given().when().get("/v1/courses/" + id + "/syllabus").then().statusCode(401);
        given().when().delete("/v1/courses/" + id + "/syllabus").then().statusCode(401);
        given()
                .multiPart("file", "s.pdf", "test".getBytes(StandardCharsets.UTF_8), "application/pdf")
                .when().post("/v1/courses/" + id + "/syllabus")
                .then().statusCode(401);
    }

    // ============================================================================
    // HELPERS
    // ============================================================================

    private Map<String, Object> validCourseBody(String deptCode, String number) {
        return Map.of(
                "department_code", deptCode,
                "number", number,
                "title", "Foundation of AI",
                "credit_hours", 4,
                "classification", "core"
        );
    }

    private String createCourse(String deptCode, String number) {
        return given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .contentType("application/json")
                .body(validCourseBody(deptCode, number))
                .when().post("/v1/courses")
                .then().statusCode(201)
                .extract().path("id");
    }

    private void uploadSyllabus(String courseId, byte[] content, String fileName) {
        given()
                .header("Authorization", basicAuthHeader(TEST_USER, TEST_PASS))
                .multiPart("file", fileName, content, "application/pdf")
                .when().post("/v1/courses/" + courseId + "/syllabus")
                .then().statusCode(201);
    }

    private String basicAuthHeader(String username, String password) {
        String credentials = username + ":" + password;
        String encoded = Base64.getEncoder().encodeToString(credentials.getBytes());
        return "Basic " + encoded;
    }
}
