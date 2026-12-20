import { Logo } from "~/components/brand/Logo";
import { ButtonLink } from "~/components/ui/Button";
import { LanguageSwitch } from "~/components/ui/LanguageSwitch";
import { ThemeToggle } from "~/components/ui/ThemeToggle";
import type { LandingCopy } from "~/i18n/landing";
import type { Locale } from "~/i18n/locale";

type SiteHeaderProps = {
  copy: LandingCopy;
  locale: Locale;
  signedIn: boolean;
};

export function SiteHeader({ copy, locale, signedIn }: SiteHeaderProps) {
  return (
    <header className="site-header sticky top-0 z-30 border-b border-transparent">
      <div className="mx-auto flex h-[72px] max-w-[1240px] items-center justify-between gap-6 px-6 lg:px-10">
        <div className="flex items-center gap-10">
          <Logo />
          <nav className="text-fg-muted hidden items-center gap-7 text-sm font-medium md:flex">
            <a href="#how" className="nav-link hover:text-fg">
              {copy.nav.how}
            </a>
            <a href="#roles" className="nav-link hover:text-fg">
              {copy.nav.roles}
            </a>
          </nav>
        </div>
        <div className="flex items-center gap-2.5">
          <div className="hidden sm:block">
            <LanguageSwitch current={locale} label={copy.footer.languages} />
          </div>
          <ThemeToggle label={copy.footer.theme} />
          {signedIn ? (
            <ButtonLink href="/app">{copy.nav.openWorkspace}</ButtonLink>
          ) : (
            <ButtonLink href="/login">{copy.nav.signIn}</ButtonLink>
          )}
        </div>
      </div>
    </header>
  );
}
