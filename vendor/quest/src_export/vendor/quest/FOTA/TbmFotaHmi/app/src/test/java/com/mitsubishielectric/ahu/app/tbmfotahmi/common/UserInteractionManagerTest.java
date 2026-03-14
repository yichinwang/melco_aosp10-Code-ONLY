/**
 * @file UserInteractionManagerTest.java
 * @brief Test class for UserInteractionManager
 * @copyright COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Subin Suresh
 */
package com.mitsubishielectric.ahu.app.tbmfotahmi.common;

import static org.junit.Assert.*;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Handler;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, VehicleConfigManager.class, PackageManager.class, ResourceHandler.class, ScreenResolution.class})
public class UserInteractionManagerTest {

    @Mock
    LogUtility mLogUtility;

    @Mock
    UserInteractionManager mUserInteractionManager;

    @Mock
    Context mContext;

    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mUserInteractionManager.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mUserInteractionManager, value);
    }

    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException, InstantiationException {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PackageManager.class);
        PowerMockito.mockStatic(ResourceHandler.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);

        mUserInteractionManager = UserInteractionManager.getInstance(mContext);

    }

    @Test
    public void test_restartTimer() throws Exception{
        setPrivateField("mOneMinuteTimeOutHandler", new Handler());
        mUserInteractionManager.startTimer();
        mUserInteractionManager.restartTimer();
    }

    @Test
    public void test_startTimer() throws Exception{
        mUserInteractionManager.startTimer();
    }

    @Test
    public void test_stopTimer() throws Exception{
        mUserInteractionManager.stopTimer();
    }

    @Test
    public void test_oneMinuteTimeExpired() throws Exception{
        setPrivateField("mOneMinuteTimeOutHandler", new Handler());
        mUserInteractionManager.startTimer();
        Method method = mUserInteractionManager.getClass().getDeclaredMethod("oneMinuteTimeExpired");
        method.setAccessible(true);
        method.invoke(mUserInteractionManager);
    }

    @Test
    public void test_setTbmUpdateStatus() throws Exception{
        mUserInteractionManager.setTbmUpdateStatus(1);
    }

    @Test
    public void test_getmTbmUpdateStatus() throws Exception{
        int result = mUserInteractionManager.getmTbmUpdateStatus();
        Assert.assertEquals(1,result);
    }

    @Test
    public void test_notifyToTbmService() throws Exception{
        setPrivateField("mTbmUpdateStatus",TbmFotaHmiConstants.POPUP_TBM_UPDATE_START);
        Method method = mUserInteractionManager.getClass().getDeclaredMethod("notifyToTbmService");
        method.setAccessible(true);
        method.invoke(mUserInteractionManager);
    }

    @Test
    public void test_timerNeedsToStart_ifIf() throws Exception{
        setPrivateField("mTbmUpdateStatus",TbmFotaHmiConstants.POPUP_TBM_UPDATE_SILENT_UPDATE);
        mUserInteractionManager.timerNeedsToStart();
    }

    @Test
    public void test_timerNeedsToStart_ifElse() throws Exception{
        setPrivateField("mTbmUpdateStatus",TbmFotaHmiConstants.POPUP_TBM_UPDATE_START);
        mUserInteractionManager.timerNeedsToStart();
    }

    @Test
    public void test_timerNeedsToStart_else() throws Exception{
        setPrivateField("mTbmUpdateStatus",-1);
        mUserInteractionManager.timerNeedsToStart();
    }

    @Test
    public void test_setSystemStateStatus() throws Exception{
        mUserInteractionManager.setSystemStateStatus(1);
    }

    @Test
    public void test_getSystemStateStatus() throws Exception{
        int result = mUserInteractionManager.getSystemStateStatus();
        Assert.assertEquals(1,result);
    }

    @Test
    public void test_userPressedPowerButton_if() throws Exception{
        setPrivateField("mTbmUpdateStatus",TbmFotaHmiConstants.POPUP_TBM_UPDATE_AVAILABLE);
        mUserInteractionManager.userPressedPowerButton();
    }

    @Test
    public void test_userPressedPowerButton_elseIf() throws Exception{
        setPrivateField("mTbmUpdateStatus",TbmFotaHmiConstants.POPUP_TBM_UPDATE_START);
        mUserInteractionManager.userPressedPowerButton();
    }

    @Test
    public void test_userPressedPowerButton_else() throws Exception{
        setPrivateField("mTbmUpdateStatus",-1);
        mUserInteractionManager.userPressedPowerButton();
    }

    @Test
    public void test_setPowerButtonPressed(){
        mUserInteractionManager.setPowerButtonPressed(true);
    }

    @Test
    public void test_isPowerButtonPressed(){
        boolean result = mUserInteractionManager.isPowerButtonPressed();
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_setUserOnOffStaus() throws Exception{
        mUserInteractionManager.setUserOnOffStaus(true);
    }

    @Test
    public void test_getUserOnOffStatus() throws Exception{
        boolean result = mUserInteractionManager.getUserOnOffStatus();
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_dismissUpdateAvailOrForcedPopup() throws Exception{
        setPrivateField("mSystemState",-1);
        setPrivateField("mTbmUpdateStatus",TbmFotaHmiConstants.POPUP_TBM_UPDATE_AVAILABLE);
        Method method = mUserInteractionManager.getClass().getDeclaredMethod("dismissUpdateAvailOrForcedPopup");
        method.setAccessible(true);
        method.invoke(mUserInteractionManager);
    }

    @Test
    public void test_mOneMinuteTimeOutThread_if() throws Exception{
        Field field = mUserInteractionManager.getClass().getDeclaredField("mOneMinuteTimeOutThread");
        field.setAccessible(true);

        mUserInteractionManager.startTimer();
        Object object = field.get(mUserInteractionManager);

        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);
    }
    @Test
    public void test_mOneMinuteTimeOutThread_else() throws Exception{
        Field field = mUserInteractionManager.getClass().getDeclaredField("mOneMinuteTimeOutThread");
        field.setAccessible(true);

        mUserInteractionManager.startTimer();
        Object object = field.get(mUserInteractionManager);
        setPrivateField("mOneMinuteTimeOutHandler", null);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);
    }
}