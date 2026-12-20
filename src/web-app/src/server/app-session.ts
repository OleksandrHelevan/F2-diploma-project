import type { GetServerSidePropsContext, GetServerSidePropsResult } from "next";

import type { Role } from "~/api/users.types";
import { resolveLocale, type Locale } from "~/i18n/locale";

import { redirectToKeycloak } from "./better-auth/login-redirect";
import { getViewer, isSuperadmin } from "./viewer";

export type SessionViewer = {
  name: string;
  email: string;
  roles: Role[];
};

export type AppPageProps = {
  locale: Locale;
  viewer: SessionViewer;
};

type Options = {
  callbackURL: string;
  superadminOnly?: boolean;
};

export async function loadAppPage(
  context: GetServerSidePropsContext,
  { callbackURL, superadminOnly = false }: Options,
): Promise<GetServerSidePropsResult<AppPageProps>> {
  const locale = resolveLocale(context);
  const viewer = await getViewer(context.req, context.res);

  if (!viewer) {
    return redirectToKeycloak(context, { callbackURL, locale });
  }
  if (superadminOnly && !isSuperadmin(viewer)) {
    return { notFound: true };
  }

  return {
    props: {
      locale,
      viewer: { name: viewer.name, email: viewer.email, roles: viewer.roles },
    },
  };
}
