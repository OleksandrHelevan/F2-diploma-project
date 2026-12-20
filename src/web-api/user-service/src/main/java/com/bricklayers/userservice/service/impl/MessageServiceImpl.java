package com.bricklayers.userservice.service.impl;

import com.bricklayers.userservice.i18n.I18nMessage;
import com.bricklayers.userservice.i18n.SupportedLocales;
import com.bricklayers.userservice.service.MessageService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.LocaleResolver;

import java.util.Locale;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  MessageServiceImpl
  @version  1.0.0
  @since 12.12.2026
*/
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final MessageSource messageSource;
    private final LocaleResolver localeResolver;

    @Override
    public Locale currentLocale() {
        Locale locale = LocaleContextHolder.getLocale();
        return SupportedLocales.ALL.stream()
                .filter(supported -> supported.getLanguage().equals(locale.getLanguage()))
                .findFirst()
                .orElse(SupportedLocales.DEFAULT);
    }

    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        return localeResolver.resolveLocale(request);
    }

    @Override
    public String get(String key, Object... args) {
        return get(currentLocale(), key, args);
    }

    @Override
    public String get(Locale locale, String key, Object... args) {
        if (key == null) {
            return null;
        }
        String message = messageSource.getMessage(key, args == null || args.length == 0 ? null : args, null, locale);
        return message != null ? message : key;
    }

    @Override
    public String get(I18nMessage message) {
        return get(currentLocale(), message);
    }

    @Override
    public String get(Locale locale, I18nMessage message) {
        return message == null ? null : get(locale, message.key(), message.argsArray());
    }
}
