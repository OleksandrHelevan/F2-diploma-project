import type { GetServerSideProps } from "next";

import { loadAppPage, type AppPageProps } from "~/server/app-session";

export const getServerSideProps: GetServerSideProps<AppPageProps> = (context) =>
  loadAppPage(context, { callbackURL: "/app/users", superadminOnly: true });
