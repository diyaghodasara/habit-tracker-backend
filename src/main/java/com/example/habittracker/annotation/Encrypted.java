package com.example.habittracker.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark fields that should be encrypted in API responses.
 * Fields marked with this annotation will be automatically encrypted
 * when serializing to JSON and decrypted when deserializing from JSON.
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface Encrypted {
    
    /**
     * Whether to encrypt this field.
     * Default is true.
     */
    boolean value() default true;
}
