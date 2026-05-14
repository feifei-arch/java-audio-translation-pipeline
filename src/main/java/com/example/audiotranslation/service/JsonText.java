package com.example.audiotranslation.service;

final class JsonText {
    private JsonText() {
    }

    static String escape(String value) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            switch (current) {
                case '\\' -> builder.append("\\\\");
                case '"' -> builder.append("\\\"");
                case '\n' -> builder.append("\\n");
                case '\r' -> builder.append("\\r");
                case '\t' -> builder.append("\\t");
                default -> builder.append(current);
            }
        }
        return builder.toString();
    }

    static String extractStringField(String json, String fieldName) {
        String pattern = "\"" + fieldName + "\"";
        int fieldIndex = json.indexOf(pattern);
        if (fieldIndex < 0) {
            throw new IllegalArgumentException("Field not found in JSON response: " + fieldName);
        }
        int colonIndex = json.indexOf(':', fieldIndex + pattern.length());
        int startQuote = json.indexOf('"', colonIndex + 1);
        if (colonIndex < 0 || startQuote < 0) {
            throw new IllegalArgumentException("String field is malformed in JSON response: " + fieldName);
        }
        StringBuilder builder = new StringBuilder();
        boolean escaping = false;
        for (int i = startQuote + 1; i < json.length(); i++) {
            char current = json.charAt(i);
            if (escaping) {
                builder.append(switch (current) {
                    case 'n' -> '\n';
                    case 'r' -> '\r';
                    case 't' -> '\t';
                    case '"' -> '"';
                    case '\\' -> '\\';
                    default -> current;
                });
                escaping = false;
            } else if (current == '\\') {
                escaping = true;
            } else if (current == '"') {
                return builder.toString();
            } else {
                builder.append(current);
            }
        }
        throw new IllegalArgumentException("String field is not closed in JSON response: " + fieldName);
    }

    static String extractFirstStringField(String json, String... fieldNames) {
        IllegalArgumentException lastException = null;
        for (String fieldName : fieldNames) {
            try {
                return extractStringField(json, fieldName);
            } catch (IllegalArgumentException exception) {
                lastException = exception;
            }
        }
        throw new IllegalArgumentException("No supported string field found in JSON response: " + String.join(", ", fieldNames), lastException);
    }
}
