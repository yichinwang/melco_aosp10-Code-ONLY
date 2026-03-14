/**
 * @file TbmFotaOngoingUpdatePopupTest.java
 * @brief Test class for TbmFotaOngoingUpdatePopup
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
@PrepareForTest({LogUtility.class, StatusBarManager.class, ScreenResolution.class, PopupManager.class, UserInteractionManager.class})
public class TbmFotaOngoingUpdatePopupTest {


    TbmFotaOngoingUpdatePopup mTbmFotaOngoingUpdatePopup;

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

        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID)).thenReturn(mLogUtility);
        when(ScreenResolution.getInstance(mContext)).thenReturn(mScreenResolution);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        when(UserInteractionManager.getInstance(mContext)).thenReturn(mUserInteractionManager);

        mTbmFotaOngoingUpdatePopup = TbmFotaOngoingUpdatePopup.getInstance(mContext);

        Field pm = TbmFotaUpdateBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mTbmFotaOngoingUpdatePopup, mTbmFotaUpdatePopupPresenter);
    }


    @Test
    public void test_registerReceiver() throws Exception {
        Whitebox.invokeMethod(mTbmFotaOngoingUpdatePopup, "registerReceiver");
    }

    @Test
    public void test_unRegisterReceiver() throws Exception {
        Whitebox.invokeMethod(mTbmFotaOngoingUpdatePopup, "unRegisterReceiver");
    }


    @Test
    public void test_setIsUserOnOff() {
        mTbmFotaOngoingUpdatePopup.setIsUserOnOff(true);
    }

    @Test
    public void test_setECallValue() {
        mTbmFotaOngoingUpdatePopup.setECallValue(1);
    }

    @Test
    public void setECallValue() {
        mTbmFotaOngoingUpdatePopup.setECallValue(1);
    }

    @Test
    public void setCurrentTbmUpdateStat() {
    }

    @Test
    public void show() {
        Whitebox.setInternalState(mTbmFotaOngoingUpdatePopup, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        Whitebox.setInternalState(mTbmFotaOngoingUpdatePopup, "mIsUserOnOff", false);

        when(StatusBarManager.getInstance(mContext)).thenReturn(mStatusBarManager);
        Whitebox.setInternalState(mTbmFotaOngoingUpdatePopup, "mContext", mContext);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        TbmFotaUpdateData tbmFotaUpdateData = new TbmFotaUpdateData();
        mTbmFotaOngoingUpdatePopup.show(tbmFotaUpdateData);
    }

    @Test
    public void showPopup_firstIf() {
        Whitebox.setInternalState(mTbmFotaOngoingUpdatePopup, "mIsUserOnOff", true);
        Whitebox.setInternalState(mTbmFotaOngoingUpdatePopup, "mEcallValue", 0);
        Whitebox.setInternalState(mTbmFotaOngoingUpdatePopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        when(StatusBarManager.getInstance(mContext)).thenReturn(mStatusBarManager);
        Whitebox.setInternalState(mTbmFotaOngoingUpdatePopup, "mContext", mContext);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        TbmFotaUpdateData tbmFotaUpdateData = new TbmFotaUpdateData();
        mTbmFotaOngoingUpdatePopup.showPopup(tbmFotaUpdateData);
    }

    @Test
    public void showPopup_firstElse() {
        Whitebox.setInternalState(mTbmFotaOngoingUpdatePopup, "mIsUserOnOff", false);
        Whitebox.setInternalState(mTbmFotaOngoingUpdatePopup, "mEcallValue", 0);
        Whitebox.setInternalState(mTbmFotaOngoingUpdatePopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        when(StatusBarManager.getInstance(mContext)).thenReturn(mStatusBarManager);
        Whitebox.setInternalState(mTbmFotaOngoingUpdatePopup, "mContext", mContext);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        TbmFotaUpdateData tbmFotaUpdateData = new TbmFotaUpdateData();
        mTbmFotaOngoingUpdatePopup.showPopup(tbmFotaUpdateData);
    }

    @Test
    public void dismissPopup() {
        mTbmFotaOngoingUpdatePopup.dismissPopup();
    }

    @Test
    public void setDisplayPosition() {
        mTbmFotaOngoingUpdatePopup.setDisplayPosition();
    }

    @Test
    public void sendBroadcast() {
        TbmFotaOngoingUpdatePopup.sendBroadcast(mContext);
    }

    @Test
    public void test_onReceive() throws Exception {
        TbmFotaOngoingUpdatePopup.TbmOngoingUpdatePopupReceiver tbmOngoingUpdatePopupReceiver = new TbmFotaOngoingUpdatePopup.TbmOngoingUpdatePopupReceiver();

        when(mIntent.getAction()).thenReturn("com.tbmupdate.action.ONGOING_UPDATE_CLOSE");
        tbmOngoingUpdatePopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onStateChanged_firstIf() throws Exception {
        when(StatusBarManager.getInstance(mContext)).thenReturn(mStatusBarManager);
        Whitebox.setInternalState(mTbmFotaOngoingUpdatePopup, "mContext", mContext);
        TbmFotaOngoingUpdatePopup.TbmOngoingUpdatePopupListener tbmOngoingUpdatePopupListener = mTbmFotaOngoingUpdatePopup.new TbmOngoingUpdatePopupListener();
        tbmOngoingUpdatePopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_onStateChanged_secondIf() throws Exception {
        when(StatusBarManager.getInstance(mContext)).thenReturn(mStatusBarManager);
        Whitebox.setInternalState(mTbmFotaOngoingUpdatePopup, "mContext", mContext);
        TbmFotaOngoingUpdatePopup.TbmOngoingUpdatePopupListener tbmOngoingUpdatePopupListener = mTbmFotaOngoingUpdatePopup.new TbmOngoingUpdatePopupListener();
        tbmOngoingUpdatePopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_SHOW, 1, 1);
    }

}