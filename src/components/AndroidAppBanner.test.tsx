import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it } from "vitest";

import {
    ANDROID_APP_URL,
    ANDROID_BANNER_DISMISSED_KEY,
    AndroidAppBanner,
} from "./AndroidAppBanner";

beforeEach(() => {
    window.localStorage.clear();
});

describe("AndroidAppBanner", () => {
    it("announces the Android app with a link to Google Play", () => {
        render(<AndroidAppBanner />);

        expect(
            screen.getByRole("complementary", {
                name: /android app announcement/i,
            }),
        ).toBeInTheDocument();
        expect(
            screen.getByText(/spoolbook is now on android/i),
        ).toBeInTheDocument();

        const link = screen.getByRole("link", {
            name: /get it on google play/i,
        });
        expect(link).toHaveAttribute("href", ANDROID_APP_URL);
        expect(link).toHaveAttribute("target", "_blank");
        expect(link).toHaveAttribute("rel", "noopener noreferrer");
    });

    it("dismisses when the close button is clicked and persists the choice", async () => {
        const user = userEvent.setup();
        render(<AndroidAppBanner />);

        await user.click(
            screen.getByRole("button", {
                name: /dismiss android app banner/i,
            }),
        );

        expect(
            screen.queryByRole("complementary", {
                name: /android app announcement/i,
            }),
        ).not.toBeInTheDocument();
        expect(window.localStorage.getItem(ANDROID_BANNER_DISMISSED_KEY)).toBe(
            "1",
        );
    });

    it("stays hidden when previously dismissed", () => {
        window.localStorage.setItem(ANDROID_BANNER_DISMISSED_KEY, "1");
        render(<AndroidAppBanner />);

        expect(
            screen.queryByRole("complementary", {
                name: /android app announcement/i,
            }),
        ).not.toBeInTheDocument();
    });
});
