///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarLifeOneButtonFragment.java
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
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowConst.PopupWindowType;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.R;

public class CarLifeOneButtonFragment extends BaseFragment {
    private static final String TAG = CarLifeOneButtonFragment.class.getSimpleName();

    private String mMessageStr = "";
    private TextView mMessageText;
    private Button mOkBtn;
    private View mCloseBtn;
    private Context mContext;

    /**
     * The constructor function.
     *
     * @param type type of popup window.
     */
    public CarLifeOneButtonFragment(Context context, PopupWindowType type) {
        super(context);
        mContext = context;
        LogUtil.debug(TAG, "CarLifeOneButtonFragment --- type: " + type);
        setPopupMsg(type);
    }

    /**
     * Set text for popup window.
     *
     * @param type type of popup window.
     */
    private void setPopupMsg(PopupWindowType type) {
        switch (type) {
            case CL_UNPLUG:
                if (mContext != null) {
                    mMessageStr = mContext.getString(
                        hmi.common.resources.R.string.smartprojection_textview_popup_cl_device_unplugged);
                }
                break;
            default:
                break;
        }
        LogUtil.debug(TAG, "setPopupMsg --- mMessageStr: " + mMessageStr);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.cl_one_button_fragment, container, false);
        initView(view);
        return view;
    }

    private void initView(View view) {
        LogUtil.debug(TAG, "initView");
        mMessageText = (TextView) view.findViewById(R.id.cl_one_btn_message);
        mMessageText.setText(mMessageStr);
        mOkBtn = (Button) view.findViewById(R.id.cl_ok_btn);
        mOkBtn.setText(view.getContext().getString(hmi.common.resources.R.string.smartprojection_button_cl_text_ok));
        mCloseBtn =  view.findViewById(R.id.cl_close_btn);

        mOkBtn.setOnClickListener(mOnClickListener);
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
            if (btnId == R.id.cl_ok_btn || btnId == R.id.cl_close_btn) {
                mActivity.finish();
            }
        }
    };
}
