package de.agentcodi.tests;

import de.agentcodi.editor.WorkspaceEditorDiff;
import de.agentcodi.editor.WorkspaceEditorDocument;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class WorkspaceEditorDiffTest {
    private static final Pattern HUNK = Pattern.compile("@@ -(\\d+),(\\d+) \\+(\\d+),(\\d+) @@");

    private WorkspaceEditorDiffTest() { }

    public static int run() {
        hidesIdenticalAndNewRevisions();
        showsBomAndLineEndingChanges();
        alignsEditsAcrossManyUnchangedLines();
        boundsLargePreviewsAndPreservesUnicode();
        showsChangesAfterALongCommonPrefix();
        showsLongLineChangesAfterAnAdjacentInsertion();
        preservesUnicodeAndLineEndingsInShiftedExcerpts();
        keepsUnchangedLinesOutOfTruncatedEdits();
        producesConsistentHunkRangesForRepeatedLines();
        showsNoDeletionsForTruncatedInsertions();
        showsNoDeletionsAfterALargeLeadingInsertion();
        showsNoAdditionsAcrossLargeDeletions();
        return 12;
    }

    private static void hidesIdenticalAndNewRevisions() {
        WorkspaceEditorDocument saved = document("valid\n", false);
        TestSupport.assertEquals(null, WorkspaceEditorDiff.between(null, saved), "no previous revision");
        TestSupport.assertEquals(null, WorkspaceEditorDiff.between(saved, saved), "no changes");
        TestSupport.assertEquals(null, WorkspaceEditorDiff.between(saved, WorkspaceEditorDocument.newFile("code.txt")),
            "new drafts have nothing to restore");
    }

    private static void showsBomAndLineEndingChanges() {
        WorkspaceEditorDiff bom = WorkspaceEditorDiff.between(document("content\n", true), document("content\n", false));
        TestSupport.assertTrue(bom.isBomChanged(), "BOM-only changes remain restorable");
        TestSupport.assertEquals("", bom.getText(), "BOM does not become an artificial source line");

        WorkspaceEditorDiff endings = diff("eins\r\nzwei\rdrei", "eins\nzwei\r\ndrei\n");
        TestSupport.assertContains(endings.getText(), "-eins ␍␊\n-zwei ␍\n-drei\n\\ No newline at end of file\n",
            "CRLF, CR and a missing final newline are visible");
        TestSupport.assertContains(endings.getText(), "+eins\n+zwei ␍␊\n+drei\n", "new line endings are visible");
        TestSupport.assertFalse(endings.isTruncated(), "short diff fits");
    }

    private static void alignsEditsAcrossManyUnchangedLines() {
        StringBuilder context = new StringBuilder();
        for (int line = 0; line < 20_000; line++) { context.append("same\n"); }
        WorkspaceEditorDiff separated = diff("first\n" + context + "last\n",
            "changed\n" + context + "last\ninserted\n");
        TestSupport.assertEquals("@@ -1,1 +1,1 @@\n-first\n+changed\n@@ -20002,0 +20003,1 @@\n+inserted\n",
            separated.getText(), "distant changes have independent line ranges");
        TestSupport.assertFalse(separated.isTruncated(), "unchanged lines do not count toward the preview limit");
    }

    private static void boundsLargePreviewsAndPreservesUnicode() {
        StringBuilder removed = new StringBuilder();
        StringBuilder added = new StringBuilder();
        for (int line = 0; line < 10_000; line++) {
            removed.append("before ").append(line).append('\n');
            added.append("after ").append(line).append('\n');
        }
        WorkspaceEditorDiff large = diff(removed.toString(), added.toString());
        TestSupport.assertTrue(large.isTruncated(), "large replacement uses a shortened preview");
        TestSupport.assertTrue(large.getText().length() < 16_384, "preview size is bounded");
        TestSupport.assertContains(large.getText(), "-before 0\n", "old excerpt is visible");
        TestSupport.assertContains(large.getText(), "+after 0\n", "new excerpt is visible");
        TestSupport.assertEquals(removed.toString(), large.getPrevious().getText(), "complete original is retained");

        String oldBlock = new String(new char[80]).replace("\0", "removed\n");
        WorkspaceEditorDiff replacement = diff(oldBlock, "kept visible\n");
        TestSupport.assertTrue(replacement.isTruncated(), "a single hunk can exceed the preview line limit");
        TestSupport.assertContains(replacement.getText(), "+kept visible\n", "removed lines leave space for additions");

        String line = new String(new char[239]).replace('\0', 'a') + "🐱 trailing text\n";
        WorkspaceEditorDiff clippedLine = diff(line, "short\n");
        TestSupport.assertTrue(clippedLine.isTruncated(), "long lines are shortened");
        TestSupport.assertFalse(clippedLine.getText().codePoints().anyMatch(
            point -> point >= Character.MIN_SURROGATE && point <= Character.MAX_SURROGATE),
            "preview retains valid Unicode at the clipping boundary");
    }

    private static void showsChangesAfterALongCommonPrefix() {
        String prefix = new String(new char[300]).replace('\0', 'a');
        WorkspaceEditorDiff shortened = diff(prefix + "oldValue\n", prefix + "newValue\n");
        String preview = shortened.getText();

        TestSupport.assertTrue(shortened.isTruncated(), "long lines still use a shortened preview");
        TestSupport.assertContains(preview, "oldValue", "shortened diff shows the removed value");
        TestSupport.assertContains(preview, "newValue", "shortened diff shows the added value");
    }

    private static void showsLongLineChangesAfterAnAdjacentInsertion() {
        String prefix = String.join("", Collections.nCopies(300, "a"));
        String preview = diff(prefix + "oldValue\n", "inserted line\n" + prefix + "newValue\n").getText();

        TestSupport.assertContains(preview, "\n+inserted line\n", "the inserted line is visible");
        TestSupport.assertContains(preview, "oldValue", "the shortened diff shows the removed value after an insertion");
        TestSupport.assertContains(preview, "newValue", "the shortened diff shows the added value after an insertion");
    }

    private static void preservesUnicodeAndLineEndingsInShiftedExcerpts() {
        String emoji = String.join("", Collections.nCopies(160, "🐱"));
        String prefix = emoji + " ";
        WorkspaceEditorDiff shortened = diff(prefix + "oldValue " + emoji + "\r\n", prefix + "newValue " + emoji);
        String preview = shortened.getText();

        TestSupport.assertContains(preview, "\n-…", "removed line marks omitted leading text");
        TestSupport.assertContains(preview, "\n+…", "added line marks omitted leading text");
        TestSupport.assertContains(preview, "… ␍␊\n", "removed line shows its CRLF after the omitted suffix");
        TestSupport.assertContains(preview, "…\n\\ No newline at end of file\n",
            "added line still shows that its final newline is missing");
        TestSupport.assertFalse(preview.codePoints().anyMatch(
            point -> point >= Character.MIN_SURROGATE && point <= Character.MAX_SURROGATE),
            "both clipping boundaries preserve complete Unicode code points");
    }

    private static void keepsUnchangedLinesOutOfTruncatedEdits() {
        String before = "old heading\nunchanged line\n";
        StringBuilder after = new StringBuilder("new heading\nunchanged line\n");
        for (int line = 1; line <= 130; line++) {
            after.append("appended line ").append(line).append('\n');
        }

        WorkspaceEditorDiff shortened = diff(before, after.toString());
        String preview = shortened.getText();
        TestSupport.assertTrue(shortened.isTruncated(), "large insertion uses a shortened preview");
        TestSupport.assertContains(preview, "-old heading\n", "removed heading is visible");
        TestSupport.assertContains(preview, "+new heading\n", "added heading is visible");
        TestSupport.assertContains(preview, "+appended line 1\n", "the preview shows the beginning of the insertion");
        TestSupport.assertFalse(preview.contains("\n-unchanged line\n") || preview.contains("\n+unchanged line\n"),
            "shortened preview marks an unchanged line as removed or added");
    }

    private static void producesConsistentHunkRangesForRepeatedLines() {
        Random random = new Random(203923L);
        for (int sample = 0; sample < 400; sample++) {
            String before = randomLines(random);
            String after = randomLines(random);
            WorkspaceEditorDiff diff = diff(before, after);
            if (before.equals(after)) {
                TestSupport.assertEquals(null, diff, "identical random inputs");
            } else {
                TestSupport.assertFalse(diff.isTruncated(), "small random inputs fit the preview");
                TestSupport.assertEquals(after, applyHunks(before, diff.getText()), "hunks reconstruct new lines");
            }
        }
    }

    private static void showsNoDeletionsForTruncatedInsertions() {
        StringBuilder existing = new StringBuilder();
        for (int line = 1; line <= 32; line++) {
            existing.append("existing line ").append(line).append('\n');
        }
        String before = existing.toString();
        String after = "inserted heading\n" + before + String.join("", Collections.nCopies(130, "appended line\n"));

        WorkspaceEditorDiff shortened = diff(before, after);
        String preview = shortened.getText();
        TestSupport.assertTrue(shortened.isTruncated(), "large insertion uses a shortened preview");
        TestSupport.assertContains(preview, "\n+inserted heading\n", "the inserted heading is visible");
        TestSupport.assertFalse(preview.contains("\n-"), "the insertion-only preview reports deleted lines\n" + preview);
    }

    private static void showsNoDeletionsAfterALargeLeadingInsertion() {
        String before = "existing line 1\nexisting line 2\n";
        String prepended = String.join("", Collections.nCopies(130, "prepended line\n"));
        WorkspaceEditorDiff shortened = diff(before, prepended + before + "appended line\n");
        String preview = shortened.getText();

        TestSupport.assertTrue(shortened.isTruncated(), "large insertions use a shortened preview");
        TestSupport.assertContains(preview, "\n+prepended line\n", "the beginning of the insertion is visible");
        TestSupport.assertFalse(preview.contains("\n-"),
            "inserting lines at both ends produced false deletions\n" + preview);
    }

    private static void showsNoAdditionsAcrossLargeDeletions() {
        String removed = String.join("", Collections.nCopies(130, "removed line\n"));
        String before = "header\nremoved heading\nexisting line 1\n" + removed
            + "existing line 2\nremoved tail\nfooter\n";
        String after = "header\nexisting line 1\nexisting line 2\nfooter\n";
        WorkspaceEditorDiff shortened = diff(before, after);
        String preview = shortened.getText();

        TestSupport.assertTrue(shortened.isTruncated(), "large deletions use a shortened preview");
        TestSupport.assertFalse(preview.contains("\n+"), "the deletion-only preview reports added lines\n" + preview);
        TestSupport.assertContains(preview, "@@ -2,1 +1,0 @@\n-removed heading\n",
            "deletion before retained lines uses the original line numbers");
        TestSupport.assertContains(preview, "@@ -4,130 +2,0 @@\n-removed line\n",
            "large deletion shows the full removed range in its header");
    }

    private static String randomLines(Random random) {
        StringBuilder text = new StringBuilder();
        int lines = random.nextInt(18);
        for (int index = 0; index < lines; index++) { text.append((char) ('a' + random.nextInt(4))).append('\n'); }
        return text.toString();
    }

    private static String applyHunks(String before, String patch) {
        String[] oldLines = before.isEmpty() ? new String[0] : before.split("\n");
        String[] changes = patch.split("\n");
        StringBuilder result = new StringBuilder();
        int oldLine = 0;
        int newLine = 0;
        for (int change = 0; change < changes.length;) {
            Matcher hunk = HUNK.matcher(changes[change++]);
            TestSupport.assertTrue(hunk.matches(), "valid hunk header");
            int oldCount = Integer.parseInt(hunk.group(2));
            int newCount = Integer.parseInt(hunk.group(4));
            int oldStart = Integer.parseInt(hunk.group(1)) - (oldCount == 0 ? 0 : 1);
            int newStart = Integer.parseInt(hunk.group(3)) - (newCount == 0 ? 0 : 1);
            TestSupport.assertTrue(oldStart >= oldLine, "old ranges are monotonic");
            while (oldLine < oldStart) {
                result.append(oldLines[oldLine++]).append('\n');
                newLine++;
            }
            TestSupport.assertEquals(newStart, newLine, "new range begins after retained lines");
            for (int removed = 0; removed < oldCount; removed++) {
                TestSupport.assertEquals("-" + oldLines[oldLine++], changes[change++], "correct removed line");
            }
            for (int added = 0; added < newCount; added++) {
                TestSupport.assertTrue(changes[change].startsWith("+"), "correct added line marker");
                result.append(changes[change++].substring(1)).append('\n');
                newLine++;
            }
        }
        while (oldLine < oldLines.length) { result.append(oldLines[oldLine++]).append('\n'); }
        return result.toString();
    }

    private static WorkspaceEditorDiff diff(String before, String after) {
        return WorkspaceEditorDiff.between(document(before, false), document(after, false));
    }

    private static WorkspaceEditorDocument document(String text, boolean bom) {
        byte[] bytes = (bom ? "\ufeff" + text : text).getBytes(StandardCharsets.UTF_8);
        return new WorkspaceEditorDocument("code.txt", text, bytes, bom);
    }
}
