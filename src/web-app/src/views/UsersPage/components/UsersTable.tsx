import type { UserDto } from "~/api/users.types";
import type { AdminCopy } from "~/i18n/admin";
import type { Locale } from "~/i18n/locale";

import { BrickAvatar } from "./BrickAvatar";
import { StatusMark } from "./StatusMark";
import { fullName, relativeTime, shortDate } from "./format";
import { ROLE_BG, WALL_ROLES } from "./roles";

type UsersTableProps = {
  users: UserDto[];
  locale: Locale;
  copy: AdminCopy["users"];
  roleLabels: AdminCopy["roles"];
  viewerEmail: string;
  selectedId: string | null;
  unlockingId: string | null;
  onOpen: (id: string) => void;
  onUnlock: (user: UserDto) => void;
};

const statusOf = (user: UserDto) =>
  user.locked ? "locked" : user.lastSeenAt ? "active" : "neverSeen";

export function UsersTable({
  users,
  locale,
  copy,
  roleLabels,
  viewerEmail,
  selectedId,
  unlockingId,
  onOpen,
  onUnlock,
}: UsersTableProps) {
  return (
    <div className="overflow-x-auto">
      <table className="w-full min-w-[980px] border-collapse text-left">
        <thead>
          <tr className="text-fg-soft font-mono text-[11px] tracking-[0.1em] uppercase">
            <th className="py-3 pr-4 pl-6 font-medium">
              {copy.columns.person}
            </th>
            <th className="px-4 py-3 font-medium">{copy.columns.roles}</th>
            <th className="px-4 py-3 font-medium">{copy.columns.phone}</th>
            <th className="px-4 py-3 font-medium">{copy.columns.status}</th>
            <th className="px-4 py-3 font-medium">{copy.columns.lastSeen}</th>
            <th className="px-4 py-3 font-medium">{copy.columns.joined}</th>
            <th className="w-[120px] py-3 pr-6 pl-4" />
          </tr>
        </thead>
        <tbody>
          {users.map((user) => {
            const status = statusOf(user);
            const self = user.email.toLowerCase() === viewerEmail.toLowerCase();
            const roles = WALL_ROLES.filter((role) =>
              user.roles.includes(role),
            );
            return (
              <tr
                key={user.id}
                onClick={() => onOpen(user.id)}
                aria-selected={selectedId === user.id}
                className="user-row group border-line hover:bg-surface-2/60 aria-selected:bg-surface-2 cursor-pointer border-t transition-colors"
              >
                <td className="py-3.5 pr-4 pl-6">
                  <div className="flex items-center gap-3.5">
                    <BrickAvatar
                      firstName={user.firstName}
                      lastName={user.lastName}
                      email={user.email}
                      roles={user.roles}
                      locked={user.locked}
                      neverSeen={status === "neverSeen"}
                    />
                    <div className="min-w-0">
                      <button
                        type="button"
                        onClick={(event) => {
                          event.stopPropagation();
                          onOpen(user.id);
                        }}
                        className="focus-visible:outline-accent block max-w-[260px] truncate text-left text-sm font-semibold focus-visible:outline-2"
                      >
                        {fullName(user)}
                        {self && (
                          <span className="text-fg-soft ml-2 font-mono text-[11px] font-normal">
                            {copy.you}
                          </span>
                        )}
                      </button>
                      <p className="text-fg-muted max-w-[260px] truncate text-[13px]">
                        {user.email}
                      </p>
                    </div>
                  </div>
                </td>
                <td className="px-4 py-3.5">
                  <ul className="flex flex-wrap gap-x-3 gap-y-1">
                    {roles.map((role) => (
                      <li
                        key={role}
                        className="inline-flex items-center gap-1.5 text-[13px]"
                      >
                        <span
                          className={`size-2 rounded-[1px] ${ROLE_BG[role]}`}
                          aria-hidden="true"
                        />
                        {roleLabels[role]}
                      </li>
                    ))}
                  </ul>
                </td>
                <td className="text-fg-muted px-4 py-3.5 font-mono text-[13px] whitespace-nowrap">
                  {user.phoneNumber ?? "—"}
                </td>
                <td className="px-4 py-3.5 whitespace-nowrap">
                  <StatusMark status={status} label={copy.status[status]} />
                </td>
                <td className="text-fg-muted px-4 py-3.5 text-[13px] whitespace-nowrap">
                  {user.lastSeenAt
                    ? relativeTime(user.lastSeenAt, locale)
                    : copy.never}
                </td>
                <td className="text-fg-muted px-4 py-3.5 font-mono text-[13px] whitespace-nowrap">
                  {shortDate(user.createdAt, locale)}
                </td>
                <td className="py-3.5 pr-6 pl-4 text-right whitespace-nowrap">
                  {user.locked ? (
                    <button
                      type="button"
                      disabled={unlockingId === user.id}
                      onClick={(event) => {
                        event.stopPropagation();
                        onUnlock(user);
                      }}
                      className="border-clay-500/40 text-clay-500 hover:bg-clay-500 rounded-md border px-3 py-1.5 text-[13px] font-semibold transition-colors hover:text-white disabled:opacity-50"
                    >
                      {copy.unlock}
                    </button>
                  ) : (
                    <span className="text-eyebrow text-[13px] font-semibold opacity-0 transition-opacity group-hover:opacity-100">
                      {copy.edit}
                    </span>
                  )}
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}

export function UsersTableSkeleton({ rows = 6 }: { rows?: number }) {
  return (
    <div aria-hidden="true" className="flex flex-col">
      {Array.from({ length: rows }, (_, index) => (
        <div
          key={index}
          className="border-line flex items-center gap-4 border-t px-6 py-4"
        >
          <span className="skeleton h-6 w-11 rounded-[3px]" />
          <span className="flex flex-col gap-2">
            <span className="skeleton h-3 w-40 rounded-sm" />
            <span className="skeleton h-2.5 w-56 rounded-sm" />
          </span>
          <span className="skeleton ml-auto h-3 w-24 rounded-sm" />
        </div>
      ))}
    </div>
  );
}
