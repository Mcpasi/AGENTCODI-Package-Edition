package de.agentcodi.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import de.agentcodi.core.CodexThreadSummary;
import de.agentcodi.runtime.AgentRuntimeService;


/** Builds the chat screen and owns its widgets and details-dialog lifecycle. */
final class ChatScreenView {
    private static final int COMPACT_THREAD_SEARCH_HEIGHT_DP = 240;

    interface Actions extends ThreadListAdapter.Actions {
        void showThreadPage();
        void openFiles();
        void openTerminal();
        void openSettings();
        void startNewThread();
        void openThread(CodexThreadSummary thread);
        void showModelDetails();
        void detachPendingConnectors();
        void detachPendingImports();
        void openDocumentImportPicker();
        void openConnectorPicker();
        void sendComposerInput();
    }

    private final Activity activity;
    private final UiTheme theme;
    private final Actions callbacks;
    private AlertDialog chatDetailsDialog;
    LinearLayout statusBanner;
    private View statusIndicator;
    TextView statusText;
    ImageButton statusSettingsButton;
    Button fullAccessButton;
    ImageButton backToThreadsButton;
    TextView screenTitle;
    LinearLayout threadPage;
    LinearLayout conversationPage;
    Button newThreadButton;
    ImageButton refreshThreadsButton;
    Button activeThreadsButton;
    Button archivedThreadsButton;
    EditText threadSearch;
    ImageButton clearThreadSearch;
    TextView threadEmptyView;
    ListView threadList;
    Button loadMoreThreadsButton;
    ThreadListAdapter threadAdapter;
    Spinner modelSpinner;
    Spinner effortSpinner;
    ImageButton modelDetailsButton;
    TranscriptScrollView messageScroll;
    LinearLayout messagesContainer;
    Button newOutputButton;
    EditText composerInput;
    LinearLayout connectorStatusRow;
    TextView connectorStatus;
    ImageButton connectorButton;
    ImageButton clearConnectorsButton;
    LinearLayout importStatusRow;
    TextView importStatus;
    ImageButton importButton;
    ImageButton clearImportsButton;
    ImageButton reviewButton;
    ImageButton sendButton;
    ImageButton stopButton;
    private boolean showingArchivedThreads;
    private int statusTone;

    ChatScreenView(Activity activity, UiTheme theme, Actions actions) {
        this.activity = activity;
        this.theme = theme;
        this.callbacks = actions;
    }

    View buildContent() {
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);
        root.setFocusableInTouchMode(true);
        root.setPadding(theme.dp(12), theme.dp(8), theme.dp(12), theme.dp(8));
        root.setBackgroundColor(theme.page);

        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        backToThreadsButton = theme.quietIconButton(
            R.drawable.ic_chat_back,
            activity.getString(R.string.navigation_chats)
        );
        backToThreadsButton.setVisibility(View.GONE);
        backToThreadsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callbacks.showThreadPage();
            }
        });
        topBar.addView(backToThreadsButton, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        screenTitle = theme.text(activity.getString(R.string.chat_title), 24, theme.primary);
        screenTitle.setTypeface(Typeface.DEFAULT_BOLD);
        screenTitle.setAccessibilityHeading(true);
        screenTitle.setSingleLine(true);
        screenTitle.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            1.0f
        );
        titleParams.setMarginStart(theme.dp(4));
        titleParams.setMarginEnd(theme.dp(4));
        topBar.addView(screenTitle, titleParams);

        ImageButton filesButton = theme.quietIconButton(
            R.drawable.ic_chat_folder,
            activity.getString(R.string.navigation_files)
        );
        filesButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callbacks.openFiles();
            }
        });
        topBar.addView(filesButton, iconMarginParams(0));

        ImageButton terminalButton = theme.quietIconButton(
            R.drawable.ic_chat_terminal,
            activity.getString(R.string.navigation_terminal)
        );
        terminalButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callbacks.openTerminal();
            }
        });
        topBar.addView(terminalButton, iconMarginParams(0));

        ImageButton settingsButton = theme.quietIconButton(
            R.drawable.ic_chat_settings,
            activity.getString(R.string.navigation_settings)
        );
        settingsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callbacks.openSettings();
            }
        });
        topBar.addView(settingsButton, iconMarginParams(0));

        root.addView(topBar);

        theme.addWithTopMargin(root, buildStatusRow(), 4);

        threadPage = buildThreadPage();
        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1.0f
        );
        contentParams.topMargin = theme.dp(12);
        root.addView(threadPage, contentParams);

        conversationPage = buildConversationPage();
        conversationPage.setVisibility(View.GONE);
        LinearLayout.LayoutParams conversationParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1.0f
        );
        conversationParams.topMargin = theme.dp(8);
        root.addView(conversationPage, conversationParams);
        return root;
    }

    private LinearLayout buildStatusRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBaselineAligned(false);

        String accessLabel = activity.getString(R.string.execution_mode_compatibility_name);
        fullAccessButton = theme.secondaryButton(accessLabel);
        fullAccessButton.setMinHeight(theme.dp(48));
        fullAccessButton.setMinimumHeight(theme.dp(48));
        fullAccessButton.setMinWidth(0);
        fullAccessButton.setMinimumWidth(0);
        fullAccessButton.setPaddingRelative(theme.dp(10), 0, theme.dp(10), 0);
        fullAccessButton.setTextSize(12);
        fullAccessButton.setTextColor(theme.danger);
        fullAccessButton.setCompoundDrawablesRelative(
            theme.icon(R.drawable.ic_android_freedom_info, 16, theme.danger), null, null, null);
        fullAccessButton.setCompoundDrawablePadding(theme.dp(6));
        fullAccessButton.setBackground(theme.touchBackground(
            theme.tintedSurface(theme.danger, theme.dark ? 0.13f : 0.08f), Color.TRANSPARENT, 14
        ));
        fullAccessButton.setOnClickListener(view -> showChatDetails(accessLabel,
            activity.getString(R.string.chat_compatibility_mode_active)));
        fullAccessButton.setVisibility(View.GONE);
        row.addView(fullAccessButton, iconMarginParams(0));

        statusBanner = new LinearLayout(activity);
        statusBanner.setOrientation(LinearLayout.HORIZONTAL);
        statusBanner.setGravity(Gravity.CENTER_VERTICAL);
        statusBanner.setPaddingRelative(theme.dp(10), 0, theme.dp(4), 0);
        statusBanner.setMinimumHeight(theme.dp(48));
        statusBanner.setBackground(theme.background(theme.surfaceRaised, theme.border, 16));
        statusIndicator = theme.statusDot(theme.accent);
        LinearLayout.LayoutParams indicatorParams = new LinearLayout.LayoutParams(
            theme.dp(8), theme.dp(8)
        );
        indicatorParams.setMarginEnd(theme.dp(8));
        statusBanner.addView(statusIndicator, indicatorParams);
        statusText = theme.text(activity.getString(R.string.chat_runtime_checking), 13, theme.primary);
        statusText.setLineSpacing(0.0f, 1.15f);
        statusText.setMaxLines(2);
        statusText.setEllipsize(TextUtils.TruncateAt.END);
        statusText.setGravity(Gravity.CENTER_VERTICAL);
        statusText.setMinimumHeight(theme.dp(48));
        statusText.setBackground(theme.touchBackground(Color.TRANSPARENT, Color.TRANSPARENT, 12));
        statusText.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        statusText.setOnClickListener(view -> showChatDetails(
            activity.getString(R.string.chat_status_title), statusText.getText()));
        statusBanner.addView(statusText, new LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            1.0f
        ));
        statusSettingsButton = theme.quietIconButton(
            R.drawable.ic_chat_settings,
            activity.getString(R.string.chat_open_settings)
        );
        statusSettingsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callbacks.openSettings();
            }
        });
        LinearLayout.LayoutParams statusActionParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        statusSettingsButton.setVisibility(View.GONE);
        statusBanner.addView(statusSettingsButton, statusActionParams);
        row.addView(statusBanner, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        return row;
    }

    void showRuntimeStatus(String message, int tone, boolean settingsAction, boolean fullAccess) {
        fullAccessButton.setVisibility(fullAccess ? View.VISIBLE : View.GONE);
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) statusBanner.getLayoutParams();
        int spacing = fullAccess ? theme.dp(6) : 0;
        if (params.getMarginStart() != spacing) {
            params.setMarginStart(spacing);
            statusBanner.setLayoutParams(params);
        }
        statusBanner.setVisibility(message.isEmpty() ? View.GONE : View.VISIBLE);
        if (!message.contentEquals(statusText.getText())) {
            statusText.setText(message);
        }
        if (statusTone != tone) {
            statusTone = tone;
            statusText.setTextColor(tone == theme.danger ? tone : theme.primary);
            statusIndicator.setBackground(theme.dotShape(tone));
            statusBanner.setBackground(theme.background(
                theme.tintedSurface(tone, theme.dark ? 0.12f : 0.07f),
                theme.tintedSurface(tone, 0.35f), 14));
        }
        statusSettingsButton.setVisibility(settingsAction ? View.VISIBLE : View.GONE);
    }

    private LinearLayout buildThreadPage() {
        LinearLayout threadControls = new LinearLayout(activity);
        threadControls.setOrientation(LinearLayout.VERTICAL);
        LinearLayout page = new LinearLayout(activity) {
            @Override
            protected void onMeasure(int widthSpec, int heightSpec) {
                // Give matches room to scroll while the keyboard is open in a short window.
                boolean compactSearch = threadSearch.hasFocus()
                    && MeasureSpec.getMode(heightSpec) != MeasureSpec.UNSPECIFIED
                    && MeasureSpec.getSize(heightSpec) < theme.dp(COMPACT_THREAD_SEARCH_HEIGHT_DP);
                threadControls.setVisibility(compactSearch ? View.GONE : View.VISIBLE);
                super.onMeasure(widthSpec, heightSpec);
            }
        };
        page.setOrientation(LinearLayout.VERTICAL);

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        newThreadButton = theme.accentButton(activity.getString(R.string.chat_new));
        newThreadButton.setCompoundDrawablesRelative(
            theme.icon(R.drawable.ic_chat_add_thread, 22, newThreadButton.getCurrentTextColor()),
            null, null, null);
        newThreadButton.setCompoundDrawablePadding(theme.dp(8));
        newThreadButton.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        newThreadButton.setPaddingRelative(theme.dp(14), theme.dp(4), theme.dp(14), theme.dp(4));
        newThreadButton.setOnClickListener(view -> callbacks.startNewThread());
        actions.addView(newThreadButton, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        refreshThreadsButton = theme.iconButton(
            R.drawable.ic_chat_refresh,
            activity.getString(R.string.chat_refresh)
        );
        refreshThreadsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AgentRuntimeService.refreshThreads();
            }
        });
        actions.addView(refreshThreadsButton, iconMarginParams(8));
        threadControls.addView(actions);

        LinearLayout filters = new LinearLayout(activity);
        filters.setOrientation(LinearLayout.HORIZONTAL);
        filters.setPadding(theme.dp(4), theme.dp(4), theme.dp(4), theme.dp(4));
        filters.setBackground(theme.background(theme.surfaceRaised, theme.border, 16));
        activeThreadsButton = addThreadFilter(filters, R.string.chat_active_threads);
        activeThreadsButton.setOnClickListener(view -> {
            if (showingArchivedThreads) {
                AgentRuntimeService.showActiveThreads();
            }
        });
        archivedThreadsButton = addThreadFilter(filters, R.string.chat_archived_threads);
        archivedThreadsButton.setOnClickListener(view -> {
            if (!showingArchivedThreads) {
                AgentRuntimeService.showArchivedThreads();
            }
        });
        theme.addWithTopMargin(threadControls, filters, 10);
        page.addView(threadControls);
        theme.addWithTopMargin(page, buildThreadSearch(), 8);
        threadSearch.setOnFocusChangeListener((view, focused) -> page.requestLayout());

        threadEmptyView = theme.text("", 15, theme.secondary);
        threadEmptyView.setGravity(Gravity.CENTER);
        threadEmptyView.setLineSpacing(0.0f, 1.25f);
        threadEmptyView.setPaddingRelative(theme.dp(12), theme.dp(4), theme.dp(12), theme.dp(4));
        threadEmptyView.setCompoundDrawablePadding(theme.dp(8));
        FrameLayout emptyPanel = new FrameLayout(activity);
        emptyPanel.addView(threadEmptyView, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        page.addView(emptyPanel, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1.0f
        ));

        threadList = new ListView(activity);
        threadList.setBackgroundColor(Color.TRANSPARENT);
        threadList.setDivider(new ColorDrawable(Color.TRANSPARENT));
        threadList.setDividerHeight(theme.dp(10));
        threadList.setSelector(theme.touchBackground(Color.TRANSPARENT, Color.TRANSPARENT, 16));
        threadList.setDrawSelectorOnTop(true);
        threadList.setClipToPadding(false);
        threadList.setPadding(0, theme.dp(4), 0, theme.dp(4));
        threadAdapter = new ThreadListAdapter(activity, theme, callbacks);
        updateThreadEmptyView();
        threadList.setAdapter(threadAdapter);
        threadList.setEmptyView(emptyPanel);
        threadList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                CodexThreadSummary thread = threadAdapter.item(position);
                callbacks.openThread(thread);
            }
        });
        LinearLayout.LayoutParams listParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1.0f
        );
        listParams.topMargin = theme.dp(12);
        page.addView(threadList, listParams);
        loadMoreThreadsButton = theme.secondaryButton(
            activity.getString(R.string.chat_load_more)
        );
        loadMoreThreadsButton.setVisibility(View.GONE);
        loadMoreThreadsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AgentRuntimeService.loadMoreThreads();
            }
        });
        theme.addWithTopMargin(page, loadMoreThreadsButton, 8);
        return page;
    }

    private Button addThreadFilter(LinearLayout filters, int label) {
        Button button = theme.secondaryButton(activity.getString(label));
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setMinHeight(theme.dp(48));
        button.setMinimumHeight(theme.dp(48));
        button.setPadding(theme.dp(6), theme.dp(4), theme.dp(6), theme.dp(4));
        int[] selected = new int[] { android.R.attr.state_selected };
        button.setTextColor(new ColorStateList(new int[][] { selected, new int[0] },
            new int[] { theme.accent, theme.secondary }));
        StateListDrawable background = new StateListDrawable();
        background.addState(selected, theme.touchBackground(
            theme.tintedSurface(theme.accent, 0.12f), Color.TRANSPARENT, 12));
        background.addState(new int[0], theme.touchBackground(Color.TRANSPARENT, Color.TRANSPARENT, 12));
        button.setBackground(background);
        filters.addView(button, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        return button;
    }

    void showThreadFilter(boolean archived, boolean enabled) {
        showingArchivedThreads = archived;
        activeThreadsButton.setSelected(!archived);
        archivedThreadsButton.setSelected(archived);
        theme.setEnabled(activeThreadsButton, enabled);
        theme.setEnabled(archivedThreadsButton, enabled);
        updateThreadEmptyView();
    }

    private LinearLayout buildThreadSearch() {
        LinearLayout search = new LinearLayout(activity);
        search.setGravity(Gravity.CENTER_VERTICAL);
        search.setAddStatesFromChildren(true);
        search.setBackground(theme.inputBackground());

        threadSearch = new EditText(activity);
        threadSearch.setHint(R.string.chat_filter_hint);
        threadSearch.setTextSize(15);
        threadSearch.setTextColor(theme.primary);
        threadSearch.setHintTextColor(theme.secondary);
        threadSearch.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        threadSearch.setSingleLine(true);
        threadSearch.setImeOptions(EditorInfo.IME_ACTION_DONE
            | EditorInfo.IME_FLAG_NO_EXTRACT_UI | EditorInfo.IME_FLAG_NO_FULLSCREEN);
        threadSearch.setMinimumHeight(theme.dp(48));
        threadSearch.setBackgroundColor(Color.TRANSPARENT);
        threadSearch.setPaddingRelative(theme.dp(12), theme.dp(4), theme.dp(6), theme.dp(4));
        threadSearch.setCompoundDrawablesRelative(
            theme.icon(R.drawable.ic_chat_search, 20, theme.secondary), null, null, null);
        threadSearch.setCompoundDrawablePadding(theme.dp(8));
        threadSearch.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                closeThreadSearchKeyboard();
                return true;
            }
            return false;
        });
        search.addView(threadSearch, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        clearThreadSearch = theme.quietIconButton(
            R.drawable.ic_chat_close, activity.getString(R.string.chat_filter_clear));
        clearThreadSearch.setVisibility(View.GONE);
        clearThreadSearch.setOnClickListener(view -> threadSearch.getText().clear());
        search.addView(clearThreadSearch, iconMarginParams(0));

        threadSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence value, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence value, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable query) {
                clearThreadSearch.setVisibility(query.length() == 0 ? View.GONE : View.VISIBLE);
                if (threadAdapter.setQuery(query.toString())) {
                    threadList.setSelection(0);
                    updateThreadEmptyView();
                }
            }
        });
        return search;
    }

    private void updateThreadEmptyView() {
        boolean filtered = threadAdapter.hasQuery();
        int label = filtered ? R.string.chat_filter_empty
            : (showingArchivedThreads ? R.string.chat_archived_empty : R.string.chat_empty);
        String text = activity.getString(label);
        if (text.contentEquals(threadEmptyView.getText())) {
            return;
        }
        int icon = filtered ? R.drawable.ic_chat_search : (showingArchivedThreads
            ? R.drawable.ic_chat_archived_threads : R.drawable.ic_chat_active_threads);
        threadEmptyView.setText(text);
        threadEmptyView.setCompoundDrawablesRelative(theme.icon(icon, 24, theme.secondary), null, null, null);
    }

    void closeThreadSearchKeyboard() {
        if (threadSearch.hasFocus()) {
            InputMethodManager keyboard = activity.getSystemService(InputMethodManager.class);
            if (keyboard != null) {
                keyboard.hideSoftInputFromWindow(threadSearch.getWindowToken(), 0);
            }
            threadSearch.clearFocus();
        }
    }

    private LinearLayout buildConversationPage() {
        ConversationLayout page = new ConversationLayout(activity, theme);

        LinearLayout selectors = new LinearLayout(activity);
        selectors.setOrientation(LinearLayout.HORIZONTAL);
        selectors.setGravity(Gravity.CENTER_VERTICAL);
        modelSpinner = new Spinner(activity, Spinner.MODE_DIALOG);
        modelSpinner.setPrompt(activity.getString(R.string.model_section));
        styleSpinner(modelSpinner);
        selectors.addView(modelSpinner, new LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            1.2f
        ));

        effortSpinner = new Spinner(activity, Spinner.MODE_DIALOG);
        effortSpinner.setPrompt(activity.getString(R.string.reasoning_effort_section));
        styleSpinner(effortSpinner);
        LinearLayout.LayoutParams effortParams = new LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            1.0f
        );
        effortParams.setMarginStart(theme.dp(6));
        selectors.addView(effortSpinner, effortParams);
        modelDetailsButton = theme.quietIconButton(
            R.drawable.ic_chat_more,
            activity.getString(R.string.chat_model_details)
        );
        modelDetailsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callbacks.showModelDetails();
            }
        });
        selectors.addView(modelDetailsButton, iconMarginParams(6));
        page.addView(selectors);

        messageScroll = new TranscriptScrollView(activity);
        messageScroll.setFillViewport(true);
        messagesContainer = new LinearLayout(activity);
        messagesContainer.setOrientation(LinearLayout.VERTICAL);
        messagesContainer.setPadding(0, theme.dp(8), 0, theme.dp(8));
        messageScroll.addView(messagesContainer, new ScrollView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        FrameLayout transcriptViewport = new FrameLayout(activity);
        transcriptViewport.addView(messageScroll, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ));
        newOutputButton = theme.secondaryButton(activity.getString(R.string.chat_new_output));
        newOutputButton.setTextSize(12);
        newOutputButton.setMinHeight(theme.dp(48));
        newOutputButton.setMinimumHeight(theme.dp(48));
        newOutputButton.setPadding(theme.dp(14), 0, theme.dp(14), 0);
        newOutputButton.setContentDescription(activity.getString(R.string.chat_show_latest_output));
        newOutputButton.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        newOutputButton.setElevation(theme.dp(3));
        newOutputButton.setVisibility(View.GONE);
        FrameLayout.LayoutParams newOutputParams = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
        );
        newOutputParams.bottomMargin = theme.dp(8);
        transcriptViewport.addView(newOutputButton, newOutputParams);
        page.addView(transcriptViewport, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1.0f
        ));

        LinearLayout composer = new LinearLayout(activity);
        composer.setOrientation(LinearLayout.VERTICAL);
        composer.setPadding(theme.dp(10), theme.dp(8), theme.dp(10), theme.dp(8));
        composer.setBackground(theme.background(theme.surface, theme.border, 22));

        LinearLayout editorContent = new LinearLayout(activity);
        editorContent.setOrientation(LinearLayout.VERTICAL);
        ScrollView editorScroll = new ScrollView(activity);
        editorScroll.setFillViewport(false);
        editorScroll.addView(editorContent, new ScrollView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        composer.addView(editorScroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        connectorStatusRow = new LinearLayout(activity);
        connectorStatusRow.setOrientation(LinearLayout.HORIZONTAL);
        connectorStatusRow.setGravity(Gravity.CENTER_VERTICAL);
        connectorStatusRow.setVisibility(View.GONE);
        connectorStatus = theme.text("", 13, theme.primary);
        connectorStatus.setLineSpacing(0.0f, 1.15f);
        connectorStatus.setSingleLine(true);
        connectorStatus.setEllipsize(TextUtils.TruncateAt.END);
        styleSelectionSummary(connectorStatus, R.string.chat_connectors);
        connectorStatusRow.addView(connectorStatus, new LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            1.0f
        ));
        clearConnectorsButton = theme.quietIconButton(
            R.drawable.ic_chat_close,
            activity.getString(R.string.chat_connector_detach)
        );
        clearConnectorsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callbacks.detachPendingConnectors();
            }
        });
        connectorStatusRow.addView(clearConnectorsButton, iconMarginParams(0));
        addAttachmentRow(editorContent, connectorStatusRow);

        importStatusRow = new LinearLayout(activity);
        importStatusRow.setOrientation(LinearLayout.HORIZONTAL);
        importStatusRow.setGravity(Gravity.CENTER_VERTICAL);
        importStatusRow.setVisibility(View.GONE);
        importStatus = theme.text("", 13, theme.primary);
        importStatus.setLineSpacing(0.0f, 1.15f);
        importStatus.setSingleLine(true);
        importStatus.setEllipsize(TextUtils.TruncateAt.END);
        styleSelectionSummary(importStatus, R.string.chat_import_files);
        importStatusRow.addView(importStatus, new LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            1.0f
        ));
        clearImportsButton = theme.quietIconButton(
            R.drawable.ic_chat_close,
            activity.getString(R.string.chat_import_detach)
        );
        clearImportsButton.setVisibility(View.GONE);
        clearImportsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callbacks.detachPendingImports();
            }
        });
        importStatusRow.addView(clearImportsButton, iconMarginParams(0));
        addAttachmentRow(editorContent, importStatusRow);

        composerInput = new EditText(activity);
        composerInput.setHint(R.string.composer_hint);
        composerInput.setHintTextColor(theme.secondary);
        composerInput.setTextColor(theme.primary);
        composerInput.setTextSize(16);
        composerInput.setBackground(theme.inputBackground());
        composerInput.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        composerInput.setGravity(Gravity.TOP | Gravity.START);
        composerInput.setMinLines(2);
        composerInput.setMaxLines(6);
        composerInput.setMinimumHeight(theme.dp(48));
        composerInput.setInputType(
            InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        );
        composerInput.setImeOptions(EditorInfo.IME_FLAG_NO_EXTRACT_UI | EditorInfo.IME_FLAG_NO_FULLSCREEN);
        composerInput.setVerticalScrollBarEnabled(true);
        composerInput.setOnTouchListener(new View.OnTouchListener() {
            private float lastY;

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                    lastY = event.getY();
                    view.getParent().requestDisallowInterceptTouchEvent(
                        view.canScrollVertically(-1) || view.canScrollVertically(1)
                    );
                } else if (event.getActionMasked() == MotionEvent.ACTION_MOVE) {
                    int direction = event.getY() < lastY ? 1 : -1;
                    view.getParent().requestDisallowInterceptTouchEvent(view.canScrollVertically(direction));
                    lastY = event.getY();
                } else if (event.getActionMasked() == MotionEvent.ACTION_UP
                    || event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                    view.getParent().requestDisallowInterceptTouchEvent(false);
                }
                return false;
            }
        });
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        editorContent.addView(composerInput, inputParams);

        LinearLayout composerRow = new LinearLayout(activity);
        composerRow.setOrientation(LinearLayout.HORIZONTAL);
        composerRow.setGravity(Gravity.CENTER_VERTICAL);
        importButton = theme.quietIconButton(
            R.drawable.ic_chat_add,
            activity.getString(R.string.chat_import_files)
        );
        importButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callbacks.openDocumentImportPicker();
            }
        });
        composerRow.addView(importButton);

        connectorButton = theme.quietIconButton(
            R.drawable.ic_chat_connectors,
            activity.getString(R.string.chat_connectors)
        );
        connectorButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callbacks.openConnectorPicker();
            }
        });
        composerRow.addView(connectorButton, iconMarginParams(4));

        reviewButton = theme.quietIconButton(
            R.drawable.ic_chat_review,
            activity.getString(R.string.review_mode_action)
        );
        reviewButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ReviewModeDialog.show(
                    activity,
                    theme,
                    AgentRuntimeService.maximumReviewInstructionsCharacters(),
                    new ReviewModeDialog.Starter() {
                        @Override
                        public boolean start(String instructions) {
                            return AgentRuntimeService.startCustomReview(instructions);
                        }
                    }
                );
            }
        });
        composerRow.addView(reviewButton, iconMarginParams(4));
        composerRow.addView(new View(activity), new LinearLayout.LayoutParams(0, 0, 1.0f));

        stopButton = theme.dangerIconButton(
            R.drawable.ic_chat_stop,
            activity.getString(R.string.turn_stop)
        );
        stopButton.setVisibility(View.GONE);
        stopButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AgentRuntimeService.interruptTurn();
            }
        });
        composerRow.addView(stopButton);

        sendButton = theme.primaryIconButton(
            R.drawable.ic_chat_send,
            activity.getString(R.string.message_send)
        );
        sendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callbacks.sendComposerInput();
            }
        });
        composerRow.addView(sendButton, iconMarginParams(6));
        theme.addWithTopMargin(composer, composerRow, 6);
        page.addView(composer, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        page.bindComposer(selectors, composer, editorScroll, composerInput);
        return page;
    }

    private void styleSpinner(Spinner spinner) {
        spinner.setBackground(theme.touchBackground(theme.surfaceRaised, theme.border, 14));
        spinner.setPadding(theme.dp(10), 0, theme.dp(8), 0);
        spinner.setMinimumHeight(theme.dp(48));
    }

    private void addAttachmentRow(LinearLayout editor, LinearLayout row) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = theme.dp(4);
        editor.addView(row, params);
    }

    private void styleSelectionSummary(final TextView summary, final int titleResource) {
        summary.setMinimumHeight(theme.dp(48));
        summary.setGravity(Gravity.CENTER_VERTICAL);
        summary.setPaddingRelative(theme.dp(10), 0, theme.dp(8), 0);
        summary.setCompoundDrawablesRelative(null, null,
            theme.icon(R.drawable.ic_android_freedom_info, 16, theme.secondary), null);
        summary.setCompoundDrawablePadding(theme.dp(6));
        summary.setBackground(theme.touchBackground(theme.surfaceRaised, Color.TRANSPARENT, 12));
        summary.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showChatDetails(activity.getString(titleResource), summary.getText());
            }
        });
    }

    void showChatDetails(String title, CharSequence details) {
        dismissChatDetails();
        TextView body = theme.body(details.toString());
        body.setTextIsSelectable(true);
        body.setPadding(theme.dp(20), theme.dp(12), theme.dp(20), theme.dp(12));
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(body);
        chatDetailsDialog = new AlertDialog.Builder(activity)
            .setTitle(title)
            .setView(scroll)
            .setPositiveButton(android.R.string.ok, null)
            .create();
        chatDetailsDialog.show();
    }

    void dismissChatDetails() {
        if (chatDetailsDialog != null) {
            chatDetailsDialog.dismiss();
            chatDetailsDialog = null;
        }
    }

    private LinearLayout.LayoutParams iconMarginParams(int leftMarginDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMarginStart(theme.dp(leftMarginDp));
        return params;
    }

}
