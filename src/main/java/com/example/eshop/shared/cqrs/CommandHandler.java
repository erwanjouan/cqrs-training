package com.example.eshop.shared.cqrs;

public interface CommandHandler<C extends Command> {
    void handle(C command);
}
