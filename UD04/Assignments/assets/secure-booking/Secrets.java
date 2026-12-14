package psp.booking;

/**
 * Reads a secret (a key, a password) from an environment variable or, if it is not set,
 * from a Java system property with the same name: -DBOOKING_KEY=...
 * Secrets never go in the code or in the repository.
 */
public final class Secrets {

    private Secrets() {
    }

    /** The value of the secret, or null if it is not set. */
    public static String get(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            value = System.getProperty(name);
        }
        return value == null || value.isBlank() ? null : value.strip();
    }

    /** The value of the secret; the program stops with a clear message if it is not set. */
    public static String require(String name) {
        String value = get(name);
        if (value == null) {
            throw new IllegalStateException("The secret " + name + " is not set. Set the environment variable "
                    + name + " (or the system property -D" + name + "=...)");
        }
        return value;
    }
}
