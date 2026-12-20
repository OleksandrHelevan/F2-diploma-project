import type { IncomingMessage, ServerResponse } from "node:http";
import { fromNodeHeaders } from "better-auth/node";

import { ROLES, type Role } from "~/api/users.types";

import { auth } from "./better-auth";

export type Viewer = {
  id: string;
  name: string;
  email: string;
  roles: Role[];
  accessToken: string;
};

type RequestLike = IncomingMessage & { headers: IncomingMessage["headers"] };

const isRole = (value: unknown): value is Role =>
  typeof value === "string" && (ROLES as readonly string[]).includes(value);

const realmRoles = (accessToken: string): Role[] => {
  const payload = accessToken.split(".")[1];
  if (!payload) {
    return [];
  }
  try {
    const claims = JSON.parse(
      Buffer.from(payload, "base64url").toString("utf8"),
    ) as {
      realm_access?: { roles?: unknown[] };
    };
    return (claims.realm_access?.roles ?? []).filter(isRole);
  } catch {
    return [];
  }
};

export async function getViewer(
  req: RequestLike,
  res: ServerResponse,
): Promise<Viewer | null> {
  const headers = fromNodeHeaders(req.headers);
  const session = await auth.api.getSession({ headers });
  if (!session) {
    return null;
  }

  try {
    const { headers: responseHeaders, response } =
      await auth.api.getAccessToken({
        body: { useAccountCookie: true },
        headers,
        returnHeaders: true,
      });
    for (const cookie of responseHeaders.getSetCookie()) {
      res.appendHeader("Set-Cookie", cookie);
    }
    if (!response?.accessToken) {
      return null;
    }
    return {
      id: session.user.id,
      name: session.user.name,
      email: session.user.email,
      roles: realmRoles(response.accessToken),
      accessToken: response.accessToken,
    };
  } catch {
    return null;
  }
}

export const isSuperadmin = (viewer: Viewer | null): viewer is Viewer =>
  viewer?.roles.includes("SUPERADMIN") ?? false;
