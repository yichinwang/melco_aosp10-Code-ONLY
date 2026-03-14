/**
 * @file       ExternalInputKeyEventListenerTest.java
 * @brief      Class for communicating with the ExternalInputKeyServiceHandler.
 *             Provides the external input keys events.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rahul H
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey;

import android.os.Handler;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmAudioManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmAudioManagerTest;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfoTest;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCpuComManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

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
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.mockito.Mockito.when;

/**
 * @brief Junit Test class for ExternalInputKeyEventListener.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmCommonInfo.class,LogUtility.class,
        IAvailabilityChangeListener.Stub.class,
        ExternalInputKeyServiceManager.class,
        ExternalInputKeyServiceHandler.class,
        LogdogCyclicData.class,
        ExternalInputKeyEventListener.class, SiriusxmAudioManager.class,
SiriusxmCpuComManager.class})
public class ExternalInputKeyEventListenerTest {

    /**
     * Member variable for keeping the instances of Handler.
     */
    @Mock
    Handler externalInputKeyHandler;

    /**
     * Member variable for keeping the instances of ExternalInputKeyServiceManager.
     */
    @Mock
    ExternalInputKeyServiceManager mExtInputKeyServiceManager;

    /**
     * Member variable for keeping the instances of SiriusxmCpuComManager.
     */
    @Mock
    SiriusxmCpuComManager mSiriusxmCpuComManager;

    /**
     * Member variable for keeping the instances of ExternalInputKeyEventListener.
     */
    @InjectMocks
    private ExternalInputKeyEventListener externalInputKeyEventListener;

    /**
     * Member variable for keeping the instances of LogUtility.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instances of ExternalInputKeyServiceManager.
     */
    ExternalInputKeyServiceManager extInputKeyServiceManager;

    /**
     * Member variable for keeping the instances of IExternalInputKeyServiceListener.
     */
    IExternalInputKeyServiceListener iExternalInputKeyServiceListener;


    /**
     * Member variable for keeping the instances of IAvailabilityChangeListener.
     */
    private IAvailabilityChangeListener iAvailabilityChangeListener;

    /**
     * Member variable for keeping the instances of ExternalInputKeyServiceHandler.
     */
    @Mock
    ExternalInputKeyServiceHandler externalInputKeyServiceHandler;

    @Mock
    SiriusxmAudioManager mSiriusxmAudioManager;


    @Mock
    SiriusxmCommonInfo mSiriusxmCommonInfo;

    Object mExtInputKeyServiceListenerObject;
    Object mAvailabilityChangeListenerObject;


    /**
     * @brief Method to set up for testing
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        MockitoAnnotations.initMocks(ExternalInputKeyEventListener.class);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        PowerMockito.mockStatic(IAvailabilityChangeListener.Stub.class);
        PowerMockito.whenNew(IAvailabilityChangeListener.Stub.class)
                .withNoArguments()
                .thenReturn(null);
        extInputKeyServiceManager = Mockito.mock(ExternalInputKeyServiceManager.class);
        PowerMockito.mockStatic(ExternalInputKeyServiceManager.class);
        when(ExternalInputKeyServiceManager.getInstance()).thenReturn(extInputKeyServiceManager);
        PowerMockito.mockStatic(SiriusxmCpuComManager.class);
        when(SiriusxmCpuComManager.getInstance()).thenReturn(mSiriusxmCpuComManager);
        PowerMockito.mockStatic(SiriusxmAudioManager.class);
        when(SiriusxmAudioManager.getSiriusxmAudioManagerInstance()).thenReturn(mSiriusxmAudioManager);
        externalInputKeyEventListener = new ExternalInputKeyEventListener(externalInputKeyServiceHandler, extInputKeyServiceManager);
        PowerMockito.whenNew(SiriusxmCommonInfo.class).withNoArguments().thenReturn(mSiriusxmCommonInfo);
        externalInputKeyEventListener = new ExternalInputKeyEventListener(externalInputKeyHandler, extInputKeyServiceManager);
        Whitebox.setInternalState(externalInputKeyEventListener, "mExtInputKeyServiceManager", extInputKeyServiceManager);
        Whitebox.setInternalState(externalInputKeyEventListener, "mLogUtility", mLogUtility);
        Whitebox.setInternalState(externalInputKeyEventListener, "mExtInputKeyHandler", externalInputKeyHandler);
        mAvailabilityChangeListenerObject = setField("mAvailabilityChangeListener");
        mExtInputKeyServiceListenerObject = setField("mExtInputKeyServiceListener");
        iAvailabilityChangeListener = Whitebox.getInternalState(externalInputKeyEventListener, "mAvailabilityChangeListener");
        iExternalInputKeyServiceListener = Whitebox.getInternalState(externalInputKeyEventListener, "mExtInputKeyServiceListener");
        iAvailabilityChangeListener.onAvailabilityChange(EAvailabilityType.BtWifiOnOff, false);
    }



    /**
     * @brief Private Method used to initialize the data members in Util class
     */
    private Object setField(String field) throws Exception {
        Field privateField = Whitebox.getField(ExternalInputKeyEventListener.class, field);
        return privateField.get(externalInputKeyEventListener);
    }

    @Test
    public void test_onKeyCB_RU() throws Exception{
        when(mSiriusxmCommonInfo.getVehicleModelString()).thenReturn(Constants.VehicleModelString.RU);
        Whitebox.invokeMethod(mExtInputKeyServiceListenerObject, "onKeyCB", 1, 1, 1);
    }

    @Test
    public void test_onKeyCB() throws Exception{
        when(mSiriusxmCommonInfo.getVehicleModelString()).thenReturn(Constants.VehicleModelString.DT);
        Whitebox.invokeMethod(mExtInputKeyServiceListenerObject, "onKeyCB", 1, 1, 1);
    }

    @Test
    public void test_onKeyLongPressCB() throws Exception{
        Whitebox.invokeMethod(mExtInputKeyServiceListenerObject, "onKeyLongPressCB", 1);
    }

    @Test
    public void test_manageRadioTuneKnobScroll() throws Exception{
        Whitebox.invokeMethod(mExtInputKeyServiceListenerObject, "manageSiriusTuneKnobScroll", 1);
    }

    @Test
    public void test_manageSeekUpEvent() throws Exception{
        Whitebox.invokeMethod(mExtInputKeyServiceListenerObject, "manageSeekUpEvent", 1);
    }

    @Test
    public void test_manageSeekDownEvent() throws Exception{
        Whitebox.invokeMethod(mExtInputKeyServiceListenerObject, "manageSeekDownEvent", 1);
    }

    /**
     * @brief Method to test getInfotainmentServiceListener
     */
    @Test
    public void test_getInfotainmentServiceListener() {
        externalInputKeyEventListener.getInfotainmentServiceListener();
    }

    /**
     * @brief Method to test getExtInputKeyServiceListener
     */
    @Test
    public void test_getExtInputKeyServiceListener() {
        externalInputKeyEventListener.getExtInputKeyServiceListener();
    }


    @Test
    public void test_keyCbIfcase() throws RemoteException {
        PowerMockito.mockStatic(SiriusxmCommonInfo.class);
        when(SiriusxmCommonInfo.getInstance()).thenReturn(mSiriusxmCommonInfo);
        when(SiriusxmCpuComManager.getInstance().getKeySenseEntertainmentMuteStatus()).thenReturn(SiriusxmConstants.MuteState.ON);
        when(SiriusxmCommonInfo.getInstance().getVehicleModelString()).thenReturn(SiriusxmConstants.VEHICLE_MODEL_RU);
        iExternalInputKeyServiceListener.onKeyCB(EKey.TUNE_SCROLL, 10, EKeyPriority.PRIORITY_RESIDENT);
        iExternalInputKeyServiceListener.onKeyCB(EKey.TUNE_SCROLL, 10, EKeyPriority.PRIORITY_RESIDENT);
    }

    @Test
    public void test_keyCbTune() throws RemoteException {
        PowerMockito.mockStatic(SiriusxmCommonInfo.class);
        when(SiriusxmCommonInfo.getInstance()).thenReturn(mSiriusxmCommonInfo);
        iExternalInputKeyServiceListener.onKeyCB(EKey.TUNE_SCROLL, 10, EKeyPriority.PRIORITY_RESIDENT);
        iExternalInputKeyServiceListener.onKeyCB(EKey.TUNE_SCROLL, 10, EKeyPriority.PRIORITY_RESIDENT);
    }
    @Test
    public void test_keyCbSeekUP() throws RemoteException {
        PowerMockito.mockStatic(SiriusxmCommonInfo.class);
        when(SiriusxmCommonInfo.getInstance()).thenReturn(mSiriusxmCommonInfo);
        iExternalInputKeyServiceListener.onKeyCB(EKey.SEEK_UP, 10, EKeyPriority.PRIORITY_RESIDENT);
        iExternalInputKeyServiceListener.onKeyCB(EKey.SEEK_UP, 10, EKeyPriority.PRIORITY_RESIDENT);
        when(SiriusxmCommonInfo.getInstance().getCallStatus()).thenReturn(true);
        iExternalInputKeyServiceListener.onKeyCB(EKey.SEEK_UP, 10, EKeyPriority.PRIORITY_RESIDENT);
    }


    @Test
    public void test_keyCbSeekDOWN() throws RemoteException {
        PowerMockito.mockStatic(SiriusxmCommonInfo.class);
        when(SiriusxmCommonInfo.getInstance()).thenReturn(mSiriusxmCommonInfo);
        iExternalInputKeyServiceListener.onKeyCB(EKey.SEEK_DOWN, 10, EKeyPriority.PRIORITY_RESIDENT);
        iExternalInputKeyServiceListener.onKeyCB(EKey.SEEK_DOWN, 10, EKeyPriority.PRIORITY_RESIDENT);
    }

    @Test
    public void test_keyCbPreset() throws RemoteException {
        PowerMockito.mockStatic(SiriusxmCommonInfo.class);
        when(SiriusxmCommonInfo.getInstance()).thenReturn(mSiriusxmCommonInfo);

        iExternalInputKeyServiceListener.onKeyCB(EKey.PRESET, 10, EKeyAction.PRESS);

        iExternalInputKeyServiceListener.onKeyCB(EKey.PRESET, 10,EKeyAction.PRESS );
    }

    @Test
    public void test_keyCbLeft() throws RemoteException {
        PowerMockito.mockStatic(SiriusxmCommonInfo.class);
        when(SiriusxmCommonInfo.getInstance()).thenReturn(mSiriusxmCommonInfo);
        when(SiriusxmCommonInfo.getInstance().getCallStatus()).thenReturn(false);
        iExternalInputKeyServiceListener.onKeyCB(EKey.LEFT, 1, EKeyAction.PRESS);
    }

    @Test
    public void test_keyCbNullCase() throws RemoteException {
        PowerMockito.mockStatic(SiriusxmCommonInfo.class);
        when(SiriusxmCommonInfo.getInstance()).thenReturn(mSiriusxmCommonInfo);
        iExternalInputKeyServiceListener.onKeyCB(EKey.LEFT, 1, EKeyAction.PRESS);
    }


    /**
     * @brief Method to test ServiceConnection
     */
    @Test
    public void test_ServiceConnection() {
        try {
            ExternalInputKeyEventListener  externalInputKeyEventListener = new ExternalInputKeyEventListener(externalInputKeyHandler, mExtInputKeyServiceManager);
            Field privateFiled = externalInputKeyEventListener.getClass().getDeclaredField("mExtInputKeyServiceListener");
            privateFiled.setAccessible(true);
            try {
                Object fieldValue = privateFiled.get(externalInputKeyEventListener);
                Class[] cArg = new Class[3];
                cArg[0] = Integer.class;
                cArg[1] = Integer.class;
                cArg[2] = Integer.class;
                Method myMethod = fieldValue.getClass().getDeclaredMethod("onKeyCB", cArg);
                myMethod.invoke(externalInputKeyEventListener, cArg);
            } catch (NoSuchMethodException e) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, e.getMessage());
            } catch (IllegalAccessException e) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, e.getMessage());
            } catch (InvocationTargetException e) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, e.getMessage());
            }
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to testmanageSiriusTuneKnobScroll
     * @throws InvocationTargetException : Throws invocation exception.
     * @throws IllegalAccessException : Throws IllegalAccess exception.
     * @throws NoSuchMethodException : Throws NoSuchMethod exception.
     */
    @Test
    public void test_manageSiriusKeySense() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException, NoSuchFieldException {
        ExternalInputKeyEventListener  externalInputKeyEventListener = new ExternalInputKeyEventListener(externalInputKeyHandler, mExtInputKeyServiceManager);
        Field privateFiled = externalInputKeyEventListener.getClass().getDeclaredField("mExtInputKeyServiceListener");
        privateFiled.setAccessible(true);
        when(mSiriusxmCpuComManager.getKeySenseEntertainmentMuteStatus()).thenReturn(1);
        try {
            Object fieldValue = privateFiled.get(externalInputKeyEventListener);
            Class[] cArg = new Class[3];
            cArg[0] = Integer.class;
            cArg[1] = Integer.class;
            cArg[2] = Integer.class;
            Method myMethod = fieldValue.getClass().getDeclaredMethod("onKeyCB", cArg);
            myMethod.invoke(externalInputKeyEventListener, cArg);
        } catch (NoSuchMethodException e) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to testmanageSiriusTuneKnobScroll
     * @throws InvocationTargetException : Throws invocation exception.
     * @throws IllegalAccessException : Throws IllegalAccess exception.
     * @throws NoSuchMethodException : Throws NoSuchMethod exception.
     */
    @Test
    public void test_manageSiriusTuneKnobScroll_if_case() throws Exception {
        IExternalInputKeyServiceListener listener = Whitebox.getInternalState(externalInputKeyEventListener, "mExtInputKeyServiceListener");
        Whitebox.invokeMethod(listener,
                "manageSiriusTuneKnobScroll", 1);
    }

    /**
     * @brief Method to testmanageSiriusTuneKnobScroll
     * @throws Exception : Throws Exception.
     */
    @Test
    public void test_manageSiriusTuneKnobScroll_elseif_case() throws Exception {
        IExternalInputKeyServiceListener listener = Whitebox.getInternalState(externalInputKeyEventListener, "mExtInputKeyServiceListener");
        Whitebox.invokeMethod(listener,
                "manageSiriusTuneKnobScroll", -1);
    }

    /**
     * @brief Method to testmanageSiriusTuneKnobScroll
     * @throws Exception : Throws Exception.
     */
    @Test
    public void test_manageSiriusTuneKnobScroll_else_case() throws Exception {
        IExternalInputKeyServiceListener listener = Whitebox.getInternalState(externalInputKeyEventListener, "mExtInputKeyServiceListener");
        Whitebox.invokeMethod(listener,
                "manageSiriusTuneKnobScroll", 0);
    }

    /**
     * @brief Method to test manageSeekUpEvent
     * @throws InvocationTargetException : Throws invocation exception.
     * @throws IllegalAccessException : Throws IllegalAccess exception.
     * @throws NoSuchMethodException : Throws NoSuchMethod exception.
     */
    @Test
    public void test_manageSeekUpEvent_case_0() throws Exception {
        IExternalInputKeyServiceListener listener = Whitebox.getInternalState(externalInputKeyEventListener, "mExtInputKeyServiceListener");
        Whitebox.invokeMethod(listener,
                "manageSeekUpEvent", 0);
    }

    /**
     * @brief Method to test manageSeekUpEvent
     * @throws InvocationTargetException : Throws invocation exception.
     * @throws IllegalAccessException : Throws IllegalAccess exception.
     * @throws NoSuchMethodException : Throws NoSuchMethod exception.
     */
    @Test
    public void test_manageSeekUpEvent_case_1() throws Exception {
        IExternalInputKeyServiceListener listener = Whitebox.getInternalState(externalInputKeyEventListener, "mExtInputKeyServiceListener");
        Whitebox.invokeMethod(listener,
                "manageSeekUpEvent", 1);
    }

    /**
     * @brief Method to test manageSeekUpEvent
     * @throws InvocationTargetException : Throws invocation exception.
     * @throws IllegalAccessException : Throws IllegalAccess exception.
     * @throws NoSuchMethodException : Throws NoSuchMethod exception.
     */
    @Test
    public void test_manageSeekUpEvent_case_2() throws Exception {
        IExternalInputKeyServiceListener listener = Whitebox.getInternalState(externalInputKeyEventListener, "mExtInputKeyServiceListener");
        Whitebox.invokeMethod(listener,
                "manageSeekUpEvent", 2);
    }

    /**
     * @brief Method to test manageSeekUpEvent
     * @throws InvocationTargetException : Throws invocation exception.
     * @throws IllegalAccessException : Throws IllegalAccess exception.
     * @throws NoSuchMethodException : Throws NoSuchMethod exception.
     */
    @Test
    public void test_manageSeekUpEvent_case_3() throws Exception {
        IExternalInputKeyServiceListener listener = Whitebox.getInternalState(externalInputKeyEventListener, "mExtInputKeyServiceListener");
        Whitebox.invokeMethod(listener,
                "manageSeekUpEvent", 3);
    }

    /**
     * @brief Method to test manageSeekDownEvent.
     * @throws InvocationTargetException : Throws invocation exception.
     * @throws IllegalAccessException : Throws IllegalAccess exception.
     * @throws NoSuchMethodException : Throws NoSuchMethod exception.
     */
    @Test
    public void test_manageSeekDownEvent_case_0() throws Exception {
        IExternalInputKeyServiceListener listener = Whitebox.getInternalState(externalInputKeyEventListener, "mExtInputKeyServiceListener");
        Whitebox.invokeMethod(listener,
                "manageSeekUpEvent", 0);
    }

    /**
     * @brief Method to test manageSeekDownEvent.
     * @throws InvocationTargetException : Throws invocation exception.
     * @throws IllegalAccessException : Throws IllegalAccess exception.
     * @throws NoSuchMethodException : Throws NoSuchMethod exception.
     */
    @Test
    public void test_manageSeekDownEvent_case_1() throws Exception {
        IExternalInputKeyServiceListener listener = Whitebox.getInternalState(externalInputKeyEventListener, "mExtInputKeyServiceListener");
        Whitebox.invokeMethod(listener,
                "manageSeekUpEvent", 1);
    }

    /**
     * @brief Method to test manageSeekDownEvent.
     * @throws InvocationTargetException : Throws invocation exception.
     * @throws IllegalAccessException : Throws IllegalAccess exception.
     * @throws NoSuchMethodException : Throws NoSuchMethod exception.
     */
    @Test
    public void test_manageSeekDownEvent_case_2() throws Exception {
        IExternalInputKeyServiceListener listener = Whitebox.getInternalState(externalInputKeyEventListener, "mExtInputKeyServiceListener");
        Whitebox.invokeMethod(listener,
                "manageSeekDownEvent", 2);
    }

    /**
     * @brief Method to test manageSeekDownEvent.
     * @throws InvocationTargetException : Throws invocation exception.
     * @throws IllegalAccessException : Throws IllegalAccess exception.
     * @throws NoSuchMethodException : Throws NoSuchMethod exception.
     */
    @Test
    public void test_manageSeekDownEvent_case_3() throws Exception {
        IExternalInputKeyServiceListener listener = Whitebox.getInternalState(externalInputKeyEventListener, "mExtInputKeyServiceListener");
        Whitebox.invokeMethod(listener,
                "manageSeekUpEvent", 3);
    }

    /**
    * @brief Method to test onKeyCB.
    */
    @Test
    public void test_onKeyCB_Scroll() throws Exception {
        IExternalInputKeyServiceListener listener = Whitebox.getInternalState(externalInputKeyEventListener, "mExtInputKeyServiceListener");
        when(mSiriusxmCpuComManager.getKeySenseEntertainmentMuteStatus()).thenReturn(0);
        SiriusxmCommonInfo.getInstance().setVehicleModelString(SiriusxmConstants.VEHICLE_MODEL_RU);
        Whitebox.invokeMethod(listener,"onKeyCB",2,1,32);
        Whitebox.invokeMethod(listener,"onKeyCB",3,2,1);
        Whitebox.invokeMethod(listener,"onKeyCB",4,2,1);
        Whitebox.invokeMethod(listener,"onKeyCB",0,0,0);
        Whitebox.invokeMethod(listener,"onKeyCB",11,1,0);

    }

    /**
     * @brief Method to test onKeyShortPressCB.
     */
    @Test
    public void test_onKeyShortPressCB() throws Exception {
        IExternalInputKeyServiceListener listener = Whitebox.getInternalState(externalInputKeyEventListener, "mExtInputKeyServiceListener");
        Whitebox.invokeMethod(listener,
                "onKeyShortPressCB", 3);
    }
}