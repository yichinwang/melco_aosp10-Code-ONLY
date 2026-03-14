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
import java.util.Locale;

import static com.mitsubishielectric.ahu.launcher.presentation.view.common.notification.NotificationsManager.ACTION_UNDO_REMOVE_PAGE;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 19.02.20.
 */

public class UndoRemovePageActionManager {

    private static final String TAG = UndoRemovePageActionManager.class.getSimpleName();

    private final List<UndoRemovePageActionListener> mListeners;

    private UndoRemovePageActionManager() {
        mListeners = new ArrayList<>();
    }

    public static UndoRemovePageActionManager getInstance() {
        return InstanceHolder.sInstance;
    }

    public void init(Context context) {
        registerUndoRemovePageReceiver(context);
    }

    public void subscribe(UndoRemovePageActionListener listener) {
        mListeners.add(listener);
    }

    public void unsubscribe(UndoRemovePageActionListener listener) {
        mListeners.remove(listener);
    }

    private void registerUndoRemovePageReceiver(Context context) {
        String logString = String.format(Locale.US,
                "registerUndoRemovePageReceiver(%s); this = %s", context, this);
        GLog.d(TAG, logString);

        BroadcastReceiver undoRemovePageReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                // Ignore "Undo" click while ReorderPages screen is open
                Navigator instance = Navigator.getInstance();
                if (instance.isReorderPageShown() || instance.isChooseWidgetFragmentShown()) {
                    GLog.d(TAG, "ignore undo click cause screen has been changed");
                } else {
                    GLog.d(TAG, "onUndoRemove");
                    mListeners.forEach(UndoRemovePageActionListener::onUndoRemove);
                }
            }
        };
        context.registerReceiver(undoRemovePageReceiver, new IntentFilter(ACTION_UNDO_REMOVE_PAGE));
    }

    public interface UndoRemovePageActionListener {
        void onUndoRemove();
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final UndoRemovePageActionManager sInstance = new UndoRemovePageActionManager();
    }
}
