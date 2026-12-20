import type { Role } from "~/api/users.types";

import { ROLE_BG, WALL_ROLES } from "./roles";

type RoleWallProps = {
  counts: Record<Role, number> | null;
  labels: Record<Role, string>;
  active: Role | null;
  onSelect: (role: Role | null) => void;
  title: string;
  hint: string;
  clearLabel: string;
};

const COLUMNS = 40;

type Brick = { left: number; width: number; role: Role | null };

const layWall = (counts: Record<Role, number> | null): Brick[][] => {
  const total = counts
    ? WALL_ROLES.reduce((sum, role) => sum + (counts[role] ?? 0), 0)
    : 0;
  const ranges: Array<{ role: Role; from: number; to: number }> = [];
  let cursor = 0;
  for (const role of WALL_ROLES) {
    const share = total === 0 || !counts ? 0 : (counts[role] ?? 0) / total;
    if (share > 0) {
      ranges.push({ role, from: cursor, to: cursor + share });
    }
    cursor += share;
  }
  const roleAt = (position: number) =>
    ranges.find((range) => position >= range.from && position < range.to)
      ?.role ??
    ranges.at(-1)?.role ??
    null;

  const step = 100 / COLUMNS;
  return [0, 1].map((row) => {
    const bricks: Brick[] = [];
    for (let x = row === 0 ? 0 : -step / 2; x < 100; x += step) {
      const left = Math.max(0, x);
      const right = Math.min(100, x + step);
      if (right - left > 0.5) {
        bricks.push({
          left,
          width: right - left,
          role: roleAt((left + right) / 200),
        });
      }
    }
    return bricks;
  });
};

export function RoleWall({
  counts,
  labels,
  active,
  onSelect,
  title,
  hint,
  clearLabel,
}: RoleWallProps) {
  const rows = layWall(counts);
  const toggle = (role: Role) => onSelect(active === role ? null : role);

  return (
    <section aria-label={title} className="flex flex-col gap-3">
      <div className="flex items-baseline justify-between gap-4">
        <p className="text-fg-soft font-mono text-[11px] font-medium tracking-[0.12em] uppercase">
          {title}
        </p>
        <p className="text-fg-soft hidden font-mono text-[11px] sm:block">
          {hint}
        </p>
      </div>
      <div className="role-wall relative h-[34px]" aria-hidden="true">
        {rows.map((bricks, row) =>
          bricks.map((brick, index) => (
            <span
              key={`${row}-${index}`}
              onClick={brick.role ? () => toggle(brick.role!) : undefined}
              className={`role-wall-brick absolute h-[15px] ${
                brick.role
                  ? `${ROLE_BG[brick.role]} cursor-pointer`
                  : "bg-surface-2"
              } ${active !== null && brick.role !== active ? "is-dim" : ""}`}
              style={
                {
                  left: `calc(${brick.left}% + 1.5px)`,
                  width: `calc(${brick.width}% - 3px)`,
                  top: row === 0 ? 0 : 19,
                  "--i": row * 7 + (index % 14),
                } as React.CSSProperties
              }
            />
          )),
        )}
      </div>
      <ul className="flex flex-wrap items-center gap-x-5 gap-y-1">
        {WALL_ROLES.map((role) => (
          <li key={role}>
            <button
              type="button"
              onClick={() => toggle(role)}
              aria-pressed={active === role}
              className={`focus-visible:outline-accent inline-flex items-center gap-2 rounded-[4px] py-1 text-[13px] font-medium transition-opacity focus-visible:outline-2 ${
                active !== null && active !== role
                  ? "opacity-45 hover:opacity-100"
                  : ""
              }`}
            >
              <span
                className={`h-[7px] w-3 rounded-[1px] ${ROLE_BG[role]}`}
                aria-hidden="true"
              />
              <span className="text-fg">{labels[role]}</span>
              <span className="text-fg-soft font-mono text-xs">
                {counts ? (counts[role] ?? 0) : "–"}
              </span>
            </button>
          </li>
        ))}
        {active !== null && (
          <li>
            <button
              type="button"
              onClick={() => onSelect(null)}
              className="text-eyebrow text-[13px] font-semibold hover:underline"
            >
              {clearLabel}
            </button>
          </li>
        )}
      </ul>
    </section>
  );
}
