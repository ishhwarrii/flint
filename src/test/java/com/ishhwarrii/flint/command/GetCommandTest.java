package com.ishhwarrii.flint.command;

import com.ishhwarrii.flint.protocol.RespValue;
import com.ishhwarrii.flint.storage.Database;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GetCommandTest {

    private final GetCommand command = new GetCommand();

    @Test
    public void execute_existingKey_returnsBulkString() {
        Database db = new Database();
        db.set("name", "Ishwari");

        assertEquals(new RespValue.BulkString("Ishwari"), command.execute(db, List.of("name")));
    }

    @Test
    public void execute_missingKey_returnsNullBulk() {
        Database db = new Database();

        assertEquals(new RespValue.NullBulk(), command.execute(db, List.of("doesNotExist")));
    }

    @Test
    public void execute_noArgs_returnsError() {
        Database db = new Database();

        assertEquals(new RespValue.ErrorReply("ERR wrong number of arguments for 'GET' command"),
                command.execute(db, List.of()));
    }
}
