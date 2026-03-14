/**
 * @file        IpodServiceManager.java
 * @brief       Ipod Service Manager is common gateway between all
 *              ipod service related functionality.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.ipodservice;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.ipod.IpodIapManagerProxy;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.ipod.IpodIapManagerProxyListener;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodProjectionServiceListener;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceListener;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.MediaIpodDevice;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;


/**
 * @brief Ipod Service Manager class contains the implementations for the ipod media functionalities
 */

public class IpodServiceManager  {

    /**
     * Member variable for keeping the instance of IpodServiceManager
     */
    private static final IpodServiceManager IPOD_SERVICE_MANAGER = new IpodServiceManager();

    /**
     * Member variable for keeping settings callback listeners
     */
    private final RemoteCallbackList<IipodServiceListener> mIpodServiceCallback =
            new RemoteCallbackList<>();

    /**
     * Member variable for keeping the broadcast connection status
     */
    private boolean mBroadCastConnection;

    /**
     * Member variable for keeping the instance of IipodServiceNotification
     */
    private IipodServiceNotification mIipodServiceNotification;

    /**
     * Member variable for keeping the instance of IpodServiceHandler
     */
    private IpodServiceHandler mIpodServiceHandler;

    /**
     * Member variable for keeping the broadcast count
     */
    private int mBroadCastCount;

    /**
     * Member variable for keeping the instance of IapServiceListener
     */
    private IapServiceListener mIapServiceListener;

    /**
     *  Member variable for keeping the instance of IpodDeviceManager
     */
    private IpodDeviceManager mIpodDeviceManager;

    /**
     *  Member variable for keeping the instance of IpodPlayerManager
     */
    private IpodPlayerManager mIpodPlayerManager;

    /**
     *  Member variable for keeping the instance of IpodBrowseManager
     */
    private IpodBrowseManager mIpodBrowseManager;

    /**
     *  Member variable for keeping the instance of IpodIapManagerProxy
     */
    private IpodIapManagerProxy mIpodIapManagerProxy;

    /**
     *  Member variable for keeping the instance of Context
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for saving the binder instance.
     */
    private IBinder mIpodIapBinder;

    /**
     * Ipod Service connection instance.
     */
    private final ServiceConnection mIpodIapServiceConnection = new ServiceConnection() {

        /**
         * @brief Service connected callback
         * @param name : component name
         * @param service : service
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            if (name.equals(new ComponentName(IpodIapConst.PACKAGE_NAME,
                    IpodIapConst.SERVICE_CLASS_NAME))) {
                TraceLog.log(Log.INFO, TAG, "IAP service connected, name : " + name);
                mLogUtility.info(IpodServiceLogIds.IPOD_SRV_MGR_CONNECTED, name.toString());
                mIpodIapBinder = service;
                if (mIpodIapBinder != null && mIpodIapManagerProxy != null) {
                    registerIpodIapManagerProxyListener(mIapServiceListener.getIpodListener());
                    mIpodIapManagerProxy.init(mIpodIapBinder);
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service disconnected callback
         * @param name : component name
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.log(TAG, "onServiceDisconnected name = " + name);
            mLogUtility.warn(IpodServiceLogIds.IPOD_SRV_MGR_DISCONNECTED, name.toString());
        }
    };

    /**
     * @brief private constructor for initialization.
     */
    private IpodServiceManager() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mIpodServiceHandler = new IpodServiceHandler(this);
        mIipodServiceNotification = new IpodServiceNotification(mIpodServiceHandler);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return object for singleton class
     * @return IpodServiceManager : Instance of IpodServiceManager
     */
    public static IpodServiceManager getIpodServiceManager() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return IPOD_SERVICE_MANAGER;
    }

    /**
     * @brief Register the client objects to notify ipod related events from player.
     * @param ipodServiceListener : HMI AIDL object
     */
    public void registerAsyncConnection(IipodServiceListener ipodServiceListener) {
        TraceLog.entryLog();
        mIpodServiceCallback.register(ipodServiceListener);
        TraceLog.exitLog();
    }

    /**
     * @brief Unregister the registered client objects to notify ipod related events from player.
     * @param ipodServiceListener : HMI AIDL object
     */
    public void unregisterAsyncConnection(IipodServiceListener ipodServiceListener) {
        TraceLog.entryLog();
        if (ipodServiceListener != null) {
            mIpodServiceCallback.unregister(ipodServiceListener);
        } else {
            mIpodServiceCallback.kill();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to  be called on begin broadcast
     * @return int : Registered broad cast count
     */
    protected int beginBroadcast() {
        TraceLog.entryLog();
        if (!mBroadCastConnection) {
            mBroadCastConnection = true;
            mBroadCastCount = mIpodServiceCallback.beginBroadcast();
        }
        TraceLog.exitLog();
        return mBroadCastCount;
    }

    /**
     * @brief Function to  be called on finish broadcast.
     */
    protected void finishBroadcast() {
        TraceLog.entryLog();
        if (mBroadCastConnection) {
            mIpodServiceCallback.finishBroadcast();
            mBroadCastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function returns Media Service callback list
     * @return RemoteCallbackList : callback list of AIDL subscribers
     */
    protected RemoteCallbackList<IipodServiceListener> getCallbackList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodServiceCallback;
    }

    /**
     * @brief Method is for registering IAPservice.
     * @param context : Context
     */
    public void registerIpodIapService(Context context) {
        TraceLog.entryLog();
        mContext = context;
        DeviceMirrorManager linkManager;
        linkManager = DeviceMirrorManager.getInstance();
        if (linkManager != null) {
            mIpodIapManagerProxy = linkManager.getIPodIapManagerProxy(mContext);
            mIpodDeviceManager = new IpodDeviceManager(mIipodServiceNotification,
                    mIpodIapManagerProxy);
            mIpodPlayerManager = new IpodPlayerManager(mIipodServiceNotification,
                    mIpodIapManagerProxy);
            mIpodBrowseManager = new IpodBrowseManager(mIipodServiceNotification,
                    mIpodIapManagerProxy);
            mIapServiceListener = new IapServiceListener(mIpodDeviceManager,
                    mIpodPlayerManager, mIpodBrowseManager);
            bindToIpodIapService();
        } else {
            TraceLog.log(Log.ERROR, TAG, "mLinkManager is null ");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "IpodServiceManager registerIpodIapService mLinkManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method registers the iPod listener.
     * @param listener : Instance of IpodIapManagerProxyListener
     */
    public void registerIpodIapManagerProxyListener(IpodIapManagerProxyListener listener) {
        TraceLog.entryLog();
        if (mIpodIapManagerProxy != null) {
            mIpodIapManagerProxy.registerIpodIapManagerProxyListener(listener);
        } else {
            TraceLog.log(Log.ERROR, TAG, "mIpodIapManagerProxy is null ");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "IpodServiceManager registerIpodIapManagerProxyListener mIpodIapManagerProxy");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is for unregister iapservice.
     */
    public void unregisterIpodIapService() {
        TraceLog.entryLog();
        if (mIpodIapManagerProxy != null) {
            mIpodIapManagerProxy.unregisterIpodIapManagerProxyListener(
                    mIapServiceListener.getIpodListener());
            mIpodIapManagerProxy.uninit();
        } else {
            TraceLog.log(Log.ERROR, TAG, "mIpodIapManagerProxy is null ");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "IpodServiceManager unregisterIpodIapService mIpodIapManagerProxy");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod play API.
     */
    public void play() {
        TraceLog.entryLog();
        mIpodPlayerManager.play();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod play API.
     */
    public void play(int pressState) {
        TraceLog.entryLog();
        mIpodPlayerManager.play(pressState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod pause API.
     */
    public void pause() {
        TraceLog.entryLog();
        mIpodPlayerManager.pause();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod pause API.
     */
    public void pause(int pressState) {
        TraceLog.entryLog();
        mIpodPlayerManager.pause(pressState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method getting total media count.
     * @return int : Size
     */
    public int getMediaCount() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodPlayerManager.getMediaCount();
    }

    /**
     * @brief Method for calling ipod skip API.
     * @param direction : next/previous
     */
    public void skip(int direction) {
        TraceLog.entryLog();
        mIpodPlayerManager.skip(direction);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod jump To Position API.
     * @param seekTime : seek time
     */
    public void jumpToPosition(int seekTime) {
        TraceLog.entryLog();
        mIpodPlayerManager.jumpToPosition(seekTime);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod get Shuffle Status API.
     * @return int : shuffle status
     */
    public int getShuffleStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodPlayerManager.getShuffleStatus();
    }

    /**
     * @brief Method is used to set shuffle
     * @param shuffleStatus : shuffle status
     */
    public void shuffle(int shuffleStatus) {
        TraceLog.entryLog();
        mIpodPlayerManager.shuffle(shuffleStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to set shuffle
     * @param shuffleStatus : shuffle status
     */
    public void shuffle(int shuffleStatus, int pressState) {
        TraceLog.entryLog();
        mIpodPlayerManager.shuffle(shuffleStatus, pressState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod get Repeat Status API.
     * @return int : repeat status
     */
    public int getRepeatStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodPlayerManager.getRepeatStatus();
    }

    /**
     * @brief Gets the play status
     * @return boolean : Play status
     */
    public boolean getPlayStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodPlayerManager.getPlayStatus();
    }

    /**
     * @brief Method for calling ipod get Current Ipod TrackInfo API.
     * @return TrackInfo : current track info
     */
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodPlayerManager.getCurrentTrackInfo();
    }

    /**
     * @brief Method for calling ipod set Repeat Status API.
     * @param repeatStatus : repeat status
     */
    public void setRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        mIpodPlayerManager.setRepeatStatus(repeatStatus);
        TraceLog.exitLog();
    }


    /**
     * @brief Method for calling ipod set Repeat Status API.
     * @param repeatStatus : repeat status
     */
    public void setRepeatStatus(int repeatStatus, int pressState) {
        TraceLog.entryLog();
        mIpodPlayerManager.setRepeatStatus(repeatStatus, pressState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the indexing status.
     * @return MediaIndexingStatus : Indexing status
     */
    public MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodPlayerManager.getIndexingStatus();
    }

    /**
     * @brief Method to get the current cover art.
     * @return String : path to album art file
     */
    public String getCurrentAlbumArt() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodPlayerManager.getCurrentAlbumArt();
    }

    /**
     * @brief Method to get the connection status.
     * @return int : Connection status
     */
    public int getConnectionStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodDeviceManager.getConnectionStatus();
    }

    /**
     * @brief Function to get browse list size
     * @param browseContext : Object containing detail of selected browse item
     * @return int : Size of browse list
     */
    public int getCategoryListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodBrowseManager.getCategoryListSize(browseContext);
    }

    /**
     * @brief This function is to get category list item
     * @param browseFilter : Filter for browse list
     */
    public void getCategoryList(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        mIpodBrowseManager.getCategoryList(browseFilter);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the error status.
     * @return int : Error status
     */
    public int getErrorStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodPlayerManager.getErrorStatus();
    }

    /**
     * @brief Method to get the connected ipod device list
     * @return List<MediaIpodDevice/> : List of ipod device.
     */
    public List<MediaIpodDevice> getIpodDeviceList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodDeviceManager.getIpodDeviceList();
    }

    /**
     * @brief This function is to play browse context song
     * @param browseContext : Object containing detail of selected browse item
     */
    public void playCurrentSelection(BrowseContext browseContext) {
        TraceLog.entryLog();
        mIpodBrowseManager.playCurrentSelection(browseContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod search Db Record API.
     * @param searchString : keyword for search
     * @param categoryType : category type value
     * @return int : search result size
     */
    public int searchDbRecord(String searchString, int categoryType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodBrowseManager.searchDbRecord(searchString, categoryType);
    }

    /**
     * @brief Method for seek media.
     * @param ipodSeekInfo : seek info
     */
    public void seekMedia(SeekInfo ipodSeekInfo) {
        TraceLog.entryLog();
        mIpodPlayerManager.seekMedia(ipodSeekInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to 15 sec forward and rewind skip.
     * @param skipDirection : skip direction.
     */
    public void forwardRewindSkip(int skipDirection) {
        TraceLog.entryLog();
        mIpodPlayerManager.forwardRewindSkip(skipDirection);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod executeStartPlaySequence API.
     * @param ipodDeviceId : ipod device id
     */
    public void executeStartPlaySequence(int ipodDeviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, Constants.TAG, "select iPod success");
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_MGR_SELECT_IPOD_SUCCESS);
        mIpodPlayerManager.executeStartPlaySequence(ipodDeviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod executeStopPlaySequence API
     */
    public void executeStopPlaySequence() {
        TraceLog.entryLog();
        mIpodPlayerManager.executeStopPlaySequence();
        TraceLog.exitLog();
    }

    /**
     * @brief Method notifies the exit of browse
     */
    public void exitBrowse() {
        TraceLog.entryLog();
        mIpodBrowseManager.exitBrowse();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the ABC index table.
     * @return List<AbcSectionIndex/> : Abc index table.
     */
    public List<AbcSectionIndex> getAbcIndexTable() {
        return mIpodBrowseManager.getAbcIndexTable();
    }

    /**
     * @brief This function is to get search character candidates
     * @return String : search character candidates
     */
    public String getSearchCharacterCandidates() {
        return mIpodBrowseManager.getSearchCharacterCandidates();
    }

    /**
     * @brief Function to get current track list size
     * @return int : current track list size
     */
    public int getCurrentTrackListSize() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodBrowseManager.getCurrentTrackListSize();
    }

    /**
     * @brief Function to get current track list item
     * @param startIndex : start index of  current track list
     * @param count : count of current track list
     */
    public void getCurrentTrackListItems(int startIndex, int count) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mIpodBrowseManager.getCurrentTrackListItems(startIndex, count);
    }

    /**
     * @brief Bind to IpodIapService.
     */
    private void bindToIpodIapService() {
        Intent intent = new Intent();
        intent.setAction(IpodIapConst.ACTION_IPOD_IAP);
        intent.setPackage(IpodIapConst.PACKAGE_NAME);
        mContext.bindService(intent, mIpodIapServiceConnection,
                Context.BIND_AUTO_CREATE);
    }

    /**
     * @brief Method is for selecting an ipodDevice.
     * @param ipodDeviceId : device id
     * @return boolean : status of select call.
     */
    public boolean selectIpodSource(int ipodDeviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodDeviceManager.selectIpodSource(ipodDeviceId);
    }

    /**
     * @brief API to register a async connection.
     * @param projectionServiceListener : AIDL interface through which service communicate with
     *                             Media-projection Service.
     */
    public void registerProjectionListener(IipodProjectionServiceListener projectionServiceListener) {
        TraceLog.entryLog();
        mIpodBrowseManager.registerProjectionListener(projectionServiceListener);
        TraceLog.exitLog();
    }

    /**
     * @brief API to unregister a async connection.
     * @param projectionServiceListener : AIDL interface through which service communicate with
     *                             Media-projeection Service.
     */
    public void unRegisterProjectionListener(IipodProjectionServiceListener projectionServiceListener) {
        TraceLog.entryLog();
        mIpodBrowseManager.unRegisterProjectionListener(projectionServiceListener);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify track changes.
     * @return  MediaMetaData : metadata value
     */
    public MediaMetaData getCurrentMetadata() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodBrowseManager.getCurrentMetadata();
    }

    /**
     * @brief Method request indexing status
     * @param portNo : port information
     * @param requestType : indexing get/set requestType
     */
    public void requestIndexingStatus(String portNo, int requestType) {
        TraceLog.entryLog();
        mIpodBrowseManager.requestIndexingStatus(portNo, requestType);
        TraceLog.exitLog();
    }
}