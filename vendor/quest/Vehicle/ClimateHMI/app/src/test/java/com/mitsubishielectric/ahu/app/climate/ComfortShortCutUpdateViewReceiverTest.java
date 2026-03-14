package com.mitsubishielectric.ahu.app.climate;

import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortShortcutOption;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({Bundle.class})
public class ComfortShortCutUpdateViewReceiverTest {

    /**
     * Instance of the ComfortShortCutUpdateViewReceiver.
     */
    @InjectMocks
    ComfortShortCutUpdateViewReceiver mComfortShortCutUpdateViewReceiver;

    /**
     * Instance of the Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of Bundle.
     */
    @Mock
    Bundle mBundle;

    /**
     * Instance of Intent.
     */
    @Mock
    Intent mIntent;

    /**
     * Instance of IntentFilter.
     */
    @Mock
    IntentFilter mIntentFilter;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Instance of ComfortShortCutProvider.
     */
    @Mock
    ComfortShortCutProvider mComfortShortCutProvider;

    /**
     * List of Parcelable.
     */
    ArrayList<Parcelable> mComfortShortcutOptions;

    /**
     * Instance of ComfortShortcutOption.
     */
    ComfortShortcutOption mComfortShortcutOption;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.whenNew(ComfortShortCutProvider.class).withNoArguments().thenReturn(mComfortShortCutProvider);
        Whitebox.setInternalState(mComfortShortCutUpdateViewReceiver, "mLoggerInstance", mLoggerInstance);
    }

    /**
     * @brief test case to run getInstance method.
     */
    @Test
    public void test_getInstance() {
        mComfortShortCutUpdateViewReceiver = new ComfortShortCutUpdateViewReceiver();
        Assert.assertNotNull(mComfortShortCutUpdateViewReceiver);
    }

    /**
     * @brief test case to run register method.
     */
    @Test
    public void test_register() {
        mComfortShortCutUpdateViewReceiver.register(mContext, mIntentFilter);
    }

    /**
     * @brief test case to run register method.
     */
    @Test
    public void test_register_true() {
        Whitebox.setInternalState(mComfortShortCutUpdateViewReceiver, "mIsRegistered", true);
        mComfortShortCutUpdateViewReceiver.register(mContext, mIntentFilter);
    }

    /**
     * @brief test case to run onReceive method.
     */
    @Test
    public void test_onReceive() {
        int[] appWidgetIds = new int[]{ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT,
                ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT,
                ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL,
                ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT,
                ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT};
        when(mIntent.getAction()).thenReturn(
                ComfortSeatInterfaceConstants.ACTION_SHORTCUT_UPDATE_VIEW);
        when(mIntent.getBundleExtra(Constants.BROADCAST_HMI_EXTRA)).thenReturn(mBundle);
        String[] actions = {ComfortSeatInterfaceConstants.ACTION_COMFORT_INIT_COMPLETED, ComfortSeatInterfaceConstants.ACTION_COMFORT_UPDATE_LIST,
                ComfortSeatInterfaceConstants.ACTION_COMFORT_UPDATE_ITEM, ""};

        when(mBundle.getIntArray(ComfortSeatInterfaceConstants.KEY_WIDGET_IDS)).thenReturn(appWidgetIds);

        for (String action: actions) {
            when(mBundle.getParcelable(
                    ComfortSeatInterfaceConstants.KEY_COMFORT_SHORTCUT_LIST_ITEM)).thenReturn(mComfortShortcutOption);
            when(mBundle.getParcelableArrayList(
                    ComfortSeatInterfaceConstants.KEY_COMFORT_SHORTCUT_LIST)).thenReturn(mComfortShortcutOptions);
            when(mBundle.getString(ComfortSeatInterfaceConstants.KEY_COMFORT_UPDATE_ACTION)).thenReturn(action);
            mComfortShortCutUpdateViewReceiver.onReceive(mContext, mIntent);

        }
    }

    /**
     * @brief test case to run onReceive method.
     */
    @Test
    public void test_onReceive_bundleNull() {
        when(mIntent.getAction()).thenReturn(
                ComfortSeatInterfaceConstants.ACTION_SHORTCUT_UPDATE_VIEW);
        when(mIntent.getBundleExtra(Constants.BROADCAST_HMI_EXTRA)).thenReturn(null);
        mComfortShortCutUpdateViewReceiver.onReceive(mContext, mIntent);

        when(mIntent.getAction()).thenReturn(
                ComfortSeatInterfaceConstants.ACTION_SHORTCUT_UPDATE);
        when(mIntent.getBundleExtra(Constants.BROADCAST_HMI_EXTRA)).thenReturn(mBundle);
        mComfortShortCutUpdateViewReceiver.onReceive(mContext, mIntent);
        }

    /**
     * @brief test case to run unregister method.
     */
    @Test
    public void test_unregister() {
        Whitebox.setInternalState(mComfortShortCutUpdateViewReceiver, "mIsRegistered", true);
        mComfortShortCutUpdateViewReceiver.unregister(mContext);
    }

    /**
     * @brief test case to run unregisterInternal method.
     */
    @Test
    public void test_unregisterInternal() throws Exception {
        Whitebox.invokeMethod(mComfortShortCutUpdateViewReceiver, "unregisterInternal", mContext);
    }

    /**
     * @brief test case to run initShortcutData method.
     */
    @Test
    public void test_initShortcutData() throws Exception{
        when(mBundle.getParcelableArrayList(
                ComfortSeatInterfaceConstants.KEY_COMFORT_SHORTCUT_LIST)).thenReturn(mComfortShortcutOptions);
        Whitebox.invokeMethod(mComfortShortCutUpdateViewReceiver, "initShortcutData", mContext, mBundle);
    }

    /**
     * @brief test case to run updateVehicleModel method.
     */
    @Test
    public void test_updateVehicleModel() throws Exception {
        when(mBundle.getInt(
                ComfortSeatInterfaceConstants.KEY_VEHICLE_MODEL,
                Constants.DEFAULT_INDEX_VALUE)).thenReturn(1);
        Whitebox.invokeMethod(mComfortShortCutUpdateViewReceiver, "updateVehicleModel", mBundle);
    }

    /**
     * @brief test case to run updateDriverSide method.
     */
    @Test
    public void test_updateDriverSide()throws Exception {
        when(mBundle.getInt(
                ComfortSeatInterfaceConstants.KEY_DRIVER_SIDE,
                Constants.DEFAULT_INDEX_VALUE)).thenReturn(1);
        Whitebox.invokeMethod(mComfortShortCutUpdateViewReceiver, "updateDriverSide", mBundle);
    }
}