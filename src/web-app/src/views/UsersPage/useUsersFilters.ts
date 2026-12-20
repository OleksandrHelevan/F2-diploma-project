import { useRouter } from "next/router";
import { useMemo } from "react";

import {
  ROLES,
  type Role,
  type UserListParams,
  type UserSort,
} from "~/api/users.types";

export type StatusTab = "all" | "active" | "locked" | "never";

export const STATUS_TABS: StatusTab[] = ["all", "active", "locked", "never"];
export const SORTS: UserSort[] = [
  "createdAt,desc",
  "createdAt,asc",
  "firstName,asc",
  "lastSeenAt,desc",
];
export const PAGE_SIZE = 10;

export type UsersFilters = {
  tab: StatusTab;
  role: Role | null;
  q: string;
  page: number;
  sort: UserSort;
  user: string | null;
};

type Patch = Partial<UsersFilters>;

const first = (value: string | string[] | undefined) =>
  Array.isArray(value) ? value[0] : value;

const pick = <T extends string>(
  value: string | undefined,
  options: readonly T[],
  fallback: T,
): T => (options.includes(value as T) ? (value as T) : fallback);

const TAB_PARAMS: Record<
  StatusTab,
  Pick<UserListParams, "locked" | "neverSeen">
> = {
  all: {},
  active: { locked: false },
  locked: { locked: true },
  never: { neverSeen: true },
};

export function useUsersFilters() {
  const router = useRouter();
  const { query } = router;

  const filters = useMemo<UsersFilters>(() => {
    const role = first(query.role);
    const page = Number.parseInt(first(query.page) ?? "1", 10);
    return {
      tab: pick(first(query.tab), STATUS_TABS, "all"),
      role: (ROLES as readonly string[]).includes(role ?? "")
        ? (role as Role)
        : null,
      q: first(query.q)?.trim() ?? "",
      page: Number.isFinite(page) && page > 0 ? page : 1,
      sort: pick(first(query.sort), SORTS, "createdAt,desc"),
      user: first(query.user) ?? null,
    };
  }, [query]);

  const params = useMemo<UserListParams>(
    () => ({
      ...TAB_PARAMS[filters.tab],
      role: filters.role ?? undefined,
      search: filters.q || undefined,
      page: filters.page - 1,
      size: PAGE_SIZE,
      sort: filters.sort,
    }),
    [filters],
  );

  const update = (patch: Patch, { resetPage = true } = {}) => {
    const next: UsersFilters = {
      ...filters,
      ...(resetPage && !("page" in patch) ? { page: 1 } : {}),
      ...patch,
    };
    const nextQuery: Record<string, string> = {};
    if (next.tab !== "all") nextQuery.tab = next.tab;
    if (next.role) nextQuery.role = next.role;
    if (next.q) nextQuery.q = next.q;
    if (next.page > 1) nextQuery.page = String(next.page);
    if (next.sort !== "createdAt,desc") nextQuery.sort = next.sort;
    if (next.user) nextQuery.user = next.user;
    void router.replace(
      { pathname: router.pathname, query: nextQuery },
      undefined,
      { shallow: true, scroll: false },
    );
  };

  const hasFilters =
    filters.tab !== "all" || filters.role !== null || filters.q !== "";

  return {
    filters,
    params,
    hasFilters,
    setTab: (tab: StatusTab) => update({ tab }),
    setRole: (role: Role | null) => update({ role }),
    setSearch: (q: string) => update({ q }),
    setSort: (sort: UserSort) => update({ sort }),
    setPage: (page: number) => update({ page }, { resetPage: false }),
    openUser: (user: string | null) => update({ user }, { resetPage: false }),
    reset: () => update({ tab: "all", role: null, q: "" }),
  };
}
