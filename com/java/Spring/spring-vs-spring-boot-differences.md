# Spring Framework vs. Spring Boot: Detailed Comparison with Examples

## Overview

* **Spring Framework:** A comprehensive, foundational Java enterprise framework that provides core infrastructure support such as Dependency Injection (DI), Inversion of Control (IoC), Aspect-Oriented Programming (AOP), data access, and MVC web architecture.
* **Spring Boot:** An opinionated extension built on top of the Spring Framework designed to simplify bootstrapping, configuration, and deployment of production-ready standalone applications using "convention over configuration."

---

## Summary Comparison Table

| Feature | Spring Framework | Spring Boot |
| :--- | :--- | :--- |
| **Primary Purpose** | Core infrastructure and Dependency Injection | Rapid Application Development (RAD) & Microservices |
| **Configuration** | Manual (XML, Java `@Configuration`, Component Scans) | Auto-configuration (`@SpringBootApplication`) |
| **Dependency Management** | Manual individual libraries & version alignment | Opinionated Starter POMs (`spring-boot-starter-*`) |
| **Server Setup & Deployment** | External server (Tomcat/JBoss) via WAR packaging | Embedded server (Tomcat/Jetty/Undertow) via Executable JAR |
| **Database & Data Access** | Manual `DataSource`, `EntityManagerFactory`, `TransactionManager` | Auto-configured via `application.properties` |
| **Application Entry Point** | `web.xml` or `WebApplicationInitializer` | Standard `public static void main(String[] args)` |
| **Monitoring & Health Checks** | Custom endpoints or third-party integrations | Built-in **Spring Boot Actuator** (`/actuator/health`, etc.) |
| **Testing Setup** | Manual `@ContextConfiguration` & loader setup | Streamlined `@SpringBootTest` with auto-context loading |

---

## Detailed Differences & Code Examples

### 1. Configuration Approach (Manual vs. Auto-Configuration)

* **Spring Framework:** Developers must explicitly define beans, component scans, view resolvers, and dispatcher servlets using XML or `@Configuration` classes.
* **Spring Boot:** Automatically configures beans based on classes detected on the classpath using `@EnableAutoConfiguration` (included in `@SpringBootApplication`).

#### Spring Framework Example (Java Config)
```java
@Configuration
@EnableWebMvc
@ComponentScan(basePackages = "com.example.app")
public class AppConfig implements WebMvcConfigurer {

    @Bean
    public InternalResourceViewResolver viewResolver() {
        InternalResourceViewResolver resolver = new InternalResourceViewResolver();
        resolver.setPrefix("/WEB-INF/views/");
        resolver.setSuffix(".jsp");
        return resolver;
    }
}
```

#### Spring Boot Example
```java
@SpringBootApplication // Combines @Configuration, @EnableAutoConfiguration, and @ComponentScan
public class MyApplication {
    public static void main(String[] args) {
        SpringApplication.run(MyApplication.class, args);
    }
}
```

---

### 2. Dependency Management (Individual Artifacts vs. Starter POMs)

* **Spring Framework:** You must manually declare every required library (Spring Web, Spring MVC, Jackson for JSON, Hibernate Validator, etc.) and ensure all versions are compatible with one another.
* **Spring Boot:** Provides curated **Starter dependencies** (e.g., `spring-boot-starter-web`) that bundle all necessary compatible libraries under a single parent version.

#### Spring Framework Example (`pom.xml`)
```xml
<dependencies>
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-webmvc</artifactId>
        <version>6.1.5</version>
    </dependency>
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
        <version>2.17.0</version>
    </dependency>
    <dependency>
        <groupId>org.hibernate.validator</groupId>
        <artifactId>hibernate-validator</artifactId>
        <version>8.0.1.Final</version>
    </dependency>
</dependencies>
```

#### Spring Boot Example (`pom.xml`)
```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.3.0</version>
</parent>

<dependencies>
    <!-- Automatically pulls spring-webmvc, jackson, tomcat, and validation with matching versions -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
</dependencies>
```

---

### 3. Server Setup & Deployment (External Server vs. Embedded Server)

* **Spring Framework:** Typically packaged as a **WAR (Web Application Archive)** file and deployed manually onto an external servlet container (such as standalone Apache Tomcat, WildFly, or WebLogic).
* **Spring Boot:** Packages the application along with an **embedded server** (Tomcat by default, or Jetty/Undertow) into a self-contained **executable JAR**.

#### Spring Framework Deployment Workflow
```bash
# 1. Package project as a WAR file
mvn clean package

# 2. Copy WAR into external Tomcat webapps folder
cp target/my-spring-app.war /opt/tomcat/webapps/

# 3. Start external Tomcat server
/opt/tomcat/bin/startup.sh
```

#### Spring Boot Deployment Workflow
```bash
# 1. Package project as a standalone executable JAR
mvn clean package

# 2. Run directly using the JVM (embedded Tomcat starts automatically on port 8080)
java -jar target/my-boot-app-0.0.1-SNAPSHOT.jar
```

---

### 4. Database & DataSource Setup

* **Spring Framework:** Requires manual bean definitions for `DataSource`, `LocalContainerEntityManagerFactoryBean`, JPA vendor adapters, and `PlatformTransactionManager`.
* **Spring Boot:** Adding `spring-boot-starter-data-jpa` and a database driver triggers automatic configuration driven solely by properties in `application.properties` or `application.yml`.

#### Spring Framework Example
```java
@Configuration
@EnableTransactionManagement
public class PersistenceConfig {

    @Bean
    public DataSource dataSource() {
        DriverManagerDataSource ds = new DriverManagerDataSource();
        ds.setDriverClassName("org.postgresql.Driver");
        ds.setUrl("jdbc:postgresql://localhost:5432/mydb");
        ds.setUsername("admin");
        ds.setPassword("secret");
        return ds;
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory() {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource());
        em.setPackagesToScan("com.example.model");
        em.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        return em;
    }

    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
```

#### Spring Boot Example (`src/main/resources/application.properties`)
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/mydb
spring.datasource.username=admin
spring.datasource.password=secret
spring.jpa.hibernate.ddl-auto=update
```

---

### 5. Application Entry Point & Bootstrapping

* **Spring Framework:** Web applications rely on `web.xml` or implement `WebApplicationInitializer` so an external servlet container knows how to initialize the `DispatcherServlet`.
* **Spring Boot:** Starts like any standard Java program via a `main()` method.

#### Spring Framework Example
```java
public class MyWebAppInitializer implements WebApplicationInitializer {
    @Override
    public void onStartup(ServletContext container) {
        AnnotationConfigWebApplicationContext context = new AnnotationConfigWebApplicationContext();
        context.register(AppConfig.class);

        ServletRegistration.Dynamic dispatcher = container.addServlet(
            "dispatcher", new DispatcherServlet(context)
        );
        dispatcher.setLoadOnStartup(1);
        dispatcher.addMapping("/");
    }
}
```

#### Spring Boot Example
```java
@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

---

### 6. Production Monitoring & Health Checks

* **Spring Framework:** Does not provide built-in production telemetry endpoints; developers must write custom health controllers or integrate external libraries like Micrometer/Dropwizard manually.
* **Spring Boot:** Includes **Spring Boot Actuator**, offering ready-to-use HTTP endpoints for health checks, metrics, environment properties, and thread dumps.

#### Spring Framework Example (Custom Health Endpoint)
```java
@RestController
public class HealthController {
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        // Must manually check DB, disk space, and external services
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
```

#### Spring Boot Example (Actuator)
Add dependency:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```
Configure in `application.properties`:
```properties
management.endpoints.web.exposure.include=health,info,metrics
```
Accessing `GET http://localhost:8080/actuator/health` automatically returns:
```json
{
  "status": "UP"
}
```

---

### 7. Integration Testing

* **Spring Framework:** Requires explicitly specifying configuration classes, web environment loaders, and mock MVC builders.
* **Spring Boot:** Provides `@SpringBootTest`, which automatically discovers the main configuration, starts an embedded server (if configured), and injects test utilities like `TestRestTemplate` or `MockMvc`.

#### Spring Framework Example
```java
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = { AppConfig.class })
@WebAppConfiguration
public class UserControllerTest {

    @Autowired
    private WebApplicationContext wac;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.wac).build();
    }

    @Test
    void testEndpoint() throws Exception {
        mockMvc.perform(get("/users")).andExpect(status().isOk());
    }
}
```

#### Spring Boot Example
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UserControllerBootTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void testEndpoint() {
        ResponseEntity<String> response = restTemplate.getForEntity("/users", String.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
}
```

---

## When to Use Which?

* **Choose Spring Boot** for new REST APIs, microservices, cloud-native deployments, rapid prototyping, and standard enterprise web applications.
* **Choose Spring Framework** when maintaining legacy monolithic applications deployed on shared enterprise application servers (like WebSphere/WebLogic) or when strict, fine-grained manual control over every component and dependency is mandated.
