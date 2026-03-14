/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    DisplayContract.java
/// @brief   DisplayContract.
/// @details DisplayContract.
/// @version 1.0
/// @author  fengdening
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               fengdening         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.showprojection;

import android.view.MotionEvent;
import android.view.Surface;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.showprojection.presenter.BasePresenter;

/**
 * This specifies the contract between the view and the presenter.
 */
public interface DisplayContract {

    public interface DisplayView extends BaseView<Presenter> {

        /**
         * Show Projection Screen via DeviceMirrorDevice.
         *
         * @param linkDevice current link device.
         */
        public void showProjectionScreen(DeviceMirrorDevice linkDevice);

        /**
         * Method of request video focus.
         *
         * @param requestType  0 mean show projection video; 1 mean show native screen.
         */
        public void requestVideoFocus(int requestType);
    }

    public interface Presenter extends BasePresenter {

        /**
         * Send surface to projection app.
         *
         * @param surface it will be sent to projection app.
         * @param width width of surface.
         * @param height height of surface.
         * @return show result  true success, false failure
         */
        boolean show(Surface surface, int width, int height);

        void carPlayInitSurface(Surface surface);

        void notifySurfaceDestoryed();

        /**
         * Hide projection app.
         *
         * @return hide result  true success, false failure
         */
        boolean hide();

        /**
         * Send MotionEvent to projection app.
         *
         * @param event Motion Event.
         */
        void screenTouchEvent(MotionEvent event);

        /**
         * Unsubscribe HMI Keys.
         */
        void unsubscribeHmiKeys();

        /**
         * Subscribe HMI Keys.
         */
        void subscribeHmiKeys();
    }
}
