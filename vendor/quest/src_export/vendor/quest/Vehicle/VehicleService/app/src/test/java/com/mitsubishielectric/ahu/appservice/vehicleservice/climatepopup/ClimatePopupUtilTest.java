/**
 * @file      ClimatePopupUtil.java
 * @brief     This class ClimatePopupUtil to get the all the related util method for view update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.view.View;


import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.ImageNotFoundError;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Util class for the popup manager.
 */
@RunWith(PowerMockRunner.class)
//@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*","androidx.*" })
@PrepareForTest({PopupManager.class,ClimatePopupUtil.class, Utils.class,
        ComfortSeatServiceManager.class, HvacServiceManager.class})
public class ClimatePopupUtilTest {
//    @Rule
//    public PowerMockRule powerMockRule=new PowerMockRule();
    /**
     * Instance of the class.
     */
    @Mock
    Util mUtil;

    /**
     * Instance of the class.
     */
    @Mock
    Map<Integer, Integer> mFahrenheitTempList;

    /**
     * Instance of the class.
     */
    @Mock
    Map<Integer, Float> mTemperatureCelsiusList;

    /**
     * Instance of HvacServiceManager.
     */
    @Mock
    HvacServiceManager mHvacServiceManager;

    /**
     * Instance of IClimatePopupUtil.
     */
    IClimatePopupUtil mClimatePopupUtil;

    @Mock
    Context mContext;

    @Mock
    ComfortSeatServiceManager mComfortSeatServiceManager;

    Bitmap bitmap;

    /**
     * setup of the class.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mClimatePopupUtil = ClimatePopupUtil.getInstance();
        PowerMockito.mockStatic(Utils.class);
        Drawable drawable = mock(Drawable.class);
        PowerMockito.mockStatic(ComfortSeatServiceManager.class);
        when(ComfortSeatServiceManager.getInstance()).thenReturn(mComfortSeatServiceManager);
        when(mComfortSeatServiceManager.getSeatDriverSide()).thenReturn(0);

        PowerMockito.when(Utils.getDrawableResource(mContext, UiResourceConstants.IC_CIRCLE_SELECTED_24)).thenReturn(drawable);
    }

    /**
     * @brief Private Method used to initialize the data members in ComfortSeatServiceManager class
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mComfortSeatServiceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mComfortSeatServiceManager, value);

    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getInstance() throws Exception {
        IClimatePopupUtil result = ClimatePopupUtil.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_convertIdToList() throws Exception {
        List<Integer> result = mClimatePopupUtil.convertIdToList(new int[]{0});
        Assert.assertEquals(Arrays.<Integer>asList(Integer.valueOf(0)), result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_convertIntegers() throws Exception {
        int[] result = mClimatePopupUtil.convertIntegers(Arrays.<Integer>asList(Integer.valueOf(0)));
        Assert.assertArrayEquals(new int[]{0}, result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test(expected = Exception.class)
    public void test_getBlowerRoundDrawable() throws Exception {

        int result = mClimatePopupUtil.getBlowerRoundDrawable(mContext,1);
        Assert.assertNotNull( result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getTemperatureFahrenheitTempList() throws Exception {
        Map<Integer, Integer> result = mClimatePopupUtil.getTemperatureFahrenheitTempList();

    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getTemperatureCelsiusRange() throws Exception {
        Map<Integer, Float> result = mClimatePopupUtil.getTemperatureCelsiusRange();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_temperatureStringFormat() throws Exception {
        String result = mClimatePopupUtil.temperatureStringFormat(0d);
        Assert.assertEquals("0", result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getValueOfCelsius() throws Exception {
        String result = mClimatePopupUtil.getValueOfCelsius(0);
        Assert.assertEquals("cf_text_temp_min", result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getValueOfFahrenheit() throws Exception {
        String result = mClimatePopupUtil.getValueOfFahrenheit(0);
        Assert.assertEquals("cf_text_temp_min", result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getRelatedTemp() throws Exception {

       mClimatePopupUtil.getRelatedTemp(mContext,0);

    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getTempIndex() throws Exception {
        int result = mClimatePopupUtil.getTempIndex(new TemperatureValue(0f, 0));
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getHeatedWheelBitmap() throws Exception {
        mClimatePopupUtil.getHeatedWheelBitmap(mContext, 0);

    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getSelectionBitmapIndicator() throws Exception {
        Bitmap result = mClimatePopupUtil.getSelectionBitmapIndicator(mContext);
        Assert.assertNotNull( result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getUnSelectionBitmapIndicator() throws Exception {

         mClimatePopupUtil.getUnSelectionBitmapIndicator(mContext);

    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getDriverVentedBitmap() throws Exception {
        mClimatePopupUtil.getDriverVentedBitmap(mContext, 0);

    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getPassengerVentedBitmap() throws Exception {
         mClimatePopupUtil.getPassengerVentedBitmap(mContext, 0);

    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getDriverHeatedBitmap() throws Exception {
        mClimatePopupUtil.getDriverHeatedBitmap(mContext, 0);

    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getPassengerHeatedBitmap() throws Exception {
         mClimatePopupUtil.getPassengerHeatedBitmap(mContext, 0);

    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_updateBlowerMode() throws Exception {
        FeatureSetServiceManager featureSetServiceManager = mock(FeatureSetServiceManager.class);
        when(FeatureSetServiceManager.getInstance()).thenReturn(featureSetServiceManager);
        when(featureSetServiceManager.isHvacFeatureAvailable(anyInt())).thenReturn(true);
        when(mUtil.isPNetArchitecture()).thenReturn(false);
        Whitebox.setInternalState(mClimatePopupUtil,"mUtil",mUtil);
       mClimatePopupUtil.updateBlowerMode(mContext, 0);

    }



    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getViewBitmap() throws Exception {
       mClimatePopupUtil.getViewBitmap(mock(View.class));

    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getPrevTempValue() throws Exception {
        TemperatureValue result = mClimatePopupUtil.getPrevTempValue(0);

    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getNextTempTemp() throws Exception {
        mClimatePopupUtil.getNextTempTemp(0);

    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getDriverSeatPosition() throws Exception {
        int result = mClimatePopupUtil.getDriverSeatPosition();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getPassengerSeatPosition() throws Exception {
        int result = mClimatePopupUtil.getPassengerSeatPosition();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to check the method getTempDriverSide.
     */
    @Test
    public void test_getTempDriverSide() {
        int result = mClimatePopupUtil.getTempDriverSide();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to check the method isValidTemp.
     * @throws Exception
     */
    @Test
    public void test_isValidTemp() throws Exception {
        int tempZone [] = {35, 36, 47, 63, 48, 60};
        for (int i = 0; i < tempZone.length; i++) {
            mClimatePopupUtil.isValidTemp(tempZone[i]);
        }
    }

    /**
     * @brief Method to check the method setValidRearRightTemp.
     */
    @Test
    public void test_setValidRearRightTemp() {
        ComfortSeatServiceManager comfortSeatServiceManager = ComfortSeatServiceManager.getInstance();
        System.out.println(comfortSeatServiceManager);
        mClimatePopupUtil.setValidRearRightTemp(145);
    }

    /**
     * @brief Method to check the method setValidPsgTemp.
     */
    @Test
    public void test_setValidPsgTemp() {
        mClimatePopupUtil.setValidPsgTemp(34);
    }

    /**
     * @brief Method to check the method setValidRearLeftTemp.
     */
    @Test
    public void test_setValidRearLeftTemp() {
        mClimatePopupUtil.setValidRearLeftTemp(25);
    }

    /**
     * @brief Method to check the method setValidDrvTemp.
     */
    @Test
    public void test_setValidDrvTemp() {
        mClimatePopupUtil.setValidDrvTemp(25);
    }

    /**
     * @brief Method to check the method getPassengerHeatedBitmapStatusBar.
     */
    @Test
    public void test_getPassengerHeatedBitmapStatusBar() throws OutOfRangeException {
        mClimatePopupUtil.getPassengerHeatedBitmapStatusBar(mContext, 25);
    }

    /**
     * @brief Method to check the method updateRearBlowerModeWl.
     */
    @Test
    public void test_updateRearBlowerModeWl() throws OutOfRangeException, ImageNotFoundError {
        String drawable [] = { UiResourceConstants.GRAPHICS_COMFORT_POPUP_FACE, UiResourceConstants
                .GRAPHICS_COMFORT_POPUP_FACE_AND_FEET, UiResourceConstants
                .GRAPHICS_COMFORT_POPUP_FEET, UiResourceConstants.GRAPHICS_COMFORT_POPUP_FACE,
                "default" };
        Resources resources = Mockito.mock(Resources.class);
        PowerMockito.when(mContext.getResources()).thenReturn(resources);
        for (int i = 0; i <= 4; i += 2 ) {
            PowerMockito.when(mContext.getResources().getIdentifier(UiResourceConstants
                    .GRAPHICS_COMFORT_POPUP_FACE_AND_FEET, CommonControlConstants
                    .RESOURSE_TYPE_DRAWABLE, drawable[i]))
                    .thenReturn(12);
            mClimatePopupUtil.updateRearBlowerModeWl(mContext, i);
        }
    }

    /**
     * @brief Method to check the method updateRearBlowerModeWl default case.
     */
    @Test(expected = Exception.class)
    public void test_updateRearBlowerModeWl_default() throws OutOfRangeException, ImageNotFoundError {
        mClimatePopupUtil.updateRearBlowerModeWl(mContext, 5);
    }

    /**
     * @brief Method to check the method leftControlPopupPosition.
     */
    @Test
    public void test_leftControlPopupPosition() throws Exception {
        PowerMockito.mockStatic(HvacServiceManager.class);
        PowerMockito.whenNew(HvacServiceManager.class).withNoArguments()
                .thenReturn(mHvacServiceManager);
        PowerMockito.when(HvacServiceManager.getInstance()).thenReturn(mHvacServiceManager);
        Resources resources = Mockito.mock(Resources.class);
        PowerMockito.when(mContext.getResources()).thenReturn(resources);
        mClimatePopupUtil.leftControlPopupPosition(mContext, 2, true);
    }

    /**
     * @brief Method to check the method isBevScreen.
     */
    @Test
    public void test_isBevScreen() {
        mClimatePopupUtil.isBevScreen(mContext);
    }

    /**
     * @brief Method to check the method getDriverSide.
     */
    @Test
    public void test_getDriverSide() {
        mClimatePopupUtil.getDriverSide();
    }
}