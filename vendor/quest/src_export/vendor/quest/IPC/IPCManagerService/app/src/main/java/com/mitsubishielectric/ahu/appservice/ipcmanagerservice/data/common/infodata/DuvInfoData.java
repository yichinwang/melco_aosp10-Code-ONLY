package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import java.util.HashMap;

/**
 * @brief DuvInfoData contains InfoCode for Vehicle Model D-UV(598).
 */
public class DuvInfoData extends DefaultInfoCode {

    /**
     * @breif Default Constructor
     */
    public DuvInfoData() {
        prepareAllDataForDuv();

    }

    /**
     * @brief Method to prepare all data for D-UV 598 Model.
     */
    private void prepareAllDataForDuv() {
        super.prepareDirectionIdList();
        prepareMediaInfoIdList();
        preparePhoneInfoCodeId();
        prepareCenterInfoCodeId();
        prepareLeftArrowInfoCodeId();
        prepareRightArrowInfoCodeId();
        prepareTurnByTurnPictogramId();
        super.prepareTurnByTurnUnit();
    }

    /**
     * @brief Method to return Media actual info id list queue
     */
    @Override
    protected void prepareMediaInfoIdList() {
        mMediaInfoCodeId = new HashMap<>();

        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.FM,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.FM);

        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AM,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.AM);

        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.USB1,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.USB1);

        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.USB2,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.USB2);

        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.USB3,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.USB3);

        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.BLUETOOTH,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.BLUETOOTH);

        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.DAB,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.DAB);

        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.SAT,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.SAT);

        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AUX,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.AUX);

        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.APPS,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.APPS);

        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.ANDROID_AUTO,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.ANDROID_AUTO);

        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.CAR_PLAY,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.APPLE_CAR_PLAY);

        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.BAIDU_CAR_LIFE,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.BAIDU_CAR_LIFE);

        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.MUTE,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.MUTE);

        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.HU_LOCKED,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.LOCKED_RADIO);

        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AUDIO_OFF,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.AUDIO_OFF);

        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.UNKNOWN_SOURCE,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.UNKNOWN_SOURCE);
    }

    /**
     * @brief Method to return Phone Information actual info id list queue.
     */
    @Override
    protected void preparePhoneInfoCodeId() {

        mPhoneInfoCodeId = new HashMap<>();

        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee
                .NO_TEXT, IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.NO_TEXT);

        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee
                .INCOMING_CALL, IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.INCOMING_CALL);

        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .CALL_ACTIVE_OR_CALLING,
                IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.CALL_ACTIVE_OR_CALLING);

        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .PHONE_NAME,
                IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.PHONE_NAME);

        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .CONTACT_NAME_OR_PHONE_NUMBER,
                IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.CONTACT_NAME_OR_PHONE_NUMBER);

        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .SECOND_PHONE_INCOMING_CALL,
                IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.SECOND_PHONE_INCOMING_CALL);

        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .INCOMING_CALL_ON_CARPLAY,
                IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.INCOMING_CALL_ON_CARPLAY);

        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .CALL_ACTIVE_OR_CALLING_ON_CARPLAY,
                IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.CALL_ACTIVE_OR_CALLING_ON_CARPLAY);
    }

    /**
     * @brief Method to return center cluster button actual info id list queue.
     */
    protected void prepareCenterInfoCodeId() {

        mCenterButtonId = new HashMap<>();

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.FM,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AM,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.USB1,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.USB2,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.USB3,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.BLUETOOTH,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.DAB,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.SAT,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AUX,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.ANDROID_AUTO,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.CAR_PLAY,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.BAIDU_CAR_LIFE,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.HU_LOCKED,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.MUTE,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.UNMUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AUDIO_OFF,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.UNKNOWN_SOURCE,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.TRANSFER_CALL_TO_DEVICE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL_ON_CARPLAY,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.TRANSFER_CALL_TO_DEVICE);


        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING_ON_CARPLAY,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.EACALL_TYPE + ""
                        + IpcServiceManagerConstants.ClusterStatus.EA_CALL,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);
    }

    /**
     * @brief Method to return lesft arrow cluster button actual info id list queue.
     */
    protected void prepareLeftArrowInfoCodeId() {

        mLeftArrowId = new HashMap<>();
        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.FM,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PRESET_MINUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AM,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PRESET_MINUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.USB1,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PREVIOUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.USB2,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PREVIOUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.USB3,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PREVIOUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.BLUETOOTH,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PREVIOUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.DAB,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PRESET_MINUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.SAT,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PRESET_MINUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AUX,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.ANDROID_AUTO,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PREVIOUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.CAR_PLAY,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PREVIOUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.BAIDU_CAR_LIFE,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PREVIOUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.HU_LOCKED,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.MUTE,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AUDIO_OFF,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.UNKNOWN_SOURCE,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL_ON_CARPLAY,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);


        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING_ON_CARPLAY,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.EACALL_TYPE + ""
                        + IpcServiceManagerConstants.ClusterStatus.EA_CALL,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);
    }

    /**
     * @brief Method to return right arrow cluster button actual info id in hash map.
     */
    protected void prepareRightArrowInfoCodeId() {

        mRightArrowId = new HashMap<>();

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.FM,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PRESET_PLUS);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AM,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PRESET_PLUS);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.USB1,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.NEXT);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.USB2,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.NEXT);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.USB3,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.NEXT);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.BLUETOOTH,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.NEXT);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.DAB,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PRESET_PLUS);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.SAT,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PRESET_PLUS);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AUX,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.ANDROID_AUTO,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.NEXT);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.CAR_PLAY,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.NEXT);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.BAIDU_CAR_LIFE,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.NEXT);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.HU_LOCKED,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.MUTE,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AUDIO_OFF,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.UNKNOWN_SOURCE,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL_ON_CARPLAY,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING_ON_CARPLAY,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.EACALL_TYPE + ""
                        + IpcServiceManagerConstants.ClusterStatus.EA_CALL,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);
    }

    /**
     * @brief Method to return Turn by Turn actual pictogram id in hash map.
     */
    protected void prepareTurnByTurnPictogramId() {
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.NAV_NOT_ACT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.NAV_NOT_ACT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.FOUR_WAY_GO_LEFT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.FOUR_WAY_GO_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.FOUR_WAY_GO_RIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.FOUR_WAY_GO_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.SLIGHT_LEFT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.SLIGHT_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.SLIGHT_RIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.SLIGHT_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.SHARP_LEFT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.SHARP_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.SHARP_RIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.SHARP_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.KEEP_LEFT_AT_FORK,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.KEEP_LEFT_AT_FORK);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.KEEP_RIGHT_AT_FORK,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.KEEP_RIGHT_AT_FORK);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.PROCEED_STRAIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.PROCEED_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.U_TURN_LEFT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.U_TURN_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.EXIT_SLIGHT_LEFT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.EXIT_SLIGHT_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.EXIT_SLIGHT_RIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.EXIT_SLIGHT_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.EXIT_JUNCTION_LEFT_GO_STRAIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.EXIT_JUNCTION_LEFT_GO_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.EXIT_JUNCTION_RIGHT_GO_STRAIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.EXIT_JUNCTION_RIGHT_GO_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.APPROACHING_DESTINATION,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.APPROACHING_DESTINATION);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.OFF_ROUTE_RECALCULATING,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.OFF_ROUTE_RECALCULATING);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.OFF_ROUTE,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.OFF_ROUTE);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.PROCEED_TO_ROUTE,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.PROCEED_TO_ROUTE);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_N,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.ROUND_ABOUT_N);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_S,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.ROUND_ABOUT_S);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_E,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.ROUND_ABOUT_E);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_W,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.ROUND_ABOUT_W);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_NE,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.ROUND_ABOUT_NE);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_NW,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.ROUND_ABOUT_NW);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_SE,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.ROUND_ABOUT_SE);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_SW,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.ROUND_ABOUT_SW);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.REACHED_DESTINATION,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.REACHED_DESTINATION);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.U_TURN_RIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.U_TURN_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.EXIT_NON_SPECIFIC,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.EXIT_NON_SPECIFIC);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.FOUR_WAY_DIAGONAL_NE_GO_SLIGHT_RIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.FOUR_WAY_DIAGONAL_NE_GO_SLIGHT_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.FOUR_WAY_DIAGONAL_NW_GO_SHARP_LEFT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.FOUR_WAY_DIAGONAL_NW_GO_SHARP_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.FOUR_WAY_DIAGONAL_NE_GO_SHARP_RIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.FOUR_WAY_DIAGONAL_NE_GO_SHARP_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.FOUR_WAY_DIAGONAL_GO_SLIGHT_LEFT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.FOUR_WAY_DIAGONAL_GO_SLIGHT_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.FOUR_WAY_DIAGONAL_NE_GO_STRAIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.FOUR_WAY_DIAGONAL_NE_GO_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.FOUR_WAY_DIAGONAL_NW_GO_STRAIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.FOUR_WAY_DIAGONAL_NW_GO_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_N_RHD,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.ROUND_ABOUT_N_RHD);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_S_RHD,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.ROUND_ABOUT_S_RHD);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_E_RHD,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.ROUND_ABOUT_E_RHD);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_W_RHD,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.ROUND_ABOUT_W_RHD);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_NE_RHD,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.ROUND_ABOUT_NE_RHD);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_NW_RHD,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.ROUND_ABOUT_NW_RHD);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_SE_RHD,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.ROUND_ABOUT_SE_RHD);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ROUND_ABOUT_SW_RHD,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.ROUND_ABOUT_SW_RHD);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.REVERSE_FORK_GO_STRAIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.REVERSE_FORK_GO_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.REVERSE_FORK_GO_SHARP_RIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.REVERSE_FORK_GO_SHARP_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.REVERSE_FORK_GO_SHARP_LEFT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.REVERSE_FORK_GO_SHARP_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.T_JUNCTION_LEFT_GO_STRAIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.T_JUNCTION_LEFT_GO_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.T_JUNCTION_RIGHT_GO_STRAIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.T_JUNCTION_RIGHT_GO_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.T_JUNCTION_RIGHT_GO_RIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.T_JUNCTION_RIGHT_GO_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.T_JUNCTION_LEFT_GO_LEFT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.T_JUNCTION_LEFT_GO_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.MICHIGAN_LEFT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.MICHIGAN_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.ONE_WAY_DO_NOT_ENTER,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.ONE_WAY_DO_NOT_ENTER);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.THREE_WAY_FORK_GO_SLIGHT_RIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.THREE_WAY_FORK_GO_SLIGHT_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.THREE_WAY_FORK_GO_STRAIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.THREE_WAY_FORK_GO_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.THREE_WAY_FORK_GO_SLIGHT_LEFT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.THREE_WAY_FORK_GO_SLIGHT_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.FOUR_WAY_INTERSECTION_GO_STRAIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.FOUR_WAY_INTERSECTION_GO_STRAIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.RIGHT_ON_SERVICE_DRIVE,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.RIGHT_ON_SERVICE_DRIVE);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.HIWAY_SPLIT_GO_LEFT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.HIWAY_SPLIT_GO_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.HIWAY_SPLIT_GO_RIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.HIWAY_SPLIT_GO_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.T_JUNCTION_GO_LEFT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.T_JUNCTION_GO_LEFT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.T_JUNCTION_GO_RIGHT,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.T_JUNCTION_GO_RIGHT);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.TURN_LEFT_2,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.TURN_LEFT_2);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.TURN_LEFT_3,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.TURN_LEFT_3);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.TURN_RIGHT_2,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.TURN_RIGHT_2);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.TURN_RIGHT_3,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.TURN_RIGHT_3);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.DEPART,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.DEPART);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.TAKE_FERRY,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.TAKE_FERRY);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.TAKE_CAR_TRAIN,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.TAKE_CAR_TRAIN);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.RESTRICTED_AREA,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.RESTRICTED_AREA);
        mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.TOLL_GATE,
                IpcServiceManagerConstants.PictogramDataForMxAnd598.TOLL_GATE);
    }

    /**
     * @brief Method to Vehicle Model name
     * @return : vehicle model
     */
    @Override
    public String getModelName() {
        return IpcServiceManagerConstants.VehicleModel.DUV598;
    }
}
