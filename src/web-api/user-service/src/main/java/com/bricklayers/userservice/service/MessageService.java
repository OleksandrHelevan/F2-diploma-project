package com.bricklayers.userservice.service;

import com.bricklayers.userservice.i18n.I18nMessage;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Locale;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  MessageService
  @version  1.0.0
  @since 12.12.2026
*/
public interface MessageService {

    Locale currentLocale();

    Locale resolveLocale(HttpServletRequest request);

    String get(String key, Object... args);

    String get(Locale locale, String key, Object... args);

    String get(I18nMessage message);

    String get(Locale locale, I18nMessage message);
}
