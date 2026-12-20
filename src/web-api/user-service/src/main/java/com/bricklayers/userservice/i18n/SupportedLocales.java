package com.bricklayers.userservice.i18n;

import java.util.List;
import java.util.Locale;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  SupportedLocales
  @version  1.0.0
  @since 12.12.2026
*/
public final class SupportedLocales {

    public static final Locale ENGLISH = Locale.ENGLISH;
    public static final Locale UKRAINIAN = Locale.of("uk");
    public static final Locale DEFAULT = ENGLISH;
    public static final List<Locale> ALL = List.of(ENGLISH, UKRAINIAN);

    private SupportedLocales() {
    }

    public static List<String> languageTags() {
        return ALL.stream().map(Locale::toLanguageTag).toList();
    }
}
