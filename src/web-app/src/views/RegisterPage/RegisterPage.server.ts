import type { GetServerSideProps } from "next";
import { fromNodeHeaders } from "better-auth/node";

import { resolveLocale } from "~/i18n/locale";
import { auth } from "~/server/better-auth";
import { redirectToKeycloak } from "~/server/better-auth/login-redirect";

export const getServerSideProps: GetServerSideProps = async (context) => {
  const session = await auth.api.getSession({
    headers: fromNodeHeaders(context.req.headers),
  });

  if (session) {
    return { redirect: { destination: "/app", permanent: false } };
  }

  return redirectToKeycloak(context, {
    locale: resolveLocale(context),
    register: true,
  });
};
