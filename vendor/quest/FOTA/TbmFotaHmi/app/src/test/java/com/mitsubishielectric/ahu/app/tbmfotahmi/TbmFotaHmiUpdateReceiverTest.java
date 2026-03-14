/**
 * @file      TbmFotaHmiUpdateReceiverTest.java
 * @brief     Test class for TbmFotaHmiUpdateReceiver
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreejith S
 */
package com.mitsubishielectric.ahu.app.tbmfotahmi;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.mitsubishielectric.ahu.app.tbmfotahmi.common.StatusBarManager;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.TbmFotaHmiConstants;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.UserInteractionManager;
import com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.view.TbmFotaOngoingUpdatePopup;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.exceptions.misusing.InvalidUseOfMatchersException;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * @brief test class for TbmFotaHmiUpdateReceiver.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,UserInteractionManager.class, StatusBarManager.class})
public class TbmFotaHmiUpdateReceiverTest {


    @Mock
    UserInteractionManager userInteractionManager;


    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of Intent.
     */
    @Mock
    Intent mIntent;

    @Mock
    StatusBarManager statusBarManager;

    /**
     * Instance of TbmFotaHmiUpdateReceiver.
     */
//    @InjectMocks
    TbmFotaHmiUpdateReceiver tbmFotaHmiUpdateReceiver;



    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = tbmFotaHmiUpdateReceiver.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(tbmFotaHmiUpdateReceiver, value);
    }
    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(UserInteractionManager.class);
        PowerMockito.mockStatic(StatusBarManager.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID)).thenReturn(mLogUtility);
        PowerMockito.when(UserInteractionManager.getInstance(mContext)).thenReturn(userInteractionManager);
        when(StatusBarManager.getInstance(mContext.getApplicationContext())).thenReturn(statusBarManager);
        tbmFotaHmiUpdateReceiver = new TbmFotaHmiUpdateReceiver();
        setPrivateField("mUserInteractionManager",userInteractionManager);
        when(mIntent.hasCategory(TbmFotaHmiConstants.CATEGORY_TBM_UPDATE_NOTIFICATION)).thenReturn(true);
        when(mIntent.getAction()).thenReturn(TbmFotaHmiConstants.ACTION_TBM_UPDATE_NOTIFICATION);
        when(mIntent.getExtras()).thenReturn(new Bundle());

        when(userInteractionManager.getSystemStateStatus()).thenReturn(TbmFotaHmiConstants.SYSTEM_STATE_TIMED);
        setPrivateField("mTbmOngoingUpdatePopup", PowerMockito.mock(TbmFotaOngoingUpdatePopup.class));
    }

    /**
     * Test method called when the BroadcastReceiver is receiving an Intent
     * broadcast.  During this time you can use the other methods on
     * BroadcastReceiver to view/modify the current result values.
     */
    @Test
    public void testOnReceivcase_ifCase1() throws Exception {
        when(mIntent.getIntExtra(TbmFotaHmiConstants.TBM_UPDATE_STATUS_CODE, 0)).thenReturn(TbmFotaHmiConstants.POPUP_TBM_NO_UPDATE);
        tbmFotaHmiUpdateReceiver.onReceive(mContext, mIntent);
    }


    @Test
    public void testOnReceivcase_ifCase2() throws Exception {
        when(mIntent.getIntExtra(TbmFotaHmiConstants.TBM_UPDATE_STATUS_CODE, 0)).thenReturn(TbmFotaHmiConstants.POPUP_TBM_UPDATE_SILENT_UPDATE);
        tbmFotaHmiUpdateReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void testOnReceivcase_ifCase3() throws Exception {
        when(mIntent.getIntExtra(TbmFotaHmiConstants.TBM_UPDATE_STATUS_CODE, 0)).thenReturn(TbmFotaHmiConstants.POPUP_TBM_UPDATE_AVAILABLE);
        tbmFotaHmiUpdateReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void testOnReceivcase_ifCase4() throws Exception {
        when(mIntent.getIntExtra(TbmFotaHmiConstants.TBM_UPDATE_STATUS_CODE, 0)).thenReturn(TbmFotaHmiConstants.POPUP_TBM_UPDATE_START);
        tbmFotaHmiUpdateReceiver.onReceive(mContext, mIntent);
    }



    @Test
    public void testOnReceivcase_ifCase5_firstIf() throws Exception {
        when(mIntent.getIntExtra(TbmFotaHmiConstants.TBM_UPDATE_STATUS_CODE, 0)).thenReturn(TbmFotaHmiConstants.POPUP_TBM_UPDATE_END);
        tbmFotaHmiUpdateReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void testOnReceivcase_ifCase5_secondIf() throws NoSuchFieldException, IllegalAccessException {
        setPrivateField("mTbmOngoingUpdatePopup", null);
        when(userInteractionManager.getUserOnOffStatus()).thenReturn(true);
        when(mIntent.getIntExtra(TbmFotaHmiConstants.TBM_UPDATE_STATUS_CODE, 0)).thenReturn(TbmFotaHmiConstants.POPUP_TBM_UPDATE_END);
        tbmFotaHmiUpdateReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void testOnReceivcase_ifCase6() throws Exception {
        when(mIntent.getIntExtra(TbmFotaHmiConstants.TBM_UPDATE_STATUS_CODE, 0)).thenReturn(TbmFotaHmiConstants.POPUP_TBM_UPDATE_FAIL);
        tbmFotaHmiUpdateReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void testOnReceivcase_ifCase7() throws Exception {
        when(mIntent.getIntExtra(TbmFotaHmiConstants.TBM_UPDATE_STATUS_CODE, 0)).thenReturn(TbmFotaHmiConstants.POPUP_TBM_UPDATE_FORCED_UPDATE);
        tbmFotaHmiUpdateReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void testOnReceive_elseIf() throws Exception {
        when(mIntent.getAction()).thenReturn(TbmFotaHmiConstants.ACTION_TBM_UPDATE_GREY_OUT_ICON_CLICK);
        tbmFotaHmiUpdateReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void testOnReceive_elseIf2() throws Exception {
        when(mIntent.getAction()).thenReturn(TbmFotaHmiConstants.ACTION_TBM_USER_INTERACTION);
        tbmFotaHmiUpdateReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void testOnReceive_else() throws Exception {
        when(mIntent.getAction()).thenReturn(TbmFotaHmiConstants.ACTION_TBM_UPDATE_NOT_AVAILABLE);
        tbmFotaHmiUpdateReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void testIsPreviousTbmUpdateStatusSilent() throws Exception{
        setPrivateField("mIsUserOnOff",false);
        setPrivateField("mPrevTbmUpdateStatus", TbmFotaHmiConstants.POPUP_TBM_UPDATE_SILENT_UPDATE);
        Method method = tbmFotaHmiUpdateReceiver.getClass().getDeclaredMethod("isPreviousTbmUpdateStatusSilent", int.class, int.class);
        method.setAccessible(true);
        method.invoke(tbmFotaHmiUpdateReceiver,1, TbmFotaHmiConstants.SYSTEM_STATE_TIMED);
    }
}