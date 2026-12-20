import type { AdminCopy } from "~/i18n/admin";

type PaginationProps = {
  copy: AdminCopy["users"];
  page: number;
  totalPages: number;
  totalElements: number;
  size: number;
  onPage: (page: number) => void;
};

export function Pagination({
  copy,
  page,
  totalPages,
  totalElements,
  size,
  onPage,
}: PaginationProps) {
  const from = totalElements === 0 ? 0 : (page - 1) * size + 1;
  const to = Math.min(page * size, totalElements);
  const pages = Math.max(totalPages, 1);
  const button =
    "border-line-strong hover:bg-surface-2 rounded-md border px-3 py-1.5 text-[13px] font-medium transition-colors disabled:pointer-events-none disabled:opacity-40";

  return (
    <div className="border-line flex flex-wrap items-center justify-between gap-3 border-t px-6 py-4">
      <p className="text-fg-muted font-mono text-xs">
        {copy.range(from, to, totalElements)}
      </p>
      <div className="flex items-center gap-3">
        <button
          type="button"
          className={button}
          disabled={page <= 1}
          onClick={() => onPage(page - 1)}
        >
          {copy.previous}
        </button>
        <span className="text-fg-muted font-mono text-xs">
          {copy.pageOf(page, pages)}
        </span>
        <button
          type="button"
          className={button}
          disabled={page >= pages}
          onClick={() => onPage(page + 1)}
        >
          {copy.next}
        </button>
      </div>
    </div>
  );
}
