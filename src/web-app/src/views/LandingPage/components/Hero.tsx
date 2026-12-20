import { ButtonLink } from "~/components/ui/Button";
import type { LandingCopy } from "~/i18n/landing";

import { HeroWall } from "./HeroWall";

type HeroProps = {
  copy: LandingCopy;
  signedIn: boolean;
  workspaceLabel: string;
};

export function Hero({ copy, signedIn, workspaceLabel }: HeroProps) {
  return (
    <section className="relative">
      <div className="mx-auto grid max-w-[1240px] items-center gap-14 px-6 pt-14 pb-20 lg:grid-cols-[1.05fr_0.95fr] lg:px-10 lg:pt-20 lg:pb-28">
        <div className="hero-copy">
          <p className="text-eyebrow font-mono text-[11px] font-semibold tracking-[0.16em] uppercase">
            {copy.hero.eyebrow}
          </p>
          <h1 className="font-display text-fg mt-4 max-w-[15ch] text-[48px] leading-[0.95] font-extrabold tracking-[0.005em] text-balance sm:text-[64px] lg:text-[76px]">
            {copy.hero.title}
          </h1>
          <p className="text-fg-muted mt-6 max-w-[54ch] text-[17px] leading-[1.65]">
            {copy.hero.lead}
          </p>
          <div className="mt-9 flex flex-wrap items-center gap-3">
            {signedIn ? (
              <ButtonLink href="/app" size="lg">
                {workspaceLabel}
                <span aria-hidden="true">→</span>
              </ButtonLink>
            ) : (
              <>
                <ButtonLink href="/login" size="lg">
                  {copy.hero.signIn}
                  <span aria-hidden="true">→</span>
                </ButtonLink>
                <ButtonLink href="/register" size="lg" variant="secondary">
                  {copy.hero.register}
                </ButtonLink>
              </>
            )}
          </div>
          <p className="text-fg-soft mt-6 flex items-center gap-2.5 font-mono text-xs">
            <span className="bg-brand-500 inline-block h-[7px] w-3 rounded-[1.5px]" />
            {copy.hero.note}
          </p>
        </div>
        <div className="relative mx-auto w-full max-w-[560px]">
          <HeroWall />
        </div>
      </div>
    </section>
  );
}
