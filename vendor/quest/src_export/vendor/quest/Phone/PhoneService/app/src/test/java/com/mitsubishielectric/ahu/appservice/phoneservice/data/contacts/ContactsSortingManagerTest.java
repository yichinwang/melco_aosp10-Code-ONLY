/**
 * @file ContactsSortingManagerTest.java
 * @brief This class is used sort contacts depends on market area and country code.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED
 * @author Midhun Mohan N
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.EmergencyConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.Arrays;

import static org.mockito.Mockito.*;

/**
 * @brief Class used to test ApacMarketArea
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class ContactsSortingManagerTest {

    /**
     * Instance of ContactsSortingManager
     */
    private ContactsSortingManager mContactsSortingManager;
    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;
    /**
     * Instance of IMarketTypeSorting
     */
    @Mock
    IMarketTypeSorting mMarketTypeSorting;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception{
        mContactsSortingManager = ContactsSortingManager.getInstance();
        Field fieldMarketType = ContactsSortingManager.class.getDeclaredField("mMarketTypeSorting");
        fieldMarketType.setAccessible(true);
        fieldMarketType.set(mContactsSortingManager,mMarketTypeSorting);
    }

    /**
     * @brief test case to run getInstance method
     */
    @Test
    public void test_getInstance() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID)).thenReturn(mLoggerInstance);
        ContactsSortingManager result = ContactsSortingManager.getInstance();
        Assert.assertEquals(ContactsSortingManager.getInstance(), result);
    }

    /**
     * @brief test case to run init method
     */
    @Test
    public void test_init() throws Exception {
        mContactsSortingManager.init(PhoneServiceConstants.MARKET_TYPE_APAC, EmergencyConstants.COUNTRY_CODE_SOUTH_KOREA);
    }

    /**
     * @brief test case to run sortContactList method
     */
    @Test
    public void test_sortContactList() throws Exception {
        mContactsSortingManager.sortContactList(Arrays.<ContactEntry>asList(new ContactEntry()));
    }

    /**
     * @brief test case to run sortContactNumbersByType method
     */
    @Test
    public void test_sortContactNumbersByType() throws Exception {
        mContactsSortingManager.sortContactNumbersByType(Arrays.<ContactEntry>asList(new ContactEntry()));
    }

    /**
     * @brief test case to run sortContactNumbersByType method
     */
    @Test
    public void testSortContactNumbersByTypeEntry() throws Exception {
        mContactsSortingManager.sortContactNumbersByType(new ContactEntry());
    }

}
