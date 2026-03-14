/*
 * @file      HistoricDataTimerTest.java
 * @brief     SiriusXM testing class file for HistoricDataTimer.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chandrima K P
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;


import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Timer;
import java.util.TimerTask;

import static org.mockito.Mockito.*;

import android.content.Context;

/**
 * @brief Junit Test class for HistoricDataTimer.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({HistoricDataTimer.class,LogUtility.class,
        SiriusxmSharedPreference.class})
public class HistoricDataTimerTest {

    /**
     * Member variable for keeping the instance of HistoricDataTimer.
     */
    @Mock
    HistoricDataTimer mHistoricalDataTimer;

    /**
     * Member variable for keeping the instance of Timer.
     */
    @Mock
    Timer mTimer;

    /**
     * Member variable for keeping the instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * Member variable for keeping the instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of LogUtility.
     */
    @Mock
    SiriusxmSharedPreference mSiriusxmSharedPreference;

    /**
     * Member variable for keeping the instance of HistoricDataTimer.
     */
    @InjectMocks
    HistoricDataTimer historicDataTimer;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() throws ClassNotFoundException {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(HistoricDataTimer.class);
        PowerMockito.mockStatic(SiriusxmSharedPreference.class);
        PowerMockito.when(HistoricDataTimer.getInstance()).thenReturn(mHistoricalDataTimer);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        TestUtils.setFieldValue("mIsTimerRunning",historicDataTimer,true);
        Class innerclass = Whitebox.getInnerClassType(HistoricDataTimer.class,"TimerTaskJob");
        Constructor constructor = Whitebox.getConstructor(innerclass,HistoricDataTimer.class);
    }

    /**
     * @brief Method to test getInstance.
     */
    @Test
    public void testGetInstance() throws Exception {
        HistoricDataTimer result = HistoricDataTimer.getInstance();
        Assert.assertEquals(mHistoricalDataTimer, result);
    }

    /**
     * @brief Private method to create Object for  InnerClass of Device Manager.
     * @param innerClassName : Inner class name.
     * @return : Object of inner class.
     * @throws Exception : Exception thrown.
     */
    private Object createInnerClassobject(String innerClassName) throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils" +
                ".HistoricDataTimer$" + innerClassName);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(HistoricDataTimer.class);
        constructor.setAccessible(true);
        return constructor.newInstance(historicDataTimer);
    }

    /**
     * @brief Method to test start.
     */
    @Test
    public void testStart() throws Exception {
        TestUtils.setFieldValue("mIsTimerRunning",historicDataTimer,false);
        when(SiriusxmSharedPreference.getInstance()).thenReturn(mSiriusxmSharedPreference);
        Object innerObject = createInnerClassobject("TimerTaskJob");
        Method privateMethod = null;
        privateMethod = innerObject.getClass().getDeclaredMethod("stop");
        privateMethod.setAccessible(true);
        TestUtils.setFieldValue("mRunnableTimerTask", historicDataTimer,innerObject);
        TestUtils.setFieldValue("sTimerTask",historicDataTimer,innerObject);
        privateMethod.invoke(innerObject);
        historicDataTimer.start();
    }

    @Test
    public void testStart_else() throws Exception {
        TestUtils.setFieldValue("mIsTimerRunning",historicDataTimer,false);
        when(SiriusxmSharedPreference.getInstance()).thenReturn(mSiriusxmSharedPreference);
        Object innerObject = createInnerClassobject("TimerTaskJob");
        Method privateMethod = null;
        privateMethod = innerObject.getClass().getDeclaredMethod("stop");
        privateMethod.setAccessible(true);
        TestUtils.setFieldValue("mRunnableTimerTask", historicDataTimer,innerObject);
        TestUtils.setFieldValue("sTimerTask",historicDataTimer,innerObject);
        when(SiriusxmSharedPreference.getInstance().getSiriusXmSharedPrefInt(anyString())).thenReturn(-1);
        privateMethod.invoke(innerObject);
        historicDataTimer.start();
    }

    /**
     * @brief Method to test stop.
     */
    @Test
    public void testStop() throws Exception {
        mContext = mock(Context.class);
        TimerTask timerTask = mock(TimerTask.class);
        when(SiriusxmSharedPreference.getInstance()).thenReturn(mSiriusxmSharedPreference);
        Whitebox.setInternalState(mSiriusxmSharedPreference,"mContext",mContext);
        Object innerObject = createInnerClassobject("TimerTaskJob");
        Method privateMethod = null;
        privateMethod = innerObject.getClass().getDeclaredMethod("stop");
        privateMethod.setAccessible(true);
        TestUtils.setFieldValue("mContext",mSiriusxmSharedPreference,mContext);
        TestUtils.setFieldValue("mRunnableTimerTask", historicDataTimer,innerObject);
        TestUtils.setFieldValue("sTimerTask",historicDataTimer,innerObject);
        privateMethod.invoke(innerObject);
        historicDataTimer.stop();
    }

    @Test
    public void test_doTask() throws Exception {
        Object innerObject = createInnerClassobject("TimerTaskJob");
        when(SiriusxmSharedPreference.getInstance()).thenReturn(mSiriusxmSharedPreference);
        Method privateMethod = null;
        privateMethod = innerObject.getClass().getDeclaredMethod("stop");
        privateMethod.setAccessible(true);
        Whitebox.invokeMethod(innerObject);
        TestUtils.setFieldValue("mTimeInterval",historicDataTimer,900000);
        Whitebox.invokeMethod(innerObject,"doTask");
    }
}
