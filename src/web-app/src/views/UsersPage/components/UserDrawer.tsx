import { useEffect, useRef, useState } from "react";

import type { Role, UpdateUserBody, UserDto } from "~/api/users.types";
import type { AdminCopy } from "~/i18n/admin";
import type { Locale } from "~/i18n/locale";
import {
  useDeleteUser,
  useSaveUser,
  useUser,
  type SaveUserInput,
} from "~/services/users.service";

import { BrickAvatar } from "./BrickAvatar";
import { fullName, relativeTime, shortDate } from "./format";
import { EDITABLE_ROLES, ROLE_BG, ROLE_ON } from "./roles";

type UserDrawerProps = {
  userId: string;
  fallback: UserDto | undefined;
  locale: Locale;
  copy: AdminCopy["drawer"];
  usersCopy: AdminCopy["users"];
  roleLabels: AdminCopy["roles"];
  viewerEmail: string;
  onClose: () => void;
};

type ProfileForm = {
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber: string;
};

const PROFILE_FIELDS: Array<keyof ProfileForm> = [
  "firstName",
  "lastName",
  "email",
  "phoneNumber",
];

const profileOf = (user: UserDto): ProfileForm => ({
  firstName: user.firstName ?? "",
  lastName: user.lastName ?? "",
  email: user.email,
  phoneNumber: user.phoneNumber ?? "",
});

const sameRoles = (a: Role[], b: Role[]) =>
  a.length === b.length && a.every((role) => b.includes(role));

export function UserDrawer(props: UserDrawerProps) {
  const { userId, fallback, copy, onClose } = props;
  const closeRef = useRef<HTMLButtonElement>(null);
  const onCloseRef = useRef(onClose);
  onCloseRef.current = onClose;
  const { data: user, isError } = useUser(userId, {
    errorToast: copy.loadError,
  });
  const current = user ?? fallback;

  useEffect(() => {
    closeRef.current?.focus();
    const onKey = (event: KeyboardEvent) => {
      if (event.key === "Escape") onCloseRef.current();
    };
    document.addEventListener("keydown", onKey);
    document.body.style.overflow = "hidden";
    return () => {
      document.removeEventListener("keydown", onKey);
      document.body.style.overflow = "";
    };
  }, []);

  useEffect(() => {
    if (isError && !current) onCloseRef.current();
  }, [isError, current]);

  return (
    <div className="fixed inset-0 z-40" role="presentation">
      <div
        className="drawer-backdrop absolute inset-0 bg-[#152321]/35"
        onClick={onClose}
        aria-hidden="true"
      />
      <aside
        role="dialog"
        aria-modal="true"
        aria-label={current ? fullName(current) : copy.profile}
        className="drawer-panel border-line bg-surface absolute inset-y-0 right-0 flex w-full max-w-[540px] flex-col border-l shadow-[-24px_0_60px_-30px_var(--toast-shadow)]"
      >
        <button
          ref={closeRef}
          type="button"
          onClick={onClose}
          aria-label={copy.close}
          className="text-fg-soft hover:bg-surface-2 hover:text-fg focus-visible:outline-accent absolute top-5 right-5 grid size-9 place-items-center rounded-md focus-visible:outline-2"
        >
          <svg viewBox="0 0 16 16" width="16" height="16" aria-hidden="true">
            <path
              d="M4 4l8 8M12 4l-8 8"
              stroke="currentColor"
              strokeWidth="1.6"
              strokeLinecap="round"
            />
          </svg>
        </button>
        {current ? (
          <DrawerForm
            key={`${current.id}:${current.updatedAt}`}
            {...props}
            user={current}
          />
        ) : (
          <div className="flex flex-col gap-4 p-8">
            <span className="skeleton h-[34px] w-16 rounded-[3px]" />
            <span className="skeleton h-8 w-64 rounded-sm" />
            <span className="skeleton h-3 w-48 rounded-sm" />
          </div>
        )}
      </aside>
    </div>
  );
}

function DrawerForm({
  user,
  locale,
  copy,
  usersCopy,
  roleLabels,
  viewerEmail,
  onClose,
}: UserDrawerProps & { user: UserDto }) {
  const self = user.email.toLowerCase() === viewerEmail.toLowerCase();
  const name = fullName(user);
  const [profile, setProfile] = useState<ProfileForm>(() => profileOf(user));
  const [roles, setRoles] = useState<Role[]>(user.roles);
  const [locked, setLocked] = useState(user.locked);
  const [confirmDelete, setConfirmDelete] = useState(false);
  const [rolesHint, setRolesHint] = useState(false);

  const save = useSaveUser({
    successToast: { title: copy.saved, description: name },
    errorToast: copy.saveError,
  });
  const remove = useDeleteUser({
    successToast: copy.deleted(name),
    errorToast: copy.deleteError,
  });

  const initial = profileOf(user);
  const changedFields = PROFILE_FIELDS.filter(
    (field) => profile[field].trim() !== initial[field],
  );
  const rolesChanged = !sameRoles(roles, user.roles);
  const lockChanged = locked !== user.locked;
  const changes =
    changedFields.length + (rolesChanged ? 1 : 0) + (lockChanged ? 1 : 0);

  const toggleRole = (role: Role) => {
    if (role === "SUPERADMIN") return;
    const next = roles.includes(role)
      ? roles.filter((item) => item !== role)
      : [...roles, role];
    if (next.length === 0) {
      setRolesHint(true);
      return;
    }
    setRolesHint(false);
    setRoles(next);
  };

  const submit = (event: React.FormEvent) => {
    event.preventDefault();
    if (changes === 0 || save.isPending) return;
    const patch: UpdateUserBody = {};
    for (const field of changedFields) {
      patch[field] = profile[field].trim();
    }
    const input: SaveUserInput = { id: user.id };
    if (changedFields.length > 0) input.profile = patch;
    if (rolesChanged) input.roles = roles;
    if (lockChanged) input.locked = locked;
    save.mutate(input);
  };

  const reset = () => {
    setProfile(initial);
    setRoles(user.roles);
    setLocked(user.locked);
    setRolesHint(false);
  };

  const field = (key: keyof ProfileForm) => ({
    value: profile[key],
    onChange: (event: React.ChangeEvent<HTMLInputElement>) =>
      setProfile((prev) => ({ ...prev, [key]: event.target.value })),
    className: `drawer-input ${
      profile[key].trim() !== initial[key] ? "is-changed" : ""
    }`,
  });

  return (
    <form onSubmit={submit} className="flex min-h-0 flex-1 flex-col">
      <div className="min-h-0 flex-1 overflow-y-auto px-8 pt-8 pb-10">
        <BrickAvatar
          firstName={user.firstName}
          lastName={user.lastName}
          email={user.email}
          roles={user.roles}
          locked={user.locked}
          neverSeen={!user.lastSeenAt}
          size="lg"
        />
        <h2 className="font-display mt-5 pr-10 text-[40px] leading-[1.02] font-extrabold uppercase">
          {name}
        </h2>
        <p className="text-fg-muted mt-2 font-mono text-xs">
          {copy.joined} {shortDate(user.createdAt, locale)} · {copy.lastSeen}{" "}
          {user.lastSeenAt
            ? relativeTime(user.lastSeenAt, locale)
            : usersCopy.never}
        </p>

        <fieldset className="mt-9 flex flex-col gap-4">
          <legend className="drawer-legend">{copy.profile}</legend>
          <div className="grid grid-cols-2 gap-3">
            <label className="drawer-field">
              <span>{copy.firstName}</span>
              <input
                {...field("firstName")}
                maxLength={100}
                autoComplete="off"
              />
            </label>
            <label className="drawer-field">
              <span>{copy.lastName}</span>
              <input
                {...field("lastName")}
                maxLength={100}
                autoComplete="off"
              />
            </label>
          </div>
          <label className="drawer-field">
            <span>{copy.email}</span>
            <input
              {...field("email")}
              type="email"
              maxLength={255}
              autoComplete="off"
            />
            <small>{copy.emailHint}</small>
          </label>
          <label className="drawer-field">
            <span>{copy.phone}</span>
            <input
              {...field("phoneNumber")}
              type="tel"
              maxLength={32}
              placeholder={copy.phonePlaceholder}
              autoComplete="off"
              className={`${field("phoneNumber").className} font-mono`}
            />
          </label>
        </fieldset>

        <fieldset className="mt-9">
          <legend className="drawer-legend">{copy.rolesTitle}</legend>
          <p className="text-fg-muted -mt-1 mb-4 text-[13px]">
            {copy.rolesHint}
          </p>
          <div className="grid grid-cols-2 gap-2.5">
            {EDITABLE_ROLES.map((role) => {
              const on = roles.includes(role);
              const disabled = role === "SUPERADMIN";
              return (
                <button
                  key={role}
                  type="button"
                  role="switch"
                  aria-checked={on}
                  disabled={disabled}
                  onClick={() => toggleRole(role)}
                  className={`role-toggle flex h-12 items-center justify-between gap-2 rounded-[4px] px-3.5 text-left text-sm font-semibold transition ${
                    on
                      ? `${ROLE_BG[role]} ${ROLE_ON[role]} is-on`
                      : "border-line-strong text-fg-muted hover:border-fg-soft hover:text-fg border-[1.5px] border-dashed"
                  } ${disabled ? "cursor-not-allowed opacity-60" : ""}`}
                >
                  <span>{roleLabels[role]}</span>
                  <span className="font-sans text-[13px] font-medium opacity-90">
                    {disabled ? copy.onlyOne : on ? "✓" : "+"}
                  </span>
                </button>
              );
            })}
          </div>
          <p
            className={`mt-3 text-[13px] ${rolesHint ? "text-clay-500 font-medium" : "text-fg-soft"}`}
            aria-live="polite"
          >
            {rolesHint ? copy.atLeastOne : copy.rolesNote}
          </p>
        </fieldset>

        <fieldset className="mt-9">
          <legend className="drawer-legend">{copy.access}</legend>
          <div className="border-line flex items-start justify-between gap-6 rounded-md border p-4">
            <div>
              <p className="text-sm font-semibold">{copy.lockTitle}</p>
              <p className="text-fg-muted mt-1 text-[13px]">
                {self
                  ? copy.selfNote
                  : locked
                    ? copy.lockedText
                    : copy.lockText}
              </p>
            </div>
            <button
              type="button"
              role="switch"
              aria-checked={locked}
              aria-label={copy.lockTitle}
              disabled={self}
              onClick={() => setLocked((value) => !value)}
              className={`lock-switch relative h-6 w-11 shrink-0 rounded-full transition-colors disabled:opacity-40 ${
                locked ? "bg-clay-500" : "bg-line-strong"
              }`}
            >
              <span
                className={`absolute top-1 left-1 h-4 w-4 rounded-[3px] bg-white transition-transform ${
                  locked ? "translate-x-5 -rotate-[10deg]" : ""
                }`}
              />
            </button>
          </div>

          {!self &&
            (confirmDelete ? (
              <div className="border-clay-500/40 bg-clay-500/5 mt-4 rounded-md border p-4">
                <p className="text-sm font-semibold">
                  {copy.deleteConfirm(name)}
                </p>
                <p className="text-fg-muted mt-1 text-[13px]">
                  {copy.deleteConfirmText}
                </p>
                <div className="mt-3 flex gap-2">
                  <button
                    type="button"
                    disabled={remove.isPending}
                    onClick={() =>
                      remove.mutate(user.id, { onSuccess: onClose })
                    }
                    className="bg-clay-500 rounded-md px-4 py-2 text-[13px] font-semibold text-white hover:brightness-95 disabled:opacity-60"
                  >
                    {copy.deleteYes}
                  </button>
                  <button
                    type="button"
                    onClick={() => setConfirmDelete(false)}
                    className="hover:bg-surface-2 rounded-md px-4 py-2 text-[13px] font-medium"
                  >
                    {copy.cancel}
                  </button>
                </div>
              </div>
            ) : (
              <button
                type="button"
                onClick={() => setConfirmDelete(true)}
                className="text-clay-500 mt-4 text-left text-sm font-semibold hover:underline"
              >
                {copy.deleteTitle}
                <span className="text-fg-muted mt-0.5 block text-[13px] font-normal no-underline">
                  {copy.deleteText}
                </span>
              </button>
            ))}
        </fieldset>
      </div>

      <footer className="border-line bg-surface flex items-center justify-between gap-4 border-t px-8 py-4">
        <p
          className={`font-mono text-xs ${changes > 0 ? "text-clay-500" : "text-fg-soft"}`}
          aria-live="polite"
        >
          {changes > 0 ? copy.unsaved(changes) : copy.noChanges}
        </p>
        <div className="flex gap-2">
          <button
            type="button"
            onClick={changes > 0 ? reset : onClose}
            className="hover:bg-surface-2 rounded-md px-4 py-2.5 text-sm font-medium"
          >
            {copy.cancel}
          </button>
          <button
            type="submit"
            disabled={changes === 0 || save.isPending}
            className="bg-accent text-on-accent hover:bg-accent-hover rounded-md px-5 py-2.5 text-sm font-semibold transition-colors disabled:opacity-45"
          >
            {save.isPending ? copy.saving : copy.save}
          </button>
        </div>
      </footer>
    </form>
  );
}
