<#import "template.ftl" as layout>
<#import "user-profile-commons.ftl" as userProfileCommons>
<#import "register-commons.ftl" as registerCommons>
<@layout.registrationLayout displayMessage=messagesPerField.exists('global') displayRequiredFields=false; section>
    <#if section = "header">
        <#if messageHeader??>
            ${kcSanitize(msg("${messageHeader}"))?no_esc}
        <#else>
            ${msg("registerTitle")}
        </#if>
    <#elseif section = "form">
        <form id="kc-register-form" class="bk-form bk-form-register" action="${url.registrationAction}" method="post" novalidate>

            <@userProfileCommons.userProfileFormFields; callback, attribute>
                <#if callback = "afterField">
                    <#if passwordRequired?? && (attribute.name == 'username' || (attribute.name == 'email' && realm.registrationEmailAsUsername))>
                        <div class="bk-field bk-field-password<#if messagesPerField.existsError('password')> bk-field-error</#if>">
                            <div class="bk-label-row">
                                <label for="password" class="bk-label">${msg("password")}</label>
                            </div>
                            <div class="bk-input-group" dir="ltr">
                                <input type="password" id="password" class="bk-input" name="password"
                                       autocomplete="new-password" data-strength-source
                                       aria-invalid="<#if messagesPerField.existsError('password','password-confirm')>true</#if>"/>
                                <button class="bk-eye" type="button" aria-label="${msg('showPassword')}"
                                        aria-controls="password" data-password-toggle
                                        data-icon-show="${properties.kcFormPasswordVisibilityIconShow!}" data-icon-hide="${properties.kcFormPasswordVisibilityIconHide!}"
                                        data-label-show="${msg('showPassword')}" data-label-hide="${msg('hidePassword')}">
                                    <i class="${properties.kcFormPasswordVisibilityIconShow!}" aria-hidden="true"></i>
                                </button>
                            </div>
                            <div class="bk-strength" data-strength
                                 data-label-0="${msg("bkStrengthEmpty")}"
                                 data-label-1="${msg("bkStrengthWeak")}"
                                 data-label-2="${msg("bkStrengthFair")}"
                                 data-label-3="${msg("bkStrengthGood")}"
                                 data-label-4="${msg("bkStrengthStrong")}">
                                <span class="bk-strength-bars" aria-hidden="true"><i></i><i></i><i></i><i></i></span>
                                <span class="bk-strength-label" aria-live="polite">${msg("bkStrengthEmpty")}</span>
                            </div>
                            <#if messagesPerField.existsError('password')>
                                <span id="input-error-password" class="bk-error" aria-live="polite">${kcSanitize(messagesPerField.get('password'))?no_esc}</span>
                            </#if>
                        </div>

                        <div class="bk-field bk-field-password-confirm<#if messagesPerField.existsError('password-confirm')> bk-field-error</#if>">
                            <div class="bk-label-row">
                                <label for="password-confirm" class="bk-label">${msg("passwordConfirm")}</label>
                            </div>
                            <div class="bk-input-group" dir="ltr">
                                <input type="password" id="password-confirm" class="bk-input" name="password-confirm" autocomplete="new-password"
                                       aria-invalid="<#if messagesPerField.existsError('password-confirm')>true</#if>"/>
                                <button class="bk-eye" type="button" aria-label="${msg('showPassword')}"
                                        aria-controls="password-confirm" data-password-toggle
                                        data-icon-show="${properties.kcFormPasswordVisibilityIconShow!}" data-icon-hide="${properties.kcFormPasswordVisibilityIconHide!}"
                                        data-label-show="${msg('showPassword')}" data-label-hide="${msg('hidePassword')}">
                                    <i class="${properties.kcFormPasswordVisibilityIconShow!}" aria-hidden="true"></i>
                                </button>
                            </div>
                            <#if messagesPerField.existsError('password-confirm')>
                                <span id="input-error-password-confirm" class="bk-error" aria-live="polite">${kcSanitize(messagesPerField.get('password-confirm'))?no_esc}</span>
                            </#if>
                        </div>
                    </#if>
                </#if>
            </@userProfileCommons.userProfileFormFields>

            <@registerCommons.termsAcceptance/>

            <#if recaptchaRequired?? && (recaptchaVisible!false)>
                <div class="bk-field bk-field-full">
                    <div class="g-recaptcha" data-size="compact" data-sitekey="${recaptchaSiteKey}" data-action="${recaptchaAction}"></div>
                </div>
            </#if>

            <div id="kc-form-buttons" class="bk-actions">
                <#if recaptchaRequired?? && !(recaptchaVisible!false)>
                    <script>
                        function onSubmitRecaptcha(token) {
                            document.getElementById("kc-register-form").requestSubmit();
                        }
                    </script>
                    <button class="bk-btn bk-btn-primary bk-btn-block bk-btn-lg g-recaptcha"
                            data-sitekey="${recaptchaSiteKey}" data-callback="onSubmitRecaptcha" data-action="${recaptchaAction}" type="submit">${msg("bkCreateAccount")}</button>
                <#else>
                    <button class="bk-btn bk-btn-primary bk-btn-block bk-btn-lg" type="submit">${msg("bkCreateAccount")}</button>
                </#if>
            </div>
        </form>
        <p class="bk-switch">${msg("bkHaveAccount")} <a class="bk-link" href="${url.loginUrl}">${msg("bkSignInLink")}</a></p>
        <script type="module" src="${url.resourcesPath}/js/passwordVisibility.js"></script>
    </#if>
</@layout.registrationLayout>
