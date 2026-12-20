import { useEffect, useRef, useState } from "react";

import type { UserSort, UserStats } from "~/api/users.types";
import type { AdminCopy } from "~/i18n/admin";

import { SORTS, STATUS_TABS, type StatusTab } from "../useUsersFilters";

type UsersToolbarProps = {
  copy: AdminCopy["users"];
  stats: UserStats | undefined;
  tab: StatusTab;
  search: string;
  sort: UserSort;
  onTab: (tab: StatusTab) => void;
  onSearch: (value: string) => void;
  onSort: (sort: UserSort) => void;
};

const SEARCH_DELAY = 300;

const SORT_LABEL: Record<UserSort, keyof AdminCopy["users"]["sort"]> = {
  "createdAt,desc": "newest",
  "createdAt,asc": "oldest",
  "firstName,asc": "name",
  "lastSeenAt,desc": "lastSeen",
};

const tabCount = (tab: StatusTab, stats: UserStats | undefined) => {
  if (!stats) return null;
  if (tab === "all") return stats.total;
  if (tab === "active") return stats.active;
  if (tab === "locked") return stats.locked;
  return stats.neverSeen;
};

export function UsersToolbar({
  copy,
  stats,
  tab,
  search,
  sort,
  onTab,
  onSearch,
  onSort,
}: UsersToolbarProps) {
  const [value, setValue] = useState(search);
  const onSearchRef = useRef(onSearch);
  onSearchRef.current = onSearch;

  useEffect(() => {
    setValue(search);
  }, [search]);

  useEffect(() => {
    if (value.trim() === search) return;
    const timer = window.setTimeout(
      () => onSearchRef.current(value.trim()),
      SEARCH_DELAY,
    );
    return () => window.clearTimeout(timer);
  }, [value, search]);

  const tabLabel: Record<StatusTab, string> = {
    all: copy.tabs.all,
    active: copy.tabs.active,
    locked: copy.tabs.locked,
    never: copy.tabs.neverSeen,
  };

  return (
    <div className="border-line flex flex-col gap-3 border-b px-5 pt-2 lg:flex-row lg:items-end lg:justify-between lg:px-6">
      <div role="tablist" className="-mb-px flex gap-6 overflow-x-auto">
        {STATUS_TABS.map((item) => {
          const selected = item === tab;
          const count = tabCount(item, stats);
          return (
            <button
              key={item}
              type="button"
              role="tab"
              aria-selected={selected}
              onClick={() => onTab(item)}
              className={`status-tab relative flex shrink-0 items-center gap-2 py-4 text-sm font-medium whitespace-nowrap transition-colors ${
                selected ? "text-fg" : "text-fg-muted hover:text-fg"
              }`}
            >
              {tabLabel[item]}
              <span
                className={`rounded-[3px] px-1.5 py-0.5 font-mono text-[11px] ${
                  selected ? "bg-fg text-bg" : "bg-surface-2 text-fg-soft"
                }`}
              >
                {count ?? "–"}
              </span>
            </button>
          );
        })}
      </div>
      <div className="flex flex-col gap-2 pb-3 sm:flex-row sm:items-center">
        <label className="border-line-strong bg-bg focus-within:border-accent flex h-10 items-center gap-2 rounded-md border px-3 sm:w-[340px]">
          <svg
            viewBox="0 0 20 20"
            width="16"
            height="16"
            className="text-fg-soft shrink-0"
            aria-hidden="true"
          >
            <circle
              cx="9"
              cy="9"
              r="5.5"
              fill="none"
              stroke="currentColor"
              strokeWidth="1.7"
            />
            <path
              d="M13.2 13.2 17 17"
              stroke="currentColor"
              strokeWidth="1.7"
              strokeLinecap="round"
            />
          </svg>
          <input
            type="search"
            value={value}
            onChange={(event) => setValue(event.target.value)}
            placeholder={copy.searchPlaceholder}
            aria-label={copy.searchPlaceholder}
            maxLength={100}
            className="placeholder:text-fg-soft h-full min-w-0 flex-1 bg-transparent text-sm outline-none"
          />
        </label>
        <label className="border-line-strong bg-bg focus-within:border-accent flex h-10 items-center gap-2 rounded-md border pr-2 pl-3 text-sm">
          <span className="text-fg-soft font-mono text-[11px] tracking-[0.08em] uppercase">
            {copy.sort.label}
          </span>
          <select
            value={sort}
            onChange={(event) => onSort(event.target.value as UserSort)}
            className="text-fg h-full cursor-pointer bg-transparent font-medium outline-none"
          >
            {SORTS.map((option) => (
              <option key={option} value={option}>
                {copy.sort[SORT_LABEL[option]]}
              </option>
            ))}
          </select>
        </label>
      </div>
    </div>
  );
}
