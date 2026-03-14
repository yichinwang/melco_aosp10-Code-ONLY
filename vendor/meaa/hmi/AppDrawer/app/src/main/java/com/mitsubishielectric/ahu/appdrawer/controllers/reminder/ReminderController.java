/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer.controllers.reminder;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.EnumMap;

/**
 * Created by sergii.muzychuk@globallogic.com on 04.12.20.
 */
public class ReminderController {

    private static final String TAG = ReminderController.class.getSimpleName();

    private final EnumMap<EPresentationType, ReminderPresentation> mReminderInterfaces;
    @SuppressWarnings("rawtypes")
    private final RecyclerView.Adapter mAdapter;

    @SuppressWarnings("rawtypes")
    public ReminderController(RecyclerView.Adapter adapter) {
        mAdapter = adapter;
        mReminderInterfaces = new EnumMap<>(EPresentationType.class);
    }

    public void checkReminder(boolean isFSSReady) {
        apply(getState(isFSSReady));
    }

    private void apply(EState state) {
        GLog.d(TAG, "apply: " + state);
        for (ReminderPresentation reminderInterface : mReminderInterfaces.values()) {
            reminderInterface.apply(state);
        }
    }

    private EState getState(boolean isFSSReady) {
        EState state;
        if (!isFSSReady) {
            state = EState.ItemsLoading;
        } else {
            if (mAdapter != null && mAdapter.getItemCount() == 0) {
                state = EState.NoItems;
            } else {
                state = EState.NoReminder;
            }
        }
        return state;
    }

    public void clearView() {
        for (ReminderPresentation reminderInterface : mReminderInterfaces.values()) {
            reminderInterface.clear();
        }
    }

    public void setView(@NonNull View view) {
        for (ReminderPresentation reminderInterface : mReminderInterfaces.values()) {
            reminderInterface.setView(view);
        }
    }

    public void add(EPresentationType eViewType) {
        switch (eViewType) {
            case ItemsLoading:
                mReminderInterfaces.put(EPresentationType.ItemsLoading, new ItemsLoadingPresentation());
                break;
            case NoItems:
                mReminderInterfaces.put(EPresentationType.NoItems, new NoItemsAvailablePresentation());
                break;
            default:
                break;
        }
    }

    interface ReminderPresentation {
        void setView(View view);
        void clear();
        void apply(EState state);
    }

    enum EState {
        ItemsLoading,
        NoItems,
        NoReminder
    }

    public enum EPresentationType {
        ItemsLoading,
        NoItems,
    }
}
