/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters;

import android.location.Location;
import android.os.Handler;
import android.os.RemoteException;
import android.os.RemoteCallbackList;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.IAudioManager;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.callbacks.IRadioServiceCallbackStub;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFcaAudioService;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFcaIAudioCallback;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelRadioDataSystem;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabComponentInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabServiceInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utillib.adapters.ICaeAdapter;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.AospAdapter;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.AudioModeManagerAdapter;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantLock;

public class RadioServiceAdapter implements ICaeAdapter<IRadioServiceInterface> {

    private static final String EMPTY_STRING =                      "";
    private static final String META_INFO_KEY_NAME_TYPE =           "type";
    private static final String META_INFO_KEY_NAME_ARTIST =         "artist";
    private static final String META_INFO_KEY_NAME_ALBUM =          "album";
    private static final String META_INFO_KEY_NAME_TRACK_TITLE =    "track_title";
    private static final String META_INFO_KEY_NAME_GENRE =          "genre";
    // Arguments must be passed in the following order: "ServiceLabel - ComponentLabel".
    private static final String DAB_SCIDS_TYPE_SECONDARY_FORMAT =   "%s - %s";

    private IRadioServiceInterface mRadioService = null;
    private RemoteCallbackList<IFcaIAudioCallback> mIFcaIAudioCallback =
            new RemoteCallbackList<>();
    private Handler mAidlAudioCallbackEventsHandler = null;

    private final IRadioServiceCallbackStub mRadioSrvCallback = new RadioServiceCallbackImpl();

    /**
     * The Tuner must not be allowed to chatter notifications, so, only one notification
     * can be transferred to 2ndParty apps within 2 seconds.
     * The rest of the notifications are restrained.
     */
    private final long RADIO_STATION_CHANGE_NOTIFICATION_TIMEOUT_MS = 2000;
    private final ReentrantLock mOnCurrenRsChangeLock = new ReentrantLock();
    private static ScheduledExecutorService sOnCurrenRsChangeThreadPool = null;
    private final AtomicBoolean mOnCurrenRsChangeTimeoutActive = new AtomicBoolean(false);

    private final static RadioServiceAdapter INSTANCE = new RadioServiceAdapter();

    private RadioServiceAdapter() {}

    public static RadioServiceAdapter getInstance() {
        return INSTANCE;
    }

    public void initializeCallback(@NonNull RemoteCallbackList<IFcaIAudioCallback> fcaRemoteCbList,
            @NonNull Handler audioCallbackEventsHandler) {
        mIFcaIAudioCallback = fcaRemoteCbList;
        mAidlAudioCallbackEventsHandler = audioCallbackEventsHandler;
    }

    @Override
    public boolean initializeConnection(@Nullable IRadioServiceInterface binder) {
        if (isAdapterInitialized()) {
            terminateConnection();
        }
        mRadioService = binder;
        boolean result = false;
        try {
            mRadioService.addTunerCallback(mRadioSrvCallback);
            result = true;
        } catch (RemoteException e) {
            MLog.e(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_ADD_TUNER_CB_REMOTE_EXCEPTION);
        }
        sOnCurrenRsChangeThreadPool = Executors.newSingleThreadScheduledExecutor();

        return result;
    }

    @Override
    public boolean terminateConnection() {
        if (isAdapterInitialized()) {
            try {
                mRadioService.removeTunerCallback(mRadioSrvCallback);
            } catch (RemoteException e) {
                MLog.w(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_REMOVE_TUNER_CB_REMOTE_EXCEPTION);
            } finally {
                mRadioService = null;
            }
            mOnCurrenRsChangeTimeoutActive.set(false);
            sOnCurrenRsChangeThreadPool.shutdown();
            sOnCurrenRsChangeThreadPool = null;
        }

        return true;
    }

    @Override
    public boolean isAdapterInitialized() {
        return mRadioService != null && mAidlAudioCallbackEventsHandler != null
                && sOnCurrenRsChangeThreadPool != null;
    }

    public ParcelRadioDataSystem getCurrentRadioDataStation(@NonNull String currentAudioSource) {
        ParcelRadioDataSystem radioDataParcel = null;

        if (!isAdapterInitialized()) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_RADIO_SERVICE_ADAPTER_IS_NOT_INITIALIZED);
            return radioDataParcel;
        }

        StationInfo stationInfo = null;
        MetaInfo metaInfo = null;

        try {
            stationInfo = mRadioService.getCurrentStationInfo();
            metaInfo = mRadioService.getCurrentMetaData();
        } catch (RemoteException e) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_GET_CURRENT_RDS_REMOTE_EXCEPTION);
        }

        if (stationInfo == null) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_FETCHED_STATION_INFO_IS_NULL);
        } else if (metaInfo == null) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_FETCHED_META_INFO_IS_NULL);
        } else {
            radioDataParcel = fetchTunerData(stationInfo, metaInfo, currentAudioSource);

            if (radioDataParcel != null) {
                radioDataParcel = fetchAospData(radioDataParcel);
                logRdsInfo(radioDataParcel);
            }
        }

        return radioDataParcel;
    }

    @NonNull
    private ParcelRadioDataSystem fetchAospData(@NonNull ParcelRadioDataSystem inputRds) {
        long currentEpochTime = AospAdapter.getInstance().getCurrentUnixTime();
        inputRds.setRequestTime(currentEpochTime);

        inputRds.setTimezone(AospAdapter.getInstance().getCurrentTimezone());

        Location currentLocation =
                AospAdapter.getInstance().getCurrentLocation(currentEpochTime);
        if (currentLocation != null) {
            inputRds.setGPSLatitude(currentLocation.getLatitude());
            inputRds.setGPSLongitude(currentLocation.getLongitude());
        } else {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_LOCATION_FIX_IS_NOT_DETERMINED_ON_RDS_REQUEST);
        }

        return inputRds;
    }

    private ParcelRadioDataSystem fetchTunerData(@NonNull StationInfo stationInfo,
            @NonNull MetaInfo metaInfo, @NonNull String currentAudioSource) {
        ParcelRadioDataSystem radioDataParcel = null;

        if (!isAudioSourceConsistent(stationInfo, currentAudioSource)) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_RDS_IS_NOT_CONSISTENT_WITH_CURRENT_AUDIO_SOURCE);
        } else if (!isStationInfoAvailable(stationInfo)) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_RDS_IS_NOT_AVAILABLE_BY_RECEPTION_STATUS);
        } else {
            radioDataParcel = new ParcelRadioDataSystem();
            radioDataParcel.setRadioID(
                    fetchRadioIdByAudioSource(stationInfo, currentAudioSource));
            radioDataParcel.setProgramID(
                    fetchProgramIdByAudioSource(stationInfo, currentAudioSource));
            radioDataParcel.setAudioMetadata(
                    fetchMetaDataByAudioSource(metaInfo, currentAudioSource));
        }

        return radioDataParcel;
    }

    private String fetchRadioIdByAudioSource(@NonNull StationInfo stationInfo,
            @NonNull String currentAudioSource) {
        String radioId = EMPTY_STRING;

        switch (currentAudioSource) {
            case IAudioManager.VALUE_AUDIOSOURCE_AM:
                radioId = String.valueOf(stationInfo.getFrequency());
                break;
            case IAudioManager.VALUE_AUDIOSOURCE_FM:
                radioId = stationInfo.getStationName();
                break;
            case IAudioManager.VALUE_AUDIOSOURCE_DAB:
                radioId = fetchRadioIdByDabScidsType(stationInfo);
                break;
        }

        return radioId;
    }

    private String fetchRadioIdByDabScidsType(@NonNull StationInfo stationInfo) {
        String radioId = EMPTY_STRING;
        DabComponentInfo dabCmpInfo = stationInfo.getDabComponentInfo();
        DabServiceInfo dabSrvInfo = stationInfo.getDabServiceInfo();

        if (dabCmpInfo == null) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_DAB_CMP_IS_NULL);
        } else if (dabSrvInfo == null) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_DAB_SRV_IS_NULL);
        } else {
            int scidsType = dabCmpInfo.getSCIdSType();

            switch (scidsType) {
                case RadioConstants.dabStationComponentType.DAB_SCIDS_TYPE_PRIMARY:
                case RadioConstants.dabStationComponentType.DAB_SCIDS_TYPE_PRIMARYWITHSECONDARY:
                    radioId = dabSrvInfo.getLabel();
                    break;
                // everything else is considered as DAB_SCIDS_TYPE_SECONDARY_XX
                default:
                    radioId = String.format(DAB_SCIDS_TYPE_SECONDARY_FORMAT,
                            dabSrvInfo.getLabel(), dabCmpInfo.getLabel());
            }
        }

        return radioId;
    }

    @NonNull
    private String fetchProgramIdByAudioSource(@NonNull StationInfo stationInfo,
            @NonNull String currentAudioSource) {
        String programId = EMPTY_STRING;

        switch (currentAudioSource) {
            case IAudioManager.VALUE_AUDIOSOURCE_AM:
                programId = String.valueOf(stationInfo.getFrequency());
                break;
            case IAudioManager.VALUE_AUDIOSOURCE_FM:
            case IAudioManager.VALUE_AUDIOSOURCE_DAB:
                programId = String.valueOf(stationInfo.getBroadcastId());
                break;
        }

        return programId;
    }

    private String fetchMetaDataByAudioSource(@NonNull MetaInfo metaInfo,
            @NonNull String currentAudioSource) {
        JSONObject res = new JSONObject();

        String artist = EMPTY_STRING;
        String album = EMPTY_STRING;
        String title = EMPTY_STRING;
        String genre = EMPTY_STRING;

        switch (currentAudioSource) {
            case IAudioManager.VALUE_AUDIOSOURCE_FM:
            case IAudioManager.VALUE_AUDIOSOURCE_DAB:
                artist = metaInfo.getArtist();
                album = metaInfo.getAlbum();
                title = metaInfo.getTitle();
                genre = metaInfo.getGenre();
                break;
            // for everything else including VALUE_AUDIOSOURCE_AM, metadata is empty
        }

        try {
            res.put(META_INFO_KEY_NAME_ARTIST,
                    new JSONObject().put(META_INFO_KEY_NAME_TYPE, artist));

            res.put(META_INFO_KEY_NAME_ALBUM,
                    new JSONObject().put(META_INFO_KEY_NAME_TYPE, album));

            res.put(META_INFO_KEY_NAME_TRACK_TITLE,
                    new JSONObject().put(META_INFO_KEY_NAME_TYPE, title));

            res.put(META_INFO_KEY_NAME_GENRE,
                    new JSONObject().put(META_INFO_KEY_NAME_TYPE, genre));
        } catch (JSONException e) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_FETCH_AUDIO_METADATA_JSON_EXC);
        }

        return res.toString();
    }

    // Determines whether the received RDS info consistent with the current audio source
    private boolean isAudioSourceConsistent(@NonNull StationInfo stationInfo,
            String currentAudioSource) {
        boolean res = false;
        int bandMode = stationInfo.getBandMode();

        switch (currentAudioSource) {
            case IAudioManager.VALUE_AUDIOSOURCE_AM:
                res = (bandMode == RadioConstants.Band.BAND_AM);
                break;
            case IAudioManager.VALUE_AUDIOSOURCE_FM:
                res = (bandMode == RadioConstants.Band.BAND_FM);
                break;
            case IAudioManager.VALUE_AUDIOSOURCE_DAB:
                res = (bandMode == RadioConstants.Band.BAND_DAB);
                break;
        }

        return res;
    }

    // Determines the availability status of the RDS info according to the reception status
    private boolean isStationInfoAvailable(@NonNull StationInfo stationInfo) {
        return stationInfo.getReception() != RadioConstants.Reception.RECEPTION_LOSS_LONG;
    }

    private void logRdsInfo(@NonNull ParcelRadioDataSystem rds) {
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_RESULTING_RDS_OBJECT,
                rds.toString());
    }

    public final class RadioServiceCallbackImpl extends IRadioServiceCallbackStub {
        private void onRadioDataSystemChangedAsync(ParcelRadioDataSystem newRdsParcel) {
            for (int i = mIFcaIAudioCallback.beginBroadcast() - 1; i >= 0; i--) {
                try {
                    mIFcaIAudioCallback.getBroadcastItem(i).onRadioDataStationChange(newRdsParcel);
                } catch (RemoteException e) {
                    MLog.w(FcaAudioServiceLog.FUNC_ID,
                            FcaAudioServiceLog.LOG_ID_BROADCAST_RDS_UPDATE_REMOTE_EXCEPTION);
                }
            }
            mIFcaIAudioCallback.finishBroadcast();
        }

        private void processRadioDataSystemUpdate(final StationInfo stationInfo) {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_RDS_UPDATE_NOTIFIED_BY_RADIO_SRV);

            MetaInfo metaInfo = null;
            String currentAudioSource = null;

            try {
                metaInfo = mRadioService.getCurrentMetaData();
                currentAudioSource =
                        AudioModeManagerAdapter.getInstance().getCurrentConnectedAudioSource();
            } catch (RemoteException e) {
                MLog.w(FcaAudioServiceLog.FUNC_ID,
                            FcaAudioServiceLog.LOG_ID_NOTIFY_CURRENT_RDS_REMOTE_EXCEPTION);
            }

            if (metaInfo == null) {
                MLog.w(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_FETCHED_ON_NOTIFY_META_INFO_IS_NULL);
            } else if (currentAudioSource == null) {
                MLog.w(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_FETCHED_ON_NOTIFY_CURRENT_AUDIO_SOURCE_IS_NULL);
            } else {
                // null is returned if the consistency check or the reception state check fails.
                ParcelRadioDataSystem rdsWithTunerData = fetchTunerData(stationInfo,
                        metaInfo, currentAudioSource);

                if (rdsWithTunerData != null) {
                    final ParcelRadioDataSystem rdsComplete = fetchAospData(rdsWithTunerData);
                    logRdsInfo(rdsComplete);

                    mAidlAudioCallbackEventsHandler.post(() ->
                            onRadioDataSystemChangedAsync(rdsComplete));
                }

                // disable all notifications for RADIO_STATION_CHANGE_NOTIFICATION_TIMEOUT_MS
                if (sOnCurrenRsChangeThreadPool != null &&
                        !sOnCurrenRsChangeThreadPool.isShutdown() ) {
                    mOnCurrenRsChangeTimeoutActive.set(true);
                    sOnCurrenRsChangeThreadPool.schedule(mNotificationResetRunnable,
                            RADIO_STATION_CHANGE_NOTIFICATION_TIMEOUT_MS, TimeUnit.MILLISECONDS);
                }
            }
        }

        private void acceptRadioDataSystemUpdate(final StationInfo stationInfo) {
            mOnCurrenRsChangeLock.lock();

            try {
                if (mOnCurrenRsChangeTimeoutActive.get()) {
                    MLog.d(FcaAudioServiceLog.FUNC_ID,
                            FcaAudioServiceLog.LOG_ID_RDS_NOTIFICATION_IS_RESTRAINED_DUE_TO_TIMEOUT);
                } else if (stationInfo == null) {
                    MLog.w(FcaAudioServiceLog.FUNC_ID,
                            FcaAudioServiceLog.LOG_ID_NOTIFIED_STATION_INFO_IS_NULL);
                } else {
                    processRadioDataSystemUpdate(stationInfo);
                }
            } finally {
                mOnCurrenRsChangeLock.unlock();
            }
        }

        @Override
        public void onCurrentStationChanged(StationInfo stationInfo) {
            acceptRadioDataSystemUpdate(stationInfo);
        }

        @Override
        public void onWaveBandChanged(StationInfo stationInfo) {
            acceptRadioDataSystemUpdate(stationInfo);
        }

        @Override
        public void onSeekComplete(int result, StationInfo stationInfo) {
            acceptRadioDataSystemUpdate(stationInfo);
        }

        @Override
        public void onTuneComplete(StationInfo stationInfo) {
            acceptRadioDataSystemUpdate(stationInfo);
        }

        @Override
        public void onTuneScanComplete(int result, StationInfo stationInfo) {
            acceptRadioDataSystemUpdate(stationInfo);
        }

        @Override
        public void onTuneScanContinue(StationInfo stationInfo) {
            acceptRadioDataSystemUpdate(stationInfo);
        }
    }

    private final Runnable mNotificationResetRunnable = () -> {
        MLog.d(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_RDS_TIMEOUT_EXPIRED);
        mOnCurrenRsChangeTimeoutActive.set(false);
    };
}
