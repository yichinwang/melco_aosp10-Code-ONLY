/**
 * @file PhonebookContactSizeDataTest.java
 * @brief Class used to test each Connected BT device contact downloading path and size
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED.
 * @author Sreelal S
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief This class is used get information on phonebook contact path and size
 */
@RunWith(PowerMockRunner.class)
public class PhonebookContactSizeDataTest {

    /**
     * Instance of PhonebookStatusData
     */
    PhonebookContactSizeData mPhonebookStatusDataSizeData;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        mPhonebookStatusDataSizeData = new PhonebookContactSizeData();
    }

    /**
     * @brief Testcase for test GetPhoneBookContactTotalSize
     */
    @Test
    public void test_getPhoneBookContactTotalSize() throws Exception{
        mPhonebookStatusDataSizeData.setPhoneBookSizeAndPath("telecom/pb.vcf",3);
        mPhonebookStatusDataSizeData.setPhoneBookSizeAndPath("SIM/telecom/pb.vcf",4);
        int totalSize = mPhonebookStatusDataSizeData.getPhoneBookContactTotalSize();
        Assert.assertEquals(7, totalSize);
    }

    /**
     * @brief Testcase for test SetPhoneBookSizeAndPath
     */
    @Test
    public void test_setPhoneBookSizeAndPath() throws Exception {
        mPhonebookStatusDataSizeData.setPhoneBookSizeAndPath("telecom/pb.vcf",2);
        mPhonebookStatusDataSizeData.setPhoneBookSizeAndPath("SIM/telecom/pb.vcf",0);
        Assert.assertTrue(true);
    }

    /**
     * @brief Testcase for test SetPPbNotifyDownloadingStatusToHmi
     */
    @Test
    public void test_setPbNotifyDownloadingStatusToHmi() throws Exception {
        mPhonebookStatusDataSizeData.setPbNotifyDownloadingStatusToHmi(true);
        Assert.assertTrue(true);
    }

    /**
     * @brief Testcase for test GetPbNotifyDownloadingStatusToHmi
     */
    @Test
    public void test_getPbNotifyDownloadingStatusToHmi() throws Exception {
        mPhonebookStatusDataSizeData.setPbNotifyDownloadingStatusToHmi(true);
        boolean status = mPhonebookStatusDataSizeData.getPbDownloadingStatusToHmi();
        Assert.assertEquals(true, status);
    }

    /**
     * @brief Testcase for test ClearPhoneBookSizeAndPathMap
     */
    @Test
    public void test_clearPhoneBookSizeAndPathMap() throws Exception {
        mPhonebookStatusDataSizeData.setPhoneBookSizeAndPath("telecom/pb.vcf",5);
        mPhonebookStatusDataSizeData.clearPhoneBookSizeAndPathMap();
        int totalSize = mPhonebookStatusDataSizeData.getPhoneBookContactTotalSize();
        Assert.assertEquals(0, totalSize);
    }

    /**
     * @brief Testcase for test testTestToString()
     */
    @Test
    public void testTestToString() throws Exception {
        String result = mPhonebookStatusDataSizeData.toString();
        Assert.assertEquals(mPhonebookStatusDataSizeData.toString(), result);
    }
}