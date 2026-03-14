/**
 * @file       CommonListAdapter.java
 * @brief      Adapter class for listview showing test data.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.view.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.R;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.common.TestData;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.IOnClickListener;

import java.util.ArrayList;
import java.util.List;

public class CommonListAdapter extends RecyclerView.Adapter<CommonListAdapter.CommonListViewHolder> {

    private List<TestData> mTestData;
    private IOnClickListener mOnClickListener;
    private int mSelectedPosition = -1;
    private Context mContext;

    /**
     * Constructor.
     */
    public CommonListAdapter(Context context, List<TestData> dataList, IOnClickListener listener, int initialPos) {
        mTestData = new ArrayList<>();
        mTestData.addAll(dataList);
        mOnClickListener = listener;
        mContext = context;
        mSelectedPosition = initialPos;
    }

    @NonNull
    @Override
    public CommonListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutResId;
        if (viewType == 2) {
            layoutResId = R.layout.list_item_textview_edittext_button;
        } else if (viewType == 1) {
            layoutResId = R.layout.list_item_textview;
        } else {
            layoutResId = R.layout.list_item_textview;
        }
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutResId, parent, false);
        return new CommonListViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommonListViewHolder holder, int position) {
        holder.setPosition(position);
        holder.mItemName.setText(mTestData.get(position).getItemName());
        if (holder.mApiType != null) {
            holder.mApiType.setText(mTestData.get(position).getApiType());
            if (mTestData.get(position).getApiType().isEmpty()) {
                holder.mApiType.setVisibility(View.GONE);
            } else {
                holder.mApiType.setVisibility(View.VISIBLE);
            }
        }

        if (holder.mEditText != null) {
            holder.mEditText.setText(mTestData.get(position).getSetValue());
        }

        if (position == mSelectedPosition) {
            holder.mCardParent.setCardBackgroundColor(mContext.getResources().getColor(R.color.grey));
        } else {
            holder.mCardParent.setCardBackgroundColor(mContext.getResources().getColor(R.color.white_100));
        }
    }

    @Override
    public int getItemCount() {
        return mTestData.size();
    }

    @Override
    public int getItemViewType(int position) {
        return mTestData.get(position).getItemViewType();
    }

    public class CommonListViewHolder extends RecyclerView.ViewHolder implements
            View.OnClickListener {

        private final TextView mItemName;
        private final LinearLayout mLinearLayout;
        private final EditText mEditText;
        private final Button mButton;
        private final CardView mCardParent;
        private final TextView mApiType;
        private int mItemPosition;

        /**
         * Constructor for common list view holder.
         * @param view : view.
         */
        public CommonListViewHolder(View view) {
            super(view);
            mItemName = view.findViewById(R.id.item_name);
            mCardParent = view.findViewById(R.id.card_item_parent);
            mLinearLayout = view.findViewById(R.id.linear_layout_list_item_textview);
            mApiType = view.findViewById(R.id.item_api_type);
            if (mLinearLayout != null) {
                mLinearLayout.setOnClickListener(this);
            }
            mEditText = view.findViewById(R.id.edit_text);
            if (mEditText != null) {
                mEditText.setOnEditorActionListener((viewItem, actionId, event) -> {
                    //AlexaAdapterLog.log("setOnEditorActionListener", "" + actionId);
                    if (actionId == EditorInfo.IME_ACTION_NEXT) {
                        InputMethodManager inputMethodManager = (InputMethodManager) mContext
                                .getSystemService(Context.INPUT_METHOD_SERVICE);
                        if (inputMethodManager != null) {
                            inputMethodManager.hideSoftInputFromWindow(mEditText.getWindowToken(), 0);
                        }
                    }
                    return false;
                });
            }
            mButton = view.findViewById(R.id.list_button);
            if (mButton != null) {
                mButton.setOnClickListener(this);
            }
        }

        @Override
        public void onClick(View view) {
            int position = mItemPosition;
            TestData selectedData = mTestData.get(position);
            if (view.getId() == R.id.list_button) {
                if (mEditText != null && mEditText.getText().toString() != null) {
                    selectedData.setSetValue(mEditText.getText().toString());
                }
            } else {
                mSelectedPosition = position;
                notifyDataSetChanged();
            }
            mOnClickListener.onItemClick(selectedData);
        }

        public void setPosition(int position) {
            mItemPosition = position;
        }
    }
}
