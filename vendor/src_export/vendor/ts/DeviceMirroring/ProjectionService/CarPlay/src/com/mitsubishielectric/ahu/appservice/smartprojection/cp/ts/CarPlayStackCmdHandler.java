/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayStackCmdHandler.java
/// @brief    CarPlayStackCmdHandler.
/// @details  CarPlayStackCmdHandler.
/// @version 1.0
/// @author  chengjie
/// @date    2018-09-23
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-09-25               chengjie         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts;

import android.util.Log;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;


import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

import com.mitsubishielectric.ahu.android.carplay.CarPlay;
import com.mitsubishielectric.ahu.android.carplay.CarPlayClient;
import com.mitsubishielectric.ahu.android.carplay.CarPlayPlayKey;

import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothController;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.SurfaceData;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.CarPlayResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayResourceStateChange;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.connect.CarPlayConnect;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayStartInfo;

import java.util.Arrays;
import java.lang.StringBuffer;

/**
 * StackEventHandler module of CarPlay.
 */
public class CarPlayStackCmdHandler {

    private static final String TAG = "CarPlayStackCmdHandler";

    static CarPlayStackCmdHandler sCarPlayStackCmdHandler = null;

    private CarPlayStack mCarPlayStack;

    private HandlerThread mHandlerThread;

    public StackCmdHandler mStackCmdHandler;

    private static final int TIME_GAP_RESOURCE_REQ_RESP = 30;
    private static final int TIME_SCREEN_RESOURCE_REQ_RESP = 2000;

    /**
     * The construct of the class.
     */
    public CarPlayStackCmdHandler(CarPlayStack stack) {

        mCarPlayStack = stack;

        createStackCmdHandler();
        sCarPlayStackCmdHandler = this;
    }

    /**
     * Obtain an instance of the CarPlayStackCmdHandler class.
     * This is the generic method to get an instance of the class. The first instance should be
     * retrieved using the getInstance method.
     */
    public static CarPlayStackCmdHandler getInstance() {
        if (sCarPlayStackCmdHandler == null) {
            throw new IllegalStateException(
                    "Attempted to retrieve a handler before constructor was called.");
        }
        return sCarPlayStackCmdHandler;
    }

    /**
     * Send surface to stack.
     */
    public void carPlayShow(SurfaceData surfaceData) {
        Message msg = mStackCmdHandler.obtainMessage(
            CpStackConst.STACK_CMD_CARPLAY_SHOW,
            surfaceData);
        mStackCmdHandler.sendMessage(msg);
    }

    /**
     * Releases CarPlay resource.
     * Transfer of resource from Accessory to Controller.
     */
    public void releaseResource(int resource, int requestType, int borrowType) {
        Message msg = mStackCmdHandler.obtainMessage(
            CpStackConst.STACK_CMD_RELEASE_RESOURCE,
            resource,
            requestType,
            borrowType);
        mStackCmdHandler.sendMessage(msg);
    }

    /**
     * Acquire CarPlay resource.
     * Transfer of resource from Controller to Accessory.
     */
    public void acquireResource(int resource, CpConst.CarPlayTransfer transfer,
        CarPlayResourceStateChange stateChange) {
        Message msg = mStackCmdHandler.obtainMessage(
            CpStackConst.STACK_CMD_ACQUIRE_RESOURCE,
            resource,
            transfer.ordinal(),
            stateChange);
        mStackCmdHandler.sendMessage(msg);
    }


    /**
     * Requet UI.
     */
    public void requestUi() {
        Message msg = mStackCmdHandler.obtainMessage(
            CpStackConst.STACK_CMD_APP_LAUNCH,
            CpStackConst.STACK_APP_DEFAULT,
            -1);
        mStackCmdHandler.sendMessage(msg);
    }

    /**
     * request screen resource.
     */
    public void ignoreScreenResourceReq() {
        mCarPlayStack.setIgnoreResourceReq(true);
        if (mStackCmdHandler.hasMessages(CpStackConst.STACK_CMD_SEND_IGNORE_SCREEN_RESOURCE_REQ)) {
            mStackCmdHandler.removeMessages(CpStackConst.STACK_CMD_SEND_IGNORE_SCREEN_RESOURCE_REQ);
        }
        mStackCmdHandler.sendEmptyMessageDelayed(
                CpStackConst.STACK_CMD_SEND_IGNORE_SCREEN_RESOURCE_REQ, TIME_SCREEN_RESOURCE_REQ_RESP);
    }

    /**
     * Start CarPlay Service.
     */
    public void startCarPlayService() {
        Message msg = mStackCmdHandler.obtainMessage(
            CpStackConst.STACK_CMD_START_SERVICE);
        mStackCmdHandler.sendMessage(msg);
    }

    /**
     * Control audio.
     */
    public void audioPlayControl(int cmd, boolean press) {
        Message msg = mStackCmdHandler.obtainMessage(
            CpStackConst.STACK_CMD_AUDIO_CONTROL,
            cmd,
            -1,
            press);
        mStackCmdHandler.sendMessage(msg);
    }

    /**
     * request music.
     */
    public void requestMusic() {
        Message msg = mStackCmdHandler.obtainMessage(
            CpStackConst.STACK_CMD_APP_LAUNCH,
            CpStackConst.STACK_APP_MUSIC,
            -1);
        mStackCmdHandler.sendMessage(msg);
    }

    /**
     * request hid play.
     */
    public void requestHidPlay(int key) {
        Message msg = mStackCmdHandler.obtainMessage(
            CpStackConst.STACK_CMD_HID_PLAY,
            key,
            -1);
        mStackCmdHandler.sendMessage(msg);
    }

    /**
     * call Stack aduiofocus request.
     */
    public void callAudioFocusReqAfterBusy(int requestType) {
        Message msg = mStackCmdHandler.obtainMessage(
                CpStackConst.STACK_CMD_SEND_AUDIOFOCUS_REQ,
                requestType,
                -1);
        mStackCmdHandler.sendMessage(msg);
    }

    /**
     * delay 30s to call Stack available.
     */
    public void callAvailableAfterBusy() {
        mStackCmdHandler.sendEmptyMessageDelayed(
            CpStackConst.STACK_CMD_SEND_AVAILABLE, TIME_GAP_RESOURCE_REQ_RESP);
    }

    private void createStackCmdHandler() {
        mHandlerThread = new HandlerThread(TAG);
        mHandlerThread.start();
        mStackCmdHandler = new StackCmdHandler(this, mHandlerThread.getLooper());
    }


    /**
     * Helper class to handle the forwarding of stack events to the appropriate.
     * listeners
     */
    public class StackCmdHandler extends Handler {
        private CarPlayStackCmdHandler mCarPlayStackCmdHandler;

        public StackCmdHandler(CarPlayStackCmdHandler cn, Looper looper) {
            super(looper);
            mCarPlayStackCmdHandler = cn;
        }

        @Override
        public void handleMessage(Message msg) {
            if (mCarPlayStackCmdHandler == null) {

                return;
            }

            LogUtil.info(TAG, "handleMessage Start: " + msg.what);
            switch (msg.what) {
                case CpStackConst.STACK_CMD_RELEASE_RESOURCE: {
                    mCarPlayStack.releaseResource(msg.arg1, msg.arg2, (int)msg.obj);
                    break;
                }
                case CpStackConst.STACK_CMD_ACQUIRE_RESOURCE: {
                    mCarPlayStack.acquireResource(msg.arg1, msg.arg2,
                        (CarPlayResourceStateChange)msg.obj);
                    break;
                }
                case CpStackConst.STACK_CMD_APP_LAUNCH: {
                    mCarPlayStack.appLaunch(msg.arg1);
                    break;
                }
                case CpStackConst.STACK_CMD_AUDIO_CONTROL: {
                    mCarPlayStack.hardKeyEvent(msg.arg1, (boolean)msg.obj);
                    break;
                }
                case CpStackConst.STACK_CMD_CARPLAY_SHOW: {
                    mCarPlayStack.carPlayShow((SurfaceData)msg.obj);
                    break;
                }
                case CpStackConst.STACK_CMD_START_SERVICE: {
                    mCarPlayStack.initializeSession();
                    break;
                }
                case CpStackConst.STACK_CMD_HID_PLAY: {
                    mCarPlayStack.hardKeyEvent(msg.arg1, true);
                    mCarPlayStack.hardKeyEvent(msg.arg1, false);
                    break;
                }
                case CpStackConst.STACK_CMD_SEND_AVAILABLE: {
                    mCarPlayStack.callAvailableAfterBusy();
                    break;
                }
                case CpStackConst.STACK_CMD_SEND_IGNORE_SCREEN_RESOURCE_REQ: {
                    mCarPlayStack.setIgnoreResourceReq(false);
                    break;
                }
                case CpStackConst.STACK_CMD_SEND_AUDIOFOCUS_REQ: {
                    mCarPlayStack.rspAudioFocusReq(msg.arg1, true);
                    break;
                }
                default:
                    LogUtil.error(TAG, "handleMessage() Unknown event type: " + msg.what);
                    break;
            }
            LogUtil.info(TAG, "handleMessage end: " + msg.what);

        }
    }
}
