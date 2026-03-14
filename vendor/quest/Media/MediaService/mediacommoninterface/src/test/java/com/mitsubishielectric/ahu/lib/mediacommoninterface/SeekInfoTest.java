/**
 * @file      SeekInfoTest.java
 * @brief     This file contains the Junit test cases for SeekInfoTest class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Shaik Adeem Farhan
 */

package com.mitsubishielectric.ahu.lib.mediacommoninterface;

import android.os.Parcel;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyInt;

/** 
 * @brief Class contains the JUnit test cases for SeekInfoTest class.
 * All the test cases for methods in the SeekInfoTest is included in this class.
 */
@RunWith(MockitoJUnitRunner.class)
public class SeekInfoTest {

    private SeekInfo mSeekInfo;

    @Mock
    private Parcel mParcel;

    /**
     * @brief Method for set up testing
     */
    @Before
    public void setup(){
        mSeekInfo = new SeekInfo(1, 3);
    }

    /**
     * @brief Method for testing describe content
     */
    @Test
    public void describeContents() {
        int result = mSeekInfo.describeContents();
        assertEquals(0, result);
    }

    /**
     * @brief Method for testing writing to mParcel.
     */
    @Test
    public void writeToParcel() {
        mSeekInfo.writeToParcel(mParcel, 1);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).writeInt(anyInt());
    }

    /**
     * @brief Method for get seek direction
     */
    @Test
    public void getSeekDirection() {
        int result = mSeekInfo.getSeekDirection();
        assertEquals(3, result);
    }

    /**
     * @brief Method for get seek status
     */
    @Test
    public void getSeekStatus() {
        int result = mSeekInfo.getSeekStatus();
        assertEquals(1, result);
    }

    /**
     * @brief Method for set seek direction
     */
    @Test
    public void setSeekDirection() {
        mSeekInfo.setSeekDirection(4);
        assertEquals(4, mSeekInfo.getSeekDirection());
    }

    /**
     * @brief Method for get seek status
     */
    @Test
    public void setSeekStatus() {
        mSeekInfo.setSeekStatus(2);
        assertEquals(2, mSeekInfo.getSeekStatus());
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mSeekInfo = null;
    }
}