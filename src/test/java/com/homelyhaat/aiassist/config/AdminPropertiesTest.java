package com.homelyhaat.aiassist.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class AdminPropertiesTest {

    @Test
    void matchesConfiguredDigitsOnlyPhone() {
        AdminProperties props = new AdminProperties();
        props.setPhoneNumbers(List.of("919980767351"));
        assertThat(props.isAdminByPhone("91", "9980767351")).isTrue();
        assertThat(props.isAdminByPhone("+91", "99807-67351")).isTrue();
        assertThat(props.isAdminByPhone("91", "9999999999")).isFalse();
    }
}
