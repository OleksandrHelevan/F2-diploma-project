import type { UserDto } from "~/api/users.types";
import { AppShell } from "~/components/layout/AppShell";
import { adminCopy } from "~/i18n/admin";
import { toast } from "~/lib/toast";
import type { AppPageProps } from "~/server/app-session";
import {
  useExportUsers,
  useUnlockUser,
  useUserStats,
  useUsers,
} from "~/services/users.service";

import { Pagination } from "./components/Pagination";
import { RoleWall } from "./components/RoleWall";
import { UserDrawer } from "./components/UserDrawer";
import { UsersSummary } from "./components/UsersSummary";
import { UsersTable, UsersTableSkeleton } from "./components/UsersTable";
import { UsersToolbar } from "./components/UsersToolbar";
import { fullName } from "./components/format";
import { PAGE_SIZE, useUsersFilters } from "./useUsersFilters";

export default function UsersPage({ locale, viewer }: AppPageProps) {
  const copy = adminCopy[locale];
  const {
    filters,
    params,
    hasFilters,
    setTab,
    setRole,
    setSearch,
    setSort,
    setPage,
    openUser,
    reset,
  } = useUsersFilters();

  const stats = useUserStats({ errorToast: copy.users.statsError });
  const users = useUsers(params, { errorToast: copy.users.loadError });
  const unlock = useUnlockUser({ errorToast: copy.users.unlockError });
  const exportUsers = useExportUsers({ errorToast: copy.users.exportError });

  const onUnlock = (user: UserDto) =>
    unlock.mutate(user.id, {
      onSuccess: () => toast.success(copy.users.unlocked(fullName(user))),
    });

  const onExport = () => {
    exportUsers.mutate(
      {
        role: params.role,
        locked: params.locked,
        neverSeen: params.neverSeen,
        search: params.search,
        sort: params.sort,
      },
      { onSuccess: (count) => toast.success(copy.users.exported(count)) },
    );
  };

  const page = users.data;
  const rows = page?.content ?? [];

  return (
    <AppShell
      locale={locale}
      viewer={viewer}
      active="users"
      title={copy.users.metaTitle}
    >
      <main className="mx-auto flex max-w-[1320px] flex-col gap-10 px-5 pt-12 pb-20 lg:px-10">
        <div className="flex flex-col gap-6 lg:flex-row lg:items-end lg:justify-between">
          <div className="flex flex-col gap-4">
            <h1 className="font-display flex items-baseline gap-4 text-[56px] leading-[0.9] font-extrabold uppercase sm:text-[76px]">
              {copy.users.title}
              <span className="text-fg-soft font-mono text-lg font-medium tracking-normal">
                {stats.data?.total ?? ""}
              </span>
            </h1>
            <UsersSummary copy={copy.users} stats={stats.data} />
          </div>
          <button
            type="button"
            onClick={onExport}
            disabled={exportUsers.isPending}
            className="border-line-strong bg-surface hover:bg-surface-2 inline-flex h-10 w-fit items-center gap-2 rounded-md border px-4 text-sm font-semibold transition-colors disabled:opacity-60"
          >
            <svg viewBox="0 0 16 16" width="15" height="15" aria-hidden="true">
              <path
                d="M8 2v8m0 0L5 7m3 3 3-3M3 12.5h10"
                fill="none"
                stroke="currentColor"
                strokeWidth="1.6"
                strokeLinecap="round"
                strokeLinejoin="round"
              />
            </svg>
            {exportUsers.isPending
              ? copy.users.exporting
              : copy.users.exportCsv}
          </button>
        </div>

        <RoleWall
          counts={stats.data?.byRole ?? null}
          labels={copy.roles}
          active={filters.role}
          onSelect={setRole}
          title={copy.users.wallLabel}
          hint={copy.users.wallHint}
          clearLabel={copy.users.clearRole}
        />

        <section className="border-line bg-surface overflow-hidden rounded-lg border">
          <UsersToolbar
            copy={copy.users}
            stats={stats.data}
            tab={filters.tab}
            search={filters.q}
            sort={filters.sort}
            onTab={setTab}
            onSearch={setSearch}
            onSort={setSort}
          />
          <div
            className={`transition-opacity ${users.isPlaceholderData ? "opacity-60" : ""}`}
            aria-busy={users.isFetching}
          >
            {users.isPending ? (
              <UsersTableSkeleton />
            ) : users.isError && !page ? (
              <EmptyState
                title={copy.users.loadError}
                action={copy.users.retry}
                onAction={() => void users.refetch()}
              />
            ) : rows.length === 0 ? (
              <EmptyState
                title={copy.users.emptyTitle}
                text={copy.users.emptyText}
                action={hasFilters ? copy.users.resetFilters : undefined}
                onAction={reset}
              />
            ) : (
              <UsersTable
                users={rows}
                locale={locale}
                copy={copy.users}
                roleLabels={copy.roles}
                viewerEmail={viewer.email}
                selectedId={filters.user}
                unlockingId={
                  unlock.isPending ? (unlock.variables ?? null) : null
                }
                onOpen={openUser}
                onUnlock={onUnlock}
              />
            )}
          </div>
          {page && page.page.totalElements > 0 && (
            <Pagination
              copy={copy.users}
              page={filters.page}
              totalPages={page.page.totalPages}
              totalElements={page.page.totalElements}
              size={PAGE_SIZE}
              onPage={setPage}
            />
          )}
        </section>
      </main>

      {filters.user && (
        <UserDrawer
          userId={filters.user}
          fallback={rows.find((row) => row.id === filters.user)}
          locale={locale}
          copy={copy.drawer}
          usersCopy={copy.users}
          roleLabels={copy.roles}
          viewerEmail={viewer.email}
          onClose={() => openUser(null)}
        />
      )}
    </AppShell>
  );
}

type EmptyStateProps = {
  title: string;
  text?: string;
  action?: string;
  onAction: () => void;
};

function EmptyState({ title, text, action, onAction }: EmptyStateProps) {
  return (
    <div className="border-line flex flex-col items-center gap-3 border-t px-6 py-16 text-center">
      <svg viewBox="0 0 56 32" width="64" height="36" aria-hidden="true">
        <rect
          x="2"
          y="18"
          width="24"
          height="12"
          rx="1.5"
          className="fill-surface-2"
        />
        <rect
          x="30"
          y="18"
          width="24"
          height="12"
          rx="1.5"
          className="fill-surface-2"
        />
        <rect
          x="16"
          y="3"
          width="24"
          height="12"
          rx="1.5"
          fill="none"
          className="stroke-line-strong"
          strokeWidth="1.5"
          strokeDasharray="3 2.4"
        />
      </svg>
      <p className="text-base font-semibold">{title}</p>
      {text && <p className="text-fg-muted text-sm">{text}</p>}
      {action && (
        <button
          type="button"
          onClick={onAction}
          className="text-eyebrow mt-1 text-sm font-semibold hover:underline"
        >
          {action}
        </button>
      )}
    </div>
  );
}
