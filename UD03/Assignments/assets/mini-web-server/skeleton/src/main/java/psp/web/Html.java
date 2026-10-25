package psp.web;

/**
 * Helpers to generate small HTML pages, such as error pages and the status page.
 */
public final class Html {

    private Html() {
    }

    /**
     * Escapes the characters that have a meaning in HTML. Use it for any text that comes from
     * the client (the path, a header...) before you insert it into a page: otherwise a malicious
     * client could insert HTML or JavaScript code (XSS).
     */
    public static String escape(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (char c : text.toCharArray()) {
            switch (c) {
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '&' -> sb.append("&amp;");
                case '"' -> sb.append("&quot;");
                case '\'' -> sb.append("&#39;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    /** A complete HTML page. The title is escaped; the body must already be valid HTML. */
    public static String page(String title, String body) {
        return """
                <!doctype html>
                <html lang="en">
                <head>
                <meta charset="utf-8">
                <title>%s</title>
                <style>
                body { font-family: system-ui, sans-serif; max-width: 720px; margin: 40px auto; color: #263238; }
                h1 { color: #1e88e5; }
                table { border-collapse: collapse; }
                td, th { padding: 4px 12px; border-bottom: 1px solid #cfd8dc; text-align: left; }
                </style>
                </head>
                <body>
                %s
                <hr><p><small>MiniWebServer/1.0</small></p>
                </body>
                </html>
                """.formatted(escape(title), body);
    }

    /** The page of an error: {@code Html.errorPage(404, "No such file: /x.png")}. */
    public static String errorPage(int status, String message) {
        String title = status + " " + HttpIO.reason(status);
        return page(title, "<h1>" + escape(title) + "</h1>\n<p>" + escape(message) + "</p>");
    }
}
