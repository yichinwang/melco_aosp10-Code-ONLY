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
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.R;

import java.util.Locale;

public class RequestBtPairFragment extends BaseFragment {
    private static final String TAG = RequestBtPairFragment.class.getSimpleName();

    /**
     * SSP pairing pass code length.
     */
    private static final int SSP_PASS_CODE_LENGTH = 6;
    /**
     * Used for SSP pair code format.
     */
    private static final String SSP_PAIR_FORMAT_STRING = "%1$";

    /**
     * Used for SSP pair code format - space.
     */
    private static final String SSP_PAIR_FORMAT_SPACE = "s";
    /**
     * String constants to indicate single space.
     */
    private static final String SINGLE_SPACE = " ";
    /**
     * Key for storing zero value.
     */
    private static final String SSP_ZERO_VALUE = "0";
    /**
     * String of pairing column.
     */
    private static final String SSP_PAIRING_COLUMN = ": ";

    private int mMessageStrId = -1;
    private ImageView mCloseBtn;
    private TextView mTitleText;
    private TextView mDevNameText;
    private TextView mPinCode;
    private TextView mDetailText;
    private Button mButtonOne;
    private Button mButtonTwo;

    private String mBtDeviceName;
    private String mBtPairCode;

    /**
     * The constructor function.
     *
     * @param deviceName name of BT device.
     * @param pinCode pin code of BT device.
     */
    public RequestBtPairFragment(String deviceName, int pinCode) {
        LogUtil.debug(TAG, "OneButtonLayoutFragment --- deviceName: " + deviceName);
        LogUtil.debug(TAG, "OneButtonLayoutFragment --- pinCode: " + pinCode);
        mBtDeviceName = deviceName;

        mBtPairCode = Integer.toString(pinCode);
        /**
         * The SSP pass code should be 6 digits.
         */
        if (mBtPairCode.length() < SSP_PASS_CODE_LENGTH) {
            String sspFormat = SSP_PAIR_FORMAT_STRING + SSP_PASS_CODE_LENGTH
                        + SSP_PAIR_FORMAT_SPACE;
            String sspPairCodeValue = String.format(Locale.US, sspFormat, mBtPairCode);
            mBtPairCode = sspPairCodeValue.replace(SINGLE_SPACE, SSP_ZERO_VALUE);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.request_bt_pair_popup, container, false);
        initView(view);
        return view;
    }

    private void initView(View view) {
        LogUtil.debug(TAG, "initView");
        Context context = view.getContext();
        mCloseBtn = (ImageView) view.findViewById(R.id.close_button);
        mTitleText = (TextView) view.findViewById(R.id.request_bt_title);
        mTitleText.setText(view.getContext().getString(
            hmi.common.resources.R.string.phone_textview_ssp_pairing_header_text));
        mDevNameText = (TextView) view.findViewById(R.id.request_bt_device_name);
        mDevNameText.setText(
            String.format(
                view.getContext().getString(
                    hmi.common.resources.R.string.phone_textview_ssp_pairing_vehicle_device_name_label_text),
                mBtDeviceName));
        mPinCode = (TextView) view.findViewById(R.id.request_bt_pin_code);
        mPinCode.setText(String.format(
            view.getContext().getString(hmi.common.resources.R.string.phone_textview_ssp_pairing_pin_text),
            mBtPairCode));
        mDetailText = (TextView) view.findViewById(R.id.request_bt_detail);
        mDetailText.setText(
                view.getContext().getString(
                        hmi.common.resources.R.string.phone_confirm_display_pin_match));
        mButtonOne = (Button) view.findViewById(R.id.two_btn_button1);
        mButtonOne.setText(view.getContext().getString(hmi.common.resources.R.string.phone_button_ssp_pairing_yes));
        mButtonTwo = (Button) view.findViewById(R.id.two_btn_button2);
        mButtonTwo.setText(view.getContext().getString(hmi.common.resources.R.string.phone_button_ssp_pairing_no));

        mCloseBtn.setOnClickListener(mOnClickListener);
        mButtonOne.setOnClickListener(mOnClickListener);
        mButtonTwo.setOnClickListener(mOnClickListener);
    }

    View.OnClickListener mOnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if (mActivity == null) {
                LogUtil.debug(TAG, "Fragment not attach Activity, so do nothing!");
                return;
            }
            int btnId = v.getId();
            if (btnId == R.id.close_button || btnId == R.id.two_btn_button2) {
                mActivity.finish();
            } else if (btnId == R.id.two_btn_button1) {
                if (mPopupWindowManager != null) {
                    mPopupWindowManager.pairBtPhone();
                }
            }
        }
    };
}
