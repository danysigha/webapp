// package com.csye6225.reactive_web_service;

// import com.csye6225.reactive_web_service.configuration.TestContainersConfiguration;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.context.annotation.Import;

// @SpringBootTest(
//     webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, 
//     properties = "spring.profiles.active=test"
// )
// @Import(TestContainersConfiguration.class)
// public class BaseIntegrationTest {

// }

// // @SpringBootTest creates a whole test context independent from
// // the Application Context IoC container

// // @SpringBootTest ANNOTATION WITH PARAMETERS
// // webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT

// // RANDOM_PORT: Starts an embedded server on a random available port
// // --> Avoids port conflicts when multiple tests run in parallel
// // --> Safer for CI/CD environments
// // --> Alternative values: MOCK (no server), DEFINED_PORT
// // --> (uses application.properties port), NONE (no web environment)

// // @Import(TestContainersConfiguration.class)

// // The annotation used to import the TestContainers setup into the test context
// // This likely starts your PostgreSQL container before tests run
// // Makes the database configuration available to all tests that extend this
// // class

package com.csye6225.reactive_web_service;

import com.csye6225.reactive_web_service.configuration.TestContainersConfiguration;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestContainersConfiguration.class)
public class BaseIntegrationTest {

}