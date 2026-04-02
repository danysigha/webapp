package com.csye6225.reactive_web_service.repository;

import com.csye6225.reactive_web_service.model.User;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByUsername(String username);
    Optional<User> findByUsernameAndVerificationToken(String username, UUID verificationToken);
}

// Key Features of JPA

// 1. It is a lightweight persistence API.
// 2. Supports object-relational mapping with simple annotations.
// 3. Provides support for polymorphism and inheritance.
// 4. Allows dynamic and named queries.
// 5. Enables seamless switching between different ORM implementations.

// Key Features of Hibernate

// 1. Implements JPA specifications.
// 2. Supports mapping Java classes to database tables.
// 3. Provides caching mechanisms to optimize performance.
// 4. Supports different databases without changing code.
// 5. Offers Hibernate Query Language (HQL) for querying.

// The major difference between Hibernate and JPA is that Hibernate
// is a framework while JPA is API specifications. Hibernate is the
// implementation of all the JPA guidelines.

// Spring Data JPA

// Spring Data JPA is built as an abstraction layer on top of JPA.
// They give us all the features of JPA plus the Spring ease of
// development. Spring helps minimize boilerplate code by providing
// minimal interfaces and actual implementations.

// For example, suppose we want to create a CRUD repository for the Employee
// table.
// We can use the JpaRepository:

// public interface EmployeeRepository extends JpaRepository<Employee, Long> {

// }

// we can define query methods by simply declaring their method signatures
// Spring will create repository implementations automatically, at runtime, from
// the repository interface.
// So, we can use these methods without having to implement them

// public interface EmployeeRepository extends JpaRepository<Employee, Long> {

// List<Employee> findByFirstName(String firstName);
// }

// JPA defines the standard approach for object-relational mapping (ORM).

// It provides an abstraction layer that makes it independent from the database
// we are using. JPA can also handle transactionality and is built over JDBC, so
// we can still use the native database language.

// Spring Data JPA is yet another layer of abstraction over the JPA. However, it
// is
// more flexible than JPA and offers simple repositories and syntax for all CRUD
// operations.
// We can remove all the boilerplate code from our JPA applications and use
// simpler
// interfaces and annotations. Furthermore, we will have Spring’s ease of
// development,
// for example, to handle transactionality transparently.

// Besides, there wouldn’t be Spring Data JPA without JPA, so in any case, JPA
// is a good
// starting point if we want to learn more about the Java database access layer.