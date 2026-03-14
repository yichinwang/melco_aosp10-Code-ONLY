/**
 * @file       CompassPresenterTest.java
 * @brief      This file contains test implementation of CompassPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.compass.presentation.presenter;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.compass.domain.model.CompassModel;
import com.mitsubishielectric.ahu.app.compass.domain.model.CompassServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.compass.presentation.view.CompassFragment;
import com.mitsubishielectric.ahu.app.compass.presentation.view.ICompassView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.internal.verification.VerificationModeFactory.times;

/**
 * @brief Test for CompassPresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({CompassModel.class,
        CompassServiceInterfaceManager.class,
        CompassPresenter.class})
public class CompassPresenterTest {

    /**
     * Variable to hold day.
     */
    private static final String DAY = "Friday, 19";

    /**
     * Variable to hold date.
     */
    private static final String DATE = "October, 2019";

    /**
     * Variable to hold direction.
     */
    private static final String DIRECTION = "NW";

    /**
     * Variable to hold degree.
     */
    private static final int DEGREE = 46;

    /**
     * Variable to hold latitude.
     */
    private static final double LATITUDE = 29.5;

    /**
     * Variable to hold double.
     */
    private static final double LONGITUDE = -39.8;

    /**
     * Variable to hold invalid data.
     */
    private static final String INVALID_STRING = null;

    /**
     * Variable to store mock object of CompassPresenter.
     */
    CompassPresenter mCompassPresenter;

    /**
     * Variable to store mock object of CompassFragment.
     */
    @Mock
    ICompassView mCompassView;

    /**
     * Variable to store mock object of CompassModel.
     */
    @Mock
    CompassModel mCompassModel;

    /**
     * variable to store mock object of Context
     */
    @Mock
    Context mContext;


    CompassServiceInterfaceManager compassServiceInterfaceManager;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(CompassServiceInterfaceManager.class);
        compassServiceInterfaceManager = mock(CompassServiceInterfaceManager.class);

    }


    /**
     * Method to verify constructor
     */
    @Test
    public void test_CompassPresenter() throws Exception {
        /*PowerMockito.mockStatic(android.os.Binder.class);
        android.os.Binder binder = mock(android.os.Binder.class);*/
        PowerMockito.suppress(MemberMatcher.constructor(CompassModel.class));
        PowerMockito.suppress(PowerMockito.method(CompassModel.class, "addCompassPresenter"));
        mCompassPresenter = new CompassPresenter(mCompassView);
        Assert.assertNotNull(mCompassPresenter);
    }


    /**
     * @brief Method to test initialize()
     */
    @Test
    public void test_bindService() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassModel.class));
        PowerMockito.suppress(PowerMockito.method(CompassModel.class, "addCompassPresenter"));
        //PowerMockito.suppress(PowerMockito.method(CompassServiceInterfaceManager.class,"addMainModelNotifyListenerc"));
        mCompassPresenter = new CompassPresenter(mCompassView);


        try {

            Field field = mCompassPresenter.getClass().getDeclaredField("mCompassModel");

            field.setAccessible(true);

            field.set(mCompassPresenter, mCompassModel);

        } catch (NoSuchFieldException e) {

            e.printStackTrace();

        } catch (IllegalAccessException e) {

            e.printStackTrace();

        }


        mCompassPresenter.bindService(mContext);
        verify(mCompassModel, Mockito.times(1)).bindService(mContext);
    }
    /**
     * @brief Method to test deInitialize()
     */
    @Test
    public void test_unbindService() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassModel.class));
        PowerMockito.suppress(PowerMockito.method(CompassModel.class, "addCompassPresenter"));
        mCompassPresenter = new CompassPresenter(mCompassView);

        try {
            Field field = mCompassPresenter.getClass().getDeclaredField("mCompassModel");
            field.setAccessible(true);
            field.set(mCompassPresenter, mCompassModel);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mCompassPresenter.unbindService(mContext);
        verify(mCompassModel, Mockito.times(1)).unbindService(mContext);
    }


    /**
     * Method to test updateDate.
     */
    @Test
    public void test_updateDate() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassModel.class));
        PowerMockito.suppress(PowerMockito.method(CompassModel.class, "addCompassPresenter"));
        mCompassPresenter = new CompassPresenter(mCompassView);
        mCompassPresenter.updateDate(DAY, DATE);
        verify(mCompassView, times(1)).setDayAndDate(DAY, DATE);
    }

    /**
     * Method to test updateDate.
     */
    @Test
    public void test_updateDate_invalid() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassModel.class));
        PowerMockito.suppress(PowerMockito.method(CompassModel.class, "addCompassPresenter"));
        mCompassPresenter = new CompassPresenter(mCompassView);
        mCompassPresenter.updateDate(DAY, DATE);
        verify(mCompassView, times(0)).setDayAndDate(INVALID_STRING, INVALID_STRING);
    }

    /**
     * Method to test updateDirectionChange.
     */
    @Test
    public void test_updateDirectionChange() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassModel.class));
        PowerMockito.suppress(PowerMockito.method(CompassModel.class, "addCompassPresenter"));
        mCompassPresenter = new CompassPresenter(mCompassView);
        mCompassPresenter.updateDirectionChange(
                DIRECTION, DEGREE, String.valueOf(LATITUDE), String.valueOf(LONGITUDE));
        verify(mCompassView, times(1)).updateDirection(DIRECTION, DEGREE);
        verify(mCompassView, times(1)).
                updateLatitudeAndLongitude(String.valueOf(LATITUDE), String.valueOf(LONGITUDE));
    }

     /**
     * Method to test updateDirectionChange.
     */
    @Test
    public void test_updateDirectionChange_invalid() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassModel.class));
        PowerMockito.suppress(PowerMockito.method(CompassModel.class, "addCompassPresenter"));
        mCompassPresenter = new CompassPresenter(mCompassView);
        mCompassPresenter.updateDirectionChange(
                INVALID_STRING, DEGREE, String.valueOf(LATITUDE), String.valueOf(LONGITUDE));
        verify(mCompassView, times(1)).updateDirection(INVALID_STRING, DEGREE);
        verify(mCompassView, times(1)).updateLatitudeAndLongitude(
                String.valueOf(LATITUDE), String.valueOf(LONGITUDE));
    }



    /**
     * Method to test localchange
     */
    @Test
    public void test_onLocalChange() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(CompassModel.class));
        PowerMockito.suppress(PowerMockito.method(CompassModel.class, "addCompassPresenter"));
        mCompassPresenter = new CompassPresenter(mCompassView);
        try {
            Field field = mCompassPresenter.getClass().getDeclaredField("mCompassModel");
            field.setAccessible(true);
            field.set(mCompassPresenter, mCompassModel);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mCompassPresenter.onLocaleChange();
        verify(mCompassModel, times(1)).onLocaleChanged();

    }

    /**
     * Method to verify resetView
     */
    @Test
    public void test_resetView() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassModel.class));
        PowerMockito.suppress(PowerMockito.method(CompassModel.class, "addCompassPresenter"));
        mCompassPresenter = new CompassPresenter(mCompassView);
        mCompassPresenter.reSetView();
        verify(mCompassView, times(1)).reSetView();
    }

    /**
     * Method to verify onDayChange()
     */
    @Test
    public void test_onDayChange() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassModel.class));
        PowerMockito.suppress(PowerMockito.method(CompassModel.class, "addCompassPresenter"));
        PowerMockito.suppress(PowerMockito.method(CompassModel.class, "onDayChange"));
        mCompassPresenter = new CompassPresenter(mCompassView);
        mCompassPresenter.onDayChange();
    }

    /**
     * Method to verify updateDate()
     */
    @Test
    public void test_else_updateDate() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassModel.class));
        PowerMockito.suppress(PowerMockito.method(CompassModel.class, "addCompassPresenter"));
        mCompassPresenter = new CompassPresenter(mCompassView);
        mCompassPresenter.updateDate(null,null);
    }
}