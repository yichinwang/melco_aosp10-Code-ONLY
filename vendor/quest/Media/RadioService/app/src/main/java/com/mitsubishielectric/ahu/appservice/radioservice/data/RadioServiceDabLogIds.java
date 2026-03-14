/**
 * @file        RadioServiceDabLogIds.java
 * @brief       This class is for saving Log IDs for DAB Service
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

/**
 * @brief This class is for saving Log IDs for DAB Radio Service
 */
public class RadioServiceDabLogIds {

    /**
     * Log Id's starting from 10001 to 12000 is reserved for Radio Service SR22
     */
    public static final int RADIO_SRV_SR22_HEADER_ID_START = 10000;

    /**
     * Log Id's starting from 15001 to 17000 is reserved for Radio Service SR23
     */
    public static final int RADIO_SRV_SR23_HEADER_ID_START = 15000;

    /**
     * Variable to represent Dab manager instance null status
     */
    public static final int DAB_MANAGER_INSTANCE_NULL = 8001;

    /**
     * Variable to represent dab station list null status
     */
    public static final int DAB_STATION_LIST_NULL = 8002;

    /**
     * Variable to represent the dab station list size.
     */
    public static final int DAB_STATION_LIST_SIZE = 8003;

    /**
     * Variable to represent getGenreList method's params log
     */
    public static final int DAB_GET_GENRE_LIST_PARAMS = 8004;

    /**
     * Variable to represent setFilteredStationListByPty method's params log
     */
    public static final int DAB_FILTERED_GENRE_LIST_PARAMS = 8005;

    /**
     * Variable to represent setFilteredStationListByEnsemble method's params log
     */
    public static final int DAB_FILTERED_ENSEMBLE_LIST_PARAMS = 8006;

    /**
     * Variable to represent dab browse(Genre/Ensemble) list null status
     */
    public static final int DAB_BROWSE_LIST_NULL = 8007;

    /**
     * Variable to represent return value of proxi dab presence.
     */
    public static final int RADIO_EX_SVR_MGR_DAB_PRESENCE_RETURN = 8008;

    /**
     * Variable to represent value of proxi dab presence.
     */
    public static final int RADIO_FRW_INF_DAB_PRESENCE = 8009;

    /**
     * Variable to represent notify dab station logo change RadioServiceHandler.
     */
    public static final int RADIO_SRV_HANDLER_NOTIFY_STATION_LOGO_CHANGED = 8010;

    /**
     * Variable to represent notify dab album art change RadioServiceHandler.
     */
    public static final int RADIO_SRV_HANDLER_NOTIFY_ALBUM_ART_CHANGED = 8011;

    /**
     * Variable to represent DAB region config status.
     */
    public static final int RADIO_FW_RADIO_DAB_REGION_CONFIG_STATUS = 8012;

    /**
     * Variable to represent dabBandDescriptor of Connect To Tuner in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_SET_DAB_BAND_DESCRIPTOR = 8013;

    /**
     * Variable to represent notify response of request dab album art.
     */
    public static final int RADIO_SRV_HANDLER_NOTIFY_REQUEST_ALBUM_ART = 8014;

    /**
     * Variable to represent genre list id
     */
    public static final int GENRE_LIST_ID =  8015;

    /**
     * Variable to represent ensemble list id
     */
    public static final int ENSEMBLE_LIST_ID =  8016;

    /**
     * Variable to represent radio setup list id
     */
    public static final int VHCL_RADIO_SETUP_LIST_ID =  8017;

    /**
     * Variable to represent list id
     */
    public static final int DAB_RADIO_CACHED_LIST_ID =  8018;

    /**
     * Variable to represent list id
     */
    public static final int DAB_RADIO_CACHED_LIST_SRV_FLW_ID =  8019;

    /**
     * Variable to represent getAnnouncementStatusFromCache entry
     */
    public static final int DAB_RADIO_ANNCMNT_ID =  8020;

    /**
     * Variable to represent type id
     */
    public static final int DAB_RADIO_TYPE_ID =  8021;

    /**
     * Variable to represent Disable id
     */
    public static final int DAB_RADIO_DISABLE_ID =  8022;

    /**
     * Variable to represent unique id
     */
    public static final int DAB_RADIO_UNIQUE_ID =  8023;

    /**
     * Variable to represent List with alarm id
     */
    public static final int DAB_RADIO_WITH_ALARM_ID =  8024;

    /**
     * Variable to represent List with announcement parser id
     */
    public static final int DAB_RADIO_ANNOUNCEMENT_PARSER_ID =  8025;

    /**
     * Variable to represent List with DATA id
     */
    public static final int DAB_RADIO_DATA_LIST_ID =  8026;

    /**
     * Variable to represent List with setting id
     */
    public static final int DAB_RADIO_WITH_DISABLE_ID =  8027;

    /**
     * Variable to represent List with setting id
     */
    public static final int DAB_RADIO_NOTIFY_VCH_ID =  8028;

    /**
     * Variable to represent List with Announcement type id
     */
    public static final int DAB_RADIO_ANNCMENT_TYPE_ID =  8029;

    /**
     * Variable to represent tuner status changed trigger
     */
    public static final int DAB_TUNER_STATUS_CHANGED =  8030;

    /**
     * Variable to represent tuner status changed trigger to Diag
     */
    public static final int DAB_TUNER_STATUS_CHANGED_TO_DIAG =  8031;

    /**
     * Variable to represent tuner use state changed trigger
     */
    public static final int RADIO_FW_DIAG_LISTENER_TUNER_USE_STATE_CHANGED =  8032;

    /**
     * Variable to represent Notify status
     */
    public static final int VHCL_RADIO_SETUP_NOTIFY_STATUS =  8033;

    /**
     * Variable to represent select all status
     */
    public static final int VHCL_RADIO_SETUP_SELECT_ALL_STATUS =  8034;

    /**
     * Variable to represent Dab announcement category
     */
    public static final int VHCL_RADIO_SETUP_DAB_ANNOUNCEMENT_CATEGORY =  8035;

    /**
     * Variable to represent Weather flash
     */
    public static final int VHCL_RADIO_SETUP_WEATHER_FLASH =  8036;

    /**
     * Variable to represent Traffic flash
     */
    public static final int VHCL_RADIO_SETUP_TRAFFIC_FLASH =  8037;

    /**
     * Variable to represent Warning announcement
     */
    public static final int VHCL_RADIO_SETUP_WARNING_ANNOUNCEMENT =  8038;

    /**
     * Variable to represent Transport flash
     */
    public static final int VHCL_RADIO_SETUP_TRANSPORT_FLASH =  8039;

    /**
     * Variable to represent Sports report
     */
    public static final int VHCL_RADIO_SETUP_SPORTS_REPORT =  8040;

    /**
     * Variable to represent Special event
     */
    public static final int VHCL_RADIO_SETUP_SPECIAL_EVENT =  8041;

    /**
     * Variable to represent Program information
     */
    public static final int VHCL_RADIO_SETUP_PROGRAM_INFORMATION =  8042;

    /**
     * Variable to represent News flash
     */
    public static final int VHCL_RADIO_SETUP_NEWS_FLASH =  8043;

    /**
     * Variable to represent Financial report
     */
    public static final int VHCL_RADIO_SETUP_FINANCIAL_REPORT =  8044;

    /**
     * Variable to represent Event announcement
     */
    public static final int VHCL_RADIO_SETUP_EVENT_ANNOUNCEMENT =  8045;

    /**
     * Variable to represent regional
     */
    public static final int VHCL_RADIO_SETUP_REGIONAL =  8046;

    /**
     * Variable to represent Alternative
     */
    public static final int VHCL_RADIO_SETUP_ALTERNATIVE_FREQUENCY =  8047;

    /**
     * Variable to represent Traffic announcement
     */
    public static final int VHCL_RADIO_SETUP_TRAFFIC_ANNOUNCEMENT =  8048;

    /**
     * Variable to represent Dab announcement
     */
    public static final int VHCL_RADIO_SETUP_DAB_ANNOUNCEMENT =  8049;

    /**
     * Variable to represent Radio setup
     */
    public static final int VHCL_RADIO_SETUP_RADIO_SETUP =  8050;

    /**
     * Variable to represent Vehicle init
     */
    public static final int VHCL_RADIO_INIT =  8051;

    /**
     * Variable to represent VfSettings
     */
    public static final int VHCL_VF_SETTING =  8052;

    /**
     * Variable to represent set Traffic announcement
     */
    public static final int VHCL_VF_SET_TRAFFIC_ANNOUNCEMENT =  8053;

    /**
     * Variable to represent set Dab announcement
     */
    public static final int VHCL_VF_SET_DAB_ANNOUNCEMENT =  8054;

    /**
     * Variable to represent set Alternative Frequency
     */
    public static final int VHCL_VF_SET_ALTERNATIVE_FREQUENCY =  8055;

    /**
     * Variable to represent set Regional
     */
    public static final int VHCL_VF_SET_REGIONAL =  8056;

    /**
     * Variable to represent set Dab event announcement
     */
    public static final int VHCL_VF_SET_DAB_EVENT_ANNOUNCEMENT =  8057;

    /**
     * Variable to represent set Financial report
     */
    public static final int VHCL_VF_SET_DAB_FINANCIAL_REPORT =  8058;

    /**
     * Variable to represent set News flash
     */
    public static final int VHCL_VF_SET_DAB_NEWS_FLASH =  8059;

    /**
     * Variable to represent set program information
     */
    public static final int VHCL_VF_SET_PROGRAM_INFORMATION =  8060;

    /**
     * Variable to represent set Special event
     */
    public static final int VHCL_VF_SET_SPECIAL_EVENT =  8061;

    /**
     * Variable to represent set Sport report
     */
    public static final int VHCL_VF_SET_SPORT_REPORT =  8062;

    /**
     * Variable to represent set transport flash
     */
    public static final int VHCL_VF_SET_TRANSPORT_FLASH =  8063;

    /**
     * Variable to represent set warning announcement
     */
    public static final int VHCL_VF_SET_WARNING_ANNOUNCEMENT =  8064;

    /**
     * Variable to represent set weather flash
     */
    public static final int VHCL_VF_SET_WEATHER_FLASH =  8065;

    /**
     * Variable to represent set traffic flash
     */
    public static final int VHCL_VF_SET_TRAFFIC_FLASH =  8066;

    /**
     * Variable to represent set select all
     */
    public static final int VHCL_VF_SET_SELECT_ALL =  8067;

    /**
     * Variable to represent Service connected
     */
    public static final int VHCL_VF_SERVICE_CONNECTED =  8068;

    /**
     * Variable to represent Service disconnected
     */
    public static final int VHCL_VF_SERVICE_DISCONNECTED =  8069;

    /**
     * Variable to represent bind service
     */
    public static final int VHCL_VF_BIND_SERVICE =  8070;

    /**
     * Variable to represent init
     */
    public static final int RSM_INIT =  8071;

    /**
     * Variable to represent set traffic announcement
     */
    public static final int RSM_SET_TRAFFIC_ANNOUNCEMENT =  8072;

    /**
     * Variable to represent set dab announcement
     */
    public static final int RSM_SET_DAB_ANNOUNCEMENT =  8073;

    /**
     * Variable to represent set alternative frequency
     */
    public static final int RSM_SET_ALTERNATIVE_FREQUENCY =  8074;

    /**
     * Variable to represent set Regional
     */
    public static final int RSM_SET_REGIONAL =  8075;

    /**
     * Variable to represent set dab event announcement
     */
    public static final int RSM_SET_DAB_EVENT_ANNOUNCEMENT =  8076;

    /**
     * Variable to represent set financial report
     */
    public static final int RSM_SET_FINANCIAL_REPORT =  8077;

    /**
     * Variable to represent set news flash
     */
    public static final int RSM_SET_NEWS_FLASH =  8078;

    /**
     * Variable to represent set program info
     */
    public static final int RSM_SET_PROGRAM_INFO =  8079;

    /**
     * Variable to represent set special event
     */
    public static final int RSM_SET_SPECIAL_EVENT =  8080;

    /**
     * Variable to represent set sport report
     */
    public static final int RSM_SET_SPORT_REPORT =  8081;

    /**
     * Variable to represent set transport flash
     */
    public static final int RSM_SET_TRANSPORT_FLASH =  8082;

    /**
     * Variable to represent set warning announcement
     */
    public static final int RSM_SET_WARNING_ANNOUNCEMENT =  8083;

    /**
     * Variable to represent set weather flash
     */
    public static final int RSM_SET_WEATHER_FLASH =  8084;

    /**
     * Variable to represent set road traffic flash
     */
    public static final int RSM_SET_ROADTRAFFIC_FLASH =  8085;

    /**
     * Variable to represent set select all
     */
    public static final int RSM_SET_SELECT_ALL =  8086;

    /**
     * Variable to represent update traffic announcement
     */
    public static final int RSM_SET_UPDATE_TRAFFIC_ANNOUNCEMENT =  8087;

    /**
     * Variable to represent clear announcement
     */
    public static final int RSM_SET_CLEAR_ANNOUNCEMENT =  8088;

    /**
     * Variable to represent Dab announcement
     */
    public static final int RSM_DAB_ANNOUNCEMENT =  8089;

    /**
     * Variable to represent alternative frequency
     */
    public static final int RSM_ALTERNATIVE_FREQUENCY =  8090;

    /**
     * Variable to represent alternative frequency entry value
     */
    public static final int RSM_ALTERNATIVE_FREQUENCY_ENTRY =  8091;

    /**
     * Variable to represent Regional
     */
    public static final int RSM_REGIONAL =  8092;

    /**
     * Variable to represent Regional entry value
     */
    public static final int RSM_REGIONAL_ENTRY =  8093;

    /**
     * Variable to represent update event announcement status
     */
    public static final int RSM_UPDATE_EVENT_ANNOUNCEMENT =  8094;

    /**
     * Variable to represent financial report
     */
    public static final int RSM_FINANCIAL_REPORT =  8095;

    /**
     * Variable to represent news flash
     */
    public static final int RSM_NEWS_FLASH =  8096;

    /**
     * Variable to represent program info
     */
    public static final int RSM_PROGRAM_INFO =  8097;

    /**
     * Variable to represent special event
     */
    public static final int RSM_SPECIAL_EVENT =  8098;

    /**
     * Variable to represent update profile
     */
    public static final int RSM_UPDATE_PROFILE =  8099;

    /**
     * Variable to represent update sport report
     */
    public static final int RSM_UPDATE_SPORT_REPORT =  8100;

    /**
     * Variable to represent update transport flash
     */
    public static final int RSM_UPDATE_TRANSPORT_FLASH =  8101;

    /**
     * Variable to represent update weather flash
     */
    public static final int RSM_UPDATE_WEATHER_FLASH =  8102;

    /**
     * Variable to represent update road traffic flash
     */
    public static final int RSM_UPDATE_ROAD_TRAFFIC_FLASH =  8103;

    /**
     * Variable to represent update setting list state
     */
    public static final int RSM_UPDATE_SETTING_LIST_STATE =  8104;

    /**
     * Variable to represent update warning announcement
     */
    public static final int RSM_UPDATE_WARNING_ANNOUNCEMENT =  8105;

    /**
     * Variable to represent select all
     */
    public static final int RSM_SELECT_ALL =  8106;

    /**
     * Variable to represent dab announcement category
     */
    public static final int RSM_UPDATE_DAB_ANNOUNCEMENT_CATEGORY =  8107;

    /**
     * Variable to represent AF from cache
     */
    public static final int RSERM_GET_AF_FROM_CACHE =  8108;

    /**
     * Variable to represent set AF
     */
    public static final int RSERM_SET_AF =  8109;

    /**
     * Variable to represent set AF entry
     */
    public static final int RSERM_SET_AF_ENTRY =  8110;

    /**
     * Variable to represent get service flowing entry
     */
    public static final int RSERM_GET_SER_FLOWING_FROM_CACHE =  8111;

    /**
     * Variable to represent set service flowing entry
     */
    public static final int RSERM_SET_SER_FLOWING =  8112;

    /**
     * Variable to represent set announcement
     */
    public static final int RSERM_SET_ANNOUNCEMENT =  8113;

    /**
     * Variable to represent disable all announcement
     */
    public static final int RSERM_DISABLE_ALL_ANNOUNCEMENT =  8114;

    /**
     * Variable to represent Framework RadioSettings
     */
    public static final int RSERM_FW_CALL_ANNOUNCEMENT =  8115;

    /**
     * Variable to represent disable announcement
     */
    public static final int RSERM_DISABLE_ANNOUNCEMENT =  8116;

    /**
     * Variable to represent load setting data
     */
    public static final int PMNG_LOAD_SETING_DATA =  8117;

    /**
     * Variable to represent save radio setting data
     */
    public static final int PMNG_SAVE_RADIO_SETTING_DATA =  8118;

    /**
     * Variable to represent get radio setting data
     */
    public static final int PMNG_GET_RADIO_SETTING_DATA =  8119;

    /**
     * Variable to represent create radio data
     */
    public static final int PMNG_CREATE_RADIO_SETUP_DATA =  8120;

    /**
     * Variable to represent parse data
     */
    public static final int PMNG_PARSE_DATA =  8121;

    /**
     * Variable to represent get radio setting list
     */
    public static final int PMNG_RADIO_SETTING_LIST =  8122;

    /**
     * Variable to represent diag band change call
     */
    public static final int DIAG_BAND_CHANGE_CALLED =  8123;

    /**
     * Variable to represent band change to diag
     */
    public static final int BAND_CHANGE_TO_DIAG = 8124;

    /**
     * Variable to represent band change to diag
     */
    public static final int NOTIFY_BAND_CHANGE = 8125;

    /**
     * Variable to represent dab linking
     */
    public static final int NOTIFY_DAB_LINKING = 8126;

    /**
     * Variable to represent fm linking
     */
    public static final int NOTIFY_FM_LINKING = 8127;

    /**
     * Variable to represent service linking
     */
    public static final int NOTIFY_SERVICE_LINKING = 8128;

    /**
     * Variable to represent get service link status
     */
    public static final int NOTIFY_GET_SERVICE_LINK_STATUS = 8129;

    /**
     * Variable to represent station info
     */
    public static final int NOTIFY_GET_STATION_INFO = 8130;

    /**
     * Variable to represent station info
     */
    public static final int FW_STATION_INFO = 8131;

    /**
     * Variable to represent DAB link status.
     */
    public static final int GET_DAB_LINK_STATUS = 8132;

    /**
     * Variable to represent FM link status.
     */
    public static final int GET_FM_LINK_STATUS = 8133;

    /**
     * Variable to represent ignored announcement status.
     */
    public static final int IGNORED_ANNOUNCEMENT_LIST = 8134;

    /**
     * Variable to represent detected announcement status.
     */
    public static final int DETECTED_ANNOUNCEMENT = 8135;

    /**
     * Variable to represent filtered new announcement status.
     */
    public static final int FILTER_NEW_ANNOUNCEMENT_LIST = 8136;

    /**
     * Variable to represent manage new announcement status.
     */
    public static final int MANAGE_NEW_ANNOUNCEMENT = 8137;

    /**
     * Variable to represent new detected alarm status.
     */
    public static final int NEW_ALARM_DETECTED = 8138;

    /**
     * Variable to represent play pending announcement status.
     */
    public static final int PLAY_AND_PENDING_ANNOUNCEMENT = 8139;

    /**
     * Variable to represent manage pending announcement status.
     */
    public static final int MANAGE_PENDING_ANNOUNCEMENT = 8140;

    /**
     * Variable to represent prev pending announcement detected status.
     */
    public static final int PREV_PENDING_DETECTED = 8141;

    /**
     * Variable to represent manage playing announcement status.
     */
    public static final int MANAGE_PLAYING_ANNOUNCEMENT = 8142;

    /**
     * Variable to represent prev alarm announcement detected status.
     */
    public static final int PREV_ALARM_DETECTED = 8143;

    /**
     * Variable to represent prev playing announcement detected status.
     */
    public static final int PREV_PLAYING_DETECTED = 8144;

    /**
     * Variable to represent manage playing and pending announcement status.
     */
    public static final int MANAGE_PLAYING_AND_PENDING_ANNOUNCEMENT = 8145;

    /**
     * Variable to represent change announcement moved to pending status.
     */
    public static final int CHANGE_ANNOUNCEMENT_PENDING = 8146;

    /**
     * Variable to represent play announcement moved to pending status.
     */
    public static final int PLAY_ANNOUNCEMENT_PENDING = 8147;

    /**
     * Variable to represent change announcement status.
     */
    public static final int CHANGE_ANNOUNCEMENT = 8148;

    /**
     * Variable to represent play announcement status.
     */
    public static final int PLAY_ANNOUNCEMENT = 8149;

    /**
     * Variable to represent pending announcement status.
     */
    public static final int PENDING_ANNOUNCEMENT = 8150;

    /**
     * Variable to represent clear pending announcement status.
     */
    public static final int CLEAR_PENDING_ANNOUNCEMENT = 8151;

    /**
     * Variable to represent add ignored announcement status.
     */
    public static final int ADD_IGNORED_ANNOUNCEMENT = 8152;

    /**
     * Variable to represent set audio state status.
     */
    public static final int SET_AUDIO_STATE = 8153;

    /**
     * Variable to represent tune announcement status.
     */
    public static final int TUNE_ANNOUNCEMENT = 8154;

    /**
     * Variable to represent region status.
     */
    public static final int REGION_STATUS = 8155;

    /**
     * Variable to represent tp status
     */
    public static final int NOTIFY_TP_STATUS = 8156;

    /**
     * Variable to represent ta status
     */
    public static final int NOTIFY_TA_STATUS = 8157;

    /**
     * Variable to represent dab vendor status change to diag
     */
    public static final int DAB_VENDOR_STATUS_CHANGED_TO_DIAG = 8158;

    /**
     * Variable to represent dab vendor status change
     */
    public static final int DAB_VENDOR_STATUS_CHANGED = 8159;

    /**
     * Variable to represent play announcement is hold because of call.
     */
    public static final int ACTION_WAIT_PLAY_ANNOUNCEMENT = 8160;

    /**
     * Variable to represent DabAnnouncementCategoryData
     */
    public static final int DAB_ANNOUNCEMENT_DATA =  8161;

    /**
     * Variable to represent dab announcement status
     */
    public static final int DAB_ANNOUNCEMENT_STATUS =  8162;

    /**
     * Variable to represent dab genre list size.
     */
    public static final int DAB_GENRE_LIST_SIZE = 8163;

    /**
     * Variable to represent station list size to create genre.
     */
    public static final int DAB_MANAGER_FW_LIST_SIZE_TO_CREATE_GENRE = 8164;

    /**
     * Variable to represent pty code in dab manager.
     */
    public static final int DAB_MANAGER_PTY_CODE = 8165;

    /**
     * Variable to represent station list size to create ensemble.
     */
    public static final int DAB_MANAGER_FW_LIST_SIZE_TO_CREATE_ENSEMBLE = 8166;

    /**
     * Variable to represent ensemble id in dab manager.
     */
    public static final int DAB_MANAGER_ENSEMBLE_ID = 8167;

    /**
     * Variable to represent ensemble list size.
     */
    public static final int DAB_MANAGER_ENSEMBLE_LIST_SIZE = 8168;

    /**
     * Variable to represent update dab presence.
     */
    public static final int DAB_UPDATE_DAB_PRSENCE = 8169;

    /**
     * Variable to represent request dab presence.
     */
    public static final int DAB_REQUEST_DAB_PRSENCE = 8170;

    /**
     * Variable to represent seekup source type
     */
    public static final int DAB_SEEK_UP_SOURCE_TYPE_ID = 8171;

    /**
     * Variable to represent seekup fmlink status
     */
    public static final int DAB_SEEK_UP_FM_LINK_STATUS = 8172;

    /**
     * Variable to represent seekup Dablink status
     */
    public static final int DAB_SEEK_UP_DAB_LINK_STATUS = 8173;

    /**
     * Variable to represent seekdown source type
     */
    public static final int DAB_SEEK_DOWN_SOURCE_TYPE_ID = 8174;

    /**
     * Variable to represent seekdown fmlink status
     */
    public static final int DAB_SEEK_DOWN_FM_LINK_STATUS = 8175;

    /**
     * Variable to represent seekdown Dablink status
     */
    public static final int DAB_SEEK_DOWN_DAB_LINK_STATUS = 8176;

    /**
     * Variable to represent profile data loaded type
     */
    public static final int DAB_PROFILE_TYPE = 8177;

    /**
     * Variable to represent dab presence status
     */
    public static final int DAB_PRESENCE_STATUS = 8178;

    /**
     * Variable to represent update link status
     */
    public static final int RADIO_FW_UPDATE_LINK_STATUS = 8179;

    /**
     * Variable to represent the station list size from framework.
     */
    public static final int RADIO_FW_DAB_LIST = 8180;

    /**
     * Variable to represent the requested station list size.
     */
    public static final int REQUEST_STATION_LIST_SIZE = 8181;

    /**
     * Variable to represent the requested station list size from framework.
     */
    public static final int LIST_FROM_FW_SIZE = 8182;

    /**
     * Variable to represent the list fetch from framework after source change.
     */
    public static final int FETCH_LIST_SOURCE_CHANGE = 8183;

    /**
     * Variable to represent start radio tuner session.
     */
    public static final int START_RADIO_TUNER_SESSION = 8184;

    /**
     * Variable to represent start radio tuner diag session.
     */
    public static final int START_RADIO_TUNER_DIAG_SESSION = 8185;

    /**
     * Variable to represent tuner close method entry before sync block.
     */
    public static final int TUNER_CLOSE_BEFORE_SYNC = 8186;

    /**
     * Variable to represent tuner close method entry inside sync block.
     */
    public static final int TUNER_CLOSE_INSIDE_SYNC = 8187;

    /**
     * Variable to represent set radio config method entry inside sync block.
     */
    public static final int SET_RADIO_CONFIG_INSIDE_SYNC = 8188;

    /**
     * Variable to represent start radio configuration handler.
     */
    public static final int RADIO_SRV_START_RADIO_CONFIGURATION = 8189;

    /**
     * Variable to represent remove handler from onAppStop.
     */
    public static final int RADIO_SRV_REMOVE_HANDLER = 8190;

    /**
     * Variable to represent quit handler thread.
     */
    public static final int RADIO_SRV_QUIT_HANDLER_THREAD = 8191;

    /**
     * Variable to represent handler null.
     */
    public static final int RADIO_CONFIG_HANDLER_NULL = 8192;

    /**
     * Variable to represent connectToTuner entry.
     */
    public static final int RADIO_FW_CONNECT_TO_TUNER = 8193;

    /**
     * Variable to represent VF ready status
     */
    public static final int DAB_VF_NOTIFY_READY_STATUS =  8194;

    /**
     * Variable to represent notification to VF module
     */
    public static final int DAB_VF_NOTIFY =  8195;

    /**
     * Variable to represent catch case case VF notify
     */
    public static final int DAB_VF_CATCH_CASE =  8196;

    /**
     * Variable to represent kind constant
     */
    public static final int DAB_VF_KIND_CONSTANT =  8197;

    /**
     * Variable to represent current station index.
     */
    public static final int RADIO_COMMON_INFO_GET_CURRENT_STATION_INDEX = 8198;

    /**
     * Variable to represent EIK key sub.
     */
    public static final int RADIO_EIK_KEY_SUB = 8199;

    /**
     * Variable to represent EIK long key sub.
     */
    public static final int RADIO_EIK_KEY_LONG_SUB = 8200;

    /**
     * Variable to represent EIK key sub result.
     */
    public static final int RADIO_EIK_KEY_SUB_RESULT = 8201;

    /**
     * Variable to represent EIK key sub retry count.
     */
    public static final int RADIO_EIK_KEY_SUB_RETRY = 8202;

    /**
     * Variable to represent the country code value.
     */
    public static final int COUNTRY_CODE = 8203;

    /**
     * Variable to represent emergency alarm settings.
     */
    public static final int VHCL_RADIO_SETUP_EMERGENCY_ALARM = 8204;

    /**
     * Variable to represent emergency alarm settings in radio settings manager.
     */
    public static final int RSM_SET_EMERGENCY_ALARM = 8205;

    /**
     * Variable to represent emergency alarm settings in vehicle service manager.
     */
    public static final int VHCL_VF_SET_EMERGENCY_ALARM_STATUS_AVAILABILITY = 8206;

    /**
     * Variable to represent the update alarm settings.
     */
    public static final int RSM_SET_UPDATE_EMERGENCY_ALARM = 8207;

    /**
     * Variable to represent the market change status in update settings.
     */
    public static final int RADIO_FW_INTERFACE_UPDATE_SETTINGS_MARKET = 8208;

    /**
     * Variable to represent that linking doesn't occur during announcement.
     */
    public static final int NOT_LINKING_TUNE_PS_STATION = 8209;

    /**
     * Variable to represent linking during announcement.
     */
    public static final int LINKING_DURING_ANNOUNCEMENT = 8210;

    /**
     * Variable to represent link status on storing active station info.
     */
    public static final int LINK_STATUS_SET_ACTIVE_SERVICE_ID = 8211;

    /**
     * Variable to represent program info null during linking scenario.
     */
    public static final int SET_ACTIVE_ID_NULL_PROGRAM_INFO = 8212;

    /**
     * Variable to represent called tune ps station.
     */
    public static final int ANNOUNCEMENT_TUNE_PS_STATION = 8213;

    /**
     * Variable to represent end announcement during action wait for same station.
     */
    public static final int ANNOUNCEMENT_END_SAME_STATION_IN_WAIT_STATUS = 8214;

    /**
     * Variable to represent end announcement during action wait for other station.
     */
    public static final int ANNOUNCEMENT_END_OTHER_STATION_IN_WAIT_STATUS = 8215;

    /**
     * Variable to represent system setting service listeners unsubscribe.
     */
    public static final int VHCL_VF_SETTINGS_UNSUBSCRIBED = 8216;

    /**
     * Variable to represent system setting service listeners subscription.
     */
    public static final int VHCL_VF_SETTINGS_SUBSCRIBED = 8217;

    /**
     * Variable to represent the PA ready status
     */
    public static final int RADIO_PA_NOT_READY_RETRY = 8218;
    public static final int RADIO_PA_READY = 8219;
    public static final int RADIO_PA_FAILED = 8220;
    public static final int RADIO_PA_INTERFACE_NULL = 8221;
    public static final int RADIO_PA_ON_RESUME_PA_STATUS = 8222;
    public static final int RADIO_PA_REMOTE_EXCEPTION = 8223;
    public static final int RADIO_PA_NOTIFY_TO_HMI = 8224;

    /**
     * Variable to represent RadioCommon info link status
     */
    public static final int RADIO_COMMON_INFO_GET_DAB_CURRENT_STATION_POS_LINK_STATUS = 8225;
    /**
     * Variable to represent RadioCommon info get DabCurrentStation position index
     */
    public static final int RADIO_COMMON_INFO_GET_DAB_CURRENT_STATION_POS_INDEX = 8226;

    /**
     * Variable to represent Dab alarm
     */
    public static final int VHCL_RADIO_SETUP_DAB_ALARM
            = RADIO_SRV_SR22_HEADER_ID_START + 1;

    /**
     * Variable to represent set Dab alarm to VF
     */
    public static final int VHCL_VF_SET_DAB_ALARM
            = RADIO_SRV_SR22_HEADER_ID_START + 2;

    /**
     * Variable to represent set dab alarm status
     */
    public static final int RSM_SET_DAB_ALARM
            = RADIO_SRV_SR22_HEADER_ID_START + 3;

    /**
     * Variable to represent update dab alarm status
     */
    public static final int RSM_UPDATE_DAB_ALARM
            = RADIO_SRV_SR22_HEADER_ID_START + 4;

    /**
     * Variable to represent time format from notification.
     */
    public static final int VF_RADIO_TIME_FORMAT
            = RADIO_SRV_SR22_HEADER_ID_START + 5;

    /**
     * Variable to represent time format.
     */
    public static final int VF_RADIO_GET_TIME_FORMAT
            = RADIO_SRV_SR22_HEADER_ID_START + 6;

    /**
     * Variable to represent time format exception.
     */
    public static final int VF_RADIO_GET_TIME_FORMAT_EXCEPTION
            = RADIO_SRV_SR22_HEADER_ID_START + 7;

    /**
     * Variable to represent converted epg list
     */
    public static final int RADIO_CNRT_EPG_LIST
            = RADIO_SRV_SR22_HEADER_ID_START + 8;

    /**
     * Variable to represent hour
     */
    public static final int RADIO_INFO_HOUR
            = RADIO_SRV_SR22_HEADER_ID_START + 9;

    /**
     * Variable to represent epg service reason
     */
    public static final int RADIO_FWL_CRRNT_EPG_CHNGD_REASON
            = RADIO_SRV_SR22_HEADER_ID_START + 10;

    /**
     * Variable to represent epg list size
     */
    public static final int RADIO_FW_INF_EPG_LIST_SIZE
            = RADIO_SRV_SR22_HEADER_ID_START + 11;

    /**
     * Variable to represent time format in RadioSettingsManager.
     */
    public static final int RSM_UPDATE_TIME_FORMAT
            = RADIO_SRV_SR22_HEADER_ID_START + 12;

    /**
     * Variable to represent notify EPG list update.
     */
    public static final int RADIO_SRV_HANDLER_NOTIFY_EPG_LIST_UPDATE
            = RADIO_SRV_SR22_HEADER_ID_START + 13;

    /**
     * Variable to represent setCurrentStationInfo.
     */
    public static final int RADIO_SRV_CMNINFO_SET_STATION
            = RADIO_SRV_SR22_HEADER_ID_START + 14;

    /**
     * Variable to represent getEpgServiceId.
     */
    public static final int RADIO_SRV_CMNINFO_GET_STATION
            = RADIO_SRV_SR22_HEADER_ID_START + 15;

    /**
     * Variable to represent setEpgServiceId.
     */
    public static final int RADIO_SRV_CMNINFO_SET_SRVID
            = RADIO_SRV_SR22_HEADER_ID_START + 16;

    /**
     * Variable to represent getTimeFormat.
     */
    public static final int RADIO_SRV_CMNINFO_GET_TIME_FRMT
            = RADIO_SRV_SR22_HEADER_ID_START + 17;

    /**
     * Variable to represent setTimeFormat.
     */
    public static final int RADIO_SRV_CMNINFO_SET_TIME_FRMT
            = RADIO_SRV_SR22_HEADER_ID_START + 18;

    /**
     * Variable to represent setEpgList.
     */
    public static final int RADIO_SRV_CMNINFO_SET_EPG_LIST
            = RADIO_SRV_SR22_HEADER_ID_START + 19;

    /**
     * Variable to represent setOffset
     */
    public static final int RADIO_SRV_CMNINFO_SET_OFFSET
            = RADIO_SRV_SR22_HEADER_ID_START + 20;

    /**
     * Variable to represent getCurrentStationEpgList
     */
    public static final int RADIO_SRV_INTERFACE_EPG_LIST
            = RADIO_SRV_SR22_HEADER_ID_START + 21;

    /**
     * Variable to represent getCurrentTimeFormat
     */
    public static final int RADIO_SRV_INTERFACE_CURT_TME
            = RADIO_SRV_SR22_HEADER_ID_START + 22;

    /**
     * Variable to represent onCurrentEpgChanged
     */
    public static final int RADIO_FWL_CRRNT_EPG_CHNGD
            = RADIO_SRV_SR22_HEADER_ID_START + 23;


    /**
     * Variable to represent updateTunerState call back.
     */
    public static final int RSM_FWL_UP_TUNE_STE
            = RADIO_SRV_SR22_HEADER_ID_START + 24;

    /**
     * Variable to represent requestGetStationList call back.
     */
    public static final int RSM_RBM_REWT_STN
            = RADIO_SRV_SR22_HEADER_ID_START + 25;

    /**
     * Variable to represent station list size
     */
    public static final int RSM_FW_STATN_LIST
            = RADIO_SRV_SR22_HEADER_ID_START + 26;

    /**
     * Variable to represent station list size after sorting
     */
    public static final int RSM_FW_STATN_LIST_AFTR_SORT
            = RADIO_SRV_SR22_HEADER_ID_START + 27;

    /**
     * Variable to represent station list size
     */
    public static final int RSM_RDBND_MNG
            = RADIO_SRV_SR22_HEADER_ID_START + 28;

    /**
     * Variable to represent sort mode send during scan
     */
    public static final int RSM_RQST_SCAN
            = RADIO_SRV_SR22_HEADER_ID_START + 29;

    /**
     * Variable to represent station list size
     */
    public static final int RSM_FW_LISNER_UPDATE_STATION_LIST
            = RADIO_SRV_SR22_HEADER_ID_START + 30;

    /**
     * Variable to represent get station list from south korea
     */
    public static final int RSM_FW_LISNER_GET_STATION_LIST_SK
            = RADIO_SRV_SR22_HEADER_ID_START + 31;

    /**
     * Variable to represent get station list from sort oder change
     */
    public static final int RSM_FW_LISNER_GET_STATION_LIST_SORT_ORDER
            = RADIO_SRV_SR22_HEADER_ID_START + 32;

    /**
     * Variable to represent dd state
     */
    public static final int RADIO_SRV_DD_MGR_GET_JUDGEMENT_STATE_RESTRICTION_STATE
            = RADIO_SRV_SR22_HEADER_ID_START + 33;

    /**
     * Variable to represent binder status when it is null
     */
    public static final int  RADIO_SRV_DRIVER_DISTRACTION_MNGR_SET_BINDER_NULL
            = RADIO_SRV_SR22_HEADER_ID_START + 34;

    /**
     * Variable to represent binder status
     */
    public static final int  RADIO_SRV_DRIVER_DISTRACTION_MNGR_SET_BINDER
            = RADIO_SRV_SR22_HEADER_ID_START + 35;

    /**
     * Variable to represent judgement type of dd
     */
    public static final int  RADIO_SRV_DD_MGR_ON_STATE_CHNGD_JUDGE_TYPE
            = RADIO_SRV_SR22_HEADER_ID_START + 36;

    /**
     * Variable to represent ICPU srv listner
     */
    public static final int  RADIO_SRV_KEY_SNS_MNGR_ICPU_SRV_LSNR_STUB_CPU_COM
            = RADIO_SRV_SR22_HEADER_ID_START + 37;


    /**
     * Variable to represent mute status in external input key
     */
    public static final int  RADIO_SRV_KEY_SNS_STATUS_IN_EXTERNAL_INPUT_KEY
            = RADIO_SRV_SR22_HEADER_ID_START + 38;

    /**
     * Variable to represent init method of keysense manager
     */
    public static final int  RADIO_KEY_SNS_MNGR_INIT
            = RADIO_SRV_SR22_HEADER_ID_START + 39;

    /**
     * Variable to represent unregister method of keysense manager
     */
    public static final int  RADIO_KEY_SNS_MNGR_VOL_UNREG_LSNR
            = RADIO_SRV_SR22_HEADER_ID_START + 40;

    /**
     * Variable to represent get keysense status
     */
    public static final int  RADIO_SRV_MGR_KEY_SENSE_STATUS
            = RADIO_SRV_SR22_HEADER_ID_START + 41;


    /**
     * Variable to represent DAB station list
     */
    public static final int DAB_STATION_LIST = 8227;

    /**
     * Variable to represent DAB current station info
     */
    public static final int DAB_STATION_LIST_INFO = 8228;

    /**
     * Variable to represent DAB station details
     */
    public static final int DAB_STATION_LIST_INFO_DETAILS = 8229;

    /**
     * Variable to represent DAB current station details
     */
    public static final int CURRENT_STATION_LIST_INFO_DETAILS = 8230;

    /**
     * Variable to represent SlideShow Settings type
     */
    public static final int DAB_SLIDE_SHOW_SETTINGS_TYPE = 8231;

    /**
     * Variable to represent SlideShow Settings type
     */
    public static final int RSM_DAB_SLIDE_SHOW_SETTINGS_TYPE = 8232;

    /**
     * Variable to represent SlideShow Settings type
     */
    public static final int RADIO_IMAGE_INFO_HANDLER_NOTIFY_SLIDE_SHOW_SETTINGS_TYPE = 8233;

    /**
     * Variable to represent SlideShow Settings type pass to VF
     */
    public static final int RSM_DAB_SLIDE_SHOW_SETTINGS_TYPE_PASS_TO_VF = 8234;

    /**
     * Variable to represent SlideShow Settings type pass to VF in VFS
     */
    public static final int VFSM_DAB_SLIDE_SHOW_SETTINGS_TYPE_PASS_TO_VF = 8235;

    /**
     * Variable to represent SlideShow Settings type pass to VF in VFS
     */
    public static final int RSERM_GET_SLIDE_SHOW_TYPE_FROM_CACHE = 8236;

}
