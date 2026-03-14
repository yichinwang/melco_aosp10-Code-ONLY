// Copyright 2014 Google Inc. All Rights Reserved.

package com.mitsubishielectric.ahu.appservice.smartprojection.aap.sink;

import java.util.ArrayList;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.content.Context;

import com.google.android.projection.proto.Protos.NavigationCurrentPosition;
import com.google.android.projection.proto.Protos.NavigationNextTurnEvent;
import com.google.android.projection.proto.Protos.NavigationState;
import com.google.android.projection.proto.Protos.NavigationStatus.NavigationStatusEnum;
import com.google.android.projection.proto.Protos.PhoneStatus.Call;
import com.google.android.projection.protocol.MediaPlaybackStatus.MediaPlaybackStatusListener;
import com.google.android.projection.protocol.NavigationStatus.NavigationStatusListener;
import com.google.android.projection.protocol.PhoneStatus.PhoneStatusListener;

import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaMetadata;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionPhoneStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.SubDisplayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;

/**
 * Callbacks called by protocol endpoints to update instrument panel information in debug panel.
 */
public class InstrumentClusterListener
        implements NavigationStatusListener, MediaPlaybackStatusListener,
                PhoneStatusListener {
    private static final String TAG
        = InstrumentClusterListener.class.getSimpleName();
    public static final String PHONE_STATUS_STRING = "Phone Status String";
    public static final String PHONE_STATUS_PHOTO = "Phone Status Photo";
    /** No media is currently being played. */
    public static final int STOPPED = 1;
    /** Media is currently playing. */
    public static final int PLAYING = 2;
    /** Media is paused. */
    public static final int PAUSED = 3;
    /** array's size. */
    private static final int ARRAYSIZE = 5;

    /** Unknown state.  This used in highly unlikely scenario when unable to
     *  determine the state of the phone call on the MD side. */
    public static final int AA_PHONE_UNKNOWN = 0;
    public static final int PHONE_UNKNOWN = -1;

    /** Currently in a call. */
    public static final int AA_PHONE_IN_CALL = 1;
    public static final int PHONE_IN_CALL = 0;

    /** Call is on hold. */
    public static final int AA_PHONE_ON_HOLD = 2;
    public static final int PHONE_ON_HOLD = 1;

    /** No on going calls. */
    public static final int AA_PHONE_INACTIVE = 3;
    public static final int PHONE_INACTIVE = 2;

    /** Call is incoming. */
    public static final int AA_PHONE_INCOMING = 4;
    public static final int PHONE_INCOMING = 3;

    /** Call is conferenced. */
    public static final int AA_PHONE_CONFERENCED = 5;
    public static final int PHONE_CONFERENCED = 4;

    /** Call is muted. */
    public static final int AA_PHONE_MUTED = 6;
    public static final int PHONE_MUTED = 5;

    //InfoCode.
    private static final int CLEARNAVIGATION = 0;
    private static final int NAVIGATION = 1;
    private static final int LANEGUIDANCEINFO = 2;

    private static Context mContext;

    private static InstrumentClusterListener mInstrumentClusterListener;
    private NavigationStatusEnum mNaviStatus;
    private ProjectionMediaMetadata mMediaMetadata;
    private SubDisplayManager mSubDisplayManager;
    private int mPlayState = DeviceMirrorConst.MusicStatus
                .MUSIC_STATUS_NOT_START.ordinal();

    private SentAaTbtInfoListener mSentAaTbtInfoListener;
    private boolean mIsNaviActive = false;
    private Object mLock = new Object();


    /**
     * Singleton function.
     * @return InstrumentClusterListener.
     */
    public static synchronized InstrumentClusterListener getInstance(
        SubDisplayManager subDisplayManager) {
        if (mInstrumentClusterListener == null) {
            mInstrumentClusterListener = new InstrumentClusterListener(subDisplayManager);
        }
        return mInstrumentClusterListener;
    }

    private InstrumentClusterListener(SubDisplayManager subDisplayManager) {
        this.mSubDisplayManager = subDisplayManager;
    }

    @Override
    public void onStatus(int status) {
        LogUtil.verbose(TAG,"Skip navi onStatus :" + status);
        mNaviStatus = NavigationStatusEnum.valueOf(status);

        /*
        if (status == NavigationStatusEnum.ACTIVE.getNumber()) {
            mIsNaviActive = true;
            TransformTbtInfo.getInstance(mContext).setInfoCode(NAVIGATION);
        } else {
            TransformTbtInfo.getInstance(mContext).setInfoCode(CLEARNAVIGATION);
            clearNavigation();
        }

        if (mSubDisplayManager != null) {
            mSubDisplayManager.updateNaviStatus(mNaviStatus.ordinal());
        }
        */
    }

    @Override
    public void onNextTurn(String road, int turnSide, int event, byte[] image, int turnAngle,
            int turnNumber) {
        LogUtil.info(TAG, "Skip onNextTurn  turnSide: " + turnSide + " event: " + event
                                + " turnAngle: " + turnAngle + " turnNumber: " + turnNumber);
        LogUtil.info(TAG, "Skip onNextTurn  road: " + road);

        /*
        int[] nextTurnInfo = new int[ARRAYSIZE - 1];
        int index = 0;
        nextTurnInfo[index++] = turnSide;
        nextTurnInfo[index++] = event;
        nextTurnInfo[index++] = turnAngle;
        nextTurnInfo[index++] = turnNumber;

        TransformTbtInfo.getInstance(mContext).trasformOfNextTurn(road, image, nextTurnInfo);

        int[] turnByTurnInformation = new int[ARRAYSIZE];
        index = 0;
        turnByTurnInformation[index++] = TransformTbtInfo.getInstance(mContext).getPicgramId();
        turnByTurnInformation[index++] = TransformTbtInfo.getInstance(mContext).getDistance();
        turnByTurnInformation[index++] = TransformTbtInfo.getInstance(mContext).getUnit();
        turnByTurnInformation[index++] = TransformTbtInfo.getInstance(mContext).getResolution();
        turnByTurnInformation[index++] = TransformTbtInfo.getInstance(mContext).getLastAnnouncement();

        if (mSentAaTbtInfoListener != null) {
            mSentAaTbtInfoListener.sentAaTbtInfo(TransformTbtInfo.getInstance(mContext).getInfoCode(),
                            TransformTbtInfo.getInstance(mContext).getTextInformation(), turnByTurnInformation);
        }
        */
    }

    @Override
    public void onNextTurnDistance(int distanceMeters,
                                   int timeSeconds, int displayDistanceE3, int displayDistanceUnit) {
        LogUtil.info(TAG, "Skip onNextTurnDistance  displayDistanceE3: "
                + displayDistanceE3 + "displayDistanceUnit" + displayDistanceUnit);

        /*
        TransformTbtInfo.getInstance(mContext).transformOfNextTurnDistance(distanceMeters, timeSeconds,
                                            displayDistanceE3, displayDistanceUnit);

        int[] turnByTurnInformation = new int[ARRAYSIZE];
        int index = 0;
        turnByTurnInformation[index++] = TransformTbtInfo.getInstance(mContext).getPicgramId();
        turnByTurnInformation[index++] = TransformTbtInfo.getInstance(mContext).getDistance();
        turnByTurnInformation[index++] = TransformTbtInfo.getInstance(mContext).getUnit();
        turnByTurnInformation[index++] = TransformTbtInfo.getInstance(mContext).getResolution();
        turnByTurnInformation[index++] = TransformTbtInfo.getInstance(mContext).getLastAnnouncement();

        if (mSentAaTbtInfoListener != null) {
            mSentAaTbtInfoListener.sentAaTbtInfo(TransformTbtInfo.getInstance(mContext).getInfoCode(),
                        TransformTbtInfo.getInstance(mContext).getTextInformation(), turnByTurnInformation);
        }
        */
    }

    @Override
    public void onNavigationState(NavigationState navigationState) {
        LogUtil.info(TAG, "Not supported operations.");
    }

    @Override
    public void onNavigationCurrentPosition(NavigationCurrentPosition navigationCurrentPosition) {
        LogUtil.info(TAG, "Not supported operations.");
    }

    @Override
    public void onMediaStatus(int state, String source, int playbackSeconds,
            boolean shuffle, boolean repeat, boolean repeatOne) {
        // LogUtil.verbose(TAG,"onMediaStatus state :" + state
        //     + " source: " + source + " playbackSeconds: "
        //     + playbackSeconds + " shuffle: " + shuffle
        //     + " repeat: " + repeat + " repeatOne: " + repeatOne);
        new Thread() {
            public void run() {
                synchronized (mLock) {
                    ProjectionMediaStatus mediaStatus = new ProjectionMediaStatus();
                    mediaStatus.setState(state);
                    mediaStatus.setSource(source);
                    mediaStatus.setPlaybackSeconds(playbackSeconds);
                    mediaStatus.setShuffle(shuffle);
                    mediaStatus.setRepeat(repeat);
                    mediaStatus.setRepeatOne(repeatOne);
                    if (mSubDisplayManager != null) {
                        mSubDisplayManager.updateMediaStatus(mediaStatus);
                        mSubDisplayManager.notifyMediaProgressChange(playbackSeconds);
                    }
                    if (state == PLAYING) {
                        mPlayState = DeviceMirrorConst.MusicStatus
                            .MUSIC_STATUS_PLAYING.ordinal();
                    } else if (state == PAUSED) {
                        mPlayState = DeviceMirrorConst.MusicStatus
                            .MUSIC_STATUS_PAUSED.ordinal();
                    } else if (state == STOPPED) {
                        mPlayState = DeviceMirrorConst.MusicStatus
                            .MUSIC_STATUS_NOT_START.ordinal();
                    }
                }
            }
        }.start();
    }

    @Override
    public void onMediaMetadata(String song, String album,
            String artist, byte[] albumArt, String playlist, int durationSeconds, int ratings) {
        LogUtil.verbose(TAG,"onMediaMetadata song :" + song + " duration: " + durationSeconds);
        new Thread() {
            public void run() {
                synchronized (mLock) {
                    mMediaMetadata = new ProjectionMediaMetadata();
                    mMediaMetadata.setSong(song);
                    mMediaMetadata.setAlbum(album);
                    mMediaMetadata.setArtist(artist);
                    mMediaMetadata.setAlbumArt(albumArt);
                    mMediaMetadata.setArtworkPath(null);
                    mMediaMetadata.setPlaylist(playlist);
                    mMediaMetadata.setDurationSeconds(durationSeconds);
                    mMediaMetadata.setRatings(ratings);
                    if (mSubDisplayManager != null) {
                        mSubDisplayManager.notifyMediaMetadataChange(mMediaMetadata);
                    }
                }
            }
        }.start();
    }

    @Override
    public void onPhoneStatus(Call[] calls, int signalStrength) {
        LogUtil.verbose(TAG,"onPhoneStatus calls length :" + calls.length);
        ArrayList<ProjectionPhoneStatus> phoneStatusList
            = new ArrayList<ProjectionPhoneStatus>();
        for (Call call : calls) {
            ProjectionPhoneStatus aapPhoneStatus = new ProjectionPhoneStatus();
            if (call.hasCallerNumber()) {
                aapPhoneStatus.setCallerNumber(call.getCallerNumber());
            } else {
                aapPhoneStatus.setCallerNumber("");
            }
            if (call.hasCallerId()) {
                aapPhoneStatus.setCallerId(call.getCallerId());
            } else {
                aapPhoneStatus.setCallerId("");
            }
            if (call.hasCallerNumberType()) {
                aapPhoneStatus.setCallerNumberType(call.getCallerNumberType());
            } else {
                aapPhoneStatus.setCallerNumberType("");
            }
            LogUtil.info(TAG, "onPhoneStatus, CallDurationSeconds = "
                + call.getCallDurationSeconds());
            aapPhoneStatus.setPhoneState(convertAaPhoneState(call.getPhoneState().ordinal()));
            aapPhoneStatus.setCallerDurationSeconds(call.getCallDurationSeconds());
            if (calls.length > 0 && call.hasCallerThumbnail()) {
                aapPhoneStatus.setCallerThumbnail(calls[0]
                    .getCallerThumbnail().toByteArray());
            }
            phoneStatusList.add(aapPhoneStatus);
        }
        if (mSubDisplayManager != null) {
            mSubDisplayManager.updatePhoneStatus(phoneStatusList);
        }
    }

    /**
     * Get Media Metadata.
     * @return mMediaMetadata.
     */
    public ProjectionMediaMetadata getAapMediaMetadata() {
        return mMediaMetadata;
    }

    /**
     * Get Media play state.
     * @return mPlayState.
     */
    public int getAapMediaPlayState() {
        return mPlayState;
    }

    /**
     * clear Media state and meta data.
     *
     */
    public void clearMediaStateAndMetaData() {
        LogUtil.verbose(TAG,"clearMediaStateAndMetaData is invoke");
        mPlayState = DeviceMirrorConst
                .MusicStatus.MUSIC_STATUS_NOT_START.ordinal();
        mMediaMetadata = null;
        mNaviStatus = NavigationStatusEnum.valueOf(0);
    }

    /**
     * update Media meta data.
     *
     */
    public void updateMediaMetaData() {
        LogUtil.verbose(TAG, "updateMediaMetaData mMediaMetadata:"
            + mMediaMetadata);
        synchronized (mLock) {
            ProjectionMediaMetadata metaData;
            if (mMediaMetadata != null) {
                metaData = mMediaMetadata;
            } else {
                metaData = new ProjectionMediaMetadata();
                metaData.setSong("");
                metaData.setAlbum("");
                metaData.setArtist("");
                metaData.setAlbumArt(null);
                metaData.setArtworkPath(null);
                metaData.setPlaylist("");
                metaData.setDurationSeconds(0);
                metaData.setRatings(0);
                metaData.setProgress(0);
            }
            LogUtil.verbose(TAG,"updateMediaMetaData mSubDisplayManager:"
                + (mSubDisplayManager == null));
            if (mSubDisplayManager != null) {
                mSubDisplayManager.notifyMediaMetadataChange(metaData);
            }
        }
    }

    public interface SentAaTbtInfoListener {
        public void sentAaTbtInfo(int infoCode, String textInformation,
                                                                int[] turnByTurnInformation);
    }

    public void registerSentAaTbtInfoListenerr(SentAaTbtInfoListener sentAaTbtInfoListener) {
        mSentAaTbtInfoListener = sentAaTbtInfoListener;
    }

    public void unregisterSentAaTbtInfoListener() {
        mSentAaTbtInfoListener = null;
    }

    public void setContext(Context context) {
        this.mContext = context;
    }

    /**
     * clearNavigation.
     *
     */
    public void clearNavigation() {
        LogUtil.info(TAG, "mIsNaviActive = " + mIsNaviActive);
        if (mSentAaTbtInfoListener != null && mIsNaviActive == true) {
            mIsNaviActive = false;
            mSentAaTbtInfoListener.sentAaTbtInfo(CLEARNAVIGATION,null,null);
        }
    }

    /**
     * CACDF-128429 Corresponding to receiverlib 1.6 callstatus enumeration changes.
     */
    public int convertAaPhoneState(int phoneState) {
        LogUtil.info(TAG, "call.getPhoneState().ordinal() = " + phoneState);
        int ret = PHONE_UNKNOWN;
        switch (phoneState) {
            case AA_PHONE_UNKNOWN:
                ret = PHONE_UNKNOWN;
                break;
            case AA_PHONE_IN_CALL:
                ret = PHONE_IN_CALL;
                break;
            case AA_PHONE_ON_HOLD:
                ret = PHONE_ON_HOLD;
                break;
            case AA_PHONE_INACTIVE:
                ret = PHONE_INACTIVE;
                break;
            case AA_PHONE_INCOMING:
                ret = PHONE_INCOMING;
                break;
            case AA_PHONE_CONFERENCED:
                ret = PHONE_CONFERENCED;
                break;
            case AA_PHONE_MUTED:
                ret = PHONE_MUTED;
                break;
            default:
                ret = PHONE_UNKNOWN;
                break;
        }
        return ret;
    }
}
