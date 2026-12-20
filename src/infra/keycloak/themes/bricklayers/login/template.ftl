<#macro registrationLayout bodyClass="" displayInfo=false displayMessage=true displayRequiredFields=false>
<#assign bkPage = pageId?keep_before(".ftl")>
<!DOCTYPE html>
<html class="${properties.kcHtmlClass!}" lang="${lang}"<#if realm.internationalizationEnabled> dir="${(locale.rtl)?then('rtl','ltr')}"</#if>>
<head>
    <meta charset="utf-8">
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
    <#if properties.meta?has_content>
        <#list properties.meta?split(' ') as meta>
            <meta name="${meta?split('==')[0]}" content="${meta?split('==')[1]}"/>
        </#list>
    </#if>
    <meta name="color-scheme" content="light dark">
    <title>${msg("loginTitle",(realm.displayName!'Bricklayers'))}</title>
    <link rel="icon" href="${url.resourcesPath}/img/favicon.ico" />
    <script>
        (function () {
            try {
                var t = localStorage.getItem("bk-theme");
                if (t === "light" || t === "dark") document.documentElement.setAttribute("data-theme", t);
            } catch (e) {}
            document.documentElement.classList.add("bk-js");
            try {
                if (!sessionStorage.getItem("bk-intro")) {
                    document.documentElement.classList.add("bk-intro");
                    sessionStorage.setItem("bk-intro", "1");
                }
            } catch (e) {
                document.documentElement.classList.add("bk-intro");
            }
        })();
    </script>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Big+Shoulders+Display:wght@700;800&family=IBM+Plex+Mono:wght@400;500;600&family=IBM+Plex+Sans:wght@400;500;600&display=swap" rel="stylesheet">
    <#if properties.styles?has_content>
        <#list properties.styles?split(' ') as style>
            <link href="${url.resourcesPath}/${style}" rel="stylesheet" />
        </#list>
    </#if>
    <script type="importmap">
        {
            "imports": {
                "rfc4648": "${url.resourcesCommonPath}/vendor/rfc4648/rfc4648.js"
            }
        }
    </script>
    <#if scripts??>
        <#list scripts as script>
            <script src="${script}" type="text/javascript"></script>
        </#list>
    </#if>
    <script type="module">
        import { startSessionPolling } from "${url.resourcesPath}/js/authChecker.js";
        startSessionPolling("${url.ssoLoginInOtherTabsUrl?no_esc}");
    </script>
    <script type="module">
        document.addEventListener("click", (event) => {
            const link = event.target.closest("a[data-once-link]");
            if (!link) {
                return;
            }
            if (link.getAttribute("aria-disabled") === "true") {
                event.preventDefault();
                return;
            }
            const { disabledClass } = link.dataset;
            if (disabledClass) {
                link.classList.add(...disabledClass.trim().split(/\s+/));
            }
            link.setAttribute("role", "link");
            link.setAttribute("aria-disabled", "true");
        });
    </script>
    <#if authenticationSession??>
        <script type="module">
            import { checkAuthSession } from "${url.resourcesPath}/js/authChecker.js";
            checkAuthSession("${authenticationSession.authSessionIdHash}");
        </script>
    </#if>
    <script src="${url.resourcesPath}/js/bricklayers.js" type="module"></script>
</head>

<body class="${properties.kcBodyClass!} ${bodyClass}" data-page-id="login-${pageId}">
<div class="bk-wall" aria-hidden="true"></div>
<div class="bk-page">
    <header class="bk-topbar">
        <a class="bk-brand" href="${(client.baseUrl)!'#'}" aria-label="Bricklayers">
            <svg class="bk-brand-mark" viewBox="0 0 56 56" width="36" height="36" aria-hidden="true">
                <rect x="4" y="44" width="22" height="11" rx="1.5" fill="#6FBFA4"/>
                <rect x="30" y="44" width="22" height="11" rx="1.5" fill="#4A9A80"/>
                <rect x="4" y="29.5" width="9" height="11" rx="1.5" fill="#4A9A80"/>
                <rect x="17" y="29.5" width="22" height="11" rx="1.5" fill="#6FBFA4"/>
                <rect x="43" y="29.5" width="9" height="11" rx="1.5" fill="#4A9A80"/>
                <rect x="4" y="15" width="22" height="11" rx="1.5" fill="#6FBFA4"/>
                <rect class="bk-mark-slot" x="31.1" y="16.1" width="19.8" height="8.8" rx="1" fill="none" stroke="#4A9A80" stroke-width="2.2" stroke-dasharray="3 2.2"/>
                <g class="bk-mark-drop"><rect x="30" y="1.7" width="22" height="11" rx="1.5" fill="#C65D3B" transform="rotate(-8 41 7.2)"/></g>
            </svg>
            <span class="bk-brand-word">Bricklayers</span>
        </a>
        <div class="bk-topbar-tools">
            <#if realm.internationalizationEnabled && locale.supported?size gt 1>
                <nav class="bk-lang" id="kc-locale" aria-label="${msg("languages")}">
                    <#list locale.supported as l>
                        <#assign tag = (l.languageTag)!"">
                        <#assign active = tag == (locale.currentLanguageTag)!"">
                        <a class="bk-lang-option<#if active> is-active</#if>" href="${l.url}" hreflang="${tag}" lang="${tag}"<#if active> aria-current="true"</#if> title="${l.label}">
                            <#if tag?starts_with("uk")>
                                <svg class="bk-flag" viewBox="0 0 21 14" aria-hidden="true"><rect width="21" height="7" fill="#0057B7"/><rect y="7" width="21" height="7" fill="#FFD700"/></svg>
                                <span>UKR</span>
                            <#elseif tag?starts_with("en")>
                                <svg class="bk-flag" viewBox="0 0 60 40" aria-hidden="true"><rect width="60" height="40" fill="#012169"/><path d="M0 0L60 40M60 0L0 40" stroke="#fff" stroke-width="8"/><path d="M0 0L60 40M60 0L0 40" stroke="#C8102E" stroke-width="3"/><path d="M30 0V40M0 20H60" stroke="#fff" stroke-width="12"/><path d="M30 0V40M0 20H60" stroke="#C8102E" stroke-width="7"/></svg>
                                <span>ENG</span>
                            <#else>
                                <span>${tag?upper_case}</span>
                            </#if>
                        </a>
                    </#list>
                </nav>
            </#if>
            <button type="button" class="bk-theme-toggle" data-theme-toggle aria-label="${msg("bkThemeToggle")}" title="${msg("bkThemeToggle")}">
                <svg class="bk-theme-sun" viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="4.5"/><path d="M12 2v2.5M12 19.5V22M2 12h2.5M19.5 12H22M4.9 4.9l1.8 1.8M17.3 17.3l1.8 1.8M4.9 19.1l1.8-1.8M17.3 6.7l1.8-1.8"/></svg>
                <svg class="bk-theme-moon" viewBox="0 0 24 24" aria-hidden="true"><path d="M20 14.5A8 8 0 1 1 9.5 4a6.5 6.5 0 0 0 10.5 10.5z"/></svg>
            </button>
        </div>
    </header>

    <main class="bk-main">
        <section class="bk-card bk-card--${bkPage}">
            <span class="bk-card-brick" aria-hidden="true"></span>
            <header class="bk-card-head">
                <p class="bk-eyebrow">
                    <#if bkPage == "login" || bkPage == "login-username" || bkPage == "login-password">${msg("bkEyebrowLogin")}
                    <#elseif bkPage == "register">${msg("bkEyebrowRegister")}
                    <#elseif bkPage == "login-reset-password" || bkPage == "login-update-password">${msg("bkEyebrowPassword")}
                    <#else>${msg("bkEyebrowAccount")}
                    </#if>
                </p>
                <#if !(auth?has_content && auth.showUsername() && !auth.showResetCredentials())>
                    <h1 class="bk-title" id="kc-page-title"><#nested "header"></h1>
                <#else>
                    <#nested "show-username">
                    <div id="kc-username" class="bk-username">
                        <span id="kc-attempted-username">${auth.attemptedUsername}</span>
                        <a id="reset-login" href="${url.loginRestartFlowUrl}" aria-label="${msg("restartLoginTooltip")}">${msg("restartLoginTooltip")}</a>
                    </div>
                </#if>
                <#if bkPage == "login">
                    <p class="bk-subtitle">${msg("bkLoginSubtitle")}</p>
                <#elseif bkPage == "register">
                    <p class="bk-subtitle">${msg("bkRegisterSubtitle")}</p>
                </#if>
            </header>

            <div id="kc-content" class="bk-content">
                <#if displayMessage && message?has_content && (message.type != 'warning' || !isAppInitiatedAction??)>
                    <div class="${properties.kcAlertClass!} bk-alert--${message.type}" role="alert">
                        <span class="bk-alert-icon" aria-hidden="true"></span>
                        <span class="${properties.kcAlertTitleClass!}">${kcSanitize(message.summary)?no_esc}</span>
                    </div>
                </#if>

                <#nested "form">

                <#if auth?has_content && auth.showTryAnotherWayLink()>
                    <form id="kc-select-try-another-way-form" action="${url.loginAction}" method="post">
                        <input type="hidden" name="tryAnotherWay" value="on"/>
                        <a href="#" id="try-another-way" class="bk-link"
                           onclick="document.forms['kc-select-try-another-way-form'].requestSubmit();return false;">${msg("doTryAnotherWay")}</a>
                    </form>
                </#if>

                <#nested "socialProviders">

                <#if displayInfo>
                    <div id="kc-info" class="${properties.kcSignUpClass!}">
                        <#nested "info">
                    </div>
                </#if>
            </div>
        </section>
    </main>

    <footer class="bk-footer">
        <span>&copy; ${.now?string("yyyy")} Bricklayers · ${msg("bkPrivacy")} · ${msg("bkTerms")} · ${msg("bkHelp")}</span>
        <span class="bk-footer-host">accounts.bricklayers.ua</span>
    </footer>
</div>
</body>
</html>
</#macro>
