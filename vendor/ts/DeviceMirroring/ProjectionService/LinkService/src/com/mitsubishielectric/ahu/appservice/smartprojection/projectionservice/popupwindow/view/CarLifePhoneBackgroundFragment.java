///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarLifeThreeButtonFragment.java
/// @brief   The Fragment class
/// @details The Fragment class of showing popup window
/// @version 1.0
/// @author  wangyx0316
/// @date    2020-03-17
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2020-03-17                     wangyx0316                           Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.view;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowConst.PopupWindowType;
import com.mitsubishielectric.ahu.appservice.smartprojection.R;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowManager;

public class CarLifePhoneBackgroundFragment extends BaseFragment {
    private static final String TAG = CarLifePhoneBackgroundFragment.class.getSimpleName();

    private String mMessageStr = "";
    private TextView mMessageText;
    private Button mStartClBtn;
    private View mCloseBtn;
    /**
     * The constructor function.
     *
     * @param type type of popup window.
     */
    public CarLifePhoneBackgroundFragment(Context context, PopupWindowType type) {
        super(context);
        mContext = context;
        LogUtil.debug(TAG, "CarLifePhoneBackgroundFragment --- type: " + type);
        setPopupMsg(type);
    }

    /**
     * Set text for popup window.
     *
     * @param type type of popup window.
     */
    private void setPopupMsg(PopupWindowType type) {
        switch (type) {
            case CL_PHONE_BACKGROUND:
                if (mContext != null) {
                    mMessageStr = mContext.getString(
                        hmi.common.resources.R.string.smartprojection_textview_popup_cl_start_md);
                }
                break;
            default:
                break;
        }
        LogUtil.debug(TAG, "setPopupMsg --- mMessageStr: " + mMessageStr);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.cl_phone_background, container, false);
        initView(view);
        return view;
    }

    private void initView(View view) {
        LogUtil.debug(TAG, "initView");
        mMessageText = (TextView) view.findViewById(R.id.cl_one_btn_message);
        mMessageText.setText(mMessageStr);
        mStartClBtn = (Button) view.findViewById(R.id.cl_start_btn);
        mStartClBtn.setText(view.getContext().getString(
            hmi.common.resources.R.string.smartprojection_textview_popup_cl_start_md_cl));
        mCloseBtn =  view.findViewById(R.id.cl_close_btn);
        mStartClBtn.setOnClickListener(mOnClickListener);
        mCloseBtn.setOnClickListener(mOnClickListener);
    }

    View.OnClickListener mOnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if (mActivity == null) {
                LogUtil.debug(TAG, "Fragment not attach Activity, so do nothing!");
                return;
            }
            int btnId = v.getId();
            if (btnId == R.id.cl_start_btn) {
                PopupWindowManager.getInstance().reqGoToForeground();
            } else if (btnId == R.id.cl_close_btn) {
                mActivity.finish();
            }
        }
    };
}
