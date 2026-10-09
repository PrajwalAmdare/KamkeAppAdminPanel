package com.KAMKEAPP.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import org.junit.jupiter.api.Test;

class ServiceAboutValidatorTest {
    @Test
    void acceptsAboutTextUpTo200Words() {
        String about = String.join(" ", Collections.nCopies(200, "word"));

        assertTrue(ServiceAboutValidator.isWithinWordLimit(about));
    }

    @Test
    void rejectsAboutTextOver200Words() {
        String about = String.join(" ", Collections.nCopies(201, "word"));

        assertFalse(ServiceAboutValidator.isWithinWordLimit(about));
    }
}
