package com.csye6225.reactive_web_service;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
// import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
// import org.springframework.context.ConfigurableApplicationContext;
// import org.springframework.context.annotation.Bean;
// import com.csye6225.reactive_web_service.configuration.MyClient;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ReactiveWebServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReactiveWebServiceApplication.class, args);
		// ConfigurableApplicationContext context =
		// SpringApplication.run(ReactiveWebServiceApplication.class, args);
		// GreetingClient greetingClient = context.getBean(GreetingClient.class);
		// System.out.println(">> Message = " + greetingClient.getMessage().block());
	}
}

// WHAT IS DEPENDENCY INJECTION?

// The idea that objects define their dependencies. In other words, objects
// define the
// other objects they work with. This is one example of IoC.

// The dependencies can be defined through:

// --> constructor arguments,
// public UserService(UserRepository repo, EmailService email) { }

// --> arguments to a factory method, or
// @Bean
// public UserService userService(UserRepository repo) {
// Maybe you need custom logic before creating the service

// Or maybe you're creating a third-party class
// that doesn't have Spring annotations

// still has a constructor with arguments but the factory
// method is called first
// return new UserService(repo);
// }

// --> properties that are set on the
// object instance after it is constructed
// or returned from a factory method.

// public void setRepository(UserRepository repo) {
// // You don't call this yourself. Spring calls this setter for you
// this.repository = repo;
// }

// In these cases, Spring's IoC container creates both
// the object and its dependencies, and injects the dependencies
// into the object when they are created.

// We talk about IoC precisely because instead of the Object controlling
// the creation of the dependencies, Spring's IoC container controls them
// and hands them to the class.

// Code is cleaner with the DI principle, and decoupling is more
// effective when objects are provided with their dependencies.
// The object does not look up its dependencies and does not know
// the location or class of the dependencies. As a result, your
// classes become easier to test, particularly when the dependencies
// are on interfaces or abstract base classes, which allow for stub
// or mock implementations to be used in unit tests.

// WHAT ARE BEANS?

// In Spring, the objects that form the backbone of your application and
// that are managed by the Spring IoC container are called beans.
// A bean is an object that is instantiated, assembled, and managed by a
// Spring IoC container.

// Beans are objects managed by Spring's IoC container (ApplicationContext).
// Spring uses BeanDefinition metadata to know how to create and wire beans.
// Beans have names (auto-generated from class names), scopes (lifecycle rules),
// and are instantiated via constructors or factory methods. Dependency
// Injection
// wires beans together automatically.

// Bean Scopes
//
// Scope: singleton (default)
// Meaning: One instance for entire application
// Use case: Services, repositories, utilities

// Scope: prototype
// Meaning: New instance every time requested
// Use case: Stateful objects, temporary helpers

// Scope: request
// Meaning: One instance per HTTP request
// Use case: Web-specific data holder

// Scope: session
// Meaning: One instance per HTTP session
// Use case: User session data

// Scope: application
// Meaning: One instance per ServletContext
// Use case: Shared application data

// Any class annotated with @Component (or its variants like @Service,
// @Repository)
// OR any method annotated with @Bean creates a BeanDefinition that Spring uses
// to
// instantiate and manage that bean.

// THE BEAN LIFECYCLE

// 1. Constructor called
// ↓
// 2. Dependencies injected (constructor/setter injection)
// ↓
// 3. Initialization callbacks run (@PostConstruct)
// ↓
// 4. Bean is ready for use
// ↓
// 5. Application shutdown triggered
// ↓
// 6. Destruction callbacks run (@PreDestroy)
// ↓
// 7. Bean destroyed

// LAZY VS EAGER INITIALIZATION
//
// Keywords: Eager (default) = created at startup, Lazy = created when first
// needed
//
// Visual Timeline

// Eager (Default):
// ```
// Application starts
// ↓
// Spring creates ALL beans (UserService, ReportService, etc.)
// ↓
// Application ready (all beans exist in memory)
// ↓
// HTTP request arrives
// ↓
// Use already-created beans
// ```

// Lazy:
// ```
// Application starts
// ↓
// Spring scans but DOESN'T create ExampleService yet (@Lazy annotation)
// ↓
// Application ready (ExampleService doesn't exist yet)
// ↓
// HTTP request arrives needing ExampleService
// ↓
// NOW Spring creates ExampleService (first time)
// ↓
// Use the bean

// Lazy allows for
// 1. Faster Startup Time
// 2. Conditional Usage
// 3. Avoid Circular Dependencies (Sometimes)

// The cons of @Lazy
// First request slower (must create bean)
// Errors appear later (during use, not startup)
// Harder to debug

// It is possible to make every bean lazy via a global configuration
// Global Lazy Initialization
// You can make everything lazy:
// properties# application.properties
// spring.main.lazy-initialization=true

// IoC CONTAINERS

// There are two levels of IoC containers
// --> BeanFactory (Lightweight, minimal (rarely used directly))
// --> ApplicationContext (Full-featured, production-ready, what you always use)

// BeanFactory is the minimal bare-bones IoC container.
// It can create beans, manage dependencies, wire objects together.
// BeanFactory = core DI functionality and lazy initialization capability

// ApplicationContext extends BeanFactory and adds more
// core DI functionality and lazy initialization capability
// AOP (Aspect-Oriented Programming)
// Transactions (@Transactional)
// Internationalization
// Event Publishing
// Web-Specific Contexts

// THE @SpringBootApplication ANNOTATION

// A convenience annotation that combines three powerful annotations
//
//
// --> @SpringBootConfiguration
//
// This is basically @Configuration but specifically for Spring Boot.
// Marks the class as a source of bean definitions
// Allows you to define @Bean methods in your main class
// Tells Spring "this class can configure beans"
//
//
// --> @EnableAutoConfiguration
//
// Automatically ocnfigures beans based on the dependencies in
// build.gradle
// and the properties in application.yml
//
//
// If you have spring-boot-starter-data-jpa:
//
// <dependency>
// <groupId>org.springframework.boot</groupId>
// <artifactId>spring-boot-starter-data-jpa</artifactId>
// </dependency>
//
// Spring Boot automatically configures:
//
// DataSource (database connection)
// EntityManagerFactory (JPA)
// TransactionManager
// JPA repositories
//
//
// If you have spring-boot-starter-webflux:
//
// <dependency>
// <groupId>org.springframework.boot</groupId>
// <artifactId>spring-boot-starter-webflux</artifactId>
// </dependency>
//
//
// Spring Boot automatically configures:
//
// Netty server (reactive web server)
// WebClient for HTTP calls
// JSON serialization/deserialization
// Error handling
//
// ALL BASED ON application.properties!!!!!
// THIS SAVES YOU FROM HAVING TO MANUALLY DECLARE THE BEANS WITH
// THE PROPERTIES YOURSELF!!
//
//
// --> @ComponentScan
//
// This tells Spring where to look for your beans
// By default it scans where @SpringBootApplication is located and
// all sub-packages. It finds @Component, @Service, @Repository,
// @Controller / @RestController and @Configuration and
// and registers them all as beans in the IoC container.
//

// WHAT HAPPENS WHEN THE APP STARSTS?
//
// 1. @SpringBootConfiguration: Sets up configuration capability
// 2. @ComponentScan: Scans com.base.location.* for annotated classes
// 3. @EnableAutoConfiguration: Looks at your dependencies (gradle, maven)
// and configures what is needed
// 4. Creates ApplicationContext: instantiates all beans and wires dependencies
// 5. Starts the application
