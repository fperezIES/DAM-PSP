import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** Contacts in memory: fast and simple, but they are lost when the service stops. */
public class InMemoryContactRepository implements ContactRepository {

    private final Map<Long, Contact> contacts = new ConcurrentHashMap<>();   // many request threads
    private final AtomicLong nextId = new AtomicLong(1);

    @Override
    public List<Contact> findAll(String nameFilter) {
        return contacts.values().stream()
                .filter(c -> nameFilter == null || c.name().toLowerCase().contains(nameFilter.toLowerCase()))
                .sorted(Comparator.comparing(Contact::id))
                .toList();
    }

    @Override
    public Optional<Contact> findById(long id) {
        return Optional.ofNullable(contacts.get(id));
    }

    @Override
    public Contact create(NewContact data) {
        Contact contact = new Contact(nextId.getAndIncrement(), data.name(), data.phone(), data.email());
        contacts.put(contact.id(), contact);
        return contact;
    }

    @Override
    public Optional<Contact> update(long id, NewContact data) {
        Contact updated = contacts.computeIfPresent(id,
                (key, old) -> new Contact(id, data.name(), data.phone(), data.email()));
        return Optional.ofNullable(updated);
    }

    @Override
    public boolean delete(long id) {
        return contacts.remove(id) != null;
    }
}
