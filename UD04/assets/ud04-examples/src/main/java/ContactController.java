import io.javalin.http.BadRequestResponse;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import io.javalin.http.NotFoundResponse;

import java.util.ArrayList;
import java.util.List;

/** The handlers of /contacts: they read the request, call the repository and write the response. */
public class ContactController {

    private final ContactRepository repository;

    public ContactController(ContactRepository repository) {
        this.repository = repository;
    }

    // GET /contacts and GET /contacts?name=an
    public void list(Context ctx) {
        ctx.json(repository.findAll(ctx.queryParam("name")));
    }

    // GET /contacts/{id}
    public void get(Context ctx) {
        long id = idOf(ctx);
        Contact contact = repository.findById(id)
                .orElseThrow(() -> new NotFoundResponse("Contact " + id + " not found"));
        ctx.json(contact);
    }

    // POST /contacts
    public void create(Context ctx) {
        NewContact data = ctx.bodyAsClass(NewContact.class);
        validate(data);
        Contact contact = repository.create(data);
        ctx.status(HttpStatus.CREATED)                        // 201
                .header("Location", "/contacts/" + contact.id())
                .json(contact);
    }

    // PUT /contacts/{id}
    public void update(Context ctx) {
        long id = idOf(ctx);
        NewContact data = ctx.bodyAsClass(NewContact.class);
        validate(data);
        Contact contact = repository.update(id, data)
                .orElseThrow(() -> new NotFoundResponse("Contact " + id + " not found"));
        ctx.json(contact);
    }

    // DELETE /contacts/{id}
    public void delete(Context ctx) {
        long id = idOf(ctx);
        if (!repository.delete(id)) {
            throw new NotFoundResponse("Contact " + id + " not found");
        }
        ctx.status(HttpStatus.NO_CONTENT);                    // 204, without body
    }

    private static long idOf(Context ctx) {
        return ctx.pathParamAsClass("id", Long.class).required().get();   // "abc" -> 400
    }

    private static void validate(NewContact c) {
        List<String> problems = new ArrayList<>();
        if (c.name() == null || c.name().isBlank()) {
            problems.add("name is required");
        } else if (c.name().length() > 50) {
            problems.add("name can have at most 50 characters");
        }
        if (c.phone() == null || !c.phone().matches("\\+?[0-9 ]{9,15}")) {
            problems.add("phone must have from 9 to 15 digits");
        }
        if (c.email() != null && !c.email().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            problems.add("email is not valid");
        }
        if (!problems.isEmpty()) {
            throw new BadRequestResponse(String.join("; ", problems));
        }
    }
}
