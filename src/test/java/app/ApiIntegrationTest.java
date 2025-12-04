package app;

import app.config.HibernateConfig;
import app.config.DataPopulator;
import app.controllers.ItemController;
import app.controllers.StudentController;
import app.controllers.ShopController;
import app.services.ItemService;
import app.services.StudentService;
import app.services.ShopService;
import io.javalin.Javalin;
import io.restassured.RestAssured;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.DisplayName.class)
public class ApiIntegrationTest {

    private Javalin app;
    private final int port = 7071;

    @BeforeAll
    void setup() {
        // Use test DB config (Testcontainers)
        HibernateConfig.setTest(true);

        // Services
        ShopService shopService = new ShopService();
        ItemService itemService = new ItemService(); // internally uses HibernateConfig (now in test mode)
        StudentService studentService = new StudentService();

        // Controllers
        ItemController itemController = new ItemController(itemService);
        StudentController studentController = new StudentController(studentService);
        ShopController shopController = new ShopController(shopService);

        // Minimal Javalin for tests (no Thymeleaf/static needed)
        app = Javalin.create(config -> {
            config.http.defaultContentType = "application/json";
        });

        itemController.registerRoutes(app);
        studentController.registerRoutes(app);
        shopController.registerRoutes(app);

        app.start(port);

        // Rest Assured config
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;

        // Seed data once (idempotent)
        given()
                .when()
                .post("/items/populate")
                .then()
                .statusCode(anyOf(is(200), is(201)));
    }

    @AfterAll
    void tearDown() {
        if (app != null) {
            app.stop();
        }
    }

    // -----------------------
    // Items endpoints
    // -----------------------

    @Test
    @DisplayName("1 - GET /items returns list of items")
    void testGetItems() {
        given()
                .when()
                .get("/items")
                .then()
                .statusCode(200)
                .body("$", not(empty()));  // some items exist after populate
    }

    @Test
    @DisplayName("2 - GET /items/{id} includes borrowerId and shops")
    void testGetItemByIdIncludesShopsAndBorrower() {
        // First get any item ID
        Long itemId =
                given()
                        .when()
                        .get("/items")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getLong("[0].id");

        given()
                .when()
                .get("/items/{id}", itemId)
                .then()
                .statusCode(200)
                .body("id", equalTo(itemId.intValue()))
                .body("category", notNullValue())
                // borrowerId may be null for some items; just verify field exists
                .body("$", hasKey("borrowerId"))
                // shops must be included for this endpoint
                .body("shops", notNullValue());
    }

    @Test
    @DisplayName("3 - POST /items creates an item")
    void testCreateItem() {
        String json = """
                {
                  "name": "Test Item",
                  "purchasePrice": 1234.5,
                  "category": "TOOL",
                  "acquisitionDate": "2024-01-01",
                  "description": "Test item description"
                }
                """;

        given()
                .contentType("application/json")
                .body(json)
                .when()
                .post("/items")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("name", equalTo("Test Item"))
                .body("category", equalTo("TOOL"));
    }

    @Test
    @DisplayName("4 - PUT /items/{id} updates an item")
    void testUpdateItem() {
        // Create item first
        Long id =
                given()
                        .contentType("application/json")
                        .body("""
                              {
                                "name": "To Update",
                                "purchasePrice": 10.0,
                                "category": "VIDEO",
                                "acquisitionDate": "2024-01-01",
                                "description": "Before update"
                              }
                              """)
                        .when()
                        .post("/items")
                        .then()
                        .statusCode(201)
                        .extract()
                        .jsonPath()
                        .getLong("id");

        // Update it
        given()
                .contentType("application/json")
                .body("""
                      {
                        "name": "Updated Name",
                        "purchasePrice": 20.0,
                        "category": "VIDEO",
                        "acquisitionDate": "2024-01-01",
                        "description": "After update"
                      }
                      """)
                .when()
                .put("/items/{id}", id)
                .then()
                .statusCode(200)
                .body("name", equalTo("Updated Name"))
                .body("purchasePrice", equalTo(20.0F));
    }

    @Test
    @DisplayName("5 - DELETE /items/{id} deletes an item")
    void testDeleteItem() {
        // Create item to delete
        Long id =
                given()
                        .contentType("application/json")
                        .body("""
                              {
                                "name": "To Delete",
                                "purchasePrice": 50.0,
                                "category": "SOUND",
                                "acquisitionDate": "2024-01-01",
                                "description": "To be deleted"
                              }
                              """)
                        .when()
                        .post("/items")
                        .then()
                        .statusCode(201)
                        .extract()
                        .jsonPath()
                        .getLong("id");

        // Delete it
        given()
                .when()
                .delete("/items/{id}", id)
                .then()
                .statusCode(204);

        // Verify 404 afterwards
        given()
                .when()
                .get("/items/{id}", id)
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("6 - PUT /items/{itemId}/students/{studentId} assigns item to student")
    void testAssignItemToStudent() {
        // Get an existing item and student from populated data
        Long itemId =
                given()
                        .when()
                        .get("/items")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getLong("[0].id");

        Long studentId =
                given()
                        .when()
                        .get("/students")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getLong("[0].id");

        given()
                .when()
                .put("/items/{itemId}/students/{studentId}", itemId, studentId)
                .then()
                .statusCode(200)
                .body("id", equalTo(itemId.intValue()))
                .body("borrowerId", equalTo(studentId.intValue()));
    }

    @Test
    @DisplayName("7 - GET /items?category=VIDEO filters by category")
    void testFilterItemsByCategory() {
        given()
                .when()
                .get("/items?category=VIDEO")
                .then()
                .statusCode(200)
                .body("$", notNullValue());
    }

    // -----------------------
    // Students endpoints
    // -----------------------

    @Test
    @DisplayName("8 - GET /students returns list of students")
    void testGetStudents() {
        given()
                .when()
                .get("/students")
                .then()
                .statusCode(200)
                .body("$", not(empty()));
    }

    @Test
    @DisplayName("9 - GET /students/{id} includes borrowedItemIds")
    void testGetStudentByIdIncludesBorrowedItems() {
        Long studentId =
                given()
                        .when()
                        .get("/students")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getLong("[0].id");

        given()
                .when()
                .get("/students/{id}", studentId)
                .then()
                .statusCode(200)
                .body("id", equalTo(studentId.intValue()))
                .body("$", hasKey("borrowedItemIds"));
    }

    @Test
    @DisplayName("10 - POST /students creates a student")
    void testCreateStudent() {
        given()
                .contentType("application/json")
                .body("""
                      {
                        "name": "Test Student",
                        "email": "test@student.com",
                        "phone": "11111111",
                        "enrollmentDate": "2024-01-01"
                      }
                      """)
                .when()
                .post("/students")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("name", equalTo("Test Student"));
    }

    @Test
    @DisplayName("11 - PUT /students/{id} updates a student")
    void testUpdateStudent() {
        // Create student to update
        Long id =
                given()
                        .contentType("application/json")
                        .body("""
                              {
                                "name": "Before Update",
                                "email": "before@update.com",
                                "phone": "22222222",
                                "enrollmentDate": "2024-01-01"
                              }
                              """)
                        .when()
                        .post("/students")
                        .then()
                        .statusCode(201)
                        .extract()
                        .jsonPath()
                        .getLong("id");

        given()
                .contentType("application/json")
                .body("""
                      {
                        "name": "After Update",
                        "email": "after@update.com",
                        "phone": "33333333",
                        "enrollmentDate": "2024-01-01"
                      }
                      """)
                .when()
                .put("/students/{id}", id)
                .then()
                .statusCode(200)
                .body("name", equalTo("After Update"))
                .body("email", equalTo("after@update.com"));
    }

    @Test
    @DisplayName("12 - DELETE /students/{id} deletes a student")
    void testDeleteStudent() {
        // Create student to delete
        Long id =
                given()
                        .contentType("application/json")
                        .body("""
                              {
                                "name": "To Delete",
                                "email": "delete@me.com",
                                "phone": "44444444",
                                "enrollmentDate": "2024-01-01"
                              }
                              """)
                        .when()
                        .post("/students")
                        .then()
                        .statusCode(201)
                        .extract()
                        .jsonPath()
                        .getLong("id");

        given()
                .when()
                .delete("/students/{id}", id)
                .then()
                .statusCode(204);

        given()
                .when()
                .get("/students/{id}", id)
                .then()
                .statusCode(404);
    }

    // -----------------------
    // Shops endpoints
    // -----------------------

    @Test
    @DisplayName("13 - GET /shops/category/{category} returns shops")
    void testGetShopsByCategory() {
        given()
                .when()
                .get("/shops/category/video")
                .then()
                .statusCode(anyOf(is(200), is(502))); // 502 if external API temporarily unavailable
    }

    @Test
    @DisplayName("14 - GET /items/{id} includes shops array (shop integration)")
    void testItemByIdContainsShopData() {
        Long itemId =
                given()
                        .when()
                        .get("/items")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getLong("[0].id");

        given()
                .when()
                .get("/items/{id}", itemId)
                .then()
                .statusCode(anyOf(is(200), is(502)))
                .body("$", hasKey("shops"));
    }
}
