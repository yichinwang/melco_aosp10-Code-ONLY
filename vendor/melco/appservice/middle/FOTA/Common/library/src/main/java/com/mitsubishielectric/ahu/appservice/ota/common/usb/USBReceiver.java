/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.usb;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Environment;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;

import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;

import java.io.File;

public class USBReceiver extends BroadcastReceiver {
    private final String TAG = getClass().getSimpleName();

    private IUSBEventListener mUSBListener;
    private Context mContext;
    private String mPathToUsb;

    public USBReceiver(IUSBEventListener usbListener, Context context) {
        mContext = context;
        mUSBListener = usbListener;
         mPathToUsb = getAttachedUsbDrive();

        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_MEDIA_MOUNTED);
        filter.addAction(Intent.ACTION_MEDIA_EJECT);
        filter.addDataScheme("file");
        mContext.registerReceiver(this, filter);

        if (mPathToUsb != null) {
            mUSBListener.onUSBAttach(mPathToUsb);
        }
    }

    public String getPathToUsb() {
        return mPathToUsb;
    }

    private String getAttachedUsbDrive() {
        String path = null;
        StorageManager storageManager = (StorageManager)mContext.getSystemService(Context.STORAGE_SERVICE);
        if (storageManager != null) {
            for (StorageVolume volume : storageManager.getStorageVolumes()) {
                if (volume.isRemovable()) {
                    path = volume.getPath() + java.io.File.separator;
                    break;
                }
            }
        }
        return path;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = null;
        if (intent != null) {
            action = intent.getAction();
        }

        if (action != null) {

            switch(action) {
                case Intent.ACTION_MEDIA_MOUNTED:
                    CommonLog.d(LibOtaCommonLog.LogID.UR_ACTION_MEDIA_MOUNTED);

                    // removing 'file://' from the path
                    String pathToUsb = intent.getData().toString().substring(7);

                    if (!pathToUsb.endsWith(File.separator)) {
                        pathToUsb += File.separator;
                    }

                    if (!Environment.isExternalStorageRemovable(new File(pathToUsb))) {
                        CommonLog.d(LibOtaCommonLog.LogID.UR_STORAGE_IS_NOT_REMOVABLE);
                        return;
                    }
                    CommonLog.d(LibOtaCommonLog.LogID.UR_STORAGE_PATH, pathToUsb);
                    mPathToUsb = pathToUsb;
                    mUSBListener.onUSBAttach(pathToUsb);
                    break;

                case Intent.ACTION_MEDIA_EJECT:
                    CommonLog.d(LibOtaCommonLog.LogID.UR_ACTION_MEDIA_EJECT);
                    mUSBListener.onUSBDetach();
                    mPathToUsb = null;
                    break;

                default:
                    break;
            }
        }
    }
}
