import type { LandingCopy } from "~/i18n/landing";

import { Reveal } from "./Reveal";

export function Steps({ copy }: { copy: LandingCopy }) {
  return (
    <section id="how" className="border-line bg-surface scroll-mt-24 border-t">
      <div className="mx-auto max-w-[1240px] px-6 py-20 lg:px-10 lg:py-28">
        <Reveal>
          <p className="text-eyebrow font-mono text-[11px] font-semibold tracking-[0.16em] uppercase">
            {copy.how.eyebrow}
          </p>
          <h2 className="font-display text-fg mt-3 text-[44px] leading-none font-extrabold sm:text-[56px]">
            {copy.how.title}
          </h2>
        </Reveal>
        <ol className="mt-14 grid gap-4 md:grid-cols-3">
          {copy.how.steps.map((step, index) => (
            <Reveal
              as="li"
              key={step.title}
              delay={index * 120}
              className="step relative"
            >
              <div className="step-brick border-line bg-bg flex h-full flex-col rounded-[6px] border p-7">
                <span className="text-fg-soft font-mono text-xs font-medium">
                  {String(index + 1).padStart(2, "0")}
                </span>
                <h3 className="text-fg mt-8 text-xl font-semibold">
                  {step.title}
                </h3>
                <p className="text-fg-muted mt-2 text-[15px] leading-relaxed">
                  {step.text}
                </p>
                <span
                  className="step-course mt-8 flex gap-1"
                  aria-hidden="true"
                >
                  {Array.from({ length: 3 }, (_, i) => (
                    <i
                      key={i}
                      className={[
                        "block h-2 flex-1 rounded-[2px]",
                        i <= index
                          ? "bg-brand-500"
                          : "border-line-strong border border-dashed",
                      ].join(" ")}
                    />
                  ))}
                </span>
              </div>
            </Reveal>
          ))}
        </ol>
      </div>
    </section>
  );
}
