/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import static android.text.TextUtils.getLayoutDirectionFromLocale;
import static android.view.View.LAYOUT_DIRECTION_RTL;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.ASSIST_CALL_ENDED;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.BUB_DOWN_FAIL_TEXT_1;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.BUB_DOWN_FAIL_TEXT_2;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.BUB_DOWN_FAIL_TITLE;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.BUB_MAINTENANCE_FAIL_TEXT_1;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.BUB_MAINTENANCE_FAIL_TEXT_2;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.BUB_MAINTENANCE_FAIL_TEXT_3;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.BUB_MAINTENANCE_FAIL_TITLE;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.CALL_APP_PACKAGE;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.EMERGENCY_ASSIST_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.EMERGENCY_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.EMERGENCY_CALL_ASSIST;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.EMERGENCY_CALL_ASSIST_SEC_TXT;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.EMERGENCY_CALL_HELP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.EMERGENCY_CALL_HELP_SEC_TXT;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.EMERGENCY_CALL_POPUP_DISPLAY_TIME;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.EMERGENCY_CALL_SOS;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.EMERGENCY_CALL_SOS_SEC_TXT;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.EMPTY_STRING;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.GPS_FAIL_TEXT_1;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.GPS_FAIL_TEXT_2;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.GPS_FAIL_TEXT_3;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.GPS_FAIL_TITLE;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.HMI_COMMON_RESOURCES_PACKAGE;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.INVALID_LAYOUT_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.LEGISLATIVE_CALL_START_DISPLAY_TIME;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.LEGISLATIVE_CALL_START_HELP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.LEGISLATIVE_CALL_START_PRIO;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.LEGISLATIVE_CALL_START_SOS;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.PHONE_BUTTON_OK;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.SOS_FAIL_TEXT_1;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.SOS_FAIL_TEXT_2;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.SOS_FAIL_TITLE;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.STRING_TYPE_IDENTIFIER;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.SYSTEM_FAIL_TEXT_1;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.SYSTEM_FAIL_TEXT_2;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.SYSTEM_FAIL_TITLE;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_POPUP_INTENT_ACTION_EXTRA;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_POPUP_INTENT_ACTION_SOS_FAIL_STS_POPUP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_POPUP_INTENT_BUB_DOWN_FAIL_STS_POPUP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_POPUP_INTENT_BUB_MAINTENANCE_FAIL_STS_POPUP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_POPUP_INTENT_CLOSE_FEATURE_NOT_AVAILABLE;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_POPUP_INTENT_GPS_FAIL_STS_POPUP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_POPUP_INTENT_SYSTEM_FAIL_STS_POPUP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_POPUP_INTENT_WIFI_FAIL_STS_POPUP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_POPUP_LEGISLATIVE_CALL_START;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_STATUS_BAR_POPUP_ACTION;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.WIFI_FAIL_TEXT_1;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.WIFI_FAIL_TEXT_2;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.WIFI_FAIL_TITLE;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.text.TextUtils;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.tbm.R;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EECallButtonVariant;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EMarketArea;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;

import java.util.Locale;

/**
 * This class is responsible for create PopupData according to internal PopupId
 */
public final class PopupDataBuilder implements IPopupDataStorage {

    private static final int CALL_STATE_POPUP_PRIORITY = 8;
    private final String mPackageName;
    private final Context mContext;
    private final EDisplayType mDisplayType;
    private final EECallButtonVariant mCallButtonVariant;
    private final EMarketArea mMarketArea;
    private final Point mPoint = new Point(0, 0);

    public PopupDataBuilder(Context context, EDisplayType displayType,
            EECallButtonVariant callButtonVariant, EMarketArea marketArea) {
        mPackageName = context.getPackageName();
        mContext = context;
        mDisplayType = displayType;
        mCallButtonVariant = callButtonVariant;
        mMarketArea = marketArea;
    }

    @Override
    public PopupData getTbmErrorPopupData(InternalPopupNames popupName, int sequenceNumber) {
        boolean backLightOn = false;
        boolean backLightOff = false;
        boolean failStsPopup = true;
        String intentAction = EMPTY_STRING;
        int popupLayoutId = INVALID_LAYOUT_ID;
        TbmPopupConstants.IconState iconState = TbmPopupConstants.IconState.UNKNOWN_STATE;

        switch (popupName) {
            case SOS_FAIL_STS_POPUP:
                backLightOn = true;
                backLightOff = true;
                popupLayoutId = R.layout.one_button_popup_with_three_message_tbm;
                intentAction = TBM_POPUP_INTENT_ACTION_SOS_FAIL_STS_POPUP;
                break;

            case BUB_MAINTENANCE_FAIL_STS_POPUP:
                popupLayoutId = R.layout.one_button_popup_with_three_message_tbm;
                intentAction = TBM_POPUP_INTENT_BUB_MAINTENANCE_FAIL_STS_POPUP;
                break;

            case BUB_DOWN_FAIL_STS_POPUP:
                popupLayoutId = R.layout.one_button_popup_with_three_message_tbm;
                intentAction = TBM_POPUP_INTENT_BUB_DOWN_FAIL_STS_POPUP;
                break;

            case WIFI_FAIL_STS_POPUP:
                popupLayoutId = R.layout.one_button_popup_with_three_message_tbm;
                intentAction = TBM_POPUP_INTENT_WIFI_FAIL_STS_POPUP;
                break;

            case GPS_FAIL_STS_POPUP:
                popupLayoutId = R.layout.one_button_popup_with_three_message_tbm;
                intentAction = TBM_POPUP_INTENT_GPS_FAIL_STS_POPUP;
                break;

            case SYSTEM_FAIL_STS_POPUP:
                backLightOn = true;
                backLightOff = true;
                popupLayoutId = R.layout.one_button_popup_with_three_message_tbm;
                intentAction = TBM_POPUP_INTENT_SYSTEM_FAIL_STS_POPUP;
                break;

            case FEATURE_NOT_AVAILABLE_ASSIST_CALL:
                popupLayoutId = R.layout.one_button_popup_centered_two_message;
                iconState = TbmPopupConstants.IconState.DISABLED_BY_ACALL;
                failStsPopup = false;
                break;
            case FEATURE_NOT_AVAILABLE_EMERGENCY_CALL:
                popupLayoutId = R.layout.one_button_popup_centered_two_message;
                iconState = TbmPopupConstants.IconState.DISABLED_BY_ECALL;
                failStsPopup = false;
                break;

            case ASSIST_ENDED_UPON_LEGISLATIVE_SOS_START:
                popupLayoutId = R.layout.fragment_popup_call_active;
                failStsPopup = false;
                break;

            default:
                break;
        }

        PopupData popupData = null;
        if (popupLayoutId != INVALID_LAYOUT_ID) {
            ExtPopupReqInfo popupInfo;
            if (iconState == TbmPopupConstants.IconState.UNKNOWN_STATE) {
                if (failStsPopup) {
                    popupInfo = getExtPopupReqInfo(popupLayoutId, sequenceNumber, intentAction);
                    popupInfo.setShowPriority(EErrorPopupPriority.fromPopupName(popupName));
                    setTbmErrorPopupText(popupName, popupInfo);
                    postProcessPopupLayout(popupName, popupInfo);
                } else {
                    popupInfo = getAssistEndedUponSosStartPopup(popupLayoutId, sequenceNumber);
                }
            } else {
                popupInfo = getFeatureNotAvailableReqInfo(popupLayoutId, sequenceNumber, iconState);
            }
            popupData = new PopupData(backLightOn, backLightOff, popupLayoutId, popupInfo);
        }
        return popupData;
    }

    @Override
    public PopupData getCallStatePopupData(InternalPopupNames popupName) {
        int layoutId = INVALID_LAYOUT_ID;
        switch (popupName) {
            case SOS_CALL_IN_PROGRESS:
                layoutId = R.layout.sos_call_in_progress_popup;
                break;
            case SOS_CALL_ENDED:
                layoutId = R.layout.sos_call_ended_popup;
                break;
            case SOS_CALL_ERROR:
                layoutId = R.layout.sos_call_error_popup;
                break;
            case SOS_CALL_FAILED:
                layoutId = R.layout.sos_call_failed_popup;
                break;
            case SOS_CALL_IN_PROGRESS_NATIONAL:
                layoutId = R.layout.sos_call_in_progress_national_popup;
                break;
            case SOS_CALL_FEATURE_NOT_AVAILABLE:
                layoutId = R.layout.sos_call_unavailable_popup;
                break;
            case SOS_CALL_RETRYING:
                layoutId = R.layout.sos_call_retrying_popup;
                break;
            case ASSIST_CALL_IN_PROGRESS:
                layoutId = R.layout.assist_call_in_progress_popup;
                break;
            case ASSIST_CALL_ENDED:
                layoutId = R.layout.assist_call_ended_popup;
                break;
            case ASSIST_CALL_FAILED:
                layoutId = R.layout.assist_call_failed_popup;
                break;
            case ASSIST_CALL_RETRYING:
                layoutId = R.layout.assist_call_retrying_popup;
                break;
            default:
                break;
        }

        PopupData popupData = null;
        if (layoutId != INVALID_LAYOUT_ID) {
            ExtPopupReqInfo popupInfo = getCallStatePopupReqInfo(layoutId,
                    popupName.getIntentData());
            postProcessPopupLayout(popupName, popupInfo);
            popupData = new PopupData(false, false, layoutId, popupInfo);
        }
        return popupData;
    }

    @Override
    public PopupData getFullScreenPopup(InternalPopupNames popupName, int sequenceNumber) {
        String intentAction = "";
        int popupLayoutId = INVALID_LAYOUT_ID;
        int textViewId = R.id.text_view_base_popup_first_message;
        int stringResourceId = INVALID_LAYOUT_ID;
        switch (popupName) {
            case SOS_FAIL_STS_POPUP:
                popupLayoutId = R.layout.user_off_popup_full_screen;
                stringResourceId = hmi.common.resources.R.string.tbm_sos_call_popup;
                intentAction = TBM_POPUP_INTENT_ACTION_SOS_FAIL_STS_POPUP;
                break;
            case SYSTEM_FAIL_STS_POPUP:
                popupLayoutId = R.layout.user_off_popup_full_screen;
                stringResourceId = hmi.common.resources.R.string.tbm_system_fail_popup;
                intentAction = TBM_POPUP_INTENT_SYSTEM_FAIL_STS_POPUP;
                break;
            default:
                break;
        }
        PopupData popupData = null;
        if (popupLayoutId != INVALID_LAYOUT_ID) {
            ExtPopupReqInfo popupInfo = getExtPopupReqInfo(popupLayoutId,
                    sequenceNumber, intentAction);
            popupInfo.setShowPriority(
                    EErrorPopupPriority.ERROR_POPUP_DEFAULT_PRIORITY.getPriority());
            String popupMessage = mContext.getResources().getString(stringResourceId);
            RemoteViews remoteViews = popupInfo.getContent();
            remoteViews.setTextViewText(textViewId, popupMessage);
            popupInfo.setContent(remoteViews);
            popupInfo.setDisplayPosition(mPoint, true);
            postProcessPopupLayout(popupName, popupInfo);
            popupData = new PopupData(true, true, popupLayoutId, popupInfo);
        }
        return popupData;
    }

    private void setTbmErrorPopupText(InternalPopupNames popupName, ExtPopupReqInfo popupInfo) {
        String titleText = EMPTY_STRING;
        String messageFirstText = EMPTY_STRING;
        String messageSecondText = EMPTY_STRING;
        String messageThirdText = EMPTY_STRING;

        switch (popupName) {
            case SOS_FAIL_STS_POPUP:
                titleText = getResourceString(SOS_FAIL_TITLE);
                messageFirstText = getResourceString(SOS_FAIL_TEXT_1);
                messageSecondText = getResourceString(SOS_FAIL_TEXT_2);
                break;
            case SYSTEM_FAIL_STS_POPUP:
                titleText = getResourceString(SYSTEM_FAIL_TITLE);
                messageFirstText = getResourceString(SYSTEM_FAIL_TEXT_1);
                messageSecondText = getResourceString(SYSTEM_FAIL_TEXT_2);
                break;
            case BUB_DOWN_FAIL_STS_POPUP:
                titleText = getResourceString(BUB_DOWN_FAIL_TITLE);
                messageFirstText = getResourceString(BUB_DOWN_FAIL_TEXT_1);
                messageSecondText = getResourceString(BUB_DOWN_FAIL_TEXT_2);
                break;
            case BUB_MAINTENANCE_FAIL_STS_POPUP:
                titleText = getResourceString(BUB_MAINTENANCE_FAIL_TITLE);
                messageFirstText = getResourceString(BUB_MAINTENANCE_FAIL_TEXT_1);
                messageSecondText = getResourceString(BUB_MAINTENANCE_FAIL_TEXT_2);
                messageThirdText = getResourceString(BUB_MAINTENANCE_FAIL_TEXT_3);
                break;
            case GPS_FAIL_STS_POPUP:
                titleText = getResourceString(GPS_FAIL_TITLE);
                messageFirstText = getResourceString(GPS_FAIL_TEXT_1);
                messageSecondText = getResourceString(GPS_FAIL_TEXT_2);
                messageThirdText = getResourceString(GPS_FAIL_TEXT_3);
                break;
            case WIFI_FAIL_STS_POPUP:
                titleText = getResourceString(WIFI_FAIL_TITLE);
                messageFirstText = getResourceString(WIFI_FAIL_TEXT_1);
                messageSecondText = getResourceString(WIFI_FAIL_TEXT_2);
                break;
            default:
                break;
        }

        String ok = getResourceString(PHONE_BUTTON_OK);
        RemoteViews remoteViews = popupInfo.getContent();
        remoteViews.setTextViewText(R.id.text_view_title, titleText);
        remoteViews.setTextViewText(R.id.text_view_message, messageFirstText);
        remoteViews.setTextViewText(R.id.text_view_message1, messageFirstText);
        remoteViews.setTextViewText(R.id.text_view_message2, messageSecondText);
        if (TextUtils.isEmpty(messageThirdText)) {
            remoteViews.setViewVisibility(R.id.text_view_message3, View.INVISIBLE);
        } else {
            remoteViews.setTextViewText(R.id.text_view_message3, messageThirdText);
        }
        remoteViews.setTextViewText(R.id.button_one, ok);
    }

    private void postProcessPopupLayout(InternalPopupNames popupName,
            ExtPopupReqInfo popupInfo) {
        int textViewId = INVALID_LAYOUT_ID;
        int stringResourceId = INVALID_LAYOUT_ID;
        switch (popupName) {
            case SOS_FAIL_STS_POPUP:
                textViewId = (mDisplayType == EDisplayType.DISPLAY_8_4
                        || mDisplayType == EDisplayType.DISPLAY_10_1_LANDSCAPE)
                        ? R.id.text_view_message1 : R.id.text_view_message;
                stringResourceId = hmi.common.resources.R.string.tbm_help_call_popup;
                break;
            case BUB_DOWN_FAIL_STS_POPUP:
            case BUB_MAINTENANCE_FAIL_STS_POPUP:
                textViewId = R.id.text_view_message2;
                stringResourceId = hmi.common.resources.R.string.tbm_bub_fail_message_help;
                break;
            case SOS_CALL_ENDED:
            case SOS_CALL_ERROR:
            case SOS_CALL_FAILED:
            case SOS_CALL_FEATURE_NOT_AVAILABLE:
            case SOS_CALL_IN_PROGRESS:
            case SOS_CALL_IN_PROGRESS_NATIONAL:
            case SOS_CALL_RETRYING:
                textViewId = R.id.text_view_ddl_popup_title;
                stringResourceId = hmi.common.resources.R.string.phone_emergency_call_help_msg;
                break;
            default:
                break;
        }
        if (textViewId != INVALID_LAYOUT_ID && mCallButtonVariant == EECallButtonVariant.HELP) {
            String helpMessage = mContext.getResources().getString(stringResourceId);
            RemoteViews remoteViews = popupInfo.getContent();
            remoteViews.setTextViewText(textViewId, helpMessage);
            popupInfo.setContent(remoteViews);
        }
    }

    private ExtPopupReqInfo getExtPopupReqInfo(int popupLayoutId, int sequenceNumber, String intentAction) {
        ExtPopupReqInfo extPopupReqInfo = new ExtPopupReqInfo();
        RemoteViews remoteViews = new RemoteViews(mPackageName, popupLayoutId);

        extPopupReqInfo.setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN);
        extPopupReqInfo.setDisplayTime(PopupConstants.DISPLAY_TIME_MIN);
        extPopupReqInfo.setUserOperation(true);
        extPopupReqInfo.setCanceledOnTouchOutside(false);
        if (mDisplayType != EDisplayType.DISPLAY_10_1_PORTRAIT) {
            extPopupReqInfo.setDisplayPosition(mPoint, false);
        }

        PendingIntent intent = createPopupIntent(sequenceNumber, intentAction);
        if (popupLayoutId == R.layout.user_off_popup_full_screen) {
            remoteViews.setOnClickPendingIntent(R.id.button_ddl_ok, intent);
            remoteViews.setOnClickPendingIntent(R.id.image_view_ddl_close, intent);
        } else {
            remoteViews.setOnClickPendingIntent(R.id.button_one, intent);
            remoteViews.setOnClickPendingIntent(R.id.image_view_icon_close, intent);
            remoteViews.setViewVisibility(R.id.image_view_icon_back, View.INVISIBLE);
        }
        extPopupReqInfo.setContent(remoteViews);

        return extPopupReqInfo;
    }

    private ExtPopupReqInfo getCallStatePopupReqInfo(int popupLayoutId, String intentData) {
        Point startPoint = mPoint;
        if ((mDisplayType == EDisplayType.DISPLAY_7 || mDisplayType == EDisplayType.DISPLAY_10_25)
            && (getLayoutDirectionFromLocale(Locale.getDefault()) != LAYOUT_DIRECTION_RTL)) {
                int coordinateX = mContext.getResources().getInteger(R.integer.call_popup_margin_left);
                startPoint = new Point(coordinateX, 0);
        }
        ExtPopupReqInfo extPopupReqInfo = new ExtPopupReqInfo();
        RemoteViews remoteViews = new RemoteViews(mPackageName, popupLayoutId);
        Intent intent = new Intent(TBM_STATUS_BAR_POPUP_ACTION);
        intent.putExtra(CALL_APP_PACKAGE, intentData);
        PendingIntent startAppPendingIntent = PendingIntent.getBroadcast(mContext, 0,
                intent, PendingIntent.FLAG_UPDATE_CURRENT);
        remoteViews.setOnClickPendingIntent(R.id.call_state_popup, startAppPendingIntent);
        extPopupReqInfo.setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(PopupConstants.DISPLAY_TIME_MIN)
                .setUserOperation(true)
                .setShowPriority(CALL_STATE_POPUP_PRIORITY)
                .setCanceledOnTouchOutside(false)
                .setDisplayPosition(startPoint, true)
                .setContent(remoteViews);
        return extPopupReqInfo;
    }

    private ExtPopupReqInfo getFeatureNotAvailableReqInfo(int popupLayoutId, int sequenceNumber,
            TbmPopupConstants.IconState iconState) {
        RemoteViews remoteViews = new RemoteViews(mPackageName, popupLayoutId);
        remoteViews.setViewVisibility(R.id.image_view_icon_back, View.INVISIBLE);
        setRemoteViewsText(remoteViews, iconState);
        PendingIntent intent = createPopupIntent(sequenceNumber,
                TBM_POPUP_INTENT_CLOSE_FEATURE_NOT_AVAILABLE);
        int[] buttonIds = new int[] { R.id.button_one, R.id.image_view_icon_close };
        for (int buttonId : buttonIds) {
            remoteViews.setOnClickPendingIntent(buttonId, intent);
        }
        int displayTime;
        if (mMarketArea == EMarketArea.EMEA) {
            displayTime = EMERGENCY_CALL_POPUP_DISPLAY_TIME;
        } else {
            displayTime = PopupConstants.DISPLAY_TIME_MIN;
        }

        ExtPopupReqInfo extPopupReqInfo = new ExtPopupReqInfo();
        extPopupReqInfo.setShowPriority(EErrorPopupPriority.ERROR_POPUP_HIGH_PRIORITY.getPriority())
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(displayTime)
                .setContent(remoteViews)
                .setUserOperation(true)
                .setCanceledOnTouchOutside(true)
                .setOperationEnabled(true)
                .setOperationEnabledParts(buttonIds);
        return extPopupReqInfo;
    }

    private ExtPopupReqInfo getAssistEndedUponSosStartPopup(int popupLayoutId, int sequenceNumber) {
        RemoteViews remoteViews = new RemoteViews(mPackageName, popupLayoutId);
        String emergencyCallStr = getResourceString(EMERGENCY_CALL);
        String assistCallEndStr = getResourceString(ASSIST_CALL_ENDED);
        String buttonOkStr = getResourceString(PHONE_BUTTON_OK);
        String legislativeCallStartStr;
        if (mCallButtonVariant == EECallButtonVariant.SOS) {
            legislativeCallStartStr = getResourceString(LEGISLATIVE_CALL_START_SOS);
        } else {
            legislativeCallStartStr = getResourceString(LEGISLATIVE_CALL_START_HELP);
        }
        remoteViews.setTextViewText(R.id.text_view_base_popup_title, emergencyCallStr);
        remoteViews.setTextViewText(R.id.text_view_base_popup_first_message, assistCallEndStr);
        remoteViews.setTextViewText(
                R.id.text_view_base_popup_second_message,legislativeCallStartStr);
        remoteViews.setTextViewText(R.id.button_popup_error_ok, buttonOkStr);

        PendingIntent intent = createPopupIntent(sequenceNumber,
                TBM_POPUP_LEGISLATIVE_CALL_START);
        int[] buttonIds = new int[] { R.id.icon_close_popup, R.id.button_popup_error_ok };
        for (int buttonId : buttonIds) {
            remoteViews.setOnClickPendingIntent(buttonId, intent);
        }

        ExtPopupReqInfo extPopupReqInfo = new ExtPopupReqInfo();
        extPopupReqInfo.setShowPriority(LEGISLATIVE_CALL_START_PRIO)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(LEGISLATIVE_CALL_START_DISPLAY_TIME)
                .setContent(remoteViews)
                .setUserOperation(true)
                .setCanceledOnTouchOutside(true)
                .setOperationEnabled(true)
                .setOperationEnabledParts(buttonIds);
        return extPopupReqInfo;
    }

    private void setRemoteViewsText(RemoteViews remoteViews,
            TbmPopupConstants.IconState iconState) {
        String xCallTitle;
        String xCallFirstText;
        String xCallSecondText;
        if (iconState == TbmPopupConstants.IconState.DISABLED_BY_ECALL) {
            xCallTitle = getResourceString(EMERGENCY_CALL);
            if (mCallButtonVariant == EECallButtonVariant.HELP) {
                xCallFirstText = getResourceString(EMERGENCY_CALL_HELP);
                xCallSecondText = getResourceString(EMERGENCY_CALL_HELP_SEC_TXT);
            } else {
                xCallFirstText = getResourceString(EMERGENCY_CALL_SOS);
                xCallSecondText = getResourceString(EMERGENCY_CALL_SOS_SEC_TXT);
            }
        } else {
            xCallTitle = getResourceString(EMERGENCY_ASSIST_CALL);
            xCallFirstText = getResourceString(EMERGENCY_CALL_ASSIST);
            xCallSecondText = getResourceString(EMERGENCY_CALL_ASSIST_SEC_TXT);
        }
        String ok = getResourceString(PHONE_BUTTON_OK);
        remoteViews.setTextViewText(R.id.text_view_title, xCallTitle);
        remoteViews.setTextViewText(R.id.text_view_message, xCallFirstText);
        remoteViews.setTextViewText(R.id.text_view_message2, xCallSecondText);
        remoteViews.setTextViewText(R.id.button_one, ok);
    }

    private String getResourceString(String resourceName) {
        int resourceId = mContext.getResources()
                .getIdentifier(resourceName, STRING_TYPE_IDENTIFIER, HMI_COMMON_RESOURCES_PACKAGE);
        String output = EMPTY_STRING;
        if (resourceId != INVALID_LAYOUT_ID) {
            output = mContext.getString(resourceId);
        }
        return output;
    }

    private PendingIntent createPopupIntent(int sequenceNumber, String intentAction) {
        Intent intent = new Intent(intentAction);
        intent.putExtra(TBM_POPUP_INTENT_ACTION_EXTRA, sequenceNumber);
        return PendingIntent.getBroadcast(mContext, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);
    }
}
