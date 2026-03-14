/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.model;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.presentation.navigation.Navigator;

import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.launcher.presentation.view.common.notification.NotificationsManager.ACTION_REORDER_PAGES;

/**
 * Created by Volodymyr Maifet <volodymyr.maifet@globallogic.com> on 06.07.20.
 */
public class ReorderPagesActionManager {
    private static final String TAG = ReorderPagesActionManager.class.getSimpleName();

    private final List<ReorderPagesActionListener> mListeners;

    private ReorderPagesActionManager() {
        mListeners = new ArrayList<>();
    }

    public void init(Context context) {
        registerReorderPagesReceiver(context);
        GLog.d(TAG, "init");
    }

    /**
     *  Add a listener to be invoked when "Reorder" button in popup is clicked
     *
     * @param listener {@link ReorderPagesActionListener}
    */
    public void subscribe(ReorderPagesActionListener listener) {
        mListeners.add(listener);
    }

    /**
     * Remove a listener
     *
     * @param listener {@link ReorderPagesActionListener}
     * @return True if success, false otherwise
     */
    public boolean unsubscribe(ReorderPagesActionListener listener) {
        return mListeners.remove(listener);
    }

    /**
     * Is used to get instance of ReorderPagesActionManager
     *
     * @return singleton instance of ReorderPagesActionManager
     */
    public static ReorderPagesActionManager getInstance() {
        return InstanceHolder.sInstance;
    }

    private void registerReorderPagesReceiver(Context context) {
        BroadcastReceiver reorderPagesReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (CarInMotionManager.getInstance().isCarInMotion()) {
                    Navigator.getInstance().showDdcPopup(context);
                } else {
                    mListeners.forEach(ReorderPagesActionListener::onReorderPages);
                }
            }
        };
        context.registerReceiver(reorderPagesReceiver, new IntentFilter(ACTION_REORDER_PAGES));
    }

    /**
     * Interface definition for a callback to be invoked
     * when "Reorder" button in popup is clicked
     */
    public interface ReorderPagesActionListener {
        /**
         * Called when "Reorder" button in popup is clicked
         */
        void onReorderPages();
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final ReorderPagesActionManager sInstance = new ReorderPagesActionManager();
    }
}
