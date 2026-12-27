package com.ishhwarrii.flint.protocol;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class RespDecoder {

    static final int MAX_LINE_BYTES = 64 * 1024;
    static final int MAX_BULK_BYTES = 1024 * 1024;
    static final int MAX_ARRAY_ELEMENTS = 1024;

    private final BufferedInputStream in;

    public RespDecoder(InputStream in) {
        this.in = new BufferedInputStream(in);
    }

    /** Returns the next command, or null if the client closed the connection cleanly. */
    public List<String> readCommand() throws IOException, ProtocolException {
        in.mark(1);
        int first = in.read();
        if (first == -1) {
            return null;
        }
        if (first == '*') {
            return readArray();
        }
        in.reset();
        return readInline();
    }

    private List<String> readArray() throws IOException, ProtocolException {
        int count = parseLength(readLine());
        if (count < 0 || count > MAX_ARRAY_ELEMENTS) {
            throw new ProtocolException("invalid multibulk length");
        }
        List<String> tokens = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            int type = in.read();
            if (type == -1) {
                throw new ProtocolException("unexpected end of stream");
            }
            if (type != '$') {
                throw new ProtocolException("expected '$', got '" + (char) type + "'");
            }
            tokens.add(readBulk());
        }
        return tokens;
    }

    private String readBulk() throws IOException, ProtocolException {
        int length = parseLength(readLine());
        if (length < 0 || length > MAX_BULK_BYTES) {
            throw new ProtocolException("invalid bulk length");
        }
        byte[] data = in.readNBytes(length);
        if (data.length < length) {
            throw new ProtocolException("unexpected end of stream");
        }
        int cr = in.read();
        int lf = in.read();
        if (cr != '\r' || lf != '\n') {
            throw new ProtocolException("expected CRLF after bulk string");
        }
        return new String(data, StandardCharsets.UTF_8);
    }

    private String readLine() throws IOException, ProtocolException {
        ByteArrayOutputStream line = new ByteArrayOutputStream();
        while (true) {
            int b = in.read();
            if (b == -1) {
                throw new ProtocolException("unexpected end of stream");
            }
            if (b == '\r') {
                if (in.read() != '\n') {
                    throw new ProtocolException("expected LF after CR");
                }
                return line.toString(StandardCharsets.UTF_8);
            }
            if (line.size() >= MAX_LINE_BYTES) {
                throw new ProtocolException("line too long");
            }
            line.write(b);
        }
    }

    private List<String> readInline() throws IOException, ProtocolException {
        ByteArrayOutputStream line = new ByteArrayOutputStream();
        while (true) {
            int b = in.read();
            if (b == -1) {
                throw new ProtocolException("unexpected end of stream");
            }
            if (b == '\n') {
                break;
            }
            if (line.size() >= MAX_LINE_BYTES) {
                throw new ProtocolException("inline request too long");
            }
            line.write(b);
        }
        String text = line.toString(StandardCharsets.UTF_8);
        if (text.endsWith("\r")) {
            text = text.substring(0, text.length() - 1);
        }
        try {
            return CommandParser.parse(text);
        } catch (IllegalArgumentException e) {
            throw new ProtocolException(e.getMessage());
        }
    }

    private static int parseLength(String text) throws ProtocolException {
        if (!text.matches("-?\\d{1,9}")) {
            throw new ProtocolException("invalid length");
        }
        return Integer.parseInt(text);
    }
}
