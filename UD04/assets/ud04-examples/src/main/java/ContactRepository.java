import java.util.List;
import java.util.Optional;

/** Where the contacts are stored. The controller does not know if it is a map or a database. */
public interface ContactRepository {

    List<Contact> findAll(String nameFilter);

    Optional<Contact> findById(long id);

    Contact create(NewContact data);

    Optional<Contact> update(long id, NewContact data);

    boolean delete(long id);
}
