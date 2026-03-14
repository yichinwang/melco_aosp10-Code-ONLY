package com.mitsubishielectric.ahu.app.engmode.domain.model;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Test for EngModeListItem class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({EngModeListItem.class})
public class EngModeListItemTest {

    /**
     * Member variable to hold mEngmodeListItem.
     */
    private EngModeListItem mEngmodeListItem;

    /**
     * Member variable to hold mEngmodeListItem2.
     */
    private EngModeListItem mEngmodeListItem2;

    /**
     * Member variable to hold mEngmodeListItem3.
     */
    private EngModeListItem mEngmodeListItem3;

    /**
     * Member variable to hold the value of Property Id.
     */
    private int mPropertyID;

    /**
     * Member variable to hold the value of Property Name.
     */
    private String mPropertyName;

    /**
     * Member variable to hold the value of Property UnitId.
     */
    private int mPropertyUnitId;

    /**
     * Member variable to hold the value of Property value.
     */
    private String mPropertyValue;

    /**
     * Variable to hold property optionlist.
     */
    private int[] mPropertyOptionList;

    /**
     * Member variable to hold the value of Property Type.
     */
    private int mPropertyType;

    /**
     * Variable to enable or disable radio button status.
     */
    private int mPropertyStatus;

    /**
     * Method to be called before a test case
     *
     * @throws Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mEngmodeListItem = new EngModeListItem(0, 0, null, null);
        mPropertyID = 1;
        mPropertyType = 0;
        mPropertyName = "engmode";
        mPropertyUnitId = 0;
        mPropertyValue = "0";
        mPropertyOptionList = new int[]{EngModeHmiConstants.UsbDeviceController.MEDIAHUB_UDC,
                EngModeHmiConstants.UsbDeviceController.BUILT_IN_UDC};
        mEngmodeListItem = new EngModeListItem(mPropertyID, mPropertyType, mPropertyName, mPropertyValue);
        mEngmodeListItem3 = new EngModeListItem(mPropertyID, mPropertyType, mPropertyValue, mPropertyUnitId);
        mEngmodeListItem2 = new EngModeListItem(mPropertyID, mPropertyType, mPropertyOptionList, mPropertyStatus);
    }

    /**
     * @brief Test case to check getPropertyUnitId method
     */
    @Test
    public void test_getPropertyUnitId() {
        int expectedResult = mEngmodeListItem.getPropertyUnitId();
        assertEquals(expectedResult, mPropertyUnitId);
    }

    /**
     * @brief Test case to check setPropertyUnitId method
     */
    @Test
    public void test_setPropertyUnitId() {
        mEngmodeListItem.setPropertyUnitId(mPropertyUnitId);
        assertEquals(mPropertyUnitId, mEngmodeListItem.getPropertyUnitId());
    }

    /**
     * @brief Test case to check getPropertyType method
     */
    @Test
    public void test_getPropertyType() {
        int expectedResult = mEngmodeListItem.getPropertyType();
        assertEquals(0, mPropertyType);
    }

    /**
     * @brief Test case to check setPropertyType method
     */
    @Test
    public void test_setPropertyType() {
        mEngmodeListItem.setPropertyType(mPropertyType);
        assertEquals(mPropertyType, mEngmodeListItem.getPropertyType());
    }

    /**
     * @brief Test case to check getPropertyValue method
     */
    @Test
    public void test_getPropertyValue() {
        String expectedResult = mEngmodeListItem.getPropertyValue();
        assertEquals("0", mPropertyValue);
    }

    /**
     * @brief Test case to check setPropertyValue method
     */
    @Test
    public void test_setPropertyValue() {
        mEngmodeListItem.setPropertyValue(mPropertyValue);
        assertEquals("0", mEngmodeListItem.getPropertyValue());
    }

    /**
     * @brief Test case to check getPropertyId method
     */
    @Test
    public void test_getPropertyId() {
        int expectedResult = mEngmodeListItem.getPropertyId();
        assertEquals(1, mPropertyID);
    }

    /**
     * @brief Test case to check setPropertyId method
     */
    @Test
    public void test_setPropertyId() {
        mEngmodeListItem.setPropertyId(mPropertyID);
        assertEquals(1, mEngmodeListItem.getPropertyId());
    }

    /**
     * @brief Test case to check getPropertyName method
     */
    @Test
    public void test_getPropertyName() {
        String expectedResult = mEngmodeListItem.getPropertyName();
        assertEquals(mPropertyName, expectedResult);
    }

    /**
     * @brief Test case to check setPropertyName method
     */
    @Test
    public void test_setPropertyName() {
        mEngmodeListItem.setPropertyName(mPropertyName);
        assertEquals("engmode", mEngmodeListItem.getPropertyName());
    }

    /**
     * @brief Test case to check getPropertyOptionList method
     */
    @Test
    public void test_getPropertyOptionList() throws Exception {
        mEngmodeListItem.setPropertyOptionList(new int[]{0});
        int[] result = mEngmodeListItem.getPropertyOptionList();
        Assert.assertArrayEquals(new int[]{0}, result);
    }

    /**
     * @brief Test case to check setPropertyOptionList method
     */
    @Test
    public void test_setPropertyOptionList() throws Exception {
        mEngmodeListItem.setPropertyOptionList(new int[]{0});
    }

    /**
     * @brief Test case to check getPropertyStatus method
     */
    @Test
    public void test_getPropertyStatus() throws Exception {
        int result = mEngmodeListItem.getPropertyStatus();
        Assert.assertEquals(result, mEngmodeListItem.getPropertyStatus());
    }

    /**
     * @brief Test case to check setPropertyStatus method
     */
    @Test
    public void test_setPropertyStatus() throws Exception {
        mEngmodeListItem.setPropertyStatus(mPropertyStatus);
        assertEquals(mPropertyStatus, mEngmodeListItem.getPropertyStatus());
    }


}