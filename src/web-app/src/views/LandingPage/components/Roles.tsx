import type { LandingCopy, RoleKey } from "~/i18n/landing";

import { Reveal } from "./Reveal";

const ROLE_CLASS: Record<RoleKey, string> = {
  customer: "bg-role-customer",
  foreman: "bg-role-foreman",
  builder: "bg-role-builder",
  supplier: "bg-role-supplier",
  admin: "bg-role-admin",
};

export function Roles({ copy }: { copy: LandingCopy }) {
  return (
    <section id="roles" className="scroll-mt-24">
      <div className="mx-auto max-w-[1240px] px-6 py-20 lg:px-10 lg:py-28">
        <Reveal>
          <p className="text-eyebrow font-mono text-[11px] font-semibold tracking-[0.16em] uppercase">
            {copy.roles.eyebrow}
          </p>
          <h2 className="font-display text-fg mt-3 max-w-[18ch] text-[44px] leading-none font-extrabold sm:text-[56px]">
            {copy.roles.title}
          </h2>
        </Reveal>
        <ul className="mt-14 grid gap-x-8 gap-y-10 sm:grid-cols-2 lg:grid-cols-5">
          {copy.roles.items.map((role, index) => (
            <Reveal as="li" key={role.key} delay={index * 90} className="role">
              <span
                className={`role-brick block h-[26px] w-[64px] rounded-[3px] ${ROLE_CLASS[role.key]}`}
                aria-hidden="true"
              />
              <h3 className="text-fg mt-5 text-[17px] font-semibold">
                {role.name}
              </h3>
              <p className="text-fg-muted mt-1.5 text-[15px] leading-relaxed">
                {role.text}
              </p>
            </Reveal>
          ))}
        </ul>
      </div>
    </section>
  );
}
