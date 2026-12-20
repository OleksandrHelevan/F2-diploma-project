import { ButtonLink } from "~/components/ui/Button";
import type { LandingCopy } from "~/i18n/landing";

import { Reveal } from "./Reveal";

type CtaBandProps = {
  copy: LandingCopy;
  signedIn: boolean;
  workspaceLabel: string;
};

export function CtaBand({ copy, signedIn, workspaceLabel }: CtaBandProps) {
  return (
    <section className="px-6 pb-20 lg:px-10">
      <Reveal className="cta-band bg-band relative mx-auto max-w-[1240px] overflow-hidden rounded-[10px] px-8 py-14 sm:px-14 sm:py-16">
        <span className="cta-brick" aria-hidden="true" />
        <div className="relative flex flex-col gap-8 lg:flex-row lg:items-end lg:justify-between">
          <div>
            <h2 className="font-display text-band-fg max-w-[16ch] text-[40px] leading-none font-extrabold sm:text-[52px]">
              {copy.cta.title}
            </h2>
            <p className="text-band-muted mt-4 max-w-[48ch] text-base">
              {copy.cta.text}
            </p>
          </div>
          <div className="flex flex-wrap gap-3">
            {signedIn ? (
              <ButtonLink href="/app" size="lg">
                {workspaceLabel}
              </ButtonLink>
            ) : (
              <>
                <ButtonLink href="/login" size="lg">
                  {copy.cta.signIn}
                </ButtonLink>
                <ButtonLink href="/register" size="lg" variant="inverse">
                  {copy.cta.register}
                </ButtonLink>
              </>
            )}
          </div>
        </div>
      </Reveal>
    </section>
  );
}
