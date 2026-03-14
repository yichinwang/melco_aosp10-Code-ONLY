/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.manageshortcuts;

import android.content.Context;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class ManageShortcutsLayoutManager extends GridLayoutManager {

    private static final String TAG = ManageShortcutsLayoutManager.class.getSimpleName();

    ManageShortcutsLayoutManager(final Context context, final int spanCount) {
        super(context, spanCount);
    }

    @Override
    public void onLayoutChildren(final RecyclerView.Recycler recycler, final RecyclerView.State state) {
        try {
            super.onLayoutChildren(recycler, state);
        } catch (IndexOutOfBoundsException e) {
            GLog.e(TAG, "meet an IndexOutOfBoundsException in RecyclerView. Inconsistency detected");
        }
    }
}
