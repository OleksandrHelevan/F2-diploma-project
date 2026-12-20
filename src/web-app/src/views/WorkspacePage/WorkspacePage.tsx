import Link from "next/link";

import { AppShell } from "~/components/layout/AppShell";
import { adminCopy } from "~/i18n/admin";
import type { AppPageProps } from "~/server/app-session";

export default function WorkspacePage({ locale, viewer }: AppPageProps) {
  const copy = adminCopy[locale].users;

  return (
    <AppShell
      locale={locale}
      viewer={viewer}
      active="overview"
      title={copy.workspaceTitle}
    >
      <main className="mx-auto flex max-w-[1320px] flex-col gap-4 px-5 py-16 lg:px-10">
        <h1 className="font-display text-5xl leading-none font-extrabold uppercase sm:text-6xl">
          {copy.workspaceGreeting(viewer.name || viewer.email)}
        </h1>
        <p className="text-fg-muted max-w-xl text-base">{copy.workspaceText}</p>
        {viewer.roles.includes("SUPERADMIN") && (
          <Link
            href="/app/users"
            className="text-eyebrow mt-2 w-fit text-sm font-semibold hover:underline"
          >
            {copy.workspaceUsersLink}
          </Link>
        )}
      </main>
    </AppShell>
  );
}
