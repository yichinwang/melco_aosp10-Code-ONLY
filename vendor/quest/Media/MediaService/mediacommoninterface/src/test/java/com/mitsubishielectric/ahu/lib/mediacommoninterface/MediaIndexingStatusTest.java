/**
 * @file      TrackInfoTest.java
 * @brief     This file contains the Junit test cases for MediaIndexingStatus class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Anu V Nair
 */

package com.mitsubishielectric.ahu.lib.mediacommoninterface;

import android.os.Parcel;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;

/**
 * @brief Class contains the JUnit test cases for MediaIndexingStatus class.
 * All the test cases for methods in the MediaIndexingStatus is included in this class.
 */
@RunWith(MockitoJUnitRunner.class)
public class MediaIndexingStatusTest {

    private MediaIndexingStatus mMediaIndexingStatus;

    @Mock
    private Parcel mParcel;

    @Before
    public void setup() {
        mMediaIndexingStatus = new MediaIndexingStatus(3, 10);
    }

    /**
     * @brief Method for testing describe content
     */
    @Test
    public void test_describeContents(){
        int result = mMediaIndexingStatus.describeContents();
        assertEquals(0, result);
    }

    /**
     * @brief Method for testing writing to mParcel.
     */
    @Test
    public void test_writeToParcel(){
        mMediaIndexingStatus.writeToParcel(mParcel, 1);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).writeInt(anyInt());
    }

    /**
     * @brief Method for testing writing to mParcel.
     */
    @Test
    public void test_writeToParcel_nullDest(){
        mMediaIndexingStatus.writeToParcel(null, 1);
        //Not required
    }

    /**
     * @brief Method for testing reading from mParcel.
     */
    @Test
    public void test_readFromParcel() {
        MediaIndexingStatus mediaIndexingStatus = new MediaIndexingStatus(mParcel);
        mediaIndexingStatus.readFromParcel(mParcel);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).readInt();
    }

    /**
     * @brief Method for testing reading from mParcel.
     */
    @Test
    public void test_readFromParcel_nullParcel() {
        MediaIndexingStatus mediaIndexingStatus = new MediaIndexingStatus(null);
        mediaIndexingStatus.readFromParcel(null);
        //Not required
    }

    /**
     * @brief Method for get Indexing Progress
     */
    @Test
    public void test_getIndexingProgress(){
        int result = mMediaIndexingStatus.getIndexingProgress();
        assertEquals(3, result);
    }

    /**
     * @brief Method for get index Count
     */
    @Test
    public void test_getCount(){
        int result = mMediaIndexingStatus.getCount();
        assertEquals(10, result);
    }

    /**
     * @brief Method for set indexing progress
     */
    @Test
    public void test_setIndexingProgress(){
        mMediaIndexingStatus.setIndexingProgress(5);
        assertEquals(5, mMediaIndexingStatus.getIndexingProgress());
    }

    /**
     * @brief Method for set index count
     */
    @Test
    public void test_setCount(){
        mMediaIndexingStatus.setCount(15);
        assertEquals(15, mMediaIndexingStatus.getCount());
    }

    /**
     * @brief Method to test indexing event trigger
     */
    @Test
    public void test_IndexingEventTrigger_Default(){
        int result = mMediaIndexingStatus.getIndexingEventTrigger();
        assertEquals(Constants.IndexingEventTrigger.INDEXING, result);
    }

    /**
     * @brief Method to test indexing event trigger for uid change
     */
    @Test
    public void test_IndexingEventTrigger_UID_Change(){
        mMediaIndexingStatus.setIndexingEventTrigger(Constants.IndexingEventTrigger.BT_UID_CHANGE);
        int result = mMediaIndexingStatus.getIndexingEventTrigger();
        assertEquals(Constants.IndexingEventTrigger.BT_UID_CHANGE, result);
    }

    /**
     * @brief Method to test indexing event trigger for App change
     */
    @Test
    public void test_IndexingEventTrigger_App_Change(){
        mMediaIndexingStatus.setIndexingEventTrigger(Constants.IndexingEventTrigger.BT_APPLICATION_CHANGE);
        int result = mMediaIndexingStatus.getIndexingEventTrigger();
        assertEquals(Constants.IndexingEventTrigger.BT_APPLICATION_CHANGE, result);
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void release(){
        mMediaIndexingStatus =null;
    }


}
