/**
 * @file        MtpServiceClient.java
 * @brief       This class is responsible for register and unregister required services.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.appservice.mtpservice.mtpbrowserclient;

import static android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION;
import static com.mitsubishielectric.ahu.appservice.mtpservice.utils.MtpFileProvider.getUriForFile;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.EMPTY_STRING;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.ALL_RESPONSE_RECEIVED;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.BROWSE_ITEM_TYPE_ALBUM;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.BROWSE_ITEM_TYPE_ARTIST;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.BROWSE_ITEM_TYPE_DEFAULT;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.BROWSE_ITEM_TYPE_FOLDER;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.BROWSE_ITEM_TYPE_GENRE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.BROWSE_ITEM_TYPE_PLAYLIST;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.BROWSE_ITEM_TYPE_SONG;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.BROWSE_SUBSCRIPTION_PAGE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.BROWSE_SUBSCRIPTION_PAGE_SIZE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.CATEGORY_SIZE_ZERO;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.CHAR_SEARCH_KEY;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.CHAR_SEARCH_WHT;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.CONTEXT_METADATA_CATEGORY;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.CONTEXT_NOW_PLAYING;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.CUSTOM_ACTION_BROWSE_LIST_SIZE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.CUSTOM_ACTION_BROWSE_LIST_SIZE_WHT;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.CUSTOM_ACTION_FOR_PLAY_LIST;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.CUSTOM_ACTION_RESUME_PLAY_BACK;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.DEFAULT_COLLECION_SET_SIZE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.DEFAULT_EXPECTED_RESP_SIZE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.DEFAULT_INDEX;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.DEFAULT_MEDIA_ITEM_ID;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.DEFUALT_ENTRY_FIRST_SUBSCRIPTION;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.DEFUALT_ENTRY_FOR_SUBSCRIPTN;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.DEFUALT_LEN_FOR_SUBSCRPTN;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.DELAY_FOR_SENDING_CUSTOM_ACTION_FOR_PLAY_LIST;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.DELAY_SUBSCRIPTION_FOR_SONGS;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.DEVICE_ID_IDENTIFIER;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.FILE_READING_ERROR_TIMER_DELAY;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.ID_ARTIST_ALBUM_TRACK;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.ID_SUB_STRING_FOLDER;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.ID_SUB_STRING_FOLDER_ALL_SONG;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.INDEX_VALUE_ZERO;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.INVALID_CATEGORY_SIZE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_DEVICE_ID;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_PLAYING_CONTEXT;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.MTP_BROWSER_SERVICE_CLASS_NAME;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.MTP_BROWSER_SERVICE_PKG_NAME;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.MTP_BROWSE_SEARCH_SORT_MODE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.MTP_DEFAULT_LIST_SIZE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.MTP_INDEX_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.MTP_TRACK_IDENTIFIER_REGEX;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.NUMBER_REGX_PATTERN;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.PARENT_ID_ALBUMS;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.PARENT_ID_ARTISTS;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.PARENT_ID_ARTIST_ALBUM;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.PARENT_ID_FOLDERS;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.PARENT_ID_GENRES;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.PARENT_ID_PLAYLISTS;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.PARENT_ID_ROOT;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.PARENT_ID_SONGS;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.SEARCH_CATEGORY_STRING_SEPERATOR;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.SEARCH_QUERY_ALBUMS;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.SEARCH_QUERY_ARTISTS;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.SEARCH_QUERY_GENRES;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.SEARCH_QUERY_PLAYLISTS;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.SEARCH_QUERY_SONGS;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.SEND_CUSTOM_ACTION_FOR_GETTING_CURRENT_PLAY_LIST;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.SMART_SEARCH_IDENTIFIER;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.SMART_SEARCH_WHT;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.SUBSCRIBE_FOR_ID_WHT;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.SUBSCRIBE_PARENT_ID_KEY;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.SUBSCRIPTION_BUNDLE_KEY_SORT_MODE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.SUBSCRIPTION_COMPLETED;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.SUBSCRIPTION_FOR_SONGS_WHT;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.UNKNOWN_CATEGORY_NAME_FROM_STACK;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.UNKNOWN_CATEGORY_NAME_TO_HMI;

import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.RemoteException;
import android.support.v4.media.MediaBrowserCompat;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.MediaControllerCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;
import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mtpservice.IMtpServiceNotification;

import com.mitsubishielectric.ahu.appservice.mtpservice.MtpServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mtpservice.utils.MediaConnectionManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.MtpDeviceStatus;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.SyncFailedException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

/**
 *@bref This class is responsible for register required services and start/stop them individually
 */

public class MtpServiceClient {

    /**
     * Static variable for keeping the instance of MtpServiceClient
     */
    private static final MtpServiceClient MTP_SERVICE_CLIENT = new MtpServiceClient();

    /**
     * Member variable for keeping the source type.
     */
    private int mMtpSourceType;

    /**
     * Member variable for keeping the port id.
     */
    private String mMtpPortId;

    /**
     * Member variable to store mtp port device related information.
     */
    private List<PortDeviceDetailsOfMtp> mPortDeviceDetails = new ArrayList<>();

    /**
     * Member variable for keeping the instance of MediaBrowserCompat.
     */
    private MediaBrowserCompat mMediaBrowserCompat;

    /**
     * Variable to keep MediaSessionCompat token
     */
    private MediaSessionCompat.Token mToken;

    /**
     * Variable to keep MediaControllerCompat object
     */
    private MediaControllerCompat mMediaControllerCompat;

    /**
     * Member variable for storing context.
     */
    private Context mContext;

    /**
     * Variable to keep MediaControllerCompat.TransportControls object
     */
    private MediaControllerCompat.TransportControls mMediaTransportControls;

    /**
     * Member variable for keeping the instance of MtpServiceNotification
     */
    private IMtpServiceNotification mMtpServiceNotification;

    /**
     * Member variable for keeping the instance of MtpMediaControllerCallback.
     */
    private MtpMediaControllerCallback mMediaControllerCompatCallback;

    /**
     * Member variable for keeping the instance of MtpBrowseServiceCallback.
     */
    private MtpBrowseServiceCallback mMtpBrowseServiceCallback;

    /**
     * Member variable for keeping the instance of MtpSearchCallback.
     */
    private MtpSearchCallback mMtpSearchCallback;

    /**
     * Member variable for keeping the instance of MtpSmartSearchCallback.
     */
    private MtpSearchCallback mSmartSearchCallbackObject;

    /**
     * Member variable for keeping the status of subscribed songs to start
     */
    private boolean mSubscribedSongsToStartPlayback;

    /**
     * Member variable for keeping the status of subscrib call start from client side
     */
    private boolean mSubscribedFromClientSide = false;

    /**
     * Member variable for keeping the status of mtp indexing status.
     */
    private boolean mMtpIndexingCompletedNotified;

    /**
     * Member variable for keeping the status of mtp playback status.
     */
    private boolean mMtpPlaybackSequenceStarted;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to keep MediaMetaData
     */
    private MediaMetadataCompat mMediaMetadata;

    /**
     * Member variable for storing bundle for subscribe calls.
     */
    private Bundle mSubscriptionBundle = new Bundle();

    /**
     * Member variable to store subscription start index.
     */
    private int mSubscriptionStartIndex;

    /**
     * Member variable to store subscription end index.
     */
    private int mSubscriptionEndIndex;

    /**
     * Member variable for keeping the status mtp play back status.
     */
    private boolean mMtpPlaybackStopped = false;

    /**
     * List for keeping current play list
     */
    private List<MediaBrowserCompat.MediaItem> mCurrentPlayList = new ArrayList<>();

    /**
     * List for keeping current browse list
     */
    private List<MediaBrowserCompat.MediaItem> mCurrentBrowseList = new ArrayList<>();

    /**
     * Member variable to keep total tracks in current play list
     */
    private int mTotalTracksInCurrentPlayList = INDEX_VALUE_ZERO;

    /**
     * Member variable to keep total tracks in current play list
     */
    private int mCurrentTrackInPlayList = INDEX_VALUE_ZERO;

    /**
     * Member variable for storing size of current browse category list
     */
    private int mBrowseCategoryListSize = DEFAULT_INDEX;

    /**
     * Variable to store MTP media item id
     */
    private String mBrowseParentId = null;

    /**
     * Variable to store MTP device item id
     */
    private String mMtpDeviceId = null;

    /**
     * Member variable to store abc Selection index.
     */
    private List<AbcSectionIndex> mAbcSelectionIndex = new ArrayList<>();
    /**
     * List for keeping current search list
     */
    private List<MediaBrowserCompat.MediaItem> mCurrentSearchList = null;

    /**
     * Member variable for storing size of current browse category list
     */
    private int mSearchCategoryListSize = DEFAULT_INDEX;

    /**
     * Variable to store search query
     */
    private String mSearchQuery = null;

    /**
     * Variable to store status of searching
     */
    private boolean mSearchIsOngoing = false;

    /**
     * Variable to store status of browse started or not
     */
    private boolean mBrowseForCategoriesStarted = false;

    /**
     * Variable to store search candidates for intelligent search
     */
    private String mSearchCandidates = Constants.CHARACTERS;

    /**
     * Member variable for keeping the playback resume command sent status
     */
    private boolean mResumePlaybackCommandSent = false;

    /**
     * Member variable to check that root subscribed to send play_device custom action
     */
    private boolean mSubscribedRootToSendPlayDeviceCustomAction = false;

    /**
     * Variable to MTP cover art path
     */
    private String mMtpCoverArtPath = null;

    /**
     * Member variable for storing the id of current track
     */
    private int mCurrentTrackId = DEFAULT_INDEX;

    /**
     * Member variable for keeping the instance of MtpSearchCallback.
     */
    private MtpSearchCallback mSearchCallbackObject;

    /**
     * Member variable for keeping the instance of Handler Thread for search.
     */
    private HandlerThread mSearchHandlerThread = new HandlerThread("searchHandlerThread");

    /**
     * Member variable for keeping the instance of Handler Thread for sending Custom command.
     */
    private HandlerThread mItemsQueryHandlerThread = new HandlerThread("sendCustomHandlerThread");

    /**
     * Handler to handle messages for search actions
     */
    private Handler mSearchItemSizeHandler;

    /**
     * Handler that handles quering like getting items size and list.
     */
    private Handler mItemsQueryHandler;

    /**
     * Hashtable to keep expected response data from stack.
     */
    private Hashtable<String, Integer> mExpectedRespTable;

    /**
     * Number of expected responses from stack.
     */
    private int mNumberOfRespExpected = CONST_ZERO;

    /**
     * Number of responses received from stack before list size notified.
     */
    private int mNumberOfRespReceived = CONST_ZERO;

    /**
     * Member variable to keep current browse context
     */
    private BrowseContext mCurrentPlayingContext =  new BrowseContext();

    /**
     * MTP Error status
     */
    private int mMtpErrorStatus = Constants.ErrorStatus.NO_ERROR;

    /**
     * Boolean variable determine folder browse or metadata browse.
     */
    private boolean mIsFolderBrowse = false;

    /**
     * Member variable to keep active Browse context received from HMI.
     */
    private BrowseContext mActiveBrowseContext = null;

    /**
     * Member variable to keep list of port numbers for the source USB1
     */
    private List<String> mUsb1PortList = new ArrayList<>();

    /**
     * Member variable to keep list of port numbers for the source USB2
     */
    private List<String> mUsb2PortList = new ArrayList<>();

    /**
     * MTP track list size
     */
    private int mMtpSongListSize = INDEX_VALUE_ZERO;

    /**
     * List for keeping track list for playback
     */
    private List<MediaBrowserCompat.MediaItem> mMtpSongList = null;

    /**
     * Member variable for keeping the device port number.
     */
    private String mDevicePortNumber = null;

    /**
     * Member variable for keeping the parent id.
     */
    private String mParentId = null;

    /**
     * Member variable for keeping the instance of Indexing Status.
     */
    private final MediaIndexingStatus mMediaIndexingStatus
            = new MediaIndexingStatus(Constants.IndexingStatus.NOT_AVAILABLE, INDEX_VALUE_ZERO);

    /**
     * Member variable for keeping the singleton instance of MediaConnectionManager
     */
    private MediaConnectionManager mMediaCmsConnectionManager = MediaConnectionManager.getInstance();

    /**
     * @brief Member variable for keeping the instance of MediaBrowserCompat.ConnectionCallback.
     */
    private final MediaBrowserCompat.ConnectionCallback mConnectionCallbacks =
        new MediaBrowserCompat.ConnectionCallback() {
            @Override
            public void onConnected() {
                if (mMediaBrowserCompat == null) {
                    mMediaBrowserCompat = new MediaBrowserCompat(mContext,
                            new ComponentName(MTP_BROWSER_SERVICE_PKG_NAME, MTP_BROWSER_SERVICE_CLASS_NAME),
                            mConnectionCallbacks, null);
                }
                TraceLog.log(TAG, "MediaBrowserCompat onConnected Callback");
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_ON_CONNECTED_CLBK);
                if (mMediaControllerCompatCallback == null) {
                    mMediaControllerCompatCallback = new MtpMediaControllerCallback();
                }
                if (mMtpBrowseServiceCallback == null) {
                    mMtpBrowseServiceCallback = new MtpBrowseServiceCallback();

                }
                if (mMtpSearchCallback == null) {
                    mMtpSearchCallback = new MtpSearchCallback();
                }

                if (mSmartSearchCallbackObject == null) {
                    mSmartSearchCallbackObject = new MtpSearchCallback();
                }

                mSmartSearchCallbackObject.setCanNotifyWithSize(false);
                mSmartSearchCallbackObject.initMtpServiceNotification(mMtpServiceNotification);

                mMediaControllerCompatCallback.initMtpServiceNotification(mMtpServiceNotification);
                mMtpBrowseServiceCallback.initMtpServiceNotification(mMtpServiceNotification);
                mMtpSearchCallback.initMtpServiceNotification(mMtpServiceNotification);

                createDefaultCurrentPlayingContext();
                setupMediaController();
            }

            @Override
            public void onConnectionSuspended() {
                TraceLog.log(TAG, "MediaBrowserCompat onConnectionSuspended Callback");
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_ON_CONNECTION_SUSPND_CLBK);
            }

            @Override
            public void onConnectionFailed() {
                TraceLog.log(TAG, "MediaBrowserCompat onConnectionFailed Callback");
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_ON_CONNECTION_FAILED_CLBK);
            }
        };

    /**
     * Variable to keep the object of skip to next track on file error timeout handler
     */
    private Handler mFileReadingErrorTimeoutHandler = new Handler();

    /**
     * Variable to keep the connection wait timer started state
     */
    private boolean mFileReadingErrorTimerStarted = false;

    /**
     * Runnable to define the object of file reading error timeout action
     */
    private Runnable mFileReadingErrorTimeoutAction = new Runnable() {
        @Override
        public void run() {
            if (mMtpServiceNotification != null) {
                mFileReadingErrorTimerStarted = false;
                skipToNextTrackOnFileReadingErrorTimeout();
            }
        }
    };

    /**
     * @brief Private constructor to make class singleton
     */
    private MtpServiceClient() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mExpectedRespTable = new Hashtable<>();
        initializeHandlers();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize mtp service
     * @param mtpDeviceId : Mtp device id
     */
    private void initializeMtpService(String mtpDeviceId) {
        TraceLog.entryLog();
        String deviceId  = mtpDeviceId;
        TraceLog.log(TAG, "Subscribe for device id : " + deviceId);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_INIT_MTP_SRV_SUBSCRB_DEV_ID, deviceId);
        updateSubscriptionBundle(BROWSE_SUBSCRIPTION_PAGE, BROWSE_SUBSCRIPTION_PAGE_SIZE);
        subscribeForId(mtpDeviceId);
        TraceLog.exitLog();
    }


    /**
     * Method to create default browse context for current playing context.
     */
    private void createDefaultCurrentPlayingContext() {
        TraceLog.entryLog();
        mCurrentPlayingContext.setCategoryType(Constants.BrowseCategory.BROWSE_SONGS);
        mCurrentPlayingContext.setItemId(Constants.DEFAULT_INVALID_VALUE);
        mCurrentPlayingContext.setListType(Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return object for this singleton class.
     * @return MtpServiceClient : single instance of MtpServiceClient.
     */
    public static MtpServiceClient getInstance() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return MTP_SERVICE_CLIENT;
    }

    /**
     * @brief Getter method for mMediaControllerCompat
     * @return MediaControllerCompat : MediaControllerCompat
     */
    public MediaControllerCompat getMediaControllerCompat() {
        return mMediaControllerCompat;
    }

    /**
     * @brief Method to register services needed from Mtp stack.
     */
    public void connectToMtpMediaBrowserService(Context context) {
        TraceLog.entryLog();
        mContext = context;
        if (mMediaBrowserCompat == null) {
            mMediaBrowserCompat = new MediaBrowserCompat(context,
                    new ComponentName(MTP_BROWSER_SERVICE_PKG_NAME, MTP_BROWSER_SERVICE_CLASS_NAME),
                    mConnectionCallbacks, null);
            mMediaBrowserCompat.connect();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize MtpServiceNotification.
     * @param serviceNotification : IMtpServiceNotification
     */
    public void initMtpServiceNotification(IMtpServiceNotification serviceNotification) {
        TraceLog.entryLog();
        mMtpServiceNotification = serviceNotification;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize handlers for actions.
     */
    private void initializeHandlers() {
        mSearchHandlerThread.start();
        mItemsQueryHandlerThread.start();
        //Handler to handle messages for search actions.
        mSearchItemSizeHandler = new Handler(mSearchHandlerThread.getLooper()) {
            @Override
            public void handleMessage(Message msg) {
                int categoryType = msg.arg1;
                if (msg.what == CHAR_SEARCH_WHT) {
                    Bundle msgBundle = msg.getData();
                    if (msgBundle != null) {
                        TraceLog.log(Log.INFO, Constants.TAG, "mSearchItemSizeHandler "
                                + "CHAR_SEARCH_WHT");
                        if (msgBundle.containsKey(CHAR_SEARCH_KEY) && msgBundle.getString(CHAR_SEARCH_KEY) != null) {
                            // Fix for CACDF-14293
                            if (categoryType == Constants.BrowseCategory.BROWSE_MTP_CHAR_SEARCH) {
                                mSearchCallbackObject = new MtpSearchCallback();
                                mSearchCallbackObject.setCanNotifyWithSize(false);
                                mSearchCallbackObject.initMtpServiceNotification(mMtpServiceNotification);
                                TraceLog.log(Log.INFO, TAG, "Disable CallBack for category :" + categoryType);
                            } else {
                                mSearchCallbackObject = mMtpSearchCallback;
                            }

                            String searchString = msgBundle.getString(CHAR_SEARCH_KEY);
                            String smartSearchQuery = SMART_SEARCH_IDENTIFIER
                                    + SEARCH_CATEGORY_STRING_SEPERATOR
                                    + searchString;

                            TraceLog.log(Log.INFO, Constants.TAG, "getSearchItemSize" + smartSearchQuery);
                            mLogUtility.warn(MtpServiceLogIds.MTP_SRV_CLNT_GET_SEARCH_ITM_SIZE, smartSearchQuery);

                            TraceLog.log(Log.INFO, TAG, "mSearchItemSizeHandler "
                                    + "searching for string : " + smartSearchQuery);
                            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_SEARCH_HANDLER_HNDL_MSG_CHAR_SEARCH,
                                    smartSearchQuery);
                            if (mMediaBrowserCompat != null) {
                                if (categoryType == Constants.BrowseCategory.BROWSE_MTP_CHAR_SEARCH) {
                                    mMediaBrowserCompat.search(smartSearchQuery, null, mSmartSearchCallbackObject);
                                } else {
                                    mMediaBrowserCompat.search(smartSearchQuery, null, mSearchCallbackObject);
                                }
                            } else {
                                mLogUtility.info(
                                        MtpServiceLogIds.MTP_SRV_CLNT_SEARCH_HANDLER_HNDL_MSG_CHAR_SEARCH_COMPAT_NULL,
                                        smartSearchQuery);
                            }
                        }
                    }
                }
            }
        };

        //Handler to handle messages for getting category list size.
        mItemsQueryHandler = new Handler(mItemsQueryHandlerThread.getLooper()) {
            @Override
            public void handleMessage(Message msg) {
                switch (msg.what) {
                    case CUSTOM_ACTION_BROWSE_LIST_SIZE_WHT:
                        TraceLog.log(Log.INFO, TAG, " mItemsQueryHandler::handleMessage :"
                                + " CUSTOM_ACTION_BROWSE_LIST_SIZE_WHT : sendCustomAction ");
                        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_ITMS_QRY_HANDLER_BROWSE_LIST_SIZE);
                        mMediaTransportControls.sendCustomAction(
                                CUSTOM_ACTION_BROWSE_LIST_SIZE, null);
                        break;
                    case SMART_SEARCH_WHT: {
                        TraceLog.log(Log.INFO, Constants.TAG, "SMART_SEARCH_WHT mItemsQueryHandler ");
                        TraceLog.log(Log.INFO, TAG, "mItemsQueryHandler : smart Search disabled...");
                        String smartSearchQuery = SMART_SEARCH_IDENTIFIER + SEARCH_CATEGORY_STRING_SEPERATOR + "";
                        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_ITMS_QRY_HANDLER_SMART_SEARCH);
                        if (mMediaBrowserCompat != null && mMediaBrowserCompat.isConnected()) {
                            mMediaBrowserCompat.search(smartSearchQuery, null, mSmartSearchCallbackObject);
                        } else {
                            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_ITMS_QRY_HANDLER_BROWSE_COMPAT_NULL);
                        }
                    }
                    break;
                    case SUBSCRIPTION_FOR_SONGS_WHT:
                        TraceLog.log(Log.INFO, Constants.TAG, "SUBSCRIPTION_FOR_SONGS_WHT mItemsQueryHandler ");
                        if (mMtpSongList != null && !mMtpSongList.isEmpty()) {
                            mMtpSongList.clear();
                        }
                        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_ITMS_QRY_HANDLER_SONG_SUBSCRPTN);
                        mSubscribedSongsToStartPlayback = true;
                        updateSubscriptionBundle(BROWSE_SUBSCRIPTION_PAGE, BROWSE_SUBSCRIPTION_PAGE_SIZE);
                        subscribeForId(PARENT_ID_SONGS);
                        TraceLog.log(TAG, "Subscribed for __SONGS__");
                        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_SUBSCRBD_SONGS);
                        mMtpIndexingCompletedNotified = false;
                        break;
                        case SUBSCRIBE_FOR_ID_WHT:
                            TraceLog.log(Log.INFO, Constants.TAG, "mItemsQueryHandler SUBSCRIBE_FOR_ID_WHT ");
                            Bundle msgBundle = msg.getData();
                            if (msgBundle != null) {
                                if (msgBundle.containsKey(SUBSCRIBE_PARENT_ID_KEY)
                                        && msgBundle.getString(SUBSCRIBE_PARENT_ID_KEY) != null) {
                                    if (mMediaBrowserCompat != null) {
                                        if (mParentId != null) {
                                            mMediaBrowserCompat.unsubscribe(mParentId);
                                        }
                                        mParentId = msgBundle.getString(SUBSCRIBE_PARENT_ID_KEY);
                                        TraceLog.log(Log.INFO, Constants.TAG, "subscribeForId parentId "
                                                + mParentId);
                                        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_SUBSCRB_FOR_ID_PARENT_ID,
                                                mParentId);
                                        TraceLog.log(Log.INFO, Constants.TAG, "subscribeForId bundle "
                                                + mSubscriptionBundle.toString());
                                        mLogUtility.info(
                                                MtpServiceLogIds.MTP_SRV_CLNT_SUBSCRB_FOR_ID_BUNDLE,
                                                mSubscriptionBundle.toString());
                                        mMediaBrowserCompat.subscribe(mParentId,
                                                mSubscriptionBundle,
                                                mMtpBrowseServiceCallback);
                                    }
                                } else {
                                    TraceLog.log(Log.WARN, Constants.TAG, "mItemsQueryHandler SUBSCRIBE_FOR_ID_WHT"
                                            + " not contains valid bundle");
                                }
                            } else {
                                TraceLog.log(Log.WARN, Constants.TAG, "mItemsQueryHandler SUBSCRIBE_FOR_ID_WHT "
                                        + "Bundle is null!");
                            }
                            break;

                    case SEND_CUSTOM_ACTION_FOR_GETTING_CURRENT_PLAY_LIST:
                        TraceLog.log(Log.INFO, TAG, " mItemsQueryHandler::handleMessage :"
                                + " SEND_CUSTOM_ACTION_FOR_GETTING_CURRENT_PLAY_LIST : sendCustomAction ");
                        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_ITMS_QRY_HANDLER_CUSTOM_ACTION_FOR_PLAY_LIST);
                        mMediaTransportControls.sendCustomAction(CUSTOM_ACTION_FOR_PLAY_LIST, null);
                        break;
                    default:
                        TraceLog.log(Log.WARN, TAG, "getCategoryListSize::mSmartSearchHandler "
                                + ": Unhandled Message...");
                }
            }
        };
    }

    /**
     * @brief Method to unregister services needed from Mtp stack.
     */
    public void unRegisterMediaService() {
        TraceLog.entryLog();
        if (mMediaBrowserCompat != null) {
            mMediaBrowserCompat.disconnect();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get MediaBrowserServiceConnectionCallbacks.
     */
    public MediaBrowserCompat.ConnectionCallback getMediaBrowserServiceConnectionCallbacks() {
        return mConnectionCallbacks;
    }

    /**
     * @brief Method set media controller for MTP play back related activities.
     */
    public void setupMediaController() {
        TraceLog.entryLog();
        if (mMediaBrowserCompat != null) {
            mToken = mMediaBrowserCompat.getSessionToken();
        }
        try {
            mMediaControllerCompat = new MediaControllerCompat(mContext, mToken);
            mMediaControllerCompat.registerCallback(mMediaControllerCompatCallback);
            mMediaTransportControls = mMediaControllerCompat.getTransportControls();

        } catch (RemoteException remoteException) {
            TraceLog.log(TAG, "Failed to create MediaController from session token"
                    + remoteException);
            mLogUtility.warn(MtpServiceLogIds.MTP_SRV_CLNT_SETUP_MEDIA_CNTRLR_REMOTE_EXCEP,
                    remoteException.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to play
     */
    public void play() {
        TraceLog.entryLog();
        // Fix for CACDF-11913
        if (mMediaTransportControls != null && mResumePlaybackCommandSent
                && mMediaControllerCompat.getPlaybackState().getState()
                != PlaybackState.STATE_PLAYING) {
            mMediaTransportControls.play();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to play using context.
     */
    public void playUsingContext(BrowseContext browseContext) {
        TraceLog.entryLog();
        if (browseContext != null) {
            String trackId = browseContext.getItemId();
            String mediaId = trackId;
            if (trackId != null && !trackId.isEmpty()) {
                trackId = trackId.replaceAll(MTP_TRACK_IDENTIFIER_REGEX, "");
                int trackNumber = Integer.parseInt(trackId);
                if (trackNumber != mCurrentTrackId) {
                    playFromMediaId(mediaId, browseContext.getIsTrackList());
                    if (mBrowseParentId != null && !mBrowseParentId.isEmpty()
                            && !mBrowseParentId.equals(PARENT_ID_SONGS)) {
                        mCurrentPlayingContext = browseContext;
                        mCurrentPlayingContext.setItemId(mBrowseParentId);
                    } else {
                        createDefaultCurrentPlayingContext();
                    }
                }
            }
            TraceLog.log(Log.INFO, ContentValues.TAG, "playUsingContext_browseContext"
                    + browseContext.toString() + "browseParentId" + mBrowseParentId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to playFromMediaId
     * @param mediaId : Media id.
     */
    public void playFromMediaId(String mediaId, boolean isTrackList) {
        TraceLog.entryLog();
        stopFileReadingErrorTimer();
        if (mMediaTransportControls != null && mediaId != null && !mediaId.isEmpty()) {
            Bundle extras = new Bundle();
            if (isTrackList) {
                extras.putString(KEY_PLAYING_CONTEXT, CONTEXT_NOW_PLAYING);
            } else {
                extras.putString(KEY_PLAYING_CONTEXT, CONTEXT_METADATA_CATEGORY);
            }
            mMediaTransportControls.playFromMediaId(mediaId, extras);
            TraceLog.log(Log.INFO, TAG, "playFromMediaId: " + mediaId + "isTrackList: " + isTrackList);
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_PLAY_FROM_MED_ID, mediaId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pause
     * @param isStop : status of stop or normal pause
     */
    public void pause(boolean isStop) {
        TraceLog.entryLog();
        if (mMediaTransportControls != null) {
            // Fix for CACDF-12218
            if (!isStop) {
                mMediaTransportControls.pause();
                TraceLog.log(Log.INFO, TAG, "MTP pause called");
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_PAUSE_CALLED);
            } else {
                // Fix for matrix ticket 44881
                mMediaTransportControls.stop();
                mResumePlaybackCommandSent = false;
                mMtpPlaybackStopped = true;
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_PAUSE_CALLED_FOR_STOP);
                for (int i = 0; i < mPortDeviceDetails.size(); i++) {
                    if (mMtpSourceType == mPortDeviceDetails.get(i).getSourceType()
                            && mMtpPortId != null && !TextUtils.isEmpty(mMtpPortId)
                            && mPortDeviceDetails.get(i).getPortNumber().equals(mMtpPortId)) {
                        updatePlayBackStartedInfo(false, false, mMtpPortId);
                    }
                }
                //Reset Mtp source when stopped
                mMtpSourceType = Constants.SourceType.NONE;
                mMtpPortId = EMPTY_STRING;
                stopFileReadingErrorTimer();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to skip
     * @param direction : Direction to skip
     */
    public void skip(int direction) {
        TraceLog.entryLog();
        stopFileReadingErrorTimer();
        if (direction == Constants.SkipDirection.NEXT && mMediaTransportControls != null) {
            mMediaTransportControls.skipToNext();
            TraceLog.log(Log.INFO, TAG, "MTP skipToNext called");
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_SKIP_TO_NEXT_CALLED);
        } else if (direction == Constants.SkipDirection.PREV && mMediaTransportControls != null) {
            mMediaTransportControls.skipToPrevious();
            TraceLog.log(Log.INFO, TAG, "MTP skipToPrevious called");
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_SKIP_TO_PREVIOUS_CALLED);
        } else {
            TraceLog.log(TAG, "Invalid skip direction" + direction);
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_INVLD_SKIP_DIRECTION, direction);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to seek
     * @param seekInfo : The seek info
     */
    public void seek(SeekInfo seekInfo) {
        TraceLog.entryLog();
        if (seekInfo != null && mMediaTransportControls != null  && !mFileReadingErrorTimerStarted) {
            if (seekInfo.getSeekStatus() == Constants.SeekStatus.SEEK_START) {
                switch (seekInfo.getSeekDirection()) {
                    case Constants.SeekDirection.FAST_FORWARD:
                        // Fix for matrix ticket 44863 based on JIRA item CACAQ-1180
                        mMediaTransportControls.fastForward();
                        mMediaTransportControls.fastForward();
                        mMediaTransportControls.fastForward();
                        TraceLog.log(Log.INFO, TAG, "MTP seek  : fastForward");
                        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_SEEK_FASTFORWARD);
                        break;
                    case Constants.SeekDirection.FAST_REWIND:
                        // Fix for matrix ticket 44863 based on JIRA item CACAQ-1180
                        mMediaTransportControls.rewind();
                        mMediaTransportControls.rewind();
                        mMediaTransportControls.rewind();
                        TraceLog.log(Log.INFO, TAG, "MTP seek  : rewind");
                        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_SEEK_REWIND);
                        break;
                    default://No operation.
                }
            } else if (seekInfo.getSeekStatus() == Constants.SeekStatus.SEEK_STOP) {
                mMediaTransportControls.pause();
                mMediaTransportControls.play();
                TraceLog.log(Log.INFO, TAG, "getSeekStatus : SEEK_STOP");
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_SEEK_STOP);
            } else {
                TraceLog.log(Log.INFO, Constants.TAG, "Invalid Skip status");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Seek info is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Mtp service client seek SeekInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set shuffle status
     * @param shuffleStatus : shuffle status
     */
    public void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        if (mMediaTransportControls != null && mMtpIndexingCompletedNotified) {

            TraceLog.log(Log.INFO, TAG, "MTP Set shuffleStatus entry : " + shuffleStatus
                    + ":" + mMediaControllerCompat. getShuffleMode());
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_BEFORE_SET_SHUFFLE_STATUS_AND_SHUFFLE_MOD,
                    new Integer[]{shuffleStatus, mMediaControllerCompat.getShuffleMode()});
            mMediaTransportControls.setShuffleMode(shuffleStatus);
            TraceLog.log(Log.INFO, TAG, "MTP Set shuffleStatus : "
                    + mMediaControllerCompat.getShuffleMode());
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_AFTER_SET_SHUFFLE_MOD,
                    mMediaControllerCompat.getShuffleMode());
            sendCustomActionToGetShuffledPlayList();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set repeat status
     * @param repeatStatus : repeat status
     */
    public void setRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        if (mMediaTransportControls != null  && mMtpIndexingCompletedNotified) {

            TraceLog.log(Log.INFO, TAG, "MTP Set repeatStatus entry : " + repeatStatus + ":"
                    + mMediaControllerCompat.getRepeatMode());
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_BEFORE_SET_REPEAT_STATUS_AND_REPEAT_MOD,
                    new Integer[]{repeatStatus, mMediaControllerCompat.getRepeatMode()});
            mMediaTransportControls.setRepeatMode(repeatStatus);
            TraceLog.log(Log.INFO, TAG, "MTP Set repeatStatus : "
                    + mMediaControllerCompat.getRepeatMode());
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_AFTER_SET_REPEAT_MODE,
                    mMediaControllerCompat.getShuffleMode());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get shuffle status
     * @return int : Shuffle status
     */
    public int getShuffleStatus() {
        TraceLog.entryLog();
        int shuffleStatus = Constants.ShuffleStatus.SHUFFLE_OFF;
        if (mMediaControllerCompat != null) {
            shuffleStatus = mMediaControllerCompat.getShuffleMode();
            TraceLog.log(Log.INFO, TAG, "shuffleStatus : " + shuffleStatus);
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_SHUFFLE_STATUS, shuffleStatus);
        }
        TraceLog.exitLog();
        return shuffleStatus;
    }

    /**
     * @brief Method to get repeat status
     * @return int : Repeat status
     */
    public int getRepeatStatus() {
        TraceLog.entryLog();
        int repeatStatus = Constants.RepeatStatus.REPEAT_OFF;
        if (mMediaControllerCompat != null) {
            repeatStatus = mMediaControllerCompat.getRepeatMode();
            TraceLog.log(Log.INFO, TAG, "repeatStatus : " + repeatStatus);
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_REPEAT_STATUS, repeatStatus);
        }
        TraceLog.exitLog();
        return repeatStatus;
    }

    /**
     * @brief Method to get play status
     * @return boolean : Play status
     */
    public boolean getPlayStatus() {
        TraceLog.entryLog();
        boolean playStatus = false;
        int playState = PlaybackStateCompat.STATE_NONE;
        if (mMediaControllerCompat != null) {
            playState = mMediaControllerCompat.getPlaybackState().getState();
        }
        if (playState == PlaybackStateCompat.STATE_PLAYING) {
            playStatus = true;
        }
        TraceLog.log(Log.INFO, TAG, "MTP play Status : " + playStatus);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_PLAY_STATUS, playStatus);
        TraceLog.exitLog();
        return playStatus;
    }

    /**
     * @brief Function to jump current position to required position.
     * @param seekTime : Required seek time
     */
    public void jumpToPosition(int seekTime) {
        TraceLog.entryLog();
        if (mMediaTransportControls != null) {
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_JUMP_TO_TIME_POSITION, seekTime);
            mMediaTransportControls.seekTo(seekTime);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get category list size.
     * @param browseContext Browse context
     * @returns int Number of songs.
     */
    public int getCategoryListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        if (isScanningOfActiveSourceCompleted()) {
            mBrowseForCategoriesStarted = true;
            mBrowseCategoryListSize = DEFAULT_INDEX;
            mNumberOfRespReceived = CONST_ZERO;
            mSearchIsOngoing = false;
            mActiveBrowseContext = browseContext;
            int browseCategory = browseContext.getCategoryType();
            String itemId = browseContext.getItemId();
            String parentId = findParentIdFromBrowseFilter(browseCategory);
            TraceLog.log(Log.INFO, TAG, "Subscribed for parent ID " + parentId);
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_SUBSCRBD_PARENT_ID, parentId);
            if (itemId != null && itemId.equals(DEFAULT_MEDIA_ITEM_ID)) {
                TraceLog.log(Log.INFO, TAG, "Subscribed for root item");
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_SUBSCRBD_ROOT_ITEM);
            } else {
                parentId = itemId;
                TraceLog.log(Log.INFO, TAG, "Subscribed for item ID " + itemId);
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_SUBSCRBD_ITEM_ID, itemId);
            }

            updateSubscriptionBundle(BROWSE_SUBSCRIPTION_PAGE, BROWSE_SUBSCRIPTION_PAGE_SIZE);
            mItemsQueryHandler.removeCallbacksAndMessages(null);
            initiateCategorySubscriptionFor(parentId);
        } else {
            TraceLog.log(Log.INFO, TAG, "Scanning of active device not completed");
        }
        TraceLog.exitLog();
        return MTP_DEFAULT_LIST_SIZE;
    }

    /**
     * Method to initiate subscription for given parent ID if needed.
     * @param parentId : Parent ID to be subscribed.
     */
    public void initiateCategorySubscriptionFor(String parentId) {
        TraceLog.entryLog();
        boolean canTriggerSubscription = true;
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_INITIATE_SUBSCRIPTION, parentId);

        if (mExpectedRespTable != null) {
            if (mExpectedRespTable.size() > DEFAULT_COLLECION_SET_SIZE) {
                if (mExpectedRespTable.containsKey(parentId)
                        && (mCurrentBrowseList != null && mCurrentBrowseList.size() > DEFAULT_COLLECION_SET_SIZE)) {
                    TraceLog.log(Log.WARN, TAG, "Key is Already Existing in the table,"
                            + " Notifying with existing Data.");
                    mLogUtility.info(MtpServiceLogIds.INITIATE_SUBSCRIPTION_ITEM_PRESENT,
                            parentId);
                    sentSizeNotification(mCurrentBrowseList.size());
                    canTriggerSubscription = false;
                } else {
                    TraceLog.log(Log.WARN, TAG, "Clearing Expected Response Table!");
                    mExpectedRespTable.clear();
                    if (mCurrentBrowseList != null && !mCurrentBrowseList.isEmpty()) {
                        mCurrentBrowseList.clear();
                    }
                }
            }
        } else {
            mExpectedRespTable = new Hashtable<>();
        }

        if (canTriggerSubscription) {
            TraceLog.log(Log.INFO, TAG, "Pushing new element to "
                    + "Expected Response Table with KEY : " + parentId);
            mExpectedRespTable.put(parentId, DEFUALT_ENTRY_FOR_SUBSCRIPTN);
            mNumberOfRespExpected = DEFAULT_EXPECTED_RESP_SIZE;
            subscribeForId(parentId);
        } else {
            TraceLog.log(Log.WARN, TAG, "No need to Subscribe PARENT : " + parentId);
        }
        TraceLog.exitLog();
    }

    /**
     * Method to send category size notification back to HMI.
     * @param categoryListSize : The Size to be notified.
     * @return : result of notification.
     */
    public boolean sentSizeNotification(int categoryListSize) {
        TraceLog.entryLog();
        boolean status = false;
        if (mMtpServiceNotification != null && categoryListSize >= INVALID_CATEGORY_SIZE) {
            mMtpServiceNotification.notifyBrowseCategoryListSize(categoryListSize);
            status = true;
            TraceLog.log(TAG, "sentSizeNotification Category list size notified: " + categoryListSize);
        } else {
            TraceLog.log(TAG, "sentSizeNotification mMtpServiceNotification is null!" + categoryListSize);
        }

        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief To trigger browse request
     * @param browseFilter browse filter used for browsing
     */
    public void getCategoryListItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        if (browseFilter.getBrowseContext().getListType() != Constants.BrowseListType.BROWSE_SEARCH) {
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_FOR_BROWSE, browseFilter.toString());
            mSubscriptionStartIndex = browseFilter.getStartIndex();
            mSubscriptionEndIndex = mSubscriptionStartIndex + browseFilter.getItemCount();
            TraceLog.log(Log.INFO, TAG, "getCategoryListItems: " + mSubscriptionStartIndex + ":"
                    + mSubscriptionEndIndex);
            List<MediaBrowserCompat.MediaItem> categoryItems = new ArrayList<>();

            if (mCurrentBrowseList != null) {
                if (mSubscriptionEndIndex > mCurrentBrowseList.size()) {
                    mSubscriptionEndIndex = mCurrentBrowseList.size();
                }

                if (mSubscriptionStartIndex < mCurrentBrowseList.size()) {
                    for (int index = mSubscriptionStartIndex; index < mSubscriptionEndIndex; index++) {
                        if (index < mCurrentBrowseList.size()) {
                            categoryItems.add(mCurrentBrowseList.get(index));
                        } else {
                            TraceLog.log(Log.WARN, TAG, "getCategoryListItems: index : "
                                    + index + " > size : " + mCurrentBrowseList.size());
                        }
                    }
                    TraceLog.log(Log.INFO, TAG, "getBrowseItems: " + categoryItems.size());
                    parseBrowseListItems(mBrowseParentId, categoryItems);
                } else {
                    TraceLog.log(Log.WARN, TAG, "StartIndex is greater than mCurrentBrowseList size");
                }
            } else {
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_BROWSE_LIST_EMPTY);
            }
        } else {
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_FOR_SEARCH, browseFilter.toString());
            mSubscriptionStartIndex = browseFilter.getStartIndex();
            mSubscriptionEndIndex = mSubscriptionStartIndex + browseFilter.getItemCount();
            TraceLog.log(Log.INFO, TAG, "getCategoryListItemsSearch: " + mSubscriptionStartIndex + ":"
                    + mSubscriptionEndIndex);
            if (mCurrentSearchList != null) {
                if (mSubscriptionEndIndex > mCurrentSearchList.size()) {
                    mSubscriptionEndIndex = mCurrentSearchList.size();
                }
                List<MediaBrowserCompat.MediaItem> categoryItems = new ArrayList<>();
                for (int index = mSubscriptionStartIndex; index < mSubscriptionEndIndex; index++) {
                    categoryItems.add(mCurrentSearchList.get(index));
                }
                TraceLog.log(Log.INFO, TAG, "getSearchItems: " + categoryItems.size());
                parseSearchListItems(mSearchQuery, categoryItems);
            } else {
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_SEARCH_LIST_EMPTY);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get folder list size.
     * @param browseContext Browse context
     * @returns int Number of songs.
     */
    public int getFolderListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        if (isScanningOfActiveSourceCompleted()) {
            mBrowseForCategoriesStarted = true;
            mBrowseCategoryListSize = DEFAULT_INDEX;
            mNumberOfRespReceived = CONST_ZERO;
            mSearchIsOngoing = false;
            mActiveBrowseContext = browseContext;
            int browseCategory = browseContext.getCategoryType();
            String mediaItemId = browseContext.getItemId();
            String parentId = findParentIdFromBrowseFilter(browseCategory);
            TraceLog.log(Log.INFO, TAG, "Subscribed for parent ID " + mediaItemId);
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_FLDR_ITMS_SUBSCRBD_PARENT_ID, parentId);
            if (mediaItemId != null && mediaItemId.equals(DEFAULT_MEDIA_ITEM_ID)) {
                TraceLog.log(Log.INFO, TAG, "Subscribed for root item");
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_FLDR_ITMS_SUBSCRBD_ROOT_ITM);
            } else {
                parentId = mediaItemId;
                TraceLog.log(Log.INFO, TAG, "Subscribed for item ID " + mediaItemId);
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_FLDR_ITMS_SUBSCRBD_ITM_ID, mediaItemId);
            }

            updateSubscriptionBundle(BROWSE_SUBSCRIPTION_PAGE, BROWSE_SUBSCRIPTION_PAGE_SIZE);
            initiateCategorySubscriptionFor(parentId);
        } else {
            TraceLog.log(Log.INFO, TAG, "Scanning of active device not completed");
        }
        TraceLog.exitLog();
        return MTP_DEFAULT_LIST_SIZE;
    }

    /**
     * @brief Function to get folder list item
     * @param browseFilter Browse filter
     */
    public void getFolderItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        if (browseFilter.getBrowseContext().getListType() != Constants.BrowseListType.BROWSE_SEARCH) {
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_FOR_FOLDER_BROWSE,
                    browseFilter.toString());
            mSubscriptionStartIndex = browseFilter.getStartIndex();
            mSubscriptionEndIndex = mSubscriptionStartIndex + browseFilter.getItemCount();
            TraceLog.log(Log.INFO, TAG, "getFolderItems mSubscriptionStartIndex:mSubscriptionEndIndex: "
                    + mSubscriptionStartIndex + ":" + mSubscriptionEndIndex);

            if (mCurrentBrowseList != null) {
                if (mSubscriptionEndIndex > mCurrentBrowseList.size()) {
                    mSubscriptionEndIndex = mCurrentBrowseList.size();
                }
                List<MediaBrowserCompat.MediaItem> categoryItems = new ArrayList<>();
                for (int index = mSubscriptionStartIndex; index < mSubscriptionEndIndex; index++) {
                    categoryItems.add(mCurrentBrowseList.get(index));
                }
                TraceLog.log(Log.INFO, TAG, "getFolderItems size: " + categoryItems.size());
                parseBrowseListItems(mBrowseParentId, categoryItems);
            }
        } else {
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_FOR_FOLDER_SEARCH,
                    browseFilter.toString());
            mSubscriptionStartIndex = browseFilter.getStartIndex();
            mSubscriptionEndIndex = mSubscriptionStartIndex + browseFilter.getItemCount();
            TraceLog.log(Log.INFO, TAG, "getFolderSearchItems: " + mSubscriptionStartIndex + ":"
                    + mSubscriptionEndIndex);

            if (mCurrentSearchList != null) {
                if (mSubscriptionEndIndex > mCurrentSearchList.size()) {
                    mSubscriptionEndIndex = mCurrentSearchList.size();
                }
                List<MediaBrowserCompat.MediaItem> categoryItems = new ArrayList<>();
                for (int index = mSubscriptionStartIndex; index < mSubscriptionEndIndex; index++) {
                    categoryItems.add(mCurrentSearchList.get(index));
                }
                TraceLog.log(Log.INFO, TAG, "getFolderItems search items size: " + categoryItems.size());
                parseSearchListItems(mBrowseParentId, categoryItems);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief API to get current AlbumArt
     * @return String : cover art path
     */
    public String readAlbumArt() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpCoverArtPath;
    }

    /**
     * @brief Method to set member variable mSubscribedForMtpPlaybackStartup
     * @param mtpDeviceId : Mtp device id.
     */
    public void setMtpDeviceId(String mtpDeviceId) {
        TraceLog.entryLog();
        mMtpDeviceId = mtpDeviceId;
        TraceLog.log(Log.INFO, TAG, "setMtpDeviceId mtpDeviceId: " + mMtpDeviceId);
        initializeMtpService(mtpDeviceId);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to start play back of a song from current playlist
     */
    public void startPlayBackSequence() {
        TraceLog.entryLog();
        if (mMediaBrowserCompat != null) {
            for (int index = 0; index < mPortDeviceDetails.size(); index++) {
                if (mPortDeviceDetails.get(index).getSourceType() == mMtpSourceType
                        && mMtpPortId != null && !TextUtils.isEmpty(mMtpPortId)
                        && mPortDeviceDetails.get(index).getPortNumber().equals(mMtpPortId)) {
                    updateSubscriptionBundle(BROWSE_SUBSCRIPTION_PAGE, BROWSE_SUBSCRIPTION_PAGE_SIZE);
                    TraceLog.log(Log.INFO, TAG, "startPlayBackSequence deviceId: "
                            + mPortDeviceDetails.get(index).getDeviceId());
                    mSubscribedFromClientSide = true;
                    String deviceId = DEVICE_ID_IDENTIFIER + mPortDeviceDetails.get(index).getDeviceId();
                    mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_START_PLAYBACK_SEQ_SUBSCRB_DEV_ID, deviceId);
                    TraceLog.log(Log.INFO, TAG, "startPlayBackSequence deviceId: " + deviceId);
                    subscribeForId(deviceId);
                    break;
                }
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "startPlayBackSequence : " + mMediaBrowserCompat);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe song list for starting MTP playback
     */
    public void subscribeForSongsToStartMtpPlayBack() {
        TraceLog.entryLog();
        mItemsQueryHandler.removeMessages(SUBSCRIPTION_FOR_SONGS_WHT);
        mItemsQueryHandler.sendMessageDelayed(Message.obtain(mItemsQueryHandler,
                SUBSCRIPTION_FOR_SONGS_WHT), DELAY_SUBSCRIPTION_FOR_SONGS);
        TraceLog.exitLog();
    }

    /**
     * @brief getter method for mSubscribedSongsToStartPlayback
     * @return boolean : mSubscribedSongsToStartPlayback
     */
    public boolean isSubscribedSongsToStartPlayback() {
        return mSubscribedSongsToStartPlayback;
    }

    /**
     * @brief setter method for mSubscribedSongsToStartPlayback
     * @param value boolean : mSubscribedSongsToStartPlayback
     */
    public void setSubscribedSongsToStartPlayback(boolean value) {
        mSubscribedSongsToStartPlayback = value;
    }

    /**
     * @brief Method to start play back of a song using MediaId
     * @param mediaId : Media Id
     */
    public void startPlayBackUsingMediaId(String mediaId) {
        TraceLog.entryLog();
        playFromMediaId(mediaId, false);
        mMtpPlaybackStopped = false;
        TraceLog.log(Log.INFO, Constants.TAG, "playFromMediaId" + mediaId);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_PLAY_FROM_MEDIA_ID, mediaId);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set mtp connection status.
     * @param status : connection status.
     */
    public void mtpDeviceConnectionStatus(boolean status) {
        TraceLog.entryLog();
        if (!status) {
            mMediaControllerCompatCallback.setLastConnectionStatus(
                    Constants.ConnectionStatus.DISCONNECTED);
        }
        TraceLog.exitLog();
    }


    /**
     * @breief Function to get MediaMetadata
     * @return MediaMetadataCompat : mMediaMetadata
     */
    public MediaMetadataCompat getMediaMetadata() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaMetadata;
    }

    /**
     * @brief Function to set MediaMetadata
     * @param mediaMetadata : Media Metadata from client
     */
    public void setMediaMetadata(MediaMetadataCompat mediaMetadata) {
        TraceLog.entryLog();
        mMediaMetadata = mediaMetadata;
        TraceLog.exitLog();
    }

    /**
     * @brief API to get current playing track info.
     * @return TrackInfo: current playing track info
     */
    public TrackInfo getCurrentTrackData() {
        TraceLog.entryLog();
        TrackInfo trackInfo = null;
        MediaMetaData mediaMetaData = mMediaControllerCompatCallback.createMetadata(mMediaMetadata);
        if (mediaMetaData != null) {
            trackInfo = new TrackInfo(mediaMetaData, mCurrentTrackInPlayList, mTotalTracksInCurrentPlayList);
        }
        TraceLog.exitLog();
        return trackInfo;
    }

    /**
     * @brief Function to get current error status
     * @return int : Current current error status
     */
    public int getErrorStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MTP Error Status" + mMtpErrorStatus);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_ERROR_STATUS, mMtpErrorStatus);
        TraceLog.exitLog();
        return mMtpErrorStatus;
    }

    /**
     * @brief Function to get album art path from media store
     * @param bitmap : bitmap image
     * @return String : image path
     */
    public String getAlbumArtPath(Bitmap bitmap) {
        TraceLog.entryLog();
        TraceLog.entryLog();
        String coverArtPath = null;
        if (bitmap != null) {
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, Constants.ALBUM_ART_QUALITY,
                    stream);
            byte[] byteArray = stream.toByteArray();
            if (byteArray != null && byteArray.length < Constants.MAX_ALBUM_ART_SIZE) {
                coverArtPath = saveImage(bitmap);
                TraceLog.log(Log.INFO, TAG, "coverArtPath : " + coverArtPath);
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_ALBUM_ART_PATH, coverArtPath);
            } else {
                TraceLog.log(Log.INFO, TAG, "Album art size is greater than 512 KB");
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_ALBUM_ART_LIMIT);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "bitmap is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpServiceClient getAlbumArtPath bitmap");
        }
        return coverArtPath;
    }

    /**
     * @brief Function that saves image on the file system
     * @param bitmap : generated bitmap
     * @return String: image path
     * @exception FileNotFoundException : If file/directory creation is not successful
     *                                    then this exception is thrown.
     * @exception IOException           : If there was an error in streaming to a file
     *                                    this exception is thrown.
     */
    private String saveImage(Bitmap bitmap) {
        TraceLog.entryLog();
        String coverArtPath = null;
        if (bitmap != null) {
            File directory = new File(mContext.getFilesDir().getPath()
                    + Constants.PATH_DELIMITER + Constants.MEDIA_COVER_ART_DIR);
            if (!directory.exists()) {
                TraceLog.log(Log.WARN, TAG, " creating new directory");
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_SAVE_IMG_CREATING_NEW_DIR);
                directory.mkdirs();
            }

            File mediaFile = null;
            FileOutputStream stream = null;
            try {
                mediaFile = new File(directory, Constants.MEDIA_COVER_ART);
                // Fix for MTP cover art issue
                if (!mediaFile.exists()) {
                    mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_SAVE_IMG_CREATING_NEW_FILE);
                    if (!mediaFile.createNewFile()) {
                        TraceLog.log(Log.INFO, TAG, "Error creating newfile");
                    }
                }
                stream = new FileOutputStream(mediaFile);
                bitmap.compress(Bitmap.CompressFormat.PNG, Constants.ALBUM_ART_QUALITY,
                        stream);
                stream.flush();
                FileDescriptor mediaCoverArtFd = stream.getFD();
                if (mediaCoverArtFd != null) {
                    mediaCoverArtFd.sync();
                }
            } catch (FileNotFoundException e) {
                TraceLog.exceptionLog("FileNotFoundException: ", e);
                mLogUtility.warn(MtpServiceLogIds.MTP_SRV_CLNT_SAVE_IMG_FILE_NOT_FOUND_EXCEP);
            } catch (SyncFailedException e) {
                TraceLog.exceptionLog("Sync failed: ", e);
                mLogUtility.warn(MtpServiceLogIds.MTP_SRV_CLNT_SAVE_IMG_IO_EXCEP);
            } catch (IOException e) {
                TraceLog.exceptionLog("IOException: ", e);
                mLogUtility.warn(MtpServiceLogIds.MTP_SRV_CLNT_SAVE_IMG_IO_EXCEP);
            } finally {
                try {
                    if (stream != null) {
                        stream.close();
                    }
                } catch (IOException e) {
                    TraceLog.exceptionLog("IOException: ", e);
                    mLogUtility.warn(MtpServiceLogIds.MTP_SRV_CLNT_SAVE_IMG_IO_EXCEP);
                }
            }

            //changing to content uri to share the internal file
            Uri contentUri = getUriForFile(mContext, Constants.MTP_AUTHORITY_FILE_PROVIDER, mediaFile);
            coverArtPath = getAlbumArtUriPath(mContext, contentUri);
            TraceLog.log(Log.INFO, TAG, "Album Art path" + coverArtPath);
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_SAVE_IMG_ALBUM_ART_PATH, coverArtPath);
        } else {
            TraceLog.log(Log.INFO, TAG, "Error creating bitmap");
            mLogUtility.warn(MtpServiceLogIds.MTP_SRV_CLNT_SAVE_IMG_ERR_CREATING_BITMAP);
        }
        TraceLog.exitLog();
        return coverArtPath;
    }

    /**
     * @brief Method to album art uri path.
     * @param context : current context.
     * @param uri : file uri.
     * @return album art uri path of the current song.
     */
    private String getAlbumArtUriPath(Context context, Uri uri) {
        TraceLog.entryLog();
        String coverArtUriPath = null;
        if (context != null && uri != null) {
            context.grantUriPermission(Constants.MEDIA_PACKAGE_NAME, uri,
                    FLAG_GRANT_READ_URI_PERMISSION);
            context.grantUriPermission(Constants.MEDIA_WIDGET_PACKAGE_NAME,
                    uri, FLAG_GRANT_READ_URI_PERMISSION);
            coverArtUriPath = uri.toString();
        }
        TraceLog.exitLog();
        return coverArtUriPath;
    }

    /**
     * @brief Method to get parent id from BrowseFilter
     * @param browseCategory : browse category used
     * @return String : parentId
     */
    private String findParentIdFromBrowseFilter(int browseCategory) {
        TraceLog.entryLog();
        String parentId;
        switch (browseCategory) {
            case BROWSE_ITEM_TYPE_ARTIST:
                parentId = PARENT_ID_ARTISTS;
                break;
            case BROWSE_ITEM_TYPE_ALBUM:
                parentId = PARENT_ID_ALBUMS;
                break;
            case BROWSE_ITEM_TYPE_GENRE:
                parentId = PARENT_ID_GENRES;
                break;
            case BROWSE_ITEM_TYPE_PLAYLIST:
                parentId = PARENT_ID_PLAYLISTS;
                break;
            case BROWSE_ITEM_TYPE_SONG:
                parentId = PARENT_ID_SONGS;
                break;
            case BROWSE_ITEM_TYPE_FOLDER:
                parentId = PARENT_ID_FOLDERS;
                break;
            default:
                parentId = PARENT_ID_ROOT;
                break;
        }
        TraceLog.entryLog();
        return parentId;
    }

    /**
     * @brief Method to get search list items size
     * @param searchString : keyword for search
     * @param categoryType : category type value
     * @return int : search list size
     */
    public int getSearchItemSize(final String searchString, int categoryType)  {
        TraceLog.entryLog();
        mSearchIsOngoing = true;

        if (categoryType != Constants.BrowseCategory.BROWSE_MTP_CHAR_SEARCH) {
            TraceLog.log(Log.INFO, TAG, "getSearchItemSize::set list type to BROWSE_MTP_CHAR_SEARCH");
            if (mActiveBrowseContext == null) {
                mActiveBrowseContext = new BrowseContext();
            }

            mActiveBrowseContext.setListType(Constants.BrowseListType.BROWSE_SEARCH);
        } else {
            TraceLog.log(Log.INFO, TAG, "getSearchItemSize::no need to set list "
                    + "type to BROWSE_MTP_CHAR_SEARCH");
        }

        // Fix for CACDF-14293
        MtpSearchCallback smartSearchCallbackObject = new MtpSearchCallback();
        smartSearchCallbackObject.setCanNotifyWithSize(false);
        smartSearchCallbackObject.initMtpServiceNotification(mMtpServiceNotification);
        // Logic change for search according to CACAQ-1067

        if (mMediaBrowserCompat != null) {
            // Call for search after a small delay
            TraceLog.log(Log.INFO, TAG, "getSearchItemSize::mSearchItemSizeHandler : removing callbacks");
            mSearchItemSizeHandler.removeCallbacksAndMessages(null);
            mSearchItemSizeHandler.removeMessages(CHAR_SEARCH_WHT);
            Bundle bundle = new Bundle();
            bundle.putString(CHAR_SEARCH_KEY, searchString);
            Message msg = new Message();
            msg.what = CHAR_SEARCH_WHT;
            msg.setData(bundle);
            msg.arg1 = categoryType;

            mSearchItemSizeHandler.sendMessageAtFrontOfQueue(msg);
        }
        TraceLog.exitLog();
        return MTP_DEFAULT_LIST_SIZE;
    }

    /**
     * @brief Method for subscribe for given IDs
     * @param parentId : ID given for subscribing
     */
    public void subscribeForId(String parentId) {
        TraceLog.entryLog();

        if (parentId.equalsIgnoreCase(PARENT_ID_ROOT)) {
            //Parent __ROOT__ will be subscribed only if
            //new device/Source change is occurred in the device.
            clearBrowseLists();
        }

        mItemsQueryHandler.removeMessages(SUBSCRIBE_FOR_ID_WHT);
        Bundle bundle = new Bundle();
        bundle.putString(SUBSCRIBE_PARENT_ID_KEY, parentId);
        Message msg = new Message();
        msg.what = SUBSCRIBE_FOR_ID_WHT;
        msg.setData(bundle);
        mItemsQueryHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * Function to clear the lists and tables which are used for browsing.
     */
    private void clearBrowseLists() {
        if (mExpectedRespTable != null && mExpectedRespTable.size() > 0) {
            TraceLog.log(Log.INFO, Constants.TAG, "Clearing Resp table ");
            mExpectedRespTable.clear();
        }
        if (mCurrentBrowseList != null && mCurrentBrowseList.size() > 0) {
            TraceLog.log(Log.INFO, Constants.TAG, "Clearing current Item List.");
            mCurrentBrowseList.clear();
        }
    }

    /**
     * @brief To update subscription bundle
     * @param startIndex : start index for subscribe bundle
     * @param endIndex  : start index for subscribe bundle
     */
    public void updateSubscriptionBundle(int startIndex, int endIndex) {
        TraceLog.entryLog();
        mSubscriptionStartIndex = startIndex;
        mSubscriptionEndIndex = endIndex;
        mSubscriptionBundle.putInt(SUBSCRIPTION_BUNDLE_KEY_SORT_MODE, MTP_BROWSE_SEARCH_SORT_MODE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get port-device id table
     * @return : List, port-device id table
     */
    public List<PortDeviceDetailsOfMtp> getPortDeviceDetils() {
        List<PortDeviceDetailsOfMtp> portDeviceDetails = mPortDeviceDetails;
        return portDeviceDetails;
    }

    /**
     * @brief method to update port-device id table
     * @param portNumber : port number
     * @param deviceId : id of the connected device
     * @param connectionStatus : indicates that whether device is connected or not
     */
    public void setPortDeviceIdTable(String portNumber, String deviceId, boolean connectionStatus) {
        TraceLog.entryLog();
        if (connectionStatus) {
            PortDeviceDetailsOfMtp portDeviceDetails = new PortDeviceDetailsOfMtp();
            int usbSource = mMediaCmsConnectionManager.getSourceType(portNumber);
            portDeviceDetails.setSourceType(usbSource);

            portDeviceDetails.setPortNumber(portNumber);
            portDeviceDetails.setDeviceId(deviceId);
            portDeviceDetails.setDeviceConnected(connectionStatus);
            portDeviceDetails.setScanCompleted(false);
            portDeviceDetails.setPlayBackStarted(false);
            mPortDeviceDetails.add(portDeviceDetails);
        } else {
            TraceLog.log(Log.INFO, Constants.TAG, "Removed device from port : " + portNumber);
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_REMOVED_DEV_FROM_PORT, portNumber);
            for (int index = 0; index < mPortDeviceDetails.size(); index++) {
                if (mPortDeviceDetails.get(index).getPortNumber().equals(portNumber)) {
                    mPortDeviceDetails.remove(index);
                    break;
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update playback status of connected MTP devices
     * @param deviceDisconnected : device connection/disconnection status
     * @param status : playback started info
     */
    public void updatePlayBackStartedInfo(boolean deviceDisconnected, boolean status, String portNumber) {
        TraceLog.entryLog();
        if (deviceDisconnected) {
            for (int index = 0; index < mPortDeviceDetails.size(); index++) {
                if (portNumber.equalsIgnoreCase(mPortDeviceDetails.get(index).getPortNumber())) {
                    mPortDeviceDetails.get(index).setPlayBackStarted(status);
                    break;
                }
            }
        } else {
            for (int index = 0; index < mPortDeviceDetails.size(); index++) {
                mPortDeviceDetails.get(index).setPlayBackStarted(status);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start normal playback on resume playback fails.
     * @param devicePortNumber : connected port
     */
    public void startPlaybackOnResumePlaybackFails(String devicePortNumber) {
        TraceLog.entryLog();
        for (int index = 0; index < mPortDeviceDetails.size(); index++) {
            if (devicePortNumber != null && devicePortNumber.equals(
                    mPortDeviceDetails.get(index).getPortNumber())) {

                TraceLog.log(Log.INFO, TAG, "Playable Files Found : "
                        + mPortDeviceDetails.get(index).getSourceType() + " : " + mMtpSourceType);
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_SCN_COMPLETE_STATUS,
                        new Integer[]{mPortDeviceDetails.get(index).getSourceType(), mMtpSourceType});
                if (mPortDeviceDetails.get(index).getSourceType() == mMtpSourceType
                        && mMtpPortId != null && !TextUtils.isEmpty(mMtpPortId)
                        && mPortDeviceDetails.get(index).getPortNumber().equals(mMtpPortId)) {
                    mMtpPlaybackSequenceStarted = true;
                    startPlayBackSequence();
                    break;
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update device scan status
     * @param devicePortNumber : connected port
     * @param status : scan progress status
     */
    public void updateScanCompletedStatus(String devicePortNumber, boolean status) {
        TraceLog.entryLog();
        for (int index = 0; index < mPortDeviceDetails.size(); index++) {
            if (devicePortNumber != null && devicePortNumber.equals(
                    mPortDeviceDetails.get(index).getPortNumber())) {
                TraceLog.log(Log.INFO, Constants.TAG, "updateScanCompletedStatus " + status);
                mPortDeviceDetails.get(index).setScanCompleted(status);
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get current MTP source type
     * @return mtp source type
     */
    public int getMtpSourceType() {
        return mMtpSourceType;
    }

    /**
     * @brief Method to get current MTP port id
     * @return mtp source type
     */
    public String getMtpPortId() {
        return mMtpPortId;
    }

    /**
     * @brief Function to notify source type changed status.
     * @param newSource : new source
     */
    public void usbSourceChanged(int newSource, String portId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "newSource : " + newSource + "lastSource" + mMtpSourceType);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_USB_SRC_CHANGED_NEW_SRC_AND_LAST_SRC,
                new Integer[]{newSource, mMtpSourceType});
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_USB_SRC_CHANGED_NEW_PORT_ID, portId);

        updateMtpSourceSwitchFlags();
        if (mMtpSourceType != newSource) {
            mMtpSourceType = newSource;
            mMtpPortId = portId;
            updatePlayBackStartedInfo(false, false, null);
        }

        if (mMediaControllerCompat.getPlaybackState().getState()
                == PlaybackState.STATE_PLAYING) {
            // Fix for matrix ticket 44881
            mMediaTransportControls.stop();
            mMtpPlaybackStopped = true;
            mMtpIndexingCompletedNotified = false;
        }

        mMediaMetadata = null;

        for (int index = 0; index < mPortDeviceDetails.size(); index++) {
            if (mPortDeviceDetails.get(index).getSourceType() == mMtpSourceType
                    && mMtpPortId != null && !TextUtils.isEmpty(mMtpPortId)
                    && mPortDeviceDetails.get(index).getPortNumber().equals(portId)) {
                TraceLog.log(Log.INFO, Constants.TAG, "Check for resume play back command: "
                        + mMtpPlaybackSequenceStarted + ":" + mResumePlaybackCommandSent + ":"
                        + mPortDeviceDetails.get(index).isScanCompleted());
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_USB_SRC_CHANGED_PLAYBACK_STARTED,
                        mMtpPlaybackSequenceStarted);
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_USB_SRC_CHANGED_CMD_SEND,
                        mResumePlaybackCommandSent);
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_USB_SRC_CHANGED_SCAN_CMPLTD,
                        mPortDeviceDetails.get(index).isScanCompleted());
                if (!mMtpPlaybackSequenceStarted && !mResumePlaybackCommandSent
                        && mPortDeviceDetails.get(index).isScanCompleted()) {
                    handleDeviceScanStartedNotification();
                    mMtpPlaybackStopped = false;
                    mSubscribedRootToSendPlayDeviceCustomAction = true;
                    mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_USB_SRC_CHANGED_SUBSCRIBED_FOR_ROOT);
                    subscribeForId(PARENT_ID_ROOT);
                    break;
                }
            }
        }
        if (mMtpSongList != null && !mMtpSongList.isEmpty()) {
            mMtpSongList.clear();
        }
        if (mCurrentPlayList != null && !mCurrentPlayList.isEmpty()) {
            mCurrentPlayList.clear();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current MTP indexing complete notification status.
     * @return boolean : indexing notification status
     */
    public boolean isMtpIndexingCompletedNotified() {
        return mMtpIndexingCompletedNotified;
    }

    /**
     * @brief Method to get current playback started info.
     * @return boolean : playback started status
     */
    public boolean isMtpPlaybackSequenceStarted() {
        return mMtpPlaybackSequenceStarted;
    }

    /**
     * @brief Method to set current MTP indexing complete notification status
     * @param mtpIndexingCompletedNotified : indexing completion notification status
     */
    public void setMtpIndexingCompletedNotified(boolean mtpIndexingCompletedNotified) {
        mMtpIndexingCompletedNotified = mtpIndexingCompletedNotified;
    }

    /**
     * @brief Method to check subscribed from client side.
     * @return boolean : is subscribedFromClientSide
     */
    public boolean isSubscribedFromClientSide() {
        return mSubscribedFromClientSide;
    }

    /**
     * @brief Method to set subscribed from client side.
     * @param subscribedFromClientSide : subscription value
     */
    public void setSubscribedFromClientSide(boolean subscribedFromClientSide) {
        mSubscribedFromClientSide = subscribedFromClientSide;
    }

    /**
     * @brief Method to check that mtp playback is stopped or not
     * @return boolean : mMtpPlaybackStopped
     */
    public boolean isMtpPlaybackStopped() {
        return mMtpPlaybackStopped;
    }

    /**
     * @brief Method to set mtp playback stopped info
     * @param mtpPlaybackStopped : MTP playback status stopped info
     */
    public void setMtpPlaybackStopped(boolean mtpPlaybackStopped) {
        mMtpPlaybackStopped = mtpPlaybackStopped;
    }

    /**
     * @brief To re-arrange the received browse list items to required format
     * @param parentId : Parent id of browse item
     * @param children : Media item children
     */
    public void parseBrowseListItems(String parentId,
                                     List<MediaBrowserCompat.MediaItem> children) {
        TraceLog.entryLog();
        List<BrowseItem> browseItemList = new ArrayList<>();

        TraceLog.log(Log.INFO, Constants.TAG, "parseBrowseListItems parentID : " + parentId);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_BRW_CLBK_PARSE_BRW_LIST_ITMS_PARENT_ID, parentId);

        String itemId;
        String itemName;
        int itemType;

        switch (parentId) {
            case PARENT_ID_ARTISTS:
                itemType = BROWSE_ITEM_TYPE_ARTIST;
                break;
            case PARENT_ID_ALBUMS:
                itemType = BROWSE_ITEM_TYPE_ALBUM;
                break;
            case PARENT_ID_GENRES:
                itemType = BROWSE_ITEM_TYPE_GENRE;
                break;
            case PARENT_ID_PLAYLISTS:
                itemType = BROWSE_ITEM_TYPE_PLAYLIST;
                break;
            case PARENT_ID_SONGS:
                itemType = BROWSE_ITEM_TYPE_SONG;
                break;
            case PARENT_ID_FOLDERS:
                itemType = BROWSE_ITEM_TYPE_FOLDER;
                break;
            default:
                if (parentId.contains(PARENT_ID_ARTIST_ALBUM)
                        && !parentId.contains(ID_ARTIST_ALBUM_TRACK)) {
                    itemType = BROWSE_ITEM_TYPE_ALBUM;
                } else {
                    itemType = BROWSE_ITEM_TYPE_DEFAULT;
                }
                break;
        }

        int browseCategory = itemType;
        // It is a patch for getting category type for browsing sequence ARTIST->ALBUM
        if (parentId.contains(PARENT_ID_ARTIST_ALBUM) && !parentId.contains(ID_ARTIST_ALBUM_TRACK)) {
            itemType = BROWSE_ITEM_TYPE_ALBUM;
        }

        mIsFolderBrowse = false;
        // The below given is an implementation for getting item type for FOLDER->FOLDER-> browse
        if (parentId.contains(ID_SUB_STRING_FOLDER) || parentId.contains(ID_SUB_STRING_FOLDER_ALL_SONG)) {
            itemType = BROWSE_ITEM_TYPE_FOLDER;
            browseCategory = itemType;
            mIsFolderBrowse = true;
        }

        if (children != null) {
            for (MediaBrowserCompat.MediaItem mediaItem : children) {
                itemId = mediaItem.getMediaId();
                itemName = mediaItem.getDescription().getTitle().toString();

                // For trimming extension from file name on Folder browse, CACADF-17009
                if (mIsFolderBrowse && mediaItem.isPlayable()) {
                    itemName = getFileNameWithoutExtension(itemName);
                }

                if (itemName != null && itemName.equals(UNKNOWN_CATEGORY_NAME_FROM_STACK)) {
                    itemName = UNKNOWN_CATEGORY_NAME_TO_HMI;
                }

                if (browseCategory == BROWSE_ITEM_TYPE_FOLDER) {
                    if (mediaItem.isBrowsable()) {
                        itemType = Constants.FolderKind.FOLDERKIND_FOLDER;
                    } else if (mediaItem.isPlayable()) {
                        itemType = Constants.FolderKind.FOLDERKIND_FILE;
                    } else {
                        TraceLog.log(Log.INFO, Constants.TAG, "parseBrowseListItems invalid media item");
                    }
                }

                BrowseItem browseItem = new BrowseItem(itemId, itemName, itemType);
                browseItemList.add(browseItem);
            }
        }

        int listType = Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED;
        BrowseList browseList = new BrowseList(listType, browseCategory, browseItemList);

        if (mMtpServiceNotification != null) {
            mMtpServiceNotification.notifyCategoryListItems(browseList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Media Transport Controls
     * @return : MediaControllerCompat.TransportControls
     */
    public MediaControllerCompat.TransportControls getMediaTransportControls() {
        return mMediaTransportControls;
    }

    /**
     * @brief Method to set current play list
     * @return Current play list
     */
    public List<MediaBrowserCompat.MediaItem> getCurrentBrowseList() {
        return  new ArrayList<>(mCurrentBrowseList);
    }

    /**
     * @brief Method to get current play list
     * @param currentBrowseList : current play list
     */
    public void setCurrentBrowseList(List<MediaBrowserCompat.MediaItem> currentBrowseList) {
        TraceLog.entryLog();
        String currentBrwsParentId = getBrowseParentId();
        if (mExpectedRespTable.containsKey(currentBrwsParentId)) {
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_SET_CRNT_BRWS_LIST, currentBrwsParentId);
            TraceLog.log(Log.INFO, TAG, "ExpectedRespTable Contains ParentID "
                    + " KEY :" + currentBrwsParentId);
            //if the value in the hashtable is default then it will be first notification.

            if (mExpectedRespTable.get(currentBrwsParentId) == DEFUALT_ENTRY_FOR_SUBSCRIPTN) {
                if (mCurrentBrowseList != null && !mCurrentBrowseList.isEmpty()) {
                    mCurrentBrowseList.clear();
                }

                if (mCurrentBrowseList == null) {
                    mCurrentBrowseList = new ArrayList<>();
                }

                mLogUtility.info(MtpServiceLogIds.MTP_SRV_SET_CRNT_BRWS_LIST_INITIAL_LIST, currentBrwsParentId);
                mCurrentBrowseList.addAll(currentBrowseList);
                mExpectedRespTable.put(currentBrwsParentId, DEFUALT_ENTRY_FIRST_SUBSCRIPTION);

                TraceLog.log(Log.INFO, TAG, "removing callbacks for Custom action");

                mItemsQueryHandler.removeMessages(CUSTOM_ACTION_BROWSE_LIST_SIZE_WHT);
                mItemsQueryHandler.sendMessage(Message.obtain(mItemsQueryHandler,
                        CUSTOM_ACTION_BROWSE_LIST_SIZE_WHT));
            } else if (mExpectedRespTable.get(currentBrwsParentId) != DEFUALT_ENTRY_FOR_SUBSCRIPTN
                    && mBrowseCategoryListSize != DEFAULT_INDEX) {
                //else need to append to the list.
                TraceLog.log(Log.INFO, TAG, "Appending to the existing List for Items.");
                //for each notification the entire items will get notified(old items + new 1k items),
                // so no need to clear list.
                mCurrentBrowseList.addAll(currentBrowseList);
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_SET_CRNT_BRWS_LIST_INCREMNT, currentBrwsParentId);
                mNumberOfRespExpected--;
                if (mNumberOfRespReceived > CONST_ZERO) {
                    mNumberOfRespExpected = mNumberOfRespExpected - mNumberOfRespReceived;
                    mNumberOfRespReceived = CONST_ZERO;
                }
                TraceLog.log(Log.INFO, TAG, "Remaining Expected number of Resp is  : "
                        + mNumberOfRespExpected + " & CurrentBrowseList Size  =  " + mCurrentBrowseList.size());

                if (mCurrentBrowseList.size() >= mBrowseCategoryListSize
                        && mNumberOfRespExpected == ALL_RESPONSE_RECEIVED) {
                    TraceLog.log(Log.INFO, TAG, "All Response has been received" + mNumberOfRespExpected);
                    mNumberOfRespExpected = CONST_ZERO;
                    TraceLog.log(Log.INFO, TAG, "setCurrentBrowseList Invoking SmartSearch!");
                    //after all callbacks received trigger smartsearch.
                    mItemsQueryHandler.removeMessages(SMART_SEARCH_WHT);
                    mItemsQueryHandler.sendMessageDelayed(Message.obtain(mItemsQueryHandler,
                            SMART_SEARCH_WHT), MtpServiceConstants.DELAY_FOR_SMART_SEARCH);
                    int actualSize = (mBrowseCategoryListSize >= mCurrentBrowseList.size()
                            ? mBrowseCategoryListSize : mCurrentBrowseList.size());
                    sentSizeNotification(actualSize);
                } else {
                    TraceLog.log(Log.WARN, TAG, "extected number of notifications :"
                            + mNumberOfRespExpected);
                }
            } else if (mExpectedRespTable.get(currentBrwsParentId) != DEFUALT_ENTRY_FOR_SUBSCRIPTN
                    && mBrowseCategoryListSize == DEFAULT_INDEX) {
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_SET_CRNT_BRWS_LIST_LIST_SIZE_NOT_RECEIVED);
                TraceLog.log(Log.INFO, TAG, "setCurrentBrowseList: browse list size not received");
                mCurrentBrowseList.addAll(currentBrowseList);
                mNumberOfRespReceived++;
                TraceLog.log(Log.INFO, TAG, "mNumberOfRespReceived: " + mNumberOfRespReceived);
            } else {
                TraceLog.log(Log.INFO, TAG, "ExpectedRespTable Contains ParentID");
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "current ParentId  not present in "
                    + "Expected Resp Table; KEY :" + currentBrwsParentId);
        }
        TraceLog.exitLog();
    }

    /**
     * Method to set the current List size and notifies to HMI.
     * @param categoryListSize : current category total size.
     */
    public void setCategorySize(int categoryListSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "categoryList Size : " + categoryListSize);
        //needs the parentcategoryID here Also.
        String currentBrwsParentId = getBrowseParentId();
        if (mExpectedRespTable != null && currentBrwsParentId != null) {
            if (!mExpectedRespTable.isEmpty()
                    && !currentBrwsParentId.isEmpty()
                    && mExpectedRespTable.containsKey(currentBrwsParentId)) {
                mBrowseCategoryListSize = categoryListSize;
                boolean canNotifySizeToHmi = true;
                if (mCurrentBrowseList != null && mCurrentBrowseList.size() == categoryListSize) {
                    TraceLog.log(Log.INFO, TAG, "CurrentBrowseList filled with same size : "
                            + categoryListSize);
                    mExpectedRespTable.put(currentBrwsParentId, SUBSCRIPTION_COMPLETED);
                    mNumberOfRespExpected = ALL_RESPONSE_RECEIVED;
                    TraceLog.log(Log.INFO, TAG, "No more response is expecting : " + mNumberOfRespExpected);
                    TraceLog.log(Log.INFO, TAG, "same CategorySize Invoking SmartSearch!");
                    mLogUtility.info(MtpServiceLogIds.MTP_SRV_SET_CTGRY_SIZE_EQUALS_LIST_SIZE,
                            mCurrentBrowseList.size());
                    mItemsQueryHandler.removeMessages(SMART_SEARCH_WHT);
                    mItemsQueryHandler.sendMessageDelayed(Message.obtain(mItemsQueryHandler,
                            SMART_SEARCH_WHT), MtpServiceConstants.DELAY_FOR_SMART_SEARCH);
                } else {
                    if (mCurrentBrowseList != null) {
                        TraceLog.log(Log.INFO, TAG, "mCurrentBrowseList Size not match with current List "
                                + ":categoryListSize [" + categoryListSize + "] mCurrentBrowseList size ["
                                + mCurrentBrowseList.size() + "]");
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mCurrentBrowseList is null");
                    }
                    //if received category size is greater than 1000 then can initiate smartsearch.
                    if (categoryListSize > DEFUALT_LEN_FOR_SUBSCRPTN) {
                        TraceLog.log(Log.INFO, TAG, "size greter than 1K");
                        double val = ((double) categoryListSize / (double) DEFUALT_LEN_FOR_SUBSCRPTN);
                        mNumberOfRespExpected = (int) ((Math.ceil(val)) - 1);
                        mExpectedRespTable.put(currentBrwsParentId, categoryListSize);
                        canNotifySizeToHmi = false;
                        mLogUtility.info(MtpServiceLogIds.MTP_SRV_SET_CTGRY_SIZE_EXPECTD_RESP_CNT,
                                mNumberOfRespExpected);
                        TraceLog.log(Log.INFO, TAG, "Expected number of Responses : " + mNumberOfRespExpected);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "size less than 1K");
                        mNumberOfRespExpected = 0;
                        TraceLog.log(Log.INFO, TAG, "No more response is expecting : " + mNumberOfRespExpected);
                        TraceLog.log(Log.INFO, TAG, "Invoking SmartSearch!");
                        mItemsQueryHandler.removeMessages(SMART_SEARCH_WHT);
                        mItemsQueryHandler.sendMessageDelayed(Message.obtain(mItemsQueryHandler,
                                SMART_SEARCH_WHT), MtpServiceConstants.DELAY_FOR_SMART_SEARCH);
                    }
                }
                TraceLog.log(Log.INFO, TAG, "canNotifySizeToHmi = " + canNotifySizeToHmi);

                if (categoryListSize <= DEFUALT_LEN_FOR_SUBSCRPTN || canNotifySizeToHmi) {
                    if (mCurrentBrowseList != null) {
                        int actualSize = (categoryListSize >= mCurrentBrowseList.size()
                                ? categoryListSize : mCurrentBrowseList.size());
                        sentSizeNotification(actualSize);
                    }
                } else {
                    mLogUtility.info(MtpServiceLogIds.MTP_SRV_SET_CTGRY_SIZE_SKIP_NOTIF);
                    TraceLog.log(TAG, "Skipping the size notification! " + categoryListSize);
                }
            } else {
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_SET_CTGRY_SIZE_UNEXPECTED_NOTIF);
                TraceLog.log(Log.WARN, TAG, "Unexpected data set for ID : " + currentBrwsParentId);
            }
        } else {
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_SET_CTGRY_SIZE_PRE_INIT_NOTIF);
            TraceLog.log(Log.ERROR, TAG, "expected table / BrowseParentId not initialized!");
            if (categoryListSize == CATEGORY_SIZE_ZERO) {
                sentSizeNotification(categoryListSize);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set current play list
     * @param currentPlayList : current play list
     */
    public void setCurrentPlayList(List<MediaBrowserCompat.MediaItem> currentPlayList) {
        mCurrentPlayList =  new ArrayList<>(currentPlayList);
    }

    /**
     * @brief Method to get current play list
     * @return : current play list
     */
    public List<MediaBrowserCompat.MediaItem> getCurrentPlayList() {
        return  new ArrayList<>(mCurrentPlayList);
    }

    /**
     * @brief Method to set current and total track numbers
     */
    public void updateTotalTrackNumber(int currentTrack, int totalTrack) {
        TraceLog.entryLog();
        mCurrentTrackInPlayList = currentTrack;
        mTotalTracksInCurrentPlayList = totalTrack;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset flags on switching between sources
     */
    private void updateMtpSourceSwitchFlags() {
        TraceLog.entryLog();
        mSubscribedSongsToStartPlayback = false;
        mSubscribedFromClientSide = false;
        mMtpIndexingCompletedNotified = false;
        mSearchIsOngoing = false;
        mBrowseForCategoriesStarted = false;
        mMtpPlaybackSequenceStarted = false;
        mResumePlaybackCommandSent = false;
        //Fix for CACDF-9152
        mTotalTracksInCurrentPlayList = 0;
        mCurrentTrackInPlayList = 0;
        mMediaControllerCompatCallback.resetTrackCount();
        mMtpSongListSize = 0;
        mMtpSongList = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set browse parent id
     * @param browseParentId : browse parent ID
     */
    public void setBrowseParentId(String browseParentId) {
        mBrowseParentId = browseParentId;
    }

    /**
     * @brief Method to set browse parent id
     * @return : browse parent ID
     */
    public String getBrowseParentId() {
        return mBrowseParentId;
    }

    /**
     * @brief Function to get AbcSectionIndex table.
     * @return AbcSectionIndex : AbcSectionIndex table
     */
    public List<AbcSectionIndex> getAbcIndexTable() {
        return  new ArrayList<>(mAbcSelectionIndex);
    }

    /**
     * @brief Method to set abc index table
     * @param abcSelectionIndex : Abc selection index
     */
    public void setAbcSelectionIndex(List<AbcSectionIndex> abcSelectionIndex) {
        TraceLog.entryLog();
        mAbcSelectionIndex =  new ArrayList<>(abcSelectionIndex);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current play list
     * @param currentSearchList : current play list
     */
    public void setCurrentSearchList(List<MediaBrowserCompat.MediaItem> currentSearchList, boolean canNotifyWithSize) {
        // Fix for CACDF-14293
        if (canNotifyWithSize) {
            mCurrentSearchList =  new ArrayList<>(currentSearchList);
            mSearchCategoryListSize = currentSearchList.size();
            if (mMtpServiceNotification != null && mActiveBrowseContext != null
                    && mActiveBrowseContext.getListType() == Constants.BrowseListType.BROWSE_SEARCH) {
                mMtpServiceNotification.notifyBrowseCategoryListSize(mSearchCategoryListSize);
                TraceLog.log(TAG, "setCurrentSearchList Category list size notified: " + mSearchCategoryListSize);
            } else {
                TraceLog.log(Log.WARN, TAG, "setCurrentSearchList mMtpServiceNotification is null!");
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "mCanNotifyWithSize false! skipped notification.");
        }
    }

    /**
     * @brief Method to set search query
     * @param searchQuery : search query
     */
    public void setSearchQuery(String searchQuery) {
        mSearchQuery = searchQuery;
    }

    /**
     * @brief To re-arrange the received search list items to required format
     * @param query : search query
     * @param searchItems : search result
     */
    public void parseSearchListItems(String query,
                                     List<MediaBrowserCompat.MediaItem> searchItems) {
        TraceLog.entryLog();
        List<BrowseItem> browseItemList = new ArrayList<>();

        TraceLog.log(Log.INFO, Constants.TAG, "parseSearchListItems parentID : " + query);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_SEARCH_CLBK_ON_SEARCH_RESULT_PARSE_LIST_ITMS_PARENT_ID, query);

        String itemId;
        String itemName;
        int itemType;

        if (query.contains(SEARCH_QUERY_ARTISTS)) {
            itemType = BROWSE_ITEM_TYPE_ARTIST;
        } else if (query.contains(SEARCH_QUERY_ALBUMS)) {
            itemType = BROWSE_ITEM_TYPE_ALBUM;
        } else if (query.contains(SEARCH_QUERY_GENRES)) {
            itemType = BROWSE_ITEM_TYPE_GENRE;
        } else if (query.contains(SEARCH_QUERY_PLAYLISTS)) {
            itemType = BROWSE_ITEM_TYPE_PLAYLIST;
        } else if (query.contains(SEARCH_QUERY_SONGS)) {
            itemType = BROWSE_ITEM_TYPE_SONG;
        } else {
            itemType = BROWSE_ITEM_TYPE_DEFAULT;
        }

        int browseCategory = itemType;
        if (searchItems != null) {
            for (MediaBrowserCompat.MediaItem mediaItem : searchItems) {
                itemId = mediaItem.getMediaId();
                itemName = mediaItem.getDescription().getTitle().toString();

                if (mIsFolderBrowse && mediaItem.isPlayable()) {
                    itemName = getFileNameWithoutExtension(itemName);
                }

                if (itemName != null && itemName.equals(UNKNOWN_CATEGORY_NAME_FROM_STACK)) {
                    itemName = UNKNOWN_CATEGORY_NAME_TO_HMI;
                }

                // Fix for issue CACDF-31402
                if (mIsFolderBrowse) {
                    browseCategory = Constants.BrowseCategory.BROWSE_FOLDER;
                    if (mediaItem.isBrowsable()) {
                        itemType = Constants.FolderKind.FOLDERKIND_FOLDER;
                    } else if (mediaItem.isPlayable()) {
                        itemType = Constants.FolderKind.FOLDERKIND_FILE;
                    } else {
                        TraceLog.log(Log.INFO, Constants.TAG, "parseSearchListItems invalid media item");
                    }
                }

                BrowseItem browseItem = new BrowseItem(itemId, itemName, itemType);
                browseItemList.add(browseItem);
            }
        }

        int listType = Constants.BrowseListType.BROWSE_SEARCH;
        BrowseList browseList = new BrowseList(listType, browseCategory, browseItemList);

        if (mMtpServiceNotification != null) {
            mMtpServiceNotification.notifyCategoryListItems(browseList);
        }
        TraceLog.exitLog();
    }

    /**
     * Method to get current search status
     * @return boolean : search is ongoing or not
     */
    public boolean isSearchIsOngoing() {
        return mSearchIsOngoing;
    }

    /**
     * Method to get the active browse context.
     * @return : Active browse context received from HMI.
     */
    public BrowseContext getActiveBrowseContext() {
        if (mActiveBrowseContext == null) {
            mActiveBrowseContext = new BrowseContext();
            mActiveBrowseContext.setListType(Constants.BrowseListType.BROWSE_ORDER_SORTED);
        }
        return mActiveBrowseContext;
    }

    /**
     * Method to get the status of subscription of other items than songs for the first time
     * @return boolean : Subscribed For Other Than Songs
     */
    public boolean isBrowseForCategoriesStarted() {
        return mBrowseForCategoriesStarted;
    }

    /**
     * @brief Method to update repeat and shuffle status
     */
    public void updateRepeatShuffleStatus() {
        TraceLog.entryLog();
        if (mMediaControllerCompat != null) {
            int repeatStatus = mMediaControllerCompat.getRepeatMode();
            int shuffleStatus = mMediaControllerCompat.getShuffleMode();

            TraceLog.log(Log.INFO, Constants.TAG, "updateRepeatShuffleStatus from stack : "
                    + mMediaControllerCompat.getRepeatMode() + " : "
                    + mMediaControllerCompat.getShuffleMode());
            // Fix for CACDF - 8246
            if (mMtpServiceNotification != null) {
                mMtpServiceNotification.notifyRepeatStatus(repeatStatus);
                mMtpServiceNotification.notifyShuffleStatus(shuffleStatus);

            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Function to get current track list size
     * @return int : current track list size
     */
    public int getCurrentTrackListSize() {
        TraceLog.entryLog();
        int currentTrackListSize = INDEX_VALUE_ZERO;
        if (mCurrentPlayList != null) {
            currentTrackListSize = mCurrentPlayList.size();
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_CURR_TRACK_LIST_SIZE);
            TraceLog.log(Log.INFO, Constants.TAG, "getCurrentTrackListSize : " + mCurrentPlayList.size());
        }
        TraceLog.exitLog();
        return currentTrackListSize;
    }

    /**
     * @brief Function to get current track list item
     * @param startIndex : start index of  current track list
     * @param count : count of current track list
     */
    public void getCurrentTrackListItems(int startIndex, int count) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "getCategoryListItems: " + startIndex + ":" + count);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_CURR_TRACK_LIST_ITEMS, new Integer[] {startIndex, count});
        if (mCurrentPlayList != null) {
            List<MediaBrowserCompat.MediaItem> categoryItems = new ArrayList<>();
            for (int index = startIndex; index < startIndex + count; index++) {
                categoryItems.add(mCurrentPlayList.get(index));
            }
            TraceLog.log(Log.INFO, TAG, "getBrowseItems: " + categoryItems.size());
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_GET_CURR_TRACK_LIST_NOTIFY_ITEMS, categoryItems.size());
            notifyCurrentTrackList(PARENT_ID_SONGS, categoryItems);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To re-arrange the received browse list items to required format
     * @param parentId : Parent id of browse item
     * @param children : Media item children
     */
    public void notifyCurrentTrackList(String parentId,
                                       List<MediaBrowserCompat.MediaItem> children) {
        TraceLog.entryLog();
        List<BrowseItem> browseItemList = new ArrayList<>();

        TraceLog.log(Log.INFO, Constants.TAG, "notifyCurrentTrackList parentID : " + parentId);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_BRW_CLBK_PARSE_BRW_LIST_ITMS_PARENT_ID, parentId);

        String itemId;
        String itemName;
        int itemType = BROWSE_ITEM_TYPE_SONG;
        int browseCategory = itemType;

        if (children != null) {
            for (MediaBrowserCompat.MediaItem mediaItem : children) {
                itemId = mediaItem.getMediaId();
                itemName = mediaItem.getDescription().getTitle().toString();

                if (itemName != null && itemName.equals(UNKNOWN_CATEGORY_NAME_FROM_STACK)) {
                    itemName = UNKNOWN_CATEGORY_NAME_TO_HMI;
                }
                BrowseItem browseItem = new BrowseItem(itemId, itemName, itemType);
                browseItemList.add(browseItem);
            }
        }

        int listType = Constants.BrowseListType.BROWSE_ORDER_SORTED;
        BrowseList browseList = new BrowseList(listType, browseCategory, browseItemList);

        if (mMtpServiceNotification != null) {
            mMtpServiceNotification.notifyCurrentTrackListItems(browseList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Search Candidates
     * @param value : value for search candidates
     */
    public void setSearchCandidates(String value) {
        mSearchCandidates = value;

        if (mMtpServiceNotification != null) {
            mMtpServiceNotification.notifyCharacterCandicates(mSearchCandidates);
            TraceLog.log(TAG, "setSearchCandidates Category list size notified: " + mSearchCategoryListSize);
        } else {
            TraceLog.log(Log.WARN, TAG, "setSearchCandidates mMtpServiceNotification is null!");
        }
    }

    /**
     * @brief This function is to get search character candidates
     * @return String : search character candidates
     */
    public String getSearchCharacterCandidates() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, Constants.TAG, "SearchCharacterCandidates : " + mSearchCandidates);
        TraceLog.exitLog();
        return mSearchCandidates;
    }


    /**
     * @brief Method to set playable item found status
     * @param devicePortNumber : device port number
     */
    public void setPlayableItemFoundStatus(String devicePortNumber) {
        TraceLog.entryLog();
        for (int index = 0; index < mPortDeviceDetails.size(); index++) {
            if (devicePortNumber != null && devicePortNumber.equals(
                    mPortDeviceDetails.get(index).getPortNumber())) {
                mPortDeviceDetails.get(index).setPlayableFilesFound(true);
            }
        }
        TraceLog.exitLog();
    }

    /**
     *  Method to set resume playback failed status
     * @param devicePortNumber : device port number
     */
    public void setResumePlaybackStatus(String devicePortNumber) {
        TraceLog.entryLog();
        for (int index = 0; index < mPortDeviceDetails.size(); index++) {
            if (devicePortNumber != null && devicePortNumber.equals(
                    mPortDeviceDetails.get(index).getPortNumber())) {
                mPortDeviceDetails.get(index).setResumePlaybackFailed(true);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send custom action for resume playback
     */
    public void sendCustomActionForResumePlayBack() {
        TraceLog.entryLog();

        String deviceData = null;

        for (int index = 0; index < mPortDeviceDetails.size(); index++) {
            if (mPortDeviceDetails.get(index).getSourceType() == mMtpSourceType
                    && mMtpPortId != null && !TextUtils.isEmpty(mMtpPortId)
                    && mPortDeviceDetails.get(index).getPortNumber().equals(mMtpPortId)) {
                deviceData = mPortDeviceDetails.get(index).getDeviceId();
                break;
            }
        }

        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_SEND_PLAY_DEVICE_CUST_ACTION, deviceData);

        if (deviceData != null) {
            TraceLog.log(Log.INFO, TAG, "sendCustomActionForResumePlayBack mtpDeviceId: " + deviceData);

            Bundle resumePlaybackBundle = new Bundle();
            resumePlaybackBundle.putString(KEY_DEVICE_ID, deviceData);
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_SEND_PLAY_DEVICE_CMD,
                    resumePlaybackBundle.toString());
            mMediaTransportControls.sendCustomAction(
                    CUSTOM_ACTION_RESUME_PLAY_BACK, resumePlaybackBundle);
            mResumePlaybackCommandSent = true;
            mSubscribedRootToSendPlayDeviceCustomAction = false;
        } else {
            subscribeForId(PARENT_ID_ROOT);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to set member variable mSubscribedForMtpPlaybackStartup
     * @param mtpDeviceId : Mtp device id.
     */
    public void setMtpDeviceIdForResumePlayback(String mtpDeviceId, String devicePortNumber) {
        TraceLog.entryLog();
        for (int index = 0; index < mPortDeviceDetails.size(); index++) {
            if (devicePortNumber != null && devicePortNumber.equals(
                    mPortDeviceDetails.get(index).getPortNumber())) {
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_SEND_PLAY_DEVICE_SET_DEV_ID, mtpDeviceId);
                mPortDeviceDetails.get(index).setDeviceId(mtpDeviceId);
            }
        }
        TraceLog.log(Log.INFO, TAG, "setMtpDeviceIdForResumePlayback mtpDeviceId: " + mMtpDeviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief : Method to set mtp resume playback command sent status
     * @return boolean : resume playback command sent status
     */
    public boolean isResumePlaybackCommandSent() {
        return mResumePlaybackCommandSent;
    }

    /**
     * @brief Method to get mtp resume playback command sent status
     * @param resumePlaybackCommandSent : resume playback command sent status
     */
    public void setResumePlaybackCommandSent(boolean resumePlaybackCommandSent) {
        mResumePlaybackCommandSent = resumePlaybackCommandSent;
    }

    /**
     * @brief Method to set mtp playback status
     * @param mtpPlaybackSequenceStarted :  playback started status
     */
    public void setMtpPlaybackSequenceStarted(boolean mtpPlaybackSequenceStarted) {
        mMtpPlaybackSequenceStarted = mtpPlaybackSequenceStarted;
    }

    /**
     * @brief Method to set whether root is subscribed for sending play device custom action
     * @return boolean :  subscribedRootToSendPlayDeviceCustomAction
     */
    public boolean isSubscribedRootToSendPlayDeviceCustomAction() {
        return mSubscribedRootToSendPlayDeviceCustomAction;
    }

    /**
     * @brief Method to get root subscription status
     * @param status : root subscription status
     */
    public void setSubscribedRootToSendPlayDeviceCustomAction(boolean status) {
        mSubscribedRootToSendPlayDeviceCustomAction = status;
    }

    /**
     * @brief Method to set Mtp cover art path
     * @param mtpCoverArtPath : MTP cover art path
     */
    public void setMtpCoverArtPath(String mtpCoverArtPath) {
        mMtpCoverArtPath = mtpCoverArtPath;
    }

    /**
     * @brief Method to set current track Id
     * @param trackId : Current track ID
     */
    public void setCurrentTrackId(int trackId) {
        mCurrentTrackId = trackId;
    }

    /**
     * @brief Function to get file name without extension
     * @param itemName : title of the assigning file
     * @return String : file name from title without extension
     */
    public static String getFileNameWithoutExtension(String itemName) {
        TraceLog.entryLog();
        String fileName = null;
        if (itemName != null && !itemName.isEmpty()) {
            int position = itemName.lastIndexOf('.');
            if (position > 0 && position < (itemName.length() - 1)) {
                // there is a '.' and it's not the first, or last character.
                fileName = itemName.substring(
                        Constants.DEFAULT_INT_VALUE_ZERO, position);
            }
        } else {
            fileName = itemName;
        }
        TraceLog.log(Log.INFO, ContentValues.TAG, "getFileNameWithoutExtension Folder  title" + fileName);
        TraceLog.exitLog();
        return fileName;
    }

    /**
     * @brief Method to get the status of current playing list
     * @param browseContext : browse context
     * @return boolean : current playing list status
     */
    public boolean isCurrentPlayingList(BrowseContext browseContext) {
        TraceLog.entryLog();
        boolean isCurrentPlayList = false;
        if (mCurrentPlayingContext != null && browseContext != null) {
            TraceLog.log(Log.INFO, ContentValues.TAG, "isCurrentPlayingList"
                    + browseContext.getCategoryType() + mCurrentPlayingContext.getCategoryType());

            if (mCurrentPlayingContext.equals(browseContext)) {
                isCurrentPlayList = true;
            }
        }
        TraceLog.exitLog();
        return isCurrentPlayList;
    }

    /**
     * @brief Method to set the error status
     * @param errorStatus : error status
     */
    public void setMtpErrorStatus(int errorStatus) {
        TraceLog.entryLog();
        mMtpErrorStatus = errorStatus;
        TraceLog.exitLog();
    }

    /**
     * Method to get MTP device details
     * @param sourceType : device details of source
     * @return MtpDeviceStatus : connected device details
     */
    public MtpDeviceStatus getMtpDeviceStatus(int sourceType, String portId) {
        TraceLog.entryLog();
        MtpDeviceStatus mtpDeviceStatus = null;
        int connectionStatus = Constants.ConnectionStatus.DISCONNECTED;

        if (mPortDeviceDetails != null) {
            for (int index = INDEX_VALUE_ZERO; index < mPortDeviceDetails.size(); index++) {
                if (mPortDeviceDetails.get(index).getSourceType() == sourceType
                        && mMtpPortId != null && !TextUtils.isEmpty(mMtpPortId)
                        && mPortDeviceDetails.get(index).getPortNumber().equals(portId)) {
                    if (mPortDeviceDetails.get(index).isDeviceConnected()) {
                        connectionStatus = Constants.ConnectionStatus.CONNECTED;
                    }
                    mtpDeviceStatus = new MtpDeviceStatus(connectionStatus);
                    mtpDeviceStatus.setSourceType(sourceType);
                    break;
                }
            }
        }

        TraceLog.exitLog();
        return mtpDeviceStatus;
    }

    /**
     * @brief Method to start file reading error timer
     */
    public void startFileReadingErrorTimer() {
        TraceLog.entryLog();
        mFileReadingErrorTimerStarted = true;
        mLogUtility.info(MtpServiceLogIds.MEDIA_SRV_MTP_MGR_FILE_READING_ERROR_TIMER_STARTED);
        mFileReadingErrorTimeoutHandler.removeCallbacksAndMessages(null);
        mFileReadingErrorTimeoutHandler.postDelayed(mFileReadingErrorTimeoutAction, FILE_READING_ERROR_TIMER_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to skip to next track on file reading error tomeout
     */
    public void skipToNextTrackOnFileReadingErrorTimeout() {
        TraceLog.entryLog();
        mLogUtility.info(MtpServiceLogIds.MEDIA_SRV_MTP_MGR_FILE_READING_ERROR_TIMER_TIMEOUT);
        mFileReadingErrorTimerStarted = false;
        mMtpErrorStatus = Constants.ErrorStatus.NO_ERROR;
        skip(Constants.SkipDirection.NEXT);
        TraceLog.exitLog();
    }

    /**
     *  @brief Method to stop FileReadingErrorTimer
     */
    public void stopFileReadingErrorTimer() {
        TraceLog.entryLog();
        // CACAQ-6495, If user selects a song from browse list, stop timer
        if (mFileReadingErrorTimerStarted) {
            mFileReadingErrorTimerStarted = false;
            mMtpErrorStatus = Constants.ErrorStatus.NO_ERROR;
            mFileReadingErrorTimeoutHandler.removeCallbacksAndMessages(null);
            setMediaMetadata(null);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to send custom action to get shuffled play list.
     */
    public void sendCustomActionToGetShuffledPlayList() {
        TraceLog.entryLog();
        // CACAQ-5944 :  To get play list after setting shuffle mode.
        mItemsQueryHandler.removeMessages(SEND_CUSTOM_ACTION_FOR_GETTING_CURRENT_PLAY_LIST);
        mItemsQueryHandler.sendMessageDelayed(Message.obtain(mItemsQueryHandler,
                SEND_CUSTOM_ACTION_FOR_GETTING_CURRENT_PLAY_LIST),
                DELAY_FOR_SENDING_CUSTOM_ACTION_FOR_PLAY_LIST);
        TraceLog.exitLog();

    }

    /**
     * @brief Method to set usb port list.
     * @param usbPortList : sub port list
     * @param sourceType : source type
     */
    public void setUsbPortList(List<String> usbPortList, int sourceType) {
        TraceLog.entryLog();

        if (usbPortList != null) {
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_IS_PORT_LIST_NOT_EMPTY, "portList"
                    + usbPortList.toString() + " source: " + sourceType);
            TraceLog.log(Log.INFO, TAG, "UsbPortList" + usbPortList.toString() + " forSource: "
                    + sourceType);
        } else {
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_IS_PORT_LIST_EMPTY, "portListEmpty"
                    + " source: " + sourceType);
            TraceLog.log(Log.INFO, ContentValues.TAG, "usbPortList is empty" + sourceType);
        }

        if (sourceType == Constants.SourceType.USB1) {
            mUsb1PortList =  new ArrayList<>(usbPortList);
        } else if (sourceType == Constants.SourceType.USB2) {
            mUsb2PortList = new ArrayList<>(usbPortList);
        } else {
            TraceLog.log(Log.INFO, ContentValues.TAG, "Source is not valid" + sourceType);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to check that the port is valid or not
     * @param sourceType : source type
     * @param portNumber : port number
     * @return boolean : port number status
     * @brief Method to check for port number
     */
    public boolean isValidUsbPort(int sourceType, String portNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "portNumber:" + portNumber + "sourceType:" + sourceType);
        String changedPortNumber = Constants.MEDIA_HUB_ID + "." + portNumber;
        boolean isPortNumberExist;
        if (mUsb1PortList != null && sourceType == Constants.SourceType.USB1) {
            isPortNumberExist = mUsb1PortList.contains(changedPortNumber);
            TraceLog.log(Log.INFO, TAG, "portList_Source1: " + mUsb1PortList.toString());
        } else if (mUsb2PortList != null && sourceType == Constants.SourceType.USB2) {
            isPortNumberExist = mUsb2PortList.contains(changedPortNumber);
            TraceLog.log(Log.INFO, TAG, "portList_Source2: " + mUsb2PortList.toString());
        } else {
            isPortNumberExist = false;
        }
        TraceLog.log(Log.INFO, TAG, "isValidUsbPort" + isPortNumberExist
                + "changedPortNumber:" + changedPortNumber);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLNT_IS_PORT_NUM_EXIST, "portNumber:"
                + portNumber + "sourceType:" + sourceType
                + "isValidUsbPort" + isPortNumberExist);
        TraceLog.exitLog();
        return isPortNumberExist;
    }

    /**
     * @brief Method to set track list
     * @param songList : track list size
     */
    public void setMtpSongList(List<MediaBrowserCompat.MediaItem> songList) {
        TraceLog.entryLog();
        if (songList != null) {
            if (mMtpSongList == null) {
                mMtpSongList = new ArrayList<>();
            }
            mMtpSongList.addAll(songList);
            if (mMtpSongList.size() == INDEX_VALUE_ZERO) {
                TraceLog.log(Log.INFO, TAG, "The connected device have no items");
                if (mMtpServiceNotification != null) {
                    MediaIndexingStatus mediaIndexingStatus
                            = new MediaIndexingStatus(Constants.IndexingStatus.NOT_AVAILABLE, INDEX_VALUE_ZERO);
                    mMtpServiceNotification.notifyIndexingStatus(mediaIndexingStatus);
                    mSubscribedSongsToStartPlayback = false;
                }
            } else if (mMtpSongListSize == INDEX_VALUE_ZERO) {
                TraceLog.log(Log.INFO, TAG, "Send get size custom action for getting song list size");
                mItemsQueryHandler.removeMessages(CUSTOM_ACTION_BROWSE_LIST_SIZE_WHT);
                mItemsQueryHandler.sendMessage(Message.obtain(mItemsQueryHandler,
                        CUSTOM_ACTION_BROWSE_LIST_SIZE_WHT));
            } else {
                TraceLog.log(Log.INFO, TAG, "MTP Song list size is not zero");
            }

            if (mMtpSongList.size() == mMtpSongListSize) {
                TraceLog.log(Log.INFO, TAG, "Complete song list received  and "
                        + "Playback of song list started from setMtpSongList");
                startMtpPlaybackFromSongList();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "MTP Song list is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set track list size
     * @param mtpTrackListSize : track list size
     */
    public void setMtpSongListSize(int mtpTrackListSize) {
        TraceLog.entryLog();
        mMtpSongListSize = mtpTrackListSize;
        TraceLog.log(Log.INFO, TAG, "Mtp Song List Size: " + mMtpSongListSize);
        if (mMtpSongList != null) {
            if (mMtpSongList.size() == mMtpSongListSize) {
                TraceLog.log(Log.INFO, TAG, "Song list contains less than thousand tracks and "
                        + "Playback of song list started from setMtpSongListSize");
                startMtpPlaybackFromSongList();
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mMtpSongList is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for init MediaConnectionManager.
     */
    public void initMediaCmsConnectionManager() {
        TraceLog.entryLog();
        if (mMediaCmsConnectionManager != null) {
            mMediaCmsConnectionManager.init();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check scanning of active source get completed
     * @return boolean : isScanCompleted
     */
    private boolean isScanningOfActiveSourceCompleted() {
        TraceLog.entryLog();
        boolean isScanCompleted = false;
        if (mPortDeviceDetails != null) {
            for (int index = 0; index < mPortDeviceDetails.size(); index++) {
                if (mPortDeviceDetails.get(index).getSourceType() == mMtpSourceType
                        && mMtpPortId != null && !TextUtils.isEmpty(mMtpPortId)
                        && mPortDeviceDetails.get(index).getPortNumber().equals(mMtpPortId)
                        && mPortDeviceDetails.get(index).isScanCompleted()) {
                    isScanCompleted = true;
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "No MTP device connected yet");
        }
        TraceLog.log(Log.INFO, TAG, "isScanningOfActiveSourceCompleted: " + isScanCompleted);
        TraceLog.exitLog();
        return isScanCompleted;
    }

    /**
     * @brief Method to start playback from Media Song list
     */
    private void startMtpPlaybackFromSongList() {
        TraceLog.entryLog();
        for (MediaBrowserCompat.MediaItem mediaItem : mMtpSongList) {
            if (mediaItem.getMediaId() != null) {
                startPlayBackUsingMediaId(mediaItem.getMediaId());
                TraceLog.log(Log.INFO, TAG, "Song list playback started with Id:"
                        + mediaItem.getMediaId());
                mSubscribedSongsToStartPlayback = false;
                mMtpSongListSize = INDEX_VALUE_ZERO;
                mMtpSongList = null;
                break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle reading state
     */
    private void handleDeviceScanStartedNotification() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, TAG, "handleDeviceScanStartedNotification MTPServiceclient");
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_SCAN_STARTED);
        mMediaIndexingStatus.setCount(MTP_INDEX_DEFAULT_VALUE);
        mMediaIndexingStatus.setIndexingProgress(Constants.IndexingStatus.IN_PROGRESS);
        mMediaIndexingStatus.setPort(getDevicePortNumberValid());
        if (mMtpServiceNotification != null) {
            mMtpServiceNotification.notifyIndexingStatus(mMediaIndexingStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle device port number is integer or not.
     */
    private int getDevicePortNumberValid() {
        TraceLog.entryLog();
        int portId = DEFAULT_INDEX;
        String devicePortId = null;
        List<PortDeviceDetailsOfMtp> portDetails = getPortDeviceDetils();
        int currentSource = getMtpSourceType();
        String currentPortId = getMtpPortId();
        for (int index = INDEX_VALUE_ZERO; index < portDetails.size(); index++) {
            if (currentSource == portDetails.get(index).getSourceType()
                    && currentPortId != null && !TextUtils.isEmpty(currentPortId)
                    && currentPortId.equals(portDetails.get(index).getPortNumber())) {
                devicePortId = portDetails.get(index).getPortNumber();
                if (devicePortId != null && devicePortId.matches(NUMBER_REGX_PATTERN)) {
                    portId = Integer.parseInt(devicePortId);
                }
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_CURRENT_DEV_ID,
                        devicePortId);
            }
        }
        TraceLog.exitLog();
        return portId;
    }
}

