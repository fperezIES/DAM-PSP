import io.javalin.Javalin;

public class HelloJavalin {

    public static void main(String[] args) {
        Javalin app = Javalin.create(config -> {
            config.routes.get("/hello", ctx -> ctx.result("Hello, world"));
            config.routes.get("/hello/{name}", ctx -> ctx.result("Hello, " + ctx.pathParam("name")));
        });
        app.start(7070);
    }
}
