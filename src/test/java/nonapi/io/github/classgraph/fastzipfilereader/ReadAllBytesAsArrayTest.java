package nonapi.io.github.classgraph.fastzipfilereader;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;

/** Tests for {@link NestedJarHandler#readAllBytesAsArray(java.io.InputStream, long, long)}. */
public class ReadAllBytesAsArrayTest {
    /**
     * An overstated large hint (even above 2 GB) does not cause an oversized allocation or premature failure when
     * the actual stream content fits within {@code maxLength}, and streams exceeding {@code maxLength} throw
     * {@link IOException}.
     *
     * @throws IOException
     *             if the stream could not be read.
     */
    @Test
    public void maxLengthAndOverstatedHintAreHandledSafely() throws IOException {
        final byte[] content = new byte[128];
        for (int i = 0; i < content.length; i++) {
            content[i] = (byte) (i + 7);
        }
        assertThat(NestedJarHandler.readAllBytesAsArray(new ByteArrayInputStream(content), 3L * 1024 * 1024 * 1024,
                content.length)).containsExactly(content);
        assertThatThrownBy(new ThrowingCallable() {
            @Override
            public void call() throws Throwable {
                NestedJarHandler.readAllBytesAsArray(new ByteArrayInputStream(content), content.length,
                        content.length - 1L);
            }
        }).isInstanceOf(IOException.class);
    }
}
