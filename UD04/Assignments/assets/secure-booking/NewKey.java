package psp.booking;

import javax.crypto.KeyGenerator;
import java.security.GeneralSecurityException;
import java.util.Base64;

/**
 * Prints a new random AES-256 key in Base64, for the secret BOOKING_KEY.
 * <pre>mvn -q compile exec:java -Dexec.mainClass=psp.booking.NewKey</pre>
 */
public class NewKey {

    public static void main(String[] args) throws GeneralSecurityException {
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(256);
        System.out.println(Base64.getEncoder().encodeToString(generator.generateKey().getEncoded()));
    }
}
