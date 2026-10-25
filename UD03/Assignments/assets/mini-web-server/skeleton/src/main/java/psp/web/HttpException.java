package psp.web;

/**
 * An error that must be answered with an HTTP status code, such as 400, 403 or 404.
 * <p>
 * Example: {@code throw new HttpException(404, "No such file: /photo.png");}
 */
public class HttpException extends Exception {

    private static final long serialVersionUID = 1L;

    private final int status;

    public HttpException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int status() {
        return status;
    }
}
