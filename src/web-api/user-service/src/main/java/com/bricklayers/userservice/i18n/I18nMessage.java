package com.bricklayers.userservice.i18n;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  I18nMessage
  @version  1.0.0
  @since 12.12.2026
*/
public record I18nMessage(String key, List<String> args) {

    public static final String SEPARATOR = "\u001F";

    public I18nMessage {
        Objects.requireNonNull(key, "key");
        args = args == null ? List.of() : List.copyOf(args);
    }

    public static I18nMessage of(String key, Object... args) {
        return new I18nMessage(key, args == null ? List.of() : Arrays.stream(args).map(String::valueOf).toList());
    }

    public static I18nMessage wrap(String key, String encodedCause) {
        return new I18nMessage(key, encodedCause == null ? List.of() : List.of(encodedCause));
    }

    public static I18nMessage decode(String encoded) {
        if (encoded == null) {
            return null;
        }
        String[] parts = encoded.split(SEPARATOR, -1);
        return new I18nMessage(parts[0], Arrays.asList(parts).subList(1, parts.length));
    }

    public I18nMessage cause() {
        return args.isEmpty() ? null : decode(String.join(SEPARATOR, args));
    }

    public Object[] argsArray() {
        return args.toArray();
    }

    public String encode() {
        return args.isEmpty() ? key : key + SEPARATOR + String.join(SEPARATOR, args);
    }
}
