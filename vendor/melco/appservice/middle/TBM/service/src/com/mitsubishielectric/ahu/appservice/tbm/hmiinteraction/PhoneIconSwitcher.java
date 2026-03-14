/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.hmiinteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ICON_SWITCH_APP_DRAWER_ON_READY;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ICON_SWITCH_MENU_BAR_ON_READY;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ICON_SWITCH_RESET_ICON_APP_DRAWER_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ICON_SWITCH_RESET_ICON_MENU_BAR_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ICON_SWITCH_SET_ICON_APP_DRAWER_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ICON_SWITCH_SET_ICON_MENU_BAR_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PHN_ICON_ACALL_IGNORE_STATE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PHN_ICON_ACALL_START;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PHN_ICON_ECALL_IGNORE_STATE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PHN_ICON_ECALL_START;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PHN_ICON_INVALID_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PHN_ICON_NO_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EECallButtonVariant;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;

public class PhoneIconSwitcher implements ICallStateProcessorListener,
        MenuBarSupport.OnInitializedListener, ApplicationSupport.OnInitializedListener {

    private final Context mContext;
    private final EECallButtonVariant mECallButtonVariant;
    private MenuBarSupport mMenuBarSupport;
    private ApplicationSupport mApplicationSupport;
    private EModification mLastModification = EModification.UNMODIFIED;

    private enum EModification {
        A_CALL,
        E_CALL,
        UNMODIFIED
    }

    public PhoneIconSwitcher(Context context, EECallButtonVariant eCallButtonVariant) {
        mContext = context;
        mECallButtonVariant = eCallButtonVariant;
    }

    @Override
    public void onCallStateChanged(ECallType callType, ECallStatus callstate) {
        switch (callType) {
            case TYPE_CALL_ECALL:
            case TYPE_CALL_ACNCALL:
                processECall(callstate);
                break;
            case TYPE_CALL_ASSIST:
            case TYPE_CALL_ASSIST_1:
            case TYPE_CALL_ASSIST_2:
            case TYPE_CALL_ASSIST_3:
            case TYPE_CALL_ASSIST_4:
            case TYPE_CALL_IVA:
                processACall(callstate);
                break;
            default:
                MLog.i(TBM_FUNCTION_ID, PHN_ICON_INVALID_CALL, callType.ordinal());
                resetPhoneIcon();
                break;
        }
    }

    public void switchToSosIconByRequest() {
        processECall(ECallStatus.STATE_CALL_LOADING);
    }

    public void switchToDefaultIconByRequest() {
        resetPhoneIcon();
    }

    private void processECall(ECallStatus callStatus) {
        switch (callStatus) {
            case STATE_CALL_LOADING:
            case STATE_CALL_DIALING:
            case STATE_CALL_CALL_ESTABLISHED:
            case STATE_CALL_INCOMING_CALL:
            case STATE_CALL_CALL_UPGRADE:
                MLog.i(TBM_FUNCTION_ID, PHN_ICON_ECALL_START, callStatus.ordinal());
                switchToCallIcon(ECallType.TYPE_CALL_ECALL);
                break;
            default:
                MLog.i(TBM_FUNCTION_ID, PHN_ICON_ECALL_IGNORE_STATE, callStatus.ordinal());
                break;
        }
    }

    private void processACall(ECallStatus callStatus) {
        switch (callStatus) {
            case STATE_CALL_LOADING:
            case STATE_CALL_DIALING:
            case STATE_CALL_CALL_ESTABLISHED:
            case STATE_CALL_INCOMING_CALL:
                MLog.i(TBM_FUNCTION_ID, PHN_ICON_ACALL_START, callStatus.ordinal());
                switchToCallIcon(ECallType.TYPE_CALL_ASSIST);
                break;
            default:
                MLog.i(TBM_FUNCTION_ID, PHN_ICON_ACALL_IGNORE_STATE, callStatus.ordinal());
                break;
        }
    }

    private void resetPhoneIcon() {
        MLog.i(TBM_FUNCTION_ID, PHN_ICON_NO_CALL);
        if (mLastModification != EModification.UNMODIFIED) {
            if (mMenuBarSupport != null) {
                mMenuBarSupport.updateItemIcon(MenuBarSupport.ITEM_PHONE, null);
                mLastModification = EModification.UNMODIFIED;
            } else {
                MLog.w(TBM_FUNCTION_ID, ICON_SWITCH_RESET_ICON_MENU_BAR_NULL);
            }
        }

        if (mApplicationSupport != null) {
            mApplicationSupport.setApplicationEnabledByTBMWithCode(
                    TbmPopupConstants.IconState.ENABLED.ordinal());
        } else {
            MLog.w(TBM_FUNCTION_ID, ICON_SWITCH_RESET_ICON_APP_DRAWER_NULL);
        }
    }

    private void switchToCallIcon(ECallType callType) {
        String iconName;
        String appPackageName;
        int iconLabelId;
        int iconDisablingCode;
        EModification modification;

        if (callType.isAssistCall()) {
            iconName = HmiInteractionConstants.ICON_ASSIST;
            appPackageName = HmiInteractionConstants.ASSIST_APP_PACKAGE_NAME;
            iconLabelId = HmiInteractionConstants.ASSIST_ICON_LABEL;
            iconDisablingCode = TbmPopupConstants.IconState.DISABLED_BY_ACALL.ordinal();
            modification = EModification.A_CALL;
        } else {
            iconName = HmiInteractionConstants.ICON_SOS;
            appPackageName = HmiInteractionConstants.SOS_APP_PACKAGE_NAME;
            iconDisablingCode = TbmPopupConstants.IconState.DISABLED_BY_ECALL.ordinal();
            if (mECallButtonVariant == EECallButtonVariant.HELP) {
                iconLabelId = HmiInteractionConstants.HELP_ICON_LABEL;
            } else {
                iconLabelId = HmiInteractionConstants.SOS_ICON_LABEL;
            }
            modification = EModification.E_CALL;
        }

        if (modification != mLastModification) {
            if (mMenuBarSupport != null) {
                String label = mContext.getResources().getString(iconLabelId);
                mMenuBarSupport.updateItemIcon(MenuBarSupport.ITEM_PHONE,
                        iconName, HmiInteractionConstants.RES_MGR_PKG_NAME, appPackageName,
                        label);
            } else {
                MLog.w(TBM_FUNCTION_ID, ICON_SWITCH_SET_ICON_MENU_BAR_NULL);
            }

            if (mApplicationSupport != null) {
                mApplicationSupport.setApplicationEnabledByTBMWithCode(iconDisablingCode);
            } else {
                MLog.w(TBM_FUNCTION_ID, ICON_SWITCH_SET_ICON_APP_DRAWER_NULL);
            }

            mLastModification = modification;
        }
    }

    @Override
    public void onReady(ApplicationSupport applicationSupport) {
        MLog.i(TBM_FUNCTION_ID, ICON_SWITCH_APP_DRAWER_ON_READY,
                "applicationSupport: " + applicationSupport);
        mApplicationSupport = applicationSupport;
    }

    @Override
    public void onReady(MenuBarSupport menuBarSupport) {
        MLog.i(TBM_FUNCTION_ID, ICON_SWITCH_MENU_BAR_ON_READY,
                "menuBarSupport: " + menuBarSupport);
        mMenuBarSupport = menuBarSupport;
    }
}
