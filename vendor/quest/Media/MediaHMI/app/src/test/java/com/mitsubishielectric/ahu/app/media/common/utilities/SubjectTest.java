/**
 * @file       SubjectTest.java
 * @brief      This file contains test implementation of Subject class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.common.utilities;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.lang.reflect.Field;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.Assert.assertEquals;

/**
 * @brief Test for Subject class.
 */
@RunWith(MockitoJUnitRunner.class)
public class SubjectTest {

    /**
     * variable to store event
     */
    int mEvent = MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE;

    /**
     * variable to store object of Subject
     */
    Subject mSubject;

    /**
     * variable to store mock object of Observer
     */
    @Mock
    Observer mObserver;

    /**
     * variable to store mock object of Subject
     */
    @Mock
    Subject mNewEvent;

    /**
     * variable to store mock object of Observer
     */
    @Mock
    CopyOnWriteArrayList<Observer> mObservers;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        mSubject = new Subject(mEvent);
        mObservers.add(mObserver);
    }

    /**
     * @brief Method to test register()
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_register() throws Exception {
        mSubject.register(mObserver);
        Field mObserversField = mSubject.getClass().getDeclaredField("mObservers");
        mObserversField.setAccessible(true);
        CopyOnWriteArrayList<Observer> observerList = (CopyOnWriteArrayList) mObserversField.get(mSubject);
        assertEquals(1, observerList.size());
    }

    /**
     * @brief Method to test register() with null observer
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_register_null() throws Exception {
        mSubject.register(null);
        Field mObserversField = mSubject.getClass().getDeclaredField("mObservers");
        mObserversField.setAccessible(true);
        CopyOnWriteArrayList<Observer> observerList = (CopyOnWriteArrayList) mObserversField.get(mSubject);
        assertEquals(0, observerList.size());
    }

    /**
     * @brief Method to test unregister()
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_unregister() throws Exception {
        int LIST_SIZE_EMPTY = 0;
        mSubject.unregister(mObserver);
        Field mObserversField = mSubject.getClass().getDeclaredField("mObservers");
        mObserversField.setAccessible(true);
        CopyOnWriteArrayList<Observer> observerList = (CopyOnWriteArrayList) mObserversField.get(mSubject);
        assertEquals(LIST_SIZE_EMPTY, observerList.size());
    }

    /**
     * @brief Method to test getEvent()
     */
    @Test
    public void test_getEvent() {
        mSubject.register(mObserver);
        mSubject.setData(mNewEvent);
        assertEquals(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE, mSubject.getEvent());
    }

    /**
     * @brief Method to test getEvent() with null
     */
    @Test
    public void test_getEvent_null() {
        Subject emptyObj = null;
        mSubject.register(mObserver);
        mSubject.setData(emptyObj);
        assertEquals(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE, mSubject.getEvent());
    }

    /**
     * @brief Method to test getData()
     */
    @Test
    public void test_getData() {
        mSubject.register(mObserver);
        mSubject.setData(mNewEvent);
        assertEquals(mNewEvent, mSubject.getData());
    }

    /**
     * @brief Method to test getData() with null
     */
    @Test
    public void test_getData_null() {
        Subject emptyObj = null;
        mSubject.register(mObserver);
        mSubject.setData(emptyObj);
        assertEquals(emptyObj, mSubject.getData());
    }

    /**
     * @brief Method to test setData()
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_setData() throws Exception {
        mSubject.register(mObserver);
        mSubject.setData(mNewEvent);
        Field mDataField = mSubject.getClass().getDeclaredField("mData");
        mDataField.setAccessible(true);
        Object object = (Object) mDataField.get(mSubject);
        assertEquals(mNewEvent, object);
    }

    /**
     * @brief Method to test notifyEvent()
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_notifyEvent() throws Exception {
        mSubject.register(mObserver);
        mSubject.setData(mNewEvent);
        Field mDataField = mSubject.getClass().getDeclaredField("mData");
        mDataField.setAccessible(true);
        Object object = (Object) mDataField.get(mSubject);
        mSubject.notifyEvent(1,object);
        assertEquals(mNewEvent, object);
    }
}