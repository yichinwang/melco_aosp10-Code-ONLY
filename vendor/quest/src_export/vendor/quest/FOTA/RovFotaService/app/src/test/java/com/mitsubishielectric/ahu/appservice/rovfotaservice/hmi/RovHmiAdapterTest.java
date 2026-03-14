package com.mitsubishielectric.ahu.appservice.rovfotaservice.hmi;

import android.content.Intent;
import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.ROVFotaService;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({RovHmiAdapter.class, LogUtility.class})
public class RovHmiAdapterTest {

    /**
     * instance of RovHmiNotifier
     */
    @InjectMocks
    RovHmiAdapter mRovHmiAdapter;
    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Variable to store object of IRovHmiActionServiceListener
     */
    @Mock
    IRovHmiActionServiceListener mRovHmiActionServiceListener;

    @Mock
    ROVFotaService rovFotaService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
//        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);

        rovFotaService =new ROVFotaService();
        Method method = rovFotaService.getClass().getDeclaredMethod("init");
        method.setAccessible(true);
        method.invoke(rovFotaService);
    }

    @Test
    public void sendEventToHmi() {
        Intent rovIntent = new Intent(RovFotaServiceConstants.ACTION_ROV_UPDATE_ACTION_CONNECTION_STATUS);
        rovIntent.putExtra(RovFotaServiceConstants.ROV_UPDATE_CONNECTION_BOOL, true);
        mRovHmiAdapter.sendEventToHmi(rovIntent);
    }

    @Test
    public void testSendEventToHmi_else() throws Exception{
        mRovHmiAdapter.sendEventToHmi(null);
    }

    @Test
    public void onReceive() {
        Intent rovIntent = Mockito.mock(Intent.class);
        Bundle rovBundle = Mockito.mock(Bundle.class);
        Mockito.when(rovIntent.hasCategory(RovFotaServiceConstants.CATEGORY_ROV_UPDATE)).thenReturn(true);
        Mockito.when(rovIntent.getAction()).thenReturn(RovFotaServiceConstants.ACTION_ROV_UPDATE_RESPONSE);
        Mockito.when(rovIntent.getExtras()).thenReturn(rovBundle);
        Mockito.when(rovBundle.getInt(RovFotaServiceConstants.EXTRA_ROV_UPDATE_ACTION)).thenReturn(RovFotaServiceConstants.EXTRA_ROV_UPDATE_ACTION_VALUE_NOT_ACCEPTED);
        rovIntent.putExtra(RovFotaServiceConstants.ROV_UPDATE_CONNECTION_BOOL, true);
        mRovHmiAdapter.onReceive(null, rovIntent);
    }

    @Test
    public void onReceive2() {
        Intent rovIntent = Mockito.mock(Intent.class);
        Bundle rovBundle = Mockito.mock(Bundle.class);
        Mockito.when(rovIntent.hasCategory(RovFotaServiceConstants.CATEGORY_ROV_UPDATE)).thenReturn(true);
        Mockito.when(rovIntent.getAction()).thenReturn(RovFotaServiceConstants.ACTION_ROV_UPDATE_RESPONSE);
        Mockito.when(rovIntent.getExtras()).thenReturn(rovBundle);
        Mockito.when(rovBundle.getInt(RovFotaServiceConstants.EXTRA_ROV_UPDATE_ACTION)).thenReturn(RovFotaServiceConstants.EXTRA_ROV_UPDATE_ACTION_VALUE_ACCEPTED);
        rovIntent.putExtra(RovFotaServiceConstants.ROV_UPDATE_CONNECTION_BOOL, true);
        mRovHmiAdapter.onReceive(null, rovIntent);
    }

    @Test
    public void onReceive3() {
        Intent rovIntent = Mockito.mock(Intent.class);
        Bundle rovBundle = Mockito.mock(Bundle.class);
        Mockito.when(rovIntent.hasCategory(RovFotaServiceConstants.CATEGORY_ROV_UPDATE)).thenReturn(true);
        Mockito.when(rovIntent.getAction()).thenReturn(RovFotaServiceConstants.ACTION_ROV_UPDATE_RESPONSE);
        Mockito.when(rovIntent.getExtras()).thenReturn(rovBundle);
        Mockito.when(rovBundle.getInt(RovFotaServiceConstants.EXTRA_ROV_UPDATE_ACTION)).thenReturn(2222);
        rovIntent.putExtra(RovFotaServiceConstants.ROV_UPDATE_CONNECTION_BOOL, true);
        mRovHmiAdapter.onReceive(null, rovIntent);
    }


    @Test
    public void onReceive4() {
        Intent rovIntent = Mockito.mock(Intent.class);
        Bundle rovBundle = Mockito.mock(Bundle.class);
        Mockito.when(rovIntent.hasCategory(RovFotaServiceConstants.CATEGORY_ROV_UPDATE)).thenReturn(true);
        Mockito.when(rovIntent.getAction()).thenReturn(RovFotaServiceConstants.ACTION_ROV_UPDATE_RESPONSE);
        Mockito.when(rovIntent.getExtras()).thenReturn(rovBundle);
        Mockito.when(rovBundle.getInt(RovFotaServiceConstants.EXTRA_ROV_UPDATE_ACTION)).thenReturn(2222);
        rovIntent.putExtra(RovFotaServiceConstants.ROV_UPDATE_CONNECTION_BOOL, true);
        mRovHmiAdapter.onReceive(null, rovIntent);
    }

    @Test
    public void onReceive5() {
        Intent rovIntent = Mockito.mock(Intent.class);
        Bundle rovBundle = Mockito.mock(Bundle.class);
        Mockito.when(rovIntent.hasCategory(RovFotaServiceConstants.CATEGORY_ROV_UPDATE)).thenReturn(true);
        Mockito.when(rovIntent.getAction()).thenReturn("aaaa");
        Mockito.when(rovIntent.getExtras()).thenReturn(rovBundle);
        Mockito.when(rovBundle.getInt(RovFotaServiceConstants.EXTRA_ROV_UPDATE_ACTION)).thenReturn(2222);
        rovIntent.putExtra(RovFotaServiceConstants.ROV_UPDATE_CONNECTION_BOOL, true);
        mRovHmiAdapter.onReceive(null, rovIntent);
    }


    @Test
    public void onReceive6() {
        Intent rovIntent = Mockito.mock(Intent.class);
        Bundle rovBundle = Mockito.mock(Bundle.class);
        Mockito.when(rovIntent.hasCategory(RovFotaServiceConstants.CATEGORY_ROV_UPDATE)).thenReturn(true);
        Mockito.when(rovIntent.getAction()).thenReturn(null);
        Mockito.when(rovIntent.getExtras()).thenReturn(rovBundle);
        Mockito.when(rovBundle.getInt(RovFotaServiceConstants.EXTRA_ROV_UPDATE_ACTION)).thenReturn(2222);
        rovIntent.putExtra(RovFotaServiceConstants.ROV_UPDATE_CONNECTION_BOOL, true);
        mRovHmiAdapter.onReceive(null, rovIntent);
    }

    @Test
    public void onReceive_mRovHmiActionServiceListenerNull() throws Exception{
        Intent rovIntent = Mockito.mock(Intent.class);
        Bundle rovBundle = Mockito.mock(Bundle.class);
        Mockito.when(rovIntent.hasCategory(RovFotaServiceConstants.CATEGORY_ROV_UPDATE)).thenReturn(true);
        Mockito.when(rovIntent.getAction()).thenReturn(RovFotaServiceConstants.ACTION_ROV_COMPLETE_UPDATE_RESPONSE);
        Mockito.when(rovIntent.getExtras()).thenReturn(rovBundle);
        Mockito.when(rovBundle.getInt(RovFotaServiceConstants.EXTRA_ROV_UPDATE_ACTION)).thenReturn(RovFotaServiceConstants.EXTRA_ROV_UPDATE_ACTION_VALUE_NOT_ACCEPTED);
        Field field = mRovHmiAdapter.getClass().getDeclaredField("mRovHmiActionServiceListener");
        field.setAccessible(true);
        field.set(mRovHmiAdapter,null);
        rovIntent.putExtra(RovFotaServiceConstants.ROV_UPDATE_CONNECTION_BOOL, true);
        mRovHmiAdapter.onReceive(null, rovIntent);
    }

    @Test
    public void testOnReceive_intentNull() throws Exception{
        mRovHmiAdapter.onReceive(null,null);
    }

    @Test
    public void testUnregisterReceiver() throws Exception {
        mRovHmiAdapter.unregisterReceiver();
    }
}