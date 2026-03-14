/**
 * @file      PhoneNumberRuleUtilitiesTest.java
 * @brief     Test class for PhoneNumberRuleUtilities class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Prabeesh P
 */
package com.mitsubishielectric.ahu.app.phone.common;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
public class PhoneNumberRuleUtilitiesTest {
    /**
     * Instance of LogUtility class.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of PhoneNumberRuleUtilitiesTest class.
     */
    @InjectMocks
    PhoneNumberRuleUtilities mPhoneNumberRuleUtilities;

    /**
     * @brief method used to set all object
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Test function used to  test GetChinaNumberFormatDialpad
     */
    @Test
    public void test_getChinaNumberFormatDialpad() throws Exception {
        String result = mPhoneNumberRuleUtilities.getChinaNumberFormatDialpad("ChinaNumberFormatDialpad", true);
        Assert.assertEquals("ChinaNumberFormatDialpad", result);
    }

    /**
     * @brief Test function used to  test GetChinaNumberFormatDialpad
     */
    @Test
    public void test_getChinaNumberFormatDialpadEqualThree() throws Exception {
        String result = mPhoneNumberRuleUtilities.getChinaNumberFormatDialpad("400", true);
        Assert.assertEquals("400", result);
    }

    /**
     * @brief Test function used to  test GetChinaNumberFormatDialpad
     */
    @Test
    public void test_getChinaNumberFormatDialpadLessThanSeven() throws Exception {
        String result = mPhoneNumberRuleUtilities.getChinaNumberFormatDialpad("40040", true);
        Assert.assertEquals("400-40", result);
    }

    /**
     * @brief Test function used to  test GetChinaNumberFormatDialpad
     */
    @Test
    public void test_getChinaNumberFormatDialpadOneGreatSeven() throws Exception {
        String result = mPhoneNumberRuleUtilities.getChinaNumberFormatDialpad("12345678", true);
        Assert.assertEquals("123-4567-8", result);
    }

    /**
     * @brief Test function used to  test GetChinaNumberFormatDialpad
     */
    @Test
    public void test_getChinaNumberFormatDialpadOneLessSeven() throws Exception {
        String result = mPhoneNumberRuleUtilities.getChinaNumberFormatDialpad("123456", true);
        Assert.assertEquals("123-456", result);
    }

    /**
     * @brief Test function used to  test GetChinaNumberFormatDialpad
     */
    @Test
    public void test_getChinaNumberFormatDialpadOne() throws Exception {
        String result = mPhoneNumberRuleUtilities.getChinaNumberFormatDialpad("1", true);
        Assert.assertEquals("1", result);
    }

    /**
     * @brief Test function used to  test GetChinaNumberFormatDialpad
     */
    @Test
    public void test_getChinaNumberFormatDialpadZeroOne() throws Exception {
        String result = mPhoneNumberRuleUtilities.getChinaNumberFormatDialpad("0123", true);
        Assert.assertEquals("012-3", result);
    }
    /**

     * @brief Test function used to  test GetChinaNumberFormatDialpad
     */
    @Test
    public void test_getChinaNumberFormatDialpadZeroThree() throws Exception {
        String result = mPhoneNumberRuleUtilities.getChinaNumberFormatDialpad("03456", true);
        Assert.assertEquals("0345-6", result);
    }

    /**
     * @brief Test function used to  test GetChinaNumberFormatDialpad
     */
    @Test
    public void test_getChinaNumberFormatDialpadZeroFive() throws Exception {
        String result = mPhoneNumberRuleUtilities.getChinaNumberFormatDialpad("05678", true);
        Assert.assertEquals("0567-8", result);
    }

    /**
     * @brief Test function used to  test GetChinaNumberFormatDialpad
     */
    @Test
    public void test_getChinaNumberFormatDialpadZeroNine() throws Exception {
        String result = mPhoneNumberRuleUtilities.getChinaNumberFormatDialpad("09123", true);
        Assert.assertEquals("0912-3", result);
    }

    /**
     * @brief Test function used to  test GetChinaNumberFormatDialpad
     */
    @Test
    public void test_getChinaNumberFormatDialpadPlusEightSixFourZeroZero() throws Exception {
        String result = mPhoneNumberRuleUtilities.getChinaNumberFormatDialpad("+864001234567", false);
        Assert.assertEquals("+86-400-123-4567", result);
    }

    /**
     * @brief Test function used to  test GetChinaNumberFormatDialpad
     */
    @Test
    public void test_getChinaNumberFormatDialpadPlusEightSixOne() throws Exception {
        String result = mPhoneNumberRuleUtilities.getChinaNumberFormatDialpad("+861234567890", false);
        Assert.assertEquals("+86-12-34567890", result);
    }

    /**
     * @brief Test function used to  test GetChinaNumberFormatDialpad
     */
    @Test
    public void test_getChinaNumberFormatDialpadThirteen() throws Exception {
        String result = mPhoneNumberRuleUtilities.getChinaNumberFormatDialpad("+868456789012", false);
        Assert.assertEquals("+86-845-6789012", result);
    }

    /**
     * @brief Test function used to  test GetChinaNumberFormatDialpad
     */
    @Test
    public void test_getChinaNumberFormatDialpadPlusEightSixOneFourteen() throws Exception {
        String result = mPhoneNumberRuleUtilities.getChinaNumberFormatDialpad("+8612345678901", false);
        Assert.assertEquals("+86-123-4567-8901", result);
    }

    /**
     * @brief Test function used to  test GetChinaNumberFormatDialpad
     */
    @Test
    public void test_getChinaNumberFormatDialpadDefault() throws Exception {
        String result = mPhoneNumberRuleUtilities.getChinaNumberFormatDialpad("123456789012345", false);
        Assert.assertEquals("123456789012345", result);
    }

    /**
     * @brief Test function used to  test GetChinaNumberFormatDialpad
     */
    @Test
    public void test_getChinaNumberFormatDialpadFourteen() throws Exception {
        String result = mPhoneNumberRuleUtilities.getChinaNumberFormatDialpad("+8684567890123", false);
        Assert.assertEquals("+86-845-67890123", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpad() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("KoreanNumberFormatDialpad");
        Assert.assertEquals("KoreanNumberFormatDialpad", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadEqualsEight() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("21234567");
        Assert.assertEquals("2123-4567", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadLessEight() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("2123");
        Assert.assertEquals("212-3", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartThreeZero() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("000");
        Assert.assertEquals("000", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartTwoZero() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("00");
        Assert.assertEquals("00", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartTwoZeroThirteen() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("0032345678901");
        Assert.assertEquals("00323-4567-8901", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartTwoZeroTwelve() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("003234567890");
        Assert.assertEquals("00323-456-7890", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartTwoZeroGreatEight() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("00323456789");
        Assert.assertEquals("00323-456-789", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartTwoZeroGreatFive() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("003456");
        Assert.assertEquals("00345-6", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartTwoZeroEleven() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("00123456789");
        Assert.assertEquals("001-2345-6789", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartTwoZeroTen() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("0012345678");
        Assert.assertEquals("001-234-5678", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartTwoZeroGreatSix() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("0012345");
        Assert.assertEquals("001-234-5", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartTwoZeroGreatThree() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("00123");
        Assert.assertEquals("001-23", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartZeroTwo() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("02");
        Assert.assertEquals("02", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartZeroTwoEqualsTen() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("0212345678");
        Assert.assertEquals("02-1234-5678", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartZeroTwoLessTenGreatFive() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("0212345");
        Assert.assertEquals("02-123-45", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartZeroTwoEqualsLessSixGreatTwo() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("02123");
        Assert.assertEquals("02-123", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartZero() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("0");
        Assert.assertEquals("0", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartZeroEqualsEleven() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("03123456789");
        Assert.assertEquals("031-2345-6789", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartZeroLessElevenGreatSix() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("0312345");
        Assert.assertEquals("031-234-5", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartZeroLessSevenGreatThree() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("0312");
        Assert.assertEquals("031-2", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartOne() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("1");
        Assert.assertEquals("1", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartOneEqualsTwelve() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("123456789012");
        Assert.assertEquals("1234-5678-9012", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartOneLessTwelveGreatSeven() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("12345678");
        Assert.assertEquals("1234-567-8", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadStartOneLessEightGreatFour() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("12345");
        Assert.assertEquals("1234-5", result);
    }

    /**
     * @brief Test function used to  test GetKoreanNumberFormatDialpad
     */
    @Test
    public void test_getKoreanNumberFormatDialpadDefault() throws Exception {
        String result = mPhoneNumberRuleUtilities.getKoreanNumberFormatDialpad("");
        Assert.assertEquals("", result);
    }

    /**
     * @brief Test function used to  test GetJapanNumberFormatDialpad
     */
    @Test
    public void test_getJapanNumberFormatDialpad() throws Exception {
        String result = mPhoneNumberRuleUtilities.getJapanNumberFormatDialpad("JapanNumberFormatDialpad");
        Assert.assertEquals("JapanNumberFormatDialpad", result);
    }

    /**
     * @brief Test function used to  test GetJapanNumberFormatDialpad
     */
    @Test
    public void test_getJapanNumberFormatDialpadStartsZeroTwoEightZeroLessTenGreatSix() throws Exception {
        String result = mPhoneNumberRuleUtilities.getJapanNumberFormatDialpad("0280123");
        Assert.assertEquals("0280-12-3", result);
    }
    /**
     * @brief Test function used to  test GetJapanNumberFormatDialpad
     */
    @Test
    public void test_getJapanNumberFormatDialpadStartsZeroTwoEightZeroLessSixGreatFour() throws Exception {
        String result = mPhoneNumberRuleUtilities.getJapanNumberFormatDialpad("02801");
        Assert.assertEquals("0280-1", result);
    }

    /**
     * @brief Test function used to  test GetJapanNumberFormatDialpad
     */
    @Test
    public void testGetJapanNumberFormatDialpadStartsZeroNineNineZeroLTenGSeven() throws Exception {
        String result = mPhoneNumberRuleUtilities.getJapanNumberFormatDialpad("09901234");
        Assert.assertEquals("0990-123-4", result);
    }

    /**
     * @brief Test function used to  test GetJapanNumberFormatDialpad
     */
    @Test
    public void test_getJapanNumberFormatDialpadStartsZeroNineNineZeroLSevenGFour() throws Exception {
        String result = mPhoneNumberRuleUtilities.getJapanNumberFormatDialpad("09901");
        Assert.assertEquals("0990-1", result);
    }

    /**
     * @brief Test function used to  test GetJapanNumberFormatDialpad
     */
    @Test
    public void test_getJapanNumberFormatDialpadStartsZeroEightZeroZeroLElevenGSeven() throws Exception {
        String result = mPhoneNumberRuleUtilities.getJapanNumberFormatDialpad("08001234");
        Assert.assertEquals("0800-123-4", result);
    }

    /**
     * @brief Test function used to  test GetJapanNumberFormatDialpad
     */
    @Test
    public void test_getJapanNumberFormatDialpadStartsZeroEightZeroZeroLSevenGFour() throws Exception {
        String result = mPhoneNumberRuleUtilities.getJapanNumberFormatDialpad("08001");
        Assert.assertEquals("0800-1", result);
    }

    /**
     * @brief Test function used to  test GetJapanNumberFormatDialpad
     */
    @Test
    public void test_getJapanNumberFormatDialpadStartsZeroEightZeroLElevenGSeven() throws Exception {
        String result = mPhoneNumberRuleUtilities.getJapanNumberFormatDialpad("08012345");
        Assert.assertEquals("080-1234-5", result);
    }

    /**
     * @brief Test function used to  test GetJapanNumberFormatDialpad
     */
    @Test
    public void test_getJapanNumberFormatDialpadStartsZeroEightZeroLSevenGThree() throws Exception {
        String result = mPhoneNumberRuleUtilities.getJapanNumberFormatDialpad("08012");
        Assert.assertEquals("080-12", result);
    }

    /**
     * @brief Test function used to  test GetJapanNumberFormatDialpad
     */
    @Test
    public void test_getJapanNumberFormatDialpadStartsZero() throws Exception {
        String result = mPhoneNumberRuleUtilities.getJapanNumberFormatDialpad("0120123456");
        Assert.assertEquals("0120-123-456", result);
    }

    /**
     * @brief Test function used to  test GetJapanNumberFormatDialpad
     */
    @Test
    public void test_getJapanNumberFormatDialpadEqualsEleven() throws Exception {
        String result = mPhoneNumberRuleUtilities.getJapanNumberFormatDialpad("01012345678");
        Assert.assertEquals("010-1234-5678", result);
    }

    /**
     * @brief Test function used to  test GetJapanNumberFormatDialpad
     */
    @Test
    public void test_getJapanNumberFormatDialpadStartZeroOneLElevenGSeven() throws Exception {
        String result = mPhoneNumberRuleUtilities.getJapanNumberFormatDialpad("01123456");
        Assert.assertEquals("011-2345-6", result);
    }

    /**
     * @brief Test function used to  test GetJapanNumberFormatDialpad
     */
    @Test
    public void test_getJapanNumberFormatDialpadStartZeroOneLSevenGThree() throws Exception {
        String result = mPhoneNumberRuleUtilities.getJapanNumberFormatDialpad("0112");
        Assert.assertEquals("011-2", result);
    }
}