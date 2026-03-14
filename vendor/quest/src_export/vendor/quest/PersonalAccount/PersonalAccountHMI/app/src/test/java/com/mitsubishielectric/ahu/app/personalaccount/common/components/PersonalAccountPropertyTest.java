/**
 * @file       PersonalAccountPropertyTest.java
 * @brief      test case for PersonalAccountProperty.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.common.components;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief test case for PersonalAccountProperty.class
 */
@RunWith(MockitoJUnitRunner.class)
public class PersonalAccountPropertyTest {

    /**
     * instance of IPropertyObserverList
     */
    @Mock
    private List<IPersonalAccountPropertyObserver> mObservers;

    /**
     * instance of PersonalAccountProperty
     */
    @InjectMocks
    private PersonalAccountProperty mPersonalAccountProperty;

    /**
     * instance of IPersonalAccountPropertyObserver
     */
    @Mock
    private IPersonalAccountPropertyObserver mIPersonalAccountPropertyObserver;

    /**
     * @brief method to run before the test begins.
     */
    @Before
    public void init() {
        int propertyType = 1;
        mPersonalAccountProperty = new PersonalAccountProperty(propertyType);
    }

    /**
     * @brief method to test registerObserver() success.
     */
    @Test
    public void test_registerObserver_Success() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountProperty.getClass().getDeclaredField("mObservers");
        field.setAccessible(true);
        field.set(mPersonalAccountProperty, mObservers);
        when(mObservers.contains(mIPersonalAccountPropertyObserver)).thenReturn(true);
        Assert.assertEquals(false, mPersonalAccountProperty
                .registerObserver(mIPersonalAccountPropertyObserver));
    }

    /**
     * @brief method to test unRegisterObserver() success.
     */
    @Test
    public void test_unRegisterObserver_Success() throws NoSuchFieldException,
            IllegalAccessException {
        Field field1 = mPersonalAccountProperty.getClass().getDeclaredField("mObservers");
        field1.setAccessible(true);
        field1.set(mPersonalAccountProperty, mObservers);
        when(mObservers.contains(mIPersonalAccountPropertyObserver)).thenReturn(true);
        mPersonalAccountProperty.unRegisterObserver(mIPersonalAccountPropertyObserver);
        Assert.assertEquals(true, mPersonalAccountProperty
                .unRegisterObserver(mIPersonalAccountPropertyObserver));
    }

    /**
     * @brief method to test unRegisterObserver() fail.
     */
    @Test
    public void test_unRegisterObserver_Failure() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountProperty.getClass().getDeclaredField("mObservers");
        field.setAccessible(true);
        field.set(mPersonalAccountProperty, mObservers);
        when(mObservers.contains(mIPersonalAccountPropertyObserver)).thenReturn(false);
        mPersonalAccountProperty.unRegisterObserver(mIPersonalAccountPropertyObserver);
        Assert.assertEquals(false, mPersonalAccountProperty
                .unRegisterObserver(mIPersonalAccountPropertyObserver));
    }

    /**
     * @brief method to test registerObserver() failure.
     */
    @Test
    public void test_registerObserver_Failure() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountProperty.getClass().getDeclaredField("mObservers");
        field.setAccessible(true);
        field.set(mPersonalAccountProperty, mObservers);
        when(mObservers.contains(mIPersonalAccountPropertyObserver)).thenReturn(false);
        mPersonalAccountProperty.registerObserver(mIPersonalAccountPropertyObserver);
        Assert.assertEquals(true, mPersonalAccountProperty
                .registerObserver(mIPersonalAccountPropertyObserver));
    }

    /**
     * @brief method to test getData().
     */
    @Test
    public void test_getData() {
        Assert.assertNotNull(mPersonalAccountProperty.getData());
    }

    /**
     * @brief method to test setData().
     */
    @Test
    public void test_setData() {
        mPersonalAccountProperty.setData(1);
    }

    /**
     * @brief method to test notifyObservers() success.
     */
    @Test
    public void test_notifyObservers_Success() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        List<IPersonalAccountPropertyObserver> mm = new ArrayList<>();
        IPersonalAccountPropertyObserver PersonalPropertyObserver = Mockito
                .spy(IPersonalAccountPropertyObserver.class);
        Field field = mPersonalAccountProperty.getClass().getDeclaredField("mObservers");
        field.setAccessible(true);
        field.set(mPersonalAccountProperty, mm);
        PersonalPropertyObserver.notifyPropertyChange(1, 1);
        mm.add(mIPersonalAccountPropertyObserver);
        mIPersonalAccountPropertyObserver.notifyPropertyChange(1, 1);
        Method method = mPersonalAccountProperty.getClass().getDeclaredMethod("notifyObservers");
        method.setAccessible(true);
        method.invoke(mPersonalAccountProperty);
        mIPersonalAccountPropertyObserver.notifyPropertyChange(1, 1);
        verify(PersonalPropertyObserver,times(1))
                .notifyPropertyChange(1,1);
    }

    /**
     * @brief method to test notifyObservers() failure.
     */
    @Test
    public void test_notifyObservers_Failure() throws NoSuchMethodException,
            InvocationTargetException,
            IllegalAccessException, NoSuchFieldException {
        IPersonalAccountPropertyObserver PersonalPropertyObserver = Mockito
                .spy(IPersonalAccountPropertyObserver.class);
        Method method = mPersonalAccountProperty.getClass().getDeclaredMethod("notifyObservers");
        method.setAccessible(true);
        method.invoke(mPersonalAccountProperty);
        mIPersonalAccountPropertyObserver.notifyPropertyChange(1, 1);
        verify(PersonalPropertyObserver,times(0))
                .notifyPropertyChange(1,1);
    }
}