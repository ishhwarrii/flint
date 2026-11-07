package com.ishhwarrii.flint.command;

import com.ishhwarrii.flint.protocol.RespValue;
import com.ishhwarrii.flint.storage.Database;

import java.util.List;

public interface Command {
    RespValue execute(Database database, List<String> args);
}
