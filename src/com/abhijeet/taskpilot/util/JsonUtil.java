package com.abhijeet.taskpilot.util;

import com.abhijeet.taskpilot.model.Task;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Minimal dependency-free JSON helper for TaskPilot.
 */
public final class JsonUtil {

    private JsonUtil() {}

    public static String escape(String value) {
        if (value == null) return "";
        StringBuilder sb = new StringBuilder(value.length() + 8);
        for (char c : value.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }

    public static String toJson(Task t) {
        return "{\"id\":" + t.id()
                + ",\"title\":\"" + escape(t.title()) + "\""
                + ",\"priority\":\"" + escape(t.priority()) + "\""
                + ",\"status\":\"" + escape(t.status()) + "\""
                + ",\"createdAt\":\"" + escape(t.createdAt()) + "\"}";
    }

    public static String toJson(List<Task> tasks) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < tasks.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(toJson(tasks.get(i)));
        }
        sb.append(']');
        return sb.toString();
    }

    public static Map<String, String> parseFlatObject(String body) {
        Map<String, String> map = new LinkedHashMap<>();
        if (body == null) return map;
        String trimmed = body.trim();
        if (trimmed.length() < 2 || !trimmed.startsWith("{") || !trimmed.endsWith("}")) {
            return map;
        }
        String inner = trimmed.substring(1, trimmed.length() - 1);
        int i = 0;
        while (i < inner.length()) {
            while (i < inner.length() && (Character.isWhitespace(inner.charAt(i)) || inner.charAt(i) == ',')) i++;
            if (i >= inner.length() || inner.charAt(i) != '"') break;
            ParseResult key = readString(inner, i);
            i = key.nextIndex;
            while (i < inner.length() && Character.isWhitespace(inner.charAt(i))) i++;
            if (i >= inner.length() || inner.charAt(i) != ':') break;
            i++;
            while (i < inner.length() && Character.isWhitespace(inner.charAt(i))) i++;
            if (i < inner.length() && inner.charAt(i) == '"') {
                ParseResult val = readString(inner, i);
                map.put(key.value, val.value);
                i = val.nextIndex;
            } else {
                int start = i;
                while (i < inner.length() && inner.charAt(i) != ',') i++;
                map.put(key.value, inner.substring(start, i).trim());
            }
        }
        return map;
    }

    private record ParseResult(String value, int nextIndex) {}

    private static ParseResult readString(String s, int startQuote) {
        StringBuilder sb = new StringBuilder();
        int i = startQuote + 1;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(i + 1);
                switch (next) {
                    case '"' -> sb.append('"');
                    case '\\' -> sb.append('\\');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    default -> sb.append(next);
                }
                i += 2;
            } else if (c == '"') {
                return new ParseResult(sb.toString(), i + 1);
            } else {
                sb.append(c);
                i++;
            }
        }
        return new ParseResult(sb.toString(), i);
    }
}
