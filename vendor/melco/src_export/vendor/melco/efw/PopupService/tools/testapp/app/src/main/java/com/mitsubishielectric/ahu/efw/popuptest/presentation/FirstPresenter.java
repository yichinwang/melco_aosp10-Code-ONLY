/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popuptest.presentation;

import android.content.res.Resources;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.popuptest.PopupTestManager;

public class FirstPresenter implements FirstContract.Presenter {

    private static final String TAG = "PopupTest:FirstPresenter";
    private Resources mResources;
    private static int mPriority = PopupConstants.SHOW_PRIORITY_MAX;

    /**
     * Constructor.
     * @param tasksView         instance of View
     */
    public FirstPresenter(FirstContract.View tasksView, Resources res) {
        mResources = res;
        tasksView.setPresenter(this);
    }

    @Override
    public void button1Task(String text, boolean consumeOutsideTouches, boolean shade,
                            boolean cancelOnTouchOutside, int displayTime) {
        Log.d(TAG, "button1Task():" + text);

        mPriority = ++mPriority % PopupConstants.SHOW_PRIORITY_MAX;
        try {
            PopupTestManager.getInstance().popup(mResources, text, mPriority, displayTime,
                    consumeOutsideTouches, shade, cancelOnTouchOutside);
        } catch (RemoteException e) {
            Log.d(TAG, "RemoteException in button1Task(): " + e);
        }
    }
}
