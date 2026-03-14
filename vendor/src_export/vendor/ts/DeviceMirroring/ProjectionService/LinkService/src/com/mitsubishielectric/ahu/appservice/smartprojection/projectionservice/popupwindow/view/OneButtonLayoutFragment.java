///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    NoButtonLayoutFragment.java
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
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Button;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowConst.PopupWindowType;

import com.mitsubishielectric.ahu.appservice.smartprojection.R;


public class OneButtonLayoutFragment extends BaseFragment {
    private static final String TAG = OneButtonLayoutFragment.class.getSimpleName();

    private String mMessageStr = "";
    private ImageView mCloseBtn;
    private TextView mMessageText;
    private Button mButton;

    /**
     * The constructor function.
     *
     * @param type type of popup window.
     */
    public OneButtonLayoutFragment(Context context, PopupWindowType type) {
        super(context);
        LogUtil.debug(TAG, "OneButtonLayoutFragment --- type: " + type);
        setPopupMsg(type);
    }

    /**
     * Set text for popup window.
     *
     * @param type type of popup window.
     */
    private void setPopupMsg(PopupWindowType type) {
        if (mContext == null) {
            LogUtil.debug(TAG, "setPopupMsg --- null type: " + type);
            return;
        }
        switch (type) {
            case AA_FRX:
                mMessageStr = mContext.getString(hmi.common.resources.R.string.smartprojection_textview_popup_aa_frx);
                break;
            case AA_TIME_OUT:
                mMessageStr = "";
                // mMessageStr = mContext.getString(
                // hmi.common.resources.R.string.smartprojection_textview_popup_aa_timeout);
                break;
            case CP_TIME_OUT:
                mMessageStr = "";
                // mMessageStr = mContext.getString(
                // hmi.common.resources.R.string.smartprojection_textview_popup_cp_timeout);
                break;
            case AA_CONNECT_FAILURE:
                mMessageStr = mContext.getString(
                    hmi.common.resources.R.string.smartprojection_textview_popup_aa_connect_failure);
                break;
            case AA_CONNECT_SSL_FAILURE:
                mMessageStr = mContext.getString(
                    hmi.common.resources.R.string.smartprojection_textview_popup_aa_connect_ssl_failure);
                break;
            case CP_CONNECT_FAILURE:
                mMessageStr = "";
                // mMessageStr = mContext.getString(
                // hmi.common.resources.R.string.smartprojection_textview_popup_cp_connect_failure);
                break;
            case AA_USER_REFUSE:
                mMessageStr = mContext.getString(
                    hmi.common.resources.R.string.smartprojection_textview_popup_aa_user_refuse);
                break;
            case AA_LOW_BATTERY:
                mMessageStr = mContext.getString(
                    hmi.common.resources.R.string.smartprojection_textview_popup_aa_low_battery);
                break;
            case AA_WIRELESS_NETWORK:
                mMessageStr = mContext.getString(
                    hmi.common.resources.R.string.smartprojection_textview_popup_aa_poor_wireless_network);
                break;
            case AA_USER_SWITCH_CAN_NOT_STARTED:
                mMessageStr = "";
                // mMessageStr = mContext.getString(
                // hmi.common.resources.R.string.smartprojection_textview_popup_aa_switch_can_not_started);
                break;
            case AA_USER_SWITCH_SECOND_FAILED:
                mMessageStr = "";
                // mMessageStr = mContext.getString(
                // hmi.common.resources.R.string.smartprojection_textview_popup_aa_switch_can_not_started);
                break;
            case AA_MD_AUTH_FAILED:
                mMessageStr = mContext.getString(
                    hmi.common.resources.R.string.smartprojection_textview_popup_aa_md_auth_failed);
                break;
            case CL_UNPLUG:
                mMessageStr = mContext.getString(
                    hmi.common.resources.R.string.smartprojection_textview_popup_cl_device_unplugged);
                break;
            default:
                break;
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dmm_one_button_popup, container, false);
        initView(view);
        return view;
    }

    private void initView(View view) {
        LogUtil.debug(TAG, "initView");
        mCloseBtn = (ImageView) view.findViewById(R.id.close_button);
        mMessageText = (TextView) view.findViewById(R.id.one_btn_message);
        mMessageText.setText(mMessageStr);
        mButton = (Button) view.findViewById(R.id.one_btn_button);
        mButton.setText(view.getContext().getString(hmi.common.resources.R.string.smartprojection_button_cl_text_ok));

        mCloseBtn.setOnClickListener(mOnClickListener);
        mButton.setOnClickListener(mOnClickListener);
    }

    View.OnClickListener mOnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if (mActivity == null) {
                LogUtil.debug(TAG, "Fragment not attach Activity, so do nothing!");
                return;
            }
            int btnId = v.getId();
            if (btnId == R.id.close_button || btnId == R.id.one_btn_button) {
                mActivity.finish();
            }
        }
    };
}
