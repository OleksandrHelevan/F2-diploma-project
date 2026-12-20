type StatusMarkProps = {
  status: "active" | "locked" | "neverSeen";
  label: string;
};

export function StatusMark({ status, label }: StatusMarkProps) {
  return (
    <span className="inline-flex items-center gap-2 text-[13px] font-medium">
      {status === "active" && (
        <span
          className="bg-brand-500 h-[7px] w-3 rounded-[1.5px]"
          aria-hidden="true"
        />
      )}
      {status === "locked" && (
        <span
          className="bg-clay-500 h-[7px] w-3 -rotate-[10deg] rounded-[1.5px]"
          aria-hidden="true"
        />
      )}
      {status === "neverSeen" && (
        <span
          className="border-fg-soft h-[7px] w-3 rounded-[1.5px] border border-dashed"
          aria-hidden="true"
        />
      )}
      <span
        className={
          status === "locked"
            ? "text-clay-500"
            : status === "neverSeen"
              ? "text-fg-muted"
              : "text-fg"
        }
      >
        {label}
      </span>
    </span>
  );
}
