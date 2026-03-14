/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    DisplayPresenter.java
/// @brief   DisplayPresenter.
/// @details DisplayPresenter.
/// @version 1.0
/// @author  fengdening
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               fengdening         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.showprojection.presenter;

import android.content.Context;
import android.view.MotionEvent;
import android.view.Surface;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.showprojection.model.LinkStatusModel;
import com.mitsubishielectric.ahu.appservice.showprojection.model.LinkStatusCallback;
import com.mitsubishielectric.ahu.appservice.showprojection.DisplayContract;
import com.mitsubishielectric.ahu.appservice.showprojection.DisplayContract.DisplayView;


public class DisplayPresenter implements DisplayContract.Presenter {

    private static final String TAG = DisplayPresenter.class.getSimpleName();

    DisplayView mView;

    LinkStatusModel mLinkStatusModel;

    private int mReqVideoType = -1;
    private DeviceMirrorDevice mDeviceMirrorDevice = null;

    public DisplayPresenter(Context context) {
        mLinkStatusModel = new LinkStatusModel(context);
    }

    public DisplayPresenter(Context context, DisplayView view) {
        this(context);
        mView = view;
    }

    /**
     * Init LinkManager and add LinkListener.
     *
     */
    @Override
    public void init() {
        LogUtil.debug(TAG," init() ");
        mReqVideoType = -1;
        if (mLinkStatusModel != null) {
            mLinkStatusModel.init();
            mLinkStatusModel.registerCallback(mLinkStatusCallback);
        }
    }

    /**
     * Release LinkManager and remove LinkListener.
     */
    @Override
    public void release() {
        LogUtil.debug(TAG," release() ");
        if (mLinkStatusModel != null) {
            mLinkStatusModel.unRegisterCallback();
            mLinkStatusModel.release();
        }
    }

    LinkStatusCallback mLinkStatusCallback = new LinkStatusCallback() {
        @Override
        public void onStatusChanged(DeviceMirrorDevice linkDevice, int linkStatus,int errorCode) {
            // TODO: Accoding errorcode show diffent string.
            LogUtil.debug(TAG,"mLinkStatusCallback --- onStatusChanged --- linkStatus "
                                 + linkStatus);
            mDeviceMirrorDevice = new DeviceMirrorDevice();
            mDeviceMirrorDevice.copy(linkDevice);
            mDeviceMirrorDevice.setStatus(linkStatus);
            if (mView != null) {
                mView.showProjectionScreen(mDeviceMirrorDevice);
            }
        }

        @Override
        public void onLinkDeviceEvent(DeviceMirrorDevice linkDevice,
                DeviceMirrorConst.LinkDeviceEvent linkDeviceEvent, Object data) {
            //TODO: May do some special operation
            LogUtil.debug(TAG,"onLinkDeviceEvent");
        }

        @Override
        public void onVideoFocusStatusChanged(int requestType) {
            LogUtil.debug(TAG,"onVideoFocusStatusChanged --- requestType: " + requestType);
            mReqVideoType = requestType;
            mView.requestVideoFocus(requestType);
        }
    };

    @Override
    public void carPlayInitSurface(Surface surface) {
        LogUtil.debug(TAG," carPlayInitSurface");
        /*
        if (mDeviceMirrorDevice != null && mDeviceMirrorDevice.getStatus() != DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal()) {
            LogUtil.info(TAG,"Projection device not activated and do nothing");
            return;
        }*/
        if (mLinkStatusModel != null) {
            mLinkStatusModel.carPlayInitSurface(surface);
        } else {
            LogUtil.debug(TAG,"mLinkStatusModel is null");
        }
    }

    @Override
    public void notifySurfaceDestoryed() {
        LogUtil.debug(TAG," notifySurfaceDestoryed");
        if (mLinkStatusModel != null) {
            mLinkStatusModel.notifySurfaceDestoryed();
        } else {
            LogUtil.debug(TAG,"mLinkStatusModel is null");
        }
    }


    @Override
    public boolean show(Surface surface, int width, int height) {
        LogUtil.debug(TAG," show ");
        if (mReqVideoType == DeviceMirrorConst.VideoFocusRequest
                .VIDEOFOCUS_REQUEST_NATIVE.ordinal()) {
            if ((mDeviceMirrorDevice != null)
                && (mDeviceMirrorDevice.getCurrentMode() == DeviceMirrorConst
                .DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.ordinal())) {
                // for cp, the show still need process.
                LogUtil.info(TAG,"Show native screen, but show still process for cp");
            } else {

                LogUtil.info(TAG,"Show native screen and do nothing");
                return false;

            }
        }

        if ((mDeviceMirrorDevice != null) && (mDeviceMirrorDevice.getStatus() == DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_ACTIVATING.ordinal())
                && (mDeviceMirrorDevice.getCurrentMode() == DeviceMirrorConst
                .DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.ordinal())) {
            LogUtil.info(TAG, "For activating carplay, still show");

            if (mLinkStatusModel != null) {
                return mLinkStatusModel.show(surface, width, height);
            }
        }

        if (mDeviceMirrorDevice != null && mDeviceMirrorDevice.getStatus() != DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal()) {
            LogUtil.info(TAG,"Projection device not activated and do nothing");
            return false;
        }

        if (mLinkStatusModel != null) {
            return mLinkStatusModel.show(surface, width, height);
        }

        return false;
    }

    @Override
    public boolean hide() {
        LogUtil.debug(TAG," hide ");
        if (mLinkStatusModel != null) {
            return mLinkStatusModel.hide();
        }
        return false;
    }

    /**
     * Send MotionEvent to projection app.
     *
     * @param event Motion Event.
     */
    @Override
    public void screenTouchEvent(MotionEvent event) {
        if (mLinkStatusModel != null) {
            mLinkStatusModel.screenTouchEvent(event);
        }
    }

    @Override
    public void unsubscribeHmiKeys() {
        LogUtil.debug(TAG, "Unsubscribe HMI Keys.");
        if (null != mLinkStatusModel) {
            mLinkStatusModel.unsubscribeHmiKeys();
        }
    }

    @Override
    public void subscribeHmiKeys() {
        LogUtil.debug(TAG, "Subscribe HMI Keys.");
        if (null != mLinkStatusModel) {
            mLinkStatusModel.subscribeHmiKeys();
        }
    }

}
