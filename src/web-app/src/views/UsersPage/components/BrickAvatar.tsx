import type { Role } from "~/api/users.types";

import { ROLE_BG, ROLE_ON, primaryRole } from "./roles";

type BrickAvatarProps = {
  firstName: string | null;
  lastName: string | null;
  email: string;
  roles: Role[];
  locked?: boolean;
  neverSeen?: boolean;
  size?: "md" | "lg";
};

export const initialsOf = (
  firstName: string | null,
  lastName: string | null,
  email: string,
) => {
  const letters = [firstName, lastName]
    .map((part) => part?.trim().charAt(0) ?? "")
    .join("")
    .toUpperCase();
  return letters || email.charAt(0).toUpperCase();
};

export function BrickAvatar({
  firstName,
  lastName,
  email,
  roles,
  locked = false,
  neverSeen = false,
  size = "md",
}: BrickAvatarProps) {
  const role = primaryRole(roles);
  const tone = neverSeen
    ? "border-[1.5px] border-dashed border-line-strong text-fg-soft"
    : locked
      ? "bg-surface-2 text-fg-soft"
      : role
        ? `${ROLE_BG[role]} ${ROLE_ON[role]}`
        : "bg-surface-2 text-fg-muted";
  const box = size === "lg" ? "h-[34px] w-16 text-sm" : "h-6 w-11 text-[11px]";
  return (
    <span
      aria-hidden="true"
      className={`inline-grid shrink-0 place-items-center rounded-[3px] font-mono font-medium tracking-[0.08em] ${box} ${tone}`}
    >
      {initialsOf(firstName, lastName, email)}
    </span>
  );
}
