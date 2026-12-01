package com.example.eshop.shared.cqrs;

import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Routes a Command to its single registered handler.
 * Decouples callers (controllers) from handler implementations.
 */
@Component
public class CommandBus {

    private final Map<Class<?>, CommandHandler<?>> handlers = new HashMap<>();

    public CommandBus(List<CommandHandler<?>> handlerList) {
        for (CommandHandler<?> handler : handlerList) {
            ResolvableType commandType = ResolvableType
                .forClass(handler.getClass())
                .as(CommandHandler.class)
                .getGeneric(0);
            if (commandType.resolve() != null) {
                handlers.put(commandType.resolve(), handler);
            }
        }
    }

    @SuppressWarnings("unchecked")
    public <C extends Command> void dispatch(C command) {
        CommandHandler<C> handler = (CommandHandler<C>) handlers.get(command.getClass());
        if (handler == null) {
            throw new IllegalStateException("No handler registered for command: " + command.getClass().getSimpleName());
        }
        handler.handle(command);
    }
}
