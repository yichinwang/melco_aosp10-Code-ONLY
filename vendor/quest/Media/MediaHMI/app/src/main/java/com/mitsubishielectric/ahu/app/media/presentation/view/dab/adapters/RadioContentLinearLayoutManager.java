/**
 * @file       RadioContentLinearLayoutManager.java
 * @brief      Custom LinearLayoutManager for DAB
 * @copyright  COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Eldhose Kurien
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters;

import android.content.Context;
import android.util.Log;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


public class RadioContentLinearLayoutManager extends LinearLayoutManager {
    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    public RadioContentLinearLayoutManager(Context context) {
        super(context);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    @Override
    public void onLayoutChildren(RecyclerView.Recycler recycler, RecyclerView.State state) {
        try {
            super.onLayoutChildren(recycler, state);
        } catch (IndexOutOfBoundsException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Exception :" + e.getMessage());
            TraceLog.exceptionLog("Index Out of Bound", e);
            mLogUtility.info(MediaHmiLogIds.RADIO_CONTENT_LINEAR_LAYOUT_INDEX_OUT_EXCEPTION);
        }
    }
}
