/**
 * @file       ExternalInputKeyEventListenerTest.java
 * @brief      Class for communicating with the ExternalInputKeyServiceHandler.
 *             Provides the external input keys events.
 * @copyright  COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Remyamol.V
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;


import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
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
import org.powermock.reflect.Whitebox;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;


/**
 * @brief Junit Test class for ExternalInputKeyEventListener.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ExternalInputKeyEventListener.class, LogUtility.class, ServiceInterfaceManager.class})
public class ExternalInputKeyEventListenerTest {

    /**
     * Member variable for keeping the instances of Handler.
     */
    @Mock
    ServiceEventHandler mServiceEventHandler;

    /**
     * Member variable for keeping the instances of ExternalInputKeyServiceManager.
     */
    ExternalInputKeyEventListener mExternalInputKeyEventListener;

    /**
     * Member variable for keeping the instances of ExternalInputKeyEventListener.
     */
    @Mock
    IExternalInputKeyServiceListener mExtInputKeyServiceListener;
    /**
     * Member variable for keeping the instances of LogUtility.
     */
    @Mock
    private LogUtility mLogUtility;

    @Mock
    private ExternalInputKeyServiceManager mExternalInputKeyServiceManager;
    private ServiceInterfaceManager mServiceInterfaceManager;
    private RadioHmiServiceInterface mRadioHmiServiceInterface;
    private MediaHmiData mMediaHmiData;
    private SiriusxmHmiServiceInterface mSxmServiceInterface;

    /**
     * @brief Method to set up for testing
     */
    @Before
    public void setUp() throws NoSuchFieldException {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mExternalInputKeyEventListener = new ExternalInputKeyEventListener(mServiceEventHandler,
                mExternalInputKeyServiceManager);
        mExtInputKeyServiceListener = Whitebox.getInternalState(mExternalInputKeyEventListener,
                "mExtInputKeyServiceListener");
        mServiceInterfaceManager = mock(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        mRadioHmiServiceInterface = mock(RadioHmiServiceInterface.class);
        when(mServiceInterfaceManager.getRadioHmiServiceInterface())
                .thenReturn(mRadioHmiServiceInterface);
        mMediaHmiData = mock(MediaHmiData.class);
        when(mServiceInterfaceManager.getMediaHmiData())
                .thenReturn(mMediaHmiData);
        when(mMediaHmiData.getCurrentSourceStateData())
                .thenReturn(mock(SourceStateInfo.class));
        mSxmServiceInterface = mock(SiriusxmHmiServiceInterface.class);
        when(mServiceInterfaceManager.getSiriusxmHmiServiceInterface())
                .thenReturn(mSxmServiceInterface);
    }


    /**
     * @brief Method to test getExtInputKeyServiceListener BROWSE_ENTER.
     */
    @Test
    public void test_onKeyPress_BROWSE_ENTER() throws RemoteException {
        when(mRadioHmiServiceInterface.getSeekProgressStatus()).thenReturn(true);
        when(mRadioHmiServiceInterface.getFastSeekProgressStatus()).thenReturn(true);
        mExtInputKeyServiceListener.onKeyCB(EKey.BROWSE_ENTER, EKeyAction.RELEASE,0);
    }


    /**
     * @brief Method to test getExtInputKeyServiceListener TUNE_SCROLL.
     */
    @Test
    public void test_onKeyPress_TUNE_SCROLL() throws RemoteException {
        mExtInputKeyServiceListener.onKeyCB(EKey.TUNE_SCROLL, EKeyAction.RELEASE,0);
    }


    /**
     * @brief Method to test getExtInputKeyServiceListener SEEK_UP, RELEASE
     */
    @Test
    public void test_onKeyPress_SEEK_UP() throws RemoteException {
        mExtInputKeyServiceListener.onKeyCB(EKey.SEEK_UP, EKeyAction.RELEASE,0);
    }

    /**
     * @brief Method to test getExtInputKeyServiceListener SEEK_UP, SHORT_PRESS
     */
    @Test
    public void test_onKeyPress_SEEK_UP_SHORT_PRESS() throws RemoteException {
        when(mSxmServiceInterface.isActiveCallAvailable()).thenReturn(false);
        when(mMediaHmiData.getCurrentSourceStateData().getSourceType()).thenReturn(6);
        mExtInputKeyServiceListener.onKeyCB(EKey.SEEK_UP, EKeyAction.SHORT_PRESS,0);
    }

    /**
     * @brief Method to test getExtInputKeyServiceListener SEEK_UP, LONG_PRESS
     */
    @Test
    public void test_onKeyPress_SEEK_UP_LONG_PRESS() throws RemoteException {
        when(mSxmServiceInterface.isActiveCallAvailable()).thenReturn(false);
        when(mMediaHmiData.getCurrentSourceStateData().getSourceType()).thenReturn(6);
        mExtInputKeyServiceListener.onKeyCB(EKey.SEEK_UP, EKeyAction.LONG_PRESS,0);
    }

    /**
     * @brief Method to test getExtInputKeyServiceListener SEEK_UP, RELEASE
     */
    @Test
    public void test_onKeyPress_SEEK_UP_RELEASE() throws RemoteException {
        when(mSxmServiceInterface.isActiveCallAvailable()).thenReturn(false);
        when(mMediaHmiData.getCurrentSourceStateData().getSourceType()).thenReturn(6);
        mExtInputKeyServiceListener.onKeyCB(EKey.SEEK_UP, EKeyAction.RELEASE,0);
    }

    /**
     * @brief Method to test getExtInputKeyServiceListener SEEK_UP, DEFAULT
     */
    @Test
    public void test_onKeyPress_SEEK_UP_DEFAULT() throws RemoteException {
        when(mSxmServiceInterface.isActiveCallAvailable()).thenReturn(false);
        when(mMediaHmiData.getCurrentSourceStateData().getSourceType()).thenReturn(6);
        mExtInputKeyServiceListener.onKeyCB(EKey.SEEK_UP, -1,0);
    }

    /**
     * @brief Method to test getExtInputKeyServiceListener SEEK_UP, RELEASE
     */
    @Test
    public void test_onKeyPress_SEEK_DOWN() throws RemoteException {
        mExtInputKeyServiceListener.onKeyCB(EKey.SEEK_DOWN, EKeyAction.RELEASE,0);
    }

    /**
     * @brief Method to test getExtInputKeyServiceListener SEEK_UP, SHORT_PRESS
     */
    @Test
    public void test_onKeyPress_SEEK_DOWN_SHORT_PRESS() throws RemoteException {
        when(mSxmServiceInterface.isActiveCallAvailable()).thenReturn(false);
        when(mMediaHmiData.getCurrentSourceStateData().getSourceType()).thenReturn(6);
        mExtInputKeyServiceListener.onKeyCB(EKey.SEEK_DOWN, EKeyAction.SHORT_PRESS,0);
    }

    /**
     * @brief Method to test getExtInputKeyServiceListener SEEK_UP, LONG_PRESS
     */
    @Test
    public void test_onKeyPress_SEEK_DOWN_LONG_PRESS() throws RemoteException {
        when(mSxmServiceInterface.isActiveCallAvailable()).thenReturn(false);
        when(mMediaHmiData.getCurrentSourceStateData().getSourceType()).thenReturn(6);
        mExtInputKeyServiceListener.onKeyCB(EKey.SEEK_DOWN, EKeyAction.LONG_PRESS,0);
    }
    /**
     * @brief Method to test getExtInputKeyServiceListener SEEK_DOWN, RELEASE
     */
    @Test
    public void test_onKeyPress_SEEK_DOWN_RELEASE() throws RemoteException {
        when(mSxmServiceInterface.isActiveCallAvailable()).thenReturn(false);
        when(mMediaHmiData.getCurrentSourceStateData().getSourceType()).thenReturn(6);
        mExtInputKeyServiceListener.onKeyCB(EKey.SEEK_DOWN, EKeyAction.RELEASE,0);
    }

    /**
     * @brief Method to test getExtInputKeyServiceListener SEEK_DOWN, DEFAULT
     */
    @Test
    public void test_onKeyPress_SEEK_DOWN_DEFAULT() throws RemoteException {
        when(mSxmServiceInterface.isActiveCallAvailable()).thenReturn(false);
        when(mMediaHmiData.getCurrentSourceStateData().getSourceType()).thenReturn(6);
        mExtInputKeyServiceListener.onKeyCB(EKey.SEEK_DOWN, -1,0);
    }


    /**
     * @brief Method to test getExtInputKeyServiceListener BACK
     */
    @Test
    public void test_onKeyPress_BACK() throws RemoteException {
        mExtInputKeyServiceListener.onKeyCB(EKey.BACK, EKeyAction.RELEASE,0);
    }

    /**
     * @brief Method to test getExtInputKeyServiceListener BACK, SHORT_PRESS
     */
    @Test
    public void test_onKeyPress_BACK_SHORT_PRESS() throws RemoteException {
        mExtInputKeyServiceListener.onKeyCB(EKey.BACK, EKeyAction.SHORT_PRESS,0);
    }

    /**
     * @brief Method to test getExtInputKeyServiceListener BACK, LONG_PRESS
     */
    @Test
    public void test_onKeyPress_BACK_LONG_PRESS() throws RemoteException {
        mExtInputKeyServiceListener.onKeyCB(EKey.BACK, EKeyAction.LONG_PRESS,0);
    }

    /**
     * @brief Method to test getExtInputKeyServiceListener BACK, DEFAULT
     */
    @Test
    public void test_onKeyPress_BACK_DEFAULT() throws RemoteException {
        mExtInputKeyServiceListener.onKeyCB(EKey.BACK, -1,0);
    }

    /**
     * @brief Method to test getExtInputKeyServiceListener DEFAULT
     */
    @Test
    public void test_onKeyPress_DEFAULT() throws RemoteException {
        mExtInputKeyServiceListener.onKeyCB(-1, EKeyAction.RELEASE,0);
    }

    /**
     * @brief Method to test getExtInputKeyServiceListener else
     */
    @Test
    public void test_onKeyPress_else() throws RemoteException {
        Whitebox.setInternalState(mExternalInputKeyEventListener, "mServiceEventHandler", (Object[]) null);
        mExtInputKeyServiceListener.onKeyCB(EKey.BACK, EKeyAction.RELEASE,0);
    }

    /**
     * @brief Method to test onKeyLongPressCB
     */
    @Test
    public void test_onKeyLongPressCB() throws RemoteException {
        mExtInputKeyServiceListener.onKeyLongPressCB(0);
    }

    /**
     * @brief Method to test getExtInputKeyServiceListener
     */
    @Test
    public void test_getExtInputKeyServiceListener() throws RemoteException {
        Whitebox.setInternalState(mExternalInputKeyEventListener, "mExtInputKeyServiceListener", mExtInputKeyServiceListener);
        Assert.assertNotNull(mExternalInputKeyEventListener.getExtInputKeyServiceListener());
    }


    /**
     * Method to test onKeyShortPressCB.
     **/
    @Test
    public void test_onKeyShortPressCB() throws Exception {
        mExternalInputKeyEventListener.getExtInputKeyServiceListener().onKeyShortPressCB(1);
    }

    /**
     * Method to test manageTuneKnobLongPressSeekUp.
     **/
    @Test
    public void test_manageTuneKnobLongPressSeekUp() throws Exception {
        Whitebox.invokeMethod(mExternalInputKeyEventListener.getExtInputKeyServiceListener(), "manageTuneKnobLongPressSeekUp");
    }

    /**
     * Method to test manageTuneKnobLongPressSeekDown.
     **/
    @Test
    public void test_manageTuneKnobLongPressSeekDown() throws Exception {
        Whitebox.invokeMethod(mExternalInputKeyEventListener.getExtInputKeyServiceListener(),
                "manageTuneKnobLongPressSeekDown");
    }

    /**
     * Method to test manageTuneKnobSeekRelease.
     **/
    @Test
    public void test_manageTuneKnobSeekRelease() throws Exception {
        Whitebox.invokeMethod(mExternalInputKeyEventListener.getExtInputKeyServiceListener(),
                "manageTuneKnobSeekRelease");
    }

    /**
     * Method to test getRadioHmiServiceInterface.
     **/
    @Test
    public void test_getRadioHmiServiceInterface() throws Exception {
        Whitebox.invokeMethod(mExternalInputKeyEventListener.getExtInputKeyServiceListener(),
                "getRadioHmiServiceInterface");
    }

    /**
     * Method to test manageBackButtonEvent.
     **/
    @Test
    public void test_manageBackButtonEvent() throws Exception {
        Whitebox.invokeMethod(mExternalInputKeyEventListener,"manageBackButtonEvent");
    }

    /**
     * Method to test getSourceType.
     **/
    @Test
    public void test_getSourceType() throws Exception {
        Whitebox.invokeMethod(mExternalInputKeyEventListener,"getSourceType");
    }

    /**
     * Method to test manageTuneKnobScroll.
     **/
    @Test
    public void test_manageTuneKnobScroll() throws Exception {
        Whitebox.invokeMethod(mExternalInputKeyEventListener.getExtInputKeyServiceListener(),
                "manageTuneKnobScroll", 1);
        Whitebox.invokeMethod(mExternalInputKeyEventListener.getExtInputKeyServiceListener(),
                "manageTuneKnobScroll", -1);
        Whitebox.invokeMethod(mExternalInputKeyEventListener.getExtInputKeyServiceListener(),
                "manageTuneKnobScroll", 0);
    }
}