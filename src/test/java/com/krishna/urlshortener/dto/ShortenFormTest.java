package com.krishna.urlshortener.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShortenFormTest {
    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void acceptsHttpAndHttps() {
        assertTrue(valid("http://example.com"));
        assertTrue(valid("https://example.com/path?q=test"));
    }

    @Test
    void rejectsEmptyAndMissingValues() {
        assertFalse(valid(null));
        assertFalse(valid(""));
        assertFalse(valid("   "));
    }

    @Test
    void rejectsMissingOrUnsupportedSchemes() {
        assertFalse(valid("example.com"));
        assertFalse(valid("ftp://example.com"));
        assertFalse(valid("javascript:alert(1)"));
        assertFalse(valid("https://"));
    }

    private boolean valid(String url) {
        ShortenForm form = new ShortenForm();
        form.setOriginalUrl(url);
        return validator.validate(form).isEmpty();
    }
}
