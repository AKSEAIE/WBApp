package com.example.tbd.utilities;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ValidationTest {

    @Test
    void priceValidation_acceptsPositiveMinimum() {
        assertThat(Validation.priceValidation(50.0, 200.0)).isTrue();
    }

    @Test
    void priceValidation_rejectsNegativeMinimum() {
        assertThat(Validation.priceValidation(-1.0, 200.0)).isFalse();
    }

    @Test
    void priceValidation_rejectsMinGreaterThanMax() {
        assertThat(Validation.priceValidation(300.0, 200.0)).isFalse();
    }

    @Test
    void priceValidation_rejectsMaxAboveCeiling() {
        assertThat(Validation.priceValidation(0.0, 10_000_001.0)).isFalse();
    }

    @Test
    void priceValidation_defaultsNullBounds() {
        assertThat(Validation.priceValidation(null, null)).isTrue();
    }

    @Test
    void nameValidation_acceptsSingleWord() {
        assertThat(Validation.nameValidation("John")).isTrue();
    }

    @Test
    void nameValidation_rejectsSpaces() {
        assertThat(Validation.nameValidation("John Smith")).isFalse();
    }

    @Test
    void fullNameValidation_acceptsMultiWordName() {
        assertThat(Validation.fullNameValidation("John Smith")).isTrue();
    }

    @Test
    void fullNameValidation_acceptsSingleWord() {
        assertThat(Validation.fullNameValidation("John")).isTrue();
    }

    @Test
    void fullNameValidation_rejectsDigits() {
        assertThat(Validation.fullNameValidation("John123")).isFalse();
    }

    @Test
    void objectTypeValidation_normalizesCase() {
        assertThat(Validation.objectTypeValidation("sale")).isEqualTo("SALE");
        assertThat(Validation.objectTypeValidation("Request")).isEqualTo("REQUEST");
    }

    @Test
    void objectTypeValidation_rejectsUnknownType() {
        assertThatThrownBy(() -> Validation.objectTypeValidation("AUCTION"))
                .isInstanceOf(RuntimeException.class);
    }
}
