export const ROLES = [
  "SUPERADMIN",
  "COMPANY_ADMIN",
  "FOREMAN",
  "BUILDER",
  "SUPPLIER",
  "CUSTOMER",
] as const;

export type Role = (typeof ROLES)[number];

export type UserDto = {
  id: string;
  email: string;
  firstName: string | null;
  lastName: string | null;
  phoneNumber: string | null;
  roles: Role[];
  locked: boolean;
  lastSeenAt: string | null;
  createdAt: string;
  updatedAt: string;
};

export type UserPage = {
  content: UserDto[];
  page: {
    size: number;
    number: number;
    totalElements: number;
    totalPages: number;
  };
};

export type UserStats = {
  total: number;
  active: number;
  locked: number;
  neverSeen: number;
  seenLast24Hours: number;
  registrationsInProgress: number;
  byRole: Record<Role, number>;
};

export type UserSort =
  "createdAt,desc" | "createdAt,asc" | "firstName,asc" | "lastSeenAt,desc";

export type UserListParams = {
  role?: Role;
  locked?: boolean;
  neverSeen?: boolean;
  search?: string;
  page?: number;
  size?: number;
  sort?: UserSort;
};

export type UpdateUserBody = Partial<{
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber: string;
}>;

export type Problem = {
  title?: string;
  detail?: string;
  status?: number;
  code?: string;
  errors?: Array<{ field: string; message: string }>;
};
