/**
 * @file       CompassModelTest.java
 * @brief      This file contains test implementation of CompassModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.compass.domain.model;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;

import android.icu.text.DecimalFormatSymbols;
import android.os.Bundle;
import android.os.LocaleList;
import android.os.Message;


import com.mitsubishielectric.ahu.app.compass.presentation.presenter.CompassPresenter;
import com.mitsubishielectric.ahu.app.compass.presentation.view.CompassFragment;


import com.mitsubishielectric.ahu.lib.compassserviceinterface.CompassDetailsItem;

import com.mitsubishielectric.ahu.lib.compassserviceinterface.ICompassServiceCallback;
import com.mitsubishielectric.ahu.lib.compassserviceinterface.ICompassServiceListener;



import org.junit.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import org.mockito.MockitoAnnotations;

import org.powermock.api.mockito.PowerMockito;

import org.powermock.api.support.membermodification.MemberMatcher;

import org.powermock.core.classloader.annotations.PrepareForTest;

import org.powermock.modules.junit4.PowerMockRunner;

import org.powermock.reflect.Whitebox;

import java.util.Locale;

import static org.mockito.Mockito.times;

import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Test for CompassModel class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({Bundle.class, Configuration.class, Message.class, LocaleList.class, DecimalFormatSymbols.class, CompassServiceInterfaceManager.class, CompassModel.class })
public class CompassModelTest {

    @Mock
    private ICompassServiceCallback mCompassServiceCallback;
    /**
     * Variable to hold day.
     */
    private static final String DAY = "Friday, 19";


    /**
     * Variable to hold date.
     */
    private static final String DATE = "October 2019";

    /**
     * Variable to hold direction.
     */
    private static final String DIRECTION = "W";

    /**
     * Variable to hold degree.
     */
    private static final int DEGREE = 46;

    /**
     * Variable to hold latitude.
     */
    private static final double LATITUDE = 29.5;

    /**
     * Variable to hold longitude.
     */
    private static final double LONGITUDE = -39.8;
    /**
     * Variable to hold invalid data.
     */
    private static final String INVALID_STRING = null;
    /**
     * Variable to store mock object of CompassModel.
     */

    CompassModel mCompassModel;

    /**
     * Variable to store mock object of CompassPresenter.
     */
    @Mock
    CompassPresenter mCompassPresenter;

    @Mock
    CompassFragment mCompassFragment;

    /**
     * variable to store mock object of Context
     */
    @Mock
    Context mContext;

    @Mock
    Bundle mBundle;

    @Mock
    CompassServiceInterfaceManager mCompassServiceInterfaceManager;

    /**
     * Character instance used in formatter
     */
    private Character mSeparator = ',';

    @Mock
    DecimalFormatSymbols mDecimalFormatSymbols;

    @Mock
    Resources mResources;


    @Mock
    Message mMessage;

    @Mock
    Configuration mConfiguration;

    @Mock
    LocaleList mLocaleist;

    /*@Mock
    DecimalFormatSymbols mDecimalFormatSymbols;*/


    Locale mLocale = Locale.UK;




    /**
     * Method to be called before a test case
     *
     * @throws Exception: Handle unhandled exception

     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.suppress(MemberMatcher.constructor(ICompassServiceListener.Stub.class));

        PowerMockito.whenNew(Context.class).withNoArguments().thenReturn(mContext);
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);

        when(mContext.getResources()).thenReturn(mResources);
        when(mResources.getConfiguration()).thenReturn(mConfiguration);
        when(mConfiguration.getLocales()).thenReturn(mLocaleist);
        when(mLocaleist.get(0)).thenReturn(mLocale);
        PowerMockito.mockStatic(DecimalFormatSymbols.class);
        PowerMockito.when(DecimalFormatSymbols.getInstance(mLocale)).thenReturn(mDecimalFormatSymbols);
        when(mDecimalFormatSymbols.getDecimalSeparator()).thenReturn(mSeparator);



        mCompassModel = new CompassModel();

        setPrivateField("mCompassServiceInterfaceManager", mCompassServiceInterfaceManager);
        setPrivateField("mCompassPresenter", mCompassPresenter);
        setPrivateField("mContext", mContext);


    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Whitebox.setInternalState(mCompassModel, fieldName, value);
    }

    /**
     * @brief Method to test initialize()
     */
    @Test
    public void test_bindService() {
        mCompassModel.bindService(mContext);
        verify(mCompassServiceInterfaceManager, times(1)).bindService(mContext);

    }

    /**
     * Method to verify onLocaleChanged
     */
    @Test
    public void test_onLocaleChanged()  {
        mCompassModel.onLocaleChanged();
        verify(mCompassPresenter, times(1)).reSetView();
    }

    @Test()
    public void test_onDayChange() throws Exception {
        mCompassModel.onDayChange();
    }

    /**
     * @brief Method to test deInitialize()
     */
    @Test
    public void test_unbindService() {
        mCompassModel.unbindService(mContext);
        verify(mCompassServiceInterfaceManager, times(1)).unbindService(mContext);
    }

    /**
     * Method to test updateDate.
     */
    @Test
    public void test_updateDate() throws Exception {
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        mCompassModel.updateDate(DAY, DATE);
    }
    /**
     * Method to test updateDate.
     */
    @Test
    public void test_updateDate_invalid() {

        mCompassModel.updateDate(INVALID_STRING, INVALID_STRING);
        /*verify(mCompassPresenter, Mockito.times(1)).updateDate(INVALID_STRING,
                INVALID_STRING);*/
    }

    /**
     * Method to test updateDirectionChange.
     */
    @Test
    public void test_notifyStatus() throws Exception {
        setPrivateField("mSeparator", mSeparator);

        mCompassModel.notifyStatus(DIRECTION, DEGREE, LATITUDE, LONGITUDE);
        /*verify(mCompassPresenter, Mockito.times(1)).updateDirectionChange(DIRECTION,
                DEGREE, String.valueOf(LATITUDE), String.valueOf(LONGITUDE));*/
    }

    /**
     * Method to test updateDirectionChange.
     */
    @Test
    public void test_notifyStatus_invalid() throws Exception {
        setPrivateField("mSeparator", mSeparator);

        mCompassModel.notifyStatus(INVALID_STRING, DEGREE, LATITUDE, LONGITUDE);
        /*verify(mCompassPresenter, Mockito.times(1)).updateDirectionChange(INVALID_STRING,
                DEGREE, String.valueOf(LATITUDE), String.valueOf(LONGITUDE));*/
    }

    /**
     * Method to verify formatLatLong
     */
    @Test
    public void test_formatLatLong() throws Exception {
        setPrivateField("mSeparator", mSeparator);
        Whitebox.invokeMethod(mCompassModel, "formatLatLong", 12.3D);
    }

    /**
     * Method to verify formatLatLong
     */
    @Test
    public void test_formatLatLong_default() throws Exception {
        Whitebox.invokeMethod(mCompassModel, "formatLatLong", 0.0D);
    }


    /**
     * Method to verify onCompassServiceConnected
     */
    @Test
    public void test_onCompassServiceConnected() throws Exception {

        mCompassModel.onCompassServiceConnected();

        CompassDetailsItem detailItem = new CompassDetailsItem(DIRECTION,
                DEGREE, LATITUDE, LONGITUDE, DAY, DATE);
        when(mCompassServiceInterfaceManager.getCompassDetails()).thenReturn(detailItem);
        CompassDetailsItem actualItem = mCompassServiceInterfaceManager.getCompassDetails();
        Assert.assertEquals(detailItem, actualItem);
        setPrivateField("mSeparator", mSeparator);

        mCompassModel.onCompassServiceConnected();
        verify(mCompassPresenter, times(1)).updateDate(DAY, DATE);
        /*verify(mCompassPresenter, times(1)).updateDirectionChange(detailItem.getDirection(),
                detailItem.getDegree(), String.valueOf(LATITUDE), String.valueOf(LONGITUDE));*/
    }

    /**
     * Method toverify constructor
     */
    @Test
    public void test_CompassModel() throws Exception {
        Assert.assertNotNull(mCompassModel);
    }

    /**
     * Method to verify addcompassPresernetr
     */
    @Test
    public void test_addCompassModel() {
        mCompassModel.addCompassPresenter(mCompassPresenter);
    }

}



