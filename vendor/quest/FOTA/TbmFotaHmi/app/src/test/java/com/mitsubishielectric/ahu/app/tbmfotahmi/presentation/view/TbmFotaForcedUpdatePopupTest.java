/**
 * @file      TbmFotaForcedUpdatePopupTest.java
 * @brief     Test class for TbmFotaForcedUpdatePopup
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Subin Suresh
 */

package com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.view;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;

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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,ScreenResolution.class,PopupManager.class,UserInteractionManager.class})
public class TbmFotaForcedUpdatePopupTest {

    TbmFotaForcedUpdatePopup mTbmFotaForcedUpdatePopup;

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
    public void setup() throws Exception{
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(UserInteractionManager.class);

        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID)).thenReturn(mLogUtility);
        when(ScreenResolution.getInstance(mContext)).thenReturn(mScreenResolution);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        when(UserInteractionManager.getInstance(mContext)).thenReturn(mUserInteractionManager);
        mTbmFotaForcedUpdatePopup = new TbmFotaForcedUpdatePopup(mContext);

        Field pm = TbmFotaUpdateBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mTbmFotaForcedUpdatePopup, mTbmFotaUpdatePopupPresenter);
    }

    @Test
    public void test_setIsUserOnOff() {
        mTbmFotaForcedUpdatePopup.setIsUserOnOff(true);
    }

    @Test
    public void test_setECallValue() {
        mTbmFotaForcedUpdatePopup.setECallValue(1);
    }

    @Test
    public void test_show() throws Exception{
        Whitebox.setInternalState(mTbmFotaForcedUpdatePopup,"mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE);
        Field field = mTbmFotaForcedUpdatePopup.getClass().getDeclaredField("sIsUserOnOff");
        field.setAccessible(true);
        field.set(mTbmFotaForcedUpdatePopup,false);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        TbmFotaUpdateData tbmFotaUpdateData = mock(TbmFotaUpdateData.class);
        mTbmFotaForcedUpdatePopup.show(tbmFotaUpdateData);
    }

    @Test
    public void test_showPopup_if() throws Exception{
        Field field = mTbmFotaForcedUpdatePopup.getClass().getDeclaredField("sIsUserOnOff");
        field.setAccessible(true);
        field.set(mTbmFotaForcedUpdatePopup,true);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        Whitebox.setInternalState(mTbmFotaForcedUpdatePopup,"mEcallValue", 1);
        Whitebox.setInternalState(mTbmFotaForcedUpdatePopup,"mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        TbmFotaUpdateData tbmFotaUpdateData = mock(TbmFotaUpdateData.class);
        mTbmFotaForcedUpdatePopup.showPopup(tbmFotaUpdateData);
    }

    @Test
    public void test_showPopup_else() throws Exception{
        Field field = mTbmFotaForcedUpdatePopup.getClass().getDeclaredField("sIsUserOnOff");
        field.setAccessible(true);
        field.set(mTbmFotaForcedUpdatePopup,false);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        Whitebox.setInternalState(mTbmFotaForcedUpdatePopup,"mEcallValue", 1);
        Whitebox.setInternalState(mTbmFotaForcedUpdatePopup,"mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        TbmFotaUpdateData tbmFotaUpdateData = mock(TbmFotaUpdateData.class);
        mTbmFotaForcedUpdatePopup.showPopup(tbmFotaUpdateData);
    }

    @Test
    public void test_dismissPopup() {
        mTbmFotaForcedUpdatePopup.dismissPopup();
    }

    @Test
    public void test_setDisplayPosition_if() {
        Whitebox.setInternalState(mTbmFotaForcedUpdatePopup,"mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        mTbmFotaForcedUpdatePopup.setDisplayPosition();
    }

    @Test
    public void test_setDisplayPosition_else() {
        mTbmFotaForcedUpdatePopup.setDisplayPosition();
    }

    @Test
    public void test_sendBroadcast_if() {
        when(mUserInteractionManager.isPowerButtonPressed()).thenReturn(true);
        TbmFotaForcedUpdatePopup.sendBroadcast(mContext,false);
    }

    @Test
    public void test_sendBroadcast_else() {
        when(mUserInteractionManager.isPowerButtonPressed()).thenReturn(false);
        TbmFotaForcedUpdatePopup.sendBroadcast(mContext,false);
    }

    @Test
    public void test_unRegisterReceiver() throws Exception{
        Whitebox.invokeMethod(mTbmFotaForcedUpdatePopup,"unRegisterReceiver");
    }

    @Test
    public void test_onReceive() throws Exception{
        TbmFotaForcedUpdatePopup.TbmForcedUpdatePopupReceiver tbmForcedUpdatePopupReceiver = new TbmFotaForcedUpdatePopup.TbmForcedUpdatePopupReceiver();
        when(mIntent.getAction()).thenReturn("com.tbmupdate.action.FORCED_UPDATE_CLOSE");
        tbmForcedUpdatePopupReceiver.onReceive(mContext,mIntent);
    }

    @Test
    public void test_onStateChanged_if() throws Exception{
        Field field = mTbmFotaForcedUpdatePopup.getClass().getDeclaredField("sIsButtonClicked");
        field.setAccessible(true);
        field.set(mTbmFotaForcedUpdatePopup,false);
        TbmFotaForcedUpdatePopup.TbmForcedUpdatePopupListener tbmForcedUpdatePopupListener = mTbmFotaForcedUpdatePopup.new TbmForcedUpdatePopupListener();
        tbmForcedUpdatePopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE,1,1);
    }

    @Test
    public void test_onStateChanged_elseIf() throws Exception{
        TbmFotaForcedUpdatePopup.TbmForcedUpdatePopupListener tbmForcedUpdatePopupListener = mTbmFotaForcedUpdatePopup.new TbmForcedUpdatePopupListener();
        tbmForcedUpdatePopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_SHOW,1,1);
    }

    @Test
    public void test_onStateChanged_else() throws Exception{
        TbmFotaForcedUpdatePopup.TbmForcedUpdatePopupListener tbmForcedUpdatePopupListener = mTbmFotaForcedUpdatePopup.new TbmForcedUpdatePopupListener();
        tbmForcedUpdatePopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_REMAIN,1,1);
    }
}