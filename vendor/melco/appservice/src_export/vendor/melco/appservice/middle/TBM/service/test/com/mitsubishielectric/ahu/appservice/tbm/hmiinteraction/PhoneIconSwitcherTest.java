/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.hmiinteraction;

import android.content.Context;
import android.content.res.Resources;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EECallButtonVariant;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.verification.VerificationMode;

@RunWith(MockitoJUnitRunner.class)
public class PhoneIconSwitcherTest {

    private static final VerificationMode ONCE = Mockito.times(1);
    private static final String SOS_LABEL = "SOS";
    private static final String HELP_LABEL = "HELP";
    private static final String ASSIST_LABEL = "Assist";

    private PhoneIconSwitcher mPhoneIconSwitcher;

    @Mock
    private MenuBarSupport mMenuBarSupport;

    @Mock
    private ApplicationSupport mApplicationSupport;

    @Mock
    private Context mContext;

    @Mock
    private Resources mResources;

    @Before
    public void setUp() {
        Mockito.when(mContext.getResources()).thenReturn(mResources);
        Mockito.when(mResources.getString(HmiInteractionConstants.SOS_ICON_LABEL))
                .thenReturn(SOS_LABEL);
        Mockito.when(mResources.getString(HmiInteractionConstants.HELP_ICON_LABEL))
                .thenReturn(HELP_LABEL);
        Mockito.when(mResources.getString(HmiInteractionConstants.ASSIST_ICON_LABEL))
                .thenReturn(ASSIST_LABEL);
        mPhoneIconSwitcher = new PhoneIconSwitcher(mContext, EECallButtonVariant.SOS);
        mPhoneIconSwitcher.onReady(mMenuBarSupport);
        mPhoneIconSwitcher.onReady(mApplicationSupport);
        Mockito.doNothing().when(mMenuBarSupport).updateItemIcon(
                Mockito.anyString(), Mockito.any());
        Mockito.doNothing().when(mMenuBarSupport).updateItemIcon(
                Mockito.anyString(), Mockito.anyString(), Mockito.anyString(),
                Mockito.anyString(), Mockito.anyString());
    }

    @Test
    public void testProcessECall() {
        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_IDLE);
        Mockito.verifyZeroInteractions(mMenuBarSupport, mApplicationSupport);

        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
        Mockito.verify(mMenuBarSupport, ONCE).updateItemIcon(MenuBarSupport.ITEM_PHONE,
                HmiInteractionConstants.ICON_SOS, HmiInteractionConstants.RES_MGR_PKG_NAME,
                HmiInteractionConstants.SOS_APP_PACKAGE_NAME, SOS_LABEL);
        Mockito.verify(mApplicationSupport, ONCE).setApplicationEnabledByTBMWithCode(
                TbmPopupConstants.IconState.DISABLED_BY_ECALL.ordinal());

        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        Mockito.verify(mMenuBarSupport, ONCE).updateItemIcon(MenuBarSupport.ITEM_PHONE, null);
        Mockito.verify(mApplicationSupport, ONCE).setApplicationEnabledByTBMWithCode(
                TbmPopupConstants.IconState.ENABLED.ordinal());
    }

    @Test
    public void testProcessECallHelpButton() {
        mPhoneIconSwitcher = new PhoneIconSwitcher(mContext, EECallButtonVariant.HELP);
        mPhoneIconSwitcher.onReady(mMenuBarSupport);
        mPhoneIconSwitcher.onReady(mApplicationSupport);
        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_IDLE);
        Mockito.verifyZeroInteractions(mMenuBarSupport, mApplicationSupport);

        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
        Mockito.verify(mMenuBarSupport, ONCE).updateItemIcon(MenuBarSupport.ITEM_PHONE,
                HmiInteractionConstants.ICON_SOS, HmiInteractionConstants.RES_MGR_PKG_NAME,
                HmiInteractionConstants.SOS_APP_PACKAGE_NAME, HELP_LABEL);
        Mockito.verify(mApplicationSupport, ONCE).setApplicationEnabledByTBMWithCode(
                TbmPopupConstants.IconState.DISABLED_BY_ECALL.ordinal());

        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        Mockito.verify(mMenuBarSupport, ONCE).updateItemIcon(MenuBarSupport.ITEM_PHONE, null);
        Mockito.verify(mApplicationSupport, ONCE).setApplicationEnabledByTBMWithCode(
                TbmPopupConstants.IconState.ENABLED.ordinal());
    }

    @Test
    public void testProcessECallInvalidCallState() {
        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_SNA);
        Mockito.verifyZeroInteractions(mMenuBarSupport, mApplicationSupport);
    }

    @Test
    public void testProcessACall() {
        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_IDLE);
        Mockito.verifyZeroInteractions(mMenuBarSupport, mApplicationSupport);

        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        Mockito.verify(mMenuBarSupport, ONCE).updateItemIcon(MenuBarSupport.ITEM_PHONE,
                HmiInteractionConstants.ICON_ASSIST, HmiInteractionConstants.RES_MGR_PKG_NAME,
                HmiInteractionConstants.ASSIST_APP_PACKAGE_NAME, ASSIST_LABEL);
        Mockito.verify(mApplicationSupport, ONCE).setApplicationEnabledByTBMWithCode(
                TbmPopupConstants.IconState.DISABLED_BY_ACALL.ordinal());

        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        Mockito.verify(mMenuBarSupport, ONCE).updateItemIcon(MenuBarSupport.ITEM_PHONE, null);
        Mockito.verify(mApplicationSupport, ONCE).setApplicationEnabledByTBMWithCode(
                TbmPopupConstants.IconState.ENABLED.ordinal());
    }

    @Test
    public void testProcessACallInvalidCallState() {
        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_SNA);
        Mockito.verifyZeroInteractions(mMenuBarSupport, mApplicationSupport);
    }

    @Test
    public void testProcessNoCall() {
        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        Mockito.verifyZeroInteractions(mMenuBarSupport);
        Mockito.verify(mApplicationSupport, ONCE).setApplicationEnabledByTBMWithCode(
                TbmPopupConstants.IconState.ENABLED.ordinal());

        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
        Mockito.verify(mMenuBarSupport, ONCE).updateItemIcon(MenuBarSupport.ITEM_PHONE,
                HmiInteractionConstants.ICON_SOS, HmiInteractionConstants.RES_MGR_PKG_NAME,
                HmiInteractionConstants.SOS_APP_PACKAGE_NAME, SOS_LABEL);
        Mockito.verify(mApplicationSupport, ONCE).setApplicationEnabledByTBMWithCode(
                TbmPopupConstants.IconState.DISABLED_BY_ECALL.ordinal());

        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        Mockito.verify(mMenuBarSupport, ONCE).updateItemIcon(MenuBarSupport.ITEM_PHONE, null);
        Mockito.verify(mApplicationSupport, Mockito.times(2)).setApplicationEnabledByTBMWithCode(
                TbmPopupConstants.IconState.ENABLED.ordinal());
    }

    @Test
    public void testProcessInvalidCall() {
        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_CONCIERGE, ECallStatus.STATE_CALL_IDLE);
        Mockito.verifyZeroInteractions(mMenuBarSupport);
        Mockito.verify(mApplicationSupport, ONCE).setApplicationEnabledByTBMWithCode(
                TbmPopupConstants.IconState.ENABLED.ordinal());
    }

    @Test
    public void testProcessCallNullSupporters() {
        mPhoneIconSwitcher.onReady((ApplicationSupport) null);
        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_ASSIST_2, ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        Mockito.verifyZeroInteractions(mApplicationSupport);
        Mockito.verify(mMenuBarSupport, ONCE).updateItemIcon(MenuBarSupport.ITEM_PHONE,
                HmiInteractionConstants.ICON_ASSIST, HmiInteractionConstants.RES_MGR_PKG_NAME,
                HmiInteractionConstants.ASSIST_APP_PACKAGE_NAME, ASSIST_LABEL);

        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        Mockito.verifyZeroInteractions(mApplicationSupport);
        Mockito.verify(mMenuBarSupport, ONCE).updateItemIcon(MenuBarSupport.ITEM_PHONE, null);

        mPhoneIconSwitcher.onReady((MenuBarSupport) null);
        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        Mockito.verifyZeroInteractions(mApplicationSupport);
        Mockito.verifyNoMoreInteractions(mMenuBarSupport);

        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        Mockito.verifyZeroInteractions(mApplicationSupport);
        Mockito.verifyNoMoreInteractions(mMenuBarSupport);
    }

    @Test
    public void testSwitchToSosIconByRequest() {
        mPhoneIconSwitcher.switchToSosIconByRequest();
        Mockito.verify(mMenuBarSupport, ONCE).updateItemIcon(MenuBarSupport.ITEM_PHONE,
                HmiInteractionConstants.ICON_SOS, HmiInteractionConstants.RES_MGR_PKG_NAME,
                HmiInteractionConstants.SOS_APP_PACKAGE_NAME, SOS_LABEL);
        Mockito.verify(mApplicationSupport, ONCE).setApplicationEnabledByTBMWithCode(
                TbmPopupConstants.IconState.DISABLED_BY_ECALL.ordinal());
    }

    @Test
    public void testSwitchToDefaultIconByRequest() {
        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
        Mockito.verify(mMenuBarSupport, ONCE).updateItemIcon(MenuBarSupport.ITEM_PHONE,
                HmiInteractionConstants.ICON_SOS, HmiInteractionConstants.RES_MGR_PKG_NAME,
                HmiInteractionConstants.SOS_APP_PACKAGE_NAME, SOS_LABEL);
        Mockito.verify(mApplicationSupport, ONCE).setApplicationEnabledByTBMWithCode(
                TbmPopupConstants.IconState.DISABLED_BY_ECALL.ordinal());

        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_ENDED);
        mPhoneIconSwitcher.switchToDefaultIconByRequest();
        Mockito.verify(mMenuBarSupport, ONCE).updateItemIcon(MenuBarSupport.ITEM_PHONE, null);
        Mockito.verify(mApplicationSupport, ONCE).setApplicationEnabledByTBMWithCode(
                TbmPopupConstants.IconState.ENABLED.ordinal());
    }

    @Test
    public void testSwitchToECallAfterACall() {
        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_LOADING);
        Mockito.verify(mMenuBarSupport, ONCE).updateItemIcon(MenuBarSupport.ITEM_PHONE,
                HmiInteractionConstants.ICON_ASSIST, HmiInteractionConstants.RES_MGR_PKG_NAME,
                HmiInteractionConstants.ASSIST_APP_PACKAGE_NAME, ASSIST_LABEL);
        Mockito.verify(mApplicationSupport, ONCE).setApplicationEnabledByTBMWithCode(
                TbmPopupConstants.IconState.DISABLED_BY_ACALL.ordinal());

        mPhoneIconSwitcher.onCallStateChanged(
                ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
        Mockito.verify(mMenuBarSupport, ONCE).updateItemIcon(MenuBarSupport.ITEM_PHONE,
                HmiInteractionConstants.ICON_SOS, HmiInteractionConstants.RES_MGR_PKG_NAME,
                HmiInteractionConstants.SOS_APP_PACKAGE_NAME, SOS_LABEL);
        Mockito.verify(mApplicationSupport, ONCE).setApplicationEnabledByTBMWithCode(
                TbmPopupConstants.IconState.DISABLED_BY_ECALL.ordinal());
    }
}
