/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters;

import android.content.Intent;
import android.content.ServiceConnection;
import android.location.Location;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.IAudioManager;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioService;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.callbacks.ISiriusXMServiceCallbackStub;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFcaIAudioCallback;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelRadioDataSystem;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.utillib.adapters.ICaeAdapter;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class SiriusXMServiceAdapter implements ICaeAdapter<ISiriusxmServiceInterface> {

    private RemoteCallbackList<IFcaIAudioCallback> mIFcaIAudioCallback =
            new RemoteCallbackList<>();

    private ISiriusxmServiceInterface mSiriusXMService = null;
    private final ISiriusxmServiceCallback mSiriusXMServiceCallback =
            new SiriusXMServiceCallbackImpl();

    private static final String EMPTY_STRING                    = "";
    private static final String META_INFO_KEY_NAME_TYPE         = "type";
    private static final String META_INFO_KEY_NAME_ARTIST       = "artist";
    private static final String META_INFO_KEY_NAME_ALBUM        = "album";
    private static final String META_INFO_KEY_NAME_TRACK_TITLE  = "track_title";
    private static final String META_INFO_KEY_NAME_GENRE        = "genre";

    private Handler mAidlAudioCallbackEventsHandler = null;

    /**
     * The Tuner must not be allowed to chatter notifications, so, only one notification
     * can be transferred to 2ndParty apps within 2 seconds.
     * The rest of the notifications are restrained.
     */
    private final long RADIO_STATION_CHANGE_NOTIFICATION_TIMEOUT_MS = 2000;
    private static ScheduledExecutorService sRadioStationDataChangeThreadPool = null;
    private final AtomicBoolean mRadioStationDataChangeTimeoutActive = new AtomicBoolean(false);

    private final static SiriusXMServiceAdapter INSTANCE = new SiriusXMServiceAdapter();

    private SiriusXMServiceAdapter() {}

    public static SiriusXMServiceAdapter getInstance() {
        return INSTANCE;
    }

    public void initializeCallback(RemoteCallbackList<IFcaIAudioCallback> fcaRemoteCbList,
            Handler audioCallbackEventsHandler) {
        mIFcaIAudioCallback = fcaRemoteCbList;
        mAidlAudioCallbackEventsHandler = audioCallbackEventsHandler;
    }

    @Override
    public boolean initializeConnection(ISiriusxmServiceInterface binder) {
        if (isAdapterInitialized()) {
            terminateConnection();
        }
        mSiriusXMService = binder;
        boolean result = false;
        /**
         * We do not perform null-check there because if binder is null, onNullBinding
         * is called in AudioService and method initialize() is never called.
         */
        try {
            mSiriusXMService.addTunerCallback(mSiriusXMServiceCallback);
            result = true;
        } catch (RemoteException e) {
            MLog.e(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_ADD_TUNER_CB_REMOTE_EXCEPTION_SXM);
        }

        sRadioStationDataChangeThreadPool = Executors.newSingleThreadScheduledExecutor();
        return result;
    }

    @Override
    public boolean terminateConnection() {
        if (isAdapterInitialized()) {
            try {
                mSiriusXMService.removeTunerCallback(mSiriusXMServiceCallback);
            } catch (RemoteException e) {
                MLog.w(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_REMOVE_TUNER_CB_REMOTE_EXCEPTION_SXM);
            } finally {
                mSiriusXMService = null;
            }
            mRadioStationDataChangeTimeoutActive.set(false);
            sRadioStationDataChangeThreadPool.shutdown();
            sRadioStationDataChangeThreadPool = null;
        }
        return true;
    }

    @Override
    public boolean isAdapterInitialized() {
        return mSiriusXMService != null && mAidlAudioCallbackEventsHandler != null &&
                sRadioStationDataChangeThreadPool != null;
    }

    @Nullable
    public ParcelRadioDataSystem getCurrentRadioDataStation() {
        ParcelRadioDataSystem parcelRDS = null;

        // null is returned if no value can be acquired when calling Get API
        // (service is not connected)
        if (isAdapterInitialized()) {
            parcelRDS = fetchRDSInfo(getChannelInfoFromSXM(), getMetadataInfoFromSXM());
        } else {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_SIRIUSXM_SERVICE_BINDER_IS_NULL);
        }

        return parcelRDS;
    }

    @Nullable
    private ChannelInfo getChannelInfoFromSXM() {
        /**
         * It is under checking about how to get ChannelNumber to Tuner team.
         * As for now, tentative solution is provided below.
         */
        ChannelInfo chInfo = null;

        try {
            chInfo = mSiriusXMService.getCurrentChannelInfo();
            if (chInfo == null) {
                chInfo = mSiriusXMService.getChannelInfoForDirectTune();
            }
        } catch (RemoteException e) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_FETCHED_CHANNEL_INFO_REMOTE_EXC_SXM);
        }

        return chInfo;
    }

    @Nullable
    private MetadataInfo getMetadataInfoFromSXM() {
        MetadataInfo mdInfo = null;

        try {
            mdInfo = mSiriusXMService.getCurrentMetaData();
        } catch (RemoteException e) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_FETCHED_META_INFO_REMOTE_EXC_SXM);
        }

        return mdInfo;
    }

    @Nullable
    private ParcelRadioDataSystem fetchRDSInfo(ChannelInfo chInfo, MetadataInfo mdInfo) {
        ParcelRadioDataSystem parcelRDS = null;

        if (chInfo == null) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_FETCHED_CHANNEL_INFO_IS_NULL_SXM);
        } else if (mdInfo == null) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_FETCHED_META_INFO_IS_NULL_SXM);
        } else if (isRDSAvailable()) {
            parcelRDS = new ParcelRadioDataSystem();

            parcelRDS.setRadioID(
                    fetchRadioIDforSXM(chInfo));
            parcelRDS.setProgramID(
                    fetchProgramIDforSXM(chInfo));
            parcelRDS.setAudioMetadata(
                    fetchAudioMetaDataforSXM(mdInfo));

            // other fields of parcelRDS is set with data from AOSP
            fetchAospData(parcelRDS);

            logRdsInfo(parcelRDS);
        }

        return  parcelRDS;
    }

    private void fetchAospData(@NonNull ParcelRadioDataSystem inputRds) {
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
    }

    private String fetchRadioIDforSXM(@NonNull ChannelInfo chInfo) {
        return chInfo.getDisplayChannelName();
    }

    private String fetchProgramIDforSXM(@NonNull ChannelInfo chInfo) {
        return String.valueOf(chInfo.getChannelNumber());
    }

    private String fetchAudioMetaDataforSXM(@NonNull MetadataInfo mdInfo) {
        JSONObject res = new JSONObject();
        String artist = mdInfo.getArtistName();
        String album = EMPTY_STRING;
        String title = mdInfo.getTrackName();
        String genre = EMPTY_STRING;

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

    private boolean isRDSAvailable() {
        boolean signalAvailability = false;

        try {
            signalAvailability = mSiriusXMService.getCurrentSignalAvailability();
        } catch (RemoteException e) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_GET_SIG_AVAILABILITY_REMOTE_EXC_SXM);
        }

        if (!signalAvailability) {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_GET_RDS_NOT_AVAILABLE_SXM);
        }

        return signalAvailability;
    }

    private void resetTimeout() {
        if (sRadioStationDataChangeThreadPool != null
                && !sRadioStationDataChangeThreadPool.isShutdown()) {
            mRadioStationDataChangeTimeoutActive.set(true);
            sRadioStationDataChangeThreadPool.schedule(mNotificationResetRunnable,
                    RADIO_STATION_CHANGE_NOTIFICATION_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        }
    }

    private void logRdsInfo(@NonNull ParcelRadioDataSystem rds) {
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_RESULTING_RDS_OBJECT,
                rds.toString());
    }

    public final class SiriusXMServiceCallbackImpl extends ISiriusXMServiceCallbackStub {
        @Override
        public void onNotifyChannelChange(ChannelInfo channelInfo) {
            mAidlAudioCallbackEventsHandler.post(() -> {
                onNotifyChannelChangeAsync(channelInfo);
            });
        }

        private void onNotifyChannelChangeAsync(ChannelInfo channelInfo) {
            if (!mRadioStationDataChangeTimeoutActive.get()
                    && isAudioSourceConsistentSXM()) {

                // signal availability check is performed in the scope of fetchRDSInfo()
                ParcelRadioDataSystem parcelRDS =
                        fetchRDSInfo(channelInfo, getMetadataInfoFromSXM());

                if (parcelRDS != null) {
                    broadcastNewParcelRDS(parcelRDS);
                    resetTimeout();
                }
            } else {
                MLog.d(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_RDS_NOTIFICATION_IS_RESTRAINED_DUE_TO_TIMEOUT);
            }
        }

        private boolean isAudioSourceConsistentSXM() {
            boolean result = false;
            String currentAudioSource =
                    AudioModeManagerAdapter.getInstance().getCurrentConnectedAudioSource();

            if (currentAudioSource != null &&
                    currentAudioSource.equals(IAudioManager.VALUE_AUDIOSOURCE_SXM)) {
                result = true;
            } else {
                MLog.w(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_GET_AUDIO_SRC_INONSISTENT_SXM);
            }

            return result;
        }

        private void broadcastNewParcelRDS(@NonNull ParcelRadioDataSystem parcelRDS) {
            for (int i = mIFcaIAudioCallback.beginBroadcast() - 1; i >= 0; i--) {
                try {
                    mIFcaIAudioCallback.getBroadcastItem(i).onRadioDataStationChange(parcelRDS);
                } catch (RemoteException e) {
                    MLog.w(FcaAudioServiceLog.FUNC_ID,
                            FcaAudioServiceLog.LOG_ID_BROADCAST_RDS_UPDATE_REMOTE_EXCEPTION);
                }
            }
            mIFcaIAudioCallback.finishBroadcast();
        }
    }

    private final Runnable mNotificationResetRunnable  = () -> {
        mRadioStationDataChangeTimeoutActive.set(false);
        MLog.d(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_RDS_TIMEOUT_EXPIRED);
    };
}
