import type { Role } from "~/api/users.types";

export const EDITABLE_ROLES: Role[] = [
  "BUILDER",
  "FOREMAN",
  "SUPPLIER",
  "CUSTOMER",
  "COMPANY_ADMIN",
  "SUPERADMIN",
];

export const WALL_ROLES: Role[] = [
  "BUILDER",
  "CUSTOMER",
  "SUPPLIER",
  "FOREMAN",
  "COMPANY_ADMIN",
  "SUPERADMIN",
];

export const ROLE_BG: Record<Role, string> = {
  BUILDER: "bg-role-builder",
  CUSTOMER: "bg-role-customer",
  SUPPLIER: "bg-role-supplier",
  FOREMAN: "bg-role-foreman",
  COMPANY_ADMIN: "bg-role-admin",
  SUPERADMIN: "bg-role-superadmin",
};

export const ROLE_ON: Record<Role, string> = {
  BUILDER: "text-white",
  CUSTOMER: "text-[#152321]",
  SUPPLIER: "text-white",
  FOREMAN: "text-white",
  COMPANY_ADMIN: "text-role-admin-on",
  SUPERADMIN: "text-[#152321]",
};

export const primaryRole = (roles: Role[]): Role | null =>
  WALL_ROLES.find((role) => roles.includes(role)) ?? null;
