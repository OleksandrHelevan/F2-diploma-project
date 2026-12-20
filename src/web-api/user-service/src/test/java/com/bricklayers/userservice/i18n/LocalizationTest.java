package com.bricklayers.userservice.i18n;

import com.bricklayers.userservice.config.LocalizationConfig;
import com.bricklayers.userservice.dto.RegisterUserRequest;
import com.bricklayers.userservice.exception.ErrorCode;
import com.bricklayers.userservice.exception.UserNotFoundException;
import com.bricklayers.userservice.model.Role;
import com.bricklayers.userservice.service.MessageService;
import com.bricklayers.userservice.service.impl.MessageServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  LocalizationTest
  @version  1.0.0
  @since 12.12.2026
*/
class LocalizationTest {

    private final LocalizationConfig config = new LocalizationConfig();
    private ResourceBundleMessageSource messageSource;
    private MessageService messages;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("i18n/messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setFallbackToSystemLocale(false);
        messages = new MessageServiceImpl(messageSource, config.localeResolver());
        validator = config.validator(messageSource);
        validator.afterPropertiesSet();
    }

    @AfterEach
    void tearDown() {
        validator.close();
        LocaleContextHolder.resetLocaleContext();
    }

    @ParameterizedTest
    @CsvSource({"uk, uk", "uk-UA, uk", "'uk-UA,uk;q=0.9,en;q=0.8', uk", "en, en", "en-US, en", "fr, en", "'', en"})
    void resolvesTheLocaleFromAcceptLanguage(String header, String expected) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (!header.isEmpty()) {
            request.addHeader("Accept-Language", header);
        }

        assertThat(messages.resolveLocale(request).getLanguage()).isEqualTo(expected);
    }

    @Test
    void bothCataloguesHaveTheSameKeys() throws IOException {
        assertThat(load("i18n/messages_uk.properties").stringPropertyNames())
                .isEqualTo(load("i18n/messages.properties").stringPropertyNames());
    }

    @Test
    void everyErrorCodeHasLocalizedTitleAndDetail() {
        for (ErrorCode code : ErrorCode.values()) {
            assertThat(messages.get(Locale.ENGLISH, code.titleKey())).isEqualTo(code.title());
            assertThat(messages.get(SupportedLocales.UKRAINIAN, code.titleKey())).isNotEqualTo(code.titleKey());
            assertThat(messages.get(SupportedLocales.UKRAINIAN, code.detailKey())).isNotEqualTo(code.detailKey());
        }
    }

    @Test
    void localizesBusinessExceptionDetails() {
        UUID id = UUID.randomUUID();
        UserNotFoundException e = new UserNotFoundException(id);

        assertThat(messages.get(Locale.ENGLISH, e.getMessageKey(), e.getMessageArgs()))
                .isEqualTo("User " + id + " not found");
        assertThat(messages.get(SupportedLocales.UKRAINIAN, e.getMessageKey(), e.getMessageArgs()))
                .isEqualTo("Користувача " + id + " не знайдено");
        assertThat(messages.get(SupportedLocales.UKRAINIAN, "error.registration.role-not-allowed", Role.SUPERADMIN))
                .isEqualTo("Роль SUPERADMIN не можна обрати під час реєстрації");
    }

    @Test
    void keepsLegacyTextThatIsNotAKey() {
        assertThat(messages.get(SupportedLocales.UKRAINIAN, I18nMessage.decode("Rolled back: Keycloak is down")))
                .isEqualTo("Rolled back: Keycloak is down");
    }

    @Test
    void encodedMessagesSurviveARoundTrip() {
        I18nMessage cause = I18nMessage.of("error.email.already-used", "bob@test.local");
        I18nMessage wrapped = I18nMessage.decode(I18nMessage.wrap("registration.failure.rolled-back", cause.encode()).encode());

        assertThat(wrapped.key()).isEqualTo("registration.failure.rolled-back");
        assertThat(wrapped.cause()).isEqualTo(cause);
    }

    @Test
    void validationMessagesFollowTheRequestLocale() {
        RegisterUserRequest request = new RegisterUserRequest("not-an-email", "short", " ", "Doe", "abc", null);

        LocaleContextHolder.setLocale(SupportedLocales.UKRAINIAN);
        Map<String, String> uk = violations(request);
        LocaleContextHolder.setLocale(Locale.ENGLISH);
        Map<String, String> en = violations(request);

        assertThat(uk).containsEntry("email", "має бути коректною адресою електронної пошти")
                .containsEntry("password", "довжина має бути від 8 до 128")
                .containsEntry("firstName", "не може бути порожнім")
                .containsEntry("role", "є обов'язковим")
                .hasEntrySatisfying("phoneNumber", message -> assertThat(message).startsWith("має бути коректним номером"));
        assertThat(en).containsEntry("email", "must be a well-formed email address")
                .containsEntry("password", "size must be between 8 and 128")
                .containsEntry("role", "must not be null")
                .hasEntrySatisfying("phoneNumber", message -> assertThat(message).startsWith("must be a valid phone number"));
    }

    private Map<String, String> violations(Object target) {
        return validator.validate(target).stream()
                .collect(Collectors.toMap(v -> v.getPropertyPath().toString(), v -> v.getMessage(), (a, b) -> a));
    }

    private static Properties load(String path) throws IOException {
        Properties properties = new Properties();
        try (InputStreamReader reader = new InputStreamReader(new ClassPathResource(path).getInputStream(), StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        return properties;
    }
}
