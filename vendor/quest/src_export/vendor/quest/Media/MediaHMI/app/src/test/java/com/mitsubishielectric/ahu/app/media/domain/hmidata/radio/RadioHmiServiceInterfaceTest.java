/**
 * @file       RadioHmiServiceInterfaceTest.java
 * @brief      This file contains test implementation of RadioHmiServiceInterface class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Lasitha M
 */
package com.mitsubishielectric.ahu.app.media.domain.hmidata.radio;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.TestUtils;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.MixedPresetModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.RadioPlaybackControlModelImpl;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import junit.framework.Assert;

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
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ITEM_INVALID;
import static junit.framework.Assert.assertFalse;
import static junit.framework.Assert.assertNotNull;
import static junit.framework.Assert.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for RadioHmiServiceInterface class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({Bundle.class,MixedPresetModelImpl.class,Message.class,
        LogUtility.class,
        RadioHmiServiceInterface.class
})
@PowerMockListener(AnnotationEnabler.class)
public class RadioHmiServiceInterfaceTest {

    /**
     * Variable to store invalid value constant.
     */
    private static final int INVALID_VALUE = -1;

    /**
     * Variable to store mock object of RadioHmiServiceInterface.
     */
    @InjectMocks
    private RadioHmiServiceInterface mRadioHmiServiceInterface;

    /**
     * Variable to store mock object of RadioPlaybackControlModelImpl.
     */
    private RadioPlaybackControlModelImpl mRadioPlaybackControlModelImpl;

    /**
     * Variable to store mock object of IRadioServiceInterface.
     */
    @Mock
    private IRadioServiceInterface mRadioServiceInterface;

    /**
     * Variable to store mock object of Message.
     */
    @Mock
    private Message mMessage;

    /**
     * Variable to store mock object of RadioHmiData.
     */
    @Mock
    private RadioHmiData mRadioHmiData;

    /**
     * Variable to store mock object of StationInfo.
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Variable to store mock object of Bundle.
     */
    @Mock
    private Bundle mBundle;

    /**
     * Variable to store mock object of StationIdInfo.
     */
    @Mock
    private StationIdInfo mStationIdInfo;

    /**
     * Variable to store mock object of MetaInfo.
     */
    @Mock
    private MetaInfo mMetaInfo;

    /**
     * ArrayList to store Preset list.
     */
    private List<PresetInfo> mPresetList= new ArrayList<PresetInfo>();

    /**
     * Variable to store mock object of Handler.
     */
    @Mock
    Handler mHandler;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        try {
            Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
            FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, mRadioServiceInterface);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test initialize().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_initialize() throws Exception {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        Field mRadioServiceInterfaceField =
                mRadioHmiServiceInterface.getClass().getDeclaredField("mRadioServiceInterface");
        mRadioServiceInterfaceField.setAccessible(true);
        IRadioServiceInterface mIRadioServiceInterface =
                (IRadioServiceInterface) mRadioServiceInterfaceField.get(mRadioHmiServiceInterface);
        assertEquals(mRadioServiceInterface, mIRadioServiceInterface);
    }

    /**
     * @brief Method to test initialize() with null.
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_initializeNull() throws Exception {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                mRadioHmiServiceInterface.getClass()
                        .getDeclaredField("mRadioServiceInterface");
        mRadioServiceInterfaceField.setAccessible(true);
        IRadioServiceInterface mIRadioServiceInterface =
                (IRadioServiceInterface) mRadioServiceInterfaceField.get(mRadioHmiServiceInterface);
        assertEquals(null, mIRadioServiceInterface);
    }

    /**
     * @brief Method to test changeWaveBand() to USB.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_changeWaveBandUsb() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.CHANGE_WAVE_BAND, Constants.SourceType.USB1);
        mRadioHmiServiceInterface.changeWaveBand(Constants.SourceType.USB1);
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test changeWaveBand() to BTA.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_changeWaveBandBt1() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.CHANGE_WAVE_BAND, Constants.SourceType.BTA);
        mRadioHmiServiceInterface.changeWaveBand(Constants.SourceType.BTA);
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test changeWaveBand() to BT2.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_changeWaveBandBt2() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.CHANGE_WAVE_BAND, Constants.SourceType.BTA);
        mRadioHmiServiceInterface.changeWaveBand(Constants.SourceType.BTA);
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test changeWaveBand() to AM.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_changeWaveBandAm() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.CHANGE_WAVE_BAND, Constants.SourceType.RADIO_AM);
        mRadioHmiServiceInterface.changeWaveBand(Constants.SourceType.RADIO_AM);
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test changeWaveBand() to FM.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_changeWaveBandFm() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.CHANGE_WAVE_BAND, Constants.SourceType.RADIO_FM);
        mRadioHmiServiceInterface.changeWaveBand(Constants.SourceType.RADIO_FM);
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test changeWaveBand() to None.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_changeWaveBandNone() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.CHANGE_WAVE_BAND, Constants.SourceType.NONE);
        mRadioHmiServiceInterface.changeWaveBand(Constants.SourceType.NONE);
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test changeWaveBand() with INVALID value.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_changeWaveBandInvalid() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.CHANGE_WAVE_BAND, INVALID_VALUE);
        mRadioHmiServiceInterface.changeWaveBand(INVALID_VALUE);
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test changeWaveBand() when mRadioHmiServiceInterface is null.
     * @exception RemoteException: Handle RemoteException.
     * @exception NoSuchFieldError: thrown when required field is not found.
     */
    @Test
    public void test_changeWaveBandNull() throws RemoteException, NoSuchFieldException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                mRadioHmiServiceInterface.getClass()
                        .getDeclaredField("mRadioServiceInterface");
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.changeWaveBand(Constants.SourceType.USB1);
        verify(mRadioServiceInterface,never()).changeWaveBand(anyInt(), anyInt());
    }

    /**
     * @brief Method to test seek with previous button press.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_seekPrev() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.CHANGE_WAVE_BAND,Constants.SkipDirection.PREV,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        mRadioHmiServiceInterface.seek(Constants.SkipDirection.PREV,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }


    /**
     * @brief Method to test seek with next button press.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_seekNext() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.CHANGE_WAVE_BAND,Constants.SkipDirection.NEXT,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        mRadioHmiServiceInterface.seek(Constants.SkipDirection.NEXT,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test seek with Invalid button.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_seekInvalid() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.CHANGE_WAVE_BAND,INVALID_VALUE, RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        mRadioHmiServiceInterface.seek(INVALID_VALUE, RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test seek with null.
     * @exception RemoteException: Handle RemoteException.
     * @exception NoSuchFieldError: thrown when required field is not found.
     */
    @Test
    public void test_seekNull() throws RemoteException, NoSuchFieldException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                mRadioHmiServiceInterface.getClass()
                        .getDeclaredField("mRadioServiceInterface");
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.seek(Constants.SkipDirection.NEXT,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        verify(mRadioServiceInterface,never()).seek(anyInt(),anyInt());
    }

    /**
     * @brief Method to test seek to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_seekException() throws RemoteException {
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        doThrow(RemoteException.class).when(mRadioServiceInterface).seek(anyInt(),anyInt());
        mRadioHmiServiceInterface.seek(Constants.SkipDirection.NEXT,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL);
    }

    /**
     * @brief Method to test tune scan.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_tuneScan() throws RemoteException, NoSuchFieldException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        Field mRadioServiceInterfaceField =
                mRadioHmiServiceInterface.getClass()
                        .getDeclaredField("mRadioServiceInterface");
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.tuneScan(Constants.SkipDirection.NEXT,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL,true);
        mRadioServiceInterface.tuneScan(Constants.SkipDirection.NEXT,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL,true);
        verify(mRadioServiceInterface, atLeastOnce()).tuneScan(Constants.SkipDirection.NEXT,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL,true);

    }

    /**
     * @brief Method to test tune scan when null.
     * @exception RemoteException: Handle RemoteException.
     * @exception NoSuchFieldError: Thrown when required field is not found.
     */
    @Test
    public void test_tuneScanNull() throws RemoteException, NoSuchFieldException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        Field mRadioServiceInterfaceField =
                mRadioHmiServiceInterface.getClass().getDeclaredField("mRadioServiceInterface");
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.tuneScan(Constants.SkipDirection.NEXT,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL,true);

    }

    /**
     * @brief Method to test tune scan cancel.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_cancelTuneScan() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.RadioHmiRequest.CANCEL_TUNE_SCAN);
        mRadioHmiServiceInterface.cancelTuneScan();
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test cancelTuneScan to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_cancelTuneScanException() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.RadioHmiRequest.CANCEL_TUNE_SCAN);
        doThrow(RemoteException.class).when(mRadioServiceInterface).cancelTuneScan();
        mRadioHmiServiceInterface.cancelTuneScan();
    }

    /**
     * @brief Method to test cancelTuneScan when null.
     * @exception RemoteException: Handle RemoteException.
     * @exception NoSuchFieldError: Thrown when required field is not found.
     */
    @Test
    public void test_cancelTuneScanServiceInterfaceNull() throws RemoteException, NoSuchFieldException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                mRadioHmiServiceInterface.getClass().getDeclaredField("mRadioServiceInterface");
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.cancelTuneScan();
        verify(mRadioServiceInterface, never()).cancelTuneScan();
    }

    /**
     * @brief Method to test stop tune scan.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stopTuneScan() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.RadioHmiRequest.STOP_TUNE_SCAN);
        doThrow(RemoteException.class).when(mRadioServiceInterface).stopTuneScan();
        mRadioHmiServiceInterface.stopTuneScan();
    }

     /**
     * @brief Method to test stopTuneScan when null.
     * @exception RemoteException: Handle RemoteException.
     * @exception NoSuchFieldError: Thrown when required field is not found.
     */
    @Test
    public void test_stopTuneScanRServiceInterfaceNull() throws RemoteException, NoSuchFieldException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                mRadioHmiServiceInterface.getClass().getDeclaredField("mRadioServiceInterface");
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.stopTuneScan();
        verify(mRadioServiceInterface, never()).stopTuneScan();
    }

    /**
     * @brief Method to test stopTuneScan to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stopTuneScanException() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.RadioHmiRequest.STOP_TUNE_SCAN);
        doThrow(RemoteException.class).when(mRadioServiceInterface).stopTuneScan();
        mRadioHmiServiceInterface.stopTuneScan();
    }

    /**
     * @brief Method to test step with previous button press.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stepPrev() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Bundle mBundle = new Bundle();
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.STEP,mBundle);
        mRadioHmiServiceInterface.step(Constants.SkipDirection.PREV,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL, mStationInfo.getFrequency(), RadioConstants.AM_STEP_SIZE);
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test step with next button press.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stepNext() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Bundle mBundle = new Bundle();
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.STEP,mBundle);
        mRadioHmiServiceInterface.step(Constants.SkipDirection.NEXT,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL,  mStationInfo.getFrequency(), RadioConstants.AM_STEP_SIZE);
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test step with Invalid.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stepInvalid() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Bundle mBundle = new Bundle();
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.STEP,mBundle);
        mRadioHmiServiceInterface.step(INVALID_VALUE,  RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                MediaConstants.CONST_ZERO, RadioConstants.AM_STEP_SIZE);
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test step when null.
     * @exception RemoteException: Handle RemoteException.
     * @exception NoSuchFieldError: Thrown when required field is not found.
     */
    @Test
    public void test_stepNull() throws RemoteException, NoSuchFieldException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                mRadioHmiServiceInterface.getClass()
                        .getDeclaredField("mRadioServiceInterface");
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.step(Constants.SkipDirection.NEXT,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL,  mStationInfo.getFrequency(), RadioConstants.AM_STEP_SIZE);
        verify(mRadioServiceInterface, never()).step(anyInt(), anyInt(), anyInt(),  anyInt());
    }

    /**
     * @brief Method to test step to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stepException() throws RemoteException {
        doThrow(RemoteException.class).when(mRadioServiceInterface).step(anyInt(), anyInt(), anyInt(),  anyInt());
        mRadioHmiServiceInterface.step(Constants.SkipDirection.NEXT,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL,  mStationInfo.getFrequency(), RadioConstants.AM_STEP_SIZE);
    }

    /**
     * @brief Method to test tune frequency with AM.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_tuneFrequencyAm() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.SEEK,RadioConstants.Band.BAND_AM,
                mStationInfo.getFrequency());
        mRadioHmiServiceInterface.tuneFrequency(RadioConstants.Band.BAND_AM,
                mStationInfo.getFrequency());
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test tune frequency with FM.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_tuneFrequencyFm() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.SEEK,RadioConstants.Band.BAND_FM,
                mStationInfo.getFrequency());
        mRadioHmiServiceInterface.tuneFrequency(RadioConstants.Band.BAND_FM,
                mStationInfo.getFrequency());
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test tune frequency with invalid.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_tuneFrequencyInvalid() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.SEEK,INVALID_VALUE,
                MediaConstants.CONST_ALPHA_MAX);
        mRadioHmiServiceInterface.tuneFrequency(INVALID_VALUE,
                MediaConstants.CONST_ALPHA_MAX);
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test tune frequency with null.
     * @exception RemoteException: Handle RemoteException.
     * @exception NoSuchFieldError: Thrown when required field is not found.
     */
    @Test
    public void test_tuneFrequencyNull() throws RemoteException, NoSuchFieldException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                mRadioHmiServiceInterface.getClass()
                        .getDeclaredField("mRadioServiceInterface");
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.tuneFrequency(INVALID_VALUE,
                MediaConstants.CONST_ALPHA_MAX);
        verify(mRadioServiceInterface, never())
                .tuneFrequency(anyInt(), anyInt());
    }

    /**
     * @brief Method to test cancelSeek to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_tuneFrequencyException() throws RemoteException {
        Mockito.when(mRadioServiceInterface.tuneFrequency(anyInt(), anyInt()))
                .thenReturn(CONST_ONE);
        int result = mRadioServiceInterface.tuneFrequency(anyInt(), anyInt());
        assertEquals(result, CONST_ONE);
        doThrow(RemoteException.class).when(mRadioServiceInterface).tuneFrequency(anyInt(), anyInt());
        mRadioHmiServiceInterface.tuneFrequency(1, 1);
    }

    /**
     * @brief Method to test getCurrentStationInfo().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentStationInfo() throws RemoteException {
        Mockito.when(mRadioServiceInterface.getCurrentStationInfo()).thenReturn(mStationInfo);
        assertEquals(mStationInfo, mRadioHmiServiceInterface.getCurrentStationInfo());
        verify(mRadioHmiData, atLeast(CONST_ONE)).setRadioStationInfo(mStationInfo);
    }

    /**
     * @brief Method to test getCurrentStationInfo() returns exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentStationInfoException() throws RemoteException {
        Mockito.when(mRadioServiceInterface.getCurrentStationInfo()).thenThrow(new RemoteException());
        assertEquals(null, mRadioHmiServiceInterface.getCurrentStationInfo());
    }

    /**
     * @brief     Method to test getCurrentStationInfo() with return null.
     * @exception Exception: Handle unhandled exception.
     * @exception NoSuchFieldError: thrown when required field is not found.
     */
    @Test
    public void test_getCurrentStationInfoNull() throws RemoteException, NoSuchFieldException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                mRadioHmiServiceInterface.getClass().getDeclaredField("mRadioServiceInterface");
        mRadioServiceInterfaceField.setAccessible(true);
        assertEquals(null, mRadioHmiServiceInterface.getCurrentStationInfo());
    }

    /**
     * @brief Method to test getCurrentMetadata().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentMetadata() throws RemoteException {
        Mockito.when(mRadioServiceInterface.getCurrentMetaData()).thenReturn(mMetaInfo);
        assertEquals(mMetaInfo, mRadioHmiServiceInterface.getCurrentMetadata());
    }

    /**
     * @brief Method to test getCurrentMetadata() return exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentMetadataException() throws RemoteException {
        Mockito.when(mRadioServiceInterface.getCurrentMetaData()).thenThrow(new RemoteException());
        assertEquals(null, mRadioHmiServiceInterface.getCurrentMetadata());
    }

    /**
     * @brief Method to test getCurrentMetadata() when mRadioHmiServiceInterface is null.
     * @exception RemoteException: Handle RemoteException.
     * @exception NoSuchFieldError: thrown when required field is not found.
     */
    @Test
    public void test_getCurrentMetadataNull() throws RemoteException, NoSuchFieldException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                mRadioHmiServiceInterface.getClass()
                        .getDeclaredField("mRadioServiceInterface");
        mRadioServiceInterfaceField.setAccessible(true);
        assertEquals(null, mRadioHmiServiceInterface.getCurrentMetadata());
    }

    /**
     * @brief Method to test getPresetList().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPresetList() throws RemoteException{
        Mockito.when(mRadioServiceInterface.getPresetList()).thenReturn(mPresetList);
        assertEquals(mPresetList, mRadioHmiServiceInterface.getPresetList());
    }

    /**
     * @brief Method to test getPresetList() return exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPresetListException() throws RemoteException {
        Mockito.when(mRadioServiceInterface.getPresetList()).thenThrow(new RemoteException());
        mRadioHmiServiceInterface.getPresetList();
        Mockito.verify(mRadioServiceInterface, atLeastOnce()).getPresetList();
    }

    /**
     * @brief Method to test getPresetList() with return null.
     * @exception Exception: Handle unhandled exception.
     * @exception NoSuchFieldError: thrown when required field is not found.
     */
    @Test
    public void test_getPresetListNull() throws RemoteException, NoSuchFieldException {
        Mockito.when(mRadioServiceInterface.getPresetList()).thenReturn(null);
        assertEquals(null, mRadioHmiServiceInterface.getPresetList());
    }

    /**
     * @brief Method to test requestScanStationList().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_requestScanStationList() throws RemoteException{
        Mockito.when(mRadioServiceInterface.requestScanStationList(RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY))
                .thenReturn(CONST_ONE);
        int result = mRadioServiceInterface.requestScanStationList(RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        assertEquals(result, CONST_ONE);
    }

    /**
     * @brief Method to test requestScanStationList().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_requestScanStationListException() throws RemoteException{
        Mockito.when(mRadioServiceInterface
                .requestScanStationList(RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY))
                .thenThrow(new RemoteException());
        assertEquals(CONST_ZERO, mRadioHmiServiceInterface
                .requestScanStationList(RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY));
    }

    /**
     * @brief Method to test getPresetList() with return null.
     * @exception Exception: Handle unhandled exception.
     * @exception NoSuchFieldError: thrown when required field is not found.
     */
    @Test
    public void test_requestScanStationListNull() throws RemoteException, NoSuchFieldException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                mRadioHmiServiceInterface.getClass()
                        .getDeclaredField("mRadioServiceInterface");
        mRadioServiceInterfaceField.setAccessible(true);
        assertEquals(CONST_ZERO, mRadioHmiServiceInterface
                .requestScanStationList(RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY));
    }

    /**
     * @brief Method to test requestGetStationList().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_requestGetStationList() throws RemoteException{
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Bundle mBundle = new Bundle();
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.SEEK,mBundle);
        mRadioHmiServiceInterface.requestGetStationList(Constants.SourceType.RADIO_FM,
                CONST_ZERO, CONST_ZERO, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief     Method to test cancelSeek().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_requestGetStationListInterfaceNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.requestGetStationList(Constants.SourceType.RADIO_FM,
                CONST_ZERO, CONST_ZERO, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test cancelSeek to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_requestGetStationListException() throws RemoteException {
        doThrow(RemoteException.class).when(mRadioServiceInterface).requestGetStationList(Constants.SourceType.RADIO_FM,
                CONST_ZERO, CONST_ZERO, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        mRadioHmiServiceInterface.requestGetStationList(Constants.SourceType.RADIO_FM,
                CONST_ZERO, CONST_ZERO, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test requestGetStationList() with return null.
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_requestGetStationListInvalid() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Bundle mBundle = new Bundle();
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.SEEK,mBundle);
        mRadioHmiServiceInterface.requestGetStationList(INVALID_VALUE,
                CONST_ZERO, CONST_ZERO, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test requestGetStationList to None.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_requestGetStationListNone() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Bundle mBundle = new Bundle();
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.SEEK,mBundle);
        mRadioHmiServiceInterface.requestGetStationList(Constants.SourceType.NONE,
                CONST_ZERO, CONST_ZERO, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test requestGetStationList to None.
     * @exception RemoteException: Handle RemoteException.
     * @exception NoSuchFieldError: thrown when required field is not found.
     */
    @Test
    public void test_requestGetStationListNull() throws RemoteException, NoSuchFieldException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                mRadioHmiServiceInterface.getClass().getDeclaredField("mRadioServiceInterface");
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.requestGetStationList(Constants.SourceType.NONE,
                CONST_ZERO, CONST_ZERO, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mRadioServiceInterface,
                never()).requestGetStationList(Constants.SourceType.NONE,
                CONST_ZERO, CONST_ZERO, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test cancelRequestScanStationList to one.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_cancelRequestScanListOne() throws RemoteException {
        Mockito.when(mRadioServiceInterface.cancelRequestScanStationList())
                .thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mRadioHmiServiceInterface
                .cancelRequestScanStationList());
    }

    /**
     * @brief Method to test test_cancelRequestScanStationList_zero() to zero.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_cancelRequestScanListZero() throws RemoteException {
        Mockito.when(mRadioServiceInterface.cancelRequestScanStationList())
                .thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO, mRadioHmiServiceInterface
                .cancelRequestScanStationList());
    }

    /**
     * @brief Method to test cancelRequestScanStationList when exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_cancelRequestScanListException() throws RemoteException {
        Mockito.when(mRadioServiceInterface.cancelRequestScanStationList())
                .thenThrow(new RemoteException());
        assertEquals(CONST_ZERO, mRadioHmiServiceInterface
                .cancelRequestScanStationList());
    }

    /**
     * @brief Method to test test_cancelRequestScanStationList_zero() to zero.
     * @exception RemoteException: Handle RemoteException.
     * @exception NoSuchFieldError: thrown when required field is not found.
     */
    @Test
    public void test_cancelRequestScanListNull() throws RemoteException,
            NoSuchFieldException {

        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                mRadioHmiServiceInterface.getClass()
                        .getDeclaredField("mRadioServiceInterface");
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.cancelRequestScanStationList();
        verify(mRadioServiceInterface,never()).cancelRequestScanStationList();
    }

    /**
     * @brief Method to test storePreset to zero.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_storePresetZero() throws RemoteException {
        Mockito.when(mRadioServiceInterface.storePreset(CONST_ONE,
                mStationInfo, "")).thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO, mRadioHmiServiceInterface
                .storePreset(CONST_ONE, mStationInfo, ""));
    }

    /**
     * @brief Method to test test_storePreset_one() to zero.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_storePresetOne() throws RemoteException {
        Mockito.when(mRadioServiceInterface.storePreset(CONST_ONE,
                mStationInfo, "")).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mRadioHmiServiceInterface
                .storePreset(CONST_ONE, mStationInfo, ""));
    }

    /**
     * @brief Method to test storePreset when exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_storePresetException() throws RemoteException {
        Mockito.when(mRadioServiceInterface.storePreset(CONST_ONE,
                mStationInfo, "")).thenThrow(new RemoteException());
        assertEquals(CONST_ZERO, mRadioHmiServiceInterface
                .storePreset(CONST_ONE, mStationInfo, ""));
    }

    /**
     * @brief Method to test storePreset when exception.
     * @exception RemoteException: Handle RemoteException.
     * @exception NoSuchFieldError: thrown when required field is not found.
     */
    @Test
    public void test_storePresetNull() throws RemoteException, NoSuchFieldException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                mRadioHmiServiceInterface.getClass()
                        .getDeclaredField("mRadioServiceInterface");
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.storePreset(CONST_ONE, mStationInfo, "");
        verify(mRadioServiceInterface,never()).storePreset(anyInt(),eq(mStationInfo),
                eq("stationicon"));
    }

    /**
     * @brief Method to test test_deletePreset_one() to zero.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_deletePresetOne() throws RemoteException {
        Mockito.when(mRadioServiceInterface.deletePreset(CONST_ONE)).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mRadioHmiServiceInterface.deletePreset(CONST_ONE));
    }

    /**
     * @brief Method to test deletePreset when exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_deletePresetException() throws RemoteException {
        Mockito.when(mRadioServiceInterface.deletePreset(CONST_ONE)).thenThrow(new RemoteException());
        assertEquals(CONST_ZERO, mRadioHmiServiceInterface.deletePreset(CONST_ONE));
    }

    /**
     * @brief Method to test test_deletePreset_zero() when null.
     * @exception RemoteException: Handle RemoteException.
     * @exception NoSuchFieldError: thrown when required field is not found.
     */
    @Test
    public void test_deletePresetNull() throws RemoteException, NoSuchFieldException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                mRadioHmiServiceInterface.getClass()
                        .getDeclaredField("mRadioServiceInterface");
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.deletePreset(CONST_ZERO);
        verify(mRadioServiceInterface,never()).deletePreset(anyInt());
    }

    /**
     * @brief Method to test test_tunePreset_zero() to zero.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_tunePresetZero() throws RemoteException {
        Mockito.when(mRadioServiceInterface
                .tunePreset(CONST_ZERO, mStationIdInfo)).thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO, mRadioHmiServiceInterface
                .tunePreset(CONST_ZERO, mStationIdInfo));
    }

    /**
     * @brief Method to test test_tunePreset_zero() to zero.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_tunePresetOne() throws RemoteException {
        Mockito.when(mRadioServiceInterface
                .tunePreset(CONST_ZERO, mStationIdInfo )).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mRadioHmiServiceInterface
                .tunePreset(CONST_ZERO, mStationIdInfo));
    }

    /**
     * @brief Method to test test_tunePreset_zero() to zero.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_tunePresetInvalid() throws RemoteException {
        Mockito.when(mRadioServiceInterface
                .tunePreset(CONST_ZERO, mStationIdInfo)).thenReturn(INVALID_VALUE);
        assertEquals(INVALID_VALUE, mRadioHmiServiceInterface
                .tunePreset(CONST_ZERO, mStationIdInfo));
    }

    /**
     * @brief Method to test tunePreset when exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_tunePresetException() throws RemoteException {
        Mockito.when(mRadioServiceInterface
                .tunePreset(CONST_ZERO, mStationIdInfo)).thenThrow(new RemoteException());
    }

    /**
     * @brief Method to test tunePreset to null.
     * @exception RemoteException: Handle RemoteException.
     * @exception NoSuchFieldError: thrown when required field is not found.
     */
    @Test
    public void test_tunePresetNull() throws RemoteException, NoSuchFieldException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                mRadioHmiServiceInterface.getClass().
                        getDeclaredField("mRadioServiceInterface");
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.tunePreset(mPresetList.size(), mStationIdInfo);
    }

    /**
     * @brief Method to test tuneStation to zero.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_tuneStationZero() throws RemoteException {
        when(mRadioHmiServiceInterface.tuneService(mStationIdInfo)).thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO,mRadioServiceInterface.tuneService(mStationIdInfo));
    }

    /**
     * @brief Method to test tuneStation to one.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_tuneStationOne() throws RemoteException {
        when(mRadioServiceInterface.tuneService(mStationIdInfo)).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE,mRadioServiceInterface.tuneService(mStationIdInfo));
    }

    /**
     * @brief Method to test tuneStation to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_tuneStationException() throws RemoteException {
        when(mRadioHmiServiceInterface.tuneService(mStationIdInfo)).thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO,mRadioHmiServiceInterface.tuneService(mStationIdInfo));
    }

    /**
     * @brief     Method to test cancelSeek().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_tuneStationInterfaceNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.tuneService(mStationIdInfo);
    }

    /**
     * @brief Method to test getPresetListVisibleItems() with equals.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPresetListVisibleItemsEquals() throws RemoteException {
        int visibleItemCount = 4;
        Mockito.when(mRadioServiceInterface.getPresetListVisibleItems(visibleItemCount))
                .thenReturn(mPresetList);
        assertEquals(mPresetList, mRadioHmiServiceInterface
                .getPresetListVisibleItems(visibleItemCount));
    }

    /**
     * @brief     Method to test getPresetListVisibleItems().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPresetVisibleItemsInterfaceNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField = null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.getPresetListVisibleItems(1);
    }

    /**
     * @brief Method to test cancelSeek to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPresetVisibleItemsException() throws RemoteException {
        doThrow(RemoteException.class).when(mRadioServiceInterface).getPresetListVisibleItems(anyInt());
        mRadioHmiServiceInterface.getPresetListVisibleItems(1);
    }

    /**
     * @brief Method to test getPresetListVisibleItems() with null.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPresetVisibleItemsNull() throws RemoteException{
        int visibleItemCount = 4;
        Mockito.when(mRadioServiceInterface.getPresetListVisibleItems(visibleItemCount))
                .thenReturn(null);
        assertEquals(null, mRadioHmiServiceInterface
                .getPresetListVisibleItems(visibleItemCount));
    }

    /**
     * @brief Method to test getPresetListVisibleItems() with not null.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPresetVisibleItemsNotNull() throws RemoteException {
        int visibleItemCount = 4;
        mPresetList = mRadioServiceInterface.getPresetListVisibleItems(visibleItemCount);
        assertNotNull(mPresetList);
    }

    /**
     * @brief Method to test getPresetListVisibleItems() with verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPresetVisibleItemsVerify() throws RemoteException{
        int visibleItemCount = 4;
        mRadioServiceInterface.getPresetListVisibleItems(visibleItemCount);
        verify(mRadioServiceInterface, atLeast(1))
                .getPresetListVisibleItems(visibleItemCount);
    }

    /**
     * @brief Method to test playConfirmationTone() for valid cases.
     */
    @Test
    public void test_playConfirmationToneValid() throws RemoteException {
        mRadioServiceInterface.playConfirmationTone(CONST_ZERO);
        verify(mRadioServiceInterface,atLeastOnce()).playConfirmationTone(CONST_ZERO);
    }


    /**
     * @brief     Method to test playConfirmationTone().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_playConfirmationToneInterfaceNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.playConfirmationTone(CONST_ZERO);
    }

    /**
     * @brief Method to test cancelSeek to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_playConfirmationToneException() throws RemoteException {
        doThrow(RemoteException.class).when(mRadioServiceInterface).playConfirmationTone(CONST_ZERO);
        mRadioHmiServiceInterface.playConfirmationTone(CONST_ZERO);
    }

    /**
     * @brief Method to test playConfirmationTone() for verifying.
     */
    @Test
    public void test_playConfirmationToneVerify() throws RemoteException {
        mRadioServiceInterface.playConfirmationTone(CONST_ZERO);
        verify(mRadioServiceInterface,atLeastOnce()).playConfirmationTone(CONST_ZERO);
    }

    /**
     * @brief Method to test playConfirmationTone() never calls service interface.
     */
    @Test
    public void test_playConfirmationToneInvalid() throws NoSuchFieldException, RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                mRadioHmiServiceInterface.getClass().
                        getDeclaredField("mRadioServiceInterface");
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.playConfirmationTone(CONST_ZERO);
        verify(mRadioServiceInterface,never()).playConfirmationTone(anyInt());
    }

    /**
     * @brief     Method to test stopSeek().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stopSeekVerify() throws RemoteException {
        mRadioServiceInterface.stopSeek();
        verify(mRadioServiceInterface,atLeastOnce()).stopSeek();
    }

    /**
     * @brief     Method to test stopSeek().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stopSeekInterfaceNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.stopSeek();
    }

    /**
     * @brief Method to test getAmSettingInfo to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stopSeekException() throws RemoteException {
        doThrow(RemoteException.class).when(mRadioServiceInterface).stopSeek();
        mRadioHmiServiceInterface.stopSeek();
    }

    /**
     * @brief     Method to test getCurrentBand() for verifying..
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentBandVerify() throws RemoteException {
        mRadioServiceInterface.getCurrentBand();
        verify(mRadioServiceInterface,atLeastOnce()).getCurrentBand();
    }

    /**
     * @brief     Method to test cancelSeek().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentBandInterfaceNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.getCurrentBand();
    }

    /**
     * @brief Method to test cancelSeek to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentBandException() throws RemoteException {
        doThrow(RemoteException.class).when(mRadioServiceInterface).getCurrentBand();
        mRadioHmiServiceInterface.getCurrentBand();
    }

    /**
     * @brief     Method to test getCurrentBand() with valid value.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentBandValid() throws RemoteException {
        Mockito.when(mRadioServiceInterface.getCurrentBand())
                .thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mRadioHmiServiceInterface
                .getCurrentBand());
    }

    /**
     * @brief     Method to test getCurrentBand() with invalid value.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentBandInvalid() throws RemoteException {
        Mockito.when(mRadioServiceInterface.getCurrentBand())
                .thenReturn(ITEM_INVALID);
        assertEquals(ITEM_INVALID, mRadioHmiServiceInterface
                .getCurrentBand());
    }

    /**
     * @brief     Method to test stopSeek().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stopSeekOne() throws RemoteException {
        Mockito.when(mRadioServiceInterface
                .stopSeek()).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mRadioHmiServiceInterface
                .stopSeek());
    }

    /**
     * @brief     Method to test stopSeek().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_stopSeekInvalid() throws RemoteException {
        Mockito.when(mRadioServiceInterface
                .cancelSeek()).thenReturn(INVALID_VALUE);
        assertEquals(INVALID_VALUE, mRadioHmiServiceInterface
                .cancelSeek());
    }

    /**
     * @brief     Method to test cancelSeek().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_cancelSeek_verify() throws RemoteException {
        mRadioServiceInterface.cancelSeek();
        verify(mRadioServiceInterface,atLeastOnce()).cancelSeek();
    }

    /**
     * @brief     Method to test cancelSeek().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_cancelSeekInterfaceNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.cancelSeek();
    }

    /**
     * @brief Method to test cancelSeek to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_cancelSeekException() throws RemoteException {
        doThrow(RemoteException.class).when(mRadioServiceInterface).cancelSeek();
        mRadioHmiServiceInterface.cancelSeek();
    }

    /**
     * @brief     Method to test cancelSeek().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_cancelSeekOne() throws RemoteException {
        Mockito.when(mRadioServiceInterface
                .cancelSeek()).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mRadioHmiServiceInterface
                .cancelSeek());
    }


    /**
     * @brief     Method to test getAmSettingInfo().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_unregisterHmiKeyInterfaceNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
    }

    /**
     * @brief Method to test getAmSettingInfo to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_unregisterHmiManagerException() throws RemoteException {
        doThrow(RemoteException.class).when(mRadioServiceInterface).getRegion();
    }

    /**
     * @brief     Method to test cancelSeek().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_cancelSeekInvalid() throws RemoteException {
        Mockito.when(mRadioServiceInterface
                .cancelSeek()).thenReturn(INVALID_VALUE);
        assertEquals(INVALID_VALUE, mRadioHmiServiceInterface
                .cancelSeek());
    }

    /**
     * @brief     Method to test getFmSettingInfo().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getFmSettingInfo() throws RemoteException {
        mRadioHmiServiceInterface.getFmSettingInfo();
    }

    /**
     * @brief     Method to test getFmSettingInfo().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getFmSettingInfoInterfaceNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField = null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.getFmSettingInfo();
        verify(mRadioServiceInterface,never()).getFmSettingInfo();
    }

    /**
     * @brief Method to test tuneStation to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getFmSettingInfoException() throws RemoteException {
        Mockito.when(mRadioServiceInterface.getFmSettingInfo()).thenThrow(new RemoteException());
        mRadioHmiServiceInterface.getFmSettingInfo();
    }

    /**
     * @brief     Method to test getAmSettingInfo().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getAmSettingInfo() throws RemoteException {
        mRadioHmiServiceInterface.getAmSettingInfo();
    }

    /**
     * @brief     Method to test getAmSettingInfo().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getAmSettingInterfaceNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField = null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.getAmSettingInfo();
        verify(mRadioServiceInterface,never()).getAmSettingInfo();
    }

    /**
     * @brief Method to test getAmSettingInfo to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getAmSettingInfoException() throws RemoteException {
        Mockito.when(mRadioServiceInterface.getAmSettingInfo()).thenThrow(new RemoteException());
        mRadioHmiServiceInterface.getAmSettingInfo();
    }

    /**
     * @brief     Method to test getPresetHighlightIndex().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPresetHighlightIndex() throws RemoteException {
        mRadioHmiServiceInterface.getPresetHighlightIndex();
        assertNotNull(mRadioHmiServiceInterface.getPresetHighlightIndex());
    }

    /**
     * @brief Method to test getTunedPresetStationShortName().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getTunedPresetStationShortName() throws RemoteException {
        mRadioHmiServiceInterface.getTunedPresetStationShortName();
        assertNull(mRadioHmiServiceInterface.getTunedPresetStationShortName());
    }

    /**
     * @brief Method to test getCountryCode().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCountryCode() throws RemoteException {
        mRadioHmiServiceInterface.getCountryCode();
        assertNotNull(mRadioHmiServiceInterface.getCountryCode());
    }

    /**
     * @brief     Method to test getPresetHighlightIndex().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPresetIndexInterfaceNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.getPresetHighlightIndex();
        verify(mRadioServiceInterface,never()).getPresetHighlightIndex();
    }

    /**
     * @brief Method to test getPresetHighlightIndex to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPresetHighlightIndexException() throws RemoteException {
        Mockito.when(mRadioServiceInterface.getPresetHighlightIndex()).thenThrow(new RemoteException());
        mRadioHmiServiceInterface.getPresetHighlightIndex();
    }

    /**
     * @brief     Method to test setPresetHighlightIndex().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setPresetHighlightIndex() throws RemoteException {
        mRadioHmiServiceInterface.setPresetHighlightIndex(1);
        assertNotNull( mRadioHmiServiceInterface.getPresetHighlightIndex());
    }

    /**
     * @brief     Method to test setPresetHighlightIndex().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setPresetHighlightIndexInterfaceNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField = null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.setPresetHighlightIndex(1);
        verify(mRadioServiceInterface,never()).setPresetHighlightIndex(1);
    }

    /**
     * @brief Method to test setPresetHighlightIndex to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setPresetHighlightIndexException() throws RemoteException {
        doThrow(RemoteException.class).when(mRadioServiceInterface).setPresetHighlightIndex(anyInt());
        mRadioHmiServiceInterface.setPresetHighlightIndex(1);
    }

    /**
     * @brief     Method to test getFastSeekProgressStatus().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getFastSeekProgressStatus() throws RemoteException {
        mRadioHmiServiceInterface.getFastSeekProgressStatus();
        assertNotNull( mRadioHmiServiceInterface.getFastSeekProgressStatus());
    }

    /**
     * @brief     Method to test setPresetHighlightIndex().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getFastSeekProgressInterfaceNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField = null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.getFastSeekProgressStatus();
        verify(mRadioServiceInterface,never()).getFastSeekProgressStatus();
    }

    /**
     * @brief Method to test setPresetHighlightIndex to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getFastSeekProgressStatusException() throws RemoteException {
        doThrow(RemoteException.class).when(mRadioServiceInterface).getFastSeekProgressStatus();
        mRadioHmiServiceInterface.getFastSeekProgressStatus();
    }

    /**
     * @brief     Method to test getSeekProgressStatus().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getSeekProgressStatus() throws RemoteException {
        mRadioHmiServiceInterface.getSeekProgressStatus();
        assertNotNull( mRadioHmiServiceInterface.getSeekProgressStatus());
    }

    /**
     * @brief     Method to test setPresetHighlightIndex().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getSeekProgressStatusInterfaceNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField = null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.getSeekProgressStatus();
        verify(mRadioServiceInterface,never()).getSeekProgressStatus();
    }

    /**
     * @brief Method to test setPresetHighlightIndex to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getSeekProgressStatusException() throws RemoteException {
        doThrow(RemoteException.class).when(mRadioServiceInterface).getSeekProgressStatus();
        mRadioHmiServiceInterface.getSeekProgressStatus();
    }

    /**
     * @brief     Method to test isRadioServiceBound().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_isRadioServiceBound() throws RemoteException {
        mRadioHmiServiceInterface.isRadioServiceBound();
        assertNotNull(mRadioHmiServiceInterface.isRadioServiceBound());
    }

    /**
     * @brief     Method to test changeRadioMute().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_isRadioServiceBoundRadioServiceInterfaceNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        mRadioHmiServiceInterface.isRadioServiceBound();
    }

    /**
     * @brief     Method to test changeRadioMute().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_changeRadioMute() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.RadioHmiRequest.CHANGE_RADIO_MUTE,RadioConstants.ONE_VALUE);
        doThrow(RemoteException.class).when(mRadioServiceInterface).changeRadioMute(RadioConstants.ONE_VALUE);
        mRadioHmiServiceInterface.changeRadioMute(RadioConstants.ONE_VALUE);
    }

    /**
     * @brief     Method to test changeRadioMute().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_changeRadioMuteInterfaceNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField = null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.changeRadioMute(1);
    }

    /**
     * @brief Method to test changeRadioMute to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_changeRadioMuteException() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.CHANGE_RADIO_MUTE, RadioConstants.ONE_VALUE);
        mRadioHmiServiceInterface.changeWaveBand(RadioConstants.ONE_VALUE);
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief     Method to test requestRadioMuteState().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_requestRadioMuteState() throws RemoteException {
        mRadioHmiServiceInterface.requestRadioMuteState();
        assertNotNull(mRadioHmiServiceInterface.requestRadioMuteState());
    }

    /**
     * @brief     Method to test requestRadioMuteState().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_requestRadioMuteStateInterfaceNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField = null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.requestRadioMuteState();
    }

    /**
     * @brief Method to test cancelSeek to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_requestRadioMuteStateException() throws RemoteException {
        doThrow(RemoteException.class).when(mRadioServiceInterface).requestRadioMuteState();
        mRadioHmiServiceInterface.requestRadioMuteState();
    }


    /**
     * @brief     Method to test registerHmiExtInputKeyManager().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_registerHmiExtInputKeyManagerNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField = null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
    }

    /**
     * @brief Method to test setMixedPresetIndex to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_registerHmiExtInputKeyException() throws RemoteException {
        doThrow(RemoteException.class).when(mRadioServiceInterface).getAnnouncementActiveStatus();
    }


    /**
     * @brief     Method to test getPhoneCallActiveState() with active state value.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPhoneCallActiveStateValid() throws RemoteException {
        Mockito.when(mRadioServiceInterface.getPhoneCallActiveState())
                .thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mRadioHmiServiceInterface
                .getPhoneCallActiveState());
    }


    /**
     * @brief     Method to test getPhoneCallActiveState else case.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPhoneCallActiveStateValid_else() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, null);
        assertEquals(RadioConstants.CallState.INVALID_CALL_STATE, mRadioHmiServiceInterface
                .getPhoneCallActiveState());
    }

    /**
     * @brief     Method to test test_getPhoneCallActiveState() with deactive state value.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPhoneCallActiveStateInvalid() throws RemoteException {
        Mockito.when(mRadioServiceInterface.getPhoneCallActiveState())
                .thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO, mRadioHmiServiceInterface
                .getPhoneCallActiveState());
    }

    /**
     * @brief     Method to test test_getPhoneCallActiveState() with null exception handling.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPhoneCallActiveStateNull() throws RemoteException {
        mRadioServiceInterface = null;
        assertNull("Verify that object is null", mRadioServiceInterface);
    }

    /**
     * @brief     Method to test test_getPhoneCallActiveState() with not null exception handling.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPhoneCallActiveStateNotNull() throws RemoteException {
        assertNotNull("Verify that object is not null", mRadioServiceInterface);
    }

    /**
     * @brief     Method to test setFindLowestHighlightIndexStatus().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setFindLowestHighlightIndexStatusTrue() throws RemoteException {
        Mockito.when(mRadioServiceInterface.getFindLowestHighlightIndexStatus()).thenReturn(true);
        mRadioHmiServiceInterface.setFindLowestHighlightIndexStatus(true);
        assertTrue(mRadioHmiServiceInterface.getFindLowestHighlightIndexStatus());
    }

    /**
     * @brief     Method to test setFindLowestHighlightIndexStatus().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setFindLowestHighlightIndexStatusElse() throws RemoteException, NoSuchFieldException {
        Mockito.when(mRadioServiceInterface.getFindLowestHighlightIndexStatus()).thenReturn(true);
        mRadioHmiServiceInterface.setFindLowestHighlightIndexStatus(true);
        assertTrue(mRadioHmiServiceInterface.getFindLowestHighlightIndexStatus());
    }


    /**
     * @brief     Method to test setFindLowestHighlightIndexStatus().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setFindLowestHighlightIndexStatusFalse() throws RemoteException {
        mRadioHmiServiceInterface.setFindLowestHighlightIndexStatus(false);
        assertFalse( mRadioHmiServiceInterface.getFindLowestHighlightIndexStatus());
    }

    /**
     * @brief     Method to test test_setFindLowestHighlightIndexStatus().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setFindLowestHighlightIndexStatusNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField = null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.setFindLowestHighlightIndexStatus(true);
        verify(mRadioServiceInterface,never()).setFindLowestHighlightIndexStatus(true);
    }

    /**
     * @brief Method to test test_setFindLowestHighlightIndexStatus to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setFindLowestHighlightIndexStatus() throws RemoteException {
        doThrow(RemoteException.class).when(mRadioServiceInterface).setFindLowestHighlightIndexStatus(false);
        mRadioHmiServiceInterface.setFindLowestHighlightIndexStatus(false);
    }

    /**
     * @brief     Method to test getRegion().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getRegion() throws RemoteException {
        Mockito.when(mRadioServiceInterface.getRegion()).thenReturn(2);
        assertNotNull(mRadioHmiServiceInterface.getRegion());
    }

    /**
     * @brief     Method to test getRegion().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getRegionNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
        mRadioHmiServiceInterface.getRegion();
        verify(mRadioServiceInterface,never()).getRegion();
    }

    /**
     * @brief Method to test getRegion to exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getRegionException() throws RemoteException {
        Mockito.when(mRadioServiceInterface.getRegion()).thenThrow(new RemoteException());
        mRadioHmiServiceInterface.getRegion();
    }

    /**
     * @brief Method to test clearFilteredStationList().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_clearFilteredStationList() throws RemoteException {
        mRadioHmiServiceInterface.clearFilteredStationList(1);
    }

    /**
     * @brief Method to test getGenreList().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getGenreList() throws RemoteException {

        mRadioHmiServiceInterface.getGenreList(1);
    }


    /**
     * @brief Method to test getEnsembleList().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getEnsembleList() throws RemoteException {

        mRadioHmiServiceInterface.getEnsembleList();
    }

    /**
     * @brief     Method to test setFilteredStationListByEnsemble().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setFilteredStationListByEnsemble() throws RemoteException {

        List<EnsembleInfo> ensembles =new ArrayList<>();
        EnsembleInfo ensembleInfo=mock(EnsembleInfo.class);
        ensembles.add(ensembleInfo);
        mRadioHmiServiceInterface.setFilteredStationListByEnsemble(1,ensembles);

    }

    /**
     * @brief     Method to test setFilteredStationListByPty().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setFilteredStationListByPty() throws RemoteException {

        List<PtyInfo> ptyList =new ArrayList<>();
        PtyInfo ptyInfo=mock(PtyInfo.class);
        ptyList.add(ptyInfo);
        mRadioHmiServiceInterface.setFilteredStationListByPty(1,ptyList);

    }

    /**
     * @brief     Method to test skipStation().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_skipStation() throws RemoteException {
        mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mRadioHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        Bundle bundle = new Bundle();
        Message msg = mHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.SKIP_STATION, bundle);
        mRadioHmiServiceInterface.skipStation(RadioConstants.ONE_VALUE,RadioConstants.TWO_VALUE,RadioConstants.ONE_VALUE);
        verify(mHandler, atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief     Method to test getVehicleModel().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getVehicleModelNull() throws RemoteException {
        mRadioHmiServiceInterface.initialize(null);
        Field mRadioServiceInterfaceField =
                null;
        try {
            mRadioServiceInterfaceField = mRadioHmiServiceInterface.getClass().
                    getDeclaredField("mRadioServiceInterface");
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioServiceInterfaceField.setAccessible(true);
        //mRadioHmiServiceInterface.getVehicleModel();
        verify(mRadioServiceInterface,never()).getVehicleModel();
    }

    /**
     * @brief Method to test cancelCurrentAnnouncement
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_cancelCurrentAnnouncement() throws RemoteException {
        mRadioHmiServiceInterface.cancelCurrentAnnouncement();

    }

    /**
     * @brief Method to test cancelAnnouncement
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_cancelAnnouncement() throws RemoteException {

        StationIdInfo stationId=mock(StationIdInfo.class);
        mRadioHmiServiceInterface.cancelAnnouncement(stationId,1);

    }

    /**
     * @brief Method to test disableAnnouncement
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_disableAnnouncement() throws RemoteException {


        mRadioHmiServiceInterface.disableAnnouncement(1);

    }

    /**
     * @brief Method to test getFm2Presence
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getFm2Presence() throws RemoteException {


        when(mRadioServiceInterface.getFm2Presence()).thenReturn(3);
        assertEquals(3,mRadioHmiServiceInterface.getFm2Presence());

    }

    /**
     * @brief Method to test getMarketArea()
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getMarketArea() throws RemoteException {


        when(mRadioServiceInterface.getMarketArea()).thenReturn(3);
        assertEquals(3,mRadioHmiServiceInterface.getMarketArea());

    }


    /**
     * @brief Method to test getMarketArea else case.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getMarketArea_else() throws RemoteException, NoSuchFieldException {

        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, null);
        mRadioHmiServiceInterface.getMarketArea();
        assertEquals(2,mRadioHmiServiceInterface.getMarketArea());

    }

    /**
     * @brief Method to test requestAlbumArt
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_requestAlbumArt() throws RemoteException {
      mRadioServiceInterface.requestAlbumArt(1);
    }


    /**
     * @brief Method to test requestAlbumArt else case.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_requestAlbumArt_else() throws RemoteException, NoSuchFieldException {

        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, null);
        mRadioServiceInterface.requestAlbumArt(1);

    }

    /**
     * @brief Method to test getMarketType()
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getMarketType() throws RemoteException {
        when(mRadioServiceInterface.getMarketType()).thenReturn(3);
        assertEquals(3,mRadioHmiServiceInterface.getMarketType());
    }

    /**
     * @brief Method to test getMarketType else case.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getMarketType_else() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, null);
        mRadioHmiServiceInterface.getMarketType();
        assertEquals(2,mRadioHmiServiceInterface.getMarketType());
    }

    /**
     * @brief Method to test getCallActiveStatus()
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCallActiveStatus() throws RemoteException {
        when(mRadioServiceInterface.getCallActiveStatus()).thenReturn(true);
        assertEquals(true, mRadioHmiServiceInterface.getCallActiveStatus());
    }


    /**
     * @brief Method to test getCallActiveStatus else case.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCallActiveStatus_else() throws RemoteException, NoSuchFieldException {

        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, null);
        mRadioHmiServiceInterface.getCallActiveStatus();
        assertEquals(false, mRadioHmiServiceInterface.getCallActiveStatus());

    }

    /**
     * @brief Method to test getAnnouncementActiveStatus()
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getAnnouncementActiveStatus() throws RemoteException {
        when(mRadioServiceInterface.getAnnouncementActiveStatus()).thenReturn(true);
        assertEquals(true, mRadioHmiServiceInterface.getAnnouncementActiveStatus());
    }


    /**
     * @brief Method to test getAnnouncementActiveStatus else case
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getAnnouncementActiveStatus_else() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, null);
       mRadioHmiServiceInterface.getAnnouncementActiveStatus();
        assertEquals(false, mRadioHmiServiceInterface.getAnnouncementActiveStatus());
    }

    /**
     * @brief Method to test playAnnouncement()
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_playAnnouncement() throws RemoteException {
        StationInfo stationInfo=mock(StationInfo.class);
        mRadioHmiServiceInterface.playAnnouncement(stationInfo,1);

    }
   /**
     * @brief Method to test playAnnouncement else case
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_playAnnouncement_else() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, null);
        StationInfo stationInfo=mock(StationInfo.class);
        mRadioHmiServiceInterface.playAnnouncement(stationInfo,1);

    }

    /**
     * @brief Method to test getMuteCurrentMuteState()
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getMuteCurrentMuteState() throws RemoteException {
        when(mRadioServiceInterface.getCurrentMuteStatus()).thenReturn(2);
        assertEquals(2, mRadioHmiServiceInterface.getMuteCurrentMuteState());

    }

    /**
     * @brief Method to test getMuteCurrentMuteState else case
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getMuteCurrentMuteState_else() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, null);
        when(mRadioServiceInterface.getCurrentMuteStatus()).thenReturn(2);
        assertEquals(2, mRadioServiceInterface.getCurrentMuteStatus());

    }

    /**
     * @brief Method to test setBandChangeStatus()
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setBandChangeStatus() throws RemoteException {
        mRadioHmiServiceInterface.setBandChangeStatus(true);

    }

    /**
     * @brief Method to test setBandChangeStatus else case
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setBandChangeStatus_else() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, null);
        mRadioHmiServiceInterface.setBandChangeStatus(true);

    }

    /**
     * @brief Method to test getPresetButtonPressStatus()
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPresetButtonPressStatus() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, mRadioServiceInterface);
        mRadioHmiServiceInterface.getPresetButtonPressStatus();
    }

    /**
     * @brief Method to test getPresetButtonPressStatus null case
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPresetButtonPressStatus_null() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, null);
        mRadioHmiServiceInterface.getPresetButtonPressStatus();
    }

    /**
     * @brief Method to test setPresetButtonPressStatus
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setPresetButtonPressStatus() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, mRadioServiceInterface);
        mRadioHmiServiceInterface.setPresetButtonPressStatus(false);
    }

    /**
     * @brief Method to test setPresetButtonPressStatus null case.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setPresetButtonPressStatus_null() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, null);
        mRadioHmiServiceInterface.setPresetButtonPressStatus(false);
    }

    /**
     * @brief Method to test getDabCurrentStationPosition
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getDabCurrentStationPosition() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, mRadioServiceInterface);
        mRadioHmiServiceInterface.getDabCurrentStationPosition();
    }

    /**
     * @brief Method to test getDabCurrentStationPosition null case
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getDabCurrentStationPosition_null() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, null);
        mRadioHmiServiceInterface.getDabCurrentStationPosition();
    }

    /**
     * @brief Method to test getRadioPersonalAccountStatus
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getRadioPersonalAccountStatus() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, mRadioServiceInterface);
        mRadioHmiServiceInterface.getRadioPersonalAccountStatus();
    }

    /**
     * @brief Method to test getRadioPersonalAccountStatus null case
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getRadioPersonalAccountStatus_null() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, null);
        mRadioHmiServiceInterface.getRadioPersonalAccountStatus();
    }

    /**
     * @brief Method to test getBandChangeStatus
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getBandChangeStatus() throws RemoteException {
        when(mRadioServiceInterface.getBandChangeStatus()).thenReturn(true);
        assertEquals(true, mRadioHmiServiceInterface.getBandChangeStatus());

    }

    /**
     * @brief Method to test getBandChangeStatus else case
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getBandChangeStatus_else() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, null);
        when(mRadioServiceInterface.getBandChangeStatus()).thenReturn(true);
        assertEquals(false, mRadioHmiServiceInterface.getBandChangeStatus());

    }

    /**
     * @brief Method to test getAnnouncementType()
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getAnnouncementType() throws RemoteException {
        List<AnnouncementSettingInfo> announcementSettingInfoList=new ArrayList<>();
        AnnouncementSettingInfo announcementSettingInfo=mock(AnnouncementSettingInfo.class);
        announcementSettingInfoList.add(announcementSettingInfo);
        when(mRadioServiceInterface.getAnnouncementType()).thenReturn(announcementSettingInfoList);
        assertEquals(announcementSettingInfoList,mRadioHmiServiceInterface.getAnnouncementType());

    }

    /**
     * @brief Method to test setAnnouncementType()
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setAnnouncementType() throws RemoteException {
        List<AnnouncementSettingInfo> announcementSettingInfoList=new ArrayList<>();
        AnnouncementSettingInfo announcementSettingInfo=mock(AnnouncementSettingInfo.class);
        announcementSettingInfoList.add(announcementSettingInfo);
        mRadioHmiServiceInterface.setAnnouncementType(announcementSettingInfoList);

    }

    /**
     * @brief Method to test getAfStatus()
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getAfStatus() throws RemoteException {
        when(mRadioServiceInterface.getAf()).thenReturn(2);
        assertEquals(2, mRadioHmiServiceInterface.getAfStatus());

    }

    /**
     * @brief Method to test getCurrentTimeFormat
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentTimeFormat() throws RemoteException, NoSuchFieldException {
        mRadioHmiServiceInterface.getCurrentTimeFormat();

    }

    /**
     * @brief Method to test getCurrentTimeFormat null case
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentTimeFormat_null() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, null);
        mRadioHmiServiceInterface.getCurrentTimeFormat();

    }

    /**
     * @brief Method to test getNextSourceType
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getNextSourceType() throws RemoteException, NoSuchFieldException {
        mRadioHmiServiceInterface.getNextSourceType();

    }

    /**
     * @brief Method to test getNextSourceType null case
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getNextSourceType_null() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, null);
        mRadioHmiServiceInterface.getNextSourceType();

    }

    /**
     * @brief Method to test setHardKeyPressStatus
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setHardKeyPressStatus() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, mRadioServiceInterface);
        mRadioHmiServiceInterface.setHardKeyPressStatus(false);

    }

    /**
     * @brief Method to test setHardKeyPressStatus else case
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setHardKeyPressStatus_else() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, null);
        mRadioHmiServiceInterface.setHardKeyPressStatus(false);

    }
    /**
     * @brief Method to test setNextSourceType
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setNextSourceType() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, mRadioServiceInterface);
        mRadioHmiServiceInterface.setNextSourceType(1);

    }

    /**
     * @brief Method to test setNextSourceType else case
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setNextSourceType_else() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, null);
        mRadioHmiServiceInterface.setNextSourceType(1);

    }

    /**
     * @brief Method to test getHardKeyPressStatus
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getHardKeyPressStatus() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, mRadioServiceInterface);
        mRadioHmiServiceInterface.getHardKeyPressStatus();

    }

    /**
     * @brief Method to test getHardKeyPressStatus else case
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getHardKeyPressStatus_else() throws RemoteException, NoSuchFieldException {
        Field stepExprField = RadioHmiServiceInterface.class.getDeclaredField("mRadioServiceInterface");
        FieldSetter.setField(mRadioHmiServiceInterface, stepExprField, null);
        mRadioHmiServiceInterface.getHardKeyPressStatus();

    }

    /**
     * @brief Method to test setAfType()
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setAfType() throws RemoteException {
        mRadioHmiServiceInterface.setAfType(2);

    }

    /**
     * @brief Method to test onRefreshButtonPressed()
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_onRefreshButtonPressed() throws RemoteException {
        mRadioHmiServiceInterface.onRefreshButtonPressed();

    }

    /**
     * @brief Method to test getTunedPresetStationName()
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getTunedPresetStationName() throws RemoteException {
        mRadioHmiServiceInterface.getTunedPresetStationName();
    }

    /**
     * @brief Method to test setServiceFollowing()
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setServiceFollowing() throws RemoteException {
        mRadioHmiServiceInterface.setServiceFollowing(2);

    }

    /**
     * @brief Method to test getServiceFollowing()
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getServiceFollowing() throws RemoteException {
        when(mRadioServiceInterface.getServiceFollowing()).thenReturn(2);
        assertEquals(2, mRadioHmiServiceInterface.getServiceFollowing());

    }

    /**
     * @brief Method to test startAsyncTaskHandler()
     * @throws RemoteException: Handle Exception
     */
    @Test
    public void test_startAsyncTaskHandler() throws Exception {

        Method startAsyncTaskHandler =mRadioHmiServiceInterface.getClass().getDeclaredMethod("startAsyncTaskHandler");

        startAsyncTaskHandler.setAccessible(true);
        startAsyncTaskHandler.invoke(mRadioHmiServiceInterface);

        Field mAsyncTaskHandler=mRadioHmiServiceInterface.getClass().getDeclaredField("mAsyncTaskHandler");
        mAsyncTaskHandler.setAccessible(true);

        Object obj=mAsyncTaskHandler.get(mRadioHmiServiceInterface);

        Method handleMessage=obj.getClass().getDeclaredMethod("handleMessage",Message.class);
        handleMessage.setAccessible(true);
        Message msg=new Message();

            msg.obj=1;

            msg.what=0;
            handleMessage.invoke(obj,msg);


    }

    /**
     * @brief Method to test getLinkMetadataInfo().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getLinkMetadataInfo() throws RemoteException {
        Mockito.when(mRadioServiceInterface.getLinkMetadataInfo()).thenReturn(mMetaInfo);
        assertEquals(mMetaInfo, mRadioHmiServiceInterface.getLinkMetadataInfo());
    }

    /**
     * @brief Method to test getCurrentStationEpgList.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentStationEpgList() throws RemoteException {
        List<EpgInfo> epgList = new ArrayList<>();
        List<EpgInfo> resultEpgList;
        EpgInfo epgInfo = PowerMockito.mock(EpgInfo.class);
        epgList.add(epgInfo);
        when(mRadioServiceInterface.getCurrentStationEpgList()).thenReturn(epgList);
        resultEpgList = mRadioHmiServiceInterface.getCurrentStationEpgList();
        Assert.assertEquals(epgList, resultEpgList);
    }

    /**
     * @brief Method to test getActiveButtonAction
     */
    @Test
    public void test_getActiveButtonAction() throws RemoteException {
        when(mRadioServiceInterface.getActiveButtonAction()).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mRadioHmiServiceInterface.getActiveButtonAction());
    }

    /**
     * @brief Method to test getDisplayImageType
     */
    @Test
    public void test_getDisplayImageType() throws RemoteException {
        when(mRadioServiceInterface.getDisplayImageType()).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mRadioHmiServiceInterface.getDisplayImageType());
    }
}