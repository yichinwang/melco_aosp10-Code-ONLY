/**
 * @file      IpcRadioServiceManagerAutoTest.java
 * @brief     This class contains the Junit test case for RadioDeviceInfoDiagEngModeHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth R
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.content.res.Resources;
import android.os.Binder;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,
        RadioCommonInfo.class, IipcMangerServiceListener.Stub.class})
@PowerMockListener(AnnotationEnabler.class)
public class IpcRadioServiceManagerAutoTest {

    private Method privateStringMethod;

    /**
     * Member variable for keeping the value mStationInfo
     */
    @Mock
    StationInfo mStationInfo;

    /**
     * Member variable for keeping the value mMetaInfo
     */
    @Mock
    MetaInfo mMetaInfo;

    /**
     * Member variable for keeping the value mServiceConnection
     */
    @Mock
    ServiceConnection mServiceConnection;

    /**
     * Member variable for keeping the value mLogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the value name
     */

    ComponentName name;

    /**
     * Member variable for keeping the value service
     */
    @Mock
    IBinder mIBinder;

    /**
     * Member variable for keeping the instance of Resources.
     */
    @Mock
    private Resources mResources;

    /**
     * Member variable for keeping the value Context
     */
    @Mock
    Context mContext;

    /**
     * Member variable for keeping the instance of RadioCommonInfo
     */
    @Mock
    private RadioCommonInfo mRadioCommonInfo;

    /**
     * Member variable for keeping the value ipcRadioServiceManager
     */
    IpcRadioServiceManager ipcRadioServiceManager;

    @Before
    public void setUp() throws Exception {
        mLogUtility = mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        privateStringMethod = IpcRadioServiceManager.class.
                getDeclaredMethod("notifyAudioStatustoIpc");
        privateStringMethod.setAccessible(true);
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        ipcRadioServiceManager = IpcRadioServiceManager.getInstance();
    }

    /**
     * @brief Method to test GetInstance.
     */
    @Test
    public void testGetInstance() throws Exception {
        IpcRadioServiceManager result = IpcRadioServiceManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test RegisterIpcService.
     */
    @Test
    public void testRegisterIpcService() throws Exception {
        ipcRadioServiceManager.registerIpcService(mContext);
    }


    /**
     * @brief Method to test NotifyStationInfoStatus.
     */
    @Test
    public void testNotifyStationInfoStatus() throws Exception {
        when(mStationInfo.getFrequency()).thenReturn(0);
        when(mStationInfo.getBandMode()).thenReturn(0);
        when(mMetaInfo.getProgramName()).thenReturn("getProgramNameResponse");
        when(mStationInfo.getBandMode()).thenReturn(1003);
        ipcRadioServiceManager.notifyStationInfoStatus(mStationInfo,true);
    }

    /**
     * @brief Method to test NotifyMetaInfoStatus.
     */
    @Test
    public void testNotifyMetaInfoStatus() throws Exception {
        when(mStationInfo.getFrequency()).thenReturn(0);
        when(mStationInfo.getBandMode()).thenReturn(0);
        when(mMetaInfo.getProgramName()).thenReturn("getProgramNameResponse");
        ipcRadioServiceManager.notifyMetaInfoStatus(null);
    }

    /**
     * @brief Method to test NotifyAudioStatus.
     */
    @Test
    public void testNotifyAudioStatus() throws Exception {
        when(mStationInfo.getFrequency()).thenReturn(RadioConstants.ZERO_VALUE);
        when(mStationInfo.getBandMode()).thenReturn(RadioConstants.ZERO_VALUE);
        when(mMetaInfo.getProgramName()).thenReturn("getProgramNameResponse");
        privateStringMethod.invoke(ipcRadioServiceManager);
        //ipcRadioServiceManager.notifyAudioStatus(IpcManagerConstants.MediaInfoCode.DAB,"DAB Text1",
                //"DAB Text2","DAB Text3");
    }

    /**
     * @brief Method to test NotifyAudioStatus.
     */
    @Test
    public void testNotifyAudioStatusTaWl() throws Exception {
        when(mStationInfo.getFrequency()).thenReturn(RadioConstants.ZERO_VALUE);
        when(mStationInfo.getBandMode()).thenReturn(RadioConstants.ZERO_VALUE);
        when(mMetaInfo.getProgramName()).thenReturn("getProgramNameResponse");
        try {
            Field vehicleModelField = ipcRadioServiceManager.getClass().getDeclaredField("mVehicleModel");
            FieldSetter.setField(ipcRadioServiceManager, vehicleModelField, "Compass");
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mStationInfo.getTp()).thenReturn(true);
        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(true);
        when(mRadioCommonInfo.getInstance().getAnnouncementType())
                .thenReturn(RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC);
        privateStringMethod.invoke(ipcRadioServiceManager);
    }

    /**
     * @brief Method to test NotifyAudioStatus.
     */
    @Test
    public void testdabAudioStatusInit() throws Exception {
        when(mStationInfo.getFrequency()).thenReturn(RadioConstants.ZERO_VALUE);
        when(mStationInfo.getBandMode()).thenReturn(RadioConstants.ZERO_VALUE);
        when(mMetaInfo.getProgramName()).thenReturn("getProgramNameResponse");
        when(RadioCommonInfo.getInstance().getContext()).thenReturn(mContext);
        when(mContext.getResources()).thenReturn(mResources);
        ipcRadioServiceManager.dabAudioStatusInit("Compass");
    }

    /**
     * @brief Method to test onServiceDisconnected.
     */
    @Test
    public void test_onServiceDisconnected() {
        mServiceConnection.onServiceDisconnected(name);
    }

    /**
     * @brief Method to test onServiceConnected.
     */
    @Test
    public void test_onServiceConnected() {
        mServiceConnection.onServiceConnected(name, mIBinder);
    }
}

