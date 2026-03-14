/**
 * @file SiriusServiceLogIds.java
 * @brief This class is for saving Log IDs for Sirius Service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Richu
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

/**
 * @brief This class is for saving Log IDs for SiriusXmService
 */
public class SiriusServiceLogIds {
    //Alert

    /**
     * Variable to represent Alert class constructor.
     */
    public static final int ALERT_CONSTRUCTOR = 5000;

    /**
     * Variable to representAlert unknown alert state.
     */
    public static final int ALERT_UNKNOWN_ALERT = 5001;

    /**
     * Variable to represent fail state of get artist function.
     */
    public static final int ALERT_GET_ARTIST_FAIL = 5002;

    /**
     * Variable to represent fail state of get song function.
     */
    public static final int ALERT_GET_SONG_FAIL = 5003;

    /**
     * Variable to represent fail state of artist song remove function.
     */
    public static final int ALERT_ARTIST_SONG_REMOVE_FAIL = 5004;

    /**
     * Variable to represent enableOrDisableArtistAndSongAlert method state.
     */
    public static final int ALERT_ARTIST_SONG_ENABLE_DISABLE_STATUS = 5005;

    /**
     * Variable to represent enableArtistAndSongAlertAll method state.
     */
    public static final int ALERT_ARTIST_SONG_ENABLE_STATUS = 5006;

    /**
     * Variable to represent artist is null.
     */
    public static final int ALERT_ARTIST_SONG_NULL = 5007;

    /**
     * Variable to represent getArtistAndSongAlerts failed.
     */
    public static final int ALERT_GET_ARTIST_SONG_FAIL = 5008;

    /**
     * Variable to represent addAlert failed.
     */
    public static final int ALERT_ADD_ALERT_FAIL = 5009;

    /**
     * Variable to represent addAlert success.
     */
    public static final int ALERT_ADD_ALERT_SUCCESS = 5010;

    /**
     * Variable to represent remove artist fail.
     */
    public static final int ALERT_REMOVE_ARTIST_FAIL = 5011;

    /**
     * Variable to represent remove artist success.
     */
    public static final int ALERT_REMOVE_ARTIST_SUCCESS = 5012;

    /**
     * Variable to represent if variables in alert class is null.
     */
    public static final int ADD_OR_UPDATE_PROFILE = 5013;

    /**
     * Variable to represent add getArtistAndSongAlerts fail.
     */
    public static final int ALERT_ADD_SONG_ALERT_FAIL = 5014;

    /**
     * Variable to represent artists are null.
     */
    public static final int ALERT_ARTIST_ARTIST_NULL = 5015;

    /**
     * Variable to represent remove song alert is fail.
     */
    public static final int ALERT_ADD_REMOVE_SONG_FAIL = 5016;

    /**
     * Variable to represent remove song alert is success
     */
    public static final int ALERT_ADD_REMOVE_SONG_SUCCESS = 5017;

    /**
     * Variable to represent remove song alert is fail
     */
    public static final int ALERT_NOW_PLAY_FAIL = 5018;

    /**
     * Variable to represent getChannel is fail.
     */
    public static final int ALERT_NOW_PLAY_GET_CHANNEL_FAIL = 5019;

    //Browse

    /**
     * Variable to represent browse class constructor.
     */
    public static final int BROWSE_CONSTRUCTOR = 5020;

    /**
     * Variable to represent browse getSuperCategories fail.
     */
    public static final int BROWSE_GET_SUPER_CATEGORY_FAIL = 5021;

    /**
     * Variable to represent browse getSuperCategories success.
     */
    public static final int BROWSE_GET_SUPER_CATEGORY_SUCCESS = 5022;

    /**
     * Variable to represent browse Sirius Stub channel mode.
     */
    public static final int BROWSE_GET_SUPER_CATEGORY = 5023;

    /**
     * Variable to represent browse super category size.
     */
    public static final int BROWSE_NULL_OBJECT = 5024;

    /**
     * Variable to represent browse getCategories fail.
     */
    public static final int BROWSE_GET_CATEGORY_FAIL = 5025;

    /**
     * Variable to represent browse super category size
     */
    public static final int BROWSE_GET_CATEGORY = 5026;

    /**
     * Variable to represent browse getCategories sucess.
     */
    public static final int BROWSE_GET_CATEGORY_SUCCESS = 5027;

    /**
     * Variable to represent browse get channel list fail
     */
    public static final int BROWSE_GET_CHANNEL_FAIL = 5028;

    /**
     * Variable to represent browse get channel list success
     */
    public static final int BROWSE_GET_CHANNEL_SUCCESS = 5029;

    /**
     * Variable to represent browse channel size
     */
    public static final int BROWSE_GET_CHANNEL = 5030;

    /**
     * Variable to represent browsecategory getImageSet API success.
     */
    public static final int BROWSE_GET_CATEGORY_ICON_SUCCESS = 5031;

    /**
     * Variable to represent browse category getImageSet result.
     */
    public static final int BROWSE_GET_CATEGORY_ICON_RESULT = 5032;

    /**
     * Variable to represent browse category getImageSet API fail.
     */
    public static final int BROWSE_GET_CATEGORY_ICON_FAIL = 5033;

    /**
     * Variable to represent browse Error on getting artist name.
     */
    public static final int BROWSE_GET_ALBUM_FAIL = 5034;

    /**
     * Variable to represent browse Error on getting track name.
     */
    public static final int BROWSE_GET_TRACK_FAIL = 5035;

    /**
     * Variable to represent live sports event info.
     */
    public static final int BROWSE_GET_SPORTS_LIVE_EVENT_LIST_INFO = 5036;

    /**
     * Variable to represent browse SportsEvent count.
     */
    public static final int BROWSE_GET_LIVE_SPORTS_CHANNEL = 5037;

    /**
     * Variable to represent browse sportsTeam.getImageSet API success.
     */
    public static final int FOR_YOU_FINAL_RESULT_ASYNC = 5038;

    /**
     * Variable to represent browse sportsTeam.getImageSet API status.
     */
    public static final int FOR_YOU_API_INFO = 5039;

    /**
     * Variable to represent browse sportsTeam.getImageSet API fail.
     */
    public static final int FOR_YOU_TILE_BG = 5040;

    /**
     * Variable to represent browse getRecommendationsForYouAsync result.
     */
    public static final int FOR_YOU_RECOMMANDATION_INFO = 5041;

    /**
     * Variable to represent browse sportsTeam.getImageSet API success.
     */
    public static final int FOR_YOU_SPORTS_TEAM_ASYNC_RESULT = 5042;

    /**
     * Variable to represent browse sportsTeam.getImageSet API status.
     */
    public static final int FOR_YOU_CHANNEL_INFO = 5043;

    /**
     * Variable to represent browse sportsTeam.getImageSet API fail.
     */
    public static final int BROWSE_FOR_YOU_SPORTS_LOGO_FAIL = 5044;

    /**
     * Variable to represent browse category.getImageSet API success
     */
    public static final int BROWSE_TILE_BG_CHANNEL_SUCCESS = 5045;

    /**
     * Variable to represent browse category.getImageSet API result.
     */
    public static final int FOR_YOU_IMAGE_ASYNC_RESULT = 5046;

    /**
     * Variable to represent browse category.getImageSet API fail.
     */
    public static final int FOR_YOU_SPORTS_INFO = 5047;

    /**
     * Variable to represent browse liveChannel.getImageSet API success.
     */
    public static final int BROWSE_TILE_BG_SPORTS_SUCCESS = 5048;

    /**
     * Variable to represent browse liveChannel.getImageSet API fail.
     */
    public static final int BROWSE_TILE_BG_SPORTS_FAIL = 5049;


    //Controls

    /**
     * Variable to represent control class constructor.
     */
    public static final int CONTROLS_CONSTRUCTOR = 5050;

    /**
     * Variable to represent controls liveChannel number.
     */
    public static final int CONTROLS_TUNE_TO_LAST = 5051;

    /**
     * Variable to represent controls tuneToLast status.
     */
    public static final int CONTROLS_TUNE_TO_LAST_STATUS = 5052;

    /**
     * Variable to represent controls tune to DefaultChannel status"
     */
    public static final int CONTROLS_TUNE_TO_DEFAULT_CHANNEL_STATUS = 5053;

    /**
     * Variable to represent controls tune To Channel status"
     */
    public static final int CONTROLS_TUNE_TO_CHANNEL_STATUS = 5054;

    /**
     * Variable to represent controls ChannelIndex.
     */
    public static final int CONTROLS_GET_CHANNEL_INDEX = 5055;

    /**
     * Variable to represent controls getChannelIndex List is null.
     */
    public static final int CONTROLS_GET_CHANNEL_NULL = 5056;

    /**
     * Variable to represent controls requestPlayState.
     */
    public static final int CONTROLS_REQUEST_PLAY_STATE = 5057;

    /**
     * Variable to represent controls requestPauseState.
     */
    public static final int CONTROLS_REQUEST_PAUSE_STATE = 5058;

    /**
     * Variable to represent controls request Default State
     */
    public static final int CONTROLS_REQUEST_DEFAULT_STATE = 5059;

    /**
     * Variable to represent controls request Time Shift live.
     */
    public static final int CONTROLS_REQUEST_TIME_SHIFT_LIVE = 5060;

    /**
     * Variable to represent controls request Time Shift forward.
     */
    public static final int CONTROLS_REQUEST_TIME_SHIFT_FORWARD = 5061;

    /**
     * Variable to represent controls request Time Shift backward.
     */
    public static final int CONTROLS_REQUEST_TIME_SHIFT_BACKWARD = 5062;

    /**
     * Variable to represent controls request Time Shift default..
     */
    public static final int CONTROLS_REQUEST_TIME_SHIFT_DEFAULT = 5063;

    /**
     * Variable to represent controls request Time Shift default.
     */
    public static final int CONTROLS_REQUEST_TIME_SHIFT_STATUS = 5064;

    //Diag

    /**
     * Variable to represent log in getAntennaStatus.
     */
    public static final int DIAG_GET_ANTENNA_STATUS = 5073;

    /**
     * Variable to represent log in getSignalStrength.
     */
    public static final int DIAG_GET_SIGNAL_STRENGTH_STATUS = 5074;

    /**
     * Variable to represent log in getSdarInformation.
     */
    public static final int DIAG_GET_SDAR_INFORMATION_STATUS = 5075;

    /**
     * Variable to represent log in TuneChannel method.
     */
    public static final int DIAG_REQUEST_TUNE_CHANNEL = 5076;

    /**
     * Variable to represent log in setUartConnectionEnabled method.
     */
    public static final int DIAG_SET_UART_CONNECTION = 5077;

    //FwImages

    /**
     * Variable to represent log in getChannelLogoUri method.
     */
    public static final int FW_IMAGES_GET_CHANNEL_LOGO_URI = 5078;

    /**
     * Variable to represent log in getImageUriString method.
     */
    public static final int FW_IMAGES_GET_IMAGE_URI_STRING = 5079;

    //FwInitialization

    /**
     * Variable to represent FwInitialization constructor.
     */
    public static final int FW_INITIALIZATION_CONSTRUCTOR = 5080;

    /**
     * Variable to represent log in initialize method of FwInitialization class.
     */
    public static final int FW_INITIALIZATION_INITIALIZE = 5081;

    /**
     * Variable to represent log in onServiceStateUpdate method.
     */
    public static final int FW_INITIALIZATION_SERVICE_STATE_UPDATE = 5082;

    //AudioPlayerServiceListner

    /**
     * Variable to represent log in onServiceStateUpdate method.
     */
    public static final int AUDIO_PLAYER_SERVICE_LISTENER_SERVICE_UPDATED = 5083;

    /**
     * Variable to represent log in registerListener method.
     */
    public static final int AUDIO_PLAYER_SERVICE_LISTENER_REGISTER_LISTENER = 5084;

    /**
     * Variable to represent Error log in registerListener.
     */
    public static final int AUDIO_PLAYER_SERVICE_LISTENER_REMOVE_LISTENER = 5085;

    /**
     * Variable to represent log in nowPlaying Information Type method.
     */
    public static final int AUDIO_PLAYER_SERVICE_LISTENER_UPDATE_NOW_PLAYING = 5086;

    /**
     * Variable to represent log in handlePlayStateChangeEvent.
     */
    public static final int AUDIO_PLAYER_SERVICE_LISTENER_HANDLE_PLAY_STATE_CHANGE_EVENT = 5087;

    /**
     * Variable to represent handleArtistSongAlertEvent method..
     */
    public static final int AUDIO_PLAYER_SERVICE_LISTENER_HANDLE_ARTIST_SONG_ALERT = 5088;

    /**
     * Variable to represent TuneRequestEvent.
     */
    public static final int AUDIO_PLAYER_SERVICE_LISTENER_HANDLE_TUNE_REQUEST = 5089;


    //Sports Service Listener

    /**
     * Variable to represent log for onServiceStateUpdate method.
     */
    public static final int SPORTS_SERVICE_LISTENER = 5090;

    /**
     * Variable to represent log for onUpdate method.
     */
    public static final int SPORTS_SERVICE_LISTENER_ON_UPDATE = 5091;

    /**
     * Variable to represent log for Error in registerListener.
     */
    public static final int SPORTS_SERVICE_LISTENER_REGISTER_LISTENER = 5092;

    /**
     * Variable to represent log for Error in removeListener.
     */
    public static final int SPORTS_SERVICE_LISTENER_REMOVE_LISTENER = 5093;


    //User DAta Service Listner
    /**
     * Variable to represent log for ServiceState method in user data service listener.
     */
    public static final int USER_DATA_SERVICE_LISTENER_SERVICE_STATE = 5094;

    /**
     * Variable to represent log for onUpdate method.
     */
    public static final int USER_DATA_SERVICE_LISTENER_SERVICE_ON_UPDATE = 5095;

    /**
     * Variable to represent Error in registerListener.
     */
    public static final int USER_DATA_SERVICE_LISTENER_SERVICE_REGISTER_LISTENER = 5096;

    /**
     * Variable to represent Error in registerListener.
     */
    public static final int USER_DATA_SERVICE_LISTENER_SERVICE_REMOVE_LISTENER = 5097;


    //Service Interface

    /**
     * Variable to represent log in addTunerCallback method in SxmService interface
     */
    public static final int SERVICE_INTERFACE_ADD_TUNER_CB = 5098;

    /**
     * Variable to represent log in removeTunerCallback method in SxmService interface
     */
    public static final int SERVICE_INTERFACE_REMOVE_TUNER_CB = 5099;

    //FileUtils

    /**
     * Variable to represent log in cleanDirectory method in FileUtils.
     */
    public static final int FILE_UTILS_CLEAN_DIRECTORY = 5100;

    /**
     * Variable to represent log in verifiedListFiles method in FileUtils.
     */
    public static final int FILE_UTILS_VERIFIED_LIST_FILES = 5101;

    /**
     * Variable to represent log in forceDelete method in FileUtils.
     */
    public static final int FILE_UTILS_FORCE_DELETE = 5102;

    /**
     * Variable to represent log in deleteDirectory method in FileUtils.
     */
    public static final int FILE_UTILS_DELETE_DIRECTORY = 5103;

    //SatelliteServiceUtil

    /**
     * Variable to represent log in stopSxeDl method in SatelliteServicesUtil.
     */
    public static final int SATELLITE_SERVICE_UTIL_STOPSXEDL = 5105;

    //Logo Download Task

    /**
     * Variable to represent log in doInBackground method in ChannelListDownloadTask.
     */
    public static final int LOGO_DOWNLOAD_TASK_DO_IN_BG = 5106;

    /**
     * Variable to represent log in doInBackground method status in ChannelListDownloadTask.
     */
    public static final int LOGO_DOWNLOAD_TASK_DO_IN_BG_STATUS = 5107;

    //Common info
    /**
     * Variable to represent log in getBannerForLiveChannel method in ChannelListDownloadTask.
     */
    public static final int SXM_COMMON_INFO_GET_BANNER_LIVE_CHANNEL = 5108;

    /**
     * Variable to represent log in getBannerForSportsEvent method in ChannelListDownloadTask.
     */
    public static final int SXM_COMMON_INFO_GET_BANNER_SPORTS_EVENT = 5109;

    /**
     * Variable to represent log in getAlbumFromLiveChannel method in ChannelListDownloadTask.
     */
    public static final int SXM_COMMON_INFO_GET_ALBUM_LIVE_CHANNEL = 5110;

    /**
     * Variable to represent log in getArtistFromLiveChannel method in ChannelListDownloadTask.
     */
    public static final int SXM_COMMON_INFO_GET_ARTIST_LIVE_CHANNEL = 5111;

    //SXMNotification

    /**
     * Variable to represent log in notifyWaveBandChange method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_WAVE_BAND_CHANGE = 5112;

    /**
     * Variable to represent log in notifyCurrentChannelChange method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_CHANNEL_CURRENT_CHANGE = 5113;

    /**
     * Variable to represent log in notifyMetaDataChange method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_META_DATA_CHANGE = 5114;

    /**
     * Variable to represent log in notifyCurrentPlayingChannelIndex method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_CURRENT_CHANNEL_INDEX = 5115;

    /**
     * Variable to represent log in notifyAlbumArtChange method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_ALBUM_ART_CHANGE = 5116;

    /**
     * Variable to represent log in notifyChannelLogoChange method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_CHANNEL_LOGO_CHANGE = 5117;

    /**
     * Variable to represent log in notifyPlayState method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_PLAY_STATE = 5118;

    /**
     * Variable to represent log in notifyTimeShift method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_TIME_SHIFT = 5119;

    /**
     * Variable to represent log in notifyHomeLogo method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_HOME_LOGO = 5120;

    /**
     * Variable to represent log in notifyVisitorLogo method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_VISITOR_LOGO = 5121;

    /**
     * Variable to represent log in notifyChannelList method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_CHANEL_LIST = 5122;

    /**
     * Variable to represent log in notifyChannelListLogo method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_CHANNEL_LIST_LOGO = 5123;

    /**
     * Variable to represent log in notifyHomeData method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_HOME_DATA = 5124;

    /**
     * Variable to represent log in notifyVisitorData method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_VISITOR_DATA = 5125;

    /**
     * Variable to represent log in notifyBackgroundChange method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_BG_CHANGE = 5126;

    /**
     * Variable to represent log in notifyArtistAndSongAlert method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_ARTST_SONG_ALERT = 5127;

    /**
     * Variable to represent log in notifySportsTeamLogos method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_SPORTS_LOGO = 5128;

    /**
     * Variable to represent log in notifyCategoryLogos method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_CATEGORY_LOGO = 5129;

    /**
     * Variable to represent log in notifyServiceState method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_SERVICE_STATE = 5130;

    /**
     * Variable to represent log in notifySuperCategoryList method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_SUPER_CATEGORY_LIST = 5131;

    /**
     * Variable to represent log in notifyCategoryList method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_CATEGORY_LIST = 5132;

    /**
     * Variable to represent log in notifyFilteredChannelList method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_CHANNEL_LIST = 5133;

    /**
     * Variable to represent log in notifyLiveSportsList method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_LIVE_SPORTS_LIST = 5134;

    /**
     * Variable to represent log in notifyForYouList method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_FOR_YOU_LIST = 5135;

    /**
     * Variable to represent log in onNotifyAntennaStatus method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_ANTENNA_STATUS = 5136;

    /**
     * Variable to represent log in onNotifySignalStrength method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_SIGNAL_STRENGTH = 5137;

    /**
     * Variable to represent log in onNotifySdarInformation method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_SDAR_INFORMATION = 5138;

    /**
     * Variable to represent log in onNotifyDiagTuneStatus method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_DIAG_TUNE_STATUS = 5139;

    /**
     * Variable to represent log in onNotifyTuneRequestEvent method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_TUNE_REQUEST_EVENT = 5140;

    /**
     * Variable to represent log in onNotifyAudioAvailable method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_AUDIO_AVAILABLE = 5141;

    /**
     * Variable to represent log in notifyRelatedChannelList method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_RELATED_CHANNEL_LIST = 5142;

    /**
     * Variable to represent log in notifyImageUpdateState method in SXMNotification.
     */
    public static final int SXM_NOTIFICATION_IMAGE_UPDATE_STATE = 5143;

    //SXM Object Converter

    /**
     * Variable to represent log in convertToChannelInfo method in SiriusxmObjectConverter.
     */
    public static final int SXM_OBJECT_CONVERTER_CONVERT_TO_CHANNEL_INFO = 5144;

    /**
     * Variable to represent log in convertToBitmap method in SiriusxmObjectConverter.
     */
    public static final int SXM_OBJECT_CONVERTER_CONVERT_TO_BITMAP = 5145;

    /**
     * Variable to represent log in saveImage method in SiriusxmObjectConverter.
     */
    public static final int SXM_OBJECT_CONVERTER_SAVE_IMAGE = 5146;

    /**
     * Variable to represent error log in saveImage method in SiriusxmObjectConverter.
     */
    public static final int SXM_OBJECT_CONVERTER_SAVE_IMAGE_ERROR = 5147;

    /**
     * Variable to represent log in handleAsyncHomeTeamData method in SiriusxmObjectConverter.
     */
    public static final int SXM_OBJECT_CONVERTER_HANDLE_HOME_DATA = 5148;

    /**
     * Variable to represent error log in handleAsyncVisitorTeamData method in SiriusxmObjectConverter.
     */
    public static final int SXM_OBJECT_CONVERTER_HANDLE_HOME_DATA_FAIL = 5149;

    /**
     * Variable to represent status log in handleAsyncVisitorTeamData method in SiriusxmObjectConverter.
     */
    public static final int SXM_OBJECT_CONVERTER_HANDLE_VISITOR_DATA = 5150;

    /**
     * Variable to represent error log in handleAsyncVisitorTeamData method in SiriusxmObjectConverter.
     */
    public static final int SXM_OBJECT_CONVERTER_HANDLE_VISITOR_DATA_FAIL = 5151;

    /**
     * Variable to represent log in getChannelIndex method in SiriusxmObjectConverter.
     */
    public static final int SXM_OBJECT_CONVERTER_GET_CHANNEL_INDEX = 5152;

    /**
     * Variable to represent error log in getChannelIndex method in SiriusxmObjectConverter.
     */
    public static final int SXM_OBJECT_CONVERTER_GET_CATEGORY_ICON_FAIL = 5153;

    /**
     * Variable to represent log in getCategoryIcons method in SiriusxmObjectConverter.
     */
    public static final int SXM_OBJECT_CONVERTER_GET_CATEGORY_ICON_SUCCESS = 5154;

    /**
     * Variable to represent error log in getCategoryIcons method in SiriusxmObjectConverter.
     */
    public static final int SXM_OBJECT_CONVERTER_GET_CATEGORY_FAIL = 5155;

    /**
     * Variable to represent log in handleCategoryLogos method in SiriusxmObjectConverter.
     */
    public static final int SXM_OBJECT_CONVERTER_HANDLE_CATEGORY_LOGO = 5156;

    /**
     * Variable to represent status log in handleCategoryLogos method in SiriusxmObjectConverter.
     */
    public static final int SXM_OBJECT_CONVERTER_HANDLE_CATEGORY_LOGO_STATUS = 5157;

    /**
     * Variable to represent log in getSportsTeamLogos method in SiriusxmObjectConverter.
     */
    public static final int SXM_OBJECT_CONVERTER_GET_SPORTS_TEAM_LOGO = 5158;

    /**
     * Variable to represent log in getVisitorImageDatObject method in SiriusxmObjectConverter.
     */
    public static final int SXM_OBJECT_CONVERTER_GET_VISITOR_IMAGE_DAT_OBJECT = 5159;

    /**
     * Variable to represent log in getHomeImageDatObject method in SiriusxmObjectConverter.
     */
    public static final int SXM_OBJECT_CONVERTER_GET_HOME_IMAGE_DAT_OBJECT = 5160;

    /**
     * Variable to represent log in getForYouSportsTileInfo method in SiriusxmObjectConverter.
     */
    public static final int SXM_OBJECT_CONVERTER_GET_FOR_YOU_SPORTS = 5161;

    //Service Handler

    /**
     * Variable to represent log in handleMessage method in SiriusServiceHandler.
     */
    public static final int SERVICE_HANDLER_HANDLE_MESSAGE = 5162;

    /**
     * Variable to represent default case log in handleMessage method in SiriusServiceHandler.
     */
    public static final int SERVICE_HANDLER_HANDLE_MESSAGE_DEFAULT = 5163;

    /**
     * Variable to represent error log in handleMessage method in SiriusServiceHandler.
     */
    public static final int SERVICE_HANDLER_HANDLE_MESSAGE_REMOTE_EXCEPTION = 5164;

    /**
     * Variable to represent error log in handleMessage method in SiriusServiceHandler.
     */
    public static final int SERVICE_HANDLER_HANDLE_MESSAGE_ILLEGAL_STATE_EXCEPTION = 5165;

    /**
     * Variable to represent error log in handleMessage method in SiriusServiceHandler.
     */
    public static final int SERVICE_HANDLER_HANDLE_MESSAGE_NULL_EXCEPTION = 5166;

    //Service Manager

    /**
     * Variable to represent error log in tuneChannel method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_TUNE_CHANNEL = 5167;

    /**
     * Variable to represent  log in onEmmaReady method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_ON_EMMA_READY = 5168;

    /**
     * Variable to represent  log in onEmmaReady method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_SET_SERVICE_MANAGER = 5169;

    /**
     * Variable to represent  log in setServiceManager method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_GET_DIAG_CALL_BACK_LIST = 5170;

    /**
     * Variable to represent  log in removeDiagCallback method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_REMOVE_DIAG_CALL_BACK = 5171;

    /**
     * Variable to represent  log in updateImageState method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_UPDATE_IMAGE_STATE = 5172;

    /**
     * Variable to represent  log in getImageTaskState method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_GET_IMAGE_STATE = 5173;

    /**
     * Variable to represent  log in init method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_INITIALIZE = 5174;

    /**
     * Variable to represent  log in unregisterAsyncCallBack method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_UNREGISTER_CALL_BACK = 5175;

    /**
     * Variable to represent  log in getCurrentChannelInfo method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_GET_CURRENT_INFO = 5176;

    /**
     * Variable to represent  log in getChannelInfo method info in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_GET_CHANNEL_INFO = 5177;

    /**
     * Variable to represent log in getChannelInfo  method data in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_GET_CURRENT_META_DATA = 5178;

    /**
     * Variable to represent log in getChannelList method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_GET_CHANNEL_LIST = 5179;

    /**
     * Variable to represent  log in callGetChannelListApi method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_CALL_CHANNEL_LIST_API = 5180;

    /**
     * Variable to represent  log in beginBroadcast method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_BEGIN_BROADCAST = 5181;

    /**
     * Variable to represent  log in finishBroadcast method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_FINISH_BROADCAST = 5182;

    /**
     * Variable to represent  log in getCallbackList method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_GET_CALL_BACK_LIST = 5183;

    /**
     * Variable to represent  log in getForYouList method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_GET_FOR_YOU_LIST = 5184;

    /**
     * Variable to represent  log in getFilteredCategoryList method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_GET_CATEGORY_LIST = 5185;

    /**
     * Variable to represent  log in requestPlayState method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_REQUEST_PLAY_STATE = 5186;

    /**
     * Variable to represent  log in requestTimeShift method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_REQUEST_TIME_SHIFT = 5187;

    /**
     * Variable to represent  log in getChannelLogo method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_GET_CHANNEL_LOGO = 5188;

    /**
     * Variable to represent  log in getArtistAndSongAlerts method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_GET_ARTIST_SONG_ALERT = 5189;

    /**
     * Variable to represent  log in addArtistAlert method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_ADD_ARTIST_ALERT = 5190;

    /**
     * Variable to represent  log in addSongAlert method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_ADD_SONG_ALERT = 5191;

    /**
     * Variable to represent  log in removeArtistAndSongAlert method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_REMOVE_ARTIST_SONG_ALERT = 5192;

    /**
     * Variable to represent  log in getImageUriString method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_GET_IMAGE_URI_STRING = 5193;

    //SXM Service

    /**
     * Variable to represent service on create.
     */
    public static final int SXM_SERVICE_ON_CREATE = 5194;

    /**
     * Variable to represent  log in onStartCommand method in SiriusxmService.
     */
    public static final int SXM_SERVICE_ON_START_COMMAND = 5195;

    /**
     * Variable to represent  log in onBind method in SiriusxmService.
     */
    public static final int SXM_SERVICE_ON_BIND = 5196;

    /**
     * Variable to represent  log in onDestroy method in SiriusxmService.
     */
    public static final int SXM_SERVICE_ON_DESTROY = 5197;

    //SXMServiceLogIds

    /**
     * Variable to represent  log in onServiceStateUpdate method in ServiceManagerWatcher.
     */
    public static final int SERVICE_MANAGER_WATCHER_SERVICE_UPDATED = 5198;

    /**
     * Variable to represent  log in updateState method in ServiceManagerWatcher.
     */
    public static final int SERVICE_MANAGER_WATCHER_UPDATE_STATE = 5199;

    /**
     * Variable to represent  log in stateStopped method in ServiceManagerWatcher.
     */
    public static final int SERVICE_MANAGER_WATCHER_STATE_STOPED = 5200;

    /**
     * Variable to represent  log in stateReady method in ServiceManagerWatcher.
     */
    public static final int SERVICE_MANAGER_WATCHER_STATE_READY = 5201;

    /**
     * Variable to represent  log in onListenersReady method in ServiceManagerWatcher.
     */
    public static final int SERVICE_MANAGER_WATCHER_LISTENER_READY = 5202;

    /**
     * Variable to represent  log in onListenersStopped method in ServiceManagerWatcher.
     */
    public static final int SERVICE_MANAGER_WATCHER_LISTENER_STOPPED = 5203;

    /**
     * Variable to represent  log in notifyPersonalAccountChange method in ProfileManager.
     */
    public static final int PROFILE_MANAGER_PERSONAL_ACCOUNT = 5204;

    /**
     * Variable to represent  log in loadCurrentProfile method in ProfileManager.
     */
    public static final int PROFILE_MANAGER_EMMA_READY = 5205;

    /**
     * Variable to represent  log in loadCurrentProfile method in ProfileManager.
     */
    public static final int PROFILE_MANAGER_EMMA_NOT_READY = 5206;

    /**
     * Variable to represent  log in getProfileGupId method in ProfileManager.
     */
    public static final int PROFILE_MANAGER_GET_GUPID = 5207;

    /**
     * Variable to represent  log in saveProfileGupId method in ProfileManager.
     */
    public static final int PROFILE_MANAGER_SAVE_GUPID = 5208;

    /**
     * Variable to represent log in createProfile method in Account class.
     */
    public static final int ON_PERSONAL_ACCOUNT_CHANGED = 5209;

    /**
     * Variable to represent log in createProfile method in Account class.
     */
    public static final int ACCOUNT_PROFILE_CREATED = 5210;

    /**
     * Variable to represent log in createProfile method in Account class.
     */
    public static final int ACCOUNT_USER_NOT_ACTIVATED = 5211;

    /**
     * Variable to represent log in createProfile method in Account class.
     */
    public static final int OEM_ID_LOGS = 5212;

    /**
     * Variable to represent log in createProfile method in Account class.
     */
    public static final int PROFILE_DELETE_AND_SWITCH = 5213;

    /**
     * Variable to represent log in deleteProfile method in Account class.
     */
    public static final int DELETE_ALL_PROFILE = 5214;

    /**
     * Variable to represent log in deleteProfile method in Account class.
     */
    public static final int DELETE_PRESET_WITH_ACCOUNT_ID = 5215;

    /**
     * Variable to represent log in deleteProfileCallback method in Account class.
     */
    public static final int ACCOUNT_CLEAR_PERSONAL_DATA = 5216;

    /**
     * Variable to represent log in deleteProfileCallback method in Account class.
     */
    public static final int ACCOUNT_DELETE_PROFILE_SUCCESS = 5217;

    /**
     * Variable to represent log in addOrSwitchProfile method in Account class.
     */
    public static final int ACCOUNT_ADD_PROFILE = 5218;

    /**
     * Variable to represent log in addOrSwitchProfile method in Account class.
     */
    public static final int ACCOUNT_SWITCH_PROFILE = 5219;

    /**
     * Variable to represent log in switchProfile method in Account class.
     */
    public static final int ACCOUNT_SWITCH_PROFILE_USER_LIST_SUCCESS = 5220;

    /**
     * Variable to represent log in switchProfile method in Account class.
     */
    public static final int ACCOUNT_FIND_PROFILE_FROM_ID = 5221;

    /**
     * Variable to represent log in switchProfile method in Account class.
     */
    public static final int ACCOUNT_ACTIVATE_USER_PROFILE_NULL = 5222;

    /**
     * Variable to represent log in switchProfile method in Account class.
     */
    public static final int ACCOUNT_SWITCH_PROFILE_SUCCESS = 5223;

    /**
     * Variable to represent log in switchProfile method in Account class.
     */
    public static final int ACCOUNT_GET_USER_FROM_GUPID_FAIL = 5224;

    /**
     * Variable to represent log in switchProfile method in Account class.
     */
    public static final int ACCOUNT_USER_PROFILE_LIST_FAIL = 5225;

    /**
     * Variable to represent log in assignNameProfile method in Account class.
     */
    public static final int ACCOUNT_DEFAULT_PROFILE_UPDATE = 5226;

    /**
     * Variable to represent log in assignNameProfile method in Account class.
     */
    public static final int ACCOUNT_DEFAULT_PROFILE = 5227;

    /**
     * Variable to represent log in assignNameProfile method in Account class.
     */
    public static final int ACCOUNT_DEFAULT_PROFILE_EXIST = 5228;

    /**
     * Variable to represent log in assignNameProfile method in Account class.
     */
    public static final int ACCOUNT_DEFAULT_PROFILE_LOAD_FAIL = 5229;

    /**
     * Variable to represent log in findProfile method in Account class.
     */
    public static final int ACCOUNT_FIND_PROFILE_INDEX = 5230;
    /**
     * Variable to represent  log in Vehicle Power App start.
     */
    public static final int VEHICLE_POWER_SERVICE_APP_START = 5231;

    /**
     * Variable to represent  log in Siriusxm audio manager initialize.
     */
    public static final int SIRIUSXM_AUDIO_MANAGER_INITIALISED = 5232;

    /**
     * Variable to represent  log in vehicle power service notifystartcomplete.
     */
    public static final int VEHICLE_POWER_SERVICE_NOTIFY_START_NOT_COMPLETE = 5233;

    /**
     * Variable to represent  log in vehicle power service app restart.
     */
    public static final int VEHICLE_POWER_SERVICE_APP_RESTART = 5234;

    /**
     * Variable to represent  log in vehicle power service app restart connection status.
     */
    public static final int VEHICLE_POWER_SERVICE_APP_RESTART_CONNECTION_STATUS = 5235;

    /**
     * Variable to represent  log in vehicle power service app stop.
     */
    public static final int VEHICLE_POWER_SERVICE_APP_STOP = 5236;

    /**
     * Variable to represent  log in vehicle power service app processing complete not sent.
     */
    public static final int VEHICLE_POWER_SERVICE_STOP_PROCESSING_COMPLETE_NOT_SEND = 5237;

    /**
     * Variable to represent  log in vehicle power service app resume.
     */
    public static final int VEHICLE_POWER_SERVICE_APP_RESUME = 5238;

    /**
     * Variable to represent  log in vehicle power service app resume connection status.
     */
    public static final int EMMA_CONNECTION_STATUS = 5239;

    /**
     * Variable to represent  log in vehicle power service subscribe failed.
     */
    public static final int VEHICLE_POWER_SERVICE_SUBSCRIBE_FAILED = 5240;

    /**
     * Variable to represent  log in vehicle power service connection failed.
     */
    public static final int VEHICLE_POWER_SERVICE_CONNECTION_FAILED = 5241;

    /**
     * Variable to represent  log in isBlockExplicit method in Account.
     */
    public static final int ACCOUNT_IS_BLOCK_EXPLICIT = 5242;

    /**
     * Variable to represent log in findProfile method in Account class.
     */
    public static final int SXM_OBJECT_CONVERTER_SUBSCRIPTION_STATUS = 5243;
    /**
     * Variable to represent  log in getSubscriptionStatusFromEmma method in Account.
     */
    public static final int ACCOUNT_SUBSCRIPTION_STATUS = 5244;

    /**
     * Variable to represent  log in getSubscriptionStatusFromEmma method in Account.
     */
    public static final int FW_INITIALIZATION_FAULT_EVENT_TYPE = 5245;

    /**
     * Variable to represent  log in getSubscriptionStatusFromEmma method in Account.
     */
    public static final int FW_INITIALIZATION_FAULT_EVENT_SERVICE = 5246;

    /**
     * Variable to represent  log in handleEventLiveProgressBufferChangeEvent method in UserDataServiceListener.
     */
    public static final int USER_DATA_SERVICE_LISTENER_LIVE_PROGRESS_CHANGE = 5247;

    /**
     * Variable to represent  log in handleEvent ChannelCutChangeEvent method in
     * AudioPlayerServiceListener.
     */
    public static final int AUDIO_PLAYER_SERVICE_LISTENER_CHANNEL_CUT_CHANGE = 5248;

    /**
     * Variable to represent  log in notifyPresetMetaDataChange method in
     * SiriusxmNotifications.
     */
    public static final int SXM_NOTIFICATION_PRESET_METADATA_CHANGE = 5249;


    /**
     * Variable to represent log in getSignalQualityParams method in Diag class.
     */
    public static final int DIAG_GET_SIGNAL_QUALITY_PARAMS = 5250;

    /**
     * Variable to represent log in getOverlaySignalQualityParams method in Diag class.
     */
    public static final int DIAG_GET_OVERLAY_SIGNAL_QUALITY_PARAMS = 5251;

    /**
     * Variable to represent log in getModuleVersionInfo method in Diag class.
     */
    public static final int DIAG_GET_MODULE_VERSION = 5252;

    /**
     * Variable to represent log in getSubscriptionInfo method in Diag class.
     */
    public static final int DIAG_GET_SUBSCRIPTION_INFO = 5253;

    /**
     * Variable to represent log in begin broadcast method in EngineeringModeManager class.
     */
    public static final int ENGMODE_MANAGER_BEGIN_BROADCAST = 5254;

    /**
     * Variable to represent log in end broadcast method in EngineeringModeManager class.
     */
    public static final int ENGMODE_MANAGER_END_BROADCAST = 5255;

    /**
     * Variable to represent log in start engineering mode method in EngineeringModeManager class.
     */
    public static final int ENGMODE_MANAGER_START_MODE = 5256;

    /**
     * Variable to represent log in start engineering mode method in EngineeringModeManager class.
     */
    public static final int ENGMODE_MANAGER_STOP_MODE = 5257;

    /**
     * Variable to represent log in notify Engineering mode details in SiriusxmEngModeNotifications class.
     */
    public static final int SIRIUSXM_DIAGNOSTIC_NOTIFY_ENG_MODE_PARAMS = 5258;

    /**
     * Variable to represent default case log in handleMessage method in SiriusxmEngModeHandler.
     */
    public static final int ENGMODE_HANDLER_HANDLE_MESSAGE_DEFAULT = 5259;

    /**
     * Variable to represent default case log in handleMessage method in SiriusxmEngModeHandler.
     */
    public static final int ENGMODE_HANDLER_HANDLE_MESSAGE = 5260;

    /**
     * Variable to represent default case log in handleMessage method in SiriusxmEngModeHandler.
     */
    public static final int ENGMODE_HANDLER_HANDLE_MESSAGE_REMOTE_EXCEPTION = 5261;

    /**
     * Variable to represent default case log in handleMessage method in SiriusxmEngModeHandler.
     */
    public static final int ENGMODE_HANDLER_HANDLE_MESSAGE_ILLEGAL_STATE_EXCEPTION = 5262;

    /**
     * Variable to represent default case log in handleMessage method in SiriusxmEngModeHandler.
     */
    public static final int ENGMODE_HANDLER_HANDLE_MESSAGE_NULL_EXCEPTION = 5263;

    /**
     * Variable to represent  log for play confirmation.
     */
    public static final int SIRIUS_AUDIO_MANAGER_PLAY_CONFIRMATION = 5264;

    /**
     * Variable to represent  log for play alert.
     */
    public static final int SIRIUS_AUDIO_MANAGER_PLAY_ALERT = 5265;

    /**
     * Variable to represent  log for play sound effect.
     */
    public static final int SIRIUS_AUDIO_MANAGER_PLAY_SOUND_EFFECT = 5266;

    /**
     * Variable to represent tune team broadcast get now play.
     */
    public static final int BROWSE_TUNE_TEAM_BROADCAST_NOW_PLAY_INFO = 5267;

    /**
     * Variable to represent tune team broadcast get sports channel info.
     */
    public static final int BROWSE_TUNE_TEAM_BROADCAST_SPORTS_CHANNEL_INFO = 5268;

    /**
     * Variable to represent tune team broadcast get sports event.
     */
    public static final int BROWSE_TUNE_TEAM_BROADCAST_SPORT_EVENT = 5269;

    /**
     * Variable to represent  log for play sound effect.
     */
    public static final int BROWSE_TUNE_TEAM_BROADCAST = 5270;

    /**
     * Variable to represent controls request Time Shift beginning of the buffer.
     */
    public static final int CONTROLS_REQUEST_TIME_SHIFT_BEGINNING_OF_BUFFER = 5271;

    /**
     * Variable to represent log in deleteBaseline path in SxmFactoryResetManager class.
     */
    public static final int SXM_FACTORY_RESET_MANAGER_DELETE_PATH = 5272;

    /**
     * Variable to represent artist and song alert size in Alert class.
     */
    public static final int ALERT_SIZE_OF_ARTIST_SONG_ALERT = 5273;

    /**
     * Variable to represent artist and song alert remove status in Alert class.
     */
    public static final int ALERT_REMOVE_STATUS_ARTIST_SONG_ALERT = 5274;

    /**
     * Variable to represent sports alert size in Alert class.
     */
    public static final int ALERT_SIZE_OF_SPORTS_ALERT = 5275;

    /**
     * Variable to represent user data reset method entry in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_USER_DATA_RESET = 5276;

    /**
     * Variable to represent reset ivsm method entry in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_RESET_IVSM = 5277;

    /**
     * Variable to represent resetIvsm api call status in Account class.
     */
    public static final int ACCOUNT_RESET_IVSM_STATUS = 5278;

    /**
     * Variable to represent profile size in Account class.
     */
    public static final int ACCOUNT_PROFILE_SIZE = 5279;

    /**
     * Variable to represent the completion of profile settings clearing in Account class.
     */
    public static final int ACCOUNT_CLEAR_PROFILE_RECURSION_ENDS = 5280;

    /**
     * Variable to represent factory reset method entry in SiriusxmFactoryResetManager class.
     */
    public static final int SXM_FAC_RESET_MNGR_BASELINE_RESET = 5281;

    /**
     * Variable to represent start engineering mode method entry in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_START_ENG_MODE = 5282;

    /**
     * Variable to represent stop engineering mode method entry in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_STOP_ENG_MODE = 5283;

    /**
     * Variable to represent the notification callback after factory reset complete
     * in SiriusxmEngModeNotifications class.
     */
    public static final int SIRIUSXM_DIAGNOSTIC_NOTIFY_FACTORY_RESET_COMPLETE_STATUS = 5284;

    /**
     * Variable to represent the notification callback after user data reset complete
     * in SiriusxmEngModeNotifications class.
     */
    public static final int SIRIUSXM_DIAGNOSTIC_NOTIFY_USER_DATA_RESET_COMPLETE = 5285;

    /**
     * Variable to represent the current tuned channel index used of LinearTuner.
     */
    public static final int SXM_COMMON_INFO_GET_CURRENT_UPDATED_CHANNEL_INDEX = 5286;

    /**
     * Variable to represent directory not created status in SiriusxmServiceManager class.
     */
    public static final int SXM_FAC_RST_MNGR_RESTORE_GOLDEN_PACK = 5287;

    /**
     * Variable to represent stop engineering mode method entry in SiriusxmFactoryResetManager class.
     */
    public static final int SXM_FACTORY_RESET_MANAGER_DIRECTORY_STATUS = 5288;

    /**
     * Variable to represent log in tuneToNextChannel method in Diag class.
     */
    public static final int DIAG_TUNE_TO_NEXT_CHANNEL = 5289;

    /**
     * Variable to represent log in startEngModeTimer method in Diag class.
     */
    public static final int DIAG_ENG_MODE_START_TIMER = 5290;

    /**
     * Variable to represent log in getEngModeInformation method in Diag class.
     */
    public static final int DIAG_GET_ENG_MODE_INFO = 5291;

    /**
     * Variable to represent log in stopEngModeTimer method in Diag class.
     */
    public static final int DIAG_ENG_MODE_STOP_TIMER = 5292;

    /**
     * Variable to represent log in getSubscriptionStatusFromEmma method in Diag class.
     */
    public static final int DIAG_SUBSCRIPTION_STATUS = 5293;

    /**
     * Variable to represent log in getChannelNumber method in Diag class.
     */
    public static final int DIAG_CHANNEL_NUMBER = 5294;

    /**
     * Variable to represent log in getChannelNumber method in FWImages class.
     */
    public static final int FW_IMAGES_FILENAME_FOR_IMAGE_URI_STRING = 5295;

    /**
     * Variable to represent log in Emma initialization loadEmma method in FwInitialization class.
     */
    public static final int FW_INITIALIZATION_EMMA_INITIALIZE = 5296;

    /**
     * Variable to represent log in Pal Initialization loadEmma method in FwInitialization class.
     */
    public static final int FW_INITIALIZATION_PAL_INITIALIZE = 5297;

    /**
     * Variable to represent log in getServiceManagerListener method in FwInitialization class.
     */
    public static final int FW_INITIALIZATION_SERVICE_MANAGER_UPDATE = 5298;

    /**
     * Variable to represent log in shutDownEmma method in FwInitialization class.
     */
    public static final int FW_INITIALIZATION_SHUT_DOWN_EMMA = 5299;

    /**
     * Variable to represent log in updateAndNotifyState method in FwInitialization class.
     */
    public static final int FW_INITIALIZATION_UPDATE_NOTIFY_STATE_ENTRY = 5300;

    /**
     * Variable to represent log in storePreset method in Preset class.
     */
    public static final int PRESET_STORE_PRESET = 5301;

    /**
     * Variable to represent log in key size getSiriusxmPreset method in Preset class.
     */
    public static final int PRESET_KEY_SIZE = 5302;

    /**
     * Variable to represent log in Get Preset API status getSiriusxmPreset method in Preset class.
     */
    public static final int PRESET_GET_PRESETS_STATUS = 5303;

    /**
     * Variable to represent log in Get Preset WSID status saveChannelLogoTo method in Preset class.
     */
    public static final int PRESET_GET_WSID = 5304;

    /**
     * Variable to represent log in Get HomeTeamName saveSportsTeamLogoTo method in Preset class.
     */
    public static final int PRESET_GET_HOME_TEAM_NAME = 5305;

    /**
     * Variable to represent log in SID channel number setLiveChannel method in Preset class.
     */
    public static final int PRESET_LIVE_CHANNEL_NUMBER = 5306;

    /**
     * Variable to represent log in SID channel name setLiveChannel method in Preset class.
     */
    public static final int PRESET_LIVE_CHANNEL_NAME = 5307;

    /**
     * Variable to represent log in status setLiveChannel method in Preset class.
     */
    public static final int PRESET_LIVE_CHANNEL_STATUS = 5308;

    /**
     * Variable to represent log in getSportTeam method in Preset class.
     */
    public static final int PRESET_SPORTS_TEAM_STATUS = 5309;

    /**
     * Variable to represent log in deletePreset method in Preset class.
     */
    public static final int PRESET_DELETE_STATUS = 5310;

    /**
     * Variable to represent log in tunePreset method in Preset class.
     */
    public static final int PRESET_TUNE_STATUS = 5311;

    /**
     * Variable to represent log in getHomeTeamInfo method in Preset class.
     */
    public static final int PRESET_HOME_TEAM_INFO_ENTRY = 5312;

    /**
     * Variable to represent log in getAwayTeamInfo method in Preset class.
     */
    public static final int PRESET_AWAY_TEAM_INFO_ENTRY = 5313;

    /**
     * Variable to represent log in setHomeTeamLogo method in Preset class.
     */
    public static final int PRESET_SET_HOME_TEAM_LOGO = 5314;

    /**
     * Variable to represent log in setAwayTeamLogo method in Preset class.
     */
    public static final int PRESET_SET_AWAY_TEAM_LOGO = 5315;

    /**
     * Variable to represent log in saveDefaultPreset method in Preset class.
     */
    public static final int PRESET_SAVE_DEFAULT_PRESET = 5316;

    /**
     * Variable to represent log in getRelatedChannelList method in Related class.
     */
    public static final int RELATED_GET_CHANNEL_LIST = 5317;

    /**
     * Variable to represent log in getTileBackgroundForSports method in Related class.
     */
    public static final int RELATED_GET_IMAGESET_API_SUCCESS = 5318;

    /**
     * Variable to represent log in getTileBackgroundForSports method in Related class.
     */
    public static final int RELATED_SPORTS_BG_TILE_STATUS = 5319;

    /**
     * Variable to represent log in addLiveChannelAndNotify method in Related class.
     */
    public static final int RELATED_ADD_LIV_CHANNEL = 5320;

    /**
     * Variable to represent log in getTileBackground method in Related class.
     */
    public static final int RELATED_GET_TILE_BG_ENTRY = 5321;

    /**
     * Variable to represent log in addLiveChannelAndNotify method in Related class.
     */
    public static final int RELATED_ADD_LIVE_CHANNEL_NOTIFY_ENTRY = 5322;

    /**
     * Variable to represent log in handleLiveChannelRecommendations method in Related class.
     */
    public static final int RELATED_LIVE_CHANNEL_RECOMMENDATION_ENTRY = 5323;

    /**
     * Variable to represent log in addSportChannelAndNotify method in Related class.
     */
    public static final int RELATED_SPORT_CHANNEL_NOTIFY_ENTRY = 5324;

    /**
     * Variable to represent log in handleLiveSportsRecommendations method in Related class.
     */
    public static final int RELATED_LIVE_SPORT_RECOMMENDATION_ENTRY = 5325;

    /**
     * Variable to represent log in getTileBackgroundForSports method in Related class.
     */
    public static final int RELATED_TILE_BG_SPORTS_ENTRY = 5326;

    /**
     * Variable to represent log in getRelatedChannelList method in Related class.
     */
    public static final int RELATED_CHANNEL_LIST_ENTRY = 5327;

    /**
     * Variable to represent log in storePreset method in PRESET class.
     */
    public static final int PRESET_STORE_ENTRY = 5328;

    /**
     * Variable to represent log in getSiriusxmPreset method in PRESET class.
     */
    public static final int PRESET_GET_SXMPRESET_ENTRY = 5329;

    /**
     * Variable to represent log in updateListWithImageData method in PRESET class.
     */
    public static final int PRESET_UPDATE_LIST_WITH_IMAGEDATA_ENTRY = 5330;

    /**
     * Variable to represent log in saveChannelLogoTo method in PRESET class.
     */
    public static final int PRESET_SAVE_CHANNEL_LOGO_ENTRY = 5331;

    /**
     * Variable to represent log in saveSportsTeamLogoTo method in PRESET class.
     */
    public static final int PRESET_SAVE_SPORTSTEAM_LOGO_ENTRY = 5332;

    /**
     * Variable to represent log in storePresetForType method in PRESET class.
     */
    public static final int PRESET_STORE_PRESET_TYPE_ENTRY = 5333;

    /**
     * Variable to represent log in setLiveChannel method in PRESET class.
     */
    public static final int PRESET_SET_LIVE_CHANNEL_ENTRY = 5334;

    /**
     * Variable to represent log in getLiveChannel method in PRESET class.
     */
    public static final int PRESET_GET_LIVE_CHANNEL_ENTRY = 5335;

    /**
     * Variable to represent log in setSportsTeam method in PRESET class.
     */
    public static final int PRESET_SET_SPORTS_TEAM_ENTRY = 5336;

    /**
     * Variable to represent log in getSportsTeam method in PRESET class.
     */
    public static final int PRESET_GET_SPORTS_TEAM_ENTRY = 5337;

    /**
     * Variable to represent log in deletePreset method in PRESET class.
     */
    public static final int PRESET_DELETE_PRESET_ENTRY = 5338;

    /**
     * Variable to represent log in tunePreset method in PRESET class.
     */
    public static final int PRESET_TUNE_PRESET_ENTRY = 5339;

    /**
     * Variable to represent log in notifyPresetTuneFailed method in PRESET class.
     */
    public static final int PRESET_NOTIFY_TUNE_FAIL_ENTRY = 5340;

    /**
     * Variable to represent log in getSportsEventForTeam method in PRESET class.
     */
    public static final int PRESET_GET_SPORTS_EVENT_FOR_TEAM_ENTRY = 5341;

    /**
     * Variable to represent log in setHomeTeamLogo method in PRESET class.
     */
    public static final int PRESET_SET_HOME_TEAM_INFO_ENTRY = 5342;

    /**
     * Variable to represent log in setAwayTeamLogo method in PRESET class.
     */
    public static final int PRESET_SET_AWAY_TEAM_INFO_ENTRY = 5343;

    /**
     * Variable to represent log in checkAndNotify method in PRESET class.
     */
    public static final int PRESET_CHECK_NOTIFY_ENTRY = 5344;

    /**
     * Variable to represent onNotifyResetIvsm in SiriusxmEngModeNotifications class.
     */
    public static final int SIRIUSXM_DIAGNOSTIC_NOTIFY_RESET_IVSM_STATUS = 5345;

    /**
     * Variable to represent handleSportsLogo in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_LEAGUE_LOGO_IMAGE_FAIL = 5346;

    /**
     * Variable to represent getImageFromImageSetAndNotify in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_SAVED_LEAGUE_LOGO = 5347;

    /**
     * Variable to represent convertToChannelInfo in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_CONVERT_TO_CHANNEL_INFO_ENTRY = 5348;

    /**
     * Variable to represent convertToSportsChannelInfo in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_CONVERT_TO_SPORTS_CHANNEL_INFO_ENTRY = 5349;

    /**
     * Variable to represent convertToSportsChannelInfo in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_CONVERT_TO_SPORTS_CHANNEL_INFO = 5350;

    /**
     * Variable to represent convertToSportsChannelInfo in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_SET_ARTIST_TRACK_ENTRY = 5351;

    /**
     * Variable to represent setTopBottomStatus in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_CURRENT_DIVISION = 5352;

    /**
     * Variable to represent setAudioFeedStatus in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_AUDIO_FEED_STATUS_ENTRY = 5353;

    /**
     * Variable to represent setAudioFeedStatus in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_AUDIO_FEED_AWAY_CH_NUMBER = 5354;

    /**
     * Variable to represent setAudioFeedStatus in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_AUDIO_FEED_HOME_CH_NUMBER = 5355;

    /**
     * Variable to represent setAudioFeedStatus in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_AUDIO_FEED_INFO = 5356;

    /**
     * Variable to represent getContextualBanner in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_CONTEXTUAL_BANNER = 5357;

    /**
     * Variable to represent getContextualBanner in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_LIVE_CONVERTER_CONTEXTUAL_BANNER = 5358;

    /**
     * Variable to represent handleChannelLogo in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_HANDLE_CHANNEL_LOGO_ENTRY = 5359;

    /**
     * Variable to represent checkAndNotifySportsMetaData in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_CHECK_NOTIFY_SPORTS_META_DATA_ENTRY = 5360;

    /**
     * Variable to represent handleImageFromImageSet in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_HANDLE_IMAGE_FROM_IMAGE_SET_ENTRY = 5361;

    /**
     * Variable to represent getImageFromImageSetAndNotify in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_HANDLE_IMAGE_FROM_IMAGE_SET_AND_NOTIFY_ENTRY = 5362;

    /**
     * Variable to represent getChannelIndex in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_GET_CHANNEL_INDEX_ENTRY = 5363;

    /**
     * Variable to represent getCategoryIcons in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_GET_CATEGORY_ICONS_ENTRY = 5364;

    /**
     * Variable to represent getSportsTeamLogos in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_GET_SPORTS_TEAM_LOGO_ENTRY = 5365;

    /**
     * Variable to represent getHomeTeamObject in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_GET_HOME_OBJECT = 5366;

    /**
     * Variable to represent getForYouChannelTileInfo in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_GET_FOR_YOU_CHANNEL_INFO_ENTRY = 5367;

    /**
     * Variable to represent getForYouChannelTileInfo in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_GET_FOR_YOU_CHANNEL_INFO = 5368;

    /**
     * Variable to represent getForYouSportsTileInfo in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_GET_FOR_YOU_SPORTS_CHANNEL_INFO_ENTRY = 5369;

    /**
     * Variable to represent getForYouSportsTileInfo in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_GET_FOR_YOU_SPORTS_CHANNEL_INFO = 5370;

    /**
     * Variable to represent getSubscriptionStatus in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_GET_SUBSCRIPTION_STATUS_ENTRY = 5371;

    /**
     * Variable to represent getChannelSiriusxmPresetInfo in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_GET_PRESET_INFO_ENTRY = 5372;

    /**
     * Variable to represent handleSportsLogo in SiriusxmObjectConverter class.
     */
    public static final int SXM_OBJECT_CONVERTER_HANDLE_SPORTS_LOGO_ENTRY = 5373;

    /**
     * Variable to represent getChannelNumber in Diag class.
     */
    public static final int DIAG_GET_CHANNEL_NUMBER = 5374;

    /**
     * Variable to represent getAntennaStatusInfo in Diag class.
     */
    public static final int DIAG_GET_ANTENNA_STATUS_ENTRY = 5375;

    /**
     * Variable to represent getSignalQualityParams in Diag class.
     */
    public static final int DIAG_GET_QUALITY_PARAMS_ENTRY = 5376;

    /**
     * Variable to represent getOverlaySignalQualityParams in Diag class.
     */
    public static final int DIAG_GET_OVERLAY_QUALITY_PARAMS_ENTRY = 5377;

    /**
     * Variable to represent getModuleVersionInfo in Diag class.
     */
    public static final int DIAG_GET_MODULE_VERSION_INFO_ENTRY = 5378;

    /**
     * Variable to represent getSubscriptionInfo in Diag class.
     */
    public static final int DIAG_GET_SUBSCRIPTION_INFO_ENTRY = 5379;

    /**
     * Variable to represent getSubscriptionInfo in Diag class.
     */
    public static final int DIAG_ACCOUNT_SUBSCRIPTION_STATUS = 5380;

    /**
     * Variable to represent tuneToNextChannel in Diag class.
     */
    public static final int DIAG_TUNE_TO_NEXT_CHANNEL_ENTRY = 5381;

    /**
     * Variable to represent getEngModeInformation in Diag class.
     */
    public static final int DIAG_ENG_MODE_INFO_ENTRY = 5382;

    /**
     * Variable to represent getChannelNumber in Diag class.
     */
    public static final int DIAG_GET_CHANNEL_NUMBER_ENTRY = 5383;

    /**
     * Variable to represent tuneToLast in Controls class.
     */
    public static final int CONTROLS_TUNE_TO_LAST_ENTRY = 5384;

    /**
     * Variable to represent tuneToLast in Controls class.
     */
    public static final int CONTROLS_TUNE_TO_LAST_SUCCESS_STATUS = 5385;

    /**
     * Variable to represent tuneToDefaultChannel in Controls class.
     */
    public static final int CONTROLS_TUNE_TO_DEFAULT_ENTRY = 5386;

    /**
     * Variable to represent tuneToChannel in Controls class.
     */
    public static final int CONTROLS_TUNE_TO_CHANNEL_SUCCESS_STATUS = 5387;

    /**
     * Variable to represent requestPlayState in Controls class.
     */
    public static final int CONTROLS_REQUEST_STATUS = 5388;

    /**
     * Variable to represent getChannelAvailability in Controls class.
     */
    public static final int CONTROLS_GET_CHANNEL_AVAILABILITY = 5389;

    /**
     * Variable to represent getChannelAvailability in Controls class.
     */
    public static final int CONTROLS_CHANNEL_AVAILABLE_STATUS = 5390;

    /**
     * Variable to represent hardKeyTuneChannel in Controls class.
     */
    public static final int CONTROLS_HARD_KEY_TUNE_CHANNEL_ENTRY = 5391;

    /**
     * Variable to represent hardKeyTuneChannel in Controls class.
     */
    public static final int CONTROLS_HARD_KEY_TUNE_CHANNEL_BY_STEP_ENTRY = 5392;

    /**
     * Variable to represent getChannelNumber in Controls class.
     */
    public static final int CONTROLS_GET_CHANNEL_NUMBER_ENTRY = 5393;

    /**
     * Variable to represent getChannelNumber in Controls class.
     */
    public static final int CONTROLS_GET_CHANNEL_NUMBER = 5394;

    /**
     * Variable to represent tuneToTeamBroadcast in Controls class.
     */
    public static final int CONTROLS_TUNE_TEAM_BROADCAST_STATUS = 5395;

    /**
     * Variable to represent getChannelListSize in Browse class.
     */
    public static final int BROWSE_GET_CHANNEL_LIST_SIZE_ENTRY = 5396;

    /**
     * Variable to represent getSuperCategorySuccess in Browse class.
     */
    public static final int BROWSE_SUPER_CATEGORY_SUCCESS_ENTRY = 5397;

    /**
     * Variable to represent getSuperCategoryIcons in Browse class.
     */
    public static final int BROWSE_GET_SUPER_CATEGORY_ICONS_ENTRY = 5398;

    /**
     * Variable to represent getCategoryIcons in Browse class.
     */
    public static final int BROWSE_GET_CATEGORY_ICONS_ENTRY = 5399;

    /**
     * Variable to represent getCategoryIcons in Browse class.
     */
    public static final int BROWSE_GET_CATEGORY_ICONS_MAIN_ENTRY = 5400;

    /**
     * Variable to represent getSportsTeamLogos in Browse class.
     */
    public static final int BROWSE_GET_SPORTS_TEAM_LOGOS_ENTRY = 5401;

    /**
     * Variable to represent getMetaDataByChannelNumber in Browse class.
     */
    public static final int BROWSE_GET_METADATA_CHANNEL_NUMBER_ENTRY = 5402;

    /**
     * Variable to represent getLiveSportsChannelList in Browse class.
     */
    public static final int BROWSE_GET_LIVE_SPORTS_CHANNEL_LIST = 5403;

    /**
     * Variable to represent getLiveSportsTeamName in Browse class.
     */
    public static final int BROWSE_GET_LIVE_SPORTS_TEAM_NAME_ENTRY = 5404;

    /**
     * Variable to represent sendSuperCategoryNotification in Browse class.
     */
    public static final int BROWSE_SUPER_CATEGORY_NOTIFICATION_ENTRY = 5405;

    /**
     * Variable to represent sendCategoryNotification in Browse class.
     */
    public static final int BROWSE_CATEGORY_NOTIFICATION_ENTRY = 5406;

    /**
     * Variable to represent sendForYouNotification in Browse class.
     */
    public static final int BROWSE_FOR_YOU_NOTIFICATION_ENTRY = 5407;

    /**
     * Variable to represent resetForYouCounterValues in Browse class.
     */
    public static final int BROWSE_RESET_FOR_YOU_COUNTER_VALUES_ENTRY = 5408;

    /**
     * Variable to represent resetLiveSportsCounterValues in Browse class.
     */
    public static final int BROWSE_RESET_LIVE_SPORTS_COUNTER_VALUES_ENTRY = 5409;

    /**
     * Variable to represent sendLiveSportsNotification in Browse class.
     */
    public static final int BROWSE_LIVE_SPORTS_NOTIFICATION_ENTRY = 5410;

    /**
     * Variable to represent getChannels in Browse class.
     */
    public static final int BROWSE_GET_CHANNELS = 5411;

    /**
     * Variable to represent getChannels in Browse class.
     */
    public static final int BROWSE_GET_ISMATURE_FILTER_ENTRY = 5412;

    /**
     * Variable to represent getArtistAndSongAlerts in Alert class.
     */
    public static final int ALERT_GET_ARTIST_SONG_LOG = 5413;

    /**
     * Variable to represent removeAllArtistAndSongAlerts in Alert class.
     */
    public static final int ALERT_REMOVE_ALL_ARTIST_SONG_ENTRY = 5414;

    /**
     * Variable to represent getCurrentArtistAndSongAlertDetails in Alert class.
     */
    public static final int ALERT_CURRENT_ARTIST_SONG_DETAILS = 5415;

    /**
     * Variable to represent addOrRemoveArtistAlert in Alert class.
     */
    public static final int ALERT_ADD_ARTIST_SONG_STATUS = 5416;

    /**
     * Variable to represent addOrRemoveSongAlert in Alert class.
     */
    public static final int ALERT_ADD_SONG_ALERT_STATUS = 5417;

    /**
     * Variable to represent getCurrentArtistSongAlertCount in Alert class.
     */
    public static final int ALERT_CURRENT_ARTIST_SONG_COUNT_ENTRY = 5418;

    /**
     * Variable to represent getCurrentSportsAlertDetails in Alert class.
     */
    public static final int ALERT_CURRENT_SPORTS_STATUS = 5419;

    /**
     * Variable to represent getSportsTeamAlertCount in Alert class.
     */
    public static final int ALERT_SPORTS_TEAM_COUNT = 5420;

    /**
     * Variable to represent addSportsTeamAlertState in Alert class.
     */
    public static final int ALERT_SPORTS_TEAM_STATE = 5421;

    /**
     * Variable to represent removeSportsTeamAlert in Alert class.
     */
    public static final int ALERT_REMOVE_SPORTS_TEAM = 5422;

    /**
     * Variable to represent getAllSportTeamAlerts in Alert class.
     */
    public static final int ALERT_ALL_SPORTS_TEAM = 5423;

    /**
     * Variable to represent getAllSportsLeague in Alert class.
     */
    public static final int ALERT_ALL_SPORTS_LEAGUE = 5424;

    /**
     * Variable to represent getSportTeamForLeague in Alert class.
     */
    public static final int ALERT_SPORTS_TEAM_LEAGUE = 5425;

    /**
     * Variable to represent toggleSportsTeamAlert in Alert class.
     */
    public static final int ALERT_TOGGLE_SPORTS_TEAM = 5426;

    /**
     * Variable to represent userMessageEventFeedback in Alert class.
     */
    public static final int ALERT_USER_MESSAGE_EVENT_FEEDBACK_STATUS = 5427;

    /**
     * Variable to represent enableAllSportsTeamAlert in Alert class.
     */
    public static final int ALERT_ENABLE_ALL_SPORTS_TEAM = 5428;

    /**
     * Variable to represent setAllNotifications in Alert class.
     */
    public static final int ALERT_ALL_NOTIFICATIONS = 5429;

    /**
     * Variable to represent getAllNotificationStatus in Alert class.
     */
    public static final int ALERT_ALL_NOTIFICATIONS_STATUS = 5430;

    /**
     * Variable to represent getAllArtistAndSongAlertStatus in Alert class.
     */
    public static final int ALERT_ALL_ARTIST_SONG_STATUS = 5431;

    /**
     * Variable to represent getAllSportsTeamAlertStatus in Alert class.
     */
    public static final int ALERT_ALL_SPORTS_TEAM_STATUS = 5432;

    /**
     * Variable to represent getNowPlayingCut in Alert class.
     */
    public static final int ALERT_CUT_STATUS = 5433;

    /**
     * Variable to represent getAlertTeamDetails in Alert class.
     */
    public static final int ALERT_GET_TEAM_DETAILS_ENTRY = 5434;

    /**
     * Variable to represent getAlertTeamDetails in Alert class.
     */
    public static final int ALERT_GET_TEAM_DETAILS_STATUS_SUCCESS = 5435;

    /**
     * Variable to represent getAlertTeamDetails in Alert class.
     */
    public static final int ALERT_GET_TEAM_DETAILS_STATUS_FAIL = 5436;

    /**
     * Variable to represent getSportTeamAlertLogo in Alert class.
     */
    public static final int ALERT_GET_SPORTS_ALERT_LOGO_STATUS = 5437;

    /**
     * Variable to represent getSportsLeagueList in Alert class.
     */
    public static final int ALERT_GET_SPORTS_LEAGUE_LIST_ENTRY = 5438;

    /**
     * Variable to represent getSportsTeamList in Alert class.
     */
    public static final int ALERT_GET_SPORTS_TEAM_LIST_ENTRY = 5439;

    /**
     * Variable to represent addSportTeamAlert in Alert class.
     */
    public static final int ALERT_ADD_SPORTS_TEAM_ENTRY = 5440;

    /**
     * Variable to represent addSportTeamAlert in Alert class.
     */
    public static final int ALERT_ADD_SPORTS_TEAM_STATUS = 5441;

    /**
     * Variable to represent removeSportTeamAlert in Alert class.
     */
    public static final int ALERT_REMOVE_SPORTS_TEAM_ENTRY = 5442;

    /**
     * Variable to represent removeSportTeamAlert in Alert class.
     */
    public static final int ALERT_REMOVE_SPORTS_TEAM_STATUS = 5443;

    /**
     * Variable to represent getSportsFavoritesItems in Alert class.
     */
    public static final int ALERT_GET_SPORTS_FAV_TEMS_STATUS = 5444;

    /**
     * Variable to represent getSportsFavoritesItems in Alert class.
     */
    public static final int ALERT_GET_SPORTS_FAV_ITEM_ISNULL = 5445;

    /**
     * Variable to represent getSportsFavoritesItems in Alert class.
     */
    public static final int ALERT_GET_SPORTS_FAV_ITEM_STATUS = 5446;

    /**
     * Variable to represent notifyAllSportsTeamAlerts in Alert class.
     */
    public static final int ALERT_NOTIFY_ALL_SPORTS_ALERTS_ENTRY = 5447;

    /**
     * Variable to represent getLeagueLogos in Alert class.
     */
    public static final int ALERT_LEAGUE_LOGOS = 5448;

    /**
     * Variable to represent getLeagueLogos in Alert class.
     */
    public static final int ALERT_GET_LEAGUE_LOGOS_ENTRY = 5449;

    /**
     * Variable to represent getSportTeamListLogo in Alert class.
     */
    public static final int ALERT_SPORTS_LIST_LEAGUE_LOGOS = 5450;

    /**
     * Variable to represent updateSportTeamAlert in Alert class.
     */
    public static final int ALERT_UPDATE_SPORTS_STATUS = 5451;

    /**
     * Variable to represent handleNeriticAppLink in Alert class.
     */
    public static final int ALERT_DIAL_PHONE_NUM = 5452;

    /**
     * Variable to represent notifyAllNotificationState in Alert class.
     */
    public static final int ALERT_NOTIFY_ALL_NOTIFICATION_STATUS = 5453;

    /**
     * Variable to represent setCurrentMessageEventVisible in Alert class.
     */
    public static final int ALERT_SET_CURRENT_MSSG_EVENT_STATUS = 5454;

    /**
     * Variable to represent emma display version in FwInitialization class.
     */
    public static final int SXM_OBJECT_CONVERTER_CONVERT_TO_CHANNEL_INFO_EMMA_DISPLAY_VERSION = 5455;

    /**
     * Variable to represent emma major version in FwInitialization class.
     */
    public static final int SXM_OBJECT_CONVERTER_CONVERT_TO_CHANNEL_INFO_EMMA_MAJOR_VERSION = 5456;

    /**
     * Variable to represent emma minor version in FwInitialization class.
     */
    public static final int SXM_OBJECT_CONVERTER_CONVERT_TO_CHANNEL_INFO_EMMA_MINOR_VERSION = 5457;

    /**
     * Variable to represent emma build number in FwInitialization class.
     */
    public static final int SXM_OBJECT_CONVERTER_CONVERT_TO_CHANNEL_INFO_EMMA_BUILD_NUMBER = 5458;

    /**
     * Variable to represent FTA period status.
     */
    public static final int USER_DATA_SERVICE_LISTENER_SERVICE_ON_UPDATE_FTA_PERIOD = 5459;

    /**
     * Variable to represent current playing number in Diag class.
     */
    public static final int DIAG_GET_CURRENT_PLAYING_CHANNEL_NUMBER = 5460;

    /**
     * Variable to represent category Data.
     */
    public static final int GET_CATEGORY_INFO_DATA = 5462;

    /**
     * Variable to store default preset store status.
     */
    public static final int SXM_DEFAULT_PRESET_STORE_STATUS = 5463;

    /**
     * Variable to store Live sports event update.
     */
    public static final int USER_DATA_SERVICE_LISTENER_LIVE_SPORTS_DATA_EVENT = 5464;

    /**
     * Variable to store Live sports event update notification.
     */
    public static final int SXM_NOTIFICATION_SEND_LIVE_SPORTS_UPDATE = 5465;

    /**
     * Variable to represent fw images get image function status.
     */
    public static final int FW_IMAGES_GET_IMAGE = 5466;

    /**
     * Variable to represent logo update event function status.
     */
    public static final int USER_DATA_SERVICE_LISTENER_SERVICE_LOGO_UPDATE = 5467;

    /**
     * Variable to store API status for selectRoutine() in Diag class.
     */
    public static final int DIAG_MPFA_SELECT_NO_RESPONSE = 5468;

    /**
     * Variable to store indication code for getSelectRoutineWithResult() in Diag class.
     */
    public static final int DIAG_MPFA_SELECT_ROUTINE_RESULT = 5469;

    /**
     * Variable to store indication code for startValidatePackage() in Diag class.
     */
    public static final int DIAG_MPFA_VALIDATE_NO_RESPONSE = 5470;

    /**
     * Variable to store indication code for getValidatePackageWithResult() in Diag class.
     */
    public static final int DIAG_MPFA_VALIDATE_ROUTINE_RESULT = 5471;

    /**
     * Variable to store onNotifyPellet entry in SiriusxmDiagNotifications class.
     */
    public static final int SIRIUSXM_DIAGNOSTIC_NOTIFY_PELLET_ENTRY = 5472;

    /**
     * Variable to store 50 byte pellet string in Diag class.
     */
    public static final int DIAG_PELLET_STRING = 5473;

    /**
     * Variable to represent default case log in handleMessage method in SiriusxmDiagHandler.
     */
    public static final int DIAG_HANDLER_HANDLE_MESSAGE = 5474;

    /**
     * Variable to represent default case log in handleMessage method in SiriusxmDiagHandler.
     */
    public static final int DIAG_HANDLER_HANDLE_MESSAGE_REMOTE_EXCEPTION = 5475;

    /**
     * Variable to represent default case log in handleMessage method in SiriusxmDiagHandler.
     */
    public static final int DIAG_HANDLER_HANDLE_MESSAGE_ILLEGAL_STATE_EXCEPTION = 5476;

    /**
     * Variable to represent default case log in handleMessage method in SiriusxmDiagHandler.
     */
    public static final int DIAG_HANDLER_HANDLE_MESSAGE_DEFAULT = 5477;

    /**
     * Variable to store beginBroadcastDiagnostics entry in SiriusxmServiceManager class.
     */
    public static final int DIAG_BEGIN_BROADCAST_ENTRY = 5478;

    /**
     * Variable to represent  log in finishBroadcastDiag method in SiriusxmServiceManager.
     */
    public static final int DIAG_MANAGER_END_BROADCAST_ENTRY = 5479;

    /**
     * Variable to represent  log in setServiceManager method in SiriusxmServiceManager.
     */
    public static final int SERVICE_MANAGER_GET_ENGMODE_CALL_BACK_LIST_ENTRY = 5480;

    /**
     * Variable to represent set uart input param.
     */
    public static final int SERVICE_MANAGER_SET_UART_CONNECTION = 5481;

    /**
     * Variable to represent set uart state.
     */
    public static final int SIRIUSXM_DIAGNOSTIC_NOTIFY_UART_CONNECTION = 5482;

    /**
     * Variable to represent  log in onNotifyIndicationCode method in SiriusxmDiagNotifications class.
     */
    public static final int SIRIUSXM_DIAGNOSTIC_NOTIFY_INDICATION_ENTRY = 5483;

    /**
     * Variable to represent tuneOnSwitchSource in Controls class.
     */
    public static final int CONTROLS_TUNE_FROM_START = 5484;

    /**
     * Variable to represent golden package restore exception in SiriusxmFactoryResetManager class.
     */
    public static final int SXM_FACTORY_RESET_MANAGER_RESTORE_GOLDENPACKAGE_EXCEPTION = 5490;

    /**
     * Variable to represent resetTimer in Diag class.
     */
    public static final int DIAG_RESET_HISTORIC_TIMER_ENTRY = 5485;

    /**
     * Variable to represent getSiriusXmHistoricalData in Diag class.
     */
    public static final int DIAG_GET_HISTORIC_DATA = 5486;

    /**
     * Variable to represent startSiriusXmHistoricalData in Diag class.
     */
    public static final int DIAG_START_HISTORIC_DATA_ENTRY = 5487;

    /**
     * Variable to represent tuneToChannel in Diag class.
     */
    public static final int DIAG_TUNE_TO_CHANNEL_STATUS = 5488;

    /**
     * Variable to represent tuneToChannel in Diag class.
     */
    public static final int DIAG_TUNE_TO_CHANNEL_API_STATUS = 5489;

    /**
     * Variable to represent baseline reset status in SiriusxmFactoryResetManager class.
     */
    public static final int SXM_FACTORY_RESET_MANAGER_BASELINE_RESET_STATUS = 5491;

    /**
     * Variable to represent baseline reset status in SiriusxmFactoryResetManager class.
     */
    public static final int SXM_FACTORY_RESET_MANAGER_DELETE_BASELINE_DIRECTORY_STATUS = 5492;

    /**
     * Variable to represent displayPellet in Diag class.
     */
    public static final int DIAG_DISPLAY_PELLET_ERROR = 5493;

    /**
     * Variable to represent getVectorIntPellet in Diag class.
     */
    public static final int DIAG_GET_VECTOR_ERROR = 5494;

    /**
     * Variable to represent counter value for historic data in Diag class.
     */
    public static final int DIAG_HISTORIC_COUNTER = 5495;

    /**
     * Variable to represent remaining timer for historic data in Diag class.
     */
    public static final int DIAG_HISTORIC_REMAINING_TIMER = 5496;

    /**
     * Variable to represent log in tunePreset method in PRESET class.
     */
    public static final int PRESET_GET_LIVE_CHANNEL_BY_SID_ENTRY = 5497;

    /**
     * Variable to represent tuneOnSwitchSource in Controls class.
     */
    public static final int CONTROLS_TUNE_ON_SOURCE_SWITCH = 5498;

    /**
     * Variable to represent siriusxm feature availability check in FeatureSetService.
     */
    public static final int SXM_FEATURE_AVAILABILITY = 5499;

    /**
     * Variable to represent FeatureSetService bind status.
     */
    public static final int SXM_FEATURE_SET_SERVICE_BIND_STATUS = 5500;

    /**
     * Variable to represent siriusxm feature availability status in FeatureSetService.
     */
    public static final int SXM_FEATURE_AVAILABILITY_STATUS = 5501;

    /**
     * Variable to represent tune request started event log.
     */
    public static final int TUNE_REQUEST_STARTED_EVENT_LOG = 5502;

    /**
     * Variable to represent RadioActive status.
     */
    public static final int SXM_ACCOUNT_GET_RADIO_ACTIVE_STATUS = 5503;

    /**
     * Variable to represent tune start status.
     */
    public static final int SXM_ACCOUNT_GET_TUNE_START_STATUS = 5504;

    /**
     * Variable to represent tune start status.
     */
    public static final int SXM_ACCOUNT_SET_TUNE_START_STATUS = 5505;

    /**
     * Variable to represent radio id.
     */
    public static final int SXM_ACCOUNT_GET_RADIO_ID = 5506;

    /**
     * Variable to represent contact phone number.
     */
    public static final int SXM_ACCOUNT_GET_CONTACT_PHONE_NO = 5507;

    /**
     * Variable to represent contact active user profile status.
     */
    public static final int SXM_ACCOUNT_ACTIVEUSER_PROFILE = 5508;

    /**
     * Variable to represent handleNeriticLink api status.
     */
    public static final int SXM_NERIC_LINK_API_STATUS = 5509;

    /**
     * Variable to represent AsyncResultForSportsTeam api status.
     */
    public static final int SXM_ASYNC_RESULT_SPORTS_TEAM_API_STATUS = 5510;

    /**
     * Variable to represent getSportsTeam api status.
     */
    public static final int ALERT_NOTIFY_ALL_SPORTS_ALERTS_GET_SPORTS_TEAM = 5511;

    /**
     * Variable to represent getSportTeamAlertLogoForList api status.
     */
    public static final int SXM_GET_SPORTS_TEAM_ALERT_LOGO_FOR_LIST_STATUS = 5512;

    /**
     * Variable to represent checkAndNotifySportsTeamAlertList status.
     */
    public static final int SXM_NOTIFY_SPORTS_TEAM_ALERT_LIST = 5513;

    /**
     * Variable to represent getFilteredChannelList.
     */
    public static final int SXM_GET_FILTERED_CHANNEL_LIST = 5514;

    /**
     * Variable to represent canAddSuperCategory status.
     */
    public static final int SXM_CAN_ADD_SUPER_CATEGORY = 5515;

    /**
     * Variable to represent canAddCategory status.
     */
    public static final int SXM_CAN_ADD_CATEGORY = 5516;

    /**
     * Variable to represent getCategoryChannelList status.
     */
    public static final int SXM_GET_CATEGORY_CHANNEL_LIST_STATUS = 5517;

    /**
     * Variable to represent getSportsEventState.
     */
    public static final int SXM_GET_SPORTS_EVENT_STATE = 5518;

    /**
     * Variable to represent getSportTeamInfo api status.
     */
    public static final int SXM_GET_SPORTS_TEAM_INFO_API_STATUS = 5519;

    /**
     * Variable to represent clearDirectory status.
     */
    public static final int SXM_FWIMAGE_CLEAR_DIRECTORY = 5520;

    /**
     * Variable to represent deleteFile status.
     */
    public static final int SXM_FWIMAGE_DELETE_DIRECTORY = 5521;

    /**
     * Variable to represent logoUpdateEvent status.
     */
    public static final int SXM_FWIMAGE_LOGO_UPDATE_EVENT = 5522;

    /**
     * Variable to represent getSportsTeamLogo status.
     */
    public static final int SXM_FWIMAGE_GET_SPORTS_TEAM_LOGO = 5523;

    /**
     * Variable to represent handleAudioAvailabilityEvent status.
     */
    public static final int SXM_AUDIO_AVAILABLITY_EVENT_STATUS = 5524;

    /**
     * Variable to represent handleEvent status.
     */
    public static final int SXM_AUDIO_PLAYER_SERVICE_LISTNER_HANDLE_EVENT = 5525;

    /**
     * Variable to represent parseDirectTuneMetaData.
     */
    public static final int SXM_AUDIO_PLAYER_SERVICE_LISTNER_PARSE_METADATA = 5526;

    /**
     * Variable to represent handleAntennaEvent.
     */
    public static final int SXM_AUDIO_PLAYER_SERVICE_LISTNER_HANDLE_ANTENNA_EVENT = 5527;

    /**
     * Variable to represent preset get away team info.
     */
    public static final int PRESET_GET_AWAY_TEAM_INFO = 5528;

    /**
     * Variable to represent sports channel.
     */
    public static final int PRESET_GET_SPORTS_CHANNEL = 5529;

    /**
     * Variable to represent team type.
     */
    public static final int PRESET_GET_TEAM_TYPE = 5530;

    /**
     * Variable to represent sports event callback.
     */
    public static final int PRESET_NOTIFY_SPORTS_EVENT_CALLBACK = 5531;

    /**
     * Variable to represent tuned channel info.
     */
    public static final int TUNED_CHANNEL_INFO = 5532;

    /**
     * Variable to represent Preset get home team info method.
     */
    public static final int PRESET_GET_HOME_TEAM_INFO = 5533;

    /**
     * Variable to represent fw listener state.
     */
    public static final int FW_INITIALIZATION_LISTENER_STATE = 5534;

    /**
     * Variable to represent uart status.
     */
    public static final int FW_INITIALIZATION_SEND_UART_STATUS = 5535;

    /**
     * Variable to represent fw listeners status.
     */
    public static final int FW_INITIALIZATION_LISTENERS = 5536;

    /**
     * Variable to represent sat subscription event.
     */
    public static final int USER_DATA_SERVICE_LISTENER_SAT_SUB_UPDATE = 5537;

    /**
     * Variable to represent user message event.
     */
    public static final int USER_DATA_SERVICE_LISTENER_USER_MESSAGE = 5538;

    /**
     * Variable to present the logs in queue manager class.
     */
    public static final int QUEUE_MANAGER = 5539;

    /**
     * Variable to present the logs in queue class.
     */
    public static final int QUEUE = 5540;

    /**
     * Variable to present preset set sports channel.
     */
    public static final int SET_PRESET_SPORTS_CHANNEL = 5541;

    /**
     * Variable to represent SXM tuner power control request command in SiriusxmCpuComManager.class.
     */
    public static final int SXM_CPUCOM_POWERREQCMD = 5542;

    /**
     * Variable to represent SXM tuner power control reply command in SiriusxmCpuComManager.class.
     */
    public static final int SXM_CPUCOM_RECEIVECMD = 5543;

    /**
     * Variable to represent device manger profile change device id.
     */
    public static final int DEVICE_MANAGER_PROFILE_CHANGE_DEVICE_ID = 5544;

    /**
     * Variable to represent device manger profile change profile type.
     */
    public static final int DEVICE_MANAGER_PROFILE_CHANGE_PROFILE_TYPE = 5545;

    /**
     * Variable to represent device manger profile change profile status.
     */
    public static final int DEVICE_MANAGER_PROFILE_CHANGE_PROFILE_STATUS = 5546;

    /**
     * Variable to represent device manger profile change profile status connected.
     */
    public static final int DEVICE_MANAGER_PROFILE_CHANGE_PROFILE_STATUS_CONNECTED = 5547;

    /**
     * Variable to represent device manger profile change profile status another device available.
     */
    public static final int PROFILE_CHANGE_PROFILE_STATUS_DISCONNECTED_ANOTHER_DEVICE_AVAILABLE = 5548;

    /**
     * Variable to represent device manger profile change profile status disconnected.
     */
    public static final int PROFILE_CHANGE_PROFILE_STATUS_DISCONNECTED = 5549;

    /**
     * Variable to represent device manger profile change profile status hfp not available.
     */
    public static final int PROFILE_CHANGE_PROFILE_STATUS_HFP_NOT_AVAILABLE = 5550;

    /**
     * Variable to represent device manger profile change device manager null.
     */
    public static final int PROFILE_CHANGE_DEVICE_MANGER_SERVICE_NULL = 5551;

    /**
     * Variable to represent FeatureSetService rebind.
     */
    public static final int SXM_FEATURE_SET_SERVICE_REBIND = 5552;

    /**
     * Variable to represent Vehicle config manager connected.
     */
    public static final int VEHICLE_CONFIG_MANAGER_CONNECTED = 5555;

    /**
     * Variable to represent Vehicle config manager connection failed.
     */
    public static final int VEHICLE_CONFIG_MANAGER_CONNECTION_FAILED = 5556;

    /**
     * Variable to represent Vehicle config manager connected successfully.
     */
    public static final int VEHICLE_CONFIG_MANAGER_CONNECTION_SUCCESS = 5557;

    /**
     * Variable to represent reboot broadcast on receive method.
     */
    public static final int FW_REBOOT_BROADCAST_ON_RECEIVE = 5558;

    /**
     * Variable to represent reboot broadcast on receive ESM Service.
     */
    public static final int FW_REBOOT_BROADCAST_ON_RECEIVE_ESM_SERVICE = 5559;

    /**
     * Variable to represent reboot broadcast on receive Vehicle config reader service.
     */
    public static final int FW_REBOOT_BROADCAST_ON_RECEIVE_VEHICLE_CONFIG_READER_SERVICE = 5560;

    /**
     * Variable to represent reboot broadcast on receive Audio mode manager.
     */
    public static final int FW_REBOOT_BROADCAST_ON_RECEIVE_AUDIO_MODE_MANAGER = 5561;

    /**
     * Variable to represent reboot broadcast on receive External input key service.
     */
    public static final int FW_REBOOT_BROADCAST_ON_RECEIVE_EXTERNAL_INPUT_KEY_SERVICE = 5562;

    /**
     * Variable to represent FeatureSetService rebind.
     */
    public static final int SXM_FACTORY_RESET_MANAGER_DELETE_IVSM_FILE_STATUS = 5565;

    /**
     * Variable to represent the system state.
     */
    public static final int SXM_ISM_INFO_STATE = 5566;

    /**
     * Variable to represent broadcast count SiriusxmDiagnosticHandler class.
     */
    public static final int DIAG_HANDLER_BROADCASTCOUNT = 5567;

    /**
     * Variable to represent indication code SiriusxmDiagnosticHandler class.
     */
    public static final int DIAG_HANDLER_INDICATIONCODE = 5568;

    /**
     * Variable to represent pellet count SiriusxmDiagnosticHandler class.
     */
    public static final int DIAG_HANDLER_PELLET = 5569;

    /**
     * Variable to represent register callback SiriusxmServiceManager class.
     */
    public static final int DIAG_REGISTER_CALLBACK_ENTRY = 5570;

    /**
     * Variable to represent sxm ipc manager service connect.
     */
    public static final int SXM_SERVICE_ON_SERVICE_CONNECTED_IPC_SXM_SRV_MNG = 5571;

    /**
     * Variable to represent sxm ipc manager service disconnect.
     */
    public static final int SXM_SERVICE_ON_SERVICE_DISCONNECTED_IPC_SXM_SRV_MNG = 5572;

    /**
     * Variable to represent sxm ipc manager get instance.
     */
    public static final int SXM_SERVICE_GET_INSTANCE_IPC_SXM_SRV_MNG = 5573;

    /**
     * Variable to represent sxm ipc manager binding success.
     */
    public static final int IPC_SXM_SRV_MNGR_SERVICE_BINDING_SUCCESS = 5574;

    /**
     * Variable to represent sxm ipc manager binding failed.
     */
    public static final int IPC_SXM_SRV_MNGR_SERVICE_BINDING_FAILED = 5575;

    /**
     * Variable to represent sxm ipc manager info code.
     */
    public static final int IPC_SXM_SRV_MNGR_IPC_VALUES_INFO_CODE = 5576;

    /**
     * Variable to represent sxm ipc manager variable one.
     */
    public static final int IPC_SXM_SRV_MNGR_IPC_VALUES = 5577;

    /**
     * Variable to represent register callback SiriusxmServiceManager class.
     */
    public static final int ENGMODE_REGISTER_CALLBACK_ENTRY = 5578;

    /**
     * Variable to represent unregister callback SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_REMOVE_ENGMODE_CALL_BACK = 5579;

    /**
     * Variable to represent antenna status info Diag class.
     */
    public static final int DIAG_ANTENNASTATUS_INFO = 5580;

    /**
     * Variable to represent signal quality info Diag class.
     */
    public static final int DIAG_SIGNAL_QUALITY_INFO = 5581;

    /**
     * Variable to represent signal quality info Diag class.
     */
    public static final int DIAG_SIGNAL_ENSLOCK = 5582;

    /**
     * Variable to represent signal quality info Diag class.
     */
    public static final int DIAG_SIGNAL_BER_INFO = 5583;

    /**
     * Variable to represent signal quality info Diag class.
     */
    public static final int DIAG_SIGNAL_CN_INFO = 5584;

    /**
     * Variable to represent signal quality info Diag class.
     */
    public static final int DIAG_SIGNAL_RS_INFO = 5585;

    /**
     * Variable to represent signal overlay quality info Diag class.
     */
    public static final int DIAG_SIGNAL_RECEIVERSTATE = 5586;

    /**
     * Variable to represent signal overlay quality info Diag class.
     */
    public static final int DIAG_SIGNAL_OBER_INFO = 5587;

    /**
     * Variable to represent signal overlay quality info Diag class.
     */
    public static final int DIAG_SIGNAL_TURBO_INFO = 5588;

    /**
     * Variable to represent module info Diag class.
     */
    public static final int DIAG_SIGNAL_MODULE_INFO = 5589;

    /**
     * Variable to represent module info Diag class.
     */
    public static final int DIAG_SIGNAL_MODULE_CAPABILITY_INFO = 5590;

    /**
     * Variable to represent subscription info Diag class.
     */
    public static final int DIAG_SUBSCRIPTION_INFO = 5591;

    /**
     * Variable to represent subscription info Diag class.
     */
    public static final int DIAG_SUBSCRIPTION_REASON_INFO = 5592;

    /**
     * Variable to represent tune to next channel info Diag class.
     */
    public static final int DIAG_TUNE_TO_NEXT_CHANNEL_DIRECTION = 5593;

    /**
     * Variable to represent tune to next channel info Diag class.
     */
    public static final int DIAG_TUNE_TO_NEXT_CHANNEL_NUMBER = 5594;

    /**
     * Variable to represent tune to next channel info Diag class.
     */
    public static final int DIAG_TUNE_TO_NEXT_CHANNEL_TUNEFAIL = 5595;

    /**
     * Variable to represent tune to next channel info Diag class.
     */
    public static final int DIAG_TUNE_TO_NEXT_CHANNEL_NULL = 5596;

    /**
     * Variable to represent tune to next channel info Diag class.
     */
    public static final int DIAG_TUNE_TO_NEXT_CHANNEL_STATUS = 5597;

    /**
     * Variable to represent getSelectRoutineWithResult info Diag class.
     */
    public static final int DIAG_MPFA_SELECT_WITH_RESPONSE = 5598;

    /**
     * Variable to represent getValidatePackageWithResult info Diag class.
     */
    public static final int DIAG_MPFA_VALIDATE_WITH_RESPONSE = 5599;

    /**
     * Variable to represent getPackageIndicationValidate info Diag class.
     */
    public static final int DIAG_MPFA_PACKAGE_INDICATION_VALIDATE_STATUS = 5600;

    /**
     * Variable to represent startSiriusXmHistoricalData info Diag class.
     */
    public static final int DIAG_HISTORIC_TIMER_VALUE = 5601;

    /**
     * Variable to represent startSiriusXmHistoricalData info Diag class.
     */
    public static final int DIAG_HISTORIC_TIMER_RESET = 5602;

    /**
     * Variable to represent stopTimer info Diag class.
     */
    public static final int DIAG_HISTORIC_TIMER_STOP = 5603;

    /**
     * Variable to represent engmode info Diag class.
     */
    public static final int DIAG_ENG_MODE_SIGNAL_INFO = 5604;

    /**
     * Variable to represent engmode info Diag class.
     */
    public static final int DIAG_ENG_MODE_ENS_INFO = 5605;

    /**
     * Variable to represent engmode info Diag class.
     */
    public static final int DIAG_ENG_MODE_BER_INFO = 5606;

    /**
     * Variable to represent engmode info Diag class.
     */
    public static final int DIAG_ENG_MODE_CN_INFO = 5607;

    /**
     * Variable to represent engmode info Diag class.
     */
    public static final int DIAG_ENG_MODE_RS_INFO = 5608;

    /**
     * Variable to represent engmode info Diag class.
     */
    public static final int DIAG_ENG_MODE_OBER_INFO = 5609;

    /**
     * Variable to represent engmode info Diag class.
     */
    public static final int DIAG_ENG_MODE_TURBO_INFO = 5610;

    /**
     * Variable to represent engmode info Diag class.
     */
    public static final int DIAG_REMOVE_CALLBACKS = 5611;

    /**
     * Variable to represent engmode info Diag class.
     */
    public static final int DIAG_SAVE_CHANNEL_DATA = 5612;

    /**
     * Variable to represent factory reset manager directory source path.
     */
    public static final int SXM_FACTORY_RESET_MANAGER_DIRECTORY_SRC_PATH = 5613;

    /**
     * Variable to represent factory reset manager directory destination path.
     */
    public static final int SXM_FACTORY_RESET_MANAGER_DIRECTORY_DES_PATH = 5614;

    /**
     * Variable to represent factory reset manager reset IVSM entry.
     */
    public static final int SXM_FACTORY_RESET_MANAGER_RESET_IVSM_ENTRY = 5615;

    /**
     * Variable to represent factory reset manager delete IVSM file path.
     */
    public static final int SXM_FACTORY_RESET_MANAGER_DELETE_IVSM_FILE_PATH = 5616;

    /**
     * Variable to represent engmode stop engine mode callback status.
     */
    public static final int ENGMODE_MANAGER_STOP_MODE_STATUS = 5617;

    /**
     * Variable to represent account change.
     */
    public static final int ACCOUNT_PROFILE_CHANGED = 5618;

    /**
     * Variable to represent account change.
     */
    public static final int SXM_FAC_RESET_MNGR_BASELINE_RESET_FILE_EXCHANGE = 5619;

    /**
     * Variable to represent account active profile.
     */
    public static final int SXM_ACCOUNT_GET_ACTIVE_PROFILE = 5620;

    /**
     * Variable to represent account profile list.
     */
    public static final int SXM_ACCOUNT_GET_PROFILE_LIST = 5621;

    /**
     * Variable to represent account profile add.
     */
    public static final int SXM_ACCOUNT_ADD_PROFILE = 5622;

    /**
     * Variable to represent getSupportWebAddress.
     */
    public static final int SXM_ACCOUNT_WEB_ADDRESS = 5623;

    /**
     * Variable to represent resetSettingsOnReset.
     */
    public static final int SXM_ACCOUNT_RESET_SETTING = 5624;

    /**
     * Variable to represent deleteAllProfile.
     */
    public static final int SXM_ACCOUNT_DELETE_ALL = 5625;

    /**
     * Variable to represent deleteLastProfile.
     */
    public static final int SXM_ACCOUNT_DELETE_LAST = 5626;

    /**
     * Variable to represent deleteProfile.
     */
    public static final int SXM_ACCOUNT_DELETE_PROFILE = 5627;

    /**
     * Variable to represent createDefaultProfile.
     */
    public static final int SXM_ACCOUNT_CREATE_DEFAULT_PROFILE = 5628;

    /**
     * Variable to represent findProfileWithUserName.
     */
    public static final int SXM_ACCOUNT_FIND_PROFILE_WITH_USERNAME = 5629;

    /**
     * Variable to represent audio manager mute state SiriusxmAudioManager class.
     */
    public static final int SIRIUS_AUDIO_MNGR_REQUEST_MUTE_STATE = 5630;

    /**
     * Variable to represent audio manager change mute state SiriusxmAudioManager class.
     */
    public static final int SIRIUS_AUDIO_MNGR_CHANGE_MUTE_STATE = 5631;

    /**
     * Variable to represent audio manager disable volume change SiriusxmAudioManager class.
     */
    public static final int SXM_DISABLE_VOL_CHANGE_SUCCESS = 5632;

    /**
     * Variable to represent engineering mode radio details Diag class.
     */
    public static final int DIAG_ENG_MODE_RADIO_DETAILS = 5633;

    /**
     * Variable to represent engineering mode capability details Diag class.
     */
    public static final int DIAG_ENG_MODE_CAPABILITY_INFO = 5634;

    /**
     * Variable to represent onKeyCB in ExternalInputKeyEventListener class.
     */
    public static final int SXM_EXTERNAL_ONKEY_CB = 5635;

    /**
     * Variable to represent unMute in ExternalInputKeyServiceManager class.
     */
    public static final int SXM_UNMUTE_SUCCESS = 5636;

    /**
     * Variable to represent seek down in ExternalInputKeyServiceManager class.
     */
    public static final int SXM_EXTERNAL_SEEKDOWN_PRESSED = 5637;

    /**
     * Variable to represent call status in ExternalInputKeyEventListener class.
     */
    public static final int SXM_EXTERNAL_CALL_STATUS = 5638;

    /**
     * Variable to represent seek up in ExternalInputKeyServiceManager class.
     */
    public static final int SXM_EXTERNAL_SEEKUP_PRESSED = 5639;

    /**
     * Variable to represent tune right in ExternalInputKeyServiceManager class.
     */
    public static final int SXM_EXTERNALTUNERIGHT_PRESSED = 5640;

    /**
     * Variable to represent tune left in ExternalInputKeyServiceManager class.
     */
    public static final int SXM_EXTERNAL_TUNELEFT_PRESSED = 5641;

    /**
     * Variable to represent preset advance in ExternalInputKeyServiceManager class.
     */
    public static final int SXM_EXTERNAL_PRESET_ADVANCE_PRESSED = 5642;

    /**
     * Variable to represent IPC right in ExternalInputKeyServiceManager class.
     */
    public static final int SXM_EXTERNAL_RIGHT_PRESSED = 5643;

    /**
     * Variable to represent IPC left in ExternalInputKeyServiceManager class.
     */
    public static final int SXM_EXTERNAL_LEFT_PRESSED = 5644;

    /**
     * Variable to represent IPC next preset item in ExternalInputKeyServiceManager class.
     */
    public static final int SXM_EXTERNAL_NEXT_PRESET = 5645;

    /**
     * Variable to represent IPC previous preset item in ExternalInputKeyServiceManager class.
     */
    public static final int SXM_EXTERNAL_PREV_PRESET = 5646;

    /**
     * Variable to represent IPC broadcast count in ExternalInputKeyServiceHandler class.
     */
    public static final int SXM_EXTERNAL_BROADCAST_COUNT = 5647;

    /**
     * Variable to represent the number to be deleted from preset item.
     */
    public static final int SXM_CHANNEL_NUM_TO_REMOVE_FROM_SMART_FAVORITES = 5670;

    /**
     * Variable to represent item removed from favorites success status.
     */
    public static final int SXM_SMART_FAVORITES_REMOVAL_SUCCESS = 5671;

    /**
     * Variable to represent the entry of remove favorite iem.
     */
    public static final int SXM_REMOVE_FAVORITE_ENTRY = 5672;

    /**
     * Variable to represent remove favorite from deletePreset.
     */
    public static final int SXM_CHANNEL_NUM_TO_REMOVE_IN_DELETE_PRESET = 5673;

    /**
     * Variable to represent counter value of item in preset item.
     */
    public static final int SXM_CHANNEL_COUNT_PRESNT_IN_PRESET = 5674;

    /**
     * Variable to represent live channel number in preset item.
     */
    public static final int SXM_CHANNEL_NUMBER_IN_PRESET = 5675;

    /**
     * Variable to represent live preset list size .
     */
    public static final int SXM_PRESET_LIST_SIZE = 5676;

    /**
     * Variable to represent favorite list size.
     */
    public static final int SXM_SMART_FAVORITES_LIST_SIZE = 5677;

    /**
     * Variable to represent favorite channel number.
     */
    public static final int SXM_SMART_FAVORITE_CHANNEL_NUMBER = 5678;

    /**
     * Variable to represent SXM tuner power control send command in SiriusxmCpuComManager.class.
     */
    public static final int SXM_CPUCOM_SENDCMD = 5679;

    /**
     * Variable to represent antenna state in SiriusxmCpuComManager.class.
     */
    public static final int SXM_CPUCOM_STATUSCONV = 5680;

    /**
     * Variable to represent SXM tuner control start timer in SiriusxmCpuComManager.class.
     */
    public static final int SXM_CPUCOM_START_TIMER = 5681;

    /**
     * Variable to represent SXM tuner control stop timer in SiriusxmCpuComManager.class.
     */
    public static final int SXM_CPUCOM_STOP_TIMER = 5682;

    /**
     * Variable to represent unexpected antenna state in SiriusxmCpuComManager.class.
     */
    public static final int SXM_CPUCOM_ANTENNA_STATE = 5683;

    /**
     * Variable to represent phone manager bind service in PhoneManager.class.
     */
    public static final int SXM_PHONE_MNGR_BIND_SERVICE = 5684;

    /**
     * Variable to represent service connected in PhoneManager.class.
     */
    public static final int SXM_PHONE_MNGR_SRV_CONNECTED = 5685;

    /**
     * Variable to represent service disconnected in PhoneManager.class.
     */
    public static final int SXM_PHONE_MNGR_SRV_DISCONNECTED = 5686;

    /**
     * Variable to represent active call available in PhoneManager.class.
     */
    public static final int SXM_PHONE_MNGR_ACTIVE_CALL_AVAILABLE = 5687;

    /**
     * Variable to represent dial in PhoneManager.class.
     */
    public static final int SXM_PHONE_MNGR_DIAL = 5688;

    /**
     * Variable to represent call data in PhoneManager.class.
     */
    public static final int SXM_PHONE_MNGR_CALL_STATUS_CHANGE = 5689;

    /**
     * Variable to represent call duration in PhoneManager.class.
     */
    public static final int SXM_PHONE_MNGR_CALL_DURATION = 5690;

    /**
     * Variable to represent phone mute status in PhoneManager.class.
     */
    public static final int SXM_PHONE_MNGR_MUTE_STATUS = 5691;

    /**
     * Variable to represent external input long key press notifications in ExternalInputKeyEventListener class.
     */
    public static final int EXTERNAL_INPUT_KEY_EVENT_LISTENER_KEY_LONG_PRESS = 5692;

    /**
     * Variable to represent handle message in ExternalInputKeyServiceHandler class.
     */
    public static final int EXTERNAL_INPUT_KEY_SRV_HANDLER_PRESET_HANDLE_MESSAGE = 5693;

    /**
     * Variable to represent extended service connected in ExternalInputKeyServiceManager class.
     */
    public static final int EXTERNAL_INPUT_KEY_SRV_MNGR_SRV_CONNECTED = 5694;

    /**
     * Variable to represent extended service disconnected in ExternalInputKeyServiceManager class.
     */
    public static final int EXTERNAL_INPUT_KEY_SRV_MNGR_SRV_DISCONNECTED = 5695;

    /**
     * Variable to represent seek up pressed in ExternalInputKeyServiceManager class.
     */
    public static final int EXTERNAL_INPUT_KEY_SRV_MNGR_SEEK_UP_PRESSED = 5696;

    /**
     * Variable to represent seek down pressed in ExternalInputKeyServiceManager class.
     */
    public static final int EXTERNAL_INPUT_KEY_SRV_MNGR_SEEK_DOWN_PRESSED = 5697;

    /**
     * Variable to represent tune knob scrolled right in ExternalInputKeyServiceManager class.
     */
    public static final int EXTERNAL_INPUT_KEY_SRV_MNGR_TUNE_KNOB_SCROLL_RIGHT = 5698;

    /**
     * Variable to represent tune knob scrolled left in ExternalInputKeyServiceManager class.
     */
    public static final int EXTERNAL_INPUT_KEY_SRV_MNGR_TUNE_KNOB_SCROLL_LEFT = 5699;

    /**
     * Variable to represent preset list empty in ExternalInputKeyServiceManager class.
     */
    public static final int EXTERNAL_INPUT_KEY_SRV_MNGR_PRESET_LIST_EMPTY = 5700;

    /**
     * Variable to represent preset item in ExternalInputKeyServiceManager class.
     */
    public static final int EXTERNAL_INPUT_KEY_SRV_MNGR_PRESET_ITEM = 5701;

    /**
     * Variable to represent store preset in PresetManager class.
     */
    public static final int PRESET_MANAGER_STORE_PRESET = 5702;

    /**
     * Variable to represent delete preset in PresetManager class.
     */
    public static final int PRESET_MANAGER_DELETE_PRESET = 5703;

    /**
     * Variable to represent channel list size in ChannelListDownloadTask class.
     */
    public static final int CHANNEL_LIST_DOWNLOAD_TASK_SIZE = 5704;

    /**
     * Variable to represent get pellet size in Diag class.
     */
    public static final int DIAG_GET_PELLET_SIZE = 5705;

    /**
     * Variable to represent get pellet failed in Diag class.
     */
    public static final int DIAG_GET_PELLET_FAILED = 5706;

    /**
     * Variable to represent indication code in Diag class.
     */
    public static final int DIAG_GET_INDICATION_CODE = 5707;

    /**
     * Variable to represent diag null in EngineeringModeManager class.
     */
    public static final int ENGMODE_MANAGER_DIAG_NULL = 5708;

    /**
     * Variable to represent unmute audio in ExternalInputKeyEventListener class.
     */
    public static final int EXTERNAL_INPUT_KEY_EVENT_LISTENER_UNMUTE_AUDIO = 5709;

    /**
     * Variable to represent firmware update emma not ready.
     */
    public static final int FW_UP_REQUEST_EMMA_NOT_READY = 5710;

    /**
     * Variable to represent firmware update register listener.
     */
    public static final int FW_UP_REQUEST_REG_LISTENER = 5711;

    /**
     * Variable to represent firmware update unregister listener.
     */
    public static final int FW_UP_REQUEST_UN_REG_LISTENER = 5712;

    /**
     * Variable to represent firmware update file path.
     */
    public static final int FW_UP_REQUEST_PATH = 5713;

    /**
     * Variable to represent firmware update not expected case.
     */
    public static final int FW_UP_REQUEST_NOT_EXPECTED = 5714;

    /**
     * Variable to represent firmware update has multiple api calls all result logged under this id.
     */
    public static final int FW_UP_REQUEST_API_CALL_RESULT = 5715;

    /**
     * Variable to represent firmware update information logged under this id.
     */
    public static final int FW_UP_REQUEST_INFO = 5716;

    /**
     * Variable to represent SMCU lsitener informations are logged under this id.
     */
    public static final int SMCU_LISTENER_INFO = 5717;

    /**
     * Variable to represent smcu firmware update progress are logged under this id.
     */
    public static final int SMCU_LISTENER_PROGRESS = 5718;

    /**
     * Variable to represent SMCU listener status are logged under this id.
     */
    public static final int SMCU_LISTENER_STATUS = 5719;

    /**
     * Variable to represent firmware update handler.
     */
    public static final int FW_UP_HANDLER = 5720;

    /**
     * Variable to represent service manager firmware update logs.
     */
    public static final int SERVICE_MANAGER_GET_FW_UP = 5721;

    /**
     * Variable to represent service manager firmware update logs.
     */
    public static final int FW_UP_CONSTRUCTOR = 5722;

    /**
     * Variable to represent source in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_CHANGE_SOURCE = 5723;

    /**
     * Variable to represent hardkey registered in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_HARDKEY_REGISTERED = 5724;

    /**
     * Variable to represent hardkey not registered in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_HARDKEY_NOT_REGISTERED = 5725;

    /**
     * Variable to represent audio state in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_SET_AUDIO_STATE = 5726;

    /**
     * Variable to represent antenna state in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_ANTENNA_STATE = 5727;

    /**
     * Variable to represent market type in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_MARKET_TYPE = 5728;

    /**
     * Variable to represent channel to be tuned for diag in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_TUNE_CHANNEL_DIAG = 5729;

    /**
     * Variable to represent add sports team alert in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_ADD_SPORTS_TEAM_ALERT = 5730;

    /**
     * Variable to represent remove sports team alert in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_REMOVE_SPORTS_TEAM_ALERT = 5731;

    /**
     * Variable to represent toggle sports team alert in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_TOGGLE_SPORTS_TEAM_ALERT = 5732;

    /**
     * Variable to represent store preset in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_STORE_PRESET = 5733;

    /**
     * Variable to represent store preset in EMMA in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_STORE_PRESET_IN_EMMA = 5734;

    /**
     * Variable to represent delete preset in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_DELETE_PRESET = 5735;

    /**
     * Variable to represent delete preset in EMMA in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_DELETE_PRESET_IN_EMMA = 5736;

    /**
     * Variable to represent get Siriusxm preset in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_GET_SIRIUSXM_PRESET = 5737;

    /**
     * Variable to represent engineering mode Emma version details Diag class.
     */
    public static final int DIAG_ENG_MODE_EMMA_VERSION = 5744;

    /**
     * Variable to represent engineering mode Emma version details Diag class.
     */
    public static final int ENGMODE_MANAGER_EMMA_VERSION = 5745;

    /**
     * Variable to represent engineering mode Emma version details SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_ENG_MODE_EMMA_VESION = 5746;

    /**
     * Variable to represent live channel number.
     */
    public static final int CONTROLS_GET_LIVE_CHANNEL_NUMBER = 5747;

    /**
     * Variable to represent live channel details.
     */
    public static final int CONTROLS_GET_LIVE_CHANNEL_DETAILS = 5748;

    /**
     * Variable to represent get siriusxm channel name
     */
    public static final int SXM_OBJECT_CONVERTER_GET_CHANNEL_NAME = 5749;

    /**
     * Variable to represent get siriusxm channel number
     */
    public static final int SXM_OBJECT_CONVERTER_GET_CHANNEL_NUMBER = 5750;

    /**
     * Variable to represent get siriusxm channel banner
     */
    public static final int SXM_OBJECT_CONVERTER_GET_CHANNEL_BANNER = 5751;

    /**
     * Variable to represent get siriusxm for you channel name
     */
    public static final int SXM_OBJECT_CONVERTER_GET_FOR_YOU_CHANNEL_NAME = 5752;

    /**
     * Variable to represent get siriusxm channel banner
     */
    public static final int SXM_OBJECT_CONVERTER_GET_FOR_YOU_CHANNEL_NUMBER = 5753;

    /**
     * Variable to represent get sport banner list event.
     */
    public static final int BANNER_GET_LIVE_SPORTS_CHANNEL_LIST = 5754;

    /**
     * Variable to represent get sport banner list SportsEvent count.
     */
    public static final int BANNER_GET_LIVE_SPORTS_CHANNEL = 5755;

    /**
     * Variable to represent sport banner each event.
     */
    public static final int BANNER_GET_LIVE_SPORTS_CHANNEL_PROCESS = 5756;

    /**
     * Variable to represent sport banner list details.
     */
    public static final int BANNER_GET_LIVE_SPORTS_CHANNEL_DETAIL = 5757;

    /**
     * Variable to represent instance of Diag class.
     */
    public static final int DIAG_CLASS_INSTANCE = 5758;

    /**
     * Variable to represent live channel is null.
     */
    public static final int CONTROLS_RECURSIVE_TUNE_LIVE_CHANNEL_IS_NULL = 5759;

    /**
     * Variable to represent now play channel is null.
     */
    public static final int CONTROLS_NOW_PLAY_CHANNEL_IS_NULL = 5760;

    /**
     * Variable to represent tune channel failed.
     */
    public static final int CONTROLS_RECURSIVE_TUNE_CHANNEL_FAILED = 5761;

    /**
     * Variable to represent tune channel API status.
     */
    public static final int CONTROLS_NOW_PLAY_CHANNEL_API_STATUS = 5762;

    /**
     * Variable to represent smcu firmware update progress are logged under this id.
     */
    public static final int FW_UP_NOTIFY_PROGRESS = 5763;

    /**
     * Variable to represent SMCU listener status are logged under this id.
     */
    public static final int FW_UP_NOTIFY_STATUS = 5764;

    /**
     * Variable to represent api neritic link channel number.
     */
    public static final int API_NERITIC_LINK = 5765;

    /**
     * Variable to represent api neritic link channel details.
     */
    public static final int API_NERITIC_LINK_DATA = 5766;

    /**
     * Variable to represent Audio recovery state.
     */
    public static final int AUDIO_PLAYER_SERVICE_LISTENER_AUDIO_RECOVERY_STATE = 5767;

    /**
     * Variable to represent play head control log.
     */
    public static final int AUDIO_PLAYER_SERVICE_LISTENER_UPDATE_PLAY_HEAD_CONTROL = 5768;

    /**
     * Variable to store Siriusxmbase Information.
     */
    public static final int SXM_NOW_PLAY_BASE_INFO = 5769;

    /**
     * Variable to represent sports pxp category league logo.
     */
    public static final int ALERT_LEAGUE_LOGOS_PXP = 5770;

    /**
     * Variable to represent sports pxp category logo.
     */
    public static final int GET_CATEGORY_PXP_LOGO = 5771;

    //SatSystemServiceListener

    /**
     * Variable to represent log in onServiceStateUpdate method.
     */
    public static final int SAT_SYSTEM_SERVICE_LISTENER_SERVICE_UPDATED = 5778;

    /**
     * Variable to represent log for onUpdate method.
     */
    public static final int SAT_SYSTEM_SERVICE_LISTENER_SERVICE_ON_UPDATE = 5779;

    /**
     * Variable to represent Error in registerListener.
     */
    public static final int SAT_SYSTEM_SERVICE_LISTENER_SERVICE_REGISTER_LISTENER = 5780;

    /**
     * Variable to represent Error in registerListener.
     */
    public static final int SAT_SYSTEM_SERVICE_LISTENER_SERVICE_REMOVE_LISTENER = 5781;

    /**
     * Variable to represent ivsm audio play complete event.
     */
    public static final int SAT_SYSTEM_SERVICE_LISTENER_HANDLE_IVSM_AUDIO_PLAY_COMPLETE_EVENT = 5782;

    /**
     * Variable to represent sxm notification ivsm audio play complete event.
     */
    public static final int SXM_NOTIFICATION_IVSM_AUDIO_PLAY_COMPLETE_EVENT = 5783;

    /**
     * Variable to represent keep current operation logs.
     */
    public static final int SXM_PROFILE_KEEP_CURRENT = 5784;

    /**
     * Variable to represent profile name and preference.
     */
    public static final int PROFILE_MANAGER_NAME_PREFERENCE = 5785;

    /**
     * Variable to represent HistoricDataTimer run entry.
     */
    public static final int DIAG_TIMERTASK_RUN_ENTRY = 5774;

    /**
     * Variable to represent HistoricDataTimer start entry.
     */
    public static final int DIAG_TIMERTASK_START_ENTRY = 5775;

    /**
     * Variable to represent HistoricDataTimer stop entry.
     */
    public static final int DIAG_TIMERTASK_STOP_ENTRY = 5776;

    /**
     * Variable to represent current source in SiriusxmServiceManager class.
     */
    public static final int DIAG_CURRENTSOURCE_SXM = 5777;

    /**
     * Variable to represent mute status in Diag class.
     */
    public static final int DIAG_ENG_MODE_MUTE_STATUS = 5786;

    /**
     * Variable to store Siriusxm presetInfo details.
     */
    public static final int SXM_PRESET_ITEM_CONTENT = 5787;

    /**
     * Variable to store preset info.
     */
    public static final int SXM_PRESET_INFO = 5788;

    /**
     * Variable to store clear all presets status.
     */
    public static final int SXM_CLEAR_ALL_PRESETS_STATUS = 5789;

    /**
     * Variable to store sxm channel block explicit status.
     */
    public static final int SXM_CHANNEL_MATURE_STATUS = 5790;

    /**
     * Variable to represent remove inbox message.
     */
    public static final int REMOVE_INBOX_MESSAGE = 5791;

    /**
     * Variable to represent remove guid inbox message change event.
     */
    public static final int REMOVED_GUID_INBOX_CHANGE_EVENT = 5792;

    /**
     * Variable to represent remove guid inbox message change event.
     */
    public static final int FW_INIT_CHECK_GOLDEN_PACKAGE = 5793;

    /**
     * Variable to store the valet mode status.
     */
    public static final int SXM_PRESET_VALET_MODE = 5795;

    /**
     * Variable to represent mute status API failure in Diag class.
     */
    public static final int DIAG_ENG_MODE_MUTE_API_FAIL = 5796;

    /**
     * Variable to represent audio player API failure in Diag class.
     */
    public static final int DIAG_ENG_MODE_AUDIOPLAYER_API_FAIL = 5797;

    /**
     * Variable to represent radio id in Diag class.
     */
    public static final int DIAG_ENG_MODE_RADIO_ID = 5798;

    /**
     * Variable to represent radio id in EngineeringModeManager class.
     */
    public static final int ENGMODE_MANAGER_RADIO_ID = 5799;

    /**
     * Variable to represent radio id in SiriusxmServiceManager class.
     */
    public static final int SERVICE_MANAGER_ENG_MODE_RADIO_ID = 5800;

    /**
     * Variable to show IPC seek info code.
     */
    public static final int IPC_SXM_SRV_MNGR_IPC_SEEK_INFO_CODE = 5801;

    /**
     * Variable to show IPC seekBuffer entry in Controls class.
     */
    public static final int IPC_SXM_SRV_MNGR_IPC_SEEK_BUFFER_ENTRY = 5802;

    /**
     * Variable to show IPC seek entry in SiriusxmNotifications class.
     */
    public static final int IPC_SXM_SRV_MNGR_IPC_SEEK_TUNEREQ_ENTRY = 5803;

    /**
     * Variable to show IPC metadata info in SiriusxmNotifications class.
     */
    public static final int IPC_SXM_SRV_MGR_METADATA_INFO = 5804;

    /**
     * Variable to represent log in Get Preset WSID status saveChannelLogoTo method in Preset class.
     */
    public static final int VEHICLE_PAL_API_INFO = 5805;

    /**
     * Variable to store vehicle model.
     */
    public static final int EXTERNAL_INPUT_VEHICLE_MODEL = 5806;

    /**
     * Variable to store vehicle modal entry.
     */
    public static final int GET_VEHICLE_MODEL_ENTRY = 5807;

    /**
     * Variable to store Vehicle modal value before.
     */
    public static final int SXM_SERVICE_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_BEFORE = 5808;

    /**
     * Variable to store Vehicle modal value after.
     */
    public static final int SXM_SERVICE_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_AFTER = 5809;

    /**
     * Variable to store Right or left key not supported.
     */
    public static final int EXTERNAL_INPUT_KEY_RIGHT_LEFT_NOT_SUPPORTED = 5810;

    /**
     * Variable to represent log vehicle locked out state.
     */
    public static final int VEHICLE_LOCKOUT_STATE = 5811;

    /**
     * Variable to represent current source state is SXM.
     */
    public static final int IPC_SXM_SRV_NOT_SXM_SOURCE = 5812;

    /**
     * Variable to represent EIK key sub.
     */
    public static final int SXM_EIK_KEY_SUB = 5814;

    /**
     * Variable to represent EIK long key sub.
     */
    public static final int SXM_EIK_KEY_LONG_SUB = 5815;

    /**
     * Variable to represent EIK key sub result.
     */
    public static final int SXM_EIK_KEY_SUB_RESULT = 5816;

    /**
     * Variable to represent EIK key sub retry count.
     */
    public static final int SXM_EIK_KEY_SUB_RETRY = 5817;

    /**
     * Variable to represent current channelInfo is SXM.
     */
    public static final int SXM_OBJECT_CONVERTER_CHANNEL_INFO = 5818;

    /**
     * Variable to set Package indication query in Diag.
     */
    public static final int DIAG_SET_PACKAGE_INDICATION_QUERY = 5848;

    /**
     * Variable to represent sports league logo logs.
     */
    public static final int SXM_FWIMAGE_GET_SPORTS_LEAGUE_LOGO = 5849;

    /**
     * Variable to represent sports team logo url checking.
     */
    public static final int FW_IMAGES_LOCAL_URL = 5850;

    /**
     * Variable to represent now play update channel number is zero
     */
    public static final int UPDATE_NOW_PLAYING_CHANNEL_ZERO = 5851;

    /**
     * Variable to represent vehicle model string entry.
     */
    public static final int SXM_EXTENDED_MGR_GET_VEHICLE_MODEL_STR_ENTRY = 5853;

    /**
     * Variable to represent vehicle model string before.
     */
    public static final int SXM_EXTENDED_MGR_GET_VEHICLE_MODEL_VCS_STRING_VALUE_BEFORE = 5854;

    /**
     * Variable to represent vehicle model string after.
     */
    public static final int SXM_EXTENDED_MGR_GET_VEHICLE_MODEL_VCS_STRING_VALUE_AFTER = 5855;

    /**
     * Variable to represent vehicle model string exit.
     */
    public static final int SXM_EXTENDED_MGR_GET_VEHICLE_MODEL_STR_EXIT = 5856;

    /**
     * Variable to represent vehicle model string in IPC.
     */
    public static final int IPC_SXM_VEHICLE_MODEL = 5857;

    /**
     * Variable to represent vehicle model not supported in IPC.
     */
    public static final int IPC_SXM_VEHICLE_MODEL_NOT_SUPPORTED = 5858;

    /**
     * Variable to set Select package API fail in Diag.
     */
    public static final int DIAG_SELECT_PACKAGE_FAIL = 5859;

    /**
     * Variable to set validate package API fail in Diag.
     */
    public static final int DIAG_VALIDATE_PACKAGE_FAIL = 5860;

    /**
     * Variable to represent language change support logs.
     */
    public static final int EMMA_LANGUAGE_UPDATE = 5861;

    /**
     * Variable to represent Object converter channel index.
     */
    public static final int SXM_OBJ_CONVERTER_GET_CH_INDEX = 5862;

    /**
     * Variable to set SXeDL version:.
     */
    public static final int SXEDL_VERSION = 5863;

    /**
     * Variable to represent Diag highband quality info.
     */
    public static final int DIAG_HIGHBAND_INFO = 5864;

    /**
     * Variable to represent Diag highband quality tuner status.
     */
    public static final int DIAG_HIGHBAND_TUNER = 5865;

    /**
     * Variable to represent Diag highband quality lockA status.
     */
    public static final int DIAG_HIGHBAND_LOCKA = 5866;

    /**
     * Variable to represent Diag highband quality lockB status.
     */
    public static final int DIAG_HIGHBAND_LOCKB = 5867;

    /**
     * Variable to represent Diag overlay quality status.
     */
    public static final int DIAG_HIGHBAND_OVERLAYLOCK = 5868;

    /**
     * Variable to represent Diag lowband quality info.
     */
    public static final int DIAG_LOWBAND_INFO = 5869;

    /**
     * Variable to represent Diag lowband tuner status.
     */
    public static final int DIAG_LOWBAND_TUNER = 5870;

    /**
     * Variable to represent Diag lowband lock status.
     */
    public static final int DIAG_LOWBAND_LOCK = 5871;

    /**
     * Variable to represent Diag lowband overlay lock status.
     */
    public static final int DIAG_LOWBAND_OLOCK = 5872;

    /**
     * Variable to represent IPC audio repetition not present.
     */
    public static final int SXM_IPC_SRV_AUDIO_REPETITION_NOT_PRESENT = 5873;

    /**
     * Variable to represent IPC clear audio info code.
     */
    public static final int IPC_SXM_SRV_MNGR_IPC_CLEAR_AUDIO_INFO_CODE = 5874;

    /**
     * Variable to represent IPC audio repetition.
     */
    public static final int SXM_IPC_SRV_AUDIO_REPETITION_RETURN = 5875;

    /**
     * Variable to represent IPC audio repetition.
     */
    public static final int SXM_IPC_SRV_AUDIO_REPETITION = 5876;

    /**
     * Variable to represent IPC notify status of IipcMangerServiceListener.
     */
    public static final int NOTIFY_STATUS_IPC_SXM_SRV_MNG = 5877;

    /**
     * Variable to represent IPC notify status invalid.
     */
    public static final int NOTIFY_STATUS_INVALID_VALUE_IPC_SXM_SRV_MNG = 5878;

    /**
     * Variable to represent IPC notify status of IipcMangerServiceListener.
     */
    public static final int NOTIFY_STATUS_INVALID_KIND_IPC_SXM_SRV_MNG = 5879;

    /**
     * Variable to represent IPC onServiceConnected.
     */
    public static final int SXM_ON_SERVICE_CONNECTED_IPC_SRV_DISCONNECTED_EXCEPTION = 5880;

    /**
     * Variable to represent IPC onServiceDisConnected.
     */
    public static final int SXM_ON_SERVICE_DISCONNECTED_IPC_SRV_DISCONNECTED_EXCEPTION = 5881;

    /**
     * Variable to represent Infotainment not SXM source.
     */
    public static final int SXM_INFOTAINMENT_NOT_SXM_SOURCE = 5882;

    /**
     * Variable to represent audio repetition proxy.
     */
    public static final int IPC_AUDIO_REPETITION_PROXY = 5884;

    /**
     * Variable to represent system idle.
     */
    public static final int IPC_SYSTEM_IDLE = 5885;

    /**
     * Variable to represent OberPipe exception.
     */
    public static final int SXM_OBER_PIPE_ERROR = 5887;

    /**
     * Variable to represent audio repetition off.
     */
    public static final int IPC_SXM_NOTIFY_STATUS_AUDIO_REPETITION_OFF = 5888;

    /**
     * Variable to represent audio repetition on.
     */
    public static final int IPC_SXM_NOTIFY_STATUS_AUDIO_REPETITION_ON = 5889;

    /**
     * Variable to represent related list async API status.
     */
    public static final int RELATED_ASYNC_API_STATUS = 5890;

    /**
     * Variable to represent metadata information for IPC.
     */
    public static final int IPC_SXM_SRV_MNGR_NOTIFY_METADATA_INFO = 5891;

    /**
     * Variable to represent preset index.
     */
    public static final int SERVICE_MANAGER_SET_PRESET_INDEX = 5892;

    /**
     * Variable to represent channel change update event.
     */
    public static final int CHANNEL_CHANGE_UPDATE_EVENT = 5886;

    /**
     * Variable to represent SXM Neritic Link Api ChannelId.
     */
    public static final int SXM_NERITIC_LINK_GET_CHANNELID = 5893;

    /**
     * Variable to represent SXM Neritic Link Type.
     */
    public static final int SXM_NERITIC_LINK_TYPE = 5894;

    /**
     * Variable to represent diag engg mode radio details api.
     */
    public static final int DIAG_ENG_MODE_RADIO_DETAILS_API = 5895;

    /**
     * Variable to represent kind constant.
     */
    public static final int SXM_IPC_NOTIFY_STATUS_WITH_REQUEST_RES_KIND = 5896;

    /**
     * Variable to represent Telematic data value.
     */
    public static final int SXM_IPC_NOTIFY_STATUS_WITH_REQUEST_RES_VALUE = 5897;

    /**
     * Variable to represent request result.
     */
    public static final int SXM_IPC_NOTIFY_STATUS_WITH_REQUEST_RES_REQUEST_RESULT = 5898;

    /**
     * Variable to represent SXM Notify all inbox list size.
     */
    public static final int NOTIFY_ALL_INBOX_SIZE = 5899;

    /**
     * Variable to represent external input short key press notifications in ExternalInputKeyEventListener class.
     */
    public static final int EXTERNAL_INPUT_KEY_EVENT_LISTENER_KEY_SHORT_PRESS = 5900;

    /**
     * Variable to represent SXM logo theme mode .
     */
    public static final int SXM_LOGO_THEME_MODE = 5901;

    /**
     * Variable to represent SXM logo theme mode .
     */
    public static final int SXM_ON_CONFIGURATIONCHANGED = 5902;

    /**
     * Variable to represent SXM logo theme mode .
     */
    public static final int SXM_ON_CONFIGURATIONCHANGED_THEME = 5903;

    /**
     * Variable to represent log in vehicle power service restart not complete.
     */
    public static final int VEHICLE_POWER_SERVICE_RESTART_NOT_COMPLETE = 5904;

    /**
     * Variable to represent log in vehicle power service resume not complete.
     */
    public static final int VEHICLE_POWER_SERVICE_RESUME_NOT_COMPLETE = 5905;


    /**
     * Variable to represent audio manager enable volume change SiriusxmAudioManager class.
     */
    public static final int SXM_ENABLE_VOL_CHANGE_SUCCESS = 5906;

    /**
     * Variable to represent SXM service state.
     */
    public static final int SERVICE_MANAGER_GET_SERVICE_STATE = 5907;

    /**
     * Variable to represent SXM preset status.
     */
    public static final int SERVICE_MANAGER_GET_SIRIUSXM_PRESET_STATUS = 5908;

    /**
     * Variable to represent SXM EmmaHelper class logs
     */
    public static final int SXM_EMMA_HELPER = 5909;

    /**
     * Variable to represent SXM android set property method logs.
     */
    public static final int SXM_SET_PROPERTY = 5910;

    /**
     * Variable to represent SXM tune timer.
     */
    public static final int SXM_TUNE_TIMER_STATUS = 5911;

    /**
     * Variable to represent SXM key sense mute on.
     */
    public static final int SXM_EXTERNAL_KEY_SENSE_MUTE_ON = 5912;

    /**
     * Variable to represent SXM key sense init.
     */
    public static final int SXM_CPU_COM_MANAGER_INIT_KEY_SENSE = 5913;

    /**
     * Variable to represent SXM key sense on receive command.
     */
    public static final int SXM_CPU_COM_MANAGER_ON_RECEIVE_CMD = 5914;

    /**
     * Variable to represent SXM key sense unregister listener.
     */
    public static final int SXM_CPU_COM_MANAGER_INIT_KEY_SENSE_UNREGISTER_LISTENER = 5915;

    /**
     * Variable to represent feature availability in Sirius service manager.
     */
    public static final int SXM_FEATURE_AVAILABILITY_SIRIUS_SERVICE_MANAGER = 5916;

    /**
     * Variable to represent shutdown count value.
     */
    public static final int SXM_SHUT_DOWN_COUNT_VALUE = 5917;

    /**
     * Variable to represent store default preset called.
     */
    public static final int PRESET_STORE_DEFAULT_PRESET_CALLED = 5918;

    /**
     * Variable to represent handle preset channel and team called.
     */
    public static final int SXM_PRESET_HANDLE_CHANNEL_AND_TEAM = 5919;

    /**
     * Variable to represent notify preset is saved.
     */
    public static final int SXM_PRESET_NOTIFY_PRESET_IS_SAVED = 5920;

    /**
     * Variable to represent same key in preset item.
     */
    public static final int SXM_PRESET_HANDLE_CHANNEL_TYPE_SAME_KEY = 5921;

    /**
     * Variable to represent channel number in preset is same.
     */
    public static final int SXM_PRESET_COMPARE_CHANNEL_CONTENT_CHANNEL_NUMBER_SAME = 5922;

    /**
     * Variable to represent channel content in preset is different.
     */
    public static final int SXM_PRESET_COMPARE_CHANNEL_CONTENT_CHANNEL_CONTENT_DIFFERENT = 5923;

    /**
     * Variable to represent shutdown count value.
     */
    public static final int SXM_DLCONNECTION_LOST_VALUE = 5924;

    /**
     * Variable to represent dlconnection lost flag value.
     */
    public static final int SXM_ISM_SYSTEM_STATE = 5925;

    /**
     * Variable to represent cloud update.
     */
    public static final int IS_UPDATED_FROM_CLOUD = 5926;

    /**
     * Variable to represent preset key presence is true.
     */
    public static final int CONNECTED_PROFILE_PRESET_KEY_PRESENCE_TRUE = 5927;

    /**
     * Variable to represent preset key presence
     */
    public static final int CONNECTED_PROFILE_PRESET_JSON_EX = 5928;

    /**
     * Variable to represent cloud information.
     */
    public static final int CONNECTED_PROFILE_CLOUD_DATA = 5929;

    /**
     * Variable to represent profile property type.
     */
    public static final int CONNECTED_PROFILE_TYPE = 5930;

    /**
     * Variable to represent profile property change.
     */
    public static final int PROFILE_PROPERTY_CHANGE = 5931;

    /**
     * Variable to represent preset key presence is false.
     */
    public static final int CONNECTED_PROFILE_PRESET_KEY_PRESENCE_FALSE = 5932;

    /**
     * Variable to represent DIAG_IS_NULL
     */
    public static final int DIAG_IS_NULL = 5933;

    /**
     * Variable to represent AIDL_NULL
     */
    public static final int AIDL_NULL = 5934;

    /**
     * Variable to represent Sxm auto play status
     */
    public static final int SXM_AUDIO_PLAY_STATUS = 5935;

    /**
     * Variable to represent GET_SPORTS_TEAM_WITH_KEY_FAIL
     */
    public static final int GET_SPORTS_TEAM_WITH_KEY_FAIL = 5936;

    /**
     * Variable to represent Sxm now play info type
     */
    public static final int SXM_NOW_PLAY_INFO_TYPE = 5937;

    /**
     * Variable to represent CHANNEL_LIST_EMMA_NOT_READY
     */
    public static final int CHANNEL_LIST_EMMA_NOT_READY = 5938;

    /**
     * Variable to represent CHANNEL_LIST_STATUS
     */
    public static final int CHANNEL_LIST_STATUS = 5939;

    /**
     * Variable to represent Artist song alert status
     */
    public static final int ARTIST_SONG_ALERT_STATUS = 5940;

    /**
     * Variable to represent sports event size
     */
    public static final int RELATED_ADD_LIVE_CHANNEL_NOTIFY_SPORTS_EVENT_SIZE = 5941;

    /**
     * Variable to represent Sports event size reached
     */
    public static final int RELATED_ADD_LIVE_CHANNEL_NOTIFY_SPORTS_EVENT_SIZE_IS_LIMIT_REACHED = 5942;

    /**
     * Variable to represent live channel size
     */
    public static final int RELATED_ADD_LIVE_CHANNEL_NOTIFY_LIVE_CHANNEL_SIZE = 5943;

    /**
     * Variable to represent live channel size reached
     */
    public static final int RELATED_ADD_LIVE_CHANNEL_NOTIFY_LIVE_CHANNEL_SIZE_IS_LIMIT_REACHED = 5944;

    /**
     * Variable to log signal availability for every 10 seconds.
     */
    public static final int SXM_SIGNAL_STATUS_FOR_TEN_SEC = 5945;

    /**
     * Log for Channel list api call.
     */
    public static final int SERVICE_MANAGER_CHANNEL_LIST_API_CALL = 5946;

    /**
     * Log for SXM Audio manager wakeup sequence
     */
    public static final int SXM_AUDIO_MANAGER_WAKEUP_SEQUENCE = 5947;


    /**
     * @brief the constructor method  to hide the implicit public method.
     */
    private  SiriusServiceLogIds() {
        throw new IllegalStateException("Utility class");
    }
}
