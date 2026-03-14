/**
 * @file BtDeviceStatusTest.java
 * @brief This file contains the Junit test cases for BtDeviceStatus class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anandhu Vijayan
 */
package com.mitsubishielectric.ahu.lib.btserviceinterface;

import android.os.Parcel;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;

/**
 * @brief Class contains the JUnit test cases for BtDeviceStatus class.
 * All the test cases for methods in the BtDeviceStatus is included in this class.
 */
@RunWith(MockitoJUnitRunner.class)
public class BtDeviceStatusTest {

    /**
     * Member variable for holding the instance of BtDeviceStatus.
     */
    private BtDeviceStatus mBtDeviceStatus;

    /**
     * Member variable for holding the instance of BtDeviceStatus mock obj.
     */
    @Mock
    private BtDeviceStatus mBtDeviceStatusMock;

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
        mBtDeviceStatus = new BtDeviceStatus(Constants.ConnectionStatus.CONNECTED);
    }

    /**
     * @brief Method for testing describe contents.
     */
    @Test
    public void test_describeContents() {
        assertEquals(0, mBtDeviceStatus.describeContents());
    }

    /**
     * @brief Method for testing writeToParcel.
     */
    @Test
    public void test_writeToParcel() {
        mBtDeviceStatus.writeToParcel(mParcel, 1);
        mBtDeviceStatusMock.writeToParcel(mParcel, 1);
        verify(mBtDeviceStatusMock, atLeastOnce()).writeToParcel(mParcel, 1);
    }

    /**
     * @brief Method for testing readFromParcel.
     */
    @Test
    public void test_readFromParcel() {
        mBtDeviceStatus.readFromParcel(mParcel);
        verify(mParcel, Mockito.atLeastOnce()).readInt();
    }

    /**
     * @brief Method for testing getConnectionStatus.
     */
    @Test
    public void test_getConnectionStatus() {
        mBtDeviceStatus.getConnectionStatus();
        mBtDeviceStatusMock.getConnectionStatus();
        verify(mBtDeviceStatusMock, atLeastOnce()).getConnectionStatus();
    }

    /**
     * @brief Method for testing setConnectionStatus.
     */
    @Test
    public void test_setConnectionStatus() {
        mBtDeviceStatus.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
        mBtDeviceStatusMock.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
        verify(mBtDeviceStatusMock, atLeastOnce()).setConnectionStatus(
                Constants.ConnectionStatus.CONNECTED);
    }

    /**
     * @brief Method for testing getShuffleStatus.
     */
    @Test
    public void test_getShuffleStatus() {
        mBtDeviceStatus.getShuffleStatus();
        mBtDeviceStatusMock.getShuffleStatus();
        verify(mBtDeviceStatusMock, atLeastOnce()).getShuffleStatus();
    }

    /**
     * @brief Method for testing setShuffleStatus.
     */
    @Test
    public void test_setShuffleStatus() {
        mBtDeviceStatus.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        mBtDeviceStatusMock.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        verify(mBtDeviceStatusMock, atLeastOnce()).setShuffleStatus(
                Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * @brief Method for testing getRepeatStatus.
     */
    @Test
    public void test_getRepeatStatus() {
        mBtDeviceStatus.getRepeatStatus();
        mBtDeviceStatusMock.getRepeatStatus();
        verify(mBtDeviceStatusMock, atLeastOnce()).getRepeatStatus();
    }

    /**
     * @brief Method for testing setRepeatStatus.
     */
    @Test
    public void test_setRepeatStatus() {
        mBtDeviceStatus.setRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
        mBtDeviceStatusMock.setRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
        verify(mBtDeviceStatusMock, atLeastOnce()).setRepeatStatus(
                Constants.RepeatStatus.REPEAT_OFF);
    }

    /**
     * @brief Method called when releasing an object.
     */
    @After
    public void releaseObj() {
        mBtDeviceStatus = null;
    }
}