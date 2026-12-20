import Link from "next/link";

import { LOCALES, type Locale } from "~/i18n/locale";

import { Flag } from "./Flag";

const LABELS: Record<Locale, { short: string; name: string }> = {
  en: { short: "ENG", name: "English" },
  uk: { short: "UKR", name: "Українська" },
};

type LanguageSwitchProps = {
  current: Locale;
  label: string;
  hrefFor?: (locale: Locale) => string;
};

export function LanguageSwitch({
  current,
  label,
  hrefFor = (locale) => `?lang=${locale}`,
}: LanguageSwitchProps) {
  return (
    <nav
      aria-label={label}
      className="border-line bg-surface inline-flex gap-0.5 rounded-[9px] border p-[3px]"
    >
      {LOCALES.map((locale) => {
        const active = locale === current;
        return (
          <Link
            key={locale}
            href={hrefFor(locale)}
            hrefLang={locale}
            lang={locale}
            title={LABELS[locale].name}
            aria-current={active ? "true" : undefined}
            scroll={false}
            className={[
              "lang-option inline-flex items-center gap-[7px] rounded-md px-2.5 py-[7px] font-mono text-xs leading-none tracking-[0.04em] transition-colors",
              active
                ? "bg-accent text-on-accent font-semibold"
                : "text-fg-muted hover:text-fg font-medium",
            ].join(" ")}
          >
            <span className={active ? "" : "opacity-55 transition-opacity"}>
              <Flag locale={locale} />
            </span>
            <span>{LABELS[locale].short}</span>
          </Link>
        );
      })}
    </nav>
  );
}
