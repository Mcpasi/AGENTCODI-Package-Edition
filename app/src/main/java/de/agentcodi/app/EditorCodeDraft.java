package de.agentcodi.app;

import de.agentcodi.core.CodexSessionController;

import java.util.Arrays;

/** Projects the editor's source selection into a bounded Markdown chat draft. */
final class EditorCodeDraft {
    static final String PARAGRAPH_BREAK = "\n\n";
    private static final int MINIMUM_FENCE_LENGTH = 3;

    private EditorCodeDraft() { }

    static boolean hasSelection(CharSequence text, int anchor, int cursor) {
        int start = Math.min(anchor, cursor);
        int end = Math.max(anchor, cursor);
        return start >= 0 && start < end && end <= text.length()
            && isCharacterBoundary(text, start) && isCharacterBoundary(text, end);
    }

    static String fromSelection(CharSequence text, int anchor, int cursor, int capacity) {
        int start = Math.min(anchor, cursor);
        int end = Math.max(anchor, cursor);
        if (!hasSelection(text, anchor, cursor)) { return null; }

        // A trailing CR joins the separator to form a single CRLF line ending.
        String closingLineBreak = text.charAt(end - 1) == '\n' ? "" : "\n";
        int bodyLength = end - start + 1 + closingLineBreak.length();
        if (bodyLength + 2 * MINIMUM_FENCE_LENGTH > capacity) { return null; }

        int backticks = fenceLength(text, start, end, '`');
        int tildes = backticks == MINIMUM_FENCE_LENGTH ? MINIMUM_FENCE_LENGTH : fenceLength(text, start, end, '~');
        int length = Math.min(backticks, tildes);
        int blockLength = bodyLength + 2 * length;
        if (blockLength > capacity) { return null; }
        char[] markers = new char[length];
        Arrays.fill(markers, backticks <= tildes ? '`' : '~');
        return new StringBuilder(blockLength).append(markers).append('\n')
            .append(text, start, end).append(closingLineBreak).append(markers).toString();
    }

    static int snippetCapacity(CharSequence draft) {
        return Math.max(0, CodexSessionController.MAX_PROMPT_CHARACTERS - draft.length()
            - separatorAfter(draft).length() - PARAGRAPH_BREAK.length());
    }

    static String separatorAfter(CharSequence draft) {
        int length = draft.length();
        if (length == 0) { return ""; }
        if (draft.charAt(length - 1) != '\n') { return PARAGRAPH_BREAK; }
        return length >= 2 && draft.charAt(length - 2) == '\n' ? "" : "\n";
    }

    static int sentPrefixLength(String draft, String sent) {
        if (draft.equals(sent)) { return sent.length(); }
        String prefix = sent + separatorAfter(sent);
        return draft.startsWith(prefix) ? prefix.length() : 0;
    }

    private static boolean isCharacterBoundary(CharSequence text, int offset) {
        return offset == 0 || offset == text.length()
            || !Character.isSurrogatePair(text.charAt(offset - 1), text.charAt(offset));
    }

    private static int fenceLength(CharSequence text, int start, int end, char marker) {
        int length = MINIMUM_FENCE_LENGTH;
        int run = 0;
        for (int index = start; index < end; index++) {
            run = text.charAt(index) == marker ? run + 1 : 0;
            length = Math.max(length, run + 1);
        }
        return length;
    }
}
