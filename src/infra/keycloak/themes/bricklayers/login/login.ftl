<#import "template.ftl" as layout>
<#import "passkeys.ftl" as passkeys>
<@layout.registrationLayout displayMessage=!messagesPerField.existsError('username','password') displayInfo=realm.password && realm.registrationAllowed && !registrationDisabled??; section>
    <#if section = "header">
        ${msg("loginAccountTitle")}
    <#elseif section = "form">
        <#if realm.password>
            <form id="kc-form-login" class="bk-form" onsubmit="login.disabled = true; return true;" action="${url.loginAction}" method="post" novalidate>
                <#if !usernameHidden??>
                    <div class="bk-field<#if messagesPerField.existsError('username','password')> bk-field-error</#if>">
                        <label for="username" class="bk-label"><#if !realm.loginWithEmailAllowed>${msg("username")}<#elseif !realm.registrationEmailAsUsername>${msg("usernameOrEmail")}<#else>${msg("bkWorkEmail")}</#if></label>
                        <input tabindex="2" id="username" class="bk-input" name="username" value="${(login.username!'')}" type="text"
                               placeholder="${msg("bkEmailPlaceholder")}"
                               autofocus autocomplete="${(enableWebAuthnConditionalUI?has_content)?then('username webauthn', 'username')}"
                               aria-invalid="<#if messagesPerField.existsError('username','password')>true</#if>"
                               dir="ltr"/>
                        <#if messagesPerField.existsError('username','password')>
                            <span id="input-error" class="bk-error" aria-live="polite">${kcSanitize(messagesPerField.getFirstError('username','password'))?no_esc}</span>
                        </#if>
                    </div>
                </#if>

                <div class="bk-field<#if messagesPerField.existsError('username','password')> bk-field-error</#if>">
                    <div class="bk-label-row">
                        <label for="password" class="bk-label">${msg("password")}</label>
                        <#if realm.resetPasswordAllowed>
                            <a tabindex="6" class="bk-link bk-link-sm" href="${url.loginResetCredentialsUrl}">${msg("doForgotPassword")}</a>
                        </#if>
                    </div>
                    <div class="bk-input-group" dir="ltr">
                        <input tabindex="3" id="password" class="bk-input" name="password" type="password" autocomplete="current-password"
                               placeholder="••••••••"
                               aria-invalid="<#if messagesPerField.existsError('username','password')>true</#if>"/>
                        <button class="bk-eye" type="button" aria-label="${msg("showPassword")}"
                                aria-controls="password" data-password-toggle tabindex="4"
                                data-icon-show="${properties.kcFormPasswordVisibilityIconShow!}" data-icon-hide="${properties.kcFormPasswordVisibilityIconHide!}"
                                data-label-show="${msg('showPassword')}" data-label-hide="${msg('hidePassword')}">
                            <i class="${properties.kcFormPasswordVisibilityIconShow!}" aria-hidden="true"></i>
                        </button>
                    </div>
                    <#if usernameHidden?? && messagesPerField.existsError('username','password')>
                        <span id="input-error" class="bk-error" aria-live="polite">${kcSanitize(messagesPerField.getFirstError('username','password'))?no_esc}</span>
                    </#if>
                </div>

                <#if realm.rememberMe && !usernameHidden??>
                    <label class="bk-check">
                        <input tabindex="5" id="rememberMe" name="rememberMe" type="checkbox" class="bk-checkbox"<#if login.rememberMe??> checked</#if>>
                        <span>${msg("rememberMe")}</span>
                    </label>
                </#if>

                <div id="kc-form-buttons" class="bk-actions">
                    <input type="hidden" id="id-hidden-input" name="credentialId" <#if auth.selectedCredential?has_content>value="${auth.selectedCredential}"</#if>/>
                    <button tabindex="7" class="bk-btn bk-btn-primary bk-btn-block bk-btn-lg" name="login" id="kc-login" type="submit">${msg("doLogIn")}</button>
                </div>
            </form>
        </#if>
        <@passkeys.conditionalUIData />
        <script type="module" src="${url.resourcesPath}/js/passwordVisibility.js"></script>
    <#elseif section = "info">
        <#if realm.password && realm.registrationAllowed && !registrationDisabled??>
            <p id="kc-registration" class="bk-switch">
                ${msg("bkNoAccount")} <a tabindex="8" class="bk-link" href="${url.registrationUrl}">${msg("bkCreateAccountLink")}</a>
            </p>
        </#if>
    <#elseif section = "socialProviders">
        <#if realm.password && social?? && social.providers?has_content>
            <div id="kc-social-providers" class="bk-social">
                <div class="bk-divider"><span>${msg("bkOr")}</span></div>
                <ul class="bk-social-list">
                    <#list social.providers as p>
                        <li>
                            <a data-once-link data-disabled-class="bk-disabled" id="social-${p.alias}"
                               class="bk-btn bk-btn-secondary bk-btn-block" href="${p.loginUrl}">
                                <span>${msg("bkContinueWith", p.displayName!'')}</span>
                            </a>
                        </li>
                    </#list>
                </ul>
            </div>
        </#if>
    </#if>
</@layout.registrationLayout>
