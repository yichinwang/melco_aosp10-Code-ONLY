/**
 * @file        EmDisplayControlInterface.java
 * @brief       This file contains the Junit test cases for EmDisplayControlInterface class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs.engineeringmode;

import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayControlInterface;
import com.mitsubishielectric.ahu.normalrvc.IEMDisplayControl;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.mockito.Mockito.*;

/**
 * @brief Class contains the JUnit test cases for EmDisplayControlInterface class.
 * All the test cases for methods in the EmDisplayControlInterface is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest= Config.NONE)
public class EmDisplayControlInterfaceTest {

    /**
     * variable to store object of IEMDisplayControl.
     */
    @Mock
    IEMDisplayControl mIEmDisplayControl;
    /**
     * variable to store object of EmDisplayControlInterface.
     */
    @InjectMocks
    EmDisplayControlInterface emDisplayControlInterface;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test getStartPositionX method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetStartPositionX() throws Exception {
        when(mIEmDisplayControl.getStartPositionX()).thenReturn(0);
        int result = emDisplayControlInterface.getStartPositionX();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setStartPositionX method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testSetStartPositionX() throws Exception {
        emDisplayControlInterface.setStartPositionX(0);
        verify(mIEmDisplayControl, times(1)).setStartPositionX(0);
    }

    /**
     * @brief Method to test getStartPositionY method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetStartPositionY() throws Exception {
        when(mIEmDisplayControl.getStartPositionY()).thenReturn(0);
        int result = emDisplayControlInterface.getStartPositionY();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setStartPositionY method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testSetStartPositionY() throws Exception {
        emDisplayControlInterface.setStartPositionY(0);
        verify(mIEmDisplayControl, times(1)).setStartPositionY(0);
    }

    /**
     * @brief Method to test getTop method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetTop() throws Exception {
        when(mIEmDisplayControl.getTop()).thenReturn(0);
        int result = emDisplayControlInterface.getTop();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setTop method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testSetTop() throws Exception {
        emDisplayControlInterface.setTop(0);
        verify(mIEmDisplayControl, times(1)).setTop(0);
    }

    /**
     * @brief Method to test getDown method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetDown() throws Exception {
        when(mIEmDisplayControl.getDown()).thenReturn(0);
        int result = emDisplayControlInterface.getDown();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setDown method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testSetDown() throws Exception {
        emDisplayControlInterface.setDown(0);
        verify(mIEmDisplayControl, times(1)).setDown(0);
    }

    /**
     * @brief Method to test getLeft method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetLeft() throws Exception {
        when(mIEmDisplayControl.getLeft()).thenReturn(0);
        int result = emDisplayControlInterface.getLeft();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setLeft method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testSetLeft() throws Exception {
        emDisplayControlInterface.setLeft(0);
        verify(mIEmDisplayControl, times(1)).setLeft(0);
    }

    /**
     * @brief Method to test getRight method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetRight() throws Exception {
        when(mIEmDisplayControl.getRight()).thenReturn(0);
        int result = emDisplayControlInterface.getRight();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setRight method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testSetRight() throws Exception {
        emDisplayControlInterface.setRight(0);
        verify(mIEmDisplayControl, times(1)).setRight(0);
    }

    /**
     * @brief Method to test getBrightness method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetBrightness() throws Exception {
        when(mIEmDisplayControl.getBrightness()).thenReturn(0);
        int result = emDisplayControlInterface.getBrightness();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setBrightness method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testSetBrightness() throws Exception {
        emDisplayControlInterface.setBrightness(0);
        verify(mIEmDisplayControl, times(1)).setBrightness(0);
    }

    /**
     * @brief Method to test getContrast method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetContrast() throws Exception {
        when(mIEmDisplayControl.getContrast()).thenReturn(0);
        int result = emDisplayControlInterface.getContrast();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setContrast method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testSetContrast() throws Exception {
        emDisplayControlInterface.setContrast(0);
        verify(mIEmDisplayControl, times(1)).setContrast(0);
    }

    /**
     * @brief Method to test getHue method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetHue() throws Exception {
        when(mIEmDisplayControl.getHue()).thenReturn(0);
        int result = emDisplayControlInterface.getHue();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setHue method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testSetHue() throws Exception {
        emDisplayControlInterface.setHue(0);
        verify(mIEmDisplayControl, times(1)).setHue(0);
    }

    /**
     * @brief Method to test getSaturation method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetSaturation() throws Exception {
        when(mIEmDisplayControl.getSaturation()).thenReturn(0.0f);
        float result = emDisplayControlInterface.getSaturation();
        Assert.assertEquals(0.0f, result, 0);
    }

    /**
     * @brief Method to test setSaturation method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testSetSaturation() throws Exception {
        emDisplayControlInterface.setSaturation(0);
        verify(mIEmDisplayControl, times(1)).setSaturation(0);
    }

    /**
     * @brief Method to test getAppear method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetAppear() throws Exception {
        when(mIEmDisplayControl.getAppear()).thenReturn(0);
        int result = emDisplayControlInterface.getAppear();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setAppear method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testSetAppear() throws Exception {
        emDisplayControlInterface.setAppear(0);
        verify(mIEmDisplayControl, times(1)).setAppear(0);
    }

    /**
     * @brief Method to test getScaling method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetScaling() throws Exception {
        when(mIEmDisplayControl.getScaling()).thenReturn(0);
        int result = emDisplayControlInterface.getScaling();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setScaling method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testSetScaling() throws Exception {
        emDisplayControlInterface.setScaling(0);
        verify(mIEmDisplayControl, times(1)).setScaling(0);
    }

    /**
     * @brief Method to test asInterface method.
     */
    @Test
    public void testAsInterface() {
        IEMDisplayControlInterface result = EmDisplayControlInterface.asInterface(null);
        Assert.assertEquals(null, result);
    }
}