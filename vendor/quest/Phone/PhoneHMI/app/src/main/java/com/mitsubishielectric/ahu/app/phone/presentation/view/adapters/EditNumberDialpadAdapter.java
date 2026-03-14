package com.mitsubishielectric.ahu.app.phone.presentation.view.adapters;

/**
 * @file      EditNumberDialpadAdapter.java
 * @brief     Adapter view to show dialpad
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Aju P
 */

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.presentation.view.DialpadItemClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * Adapter view to show dialpad
 */
public class EditNumberDialpadAdapter extends RecyclerView.Adapter<EditNumberDialpadAdapter.DialerViewHolder> {

    /**
     * Static constants
     */
    private static final int COUNT = 12;
    private static final int POSITION_ELEVEN = 11;
    private static final int POSITION_TEN = 10;
    private static final int POSITION_NINE = 9;
    private static final String STAR = "*";
    private static final String ZERO = "0";
    private static final String HASH = "#";
    private static final String PLUS = "+";

    /**
     * Resources for dialpad number background
     */
    String[] mResources  = { PhoneDrawableConstants
            .NumberKeyPad.BTN_ONE, PhoneDrawableConstants
            .NumberKeyPad.BTN_TWO, PhoneDrawableConstants
            .NumberKeyPad.BTN_THREE, PhoneDrawableConstants
            .NumberKeyPad.BTN_FOUR, PhoneDrawableConstants
            .NumberKeyPad.BTN_FIVE, PhoneDrawableConstants
            .NumberKeyPad.BTN_SIX, PhoneDrawableConstants
            .NumberKeyPad.BTN_SEVEN, PhoneDrawableConstants
            .NumberKeyPad.BTN_EIGHT, PhoneDrawableConstants
            .NumberKeyPad.BTN_NINE, PhoneDrawableConstants
            .NumberKeyPad.BTN_STAR, PhoneDrawableConstants
            .NumberKeyPad.BTN_ZERO, PhoneDrawableConstants
            .NumberKeyPad.BTN_HASH };

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Instance of DialpadItemClickListener
     */

    private DialpadItemClickListener mDialpadItemClickListener;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor for EditNumberDialpadAdapter
     * @param context : instance of context
     * @param listener : instance of DialpadItemClickListener
     */
    public EditNumberDialpadAdapter(Context context, DialpadItemClickListener listener) {
        TraceLog.entryLog();
        mContext = context;
        mDialpadItemClickListener = listener;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Called when new items is created.
     * @param parent :instance of view group.
     * @param viewType : type of dialpad view.
     * @return DialerViewHolder : Instance of DialerViewHolder.
     */
    @Override
    public EditNumberDialpadAdapter.DialerViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.dialpad_cell, parent, false);
        return new EditNumberDialpadAdapter.DialerViewHolder(v);
    }


    /**
     * @brief Method to display the data in dialpad
     * @param holder : Instance of the RecentListViewHolder for the corresponding list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(EditNumberDialpadAdapter.DialerViewHolder holder, int position) {
        setButton(holder, position);
    }

    /**
     * @brief Function is used to get total count.
     * @return int : returns total count.
     */
    @Override
    public int getItemCount() {
        return COUNT;
    }

    /**
     * @brief Function is used to set button for each position.
     * @param holder : instance of DialerViewHolder.
     * @param position : position the adapter.
     */
    private void setButton(EditNumberDialpadAdapter.DialerViewHolder holder, int position) {
        TraceLog.entryLog();
        if (holder != null) {
            Drawable drawable = PhoneUtilities.getDrawableResource(mContext, mResources[position]);
            holder.mBtnNumber.setCompoundDrawablesRelativeWithIntrinsicBounds(null, drawable, null, null);
            setClickListeners(holder, position);
            switch (position) {
                case POSITION_NINE:
                    holder.mBtnNumber.setText(STAR);
                    break;
                case POSITION_TEN:
                    holder.mBtnNumber.setText(ZERO);
                    break;
                case POSITION_ELEVEN:
                    holder.mBtnNumber.setText(HASH);
                    break;
                default:
                    holder.mBtnNumber.setText(Integer.toString(position + 1));
                    break;
            }
            TraceLog.exitLog();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.ENDA_SB_HOLDER_NULL);
        }

    }

    /**
     * @brief Sets click listener for container view.
     * @param holder : instance of DialerViewHolder.
     * @param position : position the adapter.
     */
    private void setClickListeners(final EditNumberDialpadAdapter.DialerViewHolder holder, final int position) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PH_ENDA_SET_CLICK_POSITION, position);
        holder.mBtnNumber.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (mDialpadItemClickListener != null && holder != null) {
                    mDialpadItemClickListener.onItemClick(holder.mBtnNumber.getText().toString());
                }
            }
        });

        holder.mBtnNumber.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                if (position == POSITION_TEN) {
                    mDialpadItemClickListener.onItemClick(PLUS);
                }
                return true;
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief View holder class
     */
    public class DialerViewHolder extends CommonRecyclerViewHolder {
        private Button mBtnNumber;
        private LinearLayout mNumberContainer;

        /**
         * @brief Constructor for DialerViewHolder.
         * @param view : instance of View.
         */
        public DialerViewHolder(View view) {
            super(view);
            TraceLog.entryLog();
            mBtnNumber = view.findViewById(R.id.btn_dial);
            mNumberContainer = view.findViewById(R.id.number_container);
            setRootView(mBtnNumber);
            setCommonSelector();
            TraceLog.exitLog();
        }
    }
}


