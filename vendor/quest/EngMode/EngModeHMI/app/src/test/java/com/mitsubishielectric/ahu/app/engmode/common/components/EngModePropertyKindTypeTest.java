package com.mitsubishielectric.ahu.app.engmode.common.components;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.EngModeServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Test for EngModePropertyKindType class.
 */
@RunWith(PowerMockRunner.class)
public class EngModePropertyKindTypeTest {

    /**
     * variable to store object of EngModePropertyKindType
     */
    @Mock
    EngModePropertyKindType mEngModePropertyKindType;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mEngModePropertyKindType = new EngModePropertyKindType();

    }

    /**
     * Method to test the isEngModeToggleKind
     */
    @Test
    public void test_isEngModeToggleKind() throws Exception {
        boolean result = mEngModePropertyKindType.isEngModeToggleKind(0);
        Assert.assertEquals(false, result);
    }

    /**
     * Method to test the isEngModeToggleKind
     */
    @Test
    public void test_isEngModeToggleKind_true() throws Exception {
        boolean result = mEngModePropertyKindType
                .isEngModeToggleKind(EngModeServiceInterfaceConstants.EngModeKindId.VEHICLE_SPEED_LOCKOUT);
        Assert.assertEquals(true, result);
    }

    /**
     * Method to test the isEngModeToggleKind
     */
    @Test
    public void test_isEngModeToggleKind_false() throws Exception {
        boolean result = mEngModePropertyKindType
                .isEngModeToggleKind(EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_APPINFO);
        Assert.assertEquals(false, result);
    }

    /**
     * Method to test the isEngModePropertyKind
     */
    @Test
    public void test_isEngModePropertyKind_true() throws Exception {
        boolean result = mEngModePropertyKindType
                .isEngModePropertyKind(EngModeServiceInterfaceConstants.EngModeKindId.HW_PART_NUMBER);
        Assert.assertEquals(true, result);
    }

    /**
     * Method to test the isEngModePropertyKind
     */
    @Test
    public void test_isEngModePropertyKind_false() throws Exception {
        boolean result = mEngModePropertyKindType
                .isEngModePropertyKind(EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_APPINFO);
        Assert.assertEquals(false, result);
    }
}
