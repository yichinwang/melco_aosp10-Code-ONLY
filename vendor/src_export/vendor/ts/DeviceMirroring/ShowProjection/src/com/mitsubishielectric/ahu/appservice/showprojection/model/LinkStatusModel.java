/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    LinkStatusModel.java
/// @brief   LinkStatusModel.
/// @details LinkStatusModel.
/// @version 1.0
/// @author  fengdening
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               fengdening         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.showprojection.model;

import android.app.Activity;
import android.content.Context;
import android.view.MotionEvent;
import android.view.Surface;
import android.os.IBinder;
import android.os.SystemProperties;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.ComponentName;

//import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;
//import com.mitsubishielectric.ahu.efw.lib.common.Const;

/**
 * Monitor link status and register callback.
 */
public class LinkStatusModel {
    private static final String TAG = LinkStatusModel.class.getSimpleName();

    private DeviceMirrorManager mLinkManager;

    private Context mContext = null;
    private LinkStatusCallback mLinkStatusCallback;
    private DeviceMirrorDevice mLinkDevice;
    private Object mLock = new Object();

    private boolean mBindServiceFlag = false;
    private boolean mBindingServiceFlag = false;
    private boolean mRegisterFlag = false;
    private boolean mRegisterKey = false;

    /**
     * The action of LinkService.
     */
    //private static final String EXTENDED_SERVICE_NAME = Const.ESM_SERVICE;
    /**
     * The package name of LinkService.
     */
    //private static final String EXTENDED_PACKAGE_NAME = Const.ESM_PACKAGE;
    private static final String LINKSERVICE_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.smartprojection";
    private static final String LINKSERVICE_SERVICE_NAME
            = "com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkService";

    /**
     * SystemProperties key : debug smartprojection start.
     */
    private static final String DEBUG_SMARTPROJECTION_START = "debug.smartprojection.start";
    /**
     * SystemProperties value : debug smartprojection start.
     */
    private static final String DEBUG_SMARTPROJECTION_START_YES = "yes";

    private int mLastStatus;

    public LinkStatusModel(Context context) {
        // Required empty public constructor
        this.mContext = context;
    }

    private ServiceConnection mConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            //ExtSrvManager.setBinder(service);
            mBindServiceFlag = true;
            mBindingServiceFlag = false;
            initLinkManager(service);

            synchronized (mLock) {
                if (mLinkManager != null) {
                    mLinkDevice = mLinkManager.getConnectedDeviceDmmInner();
                }
            }

            if (mLinkDevice == null) {
                LogUtil.info(TAG, "onServiceConnected link device is null, so finish HMI");
                ((Activity)mContext).finish();
                return;
            }

            LogUtil.info(TAG, "onServiceConnected link device mode + "
                + mLinkDevice.getCurrentMode());

            if (mLinkDevice.getCurrentMode() == DeviceMirrorConst
                    .DeviceMirrorMode.DEVICE_MIRROR_MODE_IPOD.toNumber()) {
                LogUtil.info(TAG, "onServiceConnected link device mode is iPod");
                ((Activity)mContext).finish();
                return;
            }

            if (mLinkStatusCallback != null) {
                mLinkStatusCallback.onStatusChanged(
                        mLinkDevice,
                        mLinkDevice.getStatus(),
                        DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE.ordinal());
                LogUtil.info(TAG, "onServiceConnected mLinkManager.getLinkStatus()"
                        + mLinkDevice.getStatus());
            }
            LogUtil.info(TAG, "onServiceConnected after bind LinkService");
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            LogUtil.info(TAG, "onServiceDisconnected after bind LinkService");
            mBindServiceFlag = false;
            mBindingServiceFlag = false;
            if (mLinkManager != null) {
                LogUtil.info(TAG, "onServiceDisconnected release");
                mLinkManager.release();
                release();
                LogUtil.info(TAG, "onServiceDisconnected finish activity");
                ((Activity)mContext).finish();
            }
        }
    };



    private boolean bindService() {
        String smartProjectionStartValue =
                    SystemProperties.get(DEBUG_SMARTPROJECTION_START, "");
        if (DEBUG_SMARTPROJECTION_START_YES.equals(smartProjectionStartValue)) {
            if (mContext != null) {
                Intent intent = new Intent();
                intent.setClassName(LINKSERVICE_PACKAGE_NAME, LINKSERVICE_SERVICE_NAME);
                mContext.bindService(intent, mConnection, Context.BIND_AUTO_CREATE);
                LogUtil.info(TAG, "bindService after LINKSERVICE_PACKAGE_NAME");
                return true;
            }
            return false;
        } else {
            LogUtil.info(TAG, "SMARTPROJECTION is not start, so finish DisplayActivity");
            ((Activity)mContext).finish();
            return false;
        }
    }

    /**
     * Unbind service.
     */
    private void unBindService() {
        LogUtil.info(TAG, "unBindService --- mBindServiceFlag: " + mBindServiceFlag);
        if (mContext != null && mBindServiceFlag) {
            mContext.unbindService(mConnection);
            mBindServiceFlag = false;
        }
        mBindingServiceFlag = false;
    }

    /**
     * Init DeviceMirrorManager .
     *
     */
    public synchronized void init() {
        /**
         * When init() is called by onNewIntent(), LinkService has been bind (even if
         * bind LinkService, onServiceConnected will be not called),
         * so just call LinkStatusCallback to show projeciton screen, not bind
         * LinkService again.
         *
         */
        LogUtil.info(TAG, "init: " + mBindServiceFlag + " " + mBindingServiceFlag);
        if (mBindServiceFlag) {
            LogUtil.info(TAG, "init --- mLinkStatusCallback: " + mLinkStatusCallback);
            synchronized (mLock) {
                mLinkDevice = mLinkManager.getConnectedDeviceDmmInner();
            }
            if (mLinkDevice != null && mLinkStatusCallback != null) {
                mLinkStatusCallback.onStatusChanged(
                        mLinkDevice,
                        mLinkDevice.getStatus(),
                        DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE.ordinal());
                LogUtil.info(TAG, "init --- mLinkManager.getLinkStatus()"
                        + mLinkDevice.getStatus());
            }
        } else if (!mBindingServiceFlag) {
            mBindingServiceFlag = true;
            bindService();
        }
    }

    private synchronized void initLinkManager(IBinder binder) {
        DeviceMirrorManager.setBinder(binder);
        mLinkManager = DeviceMirrorManager.getInstance();
        mLinkManager.init(mContext);
        mLinkManager.registerListener(mDeviceMirrorListener);
        mRegisterFlag = true;

    }

    /**
     * Register callback.
     *
     * @param linkStatusCallback callback of link status.
     */
    public synchronized void registerCallback(LinkStatusCallback linkStatusCallback) {
        mLinkStatusCallback = linkStatusCallback;
    }

    /**
     * Unregister callback.
     *
     */
    public synchronized void unRegisterCallback() {
        mLinkStatusCallback = null;
    }

    private DeviceMirrorListener mDeviceMirrorListener = new DeviceMirrorListener() {
        @Override
        public void onStatusChanged(DeviceMirrorDevice linkDevice, int linkStatus, int errorCode) {
            synchronized (mLock) {
                if (mLinkDevice == null) {
                    LogUtil.error(TAG, "There is not start device!");
                    return;
                }
                LogUtil.debug(TAG,"DeviceMirrorListener --- onStatusChanged --- linkStatus "
                        + linkStatus);
                if (linkDevice != null
                        && linkDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_IPOD.toNumber()) {
                    return;
                }
                LogUtil.info(TAG,"onStatusChanged mLastStatus:" + mLastStatus + "," + linkStatus);
                if (mLastStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR
                        .ordinal()
                        && (linkStatus == DeviceMirrorConst.DeviceMirrorStatus
                        .LINK_STATUS_DEACTIVATING.ordinal()
                        || linkStatus == DeviceMirrorConst.DeviceMirrorStatus
                        .LINK_STATUS_DEACTIVATED.ordinal())
                        || linkStatus == DeviceMirrorConst.DeviceMirrorStatus
                        .LINK_STATUS_ACTIVATED.ordinal()) {
                    return;
                }

                if (mLinkStatusCallback != null) {
                    mLinkStatusCallback.onStatusChanged(linkDevice, linkStatus,errorCode);
                }
                mLastStatus = linkStatus;
                mLinkDevice = linkDevice;
            }
        }

        @Override
        public void onVideoFocusStatusChanged(int requestType) {
            if (mLinkStatusCallback != null) {
                mLinkStatusCallback.onVideoFocusStatusChanged(requestType);
            }
        }

        @Override
        public void startingSwitchMode(DeviceMirrorDevice device, int mode) {

        }

        @Override
        public void roleSwitchFinished(DeviceMirrorDevice device, boolean result) {

        }

        @Override
        public void startingResetUsbBus(DeviceMirrorDevice device) {

        }

        @Override
        public void resetUsbFinished(DeviceMirrorDevice device) {

        }

        @Override
        public void onDeviceNameUpdated(DeviceMirrorDevice device) {

        }

        @Override
        public void notifyCarLifeProgressChange(int progress) {

        }
    };

    /**
     * Release DeviceMirrorManager and remove DeviceMirrorListener.
     */
    public synchronized void release() {
        LogUtil.info(TAG, "release mBindServiceFlag:" + mBindServiceFlag
            + " mRegisterFlag:" + mRegisterFlag);
        if (mLinkManager != null) {
            if (mRegisterFlag) {
                if (mDeviceMirrorListener != null) {
                    mLinkManager.unregisterListener(mDeviceMirrorListener);
                    mRegisterFlag = false;
                }
            }
        }
        if (mBindServiceFlag) {
            LogUtil.info(TAG, "Do not Skip unBindService");
            unBindService();
        }
        mLinkManager = null;
    }

    /**
     * set surface when surface creat.
     * @param surface [description]
     */
    public synchronized void carPlayInitSurface(Surface surface) {
        LogUtil.info(TAG, "carPlayInitSurface");
        if (mLinkManager != null) {
            mLinkManager.carPlayInitSurface(surface);
        }
    }

    /**
     * notify when surface destoryed.
     */
    public synchronized void notifySurfaceDestoryed() {
        LogUtil.info(TAG, "notifySurfaceDestoryed");
        if (mLinkManager != null) {
            mLinkManager.notifySurfaceDestoryed();
        }
    }

    /**
     * Call DeviceMirrorManager function to show projection app.
     *
     * @param surface it will be sent to projection app.
     * @param width width of surface.
     * @param height height of surface.
     * @return show result  true success, false failure
     */
    public synchronized boolean show(Surface surface, int width, int height) {
        LogUtil.info(TAG, "show surface");
        if (mLinkManager != null) {
            LogUtil.info(TAG, "HMI show surface success");
            mLinkManager.show(surface, width, height);
            subscribeHmiKeys();
            return true;
        }
        return false;
    }

    /**
     * Call DeviceMirrorManager function to hide projection app.
     *
     * @return hide result  true success, false failure
     */
    public synchronized boolean hide() {
        LogUtil.debug(TAG, "hide view");
        if (mLinkManager != null) {
            mLinkManager.hide();
            return true;
        }
        return false;
    }

    /**
     * Send MotionEvent to projection app.
     *
     * @param event Motion Event.
     */
    public synchronized void screenTouchEvent(MotionEvent event) {
        // LogUtil.debug(TAG, "screenTouchEvent " + event);
        if (mLinkManager != null) {
            mLinkManager.screenTouchEvent(event);
        }
        if (event != null && event.getAction() == MotionEvent.ACTION_UP) {
            int pointerCount = event.getPointerCount();
            LogUtil.debug(TAG, "screenTouchEvent UP pointer count: " + pointerCount);
            if (pointerCount > 0) {
                LogUtil.debug(TAG, "screenTouchEvent (" + event.getX(0) + "," + event.getY(0) + ")");
            }
        }
    }

    /**
     * Unsubscribe Keys.
     */
    public synchronized void unsubscribeHmiKeys() {
        LogUtil.debug(TAG, "Unsubscribe HMI Keys.mRegisterKey:" + mRegisterKey);
        if (null != mLinkManager && mRegisterKey) {
            mRegisterKey = false;
            mLinkManager.unsubscribeHmiKeys();
        }
    }

    /**
     * Subscribe Keys.
     */
    public synchronized void subscribeHmiKeys() {
        LogUtil.debug(TAG, "Subscribe HMI Keys.mRegisterKey:" + mRegisterKey);
        if (null != mLinkManager && !mRegisterKey) {
            mRegisterKey = true;
            mLinkManager.subscribeHmiKeys();
        }
    }

}
