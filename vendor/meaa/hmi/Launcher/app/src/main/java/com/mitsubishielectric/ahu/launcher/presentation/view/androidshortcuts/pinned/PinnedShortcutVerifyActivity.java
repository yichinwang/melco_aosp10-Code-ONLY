/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.pinned;

import android.app.Activity;
import android.content.Context;
import android.content.pm.LauncherApps;
import android.os.Bundle;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by taras.butkevych@globallogic.com on 05.05.2021.
 */

public final class PinnedShortcutVerifyActivity extends Activity {
    private static final String TAG = PinnedShortcutVerifyActivity.class.getSimpleName();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        final LauncherApps launcherApps = (LauncherApps) getSystemService(
                Context.LAUNCHER_APPS_SERVICE);
        if (launcherApps != null) {
            approvePinnedShortcutRequest(launcherApps.getPinItemRequest(this.getIntent()));
        }
        this.finish();
    }

    private void approvePinnedShortcutRequest(LauncherApps.PinItemRequest pinItemRequest) {
        if (pinItemRequest != null && pinItemRequest.getShortcutInfo() != null) {
            GLog.d(TAG, "Pinned shortcut was auto approved. Shortcut id = " +
                    pinItemRequest.getShortcutInfo().getId() + " , package = " +
                    pinItemRequest.getShortcutInfo().getPackage());
            pinItemRequest.accept();
        }
    }
}