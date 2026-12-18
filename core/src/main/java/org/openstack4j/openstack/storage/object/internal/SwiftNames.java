package org.openstack4j.openstack.storage.object.internal;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

/** Percent-encodes Swift container and object names for a request path. */
public final class SwiftNames {

    private static final char[] HEX = "0123456789ABCDEF".toCharArray();

    private SwiftNames() {
    }

    /**
     * @return the container name as one path segment: every character except ALPHA, DIGIT, "-", ".", "_" and "~" is
     *         percent-encoded from its UTF-8 bytes, "%" included
     * @throws IllegalArgumentException the name is empty, contains "/", or is "." or ".."
     */
    public static String container(String name) {
        Objects.requireNonNull(name, "Container name cannot be null");
        if (name.isEmpty() || name.indexOf('/') >= 0 || isDotSegment(name)) {
            throw new IllegalArgumentException("Not a valid container name: '" + name + "'");
        }
        return encode(name, false);
    }

    /**
     * @return the object name encoded like {@link #container(String)}, with "/" kept as the path separator
     * @throws IllegalArgumentException the name is empty or has a "." or ".." segment
     */
    public static String object(String name) {
        Objects.requireNonNull(name, "Object name cannot be null");
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Object name cannot be empty");
        }
        for (String segment : name.split("/", -1)) {
            if (isDotSegment(segment)) {
                // HTTP clients resolve these segments (okhttp sends "a/../b" as "b"), even percent-encoded
                throw new IllegalArgumentException("Object name cannot have a '.' or '..' segment: '" + name + "'");
            }
        }
        return encode(name, true);
    }

    private static boolean isDotSegment(String segment) {
        return segment.equals(".") || segment.equals("..");
    }

    private static String encode(String value, boolean keepSlash) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        StringBuilder out = new StringBuilder(bytes.length + 8);
        for (byte raw : bytes) {
            int b = raw & 0xFF;
            if (isUnreserved(b) || (keepSlash && b == '/')) {
                out.append((char) b);
            } else {
                out.append('%').append(HEX[b >> 4]).append(HEX[b & 0xF]);
            }
        }
        return out.toString();
    }

    private static boolean isUnreserved(int b) {
        return (b >= 'a' && b <= 'z') || (b >= 'A' && b <= 'Z') || (b >= '0' && b <= '9')
                || b == '-' || b == '.' || b == '_' || b == '~';
    }
}
