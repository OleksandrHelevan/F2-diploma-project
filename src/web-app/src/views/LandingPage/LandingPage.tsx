import Head from "next/head";

import { landingCopy } from "~/i18n/landing";
import type { Locale } from "~/i18n/locale";

import { CtaBand } from "./components/CtaBand";
import { Hero } from "./components/Hero";
import { Roles } from "./components/Roles";
import { SiteFooter } from "./components/SiteFooter";
import { SiteHeader } from "./components/SiteHeader";
import { Steps } from "./components/Steps";
import { WallPattern } from "./components/WallPattern";

export type LandingPageProps = {
  locale: Locale;
  signedIn: boolean;
};

export default function LandingPage({ locale, signedIn }: LandingPageProps) {
  const copy = landingCopy[locale];

  return (
    <>
      <Head>
        <title>{copy.meta.title}</title>
        <meta name="description" content={copy.meta.description} />
      </Head>
      <div lang={locale} className="bg-bg text-fg relative min-h-screen">
        <WallPattern />
        <SiteHeader copy={copy} locale={locale} signedIn={signedIn} />
        <main className="relative">
          <Hero
            copy={copy}
            signedIn={signedIn}
            workspaceLabel={copy.nav.openWorkspace}
          />
          <Steps copy={copy} />
          <Roles copy={copy} />
          <CtaBand
            copy={copy}
            signedIn={signedIn}
            workspaceLabel={copy.nav.openWorkspace}
          />
        </main>
        <SiteFooter copy={copy} locale={locale} />
      </div>
    </>
  );
}
