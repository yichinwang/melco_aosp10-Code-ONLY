/**
 * @file        MtpDeviceStatusTest.java
 * @brief       This file contains the Junit test cases for MtpDeviceStatusTest.java class.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Afzal
 */
package com.mitsubishielectric.ahu.lib.mtpserviceinterface;

import android.os.Parcelable;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;

/**
 * @brief Class contains the JUnit test cases for MtpDeviceStatus class.
 * All the test cases for methods in the MtpDeviceStatus is included in this class.
 */
public class MtpDeviceStatusTest {

    /**
     * Variable for holding the value of CREATOR.
     */
    @Mock
    Parcelable.Creator<MtpDeviceStatus> CREATOR;

    /**
     * Variable for holding the value of MtpDeviceStatus.
     */
    @InjectMocks
    MtpDeviceStatus mtpDeviceStatus;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

}