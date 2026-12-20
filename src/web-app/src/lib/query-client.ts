import {
  MutationCache,
  QueryCache,
  QueryClient,
  type Mutation,
  type Query,
} from "@tanstack/react-query";

import { ApiError } from "~/api/http";

import { toast } from "./toast";

type ToastMessage = string | { title: string; description?: string };

export type RequestMeta = {
  successToast?: ToastMessage;
  errorToast?: ToastMessage;
  silent?: boolean;
};

declare module "@tanstack/react-query" {
  interface Register {
    defaultError: ApiError;
    queryMeta: RequestMeta;
    mutationMeta: RequestMeta;
  }
}

const FALLBACK_ERROR = "Something went wrong";

const describe = (message: ToastMessage) =>
  typeof message === "string" ? { title: message } : message;

const fieldErrors = (error: ApiError) =>
  (error.problem?.errors ?? []).map((item) => item.message).join(" ");

const showError = (error: unknown, meta: RequestMeta | undefined) => {
  if (meta?.silent) {
    return;
  }
  if (error instanceof ApiError && error.status === 401) {
    window.location.assign(
      `/login?callbackURL=${encodeURIComponent(window.location.pathname)}`,
    );
    return;
  }
  const fallback = describe(meta?.errorToast ?? FALLBACK_ERROR);
  if (!(error instanceof ApiError)) {
    toast.error(fallback);
    return;
  }
  const detail =
    (fieldErrors(error) || error.problem?.detail) ?? error.problem?.title;
  toast.error({
    title: fallback.title,
    description:
      detail && detail !== fallback.title ? detail : fallback.description,
  });
};

const retry = (failureCount: number, error: unknown) => {
  if (error instanceof ApiError && error.status >= 400 && error.status < 500) {
    return false;
  }
  return failureCount < 2;
};

export const makeQueryClient = () =>
  new QueryClient({
    queryCache: new QueryCache({
      onError: (error, query: Query<unknown, unknown, unknown>) => {
        if (query.state.data === undefined || query.meta?.errorToast) {
          showError(error, query.meta);
        }
      },
    }),
    mutationCache: new MutationCache({
      onSuccess: (
        _data,
        _variables,
        _context,
        mutation: Mutation<unknown, unknown, unknown>,
      ) => {
        const message = mutation.meta?.successToast;
        if (message && !mutation.meta?.silent) {
          toast.success(describe(message));
        }
      },
      onError: (error, _variables, _context, mutation) => {
        showError(error, mutation.meta);
      },
    }),
    defaultOptions: {
      queries: {
        staleTime: 30_000,
        refetchOnWindowFocus: false,
        retry,
      },
      mutations: {
        retry: false,
      },
    },
  });
