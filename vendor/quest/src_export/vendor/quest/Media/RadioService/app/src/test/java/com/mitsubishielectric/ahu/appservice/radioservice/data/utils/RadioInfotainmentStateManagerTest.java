/**
 * @file      RadioInfotainmentStateManagerTest.java
 * @brief     This class contains the Junit test case for RadioInfotainmentStateManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EVcpuUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IPhoneCallStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IVcpuUpdateStateListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.diagengmode.DiagEngModeManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * @brief Junit Test class for RadioInfotainmentStateManagerTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioCommonInfo.class,
        RadioInfotainmentStateManager.class,
        IVcpuUpdateStateListener.class,
        IPhoneCallStateListener.class,
        IInfotainmentStateManagerService.Stub.class,
        ISystemStateListener.class,
        IInfotainmentStateManagerService.class, LogUtility.class,
        DiagEngModeManager.class, RadioServiceManager.class,
        VehicleFuncServiceManager.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioInfotainmentStateManagerTest {

    /**
     * Variable to store object of RadioInfotainmentStateManager.
     */
    private RadioInfotainmentStateManager mRadioInfotainmentStateManager;
    /**
     * Member variable for keeping the instance of context.
     */
    @Mock
    private Context mContext;

    @Mock
    private IVcpuUpdateStateListener mVcpuUpdateStateListener;

    @Mock
    private IPhoneCallStateListener mPhoneCallStateListener;

    @Mock
    private ISystemStateListener mSystemStateListener;


    /**
     * Member variable for keeping the instance of IRadioInfotainmentStateManagerListener.
     */
    @Mock
    private RadioInfotainmentStateManager.IRadioInfotainmentStateManagerListener mRadioInfotainmentStateManagerListener;

    /**
     * Member variable for keeping the instance of IRadioInfotainmentStateManagerListener.
     */
    @Mock
    private IAvailabilityChangeListener mIAvailabilityChangeListener;

    @Mock
    DiagEngModeManager mdiagEngModeManager;


    private LogUtility mLogUtility;

    @Mock
    RadioCommonInfo mRadioCommonInfo;

    RadioServiceManager mRadioServiceManager;

    @Mock
    VehicleFuncServiceManager mVehicleFuncServiceManager;

    /**
     * Member variable for keeping the value for ServiceConnection
     */
    private ServiceConnection mIsmConnection;

    /**
     * Member variable for keeping the value ComponentName
     */
    ComponentName name;

    /**
     * Member variable for keeping the value IBinder
     */
    @Mock
    IBinder service;

    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    @Mock
    private IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * Member variable for keeping the instance of SourceNotifications
     */
    @Mock
    SourceNotifications mSourceNotifications;



    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() {
        mLogUtility = mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(IInfotainmentStateManagerService.class);
        PowerMockito.mockStatic(IInfotainmentStateManagerService.Stub.class);
        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        PowerMockito.mockStatic(RadioServiceManager.class);
        mRadioServiceManager = PowerMockito.mock(RadioServiceManager.class);
        when(RadioServiceManager.getRadioServiceManagerInstance()).thenReturn(mRadioServiceManager);
        PowerMockito.mockStatic(VehicleFuncServiceManager.class);
        when(VehicleFuncServiceManager.getInstance()).thenReturn(mVehicleFuncServiceManager);
        mRadioInfotainmentStateManager = RadioInfotainmentStateManager.getInstance();

        mVcpuUpdateStateListener = Whitebox.getInternalState(mRadioInfotainmentStateManager, "mVcpuUpdateStateListener");
        mPhoneCallStateListener = Whitebox.getInternalState(mRadioInfotainmentStateManager, "mPhoneCallStateListener");
        mSystemStateListener = Whitebox.getInternalState(mRadioInfotainmentStateManager, "mSystemStateListener");
        mIsmConnection = Whitebox.getInternalState(mRadioInfotainmentStateManager, "mIsmConnection");
        Whitebox.setInternalState(mRadioInfotainmentStateManager, "mLogUtility", mLogUtility);
        Whitebox.setInternalState(mRadioInfotainmentStateManager, "mRadioInfotainmentStateManagerListener", mRadioInfotainmentStateManagerListener);
    }

    /**
     * @brief Method to test getInstance.
     */
    @Test
    public void test_getInstance() {
        Assert.assertNotNull(RadioInfotainmentStateManager.getInstance());
    }

    /**
     * @brief Method to test init.
     */
    @Test
    public void test_init() {
        mRadioInfotainmentStateManager.init(mContext, mRadioInfotainmentStateManagerListener);
    }

    @Test
    public void  test_IVcpuUpdateStateListener() {
        try {
            PowerMockito.mockStatic(DiagEngModeManager.class);
            when(DiagEngModeManager.getInstance()).thenReturn(mdiagEngModeManager);
            mVcpuUpdateStateListener.onVcpuUpdateStateChanged(EVcpuUpdateState.ON);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void test_serviceConnected() {
        IBinder mock = mock(IBinder.class);
        when(IInfotainmentStateManagerService.Stub.asInterface(mock))
                .thenReturn(mInfotainmentStateManagerService);
        mIsmConnection.onServiceConnected(mock(ComponentName.class), mock);
    }

    @Test
    public void test_serviceDisconnected() {
        mIsmConnection.onServiceDisconnected(mock(ComponentName.class));
    }

    @Test
    public void  test_IVcpuUpdateStateListenerelse() {
        try {
            PowerMockito.mockStatic(DiagEngModeManager.class);
            when(DiagEngModeManager.getInstance()).thenReturn(mdiagEngModeManager);
            mVcpuUpdateStateListener.onVcpuUpdateStateChanged(EVcpuUpdateState.OFF);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void  test_IPhoneCallStateListener() {
        PowerMockito.mockStatic(LogUtility.class);
        when(mLogUtility.getLogUtilityInstance(RadioServiceLogIds.RADIO_ISM_INFO_PHONE_CALL_STATE))
                .thenReturn(mLogUtility);
        try {
            mPhoneCallStateListener.onPhoneCallStateChanged(EPhoneCallState.ACTIVE);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void  test_ISystemStateListener() {
        PowerMockito.mockStatic(LogUtility.class);
        when(mLogUtility.getLogUtilityInstance(RadioServiceLogIds.RADIO_ISM_INFO_SYSTEM_STATE))
                .thenReturn(mLogUtility);
        try {
            mSystemStateListener.onSystemStateChange(ESystemState.STANDBY);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test setSourceNotifications
     */
    @Test
    public void test_setSourceNotifications(){
        try {
            Field stepExprField = mRadioInfotainmentStateManager.getClass().getDeclaredField("mSourceNotifications");
            FieldSetter.setField(mRadioInfotainmentStateManager, stepExprField, mSourceNotifications);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        mRadioInfotainmentStateManager.setSourceNotifications(mSourceNotifications);
    }

    /**
     * @brief Method to test init.
     */
    @Test
    public void test_subscribeAvailability() {
        try {
            Field stepExprField = mRadioInfotainmentStateManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
            FieldSetter.setField(mRadioInfotainmentStateManager, stepExprField, mInfotainmentStateManagerService);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        
        mRadioInfotainmentStateManager.subscribeAvailability(mIAvailabilityChangeListener);
    }

}


