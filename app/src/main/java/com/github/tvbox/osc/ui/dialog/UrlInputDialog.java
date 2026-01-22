package com.github.tvbox.osc.ui.dialog;

import android.app.Dialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.github.tvbox.osc.R;
import com.github.tvbox.osc.ui.activity.HomeActivity;
import com.github.tvbox.osc.ui.adapter.ApiHistoryDialogAdapter;
import com.github.tvbox.osc.util.HawkConfig;
import com.orhanobut.hawk.Hawk;

import java.util.ArrayList;
import java.util.List;

import androidx.constraintlayout.widget.ConstraintLayout;
import android.view.ViewGroup;

import com.github.tvbox.osc.bean.SourceBean;
import com.github.tvbox.osc.ui.dialog.SelectDialog;
import com.github.tvbox.osc.ui.adapter.SelectDialogAdapter;
import com.owen.tvrecyclerview.widget.TvRecyclerView;
import com.owen.tvrecyclerview.widget.V7GridLayoutManager;
import me.jessyan.autosize.utils.AutoSizeUtils;

/**
 * Simple URL input dialog for mobile settings
 */
public class UrlInputDialog extends Dialog {

    private final EditText etInput;
    private final TextView tvTitle;
    private OnConfirmListener listener;

    public interface OnConfirmListener {
        void onConfirm(String url);
    }

    public UrlInputDialog(@NonNull Context context, String title, String currentValue) {
        super(context, R.style.CustomDialogStyleDim);

        View view = LayoutInflater.from(context).inflate(R.layout.dialog_url_input, null);
        setContentView(view);

        // Setup window
        Window window = getWindow();
        if (window != null) {
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
            window.setBackgroundDrawableResource(android.R.color.transparent);
        }

        tvTitle = view.findViewById(R.id.tvTitle);
        etInput = view.findViewById(R.id.etInput);
        TextView btnCancel = view.findViewById(R.id.btnCancel);
        TextView btnConfirm = view.findViewById(R.id.btnConfirm);

        tvTitle.setText(title);
        if (currentValue != null && !currentValue.isEmpty()) {
            etInput.setText(currentValue);
            etInput.setSelection(currentValue.length());
        }

        btnCancel.setOnClickListener(v -> dismiss());

        setupHistory(title, etInput);
        setupFolder();

        btnConfirm.setOnClickListener(v -> {
            String url = etInput.getText().toString().trim();
            // Handle file:// to clan://localhost/
            if (url.startsWith("file://")) {
                url = url.replace("file://", "clan://localhost/");
            } else if (url.startsWith("./")) {
                url = url.replace("./", "clan://localhost/");
            }
            // Save to history
            saveHistory(title, url);

            if (listener != null) {
                listener.onConfirm(url);
            }
            dismiss();
        });
    }

    private void setupHistory(String title, EditText input) {
        ImageView btnHistory = findViewById(R.id.btnHistory);
        if (btnHistory == null)
            return;

        String key = null;
        if (title.contains("点播"))
            key = HawkConfig.API_HISTORY;
        else if (title.contains("直播"))
            key = HawkConfig.LIVE_HISTORY;
        // Wallpaper history not standard, skipping or maybe add later

        final String historyKey = key;
        if (historyKey == null) {
            btnHistory.setVisibility(View.GONE);
            return;
        }

        btnHistory.setOnClickListener(v -> {
            ArrayList<String> history = Hawk.get(historyKey, new ArrayList<>());
            if (history.isEmpty()) {
                Toast.makeText(getContext(), "暂无历史记录", Toast.LENGTH_SHORT).show();
                return;
            }
            String current = input.getText().toString().trim();
            int idx = history.indexOf(current);
            if (idx < 0)
                idx = 0;

            ApiHistoryDialog dialog = new ApiHistoryDialog(getContext());
            dialog.setTip("历史记录");
            dialog.setAdapter(new ApiHistoryDialogAdapter.SelectDialogInterface() {
                @Override
                public void click(String value) {
                    input.setText(value);
                    dialog.dismiss();
                }

                @Override
                public void del(String value, ArrayList<String> data) {
                    Hawk.put(historyKey, data);
                }
            }, history, idx);
            dialog.show();
        });
    }

    private void saveHistory(String title, String url) {
        if (url.isEmpty())
            return;
        String key = null;
        if (title.contains("点播"))
            key = HawkConfig.API_HISTORY;
        else if (title.contains("直播"))
            key = HawkConfig.LIVE_HISTORY;

        if (key != null) {
            ArrayList<String> history = Hawk.get(key, new ArrayList<>());
            if (!history.contains(url))
                history.add(0, url);
            if (history.size() > 20)
                history.remove(20);
            Hawk.put(key, history);
        }
    }

    private void setupFolder() {
        ImageView btnFolder = findViewById(R.id.btnFolder);
        if (btnFolder != null) {
            btnFolder.setOnClickListener(v -> {
                Toast.makeText(getContext(), "请手动输入本地路径 file://...", Toast.LENGTH_LONG).show();
            });
        }
    }

    public UrlInputDialog setOnConfirmListener(OnConfirmListener listener) {
        this.listener = listener;
        return this;
    }
}
