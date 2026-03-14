/**
 * @file JapaneseContactListComparatorTest.java
 * @brief This class is used sort japanese contacts in APAC market.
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
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.text.RuleBasedCollator;


/**
 * @brief Class used to test JapaneseContactListComparator
 */
@RunWith(PowerMockRunner.class)
public class JapaneseContactListComparatorTest {
    /**
     * Instance of RuleBasedCollator
     */
    @Mock
    RuleBasedCollator mGojuonOrderCollator;
    /**
     * Instance of JapaneseContactListComparator
     */
    @InjectMocks
    JapaneseContactListComparator mJapaneseContactListComparator;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception{
        mJapaneseContactListComparator =  new JapaneseContactListComparator();
        Field fieldMarketType = JapaneseContactListComparator.class.getDeclaredField("mGojuonOrderCollator");
        fieldMarketType.setAccessible(true);
        fieldMarketType.set(mJapaneseContactListComparator, mGojuonOrderCollator);

    }

    /**
     * @brief Test case of compare to compare two contacts.
     */
    @Test
    public void test_compare() throws Exception {
        ContactEntry entryOne = new ContactEntry();
        ContactName cnOne = new ContactName();
        cnOne.setDisplayName("ンんヲ");
        entryOne.setContactName( cnOne);
        ContactEntry entryTwo = new ContactEntry();
        ContactName cnTwo = new ContactName();
        cnTwo.setDisplayName("ンんヲ");
        entryTwo.setContactName(cnTwo);
        int result = mJapaneseContactListComparator.compare(entryOne, entryTwo);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test case of compare to compare two  contacts with first empty PhoneticDisplayName.
     */
    @Test
    public void test_compare_withFirstEmptyPDName() throws Exception {
        ContactEntry entryOne = new ContactEntry();
        ContactName cnOne = new ContactName();
       // cnOne.setDisplayName("ンんヲ");
        entryOne.setContactName( cnOne);
        ContactEntry entryTwo = new ContactEntry();
        ContactName cnTwo = new ContactName();
        cnTwo.setPhoneticDisplayName("ンんヲ");
        entryTwo.setContactName(cnTwo);
        int result = mJapaneseContactListComparator.compare(entryOne, entryTwo);
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Test case of compare to compare two contacts with second empty PhoneticDisplayName.
     */
    @Test
    public void test_compare_withSecondEmptyPDName() throws Exception {
        ContactEntry entryOne = new ContactEntry();
        ContactName cnOne = new ContactName();
        cnOne.setPhoneticDisplayName("ンんヲ");
        entryOne.setContactName( cnOne);
        ContactEntry entryTwo = new ContactEntry();
        ContactName cnTwo = new ContactName();
        entryTwo.setContactName(cnTwo);
        int result = mJapaneseContactListComparator.compare(entryOne, entryTwo);
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Test case of compare to compare two contacts with first and second empty PhoneticDisplayName.
     */
    @Test
    public void test_compare_withFirstSecondEmptyPDName() throws Exception {
        ContactEntry entryOne = new ContactEntry();
        ContactName cnOne = new ContactName();
        cnOne.setDisplayName("ンんヲ");
        entryOne.setContactName( cnOne);
        ContactEntry entryTwo = new ContactEntry();
        ContactName cnTwo = new ContactName();
        cnTwo.setDisplayName("ンんヲ");
        entryTwo.setContactName(cnTwo);
        int result = mJapaneseContactListComparator.compare(entryOne, entryTwo);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test case of compare to compare two  contacts with second SecondaryName null.
     */
    @Test
    public void test_compare_withSecondEmptySecondaryName() throws Exception {
        ContactEntry entryOne = new ContactEntry();
        ContactName cnOne = new ContactName();
        entryOne.setContactName( cnOne);
        ContactEntry entryTwo = new ContactEntry();
        ContactName cnTwo = new ContactName();
        cnTwo.setSecondaryName("ンんヲ");
        entryTwo.setContactName(cnTwo);
        int result = mJapaneseContactListComparator.compare(entryOne, entryTwo);
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Test case of compare to compare two  contacts with first SecondaryName null.
     */
    @Test
    public void test_compare_withFirstEmptySecondaryName() throws Exception {
        ContactEntry entryOne = new ContactEntry();
        ContactName cnOne = new ContactName();
        cnOne.setSecondaryName("ンんヲ");
        entryOne.setContactName( cnOne);
        ContactEntry entryTwo = new ContactEntry();
        ContactName cnTwo = new ContactName();
        entryTwo.setContactName(cnTwo);
        int result = mJapaneseContactListComparator.compare(entryOne, entryTwo);
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Test case of compare to compare two contacts with first and second SecondaryName empty.
     */
    @Test
    public void test_compare_withFirstSecondEmptySecondaryName() throws Exception {
        ContactEntry entryOne = new ContactEntry();
        ContactName cnOne = new ContactName();
        cnOne.setDisplayName("ンんヲ");
        entryOne.setContactName(cnOne);
        ContactEntry entryTwo = new ContactEntry();
        ContactName cnTwo = new ContactName();
        cnTwo.setDisplayName("ンんヲ");
        entryTwo.setContactName(cnTwo);
        int result = mJapaneseContactListComparator.compare(entryOne, entryTwo);
        Assert.assertEquals(0, result);
    }


    /**
     * @brief Test case of compare to compare two contacts with first and second SecondaryName not empty.
     */
    @Test
    public void test_compare_withFirstSecondNotEmptySecondaryName() throws Exception {
        ContactEntry entryOne = new ContactEntry();
        ContactName cnOne = new ContactName();
        cnOne.setSecondaryName("ンんヲ");
        entryOne.setContactName( cnOne);
        ContactEntry entryTwo = new ContactEntry();
        ContactName cnTwo = new ContactName();
        cnTwo.setSecondaryName("ンんヲ");
        entryTwo.setContactName(cnTwo);
        int result = mJapaneseContactListComparator.compare(entryOne, entryTwo);
        Assert.assertEquals(0, result);
    }


    /**
     * @brief Test case of compare to compare two contacts with first and second PhoneticDisplayName not empty.
     */
    @Test
    public void test_compare_withFirstSecondNotEmptyPhoneticDisplayName() throws Exception {
        ContactEntry entryOne = new ContactEntry();
        ContactName cnOne = new ContactName();
        cnOne.setPhoneticDisplayName("ンんヲ");
        entryOne.setContactName( cnOne);
        ContactEntry entryTwo = new ContactEntry();
        ContactName cnTwo = new ContactName();
        cnTwo.setPhoneticDisplayName("ンんヲ");
        entryTwo.setContactName(cnTwo);
        int result = mJapaneseContactListComparator.compare(entryOne, entryTwo);
        Assert.assertEquals(0, result);
    }

}

