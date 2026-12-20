import type { GetServerSideProps } from "next";
import { fromNodeHeaders } from "better-auth/node";

import { resolveLocale } from "~/i18n/locale";
import { auth } from "~/server/better-auth";
import { redirectToKeycloak } from "~/server/better-auth/login-redirect";

const safeCallback = (value: unknown) =>
  typeof value === "string" && value.startsWith("/") && !value.startsWith("//")
    ? value
    : "/app";

export const getServerSideProps: GetServerSideProps = async (context) => {
  const callbackURL = safeCallback(context.query.callbackURL);
  const session = await auth.api.getSession({
    headers: fromNodeHeaders(context.req.headers),
  });

  if (session) {
    return { redirect: { destination: callbackURL, permanent: false } };
  }

  return redirectToKeycloak(context, {
    callbackURL,
    locale: resolveLocale(context),
  });
};
