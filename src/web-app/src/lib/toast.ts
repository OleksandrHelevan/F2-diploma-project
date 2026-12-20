export type ToastTone = "success" | "error" | "info";

export type Toast = {
  id: number;
  tone: ToastTone;
  title: string;
  description?: string;
  duration: number;
};

type ToastInput = {
  title: string;
  description?: string;
  duration?: number;
};

type Listener = () => void;

const MAX_VISIBLE = 4;
const DEFAULT_DURATION: Record<ToastTone, number> = {
  success: 3500,
  info: 4000,
  error: 6000,
};

let toasts: Toast[] = [];
let nextId = 1;
const listeners = new Set<Listener>();

const emit = () => {
  for (const listener of listeners) {
    listener();
  }
};

const push = (tone: ToastTone, input: ToastInput | string) => {
  const value = typeof input === "string" ? { title: input } : input;
  const duplicate = toasts.find(
    (item) =>
      item.tone === tone &&
      item.title === value.title &&
      item.description === value.description,
  );
  if (duplicate) {
    return duplicate.id;
  }
  const toast: Toast = {
    id: nextId++,
    tone,
    title: value.title,
    description: value.description,
    duration: value.duration ?? DEFAULT_DURATION[tone],
  };
  toasts = [...toasts, toast].slice(-MAX_VISIBLE);
  emit();
  return toast.id;
};

export const toast = {
  success: (input: ToastInput | string) => push("success", input),
  error: (input: ToastInput | string) => push("error", input),
  info: (input: ToastInput | string) => push("info", input),
  dismiss: (id: number) => {
    toasts = toasts.filter((item) => item.id !== id);
    emit();
  },
};

export const toastStore = {
  subscribe: (listener: Listener) => {
    listeners.add(listener);
    return () => {
      listeners.delete(listener);
    };
  },
  getSnapshot: () => toasts,
  getServerSnapshot: (): Toast[] => [],
};
