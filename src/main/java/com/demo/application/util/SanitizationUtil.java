package com.demo.application.util;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

/**
 * Utility for sanitizing user-supplied strings that may be rendered using
 * {@link com.vaadin.shared.ui.ContentMode#HTML ContentMode.HTML}.
 * <p>
 * Uses JSoup's {@link Safelist} to strip dangerous markup. The default
 * safelist is {@link Safelist#none()}, which removes <em>all</em> HTML tags
 * and keeps only plain text. If specific tags need to be allowed (e.g.
 * {@code <b>}, {@code <i>}), use {@link #sanitizeHtml(String, Safelist)}.
 * <p>
 * <strong>When to use:</strong> only when displaying user-supplied content
 * in HTML content mode. Normal text displayed via Vaadin components with
 * the default {@code ContentMode.TEXT} does not require sanitization because
 * the framework escapes HTML automatically.
 */
public final class SanitizationUtil {

    private SanitizationUtil() {
        // utility class
    }

    /**
     * Sanitizes the given input by stripping <em>all</em> HTML tags and
     * returning only plain text.
     * <p>
     * Example: {@code "<b>Hello</b><script>alert(1)</script>"} becomes
     * {@code "Helloalert(1)"}.
     *
     * @param input
     *            the untrusted string (may be {@code null})
     * @return sanitized plain text, or {@code null} if the input was
     *         {@code null}
     */
    public static String sanitizeHtml(String input) {
        return sanitizeHtml(input, Safelist.none());
    }

    /**
     * Sanitizes the given input using a custom {@link Safelist}.
     * <p>
     * Common choices:
     * <ul>
     * <li>{@link Safelist#none()} — strip all tags (default).</li>
     * <li>{@link Safelist#simpleText()} — allow {@code b, em, i, strong,
     * u}.</li>
     * <li>{@link Safelist#basic()} — allow basic formatting and links.</li>
     * </ul>
     *
     * @param input
     *            the untrusted string (may be {@code null})
     * @param safelist
     *            the JSoup safelist defining allowed elements and attributes
     * @return sanitized string, or {@code null} if the input was
     *         {@code null}
     * @throws NullPointerException
     *             if {@code safelist} is {@code null}
     */
    public static String sanitizeHtml(String input, Safelist safelist) {
        if (input == null) {
            return null;
        }
        return Jsoup.clean(input, safelist);
    }
}
