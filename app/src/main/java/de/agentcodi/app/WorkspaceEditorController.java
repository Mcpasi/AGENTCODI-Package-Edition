package de.agentcodi.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Handler;
import android.widget.Toast;

import de.agentcodi.editor.WorkspaceEditorDiff;
import de.agentcodi.editor.WorkspaceEditorDocument;
import de.agentcodi.editor.WorkspaceEditorException;
import de.agentcodi.editor.WorkspaceEditorSession;

import java.io.IOException;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

/** Editor lifecycle, unsaved-change navigation and asynchronous persistence. */
final class WorkspaceEditorController {
    interface Saver {
        WorkspaceEditorDocument save(WorkspaceEditorDocument document, String text) throws IOException;
    }

    interface Restorer {
        WorkspaceEditorDocument restore(WorkspaceEditorDocument document, WorkspaceEditorDocument previous)
            throws IOException;
    }

    /** Retains source and save progress across configuration changes without a view or Activity. */
    static final class RetainedState {
        final WorkspaceEditorSession session;
        final SaveOperation pendingSave;
        final int failure;
        final WorkspaceEditorView.Position position;
        final WorkspaceEditorDocument checkpoint;
        final WorkspaceEditorDiff diff;
        final boolean diffExpanded;

        RetainedState(WorkspaceEditorSession session, SaveOperation pendingSave, int failure,
            WorkspaceEditorView.Position position, WorkspaceEditorDocument checkpoint,
            WorkspaceEditorDiff diff, boolean diffExpanded) {
            this.session = session;
            this.pendingSave = pendingSave;
            this.failure = failure;
            this.position = position;
            this.checkpoint = checkpoint;
            this.diff = diff;
            this.diffExpanded = diffExpanded;
        }
    }

    private static final class SaveOperation {
        final WorkspaceEditorSession session;
        final boolean continueAfterSave;
        final boolean restoring;
        boolean complete;
        int failure;
        WorkspaceEditorDiff diff;
        Runnable completion;

        SaveOperation(WorkspaceEditorSession session, boolean continueAfterSave, boolean restoring) {
            this.session = session;
            this.continueAfterSave = continueAfterSave;
            this.restoring = restoring;
        }

        void finish(WorkspaceEditorDocument saved, WorkspaceEditorDiff diff, int failure) {
            if (saved != null) {
                if (restoring && !session.isDirty()) { session.setText(saved.getText()); }
                session.acceptSaved(saved);
            }
            this.diff = diff;
            this.failure = failure;
            complete = true;
            if (completion != null) { completion.run(); }
        }
    }

    private final Activity activity;
    private final WorkspaceEditorView view;
    private final Executor operations;
    private final Handler handler;
    private final Saver saver;
    private final Restorer restorer;
    private final Runnable stateChanged;
    private WorkspaceEditorSession session;
    private WorkspaceEditorDocument checkpoint;
    private WorkspaceEditorDiff diff;
    private SaveOperation pendingSave;
    private AlertDialog leaveDialog;
    private AlertDialog restoreDialog;
    private boolean saving;
    private boolean externalBusy;
    private boolean destroyed;
    private int failure;

    WorkspaceEditorController(Activity activity, WorkspaceEditorView view, Executor operations,
        Handler handler, Saver saver, Restorer restorer, Runnable stateChanged, final Runnable export) {
        this.activity = activity;
        this.view = view;
        this.operations = operations;
        this.handler = handler;
        this.saver = saver;
        this.restorer = restorer;
        this.stateChanged = stateChanged;
        view.setActions(new WorkspaceEditorView.Actions() {
            @Override public void onTextChanged(String text) {
                if (session != null) {
                    session.setText(text);
                    failure = 0;
                    renderState();
                }
            }
            @Override public void onSave() { save(null); }
            @Override public void onRestore() { requestRestore(); }
            @Override public void onExport() {
                if (session != null && !session.isDirty() && !saving && !externalBusy) {
                    export.run();
                }
            }
        });
    }

    boolean isOpen() { return session != null; }
    boolean isSaving() { return saving; }
    boolean isNewFile() { return session != null && session.getDocument().isNewFile(); }

    void open(WorkspaceEditorDocument document, WorkspaceEditorDocument checkpoint, WorkspaceEditorDiff diff) {
        close();
        session = new WorkspaceEditorSession(document);
        this.checkpoint = checkpoint;
        this.diff = diff;
        view.bind(document);
        view.showDiff(diff, false);
        renderState();
    }

    void close() {
        if (leaveDialog != null) { leaveDialog.dismiss(); leaveDialog = null; }
        if (restoreDialog != null) { restoreDialog.dismiss(); restoreDialog = null; }
        if (pendingSave != null) { pendingSave.completion = null; pendingSave = null; }
        saving = false;
        session = null;
        checkpoint = null;
        diff = null;
        failure = 0;
        view.clear();
    }

    void destroy() { destroyed = true; close(); view.dispose(); }

    RetainedState retain() {
        return session == null ? null : new RetainedState(
            session, pendingSave, failure, view.capturePosition(), checkpoint, diff, view.isDiffExpanded());
    }

    void restore(RetainedState retained, Runnable continuation) {
        close();
        session = retained.session;
        checkpoint = retained.checkpoint;
        diff = retained.diff;
        failure = retained.failure;
        pendingSave = retained.pendingSave;
        view.bind(session.getDocument());
        view.restoreDraft(session.getText(), retained.position);
        view.showDiff(diff, retained.diffExpanded);
        if (pendingSave != null) {
            saving = true;
            observeSave(pendingSave, pendingSave.continueAfterSave ? continuation : null);
            if (pendingSave.complete) {
                // Finish after the Activity has restored its editor panel and controls.
                handler.post(pendingSave.completion);
            }
        }
        renderState();
    }

    void setExternalBusy(boolean busy) { externalBusy = busy; renderState(); }

    void requestLeave(final Runnable continuation) {
        if (saving || externalBusy || destroyed) { return; }
        if (session == null || !session.isDirty()) {
            continuation.run();
            return;
        }
        if (leaveDialog != null && leaveDialog.isShowing()) { return; }
        leaveDialog = new AlertDialog.Builder(activity)
            .setTitle(R.string.editor_unsaved_title)
            .setMessage(R.string.editor_unsaved_message)
            .setPositiveButton(R.string.editor_save_and_continue, new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface dialog, int which) { save(continuation); }
            })
            .setNegativeButton(R.string.editor_discard, new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface dialog, int which) { continuation.run(); }
            })
            .setNeutralButton(android.R.string.cancel, null)
            .show();
    }

    private void save(final Runnable afterSave) {
        if (session == null || saving || externalBusy || !session.isDirty() || destroyed) { return; }
        persist(afterSave, null);
    }

    private boolean canRestore() {
        return session != null && diff != null && !session.isDirty() && !saving && !externalBusy && !destroyed;
    }

    private void requestRestore() {
        if (!canRestore() || (restoreDialog != null && restoreDialog.isShowing())) { return; }
        WorkspaceEditorDiff selected = diff;
        restoreDialog = new AlertDialog.Builder(activity)
            .setTitle(R.string.editor_diff_restore_title)
            .setMessage(activity.getString(R.string.editor_diff_restore_message,
                session.getDocument().getRelativePath()))
            .setPositiveButton(R.string.editor_diff_restore, (dialog, which) -> {
                if (diff == selected && canRestore()) { persist(null, selected.getPrevious()); }
            })
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }

    private void persist(Runnable afterSave, final WorkspaceEditorDocument previous) {
        final WorkspaceEditorDocument document = session.getDocument();
        final String text = session.getText();
        final WorkspaceEditorDocument selectedCheckpoint = checkpoint;
        final Saver selectedSaver = saver;
        final Restorer selectedRestorer = restorer;
        final boolean restoring = previous != null;
        final int fallback = restoring ? R.string.editor_diff_restore_failed : R.string.editor_save_failed;
        final SaveOperation operation = new SaveOperation(session, afterSave != null, restoring);
        pendingSave = operation;
        observeSave(operation, afterSave);
        // Browser callbacks are cleared on destruction; persistence must still update its retained revision.
        final Handler resultHandler = new Handler(handler.getLooper());
        saving = true;
        failure = 0;
        renderState();
        stateChanged.run();
        try {
            operations.execute(new Runnable() {
                @Override public void run() {
                    try {
                        final WorkspaceEditorDocument saved = restoring
                            ? selectedRestorer.restore(document, previous) : selectedSaver.save(document, text);
                        final WorkspaceEditorDiff updated = WorkspaceEditorDiff.between(selectedCheckpoint, saved);
                        resultHandler.post(() -> operation.finish(saved, updated, 0));
                    } catch (IOException | RuntimeException error) {
                        final int message = errorMessage(error, fallback);
                        resultHandler.post(() -> operation.finish(null, null, message));
                    }
                }
            });
        } catch (RejectedExecutionException error) {
            operation.finish(null, null, fallback);
        }
    }

    private void observeSave(final SaveOperation operation, final Runnable afterSave) {
        operation.completion = new Runnable() {
            @Override public void run() {
                if (destroyed || pendingSave != operation || session != operation.session) { return; }
                pendingSave = null;
                operation.completion = null;
                if (operation.failure != 0) { saveFailed(operation.failure); return; }
                saving = false;
                failure = 0;
                diff = operation.diff;
                view.showDiff(diff, view.isDiffExpanded());
                if (operation.restoring && !session.isDirty()) {
                    view.restoreDraft(session.getText(), view.capturePosition());
                }
                renderState();
                stateChanged.run();
                Toast.makeText(activity, operation.restoring ? R.string.editor_diff_restored : R.string.editor_saved,
                    Toast.LENGTH_SHORT).show();
                if (afterSave != null && !operation.session.isDirty()) { afterSave.run(); }
            }
        };
    }

    private void saveFailed(int message) {
        saving = false;
        failure = message;
        renderState();
        stateChanged.run();
        Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
    }

    private static int errorMessage(Throwable error, int fallback) {
        if (error instanceof WorkspaceEditorException) {
            WorkspaceEditorException.Reason reason = ((WorkspaceEditorException) error).getReason();
            if (reason == WorkspaceEditorException.Reason.FILE_CHANGED) { return R.string.editor_conflict; }
            if (reason == WorkspaceEditorException.Reason.TOO_LARGE) { return R.string.editor_too_large; }
            if (reason == WorkspaceEditorException.Reason.UNSUPPORTED_TEXT) { return R.string.editor_invalid_text; }
            if (reason == WorkspaceEditorException.Reason.FILE_EXISTS) { return R.string.editor_file_exists; }
        }
        return fallback;
    }

    private void renderState() {
        if (session == null) { return; }
        int savingStatus = pendingSave != null && pendingSave.restoring
            ? R.string.editor_diff_restoring : R.string.editor_saving;
        int status = saving ? savingStatus : externalBusy ? R.string.editor_working
            : failure != 0 ? failure : session.getDocument().isNewFile() ? R.string.editor_new_unsaved
            : session.isDirty() ? R.string.editor_unsaved : R.string.editor_saved;
        view.showState(status, failure != 0, session.isDirty(), saving || externalBusy);
    }
}
