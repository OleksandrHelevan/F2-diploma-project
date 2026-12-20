import {
  keepPreviousData,
  useMutation,
  useQuery,
  useQueryClient,
} from "@tanstack/react-query";

import { usersApi } from "~/api/users.api";
import type {
  Role,
  UpdateUserBody,
  UserDto,
  UserListParams,
} from "~/api/users.types";
import type { RequestMeta } from "~/lib/query-client";

export const usersKeys = {
  all: ["users"] as const,
  lists: () => [...usersKeys.all, "list"] as const,
  list: (params: UserListParams) => [...usersKeys.lists(), params] as const,
  stats: () => [...usersKeys.all, "stats"] as const,
  detail: (id: string) => [...usersKeys.all, "detail", id] as const,
};

export type SaveUserInput = {
  id: string;
  profile?: UpdateUserBody;
  roles?: Role[];
  locked?: boolean;
};

const EXPORT_PAGE_SIZE = 100;
const CSV_COLUMNS: Array<keyof UserDto> = [
  "id",
  "email",
  "firstName",
  "lastName",
  "phoneNumber",
  "roles",
  "locked",
  "lastSeenAt",
  "createdAt",
];

const csvCell = (value: UserDto[keyof UserDto]) => {
  const text = Array.isArray(value)
    ? value.join(" ")
    : (value ?? "").toString();
  return /[",\n]/.test(text) ? `"${text.replace(/"/g, '""')}"` : text;
};

const toCsv = (users: UserDto[]) =>
  [
    CSV_COLUMNS.join(","),
    ...users.map((user) =>
      CSV_COLUMNS.map((column) => csvCell(user[column])).join(","),
    ),
  ].join("\n");

const download = (content: string, filename: string) => {
  const url = URL.createObjectURL(
    new Blob([`\uFEFF${content}`], { type: "text/csv;charset=utf-8" }),
  );
  const link = document.createElement("a");
  link.href = url;
  link.download = filename;
  link.click();
  URL.revokeObjectURL(url);
};

export const usersService = {
  save: async ({ id, profile, roles, locked }: SaveUserInput) => {
    let user: UserDto | undefined;
    if (profile && Object.keys(profile).length > 0) {
      user = await usersApi.update(id, profile);
    }
    if (roles) {
      user = await usersApi.setRoles(id, roles);
    }
    if (locked !== undefined) {
      user = await (locked ? usersApi.lock(id) : usersApi.unlock(id));
    }
    return user ?? usersApi.get(id);
  },

  exportCsv: async (params: Omit<UserListParams, "page" | "size">) => {
    const users: UserDto[] = [];
    let page = 0;
    let totalPages = 1;
    while (page < totalPages) {
      const result = await usersApi.list({
        ...params,
        page,
        size: EXPORT_PAGE_SIZE,
      });
      users.push(...result.content);
      totalPages = result.page.totalPages;
      page += 1;
    }
    const stamp = new Date().toISOString().slice(0, 10);
    download(toCsv(users), `bricklayers-users-${stamp}.csv`);
    return users.length;
  },
};

export const useUsers = (params: UserListParams, meta?: RequestMeta) =>
  useQuery({
    queryKey: usersKeys.list(params),
    queryFn: ({ signal }) => usersApi.list(params, signal),
    placeholderData: keepPreviousData,
    meta,
  });

export const useUserStats = (meta?: RequestMeta) =>
  useQuery({
    queryKey: usersKeys.stats(),
    queryFn: ({ signal }) => usersApi.stats(signal),
    meta,
  });

export const useUser = (id: string | null, meta?: RequestMeta) =>
  useQuery({
    queryKey: usersKeys.detail(id ?? ""),
    queryFn: ({ signal }) => usersApi.get(id!, signal),
    enabled: id !== null,
    meta,
  });

const useRefreshUsers = () => {
  const queryClient = useQueryClient();
  return (user?: UserDto) => {
    if (user) {
      queryClient.setQueryData(usersKeys.detail(user.id), user);
    }
    void queryClient.invalidateQueries({ queryKey: usersKeys.lists() });
    void queryClient.invalidateQueries({ queryKey: usersKeys.stats() });
  };
};

export const useSaveUser = (meta?: RequestMeta) => {
  const queryClient = useQueryClient();
  const refresh = useRefreshUsers();
  return useMutation({
    mutationFn: usersService.save,
    onSuccess: refresh,
    onError: (_error, input) => {
      void queryClient.invalidateQueries({
        queryKey: usersKeys.detail(input.id),
      });
      refresh();
    },
    meta,
  });
};

export const useUnlockUser = (meta?: RequestMeta) => {
  const refresh = useRefreshUsers();
  return useMutation({
    mutationFn: (id: string) => usersApi.unlock(id),
    onSuccess: refresh,
    meta,
  });
};

export const useDeleteUser = (meta?: RequestMeta) => {
  const queryClient = useQueryClient();
  const refresh = useRefreshUsers();
  return useMutation({
    mutationFn: (id: string) => usersApi.remove(id),
    onSuccess: (_data, id) => {
      queryClient.removeQueries({ queryKey: usersKeys.detail(id) });
      refresh();
    },
    meta,
  });
};

export const useExportUsers = (meta?: RequestMeta) =>
  useMutation({
    mutationFn: usersService.exportCsv,
    meta,
  });
