/*
 * @file      ServiceManagerWatcherTest.java
 * @brief     SiriusXM testing class file for ServiceManagerWatcher.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;


import static org.powermock.api.mockito.PowerMockito.mock;

import android.util.SparseBooleanArray;

import com.siriusxm.emma.generated.ServiceManagerState;
import com.siriusxm.emma.generated.ServiceState;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief SiriusXM testing class file for ServiceManagerWatcher.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceManagerState.class})
@PowerMockListener(AnnotationEnabler.class)
public class ServiceManagerWatcherTest {

    /**
     * Variable to store object of ServiceEventListener.
     */
    @Mock
    ServiceManagerWatcher.ServiceEventListener mListener;

    /**
     * Variable to store object of ServiceManagerWatcher.
     */
    @InjectMocks
    ServiceManagerWatcher mServiceManagerWatcher;

    /**
     * Variable to store object of ServiceManagerWatcher.
     */
    ServiceManagerWatcher serviceManagerWatcher;

    /**
     * Variable to store object of ServiceManagerState.
     */
    @Mock
    ServiceManagerState mServiceManagerState;

    /**
     * Variable to store object of SparseBooleanArray.
     */
    @Mock
    SparseBooleanArray mBooleanArrayStopped;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        serviceManagerWatcher = new ServiceManagerWatcher(mListener);
        mServiceManagerState = mock(ServiceManagerState.class);
    }

    /**
     * @brief Method to test onServiceStateUpdate.
     */
    @Test
    public void testOnServiceStateUpdateDefault() throws Exception {
        ServiceState serviceState = ServiceState.swigToEnum(1);
        mServiceManagerWatcher.onServiceStateUpdate(1, serviceState);
    }

    /**
     * @brief Method to test onServiceStateUpdate.
     */
    @Test
    public void testOnServiceStateUpdate1() throws Exception {
        ServiceState serviceState = ServiceState.swigToEnum(1);
        mServiceManagerWatcher.onServiceStateUpdate(2, serviceState);
    }
    /**
     * @brief Method to test onServiceStateUpdate.
     */
    @Test
    public void testOnServiceStateUpdate4() throws Exception {
        ServiceState serviceState = ServiceState.swigToEnum(1);
        mServiceManagerWatcher.onServiceStateUpdate(4, serviceState);
    }

    /**
     * @brief Method to test updateState.
     */
    @Test
    public void testUpdateState_Starting() {
        Class[] classes = new Class[2];
        classes[0] = int.class;
        classes[1] = ServiceState.class;

        ServiceState serviceState = ServiceState.swigToEnum(1);
        Object[] params = new Object[2];
        params[0] = 1;
        params[1] = serviceState;
        TestUtils.getMethod("updateState", serviceManagerWatcher, classes, params);
    }

    /**
     * @brief Method to test updateState.
     */
    @Test
    public void testUpdateState_Stopped() {
        Class[] classes = new Class[2];
        classes[0] = int.class;
        classes[1] = ServiceState.class;

        ServiceState serviceState = ServiceState.swigToEnum(8);
        Object[] params = new Object[2];
        params[0] = 1;
        params[1] = serviceState;

        TestUtils.getMethod("updateState", serviceManagerWatcher, classes, params);
    }

    /**
     * @brief Method to test updateState.
     */
    @Test
    public void testUpdateState_Ready() {
        Class[] classes = new Class[2];
        classes[0] = int.class;
        classes[1] = ServiceState.class;

        ServiceState serviceState = ServiceState.swigToEnum(2);
        Object[] params = new Object[2];
        params[0] = 1;
        params[1] = serviceState;
        TestUtils.getMethod("updateState", serviceManagerWatcher, classes, params);
    }

    /**
     * @brief Method to test stateStopped.
     */
    @Test
    public void testStateStopped() {
        mBooleanArrayStopped.put(1, true);
        mBooleanArrayStopped.put(2, true);
        mBooleanArrayStopped.put(4, true);
        PowerMockito.when(mBooleanArrayStopped.get(1, false)).thenReturn(true);
        PowerMockito.when(mBooleanArrayStopped.get(2, false)).thenReturn(true);
        PowerMockito.when(mBooleanArrayStopped.get(4, false)).thenReturn(true);
        TestUtils.setFieldValue("mBooleanArrayStopped", serviceManagerWatcher,
                mBooleanArrayStopped);
        TestUtils.setMethod("stateStopped", serviceManagerWatcher);
    }

    /**
     * @brief Method to test stateReady.
     */
    @Test
    public void testStateReady() {
        SparseBooleanArray mBooleanArrayReady = mock(SparseBooleanArray.class);
        PowerMockito.when(mBooleanArrayReady.get(1, false)).thenReturn(true);
        PowerMockito.when(mBooleanArrayReady.get(2, false)).thenReturn(true);
        PowerMockito.when(mBooleanArrayReady.get(3, false)).thenReturn(true);
        TestUtils.setFieldValue("mBooleanArrayReady", serviceManagerWatcher,
                mBooleanArrayReady);
        TestUtils.setMethod("stateReady", serviceManagerWatcher);
    }

    /**
     * @brief Method to test onListenersReady.
     */
    @Test
    public void testOnListenersReady() {
        TestUtils.setMethod("onListenersReady", serviceManagerWatcher);
    }

    /**
     * @brief Method to test onListenersStopped.
     */
    @Test
    public void testOnListenersStopped() {
        TestUtils.setMethod("onListenersStopped", serviceManagerWatcher);
    }

    /**
     * @brief This method is used to test the reset the service state.
     */
    @Test
    public void testResetServiceState() {
        SparseBooleanArray mBooleanArrayReady = mock(SparseBooleanArray.class);
        PowerMockito.when(mBooleanArrayReady.get(1, false)).thenReturn(true);
        PowerMockito.when(mBooleanArrayReady.get(2, false)).thenReturn(true);
        PowerMockito.when(mBooleanArrayReady.get(3, false)).thenReturn(true);
        TestUtils.setFieldValue("mBooleanArrayReady", serviceManagerWatcher,
                mBooleanArrayReady);
        TestUtils.setMethod("resetServiceState", serviceManagerWatcher);
    }

    /**
     * @brief This method is used to test if service manager is in stopped state.
     */
    @Test
    public void testOnServiceManagerStopped() {
        TestUtils.setMethod("onServiceManagerStopped", serviceManagerWatcher);
    }

    /**
     * @brief This method is used to test onServiceManagerStateUpdate.
     */
    @Test
    public void testOnServiceManagerStateUpdate() {
        PowerMockito.mockStatic(ServiceManagerState.class);
        mServiceManagerWatcher.onServiceManagerStateUpdate(mServiceManagerState);
    }
}