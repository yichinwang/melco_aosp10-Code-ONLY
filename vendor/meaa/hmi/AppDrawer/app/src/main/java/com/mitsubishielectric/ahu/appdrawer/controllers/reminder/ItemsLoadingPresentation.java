/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.controllers.reminder;

import android.view.View;

import com.mitsubishielectric.ahu.appdrawer.R;

/**
 * Created by sergii.muzychuk@globallogic.com on 04.12.20.
 */
class ItemsLoadingPresentation implements ReminderController.ReminderPresentation {

    private View mProgressBar;
    private View mProgressText;
    private View mProgressSubtext;
    private View mRadioBtnAtoZ;
    private View mRadioBtnZtoA;

    public void setView(View view) {
        mProgressBar = view.findViewById(R.id.tab_progress);
        mProgressText = view.findViewById(R.id.tab_progress_text);
        mProgressSubtext = view.findViewById(R.id.tab_progress_subtext);
        mRadioBtnAtoZ = view.findViewById(R.id.sort_radio_btn_a_z);
        mRadioBtnZtoA = view.findViewById(R.id.sort_radio_btn_z_a);
    }

    @Override
    public void apply(ReminderController.EState state) {
        if (ReminderController.EState.ItemsLoading.equals(state)) {
            setProgressVisibility(View.VISIBLE);
            setSortButtonsVisibility(View.GONE);
        } else {
            setProgressVisibility(View.GONE);
            setSortButtonsVisibility(View.VISIBLE);
        }
    }

    @Override
    public void clear() {
        mProgressBar = null;
        mProgressText = null;
        mProgressSubtext = null;
    }

    private void setProgressVisibility(int visibility) {
        if (mProgressBar != null) {
            mProgressBar.setVisibility(visibility);
        }
        if (mProgressText != null) {
            mProgressText.setVisibility(visibility);
        }
        if (mProgressSubtext != null) {
            mProgressSubtext.setVisibility(visibility);
        }
    }

    private void setSortButtonsVisibility(int visibility) {
        if (mRadioBtnAtoZ != null) {
            mRadioBtnAtoZ.setVisibility(visibility);
        }
        if (mRadioBtnZtoA != null) {
            mRadioBtnZtoA.setVisibility(visibility);
        }
    }
}
