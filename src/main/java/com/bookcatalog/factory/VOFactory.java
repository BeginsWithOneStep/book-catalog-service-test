package com.bookcatalog.factory;

public interface VOFactory<E, V> {
    V createFromEntity(E entity);
}
