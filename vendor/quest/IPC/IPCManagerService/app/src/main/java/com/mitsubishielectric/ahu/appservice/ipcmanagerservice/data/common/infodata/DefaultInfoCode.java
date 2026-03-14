package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata;

import android.annotation.SuppressLint;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import java.util.HashMap;

public class DefaultInfoCode implements IDataNotifier {
    /**
     * Instance of HashMap to store relation between Media actual info byte code and info given.
     */
    @SuppressLint("UseSparseArrays")
    protected HashMap<Integer, Byte> mMediaInfoCodeId = new HashMap<>();

    /**
     * Instance of HashMap to store relation between direction actual info byte
     * code and info given.
     */
    protected HashMap<String, Byte> mDirectionId = new HashMap<>();

    /**
     * Instance of HashMap to store relation between Phone actual info byte
     * code and info given for vehicle line G.Cherokee.
     */
    @SuppressLint("UseSparseArrays")
    protected HashMap<Integer, Byte> mPhoneInfoCodeId = new HashMap<>();

    /**
     * Instance of HashMap to store relation between Phone browsing actual info byte
     * code and info given.
     */
    @SuppressLint("UseSparseArrays")
    protected HashMap<Integer, Byte> mPhoneBrowsingInfoCodeId = new HashMap<>();

    /**
     * Instance of HashMap to store relation between info code and related center cluster button.
     */
    protected HashMap<String, Byte> mCenterButtonId = new HashMap<>();

    /**
     * Instance of HashMap to store relation between info code and related left arrow cluster button.
     */
    protected HashMap<String, Byte> mLeftArrowId = new HashMap<>();

    /**
     * Instance of HashMap to store relation between info code and related right arrow cluster button.
     */
    protected HashMap<String, Byte> mRightArrowId = new HashMap<>();

    /**
     * Instance of HashMap to store relation between info code and related to Turn By Turn Information.
     */
    protected HashMap<Integer, Byte> mTurnByTurnInfoCodeId = new HashMap<>();

    /**
     * Instance of HashMap to store relation between pictogram id and related to Turn By Turn Information.
     */
    protected HashMap<Integer, String> mTurnByTurnPictogramId = new HashMap<>();

    /**
     * Instance of HashMap to store relation between unit and related to Turn By Turn Information.
     */
    protected HashMap<Integer, Integer> mTurnByTurnUnit = new HashMap<>();

    /**
     * @brief Method to return actual Direction id list queue.
     */
    protected void prepareDirectionIdList() {
        mDirectionId.put(IpcManagerConstants.Direction.NORTH,
                IpcServiceManagerConstants.DirectionId.NORTH);
        mDirectionId.put(IpcManagerConstants.Direction.NORTH_EAST,
                IpcServiceManagerConstants.DirectionId.NORTH_EAST);
        mDirectionId.put(IpcManagerConstants.Direction.EAST,
                IpcServiceManagerConstants.DirectionId.EAST);
        mDirectionId.put(IpcManagerConstants.Direction.SOUTH_EAST,
                IpcServiceManagerConstants.DirectionId.SOUTH_EAST);
        mDirectionId.put(IpcManagerConstants.Direction.SOUTH,
                IpcServiceManagerConstants.DirectionId.SOUTH);
        mDirectionId.put(IpcManagerConstants.Direction.SOUTH_WEST,
                IpcServiceManagerConstants.DirectionId.SOUTH_WEST);
        mDirectionId.put(IpcManagerConstants.Direction.WEST,
                IpcServiceManagerConstants.DirectionId.WEST);
        mDirectionId.put(IpcManagerConstants.Direction.NORTH_WEST,
                IpcServiceManagerConstants.DirectionId.NORTH_WEST);
        mDirectionId.put(IpcManagerConstants.BevDirection.SNA,
                IpcServiceManagerConstants.DirectionId.SNA);
    }

    /**
     * @brief Method to return Media actual info id list queue
     */
    protected void prepareMediaInfoIdList() {
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                IpcServiceManagerConstants.MediaInfoCodeId.CLEAR_AUDIO);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.SEEKING,
                IpcServiceManagerConstants.MediaInfoCodeId.SEEKING);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.FM,
                IpcServiceManagerConstants.MediaInfoCodeId.FM);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AM,
                IpcServiceManagerConstants.MediaInfoCodeId.AM);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.USB1,
                IpcServiceManagerConstants.MediaInfoCodeId.USB1);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.USB2,
                IpcServiceManagerConstants.MediaInfoCodeId.USB2);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.BLUETOOTH,
                IpcServiceManagerConstants.MediaInfoCodeId.BLUETOOTH);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.IPOD,
                IpcServiceManagerConstants.MediaInfoCodeId.IPOD);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AUX,
                IpcServiceManagerConstants.MediaInfoCodeId.AUX);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.OTHER,
                IpcServiceManagerConstants.MediaInfoCodeId.CLEAR_AUDIO);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.ANDROID_AUTO,
                IpcServiceManagerConstants.MediaInfoCodeId.ANDROID_AUTO);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.CAR_PLAY,
                IpcServiceManagerConstants.MediaInfoCodeId.APPLE_CAR_PLAY);
    }

    /**
     * @brief Method to return Phone info actual info id list queue.
     */
    protected void preparePhoneInfoCodeId() {
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCode.CLEAR_PHONE,
                IpcServiceManagerConstants.PhoneInfoCodeId.CLEAR_PHONE);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCode.PHONE_READY,
                IpcServiceManagerConstants.PhoneInfoCodeId.PHONE_READY);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCode.PHONE_DISCONNECTED,
                IpcServiceManagerConstants.PhoneInfoCodeId.PHONE_DISCONNECTED);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCode.INCOMING_CALL,
                IpcServiceManagerConstants.PhoneInfoCodeId.INCOMING_CALL);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCode.OUTGOING_CALL,
                IpcServiceManagerConstants.PhoneInfoCodeId.OUTGOING_CALL);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCode.ACTIVE_CALL,
                IpcServiceManagerConstants.PhoneInfoCodeId.ACTIVE_CALL);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCode.CALL_HELD,
                IpcServiceManagerConstants.PhoneInfoCodeId.CALL_HELD);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCode.CALL_ENDED,
                IpcServiceManagerConstants.PhoneInfoCodeId.CALL_ENDED);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCode
                        .DOUBLE_CALL_FIRST_ACTIVE_SECOND_INCOMING,
                IpcServiceManagerConstants.PhoneInfoCodeId
                        .DOUBLE_CALL_FIRST_ACTIVE_SECOND_INCOMING);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCode
                        .DOUBLE_CALL_FIRST_OUTGOING_SECOND_HELD,
                IpcServiceManagerConstants.PhoneInfoCodeId
                        .DOUBLE_CALL_FIRST_OUTGOING_SECOND_HELD);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCode
                        .DOUBLE_CALL_FIRST_ACTIVE_SECOND_HELD,
                IpcServiceManagerConstants.PhoneInfoCodeId
                        .DOUBLE_CALL_FIRST_ACTIVE_SECOND_HELD);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCode
                        .DOUBLE_CALL_FIRST_INCOMING_SECOND_HELD,
                IpcServiceManagerConstants.PhoneInfoCodeId
                        .DOUBLE_CALL_FIRST_INCOMING_SECOND_HELD);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCode
                        .DOUBLE_CALL_FIRST_ACTIVE_SECOND_ENDED,
                IpcServiceManagerConstants.PhoneInfoCodeId
                        .DOUBLE_CALL_FIRST_ACTIVE_SECOND_ENDED);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCode
                        .DOUBLE_CALL_FIRST_INCOMING_SECOND_OUTGOING,
                IpcServiceManagerConstants.PhoneInfoCodeId
                        .DOUBLE_CALL_FIRST_INCOMING_SECOND_OUTGOING);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCode.OTHER,
                IpcServiceManagerConstants.PhoneInfoCodeId.CLEAR_PHONE);
    }

    /**
     * @brief Method to return Phone browsing actual info id list queue.
     */
    protected void preparePhoneBrowsingInfoCodeId() {
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .CLEAR_BROWSING,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.CLEAR_BROWSING);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .FULL_LIST_LAST_CALL,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.FULL_LIST_LAST_CALL);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .UPDATE_ROW_LAST_CALL,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.UPDATE_ROW_LAST_CALL);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .LAST_MULTI_FRAME_LAST_CALL,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.LAST_MULTI_FRAME_LAST_CALL);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .INFORMATION_NOT_AVAILABLE,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.INFORMATION_NOT_AVAILABLE);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .EMPTY_CALL_LIST,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.EMPTY_CALL_LIST);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .SHOW_BROWSING,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.SHOW_BROWSING);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .EXIT_BROWSING,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.EXIT_BROWSING);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .OTHER,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.CLEAR_BROWSING);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .FULL_LIST_FAVOURITE,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.FULL_LIST_FAVOURITE);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .UPDATE_ROW_FAVOURITE,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.UPDATE_ROW_FAVOURITE);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .LAST_MULTIFRAME_FAVOURITE,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.LAST_MULTIFRAME_FAVOURITE);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .EMPTY_FAVOURITE_LIST,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.EMPTY_FAVOURITE_LIST);
    }

    /**
     * @brief Method to return Turn by Turn actual info id in hash map.
     */
    protected void prepareTurnByTurnInfoCodeId() {
        mTurnByTurnInfoCodeId.put(IpcManagerConstants.NavigationInfoCode.CLEAR_NAVIGATION,
                IpcServiceManagerConstants.NavigationInfoCodeId.CLEAR_NAVIGATION);
        mTurnByTurnInfoCodeId.put(IpcManagerConstants.NavigationInfoCode.NAVIGATION,
                IpcServiceManagerConstants.NavigationInfoCodeId.NAVIGATION);
    }

    /**
     * @brief Method to return Turn by Turn actual pictogram id in hash map.
     */
    protected void prepareTurnByTurnPictogramId() {
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.NAV_NOT_ACT,
                IpcServiceManagerConstants.PictogramData.NAV_NOT_ACT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.FOUR_WAY_GO_LEFT,
                IpcServiceManagerConstants.PictogramData.FOUR_WAY_GO_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.FOUR_WAY_GO_RIGHT,
                IpcServiceManagerConstants.PictogramData.FOUR_WAY_GO_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.SLIGHT_LEFT,
                IpcServiceManagerConstants.PictogramData.SLIGHT_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.SLIGHT_RIGHT,
                IpcServiceManagerConstants.PictogramData.SLIGHT_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.SHARP_LEFT,
                IpcServiceManagerConstants.PictogramData.SHARP_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.SHARP_RIGHT,
                IpcServiceManagerConstants.PictogramData.SHARP_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.KEEP_LEFT_AT_FORK,
                IpcServiceManagerConstants.PictogramData.KEEP_LEFT_AT_FORK);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.KEEP_RIGHT_AT_FORK,
                IpcServiceManagerConstants.PictogramData.KEEP_RIGHT_AT_FORK);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.PROCEED_STRAIGHT,
                IpcServiceManagerConstants.PictogramData.PROCEED_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.U_TURN_LEFT,
                IpcServiceManagerConstants.PictogramData.U_TURN_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.EXIT_SLIGHT_LEFT,
                IpcServiceManagerConstants.PictogramData.EXIT_SLIGHT_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.EXIT_SLIGHT_RIGHT,
                IpcServiceManagerConstants.PictogramData.EXIT_SLIGHT_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.EXIT_JUNCTION_LEFT_GO_STRAIGHT,
                IpcServiceManagerConstants.PictogramData.EXIT_JUNCTION_LEFT_GO_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.EXIT_JUNCTION_RIGHT_GO_STRAIGHT,
                IpcServiceManagerConstants.PictogramData.EXIT_JUNCTION_RIGHT_GO_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.APPROACHING_DESTINATION,
                IpcServiceManagerConstants.PictogramData.APPROACHING_DESTINATION);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.OFF_ROUTE_RECALCULATING,
                IpcServiceManagerConstants.PictogramData.OFF_ROUTE_RECALCULATING);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.OFF_ROUTE,
                IpcServiceManagerConstants.PictogramData.OFF_ROUTE);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.PROCEED_TO_ROUTE,
                IpcServiceManagerConstants.PictogramData.PROCEED_TO_ROUTE);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_N,
                IpcServiceManagerConstants.PictogramData.ROUND_ABOUT_N);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_S,
                IpcServiceManagerConstants.PictogramData.ROUND_ABOUT_S);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_E,
                IpcServiceManagerConstants.PictogramData.ROUND_ABOUT_E);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_W,
                IpcServiceManagerConstants.PictogramData.ROUND_ABOUT_W);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_NE,
                IpcServiceManagerConstants.PictogramData.ROUND_ABOUT_NE);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_NW,
                IpcServiceManagerConstants.PictogramData.ROUND_ABOUT_NW);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_SE,
                IpcServiceManagerConstants.PictogramData.ROUND_ABOUT_SE);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_SW,
                IpcServiceManagerConstants.PictogramData.ROUND_ABOUT_SW);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.REACHED_DESTINATION,
                IpcServiceManagerConstants.PictogramData.REACHED_DESTINATION);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.U_TURN_RIGHT,
                IpcServiceManagerConstants.PictogramData.U_TURN_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.EXIT_NON_SPECIFIC,
                IpcServiceManagerConstants.PictogramData.EXIT_NON_SPECIFIC);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.FOUR_WAY_DIAGONAL_NE_GO_SLIGHT_RIGHT,
                IpcServiceManagerConstants.PictogramData.FOUR_WAY_DIAGONAL_NE_GO_SLIGHT_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.FOUR_WAY_DIAGONAL_NW_GO_SHARP_LEFT,
                IpcServiceManagerConstants.PictogramData.FOUR_WAY_DIAGONAL_NW_GO_SHARP_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.FOUR_WAY_DIAGONAL_NE_GO_SHARP_RIGHT,
                IpcServiceManagerConstants.PictogramData.FOUR_WAY_DIAGONAL_NE_GO_SHARP_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.FOUR_WAY_DIAGONAL_GO_SLIGHT_LEFT,
                IpcServiceManagerConstants.PictogramData.FOUR_WAY_DIAGONAL_GO_SLIGHT_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.FOUR_WAY_DIAGONAL_NE_GO_STRAIGHT,
                IpcServiceManagerConstants.PictogramData.FOUR_WAY_DIAGONAL_NE_GO_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.FOUR_WAY_DIAGONAL_NW_GO_STRAIGHT,
                IpcServiceManagerConstants.PictogramData.FOUR_WAY_DIAGONAL_NW_GO_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_N_RHD,
                IpcServiceManagerConstants.PictogramData.ROUND_ABOUT_N_RHD);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_S_RHD,
                IpcServiceManagerConstants.PictogramData.ROUND_ABOUT_S_RHD);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_E_RHD,
                IpcServiceManagerConstants.PictogramData.ROUND_ABOUT_E_RHD);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_W_RHD,
                IpcServiceManagerConstants.PictogramData.ROUND_ABOUT_W_RHD);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_NE_RHD,
                IpcServiceManagerConstants.PictogramData.ROUND_ABOUT_NE_RHD);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_NW_RHD,
                IpcServiceManagerConstants.PictogramData.ROUND_ABOUT_NW_RHD);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_SE_RHD,
                IpcServiceManagerConstants.PictogramData.ROUND_ABOUT_SE_RHD);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_SW_RHD,
                IpcServiceManagerConstants.PictogramData.ROUND_ABOUT_SW_RHD);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.REVERSE_FORK_GO_STRAIGHT,
                IpcServiceManagerConstants.PictogramData.REVERSE_FORK_GO_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.REVERSE_FORK_GO_SHARP_RIGHT,
                IpcServiceManagerConstants.PictogramData.REVERSE_FORK_GO_SHARP_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.REVERSE_FORK_GO_SHARP_LEFT,
                IpcServiceManagerConstants.PictogramData.REVERSE_FORK_GO_SHARP_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.T_JUNCTION_LEFT_GO_STRAIGHT,
                IpcServiceManagerConstants.PictogramData.T_JUNCTION_LEFT_GO_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.T_JUNCTION_RIGHT_GO_STRAIGHT,
                IpcServiceManagerConstants.PictogramData.T_JUNCTION_RIGHT_GO_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.T_JUNCTION_RIGHT_GO_RIGHT,
                IpcServiceManagerConstants.PictogramData.T_JUNCTION_RIGHT_GO_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.T_JUNCTION_LEFT_GO_LEFT,
                IpcServiceManagerConstants.PictogramData.T_JUNCTION_LEFT_GO_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.MICHIGAN_LEFT,
                IpcServiceManagerConstants.PictogramData.MICHIGAN_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ONE_WAY_DO_NOT_ENTER,
                IpcServiceManagerConstants.PictogramData.ONE_WAY_DO_NOT_ENTER);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.THREE_WAY_FORK_GO_SLIGHT_RIGHT,
                IpcServiceManagerConstants.PictogramData.THREE_WAY_FORK_GO_SLIGHT_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.THREE_WAY_FORK_GO_STRAIGHT,
                IpcServiceManagerConstants.PictogramData.THREE_WAY_FORK_GO_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.THREE_WAY_FORK_GO_SLIGHT_LEFT,
                IpcServiceManagerConstants.PictogramData.THREE_WAY_FORK_GO_SLIGHT_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.FOUR_WAY_INTERSECTION_GO_STRAIGHT,
                IpcServiceManagerConstants.PictogramData.FOUR_WAY_INTERSECTION_GO_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.RIGHT_ON_SERVICE_DRIVE,
                IpcServiceManagerConstants.PictogramData.RIGHT_ON_SERVICE_DRIVE);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.HIWAY_SPLIT_GO_LEFT,
                IpcServiceManagerConstants.PictogramData.HIWAY_SPLIT_GO_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.HIWAY_SPLIT_GO_RIGHT,
                IpcServiceManagerConstants.PictogramData.HIWAY_SPLIT_GO_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.T_JUNCTION_GO_LEFT,
                IpcServiceManagerConstants.PictogramData.T_JUNCTION_GO_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.T_JUNCTION_GO_RIGHT,
                IpcServiceManagerConstants.PictogramData.T_JUNCTION_GO_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.TURN_LEFT_2,
                IpcServiceManagerConstants.PictogramData.TURN_LEFT_2);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.TURN_LEFT_3,
                IpcServiceManagerConstants.PictogramData.TURN_LEFT_3);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.TURN_RIGHT_2,
                IpcServiceManagerConstants.PictogramData.TURN_RIGHT_2);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.TURN_RIGHT_3,
                IpcServiceManagerConstants.PictogramData.TURN_RIGHT_3);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.DEPART,
                IpcServiceManagerConstants.PictogramData.DEPART);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.TAKE_FERRY,
                IpcServiceManagerConstants.PictogramData.TAKE_FERRY);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.TAKE_CAR_TRAIN,
                IpcServiceManagerConstants.PictogramData.TAKE_CAR_TRAIN);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.RESTRICTED_AREA,
                IpcServiceManagerConstants.PictogramData.RESTRICTED_AREA);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.TOLL_GATE,
                IpcServiceManagerConstants.PictogramData.TOLL_GATE);
    }

    /**
     * @brief Method to return Turn by Turn unit in hash map.
     */
    protected void prepareTurnByTurnUnit() {
        mTurnByTurnUnit.put(IpcManagerConstants.NavigationTbtUnit.NO_UNITS,
                IpcServiceManagerConstants.NavigationTbtUnit.NO_UNITS);
        mTurnByTurnUnit.put(IpcManagerConstants.NavigationTbtUnit.MILE,
                IpcServiceManagerConstants.NavigationTbtUnit.MILE);
        mTurnByTurnUnit.put(IpcManagerConstants.NavigationTbtUnit.FEET,
                IpcServiceManagerConstants.NavigationTbtUnit.FEET);
        mTurnByTurnUnit.put(IpcManagerConstants.NavigationTbtUnit.KM,
                IpcServiceManagerConstants.NavigationTbtUnit.KM);
        mTurnByTurnUnit.put(IpcManagerConstants.NavigationTbtUnit.METER,
                IpcServiceManagerConstants.NavigationTbtUnit.METER);
        mTurnByTurnUnit.put(IpcManagerConstants.NavigationTbtUnit.YARD,
                IpcServiceManagerConstants.NavigationTbtUnit.YARD);
    }

    /**
     * @brief Method to direction infocode
     * @return : direction infocode
     */
    @Override
    public Byte getDirectionInfoCode(String info) {
        return mDirectionId.get(info);
    }

    /**
     * @brief Method to Media infocode
     * @return : media infocode
     */
    @Override
    public Byte getMediaInfoCode(Integer info) {
        return mMediaInfoCodeId.get(info);
    }

    /**
     * @brief Method to Phone infocode
     * @return : phone infocode
     */
    @Override
    public Byte getPhoneInfoCode(Integer info) {
        return mPhoneInfoCodeId.get(info);
    }

    /**
     * @brief Method to Phone Browsing infocode
     * @return : phone browsing infocode
     */
    @Override
    public Byte getPhoneBrowsingInfoCode(Integer info) {
        return mPhoneBrowsingInfoCodeId.get(info);
    }

    /**
     * @brief Method to center cluster button infocode
     * @return : Center cluster button infocode
     */
    @Override
    public Byte getCenterClusterButtonInfoCode(String info) {
        return mCenterButtonId.get(info);
    }

    /**
     * @brief Method to left arrow cluster button infocode
     * @return : left arrow cluster button infocode
     */
    @Override
    public Byte getLeftArrowClusterButtonInfoCode(String info) {
        return mLeftArrowId.get(info);
    }

    /**
     * @brief Method to left arrow cluster button infocode
     * @return : right arrow cluster button infocode
     */
    @Override
    public Byte getRightArrowClusterButtonInfoCode(String info) {
        return mRightArrowId.get(info);
    }

    /**
     * @brief Method to get Turn by Turn Navigation infocode
     * @return : Turn By Turn infocode
     */
    @Override
    public Byte getTurnByTurnInfoCode(int info) {
        return mTurnByTurnInfoCodeId.get(info);
    }

    /**
     * @return : Turn By Turn pictogram id
     * @brief Method to get Turn by Turn Pictogram Id
     */
    @Override
    public String getTurnByTurnPictogramId(int info) {
        return mTurnByTurnPictogramId.get(info);
    }

    /**
     * @brief Method to get Vehicle Model name.
     * @return : String vehicle model name.
     */
    @Override
    public String getModelName() {
        return IpcServiceManagerConstants.VehicleModel.INVALID;
    }

    /**
     * @param unit tbt unit id
     * @return tbt unit value
     * @brief Method to get Tbt unit
     */
    @Override
    public int getTbtUnit(int unit) {
        return mTurnByTurnUnit.get(unit);
    }

}
