import type { NextApiRequest, NextApiResponse } from "next";

import { resolveApiLocale } from "~/i18n/locale";
import { callUserService } from "~/server/user-service/client";
import { getViewer, isSuperadmin } from "~/server/viewer";

const UUID = "[0-9a-fA-F-]{36}";

const ALLOWED: Array<{ method: string; pattern: RegExp }> = [
  { method: "GET", pattern: /^$/ },
  { method: "GET", pattern: /^stats$/ },
  { method: "GET", pattern: new RegExp(`^${UUID}$`) },
  { method: "PATCH", pattern: new RegExp(`^${UUID}$`) },
  { method: "PUT", pattern: new RegExp(`^${UUID}/roles$`) },
  { method: "POST", pattern: new RegExp(`^${UUID}/(lock|unlock)$`) },
  { method: "DELETE", pattern: new RegExp(`^${UUID}$`) },
];

export default async function handler(
  req: NextApiRequest,
  res: NextApiResponse,
) {
  const viewer = await getViewer(req, res);
  if (!viewer) {
    return res.status(401).json({ title: "Unauthorized" });
  }
  if (!isSuperadmin(viewer)) {
    return res.status(403).json({ title: "Forbidden" });
  }

  const segments = req.query.path;
  const path = (
    Array.isArray(segments) ? segments : segments ? [segments] : []
  ).join("/");
  const method = req.method ?? "GET";
  if (
    !ALLOWED.some((rule) => rule.method === method && rule.pattern.test(path))
  ) {
    return res.status(404).json({ title: "Not found" });
  }

  const search = new URL(req.url ?? "", "http://localhost").search;
  const upstream = await callUserService(
    `/api/v1/users${path ? `/${path}` : ""}${search}`,
    {
      accessToken: viewer.accessToken,
      locale: resolveApiLocale(req),
      method,
      body: ["PATCH", "PUT"].includes(method) ? req.body : undefined,
    },
  );

  res.status(upstream.status);
  if (upstream.status === 204) {
    return res.end();
  }
  const text = await upstream.text();
  res.setHeader(
    "Content-Type",
    upstream.headers.get("Content-Type") ?? "application/json",
  );
  return res.send(text);
}
