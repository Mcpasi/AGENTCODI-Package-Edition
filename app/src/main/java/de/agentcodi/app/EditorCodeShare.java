package de.agentcodi.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import de.agentcodi.core.CodexSessionController;

import java.util.function.Consumer;

/** Connects the editor selection menu to the app's private chat draft result. */
final class EditorCodeShare implements ActionMode.Callback {
    static final int REQUEST_CODE = 7004;
    private static final String EXTRA_CAPACITY = "de.agentcodi.app.extra.EDITOR_CODE_CAPACITY";
    private static final String EXTRA_CODE = "de.agentcodi.app.extra.EDITOR_CODE";
    private static final int SHARE_ITEM = Menu.FIRST;

    private final WorkspaceCodeInput input;
    private final int capacity;
    private final Consumer<String> share;

    EditorCodeShare(WorkspaceCodeInput input, int capacity, Consumer<String> share) {
        this.input = input;
        this.capacity = capacity;
        this.share = share;
    }

    static Intent destination(Context context, Class<? extends Activity> activity, int capacity) {
        return new Intent(context, activity).putExtra(EXTRA_CAPACITY, capacity);
    }

    static int capacity(Intent launch) {
        return Math.min(launch.getIntExtra(EXTRA_CAPACITY, -1), CodexSessionController.MAX_PROMPT_CHARACTERS);
    }

    static Intent result(String snippet) {
        return new Intent().putExtra(EXTRA_CODE, snippet);
    }

    static String readResult(int resultCode, Intent data) {
        String snippet = resultCode == Activity.RESULT_OK && data != null ? data.getStringExtra(EXTRA_CODE) : null;
        return snippet != null && !snippet.isEmpty() && snippet.length() <= CodexSessionController.MAX_PROMPT_CHARACTERS
            ? snippet : null;
    }

    @Override public boolean onCreateActionMode(ActionMode mode, Menu menu) {
        MenuItem item = menu.add(Menu.NONE, SHARE_ITEM, Menu.NONE, R.string.editor_share_with_codex);
        item.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
        item.setVisible(hasSelection());
        return true;
    }

    @Override public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
        MenuItem item = menu.findItem(SHARE_ITEM);
        boolean visible = hasSelection();
        if (item == null || item.isVisible() == visible) { return false; }
        item.setVisible(visible);
        return true;
    }

    @Override public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
        if (item.getItemId() != SHARE_ITEM) { return false; }
        if (!hasSelection()) { return true; }
        String snippet = EditorCodeDraft.fromSelection(input.getText(),
            input.getSelectionStart(), input.getSelectionEnd(), capacity);
        if (snippet == null) {
            Toast.makeText(input.getContext(), R.string.editor_share_too_long, Toast.LENGTH_LONG).show();
            return true;
        }
        mode.finish();
        share.accept(snippet);
        return true;
    }

    @Override public void onDestroyActionMode(ActionMode mode) { }

    private boolean hasSelection() {
        return input.isEnabled() && EditorCodeDraft.hasSelection(input.getText(),
            input.getSelectionStart(), input.getSelectionEnd());
    }
}
