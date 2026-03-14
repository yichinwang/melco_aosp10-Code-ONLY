/**
 * @file TbmFotaUpdateErrorPopupTest.java
 * @brief Test class for TbmFotaUpdateErrorPopup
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
public class TbmFotaUpdateErrorPopupTest {

    TbmFotaUpdateErrorPopup mTbmFotaUpdateErrorPopup;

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

    @Mock
    StatusBarManager mStatusBarManager;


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

        mTbmFotaUpdateErrorPopup = TbmFotaUpdateErrorPopup.getInstance(mContext);

        Field pm = TbmFotaUpdateBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mTbmFotaUpdateErrorPopup, mTbmFotaUpdatePopupPresenter);
    }

    @Test
    public void test_unRegisterReceiver() throws Exception {
        Whitebox.invokeMethod(mTbmFotaUpdateErrorPopup, "unRegisterReceiver");
    }

    @Test
    public void test_setIsUserOnOff() {
        mTbmFotaUpdateErrorPopup.setIsUserOnOff(true);
    }

    @Test
    public void test_getUserOnOff() {
        mTbmFotaUpdateErrorPopup.getUserOnOff();
    }

    @Test
    public void test_show_if() {
        when(StatusBarManager.getInstance(mContext)).thenReturn(mStatusBarManager);
        Whitebox.setInternalState(mTbmFotaUpdateErrorPopup, "mContext", mContext);
        Whitebox.setInternalState(mTbmFotaUpdateErrorPopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mTbmFotaUpdateErrorPopup.show(new TbmFotaUpdateData());
    }

    @Test
    public void test_show_else() {
        when(StatusBarManager.getInstance(mContext)).thenReturn(mStatusBarManager);
        Whitebox.setInternalState(mTbmFotaUpdateErrorPopup, "mContext", mContext);
        Whitebox.setInternalState(mTbmFotaUpdateErrorPopup, "mIsUserOnOff", false);
        Whitebox.setInternalState(mTbmFotaUpdateErrorPopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mTbmFotaUpdateErrorPopup.show(new TbmFotaUpdateData());
    }

    @Test
    public void test_showPopup() {
        when(StatusBarManager.getInstance(mContext)).thenReturn(mStatusBarManager);
        Whitebox.setInternalState(mTbmFotaUpdateErrorPopup, "mContext", mContext);
        Whitebox.setInternalState(mTbmFotaUpdateErrorPopup, "mIsUserOnOff", false);
        Whitebox.setInternalState(mTbmFotaUpdateErrorPopup, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mTbmFotaUpdateErrorPopup.showPopup(new TbmFotaUpdateData());
    }

    @Test
    public void test_dismissPopup() {
        mTbmFotaUpdateErrorPopup.dismissPopup();
    }

    @Test
    public void test_setDisplayPosition_if() {
        Whitebox.setInternalState(mTbmFotaUpdateErrorPopup, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        mTbmFotaUpdateErrorPopup.setDisplayPosition();
    }

    @Test
    public void test_setDisplayPosition_else() {
        Whitebox.setInternalState(mTbmFotaUpdateErrorPopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE);
        mTbmFotaUpdateErrorPopup.setDisplayPosition();
    }

    @Test
    public void test_sendBroadcast() {
        TbmFotaUpdateErrorPopup.sendBroadcast(mContext);
    }

    @Test
    public void test_onReceive() throws Exception {
        TbmFotaUpdateErrorPopup.TbmUpdateErrorPopupReceiver tbmUpdateErrorPopupReceiver = new TbmFotaUpdateErrorPopup.TbmUpdateErrorPopupReceiver();
        when(mIntent.getAction()).thenReturn("com.tbmupdate.action.UPDATE_ERROR_OK");
        tbmUpdateErrorPopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onStateChanged() throws Exception {
        Field field = mTbmFotaUpdateErrorPopup.getClass().getDeclaredField("sIsButtonClicked");
        field.setAccessible(true);
        field.set(mTbmFotaUpdateErrorPopup, false);
        TbmFotaUpdateErrorPopup.TbmUpdateErrorPopupListener tbmUpdateErrorPopupListener = mTbmFotaUpdateErrorPopup.new TbmUpdateErrorPopupListener();
        tbmUpdateErrorPopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }
}