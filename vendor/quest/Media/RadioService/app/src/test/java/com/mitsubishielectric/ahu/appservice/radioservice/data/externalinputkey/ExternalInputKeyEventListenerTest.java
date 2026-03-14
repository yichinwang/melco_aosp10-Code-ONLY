/**
 * @file ExternalInputKeyEventListenerTest.java
 * @brief Class for communicating with the ExternalInputKeyServiceHandler.
 * Provides the external input keys events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Arjun M R
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey;

import android.os.Handler;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.KeySenseServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;


import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * @brief Junit Test class for ExternalInputKeyEventListener.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, KeySenseServiceManager.class,
        RadioFrameworkInterface.class,
        IAvailabilityChangeListener.Stub.class,
        ExternalInputKeyServiceManager.class,
        ExternalInputKeyServiceHandler.class,
        RadioCommonInfo.class,
        LogdogCyclicData.class,
        ExternalInputKeyEventListener.class})
@PowerMockListener(AnnotationEnabler.class)
public class ExternalInputKeyEventListenerTest {

    /**
     * Member variable for keeping the instances of Handler.
     */
    @Mock
    Handler externalInputKeyHandler;

    /**
     * Member variable for keeping the instances of ExternalInputKeyServiceManager.
     */
    ExternalInputKeyServiceManager extInputKeyServiceManager;

    /**
     * Member variable for keeping the instances of IExternalInputKeyServiceListener.
     */
    IExternalInputKeyServiceListener iExternalInputKeyServiceListener;

    /**
     * Member variable for keeping the instances of ExternalInputKeyEventListener.
     */
    private ExternalInputKeyEventListener externalInputKeyEventListener;

    /**
     * Member variable for keeping the instances of IAvailabilityChangeListener.
     */
    private IAvailabilityChangeListener iAvailabilityChangeListener;

    /**
     * Member variable for keeping the instances of LogUtility.
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instances of ExternalInputKeyServiceHandler.
     */
    @Mock
    ExternalInputKeyServiceHandler externalInputKeyServiceHandler;
    @Mock
    KeySenseServiceManager mKeySenseManager;

    @Mock
    RadioCommonInfo mRadioCommonInfo;

    Object mExtInputKeyServiceListenerObject;
    Object mAvailabilityChangeListenerObject;

    /**
     * @brief Method to set up for testing
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(IAvailabilityChangeListener.Stub.class);
        PowerMockito.mockStatic(KeySenseServiceManager.class);
        PowerMockito.whenNew(IAvailabilityChangeListener.Stub.class)
                .withNoArguments()
                .thenReturn(null);
        PowerMockito.mockStatic(LogUtility.class);
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        extInputKeyServiceManager = Mockito.mock(ExternalInputKeyServiceManager.class);
        PowerMockito.mockStatic(ExternalInputKeyServiceManager.class);
        when(ExternalInputKeyServiceManager.getInstance()).thenReturn(extInputKeyServiceManager);
        MockitoAnnotations.initMocks(this);
        externalInputKeyEventListener = new ExternalInputKeyEventListener(externalInputKeyServiceHandler, extInputKeyServiceManager);
        PowerMockito.whenNew(RadioCommonInfo.class).withNoArguments().thenReturn(mRadioCommonInfo);
        PowerMockito.whenNew(KeySenseServiceManager.class).withNoArguments().thenReturn(mKeySenseManager);
        externalInputKeyEventListener = new ExternalInputKeyEventListener(externalInputKeyHandler, extInputKeyServiceManager);
        Whitebox.setInternalState(externalInputKeyEventListener, "mExtInputKeyServiceManager", extInputKeyServiceManager);
        Whitebox.setInternalState(externalInputKeyEventListener, "mLogUtility", mLogUtility);
        Whitebox.setInternalState(externalInputKeyEventListener, "mExtInputKeyHandler", externalInputKeyHandler);
        mAvailabilityChangeListenerObject = setField("mAvailabilityChangeListener");
        mExtInputKeyServiceListenerObject = setField("mExtInputKeyServiceListener");
        iAvailabilityChangeListener = Whitebox.getInternalState(externalInputKeyEventListener, "mAvailabilityChangeListener");
        iExternalInputKeyServiceListener = Whitebox.getInternalState(externalInputKeyEventListener, "mExtInputKeyServiceListener");
        Whitebox.setInternalState(externalInputKeyEventListener, "mKeySenseManager", mKeySenseManager);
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
        when(mKeySenseManager.getKeySenseEntertainmentMuteStatus()).thenReturn(RadioConstants.KeySenseMuteStatus.MUTE_ON);
        when(mRadioCommonInfo.getVehicleModelString()).thenReturn(Constants.VehicleModelString.RU);
        Whitebox.setInternalState(mKeySenseManager, "mLogUtility", mLogUtility);
        Whitebox.invokeMethod(mExtInputKeyServiceListenerObject, "onKeyCB", 1, 1, 1);
}

    @Test
    public void test_onKeyCB() throws Exception{
        when(mRadioCommonInfo.getVehicleModelString()).thenReturn(Constants.VehicleModelString.DT);
        Whitebox.setInternalState(mKeySenseManager, "mLogUtility", mLogUtility);
        Whitebox.invokeMethod(mExtInputKeyServiceListenerObject, "onKeyCB", 1, 1, 1);
    }

@Test
public void test_onKeyLongPressCB() throws Exception{
        Whitebox.invokeMethod(mExtInputKeyServiceListenerObject, "onKeyLongPressCB", 1);
}

@Test
public void test_onKeyShortPressCB() throws Exception{
        Whitebox.invokeMethod(mExtInputKeyServiceListenerObject, "onKeyShortPressCB", 1);
}

@Test
public void test_manageRadioTuneKnobScroll() throws Exception{
        Whitebox.invokeMethod(mExtInputKeyServiceListenerObject, "manageRadioTuneKnobScroll", 1);
}

@Test
public void test_manageSeekUpEvent() throws Exception{
        Whitebox.invokeMethod(mExtInputKeyServiceListenerObject, "manageSeekUpEvent", 1);
}

@Test
public void test_manageSeekDownEvent() throws Exception{
        Whitebox.invokeMethod(mExtInputKeyServiceListenerObject, "manageSeekDownEvent", 1);
}

@Test
public void test_stopFastSeekProgress() throws Exception{
        when(extInputKeyServiceManager.isRadioFastSeeking()).thenReturn(true);
        Whitebox.invokeMethod(mExtInputKeyServiceListenerObject, "stopFastSeekProgress" );
}

@Test
public void test_stopSeekProgress() throws Exception{
    when(extInputKeyServiceManager.isRadioSeeking()).thenReturn(true);
        Whitebox.invokeMethod(mExtInputKeyServiceListenerObject, "stopSeekProgress" );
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

    /**
     * @brief Method to test unMuteAudio
     */
    @Test
    public void test_unMuteAudio() throws Exception{
        Whitebox.invokeMethod(externalInputKeyEventListener, "unMuteAudio");
    }

    /**
     * @brief Method to test cancelFastSeekProgress
     */
    @Test
    public void test_cancelFastSeekProgress() throws Exception{
        when(extInputKeyServiceManager.isRadioFastSeeking()).thenReturn(true);
        Whitebox.invokeMethod(externalInputKeyEventListener, "cancelFastSeekProgress");
    }

    /**
     * @brief Method to test cancelSeekProgress
     */
    @Test
    public void test_cancelSeekProgress() throws Exception{
        when(extInputKeyServiceManager.isRadioSeeking()).thenReturn(true);
        Whitebox.invokeMethod(externalInputKeyEventListener, "cancelSeekProgress");
    }

    /**
     * @brief Method to test stopSeekProgress
     */
    @Test
    public void test_cancelScanStationList() throws Exception{
        Whitebox.invokeMethod(externalInputKeyEventListener, "cancelScanStationList");
    }

    @Test
    public void test_keyCbTune() throws RemoteException {
        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getActiveButtonAction())
                .thenReturn(RadioConstants.ActiveButtonAction.SWC_FAST_SEEK);
        when(mRadioCommonInfo.isRadioSource())
                .thenReturn(true);
        iExternalInputKeyServiceListener.onKeyCB(EKey.TUNE_SCROLL, 10, EKeyPriority.PRIORITY_RESIDENT);
        when(mRadioCommonInfo.isRadioSource())
                .thenReturn(false);
        iExternalInputKeyServiceListener.onKeyCB(EKey.TUNE_SCROLL, 10, EKeyPriority.PRIORITY_RESIDENT);
 }
    @Test
    public void test_keyCbSeekUP() throws RemoteException {
        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getActiveButtonAction())
                .thenReturn(RadioConstants.ActiveButtonAction.SWC_FAST_SEEK);
        when(mRadioCommonInfo.isRadioSource())
                .thenReturn(true);
        iExternalInputKeyServiceListener.onKeyCB(EKey.SEEK_UP, 10, EKeyPriority.PRIORITY_RESIDENT);
        when(mRadioCommonInfo.isRadioSource())
                .thenReturn(false);
        iExternalInputKeyServiceListener.onKeyCB(EKey.SEEK_UP, 10, EKeyPriority.PRIORITY_RESIDENT);
    }


    @Test
    public void test_keyCbSeekDOWN() throws RemoteException {
        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getActiveButtonAction())
                .thenReturn(RadioConstants.ActiveButtonAction.SWC_FAST_SEEK);
        when(mRadioCommonInfo.isRadioSource())
                .thenReturn(true);
        iExternalInputKeyServiceListener.onKeyCB(EKey.SEEK_DOWN, 10, EKeyPriority.PRIORITY_RESIDENT);
        when(mRadioCommonInfo.isRadioSource())
                .thenReturn(false);
        iExternalInputKeyServiceListener.onKeyCB(EKey.SEEK_DOWN, 10, EKeyPriority.PRIORITY_RESIDENT);
    }

    @Test
    public void test_keyCbPreset() throws RemoteException {
        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getActiveButtonAction())
                .thenReturn(RadioConstants.ActiveButtonAction.SWC_FAST_SEEK);
        when(mRadioCommonInfo.isRadioSource())
                .thenReturn(true);
        iExternalInputKeyServiceListener.onKeyCB(EKey.PRESET, 10, EKeyAction.PRESS);
        when(mRadioCommonInfo.isRadioSource())
                .thenReturn(false);
        iExternalInputKeyServiceListener.onKeyCB(EKey.PRESET, 10,EKeyAction.PRESS );
    }



}
