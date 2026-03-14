/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.volume;

import android.os.Handler;
import android.os.Message;

import java.lang.ref.WeakReference;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 03.07.19.
 */
class InternalHandler extends Handler {

    static final int DROP_DOWN_BUTTON_CLICK_MSG = 1;
    static final int ON_GROUP_CHANGE_VALUE = 2;

    private WeakReference<VolumeManager.VolumeManagerListener> mVolumeManagerListener;

    public static Message prepareMassage(InternalHandler mHandler, int volumeGroup, int volumeLevel) {
        return mHandler.obtainMessage(InternalHandler.ON_GROUP_CHANGE_VALUE, volumeGroup, volumeLevel);
    }

    public void setVolumeManagerListener(VolumeManager.VolumeManagerListener volumeManagerListener) {
        mVolumeManagerListener = new WeakReference<>(volumeManagerListener);
    }

    @Override
    public void handleMessage(Message msg) {
        switch (msg.what) {
            case DROP_DOWN_BUTTON_CLICK_MSG:
                onDropDown();
                break;
            case ON_GROUP_CHANGE_VALUE: {
                onGroupChange(msg);
                break;
            }
            default:
                super.handleMessage(msg);
        }
    }

    private void onGroupChange(Message msg) {
        VolumeManager.VolumeManagerListener volumeManagerListener = mVolumeManagerListener.get();
        if (volumeManagerListener != null) {
            int volumeGroup = msg.arg1;
            int volumeLevel = msg.arg2;
            volumeManagerListener.onGroupChangeVolume(volumeGroup, volumeLevel);
        }
    }

    private void onDropDown() {
        VolumeManager.VolumeManagerListener volumeManagerListener = mVolumeManagerListener.get();
        if (volumeManagerListener != null) {
            volumeManagerListener.onDropDownClick();
        }
    }
}