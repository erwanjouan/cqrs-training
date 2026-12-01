package com.example.eshop.shared.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base class for every DDD Aggregate Root.
 *
 * An Aggregate is a cluster of objects (entities + value objects) with a single
 * transactional boundary. Only the Root is reachable from outside; invariants are
 * enforced here before any state change is committed.
 *
 * Domain events accumulated here are published by the command handler AFTER the
 * aggregate is persisted, so projections (read models) stay consistent.
 */
public abstract class AggregateRoot {

    private final List<DomainEvent> domainEvents = new ArrayList<>();

    protected void registerEvent(DomainEvent event) {
        domainEvents.add(event);
    }

    /** Drains the event list; called once by the command handler after save. */
    public List<DomainEvent> pullDomainEvents() {
        List<DomainEvent> snapshot = Collections.unmodifiableList(new ArrayList<>(domainEvents));
        domainEvents.clear();
        return snapshot;
    }
}
