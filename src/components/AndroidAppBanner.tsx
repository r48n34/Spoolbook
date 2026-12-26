import { IconBrandAndroid, IconExternalLink, IconX } from "@tabler/icons-react";
import { useState } from "react";

export const ANDROID_APP_URL =
    "https://play.google.com/store/apps/details?id=com.spoolbook.app";

export const ANDROID_BANNER_DISMISSED_KEY =
    "spoolbook:android-banner-dismissed";

function readDismissed(): boolean {
    try {
        return (
            window.localStorage.getItem(ANDROID_BANNER_DISMISSED_KEY) === "1"
        );
    } catch {
        return false;
    }
}

function writeDismissed(): void {
    try {
        window.localStorage.setItem(ANDROID_BANNER_DISMISSED_KEY, "1");
    } catch {
        // Ignore storage errors in restricted browsing contexts.
    }
}

export function AndroidAppBanner() {
    const [dismissed, setDismissed] = useState(readDismissed);

    if (dismissed) {
        return null;
    }

    const handleDismiss = () => {
        writeDismissed();
        setDismissed(true);
    };

    return (
        <aside className="android-banner" aria-label="Android app announcement">
            <div className="android-banner-inner">
                <span className="android-banner-icon" aria-hidden="true">
                    <IconBrandAndroid size={18} stroke={2} />
                </span>

                <p className="android-banner-copy">
                    <strong>Spoolbook is now on Android.</strong>{" "}
                    <span className="android-banner-detail">
                        Use the native app offline with a home-screen widget.
                    </span>
                </p>

                <a
                    className="android-banner-link"
                    href={ANDROID_APP_URL}
                    target="_blank"
                    rel="noopener noreferrer"
                >
                    <span>Get it on Google Play</span>
                    <IconExternalLink size={14} stroke={2} aria-hidden="true" />
                    <span className="sr-only"> (opens in a new tab)</span>
                </a>
            </div>

            <button
                type="button"
                className="android-banner-close"
                onClick={handleDismiss}
                aria-label="Dismiss Android app banner"
            >
                <IconX size={16} stroke={2} aria-hidden="true" />
            </button>
        </aside>
    );
}
