package com.ishhwarrii.flint.command;

import com.ishhwarrii.flint.protocol.RespValue;
import com.ishhwarrii.flint.storage.Database;

import java.util.List;

public class ExistsCommand implements Command {

    @Override
    public RespValue execute(Database database, List<String> args) {
        if (args.size() != 1) {
            return new RespValue.ErrorReply("ERR wrong number of arguments for 'EXISTS' command");
        }
        return new RespValue.IntegerReply(database.exists(args.get(0)) ? 1 : 0);
    }
}
