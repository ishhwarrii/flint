package com.ishhwarrii.flint.command;

import com.ishhwarrii.flint.protocol.CommandParser;
import com.ishhwarrii.flint.protocol.RespValue;

import java.util.List;

public class RequestHandler {

    private final CommandDispatcher dispatcher;

    public RequestHandler(CommandDispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    public RespValue handle(String line) {
        List<String> tokens;
        try {
            tokens = CommandParser.parse(line);
        } catch (IllegalArgumentException e) {
            return new RespValue.ErrorReply("ERR " + e.getMessage());
        }
        return handle(tokens);
    }

    public RespValue handle(List<String> tokens) {
        if (tokens.isEmpty()) {
            return new RespValue.ErrorReply("ERR empty command");
        }

        String commandName = tokens.get(0);
        List<String> args = tokens.subList(1, tokens.size());
        return dispatcher.dispatch(commandName, args);
    }
}
