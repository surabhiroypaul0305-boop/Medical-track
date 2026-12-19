package com.airtribe.meditrack.util;

import java.util.concurrent.atomic.AtomicInteger;

public class IdGenerator {

    private static IdGenerator instance;                 // stays null until first use (lazy)

    private final AtomicInteger counter = new AtomicInteger(100);

    private IdGenerator() {                              // nobody else can create one
    }

    public static synchronized IdGenerator getInstance() {
        if (instance == null) {
            instance = new IdGenerator();
        }
        return instance;
    }

    public int generateId() {
        return counter.incrementAndGet();
    }
}
