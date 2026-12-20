import { useState, useSyncExternalStore } from "react";

import { toast, toastStore, type Toast } from "~/lib/toast";

function ToastItem({ item, closeLabel }: { item: Toast; closeLabel: string }) {
  const [leaving, setLeaving] = useState(false);

  const close = () => setLeaving(true);

  return (
    <li
      role={item.tone === "error" ? "alert" : "status"}
      data-tone={item.tone}
      data-leaving={leaving ? "true" : undefined}
      onAnimationEnd={(event) => {
        if (event.target === event.currentTarget && leaving) {
          toast.dismiss(item.id);
        }
      }}
      className="toast group border-line bg-surface text-fg pointer-events-auto relative flex w-full items-start gap-3 overflow-hidden rounded-lg border py-3.5 pr-10 pl-4 shadow-[0_14px_40px_-18px_var(--toast-shadow)]"
    >
      <span className="toast-brick mt-[5px]" aria-hidden="true" />
      <div className="min-w-0 flex-1">
        <p className="text-sm leading-5 font-semibold">{item.title}</p>
        {item.description && (
          <p className="text-fg-muted mt-0.5 text-[13px] leading-5 break-words">
            {item.description}
          </p>
        )}
      </div>
      <button
        type="button"
        onClick={close}
        aria-label={closeLabel}
        className="text-fg-soft hover:bg-surface-2 hover:text-fg focus-visible:outline-accent absolute top-2.5 right-2.5 grid size-7 place-items-center rounded-md focus-visible:outline-2"
      >
        <svg viewBox="0 0 16 16" width="14" height="14" aria-hidden="true">
          <path
            d="M4 4l8 8M12 4l-8 8"
            stroke="currentColor"
            strokeWidth="1.6"
            strokeLinecap="round"
          />
        </svg>
      </button>
      <span
        className="toast-timer"
        style={
          { "--toast-duration": `${item.duration}ms` } as React.CSSProperties
        }
        onAnimationEnd={(event) => {
          event.stopPropagation();
          close();
        }}
        aria-hidden="true"
      />
    </li>
  );
}

const LABELS: Record<string, { region: string; close: string }> = {
  en: { region: "Notifications", close: "Close" },
  uk: { region: "Сповіщення", close: "Закрити" },
};

export function Toaster({ locale = "en" }: { locale?: string }) {
  const labels = LABELS[locale] ?? LABELS.en!;
  const items = useSyncExternalStore(
    toastStore.subscribe,
    toastStore.getSnapshot,
    toastStore.getServerSnapshot,
  );

  return (
    <section
      aria-label={labels.region}
      className="pointer-events-none fixed inset-x-3 top-3 z-[60] sm:inset-x-auto sm:top-auto sm:bottom-5 sm:left-5 sm:w-[380px]"
    >
      <ol className="flex flex-col gap-2.5">
        {items.map((item) => (
          <ToastItem key={item.id} item={item} closeLabel={labels.close} />
        ))}
      </ol>
    </section>
  );
}
