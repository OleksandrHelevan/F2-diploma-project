import type { GetServerSidePropsContext, NextApiRequest } from "next";

export const LOCALES = ["en", "uk"] as const;
export type Locale = (typeof LOCALES)[number];

const COOKIE = "bk-lang";

const isLocale = (value: unknown): value is Locale =>
  typeof value === "string" && (LOCALES as readonly string[]).includes(value);

export function resolveLocale(context: GetServerSidePropsContext): Locale {
  const fromQuery = context.query.lang;
  if (isLocale(fromQuery)) {
    context.res.appendHeader(
      "Set-Cookie",
      `${COOKIE}=${fromQuery}; Path=/; Max-Age=31536000; SameSite=Lax`,
    );
    return fromQuery;
  }

  const fromCookie = context.req.cookies[COOKIE];
  if (isLocale(fromCookie)) {
    return fromCookie;
  }

  const accepted = context.req.headers["accept-language"] ?? "";
  return /^\s*uk\b/i.test(accepted) ? "uk" : "en";
}

export function resolveApiLocale(req: NextApiRequest): Locale {
  const fromCookie = req.cookies[COOKIE];
  if (isLocale(fromCookie)) {
    return fromCookie;
  }
  return /^\s*uk/i.test(req.headers["accept-language"] ?? "") ? "uk" : "en";
}
