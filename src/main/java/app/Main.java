package app;

import app.config.*;
import app.persistence.ConnectionPool;
import io.javalin.Javalin;
import io.javalin.rendering.template.JavalinThymeleaf;
import app.config.DataPopulator;
import app.controllers.ItemController;
import app.controllers.StudentController;
import app.services.ItemService;
import app.services.StudentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.javalin.json.JavalinJackson;
import app.controllers.ShopController;
import app.services.ShopService;
import app.persistence.ItemDAO;
import app.controllers.AuthController;
import app.services.AuthService;



import java.util.logging.Logger;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";
    private static final String URL = "jdbc:postgresql://localhost:5432/%s?currentSchema=public";
    private static final String DB = "appdb";

    private static final ConnectionPool connectionPool = ConnectionPool.getInstance(USER, PASSWORD, URL, DB);
    public static void main(String[] args) {

        // Initialize services and controllers
        // Services
        AuthService authService = new AuthService();
        ShopService shopService = new ShopService();
        ItemService itemService = new ItemService();
        StudentService studentService = new StudentService();

        // Controllers
        AuthController authController = new AuthController(authService);
        ItemController itemController = new ItemController(itemService, authService);
        StudentController studentController = new StudentController(studentService, authService);
        ShopController shopController = new ShopController(shopService);

        // Initialize database schema and seed some data
        // DataPopulator.populate();

        // Initializing Javalin and Jetty webserver
        Javalin app = Javalin.create(config -> {
            // Static and Thymeleaf (your existing stuff)
            config.staticFiles.add("/public");
            config.jetty.modifyServletContextHandler(
                    handler -> handler.setSessionHandler(SessionConfig.sessionConfig())
            );
            config.fileRenderer(new JavalinThymeleaf(ThymeleafConfig.templateEngine()));

            // JSON mapper config for LocalDate, etc.
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            config.jsonMapper(new JavalinJackson(mapper,true));
        }).start(7070);

        // Auth route
        authController.registerRoutes(app);

        // Register REST routes
        itemController.registerRoutes(app);
        studentController.registerRoutes(app);
        shopController.registerRoutes(app);

        // Route to front page:
        app.get("/", ctx -> ctx.render("index.html"));


        // The Below is the sample taken straight away. Update it when template is done.
        /*
        app.get("/users", ctx -> UserController.showUserList(ctx, connectionPool));
        app.post("/login", ctx -> UserController.login(ctx, connectionPool));
        */
    }
}
