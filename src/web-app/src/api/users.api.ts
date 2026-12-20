import { http } from "./http";
import type {
  Role,
  UpdateUserBody,
  UserDto,
  UserListParams,
  UserPage,
  UserStats,
} from "./users.types";

const BASE = "/api/admin/users";

export const usersApi = {
  list: ({ size = 10, ...params }: UserListParams, signal?: AbortSignal) =>
    http.get<UserPage>(BASE, { ...params, size }, signal),
  stats: (signal?: AbortSignal) =>
    http.get<UserStats>(`${BASE}/stats`, undefined, signal),
  get: (id: string, signal?: AbortSignal) =>
    http.get<UserDto>(`${BASE}/${id}`, undefined, signal),
  update: (id: string, body: UpdateUserBody) =>
    http.patch<UserDto>(`${BASE}/${id}`, body),
  setRoles: (id: string, roles: Role[]) =>
    http.put<UserDto>(`${BASE}/${id}/roles`, { roles }),
  lock: (id: string) => http.post<UserDto>(`${BASE}/${id}/lock`),
  unlock: (id: string) => http.post<UserDto>(`${BASE}/${id}/unlock`),
  remove: (id: string) => http.delete(`${BASE}/${id}`),
};
