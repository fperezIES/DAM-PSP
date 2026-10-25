package psp.web;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Finds the file of the root folder that corresponds to the target of a request.
 * <p>
 * Example, with the root {@code www}: {@code /img/logo.svg} is {@code www/img/logo.svg},
 * and {@code /} is {@code www/index.html}.
 */
public class StaticFiles {

    private final Path root;

    public StaticFiles(Path root) throws IOException {
        // toRealPath(): absolute path without "." or ".." and without symbolic links.
        // It throws an exception if the folder does not exist.
        this.root = root.toRealPath();
    }

    public Path root() {
        return root;
    }

    /**
     * Returns the file for a target, such as {@code /img/logo.svg?v=2}.
     *
     * @throws HttpException 404 if the file does not exist, 403 if the target is outside the root,
     *                       400 if the target is malformed
     */
    public Path resolve(String target) throws HttpException {
        // TODO 1.4: remove the query (from '?' to the end), if there is one.
        //           The path must start with '/' (if not, 400).

        // TODO 4.3: decode the %-escapes of the path (%20 is a space, %2e is a dot...).
        //           Use URI.create("http://localhost" + path).getPath(): it throws
        //           IllegalArgumentException if the path is not valid (400 error).
        //           A decoded path that contains the character '\0' is also a 400 error.

        // TODO 1.4: resolve the path against the root, without the first '/': root.resolve(...).
        // TODO 4.3: normalize the result and check that it is still inside the root
        //           (file.startsWith(root)). If not, throw a 403 error: the client tried to read
        //           a file outside the web folder (path traversal).

        // TODO 1.4: if it is a folder, use the file index.html of that folder.
        //           If it is not a regular file, throw a 404 error with the path.

        // TODO 4.3: a symbolic link inside the root could point outside of it.
        //           Check that file.toRealPath() is also inside the root.

        throw new HttpException(404, "Not implemented yet: " + target);
    }
}
