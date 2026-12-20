import { LogoMark } from "~/components/brand/LogoMark";
import { LanguageSwitch } from "~/components/ui/LanguageSwitch";
import type { LandingCopy } from "~/i18n/landing";
import type { Locale } from "~/i18n/locale";

export function SiteFooter({
  copy,
  locale,
}: {
  copy: LandingCopy;
  locale: Locale;
}) {
  return (
    <footer className="border-line border-t">
      <div className="mx-auto flex max-w-[1240px] flex-col items-start justify-between gap-6 px-6 py-8 sm:flex-row sm:items-center lg:px-10">
        <p className="text-fg-soft flex items-center gap-3 font-mono text-xs">
          <LogoMark size={22} />© {new Date().getFullYear()}{" "}
          {copy.footer.rights}
        </p>
        <LanguageSwitch current={locale} label={copy.footer.languages} />
      </div>
    </footer>
  );
}
