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

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowConst.PopupWindowType;
import com.mitsubishielectric.ahu.appservice.smartprojection.R;

public class NoButtonLayoutFragment extends BaseFragment {
    private static final String TAG = NoButtonLayoutFragment.class.getSimpleName();

    private int mMessageStrId = -1;
    private ImageView mCloseBtn;
    private TextView mMessageText;

    /**
     * The constructor function.
     *
     * @param type type of popup window.
     */
    public NoButtonLayoutFragment(PopupWindowType type) {
        LogUtil.debug(TAG, "NoButtonLayoutFragment --- type: " + type);
        setPopupMsg(type);
    }

    /**
     * Set text for popup window.
     *
     * @param type type of popup window.
     */
    private void setPopupMsg(PopupWindowType type) {
        switch (type) {
            case AA_LOADING:
                mMessageStrId = R.string.popup_aap_loading;
                break;
            case CP_LOADING:
                mMessageStrId = R.string.popup_cp_loading;
                break;
            default:
                break;
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.no_button_popup, container, false);
        initView(view);
        return view;
    }

    private void initView(View view) {
        LogUtil.debug(TAG, "initView");
        mCloseBtn = (ImageView) view.findViewById(R.id.close_button);
        mMessageText = (TextView) view.findViewById(R.id.no_btn_message);
        if (mMessageStrId != -1) {
            mMessageText.setText(mMessageStrId);
        }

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
            if (btnId == R.id.close_button) {
                mActivity.finish();
            } else {
                // do nothing
            }
        }
    };
}
