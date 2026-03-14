/**
 * @file        MtpServiceConstantsTest.java
 * @brief       This file contains the Junit test cases for MtpServiceConstantsTest.java class.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Afzal
 */

package com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants;

import org.junit.Assert;
import org.junit.Test;

/**
 * @brief Class contains the JUnit test cases for MtpServiceConstants class.
 * All the test cases for methods in the MtpServiceConstants is included in this class.
 */
public class MtpServiceConstantsTest {
    /**
     * @brief Testcase for GetSearchBuffer method
     */
    @Test
    public void testGetSearchBuffer() throws Exception {
        String[] result = MtpServiceConstants.getSearchBuffer();
        Assert.assertArrayEquals(new String[]{"replaceMeWithExpectedResult"}, result);
    }
}