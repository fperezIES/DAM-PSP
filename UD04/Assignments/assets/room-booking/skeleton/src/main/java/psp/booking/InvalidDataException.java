package psp.booking;

import java.util.List;

/** The data sent by the client is not valid. The service answers 400 with the list of problems. */
public class InvalidDataException extends RuntimeException {

    private final List<String> problems;

    public InvalidDataException(String message, List<String> problems) {
        super(message);
        this.problems = List.copyOf(problems);
    }

    public List<String> problems() {
        return problems;
    }
}
