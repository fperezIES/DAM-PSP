/** The data that a client sends to create or replace a contact: no id. */
public record NewContact(String name, String phone, String email) {
}
