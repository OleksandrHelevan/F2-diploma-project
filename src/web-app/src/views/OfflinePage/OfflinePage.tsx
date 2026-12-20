import Head from "next/head";

export default function OfflinePage() {
  return (
    <>
      <Head>
        <title>Offline · Bricklayers</title>
      </Head>
      <main className="flex min-h-screen flex-col items-center justify-center gap-6 bg-[#F3FAF8] px-6 text-center text-[#152321]">
        <svg viewBox="0 0 56 56" width="72" height="72" aria-hidden="true">
          <rect x="4" y="44" width="22" height="11" rx="1.5" fill="#6FBFA4" />
          <rect x="30" y="44" width="22" height="11" rx="1.5" fill="#4A9A80" />
          <rect x="4" y="29.5" width="9" height="11" rx="1.5" fill="#4A9A80" />
          <rect
            x="17"
            y="29.5"
            width="22"
            height="11"
            rx="1.5"
            fill="#6FBFA4"
          />
          <rect x="43" y="29.5" width="9" height="11" rx="1.5" fill="#4A9A80" />
          <rect x="4" y="15" width="22" height="11" rx="1.5" fill="#6FBFA4" />
          <rect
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
          <rect
            x="30"
            y="1.7"
            width="22"
            height="11"
            rx="1.5"
            fill="#C65D3B"
            transform="rotate(-8 41 7.2)"
          />
        </svg>
        <h1 className="text-3xl font-bold tracking-tight">You are offline</h1>
        <p className="max-w-sm text-base text-[#152321]/70">
          Bricklayers needs a connection to load this page. Check your network
          and try again.
        </p>
        <button
          type="button"
          onClick={() => window.location.reload()}
          className="rounded-md bg-[#2F7D66] px-5 py-2.5 font-medium text-white hover:bg-[#23604E] focus:outline-none focus-visible:ring-2 focus-visible:ring-[#C65D3B] focus-visible:ring-offset-2"
        >
          Try again
        </button>
      </main>
    </>
  );
}
