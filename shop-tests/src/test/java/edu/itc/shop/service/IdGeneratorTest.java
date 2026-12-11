package edu.itc.shop.service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;

import static org.junit.jupiter.api.Assertions.assertTrue;

class IdGeneratorTest {

    private final IdGenerator generator = new IdGenerator();
    private static final Set<String> generatedIds = ConcurrentHashMap.newKeySet();

    @RepeatedTest(
        value = 200,
        name = "id {currentRepetition}/{totalRepetitions}"
    )
    void generatedIdsAreValidAndUnique(RepetitionInfo repetitionInfo) {
        String id = generator.nextOrderId();

        assertTrue(
            id.matches("ORD-[0-9A-Z]{8}"),
            "Invalid ID at repetition "
                + repetitionInfo.getCurrentRepetition()
                + ": " + id
        );

        assertTrue(
            generatedIds.add(id),
            "Duplicate ID at repetition "
                + repetitionInfo.getCurrentRepetition()
                + ": " + id
        );
    }
}
