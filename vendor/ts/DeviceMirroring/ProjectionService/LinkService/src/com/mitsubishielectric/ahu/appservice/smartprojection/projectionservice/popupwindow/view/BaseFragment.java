///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    BaseFragment.java
/// @brief   BaseFragment.java
/// @details Fragment of showing popup window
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

import android.app.Fragment;
import android.content.Context;
import android.os.Bundle;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.view.PopupWindowsActivity;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowManager;

public class BaseFragment extends Fragment {
    private static final String TAG = BaseFragment.class.getSimpleName();

    public PopupWindowsActivity mActivity;
    public PopupWindowManager mPopupWindowManager = PopupWindowManager.getInstance();
    public Context mContext;

    public BaseFragment() {
    }

    public BaseFragment(Context context) {
        mContext = context;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mActivity = (PopupWindowsActivity)getActivity();
        LogUtil.debug(TAG,"onCreate: " + mActivity);
    }

    @Override
    public void onDetach() {
        super.onDetach();
        LogUtil.debug(TAG,"onDetach: " + mActivity);
        mActivity = null;
    }

    /**
     * Send fragment instance to PopupWindowManager.
     */
    public void setFragment() {
        LogUtil.debug(TAG,"setFragment: " + this);
        if (mPopupWindowManager != null) {
            mPopupWindowManager.setFragment(this);
        }
    }

    /**
     * Finish activity and exit popup.
     */
    public void cancelPopupWindow() {
        LogUtil.debug(TAG,"cancelPopupWindow --- mActivity: " + mActivity);
        if (mActivity != null) {
            mActivity.finish();
        }
    }

    /**
     * Set progress bar.
     *
     * @param progress  progress of CarLife connecting.
     */
    public void setProgressBar(int progress) {
        LogUtil.debug(TAG, "setProgressBar --- progress: " + progress);
    }
}
