/**
 * @file PhonebookStatusDataTest.java
 * @brief This class is used get information on phonebook download/data statuses
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED
 * @author Midhun Mohan
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief This class is used get information on phonebook download/data statuses
 */
@RunWith(PowerMockRunner.class)
public class PhonebookStatusDataTest {
    /**
     * Instance of PhonebookStatusData
     */
    PhonebookStatusData mPhonebookStatusData;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        mPhonebookStatusData = new PhonebookStatusData();
    }

    /**
     * @brief Test method to run getDownloadState
     */
    @Test
    public void test_getDownloadState() throws Exception {
        mPhonebookStatusData.setDownloadState(0);
        int result = mPhonebookStatusData.getDownloadState();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method to run setDownloadState
     */
    @Test
    public void test_setDownloadState() throws Exception {
        mPhonebookStatusData.setDownloadState(0);
    }

    /**
     * @brief Test method to run isNotifiedPbapStatusChanged.
     */
    @Test
    public void test_isNotifiedPbapStatusChanged() throws Exception {
        mPhonebookStatusData.setNotifiedPbapStatusChanged(true);
        boolean result = mPhonebookStatusData.isNotifiedPbapStatusChanged();
        Assert.assertTrue(result);
    }

    /**
     * @brief Test method to run toString.
     */
    @Test
    public void test_toString() throws Exception {
        String result = mPhonebookStatusData.toString();
        Assert.assertEquals(mPhonebookStatusData.toString(), result);
    }

}

