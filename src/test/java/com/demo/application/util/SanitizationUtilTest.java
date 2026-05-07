package com.demo.application.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.jsoup.safety.Safelist;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link SanitizationUtil}.
 */
public class SanitizationUtilTest {

    // --- null / empty / plain text ---

    @Test
    public void sanitizeHtml_nullInput_returnsNull() {
        assertNull(SanitizationUtil.sanitizeHtml(null));
    }

    @Test
    public void sanitizeHtml_emptyString_returnsEmpty() {
        assertEquals("", SanitizationUtil.sanitizeHtml(""));
    }

    @Test
    public void sanitizeHtml_plainText_returnsUnchanged() {
        assertEquals("Hello World",
                SanitizationUtil.sanitizeHtml("Hello World"));
    }

    @Test
    public void sanitizeHtml_plainTextWithSpecialChars_preservesText() {
        assertEquals("Price: 5 &amp; 10",
                SanitizationUtil.sanitizeHtml("Price: 5 & 10"));
    }

    // --- XSS payloads stripped ---

    @Test
    public void sanitizeHtml_scriptTag_stripped() {
        // JSoup removes <script> elements and their content entirely
        assertEquals("",
                SanitizationUtil.sanitizeHtml("<script>alert(1)</script>"));
    }

    @Test
    public void sanitizeHtml_onclickAttribute_stripped() {
        assertEquals("Click",
                SanitizationUtil.sanitizeHtml(
                        "<div onclick=\"alert(1)\">Click</div>"));
    }

    @Test
    public void sanitizeHtml_imgOnerror_stripped() {
        assertEquals("",
                SanitizationUtil
                        .sanitizeHtml("<img src=x onerror=alert(1)>"));
    }

    @Test
    public void sanitizeHtml_iframeSrcJavascript_stripped() {
        assertEquals("",
                SanitizationUtil.sanitizeHtml(
                        "<iframe src=\"javascript:alert(1)\"></iframe>"));
    }

    @Test
    public void sanitizeHtml_nestedScriptInBold_stripped() {
        // JSoup removes <script> elements and their content entirely
        assertEquals("safe",
                SanitizationUtil.sanitizeHtml(
                        "<b>safe<script>unsafe</script></b>"));
    }

    // --- All tags stripped by default (Safelist.none()) ---

    @Test
    public void sanitizeHtml_boldTag_strippedByDefault() {
        assertEquals("Bold text",
                SanitizationUtil.sanitizeHtml("<b>Bold text</b>"));
    }

    @Test
    public void sanitizeHtml_linkTag_strippedByDefault() {
        assertEquals("Link",
                SanitizationUtil.sanitizeHtml(
                        "<a href=\"http://example.com\">Link</a>"));
    }

    @Test
    public void sanitizeHtml_multipleTagsAndText_keepsText() {
        assertEquals("Hello World!",
                SanitizationUtil.sanitizeHtml(
                        "<p>Hello <em>World</em>!</p>"));
    }

    // --- Custom Safelist ---

    @Test
    public void sanitizeHtml_withSimpleTextSafelist_allowsBold() {
        assertEquals("<b>Bold</b>",
                SanitizationUtil.sanitizeHtml("<b>Bold</b>",
                        Safelist.simpleText()));
    }

    @Test
    public void sanitizeHtml_withSimpleTextSafelist_stripsScript() {
        // JSoup removes <script> elements and their content entirely
        assertEquals("",
                SanitizationUtil.sanitizeHtml("<script>evil</script>",
                        Safelist.simpleText()));
    }

    @Test
    public void sanitizeHtml_withSimpleTextSafelist_stripsDiv() {
        assertEquals("content",
                SanitizationUtil.sanitizeHtml("<div>content</div>",
                        Safelist.simpleText()));
    }

    @Test
    public void sanitizeHtml_nullInputWithCustomSafelist_returnsNull() {
        assertNull(
                SanitizationUtil.sanitizeHtml(null, Safelist.simpleText()));
    }

    // --- Edge cases ---

    @Test
    public void sanitizeHtml_whitespaceOnly_returnsTrimmed() {
        // JSoup normalizes whitespace-only content
        assertEquals("", SanitizationUtil.sanitizeHtml("   "));
    }

    @Test
    public void sanitizeHtml_htmlEntitiesPreserved() {
        // JSoup decodes &lt; to < then re-encodes it as &lt;
        assertEquals("&lt;",
                SanitizationUtil.sanitizeHtml("&lt;"));
    }

    @Test
    public void sanitizeHtml_mixedContentAndTags() {
        String input = "Hello <b>World</b> &amp; <script>alert('xss')</script>"
                + "goodbye";
        String result = SanitizationUtil.sanitizeHtml(input);
        // JSoup strips <b> tags (Safelist.none()), removes <script> and its
        // content, and preserves already-encoded &amp;
        assertEquals("Hello World &amp; goodbye", result);
    }
}