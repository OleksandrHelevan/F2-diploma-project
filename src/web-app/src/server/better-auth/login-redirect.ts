import type { GetServerSidePropsContext } from "next";
import { fromNodeHeaders } from "better-auth/node";

import { auth } from ".";

type KeycloakRedirectOptions = {
  callbackURL?: string;
  locale?: string;
  register?: boolean;
};

export async function redirectToKeycloak(
  context: GetServerSidePropsContext,
  {
    callbackURL = "/app",
    locale,
    register = false,
  }: KeycloakRedirectOptions = {},
) {
  const { headers, response } = await auth.api.signInSocial({
    body: { provider: "keycloak", callbackURL },
    headers: fromNodeHeaders(context.req.headers),
    returnHeaders: true,
  });

  for (const cookie of headers.getSetCookie()) {
    context.res.appendHeader("Set-Cookie", cookie);
  }

  if (!response?.url) {
    throw new Error("Keycloak sign-in URL is not available");
  }

  const destination = new URL(response.url);
  if (locale) {
    destination.searchParams.set("ui_locales", locale);
  }
  if (register) {
    destination.searchParams.set("prompt", "create");
  }

  return {
    redirect: { destination: destination.toString(), permanent: false },
  } as const;
}
