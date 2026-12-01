package de.agentcodi.app;

import de.agentcodi.core.CodexSessionController;
import de.agentcodi.tests.TestSupport;

public final class EditorCodeDraftTest {
    public static int run() {
        preservesOnlyTheSelectedSource();
        sharesACompleteLineWithoutAddingABlankLine();
        rejectsMissingAndSplitSelections();
        fencesCodeContainingMarkdownMarkers();
        checksTheFormattedLengthAgainstTheDraftCapacity();
        findsTheSentPrefixWhenCodeWasAddedDuringPreparation();
        return 6;
    }

    private static void preservesOnlyTheSelectedSource() {
        String selection = "\tGrüße 世界 🚀\r\n\n    call();\r  ";
        String text = "before" + selection + "after";
        int start = "before".length();
        int end = start + selection.length();
        String expected = "```\n" + selection + "\n```";
        TestSupport.assertEquals(expected, EditorCodeDraft.fromSelection(text, start, end, 100),
            "keep the editor's exact source characters inside the block");
        TestSupport.assertEquals(expected, EditorCodeDraft.fromSelection(text, end, start, 100),
            "a backwards selection shares the same range");
    }

    private static void sharesACompleteLineWithoutAddingABlankLine() {
        String before = "int value() {\n";
        String selection = "    return 42;\n";
        String text = before + selection + "}\n";
        int start = before.length();
        TestSupport.assertEquals("```\n" + selection + "```",
            EditorCodeDraft.fromSelection(text, start, start + selection.length(), 100),
            "sharing a complete line must preserve its newline without adding a blank line");
    }

    private static void rejectsMissingAndSplitSelections() {
        String text = "a🚀b";
        for (int[] range : new int[][] {{-1, 1}, {1, 1}, {1, 5}, {0, 2}, {2, 4}}) {
            TestSupport.assertEquals(null, EditorCodeDraft.fromSelection(text, range[0], range[1], 100),
                "the range must be nonempty and contain complete characters");
        }
        TestSupport.assertEquals("```\n🚀\n```", EditorCodeDraft.fromSelection(text, 1, 3, 10),
            "both units of a supplementary character fit together");
    }

    private static void fencesCodeContainingMarkdownMarkers() {
        String text = "```\nconst code = 'x';\n```";
        TestSupport.assertEquals("~~~\n" + text + "\n~~~", EditorCodeDraft.fromSelection(text, 0, text.length(), 100),
            "backticks inside the selection are literal");
        String mixed = text + "\r\n~~~\r\nmore";
        TestSupport.assertEquals("````\n" + mixed + "\n````",
            EditorCodeDraft.fromSelection(mixed, 0, mixed.length(), 100),
            "the outer fence is longer when both types of markers occur");
    }

    private static void checksTheFormattedLengthAgainstTheDraftCapacity() {
        int maximum = CodexSessionController.MAX_PROMPT_CHARACTERS;
        TestSupport.assertEquals(maximum - 2, EditorCodeDraft.snippetCapacity(""),
            "reserve space to type after the shared code");
        TestSupport.assertEquals(maximum - 8, EditorCodeDraft.snippetCapacity("Task"),
            "reserve a paragraph break after the existing text");
        TestSupport.assertEquals(maximum - 8, EditorCodeDraft.snippetCapacity("Task\n"),
            "reuse one newline from the draft");
        TestSupport.assertEquals(maximum - 8, EditorCodeDraft.snippetCapacity("Task\n\n"),
            "reuse an existing paragraph break");
        String text = "```\n~~~";
        String exact = "````\n" + text + "\n````";
        TestSupport.assertEquals(exact, EditorCodeDraft.fromSelection(text, 0, text.length(), exact.length()),
            "accept a block that exactly fits");
        TestSupport.assertEquals(null, EditorCodeDraft.fromSelection(text, 0, text.length(), exact.length() - 1),
            "keep the whole selection and both fences within the limit");

        for (String lineEnding : new String[] {"\n", "\r\n"}) {
            String selection = "return 42;" + lineEnding;
            String block = "```\n" + selection + "```";
            TestSupport.assertEquals(block,
                EditorCodeDraft.fromSelection(selection, 0, selection.length(), block.length()),
                "reuse the selected line ending when the block exactly fits");
            TestSupport.assertEquals(null,
                EditorCodeDraft.fromSelection(selection, 0, selection.length(), block.length() - 1),
                "reject a block that exceeds the capacity by one character");
        }
        String trailingCr = "return 42;\r";
        TestSupport.assertEquals("```\nreturn 42;\r\n```",
            EditorCodeDraft.fromSelection(trailingCr, 0, trailingCr.length(), 100),
            "complete a trailing CR as a single CRLF line ending");
    }

    private static void findsTheSentPrefixWhenCodeWasAddedDuringPreparation() {
        String sent = "Old prompt\n";
        String snippet = "```\ncode\n```\n\n";
        String draft = sent + "\n" + snippet;
        TestSupport.assertEquals(snippet, draft.substring(EditorCodeDraft.sentPrefixLength(draft, sent)),
            "keep the new code while removing the prepared prompt and its separator");
        TestSupport.assertEquals(sent.length(), EditorCodeDraft.sentPrefixLength(sent, sent),
            "clear the draft after an ordinary prepared send");
        TestSupport.assertEquals(0, EditorCodeDraft.sentPrefixLength(snippet, ""),
            "keep the new draft after sending an attachment without prompt text");
        TestSupport.assertEquals(0, EditorCodeDraft.sentPrefixLength("An unrelated draft", sent),
            "preserve a draft that does not contain the sent prompt");
    }
}
