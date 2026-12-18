package ac.oomph.boarium.client;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads JSON the way gophertunnel reads a pack's manifest.json, with jsonc.UnmarshalLenient: it also takes comments that start with //, # or /*, a comma before a closing bracket, and text after the first value.
 * Objects come out as Maps, arrays as Lists, numbers as BigDecimals, and null as null.
 */
final class LenientJson {
    private static final int MAX_DEPTH = 1000;

    private final String text;
    private int at, depth;

    private LenientJson(String text) {
        this.text = text;
    }

    /**
     * @throws IllegalArgumentException if the text does not start with a JSON value
     */
    static Object parse(String text) {
        LenientJson json = new LenientJson(text);
        // Go's JSON reader turns a byte order mark away, but packs saved by Windows editors often start with one.
        if (text.startsWith("\uFEFF")) {
            json.at = 1;
        }
        return json.value();
    }

    private Object value() {
        // A limit, so a deep manifest gives an error that names the pack and not a stack overflow.
        if (++this.depth > MAX_DEPTH) {
            throw this.error("nested deeper than " + MAX_DEPTH);
        }
        char next = this.next();
        this.at++;
        Object value = switch (next) {
            case '{' -> this.object();
            case '[' -> this.array();
            case '"' -> this.string();
            default -> {
                this.at--;
                yield this.literal();
            }
        };
        this.depth--;
        return value;
    }

    private Map<String, Object> object() {
        Map<String, Object> object = new LinkedHashMap<>();
        while (!this.close('}')) {
            if (this.next() != '"') {
                throw this.error("expected a key in quotes");
            }
            this.at++;
            String key = this.string();
            if (this.next() != ':') {
                throw this.error("expected : after the key \"" + key + "\"");
            }
            this.at++;
            Object value = this.value();
            // A key set twice keeps the last value, as in Go, and moves to the end, so a lookup that ignores case finds the last of its spellings.
            object.remove(key);
            object.put(key, value);
            this.comma('}');
        }
        return object;
    }

    private List<Object> array() {
        List<Object> array = new ArrayList<>();
        while (!this.close(']')) {
            array.add(this.value());
            this.comma(']');
        }
        return array;
    }

    // Whether the next character closes the object or array, which it then reads.
    private boolean close(char bracket) {
        if (this.next() != bracket) {
            return false;
        }
        this.at++;
        return true;
    }

    // After a value comes a comma, which may also come right before the closing bracket, or the closing bracket.
    private void comma(char bracket) {
        char next = this.next();
        if (next == ',') {
            this.at++;
        } else if (next != bracket) {
            throw this.error("expected , or " + bracket);
        }
    }

    // Called after the opening quote. Control characters are kept as they are, where Go's reader turns them away.
    private String string() {
        StringBuilder string = new StringBuilder();
        while (true) {
            if (this.at >= this.text.length()) {
                throw this.error("the text ends inside a string");
            }
            char c = this.text.charAt(this.at++);
            if (c == '"') {
                return string.toString();
            }
            if (c != '\\') {
                string.append(c);
                continue;
            }
            if (this.at >= this.text.length()) {
                throw this.error("the text ends inside a string");
            }
            char escaped = this.text.charAt(this.at++);
            switch (escaped) {
                case '"', '\\', '/' -> string.append(escaped);
                case 'b' -> string.append('\b');
                case 'f' -> string.append('\f');
                case 'n' -> string.append('\n');
                case 'r' -> string.append('\r');
                case 't' -> string.append('\t');
                case 'u' -> {
                    if (this.at + 4 > this.text.length()) {
                        throw this.error("the text ends inside a \\u escape");
                    }
                    try {
                        string.append((char) Integer.parseInt(this.text, this.at, this.at + 4, 16));
                    } catch (NumberFormatException e) {
                        throw this.error("bad \\u escape");
                    }
                    this.at += 4;
                }
                default -> throw this.error("bad escape \\" + escaped);
            }
        }
    }

    private Object literal() {
        int start = this.at;
        while (this.at < this.text.length() && "{}[]\",:/# \t\r\n".indexOf(this.text.charAt(this.at)) < 0) {
            this.at++;
        }
        String word = this.text.substring(start, this.at);
        switch (word) {
            case "true":
                return true;
            case "false":
                return false;
            case "null":
                return null;
            default:
                // BigDecimal also takes forms JSON does not, such as +1 and .5.
                if (word.matches("-?(0|[1-9][0-9]*)(\\.[0-9]+)?([eE][+-]?[0-9]+)?")) {
                    return new BigDecimal(word);
                }
                this.at = start;
                throw this.error(word.isEmpty() ? "expected a value" : "expected a value, got " + word);
        }
    }

    // The next character that is not white space or in a comment, which it does not read.
    private char next() {
        while (this.at < this.text.length()) {
            char c = this.text.charAt(this.at);
            if (c == ' ' || c == '\t' || c == '\r' || c == '\n') {
                this.at++;
            } else if (c == '#' || this.text.startsWith("//", this.at)) {
                int end = this.text.indexOf('\n', this.at);
                this.at = end < 0 ? this.text.length() : end + 1;
            } else if (this.text.startsWith("/*", this.at)) {
                int end = this.text.indexOf("*/", this.at + 2);
                if (end < 0) {
                    throw this.error("a /* comment is not closed");
                }
                this.at = end + 2;
            } else {
                return c;
            }
        }
        throw this.error("the text ends too soon");
    }

    private IllegalArgumentException error(String reason) {
        int line = 1;
        for (int i = 0; i < Math.min(this.at, this.text.length()); i++) {
            if (this.text.charAt(i) == '\n') {
                line++;
            }
        }
        return new IllegalArgumentException(reason + " on line " + line);
    }
}
