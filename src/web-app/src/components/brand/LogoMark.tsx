type LogoMarkProps = {
  size?: number;
  animated?: boolean;
  className?: string;
};

export function LogoMark({
  size = 36,
  animated = false,
  className,
}: LogoMarkProps) {
  return (
    <svg
      viewBox="0 0 56 56"
      width={size}
      height={size}
      aria-hidden="true"
      className={[animated ? "logo-mark-animated" : "", className ?? ""]
        .join(" ")
        .trim()}
    >
      <rect x="4" y="44" width="22" height="11" rx="1.5" fill="#6FBFA4" />
      <rect x="30" y="44" width="22" height="11" rx="1.5" fill="#4A9A80" />
      <rect x="4" y="29.5" width="9" height="11" rx="1.5" fill="#4A9A80" />
      <rect x="17" y="29.5" width="22" height="11" rx="1.5" fill="#6FBFA4" />
      <rect x="43" y="29.5" width="9" height="11" rx="1.5" fill="#4A9A80" />
      <rect x="4" y="15" width="22" height="11" rx="1.5" fill="#6FBFA4" />
      <rect
        className="logo-mark-slot"
        x="31.1"
        y="16.1"
        width="19.8"
        height="8.8"
        rx="1"
        fill="none"
        stroke="#4A9A80"
        strokeWidth="2.2"
        strokeDasharray="3 2.2"
      />
      <g className="logo-mark-drop">
        <rect
          x="30"
          y="1.7"
          width="22"
          height="11"
          rx="1.5"
          fill="#C65D3B"
          transform="rotate(-8 41 7.2)"
        />
      </g>
    </svg>
  );
}
