/**
 * @file DeviceConnectionInfoTest.java
 * @brief This file contains the Junit test cases for DeviceConnectionInfo class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Austin Renitez C
 */

package com.mitsubishielectric.ahu.lib.mediacommoninterface;

import android.os.Parcel;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/** 
 * @brief Class contains the JUnit test cases for DeviceConnectionInfo class.
 *        All the test cases for methods in the DeviceConnectionInfo is included in this class.
 */
@RunWith(MockitoJUnitRunner.class)
public class DeviceConnectionInfoTest {
    /**
     * Variable is used for instance of DeviceConnectionInfo class.
     */
    private DeviceConnectionInfo mDeviceConnectionInfo;

    /**
     * Variable to store positive boundary.
     */
    private int mPositiveBoundary = 10;

    /**
     * Variable to store negative boundary.
     */
    private int mNegativeBoundary = -10;

    /**
     * Mock of Parcel class.
     */
    @Mock
    Parcel mParcel;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup() {
        mDeviceConnectionInfo = new DeviceConnectionInfo(Constants.ConnectionStatus.CONNECTED,
                Constants.SourceType.USB1, Constants.DeviceType.MSC);
    }

    /**
     * @brief Method for testing describe contents.
     */
    @Test
    public void test_describeContents() {
        assertEquals(0, mDeviceConnectionInfo.describeContents());
    }

    /**
     * @brief Method for testing writeToParcel.
     */
    @Test
    public void test_writeToParcel() {
        mDeviceConnectionInfo.writeToParcel(mParcel, 1);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).writeInt(Constants.ConnectionStatus
                .CONNECTED);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).writeInt(Constants.SourceType.USB1);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).writeInt(Constants.DeviceType.MSC);
    }

    /**
     * @brief Method for testing readFromParcel.
     */
    @Test
    public void test_readFromParcel() {
        mDeviceConnectionInfo.readFromParcel(mParcel);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).readInt();
    }

    /**
     * @brief Method for testing getSourceType with none.
     */
    @Test
    public void test_getSourceType_none() {
        mDeviceConnectionInfo.setSourceType(Constants.SourceType.NONE);
        assertEquals(Constants.SourceType.NONE, mDeviceConnectionInfo.getSourceType());
    }

    /**
     * @brief Method for testing setSourceType with none.
     */
    @Test
    public void test_setSourceType_none() {
        mDeviceConnectionInfo.setSourceType(Constants.SourceType.NONE);
        assertEquals(Constants.SourceType.NONE, mDeviceConnectionInfo.getSourceType());
    }

    /**
     * @brief Method for testing getSourceType with usb.
     */
    @Test
    public void test_getSourceType_usb() {
        mDeviceConnectionInfo.setSourceType(Constants.SourceType.USB1);
        assertEquals(Constants.SourceType.USB1, mDeviceConnectionInfo.getSourceType());
    }

    /**
     * @brief Method for testing setSourceType with usb.
     */
    @Test
    public void test_setSourceType_usb() {
        mDeviceConnectionInfo.setSourceType(Constants.SourceType.USB1);
        assertEquals(Constants.SourceType.USB1, mDeviceConnectionInfo.getSourceType());
    }

    /**
     * @brief Method for testing getSourceType with bt1.
     */
    @Test
    public void test_getSourceType_bt1() {
        mDeviceConnectionInfo.setSourceType(Constants.SourceType.BTA);
        assertEquals(Constants.SourceType.BTA, mDeviceConnectionInfo.getSourceType());
    }

    /**
     * @brief Method for testing setSourceType with bt1.
     */
    @Test
    public void test_setSourceType_usb_bt1() {
        mDeviceConnectionInfo.setSourceType(Constants.SourceType.BTA);
        assertEquals(Constants.SourceType.BTA, mDeviceConnectionInfo.getSourceType());
    }

    /**
     * @brief Method for testing getSourceType with bt2.
     */
    @Test
    public void test_getSourceType_usb_bt2() {
        mDeviceConnectionInfo.setSourceType(Constants.SourceType.BTA);
        assertEquals(Constants.SourceType.BTA, mDeviceConnectionInfo.getSourceType());
    }

    /**
     * @brief Method for testing setSourceType with bt2.
     */
    @Test
    public void test_setSourceType_usb_bt2() {
        mDeviceConnectionInfo.setSourceType(Constants.SourceType.BTA);
        assertEquals(Constants.SourceType.BTA, mDeviceConnectionInfo.getSourceType());
    }

    /**
     * @brief Method for testing getSourceType with positive boundary.
     */
    @Test
    public void test_getSourceType_positiveBoundary() {
        mDeviceConnectionInfo.setSourceType(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mDeviceConnectionInfo.getSourceType());
    }

    /**
     * @brief Method for testing setSourceType with positive boundary.
     */
    @Test
    public void test_setSourceType_positiveBoundary() {
        mDeviceConnectionInfo.setSourceType(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mDeviceConnectionInfo.getSourceType());
    }

    /**
     * @brief Method for testing getSourceType with negative boundary.
     */
    @Test
    public void test_getSourceType_negativeBoundary() {
        mDeviceConnectionInfo.setSourceType(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mDeviceConnectionInfo.getSourceType());
    }

    /**
     * @brief Method for testing setSourceType with negative boundary.
     */
    @Test
    public void test_setSourceType_negativeBoundary() {
        mDeviceConnectionInfo.setSourceType(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mDeviceConnectionInfo.getSourceType());
    }

    /**
     * @brief Method for testing getConnectionStatus with connected.
     */
    @Test
    public void test_getConnectionStatus_connected() {
        mDeviceConnectionInfo.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
        assertEquals(Constants.ConnectionStatus.CONNECTED,
                mDeviceConnectionInfo.getConnectionStatus());
    }

    /**
     * @brief Method for testing setConnectionStatus with connected.
     */
    @Test
    public void test_setConnectionStatus_connected() {
        mDeviceConnectionInfo.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
        assertEquals(Constants.ConnectionStatus.CONNECTED,
                mDeviceConnectionInfo.getConnectionStatus());
    }

    /**
     * @brief Method for testing getConnectionStatus with disconnected.
     */
    @Test
    public void test_getConnectionStatus_disconnected() {
        mDeviceConnectionInfo.setConnectionStatus(Constants.ConnectionStatus.DISCONNECTED);
        assertEquals(Constants.ConnectionStatus.DISCONNECTED,
                mDeviceConnectionInfo.getConnectionStatus());
    }

    /**
     * @brief Method for testing setConnectionStatus with disconnected.
     */
    @Test
    public void test_setConnectionStatus_disconnected() {
        mDeviceConnectionInfo.setConnectionStatus(Constants.ConnectionStatus.DISCONNECTED);
        assertEquals(Constants.ConnectionStatus.DISCONNECTED,
                mDeviceConnectionInfo.getConnectionStatus());
    }

    /**
     * @brief Method for testing getConnectionStatus with not available
     */
    @Test
    public void test_getConnectionStatus_notAvailable() {
        mDeviceConnectionInfo.setConnectionStatus(Constants.ConnectionStatus.NOT_AVAILABLE);
        assertEquals(Constants.ConnectionStatus.NOT_AVAILABLE,
                mDeviceConnectionInfo.getConnectionStatus());
    }

    /**
     * @brief Method for testing setConnectionStatus with not available
     */
    @Test
    public void test_setConnectionStatus_notAvailable() {
        mDeviceConnectionInfo.setConnectionStatus(Constants.ConnectionStatus.NOT_AVAILABLE);
        assertEquals(Constants.ConnectionStatus.NOT_AVAILABLE,
                mDeviceConnectionInfo.getConnectionStatus());
    }

    /**
     * @brief Method for testing getConnectionStatus with not supported.
     */
    @Test
    public void test_getConnectionStatus_notSupported() {
        mDeviceConnectionInfo.setConnectionStatus(Constants.ConnectionStatus.NOT_SUPPORTED);
        assertEquals(Constants.ConnectionStatus.NOT_SUPPORTED,
                mDeviceConnectionInfo.getConnectionStatus());
    }

    /**
     * @brief Method for testing setConnectionStatus with not supported.
     */
    @Test
    public void test_setConnectionStatus_notSupported() {
        mDeviceConnectionInfo.setConnectionStatus(Constants.ConnectionStatus.NOT_SUPPORTED);
        assertEquals(Constants.ConnectionStatus.NOT_SUPPORTED,
                mDeviceConnectionInfo.getConnectionStatus());
    }

    /**
     * @brief Method for testing getConnectionStatus with positive boundary.
     */
    @Test
    public void test_getConnectionStatus_positiveBoundary() {
        mDeviceConnectionInfo.setConnectionStatus(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mDeviceConnectionInfo.getConnectionStatus());
    }

    /**
     * @brief Method for testing setConnectionStatus with positive boundary.
     */
    @Test
    public void test_setConnectionStatus_positiveBoundary() {
        mDeviceConnectionInfo.setConnectionStatus(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mDeviceConnectionInfo.getConnectionStatus());
    }

    /**
     * @brief Method for testing getConnectionStatus with negative boundary.
     */
    @Test
    public void test_getConnectionStatus_negativeBoundary() {
        mDeviceConnectionInfo.setConnectionStatus(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mDeviceConnectionInfo.getConnectionStatus());
    }

    /**
     * @brief Method for testing setConnectionStatus with negative boundary.
     */
    @Test
    public void test_setConnectionStatus_negativeBoundary() {
        mDeviceConnectionInfo.setConnectionStatus(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mDeviceConnectionInfo.getConnectionStatus());
    }

    /**
     * @brief Method for testing getDeviceType with none.
     */
    @Test
    public void test_getDeviceType_none() {
        mDeviceConnectionInfo.setDeviceType(Constants.DeviceType.NONE);
        assertEquals(Constants.DeviceType.NONE, mDeviceConnectionInfo.getDeviceType());
    }

    /**
     * @brief Method for testing setDeviceType with none.
     */
    @Test
    public void test_setDeviceType_none() {
        mDeviceConnectionInfo.setDeviceType(Constants.DeviceType.NONE);
        assertEquals(Constants.DeviceType.NONE, mDeviceConnectionInfo.getDeviceType());
    }

    /**
     * @brief Method for testing getDeviceType with mtp.
     */
    @Test
    public void test_getDeviceType_mtp() {
        mDeviceConnectionInfo.setDeviceType(Constants.DeviceType.MTP);
        assertEquals(Constants.DeviceType.MTP, mDeviceConnectionInfo.getDeviceType());
    }

    /**
     * @brief Method for testing setDeviceType with mtp.
     */
    @Test
    public void test_setDeviceType_mtp() {
        mDeviceConnectionInfo.setDeviceType(Constants.DeviceType.MTP);
        assertEquals(Constants.DeviceType.MTP, mDeviceConnectionInfo.getDeviceType());
    }

    /**
     * @brief Method for testing getDeviceType with msc.
     */
    @Test
    public void test_getDeviceType_msc() {
        mDeviceConnectionInfo.setDeviceType(Constants.DeviceType.MSC);
        assertEquals(Constants.DeviceType.MSC, mDeviceConnectionInfo.getDeviceType());
    }

    /**
     * @brief Method for testing setDeviceType with msc.
     */
    @Test
    public void test_setDeviceType_msc() {
        mDeviceConnectionInfo.setDeviceType(Constants.DeviceType.MSC);
        assertEquals(Constants.DeviceType.MSC, mDeviceConnectionInfo.getDeviceType());
    }

    /**
     * @brief Method for testing getDeviceType with ipod.
     */
    @Test
    public void test_getDeviceType_ipod() {
        mDeviceConnectionInfo.setDeviceType(Constants.DeviceType.IPOD);
        assertEquals(Constants.DeviceType.IPOD, mDeviceConnectionInfo.getDeviceType());
    }

    /**
     * @brief Method for testing setDeviceType with ipod.
     */
    @Test
    public void test_setDeviceType_ipod() {
        mDeviceConnectionInfo.setDeviceType(Constants.DeviceType.IPOD);
        assertEquals(Constants.DeviceType.IPOD, mDeviceConnectionInfo.getDeviceType());
    }

    /**
     * @brief Method for testing getDeviceType with positive boundary.
     */
    @Test
    public void test_getDeviceType_positiveBoundary() {
        mDeviceConnectionInfo.setDeviceType(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mDeviceConnectionInfo.getDeviceType());
    }

    /**
     * @brief Method for testing setDeviceType with positive boundary.
     */
    @Test
    public void test_setDeviceType_positiveBoundary() {
        mDeviceConnectionInfo.setDeviceType(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mDeviceConnectionInfo.getDeviceType());
    }

    /**
     * @brief Method for testing getDeviceType with negative boundary.
     */
    @Test
    public void test_getDeviceType_negativeBoundary() {
        mDeviceConnectionInfo.setDeviceType(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mDeviceConnectionInfo.getDeviceType());
    }

    /**
     * @brief Method for testing setDeviceType with negative boundary.
     */
    @Test
    public void test_setDeviceType_negativeBoundary() {
        mDeviceConnectionInfo.setDeviceType(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mDeviceConnectionInfo.getDeviceType());
    }

    /**
     * @brief Method for testing toString.
     */
    @Test
    public void test_toString() {
        assertNotNull(mDeviceConnectionInfo.toString());
    }
}