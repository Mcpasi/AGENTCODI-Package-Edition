package de.agentcodi.app;

import android.content.Context;
import android.text.method.ScrollingMovementMethod;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import de.agentcodi.editor.WorkspaceEditorDiff;

/** Compact diff preview for the open file. It starts collapsed. */
final class WorkspaceEditorDiffView extends LinearLayout {
    private final UiTheme theme;
    private final Button toggle;
    private final Button restore;
    private final TextView preview;
    private final TextView notice;
    private boolean expanded;

    WorkspaceEditorDiffView(Context context, UiTheme theme, Runnable onRestore) {
        super(context);
        this.theme = theme;
        setOrientation(VERTICAL);
        setVisibility(GONE);

        LinearLayout controls = new LinearLayout(context);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        toggle = theme.compactButton(context.getString(R.string.editor_diff_show));
        toggle.setOnClickListener(view -> setExpanded(!expanded));
        controls.addView(toggle, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        restore = theme.compactButton(context.getString(R.string.editor_diff_restore));
        restore.setOnClickListener(view -> onRestore.run());
        LayoutParams restoreLayout = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT);
        restoreLayout.setMarginStart(theme.dp(8));
        controls.addView(restore, restoreLayout);
        addView(controls);

        preview = theme.codeBlock("", 12);
        preview.setTextDirection(TEXT_DIRECTION_LTR);
        preview.setMaxHeight(theme.dp(108));
        preview.setVerticalScrollBarEnabled(true);
        preview.setMovementMethod(ScrollingMovementMethod.getInstance());
        preview.setFocusable(false);
        theme.addWithTopMargin(this, preview, 4);
        notice = theme.text("", 12, theme.secondary);
        theme.addWithTopMargin(this, notice, 4);
        setExpanded(false);
    }

    void bind(WorkspaceEditorDiff diff, boolean wasExpanded) {
        setVisibility(diff == null ? GONE : VISIBLE);
        preview.setText(diff == null ? "" : FileChangeView.diffText(theme, diff.getText()));
        preview.scrollTo(0, 0);
        StringBuilder message = new StringBuilder();
        if (diff != null && diff.isBomChanged()) {
            message.append(getContext().getString(R.string.editor_diff_bom));
        }
        if (diff != null && diff.isTruncated()) {
            if (message.length() > 0) { message.append('\n'); }
            message.append(getContext().getString(R.string.editor_diff_truncated));
        }
        notice.setText(message);
        setExpanded(diff != null && wasExpanded);
    }

    boolean isExpanded() { return expanded; }

    void setRestoreEnabled(boolean enabled) { theme.setEnabled(restore, enabled); }

    private void setExpanded(boolean value) {
        expanded = value;
        toggle.setText(expanded ? R.string.editor_diff_hide : R.string.editor_diff_show);
        restore.setVisibility(expanded ? VISIBLE : GONE);
        preview.setVisibility(expanded && preview.length() > 0 ? VISIBLE : GONE);
        notice.setVisibility(expanded && notice.length() > 0 ? VISIBLE : GONE);
    }
}
