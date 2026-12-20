import Link from "next/link";

import { LogoMark } from "./LogoMark";

type LogoProps = {
  href?: string;
  size?: number;
};

export function Logo({ href = "/", size = 34 }: LogoProps) {
  return (
    <Link
      href={href}
      className="group text-fg inline-flex items-center gap-3"
      aria-label="Bricklayers"
    >
      <LogoMark size={size} animated />
      <span className="font-display text-[22px] leading-none font-extrabold tracking-[0.06em] uppercase">
        Bricklayers
      </span>
    </Link>
  );
}
