/**
 * @file      RadioImageInfoHandlerTest.java
 * @brief     This class contains the Junit test case for RadioDeviceInfoDiagEngModeHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth R
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioImageInfoCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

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
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.mock;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,
        RadioImageInfoHandler.class,
        IRadioServiceCallback.class,
        RadioServiceManager.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioImageInfoHandlerTest {

    /**
     * Member variable for keeping the instance of mRadioServiceInstance.
     */
    @Mock
    WeakReference<RadioServiceManager> mRadioServiceInstance;

    /**
     * Member variable for keeping the instance of mLogUtility.
     */
    LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of RadioServiceManager
     */
    private RadioServiceManager mRadioServiceManager;
    /**
     * Variable to store IRadioServiceCallback instance.
     */
    @Mock
    private IRadioImageInfoCallback mRadioImageInfoCallback;

    /**
     * Member variable for keeping array of callback listeners.
     */
    @Mock
    private RemoteCallbackList<IRadioImageInfoCallback> mCallbackList;


    /**
     * Member variable for keeping the instance of Message
     */
    @Mock
    private Message mMessage;

    /**
     * Member variable for keeping the instance of mRadioImageInfoHandler
     */
    RadioImageInfoHandler mRadioImageInfoHandler;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        PowerMockito.mockStatic(RadioServiceManager.class);
        MockitoAnnotations.initMocks(this);
        mRadioServiceManager = mock(RadioServiceManager.class);
        mRadioImageInfoHandler = new RadioImageInfoHandler(mRadioServiceManager);
        try {
            Field fieldRadioAudioManager = mRadioImageInfoHandler.getClass().getDeclaredField("mRadioServiceInstance");
            FieldSetter.setField(mRadioImageInfoHandler, fieldRadioAudioManager, mRadioServiceInstance);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        when(mRadioServiceInstance.get()).thenReturn(mRadioServiceManager);
        when(mRadioServiceManager.beginImageInfoBroadcast()).thenReturn(RadioConstants.ONE_VALUE);
        when(mRadioServiceManager.getRadioDeviceImageInfoList()).thenReturn(mCallbackList);
        when(mCallbackList.getBroadcastItem(RadioConstants.ZERO_VALUE)).thenReturn(mRadioImageInfoCallback);
    }

    /**
     * @brief Method to test RadioServiceManager is Null
     */
    @Test
    public void test_radioServiceManagerNull() {
        mRadioServiceManager = null;
        mMessage.what = RadioConstants.AIDL_NOTIFY_STATION_CHANGE;
        mRadioImageInfoHandler.handleMessage(mMessage);
    }


    /**
     * @brief Method to test aidl onAlbumArtChanged
     */
    @Test
    public void test_onAlbumArtChanged() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_ALBUM_ART_CHANGED;
        MetaInfo metaInfo = new MetaInfo();
        message.obj = metaInfo;
        mRadioImageInfoHandler.handleMessage(message);
        verify(mRadioImageInfoCallback, times(RadioConstants.ONE_VALUE)).onAlbumArtChanged(any(MetaInfo.class));
        doThrow(RemoteException.class).when(mRadioImageInfoCallback).onAlbumArtChanged((MetaInfo) message.obj);
        mRadioImageInfoHandler.handleMessage(message);
        doThrow(IllegalStateException.class).when(mRadioImageInfoCallback).onAlbumArtChanged((MetaInfo) message.obj);
        mRadioImageInfoHandler.handleMessage(message);

    }

    /**
     * @brief Method to test aidl onStationLogoChanged
     */
    @Test
    public void test_onStationLogoChanged() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_STATION_LOGO_CHANGED;
        StationInfo stationInfo = new StationInfo();
        message.obj = stationInfo;
        mRadioImageInfoHandler.handleMessage(message);
        verify(mRadioImageInfoCallback, times(RadioConstants.ONE_VALUE))
                .onStationLogoChanged(any(StationInfo.class));
    }

    /**
     * @brief Method to test aidl onRequestAlbumArt
     */
    @Test
    public void test_onRequestAlbumArt() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_REQUEST_ALBUM_ART;
        message.arg1 = RadioConstants.ONE_VALUE;
        message.obj = new MetaInfo();
        mRadioImageInfoHandler.handleMessage(message);
        verify(mRadioImageInfoCallback, times(RadioConstants.ONE_VALUE))
                .onRequestAlbumArt(anyInt(), any(MetaInfo.class));
    }

    /**
     * @brief Method to test aidl onDisplayImageTypeChanged
     */
    @Test
    public void test_onDisplayImageTypeChanged() throws RemoteException {
        Message message =  new Message();
        message.what = RadioConstants.AIDL_NOTIFY_SLIDE_SHOW_STATUS_CHANGE;
        message.obj = RadioConstants.ONE_VALUE;
        mRadioImageInfoHandler.handleMessage(message);
        verify(mRadioImageInfoCallback, times(RadioConstants.ONE_VALUE))
                .onDisplayImageTypeChanged(1);
    }
}

