package com.airtribe.meditrack.util;

import java.util.concurrent.atomic.AtomicInteger;

public class IdGenerator {

    public IdGenerator() {
    }

    private static  IdGenerator instance;
    private static final AtomicInteger counter =
            new AtomicInteger(100);

    private static synchronized IdGenerator getInstance() {
        if (instance == null) {
            instance = new IdGenerator();
        }
        return instance;
    }
    public static int generateId() {
        return counter.incrementAndGet();
    }
}
