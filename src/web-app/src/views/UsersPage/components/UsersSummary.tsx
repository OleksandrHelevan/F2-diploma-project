import type { ReactNode } from "react";

import type { UserStats } from "~/api/users.types";
import type { AdminCopy } from "~/i18n/admin";

type UsersSummaryProps = {
  copy: AdminCopy["users"];
  stats: UserStats | undefined;
};

export function UsersSummary({ copy, stats }: UsersSummaryProps) {
  if (!stats) {
    return (
      <span className="flex flex-col gap-2 pt-1" aria-hidden="true">
        <span className="skeleton h-3.5 w-[420px] max-w-full rounded-sm" />
        <span className="skeleton h-3.5 w-[300px] max-w-full rounded-sm" />
      </span>
    );
  }

  const { text, highlights } = copy.summary({
    seen: stats.seenLast24Hours,
    locked: stats.locked,
    registering: stats.registrationsInProgress,
  });
  const parts: ReactNode[] = [];
  let rest = text;
  highlights.forEach((highlight, index) => {
    const at = rest.indexOf(highlight.value);
    if (at < 0) return;
    parts.push(rest.slice(0, at));
    parts.push(
      <strong
        key={index}
        className={
          highlight.tone === "clay"
            ? "text-clay-500 font-semibold"
            : "text-fg font-semibold"
        }
      >
        {highlight.value}
      </strong>,
    );
    rest = rest.slice(at + highlight.value.length);
  });
  parts.push(rest);

  return <p className="text-fg-muted max-w-[620px] text-base">{parts}</p>;
}
