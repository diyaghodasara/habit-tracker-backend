package com.example.habittracker.serializer;

import com.example.habittracker.service.EncryptionService;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Custom Jackson serializer for encrypting sensitive string fields.
 * Automatically encrypts fields marked with @Encrypted annotation.
 */
@Component
public class EncryptedStringSerializer extends JsonSerializer<String> {

    @Autowired
    private EncryptionService encryptionService;

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null) {
            gen.writeNull();
        } else {
            // Encrypt the value before serializing
            String encryptedValue = encryptionService.encrypt(value);
            gen.writeString(encryptedValue);
        }
    }
}
