package com.mitsubishielectric.ahu.app.engmode.domain.model;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.ComponentName;
import android.content.Context;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAntennaStatus;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagDabSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioConnectionCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioDeviceInfoCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceDiagCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.VenderInfo;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({IRadioServiceInterface.Stub.class, RadioServiceInterfaceManager.class})
public class RadioServiceInterfaceManagerTest {

    /**
     * variable to store object of RadioServiceInterfaceManager
     */
    @InjectMocks
    RadioServiceInterfaceManager mRadioServiceInterfaceManager;

    /**
     * variable to store object of IRadioDeviceInfoCallback
     */
    @Mock
    IRadioDeviceInfoCallback mRadioServiceDeviceInfoCallbacak;

    /**
     * variable to store object of mRadioServiceDiagCallback
     */
    @Mock
    IRadioServiceDiagCallback mRadioServiceDiagCallback;

    /**
     * variable to store object of IRadioDeviceInfoCallback
     */
    Object mIRadioDeviceInfoCallbackObject;

    /**
     * variable to store object of RadioConnectionCallback
     */
    Object mRadioConnectionCallbackObject;

    /**
     * variable to store object of RadioServiceDiagCallback
     */
    Object mRadioServiceDiagCallbackObject;

    /**
     * variable to store object of GetAmSignalStrength
     */
    Object mGetAmSignalStrengthObject;

    /**
     * variable to store object of GetFmSignalStrength
     */
    Object mGetFmSignalStrengthObject;

    /**
     * variable to store object of GetDabTunerInfo
     */
    Object mGetDabTunerInfoObject;

    /**
     * Instance of IBinder.
     */
    @Mock
    IBinder mIBinder;

    /**
     * Instance of ComponentName.
     */
    @Mock
    ComponentName mComponentName;

    /**
     * Instance of VenderInfo.
     */
    @Mock
    VenderInfo venderInfo;

    /**
     * Instance of IRadioServiceInterface.
     */
    @Mock
    IRadioServiceInterface mRadioServiceInterface;

    /**
     * variable to store mock object of Context
     */
    @Mock
    Context mContext;

    /**
     * variable to store mock object of Handler
     */
    @Mock
    Handler mHandler;

    /**
     * Instance of DiagFmSignalQuality.
     */
    List<DiagFmSignalQuality> mDiagFmSignalQualities;

    /**
     * Instance of DiagAmSignalQuality.
     */
    @Mock
    List<DiagAmSignalQuality> mDiagAmSignalQualities;

    /**
     * Instance of DiagDabSignalQuality.
     */
    @Mock
    List<DiagDabSignalQuality> mDiagDabSignalQualities;

    /**
     * Instance of DiagAntennaStatus.
     */
    @Mock
    List<DiagAntennaStatus> mDiagAntennaSatuses;

    /**
     * Instance of DiagHistoricalData.
     */
    @Mock
    List<DiagHistoricalData> mDiagHistoricalData;

    /**
     * Instance of AntennaStatus.
     */
    private int mAntennaStatus = EngModeHmiConstants.INT_INVALID_VALUE;

    /**
     * Method to setPrivateMethod
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mRadioServiceInterfaceManager.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * Method to be called before a test case
     *
     * @throws Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(IRadioServiceInterface.Stub.class));
        mRadioServiceInterfaceManager = RadioServiceInterfaceManager.getInstance();
        mIRadioDeviceInfoCallbackObject = setField("mRadioServiceDeviceInfoCallbacak");
        mRadioConnectionCallbackObject = setField("mRadioConnectionCallback");
        mRadioServiceDiagCallbackObject = setField("mRadioServiceDiagCallback");
        mGetAmSignalStrengthObject = setField("mGetAmSignalStrength");
        mGetFmSignalStrengthObject = setField("mGetFmSignalStrength");
        mGetDabTunerInfoObject = setField("mGetDabTunerInfo");
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mRadioServiceInterface", mRadioServiceInterface);
    }

    /**
     * Method to setField
     */
    private Object setField(String fieldName) throws Exception {
        Field privateField = mRadioServiceInterfaceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        return privateField.get(mRadioServiceInterfaceManager);
    }

    /**
     * Method to test getInstance method
     */
    @Test
    public void test_getInstance() {
        mRadioServiceInterfaceManager = RadioServiceInterfaceManager.getInstance();
        Assert.assertNotNull(mRadioServiceInterfaceManager.getInstance());
    }

    /**
     * Method to test bindService method
     */
    @Test
    public void test_bindService_else() throws Exception {
        mRadioServiceInterface = null;
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mRadioServiceInterface",
                mRadioServiceInterface);
        mRadioServiceInterfaceManager = RadioServiceInterfaceManager.getInstance();
        when(mContext.bindService(any(), any(), any())).thenReturn(true);
        mRadioServiceInterfaceManager.bindService(mContext);
    }

    /**
     * Method to test bindService method
     */
    @Test
    public void test_bindService() throws Exception {
        mRadioServiceInterface = null;
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mRadioServiceInterface",
                mRadioServiceInterface);
        mRadioServiceInterfaceManager = RadioServiceInterfaceManager.getInstance();
        mRadioServiceInterfaceManager.bindService(mContext);
    }

    /**
     * Method to test addMainModelNotifyListener method
     */
    @Test
    public void test_addMainModelNotifyListener() throws Exception {
        mRadioServiceInterfaceManager = RadioServiceInterfaceManager.getInstance();
        mRadioServiceInterfaceManager.addMainModelNotifyListener(null);
    }

    /**
     * Method to test sendRequestCurrentStationInfo method
     */
    @Test
    public void test_sendRequestCurrentStationInfo() throws RemoteException {
        when(mRadioServiceInterface.requestGetCurrentStation(anyInt(), anyInt())).thenReturn(0);
        mRadioServiceInterfaceManager.sendRequestCurrentStationInfo(EngModeHmiConstants.SequenceNum.ENGMODE);
        verify(mRadioServiceInterface, atMost(1))
                .requestGetCurrentStation(EngModeHmiConstants.DiagMode.ENGMODE,
                        EngModeHmiConstants.SequenceNum.ENGMODE);
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mRadioServiceInterface", mRadioServiceInterface);
        when(mRadioServiceInterface.requestGetCurrentStation(EngModeHmiConstants.DiagMode.ENGMODE,
                EngModeHmiConstants.SequenceNum.ENGMODE)).thenReturn(RadioConstants.INVALID_VALUE);
        mRadioServiceInterfaceManager.sendRequestCurrentStationInfo(EngModeHmiConstants.SequenceNum.ENGMODE);
    }

    /**
     * Method to test sendRequestCurrentStationInfo method
     */
    @Test
    public void test_sendRequestCurrentStationInfo_catch() throws RemoteException {
        mRadioServiceInterfaceManager.sendRequestCurrentStationInfo(1);
        Mockito.doThrow(RemoteException.class).when(mRadioServiceInterface).requestGetCurrentStation(1, 1);
        mRadioServiceInterfaceManager.sendRequestCurrentStationInfo(1);

    }

    /**
     * Method to test sendRequestAmSignalStrength method
     */
    @Test
    public void test_sendRequestAmSignalStrength() throws RemoteException {
        when(mRadioServiceInterface.requestGetSignalQualityAm(anyInt(), anyInt())).thenReturn(0);
        mRadioServiceInterfaceManager.sendRequestAmSignalStrength();
        verify(mRadioServiceInterface, atMost(1))
                .requestGetSignalQualityAm(EngModeHmiConstants.DiagMode.ENGMODE,
                        EngModeHmiConstants.SequenceNum.ENGMODE);
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mRadioServiceInterface", mRadioServiceInterface);
        when(mRadioServiceInterface.requestGetSignalQualityAm(EngModeHmiConstants.DiagMode.ENGMODE,
                EngModeHmiConstants.SequenceNum.ENGMODE)).thenReturn(RadioConstants.INVALID_VALUE);
        mRadioServiceInterfaceManager.sendRequestAmSignalStrength();
    }

    /**
     * Method to test sendRequestAmSignalStrength method
     */
    @Test
    public void test_sendRequestAmSignalStrength_catch() throws RemoteException {
        mRadioServiceInterfaceManager.sendRequestAmSignalStrength();
        Mockito.doThrow(RemoteException.class).when(mRadioServiceInterface).requestGetSignalQualityAm(1, 1);
        mRadioServiceInterfaceManager.sendRequestAmSignalStrength();

    }

    /**
     * Method to test sendRequestAmAntennaConnectionStatus method
     */
    @Test
    public void test_sendRequestAmAntennaConnectionStatus() throws RemoteException {
        when(mRadioServiceInterface.requestGetAntennaStatus(anyInt(), anyInt())).thenReturn(0);
        mRadioServiceInterfaceManager.sendRequestAmAntennaConnectionStatus();
        verify(mRadioServiceInterface, atMost(1))
                .requestGetAntennaStatus(EngModeHmiConstants.DiagMode.ENGMODE,
                        EngModeHmiConstants.SequenceNum.ENGMODE);
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mRadioServiceInterface", mRadioServiceInterface);
        when(mRadioServiceInterface.requestGetAntennaStatus(EngModeHmiConstants.DiagMode.ENGMODE,
                EngModeHmiConstants.SequenceNum.ENGMODE)).thenReturn(RadioConstants.INVALID_VALUE);
        mRadioServiceInterfaceManager.sendRequestAmAntennaConnectionStatus();
    }

    /**
     * Method to test sendRequestAmAntennaConnectionStatus method
     */
    @Test
    public void test_sendRequestAmAntennaConnectionStatus_catch() throws RemoteException {
        mRadioServiceInterfaceManager.sendRequestAmAntennaConnectionStatus();
        Mockito.doThrow(RemoteException.class).when(mRadioServiceInterface).requestGetAntennaStatus(1, 1);
        mRadioServiceInterfaceManager.sendRequestAmAntennaConnectionStatus();

    }

    /**
     * Method to test sendRequestFmSignalStrength method
     */
    @Test
    public void test_sendRequestFmSignalStrength() throws RemoteException {
        when(mRadioServiceInterface.requestGetSignalQualityFm(anyInt(), anyInt())).thenReturn(0);
        mRadioServiceInterfaceManager.sendRequestFmSignalStrength();
        verify(mRadioServiceInterface, atMost(1))
                .requestGetSignalQualityFm(EngModeHmiConstants.DiagMode.ENGMODE,
                        EngModeHmiConstants.SequenceNum.ENGMODE);
    }

    /**
     * Method to test sendRequestFmSignalStrength method
     */
    @Test
    public void test_sendRequestFmSignalStrength_catch() throws RemoteException {
        mRadioServiceInterfaceManager.sendRequestFmSignalStrength();
        Mockito.doThrow(RemoteException.class).when(mRadioServiceInterface).requestGetSignalQualityFm(1, 1);
        mRadioServiceInterfaceManager.sendRequestFmSignalStrength();
    }

    /**
     * Method to test getFmAfStation method
     */
    @Test
    public void test_getFmAfStation() throws RemoteException {
        for (int i = 1; i < 4; i++) {
            when(mRadioServiceInterface.getAf()).thenReturn(i);
            String result = mRadioServiceInterfaceManager.getFmAfStation();
        }

    }

    /**
     * Method to test getFmAfStation method
     */
    @Test
    public void test_getFmAfStation_catch() throws RemoteException {
        mRadioServiceInterfaceManager.getFmAfStation();
        Mockito.doThrow(RemoteException.class).when(mRadioServiceInterface).getAf();
        mRadioServiceInterfaceManager.getFmAfStation();
    }

    /**
     * Method to test getFmAfStation method
     */
    @Test
    public void test_getFmAfStation_else() throws Exception {
        when(mRadioServiceInterface.getAf()).thenReturn(-1);
        mRadioServiceInterfaceManager.getFmAfStation();
    }

    /**
     * Method to test unbindService method
     */
    @Test
    public void test_unbindService() throws RemoteException {
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mRadioServiceDeviceInfoCallbacak",
                mRadioServiceDeviceInfoCallbacak);
        boolean mbound = false;
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mIsBound", mbound);
        Context context = Mockito.spy(Context.class);
        mRadioServiceInterfaceManager.unbindService(context);
        // verify(context, times(1)).unbindService(mRadioServiceInterfaceManager);
    }

    /**
     * Method to test unbindService method
     */
    @Test
    public void test_unbindService_catch() throws Exception {
        Context context = mock(Context.class);
        boolean mbound = true;
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mIsBound", mbound);
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mRadioServiceInterface",
                mRadioServiceInterface);
        Mockito.doThrow(RemoteException.class).when(mRadioServiceInterface).removeRadioConnectionCallback(any(IRadioConnectionCallback.class));
        mRadioServiceInterfaceManager.unbindService(context);
    }

    /**
     * Method to test unbindService method
     */
    @Test
    public void test_unbindService_try() throws Exception {
        Context context = mock(Context.class);
        boolean mbound = true;
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mIsBound",
                mbound);
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mRadioServiceInterface",
                mRadioServiceInterface);
        mRadioServiceInterfaceManager.unbindService(context);
    }

    /**
     * Method to test onServiceConnected.
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        when(mRadioServiceInterface.startDiagEngineeringMode(anyInt(), any())).thenReturn(0);
        when(mRadioServiceInterface.addRadioDeviceInfoCallback(anyInt(), any())).thenReturn(0);
        mRadioServiceInterfaceManager.onServiceConnected(null, null);
    }

    /**
     * Method to test onServiceConnected.
     */
    @Test
    public void test_onServiceConnected_try() throws RemoteException {
        when(IRadioServiceInterface.Stub.asInterface(mIBinder)).thenReturn(mRadioServiceInterface);
        mRadioServiceInterfaceManager.onServiceConnected(mComponentName, mIBinder);
        Mockito.doThrow(RemoteException.class).when(mRadioServiceInterface).addRadioConnectionCallback(any(IRadioConnectionCallback.class));
        mRadioServiceInterfaceManager.onServiceConnected(mComponentName, mIBinder);
    }

    /**
     * Method to test onServiceDisconnected.
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        mRadioServiceInterfaceManager = RadioServiceInterfaceManager.getInstance();
        mRadioServiceInterfaceManager.onServiceDisconnected(null);
    }

    /**
     * Method to test getRegion.
     */
    @Test
    public void test_getRegion() throws Exception {
        when(mRadioServiceInterface.getRegion()).thenReturn(0);
        String result = mRadioServiceInterfaceManager.getRegion();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test getRegion.
     */
    @Test
    public void test_getRegion_try() throws Exception {
        mRadioServiceInterfaceManager.getRegion();
        Mockito.doThrow(RemoteException.class).when(mRadioServiceInterface).getRegion();
        mRadioServiceInterfaceManager.getRegion();
    }

    /**
     * Method to test getCurrentBand.
     */
    @Test
    public void test_getCurrentBand() throws Exception {
        when(mRadioServiceInterface.getCurrentBand()).thenReturn(0);
        mRadioServiceInterfaceManager.getCurrentBand();
        doThrow(RemoteException.class).when(mRadioServiceInterface).getCurrentBand();
        mRadioServiceInterfaceManager.getCurrentBand();
    }

    /**
     * Method to test getRegionName.
     */
    @Test
    public void test_getRegionName() throws Exception {
        Method method = setPrivateMethod("getRegionName", int.class);
        method.setAccessible(true);
        for (int i = 1000; i <= 2000; i++) {
            method.invoke(mRadioServiceInterfaceManager, i);
        }
    }

    /**
     * Method to test updateData.
     */
    @Test
    public void test_updateData() throws Exception {
        Whitebox.invokeMethod(mRadioServiceInterfaceManager, "updateData",
                1, "propertyValue");
    }

    /**
     * Method to test getConnectionStatus.
     */
    @Test
    public void test_getConnectionStatus_normal() throws Exception {
        String result = Whitebox.invokeMethod(mRadioServiceInterfaceManager, "getConnectionStatus",
                EngModeHmiConstants.RadioAntennaStatus.ANTENNA_STATUS_NORMAL);
        Assert.assertEquals(EngModeHmiConstants.AntennaStatus.ANTENNA_STATUS_NORMAL, result);
    }

    /**
     * Method to test getConnectionStatus.
     */
    @Test
    public void test_getConnectionStatus_open() throws Exception {
        String result = Whitebox.invokeMethod(mRadioServiceInterfaceManager, "getConnectionStatus",
                EngModeHmiConstants.RadioAntennaStatus.ANTENNA_STATUS_OPEN);
        Assert.assertEquals(EngModeHmiConstants.AntennaStatus.ANTENNA_STATUS_OPEN, result);
    }

    /**
     * Method to test getConnectionStatus.
     */
    @Test
    public void test_getConnectionStatus_short_ground() throws Exception {
        String result = Whitebox.invokeMethod(mRadioServiceInterfaceManager, "getConnectionStatus",
                EngModeHmiConstants.RadioAntennaStatus.ANTENNA_STATUS_SHORT_GROUND);
        Assert.assertEquals(EngModeHmiConstants.AntennaStatus.ANTENNA_STATUS_SHORT_GROUND, result);
    }

    /**
     * Method to test getConnectionStatus.
     */
    @Test
    public void test_getConnectionStatus_short_battery() throws Exception {
        String result = Whitebox.invokeMethod(mRadioServiceInterfaceManager, "getConnectionStatus",
                EngModeHmiConstants.RadioAntennaStatus.ANTENNA_STATUS_SHORT_BATTERY);
        Assert.assertEquals(EngModeHmiConstants.AntennaStatus.ANTENNA_STATUS_SHORT_BATTERY, result);
    }

    /**
     * Method to test getConnectionStatus.
     */
    @Test
    public void test_getConnectionStatus_default() throws Exception {
        String result = Whitebox.invokeMethod(mRadioServiceInterfaceManager, "getConnectionStatus",
                EngModeHmiConstants.INT_INVALID_VALUE);
        Assert.assertEquals(EngModeHmiConstants.ENGMODE_DEFAULT_VALUE, result);
    }

    /**
     * Method to test sendRequestChangeBand.
     */
    @Test
    public void test_sendRequestChangeBand() throws Exception {
        when(mRadioServiceInterface.requestChangeBand(anyInt())).thenReturn(0);
        mRadioServiceInterfaceManager.sendRequestChangeBand(0);
        verify(mRadioServiceInterface, times(1)).requestChangeBand(0);
    }

    /**
     * Method to test sendRequestChangeBand.
     */
    @Test
    public void test_sendRequestChangeBand_catch() throws Exception {
        mRadioServiceInterfaceManager.sendRequestChangeBand(1);
        Mockito.doThrow(RemoteException.class).when(mRadioServiceInterface).requestChangeBand(1);
        mRadioServiceInterfaceManager.sendRequestChangeBand(1);
    }

    /**
     * Method to test sendRequestGetAntennaStatusDab.
     */
    @Test
    public void test_sendRequestGetAntennaStatusDab_catch() throws Exception {
        mRadioServiceInterfaceManager.sendRequestGetAntennaStatusDab();
        Mockito.doThrow(RemoteException.class).when(mRadioServiceInterface).requestGetAntennaStatus(1, 2);
        mRadioServiceInterfaceManager.sendRequestGetAntennaStatusDab();
    }

    /**
     * Method to test sendRequestGetSignalQualityDab.
     */
    @Test
    public void test_sendRequestGetSignalQualityDab_catch() throws RemoteException {
        mRadioServiceInterfaceManager.sendRequestGetSignalQualityDab();
        Mockito.doThrow(RemoteException.class).when(mRadioServiceInterface).requestGetSignalQualityDab(1, 2);
        mRadioServiceInterfaceManager.sendRequestGetSignalQualityDab();
    }

    /**
     * Method to test getAntennaStatus.
     */
    @Test
    public void test_getAntennaStatus() {
        String expectedResult = mRadioServiceInterfaceManager.getAntennaStatus();
        assertEquals(expectedResult, "--");
    }

    /**
     * Method to test getSid.
     */
    @Test
    public void test_getSid() throws Exception {
        int mSid = -1;
        Field privateField = mRadioServiceInterfaceManager.getClass().getDeclaredField("mSid");
        privateField.setAccessible(true);
        privateField.set(mRadioServiceInterfaceManager, mSid);
        mRadioServiceInterfaceManager.getSid();
    }

    /**
     * Method to test getSid.
     */
    @Test
    public void test_getSid_else() throws Exception {
        int mSid = 1;
        Field privateField = mRadioServiceInterfaceManager.getClass().getDeclaredField("mSid");
        privateField.setAccessible(true);
        privateField.set(mRadioServiceInterfaceManager, mSid);
        mRadioServiceInterfaceManager.getSid();
    }

    /**
     * Method to test getLeveldbm.
     */
    @Test
    public void test_getLeveldbm() throws Exception {
        int mLeveldbm = -1;
        Field privateField = mRadioServiceInterfaceManager.getClass().getDeclaredField("mLeveldbm");
        privateField.setAccessible(true);
        privateField.set(mRadioServiceInterfaceManager, mLeveldbm);
        mRadioServiceInterfaceManager.getLeveldbm();
    }

    /**
     * Method to test getLeveldbm.
     */
    @Test
    public void test_getLeveldbm_else() throws Exception {
        int mLeveldbm = 1;
        Field privateField = mRadioServiceInterfaceManager.getClass().getDeclaredField("mLeveldbm");
        privateField.setAccessible(true);
        privateField.set(mRadioServiceInterfaceManager, mLeveldbm);
        mRadioServiceInterfaceManager.getLeveldbm();
    }

    /**
     * Method to test getBerSignificant.
     */
    @Test
    public void test_getBerSignificant() throws Exception {
        int mBerSignificant = -1;
        Field privateField = mRadioServiceInterfaceManager.getClass().getDeclaredField("mBerSignificant");
        privateField.setAccessible(true);
        privateField.set(mRadioServiceInterfaceManager, mBerSignificant);
        mRadioServiceInterfaceManager.getBerSignificant();
    }

    /**
     * Method to test getBerSignificant.
     */
    @Test
    public void test_getBerSignificant_else() throws Exception {
        int mBerSignificant = 1;
        Field privateField = mRadioServiceInterfaceManager.getClass().getDeclaredField("mBerSignificant");
        privateField.setAccessible(true);
        privateField.set(mRadioServiceInterfaceManager, mBerSignificant);
        mRadioServiceInterfaceManager.getBerSignificant();
    }

    /**
     * Method to test getBerExponent.
     */
    @Test
    public void test_getBerExponent() throws Exception {
        int mBerExponent = -1;
        Field privateField = mRadioServiceInterfaceManager.getClass().getDeclaredField("mBerExponent");
        privateField.setAccessible(true);
        privateField.set(mRadioServiceInterfaceManager, mBerExponent);
        mRadioServiceInterfaceManager.getBerExponent();
    }

    /**
     * Method to test getBerExponent.
     */
    @Test
    public void test_getBerExponent_else() throws Exception {
        int mBerExponent = 1;
        Field privateField = mRadioServiceInterfaceManager.getClass().getDeclaredField("mBerExponent");
        privateField.setAccessible(true);
        privateField.set(mRadioServiceInterfaceManager, mBerExponent);
        mRadioServiceInterfaceManager.getBerExponent();
    }

    /**
     * Method to test getDecodingStatus.
     */
    @Test
    public void test_getDecodingStatus() throws Exception {
        int mDecodingStatus = -1;
        Field privateField = mRadioServiceInterfaceManager.getClass().getDeclaredField("mDecodingStatus");
        privateField.setAccessible(true);
        privateField.set(mRadioServiceInterfaceManager, mDecodingStatus);
        mRadioServiceInterfaceManager.getDecodingStatus();
    }

    /**
     * Method to test getDecodingStatus.
     */
    @Test
    public void test_getDecodingStatus_else() throws Exception {
        int mDecodingStatus = 1;
        Field privateField = mRadioServiceInterfaceManager.getClass().getDeclaredField("mDecodingStatus");
        privateField.setAccessible(true);
        privateField.set(mRadioServiceInterfaceManager, mDecodingStatus);
        mRadioServiceInterfaceManager.getDecodingStatus();
    }

    /**
     * Method to test getDabTunerFirmwareVersion.
     */
    @Test
    public void test_getDabTunerFirmwareVersion() throws Exception {
        mRadioServiceInterfaceManager.getDabTunerFirmwareVersion();
        Mockito.doThrow(RemoteException.class).when(mRadioServiceInterface).getVenderInfo();
        mRadioServiceInterfaceManager.getDabTunerFirmwareVersion();
    }

    /**
     * Method to test getDabTunerFirmwareVersion.
     */
    @Test
    public void test_getDabTunerFirmwareVersion_null() throws Exception {
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mRadioServiceInterface",
                mRadioServiceInterface);
        when(mRadioServiceInterface.getVenderInfo()).thenReturn(venderInfo);
        mRadioServiceInterfaceManager.getDabTunerFirmwareVersion();

    }

    /**
     * Method to test getPsCode.
     */
    @Test
    public void test_getPsCode() throws Exception {
        StationInfoForDiag stationInfoForDiag = mock(StationInfoForDiag.class);
        String stationName = "abc";
        when(stationInfoForDiag.getStationName()).thenReturn(stationName);
        Method method = setPrivateMethod("getPsCode", StationInfoForDiag.class);
        method.setAccessible(true);
        method.invoke(mRadioServiceInterfaceManager, stationInfoForDiag);
    }

    /**
     * Method to test onSignalQualityFm.
     */
    @Test
    public void test_onSignalQualityFm() throws Exception {
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mHandler", mHandler);
        DiagFmSignalQuality mock = new DiagFmSignalQuality();
        mock.setLevel(1);
        mock.setTypeTuner(1);
        DiagFmSignalQuality mock1 = new DiagFmSignalQuality();
        mock1.setLevel(1);
        mock1.setTypeTuner(2);
        mDiagFmSignalQualities = new ArrayList<DiagFmSignalQuality>();
        mDiagFmSignalQualities.add(mock);
        mDiagFmSignalQualities.add(mock1);
        EngModeHmiConstants.setFmSignalStrengthRequest(true);
        Whitebox.invokeMethod(mIRadioDeviceInfoCallbackObject, "onSignalQualityFm",
                EngModeHmiConstants.SequenceNum.MWTUNER, mDiagFmSignalQualities);
    }

    /**
     * Method to test onSignalQualityAm.
     */
    @Test
    public void test_onSignalQualityAm() throws Exception {
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mHandler", mHandler);
        DiagAmSignalQuality mock = new DiagAmSignalQuality();
        mock.setLevel(1);
        mDiagAmSignalQualities = new ArrayList<DiagAmSignalQuality>();
        mDiagAmSignalQualities.add(mock);
        EngModeHmiConstants.setAmSignalStrengthRequest(true);
        Whitebox.invokeMethod(mIRadioDeviceInfoCallbackObject, "onSignalQualityAm",
                EngModeHmiConstants.SequenceNum.MWTUNER, mDiagAmSignalQualities);
    }

    /**
     * Method to test onSignalQualityDab.
     */
    @Test
    public void test_onSignalQualityDab() throws Exception {
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mHandler", mHandler);
        DiagDabSignalQuality mock = new DiagDabSignalQuality();
        mock.setLevel(1);
        mDiagDabSignalQualities = new ArrayList<DiagDabSignalQuality>();
        mDiagDabSignalQualities.add(mock);
        EngModeHmiConstants.setDabTunerReq(true);
        Whitebox.invokeMethod(mIRadioDeviceInfoCallbackObject, "onSignalQualityDab",
                EngModeHmiConstants.SequenceNum.MWTUNER, mDiagDabSignalQualities);
    }

    /**
     * Method to test onAntennaStatus.
     */
    @Test
    public void test_onAntennaStatus() throws Exception {
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mHandler", mHandler);
        mDiagAntennaSatuses = new ArrayList<DiagAntennaStatus>();
        Whitebox.invokeMethod(mIRadioDeviceInfoCallbackObject, "onAntennaStatus",
                EngModeHmiConstants.SequenceNum.MWTUNER, mDiagAntennaSatuses);
        DiagAntennaStatus mock = new DiagAntennaStatus(1, 1, 1, 1);
        mDiagAntennaSatuses.add(mock);
        Whitebox.invokeMethod(mIRadioDeviceInfoCallbackObject, "onAntennaStatus",
                EngModeHmiConstants.SequenceNum.DABTUNER, mDiagAntennaSatuses);
        Whitebox.invokeMethod(mIRadioDeviceInfoCallbackObject, "onAntennaStatus",
                EngModeHmiConstants.SequenceNum.MWTUNER, mDiagAntennaSatuses);

    }

    /**
     * Method to test onCurrentStation.
     */
    @Test
    public void test_onCurrentStation() throws Exception {
        StationInfoForDiag mStationInfoForDiag = mock(StationInfoForDiag.class);
        StationInfo mStationInfo = mock(StationInfo.class);
        String stationName = "abc";
        when(mStationInfo.getStationName()).thenReturn(stationName);
        Whitebox.invokeMethod(mIRadioDeviceInfoCallbackObject, "onCurrentStation", EngModeHmiConstants.SequenceNum.MWTUNER, mStationInfoForDiag);
        when(mStationInfoForDiag.getBandMode()).thenReturn(EngModeHmiConstants.Band.BAND_AM);
        Whitebox.invokeMethod(mIRadioDeviceInfoCallbackObject, "onCurrentStation", EngModeHmiConstants.SequenceNum.ENGMODE, mStationInfoForDiag);
        when(mStationInfoForDiag.getBandMode()).thenReturn(EngModeHmiConstants.Band.BAND_FM);
        Whitebox.invokeMethod(mIRadioDeviceInfoCallbackObject, "onCurrentStation", EngModeHmiConstants.SequenceNum.ENGMODE, mStationInfoForDiag);
    }

    /**
     * Method to test onRadioHistoricalData.
     */
    @Test
    public void test_onRadioHistoricalData() throws Exception {
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mHandler", mHandler);
        Whitebox.invokeMethod(mIRadioDeviceInfoCallbackObject, "onRadioHistoricalData",
                EngModeHmiConstants.SequenceNum.MWTUNER, mDiagHistoricalData);
    }

    /**
     * Method to test onRadioDisconnected.
     */
    @Test
    public void test_onRadioConnected() throws Exception {
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mHandler", mHandler);
        Whitebox.invokeMethod(mRadioConnectionCallbackObject, "onRadioConnected");

    }

    /**
     * Method to test onRadioDisconnected.
     */
    @Test
    public void test_onRadioConnected_else() throws Exception {
        Field mSharedPreferences = mRadioServiceInterfaceManager.getClass().getDeclaredField("mRadioServiceInterface");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mRadioServiceInterfaceManager, null);
        Whitebox.invokeMethod(mRadioConnectionCallbackObject, "onRadioConnected");

    }

    /**
     * Method to test onRadioDisconnected.
     */
    @Test
    public void test_onRadioConnected_catch() throws Exception {
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mHandler", mHandler);
        Whitebox.invokeMethod(mRadioConnectionCallbackObject, "onRadioConnected");
        Mockito.doThrow(RemoteException.class).when(mRadioServiceInterface).addRadioDeviceInfoCallback(any(int.class), any(IRadioDeviceInfoCallback.class));
    }

    /**
     * Method to test onRadioDisconnected.
     */
    @Test
    public void test_onRadioDisconnected() throws Exception {
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mHandler", mHandler);
        Whitebox.invokeMethod(mRadioConnectionCallbackObject, "onRadioDisconnected");
    }

    /**
     * Method to test onModeStart.
     */
    @Test
    public void test_onModeStart() throws Exception {
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mHandler", mHandler);
        Whitebox.invokeMethod(mRadioServiceDiagCallbackObject, "onModeStart", 1);
    }

    /**
     * Method to test onModeEnd.
     */
    @Test
    public void test_onModeEnd() throws Exception {
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mHandler", mHandler);
        Whitebox.invokeMethod(mRadioServiceDiagCallbackObject, "onModeEnd", 1);
    }

    /**
     * Method to test onDiagRequestResult.
     */
    @Test
    public void test_onDiagRequestResult() throws Exception {
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mHandler", mHandler);
        Whitebox.invokeMethod(mRadioServiceDiagCallbackObject, "onDiagRequestResult", 1, 1);
    }

    /**
     * Method to test onTuneComplete.
     */
    @Test
    public void test_onTuneComplete() throws Exception {
        StationInfoForDiag mStationInfoForDiag = mock(StationInfoForDiag.class);
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mHandler", mHandler);
        Whitebox.invokeMethod(mRadioServiceDiagCallbackObject, "onTuneComplete", mStationInfoForDiag);
    }

    /**
     * Method to test onStepComplete.
     */
    @Test
    public void test_onStepComplete() throws Exception {
        StationInfoForDiag mStationInfoForDiag = mock(StationInfoForDiag.class);
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mHandler", mHandler);
        Whitebox.invokeMethod(mRadioServiceDiagCallbackObject, "onStepComplete", mStationInfoForDiag);
    }

    /**
     * Method to test onSeekComplete.
     */
    @Test
    public void test_onSeekComplete() throws Exception {
        StationInfoForDiag mStationInfoForDiag = mock(StationInfoForDiag.class);
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mHandler", mHandler);
        Whitebox.invokeMethod(mRadioServiceDiagCallbackObject, "onSeekComplete", 1, mStationInfoForDiag);
    }

    /**
     * Method to test onReadDevice.
     */
    @Test
    public void test_onReadDevice() throws Exception {
        StationInfoForDiag mStationInfoForDiag = mock(StationInfoForDiag.class);
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mHandler", mHandler);
        Whitebox.invokeMethod(mRadioServiceDiagCallbackObject, "onReadDevice", 1, 1, "readData");
    }

    /**
     * Method to test onChangeBandComplete.
     */
    @Test
    public void test_onChangeBandComplete() throws Exception {
        StationInfoForDiag mStationInfoForDiag = mock(StationInfoForDiag.class);
        String stationName = "";
        when(mStationInfoForDiag.getStationName()).thenReturn(stationName);
        when(mStationInfoForDiag.getBandMode()).thenReturn(EngModeHmiConstants.Band.BAND_AM);
        Whitebox.setInternalState(mRadioServiceInterfaceManager, "mHandler", mHandler);
        Whitebox.invokeMethod(mRadioServiceDiagCallbackObject, "onChangeBandComplete", mStationInfoForDiag);
        when(mStationInfoForDiag.getBandMode()).thenReturn(EngModeHmiConstants.Band.BAND_FM);
        Whitebox.invokeMethod(mRadioServiceDiagCallbackObject, "onChangeBandComplete", mStationInfoForDiag);
    }

    /**
     * Method to test GetAmSignalStrength.
     */
    @Test
    public void test_run_mGetAmSignalStrength() throws Exception {
        Whitebox.invokeMethod(mGetAmSignalStrengthObject, "run");
    }

    /**
     * Method to test GetFmSignalStrength.
     */
    @Test
    public void test_run_mGetFmSignalStrength() throws Exception {
        Whitebox.invokeMethod(mGetFmSignalStrengthObject, "run");
    }

    /**
     * Method to test GetDabTunerInfo.
     */
    @Test
    public void test_run_mGetDabTunerInfo() throws Exception {
        Whitebox.invokeMethod(mGetDabTunerInfoObject, "run");
    }


}