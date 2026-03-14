/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters;

import android.annotation.NonNull;
import android.os.Handler;
import android.os.RemoteException;
import android.os.RemoteCallbackList;

import com.fca.uconnect.managers.IAudioManager;

import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFcaAudioService;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFcaIAudioCallback;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioPlaybackInfo;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaListener;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceCallback;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utillib.adapters.ICaeAdapter;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class MediaServiceAdapter implements ICaeAdapter<IMediaServiceCallback> {

    private final String META_INFO_KEY_NAME_TYPE = "type";
    private final String META_INFO_KEY_NAME_ARTIST = "artist";
    private final String META_INFO_KEY_NAME_ALBUM = "album";
    private final String META_INFO_KEY_NAME_TRACK_TITLE = "track_title";
    private final String META_INFO_KEY_NAME_GENRE = "genre";
    private final String META_INFO_KEY_NAME_YEAR = "year";

    /**
     * IMediaServiceCallback interface is used for:
     *     1) getting IMediaServiceInterface instance (sync functionality of MediaService)
     *     2) registrating IMediaListener instance (async functionality of MediaService)
     */
    private IMediaServiceCallback mMediaServiceCallback = null;
    private IMediaServiceInterface mMediaService = null;
    private final IMediaListener mMediaListener = new MediaListenerImpl();

    private RemoteCallbackList<IFcaIAudioCallback> mAidlAudioCallback =
            new RemoteCallbackList<>();
    private Handler mAidlAudioCallbackEventsHandler = null;

    /**
     * This variable is synchronized because code that access it
     * is only executed in the scope of mAidlAudioCallbackEventsHandler (FcaAudioService).
     */
    private IAudioManager.AudioPlaybackState mLastNotifiedPlayStatus =
            IAudioManager.AudioPlaybackState.PAUSED;

    // key - usb audio sources (USB1, USB2)
    // value - corresponding connected audio device (NONE, MTP, IPOD, etc.)
    private final Map<Integer,Integer> mUsbConnectedSources = new ConcurrentHashMap();

    private final static MediaServiceAdapter INSTANCE = new MediaServiceAdapter();

    private MediaServiceAdapter() {}

    public static MediaServiceAdapter getInstance() {
        return INSTANCE;
    }

    public void initializeCallback(RemoteCallbackList<IFcaIAudioCallback> fcaRemoteCbList,
            Handler audioCbEventsHandler) {
        mAidlAudioCallback = fcaRemoteCbList;
        mAidlAudioCallbackEventsHandler = audioCbEventsHandler;
    }

    @Override
    public boolean initializeConnection(@NonNull IMediaServiceCallback binder) {
        if (isAdapterInitialized()) {
            terminateConnection();
        }
        mMediaServiceCallback = binder;
        boolean result = false;
        try {
            mMediaService = mMediaServiceCallback.getSyncConnection();
            if (mMediaService == null) {
                MLog.e(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_SYNC_CONNECTION_TO_MEDIA_SERVICE_IS_NULL);
            } else {
                mMediaServiceCallback.registerAsyncConnection(mMediaListener);
                result = true;
            }
        } catch (RemoteException e) {
            MLog.e(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_INIT_REMOTE_EXCEPTION);
        }

        return result;
    }

    @Override
    public boolean terminateConnection() {
        if (isAdapterInitialized()) {
            try {
                mMediaServiceCallback.unRegisterAsyncConnection(mMediaListener);
            } catch (RemoteException e) {
                MLog.w(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_TERMINATE_REMOTE_EXCEPTION);
            } finally {
                mMediaServiceCallback = null;
                mMediaService = null;
            }
        }
        return true;
    }

    public boolean isAdapterInitialized() {
        return mMediaServiceCallback!= null && mAidlAudioCallbackEventsHandler != null
                && mMediaService != null;
    }


    public ParcelAudioPlaybackInfo getAudioPlaybackStatus() {
        ParcelAudioPlaybackInfo res = new ParcelAudioPlaybackInfo();

        if (isAdapterInitialized()) {
            fetchPlayStatus(res);
            fetchAudioMetadata(res);

        } else {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_NOT_INITIALIZED);
        }

        return res;
    }

    /**
     * This method determines the status of a media device that is associated with
     * the passed audio source.
     * 1) If the passed audio source does not imply existence of a physical media device,
     *    then "true" is returned;
     * 2) If there is no connected physical device that can be a data source for
     *    the passed audio source, then "false" is returned. Otherwise - "true".
     * 3) If either "null" or an empty string has been passed, then audio source
     *    is considered as invalid and "false" is returned.
     */
    public boolean isMediaDeviceConnected(String audioSource) {
        if (audioSource == null || audioSource.isEmpty()) {
            return false;
        }

        if (!isAdapterInitialized()) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_NOT_INITIALIZED);
            return false;
        }

        int res = Constants.ConnectionStatus.CONNECTED;

        try {
            switch (audioSource) {
                case IAudioManager.VALUE_AUDIOSOURCE_BT:
                    res = mMediaService.getConnectionStatus(Constants.SourceType.BTA);
                    break;
                case IAudioManager.VALUE_AUDIOSOURCE_AUX:
                    res = mMediaService.getConnectionStatus(Constants.SourceType.AUX);
                    break;
                case IAudioManager.VALUE_AUDIOSOURCE_USB1:
                case IAudioManager.VALUE_AUDIOSOURCE_IPOD:
                    // check connectivity status considering both ports (0,1)
                    res = mMediaService.getConnectionStatus(Constants.SourceType.USB1);
                    if (res != Constants.ConnectionStatus.CONNECTED) {
                        res = mMediaService.getConnectionStatus(Constants.SourceType.USB2);
                    }
                    break;
                case IAudioManager.VALUE_AUDIOSOURCE_PROJECTION:
                    // check connectivity status considering all available types of projection
                    res = mMediaService.getConnectionStatus(Constants.SourceType.CP_PROJECTION);
                    if (res != Constants.ConnectionStatus.CONNECTED) {
                        res = mMediaService.getConnectionStatus(Constants.SourceType.AA_PROJECTION);
                    }
                    if (res != Constants.ConnectionStatus.CONNECTED) {
                        res = mMediaService.getConnectionStatus(Constants.SourceType.CL_PROJECTION);
                    }
                    break;
                /**
                 * if the passed audio source does not correspond to the defined list, then assume that
                 * this audio source does not require a physical media device to be connected.
                 */
                default:
                    break;
            }
        } catch (RemoteException e) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_GET_CONNECTION_STATUS_REMOTE_EXCEPTION);
            /**
             * In the case of RemoteException, consider that the passed audio source requires
             * a connected physical media device status of which has been failed to be fetched.
             * So, assume that it is unavailable.
             */
            res = Constants.ConnectionStatus.NOT_AVAILABLE;
        }

        return res == Constants.ConnectionStatus.CONNECTED;
    }

    public String[] getConnectedAudioSources() {
        List<String> resConverted = new ArrayList();
        if (!isAdapterInitialized()) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_NOT_INITIALIZED);
            return null;
        }

        try {
            // fetch full list of audio sources regardless of a status
            int[] audioSourceFullList = mMediaService.getSourceItems();
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_CONNECTED_AUDIO_SOURCES_FULL_LIST,
                    Arrays.toString(audioSourceFullList));

            if (audioSourceFullList != null) {
                List<Integer> audioSourceConnectedList = new ArrayList<>();

                // fetch only those audio sources that have the "CONNECTED" status
                for (int audioSource : audioSourceFullList) {
                    if (mMediaService.getConnectionStatus(audioSource) ==
                            Constants.ConnectionStatus.CONNECTED) {
                        audioSourceConnectedList.add(audioSource);
                    }
                }

                MLog.i(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_CONNECTED_AUDIO_SOURCES_AVAILABLE_LIST,
                        Arrays.toString(audioSourceConnectedList.toArray()));

                for (Map.Entry<Integer,Integer> deviceEntry : mUsbConnectedSources.entrySet()) {
                    // add "IPOD" as many times as the number of connected Ipod sources is presented
                    if (deviceEntry.getValue() == Constants.DeviceType.IPOD &&
                            audioSourceConnectedList.remove(Integer.valueOf(deviceEntry.getKey()))) {
                        resConverted.add(IAudioManager.VALUE_AUDIOSOURCE_IPOD);
                    }
                }

                /**
                 * Remove possible duplicates from the list.
                 * Although each USB1 and USB2 audio source can be used for connection of two audio
                 * devices, only first connected device is supported.
                 * Therefore we do not consider two USB1 or two USB2 constants there as a use-case.
                 */
                audioSourceConnectedList.stream().distinct().collect(Collectors.toList());

                resConverted.addAll(convertSourceTypeToUconnectType(audioSourceConnectedList));
            } else {
                MLog.w(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_NULL_ON_GET_SOURCE_ITEMS);
                return null;
            }

            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_CONNECTED_AUDIO_SOURCES_CONVERTED_RES,
                    resConverted.toString());
        } catch (RemoteException e) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_GET_CONNECTED_SOURCES_REMOTE_EXCEPTION);
            return null;
        }

        // null is returned if no value can be acquired when calling get API
        return resConverted.isEmpty() ? null : resConverted.toArray(new String[0]);
    }

    private List<String> convertSourceTypeToUconnectType(List<Integer> mediaSrvSources) {
        List<String> res = new ArrayList<>();

        for (Integer mediaSrvSource : mediaSrvSources) {
            switch(mediaSrvSource) {
                case Constants.SourceType.BTA:
                    res.add(IAudioManager.VALUE_AUDIOSOURCE_BT);
                    break;
                case Constants.SourceType.RADIO_AM:
                    res.add(IAudioManager.VALUE_AUDIOSOURCE_AM);
                    break;
                case Constants.SourceType.RADIO_FM:
                    res.add(IAudioManager.VALUE_AUDIOSOURCE_FM);
                    break;
                case Constants.SourceType.SIRIUS_XM:
                    res.add(IAudioManager.VALUE_AUDIOSOURCE_SXM);
                    break;
                case Constants.SourceType.AUX:
                    res.add(IAudioManager.VALUE_AUDIOSOURCE_AUX);
                    break;
                case Constants.SourceType.USB1:
                case Constants.SourceType.USB2:
                    // add USB as many times as audio sources are connected
                    res.add(IAudioManager.VALUE_AUDIOSOURCE_USB1);
                    break;
                // the API of MediaService does not define IPOD as a separate source,
                // so special logic is used for multiple IPOD audio sources
                // (see getConnectedAudioSources)
                // case Constants.SourceType.IPOD:
                //     break;
                case Constants.SourceType.CP_PROJECTION:
                case Constants.SourceType.AA_PROJECTION:
                case Constants.SourceType.CL_PROJECTION:
                    // since all projection types are mapped to one Uconnect constant, duplicates
                    // should be avoided
                    if (!res.contains(IAudioManager.VALUE_AUDIOSOURCE_PROJECTION)) {
                        res.add(IAudioManager.VALUE_AUDIOSOURCE_PROJECTION);
                    }
                    break;
                case Constants.SourceType.DAB:
                    res.add(IAudioManager.VALUE_AUDIOSOURCE_DAB);
                    break;
                default:
                    break;
            }
        }

        return res;
    }

    private void fetchPlayStatus(ParcelAudioPlaybackInfo outParcel) {
        // set default value as PAUSED in case of failure
        outParcel.setAudioPlaybackStatus(IAudioManager.AudioPlaybackState.PAUSED);

        try {
            boolean isPlayStatusActive = mMediaService.getCurrentPlayStatus();

            if (isPlayStatusActive) {
                outParcel.setAudioPlaybackStatus(IAudioManager.AudioPlaybackState.PLAYING);
            }
        } catch (RemoteException e) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_FETCH_PLAYSTATUS_REMOTE_EXCEPTION);
        }
    }

    private void fetchAudioMetadata(ParcelAudioPlaybackInfo outParcel) {
        try {
            TrackInfo trackInfo = mMediaService.getCurrentTrackInfo();

            if ((trackInfo != null) && (trackInfo.getMediaMetaData() != null)) {
                MediaMetaData audioMetadata = trackInfo.getMediaMetaData();
                outParcel.setAudioMetadata(composeMetaDataInJsonFormat(audioMetadata));
            } else {
                MLog.w(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_FETCH_AUDIOMETADATA_DATA_IS_NULL);
            }
        } catch (RemoteException e) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_FETCH_AUDIOMETADATA_REMOTE_EXCEPTION);
        }
    }

    private String composeMetaDataInJsonFormat(MediaMetaData metadata) {
        JSONObject res = new JSONObject();

        try {
            res.put(META_INFO_KEY_NAME_ARTIST,
                    new JSONObject().put(META_INFO_KEY_NAME_TYPE,
                            metadata.getArtist()));

            res.put(META_INFO_KEY_NAME_ALBUM,
                    new JSONObject().put(META_INFO_KEY_NAME_TYPE,
                            metadata.getAlbumName()));

            res.put(META_INFO_KEY_NAME_TRACK_TITLE,
                    new JSONObject().put(META_INFO_KEY_NAME_TYPE,
                            metadata.getAlbumSongName()));

            res.put(META_INFO_KEY_NAME_GENRE,
                    new JSONObject().put(META_INFO_KEY_NAME_TYPE,
                            metadata.getGenre()));

            res.put(META_INFO_KEY_NAME_YEAR,
                    new JSONObject().put(META_INFO_KEY_NAME_TYPE,
                            metadata.getYear()));
        } catch (JSONException e) {
            // Add WARNING log that JSONException has occured during composing metaInfo
        }

        return res.toString();
    }


    public final class MediaListenerImpl extends IMediaListener.Stub {

        @Override
        public void notifyPlayStatus(final int playStatus) {
            mAidlAudioCallbackEventsHandler.post(() -> {
                notifyPlayStatusAsync(playStatus);
            });
        }

        private void notifyPlayStatusAsync(int playStatus) {
            IAudioManager.AudioPlaybackState newPlayStatus;

            if (playStatus == Constants.PlayStatus.PLAY) {
                newPlayStatus = IAudioManager.AudioPlaybackState.PLAYING;
            } else {
                newPlayStatus = IAudioManager.AudioPlaybackState.PAUSED;
            }

            // do not notify 2ndPartyApps if the play status has not been changed
            if (mLastNotifiedPlayStatus != newPlayStatus) {
                ParcelAudioPlaybackInfo res = new ParcelAudioPlaybackInfo();

                res.setAudioPlaybackStatus(newPlayStatus);
                if (isAdapterInitialized()) {
                    fetchAudioMetadata(res);
                }

                for (int i = mAidlAudioCallback.beginBroadcast() - 1; i >= 0; i--) {
                    try {
                        mAidlAudioCallback.getBroadcastItem(i).onAudioPlaybackStatusChange(res);
                    } catch (RemoteException e) {
                        MLog.w(FcaAudioServiceLog.FUNC_ID,
                                FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_NOTIFY_PLAYSTATUS_REMOTE_EXCEPTION);
                    }
                }
                mAidlAudioCallback.finishBroadcast();

                mLastNotifiedPlayStatus = newPlayStatus;
            }
        }

        @Override
        public void notifyConnectionStatus(final DeviceConnectionInfo deviceConnectInfo) {
            mAidlAudioCallbackEventsHandler.post(() -> {
                notifyConnectionStatusAsync(deviceConnectInfo);
            });
        }

        private void notifyConnectionStatusAsync(DeviceConnectionInfo deviceConnectInfo) {
            if (deviceConnectInfo == null) {
                MLog.w(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_NULL_ON_CONNECTION_STATUS_CHANGE);
                return;
            }

            int res = deviceConnectInfo.getSourceType();
            List<String> resConverted = new ArrayList();

            if (res == Constants.SourceType.USB1 || res == Constants.SourceType.USB2) {
                if (deviceConnectInfo.getConnectionStatus() ==
                        Constants.ConnectionStatus.CONNECTED) {
                    if (mUsbConnectedSources.containsKey(Integer.valueOf(res))) {
                        // Only one device which connected firstly can be recognized
                        // for one USB group (USB1 or USB2)
                        return;
                    }

                    mUsbConnectedSources.put(res, deviceConnectInfo.getDeviceType());
                } else {
                    mUsbConnectedSources.remove(Integer.valueOf(res));
                    if (deviceConnectInfo.getDeviceType() == Constants.DeviceType.IPOD) {
                        resConverted.add(IAudioManager.VALUE_AUDIOSOURCE_IPOD);
                    }
                }
            }

            // notify only on disconnection events
            if (deviceConnectInfo.getConnectionStatus() != Constants.ConnectionStatus.DISCONNECTED) {
                MLog.i(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_NOT_DISCONNECTED_CONN_STAT_NOTIFIED,
                        res, deviceConnectInfo.getDeviceType());
                return;
            }

            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_DISCONN_STATUS_NOTIFIED,
                    res, deviceConnectInfo.getDeviceType());

            // do not convert audio source if IPOD has been already added to the resulting array
            if (resConverted.isEmpty()) {
                resConverted.addAll(convertSourceTypeToUconnectType(
                        IntStream.of(res).boxed().collect(Collectors.toList())));
            }

            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_DISCONN_STATUS_NOTIFIED_CONVERTED,
                    resConverted.toString());

            if (resConverted.size() > 0) {
                for (int i = mAidlAudioCallback.beginBroadcast() - 1; i >= 0; i--) {
                    try {
                        mAidlAudioCallback.getBroadcastItem(i)
                                .onConnectedAudioSourcesChanged(resConverted.toArray(new String[0]));
                    } catch (RemoteException e) {
                        MLog.w(FcaAudioServiceLog.FUNC_ID,
                                FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_NOTIFY_DISCONNECTED_SOURCE_REMOTE_EXCEPTION);
                    }
                }
                mAidlAudioCallback.finishBroadcast();
            }
        }

        @Override
        public void notifySourceStateInfo(SourceStateInfo sourceStateInfo) {}

        @Override
        public void notifyTrackChange(TrackInfo trackInfo) {}

        @Override
        public void notifySeekChange(int elapsedTime, int totalDuration) {}

        @Override
        public void notifyError(int errorType) {}

        @Override
        public void notifyFavoriteChange(int[] favorites) {}

        @Override
        public void notifyDBError() {}

        @Override
        public void notifyShuffleStatus(int shuffleStatus) {}

        @Override
        public void notifyRepeatStatus(int repeatStatus) {}

        @Override
        public void notifyIndexingStatus(MediaIndexingStatus mediaIndexingStatus) {}

        @Override
        public void notifyCategoryListItems(BrowseList browseList) {}

        @Override
        public void notifyFolderListItems(BrowseList browseList) {}

        @Override
        public void notifyCurrentTrackListItems(BrowseList browseList) {}

        @Override
        public void notifyAlbumArtChange(String coverArtPath) {}

        @Override
        public void notifyServiceReady(boolean isReady) {}

        @Override
        public void notifyERestrictionStateChanged(int judgementType, int restrictionState) {}

        @Override
        public void notifyPersonalAccountChange(int updateStatus) {}

        @Override
        public void notifyBrowseCategoryListSize(int listSize) {}

        @Override
        public void notifyMuteState(int muteState) {}

        @Override
        public void notifyCameraStatus(int cameraState) {}

        @Override
        public void notifyVolumeChange(int volumeGroup, int volumeLevel) {}

        @Override
        public void notifyProjectionSourceActivated(boolean status) {}

        @Override
        public void notifyAvailSearchCandicates(String characterCandidates) {}

        @Override
        public void notifyBtNowPlayingChange() {}

        @Override
        public void notifyTopActivityChange(String topActivity) {}

        @Override
        public void notifyCurrentPlayListChanged() {}

        @Override
        public void notifyShortcutSwitchSourceType(int sourceType) {}

        @Override
        public void notifyEmergencyCallStatus(int emergencyCallStatus) {}

        @Override
        public void notifyDabPresenceChanged(boolean dabPresence) {}

        @Override
        public void notifyA2dpChange(int connectionStatus, int source) {}

        @Override
        public void notifyLoadInitialBrowseScreen() {}

        @Override
        public void isMediaHmiAlive() {}

        @Override
        public void notifyKeySenseVolumeLimitStatus(int volumeLimitStatus, int volumeLimitLevel) {}

        @Override
        public void notifyKeySenseEntertainmentMuteStatus(int muteStatus, int popupStatus) {}

        @Override
        public void notifyLanguageChange() {}

        @Override
        public void notifyAuthStateChange(boolean authState) {}

        @Override
        public void notifyAlexaPresenceChange(int alexaPresence) {}

        @Override
        public void notifyMspLogoChange(String mspLogoPath) {}

        @Override
        public void notifyControllerChanged(ControllerList controllerList) {}

        @Override
        public void notifyThumbDownState(boolean thumbDownState) {}

        @Override
        public void notifyThumbUpState(boolean thumbUpState) {}

        @Override
        public void notifyConfigurationChange() {}
    }
}
