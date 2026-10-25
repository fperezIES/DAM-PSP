package psp.web;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;

/**
 * Creates the TLS contexts of the server and of MiniCurl.
 */
public final class TlsConfig {

    /** The TLS versions that the server accepts. */
    public static final String[] PROTOCOLS = {"TLSv1.3", "TLSv1.2"};

    private TlsConfig() {
    }

    /**
     * The context of the server, with the private key and the certificate of a PKCS12 keystore.
     */
    public static SSLContext serverContext(Path keystore, char[] password)
            throws IOException, GeneralSecurityException {
        // TODO 1.2: load the PKCS12 keystore with its password, create a KeyManagerFactory with it,
        //           and return an SSLContext("TLS") initialised with its key managers.
        //           Review section 6.4 of the notes (TlsEchoServer.serverContext).
        throw new UnsupportedOperationException("TODO 1.2");
    }

    /**
     * The context of a client that trusts only the certificate of a PEM file (like
     * {@code curl --cacert}), or the root CAs of the JDK if the file is {@code null}.
     */
    public static SSLContext clientContext(Path caCertificate) throws IOException, GeneralSecurityException {
        if (caCertificate == null) {
            return SSLContext.getDefault();
        }
        Certificate certificate;
        try (InputStream in = Files.newInputStream(caCertificate)) {
            certificate = CertificateFactory.getInstance("X.509").generateCertificate(in);
        }
        KeyStore trusted = KeyStore.getInstance("PKCS12");
        trusted.load(null, null);                               // an empty keystore in memory
        trusted.setCertificateEntry("ca", certificate);
        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(trusted);
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(null, tmf.getTrustManagers(), null);
        return context;
    }
}
