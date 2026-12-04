package de.agentcodi.editor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Bounded, read-only line diff. Restoration uses the full previous revision. */
public final class WorkspaceEditorDiff {
    private static final int MAX_EDITS = 128;
    private static final int MAX_MATCHES = 2_000_000;
    private static final int MAX_PREVIEW_LINES = 64;
    private static final int MAX_LINE_CHARACTERS = 240;
    private static final int EXCERPT_LINES = 24;

    private final WorkspaceEditorDocument previous;
    private final String text;
    private final boolean bomChanged;
    private final boolean truncated;

    private WorkspaceEditorDiff(WorkspaceEditorDocument previous, Preview preview, boolean bomChanged) {
        this.previous = previous;
        this.text = preview.text.toString();
        this.bomChanged = bomChanged;
        this.truncated = preview.truncated;
    }

    public static WorkspaceEditorDiff between(WorkspaceEditorDocument previous, WorkspaceEditorDocument current) {
        if (previous == null || previous.isNewFile() || current.isNewFile()) { return null; }
        if (!previous.getRelativePath().equals(current.getRelativePath())) {
            throw new IllegalArgumentException("Editor revisions must belong to the same file");
        }
        boolean bomChanged = previous.hasByteOrderMark() != current.hasByteOrderMark();
        boolean textChanged = !previous.getText().equals(current.getText());
        if (!textChanged && !bomChanged) { return null; }
        Preview preview = textChanged ? compare(new Lines(previous.getText()), new Lines(current.getText()))
            : new Preview();
        return new WorkspaceEditorDiff(previous, preview, bomChanged);
    }

    public WorkspaceEditorDocument getPrevious() { return previous; }
    public String getText() { return text; }
    public boolean isBomChanged() { return bomChanged; }
    public boolean isTruncated() { return truncated; }

    private static Preview compare(Lines before, Lines after) {
        int start = 0;
        int oldEnd = before.size();
        int newEnd = after.size();
        while (start < oldEnd && start < newEnd && before.matches(start, after, start)) { start++; }
        while (oldEnd > start && newEnd > start && before.matches(oldEnd - 1, after, newEnd - 1)) {
            oldEnd--;
            newEnd--;
        }
        int oldSize = oldEnd - start;
        int newSize = newEnd - start;
        List<Edit> edits = findEdits(before, after, start, oldSize, newSize, false);
        boolean truncated = edits == null;
        if (truncated) {
            Preview oneSided = previewOneSidedEdits(before, after, start, oldEnd, newEnd);
            if (oneSided != null) { return oneSided; }
            // End the excerpts at shared context when it crosses either preview boundary.
            edits = findEdits(before, after, start, oldSize, newSize, true);
            if (edits == null) {
                edits = findEdits(before, after, start, Math.min(oldSize, EXCERPT_LINES),
                    Math.min(newSize, EXCERPT_LINES), false);
            }
        }
        Preview preview = new Preview();
        preview.truncated = truncated;
        int index = 0;
        while (index < edits.size()) {
            Edit first = edits.get(index);
            oldEnd = first.oldLine;
            newEnd = first.newLine;
            do {
                if (edits.get(index).added) { newEnd++; }
                else { oldEnd++; }
                index++;
            } while (index < edits.size() && edits.get(index).oldLine == oldEnd
                && edits.get(index).newLine == newEnd);
            preview.hunk(before, after, first.oldLine, oldEnd, first.newLine, newEnd);
        }
        return preview;
    }

    /** Match every line in the shorter revision before accepting an insertion- or deletion-only preview. */
    private static Preview previewOneSidedEdits(Lines before, Lines after, int start, int oldEnd, int newEnd) {
        if (oldEnd == newEnd) { return null; }
        boolean added = oldEnd < newEnd;
        Lines shorter = added ? before : after;
        Lines longer = added ? after : before;
        int shorterEnd = Math.min(oldEnd, newEnd);
        int longerEnd = Math.max(oldEnd, newEnd);
        Preview preview = new Preview();
        int editStart = start;
        for (int retainedLine = start; retainedLine <= shorterEnd; retainedLine++) {
            int nextMatch = longerEnd;
            if (retainedLine < shorterEnd) {
                nextMatch = editStart;
                while (nextMatch < longerEnd && !shorter.matches(retainedLine, longer, nextMatch)) {
                    nextMatch++;
                }
                if (nextMatch == longerEnd) { return null; }
            }
            if (editStart < nextMatch) {
                if (added) {
                    preview.hunk(before, after, retainedLine, retainedLine, editStart, nextMatch);
                } else {
                    preview.hunk(before, after, editStart, nextMatch, retainedLine, retainedLine);
                }
            }
            editStart = nextMatch + 1;
        }
        return preview;
    }

    /** Myers search with a bound on both trace size and repeated line comparisons. */
    private static List<Edit> findEdits(Lines before, Lines after, int start, int oldSize, int newSize,
        boolean alignExcerptEnd) {
        int limit = Math.min(alignExcerptEnd ? 2 * EXCERPT_LINES : MAX_EDITS, oldSize + newSize);
        if (!alignExcerptEnd && Math.abs(oldSize - newSize) > limit) { return null; }
        int offset = limit + 1;
        int[] furthest = new int[2 * offset + 1];
        List<int[]> trace = new ArrayList<>();
        int remainingMatches = MAX_MATCHES;
        for (int distance = 0; distance <= limit; distance++) {
            trace.add(furthest.clone());
            for (int diagonal = -distance; diagonal <= distance; diagonal += 2) {
                int slot = offset + diagonal;
                int oldLine = fromInsertion(furthest, slot, diagonal, distance)
                    ? furthest[slot + 1] : furthest[slot - 1] + 1;
                int newLine = oldLine - diagonal;
                while (oldLine < oldSize && newLine < newSize
                    && before.matches(start + oldLine, after, start + newLine)) {
                    if (alignExcerptEnd && (oldLine >= EXCERPT_LINES || newLine >= EXCERPT_LINES)) {
                        return backtrack(trace, offset, start, oldLine, newLine);
                    }
                    if (--remainingMatches == 0) { return null; }
                    oldLine++;
                    newLine++;
                }
                if (oldLine >= oldSize && newLine >= newSize) {
                    return backtrack(trace, offset, start, oldSize, newSize);
                }
                furthest[slot] = oldLine;
            }
        }
        return null;
    }

    private static boolean fromInsertion(int[] row, int slot, int diagonal, int distance) {
        return diagonal == -distance || (diagonal != distance && row[slot - 1] < row[slot + 1]);
    }

    private static List<Edit> backtrack(List<int[]> trace, int offset, int start, int oldLine, int newLine) {
        List<Edit> edits = new ArrayList<>();
        for (int distance = trace.size() - 1; distance > 0; distance--) {
            int diagonal = oldLine - newLine;
            int[] row = trace.get(distance);
            boolean added = fromInsertion(row, offset + diagonal, diagonal, distance);
            int previous = added ? diagonal + 1 : diagonal - 1;
            oldLine = row[offset + previous];
            newLine = oldLine - previous;
            edits.add(new Edit(start + oldLine, start + newLine, added));
        }
        Collections.reverse(edits);
        return edits;
    }

    private static final class Edit {
        final int oldLine;
        final int newLine;
        final boolean added;

        Edit(int oldLine, int newLine, boolean added) {
            this.oldLine = oldLine;
            this.newLine = newLine;
            this.added = added;
        }
    }

    /** Line offsets keep files with many short lines cheap to compare. */
    private static final class Lines {
        final String text;
        final int[] offsets;

        Lines(String text) {
            this.text = text;
            int[] positions = new int[32];
            int count = 1;
            int index = 0;
            while (index < text.length()) {
                char character = text.charAt(index++);
                if (character == '\r' && index < text.length() && text.charAt(index) == '\n') { index++; }
                if (character == '\r' || character == '\n' || index == text.length()) {
                    if (count == positions.length) { positions = Arrays.copyOf(positions, count * 2); }
                    positions[count++] = index;
                }
            }
            offsets = Arrays.copyOf(positions, count);
        }

        int size() { return offsets.length - 1; }

        int contentEnd(int line) {
            int start = offsets[line];
            int end = offsets[line + 1];
            while (end > start && (text.charAt(end - 1) == '\r' || text.charAt(end - 1) == '\n')) { end--; }
            return end;
        }

        boolean matches(int index, Lines other, int otherIndex) {
            int length = offsets[index + 1] - offsets[index];
            return length == other.offsets[otherIndex + 1] - other.offsets[otherIndex]
                && text.regionMatches(offsets[index], other.text, other.offsets[otherIndex], length);
        }
    }

    private static final class Preview {
        final StringBuilder text = new StringBuilder();
        int lines;
        boolean truncated;

        void hunk(Lines before, Lines after, int oldStart, int oldEnd, int newStart, int newEnd) {
            int available = MAX_PREVIEW_LINES - lines - 1;
            if (available <= 0) { truncated = true; return; }
            int oldCount = oldEnd - oldStart;
            int newCount = newEnd - newStart;
            // Share the remaining space so a large replacement shows both versions.
            int oldVisible = Math.min(oldCount, Math.max(available - newCount, available / 2));
            int newVisible = Math.min(newCount, available - oldVisible);
            truncated |= oldVisible < oldCount || newVisible < newCount;
            text.append("@@ -").append(oldCount == 0 ? oldStart : oldStart + 1).append(',').append(oldCount)
                .append(" +").append(newCount == 0 ? newStart : newStart + 1).append(',').append(newCount)
                .append(" @@\n");
            lines += 1 + oldVisible + newVisible;

            // Insertions and deletions can shift related lines within a hunk.
            // Use the longest shared prefix that hides a change for each visible line.
            int[] oldOffsets = new int[oldVisible];
            int[] newOffsets = new int[newVisible];
            for (int oldLine = 0; oldLine < oldVisible; oldLine++) {
                for (int newLine = 0; newLine < newVisible; newLine++) {
                    int offset = previewOffset(before, oldStart + oldLine, after, newStart + newLine);
                    oldOffsets[oldLine] = Math.max(oldOffsets[oldLine], offset);
                    newOffsets[newLine] = Math.max(newOffsets[newLine], offset);
                }
            }
            appendLines(before, oldStart, '-', oldOffsets);
            appendLines(after, newStart, '+', newOffsets);
        }

        private static int previewOffset(Lines before, int oldLine, Lines after, int newLine) {
            int oldStart = before.offsets[oldLine];
            int newStart = after.offsets[newLine];
            int oldEnd = before.contentEnd(oldLine);
            int newEnd = after.contentEnd(newLine);
            int oldShownEnd = clipEnd(before.text, oldEnd, oldStart + MAX_LINE_CHARACTERS);
            int newShownEnd = clipEnd(after.text, newEnd, newStart + MAX_LINE_CHARACTERS);
            if (oldShownEnd == oldEnd && newShownEnd == newEnd) { return 0; }

            int oldLength = oldEnd - oldStart;
            int newLength = newEnd - newStart;
            int common = 0;
            int shorterLength = Math.min(oldLength, newLength);
            while (common < shorterLength
                && before.text.charAt(oldStart + common) == after.text.charAt(newStart + common)) { common++; }
            boolean hidesOldChange = oldShownEnd < oldEnd && common >= oldShownEnd - oldStart;
            boolean hidesNewChange = newShownEnd < newEnd && common >= newShownEnd - newStart;
            if (common == Math.max(oldLength, newLength) || (!hidesOldChange && !hidesNewChange)) { return 0; }

            // Keep shared context before the first change in both versions.
            int offset = common - MAX_LINE_CHARACTERS / 2;
            if (Character.isLowSurrogate(before.text.charAt(oldStart + offset))) { offset--; }
            return offset;
        }

        private static int clipEnd(String source, int contentEnd, int limit) {
            if (limit >= contentEnd) { return contentEnd; }
            return Character.isHighSurrogate(source.charAt(limit - 1)) ? limit - 1 : limit;
        }

        private void appendLines(Lines source, int first, char marker, int[] offsets) {
            for (int index = 0; index < offsets.length; index++) {
                int line = first + index;
                int start = source.offsets[line];
                int end = source.offsets[line + 1];
                int contentEnd = source.contentEnd(line);
                int shownStart = start + offsets[index];
                boolean leadingOmitted = shownStart > start;
                int limit = shownStart + MAX_LINE_CHARACTERS - (leadingOmitted ? 1 : 0);
                int shownEnd = clipEnd(source.text, contentEnd, limit);
                text.append(marker);
                if (leadingOmitted) { text.append('…'); }
                text.append(source.text, shownStart, shownEnd);
                if (shownEnd < contentEnd) { text.append('…'); }
                truncated |= leadingOmitted || shownEnd < contentEnd;
                if (contentEnd < end && source.text.charAt(contentEnd) == '\r') {
                    text.append(end - contentEnd == 2 ? " ␍␊" : " ␍");
                }
                text.append('\n');
                if (contentEnd == end) { text.append("\\ No newline at end of file\n"); }
            }
        }
    }
}
