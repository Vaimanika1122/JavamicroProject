package com.playverse.web;

import java.util.*;
import java.util.regex.*;

/** Minimal JSON support. Requests are flat objects only; responses may be nested. */
public final class Json {
    private static final String STRING = "\"((?:[^\"\\\\\\x00-\\x1f]|\\\\[\"\\\\/])*+)\"";
    private static final Pattern PAIR = Pattern.compile(
            "\\s*" + STRING + "\\s*:\\s*(?:" + STRING + "|(-?(?:0|[1-9]\\d{0,8}))|(true|false|null))\\s*");

    private Json() { }

    public static Map<String, Object> parseObject(String text) {
        String s = text.strip();
        if (s.isEmpty()) return new HashMap<>();
        if (s.length() < 2 || !s.startsWith("{") || !s.endsWith("}")) throw invalid();
        String body = s.substring(1, s.length() - 1);
        Map<String, Object> result = new HashMap<>();
        if (body.isBlank()) return result;
        Matcher m = PAIR.matcher(body);
        int pos = 0;
        while (true) {
            if (!m.region(pos, body.length()).lookingAt()) throw invalid();
            Object value = m.group(2) != null ? unescape(m.group(2))
                    : m.group(3) != null ? Integer.valueOf(m.group(3))
                    : "null".equals(m.group(4)) ? null : Boolean.valueOf(m.group(4));
            result.put(unescape(m.group(1)), value);
            pos = m.end();
            if (pos == body.length()) return result;
            if (body.charAt(pos++) != ',') throw invalid();
        }
    }

    public static String write(Object v) {
        if (v == null) return "null";
        if (v instanceof Number || v instanceof Boolean) return v.toString();
        if (v instanceof Map<?, ?> map) {
            StringJoiner j = new StringJoiner(",", "{", "}");
            map.forEach((k, val) -> j.add(write(k.toString()) + ":" + write(val)));
            return j.toString();
        }
        if (v instanceof Collection<?> list) {
            StringJoiner j = new StringJoiner(",", "[", "]");
            list.forEach(item -> j.add(write(item)));
            return j.toString();
        }
        StringBuilder out = new StringBuilder("\"");
        for (char c : v.toString().toCharArray()) {
            if (c == '"' || c == '\\') out.append('\\').append(c);
            else if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
            else out.append(c);
        }
        return out.append('"').toString();
    }

    private static String unescape(String s) { return s.replaceAll("\\\\(.)", "$1"); }

    private static ApiException invalid() { return ApiException.badRequest("Invalid JSON body."); }
}
