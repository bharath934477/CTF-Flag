import java.util.HashMap;
import java.util.Map;

public class Json {
    public static String obj(String... kv) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        for (int i = 0; i < kv.length; i += 2) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(escape(kv[i])).append("\":");
            sb.append("\"").append(escape(kv[i + 1])).append("\"");
        }
        sb.append("}");
        return sb.toString();
    }

    public static Map<String, String> parseSimple(String json) {
        Map<String, String> map = new HashMap<>();
        if (json == null) return map;
        String s = json.trim();
        if (!s.startsWith("{") || !s.endsWith("}")) return map;
        s = s.substring(1, s.length() - 1);
        // very naive parser: split by commas not inside quotes
        int i = 0;
        StringBuilder token = new StringBuilder();
        boolean inString = false;
        java.util.List<String> parts = new java.util.ArrayList<>();
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '\\') {
                if (i + 1 < s.length()) {
                    token.append(c).append(s.charAt(i + 1));
                    i += 2;
                    continue;
                }
            }
            if (c == '"') inString = !inString;
            if (c == ',' && !inString) {
                parts.add(token.toString());
                token.setLength(0);
            } else {
                token.append(c);
            }
            i++;
        }
        if (token.length() > 0) parts.add(token.toString());
        for (String part : parts) {
            String[] kv = part.split(":", 2);
            if (kv.length == 2) {
                String k = unquote(kv[0].trim());
                String v = unquote(kv[1].trim());
                map.put(k, v);
            }
        }
        return map;
    }

    static String unquote(String s) {
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"")) {
            s = s.substring(1, s.length() - 1);
        }
        return s.replace("\\\"", "\"").replace("\\\\", "\\");
    }

    static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
