package com.csye6225.reactive_web_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.csye6225.reactive_web_service.model.HealthChecks;

public interface HealthCheckRepository extends JpaRepository<HealthChecks, Long> {

}


//  Example

//  @Repository
//  public interface UserRepository extends JpaRepository<User, Long>

//  Spring Boot:
//  Uses JPA interfaces
//  Uses Hibernate as the default implementation
//  Internally uses Session under the hood
//  But exposes EntityManager to you

// JpaRepository is a JPA (Java Persistence API) specific extension of Repository. 
// It contains the full API of CrudRepository and PagingAndSortingRepository. 
// So it contains API for basic CRUD operations and also API for pagination and sorting.




//  A session 
//  1. Manages database connections
//  2. Manages entity lifecycle (persistence context)
//  3. Tracks changes automatically (dirty checking)

//  When you open a session hibernate gets a JDBC connection 
//  from a connection pool and asssociates it with this session. 

//  The session keeps a cache of all entries loaded during that
//  session. An object stored inside a session becomes an entity.
//  Changes made to entities are persisted to the database when
//  the transaction commits. 

//  There are four states for objects in sessions:
//  Transient: New object, not in DB
//  Persistent: Managed by session
//  Detached: Was managed, session closed
//  Removed: Marked for deletion

//  Hibernate does not immediately send SQL when we
//  call session.save() or session.update(). Instead 
//  it queues operations and only when transaction.commit()
//  or session.flush() does it execute SQL. This improves performance.