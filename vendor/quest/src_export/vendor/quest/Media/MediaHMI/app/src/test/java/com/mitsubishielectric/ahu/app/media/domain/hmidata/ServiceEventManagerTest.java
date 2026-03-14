/**
 * @file       ServiceEventManagerTest.java
 * @brief      This file contains test implementation of ServiceEventManager class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_BIND_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * @brief Test for ServiceEventManager class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceEventManager.class})

public class ServiceEventManagerTest extends MediaBaseTest {

    /**
     * Variable to store mock object of ServiceEventManager
     */
    @InjectMocks
    ServiceEventManager mMediaServiceEventManager;

    /**
     * Variable to store mock object of ArrayList
     */
    ArrayList<Subject> mEventList = new ArrayList<>();

    /**
     * Variable to store mock object of Object
     */
    @Mock
    Object mData;

    /**
     * Variable to store mock object of Subject
     */
    @Mock
    Subject subject;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test notifyEvent()
     */
    @Test
    public void test_notifyEvent() {
        mMediaServiceEventManager.notifyEvent(AIDL_NOTIFY_SOURCE_STATE_CHANGE, mData);
        verify(subject, times(0)).notifyEvent(
                AIDL_NOTIFY_SOURCE_STATE_CHANGE, mData);
    }

    /**
     * @brief Method to test getEventData()
     */
    @Test
    public void test_getEventData() {
        mMediaServiceEventManager.getEventData(AIDL_NOTIFY_SOURCE_STATE_CHANGE);
        verify(subject, times(0)).getData();
    }

    /**
     * @brief Method to test setEventData()
     */
    @Test
    public void test_setEventData() {
        mMediaServiceEventManager.setEventData(AIDL_NOTIFY_SOURCE_STATE_CHANGE, mData);
        verify(subject, times(0)).setData(mData);
    }

    /**
     * @brief Method to test getObservable() with null data
     */
    @Test
    public void test_getObservable_subject_null() {
        mMediaServiceEventManager.getObservable(AIDL_NOTIFY_SOURCE_STATE_CHANGE);
        verify(subject, times(0)).setData(null);
    }

    /**
     * @brief Method to test getObservable() with NOTIFY_SOURCE_CHANGE
     */
    @Test
    public void test_getObservable_subject_notnull() {
        Subject event = new Subject(AIDL_NOTIFY_SOURCE_STATE_CHANGE);
        mEventList.add(event);
        mMediaServiceEventManager.getObservable(AIDL_NOTIFY_SOURCE_STATE_CHANGE);
    }

    /**
     * @brief Method to test getObservable() with ServiceEvent.AIDL_NOTIFY_BIND_STATUS
     */
    @Test
    public void test_getObservable_subject() {
        Subject event = new Subject(AIDL_NOTIFY_BIND_STATUS);
        mEventList.add(event);
        mMediaServiceEventManager.getObservable(AIDL_NOTIFY_BIND_STATUS);
    }

    /**
     * @brief Method to test getObservable() with empty data
     */
    @Test
    public void test_getObservable_subject_empty() {
        Subject event = new Subject(AIDL_NOTIFY_BIND_STATUS);
        mEventList.add(null);
        mMediaServiceEventManager.getObservable(AIDL_NOTIFY_SOURCE_STATE_CHANGE);
        mMediaServiceEventManager.getObservable(AIDL_NOTIFY_BIND_STATUS);
    }
}
