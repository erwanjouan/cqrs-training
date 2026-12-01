package com.example.eshop.shared.cqrs;

import org.springframework.stereotype.Component;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Routes a Query to its registered handler and returns the result.
 * Uses reflection to map each query class to the correct handler at startup.
 */
@Component
public class QueryBus {

    private final Map<Class<?>, QueryHandler<?, ?>> handlers = new HashMap<>();

    public QueryBus(List<QueryHandler<?, ?>> handlerList) {
        for (QueryHandler<?, ?> handler : handlerList) {
            registerHandler(handler, handler.getClass());
        }
    }

    /** Walks the class hierarchy to find QueryHandler generic interface declarations. */
    private void registerHandler(QueryHandler<?, ?> handler, Class<?> clazz) {
        if (clazz == null || clazz == Object.class) return;

        for (Type genericInterface : clazz.getGenericInterfaces()) {
            if (genericInterface instanceof ParameterizedType pt
                    && pt.getRawType() == QueryHandler.class) {
                Class<?> queryType = (Class<?>) pt.getActualTypeArguments()[0];
                handlers.put(queryType, handler);
            }
        }
        registerHandler(handler, clazz.getSuperclass());
        for (Class<?> iface : clazz.getInterfaces()) {
            registerHandler(handler, iface);
        }
    }

    @SuppressWarnings("unchecked")
    public <Q extends Query<R>, R> R dispatch(Q query) {
        QueryHandler<Q, R> handler = (QueryHandler<Q, R>) handlers.get(query.getClass());
        if (handler == null) {
            throw new IllegalStateException("No handler registered for query: " + query.getClass().getSimpleName());
        }
        return handler.handle(query);
    }
}
