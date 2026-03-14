package com.mitsubishielectric.ahu.app.engmode.domain.model;

import android.view.View;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class ViewItemDetailsTest {

    /**
     * variable to store object of ViewItemDetails
     */
    ViewItemDetails mViewItemDetails;

    /**
     * variable to store object of DrawableName
     */
    private String mDrawableName;

    /**
     * variable to store object of TagIsImage
     */
    private int mTagIsImage;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mViewItemDetails = new ViewItemDetails(null, "null", 0);
        mDrawableName = "A";
        mTagIsImage = 0;
    }

    /**
     * Method to test getmDrawableName method
     */
    @Test
    public void test_getmDrawableName() {
        mViewItemDetails.getmDrawableName();

    }

    /**
     * Method to test getmView method
     */
    @Test
    public void test_getmView() {
        mViewItemDetails.getmView();
    }

    /**
     * Method to test getTag method
     */
    @Test
    public void test_getTag() {
        mViewItemDetails.getTag();
    }


}