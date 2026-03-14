/**
 * @file TbmFotaUpdateAvailablePopupTest.java
 * @brief Test class for TbmFotaUpdateAvailablePopup
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Subin Suresh
 */
package com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.view;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;

import com.mitsubishielectric.ahu.app.tbmfotahmi.common.FotaAudioModeManager;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.StatusBarManager;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.UserInteractionManager;
import com.mitsubishielectric.ahu.app.tbmfotahmi.domain.model.TbmFotaUpdateBasePopupHandler;
import com.mitsubishielectric.ahu.app.tbmfotahmi.domain.model.TbmFotaUpdateData;
import com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.presenter.ITbmFotaUpdatePopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, FotaAudioModeManager.class, StatusBarManager.class, ScreenResolution.class, PopupManager.class, UserInteractionManager.class})

public class TbmFotaUpdateAvailablePopupTest {

    TbmFotaUpdateAvailablePopup mTbmFotaUpdateAvailablePopup;

    @Mock
    Context mContext;

    @Mock
    LogUtility mLogUtility;

    @Mock
    ScreenResolution mScreenResolution;

    @Mock
    PopupManager mPopupManager;

    @Mock
    Intent mIntent;

    @Mock
    ITbmFotaUpdatePopupPresenter mTbmFotaUpdatePopupPresenter;

    @Mock
    UserInteractionManager mUserInteractionManager;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(UserInteractionManager.class);
        PowerMockito.mockStatic(StatusBarManager.class);
        PowerMockito.mockStatic(FotaAudioModeManager.class);

        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID)).thenReturn(mLogUtility);
        when(ScreenResolution.getInstance(mContext)).thenReturn(mScreenResolution);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        when(UserInteractionManager.getInstance(mContext)).thenReturn(mUserInteractionManager);

        mTbmFotaUpdateAvailablePopup = new TbmFotaUpdateAvailablePopup(mContext);

        Field pm = TbmFotaUpdateBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mTbmFotaUpdateAvailablePopup, mTbmFotaUpdatePopupPresenter);
    }

    @Test
    public void test_setIsUserOnOff() {
        mTbmFotaUpdateAvailablePopup.setIsUserOnOff(true);
    }

    @Test
    public void test_setECallValue() {
        mTbmFotaUpdateAvailablePopup.setECallValue(1);
    }

    @Test
    public void test_show() {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mTbmFotaUpdateAvailablePopup.show(new TbmFotaUpdateData());
    }

    @Test
    public void test_showPopup_if() throws Exception {
        Field field = mTbmFotaUpdateAvailablePopup.getClass().getDeclaredField("sIsUserOnOff");
        field.setAccessible(true);
        field.set(mTbmFotaUpdateAvailablePopup, false);
        Whitebox.setInternalState(mTbmFotaUpdateAvailablePopup, "mEcallValue", 1);
        Whitebox.setInternalState(mTbmFotaUpdateAvailablePopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mTbmFotaUpdateAvailablePopup.show(new TbmFotaUpdateData());
    }

    @Test
    public void test_showPopup_else() throws Exception {
        Field field = mTbmFotaUpdateAvailablePopup.getClass().getDeclaredField("sIsUserOnOff");
        field.setAccessible(true);
        field.set(mTbmFotaUpdateAvailablePopup, true);
        Whitebox.setInternalState(mTbmFotaUpdateAvailablePopup, "mEcallValue", 1);
        Whitebox.setInternalState(mTbmFotaUpdateAvailablePopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mTbmFotaUpdateAvailablePopup.show(new TbmFotaUpdateData());
    }

    @Test
    public void test_showPopup_secondIf() throws Exception {
        Field field = mTbmFotaUpdateAvailablePopup.getClass().getDeclaredField("sIsUserOnOff");
        field.setAccessible(true);
        field.set(mTbmFotaUpdateAvailablePopup, false);
        Whitebox.setInternalState(mTbmFotaUpdateAvailablePopup, "mEcallValue", 1);
        Whitebox.setInternalState(mTbmFotaUpdateAvailablePopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE);

        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mTbmFotaUpdateAvailablePopup.show(new TbmFotaUpdateData());
    }

    @Test
    public void test_dismissPopup() {
        mTbmFotaUpdateAvailablePopup.dismissPopup();
    }


    @Test
    public void test_setDisplayPosition_if() {
        Whitebox.setInternalState(mTbmFotaUpdateAvailablePopup, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        mTbmFotaUpdateAvailablePopup.setDisplayPosition();
    }

    @Test
    public void test_setDisplayPosition_else() {
        mTbmFotaUpdateAvailablePopup.setDisplayPosition();
    }

    @Test
    public void test_sendBroadcast() {
        TbmFotaUpdateAvailablePopup.sendBroadcast(mContext);
    }

    @Test
    public void test_unRegisterReceiver() throws Exception {
        Whitebox.invokeMethod(mTbmFotaUpdateAvailablePopup, "unRegisterReceiver");
    }

    @Test
    public void test_onReceive_if() throws Exception {
        TbmFotaUpdateAvailablePopup.TbmUpdateAvailablePopupReceiver tbmUpdateAvailablePopupReceiver = new TbmFotaUpdateAvailablePopup.TbmUpdateAvailablePopupReceiver();
        when(mIntent.getAction()).thenReturn("com.tbmupdate.action.UPDATE_NOW");
        tbmUpdateAvailablePopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_elseIf() throws Exception {
        TbmFotaUpdateAvailablePopup.TbmUpdateAvailablePopupReceiver tbmUpdateAvailablePopupReceiver = new TbmFotaUpdateAvailablePopup.TbmUpdateAvailablePopupReceiver();
        when(mIntent.getAction()).thenReturn("com.tbmupdate.action.ACTION_CLOSE");
        tbmUpdateAvailablePopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onStateChanged_if() throws Exception {
        Field field = mTbmFotaUpdateAvailablePopup.getClass().getDeclaredField("sIsButtonClicked");
        field.setAccessible(true);
        field.set(mTbmFotaUpdateAvailablePopup, false);
        TbmFotaUpdateAvailablePopup.TbmUpdateAvailablePopupListener tbmUpdateAvailablePopupListener = mTbmFotaUpdateAvailablePopup.new TbmUpdateAvailablePopupListener();
        tbmUpdateAvailablePopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_onStateChanged_elseIf() throws Exception {
        TbmFotaUpdateAvailablePopup.TbmUpdateAvailablePopupListener tbmUpdateAvailablePopupListener = mTbmFotaUpdateAvailablePopup.new TbmUpdateAvailablePopupListener();
        tbmUpdateAvailablePopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_REMAIN, 1, 1);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {
        when(FotaAudioModeManager.getInstance()).thenReturn(mock(FotaAudioModeManager.class));
        TbmFotaUpdateAvailablePopup.TbmUpdateAvailablePopupListener tbmUpdateAvailablePopupListener = mTbmFotaUpdateAvailablePopup.new TbmUpdateAvailablePopupListener();
        tbmUpdateAvailablePopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_SHOW, 1, 1);
    }
}