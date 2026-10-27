package psp.web;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.cert.X509Certificate;
import java.util.Locale;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;

/**
 * Checks the HTTPS server and the redirect, and prints PASS or FAIL for each check.
 * Start SecureWebServer first, and then run this class from the project folder.
 * <p>
 * Arguments: the HTTPS port (8443), the HTTP port (8080) and the certificate that the client
 * trusts (server.crt). With a certificate of mkcert, use the root certificate of mkcert:
 * the file rootCA.pem of the folder that {@code mkcert -CAROOT} shows.
 * <pre>mvn -q compile exec:java -Dexec.mainClass=psp.web.TlsCheck -Dexec.arguments=8443,8080,server.crt</pre>
 */
public class TlsCheck {

    private final int httpsPort;
    private final int httpPort;
    private final Path caCert;
    private int passed;
    private int failed;

    public TlsCheck(int httpsPort, int httpPort, Path caCert) {
        this.httpsPort = httpsPort;
        this.httpPort = httpPort;
        this.caCert = caCert;
    }

    public static void main(String[] args) throws Exception {
        int httpsPort = args.length > 0 ? Integer.parseInt(args[0]) : 8443;
        int httpPort = args.length > 1 ? Integer.parseInt(args[1]) : 8080;
        Path caCert = Path.of(args.length > 2 ? args[2] : "server.crt");
        if (!Files.exists(caCert)) {
            System.err.println("Certificate not found: " + caCert);
            System.exit(2);
        }
        TlsCheck check = new TlsCheck(httpsPort, httpPort, caCert);
        check.run();
        System.exit(check.failed == 0 ? 0 : 1);
    }

    private void run() throws Exception {
        System.out.println("== Level 1: HTTPS");
        SSLContext trusting = TlsConfig.clientContext(caCert);
        try (SSLSocket socket = connect(trusting, "localhost", true)) {
            String protocol = socket.getSession().getProtocol();
            check("handshake with localhost, name checked", true, "");
            check("TLS 1.3 or 1.2 (" + protocol + ", " + socket.getSession().getCipherSuite() + ")",
                    protocol.equals("TLSv1.3") || protocol.equals("TLSv1.2"), protocol);
            X509Certificate cert = (X509Certificate) socket.getSession().getPeerCertificates()[0];
            System.out.println("       certificate: " + cert.getSubjectX500Principal().getName()
                    + ", issued by " + cert.getIssuerX500Principal().getName()
                    + ", valid until " + cert.getNotAfter());
            String response = get(socket, "/index.html");
            check("GET /index.html over HTTPS -> 200", response.startsWith("HTTP/1.1 200"), firstLine(response));
        } catch (IOException e) {
            check("handshake with localhost, name checked", false, e.getMessage());
        }
        try (SSLSocket socket = connect(trusting, "127.0.0.1", true)) {
            check("the certificate is also valid for 127.0.0.1", socket.isConnected(), "");
        } catch (IOException e) {
            check("the certificate is also valid for 127.0.0.1", false, e.getMessage());
        }
        String plain = plain(httpsPort, "GET / HTTP/1.1\r\nHost: localhost\r\n\r\n");
        check("plain HTTP to the HTTPS port is rejected", !plain.startsWith("HTTP/1.1 200"), firstLine(plain));

        System.out.println("== Level 3: redirect to HTTPS");
        String redirect = plain(httpPort, "GET /gallery.html?x=1 HTTP/1.1\r\nHost: localhost\r\n\r\n");
        String expected = "Location: https://localhost:" + httpsPort + "/gallery.html?x=1";
        check("http://localhost:" + httpPort + "/gallery.html?x=1 -> 301 to HTTPS",
                redirect.startsWith("HTTP/1.1 301") && redirect.contains(expected + "\r\n"), firstLine(redirect));
        String evil = plain(httpPort, "GET /a\rSet-Cookie:hacked=1 HTTP/1.1\r\nHost: localhost\r\n\r\n");
        check("a control character in the target does not create a header",
                !evil.toLowerCase(Locale.ROOT).contains("\nset-cookie"), firstLine(evil));
        String fakeHost = plain(httpPort, "GET / HTTP/1.1\r\nHost: evil.example\r\n\r\n");
        check("the redirect does not use the Host header of the client", !fakeHost.contains("evil.example"),
                firstLine(fakeHost));

        System.out.println("== Level 4: trusted certificate");
        try (SSLSocket socket = connect(SSLContext.getDefault(), "localhost", true)) {
            check("the default truststore of Java trusts the certificate (mkcert with JAVA_HOME)",
                    socket.isConnected(), "");
        } catch (IOException e) {
            check("the default truststore of Java trusts the certificate (mkcert with JAVA_HOME)", false,
                    "not trusted by Java: normal with a self-signed certificate");
        }

        System.out.printf(Locale.ROOT, "%n%d passed, %d failed%n", passed, failed);
    }

    private SSLSocket connect(SSLContext context, String host, boolean checkName) throws IOException {
        SSLSocket socket = (SSLSocket) context.getSocketFactory().createSocket(host, httpsPort);
        socket.setSoTimeout(10_000);
        if (checkName) {
            SSLParameters params = socket.getSSLParameters();
            params.setEndpointIdentificationAlgorithm("HTTPS");
            socket.setSSLParameters(params);
        }
        try {
            socket.startHandshake();
        } catch (IOException e) {
            socket.close();
            throw e;
        }
        return socket;
    }

    private static String get(Socket socket, String path) throws IOException {
        OutputStream out = socket.getOutputStream();
        out.write(("GET " + path + " HTTP/1.1\r\nHost: localhost\r\n\r\n").getBytes(StandardCharsets.ISO_8859_1));
        out.flush();
        return new String(socket.getInputStream().readAllBytes(), StandardCharsets.ISO_8859_1);
    }

    private static String plain(int port, String request) {
        try (Socket socket = new Socket("localhost", port)) {
            socket.setSoTimeout(10_000);
            socket.getOutputStream().write(request.getBytes(StandardCharsets.ISO_8859_1));
            socket.getOutputStream().flush();
            InputStream in = socket.getInputStream();
            return new String(in.readAllBytes(), StandardCharsets.ISO_8859_1);
        } catch (IOException e) {
            return "(" + e.getMessage() + ")";
        }
    }

    private static String firstLine(String response) {
        int end = response.indexOf('\r');
        return end < 0 ? response : response.substring(0, end);
    }

    private void check(String name, boolean ok, String detail) {
        if (ok) {
            passed++;
            System.out.println("  PASS " + name);
        } else {
            failed++;
            System.out.println("  FAIL " + name + "  (" + detail + ")");
        }
    }
}
