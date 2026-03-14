/**
 * @file        ControllerTest.java
 * Class used to test play controller.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadaptermanager;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNotNull;
import static junit.framework.TestCase.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyByte;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Parcel;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * Class used to test play controller.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore("jdk.internal.reflect.*")
@PrepareForTest({Parcel.class})
public class ControllerTest {

    /**
     * Variable to store the object of Parcel.
     */
    private Parcel mParcel;

    /**
     * Variable to store the object of Controller.
     */
    private Controller mController;

    /**
     * Variable to store the object of ControlType.
     */
    private final ControlType mControlType = ControlType.LOOP;

    /**
     * Variable to store the object of IsEnabled.
     */
    private boolean mIsEnabled = true;

    /**
     * Variable to store the object of IsSelected.
     */
    private boolean mIsSelected = true;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() {
        mController = new Controller(mControlType, mIsEnabled, mIsSelected);
        PowerMockito.mockStatic(Parcel.class);
        mParcel = PowerMockito.mock(Parcel.class);
    }

    /**
     * Method to test second parcel constructor.
     */
    @Test
    public void test_second_parcel_constructor() {
        mController = new Controller(mParcel);
        verify(mParcel).readParcelable(any());
        verify(mParcel, atMost(2)).readByte();
    }

    /**
     * Method to test second parcel constructor enabledSelectedState.
     */
    @Test
    public void test_second_parcel_constructor_enabledSelectedState() {
        when(mParcel.readByte()).thenReturn((byte) 1);
        mController = new Controller(mParcel);
        verify(mParcel).readParcelable(any());
        assertTrue(mController.isEnabled());
        assertTrue(mController.isSelected());
    }

    /**
     * Method to test write to parcel.
     */
    @Test
    public void test_writeToParcel() {
        mController.writeToParcel(mParcel, 0);
        verify(mParcel).writeParcelable(mControlType, 0);
        verify(mParcel, atMost(2)).writeByte(anyByte());
    }

    /**
     * Method to test write to parcel enabledSelectedStateFalse case.
     */
    @Test
    public void test_writeToParcel_enabledSelectedStateFalse() {
        Whitebox.setInternalState(mController, "mEnabled", false);
        Whitebox.setInternalState(mController, "mSelected", false);
        mController.writeToParcel(mParcel, 0);
        verify(mParcel).writeParcelable(mControlType, 0);
        verify(mParcel, atMost(2)).writeByte((byte) 0);
    }

    /**
     * Method to test describe contents.
     */
    @Test
    public void test_describeContents() {
        int result = mController.describeContents();
        Assert.assertEquals(0, result);
    }

    /**
     * Method to test get control type.
     */
    @Test
    public void test_getControlType() {
        ControlType result = mController.getControlType();
        assertEquals(result, mControlType);
    }

    /**
     * Method to test is enabled.
     */
    @Test
    public void test_isEnabled() {
        boolean result = mController.isEnabled();
        assertEquals(result, mIsEnabled);
    }

    /**
     * Method to test is selected.
     */
    @Test
    public void test_isSelected() {
        boolean result = mController.isSelected();
        assertEquals(result, mIsSelected);
    }

    /**
     * Method to test createFromParcel.
     */
    @Test
    public void test_createFromParcel() {
        Parcel mock = mock(Parcel.class);
        when(mock.readParcelable(any())).thenReturn(ControlType.LOOP);
        Controller controller = Controller.CREATOR.createFromParcel(mock);
        assertEquals(controller.getControlType(), ControlType.LOOP);
    }

    /**
     * Method to test newArray.
     */
    @Test
    public void test_newArray() {
        Controller[] controller = Controller.CREATOR.newArray(1);
        assertNotNull(controller);
    }

    /**
     * Executed after the test case.
     */
    @After
    public void after() {
        mParcel = null;
        mController = null;
        mIsEnabled = true;
        mIsSelected = true;
    }
}