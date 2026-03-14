/**
 * @file ApacMarketAreaTest.java
 * @brief This class is used sort contacts of ApacMarket region.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED
 * @author Midhun Mohan N
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.EmergencyConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Arrays;


/**
 * @brief Class used to test ApacMarketArea
 */
@RunWith(PowerMockRunner.class)
public class ApacMarketAreaTest {

    /**
     * Instance of ApacMarketArea
     */
    private ApacMarketArea mApacMarketArea;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        mApacMarketArea =  new ApacMarketArea(EmergencyConstants.COUNTRY_CODE_JAPAN);
    }


    /**
     * @brief test case to run sort contact entries for Apac market japan
     */
    @Test
    public void test_sort_japan() throws Exception {
        mApacMarketArea.sort(Arrays.<ContactEntry>asList(new ContactEntry()));
    }

    /**
     * @brief test case to run sort contact entries for Apac market china
     */
    @Test
    public void test_sort_china() throws Exception {
        mApacMarketArea =  new ApacMarketArea(EmergencyConstants.COUNTRY_CODE_CHINA_MAINLAND);
        mApacMarketArea.sort(Arrays.<ContactEntry>asList(new ContactEntry()));
    }

    /**
     * @brief test case to run sort contact entries for Apac market south Korea
     */
    @Test
    public void test_sort_southKorea() throws Exception {
        mApacMarketArea =  new ApacMarketArea(EmergencyConstants.COUNTRY_CODE_SOUTH_KOREA);
        mApacMarketArea.sort(Arrays.<ContactEntry>asList(new ContactEntry()));
    }

    /**
     * @brief test case to run sort contact entries for default Apac market
     */
    @Test
    public void test_sort_southDefault() throws Exception {
        mApacMarketArea =  new ApacMarketArea(0);
        mApacMarketArea.sort(Arrays.<ContactEntry>asList(new ContactEntry()));
    }
}

