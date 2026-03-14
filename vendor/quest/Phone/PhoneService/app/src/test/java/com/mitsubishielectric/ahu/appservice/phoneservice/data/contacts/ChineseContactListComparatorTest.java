/**
 * @file ChineseContactListComparatorTest.java
 * @brief This class is used sort chinese contacts in APAC market.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED
 * @author Midhun Mohan N
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactName;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.powermock.modules.junit4.PowerMockRunner;


/**
 * @brief Class used to test CallStateManager
 */
@RunWith(PowerMockRunner.class)
public class ChineseContactListComparatorTest {

    /**
     * Instance of ChineseContactListComparator
     */
    @InjectMocks
    ChineseContactListComparator mChineseContactListComparator;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        mChineseContactListComparator = new ChineseContactListComparator();
    }

    /**
     * @brief Test case of compare to comapre two contacts with same order
     */
    @Test
    public void test_compare_withSameNames() throws Exception {
        ContactEntry entryOne = new ContactEntry();
        ContactName cnOne = new ContactName();
        cnOne.setDisplayName("ABC");
        entryOne.setContactName( cnOne);
        ContactEntry entryTwo = new ContactEntry();
        ContactName cnTwo = new ContactName();
        cnTwo.setDisplayName("ABC");
        entryTwo.setContactName(cnTwo);
        int result = mChineseContactListComparator.compare(entryOne, entryTwo);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test case of compare to comapre contacts in different contact name  order one
     */
   @Test
   public void test_compare_withDifferentNames() throws Exception {
       ContactEntry entryOne = new ContactEntry();
       ContactName cnOne = new ContactName();
       cnOne.setDisplayName("ABC");
       entryOne.setContactName( cnOne);
       ContactEntry entryTwo = new ContactEntry();
       ContactName cnTwo = new ContactName();
       cnTwo.setDisplayName("CBA");
       entryTwo.setContactName(cnTwo);
       int result = mChineseContactListComparator.compare(entryOne, entryTwo);
       Assert.assertEquals(-2, result);
   }


    /**
     * @brief Test case of compare to compare contacts in different contact name order two
     */
    @Test
    public void test_compare_withDifferentNamesTwo() throws Exception {
        ContactEntry entryOne = new ContactEntry();
        ContactName cnOne = new ContactName();
        cnOne.setDisplayName("CBA");
        entryOne.setContactName( cnOne);
        ContactEntry entryTwo = new ContactEntry();
        ContactName cnTwo = new ContactName();
        cnTwo.setDisplayName("ABC");
        entryTwo.setContactName(cnTwo);
        int result = mChineseContactListComparator.compare(entryOne, entryTwo);
        Assert.assertEquals(2, result);
    }

    /**
     * @brief Test case of compare to compare two contacts same PinyinName
     */
    @Test
    public void test_compare_withDSamePinyName() throws Exception {
        ContactEntry entryOne = new ContactEntry();
        ContactName cnOne = new ContactName();
        cnOne.setPinyinName("ABC");
        cnOne.setSecondaryName("SecondaryNameOne");
        entryOne.setContactName( cnOne);
        ContactEntry entryTwo = new ContactEntry();
        ContactName cnTwo = new ContactName();
        cnTwo.setPinyinName("ABC");
        cnTwo.setSecondaryName("SecondaryNameTwo");
        entryTwo.setContactName(cnTwo);
        int result = mChineseContactListComparator.compare(entryOne, entryTwo);
        Assert.assertEquals(-5, result);
    }


    /**
     * @brief Test case of compare to compare two contacts same PinyinName and nulll secondary name
     */
    @Test
    public void test_compare_withSamePinyNameSecondaryNameNull() throws Exception {
        ContactEntry entryOne = new ContactEntry();
        ContactName cnOne = new ContactName();
        cnOne.setPinyinName("ABC");
        entryOne.setContactName( cnOne);
        ContactEntry entryTwo = new ContactEntry();
        ContactName cnTwo = new ContactName();
        cnTwo.setPinyinName("ABC");
        entryTwo.setContactName(cnTwo);
        int result = mChineseContactListComparator.compare(entryOne, entryTwo);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test case of compare to compare two contacts with first PinyinName null.
     */
    @Test
    public void test_compare_withFirstPinyNameNull() throws Exception {
        ContactEntry entryOne = new ContactEntry();
        entryOne.setContactName(new ContactName());
        ContactEntry entryTwo = new ContactEntry();
        ContactName cnTwo = new ContactName();
        cnTwo.setPinyinName("ABC");
        entryTwo.setContactName(cnTwo);
        int result = mChineseContactListComparator.compare(entryOne, entryTwo);
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Test case of compare to compare two contacts with second PinyinName null.
     */
    @Test
    public void test_compare_withSecondPinyNameNull() throws Exception {
        ContactEntry entryOne = new ContactEntry();
        ContactName cnOne = new ContactName();
        cnOne.setPinyinName("ABC");
        entryOne.setContactName(cnOne);
        ContactEntry entryTwo = new ContactEntry();
        entryTwo.setContactName(new ContactName());
        int result = mChineseContactListComparator.compare(entryOne, entryTwo);
        Assert.assertEquals(-1, result);
    }

}

