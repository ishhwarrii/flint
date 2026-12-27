package com.ishhwarrii.flint.command;

import com.ishhwarrii.flint.protocol.RespValue;
import com.ishhwarrii.flint.storage.Database;

import java.util.List;

public class GetCommand implements Command {

    @Override
    public RespValue execute(Database database, List<String> args) {
        if (args.size() != 1) {
            return new RespValue.ErrorReply("ERR wrong number of arguments for 'GET' command");
        }
        String value = database.get(args.get(0));
        if (value == null) {
            return new RespValue.NullBulk();
        }
        return new RespValue.BulkString(value);
    }
}
