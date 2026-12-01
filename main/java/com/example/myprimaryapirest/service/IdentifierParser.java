package com.example.myprimaryapirest.service;

import com.example.myprimaryapirest.exception.InvalidRequestException;

import java.util.UUID;

final class IdentifierParser {
    private IdentifierParser() {
    }

    static UUID parse(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            throw new InvalidRequestException("O identificador informado não é válido.");
        }
    }
}
