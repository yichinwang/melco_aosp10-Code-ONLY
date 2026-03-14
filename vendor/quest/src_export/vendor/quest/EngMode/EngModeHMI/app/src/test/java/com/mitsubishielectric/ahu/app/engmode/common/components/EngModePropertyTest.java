package com.mitsubishielectric.ahu.app.engmode.common.components;

import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeDetailModel;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.List;

import static org.mockito.Mockito.*;
@RunWith(PowerMockRunner.class)
public class EngModePropertyTest {
    /**
     * variable to store List object of IEngModePropertyObserver
     */
    @Mock
    List<IEngModePropertyObserver> mObservers;

    /**
     * Member variable to hold EngModeProperty .
     */
    EngModeProperty mEngModeProperty;

    @Mock
    private IEngModePropertyObserver mIEngModePropertyObserver;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        mEngModeProperty = new EngModeProperty(1);
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to test the get registerObserver method
     */
    @Test
    public void test_registerObserver_true() throws Exception {
        mEngModeProperty.registerObserver(mIEngModePropertyObserver);
        boolean result = mEngModeProperty.registerObserver(mIEngModePropertyObserver);
    }

    /**
     * Method to test the get registerObserver method
     */
    @Test
    public void test_registerObserver_false() throws Exception {
        when(mObservers.contains(null)).thenReturn(false);
        boolean result = mEngModeProperty.registerObserver(null);
    }

    /**
     * Method to test the get unRegisterObserver method
     */
    @Test
    public void test_unRegisterObserver_true() throws Exception {
        mEngModeProperty.registerObserver(mIEngModePropertyObserver);
        boolean result = mEngModeProperty.unRegisterObserver(mIEngModePropertyObserver);
    }

    /**
     * Method to test the get unRegisterObserver method
     */
    @Test
    public void test_unRegisterObserver_false() throws Exception {
        mEngModeProperty.registerObserver(mIEngModePropertyObserver);
        boolean result = mEngModeProperty.unRegisterObserver(null);
    }
    /**
     * Method to test the get setPropertyData method
     */
    @Test
    public void test_setPropertyData() throws Exception {
        mEngModeProperty.setPropertyData(0);
    }

    /**
     * Method to test the get setPropertyData method
     */
    @Test
    public void test_setPropertyType() throws Exception {
        mEngModeProperty.setPropertyType(0);
    }

    /**
     * Method to test the get setPropertyData method
     */
    @Test
    public void test_getPropertyData() throws Exception {
        mEngModeProperty.setPropertyData(2);
        int result = mEngModeProperty.getPropertyData();
    }

    /**
     * Method to test the get setPropertyData method
     */
    @Test
    public void test_getPropertyType() throws Exception {
        mEngModeProperty.setPropertyType(2);
        int result = mEngModeProperty.getPropertyType();
    }
}
