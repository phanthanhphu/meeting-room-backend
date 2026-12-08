package org.bsl.meetingroom.i18n;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;

/** Localize presentation only. Never translate identifiers, enum values or stored user content. */
public final class Messages {
    private Messages() {}
    private static final Properties VI = new Properties();
    private static final Pattern SLOT = Pattern.compile("\\{(\\d+)\\}");
    private record Template(Pattern pattern, List<String> indexes, String translation) {}
    private static final List<Template> TEMPLATES;
    static {
        try (InputStream stream = Messages.class.getResourceAsStream("/i18n/messages_vi.properties")) {
            if (stream == null) throw new IOException("Missing Vietnamese message catalog");
            VI.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
        } catch (IOException ex) { throw new ExceptionInInitializerError(ex); }
        TEMPLATES = VI.stringPropertyNames().stream().filter(k -> SLOT.matcher(k).find())
            .sorted(Comparator.<String>comparingInt(k -> SLOT.matcher(k).replaceAll("").length()).reversed().thenComparing(Comparator.naturalOrder()))
            .map(Messages::template).toList();
    }
    private static Template template(String key) {
        Matcher matcher = SLOT.matcher(key); StringBuilder pattern = new StringBuilder("^");
        List<String> indexes = new ArrayList<>(); int end = 0;
        while (matcher.find()) {
            pattern.append(Pattern.quote(key.substring(end, matcher.start()))).append("([\\s\\S]*?)");
            indexes.add(matcher.group(1)); end = matcher.end();
        }
        pattern.append(Pattern.quote(key.substring(end))).append("$");
        return new Template(Pattern.compile(pattern.toString()), List.copyOf(indexes), VI.getProperty(key));
    }
    public static boolean isVietnamese(Locale locale) { return locale != null && "vi".equalsIgnoreCase(locale.getLanguage()); }
    public static Locale negotiate(String header) {
        if (header == null || header.isBlank()) return Locale.ENGLISH;
        try {
            for (Locale.LanguageRange range : Locale.LanguageRange.parse(header)) {
                if (range.getWeight() <= 0) continue;
                String lang = range.getRange().split("-")[0];
                if (lang.equals("vi")) return Locale.forLanguageTag("vi");
                if (lang.equals("en") || lang.equals("*")) return Locale.ENGLISH;
            }
        } catch (IllegalArgumentException ignored) { }
        return Locale.ENGLISH;
    }
    public static String text(String english, Locale locale) {
        if (english == null || !isVietnamese(locale)) return english;
        String direct = VI.getProperty(english); if (direct != null) return direct;
        for (Template t : TEMPLATES) {
            Matcher m = t.pattern().matcher(english); if (!m.matches()) continue;
            return SLOT.matcher(t.translation()).replaceAll(slot -> {
                int i = t.indexes().indexOf(slot.group(1));
                return Matcher.quoteReplacement(i < 0 ? slot.group() : m.group(i+1));
            });
        }
        return english;
    }
    public static String field(String name, Locale locale) {
        if (!isVietnamese(locale) || name == null) return name;
        String exact = VI.getProperty("field." + name);
        if (exact != null) return exact;
        // Preserve array indexes and map paths while localizing known field names.
        return Pattern.compile("[A-Za-z][A-Za-z0-9_]*").matcher(name)
            .replaceAll(part -> Matcher.quoteReplacement(VI.getProperty("field." + part.group(), part.group())));
    }
    public static String error(String code, String english, Locale locale) {
        String result = text(english, locale);
        if (!isVietnamese(locale) || !Objects.equals(result, english)) return result;
        // Preserve technical diagnostics, but add readable context for errors produced by external systems.
        String prefix = switch (code == null ? "" : code) {
            case "SMTP_CONNECTION_FAILED" -> "Kết nối SMTP thất bại";
            case "DOMAIN_EMAIL_NOT_FOUND" -> "Không tìm thấy email Domain";
            case "DOMAIN_PROFILE_NOT_FOUND" -> "Không tìm thấy hồ sơ Domain";
            case "DOMAIN_ACCOUNT_DISABLED" -> "Tài khoản Domain bị vô hiệu hóa";
            case "DOMAIN_CONFIGURATION_ERROR" -> "Lỗi cấu hình Domain";
            default -> null;
        };
        return prefix == null ? result : prefix + (english == null || english.isBlank() ? "" : ": " + english);
    }
}
