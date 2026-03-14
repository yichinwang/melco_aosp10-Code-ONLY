/*
 * @file      Alert.java
 * @brief     This class is used to categorize the apis used for Alerts.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.SiriusxmObjectConverter.convertToBitmap;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.SiriusxmObjectConverter.saveImage;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.FORMAT_JPG;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.SPORTS_DIRECTORY_PATH;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.SPORTS_TEAM;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.TAG;

import android.graphics.Bitmap;
import android.net.Uri;
import android.text.TextUtils;
import android.util.ArrayMap;
import android.util.ArraySet;
import android.util.Log;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.messagequeue.NotificationQueueManger;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.messagequeue.QueueItem;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.AsyncResult;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.Counter;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmAudioManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmExtendedServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistAlert;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LeagueInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.NowPlayingSportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SongAlert;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.ApiNeriticLink;
import com.siriusxm.emma.generated.AppNeriticLink;
import com.siriusxm.emma.generated.Artist;
import com.siriusxm.emma.generated.ArtistAndSongAlert;
import com.siriusxm.emma.generated.ArtistAndSongAlerts;
import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.Bool;
import com.siriusxm.emma.generated.Cut;
import com.siriusxm.emma.generated.FavoriteItem;
import com.siriusxm.emma.generated.Favorites;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.ISatSystemService;
import com.siriusxm.emma.generated.ISportsService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.NeriticLink;
import com.siriusxm.emma.generated.NotificationStateType;
import com.siriusxm.emma.generated.NowPlayingLiveChannelInformation;
import com.siriusxm.emma.generated.NowPlayingSportsChannelInformation;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.SportsAlertItem;
import com.siriusxm.emma.generated.SportsAlerts;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.SportsLeague;
import com.siriusxm.emma.generated.SportsLeaguesList;
import com.siriusxm.emma.generated.SportsTeam;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.StringType;
import com.siriusxm.emma.generated.UserNotification;
import com.siriusxm.emma.generated.UserSettingBool;
import com.siriusxm.emma.generated.V1UserSettings;
import com.siriusxm.emma.generated.VectorArtist;
import com.siriusxm.emma.generated.VectorArtistAndSongAlert;
import com.siriusxm.emma.generated.VectorSportsFavoriteItem;
import com.siriusxm.emma.generated.VectorSportsLeague;
import com.siriusxm.emma.generated.VectorSportsTeam;
import com.siriusxm.emma.generated.VectorUnsignedChar;
import com.siriusxm.emma.generated.VectorUserNotificationType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief his class is used to categorize the apis used for Alerts.
 */
public class Alert {

    /**
     * Member variable for keeping the instance of ServiceManager.
     */
    private ServiceManager mServiceManager;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of favourite sport team id's.
     */
    private ArrayMap<Integer, ArraySet<Integer>> mArrayMap = new ArrayMap<>();

    /**
     * @brief Parameterized constructor for the class.
     * @param serviceManager : The instance of service manager.
     */
    public Alert(ServiceManager serviceManager) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mServiceManager = serviceManager;
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Alert constructor.");
        mLogUtility.info(SiriusServiceLogIds.ALERT_CONSTRUCTOR);
    }

    /**
     * @brief  This method will get the artist and song alerts.
     * @return ArrayList<ArtistSongAlertInfo/> : List of ArtistSongAlertInfo.
     */
    public List<ArtistSongAlertInfo> getArtistAndSongAlerts() {
        TraceLog.entryLog();
        boolean gotError;
        mLogUtility.info(SiriusServiceLogIds.ALERT_GET_ARTIST_SONG_LOG, "entry");
        ArrayList<ArtistSongAlertInfo> arrayList = new ArrayList<>();
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);

        ArtistAndSongAlerts artistAndSongAlerts = new ArtistAndSongAlerts();
        VectorArtistAndSongAlert alerts = new VectorArtistAndSongAlert();
        boolean getAlert = !userDataService.getArtistAndSongAlerts(artistAndSongAlerts).isSuccessful();
        boolean getAlertList = artistAndSongAlerts.getAlerts(alerts) != Status.OK;
        gotError = (getAlert && getAlertList)
                || handleArtistAndSongAlertType(alerts, arrayList);
        if (gotError) {
            mLogUtility.info(SiriusServiceLogIds.ARTIST_SONG_ALERT_STATUS,
                    "getArtistAndSongAlerts : error state");
        }
        TraceLog.exitLog();
        return arrayList;
    }

    /**
     * @brief This method handle artist and song alert type.
     * @param alerts : Instance of VectorArtistAndSongAlert.
     * @param arrayList : Instance of ArrayList of ArtistSongAlertInfo.
     * @return int : error status.
     */
    private boolean handleArtistAndSongAlertType(VectorArtistAndSongAlert alerts,
                                                 ArrayList<ArtistSongAlertInfo> arrayList) {
        boolean gotError = false;
        long size = alerts.size();
        mLogUtility.info(SiriusServiceLogIds.ALERT_GET_ARTIST_SONG_LOG, "alerts size " + size);
        for (int i = 0; i < size; i++) {
            ArtistAndSongAlert alert = alerts.at(i);
            ArtistAndSongAlerts.Alert type = alert.getType().get();
            if (type == ArtistAndSongAlerts.Alert.Unknown) {
                mLogUtility.warn(SiriusServiceLogIds.ALERT_UNKNOWN_ALERT);
                gotError = true;
            } else if (type == ArtistAndSongAlerts.Alert.Artist) {
                Artist artist = new Artist();
                if (alert.getArtist(artist) != Status.OK) {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Alerts getArtist() failed");
                    gotError = true;
                } else {
                    ArtistAlert artistAlert = new ArtistAlert();
                    String name = artist.name();
                    artistAlert.setArtistName(name);
                    artistAlert.setAlertEnabled(alert.isEnabled());
                    ArtistSongAlertInfo artistItem = new ArtistSongAlertInfo();
                    artistItem.setArtist(artistAlert);
                    artistItem.setSongArtistType(SiriusxmConstants.SongArtistType.ARTIST);
                    artistItem.setId(i);
                    arrayList.add(artistItem);
                    mLogUtility.info(SiriusServiceLogIds.ALERT_GET_ARTIST_SONG_LOG, "artist " + name);
                }
            } else if (type == ArtistAndSongAlerts.Alert.Song) {
                Cut cut = new Cut();
                if (alert.getSong(cut) != Status.OK) {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Alerts getSong() failed");
                    gotError = true;
                } else {
                    SongAlert song = new SongAlert();
                    String title = cut.title();
                    song.setSongName(title);
                    song.setAlertEnabled(alert.isEnabled());
                    ArtistSongAlertInfo songItem = new ArtistSongAlertInfo();
                    songItem.setSong(song);
                    songItem.setSongArtistType(SiriusxmConstants.SongArtistType.SONG);
                    songItem.setId(i);
                    arrayList.add(songItem);
                    mLogUtility.info(SiriusServiceLogIds.ALERT_GET_ARTIST_SONG_LOG, "song " + title);
                }
            } else {
                //SonarQube bug fix.
                mLogUtility.info(SiriusServiceLogIds.ARTIST_SONG_ALERT_STATUS,
                        "handleArtistAndSongAlertType : Alert type invalid");
            }
        }
        return gotError;
    }

    /**
     * @brief  This method will remove the alert at the specified index.
     * @param  index : Integer value for identifying alert index.
     * @return int   : Status of the api call will be returned.
     */
    public int removeArtistAndSongAlert(int index) {
        TraceLog.entryLog();
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        ArtistAndSongAlerts artistAndSongAlerts = new ArtistAndSongAlerts();
        if (userDataService.getArtistAndSongAlerts(artistAndSongAlerts).isSuccessful()) {
            VectorArtistAndSongAlert vectorAlerts = new VectorArtistAndSongAlert();
            //SonarQube Bug fix.
            if (artistAndSongAlerts.getAlerts(vectorAlerts) == Status.OK && vectorAlerts.size() > 0
                    && index < vectorAlerts.size()) {
                ArtistAndSongAlert alert = vectorAlerts.at(index);
                if (artistAndSongAlerts.removeAlert(alert) == Status.OK) {
                    status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
                }
            }
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "removeArtistAndSongAlert status"
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        mLogUtility.info(SiriusServiceLogIds.ALERT_ARTIST_SONG_REMOVE_FAIL,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));

        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is used to remove all artist and song alerts on reset.
     */
    public void removeAllArtistAndSongAlerts() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.ALERT_REMOVE_ALL_ARTIST_SONG_ENTRY);
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        ArtistAndSongAlerts artistAndSongAlerts = new ArtistAndSongAlerts();
        if (userDataService.getArtistAndSongAlerts(artistAndSongAlerts).isSuccessful()) {
            VectorArtistAndSongAlert vectorAlerts = new VectorArtistAndSongAlert();
            if (artistAndSongAlerts.getAlerts(vectorAlerts) == Status.OK) {
                mLogUtility.info(SiriusServiceLogIds.ALERT_SIZE_OF_ARTIST_SONG_ALERT, (int) vectorAlerts.size());
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "size of artist and song alerts"
                        + vectorAlerts.size());
                if (vectorAlerts.size() > SiriusxmConstants.ZERO_VALUE) {
                    for (int index = SiriusxmConstants.ZERO_VALUE; index < vectorAlerts.size(); index++) {
                        ArtistAndSongAlert alert = vectorAlerts.at(index);
                        Status status = artistAndSongAlerts.removeAlert(alert);
                        mLogUtility.info(SiriusServiceLogIds.ALERT_REMOVE_STATUS_ARTIST_SONG_ALERT, status.swigValue());
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "artist and song alerts" + status);
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method will disable or enable the alert at the specified index.
     * @param  disableOrEnable : Int constant for point the operation enable or disable.
     * @param  index           : Integer value for identifying alert index.
     * @return int             : Status of the api call will be returned.
     */
    public int enableOrDisableArtistAndSongAlert(@SiriusxmConstants.AlertNotifications int disableOrEnable,
                                                 int index) {
        TraceLog.entryLog();
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        ArtistAndSongAlerts artistAndSongAlerts = new ArtistAndSongAlerts();
        if (userDataService.getArtistAndSongAlerts(artistAndSongAlerts).isSuccessful()) {
            VectorArtistAndSongAlert vectorAlerts = new VectorArtistAndSongAlert();
            if (artistAndSongAlerts.getAlerts(vectorAlerts) == Status.OK
                    && vectorAlerts.size() > 0 && index < vectorAlerts.size()) {
                ArtistAndSongAlert alert = vectorAlerts.at(index);
                //SonarQube bug fix.
                status = checkAlertTypeEnableOrDisable(alert, disableOrEnable,
                        artistAndSongAlerts, status);
            }
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "enableOrDisableArtistAndSongAlert status"
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        mLogUtility.info(SiriusServiceLogIds.ALERT_ARTIST_SONG_ENABLE_DISABLE_STATUS,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method will disable or enable the alert at the specified index.
     * @param alert : Instance of ArtistAndSongAlert.
     * @param  disableOrEnable : Int constant for point the operation enable or disable.
     * @param artistAndSongAlerts : Instance of ArtistAndSongAlerts.
     * @param status : api call status.
     * @return int : status of api call.
     */
    private int checkAlertTypeEnableOrDisable(ArtistAndSongAlert alert, int disableOrEnable,
                                              ArtistAndSongAlerts artistAndSongAlerts, int status) {
        if (disableOrEnable == SiriusxmConstants.AlertNotifications.ENABLE
                && artistAndSongAlerts.enableAlert(alert) == Status.OK) {
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        } else if (disableOrEnable == SiriusxmConstants.AlertNotifications.DISABLE
                && artistAndSongAlerts.disableAlert(alert) == Status.OK) {
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        } else {
            mLogUtility.info(SiriusServiceLogIds.ALERT_ARTIST_SONG_ENABLE_DISABLE_STATUS,
                    "disableOrEnable type is invalid");
        }
        return status;
    }

    /**
     * @brief  This method will disable or enable the all alert.
     * @param  disableOrEnable : Int constant for point the operation enable or disable.
     * @return int             : Status of the api call will be returned.
     */
    public int enableArtistAndSongAlertAll(@SiriusxmConstants.AlertNotifications int disableOrEnable) {
        TraceLog.entryLog();
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        ArtistAndSongAlerts artistAndSongAlerts = new ArtistAndSongAlerts();
        if (userDataService.getArtistAndSongAlerts(artistAndSongAlerts).isSuccessful()) {
            if (disableOrEnable == SiriusxmConstants.AlertNotifications.ENABLE) {
                if (artistAndSongAlerts.enableAlerts() == Status.OK) {
                    status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
                }
            } else if (disableOrEnable == SiriusxmConstants.AlertNotifications.DISABLE) {
                if (artistAndSongAlerts.disableAlerts() == Status.OK) {
                    status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
                }
            } else {
                mLogUtility.info(SiriusServiceLogIds.ARTIST_SONG_ALERT_STATUS,
                        "enableArtistAndSongAlertAll : unidentified");
            }
            SiriusxmServiceManager.getInstance()
                    .getSiriusxmNotifications()
                    .notifyAllArtistSongAlertStatus(artistAndSongAlerts.areAlertsEnabled());
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "ArtistAndSongAlerts status"
                    + (artistAndSongAlerts.areAlertsEnabled() ? SiriusxmConstants.API_RESULT_ENABLED :
                    SiriusxmConstants.API_RESULT_DISABLED));
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "enableArtistAndSongAlertAll status"
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        mLogUtility.info(SiriusServiceLogIds.ALERT_ARTIST_SONG_ENABLE_STATUS,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method will return the details of current song and alert details.
     * @return ArtistSongAlertInfo : Instance of ArtistSongAlertInfo which contains details of
     *                               alert song and artist.
     */
    public ArtistSongAlertInfo getCurrentArtistAndSongAlertDetails() {
        TraceLog.entryLog();
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        Cut cut = getNowPlayingCut();
        ArtistSongAlertInfo value = new ArtistSongAlertInfo();
        ArtistAlert artistAlert = new ArtistAlert();
        SongAlert songAlert = new SongAlert();
        if (cut != null) {
            VectorArtist artists = new VectorArtist();
            cut.getArtists(artists);
            if (artists.empty()) {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "getCurrentArtistAndSongAlertDetails() : Artist is null");
            } else {
                try {
                    Artist artist = artists.front();
                    if (artist.isNull()) {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Artist is null");
                    } else {
                        artistAlert.setAlertAvailable(artist.alertAvailable());
                        artistAlert.setArtistName(artist.name());
                        songAlert.setSongName(cut.title());
                        songAlert.setAlertAvailable(cut.songAlertAvailable());

                        ArtistAndSongAlerts artistAndSongAlerts = new ArtistAndSongAlerts();
                        if (!userDataService.getArtistAndSongAlerts(artistAndSongAlerts).isSuccessful()) {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    SxmConstants.GET_ARTIST_AND_SONG_ALERTS_FAILED);
                        } else {
                            artistAlert.setAlertEnabled(artistAndSongAlerts.isAlert(artist));
                            songAlert.setAlertEnabled(artistAndSongAlerts.isAlert(cut));
                        }
                    }
                } finally {
                    // Prevent from being GC'd while artist references into artists.
                    artists.status();
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "cut is null");
        }

        value.setSong(songAlert);
        value.setArtist(artistAlert);
        String metaData = value.toString();
        mLogUtility.info(SiriusServiceLogIds.ALERT_CURRENT_ARTIST_SONG_DETAILS, metaData);
        TraceLog.exitLog();
        return value;
    }

    /**
     * @brief  This method will add the artist alert.
     * @param  addOrRemove : Which operation to perform AddRemoveAlert.ADD, AddRemoveAlert.REMOVE.
     * @return int         : Status of the api call will be returned.
     */
    public int addOrRemoveArtistAlert(@SiriusxmConstants.AddRemoveAlert int addOrRemove) {
        TraceLog.entryLog();
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        Cut cut = getNowPlayingCut();
        if (cut != null) {
            VectorArtist artists = new VectorArtist();
            cut.getArtists(artists);
            if (artists.empty()) {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, SxmConstants.ARTISTS_ARE_NULL);
            } else {
                try {
                    Artist artist = artists.front();
                    if (!artist.isNull() && artist.alertAvailable()) {
                        status = artistAlertAvailable(userDataService, addOrRemove, artist, status);
                    } else {
                        mLogUtility.info(SiriusServiceLogIds.ALERT_ARTIST_ARTIST_NULL, "addOrRemoveArtistAlert()");
                    }
                } finally {
                    // Prevent from being GC'd while artist references into artists.
                    artists.status();
                }
            }
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "addOrRemoveArtistAlert status"
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        mLogUtility.info(SiriusServiceLogIds.ALERT_ADD_ARTIST_SONG_STATUS,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method will add the artist alert.
     * @param userDataService : Instance of IUserDataService.
     * @param addOrRemove : Which operation to perform AddRemoveAlert.ADD, AddRemoveAlert.REMOVE.
     * @param artist : Instance of Artist.
     * @param status : status of api call.
     * @return int : status of api call.
     */
    private int artistAlertAvailable(IUserDataService userDataService, int addOrRemove, Artist artist, int status) {
        ArtistAndSongAlerts artistAndSongAlerts = new ArtistAndSongAlerts();
        if (!userDataService.getArtistAndSongAlerts(artistAndSongAlerts).isSuccessful()) {
            mLogUtility.info(SiriusServiceLogIds.ALERT_GET_ARTIST_FAIL);
        } else {
            if (addOrRemove == SiriusxmConstants.AddRemoveAlert.ADD) {
                status = addArtistAlert(artistAndSongAlerts, artist, status);
            } else if (addOrRemove == SiriusxmConstants.AddRemoveAlert.REMOVE) {
                status = removeArtistAlert(artistAndSongAlerts, artist, status);
            } else {
                //SonarQube bug fix.
                TraceLog.log(Log.INFO, TAG, "add Or Remove type invalid");
            }
        }
        return status;
    }

    /**
     * @brief  This method will remove the artist alert.
     * @param artistAndSongAlerts : Instance of ArtistAndSongAlerts.
     * @param artist : Instance of Artist.
     * @param status : status of api call.
     * @return int : status of api call.
     */
    private int removeArtistAlert(ArtistAndSongAlerts artistAndSongAlerts, Artist artist, int status) {
        if (!artistAndSongAlerts.isAlert(artist)) {
            mLogUtility.warn(SiriusServiceLogIds.ALERT_REMOVE_ARTIST_FAIL, artist.name(),
                    "to artist alerts because its not an alert");
        } else {
            if (artistAndSongAlerts.removeAlert(new ArtistAndSongAlert(artist)) != Status.OK) {
                mLogUtility.info(SiriusServiceLogIds.ALERT_REMOVE_ARTIST_FAIL, artist.name());
            } else {
                status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Removed " + artist.name()
                        + " to artist from alerts");
                mLogUtility.warn(SiriusServiceLogIds.ALERT_REMOVE_ARTIST_SUCCESS,
                        artist.name(), "Removed");
            }
        }
        return status;
    }

    /**
     * @brief  This method will add the artist alert.
     * @param artistAndSongAlerts : Instance of ArtistAndSongAlerts.
     * @param artist : Instance of Artist.
     * @param status : status of api call.
     * @return int : status of api call.
     */
    private int addArtistAlert(ArtistAndSongAlerts artistAndSongAlerts, Artist artist, int status) {
        if (artistAndSongAlerts.isAlert(artist)) {
            mLogUtility.info(SiriusServiceLogIds.ALERT_GET_ARTIST_SONG_FAIL);
        } else {
            if (artistAndSongAlerts.addAlert(new ArtistAndSongAlert(artist)) != Status.OK) {
                mLogUtility.info(SiriusServiceLogIds.ALERT_ADD_ALERT_FAIL);
            } else {
                status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Added " + artist.name()
                        + " to artist alerts");
                mLogUtility.warn(SiriusServiceLogIds.ALERT_ADD_ALERT_SUCCESS, artist.name());
            }
        }
        return status;
    }

    /**
     * @brief  This method will add or remove the song alert.
     * @param  addOrRemove : Which operation to perform AddRemoveAlert.ADD, AddRemoveAlert.REMOVE.
     * @return int         : Status of the api call will be returned.
     */
    public int addOrRemoveSongAlert(@SiriusxmConstants.AddRemoveAlert int addOrRemove) {
        TraceLog.entryLog();
        boolean canContinue = true;
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        ArtistAndSongAlerts artistAndSongAlerts = new ArtistAndSongAlerts();
        if (!userDataService.getArtistAndSongAlerts(artistAndSongAlerts).isSuccessful()) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, SxmConstants.GET_ARTIST_AND_SONG_ALERTS_FAILED);
            mLogUtility.warn(SiriusServiceLogIds.ALERT_ADD_SONG_ALERT_FAIL);
            canContinue = false;
        }

        Cut cut = getNowPlayingCut();
        if (cut != null && canContinue) {
            status = songAlertAvailable(addOrRemove, artistAndSongAlerts, cut, status);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "cut is null or cannot continue");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "cut is null or cannot continue");
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "addOrRemoveSongAlert status"
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        mLogUtility.info(SiriusServiceLogIds.ALERT_ADD_SONG_ALERT_STATUS,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        return status;
    }

    /**
     * @brief  This method will add  or remove the song alert.
     * @param addOrRemove : Which operation to perform AddRemoveAlert.ADD, AddRemoveAlert.REMOVE.
     * @param artistAndSongAlerts : Instance of ArtistAndSongAlerts.
     * @param cut : Now playing cut.
     * @param status : status of api call.
     * @return int : status of api call.
     */
    private int songAlertAvailable(int addOrRemove, ArtistAndSongAlerts artistAndSongAlerts, Cut cut, int status) {
        if (addOrRemove == SiriusxmConstants.AddRemoveAlert.ADD) {
            status = addSongAlert(artistAndSongAlerts, cut, status);
        } else if (addOrRemove == SiriusxmConstants.AddRemoveAlert.REMOVE) {
            status = removeSongAlert(artistAndSongAlerts, cut, status);
        }  else {
            //SonarQube bug fix.
            TraceLog.log(Log.INFO, TAG, "add Or Remove type invalid");
        }
        return status;
    }

    /**
     * @brief  This method will remove the song alert.
     * @param artistAndSongAlerts : Instance of ArtistAndSongAlerts.
     * @param cut : Now playing cut.
     * @param status : status of api call.
     * @return int : status of api call.
     */
    private int removeSongAlert(ArtistAndSongAlerts artistAndSongAlerts, Cut cut, int status) {
        if (!artistAndSongAlerts.isAlert(cut)) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Didn't remove "
                    + cut.title() + "' because it doesn't exist.");
        } else if (artistAndSongAlerts.removeAlert(new ArtistAndSongAlert(cut)) == Status.OK) {
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "removed " + cut.title() + " to song alerts");
            mLogUtility.info(SiriusServiceLogIds.ALERT_ADD_REMOVE_SONG_SUCCESS, "removeSongAlert" + cut.title());
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Failed to remove song alerts");
        }
        return status;
    }

    /**
     * @brief  This method will add the song alert.
     * @param artistAndSongAlerts : Instance of ArtistAndSongAlerts.
     * @param cut : Now playing cut.
     * @param status : status of api call.
     * @return int : status of api call.
     */
    private int addSongAlert(ArtistAndSongAlerts artistAndSongAlerts, Cut cut, int status) {
        if (artistAndSongAlerts.isAlert(cut)) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Didn't add "
                    + cut.title() + " because it exists already");
            mLogUtility.info(SiriusServiceLogIds.ALERT_ADD_REMOVE_SONG_FAIL,
                    cut.title(),
                    " because it exists already");

        } else if (artistAndSongAlerts.addAlert(new ArtistAndSongAlert(cut)) == Status.OK) {
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Added " + cut.title());
            mLogUtility.info(SiriusServiceLogIds.ALERT_ADD_REMOVE_SONG_SUCCESS,
                    "addSongAlert()" + cut.title());
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Failed to add song alerts");
        }
        return status;
    }

    /**
     * @brief  This method will return the total artist and alert list count.
     * @return Integer : The total count of artist and song alert if apis failed it will
     *                   return -1.
     */
    public int getCurrentArtistSongAlertCount() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.ALERT_CURRENT_ARTIST_SONG_COUNT_ENTRY);
        int count = -1;
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);

        ArtistAndSongAlerts artistAndSongAlerts = new ArtistAndSongAlerts();
        VectorArtistAndSongAlert alerts = new VectorArtistAndSongAlert();

        if (userDataService.getArtistAndSongAlerts(artistAndSongAlerts).isSuccessful()
                && artistAndSongAlerts.getAlerts(alerts) == Status.OK
                && !alerts.isNull()) {
            count = (int) alerts.size();
        }
        mLogUtility.info(SiriusServiceLogIds.ALERT_CURRENT_ARTIST_SONG_COUNT_ENTRY, count);
        TraceLog.exitLog();
        return count;
    }

    /**
     * @brief  This method will fetch and notify now playing sports alert team.
     * @return int : Status of the api call will be returned.
     */
    public int getCurrentSportsAlertDetails() {
        TraceLog.entryLog();
        int apiStatus = SiriusxmConstants.ApiResult.RESULT_FAIL;
        NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo = new NowPlayingSportsTeamAlertInfo();
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        NowPlayingSportsChannelInformation nowPlayingSportsInfo = new NowPlayingSportsChannelInformation();
        SportsEvent sportsEvent = new SportsEvent();
        if (audioPlayerService.getNowPlayingSportsChannelInformation(nowPlayingSportsInfo).isSuccessful()
                && nowPlayingSportsInfo.getSportsEvent(sportsEvent) == Status.OK) {
            ArrayMap<Integer, ArraySet<Integer>> arrayMap = new ArrayMap<>();
            AsyncResult<Boolean> favTeamsAsyncResult = new AsyncResult<Boolean>() {
                @Override
                public void success(Boolean value) {
                    SportsTeam home = getAlertTeamDetails(nowPlayingSportsTeamAlertInfo, arrayMap, true);
                    SportsTeam away = getAlertTeamDetails(nowPlayingSportsTeamAlertInfo, arrayMap, false);
                    AsyncStatus homeStatus = sportsEvent.getHomeTeamAsync(home);
                    AsyncStatus awayStatus = sportsEvent.getAwayTeamAsync(away);
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                                "Get current sports home team and away team info "
                                        + (homeStatus != AsyncStatus.Error && awayStatus != AsyncStatus.Error
                                        ? SiriusxmConstants.API_RESULT_SUCCESS : SiriusxmConstants.API_RESULT_FAIL)
                                        + " waiting for onResult callback.");
                }
            };
            int result = getSportsTeamAlertCount(nowPlayingSportsTeamAlertInfo, arrayMap, favTeamsAsyncResult);
            if (result == SiriusxmConstants.ApiResult.RESULT_SUCCESS) {
                apiStatus = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Get current channel information failed");
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "Get current sports channel information async api "
                        + (apiStatus == SiriusxmConstants.ApiResult.RESULT_SUCCESS
                        ? SiriusxmConstants.API_RESULT_SUCCESS : SiriusxmConstants.API_RESULT_FAIL)
                        + " waiting for onResult callback.");
        mLogUtility.info(SiriusServiceLogIds.ALERT_CURRENT_SPORTS_STATUS,
                (apiStatus == SiriusxmConstants.ApiResult.RESULT_SUCCESS
                        ? SiriusxmConstants.API_RESULT_SUCCESS : SiriusxmConstants.API_RESULT_FAIL));
        TraceLog.exitLog();
        return apiStatus;
    }

    /**
     * @brief  This method is used to get sports team count which added in favourites.
     * @param  nowPlayingSportsTeamAlertInfo : Object for now playing sports team info.
     * @param  arrayMap : Array map containing current sport alert team and league id.
     * @param  favTeamsAsyncResult : Async callback object.
     * @return Integer : Status of the api call will be returned.
     */
    public int getSportsTeamAlertCount(
            final NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo,
            ArrayMap<Integer, ArraySet<Integer>> arrayMap, AsyncResult<Boolean>
                    favTeamsAsyncResult) {
        TraceLog.entryLog();
        int status;

        AsyncResult<VectorSportsFavoriteItem> favItemAsyncResult = new AsyncResult<VectorSportsFavoriteItem>() {
            @Override
            public void success(VectorSportsFavoriteItem vectorSportsFavoriteItem) {
                if (vectorSportsFavoriteItem.isNull()) {
                    nowPlayingSportsTeamAlertInfo.setAlertCount(0);
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "vectorSportsFavoriteItem is null");
                } else {
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "vectorSportsFavoriteItem size : "
                            + vectorSportsFavoriteItem.size());
                    nowPlayingSportsTeamAlertInfo.setAlertCount(vectorSportsFavoriteItem.size());
                    addFavoriteItem(vectorSportsFavoriteItem, arrayMap);
                }
                favTeamsAsyncResult.success(true);
            }

            @Override
            public void failed() {
                nowPlayingSportsTeamAlertInfo.setAlertCount(0);
                favTeamsAsyncResult.success(false);
            }
        };
        status = getSportsFavoritesItems(favItemAsyncResult);
        String  statusResult = (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getSportsTeamAlertCount status" + statusResult);
        mLogUtility.info(SiriusServiceLogIds.ALERT_SPORTS_TEAM_COUNT, statusResult);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is used to add current sport alert team and league id.
     * @param  arrayMap : Array map containing current sport alert team and league id.
     * @param  vectorSportsFavoriteItem : Containing sport alert item.
     */
    private void addFavoriteItem(VectorSportsFavoriteItem vectorSportsFavoriteItem,
                             ArrayMap<Integer, ArraySet<Integer>> arrayMap) {
        long size = vectorSportsFavoriteItem.size();
        for (int i = 0; i < size; i++) {
            SportsAlertItem item = new SportsAlertItem(vectorSportsFavoriteItem.at(i));
            SportsTeam sportsTeam = new SportsTeam();
            if (item.getSportsTeam(sportsTeam) == Status.OK) {
                if (!arrayMap.containsKey(sportsTeam.leagueId())
                        || arrayMap.get(sportsTeam.leagueId()) == null) {
                    arrayMap.put(sportsTeam.leagueId(), new ArraySet<>());
                }
                arrayMap.get(sportsTeam.leagueId()).add(sportsTeam.teamId());
                TraceLog.log(Log.INFO, TAG, "Array map of league and team list added"
                        + " for alert : " + arrayMap.toString());
            } else {
                TraceLog.log(Log.INFO, TAG, "item.getSportsTeam(sportsTeam) failed.");
            }
        }
    }

    /**
     * @brief  This method is called to add sport team to alerts.
     * @param  teamId   : Team id of the sports team.
     * @param  leagueId : League id of the sports team.
     * @param  position : Selected position.
     * @return Integer  : Status of the api call will be returned.
     */
    public int addSportsTeamAlert(final int teamId, final int leagueId, final int position) {
        return addSportsTeamAlertState(teamId, leagueId, true, position);
    }

    /**
     * @brief  This method is called to add sport team to alerts.
     * @param  teamId   : Team id of the sports team.
     * @param  leagueId : League id of the sports team.
     * @param  state    : Notification disable or enable state.
     * @param  position : Selected position.
     * @return Integer  : Status of the api call will be returned.
     */
    public int addSportsTeamAlertState(final int teamId, final int leagueId, final boolean state,
                                       final int position) {
        TraceLog.entryLog();
        AsyncResult<VectorSportsLeague> asyncResult = new AsyncResult<VectorSportsLeague>() {
            @Override
            public void success(VectorSportsLeague vectorSportsLeague) {
                final long size = vectorSportsLeague.size();
                for (int i = 0; i < size; i++) {
                    SportsLeague league = vectorSportsLeague.at(i);
                    if (league.leagueId() == leagueId) {
                        getSportsTeamList(league, getAsyncResultForSportsTeam(teamId, true, state, position));
                        break;
                    }
                }
            }
        };
        int status = getSportsLeagueList(asyncResult);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "add getSportsLeagueList status"
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        mLogUtility.info(SiriusServiceLogIds.ALERT_SPORTS_TEAM_STATE,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is called to remove sport team from alerts.
     * @param  teamId   : Team id of the sports team.
     * @param  leagueId : League id of the sports team.
     * @param  position : Selected item position.
     * @return Integer  : Status of the api call will be returned.
     */
    public int removeSportsTeamAlert(final int teamId, final int leagueId, final int position) {
        TraceLog.entryLog();
        AsyncResult<VectorSportsLeague> asyncResult = new AsyncResult<VectorSportsLeague>() {
            @Override
            public void success(VectorSportsLeague vectorSportsLeague) {
                final long size = vectorSportsLeague.size();
                for (int i = 0; i < size; i++) {
                    SportsLeague league = vectorSportsLeague.at(i);
                    if (league.leagueId() == leagueId) {
                        getSportsTeamList(league, getAsyncResultForSportsTeam(teamId, false, true, position));
                        break;
                    }
                }
            }
        };
        int status = getSportsLeagueList(asyncResult);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "remove getSportsLeagueList status"
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        mLogUtility.info(SiriusServiceLogIds.ALERT_REMOVE_SPORTS_TEAM,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is used to get all sports team alert details.
     * @return Integer : Status of the api call will be returned.
     */
    public int getAllSportTeamAlerts() {
        TraceLog.entryLog();
        int status;
        AsyncResult<VectorSportsFavoriteItem> favItemAsyncResult = new AsyncResult<VectorSportsFavoriteItem>() {
            @Override
            public void success(VectorSportsFavoriteItem vectorSportsFavoriteItem) {
                if (vectorSportsFavoriteItem.isNull()) {
                    clearArrayMap();
                    SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                            .notifySportsTeamAlertList(new ArrayList<SportsTeamAlertInfo>());
                } else {
                    notifyAllSportsTeamAlerts(vectorSportsFavoriteItem, true, true);
                }
            }

            @Override
            public void failed() {
                clearArrayMap();
                SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                        .notifySportsTeamAlertList(new ArrayList<SportsTeamAlertInfo>());
            }
        };
        status = getSportsFavoritesItems(favItemAsyncResult);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getAllSportsAlerts status "
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        mLogUtility.info(SiriusServiceLogIds.ALERT_ALL_SPORTS_TEAM,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is used to remove all sports alerts on reset.
     */
    public void removeAllSportsAlerts() {
        TraceLog.entryLog();
        AsyncResult<VectorSportsFavoriteItem> favoriteItemAsyncResult = new AsyncResult<VectorSportsFavoriteItem>() {
            @Override
            public void success(VectorSportsFavoriteItem value) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "removeAllSportsAlerts success");
                if (!value.isNull()) {
                    mLogUtility.info(SiriusServiceLogIds.ALERT_SIZE_OF_SPORTS_ALERT, (int) value.size());
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "size of sports alerts" + value.size());
                    for (int index = SiriusxmConstants.ZERO_VALUE; index < value.size(); index++) {
                        SportsAlertItem sportsAlertItem = value.at(index);
                        ServiceUtil.getUserDataService(mServiceManager)
                                .removeSportsFavoriteItemAsync(sportsAlertItem, new SportsAlerts());
                    }
                }
            }
        };
        getSportsFavoritesItems(favoriteItemAsyncResult);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is used to get all sports league list.
     * @return Integer : Status of the api call will be returned.
     */
    public int getAllSportsLeague() {
        AsyncResult<VectorSportsLeague> asyncResult = new AsyncResult<VectorSportsLeague>() {
            @Override
            public void success(VectorSportsLeague vectorSportsLeague) {
                final long size = vectorSportsLeague.size();
                ArrayList<LeagueInfo> list = new ArrayList<>();
                Counter counter = new Counter(size);
                for (int i = 0; i < size; i++) {
                    SportsLeague sportsLeague = vectorSportsLeague.at(i);
                    LeagueInfo leagueInfo = new LeagueInfo();

                    leagueInfo.setLeagueId(sportsLeague.leagueId());
                    leagueInfo.setName(sportsLeague.longName());
                    leagueInfo.setShortName(sportsLeague.shortName());
                    list.add(leagueInfo);
                    AsyncResult<String> callback = new AsyncResult<String>() {
                        @Override
                        public void success(String value, Object data) {
                            counter.incrementCount();
                            int finalI = (int) data;
                            list.get(finalI).setLogoUriString(value);
                            if (!SiriusxmObjectConverter.isFileExist(Uri.parse(value))) {
                                String sportsType = sportsLeague.sport().get().toString();
                                String categoryPxpUri = SiriusxmCommonInfo.getInstance()
                                        .getPxpCategoryLogo(sportsType);
                                String logData = "getLeagueLogos: sportsType: "
                                        + sportsType + " categoryPxpUri: " + categoryPxpUri;
                                TraceLog.log(Log.INFO, TAG, logData);
                                mLogUtility.info(SiriusServiceLogIds.ALERT_LEAGUE_LOGOS_PXP, logData);
                                list.get(finalI).setLogoUriString(categoryPxpUri);
                            }
                            checkAndNotifyLeagueList(counter, list);
                        }
                    };
                    FwImages.getSportsLeagueLogo(sportsLeague, callback, i);
                }
            }
        };
        int status = getSportsLeagueList(asyncResult);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "remove getSportsLeagueList status"
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        mLogUtility.info(SiriusServiceLogIds.ALERT_ALL_SPORTS_LEAGUE,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        return status;
    }

    /**
     * @brief  This method is used to get sports team against league id.
     * @param  leagueId : Integer league id.
     * @return Integer  : Status of the api call will be returned.
     */
    public int getSportTeamForLeague(final int leagueId) {
        TraceLog.entryLog();
        AsyncResult<VectorSportsLeague> asyncResult = new AsyncResult<VectorSportsLeague>() {
            @Override
            public void success(VectorSportsLeague vectorSportsLeague) {
                final long size = vectorSportsLeague.size();
                for (int i = 0; i < size; i++) {
                    if (vectorSportsLeague.at(i).leagueId() == leagueId) {
                        getSportsTeamList(vectorSportsLeague.at(i), getAsyncResultForSportsTeamForLeague(leagueId));
                    }
                }
            }
        };
        int status = getSportsLeagueList(asyncResult);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getSportTeamForLeague getSportsLeagueList status"
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        mLogUtility.info(SiriusServiceLogIds.ALERT_SPORTS_TEAM_LEAGUE,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is used to toggle notification alerts.
     * @param  teamId   : Integer team id.
     * @param  leagueId : Integer league id.
     * @return Integer  : Status of the api call will be returned.
     */
    public int toggleSportsTeamAlert(final int teamId, final int leagueId) {
        TraceLog.entryLog();
        int status;
        AsyncResult<VectorSportsFavoriteItem> favItemAsyncResult = new AsyncResult<VectorSportsFavoriteItem>() {
            @Override
            public void success(VectorSportsFavoriteItem vectorSportsFavoriteItem) {
                if (vectorSportsFavoriteItem.isNull()) {
                    mLogUtility.info(SiriusServiceLogIds.ALERT_TOGGLE_SPORTS_TEAM,
                            "vectorSportsFavoriteItem.isNull");
                } else {
                    long size = vectorSportsFavoriteItem.size();
                    for (int i = 0; i < size; i++) {
                        SportsAlertItem item = new SportsAlertItem(vectorSportsFavoriteItem.at(i));
                        SportsTeam sportsTeam = new SportsTeam();
                        if (item.getSportsTeam(sportsTeam) == Status.OK
                                && sportsTeam.leagueId() == leagueId
                                && sportsTeam.teamId() == teamId) {
                            updateSportTeamAlert(new SportsAlertItem(sportsTeam,
                                    new Bool(false),
                                    new Bool(!item.sportsNotificationEnabled())));
                        }
                    }
                }
            }
        };
        status = getSportsFavoritesItems(favItemAsyncResult);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getSportsTeamAlertCount status"
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        mLogUtility.info(SiriusServiceLogIds.ALERT_TOGGLE_SPORTS_TEAM,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to remove a sports team from smart favorite.
     * @param sportsTeam : Object of SportsTeam.
     */
    private void removeTeamFromFavorites(SportsTeam sportsTeam) {
        TraceLog.entryLog();
        FavoriteItem favItem = new FavoriteItem(sportsTeam);
        Favorites favoriteChannels = SiriusxmObjectConverter.getInstance().getFavoritesObject();
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        StatusCode statusCode = userDataService.removeFavoriteItemAsync(favItem, favoriteChannels);
        if (statusCode.isSuccessful()) {
            TraceLog.log(Log.INFO, TAG, "Team succesfully removed from smartFavorites");
            mLogUtility.info(SiriusServiceLogIds.SXM_SMART_FAVORITES_REMOVAL_SUCCESS, statusCode.isSuccessful());
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "userDataService");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is used to handle the dynamic user button action in the notification.
     * @param  queueId : Variable to store the queue id.
     * @param  notificationAction : The notification action performed.
     * @return Integer : Status of the api call will be returned.
     */
    public int userMessageEventFeedback(int notificationAction, int queueId) {
        TraceLog.entryLog();
        UserNotification.NotificationState buttonState = getButton(notificationAction);
        UserNotification userNotification = getMessageWithQueueId(queueId);
        int apiResult = SiriusxmConstants.ApiResult.RESULT_FAIL;
        if (userNotification == null) {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "notificationQueueManger.getItemAndRemove "
                            + "returned null for id: " + queueId);
        } else {
            apiResult = handleNotificationState(userNotification, buttonState);
        }
        mLogUtility.info(SiriusServiceLogIds.ALERT_USER_MESSAGE_EVENT_FEEDBACK_STATUS,
                "userMessageEventFeedback :" + apiResult);
        SiriusxmExtendedServiceManager.getInstance().processNextMessage();
        TraceLog.exitLog();
        return apiResult;
    }

    /**
     * @brief  This method is used to handle the dynamic user button action of notification in notification center.
     * @param  notificationAction : The notification action performed.
     * @param  guId : Variable to store the  guid.
     * @return Integer : Status of the api call will be returned.
     */
    public int userMessageEventFeedback(int notificationAction, String guId) {
        TraceLog.entryLog();
        UserNotification.NotificationState buttonState = getButton(notificationAction);
        UserNotification userNotification = getMessageWithGuId(guId);
        int apiResult = SiriusxmConstants.ApiResult.RESULT_FAIL;
        if (userNotification == null) {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, SxmConstants.USER_NOTIFICATION_IS_NULL);
        } else {
            apiResult = handleNotificationState(userNotification, buttonState);
        }
        TraceLog.exitLog();

        return apiResult;
    }

    /**
     * @brief  This method is used to get the button state.
     * @param  notificationAction : The notification action performed.
     * @return UserNotification.NotificationState : Button state.
     */
    private UserNotification.NotificationState getButton(int notificationAction) {
        TraceLog.entryLog();
        UserNotification.NotificationState buttonState = null;
        switch (notificationAction) {
            case SiriusxmConstants.NotificationAciton.PRIMARY_BUTTON:
                buttonState = UserNotification.NotificationState.PrimaryButton;
                break;
            case SiriusxmConstants.NotificationAciton.SECONDARY_BUTTON:
                buttonState = UserNotification.NotificationState.SecondaryButton;
                break;
            case SiriusxmConstants.NotificationAciton.TERTIARY_BUTTON:
                buttonState = UserNotification.NotificationState.TertiaryButton;
                break;
            case SiriusxmConstants.NotificationAciton.DISMISS_BUTTON:
                buttonState = UserNotification.NotificationState.DismissButton;
                break;
            default:

                break;
        }
        TraceLog.exitLog();

        return buttonState;
    }

    /**
     * @brief  This method is used to get the user notification message.
     * @param  queueId : Variable to store the queue id.
     * @return UserNotification : The user notification message
     */
    private UserNotification getMessageWithQueueId(int queueId) {
        TraceLog.entryLog();
        NotificationQueueManger notificationQueueManger = NotificationQueueManger.getInstance();
        QueueItem queueItem = (QueueItem) notificationQueueManger.getItemAndRemove(queueId);
        UserNotification queueValue = null;
        if (queueItem != null) {
            queueValue = (UserNotification) queueItem.getQueueValue();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "queueItem is null");
        }
        TraceLog.exitLog();
        return queueValue;
    }

    /**
     * @brief  This method is used to get the user notification message.
     * @param  guId : Variable to store the  guid.
     * @return UserNotification : The user notification message
     */
    private UserNotification getMessageWithGuId(String guId) {
        TraceLog.entryLog();
        IUserDataService service = ServiceUtil.getUserDataService(mServiceManager);
        VectorUserNotificationType vector = NotificationQueueManger.getInstance(). getInboxMessages(service);
        UserNotification userNotification = null;
        for (int i = 0; i < vector.size(); i++) {
            if ((vector.at(i).getGuid()).equalsIgnoreCase(guId)) {
                userNotification = vector.at(i);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, SxmConstants.USER_NOTIFICATION_IS_NULL);
            }
        }
        TraceLog.exitLog();

        return userNotification;
    }

    /**
     * @brief  This method is used to handle the notification state status.
     * @param  userNotification : Object of UserNotification.
     * @param  buttonState : The notification action performed.
     * @return Integer : Status of the api call will be returned.
     */
    private int handleNotificationState(UserNotification userNotification,
                                        UserNotification.NotificationState buttonState) {
        TraceLog.entryLog();
        int apiResult = SiriusxmConstants.ApiResult.RESULT_FAIL;
        if (userNotification != null && !userNotification.isNull() && !userNotification.isDeleted()) {
            NeriticLink link = new NeriticLink();
            boolean status = false;
            if (null == buttonState) {
                status = userNotification.updateNotificationState(new NotificationStateType(UserNotification
                        .NotificationState.Dismissed)) == Status.OK;
            } else {
                if (userNotification.updateNotificationState(new NotificationStateType(buttonState),
                        link) == Status.OK) {
                    status = handleNeriticLink(link) == SiriusxmConstants.ApiResult.RESULT_SUCCESS;
                }
            }
            String statusMsg = (status ? SiriusxmConstants.API_RESULT_SUCCESS : SiriusxmConstants.API_RESULT_FAIL);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "updateNotificationState status" + statusMsg);
            mLogUtility.info(SiriusServiceLogIds.ALERT_USER_MESSAGE_EVENT_FEEDBACK_STATUS,
                    "handleNotificationState" + statusMsg);
            if (status) {
                apiResult = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
            } else {
                apiResult = SiriusxmConstants.ApiResult.RESULT_FAIL;
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "updateNotificationState message "
                    + " object is null");
        }
        TraceLog.exitLog();

        return apiResult;
    }

    /**
     * @brief  This method is used to handle the neritic link of user notification message.
     * @param  link    : The Neritic link which is obtained from dynamic button action.
     * @return Integer : Status of the api call will be returned.
     */
    private int handleNeriticLink(NeriticLink link) {
        TraceLog.entryLog();
        int apiResult = SiriusxmConstants.ApiResult.RESULT_FAIL;
        NeriticLink.LinkType neriticLinkType = link.getType().get();
        mLogUtility.info(SiriusServiceLogIds.SXM_NERITIC_LINK_TYPE,
                 "NeriticLinkType: " + neriticLinkType);
        if (neriticLinkType == NeriticLink.LinkType.Unknown) {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "NeriticLink.LinkType.Unknown");
        } else if (neriticLinkType == NeriticLink.LinkType.App) {
            apiResult = handleNeriticAppLink(link);
        } else if (neriticLinkType == NeriticLink.LinkType.Api) {
            apiResult = handleNeriticApiLink(link);
        } else {
            mLogUtility.info(SiriusServiceLogIds.SXM_NERITIC_LINK_TYPE, "Unhandled type.");
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "SXM_NERIC_LINK_API_STATUS: " + apiResult);
        mLogUtility.info(SiriusServiceLogIds.SXM_NERIC_LINK_API_STATUS,
                "API result : " + apiResult + "Neritic Linktype: " + link.getType().get());
        TraceLog.exitLog();
        return apiResult;
    }

    /**
     * @brief  This method is used to remove inbox messages.
     * @param  guId : Variable to store the  guid.
     * @return Integer : Status of the api call will be returned.
     */
    public int removeInboxMessage(String guId) {
        TraceLog.entryLog();
        int apiResult = SiriusxmConstants.ApiResult.RESULT_FAIL;
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        UserNotification userNotification = getMessageWithGuId(guId);
        if (userNotification != null) {
            if (userDataService.removeFromInboxMsgs(userNotification).isSuccessful()) {
                apiResult = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "removeInboxMessage() : Notification is null");
            }
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "removeFromInboxMsgs api error"
                    + (apiResult == SiriusxmConstants.ApiResult.RESULT_FAIL
                    ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
            mLogUtility.info(SiriusServiceLogIds.REMOVE_INBOX_MESSAGE, apiResult);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, SxmConstants.USER_NOTIFICATION_IS_NULL);
        }
        TraceLog.exitLog();

        return apiResult;
    }

    /**
     * @brief  This method will disable or enable the all sports team alert.
     * @param  disableOrEnable : Int constant for point the operation enable or disable.
     * @return int             : Status of the api call will be returned.
     */
    public int enableAllSportsTeamAlert(@SiriusxmConstants.AlertNotifications int disableOrEnable) {
        TraceLog.entryLog();
        boolean isEnabled = (disableOrEnable == SiriusxmConstants.AlertNotifications.ENABLE);
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        if (userDataService.setSportsNotifications(new Bool(isEnabled)).isSuccessful()) {
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;

            SiriusxmServiceManager.getInstance()
                    .getSiriusxmNotifications()
                    .notifyAllSportsTeamAlertStatus(isEnabled);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "notifyAllSportsTeamAlertStatus"
                    + new Bool(isEnabled));
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "setSportsNotifications status"
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));

        mLogUtility.info(SiriusServiceLogIds.ALERT_ENABLE_ALL_SPORTS_TEAM,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method will disable or enable all notification.
     * @param  disableOrEnable : Int constant for operation enable or disable.
     * @return int             : Status of the api call will be returned.
     */
    public int setAllNotifications(@SiriusxmConstants.AlertNotifications int disableOrEnable) {
        TraceLog.entryLog();
        boolean enable = (disableOrEnable == SiriusxmConstants.AlertNotifications.ENABLE);
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        V1UserSettings setting = notifyAllNotificationState();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "setTurnOffNotification  : " + !enable);
        if (userDataService.setAllNotificationsAsync(new Bool(!enable), setting).isSuccessful()) {
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "setAllNotificationsAsync status"
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        mLogUtility.info(SiriusServiceLogIds.ALERT_ALL_NOTIFICATIONS,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is called to get status disabled or enabled all notification.
     * @return int : Status of the api call will be returned.
     */
    public int getAllNotificationStatus() {
        TraceLog.entryLog();
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        V1UserSettings setting = notifyAllNotificationState();
        if (userDataService.getUserSettingsAsync(setting).isSuccessful()) {
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "setAllNotificationsAsync status"
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        mLogUtility.info(SiriusServiceLogIds.ALERT_ALL_NOTIFICATIONS_STATUS,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is used to get and notify artist and song alert enabled status.
     * @return int : Status of the api call will be returned.
     */
    public int getAllArtistAndSongAlertStatus() {
        TraceLog.entryLog();
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        ArtistAndSongAlerts artistAndSongAlerts = new ArtistAndSongAlerts();
        boolean successful = userDataService.getArtistAndSongAlerts(artistAndSongAlerts).isSuccessful();
        boolean areArtistSongAlertsEnabled = false;
        if (successful) {
            areArtistSongAlertsEnabled = artistAndSongAlerts.areAlertsEnabled();
            SiriusxmServiceManager.getInstance()
                    .getSiriusxmNotifications()
                    .notifyAllArtistSongAlertStatus(areArtistSongAlertsEnabled);
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        }
        String message = "ProfileSetting getArtistAndSongAlerts api : "
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS)
                + " status " + (areArtistSongAlertsEnabled ? SiriusxmConstants.API_RESULT_ENABLED
                : SiriusxmConstants.API_RESULT_DISABLED);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
        mLogUtility.info(SiriusServiceLogIds.ALERT_ALL_ARTIST_SONG_STATUS, message);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is used to get and notify sports team alert enabled status.
     * @return int : Status of the api call will be returned.
     */
    public int getAllSportsTeamAlertStatus() {
        TraceLog.entryLog();
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        V1UserSettings setting = new V1UserSettings() {
            @Override
            public void onResult() {
                super.onResult();
                UserSettingBool sportAlertStatus = new UserSettingBool();
                if (status() == AsyncStatus.OK
                        && getSportsReminders(sportAlertStatus) == Status.OK) {
                    boolean value = sportAlertStatus.value();
                    SiriusxmServiceManager.getInstance()
                            .getSiriusxmNotifications()
                            .notifyAllSportsTeamAlertStatus(value);
                    String message = "ProfileSetting sportAlertStatus status"
                            + (value ? SiriusxmConstants.API_RESULT_ENABLED :
                            SiriusxmConstants.API_RESULT_DISABLED);
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
                    mLogUtility.info(SiriusServiceLogIds.ALERT_ALL_SPORTS_TEAM_STATUS, message);
                } else {
                    String failMessage = "ProfileSetting getSportsReminders status FAILED";
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, failMessage);
                }
            }
        };
        if (userDataService.getUserSettingsAsync(setting).isSuccessful()) {
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getUserSettingsAsync status"
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        mLogUtility.info(SiriusServiceLogIds.ALERT_ALL_SPORTS_TEAM_STATUS,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method will get the now playing cut object.
     * @return Cut : Cut object instance when api successful otherwise null.
     */
    private Cut getNowPlayingCut() {
        boolean gotError = false;
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);

        NowPlayingLiveChannelInformation nowPlayingInformation = new NowPlayingLiveChannelInformation();
        if (!audioPlayerService.getNowPlayingLiveChannelInformation(nowPlayingInformation).isSuccessful()) {
            mLogUtility.info(SiriusServiceLogIds.ALERT_NOW_PLAY_FAIL);
            gotError = true;
        }
        Cut cut = new Cut();
        Status cutStatus = nowPlayingInformation.getCut(cut);
        if (gotError) {
            cut = null;
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "returning cut is null, got error");
        }
        mLogUtility.info(SiriusServiceLogIds.ALERT_CUT_STATUS, cutStatus.toString());
        return cut;
    }

    /**
     * @brief  This method is used to get the team alert details.
     * @param  nowPlayingSportsTeamAlertInfo : Object for now playing sports team info.
     * @param  arrayMap : Map containing league and team id of teams whose alert is enabled.
     * @param  isHome : Boolean which specified home of away team.
     * @return SportsTeam : Object which returned for calling the api.
     */
    private SportsTeam getAlertTeamDetails(final NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo,
                                           ArrayMap<Integer, ArraySet<Integer>> arrayMap,
                                           final boolean isHome) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.ALERT_GET_TEAM_DETAILS_ENTRY);
        SportsTeam sportsTeam = new SportsTeam() {
            @Override
            public void onResult() {
                super.onResult();
                SportsTeamAlertInfo sportsTeamAlertInfo = new SportsTeamAlertInfo();
                TraceLog.log(Log.INFO, TAG, (isHome ? "Home" : "Away")
                        + " team detail: onResult with status: " + status());
                if (status() == AsyncStatus.OK && !isNull()) {
                    sportsTeamAlertInfo.setName(name());
                    sportsTeamAlertInfo.setNickName(nickname());
                    sportsTeamAlertInfo.setIsFavourite(isFavorite());
                    if (arrayMap.containsKey(leagueId())) {
                        ArraySet<Integer> set = arrayMap.get(leagueId());
                        if (set != null && set.contains(teamId())) {
                            sportsTeamAlertInfo.setIsFlashEnabled(true);
                        }
                    }

                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            "IsAddedAlert"
                                    + " teamId: " + teamId()
                                    + " leagueId: " + leagueId()
                                    + " leagueId: " + leagueId()
                                    + " isFlashEnabled: " + sportsTeamAlertInfo.isFlashEnabled()
                                    + arrayMap.toString());
                    sportsTeamAlertInfo.setTeamId(teamId());
                    sportsTeamAlertInfo.setLeagueId(leagueId());
                    sportsTeamAlertInfo.setAbbreviation(abbreviation());
                    setHomeAwayTeam(isHome, nowPlayingSportsTeamAlertInfo, sportsTeamAlertInfo);
                    AsyncResult<String> callback = new AsyncResult<String>() {
                        @Override
                        public void success(String value) {
                            String statusMsg = (isHome ? "Home" : "Away");
                            setHomeAwayTeam(isHome, nowPlayingSportsTeamAlertInfo);
                            TraceLog.log(Log.INFO, TAG, statusMsg);
                            mLogUtility.info(SiriusServiceLogIds.ALERT_GET_SPORTS_ALERT_LOGO_STATUS,
                                    " getAlertTeamDetails() " + statusMsg);
                            setHomeAwayTeamLogoUriString(isHome, nowPlayingSportsTeamAlertInfo, value);
                            checkAndNotifyCurrentSportsDetails(nowPlayingSportsTeamAlertInfo);
                        }
                    };
                    FwImages.getSportsTeamLogo(this, callback, null);
                }
            }
        };
        TraceLog.exitLog();
        return sportsTeam;
    }

    /**
     * @brief  This method is used to set the team alert details.
     * @param  nowPlayingSportsTeamAlertInfo : Object for now playing sports team info.
     * @param  status : Imageset get status.
     * @param  isHome : Boolean which specified home of away team.
     * @param  async : Object of AsyncStatus.
     */
    private void notifyCurrentSportsDetails(boolean isHome, Status status,
                             NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo, AsyncStatus async) {
        String statusMsg = (isHome ? "Home" : "Away");
        TraceLog.log(Log.INFO, TAG, statusMsg + "getImageDatorSelectorAsync" + async.toString());
        if (status == Status.OK) {
            mLogUtility.info(SiriusServiceLogIds.ALERT_GET_TEAM_DETAILS_STATUS_SUCCESS,
                    statusMsg + "team getting image in progress");
        } else {
            mLogUtility.info(SiriusServiceLogIds.ALERT_GET_TEAM_DETAILS_STATUS_FAIL,
                    statusMsg);

            setHomeAwayTeam(isHome, nowPlayingSportsTeamAlertInfo);
            checkAndNotifyCurrentSportsDetails(nowPlayingSportsTeamAlertInfo);
        }
    }

    /**
     * @brief  This method is used to set the team alert details.
     * @param  nowPlayingSportsTeamAlertInfo : Object for now playing sports team info.
     * @param  sportsTeamAlertInfo : Home or Away team info.
     * @param  isHome : Boolean which specified home of away team.
     */
    private void setHomeAwayTeam(boolean isHome, NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo,
                                 SportsTeamAlertInfo sportsTeamAlertInfo) {
        if (isHome) {
            nowPlayingSportsTeamAlertInfo.setHomeTeam(sportsTeamAlertInfo);
        } else {
            nowPlayingSportsTeamAlertInfo.setAwayTeam(sportsTeamAlertInfo);
        }
    }

    /**
     * @brief  This method is used to set the team alert details.
     * @param  nowPlayingSportsTeamAlertInfo : Object for now playing sports team info.
     * @param  isHome : Boolean which specified home of away team.
     */
    private void setHomeAwayTeam(boolean isHome, NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo) {
        if (isHome) {
            nowPlayingSportsTeamAlertInfo.setIsSetHomeTeam(true);
        } else {
            nowPlayingSportsTeamAlertInfo.setIsSetAwayTeam(true);
        }
    }

    /**
     * @brief  This method is used get the sports team alert logos.
     * @param  nowPlayingSportsTeamAlertInfo : Sport team alert info object.
     * @param  teamId : The team Id.
     * @return VectorUnsignedChar : object for getting image.
     */
    private VectorUnsignedChar getSportTeamAlertLogo(
            final NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo,
            final int teamId,
            final int leagueId,
            final boolean isHome) {
        VectorUnsignedChar imageData = new VectorUnsignedChar() {
            @Override
            public void onResult() {
                super.onResult();
                String statusMsg = (isHome ? "Home" : "Away");
                TraceLog.log(Log.INFO, TAG, statusMsg
                        + " team logo onResult with status: " + status());
                mLogUtility.info(SiriusServiceLogIds.ALERT_GET_SPORTS_ALERT_LOGO_STATUS,
                        " getSportTeamAlertLogo() " + statusMsg);
                setHomeAwayTeam(isHome, nowPlayingSportsTeamAlertInfo);
                if (status() == AsyncStatus.OK) {
                    final String fileName = SPORTS_TEAM + leagueId + teamId + FORMAT_JPG;
                    Bitmap channelLogoImage = convertToBitmap(this);
                    saveImage(channelLogoImage, fileName, SPORTS_DIRECTORY_PATH);
                    String uriString = SiriusxmObjectConverter.getUriFromFile(
                            fileName,
                            SPORTS_DIRECTORY_PATH).toString();
                    setHomeAwayTeamLogoUriString(isHome, nowPlayingSportsTeamAlertInfo, uriString);
                }
                checkAndNotifyCurrentSportsDetails(nowPlayingSportsTeamAlertInfo);
            }
        };
        return imageData;
    }

    /**
     * @brief  This method is used to set the team alert details.
     * @param  isHome : Boolean which specified home of away team.
     * @param  nowPlayingSportsTeamAlertInfo : Object for now playing sports team info.
     * @param uriString : Logo uri string.
     */
    private void setHomeAwayTeamLogoUriString(boolean isHome,
                                              NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo,
                                              String uriString) {
        if (isHome) {
            if (nowPlayingSportsTeamAlertInfo.getHomeTeam() != null) {
                nowPlayingSportsTeamAlertInfo.getHomeTeam().setLogoUriString(uriString);
            }
        } else {
            if (nowPlayingSportsTeamAlertInfo.getAwayTeam() != null) {
                nowPlayingSportsTeamAlertInfo.getAwayTeam().setLogoUriString(uriString);
            }
        }
    }

    /**
     * @brief This method will check the required methods are filled and will notify if ready.
     * @param nowPlayingSportsTeamAlertInfo : Objects which holds data to be notified.
     */
    private void checkAndNotifyCurrentSportsDetails(NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo) {
        TraceLog.entryLog();
        if (nowPlayingSportsTeamAlertInfo.isReady()) {
            TraceLog.log(Log.INFO, TAG, "Current sport alert details : " + nowPlayingSportsTeamAlertInfo.toString());
            SiriusxmServiceManager.getInstance()
                    .getSiriusxmNotifications()
                    .notifyCurrentSportsAlertInfo(nowPlayingSportsTeamAlertInfo);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to fetch the all league list.
     * @param  asyncResult : Object which used to notify as callback.
     * @return Integer     : Status of the api call will be returned.
     */
    private int getSportsLeagueList(final AsyncResult<VectorSportsLeague> asyncResult) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.ALERT_GET_SPORTS_LEAGUE_LIST_ENTRY);
        final ISportsService sportsService = ServiceUtil.getSportsService(mServiceManager);
        SportsLeaguesList sportsLeaguesList = new SportsLeaguesList() {
            @Override
            public void onResult() {
                super.onResult();
                VectorSportsLeague leagueList = new VectorSportsLeague();
                if (leagues(leagueList) == Status.OK) {
                    TraceLog.log(Log.INFO, TAG, "leagues(leagueList): success");
                } else {
                    TraceLog.log(Log.INFO, TAG, "leagues(leagueList): failed");
                }
                TraceLog.log(Log.INFO, TAG, "SportsLeaguesList: onResult with status: " + status());
                if (status() == AsyncStatus.OK && !isNull()) {
                    asyncResult.success(leagueList);
                } else {
                    asyncResult.failed();
                }
            }
        };
        boolean status = sportsService.getLeagueListAsync(sportsLeaguesList).isSuccessful();
        TraceLog.exitLog();
        return status ? SiriusxmConstants.ApiResult.RESULT_SUCCESS
                : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is called to get the sports team list against a league.
     * @param league      : The league emma object.
     * @param asyncResult : Object which used to notify as callback.
     */
    private void getSportsTeamList(SportsLeague league, final AsyncResult<VectorSportsTeam> asyncResult) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.ALERT_GET_SPORTS_TEAM_LIST_ENTRY);
        VectorSportsTeam vectorSportsTeam = new VectorSportsTeam();
        Status status = league.teams(vectorSportsTeam);
        if (status == Status.OK && !vectorSportsTeam.isNull()) {
            asyncResult.success(vectorSportsTeam);
        } else {
            asyncResult.failed();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is used to get sports team and will add team or remove team alert.
     * @param  teamId       : The team id which sports team to be added or removed.
     * @param  isAdd        : The boolean which specify operation add or remove.
     * @param  state        : Notification disable or enable state.
     * @param  position     : Selected position.
     * @return AsyncResult  : Object which used to notify as callback.
     */
    private AsyncResult<VectorSportsTeam> getAsyncResultForSportsTeam(final int teamId,
                                                                      final boolean isAdd,
                                                                      final boolean state,
                                                                      final int position) {
        return new AsyncResult<VectorSportsTeam>() {
            @Override
            public void success(VectorSportsTeam vectorSportsTeam) {
                long size = vectorSportsTeam.size();
                for (int i = 0; i < size; i++) {
                    SportsTeam sportsTeam = vectorSportsTeam.at(i);
                    if (sportsTeam.teamId() == teamId) {
                        String addStatus = (isAdd ? "] adding." : "] removing.");
                        String stateStatus = (state ? SiriusxmConstants.API_RESULT_ENABLED :
                                SiriusxmConstants.API_RESULT_DISABLED);
                        TraceLog.log(Log.INFO, TAG, "SportsTeam found ["
                                + teamId + addStatus + "flash to be: " + stateStatus);
                        mLogUtility.info(SiriusServiceLogIds.SXM_ASYNC_RESULT_SPORTS_TEAM_API_STATUS,
                                "SportsTeam found [" + teamId + addStatus
                                        + "flash to be: " + stateStatus);
                        addOrRemoveSportsTeamAlert(sportsTeam, isAdd, state, position);
                        break;
                    }
                }
            }
        };
    }

    /**
     * @brief  This method is used to print the Trace log and Log dog.
     * @param  sportsTeam   : Object for the SportsTeam class.
     * @param  isAdd        : The boolean which specify operation add or remove.
     * @param  state        : Notification disable or enable state.
     * @param  position     : Selected position.
     */
    private void addOrRemoveSportsTeamAlert(SportsTeam sportsTeam, boolean isAdd, boolean state,
                                            int position) {
        if (isAdd) {
            addSportTeamAlert(sportsTeam, state, position);
        } else {
            removeSportTeamAlert(sportsTeam, position);
        }
    }

    /**
     * @brief This method is called to add sports team to alerts.
     * @param sportsTeam : Sports team to be added.
     * @param state      : Notification disable or enable state.
     * @param  position  : Selected position.
     */
    private void addSportTeamAlert(SportsTeam sportsTeam, boolean state, int position) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.ALERT_ADD_SPORTS_TEAM_ENTRY);
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        SportsAlertItem sportsFavoriteItem = new SportsAlertItem(sportsTeam,
                new Bool(false),
                new Bool(state));
        SportsAlerts sportsFavorites = new SportsAlerts() {
            @Override
            public void onResult() {
                super.onResult();
                TraceLog.log(Log.INFO, TAG, "addSportsFavoriteItemAsync: onResult with status: " + status());
                notifySportsAlert(position, status());
                VectorSportsFavoriteItem fav = new VectorSportsFavoriteItem();
                if (getFavorites(fav) == Status.OK && !fav.isNull()) {
                    notifyAllSportsTeamAlerts(fav, false, false);
                } else {
                    String status = "addSportTeamAlert: getFavorites: failed";
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, status);
                }
            }
        };
        int status;
        if (userDataService.addSportsFavoriteItemAsync(sportsFavoriteItem, sportsFavorites).isSuccessful()) {
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        } else {
            status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "addSportsFavoriteItemAsync status"
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        mLogUtility.info(SiriusServiceLogIds.ALERT_ADD_SPORTS_TEAM_STATUS,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to notify HMI if sports alert is added or removed.
     * @param position : Selected position.
     * @param status   : Object of AsyncStatus
     */
    private void notifySportsAlert(int position, AsyncStatus status) {
        if (position > SiriusxmConstants.INVALID_VALUE) {
            TraceLog.log(Log.INFO, TAG, "Notify status: pos= " + position
                    + "status= " + status.toString());
            if (status == AsyncStatus.OK) {
                SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                        .onNotifySportsTeamAlertStatus(position, SiriusxmConstants
                                .ApiResult.RESULT_SUCCESS);
            } else {
                SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                        .onNotifySportsTeamAlertStatus(position, SiriusxmConstants
                                .ApiResult.RESULT_FAIL);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "notifySportsAlert() : Invalid position");
        }
    }

    /**
     * @brief This method is called to add sports team to alerts.
     * @param sportsTeam : Sports team to be added.
     * @param position   : Selected item position.
     */
    private void removeSportTeamAlert(SportsTeam sportsTeam, int position) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.ALERT_REMOVE_SPORTS_TEAM_ENTRY);
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        SportsAlertItem sportsFavoriteItem = new SportsAlertItem(sportsTeam,
                new Bool(false),
                new Bool(true));
        SportsAlerts sportsFavorites = new SportsAlerts() {
            @Override
            public void onResult() {
                super.onResult();
                TraceLog.log(Log.INFO, TAG, "removeSportsFavoriteItemAsync: onResult with status: " + status());
                notifySportsAlert(position, status());
                VectorSportsFavoriteItem fav = new VectorSportsFavoriteItem();
                if (getFavorites(fav) == Status.OK) {
                    if (fav.isNull()) {
                        String messageNull = "removeSportTeamAlert : vectorSportsFavoriteItem.isNull";
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, messageNull);
                        clearArrayMap();
                    } else {
                        notifyAllSportsTeamAlerts(fav, false, false);
                    }
                } else {
                    clearArrayMap();
                    String messageFailed = "removeSportTeamAlert: getFavorites: failed";
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, messageFailed);
                }

            }
        };
        int status;
        if (userDataService.removeSportsFavoriteItemAsync(sportsFavoriteItem, sportsFavorites).isSuccessful()) {
            removeTeamFromFavorites(sportsTeam);
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        } else {
            status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "removeSportsFavoriteItemAsync status"
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        mLogUtility.info(SiriusServiceLogIds.ALERT_REMOVE_SPORTS_TEAM_STATUS,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is used to get all sports team alert details.
     * @return Integer : Status of the api call will be returned.
     */
    private int getSportsFavoritesItems(final AsyncResult<VectorSportsFavoriteItem> asyncResult) {
        TraceLog.entryLog();
        VectorSportsFavoriteItem vectorSportsFavoriteItem = new VectorSportsFavoriteItem();
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        SportsAlerts sportsAlerts = new SportsAlerts() {
            @Override
            public void onResult() {
                super.onResult();
                String statusIsNull = (isNull() ? " TRUE " : " FALSE ");
                mLogUtility.info(SiriusServiceLogIds.ALERT_GET_SPORTS_FAV_ITEM_STATUS,
                        "getSportsFavoritesAsync " + (status() == AsyncStatus.OK ? " OK " : " FAILED "));
                mLogUtility.info(SiriusServiceLogIds.ALERT_GET_SPORTS_FAV_ITEM_ISNULL, statusIsNull);
                Status getFavoritesStatus = getFavorites(vectorSportsFavoriteItem);
                String statusMsg = (getFavoritesStatus == Status.OK ? "OK" : "Error");
                mLogUtility.info(SiriusServiceLogIds.ALERT_GET_SPORTS_FAV_ITEM_STATUS, statusMsg);
                if (status() == AsyncStatus.OK && getFavoritesStatus == Status.OK) {
                    asyncResult.success(vectorSportsFavoriteItem);
                } else {
                    asyncResult.failed();
                }

            }
        };
        int status;
        if (userDataService.getSportsFavoritesAsync(sportsAlerts).isSuccessful()) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getSportsFavoritesAsync success");
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getSportsFavoritesAsync failed");
            status = SiriusxmConstants.ApiResult.RESULT_FAIL;
            asyncResult.failed();
        }
        mLogUtility.info(SiriusServiceLogIds.ALERT_GET_SPORTS_FAV_TEMS_STATUS,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is called to parse and notify the sports team.
     * @param vectorSportsFavoriteItem : List containing sport favourite item.
     * @param requireCallback : Boolean specifies require callback.
     */
    private void notifyAllSportsTeamAlerts(
            VectorSportsFavoriteItem vectorSportsFavoriteItem, boolean requireCallback, boolean requireLogoUpdate) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.ALERT_NOTIFY_ALL_SPORTS_ALERTS_ENTRY);
        long size = vectorSportsFavoriteItem.size();
        Counter counter = new Counter(size);
        ArrayList<SportsTeamAlertInfo> list = new ArrayList<>();
        clearArrayMap();
        mLogUtility.info(SiriusServiceLogIds.ALERT_NOTIFY_ALL_SPORTS_ALERTS_GET_SPORTS_TEAM, "Count " + size);
        for (int i = 0; i < size; i++) {
            SportsAlertItem item = new SportsAlertItem(vectorSportsFavoriteItem.at(i));
            SportsTeam sportsTeam = new SportsTeam();
            boolean status = item.getSportsTeam(sportsTeam) == Status.OK;
            if (status) {
                if (requireCallback) {
                    setupCallBack(sportsTeam, list, requireLogoUpdate, counter, i, item);
                }
                if (!mArrayMap.containsKey(sportsTeam.leagueId())
                        || mArrayMap.get(sportsTeam.leagueId()) == null) {
                    mArrayMap.put(sportsTeam.leagueId(), new ArraySet<>());
                }
                mArrayMap.get(sportsTeam.leagueId()).add(sportsTeam.teamId());
            } else {
                TraceLog.log(Log.INFO, TAG, "item.getSportsTeam(sportsTeam) failed.");
            }
            mLogUtility.info(SiriusServiceLogIds.ALERT_NOTIFY_ALL_SPORTS_ALERTS_GET_SPORTS_TEAM,
                    (status ? "OK" : "Error"));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to setup the sports team alert info.
     * @param sportsTeam : Contains sport team information..
     * @param list : Sports team alert info list.
     * @param requireLogoUpdate : boolean to check logo update erequire or not.
     * @param counter : Count the items.
     * @param index : Current item position.
     * @param item : Sports alert item.
     */
    private void setupCallBack(SportsTeam sportsTeam, ArrayList<SportsTeamAlertInfo> list,
                                   boolean requireLogoUpdate, Counter counter, int index, SportsAlertItem item) {
        SportsTeamAlertInfo sportsTeamAlertInfo = new SportsTeamAlertInfo();
        sportsTeamAlertInfo.setTeamId(sportsTeam.teamId());
        sportsTeamAlertInfo.setLeagueId(sportsTeam.leagueId());
        sportsTeamAlertInfo.setIsFavourite(sportsTeam.isFavorite());
        sportsTeamAlertInfo.setIsFlashEnabled(item.sportsNotificationEnabled());
        sportsTeamAlertInfo.setName(sportsTeam.name());
        sportsTeamAlertInfo.setAbbreviation(sportsTeam.abbreviation());
        sportsTeamAlertInfo.setNickName(sportsTeam.nickname());
        list.add(sportsTeamAlertInfo);
        if (!requireLogoUpdate) {
            final String fileName = SPORTS_TEAM + sportsTeam.leagueId() + sportsTeam.teamId() + FORMAT_JPG;
            String uriString = SiriusxmObjectConverter.getUriFromFile(fileName, SPORTS_DIRECTORY_PATH)
                    .toString();
            sportsTeamAlertInfo.setLogoUriString(uriString);
        }
        if (requireLogoUpdate) {
            AsyncResult<String> callback = new AsyncResult<String>() {
                @Override
                public void success(String value, Object data) {
                    counter.incrementCount();
                    int finalI = (int) data;
                    list.get(finalI).setLogoUriString(value);
                    checkAndNotifySportsTeamAlertList(counter, list);
                }
            };
            FwImages.getSportsTeamLogo(sportsTeam, callback, index);
        } else {
            counter.incrementCount();
            checkAndNotifySportsTeamAlertList(counter, list);
        }
        TraceLog.log(Log.INFO, TAG, "List[" + index + "] - " + sportsTeamAlertInfo.toString());
    }

    /**
     * @brief  This method is used get the sports team alert logos.
     * @param  list    : List of sport team alert info object.
     * @param  teamId  : Sports team id.
     * @param  finalI  : Index of the element.
     * @param  counter :The counter object.
     * @return VectorUnsignedChar : object for getting image.
     */
    private VectorUnsignedChar getSportTeamAlertLogoForList(final ArrayList<SportsTeamAlertInfo> list,
                                                            final int teamId,
                                                            final int leagueId,
                                                            final int finalI,
                                                            final Counter counter) {
        VectorUnsignedChar imageData = new VectorUnsignedChar() {
            @Override
            public void onResult() {
                super.onResult();
                counter.incrementCount();
                TraceLog.log(Log.INFO, TAG, finalI
                        + " onResult with status: " + status());
                mLogUtility.info(SiriusServiceLogIds.SXM_GET_SPORTS_TEAM_ALERT_LOGO_FOR_LIST_STATUS,
                        (status() == AsyncStatus.OK ? SiriusxmConstants.OK : SiriusxmConstants.ERROR));
                if (status() == AsyncStatus.OK) {
                    final String fileName = SPORTS_TEAM + leagueId +  teamId + FORMAT_JPG;
                    Bitmap channelLogoImage = convertToBitmap(this);
                    saveImage(channelLogoImage, fileName, SPORTS_DIRECTORY_PATH);
                    String uriString = SiriusxmObjectConverter.getUriFromFile(
                            fileName,
                            SPORTS_DIRECTORY_PATH).toString();
                    // Add uriString to the list if required.
                    list.get(finalI).setLogoUriString(uriString);
                }
                checkAndNotifySportsTeamAlertList(counter, list);
            }
        };
        return imageData;
    }

    /**
     * @brief This method is used to check and notify sports team alert list.
     * @param counter : The counter which used to check all object filled or not.
     * @param list    : List used to save sports team info.
     */
    private void checkAndNotifySportsTeamAlertList(Counter counter, ArrayList<SportsTeamAlertInfo> list) {
        TraceLog.entryLog();
        String sportsTeamAlertlistLogString;
        if (counter.isLimitReached()) {
            sportsTeamAlertlistLogString = "checkAndNotifySportsTeamAlertList notify called";
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .notifySportsTeamAlertList(list);
        } else {
            sportsTeamAlertlistLogString = "checkAndNotifySportsTeamAlertList object not filled completely";
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, sportsTeamAlertlistLogString);
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFY_SPORTS_TEAM_ALERT_LIST, sportsTeamAlertlistLogString);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to check and notify sports league list.
     * @param counter : The counter which used to check all object filled or not.
     * @param list    : List used to save sports team info.
     */
    private void checkAndNotifyLeagueList(Counter counter, @NonNull ArrayList<LeagueInfo> list) {
        TraceLog.entryLog();
        if (counter.isLimitReached()) {
            Collections.sort(list, (leagueOne, leagueTwo) -> leagueOne.getLeagueId() - leagueTwo.getLeagueId());
            for (LeagueInfo info : list) {
                TraceLog.log(Log.INFO, TAG, "forEach item: " + info.toString());
            }
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .notifySportsLeagueList(list);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is used to get sports team async result for league id.
     * @param  leagueId : Integer league id.
     * @return Integer  : Status of the api call will be returned.
     */
    private AsyncResult<VectorSportsTeam> getAsyncResultForSportsTeamForLeague(final int leagueId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return new AsyncResult<VectorSportsTeam>() {
            @Override
            public void success(VectorSportsTeam vectorSportsTeam) {
                long size = vectorSportsTeam.size();
                Counter counter = new Counter(size);
                ArrayList<SportsTeamAlertInfo> list = new ArrayList<>();
                for (int i = 0; i < size; i++) {
                    SportsTeam sportsTeam = vectorSportsTeam.at(i);

                    SportsTeamAlertInfo sportsTeamAlertInfo = new SportsTeamAlertInfo();
                    sportsTeamAlertInfo.setTeamId(sportsTeam.teamId());
                    sportsTeamAlertInfo.setName(sportsTeam.name());
                    sportsTeamAlertInfo.setLeagueId(sportsTeam.leagueId());
                    sportsTeamAlertInfo.setAbbreviation(sportsTeam.abbreviation());
                    sportsTeamAlertInfo.setNickName(sportsTeam.nickname());
                    if (mArrayMap.containsKey(sportsTeam.leagueId())) {
                        ArraySet<Integer> set = mArrayMap.get(sportsTeam.leagueId());
                        if (set != null && set.contains(sportsTeam.teamId())) {
                            sportsTeamAlertInfo.setIsFavourite(true);
                        }
                    }
                    list.add(sportsTeamAlertInfo);
                    AsyncResult<String> callback = new AsyncResult<String>() {
                        @Override
                        public void success(String value, Object data) {
                            counter.incrementCount();
                            int finalI = (int) data;
                            list.get(finalI).setLogoUriString(value);
                            checkAndNotifySportsTeamListForLeague(counter, list, leagueId);
                        }
                    };
                    FwImages.getSportsTeamLogo(sportsTeam, callback, i);
                }
            }
        };
    }

    /**
     * @brief  This method is used get the sports league logos.
     * @param  list    : List of sport team alert info object.
     * @param  teamId  : Sports team id.
     * @param  finalI  : Index of the element.
     * @param  counter :The counter object.
     * @return VectorUnsignedChar : object for getting image.
     */
    private VectorUnsignedChar getSportTeamListLogo(final ArrayList<SportsTeamAlertInfo> list,
                                                    final int teamId,
                                                    final int finalI,
                                                    final Counter counter,
                                                    final int leagueId) {
        TraceLog.entryLog();
        VectorUnsignedChar imageData = new VectorUnsignedChar() {
            @Override
            public void onResult() {
                super.onResult();
                counter.incrementCount();
                TraceLog.log(Log.INFO, TAG, finalI + ": onResult with status: " + status());
                if (status() == AsyncStatus.OK) {
                    final String fileName = SPORTS_TEAM + leagueId + teamId + FORMAT_JPG;
                    Bitmap channelLogoImage = convertToBitmap(this);
                    saveImage(channelLogoImage, fileName, SPORTS_DIRECTORY_PATH);
                    String uriString = SiriusxmObjectConverter.getUriFromFile(
                            fileName,
                            SPORTS_DIRECTORY_PATH).toString();
                    // Add uriString to the list if required.
                    list.get(finalI).setLogoUriString(uriString);
                    mLogUtility.info(SiriusServiceLogIds.ALERT_SPORTS_LIST_LEAGUE_LOGOS, uriString);
                }
                checkAndNotifySportsTeamListForLeague(counter, list, leagueId);
            }
        };
        TraceLog.exitLog();
        return imageData;
    }

    /**
     * @brief This method is used to check and notify sports team list.
     * @param counter : The counter which used to check all object filled or not.
     * @param list    : List used to save sports team info.
     */
    private void checkAndNotifySportsTeamListForLeague(Counter counter,
                                                       ArrayList<SportsTeamAlertInfo> list,
                                                       int leagueId) {
        TraceLog.entryLog();
        if (counter.isLimitReached()) {
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .notifySportsTeamListForLeague(leagueId, list);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to toggle sports team to alerts.
     * @param sportsAlertItem : Sports team alert item to be added.
     */
    private void updateSportTeamAlert(SportsAlertItem sportsAlertItem) {
        TraceLog.entryLog();
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        SportsAlerts sportsFavorites = new SportsAlerts() {
            @Override
            public void onResult() {
                super.onResult();
                TraceLog.log(Log.INFO, TAG, "updateSportsFavoriteItemAsync: onResult with status: " + status());
                VectorSportsFavoriteItem fav = new VectorSportsFavoriteItem();
                if (getFavorites(fav) == Status.OK && !fav.isNull()) {
                    notifyAllSportsTeamAlerts(fav, true, true);
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "updateSportTeamAlert(): getFavorites: failed");
                }
            }
        };
        int status;
        if (userDataService.updateSportsFavoriteItemAsync(sportsAlertItem, sportsFavorites).isSuccessful()) {
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        } else {
            status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "updateSportsFavoriteItemAsync status"
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        mLogUtility.info(SiriusServiceLogIds.ALERT_UPDATE_SPORTS_STATUS,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        TraceLog.exitLog();
    }

    /**
     * @brief  This method will handle app link actions.
     * @param  link    : The neritic link.
     * @return Integer : Status of the api call will be returned.
     */
    private int handleNeriticApiLink(NeriticLink link) {
        int apiResult = SiriusxmConstants.ApiResult.RESULT_FAIL;
        ApiNeriticLink apiLink = new ApiNeriticLink();
        if (link.getApiNeriticLink(apiLink) == Status.OK) {
            IAudioPlayerService service = ServiceUtil.getAudioPlayerService(mServiceManager);
            SiriusxmCommonInfo.getInstance().setLoadingStateInfo(null);
            SiriusxmCommonInfo.getInstance().setIsNeriticTuning(true);
            if (service.tune(apiLink).isSuccessful()) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "IAudioPlayerService.tune(apiLink) successful");
                String wSid = apiLink.getChannelId();
                if (wSid != null && !TextUtils.isEmpty(wSid.trim())) {
                    mLogUtility.info(SiriusServiceLogIds.SXM_NERITIC_LINK_GET_CHANNELID,
                            "Wsid is not null: " + wSid);
                    saveTunedChannelData(apiLink.getChannelId());
                } else if (wSid == null) {
                    mLogUtility.info(SiriusServiceLogIds.SXM_NERITIC_LINK_GET_CHANNELID,
                            "Wsid is null");
                } else {
                    mLogUtility.info(SiriusServiceLogIds.SXM_NERITIC_LINK_GET_CHANNELID,
                            "Wsid is null/empty");
                }
                SiriusxmAudioManager.getSiriusxmAudioManagerInstance().unMuteAudio();
                SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                        .notifyScreenNavigationEvent(SiriusxmConstants.Screen.NOW_PLAYING, "");
                apiResult = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
            } else {
                SiriusxmCommonInfo.getInstance().setIsNeriticTuning(false);
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "IAudioPlayerService.tune(apiLink) failed");
            }
        } else {
            SiriusxmCommonInfo.getInstance().setIsNeriticTuning(false);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "handleNeriticApiLink Error could not get api neritic link");
        }
        mLogUtility.info(SiriusServiceLogIds.SXM_NERIC_LINK_API_STATUS, "handleNeriticApiLink :" + apiResult);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "handleNeriticApiLink apiResult: " + apiResult);
        return apiResult;
    }

    /**
     * @brief This method is used to save tuned channel info for fallback cases.
     *        Intended for fallback use only.
     * @param wSid : Current tuned channel WSID.
     */
    private void saveTunedChannelData(String wSid) {
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "ApiNeriticLink WSID:" + wSid);
        mLogUtility.info(SiriusServiceLogIds.API_NERITIC_LINK, wSid);
        IUserDataService iUserDataService = ServiceUtil.getUserDataService(mServiceManager);
        LiveChannel liveChannel = new LiveChannel();
        if (iUserDataService.getChannelByChannelSid(new StringType(wSid), liveChannel).isSuccessful()) {
            String logData = "ApiNeriticLink: saveTunedChannelData: " + liveChannel.channelNumber()
                    + " Ch name:" + liveChannel.name();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, logData);
            mLogUtility.info(SiriusServiceLogIds.API_NERITIC_LINK_DATA, logData);
        }
    }

    /**
     * @brief  This method will handle api link actions.
     * @param  link    : The neritic link.
     * @return Integer : Status of the api call will be returned.
     */
    private int handleNeriticAppLink(NeriticLink link) {
        int apiResult = SiriusxmConstants.ApiResult.RESULT_FAIL;
        AppNeriticLink appLink = new AppNeriticLink();
        if (link.getAppNeriticLink(appLink) == Status.OK) {
            String screenName = appLink.getScreen();
            String  param = null;
            apiResult = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
            if (SiriusxmConstants.Screen.DIAL_PHONE.equalsIgnoreCase(screenName)) {
                param =  appLink.getParam();
                mLogUtility.info(SiriusServiceLogIds.ALERT_DIAL_PHONE_NUM, param);
                String devceId = SiriusxmServiceManager.getInstance().getActivePhone();
                if (devceId != null) {
                    if (!(SiriusxmServiceManager.getInstance().isActiveCallAvailable())) {
                        SiriusxmServiceManager.getInstance().dial(param, devceId);
                    } else {
                        mLogUtility.info(SiriusServiceLogIds.API_NERITIC_LINK, "Call in progress");
                    }
                } else {
                    mLogUtility.info(SiriusServiceLogIds.API_NERITIC_LINK, "Active phone is null");

                }
            } else {
                mLogUtility.info(SiriusServiceLogIds.API_NERITIC_LINK, "Recieved" + screenName);
            }
            SiriusxmServiceManager.getInstance()
                    .getSiriusxmNotifications()
                    .notifyScreenNavigationEvent(screenName, param);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "handleNeriticAppLink Error could not get app neritic link");
        }
        return apiResult;
    }

    /**
     * @brief  This method is used to get the user setting object and will notify all
     *         notification status to the listeners.
     * @return UserSettings : The user setting object from emma library.
     */
    private V1UserSettings notifyAllNotificationState() {
        TraceLog.entryLog();
        V1UserSettings setting = new V1UserSettings() {
            @Override
            public void onResult() {
                super.onResult();
                UserSettingBool settingBool = new UserSettingBool();
                if (getTurnOffAllNotifications(settingBool) == Status.OK) {
                    String message = "ProfileSetting notifyAllNotificationState status"
                            + (!settingBool.value() ? SiriusxmConstants.API_RESULT_ENABLED
                            : SiriusxmConstants.API_RESULT_DISABLED);
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
                    mLogUtility.info(SiriusServiceLogIds.ALERT_NOTIFY_ALL_NOTIFICATION_STATUS, message);
                    SiriusxmServiceManager.getInstance()
                            .getSiriusxmNotifications()
                            .notifyAllNotificationStatus(!settingBool.value());
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "notifyAllNotificationState status FAILED");
                }
            }
        };
        TraceLog.exitLog();
        return setting;
    }

    /**
     * @brief  This method is used to set the current user notification visible.
     * @return Integer : Status of the api call will be returned.
     */
    public int setCurrentMessageEventVisible(int queueId) {
        TraceLog.entryLog();
        UserNotification message = NotificationQueueManger.getInstance().getQueueValue(queueId);
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        if (message != null && !message.isNull()) {
            if (NotificationQueueManger.getInstance().isIvsmMessage(message)) {
                ISatSystemService iSatSystemService = ServiceUtil.getSatSystemService(mServiceManager);
                StatusCode playAudioStatus = iSatSystemService.playIvsmAudio();
                mLogUtility.info(SiriusServiceLogIds.SXM_AUDIO_PLAY_STATUS, "IvsmPlayAudioStatus "
                        + (playAudioStatus.isSuccessful()
                        ? "SUCCESS" : "FAILED"));
            }
            status = message.updateNotificationState(
                    new NotificationStateType(UserNotification.NotificationState.Visible)) == Status.OK
                    ? SiriusxmConstants.ApiResult.RESULT_SUCCESS : SiriusxmConstants.ApiResult.RESULT_FAIL;
        }
        String statusMessage = status == SiriusxmConstants.ApiResult.RESULT_SUCCESS
                ? SiriusxmConstants.API_RESULT_SUCCESS : SiriusxmConstants.API_RESULT_FAIL;
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "setCurrentMessageEventVisible " + statusMessage);
        mLogUtility.info(SiriusServiceLogIds.ALERT_SET_CURRENT_MSSG_EVENT_STATUS, statusMessage);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is called to clear a initialize new map.
     */
    private void clearArrayMap() {
        mArrayMap = new ArrayMap<>();
    }
}
