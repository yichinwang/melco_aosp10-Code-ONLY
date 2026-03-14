/**
 * @file KoreanContactListComparatorTest.java
 * @brief This class is used sort korean contacts in APAC market.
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
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Class used to test KoreanContactListComparator
 */
@RunWith(PowerMockRunner.class)
public class KoreanContactListComparatorTest {

    /**
     * Instance of KoreanContactListComparator
     */
    KoreanContactListComparator mKoreanContactListComparator;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception{
        mKoreanContactListComparator = new KoreanContactListComparator();
    }

    /**
     * @brief Test case of compare to compare two  contacts.
     */
    @Test
    public void test_compare() throws Exception {
        ContactEntry entryOne = new ContactEntry();
        ContactName cnOne = new ContactName();
        cnOne.setSecondaryName("ンんヲ");
        entryOne.setContactName( cnOne);
        ContactEntry entryTwo = new ContactEntry();
        ContactName cnTwo = new ContactName();
        cnTwo.setSecondaryName("ンんヲ");
        entryTwo.setContactName(cnTwo);
        int result = mKoreanContactListComparator.compare(entryOne, entryTwo);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test case of compare to compare two contacts with first SecondaryName empty.
     */
    @Test
    public void test_compare_withFirstSecondaryNameEmpty() throws Exception {
        ContactEntry entryOne = new ContactEntry();
        ContactName cnOne = new ContactName();
        cnOne.setSecondaryName("");
        entryOne.setContactName(cnOne);
        ContactEntry entryTwo = new ContactEntry();
        ContactName cnTwo = new ContactName();
        cnTwo.setSecondaryName("ンんヲ");
        entryTwo.setContactName(cnTwo);
        int result = mKoreanContactListComparator.compare(entryOne, entryTwo);
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Test case of compare to compare two contacts with second SecondaryName empty.
     */
    @Test
    public void test_compare_withSecondSecondaryNameEmpty() throws Exception {
        ContactEntry entryOne = new ContactEntry();
        ContactName cnOne = new ContactName();
        cnOne.setSecondaryName("ンんヲ");
        entryOne.setContactName(cnOne);
        ContactEntry entryTwo = new ContactEntry();
        ContactName cnTwo = new ContactName();
        cnTwo.setSecondaryName("");
        entryTwo.setContactName(cnTwo);
        int result = mKoreanContactListComparator.compare(entryOne, entryTwo);
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Test case of compare to compare two contacts SecondaryName empty.
     */
    @Test
    public void test_compare_withBothSecondaryNameEmpty() throws Exception {
        ContactEntry entryOne = new ContactEntry();
        ContactName cnOne = new ContactName();
        cnOne.setSecondaryName("");
        cnOne.setDisplayName("ンんヲ");
        entryOne.setContactName(cnOne);
        ContactEntry entryTwo = new ContactEntry();
        ContactName cnTwo = new ContactName();
        cnTwo.setSecondaryName("");
        cnTwo.setDisplayName("ンんヲ");
        entryTwo.setContactName(cnTwo);
        int result = mKoreanContactListComparator.compare(entryOne, entryTwo);
        Assert.assertEquals(0, result);
    }


}

