package com.mitsubishielectric.ahu.app.engmode.domain.model;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class PositionOnScreenTest {

    /**
     * variable to store object of PositionOnScreen
     */
    @InjectMocks
    PositionOnScreen mPositionOnScreen;

    /**
     * Instance of mPositionLeft.
     */
    private int mPositionLeft;

    /**
     * Instance of mPositionRight.
     */
    private int mPositionRight;

    /**
     * Instance of mPositionTop.
     */
    private int mPositionTop;

    /**
     * Instance of mPositionBottom.
     */
    private int mPositionBottom;

    /**
     * Instance of mDrawableName.
     */
    private String mDrawableName;

    /**
     * Instance of mIsImageTag.
     */
    private int mIsImageTag;

    /**
     * Instance of mValue.
     */
    private int mValue;

    /**
     * Method to be called before a test case
     *
     * @throws Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Test case to check setmPositionLeft method
     */
    @Test
    public void test_setmPositionLeft() {
        mPositionOnScreen.setmPositionLeft(0);
    }

    /**
     * @brief Test case to check getmPositionLeft method
     */
    @Test
    public void test_getmPositionLeft() {
        int expectedResult = mPositionOnScreen.getmPositionLeft();
        assertEquals(expectedResult, mPositionLeft);
    }

    /**
     * @brief Test case to check setmPositionRight method
     */
    @Test
    public void test_setmPositionRight() {
        mPositionOnScreen.setmPositionRight(0);
    }

    /**
     * @brief Test case to check getmPositionRight method
     */
    @Test
    public void test_getmPositionRight() {
        int expectedResult = mPositionOnScreen.getmPositionRight();
        assertEquals(expectedResult, mPositionRight);
    }

    /**
     * @brief Test case to check setmPositionTop method
     */
    @Test
    public void test_setmPositionTop() {
        mPositionOnScreen.setmPositionTop(mPositionTop);
        assertEquals(mPositionTop, mPositionOnScreen.getmPositionTop());
    }

    /**
     * @brief Test case to check setmPositionTop method
     */
    @Test
    public void test_getmPositionTop() {
        mPositionOnScreen.setmPositionTop(0);
    }

    /**
     * @brief Test case to check setmPositionBottom method
     */
    @Test
    public void test_setmPositionBottom() {
        mPositionOnScreen.setmPositionBottom(0);
    }

    /**
     * @brief Test case to check getmPositionBottom method
     */
    @Test
    public void test_getmPositionBottom() {
        mPositionOnScreen.getmPositionBottom();
    }

    /**
     * @brief Test case to check setmDrawableName method
     */
    @Test
    public void test_setmDrawableName() {
        mPositionOnScreen.setmDrawableName("DrawableName");
    }

    /**
     * @brief Test case to check getmDrawableName method
     */
    @Test
    public void test_getmDrawableName() {
        String expectedResult = mPositionOnScreen.getmDrawableName();
        assertEquals(expectedResult, mDrawableName);
    }

    /**
     * @brief Test case to check setmIsImageTag method
     */
    @Test
    public void test_setmIsImageTag() {
        mPositionOnScreen.setmIsImageTag(0);
    }

    /**
     * @brief Test case to check getmIsImageTag method
     */
    @Test
    public void test_getmIsImageTag() {
        int expectedResult = mPositionOnScreen.getmIsImageTag();
        assertEquals(expectedResult, mIsImageTag);
    }

    /**
     * @brief Test case to check setValue method
     */
    @Test
    public void test_setValue() {
        mPositionOnScreen.setValue(0);

    }

    /**
     * @brief Test case to check getValue method
     */
    @Test
    public void test_getValue() {
        int expectedResult = mPositionOnScreen.getValue();
        assertEquals(expectedResult, mValue);
    }


}