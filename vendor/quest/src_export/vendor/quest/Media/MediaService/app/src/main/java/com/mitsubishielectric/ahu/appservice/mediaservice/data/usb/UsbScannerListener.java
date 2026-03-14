/**
 * @file        UsbScannerListener.java
 * @brief       This class is responsible for starting media scanner and listening it call backs
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Shaik Adeem Farhan
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.usb;

import static android.content.ContentValues.TAG;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_INT_VALUE_ONE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.USB_GROUP1;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.USB_GROUP2;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MddbModule;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.StorageVolumeInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner.StorageScanner;
import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConnectionManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

/**
 * @brief This class is responsible for starting media scanner and listening it call backs
 */
public class UsbScannerListener implements ContentManager.ContentListener,
        ContentManager.ScanListener, ContentManager.MountListener  {


    /**
     * Member variable to store singleton instance of the class
     */
    private static final UsbScannerListener USB_SCANNER_LISTENER = new  UsbScannerListener();

    /**
     * Static variable to keep initialize status
     */
    private static boolean sIsInitialized = false;

    /**
     *  Member variable for storing content manager object
     */
    private static ContentManager sContentManager;

    /**
     *  Member variable for storing storage scanner object
     */
    private static StorageScanner sStorageScanner;

    /**
     * Member variable for keeping the singleton instance of MediaConfigManager
     */
    private MediaConfigManager mMediaConfigManager = MediaConfigManager.getInstance();

    /**
     *  Member variable for storing usb listener object
     */
    private HashMap<String, IUsbScannerListener> mUsbManagerListenerMap = new HashMap<>();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief private constructor
     */
    private UsbScannerListener() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Function called when device is mounted
     * @param volumeInfo : Device details
     */
    @Override
    public void onMounted(@NonNull StorageVolumeInfo volumeInfo) {
        TraceLog.entryLog();
        AsyncTask.execute(() -> {
            TraceLog.log(Log.INFO, TAG, "onMount start ");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_ON_MOUNT_RECVD);
            String portNo = getCorrectedPortNo(volumeInfo.getPortNo());
            TraceLog.log(Log.INFO, TAG, "onMounted Port No: " + portNo);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_ON_MOUNT_PORT_NO, portNo);
            if (mUsbManagerListenerMap.get(portNo) != null) {
                mUsbManagerListenerMap.get(portNo).onMounted(volumeInfo);
            } else {
                TraceLog.log(Log.WARN, TAG, "onMounted Listener not registered for port:" + portNo);
            }
            TraceLog.log(Log.INFO, TAG, "onMount end ");
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Function called when device unmounted
     * @param volumeId : Id of device unmounted
     */
    @Override
    public void onUnmounted(@NonNull StorageVolumeInfo.Id volumeId) {
        TraceLog.log(Log.INFO, TAG, "onUnmount recieved ");
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_ON_UNMOUNT_RECVD);
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                TraceLog.entryLog();
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_ON_UNMOUNT_VOL_ID, volumeId.toString());
                StorageVolumeInfo volumeInfo = sContentManager.findVolume(volumeId);
                if (volumeInfo != null) {
                    TraceLog.log(Log.INFO, TAG, "onUnmounted volumeInfo "
                            + volumeInfo.getName());
                    String portNo = getCorrectedPortNo(volumeInfo.getPortNo());
                    TraceLog.log(Log.INFO, TAG, "onUnmounted Port No: " + portNo);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_ON_UNMOUNT_PORT_NO, portNo);
                    if (mUsbManagerListenerMap.get(portNo) != null) {
                        mUsbManagerListenerMap.get(portNo).onUnmounted(volumeInfo);
                    } else {
                        TraceLog.log(Log.WARN, TAG, "onUnmounted Listener not registered for port:" + portNo);
                    }
                }
                TraceLog.exitLog();
            }
        });
    }

    /**
     * @brief Function called during update in scan progress
     * @param volumeId : device id of scanning device
     * @param scanInfo : scanning progress information
     */
    @Override
    public void onScanInfoUpdated(@NonNull final StorageVolumeInfo.Id volumeId,
                                  @NonNull final ScanInfo scanInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_SCAN_INFO_UPDATE_VOL_ID,
                "volumeId before async task: " + volumeId.toString());
        AsyncTask.execute(() -> {
            TraceLog.log(Log.INFO, TAG, "onScanInfoUpdated start");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_SCAN_INFO_UPDATE_VOL_ID,
                    "volumeId inside aysnc task: " + volumeId.toString());
            TraceLog.log(Log.INFO, TAG, "scanInfo " + scanInfo.toString());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_SCAN_INFO_UPDATE_SCAN_INFO,
                    scanInfo.getScanStatus());
            StorageVolumeInfo volumeInfo = sContentManager.findVolume(volumeId);
            if (volumeInfo != null) {
                TraceLog.log(Log.INFO, TAG, "onScanInfoUpdated volumeInfo "
                        + volumeInfo.getName());
                String portNo = getCorrectedPortNo(volumeInfo.getPortNo());
                TraceLog.log(Log.INFO, TAG, "onScanInfoUpdated Port No: " + portNo);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_ON_SCAN_INFO_PORT_NO, portNo);
                if (mUsbManagerListenerMap.get(portNo) != null) {
                    mUsbManagerListenerMap.get(portNo).onScanInfoUpdated(volumeInfo, scanInfo);
                } else {
                    TraceLog.log(Log.WARN, TAG, "onScanInfoUpdated Listener not registered for port:" + portNo);
                }
            }
            TraceLog.log(Log.INFO, TAG, "onScanInfoUpdated end");
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Function called when content is updated
     * @param volumeId : Device Id updated
     * @param contentInfo : Updated info
     */
    @Override
    public void onContentUpdated(@NonNull final StorageVolumeInfo.Id volumeId,
                                 @NonNull final ContentInfo contentInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_CONTENT_UPDATE_VOL_ID,
                "volumeId before async task : " + volumeId.toString());
        AsyncTask.execute(() -> {
            TraceLog.log(Log.INFO, TAG, "onScanInfoUpdated start");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_CONTENT_UPDATE_VOL_ID,
                    "volumeId inside async task : " + volumeId.toString());
            TraceLog.log(Log.INFO, TAG, "contentInfo " + contentInfo.toString());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_CONTENT_UPDATE_CONTENT_INFO,
                    contentInfo.getContentKind());
            StorageVolumeInfo volumeInfo = sContentManager.findVolume(volumeId);
            if (volumeInfo != null) {
                TraceLog.log(Log.INFO, TAG, "onContentUpdated volumeInfo "
                        + volumeInfo.getName());
                String portNo = getCorrectedPortNo(volumeInfo.getPortNo());
                TraceLog.log(Log.INFO, TAG, "onContentUpdated Port No: " + portNo);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_CONTENT_UPDATE_PORT_NO, portNo);
                if (mUsbManagerListenerMap.get(portNo) != null) {
                    mUsbManagerListenerMap.get(portNo).onContentUpdated(volumeInfo, contentInfo);
                } else {
                    TraceLog.log(Log.WARN, TAG, "onContentUpdated Listener not registered for port:" + portNo);
                }
            }
            TraceLog.log(Log.INFO, TAG, "onScanInfoUpdated end");
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Function called to initialize the UsbScannerListener
     */
    public static UsbScannerListener getInstance() {
        return USB_SCANNER_LISTENER;
    }

    /**
     * @brief Method that initialize UsbScannerListener
     * @param context : context
     * @param sourceType : source type
     * @param listener : listener object
     * @param portId : portId portId
     */
    public void init(Context context, final int sourceType, IUsbScannerListener listener, String portId) {
        TraceLog.entryLog();
        VehicleConfig vehicleConfig = mMediaConfigManager.getVehicleConfiguration();
        if (vehicleConfig != null) {
            int usbPresence = vehicleConfig.getUsbPresence();
            if (usbPresence != Constants.UsbPresence.ABSENT) {
                //Initialze MddbModule
                if (!sIsInitialized) {
                    MddbModule.start(context, Locale.ENGLISH, Charset.defaultCharset());
                    sContentManager = MddbModule.getContentManager();
                    sStorageScanner = MddbModule.getStorageScanner();
                    sIsInitialized = true;
                    TraceLog.log(Log.INFO, TAG, "MddbModule started...");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_INIT_MDDB_STARTED);
                } else {
                    TraceLog.log(Log.INFO, TAG, "MddbModule already started...");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_INIT_ALREADY_MDDB_STARTED);
                }

                //Register USB listeners
                registerUsbListener(portId, listener, usbPresence, sourceType);
            } else {
                TraceLog.log(Log.WARN, TAG, "init failed. No USB supported");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "vehicleConfig");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get ContentManager
     * @return ContentManager : static contentManager instance
     */
    public static ContentManager getContentManager() {
        return sContentManager;
    }

    /**
     * @brief Function to get storage scanner
     * @return ContentManager : static storegescanner instance
     */
    public static StorageScanner getStorageScanner() {
        return sStorageScanner;
    }

    /**
     * @brief Function called when the UsbScannerListener need to be de-initialized
     * @param sourceType : source type
     */
    public void destroy(final int sourceType) {
        TraceLog.entryLog();
        unRegisterListeners(sourceType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unregister the  listeners for usb events.
     * @param sourceType : source type
     */
    public void unRegisterListeners(final int sourceType) {
        TraceLog.entryLog();
        if (sIsInitialized) {
            if (sContentManager != null) {
                sContentManager.unsubscribeScanListener(this);
                sContentManager.unsubscribeMountListener(this);
                sContentManager.unsubscribeContentListener(this);
            }
            MddbModule.stop();
            sIsInitialized = false;
            TraceLog.log(Log.INFO, TAG, "MddbModule stopped...");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_DESTROY_MDDB_STOPPED);
        } else {
            TraceLog.log(Log.INFO, TAG, "MddbModule already stopped...");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_DESTROY_ALREADY_MDDB_STOPPED);
        }
        //Unregister USB listeners
        mUsbManagerListenerMap.clear();
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to get port number
     * @param receivedPortNo : port number from volume info
     * @return String : port number
     */
    public String getCorrectedPortNo(String receivedPortNo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_USB_PORT_RECEIVED, receivedPortNo);
        String correctedPortNo = Constants.EMPTY_STRING;
        if (receivedPortNo != null) {
            int index = receivedPortNo.indexOf('.');
            if (index != Constants.INVALID_VALUE
                    && index < (receivedPortNo.length() - DEFAULT_INT_VALUE_ONE)) {
                correctedPortNo = String.valueOf(receivedPortNo.charAt(index + DEFAULT_INT_VALUE_ONE));
            }
        }
        TraceLog.log(Log.INFO, TAG, "receivedPortNo : " + receivedPortNo);
        TraceLog.log(Log.INFO, TAG, "correctedPortNo : " + correctedPortNo);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_USB_PORT_CORRECTED, correctedPortNo);
        TraceLog.exitLog();
        return correctedPortNo;
    }

    /**
     * @brief This method used to subscribe scanner listener
     */
    private void subscribeScannerListener() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_SUBSCRIBE_LSNR);
        if (sContentManager != null) {
            sContentManager.subscribeMountListener(this);
            sContentManager.subscribeScanListener(this);
            sContentManager.subscribeContentListener(this);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "sContentManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to register usb listeners
     * @param portId : port id
     * @param listener : usb listener
     * @param usbPresence : usb presence config
     * @param sourceType : source type
     */
    private void registerUsbListener(String portId, IUsbScannerListener listener, int usbPresence,
                                     int sourceType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "portId :" + portId + "usbPresence:"
                + usbPresence + "sourceType:" + sourceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_REGISTER_LISTNR,
                "portId :" + portId + "usbPresence:"
                        + usbPresence + "sourceType:" + sourceType);
        if (!mUsbManagerListenerMap.containsKey(portId)) {
            mUsbManagerListenerMap.put(portId, listener);
        }
        // Register listener
        if (usbPresence == Constants.UsbPresence.USB_1) {
            List<String> usb1PortIdList = MediaConnectionManager.getInstance()
                    .getUsbPortIdList(USB_GROUP1);
            int usbSourceInitCount = 0;
            for (String port : usb1PortIdList) {
                if (mUsbManagerListenerMap.get(port) != null) {
                    usbSourceInitCount++;
                }
            }
            if (usbSourceInitCount == usb1PortIdList.size()) {
                for (String port : usb1PortIdList) {
                    if (mUsbManagerListenerMap.get(port) != null) {
                        mUsbManagerListenerMap.get(port).onScannerInitialized();
                        TraceLog.log(Log.INFO, TAG, "Scanner Initialized port:" + port);
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_REGISTER_LISTNR,
                                "Scanner Init port:" + port);
                    }
                }
                subscribeScannerListener();
                TraceLog.log(Log.INFO, TAG, "registerUsbListener Scanner Subscribed");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_REGISTER_LISTNR,
                        "Scanner Subscribed");
            }
        } else {
            List<String> usb1PortIdList = MediaConnectionManager.getInstance()
                    .getUsbPortIdList(USB_GROUP1);
            List<String> usb2PortIdList = MediaConnectionManager.getInstance()
                    .getUsbPortIdList(USB_GROUP2);

            int usbSourceInitCount = 0;

            for (String port : usb1PortIdList) {
                if (mUsbManagerListenerMap.get(port) != null) {
                    usbSourceInitCount++;
                }
            }

            for (String port : usb2PortIdList) {
                if (mUsbManagerListenerMap.get(port) != null) {
                    usbSourceInitCount++;
                }
            }

            if (usbSourceInitCount ==  (usb1PortIdList.size() + usb2PortIdList.size())) {
                for (String port : usb1PortIdList) {
                    if (mUsbManagerListenerMap.get(port) != null) {
                        mUsbManagerListenerMap.get(port).onScannerInitialized();
                        TraceLog.log(Log.INFO, TAG, "Scanner Initialized port: " + port);
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_REGISTER_LISTNR,
                                "Scanner Init port: " + port);
                    }
                }
                for (String port : usb2PortIdList) {
                    if (mUsbManagerListenerMap.get(port) != null) {
                        mUsbManagerListenerMap.get(port).onScannerInitialized();
                        TraceLog.log(Log.INFO, TAG, "Scanner Initialized port : " + port);
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_REGISTER_LISTNR,
                                "Scanner Init port : " + port);
                    }
                }
                subscribeScannerListener();
                TraceLog.log(Log.INFO, TAG, "registerUsbListener Scanner Subscribed");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LISTNR_REGISTER_LISTNR,
                        "Scanner Subscribed");
            }
        }
        TraceLog.exitLog();
    }
}
