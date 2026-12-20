import type { Locale } from "./locale";

export type LandingCopy = {
  meta: { title: string; description: string };
  nav: { how: string; roles: string; signIn: string; openWorkspace: string };
  hero: {
    eyebrow: string;
    title: string;
    lead: string;
    signIn: string;
    register: string;
    note: string;
  };
  how: {
    eyebrow: string;
    title: string;
    steps: { title: string; text: string }[];
  };
  roles: {
    eyebrow: string;
    title: string;
    items: { key: RoleKey; name: string; text: string }[];
  };
  cta: { title: string; text: string; signIn: string; register: string };
  footer: { rights: string; languages: string; theme: string };
};

export type RoleKey = "customer" | "foreman" | "builder" | "supplier" | "admin";

const en: LandingCopy = {
  meta: {
    title: "Bricklayers · Construction platform",
    description:
      "Sites, crews and materials in one place for customers, foremen, builders and suppliers.",
  },
  nav: {
    how: "How it works",
    roles: "Who it's for",
    signIn: "Sign in",
    openWorkspace: "Open workspace",
  },
  hero: {
    eyebrow: "Construction platform",
    title: "Sites, crews and materials in one place.",
    lead: "Bricklayers connects customers, foremen, builders and suppliers, so every job moves from request to handover without lost calls and scattered spreadsheets.",
    signIn: "Sign in",
    register: "Create an account",
    note: "One account for every role on site",
  },
  how: {
    eyebrow: "How it works",
    title: "From request to handover",
    steps: [
      {
        title: "Describe the job",
        text: "A customer posts a site: what to build, where and by when.",
      },
      {
        title: "Assemble the crew",
        text: "A foreman picks builders and splits the work into clear tasks.",
      },
      {
        title: "Bring the materials",
        text: "Suppliers get the order and deliver straight to the site.",
      },
    ],
  },
  roles: {
    eyebrow: "Who it's for",
    title: "One wall, five kinds of bricks",
    items: [
      {
        key: "customer",
        name: "Customer",
        text: "Posts a site and follows progress without phone calls.",
      },
      {
        key: "foreman",
        name: "Foreman",
        text: "Runs the crew, the plan and the deadlines.",
      },
      {
        key: "builder",
        name: "Builder",
        text: "Sees today's tasks and the site they lead to.",
      },
      {
        key: "supplier",
        name: "Supplier",
        text: "Receives orders and plans deliveries.",
      },
      {
        key: "admin",
        name: "Company admin",
        text: "Manages the team and who can do what.",
      },
    ],
  },
  cta: {
    title: "Ready to lay the first brick?",
    text: "Sign in with your work email or create an account in under a minute.",
    signIn: "Sign in",
    register: "Create an account",
  },
  footer: {
    rights: "Bricklayers",
    languages: "Language",
    theme: "Toggle dark theme",
  },
};

const uk: LandingCopy = {
  meta: {
    title: "Bricklayers · Будівельна платформа",
    description:
      "Об'єкти, бригади й матеріали в одному місці для замовників, виконробів, будівельників і постачальників.",
  },
  nav: {
    how: "Як це працює",
    roles: "Для кого",
    signIn: "Увійти",
    openWorkspace: "Відкрити кабінет",
  },
  hero: {
    eyebrow: "Будівельна платформа",
    title: "Об'єкти, бригади й матеріали в одному місці.",
    lead: "Bricklayers поєднує замовників, виконробів, будівельників і постачальників, щоб кожна робота йшла від заявки до здачі без загублених дзвінків і розрізнених таблиць.",
    signIn: "Увійти",
    register: "Створити акаунт",
    note: "Один акаунт для будь-якої ролі на об'єкті",
  },
  how: {
    eyebrow: "Як це працює",
    title: "Від заявки до здачі",
    steps: [
      {
        title: "Опишіть роботу",
        text: "Замовник створює об'єкт: що будувати, де і до якого терміну.",
      },
      {
        title: "Зберіть бригаду",
        text: "Виконроб обирає будівельників і ділить роботу на зрозумілі задачі.",
      },
      {
        title: "Привезіть матеріали",
        text: "Постачальники отримують замовлення й доставляють просто на об'єкт.",
      },
    ],
  },
  roles: {
    eyebrow: "Для кого",
    title: "Одна стіна — п'ять видів цеглин",
    items: [
      {
        key: "customer",
        name: "Замовник",
        text: "Створює об'єкт і стежить за ходом робіт без дзвінків.",
      },
      {
        key: "foreman",
        name: "Виконроб",
        text: "Керує бригадою, планом і термінами.",
      },
      {
        key: "builder",
        name: "Будівельник",
        text: "Бачить задачі на сьогодні й об'єкт, до якого вони ведуть.",
      },
      {
        key: "supplier",
        name: "Постачальник",
        text: "Отримує замовлення й планує доставки.",
      },
      {
        key: "admin",
        name: "Адмін компанії",
        text: "Керує командою і тим, хто що може робити.",
      },
    ],
  },
  cta: {
    title: "Готові покласти першу цеглину?",
    text: "Увійдіть з робочою поштою або створіть акаунт менш ніж за хвилину.",
    signIn: "Увійти",
    register: "Створити акаунт",
  },
  footer: {
    rights: "Bricklayers",
    languages: "Мова",
    theme: "Перемкнути темну тему",
  },
};

export const landingCopy: Record<Locale, LandingCopy> = { en, uk };
