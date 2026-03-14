/**
 * @file       PresetPopupPageFragment.java.
 * @brief      This file contains implementation
 *             of PresetPopupPageFragment class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Archana VG.
 */


package com.mitsubishielectric.ahu.app.media.presentation.view;

import static com.mitsubishielectric.ahu.app.media.domain.hmidata.media.IMediaServiceRequests.TAG;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.decorator.GridItemDecoration;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Fragment class to display the list item in to the view pager.
 */
public class PresetPopupPageFragment extends Fragment {


    /**
     * Adapter to populate the recycler view list item.
     */
    private RecyclerView.Adapter mAdapter = null;

    /**
     * Variable to update the row span count of the grid.
     */
    private int mSpanCount = MediaConstants.CONST_ZERO;

    /**
     * Variable to update the vertical spacing of the list item.
     */
    private int mVerticalSpacing = MediaConstants.CONST_ZERO;

    /**
     * Variable to update the horizontal spacing of the list item.
     */
    private int mHorizontalSpacing = MediaConstants.CONST_ZERO;


    /**
     * Primary constructor of the frgmanet
     */
    public PresetPopupPageFragment() {
        // Required empty public constructor
    }

    /**
     * @brief Fragment life cycle method onCreateView
     * @param inflater           : object of LayoutInflater
     * @param container          : object of ViewGroup
     * @param savedInstanceState : object of Bundle
     * @return View : Instance of View.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_page, container, false);
    }

    /**
     * @brief Fragment life cycle method onCreateView
     * @param view               : Instance of View.
     * @param savedInstanceState : object of Bundle
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        RecyclerView recyclerView = view.findViewById(R.id.rvNames);

        if (mAdapter != null) {
            recyclerView.setAdapter(mAdapter);
        } else {
            TraceLog.log(Log.ERROR, TAG, "mAdapter");
        }
        if (mSpanCount != RadioConstants.ZERO_VALUE) {
            recyclerView.setLayoutManager(new GridLayoutManager(getContext(), mSpanCount));
            recyclerView.addItemDecoration(new GridItemDecoration(mSpanCount, mVerticalSpacing,
                    mHorizontalSpacing, false));
        } else {
            TraceLog.log(Log.ERROR, TAG, "SpanCount is zero");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the total item count from the adapter.
     * @return int : total items count in the list.
     */
    public int getItemCount() {
        return mAdapter != null ? mAdapter.getItemCount() : 0;
    }

    /**
     * @brief Method to set the adapter.
     * @param adapter : Recycler.Adapter to set in the recycler view.
     */
    public void setAdapter(RecyclerView.Adapter adapter) {
        mAdapter = adapter;
    }

    /**
     * @param span : count of the row span.
     * @brief Method to set the row span count of the grid layout.
     */
    public void setSpan(int span) {
        this.mSpanCount = span;
    }

    /**
     * @brief Method to set the column space of the grid layout.
     * @param verticalSpacing : column spacing value.
     */
    public void setVerticalSpacing(int verticalSpacing) {
        this.mVerticalSpacing = verticalSpacing;
    }

    /**
     * @brief Method to set the coulumn spacing of the grid layout.
     * @param horizontalSpacing : row spacing value.
     */
    public void setHorizontalSpacing(int horizontalSpacing) {
        this.mHorizontalSpacing = horizontalSpacing;
    }
}
