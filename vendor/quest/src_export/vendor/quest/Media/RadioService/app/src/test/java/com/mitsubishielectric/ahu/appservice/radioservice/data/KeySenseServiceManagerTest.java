/**
 * @file      KeySenseServiceManagerTest.java
 * @brief     Test class for keysense manager related functionality.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Althaf Ahammed
 */


package com.mitsubishielectric.ahu.appservice.radioservice.data;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EVcpuUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IVcpuUpdateStateListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.diagengmode.DiagEngModeManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({KeySenseServiceManager.class,
        RadioCpuComManager.class,
        SourceNotifications.class,
        CpuCommand.class,
        CpuComServiceListener.class,
        RadioCommonInfo.class,
        LogUtility.class})
@PowerMockListener(AnnotationEnabler.class)
public class KeySenseServiceManagerTest {

    KeySenseServiceManager mKeySenseManager;

    @Mock
    SourceNotifications mSourceNotifications;

    @Mock
    RadioCpuComManager mRadioCpuComManager;

    @Mock
    RadioCommonInfo mRadioCommonInfo;

    /**
     *  Member variable for keeping the listener object of CpuComServiceListener
     */
    @Mock
    private CpuComServiceListener mCpuComServiceListener;

    /**
     * Variable that keeps the command information to be send to VCPU for CAN mute change notification.
     */
    @Mock
    private CpuCommand mCanMuteChangeNotification;

    /**
     * Variable that keeps the command information to be send to VCPU for CAN mute getting Response.
     */
    @Mock
    private CpuCommand mCanMuteGettingResponse;

    @Mock
    private CpuComServiceListener.ICpuComServiceListener mIcpuComServiceListener;

    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;

    CpuCommand cpuCommand;

    @Before
    public void setUp() throws Exception {
        mLogUtility = mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        mKeySenseManager = KeySenseServiceManager.getKeySenseManagerInstance();
        Whitebox.setInternalState(mKeySenseManager, "mSourceNotifications", mSourceNotifications);
        PowerMockito.mockStatic(RadioCpuComManager.class);
        when(RadioCpuComManager.getInstance()).thenReturn(mRadioCpuComManager);
        mIcpuComServiceListener = Whitebox.getInternalState(mKeySenseManager, "mIcpuComServiceListener");
    }

    @Test
    public void testInit() {
        mKeySenseManager.init(mSourceNotifications);
    }

    @Test
    public void testUnRegisterListeners() {
        try {
            Field stepExprField = mKeySenseManager.getClass().getDeclaredField("mCpuComServiceListener");
            FieldSetter.setField(mKeySenseManager, stepExprField, mCpuComServiceListener);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        try {
            Field stepExprField = mKeySenseManager.getClass().getDeclaredField("mCpuComServiceListener");
            FieldSetter.setField(mKeySenseManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        try {
            Field stepExprField = mKeySenseManager.getClass().getDeclaredField("mCanMuteChangeNotification");
            FieldSetter.setField(mKeySenseManager, stepExprField, mCanMuteChangeNotification);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        try {
            Field stepExprField = mKeySenseManager.getClass().getDeclaredField("mCanMuteChangeNotification");
            FieldSetter.setField(mKeySenseManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());

        }

        try {
            Field stepExprField = mKeySenseManager.getClass().getDeclaredField("mCanMuteGettingResponse");
            FieldSetter.setField(mKeySenseManager, stepExprField, mCanMuteGettingResponse);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        try {
            Field stepExprField = mKeySenseManager.getClass().getDeclaredField("mCanMuteGettingResponse");
            FieldSetter.setField(mKeySenseManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());

        }
        mKeySenseManager.unRegisterListeners();
    }

    @Test
    public void testGetKeySenseEntertainmentMuteStatus() {
        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getVehicleModelString()).thenReturn(Constants.VehicleModelString.RU);
        mKeySenseManager.getKeySenseEntertainmentMuteStatus();
    }

    @Test
    public void  test_onReceiveCmd() {
        try {
            mIcpuComServiceListener.onReceiveCmd(cpuCommand);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }



}