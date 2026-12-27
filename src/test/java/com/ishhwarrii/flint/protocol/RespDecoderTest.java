package com.ishhwarrii.flint.protocol;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RespDecoderTest {

    private static RespDecoder decoderFor(String input) {
        return new RespDecoder(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
    }

    private static InputStream oneByteAtATime(byte[] data) {
        ByteArrayInputStream source = new ByteArrayInputStream(data);
        return new InputStream() {
            @Override
            public int read() {
                return source.read();
            }

            @Override
            public int read(byte[] buffer, int offset, int length) {
                if (length == 0) {
                    return 0;
                }
                int value = source.read();
                if (value == -1) {
                    return -1;
                }
                buffer[offset] = (byte) value;
                return 1;
            }
        };
    }

    @Test
    public void respArray_returnsTokens() throws Exception {
        RespDecoder decoder = decoderFor("*3\r\n$3\r\nSET\r\n$4\r\nname\r\n$7\r\nIshwari\r\n");

        assertEquals(List.of("SET", "name", "Ishwari"), decoder.readCommand());
    }

    @Test
    public void valueContainingCrlf_isKeptIntact() throws Exception {
        RespDecoder decoder = decoderFor("*3\r\n$3\r\nSET\r\n$1\r\nk\r\n$4\r\na\r\nb\r\n");

        assertEquals(List.of("SET", "k", "a\r\nb"), decoder.readCommand());
    }

    @Test
    public void emptyBulkString_isKept() throws Exception {
        RespDecoder decoder = decoderFor("*2\r\n$3\r\nSET\r\n$0\r\n\r\n");

        assertEquals(List.of("SET", ""), decoder.readCommand());
    }

    @Test
    public void multiByteCharacters_lengthCountsBytes() throws Exception {
        RespDecoder decoder = decoderFor("*2\r\n$4\r\nECHO\r\n$2\r\n\u00e9\r\n");

        assertEquals(List.of("ECHO", "\u00e9"), decoder.readCommand());
    }

    @Test
    public void twoCommandsGluedTogether_areReadSeparately() throws Exception {
        RespDecoder decoder = decoderFor(
                "*2\r\n$3\r\nGET\r\n$1\r\na\r\n*2\r\n$3\r\nGET\r\n$1\r\nb\r\n");

        assertEquals(List.of("GET", "a"), decoder.readCommand());
        assertEquals(List.of("GET", "b"), decoder.readCommand());
        assertNull(decoder.readCommand());
    }

    @Test
    public void bytesArrivingOneAtATime_stillDecode() throws Exception {
        byte[] message = "*3\r\n$3\r\nSET\r\n$4\r\nname\r\n$7\r\nIshwari\r\n"
                .getBytes(StandardCharsets.UTF_8);
        RespDecoder decoder = new RespDecoder(oneByteAtATime(message));

        assertEquals(List.of("SET", "name", "Ishwari"), decoder.readCommand());
    }

    @Test
    public void inlineCommand_isParsed() throws Exception {
        RespDecoder decoder = decoderFor("SET name Ishwari\r\n");

        assertEquals(List.of("SET", "name", "Ishwari"), decoder.readCommand());
    }

    @Test
    public void inlineCommandWithBareNewline_isParsed() throws Exception {
        RespDecoder decoder = decoderFor("GET name\n");

        assertEquals(List.of("GET", "name"), decoder.readCommand());
    }

    @Test
    public void emptyArray_returnsEmptyList() throws Exception {
        assertEquals(List.of(), decoderFor("*0\r\n").readCommand());
    }

    @Test
    public void cleanDisconnect_returnsNull() throws Exception {
        assertNull(decoderFor("").readCommand());
    }

    @Test
    public void truncatedMessage_throws() {
        RespDecoder decoder = decoderFor("*3\r\n$3\r\nSE");

        assertThrows(ProtocolException.class, decoder::readCommand);
    }

    @Test
    public void wrongTypeInsideArray_throws() {
        RespDecoder decoder = decoderFor("*1\r\n:5\r\n");

        assertThrows(ProtocolException.class, decoder::readCommand);
    }

    @Test
    public void negativeBulkLength_throws() {
        RespDecoder decoder = decoderFor("*1\r\n$-1\r\n");

        assertThrows(ProtocolException.class, decoder::readCommand);
    }

    @Test
    public void oversizedBulkLength_throws() {
        RespDecoder decoder = decoderFor("*1\r\n$999999999\r\n");

        assertThrows(ProtocolException.class, decoder::readCommand);
    }

    @Test
    public void missingCrlfAfterBulk_throws() {
        RespDecoder decoder = decoderFor("*1\r\n$3\r\nabcXY");

        assertThrows(ProtocolException.class, decoder::readCommand);
    }

    @Test
    public void nonNumericLength_throws() {
        RespDecoder decoder = decoderFor("*abc\r\n");

        assertThrows(ProtocolException.class, decoder::readCommand);
    }

    @Test
    public void inlineUnbalancedQuote_throws() {
        RespDecoder decoder = decoderFor("SET name \"oops\r\n");

        assertThrows(ProtocolException.class, decoder::readCommand);
    }
}
