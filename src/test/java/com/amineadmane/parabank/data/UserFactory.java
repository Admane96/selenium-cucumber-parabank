package com.amineadmane.parabank.data;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Builds unique test users so scenarios never depend on each other
 * and can run in parallel.
 */
public final class UserFactory {

    private static final AtomicInteger COUNTER = new AtomicInteger();
    private static final List<String> FIRST_NAMES = List.of("Lina", "Sara", "Yasmine", "Nora", "Ines", "Maya");
    private static final List<String> LAST_NAMES = List.of("Benali", "Martin", "Haddad", "Durand", "Mansouri");

    private UserFactory() {
    }

    public static User newUser() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        String suffix = Long.toString(System.currentTimeMillis(), 36) + COUNTER.incrementAndGet();
        return new User(
                FIRST_NAMES.get(random.nextInt(FIRST_NAMES.size())),
                LAST_NAMES.get(random.nextInt(LAST_NAMES.size())),
                random.nextInt(100, 999) + " Test Street",
                "Springfield",
                "IL",
                "62701",
                "555" + random.nextInt(1_000_000, 9_999_999),
                String.valueOf(random.nextInt(100_000_000, 999_999_999)),
                "qa" + suffix,
                "Passw0rd!");
    }
}
