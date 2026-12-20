import type { Locale } from "~/i18n/locale";

export function Flag({ locale }: { locale: Locale }) {
  if (locale === "uk") {
    return (
      <svg
        viewBox="0 0 21 14"
        className="h-3.5 w-[21px] rounded-[3px]"
        aria-hidden="true"
      >
        <rect width="21" height="7" fill="#0057B7" />
        <rect y="7" width="21" height="7" fill="#FFD700" />
      </svg>
    );
  }
  return (
    <svg
      viewBox="0 0 60 40"
      className="h-3.5 w-[21px] rounded-[3px]"
      aria-hidden="true"
    >
      <rect width="60" height="40" fill="#012169" />
      <path d="M0 0L60 40M60 0L0 40" stroke="#fff" strokeWidth="8" />
      <path d="M0 0L60 40M60 0L0 40" stroke="#C8102E" strokeWidth="3" />
      <path d="M30 0V40M0 20H60" stroke="#fff" strokeWidth="12" />
      <path d="M30 0V40M0 20H60" stroke="#C8102E" strokeWidth="7" />
    </svg>
  );
}
