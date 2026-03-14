/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.controllers.reminder;

import androidx.annotation.NonNull;
import android.view.View;
import android.widget.TextView;

import com.mitsubishielectric.ahu.appdrawer.R;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import com.mitsubishielectric.ahu.appdrawer.controllers.reminder.ReminderController.ReminderPresentation;
import com.mitsubishielectric.ahu.appdrawer.controllers.reminder.ReminderController.EState;

/**
 * Created by sergii.muzychuk@globallogic.com on 04.12.20.
 */
class NoItemsAvailablePresentation implements ReminderPresentation {

    private static final String TAG = NoItemsAvailablePresentation.class.getSimpleName();

    private TextView mNoItemsTextView;

    protected static final int SHOW_START_DELAY_LONG_REMINDER = 150;

    @Override
    public void setView(@NonNull View view) {
        mNoItemsTextView = view.findViewById(R.id.fragment_long_reminder);
    }

    @Override
    public void apply(EState state) {
        if (mNoItemsTextView == null) {
            GLog.d(TAG, "apply: skip");
            return;
        }
        if (EState.NoItems.equals(state)) {
            mNoItemsTextView.setVisibility(View.VISIBLE);
            mNoItemsTextView.animate()
                    .setStartDelay(SHOW_START_DELAY_LONG_REMINDER)
                    .alpha(1F).start();
        } else {
            mNoItemsTextView.setAlpha(0);
            mNoItemsTextView.setVisibility(View.GONE);
        }
    }

    @Override
    public void clear() {
        mNoItemsTextView = null;
    }
}
