/**
 * @file SiriusxmObjectConverter.java
 * @brief This is the class for converting siriusxm framework object to
 * siriusxm service objects and vice-versa.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Archana
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import static android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.custom.FileProvider.getUriForFile;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.Preset.getIndexFromKey;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.NOW_PLAYING_DIRECTORY;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.INVALID_INDEX;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.TAG;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.custom.FileProvider;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.AsyncResult;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.Counter;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.FileUtils;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmAudioManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ForYouInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PlayHeadControl;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmChannelContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.Album;
import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.Banner;
import com.siriusxm.emma.generated.Category;
import com.siriusxm.emma.generated.Cut;
import com.siriusxm.emma.generated.DateTime;
import com.siriusxm.emma.generated.FavoriteItem;
import com.siriusxm.emma.generated.Favorites;
import com.siriusxm.emma.generated.ISportsService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ImageSet;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.NowPlayingBaseInformation;
import com.siriusxm.emma.generated.NowPlayingLiveChannelInformation;
import com.siriusxm.emma.generated.NowPlayingSportsChannelInformation;
import com.siriusxm.emma.generated.SATSubscriptionStatus;
import com.siriusxm.emma.generated.ScalarSportsEventPossession;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.SportsAiring;
import com.siriusxm.emma.generated.SportsAiringBias;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.SportsEventPossession;
import com.siriusxm.emma.generated.SportsEventState;
import com.siriusxm.emma.generated.SportsLeague;
import com.siriusxm.emma.generated.SportsTeam;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StringType;
import com.siriusxm.emma.generated.SuperCategory;
import com.siriusxm.emma.generated.UserData;
import com.siriusxm.emma.generated.VectorArtist;
import com.siriusxm.emma.generated.VectorFavoriteItem;
import com.siriusxm.emma.generated.VectorLiveChannel;
import com.siriusxm.emma.generated.VectorSportsAiring;
import com.siriusxm.emma.generated.VectorSportsEvent;
import com.siriusxm.emma.generated.VectorUnsignedChar;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;

/**
 * @brief Class for converting siriusxm framework and siriusxm service objects.
 */
public class SiriusxmObjectConverter {

    /**
     * Member variable for keeping the instance of SiriusxmObjectConverter.
     */
    private static SiriusxmObjectConverter sSiriusxmObjectConverter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;


    /**
     * @brief Enum constants for the type of images.
     */
    public enum ImageType {
        CHANNEL_LOGO, ALBUM_ART, BACKGROUND, HOME_LOGO, VISITOR_LOGO, LIST_ITEM_LOGO
    }

    /**
     * @brief This is the constructor of SiriusxmObjectConverter
     */
    public SiriusxmObjectConverter() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
    }

    /**
     * @brief  This method is called to get the SiriusxmObjectConverter instance.
     * @return SiriusxmObjectConverter : Returns the SiriusxmObjectConverter instance.
     */
    public static synchronized SiriusxmObjectConverter getInstance() {
        TraceLog.entryLog();
        if (sSiriusxmObjectConverter == null) {
            sSiriusxmObjectConverter = new SiriusxmObjectConverter();
        }
        TraceLog.exitLog();
        return sSiriusxmObjectConverter;
    }

    /**
     * @brief  This method converts LiveChannel and NowplayingInformation to ChannelInfo.
     * @param  liveChannel  : Instance of LiveChannel.
     * @param  info         : MetaData details details.
     * @param  fencingToken : fencing token for async calls.
     */
    public void convertToChannelInfo(
            LiveChannel liveChannel,
            NowPlayingLiveChannelInformation info, long fencingToken) {
        TraceLog.entryLog();
        // Clear NOW_PLAYING_DIRECTORY removed as part of CACAQ-20359.
        mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_CONVERT_TO_CHANNEL_INFO_ENTRY);
        if (liveChannel != null) {
            fetchChannelInfoAndNotify(liveChannel, SiriusxmConstants.ChannelType.LIVE, fencingToken);
            MetadataInfo metadataInfo = new MetadataInfo();
            metadataInfo.setChannelType(SiriusxmConstants.ChannelType.LIVE);
            if (info != null) {
                metadataInfo.setBackwardSkipAllowed(info.isBackwardSkipAllowed());
                metadataInfo.setForwardSkipAllowed(info.isForwardSkipAllowed());
                metadataInfo.setChannelCategory(liveChannel.getCategoryName());
                ImageSet albumArtImageSet = getImageSetForAlbum(info, metadataInfo);
                AsyncResult<String> metadataCallback = new AsyncResult<String>() {
                    @Override
                    public void success(String value) {
                        if (fencingToken == SiriusxmCommonInfo.getInstance().getFencingToken()) {
                            boolean isAudioAvailable = SiriusxmCommonInfo.getInstance().isAudioAvailable();
                            TraceLog.log(Log.INFO, TAG,
                                    "isAudioAvailable: " + isAudioAvailable);
                            if (!SiriusxmCommonInfo.getInstance().isEnableVolumeChange() && isAudioAvailable) {
                                SiriusxmAudioManager.getSiriusxmAudioManagerInstance().enableVolumeChange();
                            }
                            metadataInfo.setAlbumArt(value);
                            SiriusxmServiceManager.getInstance()
                                    .getSiriusxmNotifications().notifyMetaDataChange(metadataInfo);
                            SiriusxmCommonInfo.getInstance().setMetadataInfo(metadataInfo);
                            TraceLog.log(Log.INFO, TAG,
                                    "Notifying metadata info: " + metadataInfo.toString());
                        }
                    }
                };
                FwImages.getImage(albumArtImageSet,
                        FwImages.getImageSelector(SiriusxmConstants.ImageSelector.ALBUM_IMAGE_MEDIUM),
                        SxmConstants.ALBUM_ART + SxmConstants.FORMAT_JPG,
                        NOW_PLAYING_DIRECTORY, metadataCallback);
            } else {
                TraceLog.log(Log.INFO, TAG, "NowPlayingLiveChannelInformation is null");
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "NowPlayingLiveChannelInformation is null");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "liveChannel is null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "liveChannel is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify channel info.
     * @param fencingToken : Now playing fencing token.
     * @param channelInfo : Current channel info.
     * @param counter : Counter object.
     */
    private void notifyChannelInfo(long fencingToken, ChannelInfo channelInfo,
                                   ChannelInfo currentChannelInfo, Counter counter) {
        counter.incrementCount();
        if (fencingToken == SiriusxmCommonInfo.getInstance().getFencingToken() && counter.isLimitReached()) {
            TraceLog.log(Log.INFO, TAG, "Notifying channel info: " + channelInfo.toString());
            mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_CONVERT_TO_CHANNEL_INFO, channelInfo.toString());
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications().notifyCurrentChannelChange(channelInfo);
            SiriusxmCommonInfo.getInstance().setCurrentChannelInfo(channelInfo);
            SiriusxmCommonInfo.getInstance().setChannelInfoForDirectTune(currentChannelInfo);
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .onNotifyLogoUpdateEvent(SiriusxmConstants.LogoItem.CATEGORY);
            SiriusxmCommonInfo.getInstance().setChannelTunedStatus(false);
        }
    }

    /**
     * @brief  Method is used to get the image set for album.
     * @param  info : Now playing channel information.
     * @param  metadataInfo : Object for MetadataInfo class.
     * @return ImageSet : Object of ImageSet
     */
    private ImageSet getImageSetForAlbum(NowPlayingLiveChannelInformation info, MetadataInfo metadataInfo) {
        Album album = new Album();
        Cut cut = new Cut();
        ImageSet albumArtImageSet = null;
        if (info != null && info.getCut(cut) == Status.OK) {
            setArtistAndTrack(cut, metadataInfo);
            if (cut.getAlbum(album) == Status.OK) {
                albumArtImageSet = new ImageSet();
                if (album.getImageSet(albumArtImageSet) != Status.OK) {
                    TraceLog.log(Log.INFO, TAG, "Could not get image set for album");
                    // Assign null if image set fetch is not successful
                    albumArtImageSet = null;
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "info is null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "getImageSetForAlbum() : info is null");
        }
        return albumArtImageSet;
    }

    /**
     * @brief  This method converts sport events to ChannelInfo.
     * @param  info         : NowPlayingSportsChannelInformation variable which holds.
     *                        the now playing information.
     * @param  sportsEvent  : SportsEvent variable which holds the sports meta data.
     * @param  liveChannel  : Live channel information.
     * @param  fencingToken : Fencing token for async calls.
     */
    public void convertToSportsChannelInfo(
            NowPlayingSportsChannelInformation info,
            SportsEvent sportsEvent,
            LiveChannel liveChannel, long fencingToken) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_CONVERT_TO_SPORTS_CHANNEL_INFO_ENTRY);
        // Clear NOW_PLAYING_DIRECTORY removed as part of CACAQ-20359.
        fetchChannelInfoAndNotify(liveChannel, SiriusxmConstants.ChannelType.SPORTS, fencingToken);
        MetadataInfo metadataInfo = new MetadataInfo();
        metadataInfo.setChannelType(SiriusxmConstants.ChannelType.SPORTS);
        metadataInfo.setGameVisitorScore(String.valueOf(sportsEvent.awayTeamScore()));
        metadataInfo.setGameHomeScore(String.valueOf(sportsEvent.homeTeamScore()));
        metadataInfo.setGameTime(sportsEvent.getCurrentDivisionDisplayString());
        metadataInfo.setSportsType(sportsEvent.title());
        if (sportsEvent.state() != null && sportsEvent.state().get() != null) {
            metadataInfo.setGameState(sportsEvent.state().get().toString());
        }
        //EventPossession
        ScalarSportsEventPossession scalarSportsEventPossession = sportsEvent.possesion();
        if ((!scalarSportsEventPossession.isNull())) {
            SportsEventPossession possession = scalarSportsEventPossession.get();
            if (possession == SportsEventPossession.AwayTeam) {
                metadataInfo.setPossessionStatus(SiriusxmConstants.BallPossession.AWAY);
            } else if (possession == SportsEventPossession.HomeTeam) {
                metadataInfo.setPossessionStatus(SiriusxmConstants.BallPossession.HOME);
            } else {
                metadataInfo.setPossessionStatus(SiriusxmConstants.BallPossession.NATIONAL);
            }
        }
        // Audio Feed Status.
        setAudioFeedStatus(sportsEvent, metadataInfo, liveChannel.channelNumber());
        // Top Bottom Indicator.
        setTopBottomStatus(sportsEvent, metadataInfo);
        Cut cut = new Cut();
        if (info.getCut(cut) == Status.OK) {
            setArtistAndTrack(cut, metadataInfo);
        }
        metadataInfo.setChannelCategory(liveChannel.getCategoryName());
        metadataInfo.setBackwardSkipAllowed(info.isBackwardSkipAllowed());
        metadataInfo.setForwardSkipAllowed(info.isForwardSkipAllowed());
        TraceLog.log(Log.INFO, TAG, "isBackwardSkipAllowed " + info.isBackwardSkipAllowed());
        TraceLog.log(Log.INFO, TAG, "isForwardSkipAllowed " + info.isForwardSkipAllowed());
        // Async notify functions below
        AsyncResult<Boolean> asyncResult = new AsyncResult<Boolean>() {
            @Override
            public void success(Boolean value) {
                if (fencingToken == SiriusxmCommonInfo.getInstance().getFencingToken()) {
                    boolean isAudioAvailable = SiriusxmCommonInfo.getInstance().isAudioAvailable();
                    TraceLog.log(Log.INFO, TAG,
                            "isAudioAvailable: " + isAudioAvailable);
                    if (!SiriusxmCommonInfo.getInstance().isEnableVolumeChange() && isAudioAvailable) {
                        SiriusxmAudioManager.getSiriusxmAudioManagerInstance().enableVolumeChange();
                    }
                    checkAndNotifySportsMetaData(metadataInfo);
                }
            }
        };
        handleAsyncHomeTeamData(sportsEvent, metadataInfo, fencingToken, asyncResult);
        handleAsyncVisitorTeamData(sportsEvent, metadataInfo, fencingToken, asyncResult);
        handleLeagueLogo(sportsEvent, metadataInfo, fencingToken, asyncResult);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to fetch channel info for current now playing update.
     * @param liveChannel : Emma live channel object.
     * @param type : Current now playing channel type.
     * @param fencingToken : Current now playing token.
     */
    private void fetchChannelInfoAndNotify(LiveChannel liveChannel, int type, long fencingToken) {
        TraceLog.entryLog();
        ChannelInfo channelInfo = getChannelInfo(liveChannel);
        channelInfo.setChannelIndex(getChannelIndex(liveChannel.channelNumber(), false));
        channelInfo.setChannelType(type);
        Counter counter = new Counter(SiriusxmConstants.INDEX_TWO);
        // Channel info calculated from all channel list.
        ChannelInfo allChListChInfo = getChannelInfo(liveChannel);
        allChListChInfo.setChannelIndex(getChannelIndex(liveChannel.channelNumber(), true));
        allChListChInfo.setChannelType(type);

        AsyncResult<String> backgroundAsyncResult = new AsyncResult<String>() {
            @Override
            public void success(String value) {
                channelInfo.setCategoryBackground(value);
                notifyChannelInfo(fencingToken, channelInfo, allChListChInfo, counter);
            }
        };
        getChannelBackground(liveChannel, backgroundAsyncResult);
        FwImages.getChannelLogo(liveChannel, new AsyncResult<String>() {
            @Override
            public void success(String value) {
                notifyChannelInfo(fencingToken, channelInfo, allChListChInfo, counter);
            }
        }, false, null);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get background from live channel.
     * @param liveChannel : Emma live channel object.
     * @param asyncResult : Async result callback object.
     */
    private void getChannelBackground(LiveChannel liveChannel, AsyncResult<String> asyncResult) {
        TraceLog.entryLog();
        Category category = new Category();
        ImageSet categoryImageSet = new ImageSet();
        if (liveChannel.getPrimaryCategory(category) != Status.OK
                || category.getImageSet(categoryImageSet) != Status.OK) {
            categoryImageSet = null;
        }
        FwImages.getImage(categoryImageSet,
                FwImages.getImageSelector(SiriusxmConstants.ImageSelector.CATEGORY_BACKGROUND_LANDSCAPE),
                SxmConstants.BACKGROUND + SxmConstants.FORMAT_JPG,
                NOW_PLAYING_DIRECTORY,
                asyncResult);
        TraceLog.exitLog();
    }

    /**
     * @brief This method set track name and artist in metadata info.
     * @param cut          : Now playing information object cut.
     * @param metadataInfo : Meta data info object.
     */
    private void setArtistAndTrack(Cut cut, MetadataInfo metadataInfo) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_SET_ARTIST_TRACK_ENTRY);
        Album album = new Album();
        String artistName = "";
        String trackName = "";
        trackName = cut.title();
        if (cut.getAlbum(album) == Status.OK) {
            VectorArtist artists = new VectorArtist();
            if (cut.getArtists(artists) == Status.OK && !artists.empty()
                    && !artists.front().isNull()) {
                artistName = artists.front().name();
            }
        }
        metadataInfo.setTrackName(trackName);
        metadataInfo.setArtistName(artistName);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to convert current division to sxm identifiers.
     * @param sportsEvent  : The current sports event.
     * @param metadataInfo : The current metadata.
     */
    private void setTopBottomStatus(SportsEvent sportsEvent, MetadataInfo metadataInfo) {
        TraceLog.entryLog();
        String currentDivision = sportsEvent.currentDivision();
        int result = SiriusxmConstants.TopBottom.ERROR;
        if (!TextUtils.isEmpty(currentDivision)) {
            TraceLog.log(Log.INFO, TAG, "Current Division : " + currentDivision);
            mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_CURRENT_DIVISION, currentDivision);
            switch (currentDivision.charAt(0)) {
                case 'T':
                    result = SiriusxmConstants.TopBottom.TOP;
                    break;
                case 'M':
                    result = SiriusxmConstants.TopBottom.MIDDLE;
                    break;
                case 'B':
                    result = SiriusxmConstants.TopBottom.BOTTOM;
                    break;
                case 'E':
                    result = SiriusxmConstants.TopBottom.END;
                    break;
                case 'F':
                    result = SiriusxmConstants.TopBottom.FINAL;
                    break;
                default:
                    result = SiriusxmConstants.TopBottom.ERROR;
                    break;
            }
        }
        metadataInfo.setTopBottomStatus(result);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to find audio feed from sports airing.
     * @param sportsEvent          : The current sports event.
     * @param metadataInfo         : The current metadata.
     * @param currentChannelNumber : The current channel number.
     */
    private void setAudioFeedStatus(SportsEvent sportsEvent, MetadataInfo metadataInfo, long currentChannelNumber) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_AUDIO_FEED_STATUS_ENTRY);
        VectorSportsAiring vector = new VectorSportsAiring();
        long awayChannelNumber = -1;
        long homeChannelNumber = -1;
        if (sportsEvent.getAirings(vector) == Status.OK
                && !vector.isNull() && !vector.front().isNull()) {
            long size = vector.size();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "VectorSportsAiring size : " + size);
            for (int i = 0; i < size; i++) {
                SportsAiring sportsAiring = vector.at(i);
                SportsAiringBias bias = sportsAiring.bias().get();
                LiveChannel liveChannel = new LiveChannel();
                if (sportsAiring.getChannel(liveChannel) == Status.OK) {
                    setMetadataAudioFeedStatus(liveChannel, currentChannelNumber, bias, metadataInfo);
                    if (awayChannelNumber == -1
                            && SportsAiringBias.AwayTeamChannel.toString().equalsIgnoreCase(bias.toString())) {
                        awayChannelNumber = liveChannel.channelNumber();
                        metadataInfo.setAwayAudioFeedChannel(awayChannelNumber);
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                                "Away audio feed channel number : " + awayChannelNumber);
                        mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_AUDIO_FEED_AWAY_CH_NUMBER,
                                (int) awayChannelNumber);
                    } else if (homeChannelNumber == -1
                            && SportsAiringBias.HomeTeamChannel.toString().equalsIgnoreCase(bias.toString())) {
                        homeChannelNumber = liveChannel.channelNumber();
                        metadataInfo.setHomeAudioFeedChannel(homeChannelNumber);
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                                "Home audio feed channel number : " + homeChannelNumber);
                        mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_AUDIO_FEED_HOME_CH_NUMBER,
                                (int) homeChannelNumber);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Undefined channel type");
                    }
                }
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "VectorSportsAiring[" + i + "]: SportsAiringBias: " + bias.toString()
                                + ", liveChannel.channelNumber: " + liveChannel.channelNumber());
                mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_AUDIO_FEED_INFO,
                        "VectorSportsAiring[" + i + "]: SportsAiringBias: " + bias.toString()
                                + ", liveChannel.channelNumber: " + liveChannel.channelNumber());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method uset to set audio feed status to Metadata info
     * @param liveChannel : Object for LiveChannel.
     * @param currentChannelNumber : Current channel number.
     * @param bias : Object for SportsAiringBias.
     * @param metadataInfo : Object for MetadataInfo.
     */
    private void setMetadataAudioFeedStatus(LiveChannel liveChannel, long currentChannelNumber,
                                            SportsAiringBias bias, MetadataInfo metadataInfo) {
        if (liveChannel.channelNumber() == currentChannelNumber) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "Current audio feed " + bias.toString()
                            + " on channel : " + currentChannelNumber);
            if (metadataInfo.getGameState() != null && metadataInfo.getGameState()
                    .equalsIgnoreCase(SiriusxmConstants.SiriusxmGameState.IN_PROGRESS)) {
                if (SportsAiringBias.AwayTeamChannel.toString()
                        .equalsIgnoreCase(bias.toString())) {
                    metadataInfo.setAudioFeedStatus(SiriusxmConstants.AudioFeed.AWAY);
                } else if (SportsAiringBias.HomeTeamChannel.toString()
                        .equalsIgnoreCase(bias.toString())) {
                    metadataInfo.setAudioFeedStatus(SiriusxmConstants.AudioFeed.HOME);
                } else if (SportsAiringBias.NationalChannel.toString()
                        .equalsIgnoreCase(bias.toString())) {
                    metadataInfo.setAudioFeedStatus(SiriusxmConstants.AudioFeed.NATIONAL);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Unknown channel type");
                }
            }
        }
    }

    /**
     * @brief  To convert the vectorUnsignedChar to bitMap.
     * @param  liveChannel : LiveChannel input data object.
     * @return ChannelInfo : Channel info structure.
     */
    public ChannelInfo getChannelInfo(LiveChannel liveChannel) {
        TraceLog.entryLog();
        ChannelInfo channelInfo = new ChannelInfo();
        String radioId = new UserData().SAT_getRadioID();
        channelInfo.setChannelNumber((int) liveChannel.channelNumber());
        channelInfo.setDisplayChannelName(liveChannel.name());
        if (liveChannel.channelNumber() == SiriusxmConstants.ZERO_VALUE) {
            channelInfo.setChannelDescription(radioId);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "Radio ID : " + radioId);
        } else {
            channelInfo.setChannelDescription(liveChannel.shortDescription());
        }
        channelInfo.setChannelFavourite(liveChannel.isFavorite());
        channelInfo.setIsSubscribed(liveChannel.isSubscribed());
        channelInfo.setContextualBanner(getContextualBanner(liveChannel));
        channelInfo.setIsLocked(liveChannel.isLocked());
        channelInfo.setIsFreeToAir(liveChannel.isFreeToAir());
        channelInfo.setChannelLogoUri(FwImages.getChannelLogoUri(liveChannel.channelNumber()).toString());
        channelInfo.setIsUpSell(getUpsellStatus(liveChannel));
        channelInfo.setIsMature(liveChannel.isMature());
        channelInfo.setChannelCategory(liveChannel.getCategoryName());
        channelInfo.setShortName(liveChannel.shortName());
        channelInfo.setsId((int) liveChannel.channelSid());
        String currentChannel = "ChNo:" + liveChannel.channelNumber() + "Sub:" + liveChannel.isSubscribed()
                + "mature:" + liveChannel.isMature() + "FTA :" + liveChannel.isFreeToAir()
                + "upsell" + channelInfo.isUpSell();
        mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_CHANNEL_INFO, currentChannel);
        TraceLog.exitLog();
        return channelInfo;
    }

    /**
     * @brief This method is used to get contextual banner.
     * @param liveChannel : Object to get the contextual banner.
     * @return String : Contextual banner.
     */
    private static String getContextualBanner(LiveChannel liveChannel) {
        String contextualBanner;
        contextualBanner = getBannerForLiveChannel(liveChannel);
        LogUtility  logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        String banner = "Banner for channel : " + liveChannel.channelNumber() + " is : "
                + contextualBanner;
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "contextualBanner for live channel : " + banner);
        logUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_CONTEXTUAL_BANNER, banner);
        return contextualBanner;
    }

    /**
     * @brief  To get banner text for LiveChannel.
     * @param  liveChannel : Instance of LiveChannel.
     * @return String      : Banner name for LiveChannel.
     */
    private static String getBannerForLiveChannel(LiveChannel liveChannel) {
        TraceLog.entryLog();
        String bannerText = "";
        LogUtility  logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        ServiceManager mServiceManager = SiriusxmServiceManager.getInstance().getServiceManager();
        if (mServiceManager != null) {
            IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
            Banner banner = new Banner();
            if (userDataService.getBanner(liveChannel, banner).isSuccessful()) {
                bannerText = banner.text().fallbackText();
            } else {
                TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "getBanner failed for LiveChannel");
                logUtility.info(SiriusServiceLogIds.SXM_COMMON_INFO_GET_BANNER_LIVE_CHANNEL,
                        "getBanner failed for LiveChannel");
            }
        } else {
            logUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "getBannerForLiveChannel() : ServiceManager object is null");
        }
        TraceLog.exitLog();
        return bannerText;
    }

    /**
     * @brief  To get banner text for SportsEvent.
     * @param  sportsEvent : Instance of SportsEvent.
     * @return String      : Banner name for SportsEvent.
     */
    public static String getBannerForSportsEvent(SportsEvent sportsEvent) {
        TraceLog.entryLog();
        String bannerText = "";
        LogUtility  logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        ServiceManager mServiceManager = SiriusxmServiceManager.getInstance().getServiceManager();
        if (mServiceManager != null) {
            IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
            Banner banner = new Banner();
            if (userDataService.getBanner(sportsEvent, banner).isSuccessful()) {
                bannerText = banner.text().fallbackText();
            } else {
                TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "getBanner failed for SportsEvent");
                logUtility.info(SiriusServiceLogIds.SXM_COMMON_INFO_GET_BANNER_SPORTS_EVENT);
            }
        } else {
            logUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "getBannerForSportsEvent() : erviceManager object is null");
        }
        TraceLog.exitLog();
        return bannerText;
    }

    /**
     * @brief  This function is used to get the Album PDT from live channel
     * @param  liveChannel : Instance of LiveChannel.
     * @return String : PDt with album info.
     */
    public static String getAlbumFromLiveChannel(LiveChannel liveChannel) {
        String albumName = "";
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        Cut cut = new Cut();
        if (liveChannel.getLiveCut(cut) == Status.OK) {
            Album album = new Album();
            if (cut.getAlbum(album) == Status.OK) {
                albumName = album.title();
            } else {
                TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "getAlbum Error");
                logUtility.info(SiriusServiceLogIds.SXM_COMMON_INFO_GET_ALBUM_LIVE_CHANNEL,
                        "getAlbumFromLiveChannel()");
            }
            if (TextUtils.isEmpty(albumName)) {
                albumName = cut.title();
            }
        } else {
            TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "getLiveCut Error");
        }
        return albumName;
    }

    /**
     * @brief  This function is used to save the image and send the corresponding uri string.
     * @param  imageData : Instance of VectorUnsignedChar.
     * @param  imageName : Name of the image file.
     * @param  directoryName : Directory which contains the saved image..
     * @return String : Uri of the saved image.
     */
    public String saveImageAndGetUri(VectorUnsignedChar imageData, String imageName, String directoryName) {
        TraceLog.entryLog();
        Bitmap bitMapImg = SiriusxmObjectConverter.convertToBitmap(imageData);
        SiriusxmObjectConverter.saveImage(bitMapImg, imageName, directoryName);
        String uriString = SiriusxmObjectConverter.getUriFromFile(imageName, directoryName).toString();
        TraceLog.exitLog();
        return uriString;
    }

    /**
     * @brief  This function is used to get the artist PDT from live channel
     * @param  liveChannel : Instance of LiveChannel.
     * @return String : PDT with artist info.
     */
    public static String getArtistFromLiveChannel(LiveChannel liveChannel) {
        String artistName = "";
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        Cut cut = new Cut();
        if (liveChannel.getLiveCut(cut) == Status.OK) {
            VectorArtist artists = new VectorArtist();
            if (cut.getArtists(artists) == Status.OK && !artists.empty()) {
                if (!artists.front().isNull()) {
                    artistName = artists.front().name();
                } else {
                    logUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "artists.front() isNull()");
                }
            } else {
                logUtility.info(SiriusServiceLogIds.SXM_COMMON_INFO_GET_ARTIST_LIVE_CHANNEL, "getArtists Error");
            }
        } else {
            TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "getLiveCut Error");
        }
        return artistName;
    }

    /**
     * @brief  This function is used to get the start time of sports event.
     * @param  sportsEvent : Instance of SportsEvent.
     * @return String : String containing start time.
     */
    private static String getGameStartTime(SportsEvent sportsEvent) {
        String timeValue = "";
        LogUtility  logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        DateTime time = new DateTime();
        if (sportsEvent.getStartTime(time) == Status.OK) {
            timeValue =  time.iso8601StringWithMilliseconds();
        } else {
            TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "getStartTime Error");
            logUtility.info(SiriusServiceLogIds.SXM_COMMON_INFO_GET_ARTIST_LIVE_CHANNEL);
        }
        return timeValue;
    }

    /**
     * @brief  This method is used to check the channel comes under upsell category.
     * @param  liveChannel : Emma LiveChannel object.
     * @return boolean : Upsell status for the given channel.
     */
    private static boolean getUpsellStatus(LiveChannel liveChannel) {
        return SiriusxmCommonInfo.getInstance().getUpsellStatusForLiveChannel(liveChannel);
    }

    /**
     * @brief  To get File Uri from file name.
     * @param  fileName : String file name.
     * @return Uri      : Uri path of the file.
     */
    public static Uri getUriFromFile(String fileName) {
        return getUriFromFile(fileName, SxmConstants.SXM_IMAGES_DIRECTORY);
    }

    /**
     * @brief  To get File Uri from file name.
     * @param  fileName  : String file name.
     * @param  directory : String directory name.
     * @return Uri       : Uri path of the file.
     */
    public static Uri getUriFromFile(String fileName, String directory) {
        Context context = SiriusxmServiceManager.getInstance().getContext();
        File imagePath = new File(
                context.getFilesDir(),
                SiriusxmConstants.PATH_LITERAL + directory);
        File newFile = new File(imagePath, fileName);
        Uri contentUri = getUriForFile(
                context,
                SxmConstants.AUTHORITY_FILE_PROVIDER,
                newFile);
        context.grantUriPermission(
                SxmConstants.MEDIA_PACKAGE_NAME,
                contentUri,
                FLAG_GRANT_READ_URI_PERMISSION);
        context.grantUriPermission(
                SxmConstants.MEDIA_WIDGET_PACKAGE_NAME,
                contentUri,
                FLAG_GRANT_READ_URI_PERMISSION);
        return contentUri;
    }

    /**
     * @brief  To get File Uri from file object.
     * @return Uri : Uri path of the file.
     */
    public static Uri getUriFromFile(@NonNull File newFile) {
        Context context = SiriusxmServiceManager.getInstance().getContext();
        Uri contentUri = getUriForFile(
                context,
                SxmConstants.AUTHORITY_FILE_PROVIDER,
                newFile);
        context.grantUriPermission(
                SxmConstants.MEDIA_PACKAGE_NAME,
                contentUri,
                FLAG_GRANT_READ_URI_PERMISSION);
        context.grantUriPermission(
                SxmConstants.MEDIA_WIDGET_PACKAGE_NAME,
                contentUri,
                FLAG_GRANT_READ_URI_PERMISSION);
        return contentUri;
    }


    /**
     * @brief  To get directory file object.
     * @return File : File object for directory folder.
     */
    @NonNull
    public static File getDirectoryFile(String directory) {
        return new File(SiriusxmServiceManager.getInstance().getFileDirPath(),
                SiriusxmConstants.BACK_SLASH + directory);
    }


    /**
     * @brief This method is called to clear the temp image file saved for browse feature.
     */
    public void clearCachedBrowseImages() {
        String defaultPath = SiriusxmServiceManager.getInstance()
                .getContext().getFilesDir().getPath() + SiriusxmConstants.PATH_LITERAL;
        clearDirectory(defaultPath + SxmConstants.SPORTS_DIRECTORY_PATH);
        clearDirectory(defaultPath + SxmConstants.CATEGORY_LOGO_DIR_PATH);
    }

    /**
     * @brief  To convert the vectorUnsignedChar to bitMap.
     * @param  imageData : VectorUnsignedChar input data.
     * @return Bitmap    : Converted bitmap image.
     */
    public static Bitmap convertToBitmap(VectorUnsignedChar imageData) {
        int imageSize = (int) imageData.size();
        TraceLog.log(Log.INFO, TAG, "image size = " + imageSize);
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        logUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_CONVERT_TO_BITMAP, imageSize);
        byte[] buf = new byte[imageSize];
        for (int i = 0; i < imageSize; i++) {
            buf[i] = convertCharShortToByte(imageData.at(i));
        }
        return BitmapFactory.decodeByteArray(buf, 0, buf.length);
    }

    /**
     * @brief  To convert the vectorSuperCategory to List.
     * @param  superCategory : SuperCategory input data object.
     * @return CategoryInfo : Category info structure.
     */
    public CategoryInfo getSuperCategoryInfo(SuperCategory superCategory) {
        CategoryInfo superCategoryInfo = new CategoryInfo();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "SuperCategory adding: " + superCategory.name());
        superCategoryInfo.setName(superCategory.name());
        return superCategoryInfo;
    }

    /**
     * @brief  To convert the vectorSuperCategory to List.
     * @param  category     : Category input data object.
     * @return CategoryInfo : Category info structure.
     */
    public CategoryInfo getCategoryInfo(Category category) {
        CategoryInfo categoryInfo = new CategoryInfo();
        categoryInfo.setName(category.name());
        categoryInfo.setShortName(category.shortName());
        return categoryInfo;
    }

    /**
     * @brief  This method convert short data input to byte
     * @param  dataItem : short input data
     * @return byte     : The input is converted to byte.
     */
    public static byte convertCharShortToByte(short dataItem) {
        return (byte) (dataItem & 0x00FF);
    }

    /**
     * @brief     Function that saves image on the file system.
     * @param     bitmap        : Generated bitmap.
     * @param     fileName      : File bitmap.
     * @param     directoryPath : Directory path.
     * @return    String        : Image path.
     * @exception FileNotFoundException : If file/directory creation is not successful
     *                                    then this exception is thrown.
     * @exception IOException           : If there was an error in streaming to a file
     *                                    this exception is thrown.
     */
    public static String saveImage(Bitmap bitmap, String fileName, String directoryPath) {
        LogUtility  logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        TraceLog.entryLog();
        String coverArtPath = null;
        if (bitmap != null) {
            File directory = new File(SiriusxmServiceManager.getInstance()
                    .getContext().getFilesDir().getPath() + SiriusxmConstants.PATH_LITERAL + directoryPath);
            if (!directory.exists()) {
                boolean makeStatus = directory.mkdirs();
                String message = " creating new directory" + makeStatus;
                logUtility.warn(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_SAVE_IMAGE, message);
            }
            File mediaFile = new File(directory, fileName);
            try (FileOutputStream stream = new FileOutputStream(mediaFile)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, SxmConstants.ALBUM_ART_QUALITY, stream);
            } catch (IOException e) {
                String exceptionMessage = "IOException: " + e.getMessage();
                TraceLog.exceptionLog(exceptionMessage, e);
                logUtility.warn(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_SAVE_IMAGE_ERROR, e.getMessage());
            }
            coverArtPath = mediaFile.getAbsolutePath();
            TraceLog.log(Log.INFO, TAG, "Path" + coverArtPath);
            logUtility.warn(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_SAVE_IMAGE_ERROR,
                    "Path" + coverArtPath);
        } else {
            TraceLog.log(Log.INFO, TAG, "Error creating bitmap");
            logUtility.warn(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_SAVE_IMAGE_ERROR,
                    "Error creating bitmap");
        }
        TraceLog.exitLog();
        return coverArtPath;
    }

    /**
     * @brief This method extract home logo from liveChannel and notifyPath using SiriusxmNotifications.
     * @param sportsEvent  : Sports event details.
     * @param metadataInfo : Object containing meta data info.
     * @param fencingToken : fencing token for async calls.
     * @param asyncResult  : Async result object.
     */
    private static void handleAsyncHomeTeamData(SportsEvent sportsEvent,
                                                MetadataInfo metadataInfo, final long
                                                        fencingToken, AsyncResult<Boolean> asyncResult) {
        final LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        TraceLog.entryLog();
        SportsTeam homeTeam = new SportsTeam() {
            @Override
            public void onResult() {
                super.onResult();
                TraceLog.log(Log.INFO, TAG, "HOME team data : onResult with status: " + status());
                logUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_HANDLE_HOME_DATA,
                        status().toString(), "HOME team data : onResult with status:");
                if (!isNull()) {
                    if (fencingToken == SiriusxmCommonInfo.getInstance().getFencingToken()) {
                        if (status() == AsyncStatus.OK) {
                            metadataInfo.setHomeTeamName(name());
                            metadataInfo.setHomeTeamNickName(nickname());
                            metadataInfo.setHomeTeamAbvn(abbreviation());
                            metadataInfo.setHomeIsFavorite(isFavorite());
                            metadataInfo.setHomeTeamId(teamId());
                            metadataInfo.setHomeLeagueId(leagueId());
                            metadataInfo.setHomeKey(teamKey());
                            AsyncResult<String> homeLogoCallBack = new AsyncResult<String>() {
                                @Override
                                public void success(String value) {
                                    metadataInfo.setHomeLogo(value);
                                    metadataInfo.setHomeDataReady(true);
                                    asyncResult.success(true);
                                }
                            };
                            FwImages.getSportsTeamLogo(this, homeLogoCallBack, null);
                        } else {
                            TraceLog.log(Log.INFO, TAG, "failed getting home team data");
                            logUtility.warn(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_HANDLE_HOME_DATA_FAIL);
                            asyncResult.success(false);
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, "handleAsyncHomeTeamData : fencing token is "
                                + "old discarding callback.");
                        logUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "handleAsyncHomeTeamData : fencing token is old discarding callback.");
                    }
                }
            }
        };
        sportsEvent.getHomeTeamAsync(homeTeam);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to check and notify sports metadata is ready to notified.
     * @param metadataInfo : Object with metadata info.
     */
    private static void checkAndNotifySportsMetaData(MetadataInfo metadataInfo) {
        TraceLog.entryLog();
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        logUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_CHECK_NOTIFY_SPORTS_META_DATA_ENTRY);
        if (metadataInfo != null
                && metadataInfo.isHomeDataReady()
                && metadataInfo.isAwayDataReady()
                && metadataInfo.getLeagueLogo() != null) {
            TraceLog.log(Log.INFO, TAG, metadataInfo.toString());
            SiriusxmServiceManager.getInstance()
                    .getSiriusxmNotifications().notifyMetaDataChange(metadataInfo);
            SiriusxmCommonInfo.getInstance().setMetadataInfo(metadataInfo);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method extract visitor logo from liveChannel and notifyPath using SiriusxmNotifications.
     * @param sportsEvent  : Sports event details.
     * @param metadataInfo : Object containing meta data info.
     * @param fencingToken : fencing token for async calls.
     * @param asyncResult  : Async result object.
     */
    private static void handleAsyncVisitorTeamData(SportsEvent sportsEvent, MetadataInfo metadataInfo,
                                                   final long fencingToken, AsyncResult<Boolean> asyncResult) {
        TraceLog.entryLog();
        final LogUtility  logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        SportsTeam visitorTeam = new SportsTeam() {
            @Override
            public void onResult() {
                super.onResult();
                TraceLog.log(Log.INFO, TAG, "VISITOR Team Data : onResult with status: "
                        + status());
                logUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_HANDLE_VISITOR_DATA,
                        status().toString(), " VISITOR Team Data: onResult with status");
                if (fencingToken == SiriusxmCommonInfo.getInstance().getFencingToken()) {
                    if (status() == AsyncStatus.OK) {
                        metadataInfo.setAwayTeamName(name());
                        metadataInfo.setAwayTeamNickName(nickname());
                        metadataInfo.setAwayTeamAbvn(abbreviation());
                        metadataInfo.setVisitorIsfavorite(isFavorite());
                        metadataInfo.setAwayTeamId(teamId());
                        metadataInfo.setAwayLeagueId(leagueId());
                        metadataInfo.setAwayKey(teamKey());
                        AsyncResult<String> awayLogoCallBack = new AsyncResult<String>() {
                            @Override
                            public void success(String value) {
                                metadataInfo.setVisitorLogo(value);
                                metadataInfo.setAwayDataReady(true);
                                asyncResult.success(true);
                            }
                        };
                        FwImages.getSportsTeamLogo(this, awayLogoCallBack, null);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "failed getting VISITOR Team Data");
                        logUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_HANDLE_VISITOR_DATA_FAIL,
                                "failed getting VISITOR Team Data");
                        asyncResult.success(false);
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "handleAsyncVisitorTeamData : fencing token "
                            + "is old discarding callback.");
                    logUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "handleAsyncVisitorTeamData : fencing token is old discarding callback.");
                }
            }
        };
        sportsEvent.getAwayTeamAsync(visitorTeam);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method return the channel index for corresponding channel number.
     * @param  channelNumber        : Long Channel number.
     * @param  isIndexFromAllChList : To check if channel index calculated from mature/full channel list.
     * @return Integer              : Index of the current channel in the list.
     */
    public int getChannelIndex(long channelNumber, boolean isIndexFromAllChList) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_GET_CHANNEL_INDEX_ENTRY);
        int index;
        ChannelInfo currentChannelInfo = SiriusxmCommonInfo.getInstance().getCurrentChannelInfo();
        if ((currentChannelInfo != null
                && currentChannelInfo.getChannelNumber() != channelNumber)
                || currentChannelInfo == null) {
            index = getIndexForChannelNumber(channelNumber, isIndexFromAllChList);
        } else {
            // isIndexFromAllChList - true; calculate from full channel list.
            index = isIndexFromAllChList ? SiriusxmCommonInfo.getInstance().getChannelIndexFromAllChList()
                    : SiriusxmCommonInfo.getInstance().getCurrentChannelIndex();
            if (index == INVALID_INDEX) {
                index = getIndexForChannelNumber(channelNumber, isIndexFromAllChList);
            }
            TraceLog.log(Log.INFO, TAG, " Channel number : " + channelNumber
                    + " getIndexForChannelNumber :" + index);
        }
        mLogUtility.info(SiriusServiceLogIds.SXM_OBJ_CONVERTER_GET_CH_INDEX, "ChNo: " + channelNumber
                + " ,chIndex:" + index + " ,calcFromAllChList: " + isIndexFromAllChList);
        TraceLog.exitLog();
        return index;
    }

    /**
     * @brief This method is to return index for corresponding channel number.
     * @param channelNumber         : Long channel number.
     * @param  isIndexFromAllChList : To check if channel index calculated from mature/full channel list.
     * @return Integer              : Index of the current channel in the list.
     */
    private int getIndexForChannelNumber(long channelNumber, boolean isIndexFromAllChList) {
        TraceLog.entryLog();
        int index = INVALID_INDEX;
        // isIndexFromAllChList - true; calculate from full channel list.
        ArrayList<ChannelInfo> list = isIndexFromAllChList
                ? SiriusxmCommonInfo.getInstance().getAllChannelList()
                : SiriusxmCommonInfo.getInstance().getChannelInfoList();
        if (list != null && !list.isEmpty()) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    " getChannelIndex List Size : " + list.size());
            mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_GET_CHANNEL_INDEX, list.size());
            for (ChannelInfo info : list) {
                if (channelNumber == info.getChannelNumber()) {
                    index = info.getChannelIndex();
                    if (isIndexFromAllChList) {
                        SiriusxmCommonInfo.getInstance().setChannelIndexFromAllChList(index);
                    } else {
                        SiriusxmCommonInfo.getInstance().setCurrentChannelIndex(index);
                    }
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            " getChannelIndex return : " + index);
                    mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_GET_CHANNEL_INDEX,
                            index);
                    break;
                }
            }
        }
        TraceLog.exitLog();
        return index;
    }

    /**
     * @brief This method is called to clear the specified folder.
     */
    private void clearDirectory(String appDirectory) {
        if (FileUtils.cleanDirectory(new File(appDirectory))) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "clearDirectory success : " + appDirectory);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "clearDirectory failed : " + appDirectory);
        }
    }

    /**
     * @brief  To convert the vectorUnsignedChar to bitMap.
     * @param  liveChannel : LiveChannel input data object.
     * @return ForYouInfo : Object of ForYouInfo aidl.
     */
    public ForYouInfo getForYouChannelTileInfo(LiveChannel liveChannel) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_GET_FOR_YOU_CHANNEL_INFO_ENTRY);
        ForYouInfo forYouInfo = new ForYouInfo();
        forYouInfo.setContextualBanner(getBannerForLiveChannel(liveChannel));
        forYouInfo.setChannelCategory(liveChannel.getCategoryName());
        if (TextUtils.isEmpty(liveChannel.shortDescription())) {
            forYouInfo.setChannelDescription(liveChannel.mediumDescription());
        } else {
            forYouInfo.setChannelDescription(liveChannel.shortDescription());
        }
        forYouInfo.setChannelName(liveChannel.name());
        forYouInfo.setShortName(liveChannel.shortName());
        forYouInfo.setForYouTileType(SxmConstants.CHANNEL);
        forYouInfo.setChannelNumber(liveChannel.channelNumber());
        forYouInfo.setChannelLogoUri(FwImages.getChannelLogoUri(liveChannel.channelNumber()).toString());
        forYouInfo.setIsFreeToAir(liveChannel.isFreeToAir());
        forYouInfo.setIsSubscribed(liveChannel.isSubscribed());
        forYouInfo.setIsUpSell(getUpsellStatus(liveChannel));
        mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_GET_FOR_YOU_CHANNEL_NAME,
                forYouInfo.getChannelName());
        mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_GET_FOR_YOU_CHANNEL_NUMBER,
                (int) forYouInfo.getChannelNumber());
        TraceLog.exitLog();
        return forYouInfo;
    }

    /**
     * @brief  To convert the vectorUnsignedChar to bitMap.
     * @param  sportsEvent : LiveChannel input data object.
     * @return ForYouInfo : Object of ForYouInfo aidl.
     */
    public ForYouInfo getForYouSportsTileInfo(SportsEvent sportsEvent) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_GET_FOR_YOU_SPORTS_CHANNEL_INFO_ENTRY);
        ForYouInfo forYouInfo = new ForYouInfo();
        forYouInfo.setContextualBanner(getBannerForSportsEvent(sportsEvent));
        forYouInfo.setHomeTeamScore(sportsEvent.homeTeamScore());
        forYouInfo.setAwayTeamScore(sportsEvent.awayTeamScore());
        forYouInfo.setGameState(sportsEvent.state().toString());
        forYouInfo.setCurrentDivison(sportsEvent.getCurrentDivisionDisplayString());
        forYouInfo.setGameStartTime(getGameStartTime(sportsEvent));
        forYouInfo.setForYouTileType(SxmConstants.SPORTS);
        LiveChannel sportsLiveChannel = new LiveChannel();
        if (sportsEvent.getChannel(sportsLiveChannel) == Status.OK && !sportsLiveChannel.isNull()) {
            forYouInfo.setChannelCategory(sportsLiveChannel.getCategoryName());
            forYouInfo.setChannelLogoUri(FwImages.getChannelLogoUri(sportsLiveChannel.channelNumber()).toString());
            forYouInfo.setChannelNumber(sportsLiveChannel.channelNumber());
            forYouInfo.setAlbumPDT(getAlbumFromLiveChannel(sportsLiveChannel));
            forYouInfo.setArtistPDT(getArtistFromLiveChannel(sportsLiveChannel));
            forYouInfo.setIsFreeToAir(sportsLiveChannel.isFreeToAir());
            forYouInfo.setIsSubscribed(sportsLiveChannel.isSubscribed());
            forYouInfo.setIsUpSell(getUpsellStatus(sportsLiveChannel));
        } else {
            TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "getChannel failed");
            mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_GET_FOR_YOU_SPORTS);
        }
        mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_GET_FOR_YOU_SPORTS_CHANNEL_INFO,
                forYouInfo.getChannelName());
        mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_GET_FOR_YOU_SPORTS_CHANNEL_INFO,
                "Channel Number:" + (int) forYouInfo.getChannelNumber());
        TraceLog.exitLog();
        return forYouInfo;
    }

    /**
     * @param satSubscriptionStatus : Emma object for subscription status.
     * @return Integer : The subscription status will be returned.
     * @brief This method is called to get the subscription status.
     */
    public int getSubscriptionStatus(SATSubscriptionStatus satSubscriptionStatus) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_GET_SUBSCRIPTION_STATUS_ENTRY);
        int result = SiriusxmConstants.SubscriptionStatus.ERROR;
        if (satSubscriptionStatus != null) {
            String status = satSubscriptionStatus.toString();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "satSubscriptionStatus" + status);
            if (!TextUtils.isEmpty(status)) {
                if (status.equalsIgnoreCase(SATSubscriptionStatus.NotSubscribed.toString())
                        || status.equalsIgnoreCase(SATSubscriptionStatus
                        .SubscribedDataServicesWithNoAudio.toString())
                        || status.equalsIgnoreCase(SATSubscriptionStatus
                        .Suspended.toString())
                        || status.equalsIgnoreCase(SATSubscriptionStatus
                        .SuspendAlertDataServicesWithNoAudio.toString())) {
                    result = SiriusxmConstants.SubscriptionStatus.NOT_SUBSCRIBED;
                } else if (status.equalsIgnoreCase(SATSubscriptionStatus.Subscribed.toString())
                        || status.equalsIgnoreCase(SATSubscriptionStatus.SuspendAlert.toString())) {
                    result = SiriusxmConstants.SubscriptionStatus.SUBSCRIBED;
                } else {
                    TraceLog.log(Log.INFO, TAG, "Unknown satsubscription status");
                }
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "satSubscriptionStatus string is null");
            }
            mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_SUBSCRIPTION_STATUS,
                    status + "-" + result);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "SubscriptionStatus returning : " + result);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "argumenr SubscriptionStatus is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Argument SubscriptionStatus is null");
        }
        SiriusxmCommonInfo.getInstance().setSubscriptionStatus(result);
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is used to get live channel preset info.
     * @param  key  : The preset key.
     * @param  channel : The channel emma object.
     * @return SiriusxmPresetInfo : The siriusxm preset info item.
     */
    public static SiriusxmPresetInfo getChannelSiriusxmPresetInfo(StringType key, LiveChannel channel) {
        final LogUtility  logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        logUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_GET_PRESET_INFO_ENTRY);
        SiriusxmPresetInfo siriusxmPresetInfo = new SiriusxmPresetInfo();
        if (key != null && channel != null && !channel.isNull()) {
            siriusxmPresetInfo.setPresetIndex(getIndexFromKey(key.get()));
            siriusxmPresetInfo.setPresetKey(getIndexFromKey(key.get()));
            siriusxmPresetInfo.setSourceType(SiriusxmConstants.PRESET_SOURCE_SIRIUS);
            SiriusxmChannelContent content = new SiriusxmChannelContent();
            content.setWSID((int) channel.channelSid());
            content.setChannelNum(channel.channelNumber());
            content.isFreeToAir(channel.isFreeToAir());
            content.isSubscribed(channel.isSubscribed());
            content.setChannelAvailable(channel.isInLineup());
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "isInLineup() : " + channel.isInLineup());
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "isFreeToAir() : " + channel.isFreeToAir());
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "isSubscribed() : " + channel.isSubscribed());
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "isInPresets() : " + channel.isInPresets());
            content.setContentType(SiriusxmConstants.ChannelType.LIVE);
            content.setArtist(getArtistFromLiveChannel(channel));
            content.setChannelName(channel.shortName());
            content.setChannelDescription(channel.shortDescription());
            getChannelAvailabilityUpsellStatus(channel, content);
            content.setContextualBanner(getContextualBanner(channel));
            content.setIsMature(channel.isMature() && SiriusxmCommonInfo.getInstance().isBlockExplicit());
            siriusxmPresetInfo.setChannelContent(content);
            String itemStatus = "Mature : " + channel.isMature() + "xL Stat : " + SiriusxmCommonInfo
                    .getInstance().isBlockExplicit() + "CNo : " + channel.channelNumber() + "SID : "
                    + content.getWSID();
            logUtility.info(SiriusServiceLogIds.SXM_CHANNEL_MATURE_STATUS, itemStatus);
        } else {
            logUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "getChannelSiriusxmPresetInfo() : key OR channel is null");
        }
        return siriusxmPresetInfo;
    }

    /**
     * @brief This method is to handle sports league logo.
     * @param sportsEvent  : Sports event details.
     * @param metadataInfo : Meta data info of sports channel.
     * @param fencingToken : Fencing token for async calls.
     * @param callBack     : Async callback object.
     */
    private static void handleLeagueLogo(SportsEvent sportsEvent, MetadataInfo metadataInfo,
                                         final long fencingToken, final AsyncResult<Boolean> callBack) {
        TraceLog.entryLog();
        final LogUtility  logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        logUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_HANDLE_SPORTS_LOGO_ENTRY);
        SportsLeague sportsLeague = new SportsLeague() {
            @Override
            public void onResult() {
                super.onResult();
                TraceLog.log(Log.INFO, TAG, "League Logo Data : onResult with status: " + status());
                if (fencingToken == SiriusxmCommonInfo.getInstance().getFencingToken()) {
                    if (status() == AsyncStatus.OK) {
                        TraceLog.log(Log.INFO, TAG, "Fencing token matches SXM token");
                        AsyncResult<String> awayLogoCallBack = new AsyncResult<String>() {
                            @Override
                            public void success(String value) {
                                metadataInfo.setLeagueLogo(value);
                                callBack.success(true);
                            }
                        };
                        FwImages.getSportsLeagueLogo(this, awayLogoCallBack, null);
                    } else {
                        callBack.success(false);
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "handleLeagueLogo : fencing token is old discarding callback.");
                    logUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "handleLeagueLogo : fencing token is old discarding callback.");
                }
            }
        };
        sportsEvent.getSportsLeagueAsync(sportsLeague);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for getting the replaced string for getting category icons.
     * @param  categoryName : Category name is passed to replace the string.
     * @return String : Returns the replaced string to get the file name.
     */
    public static String replaceString(String categoryName) {
        String newCategoryName;
        if (categoryName != null && categoryName.contains("/")) {
            newCategoryName = categoryName.replace("/", "_");
        } else {
            newCategoryName = categoryName;
        }
        return newCategoryName;
    }

    /**
     * @brief This method is used to get current sports event state.
     * @param gameState : Emma String game state for sports event.
     * @return Integer  : One of game state specified in SiriusxmConstants.GameState on success
     *                    For failure -1.
     */
    public int getSportsEventState(String gameState) {
        int currentState;
        if (SportsEventState.Abandoned.toString().equalsIgnoreCase(gameState)) {
            currentState = SiriusxmConstants.GameState.ABANDONED;
        } else if (SportsEventState.Delayed.toString().equalsIgnoreCase(gameState)) {
            currentState = SiriusxmConstants.GameState.DELAYED;
        } else if (SportsEventState.Final.toString().equalsIgnoreCase(gameState)) {
            currentState = SiriusxmConstants.GameState.FINAL;
        } else if (SportsEventState.InProgress.toString().equalsIgnoreCase(gameState)) {
            currentState = SiriusxmConstants.GameState.IN_PROGRESS;
        } else if (SportsEventState.Pregame.toString().equalsIgnoreCase(gameState)) {
            currentState = SiriusxmConstants.GameState.PREGAME;
        } else if (SportsEventState.Rescheduled.toString().equalsIgnoreCase(gameState)) {
            currentState = SiriusxmConstants.GameState.RESCHEDULED;
        } else if (SportsEventState.Scheduled.toString().equalsIgnoreCase(gameState)) {
            currentState = SiriusxmConstants.GameState.SCHEDULED;
        } else if (SportsEventState.Suspended.toString().equalsIgnoreCase(gameState)) {
            currentState = SiriusxmConstants.GameState.SUSPENDED;
        } else if (SportsEventState.Terminated.toString().equalsIgnoreCase(gameState)) {
            currentState = SiriusxmConstants.GameState.TERMINATED;
        } else if (SportsEventState.Unknown.toString().equalsIgnoreCase(gameState)) {
            currentState = SiriusxmConstants.GameState.UNKNOWN;
        } else {
            currentState = -1;
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "getSportsEventState : " + gameState + " - " + currentState);
        return currentState;
    }

    /**
     * @brief This method is used to get meta data for live channel.
     * @param liveChannel : Emma Live channel object.
     * @return MetaData : Meta data object for live channel.
     */
    public MetaData getMetaData(LiveChannel liveChannel) {
        Cut cut = new Cut();
        MetaData metaData = new MetaData();
        if (liveChannel != null && liveChannel.getLiveCut(cut) == Status.OK
                && !cut.isNull()) {
            Album album = new Album();
            VectorArtist artists = new VectorArtist();
            metaData.setChannelNumber(liveChannel.channelNumber());
            metaData.setTrackName(cut.title());
            if (cut.getAlbum(album) == Status.OK
                    && cut.getArtists(artists) == Status.OK
                    && !artists.empty()
                    && !artists.front().isNull()) {
                metaData.setArtistName(artists.front().name());
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Error on getting artist name");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Error on getting track name");
        }
        return metaData;
    }

    /**
     * @brief This method is called for getting the live sports channel list for sports contextual banner.
     */
    public void getLiveSportsChannelList() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.BANNER_GET_LIVE_SPORTS_CHANNEL_LIST);
        ServiceManager mServiceManager = SiriusxmServiceManager.getInstance().getServiceManager();
        if (mServiceManager != null) {
            ISportsService sportsService = ServiceUtil.getSportsService(mServiceManager);
            VectorSportsEvent vectorSportsEvents = new VectorSportsEvent() {
                @Override
                public void onResult() {
                    super.onResult();
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            "SCB OnResult: getSportsAllEventListAsync "
                                    + "status : " + status());
                    if (status() == AsyncStatus.OK) {
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "SCB SportsEvent count : " + size());
                        mLogUtility.info(SiriusServiceLogIds.BANNER_GET_LIVE_SPORTS_CHANNEL,
                                "SportsEvent count: " + (int) size());
                        processSportsEvent(this);
                    } else {
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "SCB getLiveSportsChannelList status NOK");
                        SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                                .notifySportsBannerEvent(null);
                        SiriusxmCommonInfo.getInstance().setSportsBannnerList(null);
                    }
                }
            };
            sportsService.getSportsAllEventListAsync(vectorSportsEvents);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "SCB ServiceManager object is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to process sports event for live sports contextual banners.
     * @param vectorSportsEvent : Emma sports event list.
     */
    private void processSportsEvent(@NonNull VectorSportsEvent vectorSportsEvent) {
        TraceLog.entryLog();
        if (vectorSportsEvent.isNull() || vectorSportsEvent.empty()) {
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .notifySportsBannerEvent(null);
            SiriusxmCommonInfo.getInstance().setSportsBannnerList(null);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "SCB processSportsEvent: VectorSportsEvent null");
        } else {
            ArrayList<ChannelInfo> channelInfoArrayList = new ArrayList<>();
            int eventSize = (int) vectorSportsEvent.size();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "SCB processSportsEvent: event size" + eventSize);
            mLogUtility.info(SiriusServiceLogIds.BANNER_GET_LIVE_SPORTS_CHANNEL_PROCESS);
            for (int index = 0; index < eventSize; index++) {
                SportsEvent event = vectorSportsEvent.at(index);
                VectorLiveChannel vectorLiveChannel = new VectorLiveChannel();
                processSportsChannelList(channelInfoArrayList, event, vectorLiveChannel);
            }
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "SCB processSportsEvent: sports event triggered");
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .notifySportsBannerEvent(channelInfoArrayList);
            SiriusxmCommonInfo.getInstance().setSportsBannnerList(channelInfoArrayList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to process each live sports event channels.
     * @param channelInfoArrayList : Live sports contextual banner array list.
     * @param event : Object of each SportsEvent.
     * @param vectorLiveChannel : Object of VectorLiveChannel.
     */
    private void processSportsChannelList(ArrayList<ChannelInfo> channelInfoArrayList,
                                          SportsEvent event, VectorLiveChannel vectorLiveChannel) {
        TraceLog.entryLog();
        String gameState = event.state().get().toString();
        SportsEventState sportsState = event.state().get();
        if (event.getChannels(vectorLiveChannel) == Status.OK) {
            if (SportsEventState.Scheduled.toString().equalsIgnoreCase(gameState)) {
                // CACDF-77623
                gameState = SiriusxmConstants.SiriusxmGameState.UPCOMING;
            }
            for (int i = 0; i < vectorLiveChannel.size(); i++) {
                ChannelInfo channelInfo = new ChannelInfo();
                LiveChannel channel = vectorLiveChannel.at(i);
                channelInfo.setChannelNumber(channel.channelNumber());
                if (sportsState == SportsEventState.InProgress) {
                    channelInfo.setContextualBanner(event.getCurrentDivisionDisplayString());
                } else {
                    channelInfo.setContextualBanner(gameState);
                }
                channelInfo.setChannelType(SiriusxmConstants.ChannelType.SPORTS);
                channelInfoArrayList.add(channelInfo);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "SCB Sports event: Ch No:"
                        + channel.channelNumber()
                        + "div str" + event.getCurrentDivisionDisplayString()
                        + "chInfo banner" + channelInfo.getContextualBanner());
                mLogUtility.info(SiriusServiceLogIds.BANNER_GET_LIVE_SPORTS_CHANNEL_DETAIL, "Ch No:"
                        + channel.channelNumber()
                        + "div str" + event.getCurrentDivisionDisplayString()
                        + "chInfo banner" + channelInfo.getContextualBanner());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "Sports event: getChannels event status NOK");
        }
    }

    /**
     * @brief  Method to get the favorite items.
     * @return Favorites : Object of favorites.
     */
    public Favorites getFavoritesObject() {
        TraceLog.entryLog();
        Favorites favoriteChannels = new Favorites() {
            @Override
            public void onResult() {
                super.onResult();
                if (status() == AsyncStatus.OK) {
                    printFavChannelAndSportsTeam(this);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "getFavoritesList NOK");
                }
            }
        };
        TraceLog.exitLog();
        return favoriteChannels;
    }

    /**
     * @brief This method is used to print the favorite list.
     * @param favorites : Emma favorite object.
     */
    private void printFavChannelAndSportsTeam(Favorites favorites) {
        VectorFavoriteItem favoriteItems = new VectorFavoriteItem();
        if (favorites != null && favorites.getAllFavorites(favoriteItems) == Status.OK) {
            int favSize = (int) favoriteItems.size();
            TraceLog.log(Log.INFO, TAG, "Favorite list item size is : " + favSize);
            mLogUtility.info(SiriusServiceLogIds.SXM_SMART_FAVORITES_LIST_SIZE, favSize);
            String favorite;
            for (int pos = SiriusxmConstants.ZERO_VALUE; pos < favSize; pos++) {
                FavoriteItem fav = favoriteItems.at(pos);
                if (fav.getType().get() == Favorites.Favorite.LiveChannel) {
                    LiveChannel favLiveChannel = new LiveChannel();
                    fav.getLiveChannel(favLiveChannel);
                    favorite = "FavoriteType: LiveChannel. ChannelNumber: "
                            + favLiveChannel.channelNumber() + " at index : " + pos;
                    TraceLog.log(Log.INFO, TAG, favorite);
                    mLogUtility.info(SiriusServiceLogIds.SXM_SMART_FAVORITE_CHANNEL_NUMBER, favorite);
                } else if (fav.getType().get() == Favorites.Favorite.SportsTeam) {
                    SportsTeam favSportsTeam = new SportsTeam();
                    fav.getSportsTeam(favSportsTeam);
                    favorite = "Name of team : " + favSportsTeam.name() + " abbreviation() : "
                            + favSportsTeam.abbreviation() + " teamId : " + favSportsTeam.teamId();
                    TraceLog.log(Log.INFO, TAG, favorite);
                    mLogUtility.info(SiriusServiceLogIds.SXM_SMART_FAVORITE_CHANNEL_NUMBER, favorite);
                } else {
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Favorite is not Channel");
                }
            }
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Fetching favorite items "
                    + "success");
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Fetching favorite failed");
        }
    }

    /**
     * @brief This method is called to update play head controls.
     * @param baseInformation : Emma object for now playing base information.
     */
    public void updatePlayHeadControls(NowPlayingBaseInformation baseInformation) {
        if (!baseInformation.isNull()) {
            boolean forwardSkipAllowed = baseInformation.isForwardSkipAllowed();
            boolean backwardSkipAllowed = baseInformation.isBackwardSkipAllowed();
            int availableForwardSkips = baseInformation.availableForwardSkips();
            int availableBackwardSkips = baseInformation.availableBackwardSkips();
            String baseInfo = "nowPlayingBaseInformation "
                    + "isForwardSkip" + forwardSkipAllowed
                    + "isBackwardSkip " + backwardSkipAllowed
                    + "availableFwdSkips " + availableForwardSkips
                    + "availableBwdSkips " + availableBackwardSkips;
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, baseInfo);
            mLogUtility.info(SiriusServiceLogIds.SXM_NOW_PLAY_BASE_INFO, baseInfo);
            PlayHeadControl playHeadControl = new PlayHeadControl();
            playHeadControl.setForwardSkipAllowed(forwardSkipAllowed);
            playHeadControl.setBackwardSkipAllowed(backwardSkipAllowed);
            playHeadControl.setAvailableForwardSkips(availableForwardSkips);
            playHeadControl.setAvailableBackwardSkips(availableBackwardSkips);
            SiriusxmCommonInfo.getInstance().setSkipAllowedStatus(forwardSkipAllowed, backwardSkipAllowed);
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications().notifyPlayHeadControls(playHeadControl);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "nowPlayingBaseInformation is null");
        }
    }

    /**
     * @brief This method is used to convert the audio status to int.
     * @param availability : Boolean status of the audio availability.
     *
     */
    public int convertAudioStatus(boolean availability) {
        int audioStatus;
        if (availability) {
            audioStatus = SiriusxmConstants.Audio.AVAILABLE;
        } else {
            audioStatus = SiriusxmConstants.Audio.NOT_AVAILABLE;
        }
        return audioStatus;
    }

    /**
     * @brief This method is used get channel availability and up-sell status.
     * @param liveChannel : Emma LiveChannel object.
     * @param siriusxmChannelContent : Object of SiriusxmChannelContent.
     */
    public static void getChannelAvailabilityUpsellStatus(LiveChannel liveChannel,
                                                          SiriusxmChannelContent siriusxmChannelContent) {
        boolean isUpSell = false;
        boolean isChannelAvailable = true;
        String logMessage = "getChannelAvailabilityStatus: ";
        ServiceManager mServiceManager = SiriusxmServiceManager.getInstance().getServiceManager();
        if (mServiceManager != null) {
            IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
            Banner banner = new Banner();
            if (userDataService.getBanner(liveChannel, banner).isSuccessful()) {
                String resourceId = banner.text().resourceId();
                if (resourceId != null) {
                    logMessage += "resourceId:" + resourceId;
                    if (resourceId.equalsIgnoreCase(Banner.ResourceId.getUpgradeToListen())) {
                        isUpSell = true;
                        isChannelAvailable = false;
                    } else if (resourceId.equalsIgnoreCase(Banner.ResourceId.getUnavailable())
                            || resourceId.equalsIgnoreCase(Banner.ResourceId.getSubscribeToListen())) {
                        isChannelAvailable = false;
                    } else {
                        logMessage += "unknown resourceId";
                    }
                } else {
                    logMessage += "resourceId is null";
                }
            } else {
                logMessage += "getBanner failed for LiveChannel";
            }
        } else {
            logMessage += "ServiceManager is null";
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, logMessage);
        }
        logMessage += "isChannelAvailable() : " + isChannelAvailable + "isUpSell:" + isUpSell;
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, logMessage);
        siriusxmChannelContent.setIsUpSell(isUpSell);
        siriusxmChannelContent.setChannelAvailability(isChannelAvailable);
    }


    /**
     * @brief This method is used get channel availability and up-sell status.
     *        This method is written with reference of method {@link #getChannelAvailabilityUpsellStatus}
     * @param liveChannel : Emma LiveChannel object.
     * @return  boolean : status isChannelAvailable.
     */
    public static boolean getChannelAvailabilityStatus(LiveChannel liveChannel) {
        boolean isChannelAvailable = true;
        String logMessage = "getChannelAvailabilityStatus: " + liveChannel.channelNumber();
        ServiceManager mServiceManager = SiriusxmServiceManager.getInstance().getServiceManager();
        if (mServiceManager != null) {
            IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
            Banner banner = new Banner();
            if (userDataService.getBanner(liveChannel, banner).isSuccessful()) {
                String resourceId = banner.text().resourceId();
                if (resourceId != null) {
                    logMessage += "resourceId:" + resourceId;
                    if (resourceId.equalsIgnoreCase(Banner.ResourceId.getUpgradeToListen())
                            || resourceId.equalsIgnoreCase(Banner.ResourceId.getUnavailable())
                            || resourceId.equalsIgnoreCase(Banner.ResourceId.getSubscribeToListen())) {
                        isChannelAvailable = false;
                    } else {
                        logMessage += "unknown resourceId";
                    }
                } else {
                    logMessage += "resourceId is null";
                }
            } else {
                logMessage += "getBanner failed for LiveChannel";
            }
        } else {
            logMessage += "ServiceManager is null";
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, logMessage);
        }
        logMessage += "isChannelAvailable() : " + isChannelAvailable;
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, logMessage);
        return isChannelAvailable;
    }

    /**
     * @brief  Method to get the file against an Uri path.
     * @param  uri : Uri of the file.
     * @return File : Object of file.
     */
    public static File getFileForUri(Uri uri) {
        Context context = SiriusxmServiceManager.getInstance().getContext();
        File newFile = FileProvider.getFileForUri(
                context,
                SxmConstants.AUTHORITY_FILE_PROVIDER,
                uri);
        return newFile;
    }

    /**
     * @brief  This method checks whether a file exist for an Uri.
     * @param  uri : Uri of the file.
     * @return boolean : True if file exists.
     */
    public static boolean isFileExist(Uri uri) { // PASS URI HERE AND CHECK FILE EXIST
        File newFile = getFileForUri(uri);
        return newFile.exists();
    }
}
