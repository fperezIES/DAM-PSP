package psp.taskmanager;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * A piece of a log file: the new text and the position where the next read must start.
 */
public record LogChunk(String text, long nextPosition) {

    /** Maximum number of bytes read each time, so a huge log does not block the window. */
    private static final int MAX_BYTES = 64 * 1024;

    /** Reads the bytes added to the file after {@code position}. Call it from a background thread. */
    public static LogChunk read(Path file, long position) throws IOException {
        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.READ)) {
            long size = channel.size();
            if (size <= position) {
                return new LogChunk("", position);   // nothing new
            }

            ByteBuffer buffer = ByteBuffer.allocate((int) Math.min(size - position, MAX_BYTES));
            int count = channel.read(buffer, position);
            // new String(...) replaces invalid characters instead of throwing an exception
            String text = new String(buffer.array(), 0, count, Charset.defaultCharset());
            return new LogChunk(text, position + count);
        }
    }
}
