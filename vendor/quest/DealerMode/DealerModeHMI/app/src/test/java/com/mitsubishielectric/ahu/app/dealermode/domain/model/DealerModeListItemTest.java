package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Test for DealerModeListItem class.
 */
@RunWith(PowerMockRunner.class)
public class DealerModeListItemTest {

    /**
     * Constants to denote DATA VALUE ZERO.
     */
    public static final int DATA_VALUE_ZERO = 0;

    DealerModeListItem dealerModeListItem = new DealerModeListItem(DATA_VALUE_ZERO,DATA_VALUE_ZERO,"propertyName","propertyValue");

    DealerModeListItem mDealerModeListItem = new DealerModeListItem();

    DealerModeListItem ListItem = new DealerModeListItem(DATA_VALUE_ZERO,DATA_VALUE_ZERO,"propertyValue",DATA_VALUE_ZERO);

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to test getPropertyId.
     */
    @Test
    public void test_getPropertyId() throws Exception {
        int result = dealerModeListItem.getPropertyId();
        Assert.assertEquals(DATA_VALUE_ZERO, result);
    }

    /**
     * Method to test setPropertyId.
     */
    @Test
    public void test_setPropertyId() throws Exception {
        dealerModeListItem.setPropertyId(DATA_VALUE_ZERO);
    }

    /**
     * Method to test getPropertyValue.
     */
    @Test
    public void test_getPropertyValue() throws Exception {
        String result = dealerModeListItem.getPropertyValue();
        Assert.assertEquals("propertyValue", result);
    }

    /**
     * Method to test setPropertyValue.
     */
    @Test
    public void test_setPropertyValue() throws Exception {
        dealerModeListItem.setPropertyValue("propertyValue");
    }

    /**
     * Method to test getPropertyUnitId
     */
    @Test
    public void test_getPropertyUnitId(){
        int result = dealerModeListItem.getPropertyUnitId();
        Assert.assertEquals(DATA_VALUE_ZERO, result);
    }

    /**
     * Method to test setPropertyUnitId
     */
    @Test
    public void test_setPropertyUnitId() throws Exception{
        dealerModeListItem.setPropertyUnitId(DATA_VALUE_ZERO);
    }

    /**
     * Method to test getPropertyType.
     */
    @Test
    public void test_getPropertyType(){
        int result = dealerModeListItem.getPropertyType();
        Assert.assertEquals(DATA_VALUE_ZERO, result);
    }

    /**
     * Method to test setPropertyType.
     */
    @Test
    public void test_setPropertyType() throws Exception{
        dealerModeListItem.setPropertyType(DATA_VALUE_ZERO);
    }

    /**
     * Method to test getPropertyName.
     */
    @Test
    public void test_getPropertyName() {
        mDealerModeListItem.getPropertyName();
    }

    /**
     * Method to test setPropertyName.
     */
    @Test
    public void test_setPropertyName() {
        dealerModeListItem.setPropertyName("PropertyName");
    }
}
