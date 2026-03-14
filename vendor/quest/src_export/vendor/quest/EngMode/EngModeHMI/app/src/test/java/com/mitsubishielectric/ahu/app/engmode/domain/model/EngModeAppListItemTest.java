package com.mitsubishielectric.ahu.app.engmode.domain.model;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

/**
 * @brief Test for EngModeListItem class.
 */
@RunWith(PowerMockRunner.class)
public class EngModeAppListItemTest {

    /**
     * Variable to hold engmodeListitems.
     */
    EngModeAppListItem mEngModeAppListItem;

    /**
     * Variable to hold property name.
     */
    @Mock
    private String mPropertyName;

    /**
     * Variable to hold property value.
     */
    @Mock
    private String mPropertyValue;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        mPropertyName= "engmode";
        mPropertyValue = "0";
        mEngModeAppListItem = new EngModeAppListItem(mPropertyName, mPropertyValue);
        MockitoAnnotations.initMocks(EngModeAppListItem.class);
    }

    /**
     * @brief Test case to check EngModeAppListItem  method
     */
    @Test
    public void test_EngModeAppListItem() {
        EngModeAppListItem engModeAppListItem = new EngModeAppListItem();

    }

    /**
     * @brief Test case to check getPropertyName method
     */
    @Test
    public void test_getPropertyName() {
        String expectedResult = mEngModeAppListItem.getPropertyName();
        assertEquals(expectedResult, mPropertyName);
        mEngModeAppListItem.getPropertyName();
    }

    /**
     * @brief Test case to check setPropertyName method
     */
    @Test
    public void test_setPropertyName() {
        mEngModeAppListItem.setPropertyName(mPropertyName);
        assertEquals(mPropertyName, mEngModeAppListItem.getPropertyName());
    }

    /**
     * @brief Test case to check getPropertyValue method
     */
    @Test
    public void test_getPropertyValue() {
        String expectedResult = mEngModeAppListItem.getPropertyValue();
        assertEquals(expectedResult, mPropertyValue);
    }

    /**
     * @brief Test case to check setPropertyValue method
     */
    @Test
    public void test_setPropertyValue() {
        mEngModeAppListItem.setPropertyValue(mPropertyValue);
        assertEquals(mPropertyValue, mEngModeAppListItem.getPropertyValue());
    }


}
