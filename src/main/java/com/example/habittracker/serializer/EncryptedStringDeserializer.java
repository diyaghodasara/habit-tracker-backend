package com.example.habittracker.serializer;

import com.example.habittracker.service.EncryptionService;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Custom Jackson deserializer for decrypting sensitive string fields.
 * Automatically decrypts fields marked with @Encrypted annotation.
 */
@Component
public class EncryptedStringDeserializer extends JsonDeserializer<String> {

    @Autowired
    private EncryptionService encryptionService;

    @Override
    public String deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String value = p.getValueAsString();
        if (value == null || value.isEmpty()) {
            return value;
        }
        
        // Check if the value is encrypted
        if (encryptionService.isEncrypted(value)) {
            // Decrypt the value
            return encryptionService.decrypt(value);
        } else {
            // Value is not encrypted, return as is
            return value;
        }
    }
}
