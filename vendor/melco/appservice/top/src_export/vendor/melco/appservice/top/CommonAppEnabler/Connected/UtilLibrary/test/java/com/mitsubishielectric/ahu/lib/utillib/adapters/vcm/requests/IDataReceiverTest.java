/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests;

import static com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstantsTest.CANARCHI_ATLH;
import static com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstantsTest.VEHLINE_DT25;
import static com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstantsTest.WIFIPRESENCE_PRESENT;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.times;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EVehicleLine;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EWifiPresence;

import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.Byte;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class IDataReceiverTest {

    private IDataReceiver<ECanArchi> mDataReceiverCanArchi;
    private IDataReceiver<EVehicleLine> mDataReceiverVehicleLine;
    private IDataReceiver<EWifiPresence> mDataReceiverWifiPresence;

    @Before
    public void before() throws Exception {
        mDataReceiverCanArchi = new IDataReceiver<ECanArchi>(){};
        mDataReceiverVehicleLine = new IDataReceiver<EVehicleLine>(){};
        mDataReceiverWifiPresence = new IDataReceiver<EWifiPresence>(){};

        mockStatic(MLog.class);
    }

    @Test
    public void REF_28855_UT_001_receiveByte_default() {
        byte dataCanArchi = CANARCHI_ATLH;
        byte dataVehicleLine = VEHLINE_DT25;
        byte dataWifiPresence = WIFIPRESENCE_PRESENT;

        assertNull(mDataReceiverCanArchi.receiveByte(dataCanArchi));
        verifyStatic(MLog.class, times(1));
        MLog.w(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_BYTE),
                eq(new Byte(dataCanArchi).intValue()));

        assertNull(mDataReceiverVehicleLine.receiveByte(dataVehicleLine));
        verifyStatic(MLog.class, times(1));
        MLog.w(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_BYTE),
                eq(new Byte(dataVehicleLine).intValue()));

        assertNull(mDataReceiverWifiPresence.receiveByte(dataWifiPresence));
        verifyStatic(MLog.class, times(1));
        MLog.w(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_BYTE),
                eq(new Byte(dataWifiPresence).intValue()));
    }

    @Test
    public void REF_28855_UT_002_receiveInt_default() {
        int data = 12;

        assertNull(mDataReceiverCanArchi.receiveInt(data));
        assertNull(mDataReceiverVehicleLine.receiveInt(data));
        assertNull(mDataReceiverWifiPresence.receiveInt(data));

        verifyStatic(MLog.class, times(3));
        MLog.w(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_INT), eq(data));
    }

    @Test
    public void REF_28855_UT_003_receiveString_default() {
        String data = "data";

        assertNull(mDataReceiverCanArchi.receiveStr(data));
        assertNull(mDataReceiverVehicleLine.receiveStr(data));
        assertNull(mDataReceiverWifiPresence.receiveStr(data));

        verifyStatic(MLog.class, times(3));
        MLog.w(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_STRING), eq(data));
    }

    @Test
    public void REF_28855_UT_004_receiveNotSupportedKey_default() {
        assertNull(mDataReceiverCanArchi.receiveNotSupportedKey());
        assertNull(mDataReceiverVehicleLine.receiveNotSupportedKey());
        assertNull(mDataReceiverWifiPresence.receiveNotSupportedKey());

        verifyStatic(MLog.class, times(3));
        MLog.w(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_NOT_SUPPORTED));
    }

    @Test
    public void REF_28855_UT_005_receiveByteArray_default() {
        byte[] data = {(byte)0x41, (byte)0x42, (byte)0x43, (byte)0x44};
        String data_str = "ABCD";
        assertNull(mDataReceiverCanArchi.receiveByteArray(data));
        assertNull(mDataReceiverVehicleLine.receiveByteArray(data));
        assertNull(mDataReceiverWifiPresence.receiveByteArray(data));

        verifyStatic(MLog.class, times(3));
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_BYTE_ARRAY, data_str);
    }

    @Test
    public void REF_28855_UT_006_getByteArraySize_default() {
        int expectedResult = 0;
        assertEquals(mDataReceiverCanArchi.getByteArraySize(), expectedResult);
        assertEquals(mDataReceiverVehicleLine.getByteArraySize(), expectedResult);
        assertEquals(mDataReceiverWifiPresence.getByteArraySize(), expectedResult);

        verifyStatic(MLog.class, times(3));
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_BYTE_ARRAY_SIZE);
    }
}
