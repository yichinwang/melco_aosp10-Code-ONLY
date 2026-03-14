/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 */
package com.android.systemui.service.statusbar.volume;

import android.app.Service;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.IBinder;
import android.os.RemoteException;
import androidx.annotation.DrawableRes;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.support.volume.IVolumeCallback;
import com.mitsubishielectric.ahu.hmi.support.volume.IVolumeInterface;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 02.07.19.
 */
final public class VolumeService extends Service {

    private static final String TAG = VolumeService.class.getSimpleName();

    @Override
    public void onCreate() {
        GLog.d(TAG, "onCreate: ");
        super.onCreate();
    }

    @Override
    public IBinder onBind(Intent intent) {
        GLog.d(TAG, "onBind: " + intent);
        return binder;
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        GLog.d(TAG, "onConfigurationChanged: ");
        super.onConfigurationChanged(newConfig);
        binder.onConfigurationChanged();
    }

    private final VolumeStub binder = new VolumeStub();

    private class VolumeStub extends IVolumeInterface.Stub {
        private VolumeController mVolumeController = new VolumeController();

        private void onConfigurationChanged() {
            GLog.d(TAG, "VolumeStub: onConfigurationChanged");
            mVolumeController.reInitView(VolumeService.this);
        }

        @Override
        public void setVolumeRange(int volumeMinValue, int volumeMaxValue) throws RemoteException {
            GLog.d(TAG, "setVolumeRange: volumeMinValue" + volumeMinValue + "; volumeMaxValue:" + volumeMaxValue);
            mVolumeController.setVolumeRange(volumeMinValue, volumeMaxValue);
            mVolumeController.initView(VolumeService.this);
        }

        @Override
        public void showVolumePopup(int volumeGroup, int volumeLevel) throws RemoteException {
            GLog.d(TAG, "showVolumePopup: volumeGroup: " + volumeGroup + "; volumeLevel:" + volumeLevel);
            mVolumeController.showVolumePopup(volumeGroup, volumeLevel);
        }

        @Override
        public void showExpandedVolumePopup(int currentVolumeGroup, int[] volumes, int[] groupIds) throws RemoteException {
            GLog.d(TAG, "showExpandedVolumePopup: ");
            mVolumeController.showExpandedVolumePopup(currentVolumeGroup, volumes, groupIds);
        }

        @Override
        public void closeVolumePopup() {
            GLog.d(TAG, "closeVolumePopup");
            mVolumeController.closeVolumePopup();
        }

        @Override
        public void registerCallback(IVolumeCallback callback) throws RemoteException {
            mVolumeController.registerCallback(callback);
        }

        @Override
        public int getVolumeBarShowState() throws RemoteException {
            return mVolumeController.getVolumeBarShowState();
        }
     }
}
