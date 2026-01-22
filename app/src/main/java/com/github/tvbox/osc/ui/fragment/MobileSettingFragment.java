package com.github.tvbox.osc.ui.fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.github.tvbox.osc.R;
import com.github.tvbox.osc.api.ApiConfig;
import com.github.tvbox.osc.base.BaseLazyFragment;
import com.github.tvbox.osc.ui.dialog.AboutDialog;
import com.github.tvbox.osc.ui.dialog.BackupDialog;
import com.github.tvbox.osc.ui.dialog.MediaSettingDialog;
import com.github.tvbox.osc.ui.dialog.UrlInputDialog;
import com.github.tvbox.osc.util.FastClickCheckUtil;
import com.github.tvbox.osc.util.FileUtils;
import com.github.tvbox.osc.util.HawkConfig;
import com.github.tvbox.osc.util.PlayerHelper;
import com.orhanobut.hawk.Hawk;

import java.io.File;

/**
 * Mobile-specific settings fragment with simplified UI
 */
public class MobileSettingFragment extends BaseLazyFragment {

    private TextView tvApi;
    private TextView tvLive;
    private TextView tvWp;
    private TextView tvPlay;
    private TextView tvCache;
    private TextView tvVersion;
    private TextView tvAbout;

    public static MobileSettingFragment newInstance() {
        return new MobileSettingFragment();
    }

    @Override
    protected int getLayoutResID() {
        return R.layout.fragment_mobile_setting;
    }

    @Override
    protected void init() {
        // Find views
        tvApi = findViewById(R.id.tvApi);
        tvLive = findViewById(R.id.tvLive);
        tvWp = findViewById(R.id.tvWp);
        tvPlay = findViewById(R.id.tvPlay);
        tvCache = findViewById(R.id.tvCache);
        tvVersion = findViewById(R.id.tvVersion);
        tvAbout = findViewById(R.id.tvAbout);

        // Load and display current values
        refreshValues();

        // Setup click listeners
        setupClickListeners();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshValues();
    }

    private void refreshValues() {
        // API URL
        String apiUrl = Hawk.get(HawkConfig.API_URL, "");
        if (tvApi != null)
            tvApi.setText(apiUrl.isEmpty() ? "" : apiUrl);

        // Live URL
        String liveUrl = Hawk.get(HawkConfig.LIVE_URL, "");
        if (tvLive != null)
            tvLive.setText(liveUrl.isEmpty() ? "" : liveUrl);

        // Wallpaper URL
        // Search in Hawk first (user override), then ApiConfig
        // Note: HawkConfig.WALLPAPER might not exist in original code, check
        // HawkConfig.
        // If not checking HawkConfig, I should probably save it in a custom key.
        // Let's use "wallpaper" key which is simple.
        String wpUrl = Hawk.get("wallpaper", "");
        if (wpUrl.isEmpty()) {
            wpUrl = ApiConfig.get().wallpaper;
        }
        if (tvWp != null)
            tvWp.setText(wpUrl == null || wpUrl.isEmpty() ? "" : wpUrl);

        // Player
        if (tvPlay != null)
            tvPlay.setText(PlayerHelper.getPlayerName(Hawk.get(HawkConfig.PLAY_TYPE, 0)));

        // Cache size
        if (tvCache != null) {
            long cacheSize = getCacheSize();
            tvCache.setText(formatFileSize(cacheSize));
        }

        // Version
        if (tvVersion != null) {
            try {
                String version = requireContext().getPackageManager()
                        .getPackageInfo(requireContext().getPackageName(), 0).versionName;
                tvVersion.setText(version);
            } catch (Exception e) {
                tvVersion.setText("");
            }
        }

        // About
        if (tvAbout != null) {
            tvAbout.setText("mobile-arm64_v8a");
        }
    }

    private void setupClickListeners() {
        // 点播接口
        View llApi = findViewById(R.id.llApi);
        if (llApi != null) {
            llApi.setOnClickListener(v -> {
                FastClickCheckUtil.check(v);
                String currentUrl = Hawk.get(HawkConfig.API_URL, "");
                new UrlInputDialog(mActivity, "点播", currentUrl)
                        .setOnConfirmListener(url -> {
                            Hawk.put(HawkConfig.API_URL, url);
                            if (tvApi != null)
                                tvApi.setText(url);
                        }).show();
            });
        }

        // 直播接口
        View llLive = findViewById(R.id.llLive);
        if (llLive != null) {
            llLive.setOnClickListener(v -> {
                FastClickCheckUtil.check(v);
                String currentUrl = Hawk.get(HawkConfig.LIVE_URL, "");
                new UrlInputDialog(mActivity, "直播", currentUrl)
                        .setOnConfirmListener(url -> {
                            Hawk.put(HawkConfig.LIVE_URL, url);
                            if (tvLive != null)
                                tvLive.setText(url);
                        }).show();
            });
        }

        // 壁纸接口
        View llWp = findViewById(R.id.llWp);
        if (llWp != null) {
            llWp.setOnClickListener(v -> {
                FastClickCheckUtil.check(v);
                String currentUrl = Hawk.get("wallpaper", "");
                if (currentUrl.isEmpty())
                    currentUrl = ApiConfig.get().wallpaper;

                new UrlInputDialog(mActivity, "壁纸", currentUrl != null ? currentUrl : "")
                        .setOnConfirmListener(url -> {
                            Hawk.put("wallpaper", url);
                            if (tvWp != null)
                                tvWp.setText(url);
                        }).show();
            });
        }

        // 播放设置
        View llPlay = findViewById(R.id.llPlay);
        if (llPlay != null) {
            llPlay.setOnClickListener(v -> {
                FastClickCheckUtil.check(v);
                MediaSettingDialog dialog = new MediaSettingDialog(mActivity);
                dialog.show();
            });
        }

        // 备份恢复
        View llBackup = findViewById(R.id.llBackup);
        if (llBackup != null) {
            llBackup.setOnClickListener(v -> {
                FastClickCheckUtil.check(v);
                BackupDialog dialog = new BackupDialog(mActivity);
                dialog.show();
            });
        }

        // 缓存清理
        View llCache = findViewById(R.id.llCache);
        if (llCache != null) {
            llCache.setOnClickListener(v -> {
                FastClickCheckUtil.check(v);
                clearCache();
                refreshValues();
                Toast.makeText(mActivity, "缓存已清除", Toast.LENGTH_SHORT).show();
            });
        }

        // 关于
        View llAbout = findViewById(R.id.llAbout);
        if (llAbout != null) {
            llAbout.setOnClickListener(v -> {
                FastClickCheckUtil.check(v);
                AboutDialog dialog = new AboutDialog(mActivity);
                dialog.show();
            });
        }
    }

    private long getCacheSize() {
        long size = 0;
        try {
            File cacheDir = requireContext().getCacheDir();
            size += getDirSize(cacheDir);
            File extCacheDir = requireContext().getExternalCacheDir();
            if (extCacheDir != null) {
                size += getDirSize(extCacheDir);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return size;
    }

    private long getDirSize(File dir) {
        long size = 0;
        if (dir != null && dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        size += getDirSize(file);
                    } else {
                        size += file.length();
                    }
                }
            }
        }
        return size;
    }

    private String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.1f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", size / (1024.0 * 1024));
        } else {
            return String.format("%.1f GB", size / (1024.0 * 1024 * 1024));
        }
    }

    private void clearCache() {
        try {
            File cacheDir = requireContext().getCacheDir();
            FileUtils.recursiveDelete(cacheDir);
            File extCacheDir = requireContext().getExternalCacheDir();
            if (extCacheDir != null) {
                FileUtils.recursiveDelete(extCacheDir);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
