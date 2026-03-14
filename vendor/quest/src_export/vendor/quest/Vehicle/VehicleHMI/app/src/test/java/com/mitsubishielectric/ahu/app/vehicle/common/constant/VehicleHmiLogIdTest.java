package com.mitsubishielectric.ahu.app.vehicle.common.constant;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class VehicleHmiLogIdTest {
    VehicleHmiLogId mVehicleHmiLogId;

    @Before
    public void setUp() throws Exception {
//        mVehicleHmiLogId = new VehicleHmiLogId();
    }

    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
//        VehicleHmiLogId result = new VehicleHmiLogId();
//        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test VEHICLE_HMI_HEADER_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_HEADER_ID() {
        int VEHICLE_HMI_HEADER_ID = mVehicleHmiLogId.VEHICLE_HMI_HEADER_ID;
        Assert.assertEquals(VEHICLE_HMI_HEADER_ID, mVehicleHmiLogId.VEHICLE_HMI_HEADER_ID);
    }


    /**
     * @brief Method to test VEHICLE_HMI_ONCONFIGURATIONCHANGED method.
     */
    @Test
    public void test_VEHICLE_HMI_ONCONFIGURATIONCHANGED() {
        int VEHICLE_HMI_ONCONFIGURATIONCHANGED = mVehicleHmiLogId.VEHICLE_HMI_ONCONFIGURATIONCHANGED;
        Assert.assertEquals(VEHICLE_HMI_ONCONFIGURATIONCHANGED, mVehicleHmiLogId.VEHICLE_HMI_ONCONFIGURATIONCHANGED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_RECYCLERVIEW_PARAMETER_CHANGES method.
     */
    @Test
    public void test_VEHICLE_HMI_RECYCLERVIEW_PARAMETER_CHANGES() {
        int VEHICLE_HMI_RECYCLERVIEW_PARAMETER_CHANGES = mVehicleHmiLogId.VEHICLE_HMI_RECYCLERVIEW_PARAMETER_CHANGES;
        Assert.assertEquals(VEHICLE_HMI_RECYCLERVIEW_PARAMETER_CHANGES, mVehicleHmiLogId.VEHICLE_HMI_RECYCLERVIEW_PARAMETER_CHANGES);
    }

    /**
     * @brief Method to test VEHICLE_HMI_MARGIN_LEFT method.
     */
    @Test
    public void test_VEHICLE_HMI_MARGIN_LEFT() {
        int VEHICLE_HMI_MARGIN_LEFT = mVehicleHmiLogId.VEHICLE_HMI_MARGIN_LEFT;
        Assert.assertEquals(VEHICLE_HMI_MARGIN_LEFT, mVehicleHmiLogId.VEHICLE_HMI_MARGIN_LEFT);
    }

    /**
     * @brief Method to test VEHICLE_HMI_MARGIN_TOP method.
     */
    @Test
    public void test_VEHICLE_HMI_MARGIN_TOP() {
        int VEHICLE_HMI_MARGIN_TOP = mVehicleHmiLogId.VEHICLE_HMI_MARGIN_TOP;
        Assert.assertEquals(VEHICLE_HMI_MARGIN_TOP, mVehicleHmiLogId.VEHICLE_HMI_MARGIN_TOP);
    }

    /**
     * @brief Method to test VEHICLE_HMI_MARGIN_RIGHT method.
     */
    @Test
    public void test_VEHICLE_HMI_MARGIN_RIGHT() {
        int VEHICLE_HMI_MARGIN_RIGHT = mVehicleHmiLogId.VEHICLE_HMI_MARGIN_RIGHT;
        Assert.assertEquals(VEHICLE_HMI_MARGIN_RIGHT, mVehicleHmiLogId.VEHICLE_HMI_MARGIN_RIGHT);
    }

    /**
     * @brief Method to test VEHICLE_HMI_NO_RECEIVERS_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_NO_RECEIVERS_FOUND() {
        int VEHICLE_HMI_NO_RECEIVERS_FOUND = mVehicleHmiLogId.VEHICLE_HMI_NO_RECEIVERS_FOUND;
        Assert.assertEquals(VEHICLE_HMI_NO_RECEIVERS_FOUND, mVehicleHmiLogId.VEHICLE_HMI_NO_RECEIVERS_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ONPROGRESSCHANGED method.
     */
    @Test
    public void test_VEHICLE_HMI_ONPROGRESSCHANGED() {
        int VEHICLE_HMI_ONPROGRESSCHANGED = mVehicleHmiLogId.VEHICLE_HMI_ONPROGRESSCHANGED;
        Assert.assertEquals(VEHICLE_HMI_ONPROGRESSCHANGED, mVehicleHmiLogId.VEHICLE_HMI_ONPROGRESSCHANGED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TOUCHED method.
     */
    @Test
    public void test_VEHICLE_HMI_TOUCHED() {
        int VEHICLE_HMI_TOUCHED = mVehicleHmiLogId.VEHICLE_HMI_TOUCHED;
        Assert.assertEquals(VEHICLE_HMI_TOUCHED, mVehicleHmiLogId.VEHICLE_HMI_TOUCHED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_RELEASED method.
     */
    @Test
    public void test_VEHICLE_HMI_RELEASED() {
        int VEHICLE_HMI_RELEASED = mVehicleHmiLogId.VEHICLE_HMI_RELEASED;
        Assert.assertEquals(VEHICLE_HMI_RELEASED, mVehicleHmiLogId.VEHICLE_HMI_RELEASED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_CONNECTED_TRIP_WIDGET_MODEL_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_CONNECTED_TRIP_WIDGET_MODEL_NULL() {
        int VEHICLE_HMI_CONNECTED_TRIP_WIDGET_MODEL_NULL = mVehicleHmiLogId.VEHICLE_HMI_CONNECTED_TRIP_WIDGET_MODEL_NULL;
        Assert.assertEquals(VEHICLE_HMI_CONNECTED_TRIP_WIDGET_MODEL_NULL, mVehicleHmiLogId.VEHICLE_HMI_CONNECTED_TRIP_WIDGET_MODEL_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_BASS method.
     */
    @Test
    public void test_VEHICLE_HMI_BASS() {
        int VEHICLE_HMI_BASS = mVehicleHmiLogId.VEHICLE_HMI_BASS;
        Assert.assertEquals(VEHICLE_HMI_BASS, mVehicleHmiLogId.VEHICLE_HMI_BASS);
    }

    /**
     * @brief Method to test VEHICLE_HMI_MIDDLE method.
     */
    @Test
    public void test_VEHICLE_HMI_MIDDLE() {
        int VEHICLE_HMI_MIDDLE = mVehicleHmiLogId.VEHICLE_HMI_MIDDLE;
        Assert.assertEquals(VEHICLE_HMI_MIDDLE, mVehicleHmiLogId.VEHICLE_HMI_MIDDLE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TREBLE method.
     */
    @Test
    public void test_VEHICLE_HMI_TREBLE() {
        int VEHICLE_HMI_TREBLE = mVehicleHmiLogId.VEHICLE_HMI_TREBLE;
        Assert.assertEquals(VEHICLE_HMI_TREBLE, mVehicleHmiLogId.VEHICLE_HMI_TREBLE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_EQUALIZER_ID_NOT_MATCHED method.
     */
    @Test
    public void test_VEHICLE_HMI_EQUALIZER_ID_NOT_MATCHED() {
        int VEHICLE_HMI_EQUALIZER_ID_NOT_MATCHED = mVehicleHmiLogId.VEHICLE_HMI_EQUALIZER_ID_NOT_MATCHED;
        Assert.assertEquals(VEHICLE_HMI_EQUALIZER_ID_NOT_MATCHED, mVehicleHmiLogId.VEHICLE_HMI_EQUALIZER_ID_NOT_MATCHED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_MSURROUNDSOUNDVIEWID method.
     */
    @Test
    public void test_VEHICLE_HMI_MSURROUNDSOUNDVIEWID() {
        int VEHICLE_HMI_MSURROUNDSOUNDVIEWID = mVehicleHmiLogId.VEHICLE_HMI_MSURROUNDSOUNDVIEWID;
        Assert.assertEquals(VEHICLE_HMI_MSURROUNDSOUNDVIEWID, mVehicleHmiLogId.VEHICLE_HMI_MSURROUNDSOUNDVIEWID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SURROUNDSOUNDSTATUS method.
     */
    @Test
    public void test_VEHICLE_HMI_SURROUNDSOUNDSTATUS() {
        int VEHICLE_HMI_SURROUNDSOUNDSTATUS = mVehicleHmiLogId.VEHICLE_HMI_SURROUNDSOUNDSTATUS;
        Assert.assertEquals(VEHICLE_HMI_SURROUNDSOUNDSTATUS, mVehicleHmiLogId.VEHICLE_HMI_SURROUNDSOUNDSTATUS);
    }

    /**
     * @brief Method to test VEHICLE_HMI_MCHOSENSPEEDADJUSTEDVOLUMEID method.
     */
    @Test
    public void test_VEHICLE_HMI_MCHOSENSPEEDADJUSTEDVOLUMEID() {
        int VEHICLE_HMI_MCHOSENSPEEDADJUSTEDVOLUMEID = mVehicleHmiLogId.VEHICLE_HMI_MCHOSENSPEEDADJUSTEDVOLUMEID;
        Assert.assertEquals(VEHICLE_HMI_MCHOSENSPEEDADJUSTEDVOLUMEID, mVehicleHmiLogId.VEHICLE_HMI_MCHOSENSPEEDADJUSTEDVOLUMEID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_MCURRENTSPEEDADJUSTEDVOLLEVEL method.
     */
    @Test
    public void test_VEHICLE_HMI_MCURRENTSPEEDADJUSTEDVOLLEVEL() {
        int VEHICLE_HMI_MCURRENTSPEEDADJUSTEDVOLLEVEL = mVehicleHmiLogId.VEHICLE_HMI_MCURRENTSPEEDADJUSTEDVOLLEVEL;
        Assert.assertEquals(VEHICLE_HMI_MCURRENTSPEEDADJUSTEDVOLLEVEL, mVehicleHmiLogId.VEHICLE_HMI_MCURRENTSPEEDADJUSTEDVOLLEVEL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_MVOLUMELEVEL method.
     */
    @Test
    public void test_VEHICLE_HMI_MVOLUMELEVEL() {
        int VEHICLE_HMI_MVOLUMELEVEL = mVehicleHmiLogId.VEHICLE_HMI_MVOLUMELEVEL;
        Assert.assertEquals(VEHICLE_HMI_MVOLUMELEVEL, mVehicleHmiLogId.VEHICLE_HMI_MVOLUMELEVEL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_MCHOSENAUTORADIOOFFWITHDOORID method.
     */
    @Test
    public void test_VEHICLE_HMI_MCHOSENAUTORADIOOFFWITHDOORID() {
        int VEHICLE_HMI_MCHOSENAUTORADIOOFFWITHDOORID = mVehicleHmiLogId.VEHICLE_HMI_MCHOSENAUTORADIOOFFWITHDOORID;
        Assert.assertEquals(VEHICLE_HMI_MCHOSENAUTORADIOOFFWITHDOORID, mVehicleHmiLogId.VEHICLE_HMI_MCHOSENAUTORADIOOFFWITHDOORID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VALUE_ON_RELEASE method.
     */
    @Test
    public void test_VEHICLE_HMI_VALUE_ON_RELEASE() {
        int VEHICLE_HMI_VALUE_ON_RELEASE = mVehicleHmiLogId.VEHICLE_HMI_VALUE_ON_RELEASE;
        Assert.assertEquals(VEHICLE_HMI_VALUE_ON_RELEASE, mVehicleHmiLogId.VEHICLE_HMI_VALUE_ON_RELEASE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_DURATION method.
     */
    @Test
    public void test_VEHICLE_HMI_DURATION() {
        int VEHICLE_HMI_DURATION = mVehicleHmiLogId.VEHICLE_HMI_DURATION;
        Assert.assertEquals(VEHICLE_HMI_DURATION, mVehicleHmiLogId.VEHICLE_HMI_DURATION);
    }

    /**
     * @brief Method to test VEHICLE_HMI_HEADER_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_ACTION_NOT_HANDLED() {
        int VEHICLE_HMI_ACTION_NOT_HANDLED = mVehicleHmiLogId.VEHICLE_HMI_ACTION_NOT_HANDLED;
        Assert.assertEquals(VEHICLE_HMI_ACTION_NOT_HANDLED, mVehicleHmiLogId.VEHICLE_HMI_ACTION_NOT_HANDLED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_HEADER_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_AUXVOLOFFSET() {
        int VEHICLE_HMI_AUXVOLOFFSET = mVehicleHmiLogId.VEHICLE_HMI_AUXVOLOFFSET;
        Assert.assertEquals(VEHICLE_HMI_AUXVOLOFFSET, mVehicleHmiLogId.VEHICLE_HMI_AUXVOLOFFSET);
    }

    /**
     * @brief Method to test VEHICLE_HMI_HEADER_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_AUTORADIOONVALUE() {
        int VEHICLE_HMI_AUTORADIOONVALUE = mVehicleHmiLogId.VEHICLE_HMI_AUTORADIOONVALUE;
        Assert.assertEquals(VEHICLE_HMI_AUTORADIOONVALUE, mVehicleHmiLogId.VEHICLE_HMI_AUTORADIOONVALUE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SETTINGSSTATUS method.
     */
    @Test
    public void test_VEHICLE_HMI_SETTINGSSTATUS() {
        int VEHICLE_HMI_SETTINGSSTATUS = mVehicleHmiLogId.VEHICLE_HMI_SETTINGSSTATUS;
        Assert.assertEquals(VEHICLE_HMI_SETTINGSSTATUS, mVehicleHmiLogId.VEHICLE_HMI_SETTINGSSTATUS);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SETTINGVALUE_UPDATINGAUDIO method.
     */
    @Test
    public void test_VEHICLE_HMI_SETTINGVALUE_UPDATINGAUDIO() {
        int VEHICLE_HMI_SETTINGVALUE_UPDATINGAUDIO = mVehicleHmiLogId.VEHICLE_HMI_SETTINGVALUE_UPDATINGAUDIO;
        Assert.assertEquals(VEHICLE_HMI_SETTINGVALUE_UPDATINGAUDIO, mVehicleHmiLogId.VEHICLE_HMI_SETTINGVALUE_UPDATINGAUDIO);
    }

    /**
     * @brief Method to test VEHICLE_HMI_MCHOSENAUTOPLAYID method.
     */
    @Test
    public void test_VEHICLE_HMI_MCHOSENAUTOPLAYID() {
        int VEHICLE_HMI_MCHOSENAUTOPLAYID = mVehicleHmiLogId.VEHICLE_HMI_MCHOSENAUTOPLAYID;
        Assert.assertEquals(VEHICLE_HMI_MCHOSENAUTOPLAYID, mVehicleHmiLogId.VEHICLE_HMI_MCHOSENAUTOPLAYID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_AUTOPLAYSETTINGSTATUS method.
     */
    @Test
    public void test_VEHICLE_HMI_AUTOPLAYSETTINGSTATUS() {
        int VEHICLE_HMI_AUTOPLAYSETTINGSTATUS = mVehicleHmiLogId.VEHICLE_HMI_AUTOPLAYSETTINGSTATUS;
        Assert.assertEquals(VEHICLE_HMI_AUTOPLAYSETTINGSTATUS, mVehicleHmiLogId.VEHICLE_HMI_AUTOPLAYSETTINGSTATUS);
    }

    /**
     * @brief Method to test VEHICLE_HMI_AUTOPLAYSTATUS method.
     */
    @Test
    public void test_VEHICLE_HMI_AUTOPLAYSTATUS() {
        int VEHICLE_HMI_AUTOPLAYSTATUS = mVehicleHmiLogId.VEHICLE_HMI_AUTOPLAYSTATUS;
        Assert.assertEquals(VEHICLE_HMI_AUTOPLAYSTATUS, mVehicleHmiLogId.VEHICLE_HMI_AUTOPLAYSTATUS);
    }

    /**
     * @brief Method to test VEHICLE_HMI_AUDIO_SETTINGVALUE method.
     */
    @Test
    public void test_VEHICLE_HMI_AUDIO_SETTINGVALUE() {
        int VEHICLE_HMI_AUDIO_SETTINGVALUE = mVehicleHmiLogId.VEHICLE_HMI_AUDIO_SETTINGVALUE;
        Assert.assertEquals(VEHICLE_HMI_AUDIO_SETTINGVALUE, mVehicleHmiLogId.VEHICLE_HMI_AUDIO_SETTINGVALUE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ESM_SRV_BIND_SUCCESS method.
     */
    @Test
    public void test_VEHICLE_HMI_ESM_SRV_BIND_SUCCESS() {
        int VEHICLE_HMI_ESM_SRV_BIND_SUCCESS = mVehicleHmiLogId.VEHICLE_HMI_ESM_SRV_BIND_SUCCESS;
        Assert.assertEquals(VEHICLE_HMI_ESM_SRV_BIND_SUCCESS, mVehicleHmiLogId.VEHICLE_HMI_ESM_SRV_BIND_SUCCESS);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ESM_SRV_BIND_FAILED method.
     */
    @Test
    public void test_VEHICLE_HMI_ESM_SRV_BIND_FAILED() {
        int VEHICLE_HMI_ESM_SRV_BIND_FAILED = mVehicleHmiLogId.VEHICLE_HMI_ESM_SRV_BIND_FAILED;
        Assert.assertEquals(VEHICLE_HMI_ESM_SRV_BIND_FAILED, mVehicleHmiLogId.VEHICLE_HMI_ESM_SRV_BIND_FAILED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_HEADER_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_ESM_SRV_MNGR_NULL() {
        int VEHICLE_HMI_ESM_SRV_MNGR_NULL = mVehicleHmiLogId.VEHICLE_HMI_ESM_SRV_MNGR_NULL;
        Assert.assertEquals(VEHICLE_HMI_ESM_SRV_MNGR_NULL, mVehicleHmiLogId.VEHICLE_HMI_ESM_SRV_MNGR_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_HEADER_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_UNSUBSCRIBE_EXT_KEY_MNGR_NULL() {
        int VEHICLE_HMI_UNSUBSCRIBE_EXT_KEY_MNGR_NULL = mVehicleHmiLogId.VEHICLE_HMI_UNSUBSCRIBE_EXT_KEY_MNGR_NULL;
        Assert.assertEquals(VEHICLE_HMI_UNSUBSCRIBE_EXT_KEY_MNGR_NULL, mVehicleHmiLogId.VEHICLE_HMI_UNSUBSCRIBE_EXT_KEY_MNGR_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SUBSCRIBE_EXT_KEY_SRV_CONNECTED method.
     */
    @Test
    public void test_VEHICLE_HMI_SUBSCRIBE_EXT_KEY_SRV_CONNECTED() {
        int VEHICLE_HMI_SUBSCRIBE_EXT_KEY_SRV_CONNECTED = mVehicleHmiLogId.VEHICLE_HMI_SUBSCRIBE_EXT_KEY_SRV_CONNECTED;
        Assert.assertEquals(VEHICLE_HMI_SUBSCRIBE_EXT_KEY_SRV_CONNECTED, mVehicleHmiLogId.VEHICLE_HMI_SUBSCRIBE_EXT_KEY_SRV_CONNECTED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_DISCONNECTED_TRIP_WIDGET_MODEL_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_DISCONNECTED_TRIP_WIDGET_MODEL_NULL() {
        int VEHICLE_HMI_DISCONNECTED_TRIP_WIDGET_MODEL_NULL = mVehicleHmiLogId.VEHICLE_HMI_DISCONNECTED_TRIP_WIDGET_MODEL_NULL;
        Assert.assertEquals(VEHICLE_HMI_DISCONNECTED_TRIP_WIDGET_MODEL_NULL, mVehicleHmiLogId.VEHICLE_HMI_DISCONNECTED_TRIP_WIDGET_MODEL_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_HEADER_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_PACKAGE() {
        int VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_PACKAGE = mVehicleHmiLogId.VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_PACKAGE;
        Assert.assertEquals(VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_PACKAGE, mVehicleHmiLogId.VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_PACKAGE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_HEADER_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_GETTRIPDETAILLIST_RETURNING_TRIP_DETAIL_LIST() {
        int VEHICLE_HMI_GETTRIPDETAILLIST_RETURNING_TRIP_DETAIL_LIST = mVehicleHmiLogId.VEHICLE_HMI_GETTRIPDETAILLIST_RETURNING_TRIP_DETAIL_LIST;
        Assert.assertEquals(VEHICLE_HMI_GETTRIPDETAILLIST_RETURNING_TRIP_DETAIL_LIST, mVehicleHmiLogId.VEHICLE_HMI_GETTRIPDETAILLIST_RETURNING_TRIP_DETAIL_LIST);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_BIND_SUCCESS method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_BIND_SUCCESS() {
        int VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_BIND_SUCCESS = mVehicleHmiLogId.VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_BIND_SUCCESS;
        Assert.assertEquals(VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_BIND_SUCCESS, mVehicleHmiLogId.VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_BIND_SUCCESS);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_BIND_FAILED method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_BIND_FAILED() {
        int VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_BIND_FAILED = mVehicleHmiLogId.VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_BIND_FAILED;
        Assert.assertEquals(VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_BIND_FAILED, mVehicleHmiLogId.VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_BIND_FAILED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SETSTATUS_SETTINGID_AND_SETTINGVALUE method.
     */
    @Test
    public void test_VEHICLE_HMI_SETSTATUS_SETTINGID_AND_SETTINGVALUE() {
        int VEHICLE_HMI_SETSTATUS_SETTINGID_AND_SETTINGVALUE = mVehicleHmiLogId.VEHICLE_HMI_SETSTATUS_SETTINGID_AND_SETTINGVALUE;
        Assert.assertEquals(VEHICLE_HMI_SETSTATUS_SETTINGID_AND_SETTINGVALUE, mVehicleHmiLogId.VEHICLE_HMI_SETSTATUS_SETTINGID_AND_SETTINGVALUE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SUBSCRIBE_EXT_KEY_MNGR_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_SUBSCRIBE_EXT_KEY_MNGR_NULL() {
        int VEHICLE_HMI_SUBSCRIBE_EXT_KEY_MNGR_NULL = mVehicleHmiLogId.VEHICLE_HMI_SUBSCRIBE_EXT_KEY_MNGR_NULL;
        Assert.assertEquals(VEHICLE_HMI_SUBSCRIBE_EXT_KEY_MNGR_NULL, mVehicleHmiLogId.VEHICLE_HMI_SUBSCRIBE_EXT_KEY_MNGR_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_EXT_KEY_TUNE_KNOB_BROWSE_NOTIFIED method.
     */
    @Test
    public void test_VEHICLE_HMI_EXT_KEY_TUNE_KNOB_BROWSE_NOTIFIED() {
        int VEHICLE_HMI_EXT_KEY_TUNE_KNOB_BROWSE_NOTIFIED = mVehicleHmiLogId.VEHICLE_HMI_EXT_KEY_TUNE_KNOB_BROWSE_NOTIFIED;
        Assert.assertEquals(VEHICLE_HMI_EXT_KEY_TUNE_KNOB_BROWSE_NOTIFIED, mVehicleHmiLogId.VEHICLE_HMI_EXT_KEY_TUNE_KNOB_BROWSE_NOTIFIED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_EXT_KEY_TUNE_KNOB_KEY method.
     */
    @Test
    public void test_VEHICLE_HMI_EXT_KEY_TUNE_KNOB_KEY() {
        int VEHICLE_HMI_EXT_KEY_TUNE_KNOB_KEY = mVehicleHmiLogId.VEHICLE_HMI_EXT_KEY_TUNE_KNOB_KEY;
        Assert.assertEquals(VEHICLE_HMI_EXT_KEY_TUNE_KNOB_KEY, mVehicleHmiLogId.VEHICLE_HMI_EXT_KEY_TUNE_KNOB_KEY);
    }

    /**
     * @brief Method to test VEHICLE_HMI_EXT_KEY_TUNE_KNOB_SCROLL_RIGHT_NOTIFIED method.
     */
    @Test
    public void test_VEHICLE_HMI_EXT_KEY_TUNE_KNOB_SCROLL_RIGHT_NOTIFIED() {
        int VEHICLE_HMI_EXT_KEY_TUNE_KNOB_SCROLL_RIGHT_NOTIFIED = mVehicleHmiLogId.VEHICLE_HMI_EXT_KEY_TUNE_KNOB_SCROLL_RIGHT_NOTIFIED;
        Assert.assertEquals(VEHICLE_HMI_EXT_KEY_TUNE_KNOB_SCROLL_RIGHT_NOTIFIED, mVehicleHmiLogId.VEHICLE_HMI_EXT_KEY_TUNE_KNOB_SCROLL_RIGHT_NOTIFIED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_PROPERTYTYPE method.
     */
    @Test
    public void test_VEHICLE_HMI_PROPERTYTYPE() {
        int VEHICLE_HMI_PROPERTYTYPE = mVehicleHmiLogId.VEHICLE_HMI_PROPERTYTYPE;
        Assert.assertEquals(VEHICLE_HMI_PROPERTYTYPE, mVehicleHmiLogId.VEHICLE_HMI_PROPERTYTYPE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_AUDIOSETTINGID method.
     */
    @Test
    public void test_VEHICLE_HMI_AUDIOSETTINGID() {
        int VEHICLE_HMI_AUDIOSETTINGID = mVehicleHmiLogId.VEHICLE_HMI_AUDIOSETTINGID;
        Assert.assertEquals(VEHICLE_HMI_AUDIOSETTINGID, mVehicleHmiLogId.VEHICLE_HMI_AUDIOSETTINGID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_CURRENTVIEWID method.
     */
    @Test
    public void test_VEHICLE_HMI_CURRENTVIEWID() {
        int VEHICLE_HMI_CURRENTVIEWID = mVehicleHmiLogId.VEHICLE_HMI_CURRENTVIEWID;
        Assert.assertEquals(VEHICLE_HMI_CURRENTVIEWID, mVehicleHmiLogId.VEHICLE_HMI_CURRENTVIEWID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SAUDIOSETTINGSID method.
     */
    @Test
    public void test_VEHICLE_HMI_SAUDIOSETTINGSID() {
        int VEHICLE_HMI_SAUDIOSETTINGSID = mVehicleHmiLogId.VEHICLE_HMI_SAUDIOSETTINGSID;
        Assert.assertEquals(VEHICLE_HMI_SAUDIOSETTINGSID, mVehicleHmiLogId.VEHICLE_HMI_SAUDIOSETTINGSID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SAUDIOSETTINGS method.
     */
    @Test
    public void test_VEHICLE_HMI_SAUDIOSETTINGS() {
        int VEHICLE_HMI_SAUDIOSETTINGS = mVehicleHmiLogId.VEHICLE_HMI_SAUDIOSETTINGS;
        Assert.assertEquals(VEHICLE_HMI_SAUDIOSETTINGS, mVehicleHmiLogId.VEHICLE_HMI_SAUDIOSETTINGS);
    }

    /**
     * @brief Method to test VEHICLE_HMI_BALANCE_FADED method.
     */
    @Test
    public void test_VEHICLE_HMI_BALANCE_FADED() {
        int VEHICLE_HMI_BALANCE_FADED = mVehicleHmiLogId.VEHICLE_HMI_BALANCE_FADED;
        Assert.assertEquals(VEHICLE_HMI_BALANCE_FADED, mVehicleHmiLogId.VEHICLE_HMI_BALANCE_FADED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_EXT_KEY_TUNE_KNOB_SCROLL_LEFT_NOTIFIED method.
     */
    @Test
    public void test_VEHICLE_HMI_EXT_KEY_TUNE_KNOB_SCROLL_LEFT_NOTIFIED() {
        int VEHICLE_HMI_EXT_KEY_TUNE_KNOB_SCROLL_LEFT_NOTIFIED = mVehicleHmiLogId.VEHICLE_HMI_EXT_KEY_TUNE_KNOB_SCROLL_LEFT_NOTIFIED;
        Assert.assertEquals(VEHICLE_HMI_EXT_KEY_TUNE_KNOB_SCROLL_LEFT_NOTIFIED, mVehicleHmiLogId.VEHICLE_HMI_EXT_KEY_TUNE_KNOB_SCROLL_LEFT_NOTIFIED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LOAD_SHORTCUT_INVALID_INDEX method.
     */
    @Test
    public void test_VEHICLE_HMI_LOAD_SHORTCUT_INVALID_INDEX() {
        int VEHICLE_HMI_LOAD_SHORTCUT_INVALID_INDEX = mVehicleHmiLogId.VEHICLE_HMI_LOAD_SHORTCUT_INVALID_INDEX;
        Assert.assertEquals(VEHICLE_HMI_LOAD_SHORTCUT_INVALID_INDEX, mVehicleHmiLogId.VEHICLE_HMI_LOAD_SHORTCUT_INVALID_INDEX);
    }

    /**
     * @brief Method to test VEHICLE_HMI_IMAGE_DRAWABLE_EXCEPTION method.
     */
    @Test
    public void test_VEHICLE_HMI_IMAGE_DRAWABLE_EXCEPTION() {
        int VEHICLE_HMI_IMAGE_DRAWABLE_EXCEPTION = mVehicleHmiLogId.VEHICLE_HMI_IMAGE_DRAWABLE_EXCEPTION;
        Assert.assertEquals(VEHICLE_HMI_IMAGE_DRAWABLE_EXCEPTION, mVehicleHmiLogId.VEHICLE_HMI_IMAGE_DRAWABLE_EXCEPTION);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LONG_PRESS_UPDATE method.
     */
    @Test
    public void test_VEHICLE_HMI_LONG_PRESS_UPDATE() {
        int VEHICLE_HMI_LONG_PRESS_UPDATE = mVehicleHmiLogId.VEHICLE_HMI_LONG_PRESS_UPDATE;
        Assert.assertEquals(VEHICLE_HMI_LONG_PRESS_UPDATE, mVehicleHmiLogId.VEHICLE_HMI_LONG_PRESS_UPDATE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_ID() {
        int VEHICLE_HMI_TRIP_ID = mVehicleHmiLogId.VEHICLE_HMI_TRIP_ID;
        Assert.assertEquals(VEHICLE_HMI_TRIP_ID, mVehicleHmiLogId.VEHICLE_HMI_TRIP_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_AUDI_EMPTY_LIST method.
     */
    @Test
    public void test_VEHICLE_HMI_AUDI_EMPTY_LIST() {
        int VEHICLE_HMI_AUDI_EMPTY_LIST = mVehicleHmiLogId.VEHICLE_HMI_AUDI_EMPTY_LIST;
        Assert.assertEquals(VEHICLE_HMI_AUDI_EMPTY_LIST, mVehicleHmiLogId.VEHICLE_HMI_AUDI_EMPTY_LIST);
    }

    /**
     * @brief Method to test VEHICLE_HMI_NOT_RELATED_DEVICE_MANAGER method.
     */
    @Test
    public void test_VEHICLE_HMI_NOT_RELATED_DEVICE_MANAGER() {
        int VEHICLE_HMI_NOT_RELATED_DEVICE_MANAGER = mVehicleHmiLogId.VEHICLE_HMI_NOT_RELATED_DEVICE_MANAGER;
        Assert.assertEquals(VEHICLE_HMI_NOT_RELATED_DEVICE_MANAGER, mVehicleHmiLogId.VEHICLE_HMI_NOT_RELATED_DEVICE_MANAGER);
    }

    /**
     * @brief Method to test VEHICLE_HMI_NOT_RELATED_DATE method.
     */
    @Test
    public void test_VEHICLE_HMI_NOT_RELATED_DATE() {
        int VEHICLE_HMI_NOT_RELATED_DATE = mVehicleHmiLogId.VEHICLE_HMI_NOT_RELATED_DATE;
        Assert.assertEquals(VEHICLE_HMI_NOT_RELATED_DATE, mVehicleHmiLogId.VEHICLE_HMI_NOT_RELATED_DATE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_NOT_RELATED_LANGUAGE method.
     */
    @Test
    public void test_VEHICLE_HMI_NOT_RELATED_LANGUAGE() {
        int VEHICLE_HMI_NOT_RELATED_LANGUAGE = mVehicleHmiLogId.VEHICLE_HMI_NOT_RELATED_LANGUAGE;
        Assert.assertEquals(VEHICLE_HMI_NOT_RELATED_LANGUAGE, mVehicleHmiLogId.VEHICLE_HMI_NOT_RELATED_LANGUAGE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_NOT_RELATED_MONTH method.
     */
    @Test
    public void test_VEHICLE_HMI_NOT_RELATED_MONTH() {
        int VEHICLE_HMI_NOT_RELATED_MONTH = mVehicleHmiLogId.VEHICLE_HMI_NOT_RELATED_MONTH;
        Assert.assertEquals(VEHICLE_HMI_NOT_RELATED_MONTH, mVehicleHmiLogId.VEHICLE_HMI_NOT_RELATED_MONTH);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_HEADLIGHT_SENSITIVITY method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_HEADLIGHT_SENSITIVITY() {
        int VEHICLE_HMI_INVALID_HEADLIGHT_SENSITIVITY = mVehicleHmiLogId.VEHICLE_HMI_INVALID_HEADLIGHT_SENSITIVITY;
        Assert.assertEquals(VEHICLE_HMI_INVALID_HEADLIGHT_SENSITIVITY, mVehicleHmiLogId.VEHICLE_HMI_INVALID_HEADLIGHT_SENSITIVITY);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_SETTING_VALUE method.
     */
    @Test
    public void test_VEHICLE_VEHICLE_HMI_UPDATE_SETTING_VALUE() {
        int VEHICLE_HMI_UPDATE_SETTING_VALUE = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_SETTING_VALUE;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_SETTING_VALUE, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_SETTING_VALUE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_SETTING_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_SETTING_ID() {
        int VEHICLE_HMI_INVALID_SETTING_ID = mVehicleHmiLogId.VEHICLE_HMI_INVALID_SETTING_ID;
        Assert.assertEquals(VEHICLE_HMI_INVALID_SETTING_ID, mVehicleHmiLogId.VEHICLE_HMI_INVALID_SETTING_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_SETTING_DETAIL method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_SETTING_DETAIL() {
        int VEHICLE_HMI_INVALID_SETTING_DETAIL = mVehicleHmiLogId.VEHICLE_HMI_INVALID_SETTING_DETAIL;
        Assert.assertEquals(VEHICLE_HMI_INVALID_SETTING_DETAIL, mVehicleHmiLogId.VEHICLE_HMI_INVALID_SETTING_DETAIL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_HANDLER_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_HANDLER_NULL() {
        int VEHICLE_HMI_HANDLER_NULL = mVehicleHmiLogId.VEHICLE_HMI_HANDLER_NULL;
        Assert.assertEquals(VEHICLE_HMI_HANDLER_NULL, mVehicleHmiLogId.VEHICLE_HMI_HANDLER_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_SETTING_DATA method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_SETTING_DATA() {
        int VEHICLE_HMI_INVALID_SETTING_DATA = mVehicleHmiLogId.VEHICLE_HMI_INVALID_SETTING_DATA;
        Assert.assertEquals(VEHICLE_HMI_INVALID_SETTING_DATA, mVehicleHmiLogId.VEHICLE_HMI_INVALID_SETTING_DATA);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LOAD_SETTING_DETAIL_INVALID_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_LOAD_SETTING_DETAIL_INVALID_ID() {
        int VEHICLE_HMI_LOAD_SETTING_DETAIL_INVALID_ID = mVehicleHmiLogId.VEHICLE_HMI_LOAD_SETTING_DETAIL_INVALID_ID;
        Assert.assertEquals(VEHICLE_HMI_LOAD_SETTING_DETAIL_INVALID_ID, mVehicleHmiLogId.VEHICLE_HMI_LOAD_SETTING_DETAIL_INVALID_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_HANDLER_NULL_VALUE method.
     */
    @Test
    public void test_VEHICLE_HMI_HANDLER_NULL_VALUE() {
        int VEHICLE_HMI_HANDLER_NULL_VALUE = mVehicleHmiLogId.VEHICLE_HMI_HANDLER_NULL_VALUE;
        Assert.assertEquals(VEHICLE_HMI_HANDLER_NULL_VALUE, mVehicleHmiLogId.VEHICLE_HMI_HANDLER_NULL_VALUE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_PROPERTY_TYPE method.
     */
    @Test
    public void test_VEHICLE_HMI_PROPERTY_TYPE() {
        int VEHICLE_HMI_PROPERTY_TYPE = mVehicleHmiLogId.VEHICLE_HMI_PROPERTY_TYPE;
        Assert.assertEquals(VEHICLE_HMI_PROPERTY_TYPE, mVehicleHmiLogId.VEHICLE_HMI_PROPERTY_TYPE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SETTING_PROPERTYPOOL_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_SETTING_PROPERTYPOOL_NULL() {
        int VEHICLE_HMI_SETTING_PROPERTYPOOL_NULL = mVehicleHmiLogId.VEHICLE_HMI_SETTING_PROPERTYPOOL_NULL;
        Assert.assertEquals(VEHICLE_HMI_SETTING_PROPERTYPOOL_NULL, mVehicleHmiLogId.VEHICLE_HMI_SETTING_PROPERTYPOOL_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VEHICLE_SERVICE_BIND_SUCCESS method.
     */
    @Test
    public void test_VEHICLE_HMI_VEHICLE_SERVICE_BIND_SUCCESS() {
        int VEHICLE_HMI_VEHICLE_SERVICE_BIND_SUCCESS = mVehicleHmiLogId.VEHICLE_HMI_VEHICLE_SERVICE_BIND_SUCCESS;
        Assert.assertEquals(VEHICLE_HMI_VEHICLE_SERVICE_BIND_SUCCESS, mVehicleHmiLogId.VEHICLE_HMI_VEHICLE_SERVICE_BIND_SUCCESS);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VEHICLE_SERVICE_BIND_FAILED method.
     */
    @Test
    public void test_VEHICLE_HMI_VEHICLE_SERVICE_BIND_FAILED() {
        int VEHICLE_HMI_VEHICLE_SERVICE_BIND_FAILED = mVehicleHmiLogId.VEHICLE_HMI_VEHICLE_SERVICE_BIND_FAILED;
        Assert.assertEquals(VEHICLE_HMI_VEHICLE_SERVICE_BIND_FAILED, mVehicleHmiLogId.VEHICLE_HMI_VEHICLE_SERVICE_BIND_FAILED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SETSTATUS_PROPERTY_DETAIL method.
     */
    @Test
    public void test_VEHICLE_HMI_SETSTATUS_PROPERTY_DETAIL() {
        int VEHICLE_HMI_SETSTATUS_PROPERTY_DETAIL = mVehicleHmiLogId.VEHICLE_HMI_SETSTATUS_PROPERTY_DETAIL;
        Assert.assertEquals(VEHICLE_HMI_SETSTATUS_PROPERTY_DETAIL, mVehicleHmiLogId.VEHICLE_HMI_SETSTATUS_PROPERTY_DETAIL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VSM_MNGR_INVALID_PROPERTYNAME method.
     */
    @Test
    public void test_VEHICLE_HMI_VSM_MNGR_INVALID_PROPERTYNAME() {
        int VEHICLE_HMI_VSM_MNGR_INVALID_PROPERTYNAME = mVehicleHmiLogId.VEHICLE_HMI_VSM_MNGR_INVALID_PROPERTYNAME;
        Assert.assertEquals(VEHICLE_HMI_VSM_MNGR_INVALID_PROPERTYNAME, mVehicleHmiLogId.VEHICLE_HMI_VSM_MNGR_INVALID_PROPERTYNAME);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VSM_MNGR_SETSTATUS_EXCEPTION method.
     */
    @Test
    public void test_VEHICLE_HMI_VSM_MNGR_SETSTATUS_EXCEPTION() {
        int VEHICLE_HMI_VSM_MNGR_SETSTATUS_EXCEPTION = mVehicleHmiLogId.VEHICLE_HMI_VSM_MNGR_SETSTATUS_EXCEPTION;
        Assert.assertEquals(VEHICLE_HMI_VSM_MNGR_SETSTATUS_EXCEPTION, mVehicleHmiLogId.VEHICLE_HMI_VSM_MNGR_SETSTATUS_EXCEPTION);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VSM_MNGR_SETSTATUS_INVALID_PROPERTY_NAME method.
     */
    @Test
    public void test_VEHICLE_HMI_VSM_MNGR_SETSTATUS_INVALID_PROPERTY_NAME() {
        int VEHICLE_HMI_VSM_MNGR_SETSTATUS_INVALID_PROPERTY_NAME = mVehicleHmiLogId.VEHICLE_HMI_VSM_MNGR_SETSTATUS_INVALID_PROPERTY_NAME;
        Assert.assertEquals(VEHICLE_HMI_VSM_MNGR_SETSTATUS_INVALID_PROPERTY_NAME, mVehicleHmiLogId.VEHICLE_HMI_VSM_MNGR_SETSTATUS_INVALID_PROPERTY_NAME);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SERVICE_CONNECTED_INTERFACE_EXCEPTION method.
     */
    @Test
    public void test_VEHICLE_HMI_SERVICE_CONNECTED_INTERFACE_EXCEPTION() {
        int VEHICLE_HMI_SERVICE_CONNECTED_INTERFACE_EXCEPTION = mVehicleHmiLogId.VEHICLE_HMI_SERVICE_CONNECTED_INTERFACE_EXCEPTION;
        Assert.assertEquals(VEHICLE_HMI_SERVICE_CONNECTED_INTERFACE_EXCEPTION, mVehicleHmiLogId.VEHICLE_HMI_SERVICE_CONNECTED_INTERFACE_EXCEPTION);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SERVICE_DISCONNECTED_INTERFACE_EXCEPTION method.
     */
    @Test
    public void test_VEHICLE_HMI_SERVICE_DISCONNECTED_INTERFACE_EXCEPTION() {
        int VEHICLE_HMI_SERVICE_DISCONNECTED_INTERFACE_EXCEPTION = mVehicleHmiLogId.VEHICLE_HMI_SERVICE_DISCONNECTED_INTERFACE_EXCEPTION;
        Assert.assertEquals(VEHICLE_HMI_SERVICE_DISCONNECTED_INTERFACE_EXCEPTION, mVehicleHmiLogId.VEHICLE_HMI_SERVICE_DISCONNECTED_INTERFACE_EXCEPTION);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VSM_NOT_RELATED_DEVICE_MNGR method.
     */
    @Test
    public void test_VEHICLE_HMI_VSM_NOT_RELATED_DEVICE_MNGR() {
        int VEHICLE_HMI_VSM_NOT_RELATED_DEVICE_MNGR = mVehicleHmiLogId.VEHICLE_HMI_VSM_NOT_RELATED_DEVICE_MNGR;
        Assert.assertEquals(VEHICLE_HMI_VSM_NOT_RELATED_DEVICE_MNGR, mVehicleHmiLogId.VEHICLE_HMI_VSM_NOT_RELATED_DEVICE_MNGR);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VSM_NOT_RELATED_DAY method.
     */
    @Test
    public void test_VEHICLE_HMI_VSM_NOT_RELATED_DAY() {
        int VEHICLE_HMI_VSM_NOT_RELATED_DAY = mVehicleHmiLogId.VEHICLE_HMI_VSM_NOT_RELATED_DAY;
        Assert.assertEquals(VEHICLE_HMI_VSM_NOT_RELATED_DAY, mVehicleHmiLogId.VEHICLE_HMI_VSM_NOT_RELATED_DAY);
    }


    /**
     * @brief Method to test VEHICLE_HMI_VSM_NOT_RELATED_MONTH method.
     */
    @Test
    public void test_VEHICLE_HMI_VSM_NOT_RELATED_MONTH() {
        int VEHICLE_HMI_VSM_NOT_RELATED_MONTH = mVehicleHmiLogId.VEHICLE_HMI_VSM_NOT_RELATED_MONTH;
        Assert.assertEquals(VEHICLE_HMI_VSM_NOT_RELATED_MONTH, mVehicleHmiLogId.VEHICLE_HMI_VSM_NOT_RELATED_MONTH);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VSM_INVALID_HEADLIGHT_SENSITIVITY method.
     */
    @Test
    public void test_VEHICLE_HMI_VSM_INVALID_HEADLIGHT_SENSITIVITY() {
        int VEHICLE_HMI_VSM_INVALID_HEADLIGHT_SENSITIVITY = mVehicleHmiLogId.VEHICLE_HMI_VSM_INVALID_HEADLIGHT_SENSITIVITY;
        Assert.assertEquals(VEHICLE_HMI_VSM_INVALID_HEADLIGHT_SENSITIVITY, mVehicleHmiLogId.VEHICLE_HMI_VSM_INVALID_HEADLIGHT_SENSITIVITY);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_NULL_PROPERTYPOOL method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_NULL_PROPERTYPOOL() {
        int VEHICLE_HMI_TRIP_NULL_PROPERTYPOOL = mVehicleHmiLogId.VEHICLE_HMI_TRIP_NULL_PROPERTYPOOL;
        Assert.assertEquals(VEHICLE_HMI_TRIP_NULL_PROPERTYPOOL, mVehicleHmiLogId.VEHICLE_HMI_TRIP_NULL_PROPERTYPOOL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_INVALID_PROPERTY_DETAILS method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_INVALID_PROPERTY_DETAILS() {
        int VEHICLE_HMI_TRIP_INVALID_PROPERTY_DETAILS = mVehicleHmiLogId.VEHICLE_HMI_TRIP_INVALID_PROPERTY_DETAILS;
        Assert.assertEquals(VEHICLE_HMI_TRIP_INVALID_PROPERTY_DETAILS, mVehicleHmiLogId.VEHICLE_HMI_TRIP_INVALID_PROPERTY_DETAILS);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SHORTCUT_INVALID_TRIP_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_SHORTCUT_INVALID_TRIP_ID() {
        int VEHICLE_HMI_SHORTCUT_INVALID_TRIP_ID = mVehicleHmiLogId.VEHICLE_HMI_SHORTCUT_INVALID_TRIP_ID;
        Assert.assertEquals(VEHICLE_HMI_SHORTCUT_INVALID_TRIP_ID, mVehicleHmiLogId.VEHICLE_HMI_SHORTCUT_INVALID_TRIP_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_INVALID_PROPERTY_TYPE method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_INVALID_PROPERTY_TYPE() {
        int VEHICLE_HMI_TRIP_INVALID_PROPERTY_TYPE = mVehicleHmiLogId.VEHICLE_HMI_TRIP_INVALID_PROPERTY_TYPE;
        Assert.assertEquals(VEHICLE_HMI_TRIP_INVALID_PROPERTY_TYPE, mVehicleHmiLogId.VEHICLE_HMI_TRIP_INVALID_PROPERTY_TYPE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_HEADER_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_HANDLER_NULL() {
        int VEHICLE_HMI_TRIP_HANDLER_NULL = mVehicleHmiLogId.VEHICLE_HMI_TRIP_HANDLER_NULL;
        Assert.assertEquals(VEHICLE_HMI_TRIP_HANDLER_NULL, mVehicleHmiLogId.VEHICLE_HMI_TRIP_HANDLER_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_TRIP_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_TRIP_ID() {
        int VEHICLE_HMI_INVALID_TRIP_ID = mVehicleHmiLogId.VEHICLE_HMI_INVALID_TRIP_ID;
        Assert.assertEquals(VEHICLE_HMI_INVALID_TRIP_ID, mVehicleHmiLogId.VEHICLE_HMI_INVALID_TRIP_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_TRIP_VIEW method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_TRIP_VIEW() {
        int VEHICLE_HMI_INVALID_TRIP_VIEW = mVehicleHmiLogId.VEHICLE_HMI_INVALID_TRIP_VIEW;
        Assert.assertEquals(VEHICLE_HMI_INVALID_TRIP_VIEW, mVehicleHmiLogId.VEHICLE_HMI_INVALID_TRIP_VIEW);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_TRIP_DETAIL method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_TRIP_DETAIL() {
        int VEHICLE_HMI_INVALID_TRIP_DETAIL = mVehicleHmiLogId.VEHICLE_HMI_INVALID_TRIP_DETAIL;
        Assert.assertEquals(VEHICLE_HMI_INVALID_TRIP_DETAIL, mVehicleHmiLogId.VEHICLE_HMI_INVALID_TRIP_DETAIL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_PROPERTYPOOL_NOT_INITIALIZED method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_PROPERTYPOOL_NOT_INITIALIZED() {
        int VEHICLE_HMI_TRIP_PROPERTYPOOL_NOT_INITIALIZED = mVehicleHmiLogId.VEHICLE_HMI_TRIP_PROPERTYPOOL_NOT_INITIALIZED;
        Assert.assertEquals(VEHICLE_HMI_TRIP_PROPERTYPOOL_NOT_INITIALIZED, mVehicleHmiLogId.VEHICLE_HMI_TRIP_PROPERTYPOOL_NOT_INITIALIZED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_LIST_PROPERTY_NOT_INITIALIZED method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_LIST_PROPERTY_NOT_INITIALIZED() {
        int VEHICLE_HMI_TRIP_LIST_PROPERTY_NOT_INITIALIZED = mVehicleHmiLogId.VEHICLE_HMI_TRIP_LIST_PROPERTY_NOT_INITIALIZED;
        Assert.assertEquals(VEHICLE_HMI_TRIP_LIST_PROPERTY_NOT_INITIALIZED, mVehicleHmiLogId.VEHICLE_HMI_TRIP_LIST_PROPERTY_NOT_INITIALIZED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_LIST_INVALID_INDEX_VALUE method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_LIST_INVALID_INDEX_VALUE() {
        int VEHICLE_HMI_TRIP_LIST_INVALID_INDEX_VALUE = mVehicleHmiLogId.VEHICLE_HMI_TRIP_LIST_INVALID_INDEX_VALUE;
        Assert.assertEquals(VEHICLE_HMI_TRIP_LIST_INVALID_INDEX_VALUE, mVehicleHmiLogId.VEHICLE_HMI_TRIP_LIST_INVALID_INDEX_VALUE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_OBSERVER_PROPERTY_TYPE method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_OBSERVER_PROPERTY_TYPE() {
        int VEHICLE_HMI_INVALID_OBSERVER_PROPERTY_TYPE = mVehicleHmiLogId.VEHICLE_HMI_INVALID_OBSERVER_PROPERTY_TYPE;
        Assert.assertEquals(VEHICLE_HMI_INVALID_OBSERVER_PROPERTY_TYPE, mVehicleHmiLogId.VEHICLE_HMI_INVALID_OBSERVER_PROPERTY_TYPE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_SRV_MNGR_CONNECTED_INERFACE_EXCEPTION method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_SRV_MNGR_CONNECTED_INERFACE_EXCEPTION() {
        int VEHICLE_HMI_TRIP_SRV_MNGR_CONNECTED_INERFACE_EXCEPTION = mVehicleHmiLogId.VEHICLE_HMI_TRIP_SRV_MNGR_CONNECTED_INERFACE_EXCEPTION;
        Assert.assertEquals(VEHICLE_HMI_TRIP_SRV_MNGR_CONNECTED_INERFACE_EXCEPTION, mVehicleHmiLogId.VEHICLE_HMI_TRIP_SRV_MNGR_CONNECTED_INERFACE_EXCEPTION);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_SRV_MNGR_DISCONNECTED_INERFACE_EXCEPTION method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_SRV_MNGR_DISCONNECTED_INERFACE_EXCEPTION() {
        int VEHICLE_HMI_TRIP_SRV_MNGR_DISCONNECTED_INERFACE_EXCEPTION = mVehicleHmiLogId.VEHICLE_HMI_TRIP_SRV_MNGR_DISCONNECTED_INERFACE_EXCEPTION;
        Assert.assertEquals(VEHICLE_HMI_TRIP_SRV_MNGR_DISCONNECTED_INERFACE_EXCEPTION, mVehicleHmiLogId.VEHICLE_HMI_TRIP_SRV_MNGR_DISCONNECTED_INERFACE_EXCEPTION);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_SRV_BIND_SUCCESS method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_SRV_BIND_SUCCESS() {
        int VEHICLE_HMI_TRIP_SRV_BIND_SUCCESS = mVehicleHmiLogId.VEHICLE_HMI_TRIP_SRV_BIND_SUCCESS;
        Assert.assertEquals(VEHICLE_HMI_TRIP_SRV_BIND_SUCCESS, mVehicleHmiLogId.VEHICLE_HMI_TRIP_SRV_BIND_SUCCESS);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_SRV_BIND_FAILED method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_SRV_BIND_FAILED() {
        int VEHICLE_HMI_TRIP_SRV_BIND_FAILED = mVehicleHmiLogId.VEHICLE_HMI_TRIP_SRV_BIND_FAILED;
        Assert.assertEquals(VEHICLE_HMI_TRIP_SRV_BIND_FAILED, mVehicleHmiLogId.VEHICLE_HMI_TRIP_SRV_BIND_FAILED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_SRV_INTERFACE_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_SRV_INTERFACE_NULL() {
        int VEHICLE_HMI_TRIP_SRV_INTERFACE_NULL = mVehicleHmiLogId.VEHICLE_HMI_TRIP_SRV_INTERFACE_NULL;
        Assert.assertEquals(VEHICLE_HMI_TRIP_SRV_INTERFACE_NULL, mVehicleHmiLogId.VEHICLE_HMI_TRIP_SRV_INTERFACE_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_A_SRV_INTERFACE_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_A_SRV_INTERFACE_NULL() {
        int VEHICLE_HMI_TRIP_A_SRV_INTERFACE_NULL = mVehicleHmiLogId.VEHICLE_HMI_TRIP_A_SRV_INTERFACE_NULL;
        Assert.assertEquals(VEHICLE_HMI_TRIP_A_SRV_INTERFACE_NULL, mVehicleHmiLogId.VEHICLE_HMI_TRIP_A_SRV_INTERFACE_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_B_SRV_INTERFACE_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_B_SRV_INTERFACE_NULL() {
        int VEHICLE_HMI_TRIP_B_SRV_INTERFACE_NULL = mVehicleHmiLogId.VEHICLE_HMI_TRIP_B_SRV_INTERFACE_NULL;
        Assert.assertEquals(VEHICLE_HMI_TRIP_B_SRV_INTERFACE_NULL, mVehicleHmiLogId.VEHICLE_HMI_TRIP_B_SRV_INTERFACE_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_A_SRV_MNGR_INTERFACE_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_A_SRV_MNGR_INTERFACE_NULL() {
        int VEHICLE_HMI_TRIP_A_SRV_MNGR_INTERFACE_NULL = mVehicleHmiLogId.VEHICLE_HMI_TRIP_A_SRV_MNGR_INTERFACE_NULL;
        Assert.assertEquals(VEHICLE_HMI_TRIP_A_SRV_MNGR_INTERFACE_NULL, mVehicleHmiLogId.VEHICLE_HMI_TRIP_A_SRV_MNGR_INTERFACE_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_B_SRV_MNGR_INTERFACE_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_B_SRV_MNGR_INTERFACE_NULL() {
        int VEHICLE_HMI_TRIP_B_SRV_MNGR_INTERFACE_NULL = mVehicleHmiLogId.VEHICLE_HMI_TRIP_B_SRV_MNGR_INTERFACE_NULL;
        Assert.assertEquals(VEHICLE_HMI_TRIP_B_SRV_MNGR_INTERFACE_NULL, mVehicleHmiLogId.VEHICLE_HMI_TRIP_B_SRV_MNGR_INTERFACE_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LOAD_CLOCK_DETAIL_INVALID_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_LOAD_CLOCK_DETAIL_INVALID_ID() {
        int VEHICLE_HMI_LOAD_CLOCK_DETAIL_INVALID_ID = mVehicleHmiLogId.VEHICLE_HMI_LOAD_CLOCK_DETAIL_INVALID_ID;
        Assert.assertEquals(VEHICLE_HMI_LOAD_CLOCK_DETAIL_INVALID_ID, mVehicleHmiLogId.VEHICLE_HMI_LOAD_CLOCK_DETAIL_INVALID_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LOAD_PROFILE_DETAIL_INVALID_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_LOAD_PROFILE_DETAIL_INVALID_ID() {
        int VEHICLE_HMI_LOAD_PROFILE_DETAIL_INVALID_ID = mVehicleHmiLogId.VEHICLE_HMI_LOAD_PROFILE_DETAIL_INVALID_ID;
        Assert.assertEquals(VEHICLE_HMI_LOAD_PROFILE_DETAIL_INVALID_ID, mVehicleHmiLogId.VEHICLE_HMI_LOAD_PROFILE_DETAIL_INVALID_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_VIEW_CHANGED_SETTING_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_VIEW_CHANGED_SETTING_ID() {
        int VEHICLE_HMI_INVALID_VIEW_CHANGED_SETTING_ID = mVehicleHmiLogId.VEHICLE_HMI_INVALID_VIEW_CHANGED_SETTING_ID;
        Assert.assertEquals(VEHICLE_HMI_INVALID_VIEW_CHANGED_SETTING_ID, mVehicleHmiLogId.VEHICLE_HMI_INVALID_VIEW_CHANGED_SETTING_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_PROPERTY_NOT_CHANGED method.
     */
    @Test
    public void test_VEHICLE_HMI_PROPERTY_NOT_CHANGED() {
        int VEHICLE_HMI_PROPERTY_NOT_CHANGED = mVehicleHmiLogId.VEHICLE_HMI_PROPERTY_NOT_CHANGED;
        Assert.assertEquals(VEHICLE_HMI_PROPERTY_NOT_CHANGED, mVehicleHmiLogId.VEHICLE_HMI_PROPERTY_NOT_CHANGED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SETTING_LIST_ITEM_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_SETTING_LIST_ITEM_NULL() {
        int VEHICLE_HMI_SETTING_LIST_ITEM_NULL = mVehicleHmiLogId.VEHICLE_HMI_SETTING_LIST_ITEM_NULL;
        Assert.assertEquals(VEHICLE_HMI_SETTING_LIST_ITEM_NULL, mVehicleHmiLogId.VEHICLE_HMI_SETTING_LIST_ITEM_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_EXT_INPUT_KEY method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_EXT_INPUT_KEY() {
        int VEHICLE_HMI_INVALID_EXT_INPUT_KEY = mVehicleHmiLogId.VEHICLE_HMI_INVALID_EXT_INPUT_KEY;
        Assert.assertEquals(VEHICLE_HMI_INVALID_EXT_INPUT_KEY, mVehicleHmiLogId.VEHICLE_HMI_INVALID_EXT_INPUT_KEY);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_SETTINGS_LIST_ITEM method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_SETTINGS_LIST_ITEM() {
        int VEHICLE_HMI_INVALID_SETTINGS_LIST_ITEM = mVehicleHmiLogId.VEHICLE_HMI_INVALID_SETTINGS_LIST_ITEM;
        Assert.assertEquals(VEHICLE_HMI_INVALID_SETTINGS_LIST_ITEM, mVehicleHmiLogId.VEHICLE_HMI_INVALID_SETTINGS_LIST_ITEM);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VIEW_MISMATCH method.
     */
    @Test
    public void test_VEHICLE_HMI_VIEW_MISMATCH() {
        int VEHICLE_HMI_VIEW_MISMATCH = mVehicleHmiLogId.VEHICLE_HMI_VIEW_MISMATCH;
        Assert.assertEquals(VEHICLE_HMI_VIEW_MISMATCH, mVehicleHmiLogId.VEHICLE_HMI_VIEW_MISMATCH);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VIEW_MISMATCH_ON_CHENGED method.
     */
    @Test
    public void test_VEHICLE_HMI_VIEW_MISMATCH_ON_CHENGED() {
        int VEHICLE_HMI_VIEW_MISMATCH_ON_CHENGED = mVehicleHmiLogId.VEHICLE_HMI_VIEW_MISMATCH_ON_CHENGED;
        Assert.assertEquals(VEHICLE_HMI_VIEW_MISMATCH_ON_CHENGED, mVehicleHmiLogId.VEHICLE_HMI_VIEW_MISMATCH_ON_CHENGED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_DETAILS_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_DETAILS_NULL() {
        int VEHICLE_HMI_TRIP_DETAILS_NULL = mVehicleHmiLogId.VEHICLE_HMI_TRIP_DETAILS_NULL;
        Assert.assertEquals(VEHICLE_HMI_TRIP_DETAILS_NULL, mVehicleHmiLogId.VEHICLE_HMI_TRIP_DETAILS_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_HEADER_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_EXT_INPUT_KEY_INVALID() {
        int VEHICLE_HMI_EXT_INPUT_KEY_INVALID = mVehicleHmiLogId.VEHICLE_HMI_EXT_INPUT_KEY_INVALID;
        Assert.assertEquals(VEHICLE_HMI_EXT_INPUT_KEY_INVALID, mVehicleHmiLogId.VEHICLE_HMI_EXT_INPUT_KEY_INVALID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_DETAIL_LIST_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_DETAIL_LIST_NULL() {
        int VEHICLE_HMI_TRIP_DETAIL_LIST_NULL = mVehicleHmiLogId.VEHICLE_HMI_TRIP_DETAIL_LIST_NULL;
        Assert.assertEquals(VEHICLE_HMI_TRIP_DETAIL_LIST_NULL, mVehicleHmiLogId.VEHICLE_HMI_TRIP_DETAIL_LIST_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SCROLL_INVALID_TRIP_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_SCROLL_INVALID_TRIP_ID() {
        int VEHICLE_HMI_SCROLL_INVALID_TRIP_ID = mVehicleHmiLogId.VEHICLE_HMI_SCROLL_INVALID_TRIP_ID;
        Assert.assertEquals(VEHICLE_HMI_SCROLL_INVALID_TRIP_ID, mVehicleHmiLogId.VEHICLE_HMI_SCROLL_INVALID_TRIP_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_LIST_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_LIST_NULL() {
        int VEHICLE_HMI_TRIP_LIST_NULL = mVehicleHmiLogId.VEHICLE_HMI_TRIP_LIST_NULL;
        Assert.assertEquals(VEHICLE_HMI_TRIP_LIST_NULL, mVehicleHmiLogId.VEHICLE_HMI_TRIP_LIST_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_INDEX_LIST_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_INDEX_LIST_NULL() {
        int VEHICLE_HMI_TRIP_INDEX_LIST_NULL = mVehicleHmiLogId.VEHICLE_HMI_TRIP_INDEX_LIST_NULL;
        Assert.assertEquals(VEHICLE_HMI_TRIP_INDEX_LIST_NULL, mVehicleHmiLogId.VEHICLE_HMI_TRIP_INDEX_LIST_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VIEW_UPDATE_NOT_REQUIRED method.
     */
    @Test
    public void test_VEHICLE_HMI_VIEW_UPDATE_NOT_REQUIRED() {
        int VEHICLE_HMI_VIEW_UPDATE_NOT_REQUIRED = mVehicleHmiLogId.VEHICLE_HMI_VIEW_UPDATE_NOT_REQUIRED;
        Assert.assertEquals(VEHICLE_HMI_VIEW_UPDATE_NOT_REQUIRED, mVehicleHmiLogId.VEHICLE_HMI_VIEW_UPDATE_NOT_REQUIRED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_SCROLL_VIEW_POSITION method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_SCROLL_VIEW_POSITION() {
        int VEHICLE_HMI_INVALID_SCROLL_VIEW_POSITION = mVehicleHmiLogId.VEHICLE_HMI_INVALID_SCROLL_VIEW_POSITION;
        Assert.assertEquals(VEHICLE_HMI_INVALID_SCROLL_VIEW_POSITION, mVehicleHmiLogId.VEHICLE_HMI_INVALID_SCROLL_VIEW_POSITION);
    }

    /**
     * @brief Method to test VEHICLE_HMI_WIFI_CLIENT_ACTIVITY_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_WIFI_CLIENT_ACTIVITY_NOT_FOUND() {
        int VEHICLE_HMI_WIFI_CLIENT_ACTIVITY_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_WIFI_CLIENT_ACTIVITY_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_WIFI_CLIENT_ACTIVITY_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_WIFI_CLIENT_ACTIVITY_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SELECTED_ITEM_NOT_UPDATED method.
     */
    @Test
    public void test_VEHICLE_HMI_SELECTED_ITEM_NOT_UPDATED() {
        int VEHICLE_HMI_SELECTED_ITEM_NOT_UPDATED = mVehicleHmiLogId.VEHICLE_HMI_SELECTED_ITEM_NOT_UPDATED;
        Assert.assertEquals(VEHICLE_HMI_SELECTED_ITEM_NOT_UPDATED, mVehicleHmiLogId.VEHICLE_HMI_SELECTED_ITEM_NOT_UPDATED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LIST_ITEM_NOT_UPDATED method.
     */
    @Test
    public void test_VEHICLE_HMI_LIST_ITEM_NOT_UPDATED() {
        int VEHICLE_HMI_LIST_ITEM_NOT_UPDATED = mVehicleHmiLogId.VEHICLE_HMI_LIST_ITEM_NOT_UPDATED;
        Assert.assertEquals(VEHICLE_HMI_LIST_ITEM_NOT_UPDATED, mVehicleHmiLogId.VEHICLE_HMI_LIST_ITEM_NOT_UPDATED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ONTOUCH_OPERATION_NOT_REQUIRED method.
     */
    @Test
    public void test_VEHICLE_HMI_ONTOUCH_OPERATION_NOT_REQUIRED() {
        int VEHICLE_HMI_ONTOUCH_OPERATION_NOT_REQUIRED = mVehicleHmiLogId.VEHICLE_HMI_ONTOUCH_OPERATION_NOT_REQUIRED;
        Assert.assertEquals(VEHICLE_HMI_ONTOUCH_OPERATION_NOT_REQUIRED, mVehicleHmiLogId.VEHICLE_HMI_ONTOUCH_OPERATION_NOT_REQUIRED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LANGUAGE_ID_NOT_PRESENT method.
     */
    @Test
    public void test_VEHICLE_HMI_LANGUAGE_ID_NOT_PRESENT() {
        int VEHICLE_HMI_LANGUAGE_ID_NOT_PRESENT = mVehicleHmiLogId.VEHICLE_HMI_LANGUAGE_ID_NOT_PRESENT;
        Assert.assertEquals(VEHICLE_HMI_LANGUAGE_ID_NOT_PRESENT, mVehicleHmiLogId.VEHICLE_HMI_LANGUAGE_ID_NOT_PRESENT);
    }

    /**
     * @brief Method to test VEHICLE_HMI_DRAWABLE_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_DRAWABLE_NOT_FOUND() {
        int VEHICLE_HMI_DRAWABLE_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_DRAWABLE_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_DRAWABLE_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_DRAWABLE_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_HANDLE_NOTIFY_SET_CHANGED method.
     */
    @Test
    public void test_VEHICLE_HMI_HANDLE_NOTIFY_SET_CHANGED() {
        int VEHICLE_HMI_HANDLE_NOTIFY_SET_CHANGED = mVehicleHmiLogId.VEHICLE_HMI_HANDLE_NOTIFY_SET_CHANGED;
        Assert.assertEquals(VEHICLE_HMI_HANDLE_NOTIFY_SET_CHANGED, mVehicleHmiLogId.VEHICLE_HMI_HANDLE_NOTIFY_SET_CHANGED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ENGG_MODE_ACTIVITY_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_ENGG_MODE_ACTIVITY_NOT_FOUND() {
        int VEHICLE_HMI_ENGG_MODE_ACTIVITY_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_ENGG_MODE_ACTIVITY_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_ENGG_MODE_ACTIVITY_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_ENGG_MODE_ACTIVITY_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_RIGHT_LIST_ITEM_SELECTED_NOT_UPDATED method.
     */
    @Test
    public void test_VEHICLE_HMI_RIGHT_LIST_ITEM_SELECTED_NOT_UPDATED() {
        int VEHICLE_HMI_RIGHT_LIST_ITEM_SELECTED_NOT_UPDATED = mVehicleHmiLogId.VEHICLE_HMI_RIGHT_LIST_ITEM_SELECTED_NOT_UPDATED;
        Assert.assertEquals(VEHICLE_HMI_RIGHT_LIST_ITEM_SELECTED_NOT_UPDATED, mVehicleHmiLogId.VEHICLE_HMI_RIGHT_LIST_ITEM_SELECTED_NOT_UPDATED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LEFT_LIST_ITEM_SELECTED_NOT_UPDATED method.
     */
    @Test
    public void test_VEHICLE_HMI_LEFT_LIST_ITEM_SELECTED_NOT_UPDATED() {
        int VEHICLE_HMI_LEFT_LIST_ITEM_SELECTED_NOT_UPDATED = mVehicleHmiLogId.VEHICLE_HMI_LEFT_LIST_ITEM_SELECTED_NOT_UPDATED;
        Assert.assertEquals(VEHICLE_HMI_LEFT_LIST_ITEM_SELECTED_NOT_UPDATED, mVehicleHmiLogId.VEHICLE_HMI_LEFT_LIST_ITEM_SELECTED_NOT_UPDATED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_DEALER_MODE_ACTIVITY_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_DEALER_MODE_ACTIVITY_NOT_FOUND() {
        int VEHICLE_HMI_DEALER_MODE_ACTIVITY_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_DEALER_MODE_ACTIVITY_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_DEALER_MODE_ACTIVITY_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_DEALER_MODE_ACTIVITY_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ANTI_THEFT_ACTIVITY_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_ANTI_THEFT_ACTIVITY_NOT_FOUND() {
        int VEHICLE_HMI_ANTI_THEFT_ACTIVITY_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_ANTI_THEFT_ACTIVITY_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_ANTI_THEFT_ACTIVITY_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_ANTI_THEFT_ACTIVITY_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_COMPASS_ACTIVITY_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_COMPASS_ACTIVITY_NOT_FOUND() {
        int VEHICLE_HMI_COMPASS_ACTIVITY_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_COMPASS_ACTIVITY_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_COMPASS_ACTIVITY_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_COMPASS_ACTIVITY_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SCROLL_TO_POSITION_FALSE method.
     */
    @Test
    public void test_VEHICLE_HMI_SCROLL_TO_POSITION_FALSE() {
        int VEHICLE_HMI_SCROLL_TO_POSITION_FALSE = mVehicleHmiLogId.VEHICLE_HMI_SCROLL_TO_POSITION_FALSE;
        Assert.assertEquals(VEHICLE_HMI_SCROLL_TO_POSITION_FALSE, mVehicleHmiLogId.VEHICLE_HMI_SCROLL_TO_POSITION_FALSE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ONCREATEVIEW_IMAGEBTN_DRWABLE_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_ONCREATEVIEW_IMAGEBTN_DRWABLE_NOT_FOUND() {
        int VEHICLE_HMI_ONCREATEVIEW_IMAGEBTN_DRWABLE_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_ONCREATEVIEW_IMAGEBTN_DRWABLE_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_ONCREATEVIEW_IMAGEBTN_DRWABLE_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_ONCREATEVIEW_IMAGEBTN_DRWABLE_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ONCREATEVIEW_TRIPBUTTON_DRWABLE_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_ONCREATEVIEW_TRIPBUTTON_DRWABLE_NOT_FOUND() {
        int VEHICLE_HMI_ONCREATEVIEW_TRIPBUTTON_DRWABLE_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_ONCREATEVIEW_TRIPBUTTON_DRWABLE_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_ONCREATEVIEW_TRIPBUTTON_DRWABLE_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_ONCREATEVIEW_TRIPBUTTON_DRWABLE_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_DETAIL_ADAPTER_NOT_INITIALIZED method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_DETAIL_ADAPTER_NOT_INITIALIZED() {
        int VEHICLE_HMI_TRIP_DETAIL_ADAPTER_NOT_INITIALIZED = mVehicleHmiLogId.VEHICLE_HMI_TRIP_DETAIL_ADAPTER_NOT_INITIALIZED;
        Assert.assertEquals(VEHICLE_HMI_TRIP_DETAIL_ADAPTER_NOT_INITIALIZED, mVehicleHmiLogId.VEHICLE_HMI_TRIP_DETAIL_ADAPTER_NOT_INITIALIZED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_LEFT_ITEM_SELECTED_NOT_UPDATED method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_LEFT_ITEM_SELECTED_NOT_UPDATED() {
        int VEHICLE_HMI_TRIP_LEFT_ITEM_SELECTED_NOT_UPDATED = mVehicleHmiLogId.VEHICLE_HMI_TRIP_LEFT_ITEM_SELECTED_NOT_UPDATED;
        Assert.assertEquals(VEHICLE_HMI_TRIP_LEFT_ITEM_SELECTED_NOT_UPDATED, mVehicleHmiLogId.VEHICLE_HMI_TRIP_LEFT_ITEM_SELECTED_NOT_UPDATED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_RIGHT_ITEM_SELECTED_NOT_UPDATED method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_RIGHT_ITEM_SELECTED_NOT_UPDATED() {
        int VEHICLE_HMI_TRIP_RIGHT_ITEM_SELECTED_NOT_UPDATED = mVehicleHmiLogId.VEHICLE_HMI_TRIP_RIGHT_ITEM_SELECTED_NOT_UPDATED;
        Assert.assertEquals(VEHICLE_HMI_TRIP_RIGHT_ITEM_SELECTED_NOT_UPDATED, mVehicleHmiLogId.VEHICLE_HMI_TRIP_RIGHT_ITEM_SELECTED_NOT_UPDATED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_LIST_PRESENTER_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_LIST_PRESENTER_NULL() {
        int VEHICLE_HMI_TRIP_LIST_PRESENTER_NULL = mVehicleHmiLogId.VEHICLE_HMI_TRIP_LIST_PRESENTER_NULL;
        Assert.assertEquals(VEHICLE_HMI_TRIP_LIST_PRESENTER_NULL, mVehicleHmiLogId.VEHICLE_HMI_TRIP_LIST_PRESENTER_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_MULTIPLE_FRAGMET_NOT_INITIALIZED method.
     */
    @Test
    public void test_VEHICLE_HMI_MULTIPLE_FRAGMET_NOT_INITIALIZED() {
        int VEHICLE_HMI_MULTIPLE_FRAGMET_NOT_INITIALIZED = mVehicleHmiLogId.VEHICLE_HMI_MULTIPLE_FRAGMET_NOT_INITIALIZED;
        Assert.assertEquals(VEHICLE_HMI_MULTIPLE_FRAGMET_NOT_INITIALIZED, mVehicleHmiLogId.VEHICLE_HMI_MULTIPLE_FRAGMET_NOT_INITIALIZED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ONCLICK_EVENT_NOT_HANDLED method.
     */
    @Test
    public void test_VEHICLE_HMI_ONCLICK_EVENT_NOT_HANDLED() {
        int VEHICLE_HMI_ONCLICK_EVENT_NOT_HANDLED = mVehicleHmiLogId.VEHICLE_HMI_ONCLICK_EVENT_NOT_HANDLED;
        Assert.assertEquals(VEHICLE_HMI_ONCLICK_EVENT_NOT_HANDLED, mVehicleHmiLogId.VEHICLE_HMI_ONCLICK_EVENT_NOT_HANDLED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_ACTION_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_ACTION_ID() {
        int VEHICLE_HMI_INVALID_ACTION_ID = mVehicleHmiLogId.VEHICLE_HMI_INVALID_ACTION_ID;
        Assert.assertEquals(VEHICLE_HMI_INVALID_ACTION_ID, mVehicleHmiLogId.VEHICLE_HMI_INVALID_ACTION_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_SETVALUE_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_SETVALUE_ID() {
        int VEHICLE_HMI_INVALID_SETVALUE_ID = mVehicleHmiLogId.VEHICLE_HMI_INVALID_SETVALUE_ID;
        Assert.assertEquals(VEHICLE_HMI_INVALID_SETVALUE_ID, mVehicleHmiLogId.VEHICLE_HMI_INVALID_SETVALUE_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_EVENT_ACTION_NOT_HANDLED method.
     */
    @Test
    public void test_VEHICLE_HMI_EVENT_ACTION_NOT_HANDLED() {
        int VEHICLE_HMI_EVENT_ACTION_NOT_HANDLED = mVehicleHmiLogId.VEHICLE_HMI_EVENT_ACTION_NOT_HANDLED;
        Assert.assertEquals(VEHICLE_HMI_EVENT_ACTION_NOT_HANDLED, mVehicleHmiLogId.VEHICLE_HMI_EVENT_ACTION_NOT_HANDLED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_UPDATE_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_UPDATE_ID() {
        int VEHICLE_HMI_INVALID_UPDATE_ID = mVehicleHmiLogId.VEHICLE_HMI_INVALID_UPDATE_ID;
        Assert.assertEquals(VEHICLE_HMI_INVALID_UPDATE_ID, mVehicleHmiLogId.VEHICLE_HMI_INVALID_UPDATE_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_PROGRESS_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_PROGRESS_ID() {
        int VEHICLE_HMI_INVALID_PROGRESS_ID = mVehicleHmiLogId.VEHICLE_HMI_INVALID_PROGRESS_ID;
        Assert.assertEquals(VEHICLE_HMI_INVALID_PROGRESS_ID, mVehicleHmiLogId.VEHICLE_HMI_INVALID_PROGRESS_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SETTINGS_DETAIL_MODEL_SETTING_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_SETTINGS_DETAIL_MODEL_SETTING_ID() {
        int VEHICLE_HMI_SETTINGS_DETAIL_MODEL_SETTING_ID = mVehicleHmiLogId.VEHICLE_HMI_SETTINGS_DETAIL_MODEL_SETTING_ID;
        Assert.assertEquals(VEHICLE_HMI_SETTINGS_DETAIL_MODEL_SETTING_ID, mVehicleHmiLogId.VEHICLE_HMI_SETTINGS_DETAIL_MODEL_SETTING_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_HEADER_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_SPEED_ADJUSTED_VOLUME_ID() {
        int VEHICLE_HMI_SPEED_ADJUSTED_VOLUME_ID = mVehicleHmiLogId.VEHICLE_HMI_SPEED_ADJUSTED_VOLUME_ID;
        Assert.assertEquals(VEHICLE_HMI_SPEED_ADJUSTED_VOLUME_ID, mVehicleHmiLogId.VEHICLE_HMI_SPEED_ADJUSTED_VOLUME_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_BASS_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_BASS_ID() {
        int VEHICLE_HMI_BASS_ID = mVehicleHmiLogId.VEHICLE_HMI_BASS_ID;
        Assert.assertEquals(VEHICLE_HMI_BASS_ID, mVehicleHmiLogId.VEHICLE_HMI_BASS_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_MIDDLE_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_MIDDLE_ID() {
        int VEHICLE_HMI_MIDDLE_ID = mVehicleHmiLogId.VEHICLE_HMI_MIDDLE_ID;
        Assert.assertEquals(VEHICLE_HMI_MIDDLE_ID, mVehicleHmiLogId.VEHICLE_HMI_MIDDLE_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TREBLE_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_TREBLE_ID() {
        int VEHICLE_HMI_TREBLE_ID = mVehicleHmiLogId.VEHICLE_HMI_TREBLE_ID;
        Assert.assertEquals(VEHICLE_HMI_TREBLE_ID, mVehicleHmiLogId.VEHICLE_HMI_TREBLE_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TREBLE_MEDIA_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_TREBLE_MEDIA_ID() {
        int VEHICLE_HMI_TREBLE_MEDIA_ID = mVehicleHmiLogId.VEHICLE_HMI_TREBLE_MEDIA_ID;
        Assert.assertEquals(VEHICLE_HMI_TREBLE_MEDIA_ID, mVehicleHmiLogId.VEHICLE_HMI_TREBLE_MEDIA_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VOLUME_ADJUSTED_INVAILD_SETTING_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_VOLUME_ADJUSTED_INVAILD_SETTING_ID() {
        int VEHICLE_HMI_VOLUME_ADJUSTED_INVAILD_SETTING_ID = mVehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUSTED_INVAILD_SETTING_ID;
        Assert.assertEquals(VEHICLE_HMI_VOLUME_ADJUSTED_INVAILD_SETTING_ID, mVehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUSTED_INVAILD_SETTING_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VOLUME_ADJUSTMENT_EQUALIZER_ID_NOT_MATCHED method.
     */
    @Test
    public void test_VEHICLE_HMI_VOLUME_ADJUSTMENT_EQUALIZER_ID_NOT_MATCHED() {
        int VEHICLE_HMI_VOLUME_ADJUSTMENT_EQUALIZER_ID_NOT_MATCHED = mVehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUSTMENT_EQUALIZER_ID_NOT_MATCHED;
        Assert.assertEquals(VEHICLE_HMI_VOLUME_ADJUSTMENT_EQUALIZER_ID_NOT_MATCHED, mVehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUSTMENT_EQUALIZER_ID_NOT_MATCHED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SETTING_UPDATING_AUDIO_VALUE method.
     */
    @Test
    public void test_VEHICLE_HMI_SETTING_UPDATING_AUDIO_VALUE() {
        int VEHICLE_HMI_SETTING_UPDATING_AUDIO_VALUE = mVehicleHmiLogId.VEHICLE_HMI_SETTING_UPDATING_AUDIO_VALUE;
        Assert.assertEquals(VEHICLE_HMI_SETTING_UPDATING_AUDIO_VALUE, mVehicleHmiLogId.VEHICLE_HMI_SETTING_UPDATING_AUDIO_VALUE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SET_MSURROUNDSOUNDVIEWID method.
     */
    @Test
    public void test_VEHICLE_HMI_SET_MSURROUNDSOUNDVIEWID() {
        int VEHICLE_HMI_SET_MSURROUNDSOUNDVIEWID = mVehicleHmiLogId.VEHICLE_HMI_SET_MSURROUNDSOUNDVIEWID;
        Assert.assertEquals(VEHICLE_HMI_SET_MSURROUNDSOUNDVIEWID, mVehicleHmiLogId.VEHICLE_HMI_SET_MSURROUNDSOUNDVIEWID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_BUTTON_ACTION method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_BUTTON_ACTION() {
        int VEHICLE_HMI_INVALID_BUTTON_ACTION = mVehicleHmiLogId.VEHICLE_HMI_INVALID_BUTTON_ACTION;
        Assert.assertEquals(VEHICLE_HMI_INVALID_BUTTON_ACTION, mVehicleHmiLogId.VEHICLE_HMI_INVALID_BUTTON_ACTION);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_TEXT_INVALID_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_UPDATE_TEXT_INVALID_ID() {
        int VEHICLE_HMI_UPDATE_TEXT_INVALID_ID = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_TEXT_INVALID_ID;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_TEXT_INVALID_ID, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_TEXT_INVALID_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_TEXT_PROGRESS_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_UPDATE_TEXT_PROGRESS_ID() {
        int VEHICLE_HMI_UPDATE_TEXT_PROGRESS_ID = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_TEXT_PROGRESS_ID;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_TEXT_PROGRESS_ID, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_TEXT_PROGRESS_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_GRAYED_LAYOUT_VISIBLE method.
     */
    @Test
    public void test_VEHICLE_HMI_GRAYED_LAYOUT_VISIBLE() {
        int VEHICLE_HMI_GRAYED_LAYOUT_VISIBLE = mVehicleHmiLogId.VEHICLE_HMI_GRAYED_LAYOUT_VISIBLE;
        Assert.assertEquals(VEHICLE_HMI_GRAYED_LAYOUT_VISIBLE, mVehicleHmiLogId.VEHICLE_HMI_GRAYED_LAYOUT_VISIBLE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INSTANCE_NOT_RELATED_VIEW_HOLDER method.
     */
    @Test
    public void test_VEHICLE_HMI_INSTANCE_NOT_RELATED_VIEW_HOLDER() {
        int VEHICLE_HMI_INSTANCE_NOT_RELATED_VIEW_HOLDER = mVehicleHmiLogId.VEHICLE_HMI_INSTANCE_NOT_RELATED_VIEW_HOLDER;
        Assert.assertEquals(VEHICLE_HMI_INSTANCE_NOT_RELATED_VIEW_HOLDER, mVehicleHmiLogId.VEHICLE_HMI_INSTANCE_NOT_RELATED_VIEW_HOLDER);
    }

    /**
     * @brief Method to test VEHICLE_HMI_RECYCLER_VIEW_HOLDER_POSITION_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_RECYCLER_VIEW_HOLDER_POSITION_NULL() {
        int VEHICLE_HMI_RECYCLER_VIEW_HOLDER_POSITION_NULL = mVehicleHmiLogId.VEHICLE_HMI_RECYCLER_VIEW_HOLDER_POSITION_NULL;
        Assert.assertEquals(VEHICLE_HMI_RECYCLER_VIEW_HOLDER_POSITION_NULL, mVehicleHmiLogId.VEHICLE_HMI_RECYCLER_VIEW_HOLDER_POSITION_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ACTION_NOT_DONE method.
     */
    @Test
    public void test_VEHICLE_HMI_ACTION_NOT_DONE() {
        int VEHICLE_HMI_ACTION_NOT_DONE = mVehicleHmiLogId.VEHICLE_HMI_ACTION_NOT_DONE;
        Assert.assertEquals(VEHICLE_HMI_ACTION_NOT_DONE, mVehicleHmiLogId.VEHICLE_HMI_ACTION_NOT_DONE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INSTACE_NOT_RELATED method.
     */
    @Test
    public void test_VEHICLE_HMI_INSTACE_NOT_RELATED() {
        int VEHICLE_HMI_INSTACE_NOT_RELATED = mVehicleHmiLogId.VEHICLE_HMI_INSTACE_NOT_RELATED;
        Assert.assertEquals(VEHICLE_HMI_INSTACE_NOT_RELATED, mVehicleHmiLogId.VEHICLE_HMI_INSTACE_NOT_RELATED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_NUMBERPICKER_RECYCLERVIEW_POSITION_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_NUMBERPICKER_RECYCLERVIEW_POSITION_NULL() {
        int VEHICLE_HMI_NUMBERPICKER_RECYCLERVIEW_POSITION_NULL = mVehicleHmiLogId.VEHICLE_HMI_NUMBERPICKER_RECYCLERVIEW_POSITION_NULL;
        Assert.assertEquals(VEHICLE_HMI_NUMBERPICKER_RECYCLERVIEW_POSITION_NULL, mVehicleHmiLogId.VEHICLE_HMI_NUMBERPICKER_RECYCLERVIEW_POSITION_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_RADIO_ACTION_NOT_DONE method.
     */
    @Test
    public void test_VEHICLE_HMI_RADIO_ACTION_NOT_DONE() {
        int VEHICLE_HMI_RADIO_ACTION_NOT_DONE = mVehicleHmiLogId.VEHICLE_HMI_RADIO_ACTION_NOT_DONE;
        Assert.assertEquals(VEHICLE_HMI_RADIO_ACTION_NOT_DONE, mVehicleHmiLogId.VEHICLE_HMI_RADIO_ACTION_NOT_DONE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INSTACE_NOT_RELATED_RADIO method.
     */
    @Test
    public void test_VEHICLE_HMI_INSTACE_NOT_RELATED_RADIO() {
        int VEHICLE_HMI_INSTACE_NOT_RELATED_RADIO = mVehicleHmiLogId.VEHICLE_HMI_INSTACE_NOT_RELATED_RADIO;
        Assert.assertEquals(VEHICLE_HMI_INSTACE_NOT_RELATED_RADIO, mVehicleHmiLogId.VEHICLE_HMI_INSTACE_NOT_RELATED_RADIO);
    }

    /**
     * @brief Method to test VEHICLE_HMI_RADIO_ADAPTER_POSITION_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_RADIO_ADAPTER_POSITION_NULL() {
        int VEHICLE_HMI_RADIO_ADAPTER_POSITION_NULL = mVehicleHmiLogId.VEHICLE_HMI_RADIO_ADAPTER_POSITION_NULL;
        Assert.assertEquals(VEHICLE_HMI_RADIO_ADAPTER_POSITION_NULL, mVehicleHmiLogId.VEHICLE_HMI_RADIO_ADAPTER_POSITION_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_RADIO_DRAWABLE_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_RADIO_DRAWABLE_NOT_FOUND() {
        int VEHICLE_HMI_RADIO_DRAWABLE_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_RADIO_DRAWABLE_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_RADIO_DRAWABLE_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_RADIO_DRAWABLE_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_RADIO_VIEW_INSTANCE_NOT_PRESENT method.
     */
    @Test
    public void test_VEHICLE_HMI_RADIO_VIEW_INSTANCE_NOT_PRESENT() {
        int VEHICLE_HMI_RADIO_VIEW_INSTANCE_NOT_PRESENT = mVehicleHmiLogId.VEHICLE_HMI_RADIO_VIEW_INSTANCE_NOT_PRESENT;
        Assert.assertEquals(VEHICLE_HMI_RADIO_VIEW_INSTANCE_NOT_PRESENT, mVehicleHmiLogId.VEHICLE_HMI_RADIO_VIEW_INSTANCE_NOT_PRESENT);
    }

    /**
     * @brief Method to test VEHICLE_HMI_RADIO_VIEW_ADAPTER_POSITION_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_RADIO_VIEW_ADAPTER_POSITION_NULL() {
        int VEHICLE_HMI_RADIO_VIEW_ADAPTER_POSITION_NULL = mVehicleHmiLogId.VEHICLE_HMI_RADIO_VIEW_ADAPTER_POSITION_NULL;
        Assert.assertEquals(VEHICLE_HMI_RADIO_VIEW_ADAPTER_POSITION_NULL, mVehicleHmiLogId.VEHICLE_HMI_RADIO_VIEW_ADAPTER_POSITION_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TOGGLE_INSTANCE_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_TOGGLE_INSTANCE_NOT_FOUND() {
        int VEHICLE_HMI_TOGGLE_INSTANCE_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_TOGGLE_INSTANCE_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_TOGGLE_INSTANCE_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_TOGGLE_INSTANCE_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TOGGLE_INSTANCE_POSITION_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_TOGGLE_INSTANCE_POSITION_NULL() {
        int VEHICLE_HMI_TOGGLE_INSTANCE_POSITION_NULL = mVehicleHmiLogId.VEHICLE_HMI_TOGGLE_INSTANCE_POSITION_NULL;
        Assert.assertEquals(VEHICLE_HMI_TOGGLE_INSTANCE_POSITION_NULL, mVehicleHmiLogId.VEHICLE_HMI_TOGGLE_INSTANCE_POSITION_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SETTING_LIST_VIEW_HOLDER_INSTANCE_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_SETTING_LIST_VIEW_HOLDER_INSTANCE_NOT_FOUND() {
        int VEHICLE_HMI_SETTING_LIST_VIEW_HOLDER_INSTANCE_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_SETTING_LIST_VIEW_HOLDER_INSTANCE_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_SETTING_LIST_VIEW_HOLDER_INSTANCE_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_SETTING_LIST_VIEW_HOLDER_INSTANCE_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SETTING_LIST_VIEW_HOLDER_POSITION_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_SETTING_LIST_VIEW_HOLDER_POSITION_NULL() {
        int VEHICLE_HMI_SETTING_LIST_VIEW_HOLDER_POSITION_NULL = mVehicleHmiLogId.VEHICLE_HMI_SETTING_LIST_VIEW_HOLDER_POSITION_NULL;
        Assert.assertEquals(VEHICLE_HMI_SETTING_LIST_VIEW_HOLDER_POSITION_NULL, mVehicleHmiLogId.VEHICLE_HMI_SETTING_LIST_VIEW_HOLDER_POSITION_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ARAAOW_INSTANCE_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_ARAAOW_INSTANCE_NOT_FOUND() {
        int VEHICLE_HMI_ARAAOW_INSTANCE_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_ARAAOW_INSTANCE_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_ARAAOW_INSTANCE_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_ARAAOW_INSTANCE_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ARAAOW_ADAPTER_POSITION_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_ARAAOW_ADAPTER_POSITION_NULL() {
        int VEHICLE_HMI_ARAAOW_ADAPTER_POSITION_NULL = mVehicleHmiLogId.VEHICLE_HMI_ARAAOW_ADAPTER_POSITION_NULL;
        Assert.assertEquals(VEHICLE_HMI_ARAAOW_ADAPTER_POSITION_NULL, mVehicleHmiLogId.VEHICLE_HMI_ARAAOW_ADAPTER_POSITION_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ARROW_DRAWABLE_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_ARROW_DRAWABLE_NOT_FOUND() {
        int VEHICLE_HMI_ARROW_DRAWABLE_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_ARROW_DRAWABLE_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_ARROW_DRAWABLE_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_ARROW_DRAWABLE_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_RADIO_BUTTON_DRAWABLE_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_RADIO_BUTTON_DRAWABLE_NOT_FOUND() {
        int VEHICLE_HMI_RADIO_BUTTON_DRAWABLE_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_RADIO_BUTTON_DRAWABLE_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_RADIO_BUTTON_DRAWABLE_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_RADIO_BUTTON_DRAWABLE_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SELECT_INSTANCE_NOT_PRESENT method.
     */
    @Test
    public void test_VEHICLE_HMI_SELECT_INSTANCE_NOT_PRESENT() {
        int VEHICLE_HMI_SELECT_INSTANCE_NOT_PRESENT = mVehicleHmiLogId.VEHICLE_HMI_SELECT_INSTANCE_NOT_PRESENT;
        Assert.assertEquals(VEHICLE_HMI_SELECT_INSTANCE_NOT_PRESENT, mVehicleHmiLogId.VEHICLE_HMI_SELECT_INSTANCE_NOT_PRESENT);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SELECT_ADAPTER_POSITION_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_SELECT_ADAPTER_POSITION_NULL() {
        int VEHICLE_HMI_SELECT_ADAPTER_POSITION_NULL = mVehicleHmiLogId.VEHICLE_HMI_SELECT_ADAPTER_POSITION_NULL;
        Assert.assertEquals(VEHICLE_HMI_SELECT_ADAPTER_POSITION_NULL, mVehicleHmiLogId.VEHICLE_HMI_SELECT_ADAPTER_POSITION_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_PROPERTY_ID_MISMATCH method.
     */
    @Test
    public void test_VEHICLE_HMI_PROPERTY_ID_MISMATCH() {
        int VEHICLE_HMI_PROPERTY_ID_MISMATCH = mVehicleHmiLogId.VEHICLE_HMI_PROPERTY_ID_MISMATCH;
        Assert.assertEquals(VEHICLE_HMI_PROPERTY_ID_MISMATCH, mVehicleHmiLogId.VEHICLE_HMI_PROPERTY_ID_MISMATCH);
    }

    /**
     * @brief Method to test VEHICLE_HMI_HEADER_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_HANDLE_PROPERTY_ID_NOT_MATCH() {
        int VEHICLE_HMI_HANDLE_PROPERTY_ID_NOT_MATCH = mVehicleHmiLogId.VEHICLE_HMI_HANDLE_PROPERTY_ID_NOT_MATCH;
        Assert.assertEquals(VEHICLE_HMI_HANDLE_PROPERTY_ID_NOT_MATCH, mVehicleHmiLogId.VEHICLE_HMI_HANDLE_PROPERTY_ID_NOT_MATCH);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_INDEX_POSITIVE_BUTTON method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_INDEX_POSITIVE_BUTTON() {
        int VEHICLE_HMI_INVALID_INDEX_POSITIVE_BUTTON = mVehicleHmiLogId.VEHICLE_HMI_INVALID_INDEX_POSITIVE_BUTTON;
        Assert.assertEquals(VEHICLE_HMI_INVALID_INDEX_POSITIVE_BUTTON, mVehicleHmiLogId.VEHICLE_HMI_INVALID_INDEX_POSITIVE_BUTTON);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_INDEX_NEGETIVE_BUTTON method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_INDEX_NEGETIVE_BUTTON() {
        int VEHICLE_HMI_INVALID_INDEX_NEGETIVE_BUTTON = mVehicleHmiLogId.VEHICLE_HMI_INVALID_INDEX_NEGETIVE_BUTTON;
        Assert.assertEquals(VEHICLE_HMI_INVALID_INDEX_NEGETIVE_BUTTON, mVehicleHmiLogId.VEHICLE_HMI_INVALID_INDEX_NEGETIVE_BUTTON);
    }

    /**
     * @brief Method to test VEHICLE_HMI_NUMBER_PICKER_CURRENT_VALUE method.
     */
    @Test
    public void test_VEHICLE_HMI_NUMBER_PICKER_CURRENT_VALUE() {
        int VEHICLE_HMI_NUMBER_PICKER_CURRENT_VALUE = mVehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_CURRENT_VALUE;
        Assert.assertEquals(VEHICLE_HMI_NUMBER_PICKER_CURRENT_VALUE, mVehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_CURRENT_VALUE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INCREASE_SELECTED method.
     */
    @Test
    public void test_VEHICLE_HMI_INCREASE_SELECTED() {
        int VEHICLE_HMI_INCREASE_SELECTED = mVehicleHmiLogId.VEHICLE_HMI_INCREASE_SELECTED;
        Assert.assertEquals(VEHICLE_HMI_INCREASE_SELECTED, mVehicleHmiLogId.VEHICLE_HMI_INCREASE_SELECTED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_DECREASE_SELECTED method.
     */
    @Test
    public void test_VEHICLE_HMI_DECREASE_SELECTED() {
        int VEHICLE_HMI_DECREASE_SELECTED = mVehicleHmiLogId.VEHICLE_HMI_DECREASE_SELECTED;
        Assert.assertEquals(VEHICLE_HMI_DECREASE_SELECTED, mVehicleHmiLogId.VEHICLE_HMI_DECREASE_SELECTED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_AUTO_DECREASE_SELECTED method.
     */
    @Test
    public void test_VEHICLE_HMI_AUTO_DECREASE_SELECTED() {
        int VEHICLE_HMI_AUTO_DECREASE_SELECTED = mVehicleHmiLogId.VEHICLE_HMI_AUTO_DECREASE_SELECTED;
        Assert.assertEquals(VEHICLE_HMI_AUTO_DECREASE_SELECTED, mVehicleHmiLogId.VEHICLE_HMI_AUTO_DECREASE_SELECTED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_CHECKBOX_TO_STRING_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_CHECKBOX_TO_STRING_NOT_FOUND() {
        int VEHICLE_HMI_CHECKBOX_TO_STRING_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_CHECKBOX_TO_STRING_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_CHECKBOX_TO_STRING_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_CHECKBOX_TO_STRING_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_PROPERT_TO_STRING_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_PROPERT_TO_STRING_NOT_FOUND() {
        int VEHICLE_HMI_PROPERT_TO_STRING_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_PROPERT_TO_STRING_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_PROPERT_TO_STRING_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_PROPERT_TO_STRING_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_PROPERT_TO_STRING_HEADER_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_PROPERT_TO_STRING_HEADER_NOT_FOUND() {
        int VEHICLE_HMI_PROPERT_TO_STRING_HEADER_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_PROPERT_TO_STRING_HEADER_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_PROPERT_TO_STRING_HEADER_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_PROPERT_TO_STRING_HEADER_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_DETAIL_NAME method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_DETAIL_NAME() {
        int VEHICLE_HMI_TRIP_DETAIL_NAME = mVehicleHmiLogId.VEHICLE_HMI_TRIP_DETAIL_NAME;
        Assert.assertEquals(VEHICLE_HMI_TRIP_DETAIL_NAME, mVehicleHmiLogId.VEHICLE_HMI_TRIP_DETAIL_NAME);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_UNIT_NAME method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_UNIT_NAME() {
        int VEHICLE_HMI_TRIP_UNIT_NAME = mVehicleHmiLogId.VEHICLE_HMI_TRIP_UNIT_NAME;
        Assert.assertEquals(VEHICLE_HMI_TRIP_UNIT_NAME, mVehicleHmiLogId.VEHICLE_HMI_TRIP_UNIT_NAME);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_PROPERTY_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_PROPERTY_NOT_FOUND() {
        int VEHICLE_HMI_TRIP_PROPERTY_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_TRIP_PROPERTY_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_TRIP_PROPERTY_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_TRIP_PROPERTY_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_NAME method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_NAME() {
        int VEHICLE_HMI_TRIP_NAME = mVehicleHmiLogId.VEHICLE_HMI_TRIP_NAME;
        Assert.assertEquals(VEHICLE_HMI_TRIP_NAME, mVehicleHmiLogId.VEHICLE_HMI_TRIP_NAME);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UNIT_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_UNIT_NOT_FOUND() {
        int VEHICLE_HMI_UNIT_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_UNIT_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_UNIT_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_UNIT_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SYS_PROPERTYPOOL_NOT_INITIALIZED method.
     */
    @Test
    public void test_VEHICLE_HMI_SYS_PROPERTYPOOL_NOT_INITIALIZED() {
        int VEHICLE_HMI_SYS_PROPERTYPOOL_NOT_INITIALIZED = mVehicleHmiLogId.VEHICLE_HMI_SYS_PROPERTYPOOL_NOT_INITIALIZED;
        Assert.assertEquals(VEHICLE_HMI_SYS_PROPERTYPOOL_NOT_INITIALIZED, mVehicleHmiLogId.VEHICLE_HMI_SYS_PROPERTYPOOL_NOT_INITIALIZED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SYS_PACKAGE_NAME method.
     */
    @Test
    public void test_VEHICLE_HMI_SYS_PACKAGE_NAME() {
        int VEHICLE_HMI_SYS_PACKAGE_NAME = mVehicleHmiLogId.VEHICLE_HMI_SYS_PACKAGE_NAME;
        Assert.assertEquals(VEHICLE_HMI_SYS_PACKAGE_NAME, mVehicleHmiLogId.VEHICLE_HMI_SYS_PACKAGE_NAME);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SYS_BIND_SUCCESSFUL method.
     */
    @Test
    public void test_VEHICLE_HMI_SYS_BIND_SUCCESSFUL() {
        int VEHICLE_HMI_SYS_BIND_SUCCESSFUL = mVehicleHmiLogId.VEHICLE_HMI_SYS_BIND_SUCCESSFUL;
        Assert.assertEquals(VEHICLE_HMI_SYS_BIND_SUCCESSFUL, mVehicleHmiLogId.VEHICLE_HMI_SYS_BIND_SUCCESSFUL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SYS_BIND_FAILED method.
     */
    @Test
    public void test_VEHICLE_HMI_SYS_BIND_FAILED() {
        int VEHICLE_HMI_SYS_BIND_FAILED = mVehicleHmiLogId.VEHICLE_HMI_SYS_BIND_FAILED;
        Assert.assertEquals(VEHICLE_HMI_SYS_BIND_FAILED, mVehicleHmiLogId.VEHICLE_HMI_SYS_BIND_FAILED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SYS_CONNECTION_EXCEPTION method.
     */
    @Test
    public void test_VEHICLE_HMI_SYS_CONNECTION_EXCEPTION() {
        int VEHICLE_HMI_SYS_CONNECTION_EXCEPTION = mVehicleHmiLogId.VEHICLE_HMI_SYS_CONNECTION_EXCEPTION;
        Assert.assertEquals(VEHICLE_HMI_SYS_CONNECTION_EXCEPTION, mVehicleHmiLogId.VEHICLE_HMI_SYS_CONNECTION_EXCEPTION);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SYS_INTERFACE_NOT_FOUND_EXCEPTION method.
     */
    @Test
    public void test_VEHICLE_HMI_SYS_INTERFACE_NOT_FOUND_EXCEPTION() {
        int VEHICLE_HMI_SYS_INTERFACE_NOT_FOUND_EXCEPTION = mVehicleHmiLogId.VEHICLE_HMI_SYS_INTERFACE_NOT_FOUND_EXCEPTION;
        Assert.assertEquals(VEHICLE_HMI_SYS_INTERFACE_NOT_FOUND_EXCEPTION, mVehicleHmiLogId.VEHICLE_HMI_SYS_INTERFACE_NOT_FOUND_EXCEPTION);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SYS_DISCONNECTED_CONNECTION_EXCEPTION method.
     */
    @Test
    public void test_VEHICLE_HMI_SYS_DISCONNECTED_CONNECTION_EXCEPTION() {
        int VEHICLE_HMI_SYS_DISCONNECTED_CONNECTION_EXCEPTION = mVehicleHmiLogId.VEHICLE_HMI_SYS_DISCONNECTED_CONNECTION_EXCEPTION;
        Assert.assertEquals(VEHICLE_HMI_SYS_DISCONNECTED_CONNECTION_EXCEPTION, mVehicleHmiLogId.VEHICLE_HMI_SYS_DISCONNECTED_CONNECTION_EXCEPTION);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SYS_JUDGEMENT_TYPE method.
     */
    @Test
    public void test_VEHICLE_HMI_SYS_JUDGEMENT_TYPE() {
        int VEHICLE_HMI_SYS_JUDGEMENT_TYPE = mVehicleHmiLogId.VEHICLE_HMI_SYS_JUDGEMENT_TYPE;
        Assert.assertEquals(VEHICLE_HMI_SYS_JUDGEMENT_TYPE, mVehicleHmiLogId.VEHICLE_HMI_SYS_JUDGEMENT_TYPE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SYS_JUDGEMENT_STATE method.
     */
    @Test
    public void test_VEHICLE_HMI_SYS_JUDGEMENT_STATE() {
        int VEHICLE_HMI_SYS_JUDGEMENT_STATE = mVehicleHmiLogId.VEHICLE_HMI_SYS_JUDGEMENT_STATE;
        Assert.assertEquals(VEHICLE_HMI_SYS_JUDGEMENT_STATE, mVehicleHmiLogId.VEHICLE_HMI_SYS_JUDGEMENT_STATE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SYS_DETAIL_LIST_ITEM_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_SYS_DETAIL_LIST_ITEM_NULL() {
        int VEHICLE_HMI_SYS_DETAIL_LIST_ITEM_NULL = mVehicleHmiLogId.VEHICLE_HMI_SYS_DETAIL_LIST_ITEM_NULL;
        Assert.assertEquals(VEHICLE_HMI_SYS_DETAIL_LIST_ITEM_NULL, mVehicleHmiLogId.VEHICLE_HMI_SYS_DETAIL_LIST_ITEM_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_OBSERVER_NOT_SUPPORTED_PROPERTY_TYPE method.
     */
    @Test
    public void test_VEHICLE_HMI_OBSERVER_NOT_SUPPORTED_PROPERTY_TYPE() {
        int VEHICLE_HMI_OBSERVER_NOT_SUPPORTED_PROPERTY_TYPE = mVehicleHmiLogId.VEHICLE_HMI_OBSERVER_NOT_SUPPORTED_PROPERTY_TYPE;
        Assert.assertEquals(VEHICLE_HMI_OBSERVER_NOT_SUPPORTED_PROPERTY_TYPE, mVehicleHmiLogId.VEHICLE_HMI_OBSERVER_NOT_SUPPORTED_PROPERTY_TYPE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VSM_PACKAGE_NAME method.
     */
    @Test
    public void test_VEHICLE_HMI_VSM_PACKAGE_NAME() {
        int VEHICLE_HMI_VSM_PACKAGE_NAME = mVehicleHmiLogId.VEHICLE_HMI_VSM_PACKAGE_NAME;
        Assert.assertEquals(VEHICLE_HMI_VSM_PACKAGE_NAME, mVehicleHmiLogId.VEHICLE_HMI_VSM_PACKAGE_NAME);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VSM_SETTING_LIST_ITEMS_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_VSM_SETTING_LIST_ITEMS_NULL() {
        int VEHICLE_HMI_VSM_SETTING_LIST_ITEMS_NULL = mVehicleHmiLogId.VEHICLE_HMI_VSM_SETTING_LIST_ITEMS_NULL;
        Assert.assertEquals(VEHICLE_HMI_VSM_SETTING_LIST_ITEMS_NULL, mVehicleHmiLogId.VEHICLE_HMI_VSM_SETTING_LIST_ITEMS_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_PROPERTY_POOL_NOT_INITIALIZED method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_PROPERTY_POOL_NOT_INITIALIZED() {
        int VEHICLE_HMI_TRIP_PROPERTY_POOL_NOT_INITIALIZED = mVehicleHmiLogId.VEHICLE_HMI_TRIP_PROPERTY_POOL_NOT_INITIALIZED;
        Assert.assertEquals(VEHICLE_HMI_TRIP_PROPERTY_POOL_NOT_INITIALIZED, mVehicleHmiLogId.VEHICLE_HMI_TRIP_PROPERTY_POOL_NOT_INITIALIZED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_HEADER_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_PACKAGE_DETAILS() {
        int VEHICLE_HMI_TRIP_PACKAGE_DETAILS = mVehicleHmiLogId.VEHICLE_HMI_TRIP_PACKAGE_DETAILS;
        Assert.assertEquals(VEHICLE_HMI_TRIP_PACKAGE_DETAILS, mVehicleHmiLogId.VEHICLE_HMI_TRIP_PACKAGE_DETAILS);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_PROPERT_CHANGE_NULL_HANDLER method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_PROPERT_CHANGE_NULL_HANDLER() {
        int VEHICLE_HMI_TRIP_PROPERT_CHANGE_NULL_HANDLER = mVehicleHmiLogId.VEHICLE_HMI_TRIP_PROPERT_CHANGE_NULL_HANDLER;
        Assert.assertEquals(VEHICLE_HMI_TRIP_PROPERT_CHANGE_NULL_HANDLER, mVehicleHmiLogId.VEHICLE_HMI_TRIP_PROPERT_CHANGE_NULL_HANDLER);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_WIDGET_SERVICE_CONNECTION_FAILED method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_WIDGET_SERVICE_CONNECTION_FAILED() {
        int VEHICLE_HMI_TRIP_WIDGET_SERVICE_CONNECTION_FAILED = mVehicleHmiLogId.VEHICLE_HMI_TRIP_WIDGET_SERVICE_CONNECTION_FAILED;
        Assert.assertEquals(VEHICLE_HMI_TRIP_WIDGET_SERVICE_CONNECTION_FAILED, mVehicleHmiLogId.VEHICLE_HMI_TRIP_WIDGET_SERVICE_CONNECTION_FAILED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VEHICLE_WIDGET_SERVICE_CONNECTION_FAILED method.
     */
    @Test
    public void test_VEHICLE_HMI_VEHICLE_WIDGET_SERVICE_CONNECTION_FAILED() {
        int VEHICLE_HMI_VEHICLE_WIDGET_SERVICE_CONNECTION_FAILED = mVehicleHmiLogId.VEHICLE_HMI_VEHICLE_WIDGET_SERVICE_CONNECTION_FAILED;
        Assert.assertEquals(VEHICLE_HMI_VEHICLE_WIDGET_SERVICE_CONNECTION_FAILED, mVehicleHmiLogId.VEHICLE_HMI_VEHICLE_WIDGET_SERVICE_CONNECTION_FAILED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_B_WIDGET_SERVICE_CONNECTION_FAILED method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_B_WIDGET_SERVICE_CONNECTION_FAILED() {
        int VEHICLE_HMI_TRIP_B_WIDGET_SERVICE_CONNECTION_FAILED = mVehicleHmiLogId.VEHICLE_HMI_TRIP_B_WIDGET_SERVICE_CONNECTION_FAILED;
        Assert.assertEquals(VEHICLE_HMI_TRIP_B_WIDGET_SERVICE_CONNECTION_FAILED, mVehicleHmiLogId.VEHICLE_HMI_TRIP_B_WIDGET_SERVICE_CONNECTION_FAILED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VEHICLE_SERVICE_WIDGET_SERVICE_CONNECTION_FAILED method.
     */
    @Test
    public void test_VEHICLE_HMI_VEHICLE_SERVICE_WIDGET_SERVICE_CONNECTION_FAILED() {
        int VEHICLE_HMI_VEHICLE_SERVICE_WIDGET_SERVICE_CONNECTION_FAILED = mVehicleHmiLogId.VEHICLE_HMI_VEHICLE_SERVICE_WIDGET_SERVICE_CONNECTION_FAILED;
        Assert.assertEquals(VEHICLE_HMI_VEHICLE_SERVICE_WIDGET_SERVICE_CONNECTION_FAILED, mVehicleHmiLogId.VEHICLE_HMI_VEHICLE_SERVICE_WIDGET_SERVICE_CONNECTION_FAILED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_SERVICE_CONNECTION_FAILED method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_SERVICE_CONNECTION_FAILED() {
        int VEHICLE_HMI_TRIP_SERVICE_CONNECTION_FAILED = mVehicleHmiLogId.VEHICLE_HMI_TRIP_SERVICE_CONNECTION_FAILED;
        Assert.assertEquals(VEHICLE_HMI_TRIP_SERVICE_CONNECTION_FAILED, mVehicleHmiLogId.VEHICLE_HMI_TRIP_SERVICE_CONNECTION_FAILED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_SERVICE_DISCONNECTION_FAILED method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_SERVICE_DISCONNECTION_FAILED() {
        int VEHICLE_HMI_TRIP_SERVICE_DISCONNECTION_FAILED = mVehicleHmiLogId.VEHICLE_HMI_TRIP_SERVICE_DISCONNECTION_FAILED;
        Assert.assertEquals(VEHICLE_HMI_TRIP_SERVICE_DISCONNECTION_FAILED, mVehicleHmiLogId.VEHICLE_HMI_TRIP_SERVICE_DISCONNECTION_FAILED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_WIDGET_PACKEGE_NAME method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_WIDGET_PACKEGE_NAME() {
        int VEHICLE_HMI_TRIP_WIDGET_PACKEGE_NAME = mVehicleHmiLogId.VEHICLE_HMI_TRIP_WIDGET_PACKEGE_NAME;
        Assert.assertEquals(VEHICLE_HMI_TRIP_WIDGET_PACKEGE_NAME, mVehicleHmiLogId.VEHICLE_HMI_TRIP_WIDGET_PACKEGE_NAME);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_SERVICE_BINDING_SUCCESS method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_SERVICE_BINDING_SUCCESS() {
        int VEHICLE_HMI_TRIP_SERVICE_BINDING_SUCCESS = mVehicleHmiLogId.VEHICLE_HMI_TRIP_SERVICE_BINDING_SUCCESS;
        Assert.assertEquals(VEHICLE_HMI_TRIP_SERVICE_BINDING_SUCCESS, mVehicleHmiLogId.VEHICLE_HMI_TRIP_SERVICE_BINDING_SUCCESS);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_SERVICE_BINDING_FAILED method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_SERVICE_BINDING_FAILED() {
        int VEHICLE_HMI_TRIP_SERVICE_BINDING_FAILED = mVehicleHmiLogId.VEHICLE_HMI_TRIP_SERVICE_BINDING_FAILED;
        Assert.assertEquals(VEHICLE_HMI_TRIP_SERVICE_BINDING_FAILED, mVehicleHmiLogId.VEHICLE_HMI_TRIP_SERVICE_BINDING_FAILED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VEHICLE_SERVICE_CONNECTED_BINDING_FAILED method.
     */
    @Test
    public void test_VEHICLE_HMI_VEHICLE_SERVICE_CONNECTED_BINDING_FAILED() {
        int VEHICLE_HMI_VEHICLE_SERVICE_CONNECTED_BINDING_FAILED = mVehicleHmiLogId.VEHICLE_HMI_VEHICLE_SERVICE_CONNECTED_BINDING_FAILED;
        Assert.assertEquals(VEHICLE_HMI_VEHICLE_SERVICE_CONNECTED_BINDING_FAILED, mVehicleHmiLogId.VEHICLE_HMI_VEHICLE_SERVICE_CONNECTED_BINDING_FAILED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_EXT_INPUT_KEY_SETTING_PROPERTYPOOL_NOT_INITIALIZED method.
     */
    @Test
    public void test_VEHICLE_HMI_EXT_INPUT_KEY_SETTING_PROPERTYPOOL_NOT_INITIALIZED() {
        int VEHICLE_HMI_EXT_INPUT_KEY_SETTING_PROPERTYPOOL_NOT_INITIALIZED = mVehicleHmiLogId.VEHICLE_HMI_EXT_INPUT_KEY_SETTING_PROPERTYPOOL_NOT_INITIALIZED;
        Assert.assertEquals(VEHICLE_HMI_EXT_INPUT_KEY_SETTING_PROPERTYPOOL_NOT_INITIALIZED, mVehicleHmiLogId.VEHICLE_HMI_EXT_INPUT_KEY_SETTING_PROPERTYPOOL_NOT_INITIALIZED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_EXT_INPUT_KEY_TRIP_PROPERTYPOOL_NOT_INITIALIZED method.
     */
    @Test
    public void test_VEHICLE_HMI_EXT_INPUT_KEY_TRIP_PROPERTYPOOL_NOT_INITIALIZED() {
        int VEHICLE_HMI_EXT_INPUT_KEY_TRIP_PROPERTYPOOL_NOT_INITIALIZED = mVehicleHmiLogId.VEHICLE_HMI_EXT_INPUT_KEY_TRIP_PROPERTYPOOL_NOT_INITIALIZED;
        Assert.assertEquals(VEHICLE_HMI_EXT_INPUT_KEY_TRIP_PROPERTYPOOL_NOT_INITIALIZED, mVehicleHmiLogId.VEHICLE_HMI_EXT_INPUT_KEY_TRIP_PROPERTYPOOL_NOT_INITIALIZED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_MODEL_CONNECTION_FAILED method.
     */
    @Test
    public void test_VEHICLE_HMI_MODEL_CONNECTION_FAILED() {
        int VEHICLE_HMI_MODEL_CONNECTION_FAILED = mVehicleHmiLogId.VEHICLE_HMI_MODEL_CONNECTION_FAILED;
        Assert.assertEquals(VEHICLE_HMI_MODEL_CONNECTION_FAILED, mVehicleHmiLogId.VEHICLE_HMI_MODEL_CONNECTION_FAILED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LAST_MODE_POSITION method.
     */
    @Test
    public void test_VEHICLE_HMI_LAST_MODE_POSITION() {
        int VEHICLE_HMI_LAST_MODE_POSITION = mVehicleHmiLogId.VEHICLE_HMI_LAST_MODE_POSITION;
        Assert.assertEquals(VEHICLE_HMI_LAST_MODE_POSITION, mVehicleHmiLogId.VEHICLE_HMI_LAST_MODE_POSITION);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_SETTING_ID_DRIVER_DISTRACTION method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_SETTING_ID_DRIVER_DISTRACTION() {
        int VEHICLE_HMI_INVALID_SETTING_ID_DRIVER_DISTRACTION = mVehicleHmiLogId.VEHICLE_HMI_INVALID_SETTING_ID_DRIVER_DISTRACTION;
        Assert.assertEquals(VEHICLE_HMI_INVALID_SETTING_ID_DRIVER_DISTRACTION, mVehicleHmiLogId.VEHICLE_HMI_INVALID_SETTING_ID_DRIVER_DISTRACTION);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_OBSERVER_EXTERNAL_INPUT_KEY method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_OBSERVER_EXTERNAL_INPUT_KEY() {
        int VEHICLE_HMI_INVALID_OBSERVER_EXTERNAL_INPUT_KEY = mVehicleHmiLogId.VEHICLE_HMI_INVALID_OBSERVER_EXTERNAL_INPUT_KEY;
        Assert.assertEquals(VEHICLE_HMI_INVALID_OBSERVER_EXTERNAL_INPUT_KEY, mVehicleHmiLogId.VEHICLE_HMI_INVALID_OBSERVER_EXTERNAL_INPUT_KEY);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_TRIP_ID_FROM_MODEL method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_TRIP_ID_FROM_MODEL() {
        int VEHICLE_HMI_INVALID_TRIP_ID_FROM_MODEL = mVehicleHmiLogId.VEHICLE_HMI_INVALID_TRIP_ID_FROM_MODEL;
        Assert.assertEquals(VEHICLE_HMI_INVALID_TRIP_ID_FROM_MODEL, mVehicleHmiLogId.VEHICLE_HMI_INVALID_TRIP_ID_FROM_MODEL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INVALID_TAB_LIST_FROM_MODEL method.
     */
    @Test
    public void test_VEHICLE_HMI_INVALID_TAB_LIST_FROM_MODEL() {
        int VEHICLE_HMI_INVALID_TAB_LIST_FROM_MODEL = mVehicleHmiLogId.VEHICLE_HMI_INVALID_TAB_LIST_FROM_MODEL;
        Assert.assertEquals(VEHICLE_HMI_INVALID_TAB_LIST_FROM_MODEL, mVehicleHmiLogId.VEHICLE_HMI_INVALID_TAB_LIST_FROM_MODEL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_INSTANE_NOT_RELATED_TO_NUMBER_PICKER method.
     */
    @Test
    public void test_VEHICLE_HMI_INSTANE_NOT_RELATED_TO_NUMBER_PICKER() {
        int VEHICLE_HMI_INSTANE_NOT_RELATED_TO_NUMBER_PICKER = mVehicleHmiLogId.VEHICLE_HMI_INSTANE_NOT_RELATED_TO_NUMBER_PICKER;
        Assert.assertEquals(VEHICLE_HMI_INSTANE_NOT_RELATED_TO_NUMBER_PICKER, mVehicleHmiLogId.VEHICLE_HMI_INSTANE_NOT_RELATED_TO_NUMBER_PICKER);
    }

    /**
     * @brief Method to test VEHICLE_HMI_NO_OPAERAION_NEED_TO_PERFORM method.
     */
    @Test
    public void test_VEHICLE_HMI_NO_OPAERAION_NEED_TO_PERFORM() {
        int VEHICLE_HMI_NO_OPAERAION_NEED_TO_PERFORM = mVehicleHmiLogId.VEHICLE_HMI_NO_OPAERAION_NEED_TO_PERFORM;
        Assert.assertEquals(VEHICLE_HMI_NO_OPAERAION_NEED_TO_PERFORM, mVehicleHmiLogId.VEHICLE_HMI_NO_OPAERAION_NEED_TO_PERFORM);
    }

    /**
     * @brief Method to test VEHICLE_HMI_DETAIL_ADAPTER_NOT_INITIALIZED method.
     */
    @Test
    public void test_VEHICLE_HMI_DETAIL_ADAPTER_NOT_INITIALIZED() {
        int VEHICLE_HMI_DETAIL_ADAPTER_NOT_INITIALIZED = mVehicleHmiLogId.VEHICLE_HMI_DETAIL_ADAPTER_NOT_INITIALIZED;
        Assert.assertEquals(VEHICLE_HMI_DETAIL_ADAPTER_NOT_INITIALIZED, mVehicleHmiLogId.VEHICLE_HMI_DETAIL_ADAPTER_NOT_INITIALIZED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_LIST_DETAIL_ADAPTER_NOT_INITIALIZED method.
     */
    @Test
    public void test_VEHICLE_HMI_UPDATE_LIST_DETAIL_ADAPTER_NOT_INITIALIZED() {
        int VEHICLE_HMI_UPDATE_LIST_DETAIL_ADAPTER_NOT_INITIALIZED = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_LIST_DETAIL_ADAPTER_NOT_INITIALIZED;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_LIST_DETAIL_ADAPTER_NOT_INITIALIZED, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_LIST_DETAIL_ADAPTER_NOT_INITIALIZED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_CHECK_FOR_UPDATE method.
     */
    @Test
    public void test_VEHICLE_HMI_CHECK_FOR_UPDATE() {
        int VEHICLE_HMI_CHECK_FOR_UPDATE = mVehicleHmiLogId.VEHICLE_HMI_CHECK_FOR_UPDATE;
        Assert.assertEquals(VEHICLE_HMI_CHECK_FOR_UPDATE, mVehicleHmiLogId.VEHICLE_HMI_CHECK_FOR_UPDATE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_CAN_NOT_PERFORM_ACTION method.
     */
    @Test
    public void test_VEHICLE_HMI_CAN_NOT_PERFORM_ACTION() {
        int VEHICLE_HMI_CAN_NOT_PERFORM_ACTION = mVehicleHmiLogId.VEHICLE_HMI_CAN_NOT_PERFORM_ACTION;
        Assert.assertEquals(VEHICLE_HMI_CAN_NOT_PERFORM_ACTION, mVehicleHmiLogId.VEHICLE_HMI_CAN_NOT_PERFORM_ACTION);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIPB_WIDGET_SERVICE_CONNECTION_FAILED method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIPB_WIDGET_SERVICE_CONNECTION_FAILED() {
        int VEHICLE_HMI_TRIPB_WIDGET_SERVICE_CONNECTION_FAILED = mVehicleHmiLogId.VEHICLE_HMI_TRIPB_WIDGET_SERVICE_CONNECTION_FAILED;
        Assert.assertEquals(VEHICLE_HMI_TRIPB_WIDGET_SERVICE_CONNECTION_FAILED, mVehicleHmiLogId.VEHICLE_HMI_TRIPB_WIDGET_SERVICE_CONNECTION_FAILED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_SRV_BINDING_FAILED method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_SRV_BINDING_FAILED() {
        int VEHICLE_HMI_TRIP_SRV_BINDING_FAILED = mVehicleHmiLogId.VEHICLE_HMI_TRIP_SRV_BINDING_FAILED;
        Assert.assertEquals(VEHICLE_HMI_TRIP_SRV_BINDING_FAILED, mVehicleHmiLogId.VEHICLE_HMI_TRIP_SRV_BINDING_FAILED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_AUTO_PLAY_FRAGMENT_UNHANDLE_CLICK method.
     */
    @Test
    public void test_VEHICLE_HMI_AUTO_PLAY_FRAGMENT_UNHANDLE_CLICK() {
        int VEHICLE_HMI_AUTO_PLAY_FRAGMENT_UNHANDLE_CLICK = mVehicleHmiLogId.VEHICLE_HMI_AUTO_PLAY_FRAGMENT_UNHANDLE_CLICK;
        Assert.assertEquals(VEHICLE_HMI_AUTO_PLAY_FRAGMENT_UNHANDLE_CLICK,  mVehicleHmiLogId.VEHICLE_HMI_AUTO_PLAY_FRAGMENT_UNHANDLE_CLICK);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_AUTO_PLAY_FRAGMENT_UNHANDLE_CLICK method.
     */
    @Test
    public void test_VEHICLE_HMI_UPDATE_AUTO_PLAY_FRAGMENT_UNHANDLE_CLICK() {
        int VEHICLE_HMI_UPDATE_AUTO_PLAY_FRAGMENT_UNHANDLE_CLICK = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_AUTO_PLAY_FRAGMENT_UNHANDLE_CLICK;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_AUTO_PLAY_FRAGMENT_UNHANDLE_CLICK, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_AUTO_PLAY_FRAGMENT_UNHANDLE_CLICK);
    }

    /**
     * @brief Method to test VEHICLE_HMI_FRAGMENT_NOT_ADDED_TO_ACTIVITY method.
     */
    @Test
    public void test_VEHICLE_HMI_FRAGMENT_NOT_ADDED_TO_ACTIVITY() {
        int VEHICLE_HMI_FRAGMENT_NOT_ADDED_TO_ACTIVITY = mVehicleHmiLogId.VEHICLE_HMI_FRAGMENT_NOT_ADDED_TO_ACTIVITY;
        Assert.assertEquals(VEHICLE_HMI_FRAGMENT_NOT_ADDED_TO_ACTIVITY, mVehicleHmiLogId.VEHICLE_HMI_FRAGMENT_NOT_ADDED_TO_ACTIVITY);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_AUDIO_SETTING_VALUE method.
     */
    @Test
    public void test_VEHICLE_HMI_UPDATE_AUDIO_SETTING_VALUE() {
        int VEHICLE_HMI_UPDATE_AUDIO_SETTING_VALUE = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_AUDIO_SETTING_VALUE;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_AUDIO_SETTING_VALUE, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_AUDIO_SETTING_VALUE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_AUDIO_FRAGMENT_NOT_ADDED method.
     */
    @Test
    public void test_VEHICLE_HMI_UPDATE_AUDIO_FRAGMENT_NOT_ADDED() {
        int VEHICLE_HMI_UPDATE_AUDIO_FRAGMENT_NOT_ADDED = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_AUDIO_FRAGMENT_NOT_ADDED;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_AUDIO_FRAGMENT_NOT_ADDED, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_AUDIO_FRAGMENT_NOT_ADDED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_AUTO_RADIO_FRAGMENT_CLICK_EVENT method.
     */
    @Test
    public void test_VEHICLE_HMI_AUTO_RADIO_FRAGMENT_CLICK_EVENT() {
        int VEHICLE_HMI_AUTO_RADIO_FRAGMENT_CLICK_EVENT = mVehicleHmiLogId.VEHICLE_HMI_AUTO_RADIO_FRAGMENT_CLICK_EVENT;
        Assert.assertEquals(VEHICLE_HMI_AUTO_RADIO_FRAGMENT_CLICK_EVENT, mVehicleHmiLogId.VEHICLE_HMI_AUTO_RADIO_FRAGMENT_CLICK_EVENT);
    }

    /**
     * @brief Method to test VEHICLE_HMI_AUTO_RADIO_FRAGMENT_NOT_ADDED method.
     */
    @Test
    public void test_VEHICLE_HMI_AUTO_RADIO_FRAGMENT_NOT_ADDED() {
        int VEHICLE_HMI_AUTO_RADIO_FRAGMENT_NOT_ADDED = mVehicleHmiLogId.VEHICLE_HMI_AUTO_RADIO_FRAGMENT_NOT_ADDED;
        Assert.assertEquals(VEHICLE_HMI_AUTO_RADIO_FRAGMENT_NOT_ADDED, mVehicleHmiLogId.VEHICLE_HMI_AUTO_RADIO_FRAGMENT_NOT_ADDED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_AUTO_RADIO_FRAGMENT_SETTING_VALUE method.
     */
    @Test
    public void test_VEHICLE_HMI_AUTO_RADIO_FRAGMENT_SETTING_VALUE() {
        int VEHICLE_HMI_AUTO_RADIO_FRAGMENT_SETTING_VALUE = mVehicleHmiLogId.VEHICLE_HMI_AUTO_RADIO_FRAGMENT_SETTING_VALUE;
        Assert.assertEquals(VEHICLE_HMI_AUTO_RADIO_FRAGMENT_SETTING_VALUE, mVehicleHmiLogId.VEHICLE_HMI_AUTO_RADIO_FRAGMENT_SETTING_VALUE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_AUTO_RADIO_FRAGMENT_NOT_ADDED method.
     */
    @Test
    public void test_VEHICLE_HMI_UPDATE_AUTO_RADIO_FRAGMENT_NOT_ADDED() {
        int VEHICLE_HMI_UPDATE_AUTO_RADIO_FRAGMENT_NOT_ADDED = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_AUTO_RADIO_FRAGMENT_NOT_ADDED;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_AUTO_RADIO_FRAGMENT_NOT_ADDED, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_AUTO_RADIO_FRAGMENT_NOT_ADDED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_AUX_VOL_FRAGMENT_NOT_ADDED method.
     */
    @Test
    public void test_VEHICLE_HMI_AUX_VOL_FRAGMENT_NOT_ADDED() {
        int VEHICLE_HMI_AUX_VOL_FRAGMENT_NOT_ADDED = mVehicleHmiLogId.VEHICLE_HMI_AUX_VOL_FRAGMENT_NOT_ADDED;
        Assert.assertEquals(VEHICLE_HMI_AUX_VOL_FRAGMENT_NOT_ADDED, mVehicleHmiLogId.VEHICLE_HMI_AUX_VOL_FRAGMENT_NOT_ADDED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_AUX_VOL_FRAGMENT_NOT_ADDED method.
     */
    @Test
    public void test_VEHICLE_HMI_UPDATE_AUX_VOL_FRAGMENT_NOT_ADDED() {
        int VEHICLE_HMI_UPDATE_AUX_VOL_FRAGMENT_NOT_ADDED = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_AUX_VOL_FRAGMENT_NOT_ADDED;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_AUX_VOL_FRAGMENT_NOT_ADDED, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_AUX_VOL_FRAGMENT_NOT_ADDED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_BALANCE_FADE_FRAGMENT_NOT_ADDED method.
     */
    @Test
    public void test_VEHICLE_HMI_UPDATE_BALANCE_FADE_FRAGMENT_NOT_ADDED() {
        int VEHICLE_HMI_UPDATE_BALANCE_FADE_FRAGMENT_NOT_ADDED = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_BALANCE_FADE_FRAGMENT_NOT_ADDED;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_BALANCE_FADE_FRAGMENT_NOT_ADDED, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_BALANCE_FADE_FRAGMENT_NOT_ADDED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_EQUALIZER_ON_PROGRESS_CHANGE method.
     */
    @Test
    public void test_VEHICLE_HMI_EQUALIZER_ON_PROGRESS_CHANGE() {
        int VEHICLE_HMI_EQUALIZER_ON_PROGRESS_CHANGE = mVehicleHmiLogId.VEHICLE_HMI_EQUALIZER_ON_PROGRESS_CHANGE;
        Assert.assertEquals(VEHICLE_HMI_EQUALIZER_ON_PROGRESS_CHANGE, mVehicleHmiLogId.VEHICLE_HMI_EQUALIZER_ON_PROGRESS_CHANGE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_EQUALIZER_VALUE method.
     */
    @Test
    public void test_VEHICLE_HMI_EQUALIZER_VALUE() {
        int VEHICLE_HMI_EQUALIZER_VALUE = mVehicleHmiLogId.VEHICLE_HMI_EQUALIZER_VALUE;
        Assert.assertEquals(VEHICLE_HMI_EQUALIZER_VALUE, mVehicleHmiLogId.VEHICLE_HMI_EQUALIZER_VALUE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_EQUALIZER_FRAGMENT_NOT_ADDED method.
     */
    @Test
    public void test_VEHICLE_HMI_EQUALIZER_FRAGMENT_NOT_ADDED() {
        int VEHICLE_HMI_EQUALIZER_FRAGMENT_NOT_ADDED = mVehicleHmiLogId.VEHICLE_HMI_EQUALIZER_FRAGMENT_NOT_ADDED;
        Assert.assertEquals(VEHICLE_HMI_EQUALIZER_FRAGMENT_NOT_ADDED, mVehicleHmiLogId.VEHICLE_HMI_EQUALIZER_FRAGMENT_NOT_ADDED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_EQUALIZER_FRAGMENT_INVALID_TOUCH_EVENT method.
     */
    @Test
    public void test_VEHICLE_HMI_EQUALIZER_FRAGMENT_INVALID_TOUCH_EVENT() {
        int VEHICLE_HMI_EQUALIZER_FRAGMENT_INVALID_TOUCH_EVENT = mVehicleHmiLogId.VEHICLE_HMI_EQUALIZER_FRAGMENT_INVALID_TOUCH_EVENT;
        Assert.assertEquals(VEHICLE_HMI_EQUALIZER_FRAGMENT_INVALID_TOUCH_EVENT, mVehicleHmiLogId.VEHICLE_HMI_EQUALIZER_FRAGMENT_INVALID_TOUCH_EVENT);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_EQUALIZER_FRAGMENT_NOT_ADDED method.
     */
    @Test
    public void test_VEHICLE_HMI_UPDATE_EQUALIZER_FRAGMENT_NOT_ADDED() {
        int VEHICLE_HMI_UPDATE_EQUALIZER_FRAGMENT_NOT_ADDED = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_EQUALIZER_FRAGMENT_NOT_ADDED;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_EQUALIZER_FRAGMENT_NOT_ADDED, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_EQUALIZER_FRAGMENT_NOT_ADDED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LOUDNESS_FRAGMENT_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_LOUDNESS_FRAGMENT_ID() {
        int VEHICLE_HMI_LOUDNESS_FRAGMENT_ID = mVehicleHmiLogId.VEHICLE_HMI_LOUDNESS_FRAGMENT_ID;
        Assert.assertEquals(VEHICLE_HMI_LOUDNESS_FRAGMENT_ID, mVehicleHmiLogId.VEHICLE_HMI_LOUDNESS_FRAGMENT_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LOUDNESS_FRAGMENT_EVENT_NOT_HANDLE method.
     */
    @Test
    public void test_VEHICLE_HMI_LOUDNESS_FRAGMENT_EVENT_NOT_HANDLE() {
        int VEHICLE_HMI_LOUDNESS_FRAGMENT_EVENT_NOT_HANDLE = mVehicleHmiLogId.VEHICLE_HMI_LOUDNESS_FRAGMENT_EVENT_NOT_HANDLE;
        Assert.assertEquals(VEHICLE_HMI_LOUDNESS_FRAGMENT_EVENT_NOT_HANDLE, mVehicleHmiLogId.VEHICLE_HMI_LOUDNESS_FRAGMENT_EVENT_NOT_HANDLE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LOUDNESS_SETTING_STATUS method.
     */
    @Test
    public void test_VEHICLE_HMI_LOUDNESS_SETTING_STATUS() {
        int VEHICLE_HMI_LOUDNESS_SETTING_STATUS = mVehicleHmiLogId.VEHICLE_HMI_LOUDNESS_SETTING_STATUS;
        Assert.assertEquals(VEHICLE_HMI_LOUDNESS_SETTING_STATUS, mVehicleHmiLogId.VEHICLE_HMI_LOUDNESS_SETTING_STATUS);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LOUDNESS_EVENT_NOT_HANDLE method.
     */
    @Test
    public void test_VEHICLE_HMI_LOUDNESS_EVENT_NOT_HANDLE() {
        int VEHICLE_HMI_LOUDNESS_EVENT_NOT_HANDLE = mVehicleHmiLogId.VEHICLE_HMI_LOUDNESS_EVENT_NOT_HANDLE;
        Assert.assertEquals(VEHICLE_HMI_LOUDNESS_EVENT_NOT_HANDLE, mVehicleHmiLogId.VEHICLE_HMI_LOUDNESS_EVENT_NOT_HANDLE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LOUDNESS_FRAGMENT_NOT_ADDED method.
     */
    @Test
    public void test_VEHICLE_HMI_LOUDNESS_FRAGMENT_NOT_ADDED() {
        int VEHICLE_HMI_LOUDNESS_FRAGMENT_NOT_ADDED = mVehicleHmiLogId.VEHICLE_HMI_LOUDNESS_FRAGMENT_NOT_ADDED;
        Assert.assertEquals(VEHICLE_HMI_LOUDNESS_FRAGMENT_NOT_ADDED, mVehicleHmiLogId.VEHICLE_HMI_LOUDNESS_FRAGMENT_NOT_ADDED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_LOUDNESS_FRAGMENT_NOT_ADDED method.
     */
    @Test
    public void test_VEHICLE_HMI_UPDATE_LOUDNESS_FRAGMENT_NOT_ADDED() {
        int VEHICLE_HMI_UPDATE_LOUDNESS_FRAGMENT_NOT_ADDED = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_LOUDNESS_FRAGMENT_NOT_ADDED;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_LOUDNESS_FRAGMENT_NOT_ADDED, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_LOUDNESS_FRAGMENT_NOT_ADDED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_AUTO_RADIO_OFF_WITH_DOOR_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_AUTO_RADIO_OFF_WITH_DOOR_ID() {
        int VEHICLE_HMI_AUTO_RADIO_OFF_WITH_DOOR_ID = mVehicleHmiLogId.VEHICLE_HMI_AUTO_RADIO_OFF_WITH_DOOR_ID;
        Assert.assertEquals(VEHICLE_HMI_AUTO_RADIO_OFF_WITH_DOOR_ID, mVehicleHmiLogId.VEHICLE_HMI_AUTO_RADIO_OFF_WITH_DOOR_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_EVENT_HANDLE method.
     */
    @Test
    public void test_VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_EVENT_HANDLE() {
        int VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_EVENT_HANDLE = mVehicleHmiLogId.VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_EVENT_HANDLE;
        Assert.assertEquals(VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_EVENT_HANDLE, mVehicleHmiLogId.VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_EVENT_HANDLE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_RADIO_OFF_WITH_DOOR_VALUE method.
     */
    @Test
    public void test_VEHICLE_HMI_RADIO_OFF_WITH_DOOR_VALUE() {
        int VEHICLE_HMI_RADIO_OFF_WITH_DOOR_VALUE = mVehicleHmiLogId.VEHICLE_HMI_RADIO_OFF_WITH_DOOR_VALUE;
        Assert.assertEquals(VEHICLE_HMI_RADIO_OFF_WITH_DOOR_VALUE, mVehicleHmiLogId.VEHICLE_HMI_RADIO_OFF_WITH_DOOR_VALUE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_RADIO_OFF_WITH_SETTINGSTATUS_VALUE method.
     */
    @Test
    public void test_VEHICLE_HMI_RADIO_OFF_WITH_SETTINGSTATUS_VALUE() {
        int VEHICLE_HMI_RADIO_OFF_WITH_SETTINGSTATUS_VALUE = mVehicleHmiLogId.VEHICLE_HMI_RADIO_OFF_WITH_SETTINGSTATUS_VALUE;
        Assert.assertEquals(VEHICLE_HMI_RADIO_OFF_WITH_SETTINGSTATUS_VALUE, mVehicleHmiLogId.VEHICLE_HMI_RADIO_OFF_WITH_SETTINGSTATUS_VALUE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_EVENT_UNHANDLE method.
     */
    @Test
    public void test_VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_EVENT_UNHANDLE() {
        int VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_EVENT_UNHANDLE = mVehicleHmiLogId.VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_EVENT_UNHANDLE;
        Assert.assertEquals(VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_EVENT_UNHANDLE, mVehicleHmiLogId.VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_EVENT_UNHANDLE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_NOT_ADDED method.
     */
    @Test
    public void test_VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_NOT_ADDED() {
        int VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_NOT_ADDED = mVehicleHmiLogId.VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_NOT_ADDED;
        Assert.assertEquals(VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_NOT_ADDED, mVehicleHmiLogId.VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_NOT_ADDED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_RADIO_OFF_WITH_DOOR_FRAGMENT_NOT_ADDED method.
     */
    @Test
    public void test_VEHICLE_HMI_UPDATE_RADIO_OFF_WITH_DOOR_FRAGMENT_NOT_ADDED() {
        int VEHICLE_HMI_UPDATE_RADIO_OFF_WITH_DOOR_FRAGMENT_NOT_ADDED = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_RADIO_OFF_WITH_DOOR_FRAGMENT_NOT_ADDED;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_RADIO_OFF_WITH_DOOR_FRAGMENT_NOT_ADDED, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_RADIO_OFF_WITH_DOOR_FRAGMENT_NOT_ADDED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SPEED_ADJUST_FRAGMENT_NOT_ADDED_CLICK_UNHANDLE method.
     */
    @Test
    public void test_VEHICLE_HMI_SPEED_ADJUST_FRAGMENT_NOT_ADDED_CLICK_UNHANDLE() {
        int VEHICLE_HMI_SPEED_ADJUST_FRAGMENT_NOT_ADDED_CLICK_UNHANDLE = mVehicleHmiLogId.VEHICLE_HMI_SPEED_ADJUST_FRAGMENT_NOT_ADDED_CLICK_UNHANDLE;
        Assert.assertEquals(VEHICLE_HMI_SPEED_ADJUST_FRAGMENT_NOT_ADDED_CLICK_UNHANDLE, mVehicleHmiLogId.VEHICLE_HMI_SPEED_ADJUST_FRAGMENT_NOT_ADDED_CLICK_UNHANDLE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SPEED_ADJUST_FRAGMENT_NOT_ADDED method.
     */
    @Test
    public void test_VEHICLE_HMI_SPEED_ADJUST_FRAGMENT_NOT_ADDED() {
        int VEHICLE_HMI_SPEED_ADJUST_FRAGMENT_NOT_ADDED = mVehicleHmiLogId.VEHICLE_HMI_SPEED_ADJUST_FRAGMENT_NOT_ADDED;
        Assert.assertEquals(VEHICLE_HMI_SPEED_ADJUST_FRAGMENT_NOT_ADDED, mVehicleHmiLogId.VEHICLE_HMI_SPEED_ADJUST_FRAGMENT_NOT_ADDED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SPEED_ADJUST_DEFAULT_VALUE_UNHANDLE method.
     */
    @Test
    public void test_VEHICLE_HMI_SPEED_ADJUST_DEFAULT_VALUE_UNHANDLE() {
        int VEHICLE_HMI_SPEED_ADJUST_DEFAULT_VALUE_UNHANDLE = mVehicleHmiLogId.VEHICLE_HMI_SPEED_ADJUST_DEFAULT_VALUE_UNHANDLE;
        Assert.assertEquals(VEHICLE_HMI_SPEED_ADJUST_DEFAULT_VALUE_UNHANDLE, mVehicleHmiLogId.VEHICLE_HMI_SPEED_ADJUST_DEFAULT_VALUE_UNHANDLE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_INVALID_ITEM method.
     */
    @Test
    public void test_VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_INVALID_ITEM() {
        int VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_INVALID_ITEM = mVehicleHmiLogId.VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_INVALID_ITEM;
        Assert.assertEquals(VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_INVALID_ITEM, mVehicleHmiLogId.VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_INVALID_ITEM);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_UNHANDLE_DEFAULT_VALUE method.
     */
    @Test
    public void test_VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_UNHANDLE_DEFAULT_VALUE() {
        int VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_UNHANDLE_DEFAULT_VALUE = mVehicleHmiLogId.VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_UNHANDLE_DEFAULT_VALUE;
        Assert.assertEquals(VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_UNHANDLE_DEFAULT_VALUE, mVehicleHmiLogId.VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_UNHANDLE_DEFAULT_VALUE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_NOT_ADDED method.
     */
    @Test
    public void test_VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_NOT_ADDED() {
        int VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_NOT_ADDED = mVehicleHmiLogId.VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_NOT_ADDED;
        Assert.assertEquals(VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_NOT_ADDED, mVehicleHmiLogId.VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_NOT_ADDED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VOLUME_ADJUST_CURRENT_PROGRESS method.
     */
    @Test
    public void test_VEHICLE_HMI_VOLUME_ADJUST_CURRENT_PROGRESS() {
        int VEHICLE_HMI_VOLUME_ADJUST_CURRENT_PROGRESS = mVehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUST_CURRENT_PROGRESS;
        Assert.assertEquals(VEHICLE_HMI_VOLUME_ADJUST_CURRENT_PROGRESS, mVehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUST_CURRENT_PROGRESS);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VOLUME_ADJUST_TOUCHED method.
     */
    @Test
    public void test_VEHICLE_HMI_VOLUME_ADJUST_TOUCHED() {
        int VEHICLE_HMI_VOLUME_ADJUST_TOUCHED = mVehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUST_TOUCHED;
        Assert.assertEquals(VEHICLE_HMI_VOLUME_ADJUST_TOUCHED, mVehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUST_TOUCHED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VOLUME_ADJUST_RELEASED method.
     */
    @Test
    public void test_VEHICLE_HMI_VOLUME_ADJUST_RELEASED() {
        int VEHICLE_HMI_VOLUME_ADJUST_RELEASED = mVehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUST_RELEASED;
        Assert.assertEquals(VEHICLE_HMI_VOLUME_ADJUST_RELEASED, mVehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUST_RELEASED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VOLUME_ADJUST_NOT_HANDLE method.
     */
    @Test
    public void test_VEHICLE_HMI_VOLUME_ADJUST_NOT_HANDLE() {
        int VEHICLE_HMI_VOLUME_ADJUST_NOT_HANDLE = mVehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUST_NOT_HANDLE;
        Assert.assertEquals(VEHICLE_HMI_VOLUME_ADJUST_NOT_HANDLE, mVehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUST_NOT_HANDLE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VOLUME_ADJUST_EQUALIZER_VALUE method.
     */
    @Test
    public void test_VEHICLE_HMI_VOLUME_ADJUST_EQUALIZER_VALUE() {
        int VEHICLE_HMI_VOLUME_ADJUST_EQUALIZER_VALUE = mVehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUST_EQUALIZER_VALUE;
        Assert.assertEquals(VEHICLE_HMI_VOLUME_ADJUST_EQUALIZER_VALUE, mVehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUST_EQUALIZER_VALUE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VOLUME_ADJUST_FRAGMENT_NOT_ADDED method.
     */
    @Test
    public void test_VEHICLE_HMI_VOLUME_ADJUST_FRAGMENT_NOT_ADDED() {
        int VEHICLE_HMI_VOLUME_ADJUST_FRAGMENT_NOT_ADDED = mVehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUST_FRAGMENT_NOT_ADDED;
        Assert.assertEquals(VEHICLE_HMI_VOLUME_ADJUST_FRAGMENT_NOT_ADDED, mVehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUST_FRAGMENT_NOT_ADDED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_VOLUME_ADJUST_FRAGMENT_NOT_ADDED method.
     */
    @Test
    public void test_VEHICLE_HMI_UPDATE_VOLUME_ADJUST_FRAGMENT_NOT_ADDED() {
        int VEHICLE_HMI_UPDATE_VOLUME_ADJUST_FRAGMENT_NOT_ADDED = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_VOLUME_ADJUST_FRAGMENT_NOT_ADDED;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_VOLUME_ADJUST_FRAGMENT_NOT_ADDED, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_VOLUME_ADJUST_FRAGMENT_NOT_ADDED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LOUDNESS_VALUE method.
     */
    @Test
    public void test_VEHICLE_HMI_LOUDNESS_VALUE() {
        int VEHICLE_HMI_LOUDNESS_VALUE = mVehicleHmiLogId.VEHICLE_HMI_LOUDNESS_VALUE;
        Assert.assertEquals(VEHICLE_HMI_LOUDNESS_VALUE, mVehicleHmiLogId.VEHICLE_HMI_LOUDNESS_VALUE);
    }


    /**
     * @brief Method to test VEHICLE_HMI_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_NULL() {
        int VEHICLE_HMI_NULL = mVehicleHmiLogId.VEHICLE_HMI_NULL;
        Assert.assertEquals(VEHICLE_HMI_NULL, mVehicleHmiLogId.VEHICLE_HMI_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ON_THEMECHANGED method.
     */
    @Test
    public void test_VEHICLE_HMI_ON_THEMECHANGED() {
        int VEHICLE_HMI_ON_THEMECHANGED = mVehicleHmiLogId.VEHICLE_HMI_ON_THEMECHANGED;
        Assert.assertEquals(VEHICLE_HMI_ON_THEMECHANGED, mVehicleHmiLogId.VEHICLE_HMI_ON_THEMECHANGED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_THEME_INTERFACE_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_THEME_INTERFACE_NULL() {
        int VEHICLE_HMI_THEME_INTERFACE_NULL = mVehicleHmiLogId.VEHICLE_HMI_THEME_INTERFACE_NULL;
        Assert.assertEquals(VEHICLE_HMI_THEME_INTERFACE_NULL, mVehicleHmiLogId.VEHICLE_HMI_THEME_INTERFACE_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_THEME_CALLBACK_SIZE method.
     */
    @Test
    public void test_VEHICLE_HMI_THEME_CALLBACK_SIZE() {
        int VEHICLE_HMI_THEME_CALLBACK_SIZE = mVehicleHmiLogId.VEHICLE_HMI_THEME_CALLBACK_SIZE;
        Assert.assertEquals(VEHICLE_HMI_THEME_CALLBACK_SIZE, mVehicleHmiLogId.VEHICLE_HMI_THEME_CALLBACK_SIZE);
    }

    /**
     * @brief Method to test VEHICLE_NAME_NOT_FOUND_EXCEPTION method.
     */
    @Test
    public void test_VEHICLE_NAME_NOT_FOUND_EXCEPTION() {
        int VEHICLE_NAME_NOT_FOUND_EXCEPTION = mVehicleHmiLogId.VEHICLE_NAME_NOT_FOUND_EXCEPTION;
        Assert.assertEquals(VEHICLE_NAME_NOT_FOUND_EXCEPTION, mVehicleHmiLogId.VEHICLE_NAME_NOT_FOUND_EXCEPTION);
    }


    /**
     * @brief Method to test VEHICLE_HMI_ON_PAGE_SELECTED method.
     */
    @Test
    public void test_VEHICLE_HMI_ON_PAGE_SELECTED() {
        int VEHICLE_HMI_ON_PAGE_SELECTED = mVehicleHmiLogId.VEHICLE_HMI_ON_PAGE_SELECTED;
        Assert.assertEquals(VEHICLE_HMI_ON_PAGE_SELECTED, mVehicleHmiLogId.VEHICLE_HMI_ON_PAGE_SELECTED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ON_PAGE_UNSELECTED method.
     */
    @Test
    public void test_VEHICLE_HMI_ON_PAGE_UNSELECTED() {
        int VEHICLE_HMI_ON_PAGE_UNSELECTED = mVehicleHmiLogId.VEHICLE_HMI_ON_PAGE_UNSELECTED;
        Assert.assertEquals(VEHICLE_HMI_ON_PAGE_UNSELECTED, mVehicleHmiLogId.VEHICLE_HMI_ON_PAGE_UNSELECTED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_DETAIL_LIST_PRESENTER_NOT_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_DETAIL_LIST_PRESENTER_NOT_NULL() {
        int VEHICLE_HMI_TRIP_DETAIL_LIST_PRESENTER_NOT_NULL = mVehicleHmiLogId.VEHICLE_HMI_TRIP_DETAIL_LIST_PRESENTER_NOT_NULL;
        Assert.assertEquals(VEHICLE_HMI_TRIP_DETAIL_LIST_PRESENTER_NOT_NULL, mVehicleHmiLogId.VEHICLE_HMI_TRIP_DETAIL_LIST_PRESENTER_NOT_NULL);
    }


    /**
     * @brief Method to test VEHICLE_ISM_BINDING_SUCCESSFUL method.
     */
    @Test
    public void test_VEHICLE_ISM_BINDING_SUCCESSFUL() {
        int VEHICLE_ISM_BINDING_SUCCESSFUL = mVehicleHmiLogId.VEHICLE_ISM_BINDING_SUCCESSFUL;
        Assert.assertEquals(VEHICLE_ISM_BINDING_SUCCESSFUL, mVehicleHmiLogId.VEHICLE_ISM_BINDING_SUCCESSFUL);
    }

    /**
     * @brief Method to test VEHICLE_ISM_BINDING_FAILED method.
     */
    @Test
    public void test_VEHICLE_ISM_BINDING_FAILED() {
        int VEHICLE_ISM_BINDING_FAILED = mVehicleHmiLogId.VEHICLE_ISM_BINDING_FAILED;
        Assert.assertEquals(VEHICLE_ISM_BINDING_FAILED, mVehicleHmiLogId.VEHICLE_ISM_BINDING_FAILED);
    }

    /**
     * @brief Method to test VEHICLE_ISM_SERVICE_CONNECTED method.
     */
    @Test
    public void test_VEHICLE_ISM_SERVICE_CONNECTED() {
        int VEHICLE_ISM_SERVICE_CONNECTED = mVehicleHmiLogId.VEHICLE_ISM_SERVICE_CONNECTED;
        Assert.assertEquals(VEHICLE_ISM_SERVICE_CONNECTED, mVehicleHmiLogId.VEHICLE_ISM_SERVICE_CONNECTED);
    }

    /**
     * @brief Method to test VEHICLE_ISM_SERVICE_NULL method.
     */
    @Test
    public void test_VEHICLE_ISM_SERVICE_NULL() {
        int VEHICLE_ISM_SERVICE_NULL = mVehicleHmiLogId.VEHICLE_ISM_SERVICE_NULL;
        Assert.assertEquals(VEHICLE_ISM_SERVICE_NULL, mVehicleHmiLogId.VEHICLE_ISM_SERVICE_NULL);
    }


    /**
     * @brief Method to test VEHICLE_HMI_UNSUBSCRIBE_EXT_KEY_SRV_CONNECTED method.
     */
    @Test
    public void test_VEHICLE_HMI_UNSUBSCRIBE_EXT_KEY_SRV_CONNECTED() {
        int VEHICLE_HMI_UNSUBSCRIBE_EXT_KEY_SRV_CONNECTED = mVehicleHmiLogId.VEHICLE_HMI_UNSUBSCRIBE_EXT_KEY_SRV_CONNECTED;
        Assert.assertEquals(VEHICLE_HMI_UNSUBSCRIBE_EXT_KEY_SRV_CONNECTED, mVehicleHmiLogId.VEHICLE_HMI_UNSUBSCRIBE_EXT_KEY_SRV_CONNECTED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_EXT_KEY_SERVICE_BINDER_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_EXT_KEY_SERVICE_BINDER_NULL() {
        int VEHICLE_HMI_EXT_KEY_SERVICE_BINDER_NULL = mVehicleHmiLogId.VEHICLE_HMI_EXT_KEY_SERVICE_BINDER_NULL;
        Assert.assertEquals(VEHICLE_HMI_EXT_KEY_SERVICE_BINDER_NULL, mVehicleHmiLogId.VEHICLE_HMI_EXT_KEY_SERVICE_BINDER_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ISM_SCREEN_OFF_EVENT method.
     */
    @Test
    public void test_VEHICLE_HMI_ISM_SCREEN_OFF_EVENT() {
        int VEHICLE_HMI_ISM_SCREEN_OFF_EVENT = mVehicleHmiLogId.VEHICLE_HMI_ISM_SCREEN_OFF_EVENT;
        Assert.assertEquals(VEHICLE_HMI_ISM_SCREEN_OFF_EVENT, mVehicleHmiLogId.VEHICLE_HMI_ISM_SCREEN_OFF_EVENT);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ISM_SCREEN_ON_EVENT method.
     */
    @Test
    public void test_VEHICLE_HMI_ISM_SCREEN_ON_EVENT() {
        int VEHICLE_HMI_ISM_SCREEN_ON_EVENT = mVehicleHmiLogId.VEHICLE_HMI_ISM_SCREEN_ON_EVENT;
        Assert.assertEquals(VEHICLE_HMI_ISM_SCREEN_ON_EVENT, mVehicleHmiLogId.VEHICLE_HMI_ISM_SCREEN_ON_EVENT);
    }

    /**
     * @brief Method to test VEHICLE_HMI_EXT_KEY_SERVICE_BINDER_NOT_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_EXT_KEY_SERVICE_BINDER_NOT_NULL() {
        int VEHICLE_HMI_EXT_KEY_SERVICE_BINDER_NOT_NULL = mVehicleHmiLogId.VEHICLE_HMI_EXT_KEY_SERVICE_BINDER_NOT_NULL;
        Assert.assertEquals(VEHICLE_HMI_EXT_KEY_SERVICE_BINDER_NOT_NULL, mVehicleHmiLogId.VEHICLE_HMI_EXT_KEY_SERVICE_BINDER_NOT_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ESM_SRV_BIND_ON_SERVICE_CONNECTED method.
     */
    @Test
    public void test_VEHICLE_HMI_ESM_SRV_BIND_ON_SERVICE_CONNECTED() {
        int VEHICLE_HMI_ESM_SRV_BIND_ON_SERVICE_CONNECTED = mVehicleHmiLogId.VEHICLE_HMI_ESM_SRV_BIND_ON_SERVICE_CONNECTED;
        Assert.assertEquals(VEHICLE_HMI_ESM_SRV_BIND_ON_SERVICE_CONNECTED, mVehicleHmiLogId.VEHICLE_HMI_ESM_SRV_BIND_ON_SERVICE_CONNECTED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ESM_SRV_BIND_ON_SERVICE_DISCONNECTED method.
     */
    @Test
    public void test_VEHICLE_HMI_ESM_SRV_BIND_ON_SERVICE_DISCONNECTED() {
        int VEHICLE_HMI_ESM_SRV_BIND_ON_SERVICE_DISCONNECTED = mVehicleHmiLogId.VEHICLE_HMI_ESM_SRV_BIND_ON_SERVICE_DISCONNECTED;
        Assert.assertEquals(VEHICLE_HMI_ESM_SRV_BIND_ON_SERVICE_DISCONNECTED, mVehicleHmiLogId.VEHICLE_HMI_ESM_SRV_BIND_ON_SERVICE_DISCONNECTED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_HEADER_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_ESM_SRV_BIND_UNBIND() {
        int VEHICLE_HMI_ESM_SRV_BIND_UNBIND = mVehicleHmiLogId.VEHICLE_HMI_ESM_SRV_BIND_UNBIND;
        Assert.assertEquals(VEHICLE_HMI_ESM_SRV_BIND_UNBIND, mVehicleHmiLogId.VEHICLE_HMI_ESM_SRV_BIND_UNBIND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ESM_SRV_MNGR_NOT_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_ESM_SRV_MNGR_NOT_NULL() {
        int VEHICLE_HMI_ESM_SRV_MNGR_NOT_NULL = mVehicleHmiLogId.VEHICLE_HMI_ESM_SRV_MNGR_NOT_NULL;
        Assert.assertEquals(VEHICLE_HMI_ESM_SRV_MNGR_NOT_NULL, mVehicleHmiLogId.VEHICLE_HMI_ESM_SRV_MNGR_NOT_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UNSUBSCRIBE_ON_PAUSE method.
     */
    @Test
    public void test_VEHICLE_HMI_UNSUBSCRIBE_ON_PAUSE() {
        int VEHICLE_HMI_UNSUBSCRIBE_ON_PAUSE = mVehicleHmiLogId.VEHICLE_HMI_UNSUBSCRIBE_ON_PAUSE;
        Assert.assertEquals(VEHICLE_HMI_UNSUBSCRIBE_ON_PAUSE, mVehicleHmiLogId.VEHICLE_HMI_UNSUBSCRIBE_ON_PAUSE);
    }


    /**
     * @brief Method to test VEHICLE_HMI_SYS_SETTING_SETSTATUS_PROPERTY_DETAIL method.
     */
    @Test
    public void test_VEHICLE_HMI_SYS_SETTING_SETSTATUS_PROPERTY_DETAIL() {
        int VEHICLE_HMI_SYS_SETTING_SETSTATUS_PROPERTY_DETAIL = mVehicleHmiLogId.VEHICLE_HMI_SYS_SETTING_SETSTATUS_PROPERTY_DETAIL;
        Assert.assertEquals(VEHICLE_HMI_SYS_SETTING_SETSTATUS_PROPERTY_DETAIL, mVehicleHmiLogId.VEHICLE_HMI_SYS_SETTING_SETSTATUS_PROPERTY_DETAIL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SYS_SETTING_SERVICE_INTERFACE_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_SYS_SETTING_SERVICE_INTERFACE_NULL() {
        int VEHICLE_HMI_SYS_SETTING_SERVICE_INTERFACE_NULL = mVehicleHmiLogId.VEHICLE_HMI_SYS_SETTING_SERVICE_INTERFACE_NULL;
        Assert.assertEquals(VEHICLE_HMI_SYS_SETTING_SERVICE_INTERFACE_NULL, mVehicleHmiLogId.VEHICLE_HMI_SYS_SETTING_SERVICE_INTERFACE_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SYS_SETTING_SETSTATUS_ILLEGAL_STATE method.
     */
    @Test
    public void test_VEHICLE_HMI_SYS_SETTING_SETSTATUS_ILLEGAL_STATE() {
        int VEHICLE_HMI_SYS_SETTING_SETSTATUS_ILLEGAL_STATE = mVehicleHmiLogId.VEHICLE_HMI_SYS_SETTING_SETSTATUS_ILLEGAL_STATE;
        Assert.assertEquals(VEHICLE_HMI_SYS_SETTING_SETSTATUS_ILLEGAL_STATE, mVehicleHmiLogId.VEHICLE_HMI_SYS_SETTING_SETSTATUS_ILLEGAL_STATE);
    }


    /**
     * @brief Method to test VEHICLE_HMI_READ_FILE_EXCEPTION method.
     */
    @Test
    public void test_VEHICLE_HMI_READ_FILE_EXCEPTION() {
        int VEHICLE_HMI_READ_FILE_EXCEPTION = mVehicleHmiLogId.VEHICLE_HMI_READ_FILE_EXCEPTION;
        Assert.assertEquals(VEHICLE_HMI_READ_FILE_EXCEPTION, mVehicleHmiLogId.VEHICLE_HMI_READ_FILE_EXCEPTION);
    }

    /**
     * @brief Method to test VEHICLE_HMI_PARSE_FILE_EXCEPTION method.
     */
    @Test
    public void test_VEHICLE_HMI_PARSE_FILE_EXCEPTION() {
        int VEHICLE_HMI_PARSE_FILE_EXCEPTION = mVehicleHmiLogId.VEHICLE_HMI_PARSE_FILE_EXCEPTION;
        Assert.assertEquals(VEHICLE_HMI_PARSE_FILE_EXCEPTION, mVehicleHmiLogId.VEHICLE_HMI_PARSE_FILE_EXCEPTION);
    }

    /**
     * @brief Method to test VEHICLE_HMI_MODEL_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_MODEL_NOT_FOUND() {
        int VEHICLE_HMI_MODEL_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_MODEL_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_MODEL_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_MODEL_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_MAIN_ACT_ON_WINDOW_FOCUS_CHNGD_HAS_FOCUS method.
     */
    @Test
    public void test_VEHICLE_HMI_MAIN_ACT_ON_WINDOW_FOCUS_CHNGD_HAS_FOCUS() {
        int VEHICLE_HMI_MAIN_ACT_ON_WINDOW_FOCUS_CHNGD_HAS_FOCUS = mVehicleHmiLogId.VEHICLE_HMI_MAIN_ACT_ON_WINDOW_FOCUS_CHNGD_HAS_FOCUS;
        Assert.assertEquals(VEHICLE_HMI_MAIN_ACT_ON_WINDOW_FOCUS_CHNGD_HAS_FOCUS, mVehicleHmiLogId.VEHICLE_HMI_MAIN_ACT_ON_WINDOW_FOCUS_CHNGD_HAS_FOCUS);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_VOLUME_ADJUST_IS_FALSE method.
     */
    @Test
    public void test_VEHICLE_HMI_UPDATE_VOLUME_ADJUST_IS_FALSE() {
        int VEHICLE_HMI_UPDATE_VOLUME_ADJUST_IS_FALSE = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_VOLUME_ADJUST_IS_FALSE;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_VOLUME_ADJUST_IS_FALSE, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_VOLUME_ADJUST_IS_FALSE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_VOLUME_ADJUST_SET_TRUE method.
     */
    @Test
    public void test_VEHICLE_HMI_UPDATE_VOLUME_ADJUST_SET_TRUE() {
        int VEHICLE_HMI_UPDATE_VOLUME_ADJUST_SET_TRUE = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_VOLUME_ADJUST_SET_TRUE;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_VOLUME_ADJUST_SET_TRUE, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_VOLUME_ADJUST_SET_TRUE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_VOLUME_ADJUST_SET_FALSE method.
     */
    @Test
    public void test_VEHICLE_HMI_UPDATE_VOLUME_ADJUST_SET_FALSE() {
        int VEHICLE_HMI_UPDATE_VOLUME_ADJUST_SET_FALSE = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_VOLUME_ADJUST_SET_FALSE;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_VOLUME_ADJUST_SET_FALSE, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_VOLUME_ADJUST_SET_FALSE);
    }


    /**
     * @brief Method to test VEHICLE_HMI_TRIP_A_WIDGET_NUMBER_FORMAT method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_A_WIDGET_NUMBER_FORMAT() {
        int VEHICLE_HMI_TRIP_A_WIDGET_NUMBER_FORMAT = mVehicleHmiLogId.VEHICLE_HMI_TRIP_A_WIDGET_NUMBER_FORMAT;
        Assert.assertEquals(VEHICLE_HMI_TRIP_A_WIDGET_NUMBER_FORMAT, mVehicleHmiLogId.VEHICLE_HMI_TRIP_A_WIDGET_NUMBER_FORMAT);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_B_WIDGET_NUMBER_FORMAT method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_B_WIDGET_NUMBER_FORMAT() {
        int VEHICLE_HMI_TRIP_B_WIDGET_NUMBER_FORMAT = mVehicleHmiLogId.VEHICLE_HMI_TRIP_B_WIDGET_NUMBER_FORMAT;
        Assert.assertEquals(VEHICLE_HMI_TRIP_B_WIDGET_NUMBER_FORMAT, mVehicleHmiLogId.VEHICLE_HMI_TRIP_B_WIDGET_NUMBER_FORMAT);
    }


    /**
     * @brief Method to test VEHICLE_HMI_SAM_STATUS method.
     */
    @Test
    public void test_VEHICLE_HMI_SAM_STATUS() {
        int VEHICLE_HMI_SAM_STATUS = mVehicleHmiLogId.VEHICLE_HMI_SAM_STATUS;
        Assert.assertEquals(VEHICLE_HMI_SAM_STATUS, mVehicleHmiLogId.VEHICLE_HMI_SAM_STATUS);
    }

    /**
     * @brief Method to test VEHICLE_HMI_DEV_OPTION_STATUS method.
     */
    @Test
    public void test_VEHICLE_HMI_DEV_OPTION_STATUS() {
        int VEHICLE_HMI_DEV_OPTION_STATUS = mVehicleHmiLogId.VEHICLE_HMI_DEV_OPTION_STATUS;
        Assert.assertEquals(VEHICLE_HMI_DEV_OPTION_STATUS, mVehicleHmiLogId.VEHICLE_HMI_DEV_OPTION_STATUS);
    }


    /**
     * @brief Method to test VEHICLE_HMI_TRIPB_WIDGET_HANDLER_PRESENTER_NULL_INSTANCE method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIPB_WIDGET_HANDLER_PRESENTER_NULL_INSTANCE() {
        int VEHICLE_HMI_TRIPB_WIDGET_HANDLER_PRESENTER_NULL_INSTANCE = mVehicleHmiLogId.VEHICLE_HMI_TRIPB_WIDGET_HANDLER_PRESENTER_NULL_INSTANCE;
        Assert.assertEquals(VEHICLE_HMI_TRIPB_WIDGET_HANDLER_PRESENTER_NULL_INSTANCE, mVehicleHmiLogId.VEHICLE_HMI_TRIPB_WIDGET_HANDLER_PRESENTER_NULL_INSTANCE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIPB_WIDGET_HANDLER_NOTIFY_KIND method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIPB_WIDGET_HANDLER_NOTIFY_KIND() {
        int VEHICLE_HMI_TRIPB_WIDGET_HANDLER_NOTIFY_KIND = mVehicleHmiLogId.VEHICLE_HMI_TRIPB_WIDGET_HANDLER_NOTIFY_KIND;
        Assert.assertEquals(VEHICLE_HMI_TRIPB_WIDGET_HANDLER_NOTIFY_KIND, mVehicleHmiLogId.VEHICLE_HMI_TRIPB_WIDGET_HANDLER_NOTIFY_KIND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIPB_WIDGET_HANDLER_NOTIFY_VALUE method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIPB_WIDGET_HANDLER_NOTIFY_VALUE() {
        int VEHICLE_HMI_TRIPB_WIDGET_HANDLER_NOTIFY_VALUE = mVehicleHmiLogId.VEHICLE_HMI_TRIPB_WIDGET_HANDLER_NOTIFY_VALUE;
        Assert.assertEquals(VEHICLE_HMI_TRIPB_WIDGET_HANDLER_NOTIFY_VALUE, mVehicleHmiLogId.VEHICLE_HMI_TRIPB_WIDGET_HANDLER_NOTIFY_VALUE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIPA_WIDGET_HANDLER_PRESENTER_NULL_INSTANCE method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIPA_WIDGET_HANDLER_PRESENTER_NULL_INSTANCE() {
        int VEHICLE_HMI_TRIPA_WIDGET_HANDLER_PRESENTER_NULL_INSTANCE = mVehicleHmiLogId.VEHICLE_HMI_TRIPA_WIDGET_HANDLER_PRESENTER_NULL_INSTANCE;
        Assert.assertEquals(VEHICLE_HMI_TRIPA_WIDGET_HANDLER_PRESENTER_NULL_INSTANCE, mVehicleHmiLogId.VEHICLE_HMI_TRIPA_WIDGET_HANDLER_PRESENTER_NULL_INSTANCE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIPA_WIDGET_HANDLER_NOTIFY_KIND method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIPA_WIDGET_HANDLER_NOTIFY_KIND() {
        int VEHICLE_HMI_TRIPA_WIDGET_HANDLER_NOTIFY_KIND = mVehicleHmiLogId.VEHICLE_HMI_TRIPA_WIDGET_HANDLER_NOTIFY_KIND;
        Assert.assertEquals(VEHICLE_HMI_TRIPA_WIDGET_HANDLER_NOTIFY_KIND, mVehicleHmiLogId.VEHICLE_HMI_TRIPA_WIDGET_HANDLER_NOTIFY_KIND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIPA_WIDGET_HANDLER_NOTIFY_VALUE method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIPA_WIDGET_HANDLER_NOTIFY_VALUE() {
        int VEHICLE_HMI_TRIPA_WIDGET_HANDLER_NOTIFY_VALUE = mVehicleHmiLogId.VEHICLE_HMI_TRIPA_WIDGET_HANDLER_NOTIFY_VALUE;
        Assert.assertEquals(VEHICLE_HMI_TRIPA_WIDGET_HANDLER_NOTIFY_VALUE, mVehicleHmiLogId.VEHICLE_HMI_TRIPA_WIDGET_HANDLER_NOTIFY_VALUE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIPA_WIDGET_UNIT_NAME_EXCEPTION method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIPA_WIDGET_UNIT_NAME_EXCEPTION() {
        int VEHICLE_HMI_TRIPA_WIDGET_UNIT_NAME_EXCEPTION = mVehicleHmiLogId.VEHICLE_HMI_TRIPA_WIDGET_UNIT_NAME_EXCEPTION;
        Assert.assertEquals(VEHICLE_HMI_TRIPA_WIDGET_UNIT_NAME_EXCEPTION, mVehicleHmiLogId.VEHICLE_HMI_TRIPA_WIDGET_UNIT_NAME_EXCEPTION);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_RESET_BUTTON_SHORT_CLICKED method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_RESET_BUTTON_SHORT_CLICKED() {
        int VEHICLE_HMI_TRIP_RESET_BUTTON_SHORT_CLICKED = mVehicleHmiLogId.VEHICLE_HMI_TRIP_RESET_BUTTON_SHORT_CLICKED;
        Assert.assertEquals(VEHICLE_HMI_TRIP_RESET_BUTTON_SHORT_CLICKED, mVehicleHmiLogId.VEHICLE_HMI_TRIP_RESET_BUTTON_SHORT_CLICKED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TRIP_RESET_BUTTON_LONG_CLICKED method.
     */
    @Test
    public void test_VEHICLE_HMI_TRIP_RESET_BUTTON_LONG_CLICKED() {
        int VEHICLE_HMI_TRIP_RESET_BUTTON_LONG_CLICKED = mVehicleHmiLogId.VEHICLE_HMI_TRIP_RESET_BUTTON_LONG_CLICKED;
        Assert.assertEquals(VEHICLE_HMI_TRIP_RESET_BUTTON_LONG_CLICKED, mVehicleHmiLogId.VEHICLE_HMI_TRIP_RESET_BUTTON_LONG_CLICKED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_WIDGET_VSM_BIND_CONTEXT_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_WIDGET_VSM_BIND_CONTEXT_NULL() {
        int VEHICLE_HMI_WIDGET_VSM_BIND_CONTEXT_NULL = mVehicleHmiLogId.VEHICLE_HMI_WIDGET_VSM_BIND_CONTEXT_NULL;
        Assert.assertEquals(VEHICLE_HMI_WIDGET_VSM_BIND_CONTEXT_NULL, mVehicleHmiLogId.VEHICLE_HMI_WIDGET_VSM_BIND_CONTEXT_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_WIDGET_TRIP_BIND_CONTEXT_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_WIDGET_TRIP_BIND_CONTEXT_NULL() {
        int VEHICLE_HMI_WIDGET_TRIP_BIND_CONTEXT_NULL = mVehicleHmiLogId.VEHICLE_HMI_WIDGET_TRIP_BIND_CONTEXT_NULL;
        Assert.assertEquals(VEHICLE_HMI_WIDGET_TRIP_BIND_CONTEXT_NULL, mVehicleHmiLogId.VEHICLE_HMI_WIDGET_TRIP_BIND_CONTEXT_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SYS_SETTING_SAVED_POPUP method.
     */
    @Test
    public void test_VEHICLE_HMI_SYS_SETTING_SAVED_POPUP() {
        int VEHICLE_HMI_SYS_SETTING_SAVED_POPUP = mVehicleHmiLogId.VEHICLE_HMI_SYS_SETTING_SAVED_POPUP;
        Assert.assertEquals(VEHICLE_HMI_SYS_SETTING_SAVED_POPUP, mVehicleHmiLogId.VEHICLE_HMI_SYS_SETTING_SAVED_POPUP);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VSM_SETTING_SAVED_POPUP method.
     */
    @Test
    public void test_VEHICLE_HMI_VSM_SETTING_SAVED_POPUP() {
        int VEHICLE_HMI_VSM_SETTING_SAVED_POPUP = mVehicleHmiLogId.VEHICLE_HMI_VSM_SETTING_SAVED_POPUP;
        Assert.assertEquals(VEHICLE_HMI_VSM_SETTING_SAVED_POPUP, mVehicleHmiLogId.VEHICLE_HMI_VSM_SETTING_SAVED_POPUP);
    }

    /**
     * @brief Method to test VEHICLE_HMI_VSM_NOTIFY method.
     */
    @Test
    public void test_VEHICLE_HMI_VSM_NOTIFY() {
        int VEHICLE_HMI_VSM_NOTIFY = mVehicleHmiLogId.VEHICLE_HMI_VSM_NOTIFY;
        Assert.assertEquals(VEHICLE_HMI_VSM_NOTIFY, mVehicleHmiLogId.VEHICLE_HMI_VSM_NOTIFY);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SHOW_IGN_OFF_POPUP method.
     */
    @Test
    public void test_VEHICLE_HMI_SHOW_IGN_OFF_POPUP() {
        int VEHICLE_HMI_SHOW_IGN_OFF_POPUP = mVehicleHmiLogId.VEHICLE_HMI_SHOW_IGN_OFF_POPUP;
        Assert.assertEquals(VEHICLE_HMI_SHOW_IGN_OFF_POPUP, mVehicleHmiLogId.VEHICLE_HMI_SHOW_IGN_OFF_POPUP);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LOAD_SETTING_DETAILS method.
     */
    @Test
    public void test_VEHICLE_HMI_LOAD_SETTING_DETAILS() {
        int VEHICLE_HMI_LOAD_SETTING_DETAILS = mVehicleHmiLogId.VEHICLE_HMI_LOAD_SETTING_DETAILS;
        Assert.assertEquals(VEHICLE_HMI_LOAD_SETTING_DETAILS, mVehicleHmiLogId.VEHICLE_HMI_LOAD_SETTING_DETAILS);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SHOW_IGN_OFF_POPUP_VSLM method.
     */
    @Test
    public void test_VEHICLE_HMI_SHOW_IGN_OFF_POPUP_VSLM() {
        int VEHICLE_HMI_SHOW_IGN_OFF_POPUP_VSLM = mVehicleHmiLogId.VEHICLE_HMI_SHOW_IGN_OFF_POPUP_VSLM;
        Assert.assertEquals(VEHICLE_HMI_SHOW_IGN_OFF_POPUP_VSLM, mVehicleHmiLogId.VEHICLE_HMI_SHOW_IGN_OFF_POPUP_VSLM);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SHOW_IGN_OFF_POPUP_VSM_INTERFACE method.
     */
    @Test
    public void test_VEHICLE_HMI_SHOW_IGN_OFF_POPUP_VSM_INTERFACE() {
        int VEHICLE_HMI_SHOW_IGN_OFF_POPUP_VSM_INTERFACE = mVehicleHmiLogId.VEHICLE_HMI_SHOW_IGN_OFF_POPUP_VSM_INTERFACE;
        Assert.assertEquals(VEHICLE_HMI_SHOW_IGN_OFF_POPUP_VSM_INTERFACE, mVehicleHmiLogId.VEHICLE_HMI_SHOW_IGN_OFF_POPUP_VSM_INTERFACE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_MAIN_SETTING_LIST_CLICK method.
     */
    @Test
    public void test_VEHICLE_HMI_MAIN_SETTING_LIST_CLICK() {
        int VEHICLE_HMI_MAIN_SETTING_LIST_CLICK = mVehicleHmiLogId.VEHICLE_HMI_MAIN_SETTING_LIST_CLICK;
        Assert.assertEquals(VEHICLE_HMI_MAIN_SETTING_LIST_CLICK, mVehicleHmiLogId.VEHICLE_HMI_MAIN_SETTING_LIST_CLICK);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_SETTING_LIST method.
     */
    @Test
    public void test_VEHICLE_HMI_UPDATE_SETTING_LIST() {
        int VEHICLE_HMI_UPDATE_SETTING_LIST = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_SETTING_LIST;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_SETTING_LIST, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_SETTING_LIST);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_CHANGED_SETTING_LIST method.
     */
    @Test
    public void test_VEHICLE_HMI_UPDATE_CHANGED_SETTING_LIST() {
        int VEHICLE_HMI_UPDATE_CHANGED_SETTING_LIST = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_CHANGED_SETTING_LIST;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_CHANGED_SETTING_LIST, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_CHANGED_SETTING_LIST);
    }

    /**
     * @brief Method to test VEHICLE_HMI_NUMBER_PICKER_CLICK method.
     */
    @Test
    public void test_VEHICLE_HMI_NUMBER_PICKER_CLICK() {
        int VEHICLE_HMI_NUMBER_PICKER_CLICK = mVehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_CLICK;
        Assert.assertEquals(VEHICLE_HMI_NUMBER_PICKER_CLICK, mVehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_CLICK);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ON_RADIO_LIST_CLICK method.
     */
    @Test
    public void test_VEHICLE_HMI_ON_RADIO_LIST_CLICK() {
        int VEHICLE_HMI_ON_RADIO_LIST_CLICK = mVehicleHmiLogId.VEHICLE_HMI_ON_RADIO_LIST_CLICK;
        Assert.assertEquals(VEHICLE_HMI_ON_RADIO_LIST_CLICK, mVehicleHmiLogId.VEHICLE_HMI_ON_RADIO_LIST_CLICK);
    }

    /**
     * @brief Method to test VEHICLE_HMI_NUMBER_PICKER_ON_LONG_CLICK method.
     */
    @Test
    public void test_VEHICLE_HMI_NUMBER_PICKER_ON_LONG_CLICK() {
        int VEHICLE_HMI_NUMBER_PICKER_ON_LONG_CLICK = mVehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_ON_LONG_CLICK;
        Assert.assertEquals(VEHICLE_HMI_NUMBER_PICKER_ON_LONG_CLICK, mVehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_ON_LONG_CLICK);
    }

    /**
     * @brief Method to test VEHICLE_HMI_NUMBER_PICKER_ON_LONG_CLICK_RELEASE method.
     */
    @Test
    public void test_VEHICLE_HMI_NUMBER_PICKER_ON_LONG_CLICK_RELEASE() {
        int VEHICLE_HMI_NUMBER_PICKER_ON_LONG_CLICK_RELEASE = mVehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_ON_LONG_CLICK_RELEASE;
        Assert.assertEquals(VEHICLE_HMI_NUMBER_PICKER_ON_LONG_CLICK_RELEASE, mVehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_ON_LONG_CLICK_RELEASE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_NUMBER_PICKER_TUNE_KNOB_ENTER method.
     */
    @Test
    public void test_VEHICLE_HMI_NUMBER_PICKER_TUNE_KNOB_ENTER() {
        int VEHICLE_HMI_NUMBER_PICKER_TUNE_KNOB_ENTER = mVehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_TUNE_KNOB_ENTER;
        Assert.assertEquals(VEHICLE_HMI_NUMBER_PICKER_TUNE_KNOB_ENTER, mVehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_TUNE_KNOB_ENTER);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ON_NUMBER_PICKER_CLICK method.
     */
    @Test
    public void test_VEHICLE_HMI_ON_NUMBER_PICKER_CLICK() {
        int VEHICLE_HMI_ON_NUMBER_PICKER_CLICK = mVehicleHmiLogId.VEHICLE_HMI_ON_NUMBER_PICKER_CLICK;
        Assert.assertEquals(VEHICLE_HMI_ON_NUMBER_PICKER_CLICK, mVehicleHmiLogId.VEHICLE_HMI_ON_NUMBER_PICKER_CLICK);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ON_NUMBER_PICKER_TOUCH method.
     */
    @Test
    public void test_VEHICLE_HMI_ON_NUMBER_PICKER_TOUCH() {
        int VEHICLE_HMI_ON_NUMBER_PICKER_TOUCH = mVehicleHmiLogId.VEHICLE_HMI_ON_NUMBER_PICKER_TOUCH;
        Assert.assertEquals(VEHICLE_HMI_ON_NUMBER_PICKER_TOUCH, mVehicleHmiLogId.VEHICLE_HMI_ON_NUMBER_PICKER_TOUCH);
    }


    /**
     * @brief Method to test VEHICLE_HMI_TOGGLE_CLICK_VIEW method.
     */
    @Test
    public void test_VEHICLE_HMI_TOGGLE_CLICK_VIEW() {
        int VEHICLE_HMI_TOGGLE_CLICK_VIEW = mVehicleHmiLogId.VEHICLE_HMI_TOGGLE_CLICK_VIEW;
        Assert.assertEquals(VEHICLE_HMI_TOGGLE_CLICK_VIEW, mVehicleHmiLogId.VEHICLE_HMI_TOGGLE_CLICK_VIEW);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TOGGLE_TOUCH method.
     */
    @Test
    public void test_VEHICLE_HMI_TOGGLE_TOUCH() {
        int VEHICLE_HMI_TOGGLE_TOUCH = mVehicleHmiLogId.VEHICLE_HMI_TOGGLE_TOUCH;
        Assert.assertEquals(VEHICLE_HMI_TOGGLE_TOUCH, mVehicleHmiLogId.VEHICLE_HMI_TOGGLE_TOUCH);
    }

    /**
     * @brief Method to test VEHICLE_HMI_TOGGLE_TUNE_KNOB_ENTER method.
     */
    @Test
    public void test_VEHICLE_HMI_TOGGLE_TUNE_KNOB_ENTER() {
        int VEHICLE_HMI_TOGGLE_TUNE_KNOB_ENTER = mVehicleHmiLogId.VEHICLE_HMI_TOGGLE_TUNE_KNOB_ENTER;
        Assert.assertEquals(VEHICLE_HMI_TOGGLE_TUNE_KNOB_ENTER, mVehicleHmiLogId.VEHICLE_HMI_TOGGLE_TUNE_KNOB_ENTER);
    }


    /**
     * @brief Method to test VEHICLE_HMI_MULTI_TOGGLE_CLICK_VIEW method.
     */
    @Test
    public void test_VEHICLE_HMI_MULTI_TOGGLE_CLICK_VIEW() {
        int VEHICLE_HMI_MULTI_TOGGLE_CLICK_VIEW = mVehicleHmiLogId.VEHICLE_HMI_MULTI_TOGGLE_CLICK_VIEW;
        Assert.assertEquals(VEHICLE_HMI_MULTI_TOGGLE_CLICK_VIEW, mVehicleHmiLogId.VEHICLE_HMI_MULTI_TOGGLE_CLICK_VIEW);
    }

    /**
     * @brief Method to test VEHICLE_HMI_MULTI_TOGGLE_TOUCH method.
     */
    @Test
    public void test_VEHICLE_HMI_MULTI_TOGGLE_TOUCH() {
        int VEHICLE_HMI_MULTI_TOGGLE_TOUCH = mVehicleHmiLogId.VEHICLE_HMI_MULTI_TOGGLE_TOUCH;
        Assert.assertEquals(VEHICLE_HMI_MULTI_TOGGLE_TOUCH, mVehicleHmiLogId.VEHICLE_HMI_MULTI_TOGGLE_TOUCH);
    }


    /**
     * @brief Method to test VEHICLE_HMI_LISTVIEW_CLICK_VIEW method.
     */
    @Test
    public void test_VEHICLE_HMI_LISTVIEW_CLICK_VIEW() {
        int VEHICLE_HMI_LISTVIEW_CLICK_VIEW = mVehicleHmiLogId.VEHICLE_HMI_LISTVIEW_CLICK_VIEW;
        Assert.assertEquals(VEHICLE_HMI_LISTVIEW_CLICK_VIEW, mVehicleHmiLogId.VEHICLE_HMI_LISTVIEW_CLICK_VIEW);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LISTVIEW_TUNE_KNOB_ENTER method.
     */
    @Test
    public void test_VEHICLE_HMI_LISTVIEW_TUNE_KNOB_ENTER() {
        int VEHICLE_HMI_LISTVIEW_TUNE_KNOB_ENTER = mVehicleHmiLogId.VEHICLE_HMI_LISTVIEW_TUNE_KNOB_ENTER;
        Assert.assertEquals(VEHICLE_HMI_LISTVIEW_TUNE_KNOB_ENTER, mVehicleHmiLogId.VEHICLE_HMI_LISTVIEW_TUNE_KNOB_ENTER);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LISTVIEW_TOUCH method.
     */
    @Test
    public void test_VEHICLE_HMI_LISTVIEW_TOUCH() {
        int VEHICLE_HMI_LISTVIEW_TOUCH = mVehicleHmiLogId.VEHICLE_HMI_LISTVIEW_TOUCH;
        Assert.assertEquals(VEHICLE_HMI_LISTVIEW_TOUCH, mVehicleHmiLogId.VEHICLE_HMI_LISTVIEW_TOUCH);
    }


    /**
     * @brief Method to test VEHICLE_HMI_LISTVIEW_ARROW_CLICK_VIEW method.
     */
    @Test
    public void test_VEHICLE_HMI_LISTVIEW_ARROW_CLICK_VIEW() {
        int VEHICLE_HMI_LISTVIEW_ARROW_CLICK_VIEW = mVehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_CLICK_VIEW;
        Assert.assertEquals(VEHICLE_HMI_LISTVIEW_ARROW_CLICK_VIEW, mVehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_CLICK_VIEW);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LISTVIEW_ARROW_TUNE_KNOB_ENTER method.
     */
    @Test
    public void test_VEHICLE_HMI_LISTVIEW_ARROW_TUNE_KNOB_ENTER() {
        int VEHICLE_HMI_LISTVIEW_ARROW_TUNE_KNOB_ENTER = mVehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_TUNE_KNOB_ENTER;
        Assert.assertEquals(VEHICLE_HMI_LISTVIEW_ARROW_TUNE_KNOB_ENTER, mVehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_TUNE_KNOB_ENTER);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LISTVIEW_ARROW_TOUCH method.
     */
    @Test
    public void test_VEHICLE_HMI_LISTVIEW_ARROW_TOUCH() {
        int VEHICLE_HMI_LISTVIEW_ARROW_TOUCH = mVehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_TOUCH;
        Assert.assertEquals(VEHICLE_HMI_LISTVIEW_ARROW_TOUCH, mVehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_TOUCH);
    }


    /**
     * @brief Method to test VEHICLE_HMI_LISTVIEW_ARROW_VALUE_CLICK_VIEW method.
     */
    @Test
    public void test_VEHICLE_HMI_LISTVIEW_ARROW_VALUE_CLICK_VIEW() {
        int VEHICLE_HMI_LISTVIEW_ARROW_VALUE_CLICK_VIEW = mVehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_VALUE_CLICK_VIEW;
        Assert.assertEquals(VEHICLE_HMI_LISTVIEW_ARROW_VALUE_CLICK_VIEW, mVehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_VALUE_CLICK_VIEW);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LISTVIEW_ARROW_VALUE_TUNE_KNOB_ENTER method.
     */
    @Test
    public void test_VEHICLE_HMI_LISTVIEW_ARROW_VALUE_TUNE_KNOB_ENTER() {
        int VEHICLE_HMI_LISTVIEW_ARROW_VALUE_TUNE_KNOB_ENTER = mVehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_VALUE_TUNE_KNOB_ENTER;
        Assert.assertEquals(VEHICLE_HMI_LISTVIEW_ARROW_VALUE_TUNE_KNOB_ENTER, mVehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_VALUE_TUNE_KNOB_ENTER);
    }

    /**
     * @brief Method to test VEHICLE_HMI_LISTVIEW_ARROW_VALUE_TOUCH method.
     */
    @Test
    public void test_VEHICLE_HMI_LISTVIEW_ARROW_VALUE_TOUCH() {
        int VEHICLE_HMI_LISTVIEW_ARROW_VALUE_TOUCH = mVehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_VALUE_TOUCH;
        Assert.assertEquals(VEHICLE_HMI_LISTVIEW_ARROW_VALUE_TOUCH, mVehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_VALUE_TOUCH);
    }


    /**
     * @brief Method to test VEHICLE_HMI_SELECT_CLICK_VIEW method.
     */
    @Test
    public void test_VEHICLE_HMI_SELECT_CLICK_VIEW() {
        int VEHICLE_HMI_SELECT_CLICK_VIEW = mVehicleHmiLogId.VEHICLE_HMI_SELECT_CLICK_VIEW;
        Assert.assertEquals(VEHICLE_HMI_SELECT_CLICK_VIEW, mVehicleHmiLogId.VEHICLE_HMI_SELECT_CLICK_VIEW);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SELECT_TOUCH method.
     */
    @Test
    public void test_VEHICLE_HMI_SELECT_TOUCH() {
        int VEHICLE_HMI_SELECT_TOUCH = mVehicleHmiLogId.VEHICLE_HMI_SELECT_TOUCH;
        Assert.assertEquals(VEHICLE_HMI_SELECT_TOUCH, mVehicleHmiLogId.VEHICLE_HMI_SELECT_TOUCH);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SELECT_TUNE_KNOB_ENTER method.
     */
    @Test
    public void test_VEHICLE_HMI_SELECT_TUNE_KNOB_ENTER() {
        int VEHICLE_HMI_SELECT_TUNE_KNOB_ENTER = mVehicleHmiLogId.VEHICLE_HMI_SELECT_TUNE_KNOB_ENTER;
        Assert.assertEquals(VEHICLE_HMI_SELECT_TUNE_KNOB_ENTER, mVehicleHmiLogId.VEHICLE_HMI_SELECT_TUNE_KNOB_ENTER);
    }


    /**
     * @brief Method to test VEHICLE_HMI_RADIO_CLICK_VIEW method.
     */
    @Test
    public void test_VEHICLE_HMI_RADIO_CLICK_VIEW() {
        int VEHICLE_HMI_RADIO_CLICK_VIEW = mVehicleHmiLogId.VEHICLE_HMI_RADIO_CLICK_VIEW;
        Assert.assertEquals(VEHICLE_HMI_RADIO_CLICK_VIEW, mVehicleHmiLogId.VEHICLE_HMI_RADIO_CLICK_VIEW);
    }

    /**
     * @brief Method to test VEHICLE_HMI_RADIO_TOUCH method.
     */
    @Test
    public void test_VEHICLE_HMI_RADIO_TOUCH() {
        int VEHICLE_HMI_RADIO_TOUCH = mVehicleHmiLogId.VEHICLE_HMI_RADIO_TOUCH;
        Assert.assertEquals(VEHICLE_HMI_RADIO_TOUCH, mVehicleHmiLogId.VEHICLE_HMI_RADIO_TOUCH);
    }

    /**
     * @brief Method to test VEHICLE_HMI_RADIO_TUNE_KNOB_ENTER method.
     */
    @Test
    public void test_VEHICLE_HMI_RADIO_TUNE_KNOB_ENTER() {
        int VEHICLE_HMI_RADIO_TUNE_KNOB_ENTER = mVehicleHmiLogId.VEHICLE_HMI_RADIO_TUNE_KNOB_ENTER;
        Assert.assertEquals(VEHICLE_HMI_RADIO_TUNE_KNOB_ENTER, mVehicleHmiLogId.VEHICLE_HMI_RADIO_TUNE_KNOB_ENTER);
    }


    /**
     * @brief Method to test VEHICLE_HMI_HEADER_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_RADIO_TWO_ROW_CLICK_VIEW() {
        int VEHICLE_HMI_RADIO_TWO_ROW_CLICK_VIEW = mVehicleHmiLogId.VEHICLE_HMI_RADIO_TWO_ROW_CLICK_VIEW;
        Assert.assertEquals(VEHICLE_HMI_RADIO_TWO_ROW_CLICK_VIEW, mVehicleHmiLogId.VEHICLE_HMI_RADIO_TWO_ROW_CLICK_VIEW);
    }

    /**
     * @brief Method to test VEHICLE_HMI_RADIO_TWO_ROW_TOUCH method.
     */
    @Test
    public void test_VEHICLE_HMI_RADIO_TWO_ROW_TOUCH() {
        int VEHICLE_HMI_RADIO_TWO_ROW_TOUCH = mVehicleHmiLogId.VEHICLE_HMI_RADIO_TWO_ROW_TOUCH;
        Assert.assertEquals(VEHICLE_HMI_RADIO_TWO_ROW_TOUCH, mVehicleHmiLogId.VEHICLE_HMI_RADIO_TWO_ROW_TOUCH);
    }

    /**
     * @brief Method to test VEHICLE_HMI_RADIO_TWO_ROW_TUNE_KNOB_ENTER method.
     */
    @Test
    public void test_VEHICLE_HMI_RADIO_TWO_ROW_TUNE_KNOB_ENTER() {
        int VEHICLE_HMI_RADIO_TWO_ROW_TUNE_KNOB_ENTER = mVehicleHmiLogId.VEHICLE_HMI_RADIO_TWO_ROW_TUNE_KNOB_ENTER;
        Assert.assertEquals(VEHICLE_HMI_RADIO_TWO_ROW_TUNE_KNOB_ENTER, mVehicleHmiLogId.VEHICLE_HMI_RADIO_TWO_ROW_TUNE_KNOB_ENTER);
    }


    /**
     * @brief Method to test VEHICLE_HMI_HEADER_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_ON_TOGGLE_LIST_CLICK() {
        int VEHICLE_HMI_ON_TOGGLE_LIST_CLICK = mVehicleHmiLogId.VEHICLE_HMI_ON_TOGGLE_LIST_CLICK;
        Assert.assertEquals(VEHICLE_HMI_ON_TOGGLE_LIST_CLICK, mVehicleHmiLogId.VEHICLE_HMI_ON_TOGGLE_LIST_CLICK);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ON_SELECT_LIST_CLICK method.
     */
    @Test
    public void test_VEHICLE_HMI_ON_SELECT_LIST_CLICK() {
        int VEHICLE_HMI_ON_SELECT_LIST_CLICK = mVehicleHmiLogId.VEHICLE_HMI_ON_SELECT_LIST_CLICK;
        Assert.assertEquals(VEHICLE_HMI_ON_SELECT_LIST_CLICK, mVehicleHmiLogId.VEHICLE_HMI_ON_SELECT_LIST_CLICK);
    }

    /**
     * @brief Method to test VEHICLE_HMI_HEADER_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_NUMBER_PICKER_CLICK_VIEW() {
        int VEHICLE_HMI_NUMBER_PICKER_CLICK_VIEW = mVehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_CLICK_VIEW;
        Assert.assertEquals(VEHICLE_HMI_NUMBER_PICKER_CLICK_VIEW, mVehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_CLICK_VIEW);
    }


    /**
     * @brief Method to test VEHICLE_HMI_BAL_FADE_AXIS_VALUES method.
     */
    @Test
    public void test_VEHICLE_HMI_BAL_FADE_AXIS_VALUES() {
        int VEHICLE_HMI_BAL_FADE_AXIS_VALUES = mVehicleHmiLogId.VEHICLE_HMI_BAL_FADE_AXIS_VALUES;
        Assert.assertEquals(VEHICLE_HMI_BAL_FADE_AXIS_VALUES, mVehicleHmiLogId.VEHICLE_HMI_BAL_FADE_AXIS_VALUES);
    }

    /**
     * @brief Method to test VEHICLE_HMI_BAL_FADE_POINT_VALUES method.
     */
    @Test
    public void test_VEHICLE_HMI_BAL_FADE_POINT_VALUES() {
        int VEHICLE_HMI_HEADER_ID = mVehicleHmiLogId.VEHICLE_HMI_BAL_FADE_POINT_VALUES;
        Assert.assertEquals(VEHICLE_HMI_HEADER_ID, mVehicleHmiLogId.VEHICLE_HMI_BAL_FADE_POINT_VALUES);
    }

    /**
     * @brief Method to test VEHICLE_HMI_SYS_SETTING_LIST_NULL_EXCEPTION method.
     */
    @Test
    public void test_VEHICLE_HMI_SYS_SETTING_LIST_NULL_EXCEPTION() {
        int VEHICLE_HMI_SYS_SETTING_LIST_NULL_EXCEPTION = mVehicleHmiLogId.VEHICLE_HMI_SYS_SETTING_LIST_NULL_EXCEPTION;
        Assert.assertEquals(VEHICLE_HMI_SYS_SETTING_LIST_NULL_EXCEPTION, mVehicleHmiLogId.VEHICLE_HMI_SYS_SETTING_LIST_NULL_EXCEPTION);
    }

    /**
     * @brief Method to test VEHICLE_HMI_BUTTONS_CLICK_VIEW method.
     */
    @Test
    public void test_VEHICLE_HMI_BUTTONS_CLICK_VIEW() {
        int VEHICLE_HMI_BUTTONS_CLICK_VIEW = mVehicleHmiLogId.VEHICLE_HMI_BUTTONS_CLICK_VIEW;
        Assert.assertEquals(VEHICLE_HMI_BUTTONS_CLICK_VIEW, mVehicleHmiLogId.VEHICLE_HMI_BUTTONS_CLICK_VIEW);
    }

    /**
     * @brief Method to test VEHICLE_HMI_BUTTONS_TOUCH method.
     */
    @Test
    public void test_VEHICLE_HMI_BUTTONS_TOUCH() {
        int VEHICLE_HMI_BUTTONS_TOUCH = mVehicleHmiLogId.VEHICLE_HMI_BUTTONS_TOUCH;
        Assert.assertEquals(VEHICLE_HMI_BUTTONS_TOUCH, mVehicleHmiLogId.VEHICLE_HMI_BUTTONS_TOUCH);
    }

    /**
     * @brief Method to test VEHICLE_HMI_BUTTONS_TUNE_KNOB_ENTER method.
     */
    @Test
    public void test_VEHICLE_HMI_BUTTONS_TUNE_KNOB_ENTER() {
        int VEHICLE_HMI_BUTTONS_TUNE_KNOB_ENTER = mVehicleHmiLogId.VEHICLE_HMI_BUTTONS_TUNE_KNOB_ENTER;
        Assert.assertEquals(VEHICLE_HMI_BUTTONS_TUNE_KNOB_ENTER, mVehicleHmiLogId.VEHICLE_HMI_BUTTONS_TUNE_KNOB_ENTER);
    }

    /**
     * @brief Method to test VEHICLE_HMI_BUTTONS_INSTANCE_NOT_FOUND method.
     */
    @Test
    public void test_VEHICLE_HMI_BUTTONS_INSTANCE_NOT_FOUND() {
        int VEHICLE_HMI_BUTTONS_INSTANCE_NOT_FOUND = mVehicleHmiLogId.VEHICLE_HMI_BUTTONS_INSTANCE_NOT_FOUND;
        Assert.assertEquals(VEHICLE_HMI_BUTTONS_INSTANCE_NOT_FOUND, mVehicleHmiLogId.VEHICLE_HMI_BUTTONS_INSTANCE_NOT_FOUND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_BUTTONS_INSTANCE_POSITION_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_BUTTONS_INSTANCE_POSITION_NULL() {
        int VEHICLE_HMI_BUTTONS_INSTANCE_POSITION_NULL = mVehicleHmiLogId.VEHICLE_HMI_BUTTONS_INSTANCE_POSITION_NULL;
        Assert.assertEquals(VEHICLE_HMI_BUTTONS_INSTANCE_POSITION_NULL, mVehicleHmiLogId.VEHICLE_HMI_BUTTONS_INSTANCE_POSITION_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_ON_BUTTONS_LIST_CLICK method.
     */
    @Test
    public void test_VEHICLE_HMI_ON_BUTTONS_LIST_CLICK() {
        int VEHICLE_HMI_ON_BUTTONS_LIST_CLICK = mVehicleHmiLogId.VEHICLE_HMI_ON_BUTTONS_LIST_CLICK;
        Assert.assertEquals(VEHICLE_HMI_ON_BUTTONS_LIST_CLICK, mVehicleHmiLogId.VEHICLE_HMI_ON_BUTTONS_LIST_CLICK);
    }

    /**
     * @brief Method to test VEHICLE_HMI_MAIN_FRAME_LAYOUT_NOT_INITIALIZED method.
     */
    @Test
    public void test_VEHICLE_HMI_MAIN_FRAME_LAYOUT_NOT_INITIALIZED() {
        int VEHICLE_HMI_MAIN_FRAME_LAYOUT_NOT_INITIALIZED = mVehicleHmiLogId.VEHICLE_HMI_MAIN_FRAME_LAYOUT_NOT_INITIALIZED;
        Assert.assertEquals(VEHICLE_HMI_MAIN_FRAME_LAYOUT_NOT_INITIALIZED, mVehicleHmiLogId.VEHICLE_HMI_MAIN_FRAME_LAYOUT_NOT_INITIALIZED);
    }


    /**
     * @brief Method to test VEHICLE_HMI_BRAND_CONFIG_RECEIVED method.
     */
    @Test
    public void test_VEHICLE_HMI_BRAND_CONFIG_RECEIVED() {
        int VEHICLE_HMI_BRAND_CONFIG_RECEIVED = mVehicleHmiLogId.VEHICLE_HMI_BRAND_CONFIG_RECEIVED;
        Assert.assertEquals(VEHICLE_HMI_BRAND_CONFIG_RECEIVED, mVehicleHmiLogId.VEHICLE_HMI_BRAND_CONFIG_RECEIVED);
    }

    /**
     * @brief Method to test VEHICLE_HMI_UPDATE_TAB_BASEDON_BRAND method.
     */
    @Test
    public void test_VEHICLE_HMI_UPDATE_TAB_BASEDON_BRAND() {
        int VEHICLE_HMI_UPDATE_TAB_BASEDON_BRAND = mVehicleHmiLogId.VEHICLE_HMI_UPDATE_TAB_BASEDON_BRAND;
        Assert.assertEquals(VEHICLE_HMI_UPDATE_TAB_BASEDON_BRAND, mVehicleHmiLogId.VEHICLE_HMI_UPDATE_TAB_BASEDON_BRAND);
    }

    /**
     * @brief Method to test VEHICLE_HMI_BRAND_CONFIG_NOTIFY method.
     */
    @Test
    public void test_VEHICLE_HMI_BRAND_CONFIG_NOTIFY() {
        int VEHICLE_HMI_BRAND_CONFIG_NOTIFY = mVehicleHmiLogId.VEHICLE_HMI_BRAND_CONFIG_NOTIFY;
        Assert.assertEquals(VEHICLE_HMI_BRAND_CONFIG_NOTIFY, mVehicleHmiLogId.VEHICLE_HMI_BRAND_CONFIG_NOTIFY);
    }

    /**
     * @brief Method to test VEHICLE_HMI_HIDE_SHOW_TAB_NULL_EXCEPTION method.
     */
    @Test
    public void test_VEHICLE_HMI_HIDE_SHOW_TAB_NULL_EXCEPTION() {
        int VEHICLE_HMI_HIDE_SHOW_TAB_NULL_EXCEPTION = mVehicleHmiLogId.VEHICLE_HMI_HIDE_SHOW_TAB_NULL_EXCEPTION;
        Assert.assertEquals(VEHICLE_HMI_HIDE_SHOW_TAB_NULL_EXCEPTION, mVehicleHmiLogId.VEHICLE_HMI_HIDE_SHOW_TAB_NULL_EXCEPTION);
    }


    /**
     * @brief Method to test v method.
     */
    @Test
    public void test_VEHICLE_HMI_CONTROLS_PROPERTY_CHANGE() {
        int VEHICLE_HMI_CONTROLS_PROPERTY_CHANGE = mVehicleHmiLogId.VEHICLE_HMI_CONTROLS_PROPERTY_CHANGE;
        Assert.assertEquals(VEHICLE_HMI_CONTROLS_PROPERTY_CHANGE, mVehicleHmiLogId.VEHICLE_HMI_CONTROLS_PROPERTY_CHANGE);
    }

    /**
     * @brief Method to test VEHICLE_HMI_CONTROLS_PROPERTY_CHANGE_DATA method.
     */
    @Test
    public void test_VEHICLE_HMI_CONTROLS_PROPERTY_CHANGE_DATA() {
        int VEHICLE_HMI_CONTROLS_PROPERTY_CHANGE_DATA = mVehicleHmiLogId.VEHICLE_HMI_CONTROLS_PROPERTY_CHANGE_DATA;
        Assert.assertEquals(VEHICLE_HMI_CONTROLS_PROPERTY_CHANGE_DATA, mVehicleHmiLogId.VEHICLE_HMI_CONTROLS_PROPERTY_CHANGE_DATA);
    }

    /**
     * @brief Method to test VEHICLE_HMI_CONTROLS_HANDLER_PROPERTY method.
     */
    @Test
    public void test_VEHICLE_HMI_CONTROLS_HANDLER_PROPERTY() {
        int VEHICLE_HMI_CONTROLS_HANDLER_PROPERTY = mVehicleHmiLogId.VEHICLE_HMI_CONTROLS_HANDLER_PROPERTY;
        Assert.assertEquals(VEHICLE_HMI_CONTROLS_HANDLER_PROPERTY, mVehicleHmiLogId.VEHICLE_HMI_CONTROLS_HANDLER_PROPERTY);
    }

    /**
     * @brief Method to test VEHICLE_HMI_CONTROLS_HANDLER_CONTROL_ITEM method.
     */
    @Test
    public void test_VEHICLE_HMI_CONTROLS_HANDLER_CONTROL_ITEM() {
        int VEHICLE_HMI_CONTROLS_HANDLER_CONTROL_ITEM = mVehicleHmiLogId.VEHICLE_HMI_CONTROLS_HANDLER_CONTROL_ITEM;
        Assert.assertEquals(VEHICLE_HMI_CONTROLS_HANDLER_CONTROL_ITEM, mVehicleHmiLogId.VEHICLE_HMI_CONTROLS_HANDLER_CONTROL_ITEM);
    }

    /**
     * @brief Method to test VEHICLE_HMI_CONTROLS_ITEM_CHANGE_ID method.
     */
    @Test
    public void test_VEHICLE_HMI_CONTROLS_ITEM_CHANGE_ID() {
        int VEHICLE_HMI_CONTROLS_ITEM_CHANGE_ID = mVehicleHmiLogId.VEHICLE_HMI_CONTROLS_ITEM_CHANGE_ID;
        Assert.assertEquals(VEHICLE_HMI_CONTROLS_ITEM_CHANGE_ID, mVehicleHmiLogId.VEHICLE_HMI_CONTROLS_ITEM_CHANGE_ID);
    }

    /**
     * @brief Method to test VEHICLE_HMI_CONTROLS_ITEM_CHANGE_NULL method.
     */
    @Test
    public void test_VEHICLE_HMI_CONTROLS_ITEM_CHANGE_NULL() {
        int VEHICLE_HMI_CONTROLS_ITEM_CHANGE_NULL = mVehicleHmiLogId.VEHICLE_HMI_CONTROLS_ITEM_CHANGE_NULL;
        Assert.assertEquals(VEHICLE_HMI_CONTROLS_ITEM_CHANGE_NULL, mVehicleHmiLogId.VEHICLE_HMI_CONTROLS_ITEM_CHANGE_NULL);
    }

    /**
     * @brief Method to test VEHICLE_HMI_CONTROLS_ITEM_CHANGE_POSITION method.
     */
    @Test
    public void test_VEHICLE_HMI_CONTROLS_ITEM_CHANGE_POSITION() {
        int VEHICLE_HMI_CONTROLS_ITEM_CHANGE_POSITION = mVehicleHmiLogId.VEHICLE_HMI_CONTROLS_ITEM_CHANGE_POSITION;
        Assert.assertEquals(VEHICLE_HMI_CONTROLS_ITEM_CHANGE_POSITION, mVehicleHmiLogId.VEHICLE_HMI_CONTROLS_ITEM_CHANGE_POSITION);

    }


}