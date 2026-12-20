import type { Role } from "~/api/users.types";

import type { Locale } from "./locale";

export type AdminCopy = {
  shell: {
    overview: string;
    users: string;
    signOut: string;
    signingOut: string;
    language: string;
    theme: string;
    menu: string;
  };
  roles: Record<Role, string>;
  users: {
    title: string;
    metaTitle: string;
    summary: (stats: { seen: number; locked: number; registering: number }) => {
      text: string;
      highlights: Array<{ value: string; tone: "strong" | "clay" }>;
    };
    exportCsv: string;
    exporting: string;
    wallLabel: string;
    wallHint: string;
    clearRole: string;
    tabs: { all: string; active: string; locked: string; neverSeen: string };
    searchPlaceholder: string;
    sort: {
      label: string;
      newest: string;
      oldest: string;
      name: string;
      lastSeen: string;
    };
    columns: {
      person: string;
      roles: string;
      phone: string;
      status: string;
      lastSeen: string;
      joined: string;
    };
    status: { active: string; locked: string; neverSeen: string };
    never: string;
    edit: string;
    unlock: string;
    you: string;
    range: (from: number, to: number, total: number) => string;
    previous: string;
    next: string;
    pageOf: (page: number, pages: number) => string;
    emptyTitle: string;
    emptyText: string;
    resetFilters: string;
    loadError: string;
    retry: string;
    statsError: string;
    unlocked: (name: string) => string;
    unlockError: string;
    exported: (count: number) => string;
    exportError: string;
    workspaceTitle: string;
    workspaceGreeting: (name: string) => string;
    workspaceText: string;
    workspaceUsersLink: string;
  };
  drawer: {
    close: string;
    joined: string;
    lastSeen: string;
    profile: string;
    firstName: string;
    lastName: string;
    email: string;
    emailHint: string;
    phone: string;
    phonePlaceholder: string;
    rolesTitle: string;
    rolesHint: string;
    rolesNote: string;
    onlyOne: string;
    atLeastOne: string;
    access: string;
    lockTitle: string;
    lockText: string;
    lockedText: string;
    selfNote: string;
    deleteTitle: string;
    deleteText: string;
    deleteConfirm: (name: string) => string;
    deleteConfirmText: string;
    deleteYes: string;
    unsaved: (count: number) => string;
    noChanges: string;
    cancel: string;
    save: string;
    saving: string;
    saved: string;
    genericError: string;
    saveError: string;
    deleted: (name: string) => string;
    deleteError: string;
    loadError: string;
  };
};

const en: AdminCopy = {
  shell: {
    overview: "Overview",
    users: "Users",
    signOut: "Sign out",
    signingOut: "Signing out…",
    language: "Language",
    theme: "Toggle dark theme",
    menu: "Account",
  },
  roles: {
    SUPERADMIN: "Superadmin",
    COMPANY_ADMIN: "Company admin",
    FOREMAN: "Foreman",
    BUILDER: "Builder",
    SUPPLIER: "Supplier",
    CUSTOMER: "Customer",
  },
  users: {
    title: "Users",
    metaTitle: "Users · Bricklayers",
    summary: ({ seen, locked, registering }) => {
      const a = `${seen} ${seen === 1 ? "person" : "people"}`;
      const b = `${locked} ${locked === 1 ? "account is" : "accounts are"} locked`;
      const c = `${registering} ${registering === 1 ? "is" : "are"} signing up`;
      return {
        text: `${a} signed in during the last 24 hours. ${b}, and ${c} right now.`,
        highlights: [
          { value: a, tone: "strong" },
          { value: b, tone: "clay" },
          { value: c, tone: "strong" },
        ],
      };
    },
    exportCsv: "Export CSV",
    exporting: "Exporting…",
    wallLabel: "Who is on the wall",
    wallHint: "Click a brick to filter",
    clearRole: "Show everyone",
    tabs: {
      all: "All",
      active: "Active",
      locked: "Locked",
      neverSeen: "Never signed in",
    },
    searchPlaceholder: "Name or email",
    sort: {
      label: "Sort",
      newest: "Newest first",
      oldest: "Oldest first",
      name: "Name A–Z",
      lastSeen: "Recently seen",
    },
    columns: {
      person: "Person",
      roles: "Roles",
      phone: "Phone",
      status: "Status",
      lastSeen: "Last seen",
      joined: "Joined",
    },
    status: {
      active: "Active",
      locked: "Locked",
      neverSeen: "Never signed in",
    },
    never: "never",
    edit: "Edit →",
    unlock: "Unlock",
    you: "you",
    range: (from, to, total) => `${from}–${to} of ${total}`,
    previous: "← Previous",
    next: "Next →",
    pageOf: (page, pages) => `Page ${page} of ${pages}`,
    emptyTitle: "No one matches these filters",
    emptyText: "Try another name or clear the filters.",
    resetFilters: "Clear filters",
    loadError: "Could not load users. Try again in a moment.",
    retry: "Try again",
    statsError: "Could not load the numbers",
    unlocked: (name) => `${name} can sign in again`,
    unlockError: "Could not unlock the account",
    exported: (count) =>
      `Exported ${count} ${count === 1 ? "person" : "people"}`,
    exportError: "Could not export users",
    workspaceTitle: "Workspace · Bricklayers",
    workspaceGreeting: (name) => `Welcome, ${name}`,
    workspaceText: "Your sites, crews and orders will live here.",
    workspaceUsersLink: "Manage users →",
  },
  drawer: {
    close: "Close",
    joined: "joined",
    lastSeen: "last seen",
    profile: "Profile",
    firstName: "First name",
    lastName: "Last name",
    email: "Email",
    emailHint: "This is also the sign-in, so they log in with the new one.",
    phone: "Phone",
    phonePlaceholder: "+380 …",
    rolesTitle: "Roles",
    rolesHint: "Lay the bricks this person works with.",
    rolesNote:
      "New roles reach their token on the next refresh, within about 5 minutes.",
    onlyOne: "only one",
    atLeastOne: "Keep at least one role.",
    access: "Access",
    lockTitle: "Lock account",
    lockText: "Signs them out everywhere and blocks new sign-ins.",
    lockedText: "Locked. They cannot sign in until you unlock the account.",
    selfNote: "You cannot lock or delete your own account.",
    deleteTitle: "Delete this user…",
    deleteText:
      "Removes the sign-in and the profile. Other services are told the user is gone.",
    deleteConfirm: (name) => `Delete ${name}?`,
    deleteConfirmText: "This cannot be undone.",
    deleteYes: "Delete",
    unsaved: (count) =>
      `${count} unsaved ${count === 1 ? "change" : "changes"}`,
    noChanges: "No changes",
    cancel: "Cancel",
    save: "Save changes",
    saving: "Saving…",
    saved: "Saved",
    genericError: "Something went wrong. Try again.",
    saveError: "Changes were not saved",
    deleted: (name) => `${name} was deleted`,
    deleteError: "Could not delete the user",
    loadError: "Could not load this user",
  },
};

const plural = (n: number, one: string, few: string, many: string) => {
  const mod10 = n % 10;
  const mod100 = n % 100;
  if (mod10 === 1 && mod100 !== 11) return one;
  if (mod10 >= 2 && mod10 <= 4 && (mod100 < 12 || mod100 > 14)) return few;
  return many;
};

const uk: AdminCopy = {
  shell: {
    overview: "Огляд",
    users: "Користувачі",
    signOut: "Вийти",
    signingOut: "Виходимо…",
    language: "Мова",
    theme: "Перемкнути темну тему",
    menu: "Обліковий запис",
  },
  roles: {
    SUPERADMIN: "Суперадмін",
    COMPANY_ADMIN: "Адмін компанії",
    FOREMAN: "Виконроб",
    BUILDER: "Будівельник",
    SUPPLIER: "Постачальник",
    CUSTOMER: "Замовник",
  },
  users: {
    title: "Користувачі",
    metaTitle: "Користувачі · Bricklayers",
    summary: ({ seen, locked, registering }) => {
      const a = `${seen} ${plural(seen, "людина заходила", "людини заходили", "людей заходили")}`;
      const b = `${locked} ${plural(locked, "акаунт заблоковано", "акаунти заблоковано", "акаунтів заблоковано")}`;
      const c = `${registering} ${plural(registering, "реєструється", "реєструються", "реєструються")}`;
      return {
        text: `За останні 24 години ${a}. ${b}, а ${c} просто зараз.`,
        highlights: [
          { value: a, tone: "strong" },
          { value: b, tone: "clay" },
          { value: c, tone: "strong" },
        ],
      };
    },
    exportCsv: "Експорт CSV",
    exporting: "Експортуємо…",
    wallLabel: "Хто на стіні",
    wallHint: "Натисніть цеглину, щоб відфільтрувати",
    clearRole: "Показати всіх",
    tabs: {
      all: "Усі",
      active: "Активні",
      locked: "Заблоковані",
      neverSeen: "Ще не входили",
    },
    searchPlaceholder: "Ім'я або пошта",
    sort: {
      label: "Сортування",
      newest: "Спершу нові",
      oldest: "Спершу старі",
      name: "За іменем",
      lastSeen: "Нещодавно заходили",
    },
    columns: {
      person: "Людина",
      roles: "Ролі",
      phone: "Телефон",
      status: "Статус",
      lastSeen: "Останній вхід",
      joined: "Доданий",
    },
    status: {
      active: "Активний",
      locked: "Заблокований",
      neverSeen: "Ще не входив",
    },
    never: "ніколи",
    edit: "Змінити →",
    unlock: "Розблокувати",
    you: "ви",
    range: (from, to, total) => `${from}–${to} з ${total}`,
    previous: "← Назад",
    next: "Далі →",
    pageOf: (page, pages) => `Сторінка ${page} з ${pages}`,
    emptyTitle: "Нікого не знайдено",
    emptyText: "Спробуйте інше ім'я або скиньте фільтри.",
    resetFilters: "Скинути фільтри",
    loadError: "Не вдалося завантажити користувачів. Спробуйте ще раз за мить.",
    retry: "Спробувати ще раз",
    statsError: "Не вдалося завантажити статистику",
    unlocked: (name) => `${name} знову може увійти`,
    unlockError: "Не вдалося розблокувати акаунт",
    exported: (count) =>
      `Експортовано ${count} ${plural(count, "людину", "людини", "людей")}`,
    exportError: "Не вдалося експортувати користувачів",
    workspaceTitle: "Кабінет · Bricklayers",
    workspaceGreeting: (name) => `Вітаємо, ${name}`,
    workspaceText: "Тут будуть ваші об'єкти, бригади й замовлення.",
    workspaceUsersLink: "Керувати користувачами →",
  },
  drawer: {
    close: "Закрити",
    joined: "доданий",
    lastSeen: "останній вхід",
    profile: "Профіль",
    firstName: "Ім'я",
    lastName: "Прізвище",
    email: "Пошта",
    emailHint: "Це також логін, тож входити доведеться з новою поштою.",
    phone: "Телефон",
    phonePlaceholder: "+380 …",
    rolesTitle: "Ролі",
    rolesHint: "Покладіть цеглини, з якими працює ця людина.",
    rolesNote:
      "Нові ролі потраплять у токен після оновлення, приблизно за 5 хвилин.",
    onlyOne: "лише один",
    atLeastOne: "Залиште хоча б одну роль.",
    access: "Доступ",
    lockTitle: "Заблокувати акаунт",
    lockText: "Завершує всі сесії та забороняє нові входи.",
    lockedText: "Заблоковано. Увійти не вийде, доки ви не розблокуєте акаунт.",
    selfNote: "Свій акаунт не можна заблокувати чи видалити.",
    deleteTitle: "Видалити користувача…",
    deleteText:
      "Видаляє логін і профіль. Інші сервіси дізнаються, що користувача більше немає.",
    deleteConfirm: (name) => `Видалити ${name}?`,
    deleteConfirmText: "Цю дію не можна скасувати.",
    deleteYes: "Видалити",
    unsaved: (count) =>
      `${count} ${plural(count, "незбережена зміна", "незбережені зміни", "незбережених змін")}`,
    noChanges: "Змін немає",
    cancel: "Скасувати",
    save: "Зберегти",
    saving: "Зберігаємо…",
    saved: "Збережено",
    genericError: "Щось пішло не так. Спробуйте ще раз.",
    saveError: "Зміни не збережено",
    deleted: (name) => `${name} видалено`,
    deleteError: "Не вдалося видалити користувача",
    loadError: "Не вдалося завантажити користувача",
  },
};

export const adminCopy: Record<Locale, AdminCopy> = { en, uk };
