import { betterAuth } from "better-auth";
import { genericOAuth, keycloak } from "better-auth/plugins/generic-oauth";

import { env } from "~/env";

export const auth = betterAuth({
  session: {
    expiresIn: 60 * 60 * 8,
  },
  plugins: [
    genericOAuth({
      config: [
        keycloak({
          clientId: env.KEYCLOAK_CLIENT_ID,
          clientSecret: env.KEYCLOAK_CLIENT_SECRET ?? "",
          issuer: env.KEYCLOAK_ISSUER ?? "",
          pkce: true,
          postLogoutRedirectURI: "/",
        }),
      ],
    }),
  ],
});

export type Session = typeof auth.$Infer.Session;
