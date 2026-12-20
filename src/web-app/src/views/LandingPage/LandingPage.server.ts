import type { GetServerSideProps } from "next";
import { fromNodeHeaders } from "better-auth/node";

import { resolveLocale } from "~/i18n/locale";
import { auth } from "~/server/better-auth";

import type { LandingPageProps } from "./LandingPage";

export const getServerSideProps: GetServerSideProps<LandingPageProps> = async (
  context,
) => {
  const locale = resolveLocale(context);
  const session = await auth.api.getSession({
    headers: fromNodeHeaders(context.req.headers),
  });

  return { props: { locale, signedIn: Boolean(session) } };
};
