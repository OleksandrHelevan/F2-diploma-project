import Head from "next/head";
import Link from "next/link";
import { useRouter } from "next/router";
import { useState, type ReactNode } from "react";

import { Logo } from "~/components/brand/Logo";
import { LanguageSwitch } from "~/components/ui/LanguageSwitch";
import { ThemeToggle } from "~/components/ui/ThemeToggle";
import { adminCopy } from "~/i18n/admin";
import type { Locale } from "~/i18n/locale";
import { authClient } from "~/server/better-auth/client";
import type { SessionViewer } from "~/server/app-session";
import { BrickAvatar } from "~/views/UsersPage/components/BrickAvatar";

type Section = "overview" | "users";

type AppShellProps = {
  locale: Locale;
  viewer: SessionViewer;
  active: Section;
  title: string;
  children: ReactNode;
};

const NAV: Array<{ key: Section; href: string; superadmin: boolean }> = [
  { key: "overview", href: "/app", superadmin: false },
  { key: "users", href: "/app/users", superadmin: true },
];

export function AppShell({
  locale,
  viewer,
  active,
  title,
  children,
}: AppShellProps) {
  const router = useRouter();
  const copy = adminCopy[locale].shell;
  const [signingOut, setSigningOut] = useState(false);
  const superadmin = viewer.roles.includes("SUPERADMIN");
  const [firstName = "", ...rest] = viewer.name.split(" ");

  const hrefForLocale = (next: Locale) => {
    const [path = "", search = ""] = router.asPath.split("?");
    const params = new URLSearchParams(search);
    params.set("lang", next);
    return `${path}?${params.toString()}`;
  };

  const signOut = async () => {
    setSigningOut(true);
    const { data } = await authClient.signOut();
    const providerLogout = (data as { url?: string } | null)?.url;
    window.location.href = providerLogout ?? "/";
  };

  return (
    <>
      <Head>
        <title>{title}</title>
      </Head>
      <div lang={locale} className="bg-bg text-fg min-h-screen">
        <header className="border-line bg-surface sticky top-0 z-30 border-b">
          <div className="mx-auto flex h-[68px] max-w-[1320px] items-center justify-between gap-6 px-5 lg:px-10">
            <div className="flex items-center gap-10">
              <Logo href="/app" size={30} />
              <nav className="hidden items-center gap-7 md:flex">
                {NAV.filter((item) => !item.superadmin || superadmin).map(
                  (item) => {
                    const current = item.key === active;
                    return (
                      <Link
                        key={item.key}
                        href={item.href}
                        aria-current={current ? "page" : undefined}
                        className={`app-nav-link relative py-6 text-sm font-medium transition-colors ${
                          current ? "text-fg" : "text-fg-muted hover:text-fg"
                        }`}
                      >
                        {copy[item.key]}
                      </Link>
                    );
                  },
                )}
              </nav>
            </div>
            <div className="flex items-center gap-3">
              <div className="hidden lg:block">
                <LanguageSwitch
                  current={locale}
                  label={copy.language}
                  hrefFor={hrefForLocale}
                />
              </div>
              <ThemeToggle label={copy.theme} />
              <div className="border-line ml-1 hidden items-center gap-3 border-l pl-4 sm:flex">
                <div className="text-right leading-tight">
                  <p className="text-sm font-semibold">
                    {viewer.name || viewer.email}
                  </p>
                  <p className="text-fg-soft font-mono text-[11px]">
                    {viewer.email}
                  </p>
                </div>
                <BrickAvatar
                  firstName={firstName}
                  lastName={rest.join(" ") || null}
                  email={viewer.email}
                  roles={viewer.roles}
                />
              </div>
              <button
                type="button"
                onClick={signOut}
                disabled={signingOut}
                className="text-fg-muted hover:bg-surface-2 hover:text-fg focus-visible:outline-accent rounded-md px-3 py-2 text-sm font-medium focus-visible:outline-2 disabled:opacity-60"
              >
                {signingOut ? copy.signingOut : copy.signOut}
              </button>
            </div>
          </div>
          <nav className="border-line flex gap-6 border-t px-5 md:hidden">
            {NAV.filter((item) => !item.superadmin || superadmin).map(
              (item) => (
                <Link
                  key={item.key}
                  href={item.href}
                  aria-current={item.key === active ? "page" : undefined}
                  className={`app-nav-link relative py-3 text-sm font-medium ${
                    item.key === active ? "text-fg" : "text-fg-muted"
                  }`}
                >
                  {copy[item.key]}
                </Link>
              ),
            )}
          </nav>
        </header>
        {children}
      </div>
    </>
  );
}
