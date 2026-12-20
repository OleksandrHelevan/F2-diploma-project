import { env } from "~/env";

export class UserServiceError extends Error {
  constructor(
    readonly status: number,
    readonly body: unknown,
  ) {
    super(`user-service responded with ${status}`);
  }
}

type CallOptions = {
  accessToken: string;
  locale?: string;
  method?: string;
  body?: unknown;
};

export async function callUserService(
  path: string,
  { accessToken, locale, method = "GET", body }: CallOptions,
): Promise<Response> {
  return fetch(new URL(path, env.USER_SERVICE_URL), {
    method,
    headers: {
      Authorization: `Bearer ${accessToken}`,
      Accept: "application/json",
      ...(locale ? { "Accept-Language": locale } : {}),
      ...(body === undefined ? {} : { "Content-Type": "application/json" }),
    },
    body: body === undefined ? undefined : JSON.stringify(body),
  });
}

export async function getJson<T>(
  path: string,
  options: CallOptions,
): Promise<T> {
  const response = await callUserService(path, options);
  if (!response.ok) {
    throw new UserServiceError(
      response.status,
      await response.json().catch(() => null),
    );
  }
  return (await response.json()) as T;
}
