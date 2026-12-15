import io.javalin.Javalin;

public class ContactsApp {

    public static void main(String[] args) {
        ContactRepository repository = new InMemoryContactRepository();
        ContactController contacts = new ContactController(repository);

        Javalin app = Javalin.create(config -> {
            config.http.prefer405over404 = true;
            config.routes.get("/contacts", contacts::list);
            config.routes.post("/contacts", contacts::create);
            config.routes.get("/contacts/{id}", contacts::get);
            config.routes.put("/contacts/{id}", contacts::update);
            config.routes.delete("/contacts/{id}", contacts::delete);
        });
        app.start(7070);
    }
}
