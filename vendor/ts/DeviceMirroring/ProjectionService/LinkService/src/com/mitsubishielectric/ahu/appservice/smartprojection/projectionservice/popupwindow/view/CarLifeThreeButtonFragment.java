///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarLifeThreeButtonFragment.java
/// @brief   The Fragment class
/// @details The Fragment class of showing popup window
/// @version 1.0
/// @author  Dening-Feng
/// @date    2019-08-12
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2019-08-12                  Dening-Feng                 Create.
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

public class CarLifeThreeButtonFragment extends BaseFragment {
    private static final String TAG = CarLifeThreeButtonFragment.class.getSimpleName();

    private String mMessageStr = "";
    private TextView mMessageText;
    private Button mReconnectBtn;
    private Button mExitBtn;
    private Button mHelpBtn;
    private Context mContext;

    /**
     * The constructor function.
     *
     * @param type type of popup window.
     */
    public CarLifeThreeButtonFragment(Context context, PopupWindowType type) {
        super(context);
        mContext = context;
        LogUtil.debug(TAG, "CarLifeThreeButtonFragment --- type: " + type);
        setPopupMsg(type);
    }

    /**
     * Set text for popup window.
     *
     * @param type type of popup window.
     */
    private void setPopupMsg(PopupWindowType type) {
        if (mContext == null) {
            LogUtil.debug(TAG, "setPopupMsg --- mContext null type: " + type);
            return;
        }
        switch (type) {
            case CL_NO_DEVICE:
                mMessageStr = mContext.getString(
                    hmi.common.resources.R.string.smartprojection_textview_popup_cl_no_device_connected);
                break;
            case CL_CONNECT_FAILED:
                mMessageStr = mContext.getString(
                    hmi.common.resources.R.string.smartprojection_textview_popup_cl_connection_failed);
                break;
            case CL_CONNECT_LOST:
                mMessageStr = mContext.getString(
                    hmi.common.resources.R.string.smartprojection_textview_popup_cl_connection_lost);
                break;
            default:
                break;
        }
        LogUtil.debug(TAG, "setPopupMsg --- mMessageStr: " + mMessageStr);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.cl_three_button_fragment, container, false);
        initView(view);
        return view;
    }

    private void initView(View view) {
        LogUtil.debug(TAG, "initView");
        mMessageText = (TextView) view.findViewById(R.id.cl_three_btn_message);
        mMessageText.setText(mMessageStr);
        mReconnectBtn = (Button) view.findViewById(R.id.cl_rec_btn);
        mReconnectBtn.setText(view.getContext().getString(
            hmi.common.resources.R.string.smartprojection_button_text_reconnect));
        mExitBtn = (Button) view.findViewById(R.id.cl_exit_btn);
        mExitBtn.setText(view.getContext().getString(hmi.common.resources.R.string.smartprojection_button_text_exit));
        mHelpBtn = (Button) view.findViewById(R.id.cl_help_btn);
        mHelpBtn.setText(view.getContext().getString(hmi.common.resources.R.string.smartprojection_button_text_help));

        mReconnectBtn.setOnClickListener(mOnClickListener);
        mExitBtn.setOnClickListener(mOnClickListener);
        mHelpBtn.setOnClickListener(mOnClickListener);
    }

    View.OnClickListener mOnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if (mActivity == null) {
                LogUtil.debug(TAG, "Fragment not attach Activity, so do nothing!");
                return;
            }
            int btnId = v.getId();
            if (btnId == R.id.cl_rec_btn) {
                if (mPopupWindowManager != null) {
                    mPopupWindowManager.reconnect();
                }
            } else if (btnId == R.id.cl_exit_btn) {
                mActivity.finish();
            } else if (btnId == R.id.cl_help_btn) {
                mActivity.changePopupWindow(PopupWindowType.CL_HELP);
            }
        }
    };
}
