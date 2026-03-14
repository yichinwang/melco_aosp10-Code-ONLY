package com.mitsubishielectric.ahu.app.tbmfotahmi.common;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,UserInteractionManager.class, StatusBarSupport.class, VehicleConfigManager.class, PackageManager.class, ResourceHandler.class, ScreenResolution.class})
public class StatusBarManagerTest{


    @Mock
    LogUtility mLogUtility;

    @Mock
    StatusBarManager statusBarManager;

    @Mock
    Context context;

    @Mock
    StatusBarSupport statusBarSupport;


    @Before
    public void setUp() throws Exception {

        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PackageManager.class);
        PowerMockito.mockStatic(ResourceHandler.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.mockStatic(StatusBarSupport.class);
        PowerMockito.mockStatic(UserInteractionManager.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        context = mock(Context.class);
        when(StatusBarSupport.getInstance(context)).thenReturn(statusBarSupport);
        statusBarManager = StatusBarManager.getInstance(context);
    }

    @Test
    public void test_addTbmUpdateStatus() throws Exception{
        statusBarManager.addTbmUpdateStatus();
    }

    @Test
    public void test_hideTbmUpdateStatus_if() throws Exception{
        Field field_mRemoteViewTbmUpdateStatus = statusBarManager.getClass().getDeclaredField("mRemoteViewTbmUpdateStatus");
        field_mRemoteViewTbmUpdateStatus.setAccessible(true);
        field_mRemoteViewTbmUpdateStatus.set(statusBarManager,mock(RemoteViews.class));

        Field field_mStatusBarSupport = statusBarManager.getClass().getDeclaredField("mStatusBarSupport");
        field_mStatusBarSupport.setAccessible(true);
        field_mStatusBarSupport.set(statusBarManager,statusBarSupport);
        statusBarManager.hideTbmUpdateStatus();
    }
    @Test
    public void test_hideTbmUpdateStatus_else() throws Exception{
        Field field_mRemoteViewTbmUpdateStatus = statusBarManager.getClass().getDeclaredField("mRemoteViewTbmUpdateStatus");
        field_mRemoteViewTbmUpdateStatus.setAccessible(true);
        field_mRemoteViewTbmUpdateStatus.set(statusBarManager,null);

        Field field_mStatusBarSupport = statusBarManager.getClass().getDeclaredField("mStatusBarSupport");
        field_mStatusBarSupport.setAccessible(true);
        field_mStatusBarSupport.set(statusBarManager,null);
        statusBarManager.hideTbmUpdateStatus();
    }

    @Test
    public void test_setUserOnOffState() throws Exception{
        statusBarManager.setUserOnOffState(true);
    }

    @Test
    public void test_onReceive() throws Exception{
        UserInteractionManager userInteractionManager = mock(UserInteractionManager.class);
        Context context = mock(Context.class);
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.tbmupdate.action.CLICK");
        when(UserInteractionManager.getInstance(context)).thenReturn(userInteractionManager);
        when(userInteractionManager.getSystemStateStatus()).thenReturn(TbmFotaHmiConstants.SYSTEM_STATE_TIMED);
//        when(userInteractionManager.setSystemStateStatus(TbmFotaHmiConstants.SYSTEM_STATE_TIMED));
        StatusBarManager.StatusManagerReceiver statusManagerReceiver = new StatusBarManager.StatusManagerReceiver();
        statusManagerReceiver.onReceive(context, intent);
    }


}