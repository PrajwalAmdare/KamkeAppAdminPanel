package com.KAMKEAPP.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UserTest {

    @Test
    void enabledDefaultsToTrue() {
        assertTrue(new User().isEnabled());
    }

    @Test
    void nullEnabledIsTreatedAsDisabled() {
        User user = new User();
        user.setEnabled(null);

        assertFalse(user.isEnabled());
    }
}
