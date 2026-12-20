import { QueryClientProvider } from "@tanstack/react-query";
import { type AppType } from "next/app";
import {
  Big_Shoulders,
  IBM_Plex_Mono,
  IBM_Plex_Sans,
  Oswald,
} from "next/font/google";
import { useState } from "react";

import { Toaster } from "~/components/toast/Toaster";
import { makeQueryClient } from "~/lib/query-client";

import "~/styles/globals.css";

const display = Big_Shoulders({
  subsets: ["latin", "latin-ext"],
  axes: ["opsz"],
  variable: "--font-big-shoulders",
});

const displayCyrillic = Oswald({
  subsets: ["cyrillic", "cyrillic-ext"],
  variable: "--font-oswald",
});

const sans = IBM_Plex_Sans({
  subsets: ["latin", "latin-ext", "cyrillic", "cyrillic-ext"],
  weight: ["400", "500", "600"],
  variable: "--font-plex-sans",
});

const mono = IBM_Plex_Mono({
  subsets: ["latin", "latin-ext", "cyrillic", "cyrillic-ext"],
  weight: ["400", "500", "600"],
  variable: "--font-plex-mono",
});

const MyApp: AppType<{ locale?: string }> = ({ Component, pageProps }) => {
  const [queryClient] = useState(makeQueryClient);

  return (
    <QueryClientProvider client={queryClient}>
      <div
        className={`${display.variable} ${displayCyrillic.variable} ${sans.variable} ${mono.variable} font-sans`}
      >
        <Component {...pageProps} />
        <Toaster locale={pageProps.locale} />
      </div>
    </QueryClientProvider>
  );
};

export default MyApp;
