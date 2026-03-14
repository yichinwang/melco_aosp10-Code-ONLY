/**
 * @file      SiriusxmLinearTunerChannelListAdapter.java.
 * @brief     This file contains SiriusxmLinearTunerChannelListAdapter implementation
 *            for setting up Adapter for Channel List
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Abhijith.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmLinearTunerPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.holders.LinearTunerGapHolder;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.holders.LinearTunerNormalHolder;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief  Implementation of SiriusxmLinearTunerChannelListAdapter class.
 *         It displays Channel list and been called from SiriusxmLinearTunerFragment.
 */
public class SiriusxmLinearTunerChannelListAdapter extends
        RecyclerView.Adapter<RecyclerView.ViewHolder> {

    /**
     * Variable to store object of ISiriusxmLinearTunerPresenter.
     */
    private final ISiriusxmLinearTunerPresenter mSiriusxmLinearTunerPresenter;

    /**
     * Variable to store Context.
     */
    private final Context mContext;

    /**
     * @brief SiriusxmLinearTunerChannelListAdapter Constructor class.
     * @param siriusxmLinearTunerPresenter : Instance of SiriusxmLinearTunerPresenter.
     */
    public SiriusxmLinearTunerChannelListAdapter(ISiriusxmLinearTunerPresenter siriusxmLinearTunerPresenter,
                                                 Context context) {
        TraceLog.entryLog();
        mSiriusxmLinearTunerPresenter = siriusxmLinearTunerPresenter;
        mContext = context;
        TraceLog.exitLog();
    }

    /**
     * @brief  Called when a new setting list item need to be created.
     * @param  parent : Parent view group.
     * @param  viewType : View type as returned by getViewType.
     * @return ViewHolder : Returns recycler view base holder based on view type.
     */
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        //Variable to store inflated view based on VIEW TYPE.
        View inflatedView;
        RecyclerView.ViewHolder linearTunerBaseHolder;

        if (viewType == SiriusXmConstants.VIEW_TYPE_NORMAL) {
            inflatedView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_linear_tuner_normal, parent, false);
            linearTunerBaseHolder = new LinearTunerNormalHolder(inflatedView,
                    mSiriusxmLinearTunerPresenter, mContext);
        } else {
            inflatedView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_linear_tuner_gap, parent, false);
            linearTunerBaseHolder = new LinearTunerGapHolder(inflatedView);
        }

        return linearTunerBaseHolder;
    }

    /**
     * @brief Called to bind and display data in view holder classes.
     * @param myViewHolder : Instance of the RecyclerView ViewHolder.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder myViewHolder, int position) {
        if (myViewHolder.getItemViewType() == SiriusXmConstants.VIEW_TYPE_NORMAL) {
            mSiriusxmLinearTunerPresenter
                    .onBindRowViewAtPosition((LinearTunerNormalHolder) myViewHolder, position);
        }
    }

    /**
     * @brief  Method, returns for returning view type.
     *         VIEW_TYPE_NORMAL for Normal Tiles and
     *         VIEW_TYPE_GAP for TRANSPARENT GAP, representing last channel in a List.
     * @return int : Item View Type Position.
     */
    @Override
    public int getItemViewType(int position) {
        return mSiriusxmLinearTunerPresenter.getRowViewType(position);
    }

    /**
     * @brief  Method, returns the total list item count.
     *         For infinite functionality, returning bigger value than
     *         number of channels.
     * @return int : Total list count.
     */
    @Override
    public int getItemCount() {
        return mSiriusxmLinearTunerPresenter.getRowsCount();
    }
}