///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    IapNativeManager.java
/// @brief   Iap native interface manager
/// @details Iap native interface manager
/// @version 1.0
/// @author  wangbaoli
/// @date    2018-06-26
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                 DESCRIPTION
/// 2018-06-26                  wangbaoli                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.ipod;

import android.os.Bundle;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodId3Info;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodMediaInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.CarPlayOobLinkKey;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.CarPlayRecentInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.CarPlayFavoriteInfo;

public class IapNativeManager {

    private static final int NUMBER_0XFF = 0xFF;
    private static final int NUMBER_BYTE_LEN = 8;

    static {
        System.loadLibrary("iapnative_jni");
    }

    private static IapNativeManager gIapNativeManagerInstance;
    private static final String TAG = IapNativeManager.class.getSimpleName();
    public IapListener mIapListener;

    private IapNativeManager() {

    }

    /**
     * get single instance .
     *
     * @return instance
     */
    public static IapNativeManager getInstance() {
        if (gIapNativeManagerInstance != null) {
            return gIapNativeManagerInstance;
        }
        synchronized (IapNativeManager.class) {
            if (gIapNativeManagerInstance == null) {
                gIapNativeManagerInstance = new IapNativeManager();
            }
        }
        return gIapNativeManagerInstance;
    }

    /**
     * on iap event notify.
     *
     * @param type  type
     * @param data1 data1
     * @param data2 data2
     */
    public static void onIapEventNotify(int deviceHandle, int type, long data1, long data2) {
        IapNativeManager tmpThis = IapNativeManager.getInstance();
        if (tmpThis.mIapListener != null) {
            Message msg = Message.obtain();
            msg.what = type;
            Bundle bundle = new Bundle();
            bundle.putLong(IpodIapConst.IAPDATA1, data1);
            bundle.putLong(IpodIapConst.IAPDATA2,data2);
            bundle.putInt(IpodIapConst.IAPDEVICE, deviceHandle);
            msg.setData(bundle);
            tmpThis.mIapListener.onIapEvent(IpodIapConst.IPODMODE, msg);
        }
    }

    /**
     * on ipod event notify.
     *
     * @param data data
     * @param type type
     */
    public static void onIpodEvent(String data, int type, int deviceHandle) {
        IapNativeManager tmpThis = IapNativeManager.getInstance();
        if (tmpThis.mIapListener != null) {
            Message msg = Message.obtain();
            msg.what = type;
            Bundle bundle = new Bundle();
            bundle.putString(IpodIapConst.IAPDATA, data);
            bundle.putInt(IpodIapConst.IAPDEVICE, deviceHandle);
            msg.setData(bundle);
            tmpThis.mIapListener.onIapEvent(IpodIapConst.IPODMODE, msg);
        }
    }

    /**
     * on ipod event notify.
     *
     * @param deviceHandleCallStatus deviceHandleCallStatus
     * @param displayName displayName
     * @param uuid uuid
     * @param startTimestamp startTimestamp
     */
    public static void onCallStateEvent(int deviceHandleCallStatus, String displayName,
        String uuid, long startTimestamp, boolean isConferenced) {

        IapNativeManager tmpThis = IapNativeManager.getInstance();
        if (tmpThis.mIapListener != null) {
            Message msg = Message.obtain();
            msg.what = IpodIapConst
                .IpodIapNotifyInfoType.IAP_INFO_TYPE_CARPLAY_CALL_STATE_UPDATED;
            Bundle bundle = new Bundle();
            bundle.putInt(IpodIapConst.IAPDEVICE, (deviceHandleCallStatus >> NUMBER_BYTE_LEN) & NUMBER_0XFF);
            bundle.putInt(IpodIapConst.CALL_STATUS, deviceHandleCallStatus & NUMBER_0XFF);
            bundle.putString(IpodIapConst.CALL_DISPLAYNAME, displayName);
            bundle.putString(IpodIapConst.CALL_UUID, uuid);
            bundle.putLong(IpodIapConst.CALL_STARTTIMESTAMP, startTimestamp);
            bundle.putBoolean(IpodIapConst.CALL_ISCONFERENCE, isConferenced);
            msg.setData(bundle);
            tmpThis.mIapListener.onIapEvent(IpodIapConst.IPODMODE, msg);
        }
    }

    /**
     * on ipod event notify
     *
     * @param routeGuidanceState routeGuidanceState
     * @param currentRoadName currentRoadName
     * @param routeGuidanceManeuverTotalCount routeGuidanceManeuverTotalCount
     */
    public static void onRouteGuidanceEvent(String currentRoadName, int routeGuidanceState,
        int routeGuidanceManeuverTotalCount, int deviceHandle) {
        IapNativeManager tmpThis = IapNativeManager.getInstance();
        if (tmpThis.mIapListener != null) {
            Message msg = Message.obtain();
            msg.what = IpodIapConst
                .IpodIapNotifyInfoType.IAP_INFO_TYPE_CARPLAY_ROUTE_GUIDANCE_INFO;
            Bundle bundle = new Bundle();
            bundle.putInt(IpodIapConst.ROUTE_GUIDANCE_STATE, routeGuidanceState);
            bundle.putInt(IpodIapConst.ROUTE_GUIDANCE_MANEUVER_TOTAL_COUNT,
                            routeGuidanceManeuverTotalCount);
            bundle.putInt(IpodIapConst.IAPDEVICE, deviceHandle);
            bundle.putString(IpodIapConst.CURRENT_ROAD_NAME, currentRoadName);
            msg.setData(bundle);
            tmpThis.mIapListener.onIapEvent(IpodIapConst.IPODMODE, msg);
        }
    }

    /**
     * on ipod event notify.
     *
     * @param distanceBetweenManeuverDisplayString distance.
     * @param maneuverDataArray contains maneuvertype/units/exitangle/drivingside.
     */
    public static void onRouteGuidanceManeuverEvent(
        String distanceBetweenManeuverDisplayString,
        int[] maneuverDataArray, int deviceHandle) {
        IapNativeManager tmpThis = IapNativeManager.getInstance();
        if (tmpThis.mIapListener != null) {
            Message msg = Message.obtain();
            msg.what = IpodIapConst
                .IpodIapNotifyInfoType.IAP_INFO_TYPE_CARPLAY_ROUTE_GUIDANCE_MANEUVER_INFO;
            Bundle bundle = new Bundle();
            bundle.putIntArray(IpodIapConst.MANEUVER_DATA_ARRAY, maneuverDataArray);
            bundle.putInt(IpodIapConst.IAPDEVICE, deviceHandle);
            bundle.putString(IpodIapConst.DISTANCE_BETWEEN_MANEUVER_DISPLAY_STRING,
                distanceBetweenManeuverDisplayString);
            msg.setData(bundle);
            tmpThis.mIapListener.onIapEvent(IpodIapConst.IPODMODE, msg);
        }
    }

    /**
     * on eap receive data notify.
     *
     * @param dataArray data cache
     * @param sessionId id
     */
    public static void onEapRecvDataNotify(int deviceHandle, byte[] dataArray, int sessionId) {
        IapNativeManager tmpThis = IapNativeManager.getInstance();
        if (tmpThis.mIapListener != null) {
            Message msg = Message.obtain();
            msg.what = sessionId;
            Bundle bundle = new Bundle();
            bundle.putByteArray("dataArray", dataArray);
            bundle.putInt(IpodIapConst.IAPDEVICE, deviceHandle);
            msg.setData(bundle);
            tmpThis.mIapListener.onIapEvent(IpodIapConst.CARPLAYMODE, msg);
        }
    }

    public void registerIapListener(IapListener listener) {
        mIapListener = listener;
    }

    public int iap_CreateIpodDevice(IapDeviceConfig iapDeviceConfig) {
        return native_Iap_CreateIpodDevice(iapDeviceConfig);
    }

    private native int native_Iap_CreateIpodDevice(IapDeviceConfig iapDeviceConfig);

    public int iap_isCreateIpodDevice(String devnode, int connectmode, int transportMode) {
        return native_Iap_isCreateIpodDevice(devnode, connectmode, transportMode);
    }

    private native int native_Iap_isCreateIpodDevice(String devnode, int connectmode,
                                                    int transportMode);

    public int iap_getIapVersion(int handle) {
        return native_Iap_GetIapVersion(handle);
    }

    public native int native_Iap_GetIapVersion(int handle);

    public int iap_init(int handle) {
        return native_Iap_Init(handle);
    }

    private static native int native_Iap_Init(int handle);

    public int iap_initAuth(int handle) {
        return native_Iap_Init_Auth(handle);
    }

    private static native int native_Iap_Init_Auth(int handle);

    public int iap_initPlay(int handle) {
        return native_Iap_Init_Play(handle);
    }

    private static native int native_Iap_Init_Play(int handle);

    public int iap_deinit(int handle) {
        int ret = native_Iap_DeInit(handle);
        return ret;
    }

    private static native int native_Iap_DeInit(int handle);

    public String iap_getDeviceName(int handle) {
        return native_Iap_GetIpodName(handle);
    }

    private static native String native_Iap_GetIpodName(int handle);

    public int iap_playControl(int handle, int key) {
        return native_Iap_PlayControl(handle, key);
    }

    private static native int native_Iap_PlayControl(int handle, int key);

    /**
     * play the selected track in UI.
     *
     * @param trackId id
     * @return result
     */
    public int iap_playSong(int handle, int trackId) {
        return native_Iap_PlaySong(handle, trackId);
    }

    private static native int native_Iap_PlaySong(int handle, int trackId);

    public int iap_playSongList(int handle, int trackIndex, String[] pidlist) {
        return native_Iap_PlaySongList(handle, trackIndex, pidlist);
    }

    private static native int native_Iap_PlaySongList(int handle, int trackIndex,String[] pidlist);

    public int iap_playCurrentAllSongs(int handle, int bchangeMode) {
        return native_Iap_PlayCurrentAllSongs(handle, bchangeMode);
    }

    private static native int native_Iap_PlayCurrentAllSongs(int handle, int bchangeMode);

    public int iap_shufflePlayCurrentAllSongs(int handle, int bchangeMode) {
        return native_Iap_ShufflePlayCurrentAllSongs(handle, bchangeMode);
    }

    private static native int native_Iap_ShufflePlayCurrentAllSongs(int handle, int bchangeMode);

    public IpodMediaInfo iap_getSubContentsAllMediaItems(int handle, int startIndex, int count) {
        return native_Iap_GetSubContentsAllMediaItems(handle, startIndex, count);
    }

    private static native IpodMediaInfo native_Iap_GetSubContentsAllMediaItems(int handle,
                                                    int startIndex, int count);

    public int iap_getSampleRate(int handle) {
        return native_Iap_GetSampleRate(handle);
    }

    private static native int native_Iap_GetSampleRate(int handle);

    public int iap_setPlayPosition(int handle, long position) {
        return native_Iap_SetPlayPosition(handle, position);
    }

    private static native int native_Iap_SetPlayPosition(int handle, long position);

    public long iap_getPlayPosition(int handle) {
        return native_Iap_GetPlayPosition(handle);
    }

    private static native long native_Iap_GetPlayPosition(int handle);

    public long iap_getSongDuration(int handle) {
        return native_Iap_GetSongDuration(handle);
    }

    private static native long native_Iap_GetSongDuration(int handle);

    public String iap_getPbText(int handle, int index) {
        return native_Iap_GetPbText(handle, index);
    }

    private static native String native_Iap_GetPbText(int handle, int index);

    /**
     * *NowPlaying track index .
     *
     * @return track index
     */
    public long iap_getNowPlayingTrackIndex(int handle) {
        return native_Iap_GetNowPlayingTrackIndex(handle);
    }

    private static native long native_Iap_GetNowPlayingTrackIndex(int handle);

    /**
     * NowPlaying track number.
     *
     * @return tracks
     */
    public long iap_getNumPlayingTracks(int handle) {
        return native_Iap_GetNumPlayingTracks(handle);
    }

    private static native long native_Iap_GetNumPlayingTracks(int handle);

    public long iap_getChapterIndex(int handle) {
        return native_Iap_GetChapterIndex(handle);
    }

    private static native long native_Iap_GetChapterIndex(int handle);

    public long iap_getChapterCount(int handle) {
        return native_Iap_GetChapterCount(handle);
    }

    private static native long native_Iap_GetChapterCount(int handle);

    public int iap_setShuffle(int handle, int shuffle) {
        return native_Iap_SetShuffle(handle, shuffle);
    }

    private static native int native_Iap_SetShuffle(int handle, int shuffle);

    public int iap_getShuffle(int handle) {
        return native_Iap_GetShuffle(handle);
    }

    private static native int native_Iap_GetShuffle(int handle);

    public int iap_setRepeat(int handle, int repeat) {
        return native_Iap_SetRepeat(handle, repeat);
    }

    private static native int native_Iap_SetRepeat(int handle, int repeat);

    public int iap_getRepeat(int handle) {
        return native_Iap_GetRepeat(handle);
    }

    private static native int native_Iap_GetRepeat(int handle);

    public long iap_getArtworkSize(int handle) {
        return native_Iap_GetArtworkSize(handle);
    }

    private static native long native_Iap_GetArtworkSize(int handle);

    public int iap_getArtwork(int handle, long trackindex, byte[] data, int length) {
        return native_Iap_GetArtwork(handle, trackindex, data, length);
    }

    private static native int native_Iap_GetArtwork(int handle,
                                                    long trackindex,
                                                    byte[] data,
                                                    int length);

    public int iap_ResetMediaList(int handle) {
        return native_Iap_ResetMediaList(handle);
    }

    private static native int native_Iap_ResetMediaList(int handle);

    public synchronized int iap_SelectMediaList(int handle,int index,int level) {
        return native_Iap_SelectMediaList(handle,index,level);
    }

    private static native int native_Iap_SelectMediaList(int handle, int index, int level);

    public void iap_BtComponentInfo(int handle, int enable) {
        native_Iap_BtComponentInfo(handle, enable);
    }

    public synchronized IpodMediaInfo iap_GetMediaList(int handle, int start, int count) {
        return native_Iap_GetMediaList(handle,start,count);
    }

    private static native IpodMediaInfo native_Iap_GetMediaList(int handle, int start, int count);

    public synchronized IpodMediaInfo iap_GetNowPlayingList(int handle, int start, int count) {
        return native_Iap_GetNowPlayingList(handle,start,count);
    }

    private static native IpodMediaInfo native_Iap_GetNowPlayingList(int handle, int start,
                                                                     int count);


    private static native void native_Iap_BtComponentInfo(int handle, int enable);

    public void iap_startBtConnectionUpdates(int handle) {
        native_Iap_StartBtConnectionUpdates(handle);
    }

    private static native void native_Iap_StartBtConnectionUpdates(int handle);

    public void iap_stopBtConnectionUpdates(int handle) {
        native_Iap_StopBtConnectionUpdates(handle);
    }

    private static native void native_Iap_StopBtConnectionUpdates(int handle);

    public int iap_setAccessoryBtMacAddress(String btAddr, int handle) {
        return native_Iap_SetAccessoryBtMacAddress(btAddr, handle);
    }

    private static native int native_Iap_SetAccessoryBtMacAddress(String btAddr, int handle);

    public int iap_getA2dpConnectionStatus(int handle) {
        return native_Iap_GetA2dpConnectionStatus(handle);
    }

    private static native int native_Iap_GetA2dpConnectionStatus(int handle);

    public int iap_getHfpConnectionStatus(int handle) {
        return native_Iap_GetHfpConnectionStatus(handle);
    }

    private static native int native_Iap_GetHfpConnectionStatus(int handle);

    public long iap_getBtProfile(int handle) {
        return native_Iap_GetBtProfile(handle);
    }

    private static native long native_Iap_GetBtProfile(int handle);

    public int iap_getPlayStatus(int handle) {
        return native_Iap_GetPlayStatus(handle);
    }

    private static native int native_Iap_GetPlayStatus(int handle);

    public void iap_UsbRoleSwitch(int mode) {
        native_Iap_UsbRoleSwitch(mode);
    }

    private static native void native_Iap_UsbRoleSwitch(int mode);

    public int iap_StartIpodAudio(int handle, int card) {
        return native_Iap_StartIpodAudio(handle, card);
    }

    private static native int native_Iap_StartIpodAudio(int handle, int card);

    public int iap_StopIpodAudio(int handle) {
        return native_Iap_StopIpodAudio(handle);
    }

    private static native int native_Iap_StopIpodAudio(int handle);

    public IpodId3Info iap_GetTrackInfo(int handle, int trackIndex) {
        return native_Iap_GetTrackInfo(handle,trackIndex);
    }

    private static native IpodId3Info native_Iap_GetTrackInfo(int handle,int trackindex);

    public void iap_ExecShellCmd(String cmd) {
        native_Iap_ExecShellCmd(cmd);
    }

    private static native void native_Iap_ExecShellCmd(String cmd);

    public void iap_StartInfoUpdate(int handle) {
        native_Iap_StartInfoUpdate(handle);
    }

    private static native int native_Iap_StartInfoUpdate(int handle);

    public int iap_startTelephony(int handle) {
        return native_Iap_StartTelephony(handle);
    }

    private static native int native_Iap_StartTelephony(int handle);

    public int iap_stopTelephony(int handle) {
        return native_Iap_StopTelephony(handle);
    }

    private static native int native_Iap_StopTelephony(int handle);

    public byte[] iap_getCertificationData() {
        return native_Iap_GetCertificationData();
    }

    private static native byte[] native_Iap_GetCertificationData();

    public int iap_setLocationInfo(int handle, byte[] sentence, int sentenceLen) {
        return native_Iap_SetLocationInfo(handle,sentence, sentenceLen);
    }

    private static native int native_Iap_SetLocationInfo(int handle,
                                                         byte[] sentence, int sentenceLen);

    public byte[] iap_Tele_GetRemoteId(int handle) {
        return native_Iap_Tele_GetRemoteId(handle);
    }

    private static native byte[] native_Iap_Tele_GetRemoteId(int handle);

    public byte[] iap_Tele_GetDisplayName(int handle) {
        return native_Iap_Tele_GetDisplayName(handle);
    }

    private static native byte[] native_Iap_Tele_GetDisplayName(int handle);

    public byte[] iap_Tele_GetCallUuid(int handle) {
        return native_Iap_Tele_GetCallUuid(handle);
    }

    private static native byte[] native_Iap_Tele_GetCallUuid(int handle);

    public byte[] iap_Tele_GetLabel(int handle) {
        return native_Iap_Tele_GetLabel(handle);
    }

    private static native byte[] native_Iap_Tele_GetLabel(int handle);

    public byte[] iap_Tele_GetCarrierName(int handle) {
        return native_Iap_Tele_GetCarrierName(handle);
    }

    private static native byte[] native_Iap_Tele_GetCarrierName(int handle);

    public int iap_Eap_SendData(int handle,int sessionId, byte[] data, int datalen) {
        return native_Iap_Eap_SendData(handle, sessionId, data, datalen);
    }

    private static native int native_Iap_Eap_SendData(int handle,
                                                      int sessionId, byte[] data, int datalen);

    public int iap_oobSetAccessoryBtDevClass(int handle, int devClass) {
        return native_Iap_OobSetAccessoryBtDevClass(handle, devClass);
    }

    private static native int native_Iap_OobSetAccessoryBtDevClass(
        int handle, int devClass);

    public int iap_oobSetCompletionInfo(int handle, int result) {
        return native_Iap_OobSetCompletionInfo(handle, result);
    }

    private static native int native_Iap_OobSetCompletionInfo(
        int handle, int result);

    public CarPlayOobLinkKey iap_oobGetLinkKey(int handle) {
        return native_Iap_OobGetLinkKey(handle);
    }

    private static native CarPlayOobLinkKey native_Iap_OobGetLinkKey(int handle);

    public int iap_setAccWifiInfo(int handle, String ssid, String passwd, int securityChannel) {
        return native_Iap_setAccWifiInfo(handle, ssid, passwd, securityChannel);
    }

    private static native int native_Iap_setAccWifiInfo(int handle, String ssid, String passwd,
        int securityChannel);

    public int iap_upCarPlayNetInf(int isWifiConnected, int usbPort) {
        return native_Iap_upCarPlayNetInf(isWifiConnected, usbPort);
    }

    private static native int native_Iap_upCarPlayNetInf(int isWifiConnected, int usbPort);

    /**
     * int[] val, paramter 1 is type, paramter 2 is service.
     */
    public int iap_Call_InitiateCall(int handle, int[] val, byte[] destinationId,
                                     byte[] addressBookId) {
        return native_Iap_Call_InitiateCall(handle, val, destinationId, addressBookId);
    }

    private static native int native_Iap_Call_InitiateCall(int handle, int[] val,
                                        byte[] destinationId, byte[] addressBookId);

    public int iap_Call_AcceptCall(int handle, int acceptAction, byte[] callUuid) {
        return native_Iap_Call_AcceptCall(handle, acceptAction, callUuid);
    }

    private static native int native_Iap_Call_AcceptCall(int handle, int acceptAction,
                                                        byte[] callUuid);

    public int iap_Call_EndCall(int handle, int acceptAction, byte[] callUuid) {
        return native_Iap_Call_EndCall(handle, acceptAction, callUuid);
    }

    private static native int native_Iap_Call_EndCall(int handle, int acceptAction,
                                                      byte[] callUuid);

    public int iap_Call_SwapCalls(int handle) {
        return native_Iap_Call_SwapCalls(handle);
    }

    private static native int native_Iap_Call_SwapCalls(int handle);

    public int iap_Call_MergeCalls(int handle) {
        return native_Iap_Call_MergeCalls(handle);
    }

    private static native int native_Iap_Call_MergeCalls(int handle);

    public int iap_Call_HoldStatusUpdate(int handle, int holdStatus, byte[] callUuid) {
        return native_Iap_Call_HoldStatusUpdate(handle, holdStatus, callUuid);
    }

    private static native int native_Iap_Call_HoldStatusUpdate(int handle, int holdStatus,
                                                               byte[] callUuid);

    public int iap_Call_MuteStatusUpdate(int handle, int muteStatus) {
        return native_Iap_Call_MuteStatusUpdate(handle, muteStatus);
    }

    private static native int native_Iap_Call_MuteStatusUpdate(int handle, int muteStatus);

    public int iap_Call_SendDtmf(int handle, int tone, byte[] callUuid) {
        return native_Iap_Call_SendDtmf(handle, tone, callUuid);
    }

    private static native int native_Iap_Call_SendDtmf(int handle, int tone, byte[] callUuid);

    public int iap_StartCommunicationsUpdates(int handle) {
        return native_Iap_StartCommunicationsUpdates(handle);
    }

    private static native int native_Iap_StartCommunicationsUpdates(int handle);

    public int iap_StopCommunicationsUpdates(int handle) {
        return native_Iap_StopCommunicationsUpdates(handle);
    }

    private static native int native_Iap_StopCommunicationsUpdates(int handle);

    public int iap_startVehicleStatus(int handle, int engineType, int isLowFuelWarning,
        int rangeWarningValid, int rangeTypeValid) {
        return native_Iap_StartVehicleStatus(handle, engineType, isLowFuelWarning,
            rangeWarningValid, rangeTypeValid);
    }

    private static native int native_Iap_StartVehicleStatus(int handle, int engineType, int isLowFuelWarning,
        int rangeWarningValid, int rangeTypeValid);

    public int iap_RequestAppLaunch(int handle, String appBundId, int appLaunchMethod) {
        return native_Iap_RequestAppLaunch(appBundId, handle, appLaunchMethod);
    }

    private static native int native_Iap_RequestAppLaunch(String appBundId,
                                                            int handle,
                                                            int appLaunchMethod);

    public synchronized CarPlayRecentInfo iap_GetCarPlayRecentList(int handle,
                                                                     int start, int count) {
        return native_Iap_GetCarPlayRecentList(handle,start,count);
    }

    private static native CarPlayRecentInfo native_Iap_GetCarPlayRecentList(int handle,
                                                                              int start, int count);

    public synchronized CarPlayFavoriteInfo iap_GetCarPlayFavoriteList(int handle,
                                                                     int start, int count) {
        return native_Iap_GetCarPlayFavoriteList(handle,start,count);
    }

    private static native CarPlayFavoriteInfo native_Iap_GetCarPlayFavoriteList(int handle,
                                                                              int start, int count);

    public int iap_UpdateSystemConfig(int handle, int type, int data) {
        return native_Iap_UpdateSystemConfig(handle, type, data);
    }

    private static native int native_Iap_UpdateSystemConfig(int handle, int type, int data);

    public int iap_AddRouteForWirrelessCarPlay(int deviceHandle) {
        return native_Iap_addRouteForWirrelessCarPlay(deviceHandle);
    }

    private static native int native_Iap_addRouteForWirrelessCarPlay(int handle);

    public int iap_DeleteRouteForWirrelessCarPlay(int deviceHandle) {
        return native_Iap_deleteRouteForWirrelessCarPlay(deviceHandle);
    }

    private static native int native_Iap_deleteRouteForWirrelessCarPlay(int handle);


    ////////////////////////////////////////////////////////////////////////////
    // 以下接口暂时不支持
    public int iap_getSigData(byte[] inSigData, int inSigSize, byte[] outSigData, int outSigSize) {
        return native_Iap_GetSigData(inSigData, inSigSize, outSigData, outSigSize);
    }

    private static native int native_Iap_GetSigData(byte[] inSigData,
                                                    int inSigSize,
                                                    byte[] outSigData,
                                                    int outSigSize);

    public int iap_CarPlayStartSession(int deviceHandle, CarPlayStartSessionInfo startSessionInfo) {
        return native_Iap_CarPlayStartSession(deviceHandle, startSessionInfo);
    }

    private static native int native_Iap_CarPlayStartSession(int deviceHandle,
        CarPlayStartSessionInfo startSessionInfo);
}