/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.tbmcontrollerlib;

import org.junit.jupiter.api.Test;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolservice.FcaTbmControlService;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IFcaTbmControlService;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.EResetType;

import com.fca.uconnect.CallSequenceInvalid;
import com.fca.uconnect.NoCallActive;
import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.TimeoutException;
import com.fca.uconnect.managers.ITBMController;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;

import android.os.RemoteException;
import android.os.IBinder;
import android.os.Binder;
import android.content.Intent;

import static java.lang.System.out;

class TBMControllerTest {

    static int m_state;

    /**
     * The test case of getting version
     * Expected result: Returned version equals to "2.6"
     */
    @Test
    void MRL_8824_UT_001_test_getManagerVersion() {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);

        String result = controller.getManagerVersion();
        assertEquals("2.6", result);
    }

    /**
     * The test case of setting WiFi on/off state
     * Expected result: Return code equals to true
     */
    @Test
    void MRL_8824_UT_005_test_set_WiFiOnOff_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result;

        result = controller.setWiFiOnOff(true);
        assertTrue(result);
    }

    /**
     * The test case of setting WiFi on/off state
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_006_test_set_WiFiOnOff_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result;

        result = controller.setWiFiOnOff(false);
        assertFalse(result);
    }

    /**
     * The test case of setting WiFi on/off state
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_007_test_set_WiFiOnOff_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result;

        result = controller.setWiFiOnOff(false);
        assertFalse(result);
    }

    /**
     * The test case of getting privacy mode
     * Expected result: Returned mode equals to true
     */
    @Test
    void MRL_8824_UT_008_test_get_PrivacyMode_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result;

        result = controller.getPrivacyMode();
        assertTrue(result);
    }

    /**
     * The test case of getting privacy mode
     * Expected result: Returned mode equals to false
     */
    @Test
    void MRL_8824_UT_009_test_get_PrivacyMode_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result;

        result = controller.getPrivacyMode();
        assertFalse(result);
    }

    /**
     * The test case of getting privacy mode
     * Expected result: Returned mode equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_010_test_get_PrivacyMode_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result;

        result = controller.getPrivacyMode();
        assertFalse(result);
    }

    /**
     * The test case of setting privacy mode
     * Expected result: Return code equals to true
     */
    @Test
    void MRL_8824_UT_011_test_set_PrivacyMode_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result;

        result = controller.setPrivacyMode(true);
        assertTrue(result);
    }

    /**
     * The test case of setting privacy mode
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_012_test_set_PrivacyMode_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result;

        result = controller.setPrivacyMode(true);
        assertFalse(result);
    }

    /**
     * The test case of setting privacy mode
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_013_test_set_PrivacyMode_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result;

        result = controller.setPrivacyMode(true);
        assertFalse(result);
    }

    /**
     * The test case of getting WiFi SSID
     * Expected result: Returned SSID equals to "TstSSID"
     */
    @Test
    void MRL_8824_UT_014_test_get_WiFiSSID_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        String res;

        res = controller.getWiFiSSID();
        assertEquals("TstSSID", res);
    }

    /**
     * The test case of getting WiFi SSID
     * Expected result: Returned SSID equals to ""
     */
    @Test
    void MRL_8824_UT_015_test_get_WiFiSSID_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        String res;

        res = controller.getWiFiSSID();
        assertEquals("", res);
    }

    /**
     * The test case of getting WiFi SSID
     * Expected result: Returned SSID equals to "" due to thrown exception
     */
    @Test
    void MRL_8824_UT_016_test_get_WiFiSSID_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        String res;

        res = controller.getWiFiSSID();
        assertEquals("", res);
    }

    /**
     * The test case of setting WiFi SSID equal to "TstSSID"
     * Expected result: Return code equals to true
     */
    @Test
    void MRL_8824_UT_017_test_set_WiFiSSID_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean res = true;

        res = controller.setWiFiSSID("TstSSID");
        assertTrue(res);
    }

    /**
     * The test case of setting WiFi SSID equal to ""
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_018_test_set_WiFiSSID_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean res = true;

        res = controller.setWiFiSSID("");
        assertFalse(res);
    }

    /**
     * The test case of setting null WiFi SSID
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_019_test_set_WiFiSSID_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean res = true;

        res = controller.setWiFiSSID(null);
        assertFalse(res);
    }

    /**
     * The test case of getting WiFi password
     * Expected result: Returned password equals to "TstPassword"
     */
    @Test
    void MRL_8824_UT_020_test_get_WiFiPassword_true() throws PropertyNotSupported, TimeoutException {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        String res;

        res = controller.getWiFiPassword();
        assertEquals("TstPassword", res);
    }

    /**
     * The test case of getting WiFi password
     * Expected result: Returned password equals to ""
     */
    @Test
    void MRL_8824_UT_021_test_get_WiFiPassword_false() throws PropertyNotSupported, TimeoutException {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        String res;

        res = controller.getWiFiPassword();
        assertEquals("", res);
    }

    /**
     * The test case of getting WiFi password
     * Expected result: Returned password equals to "" due to thrown exception
     */
    @Test
    void MRL_8824_UT_022_test_get_WiFiPassword_exception() throws PropertyNotSupported, TimeoutException {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        String res;

        res = controller.getWiFiPassword();
        assertEquals("", res);

        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXEC_EXCEPTION);
        res = controller.getWiFiPassword();
        assertEquals("", res);

        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXEC_EXCEPTION_SECURITY_MSG);
        boolean threw = false;
        try {
            res = controller.getWiFiPassword();
        } catch (SecurityException ex) {
            threw = true;
        }
        assertTrue(threw);
        assertEquals("", res);

        service.setRetMode(IFcaTbmControlService.TST_RETMODE_INTERRUPT_EXCEPTION);
        res = controller.getWiFiPassword();
        assertEquals("", res);

    }

    /**
     * The test case of getting WiFi password
     * Expected result: Returned password equals to "" due to thrown exception
     */
    @Test
    void MRL_8824_UT_022_test_get_WiFiPassword_Timeout_exception() throws PropertyNotSupported, TimeoutException {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_SLEEP);

        assertThrows(TimeoutException.class, () -> {
            controller.getWiFiPassword();
        });
    }

    /**
     * The test case of setting WiFi password equal to "TstPassword"
     * Expected result: Return code equals to true
     */
    @Test
    void MRL_8824_UT_023_test_set_WiFiPassword_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean res = true;

        res = controller.setWiFiPassword("TstPassword");
        assertTrue(res);
    }

    /**
     * The test case of setting WiFi password equal to ""
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_024_test_set_WiFiPassword_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean res = true;

        res = controller.setWiFiPassword("");
        assertFalse(res);
    }

    /**
     * The test case of setting WiFi password equal null
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_025_test_set_WiFiPassword_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean res = true;

        res = controller.setWiFiPassword(null);
        assertFalse(res);
    }

    /**
     * The test case of getting list of connected WiFi devices
     * Expected result: Returned list equals to {"aaa", "bbb", "ccc"}
     */
    @Test
    void MRL_8824_UT_026_test_getWiFiConnectedDeviceList_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        String[] result;
        String[] expected= {"aaa", "bbb", "ccc"};

        result = controller.getWiFiConnectedDeviceList();
        assertArrayEquals(expected, result);
    }

    /**
     * The test case of getting list of connected WiFi devices
     * Expected result: Returned list is empty
     */
    @Test
    void MRL_8824_UT_027_test_getWiFiConnectedDeviceList_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        String[] result;
        String[] expected = {};

        result = controller.getWiFiConnectedDeviceList();
        assertArrayEquals(expected, result);
    }

    /**
     * The test case of getting list of connected WiFi devices
     * Expected result: Returned list is empty due to thrown exception
     */
    @Test
    void MRL_8824_UT_028_test_getWiFiConnectedDeviceList_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        String[] result;
        String[] expected = {};

        result = controller.getWiFiConnectedDeviceList();
        assertArrayEquals(expected, result);
    }

    /**
     * The test case of performing reset operation
     * Expected result: Return code equals to true
     */
    @Test
    void MRL_8824_UT_029_test_tbmReset_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result = false;

        result = controller.tbmReset(ITBMController.TYPE_RESET_RESTORE_APP);
        assertTrue(result);
    }

    /**
     * The test case of performing reset operation
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_030_test_tbmReset_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result = false;

        result = controller.tbmReset(ITBMController.TYPE_RESET_CLEAR_PERSONAL_DATA);
        assertFalse(result);
    }

    /**
     * The test case of performing reset operation
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_031_test_tbmReset_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result = false;

        result = controller.tbmReset(ITBMController.TYPE_RESET_RESTORE_DEFAULT_SETTING);
        assertFalse(result);
    }

    /**
     * The test case of making (preparing) assist call
     * Expected result: Return code equals to true
     */
    @Test
    void MRL_8824_UT_032_test_make_AssistCall_true() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result = false;

        result = controller.makeAssistCall(ITBMController.TYPE_CALL_ASSIST);
        assertTrue(result);
    }

    /**
     * The test case of making (preparing) assist call
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_033_test_make_AssistCall_false() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result = false;

        result = controller.makeAssistCall(ITBMController.TYPE_CALL_Concierge);
        assertFalse(result);
    }

    /**
     * The test case of making (preparing) assist call
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_034_test_make_AssistCall_exception() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result = false;

        result = controller.makeAssistCall(ITBMController.TYPE_CALL_NoCall);
        assertFalse(result);
    }

    /**
     * The test case of starting assist call
     * Expected result: Return code equals to true
     */
    @Test
    void MRL_8824_UT_035_test_start_AssistCall_true() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result = false;

        result = controller.startAssistCall();
        assertTrue(result);
    }

    /**
     * The test case of starting assist call
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_036_test_start_AssistCall_false() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result = false;

        result = controller.startAssistCall();
        assertFalse(result);
    }

    /**
     * The test case of starting assist call
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_037_test_start_AssistCall_exception() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result = false;

        result = controller.startAssistCall();
        assertFalse(result);
    }

    /**
     * The test case of terminating assist call
     * Expected result: Return code equals to true
     */
    @Test
    void MRL_8824_UT_038_test_terminate_AssistCall_true() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result = false;

        result = controller.terminateAssistCall();
        assertTrue(result);
    }

    /**
     * The test case of terminating assist call
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_039_test_terminate_AssistCall_false() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result = false;

        result = controller.terminateAssistCall();
        assertFalse(result);
    }

    /**
     * The test case of terminating assist call
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_040_test_terminate_AssistCall_exception() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result = false;

        result = controller.terminateAssistCall();
        assertFalse(result);
    }

    /**
     * The test case of canceling assist call
     * Expected result: Return code equals to true
     */
    @Test
    void MRL_8824_UT_041_test_cancel_AssistCall_true() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result = false;

        result = controller.cancelAssistCall();
        assertTrue(result);
    }

    /**
     * The test case of canceling assist call
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_042_test_cancel_AssistCall_false() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result = false;

        result = controller.cancelAssistCall();
        assertFalse(result);
    }

    /**
     * The test case of canceling assist call
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_043_test_cancel_AssistCall_exception() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result = false;

        result = controller.cancelAssistCall();
        assertFalse(result);
    }

    /**
     * The test case of making (preparing) IVA call
     * Expected result: Return code equals to true
     */
    @Test
    void MRL_8824_UT_044_test_make_IVACall_true() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result = false;

        result = controller.makeIVAcall();
        assertTrue(result);
    }

    /**
     * The test case of making (preparing) IVA call
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_045_test_make_IVACall_false() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result = false;

        result = controller.makeIVAcall();
        assertFalse(result);
    }

    /**
     * The test case of making (preparing) IVA call
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_046_test_make_IVACall_exception() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result = false;

        result = controller.makeIVAcall();
        assertFalse(result);
    }

    /**
     * The test case of starting IVA call
     * Expected result: Return code equals to true
     */
    @Test
    void MRL_8824_UT_047_test_start_IVACall_true() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result = false;

        result = controller.startIVACall();
        assertTrue(result);
    }

    /**
     * The test case of starting IVA call
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_048_test_start_IVACall_false() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result = false;

        result = controller.startIVACall();
        assertFalse(result);
    }

    /**
     * The test case of starting IVA call
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_049_test_start_IVACall_exception() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result = false;

        result = controller.startIVACall();
        assertFalse(result);
    }

    /**
     * The test case of terminating IVA call
     * Expected result: Return code equals to true
     */
    @Test
    void MRL_8824_UT_050_test_terminate_IVACall_true() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result = false;

        result = controller.terminateIVACall();
        assertTrue(result);
    }

    /**
     * The test case of terminating IVA call
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_051_test_terminate_IVACall_false() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result = false;

        result = controller.terminateIVACall();
        assertFalse(result);
    }

    /**
     * The test case of terminating IVA call
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_052_test_terminate_IVACall_exception() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result = false;

        result = controller.terminateIVACall();
        assertFalse(result);
    }

    /**
     * The test case of canceling IVA call
     * Expected result: Return code equals to true
     */
    @Test
    void MRL_8824_UT_053_test_cancel_IVACall_true() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result = false;

        result = controller.cancelIVACall();
        assertTrue(result);
    }

    /**
     * The test case of canceling IVA call
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_054_test_cancel_IVACall_false() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result = false;

        result = controller.cancelIVACall();
        assertFalse(result);
    }

    /**
     * The test case of canceling IVA call
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_055_test_cancel_IVACall_exception() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result = false;

        result = controller.cancelIVACall();
        assertFalse(result);
    }

    /**
     * The test case of making (preparing) E-call
     * Expected result: Return code equals to true
     */
    @Test
    void MRL_8824_UT_056_test_make_ECall_true() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result = false;

        result = controller.makeEcall();
        assertTrue(result);
    }

    /**
     * The test case of making (preparing) E-call
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_057_test_make_ECall_false() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result = false;

        result = controller.makeEcall();
        assertFalse(result);
    }

    /**
     * The test case of making (preparing) E-call
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_058_test_make_ECall_exception() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result = false;

        result = controller.makeEcall();
        assertFalse(result);
    }

    /**
     * The test case of terminating E-call
     * Expected result: Return code equals to true
     */
    @Test
    void MRL_8824_UT_062_test_terminate_ECall_true() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result = false;

        result = controller.terminateECall();
        assertTrue(result);
    }

    /**
     * The test case of terminating E-call
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_063_test_terminate_ECall_false() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result = false;

        result = controller.terminateECall();
        assertFalse(result);
    }

    /**
     * The test case of terminating E-call
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_064_test_terminate_ECall_exception() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result = false;

        result = controller.terminateECall();
        assertFalse(result);
    }

    /**
     * The test case of canceling E-call
     * Expected result: Return code equals to true
     */
    @Test
    void MRL_8824_UT_065_test_cancel_ECall_true() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result = false;

        result = controller.cancelECall();
        assertTrue(result);
    }

    /**
     * The test case of canceling E-call
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_066_test_cancel_ECall_false() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result = false;

        result = controller.cancelECall();
        assertFalse(result);
    }

    /**
     * The test case of canceling E-call
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_067_test_cancel_ECall_exception() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result = false;

        result = controller.cancelECall();
        assertFalse(result);
    }

    /**
     * The test case of getting call state
     * Expected result: Returned call state equals to 1
     */
    @Test
    void MRL_8824_UT_068_test_getCallState_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        int result;

        result = controller.getCallState();
        assertEquals(1, result);
    }

    /**
     * The test case of getting call state
     * Expected result: Returned call state equals to 2
     */
    @Test
    void MRL_8824_UT_069_test_getCallState_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        int result;

        result = controller.getCallState();
        assertEquals(2, result);
    }

    /**
     * The test case of getting call state
     * Expected result: Returned call state equals to 0 due to thrown exception
     */
    @Test
    void MRL_8824_UT_070_test_getCallState_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        int result;

        result = controller.getCallState();
        assertEquals(0, result);
    }

    /**
     * The test case of getting call type
     * Expected result: Returned call type equals to 1
     */
    @Test
    void MRL_8824_UT_071_test_getCallType_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        int result;

        result = controller.getCallType();
        assertEquals(1, result);
    }

    /**
     * The test case of getting call type
     * Expected result: Returned call type equals to 2
     */
    @Test
    void MRL_8824_UT_072_test_getCallType_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        int result;

        result = controller.getCallType();
        assertEquals(2, result);
    }

    /**
     * The test case of getting call type
     * Expected result: Returned call type equals to 0 due to thrown exception
     */
    @Test
    void MRL_8824_UT_073_test_getCallType_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        int result;

        result = controller.getCallType();
        assertEquals(0, result);
    }

    /**
     * The test case of getting WiFi status
     * Expected result: Returned WiFi status equals to 1
     */
    @Test
    void MRL_8824_UT_074_test_getWiFiSts_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        int result;

        result = controller.getWiFiSts();
        assertEquals(1, result);
    }

    /**
     * The test case of getting WiFi status
     * Expected result: Returned WiFi status equals to 2
     */
    @Test
    void MRL_8824_UT_075_test_getWiFiSts_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        int result;

        result = controller.getWiFiSts();
        assertEquals(2, result);
    }

    /**
     * The test case of getting WiFi status
     * Expected result: Returned WiFi status equals to 0 due to thrown exception
     */
    @Test
    void MRL_8824_UT_076_test_getWiFiSts_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        int result;

        result = controller.getWiFiSts();
        assertEquals(0, result);
    }

    /**
     * The test case of getting LTE status
     * Expected result: Returned LTE status equals to 1
     */
    @Test
    void MRL_8824_UT_077_test_getLTESts_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        int result;

        result = controller.getLTESts();
        assertEquals(1, result);
    }

    /**
     * The test case of getting LTE status
     * Expected result: Returned LTE status equals to 2
     */
    @Test
    void MRL_8824_UT_078_test_getLTESts_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        int result;

        result = controller.getLTESts();
        assertEquals(2, result);
    }

    /**
     * The test case of getting LTE status
     * Expected result: Returned LTE status equals to 0 due to thrown exception
     */
    @Test
    void MRL_8824_UT_079_test_getLTESts_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        int result;

        result = controller.getLTESts();
        assertEquals(0, result);
    }

    /**
     * The test case of getting signal status
     * Expected result: Returned signal status equals to 1
     */
    @Test
    void MRL_8824_UT_080_test_getSigStat_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        int result;

        result = controller.getSigStat();
        assertEquals(1, result);
    }

    /**
     * The test case of getting signal status
     * Expected result: Returned signal status equals to 2
     */
    @Test
    void MRL_8824_UT_081_test_getSigStat_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        int result;

        result = controller.getSigStat();
        assertEquals(2, result);
    }

    /**
     * The test case of getting signal status
     * Expected result: Returned signal status equals to 0 due to thrown exception
     */
    @Test
    void MRL_8824_UT_082_test_getSigStat_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        int result;

        result = controller.getSigStat();
        assertEquals(0, result);
    }

    /**
     * The test case of getting concierge enabled state
     * Expected result: Returned concierge enabled state equals to true
     */
    @Test
    void MRL_8824_UT_083_test_getConciergeEnabled_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result;

        result = controller.getConciergeEnabled();
        assertTrue(result);
    }

    /**
     * The test case of getting concierge enabled state
     * Expected result: Returned concierge enabled state equals to false
     */
    @Test
    void MRL_8824_UT_084_test_getConciergeEnabled_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result;

        result = controller.getConciergeEnabled();
        assertFalse(result);
    }

    /**
     * The test case of getting concierge enabled state
     * Expected result: Returned concierge enabled state equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_085_test_getConciergeEnabled_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result;

        result = controller.getConciergeEnabled();
        assertFalse(result);
    }

    /**
     * The test case of getting call provisioning enabled state
     * Expected result: Returned call provisioning enabled state equals to true
     */
    @Test
    void MRL_8824_UT_086_test_getCallProvisioningEnabled_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result;

        result = controller.getCallProvisioningEnabled(0);
        assertTrue(result);
    }

    /**
     * The test case of getting call provisioning enabled state
     * Expected result: Returned call provisioning enabled state equals to false
     */
    @Test
    void MRL_8824_UT_087_test_getCallProvisioningEnabled_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result;

        result = controller.getCallProvisioningEnabled(0);
        assertFalse(result);
    }

    /**
     * The test case of getting call provisioning enabled state
     * Expected result: Returned call provisioning enabled state equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_088_test_getCallProvisioningEnabled_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result;

        result = controller.getCallProvisioningEnabled(0);
        assertFalse(result);
    }

    public class FcaWiFiStateChangeImpl implements ITBMController.FcaWiFiStateChange
            //public class FcaWiFiStateChangeImpl implements IWiFiStateChangeCallback
    {
        public void onWiFiSSIDChanged(String ssid){
            m_state = 0;
        }
        public void onWiFiPasswordChanged(String password) {
            m_state = 0;
        }
        public void onWiFiStsChanged(int wifiSts) {
            m_state = 0;
        }
    }

    public class FcaPrivacyModeChangeImpl implements ITBMController.FcaPrivacyModeChange
    {
        public void onPrivacyModeChanged(boolean privacyMode) {
            m_state = 0;
        }
    }

    public class FcaCallStateChangeImpl implements ITBMController.FcaCallStateChange
    {
        public void onCallStateChanged(int callType, int callState) {
            m_state = 0;
        }
    }

    public class FcaDeviceListChangeImpl implements ITBMController.FcaDeviceListChange
    {
        public void onDeviceListChanged(final String[] deviceList) {
            m_state = 0;
        }
    }

    public class FcaSubscriptionChangeImpl implements ITBMController.FcaSubscriptionChange
    {
        public void onConciergeChanged(boolean conciergeEnabled) {
            m_state = 0;
        }

        public void onCallProvisioningChanged(boolean provisioningEnabled) {
            m_state = 0;
        }
    }

    public class FcaSignalStatusChangeImpl implements ITBMController.FcaSignalStatusChange
    {
        public void onWiFiStsChanged(int wifiSts) {
            m_state = 0;
        }

        public void onLTEStsChanged(int lteSts) {
            m_state = 0;
        }

        public void onSigStatChanged(int sigStat) {
            m_state = 0;
        }
    }

    public class ErrorCallBackImpl implements ITBMController.ErrorCallBack
    {
        public void onWiFiFailStsChanged(boolean wifiFailSts) {
            m_state = 0;
        }

        public void onBUBFailStsChanged(int bubFailSts) {
            m_state = 0;
        }

        public void onGPSFailStsChanged(boolean gpsFailSts) {
            m_state = 0;
        }

        public void onEcallFailStsChanged(boolean sosFailSts) {
            m_state = 0;
        }

        public void onSystemFailStsChanged(boolean systemFailSts) {
            m_state = 0;
        }
    }

    public class ResetCallBackImpl implements ITBMController.FcaResetCallBack
    {
        public void onResetAckReceived(final int Reset_Type) {
            m_state = 0;
        }

        public void onResetFail(final int Reset_Type) {
            m_state = 0;
        }
    }

    /**
     * The test case of registering null WiFi change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_089_test_registerWiFiStateChange_null() throws PropertyNotSupported, RemoteException {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean result;

        // check behavior if we try to register null
        result = controller.registerWiFiStateChange(null);
        assertFalse(result);
    }

    /**
     * The test case of registering WiFi change callback
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_090_test_registerWiFiStateChange_exception() throws PropertyNotSupported, RemoteException {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaWiFiStateChangeImpl fcaWiFiStateChange = new FcaWiFiStateChangeImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        result = controller.registerWiFiStateChange(fcaWiFiStateChange);
        assertFalse(result);
    }

    /**
     * The test case of registering WiFi change callback and invocation of the
     * callback functions onWiFiSSIDChanged, onWiFiPasswordChanged, onWiFiOnOffChanged
     * Expected result: Return code of registration method equals to true,
     * field m_state equals to 0 after each callback function invocation
     */
    @Test
    void MRL_8824_UT_091_test_registerWiFiStateChange_true() throws PropertyNotSupported, RemoteException {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaWiFiStateChangeImpl fcaWiFiStateChange = new FcaWiFiStateChangeImpl();
        boolean result;

        // check case if service returns true
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerWiFiStateChange(fcaWiFiStateChange);
        assertTrue(result);

        // check callback behavior
        m_state = 1;
        service.m_fcaWiFiStateChange.onWiFiSSIDChanged("");
        assertEquals(m_state, 0);
        m_state = 1;
        service.m_fcaWiFiStateChange.onWiFiPasswordChanged("");
        assertEquals(m_state, 0);
        m_state = 1;
        service.m_fcaWiFiStateChange.onWiFiStsChanged(0);
        assertEquals(m_state, 0);
    }

    /**
     * The test case of registering WiFi change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_092_test_registerWiFiStateChange_false() throws PropertyNotSupported, RemoteException {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaWiFiStateChangeImpl fcaWiFiStateChange = new FcaWiFiStateChangeImpl();
        boolean result;

        // check case if service returns false
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        result = controller.registerWiFiStateChange(fcaWiFiStateChange);
        assertFalse(result);
    }

    /**
     * The test case of double registering of the same WiFi change callback
     * Expected result: Return code equals to true for the first registration
     * and false for the second one
     */
    @Test
    void MRL_8824_UT_093_test_registerWiFiStateChange_twice() throws PropertyNotSupported, RemoteException {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaWiFiStateChangeImpl fcaWiFiStateChange = new FcaWiFiStateChangeImpl();
        boolean result;

        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerWiFiStateChange(fcaWiFiStateChange);
        assertTrue(result);
        result = controller.registerWiFiStateChange(fcaWiFiStateChange);
        assertFalse(result);
    }

    /**
     * The test case of unregistering null WiFi change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_094_test_unregisterWiFiStateChange_null() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaWiFiStateChangeImpl fcaWiFiStateChange = new FcaWiFiStateChangeImpl();
        boolean result;

        // check behavior if we try to unregister null
        result = controller.unregisterWiFiStateChange(null);
        assertFalse(result);
    }

    /**
     * The test case of unregistering WiFi change callback
     * Expected result: Return code equals to true for registration and
     * false to unregistration due to thrown exception
     */
    @Test
    void MRL_8824_UT_095_test_unregisterWiFiStateChange_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaWiFiStateChangeImpl fcaWiFiStateChange = new FcaWiFiStateChangeImpl();
        boolean result;

        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerWiFiStateChange(fcaWiFiStateChange);
        assertTrue(result);
        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        result = controller.unregisterWiFiStateChange(fcaWiFiStateChange);
        assertFalse(result);
    }

    /**
     * The test case of unregistering WiFi change callback
     * Expected result: Return code equals to true for registration and
     * false to unregistration
     */
    @Test
    void MRL_8824_UT_096_test_unregisterWiFiStateChange_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaWiFiStateChangeImpl fcaWiFiStateChange = new FcaWiFiStateChangeImpl();
        boolean result;

        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerWiFiStateChange(fcaWiFiStateChange);
        assertTrue(result);
        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        result = controller.unregisterWiFiStateChange(fcaWiFiStateChange);
        assertFalse(result);
    }

    /**
     * The test case of registering unregistering two WiFi change callbacks
     * and then unregistering them ("happy flow" - all the operations should complete successfully)
     * Expected result: Return code equals to true for all the 4 operations
     */
    @Test
    void MRL_8824_UT_097_test_unregisterWiFiStateChange_happy() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaWiFiStateChangeImpl fcaWiFiStateChange = new FcaWiFiStateChangeImpl();
        FcaWiFiStateChangeImpl fcaWiFiStateChange1 = new FcaWiFiStateChangeImpl();
        boolean result;

        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        // check unregister for two callbacks: 1) without real call to servise 2)with real call
        result = controller.registerWiFiStateChange(fcaWiFiStateChange);
        assertTrue(result);
        result = controller.registerWiFiStateChange(fcaWiFiStateChange1);
        assertTrue(result);

        //unregister call to servise will not be performed because fcaWiFiStateChange1
        // is still registered
        result = controller.unregisterWiFiStateChange(fcaWiFiStateChange);
        assertTrue(result);

        // now unregister call to servise will be performed
        result = controller.unregisterWiFiStateChange(fcaWiFiStateChange1);
        assertTrue(result);
    }

    /**
     * The test case of double unregistering of the same WiFi change callback
     * Expected result: Return code equals to true for registration, true for
     * the first unregistration and false for the second one
     */
    @Test
    void MRL_8824_UT_098_test_unregisterWiFiStateChange_twice() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaWiFiStateChangeImpl fcaWiFiStateChange = new FcaWiFiStateChangeImpl();
        boolean result;

        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerWiFiStateChange(fcaWiFiStateChange);
        assertTrue(result);

        result = controller.unregisterWiFiStateChange(fcaWiFiStateChange);
        assertTrue(result);

        //check behavior if we try to unregister callback again
        result = controller.unregisterWiFiStateChange(fcaWiFiStateChange);
        assertFalse(result);
    }

    /**
     * The test case of registering null privacy mode change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_099_test_registerPrivacyModeChange_null() throws PropertyNotSupported, RemoteException {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean result;

        // check behavior if we try to register null
        result = controller.registerPrivacyModeChange(null);
        assertFalse(result);
    }

    /**
     * The test case of registering privacy mode change callback
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_100_test_registerPrivacyModeChange_exception() throws PropertyNotSupported, RemoteException {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaPrivacyModeChangeImpl fcaPrivacyModeChange = new FcaPrivacyModeChangeImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        result = controller.registerPrivacyModeChange(fcaPrivacyModeChange);
        assertFalse(result);
    }

    /**
     * The test case of registering privacy mode change callback and invocation of the
     * callback function onPrivacyModeChanged
     * Expected result: Return code of registration method equals to true,
     * field m_state equals to 0 after callback function invocation
     */
    @Test
    void MRL_8824_UT_101_test_registerPrivacyModeChange_true() throws PropertyNotSupported, RemoteException {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaPrivacyModeChangeImpl fcaPrivacyModeChange = new FcaPrivacyModeChangeImpl();
        boolean result;

        // check case if service returns true
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerPrivacyModeChange(fcaPrivacyModeChange);
        assertTrue(result);

        // check callback behavior
        m_state = 1;
        service.m_fcaPrivacyModeChange.onPrivacyModeChanged(true);
        assertEquals(m_state, 0);
    }

    /**
     * The test case of registering privacy mode change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_102_test_registerPrivacyModeChange_false() throws PropertyNotSupported, RemoteException {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaPrivacyModeChangeImpl fcaPrivacyModeChange = new FcaPrivacyModeChangeImpl();
        boolean result;

        // check case if service returns false
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        result = controller.registerPrivacyModeChange(fcaPrivacyModeChange);
        assertFalse(result);
    }

    /**
     * The test case of double registering of the same privacy mode change callback
     * Expected result: Return code equals to true for the first registration
     * and false for the second one
     */
    @Test
    void MRL_8824_UT_103_test_registerPrivacyModeChange_twice() throws PropertyNotSupported, RemoteException {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaPrivacyModeChangeImpl fcaPrivacyModeChange = new FcaPrivacyModeChangeImpl();
        boolean result;

        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerPrivacyModeChange(fcaPrivacyModeChange);
        assertTrue(result);
        result = controller.registerPrivacyModeChange(fcaPrivacyModeChange);
        assertFalse(result);
    }

    /**
     * The test case of unregistering null privacy mode change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_104_test_unregisterPrivacyModeChange_null() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean result;

        // check behavior if we try to unregister null
        result = controller.unregisterPrivacyModeChange(null);
        assertFalse(result);
    }

    /**
     * The test case of unregistering privacy mode change callback
     * Expected result: Return code equals to true for registration and
     * false to unregistration due to thrown exception
     */
    @Test
    void MRL_8824_UT_105_test_unregisterPrivacyModeChange_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaPrivacyModeChangeImpl fcaPrivacyModeChange = new FcaPrivacyModeChangeImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerPrivacyModeChange(fcaPrivacyModeChange);
        assertTrue(result);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        result = controller.unregisterPrivacyModeChange(fcaPrivacyModeChange);
        assertFalse(result);
    }

    /**
     * The test case of unregistering privacy mode change callback
     * Expected result: Return code equals to true for registration and
     * false to unregistration
     */
    @Test
    void MRL_8824_UT_106_test_unregisterPrivacyModeChange_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaPrivacyModeChangeImpl fcaPrivacyModeChange = new FcaPrivacyModeChangeImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerPrivacyModeChange(fcaPrivacyModeChange);
        assertTrue(result);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        result = controller.unregisterPrivacyModeChange(fcaPrivacyModeChange);
        assertFalse(result);
    }

    /**
     * The test case of registering unregistering two privacy mode change callbacks
     * and then unregistering them ("happy flow" - all the operations should complete successfully)
     * Expected result: Return code equals to true for all the 4 operations
     */
    @Test
    void MRL_8824_UT_107_test_unregisterPrivacyModeChange_happy() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaPrivacyModeChangeImpl fcaPrivacyModeChange = new FcaPrivacyModeChangeImpl();
        FcaPrivacyModeChangeImpl fcaPrivacyModeChange1 = new FcaPrivacyModeChangeImpl();
        boolean result;

        // check unregister for two callbacks: 1) without real call to servise 2)with real call
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerPrivacyModeChange(fcaPrivacyModeChange);
        assertTrue(result);
        result = controller.registerPrivacyModeChange(fcaPrivacyModeChange1);
        assertTrue(result);

        //unregister call to servise will not be performed because fcaPrivacyModeChange1
        // is still registered
        result = controller.unregisterPrivacyModeChange(fcaPrivacyModeChange);
        assertTrue(result);

        // now unregister call to servise will be performed
        result = controller.unregisterPrivacyModeChange(fcaPrivacyModeChange1);
        assertTrue(result);
    }

    /**
     * The test case of double unregistering of the same privacy mode  change callback
     * Expected result: Return code equals to true for registration, true for
     * the first unregistration and false for the second one
     */
    @Test
    void MRL_8824_UT_108_test_unregisterPrivacyModeChange_twice() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaPrivacyModeChangeImpl fcaPrivacyModeChange = new FcaPrivacyModeChangeImpl();
        boolean result;

        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerPrivacyModeChange(fcaPrivacyModeChange);
        assertTrue(result);
        result = controller.unregisterPrivacyModeChange(fcaPrivacyModeChange);
        assertTrue(result);
        result = controller.unregisterPrivacyModeChange(fcaPrivacyModeChange);
        assertFalse(result);
    }

    /**
     * The test case of registering null signal status change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_109_test_registerSignalStatusChange_null() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean result;

        // check behavior if we try to register null
        result = controller.registerSignalStatusChange(null);
        assertFalse(result);
    }

    /**
     * The test case of registering signal status change callback
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_110_test_registerSignalStatusChange_exception() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaSignalStatusChangeImpl fcaSignalStatusChange = new FcaSignalStatusChangeImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        result = controller.registerSignalStatusChange(fcaSignalStatusChange);
        assertFalse(result);
    }

    /**
     * The test case of registering signal status change callback and invocation of the
     * callback functions onWiFiStsChanged, onLTEStsChanged, onSigStatChanged
     * Expected result: Return code of registration method equals to true,
     * field m_state equals to 0 after each callback function invocation
     */
    @Test
    void MRL_8824_UT_111_test_registerSignalStatusChange_true() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaSignalStatusChangeImpl fcaSignalStatusChange = new FcaSignalStatusChangeImpl();
        boolean result;

        // check case if service returns true
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerSignalStatusChange(fcaSignalStatusChange);
        assertTrue(result);

        // check callback behavior
        m_state = 1;
        service.m_fcaSignalStatusChange.onLTEStsChanged(0);
        assertEquals(m_state, 0);
        m_state = 1;
        service.m_fcaSignalStatusChange.onSigStatChanged(0);
        assertEquals(m_state, 0);
    }

    /**
     * The test case of registering signal status change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_112_test_registerSignalStatusChange_false() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaSignalStatusChangeImpl fcaSignalStatusChange = new FcaSignalStatusChangeImpl();
        boolean result;

        // check case if service returns false
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        result = controller.registerSignalStatusChange(fcaSignalStatusChange);
        assertFalse(result);
    }

    /**
     * The test case of double registering of the same signal status change callback
     * Expected result: Return code equals to true for the first registration
     * and false for the second one
     */
    @Test
    void MRL_8824_UT_113_test_registerSignalStatusChange_twice() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaSignalStatusChangeImpl fcaSignalStatusChange = new FcaSignalStatusChangeImpl();
        boolean result;

        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerSignalStatusChange(fcaSignalStatusChange);
        assertTrue(result);
        result = controller.registerSignalStatusChange(fcaSignalStatusChange);
        assertFalse(result);
    }

    /**
     * The test case of unregistering null signal status change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_114_test_unregisterSignalStatusChange_null() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean result;

        // check behavior if we try to unregister null
        result = controller.unregisterSignalStatusChange(null);
        assertFalse(result);
    }

    /**
     * The test case of unregistering signal status change callback
     * Expected result: Return code equals to true for registration and
     * false to unregistration due to thrown exception
     */
    @Test
    void MRL_8824_UT_115_test_unregisterSignalStatusChange_exception() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaSignalStatusChangeImpl fcaSignalStatusChange = new FcaSignalStatusChangeImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerSignalStatusChange(fcaSignalStatusChange);
        assertTrue(result);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        result = controller.unregisterSignalStatusChange(fcaSignalStatusChange);
        assertFalse(result);
    }

    /**
     * The test case of unregistering signal status change callback
     * Expected result: Return code equals to true for registration and
     * false to unregistration
     */
    @Test
    void MRL_8824_UT_116_test_unregisterSignalStatusChange_false() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaSignalStatusChangeImpl fcaSignalStatusChange = new FcaSignalStatusChangeImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerSignalStatusChange(fcaSignalStatusChange);
        assertTrue(result);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        result = controller.unregisterSignalStatusChange(fcaSignalStatusChange);
        assertFalse(result);
    }

    /**
     * The test case of registering unregistering two signal status change callbacks
     * and then unregistering them ("happy flow" - all the operations should complete successfully)
     * Expected result: Return code equals to true for all the 4 operations
     */
    @Test
    void MRL_8824_UT_117_test_unregisterSignalStatusChange_happy() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaSignalStatusChangeImpl fcaSignalStatusChange = new FcaSignalStatusChangeImpl();
        FcaSignalStatusChangeImpl fcaSignalStatusChange1 = new FcaSignalStatusChangeImpl();
        boolean result;

        // check unregister for two callbacks: 1) without real call to servise 2)with real call
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerSignalStatusChange(fcaSignalStatusChange);
        assertTrue(result);
        result = controller.registerSignalStatusChange(fcaSignalStatusChange1);
        assertTrue(result);

        //unregister call to servise will not be performed because fcaSignalStatusChange1
        // is still registered
        result = controller.unregisterSignalStatusChange(fcaSignalStatusChange);
        assertTrue(result);

        // now unregister call to servise will be performed
        result = controller.unregisterSignalStatusChange(fcaSignalStatusChange1);
        assertTrue(result);
    }

    /**
     * The test case of double unregistering of the same signal status change callback
     * Expected result: Return code equals to true for registration, true for
     * the first unregistration and false for the second one
     */
    @Test
    void MRL_8824_UT_118_test_unregisterSignalStatusChange_twice() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaSignalStatusChangeImpl fcaSignalStatusChange = new FcaSignalStatusChangeImpl();
        boolean result;

        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerSignalStatusChange(fcaSignalStatusChange);
        assertTrue(result);
        result = controller.unregisterSignalStatusChange(fcaSignalStatusChange);
        assertTrue(result);
        result = controller.unregisterSignalStatusChange(fcaSignalStatusChange);
        assertFalse(result);
    }

    /**
     * The test case of registering null device list change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_119_test_registerDeviceListChange_null() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean result;

        // check behavior if we try to register null
        result = controller.registerDeviceListChange(null);
        assertFalse(result);
    }

    /**
     * The test case of registering device list change callback
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_120_test_registerDeviceListChange_exception() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaDeviceListChangeImpl fcaDeviceListChange = new FcaDeviceListChangeImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        result = controller.registerDeviceListChange(fcaDeviceListChange);
        assertFalse(result);
    }

    /**
     * The test case of registering device list change callback and invocation of the
     * callback function onDeviceListChanged
     * Expected result: Return code of registration method equals to true,
     * field m_state equals to 0 after callback function invocation
     */
    @Test
    void MRL_8824_UT_121_test_registerDeviceListChange_true() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaDeviceListChangeImpl fcaDeviceListChange = new FcaDeviceListChangeImpl();
        boolean result;

        // check case if service returns true
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerDeviceListChange(fcaDeviceListChange);
        assertTrue(result);

        // check callback behavior
        m_state = 1;
        service.m_fcaDeviceListChange.onDeviceListChanged(new String[0]);
        assertEquals(m_state, 0);
    }

    /**
     * The test case of registering device list change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_122_test_registerDeviceListChange_false() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaDeviceListChangeImpl fcaDeviceListChange = new FcaDeviceListChangeImpl();
        boolean result;

        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        result = controller.registerDeviceListChange(fcaDeviceListChange);
        assertFalse(result);
    }

    /**
     * The test case of double registering of the same device list change callback
     * Expected result: Return code equals to true for the first registration
     * and false for the second one
     */
    @Test
    void MRL_8824_UT_123_test_registerDeviceListChange_twice() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaDeviceListChangeImpl fcaDeviceListChange = new FcaDeviceListChangeImpl();
        boolean result;

        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerDeviceListChange(fcaDeviceListChange);
        assertTrue(result);
        result = controller.registerDeviceListChange(fcaDeviceListChange);
        assertFalse(result);
    }

    /**
     * The test case of unregistering null device list change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_124_test_unregisterDeviceListChange_null() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean result;

        // check behavior if we try to unregister null
        result = controller.unregisterSignalStatusChange(null);
        assertFalse(result);
    }

    /**
     * The test case of unregistering device list change callback
     * Expected result: Return code equals to true for registration and
     * false to unregistration due to thrown exception
     */
    @Test
    void MRL_8824_UT_125_test_unregisterDeviceListChange_exception() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaDeviceListChangeImpl fcaDeviceListChange = new FcaDeviceListChangeImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerDeviceListChange(fcaDeviceListChange);
        assertTrue(result);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        result = controller.unregisterDeviceListChange(fcaDeviceListChange);
        assertFalse(result);
    }

    /**
     * The test case of unregistering device list change callback
     * Expected result: Return code equals to true for registration and
     * false to unregistration
     */
    @Test
    void MRL_8824_UT_126_test_unregisterDeviceListChange_false() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaDeviceListChangeImpl fcaDeviceListChange = new FcaDeviceListChangeImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerDeviceListChange(fcaDeviceListChange);
        assertTrue(result);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        result = controller.unregisterDeviceListChange(fcaDeviceListChange);
        assertFalse(result);
    }

    /**
     * The test case of registering unregistering two device list change callbacks
     * and then unregistering them ("happy flow" - all the operations should complete successfully)
     * Expected result: Return code equals to true for all the 4 operations
     */
    @Test
    void MRL_8824_UT_127_test_unregisterDeviceListChange_happy() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaDeviceListChangeImpl fcaDeviceListChange = new FcaDeviceListChangeImpl();
        FcaDeviceListChangeImpl fcaDeviceListChange1 = new FcaDeviceListChangeImpl();
        boolean result;

        // check unregister for two callbacks: 1) without real call to servise 2)with real call
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerDeviceListChange(fcaDeviceListChange);
        assertTrue(result);
        result = controller.registerDeviceListChange(fcaDeviceListChange1);
        assertTrue(result);

        //unregister call to servise will not be performed because fcaSignalStatusChange1
        // is still registered
        result = controller.unregisterDeviceListChange(fcaDeviceListChange);
        assertTrue(result);

        // now unregister call to servise will be performed
        result = controller.unregisterDeviceListChange(fcaDeviceListChange1);
        assertTrue(result);
    }

    /**
     * The test case of double unregistering of the same device list change callback
     * Expected result: Return code equals to true for registration, true for
     * the first unregistration and false for the second one
     */
    @Test
    void MRL_8824_UT_128_test_unregisterDeviceListChange_twice() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaDeviceListChangeImpl fcaDeviceListChange = new FcaDeviceListChangeImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerDeviceListChange(fcaDeviceListChange);
        assertTrue(result);
        result = controller.unregisterDeviceListChange(fcaDeviceListChange);
        assertTrue(result);
        result = controller.unregisterDeviceListChange(fcaDeviceListChange);
        assertFalse(result);
    }

    /**
     * The test case of registering null call change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_129_test_registerCallChange_null() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean result;

        // check behavior if we try to register null
        result = controller.registerCallChange(null);
        assertFalse(result);
    }

    /**
     * The test case of registering call change callback
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_130_test_registerCallChange_exception() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaCallStateChangeImpl fcaCallStateChange = new FcaCallStateChangeImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        result = controller.registerCallChange(fcaCallStateChange);
        assertFalse(result);
    }

    /**
     * The test case of registering call change callback and invocation of the
     * callback function onCallStateChanged
     * Expected result: Return code of registration method equals to true,
     * field m_state equals to 0 after callback function invocation
     */
    @Test
    void MRL_8824_UT_131_test_registerCallChange_true() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaCallStateChangeImpl fcaCallStateChange = new FcaCallStateChangeImpl();
        boolean result;

        // check case if service returns true
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerCallChange(fcaCallStateChange);
        assertTrue(result);

        // check callback behavior
        m_state = 1;
        service.m_callStateChange.onCallStateChanged(0, 0, 0);
        assertEquals(m_state, 0);
    }

    /**
     * The test case of registering call change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_132_test_registerCallChange_false() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaCallStateChangeImpl fcaCallStateChange = new FcaCallStateChangeImpl();
        boolean result;

        // check case if service returns false
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        result = controller.registerCallChange(fcaCallStateChange);
        assertFalse(result);
    }

    /**
     * The test case of double registering of the same call change callback
     * Expected result: Return code equals to true for the first registration
     * and false for the second one
     */
    @Test
    void MRL_8824_UT_133_test_registerCallChange_twice() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaCallStateChangeImpl fcaCallStateChange = new FcaCallStateChangeImpl();
        boolean result;

        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerCallChange(fcaCallStateChange);
        assertTrue(result);
        result = controller.registerCallChange(fcaCallStateChange);
        assertFalse(result);
    }

    /**
     * The test case of unregistering null call change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_134_test_unregisterCallChange_null() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean result;

        // check behavior if we try to unregister null
        result = controller.unregisterCallChange(null);
        assertFalse(result);
    }

    /**
     * The test case of unregistering call change callback
     * Expected result: Return code equals to true for registration and
     * false to unregistration due to thrown exception
     */
    @Test
    void MRL_8824_UT_135_test_unregisterCallChange_exception() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaCallStateChangeImpl fcaCallStateChange = new FcaCallStateChangeImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerCallChange(fcaCallStateChange);
        assertTrue(result);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        result = controller.unregisterCallChange(fcaCallStateChange);
        assertFalse(result);
    }

    /**
     * The test case of unregistering call change callback
     * Expected result: Return code equals to true for registration and
     * false to unregistration
     */
    @Test
    void MRL_8824_UT_136_test_unregisterCallChange_false() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaCallStateChangeImpl fcaCallStateChange = new FcaCallStateChangeImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerCallChange(fcaCallStateChange);
        assertTrue(result);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        result = controller.unregisterCallChange(fcaCallStateChange);
        assertFalse(result);
    }

    /**
     * The test case of registering unregistering two call change callbacks
     * and then unregistering them ("happy flow" - all the operations should complete successfully)
     * Expected result: Return code equals to true for all the 4 operations
     */
    @Test
    void MRL_8824_UT_137_test_unregisterCallChange_happy() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaCallStateChangeImpl fcaCallStateChange = new FcaCallStateChangeImpl();
        FcaCallStateChangeImpl fcaCallStateChange1 = new FcaCallStateChangeImpl();
        boolean result;

        // check unregister for two callbacks: 1) without real call to servise 2)with real call
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerCallChange(fcaCallStateChange);
        assertTrue(result);
        result = controller.registerCallChange(fcaCallStateChange1);
        assertTrue(result);

        //unregister call to servise will not be performed because fcaSignalStatusChange1
        // is still registered
        result = controller.unregisterCallChange(fcaCallStateChange);
        assertTrue(result);

        // now unregister call to servise will be performed
        result = controller.unregisterCallChange(fcaCallStateChange1);
        assertTrue(result);
    }

    /**
     * The test case of double unregistering of the same call change callback
     * Expected result: Return code equals to true for registration, true for
     * the first unregistration and false for the second one
     */
    @Test
    void MRL_8824_UT_138_test_unregisterCallChange_twice() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaCallStateChangeImpl fcaCallStateChange = new FcaCallStateChangeImpl();
        boolean result;

        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerCallChange(fcaCallStateChange);
        assertTrue(result);
        result = controller.unregisterCallChange(fcaCallStateChange);
        assertTrue(result);
        result = controller.unregisterCallChange(fcaCallStateChange);
        assertFalse(result);
    }

    /**
     * The test case of registering null subscription change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_139_test_registerSubscriptionChange_null() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean result;

        // check behavior if we try to register null
        result = controller.registerSubscriptionChange(null);
        assertFalse(result);
    }

    /**
     * The test case of registering subscription change callback
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_140_test_registerSubscriptionChange_exception() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaSubscriptionChangeImpl fcaSubscriptionChange = new FcaSubscriptionChangeImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        result = controller.registerSubscriptionChange(fcaSubscriptionChange);
        assertFalse(result);
    }

    /**
     * The test case of registering subscription change callback and invocation of the
     * callback functions onConciergeChanged, onCallProvisioningChanged
     * Expected result: Return code of registration method equals to true,
     * field m_state equals to 0 after each callback function invocation
     */
    @Test
    void MRL_8824_UT_141_test_registerSubscriptionChange_true() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaSubscriptionChangeImpl fcaSubscriptionChange = new FcaSubscriptionChangeImpl();
        boolean result;

        // check case if service returns true
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerSubscriptionChange(fcaSubscriptionChange);
        assertTrue(result);

        // check callback behavior
        m_state = 1;
        service.m_subscriptionChange.onConciergeChanged(true);
        assertEquals(m_state, 0);
        m_state = 1;
        service.m_subscriptionChange.onCallProvisioningChanged(true);
        assertEquals(m_state, 0);
    }

    /**
     * The test case of registering subscription change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_142_test_registerSubscriptionChange_false() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaSubscriptionChangeImpl fcaSubscriptionChange = new FcaSubscriptionChangeImpl();
        boolean result;

        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        result = controller.registerSubscriptionChange(fcaSubscriptionChange);
        assertFalse(result);
    }

    /**
     * The test case of double registering of the same subscription change callback
     * Expected result: Return code equals to true for the first registration
     * and false for the second one
     */
    @Test
    void MRL_8824_UT_143_test_registerSubscriptionChange_twice() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaSubscriptionChangeImpl fcaSubscriptionChange = new FcaSubscriptionChangeImpl();
        boolean result;

        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerSubscriptionChange(fcaSubscriptionChange);
        assertTrue(result);
        result = controller.registerSubscriptionChange(fcaSubscriptionChange);
        assertFalse(result);
    }

    /**
     * The test case of unregistering null subscription change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_144_test_unregisterSubscriptionChange_null() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean result;

        // check behavior if we try to unregister null
        result = controller.unregisterSubscriptionChange(null);
        assertFalse(result);
    }

    /**
     * The test case of unregistering subscription change callback
     * Expected result: Return code equals to true for registration and
     * false to unregistration due to thrown exception
     */
    @Test
    void MRL_8824_UT_145_test_unregisterSubscriptionChange_exception() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaSubscriptionChangeImpl fcaSubscriptionChange = new FcaSubscriptionChangeImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerSubscriptionChange(fcaSubscriptionChange);
        assertTrue(result);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        result = controller.unregisterSubscriptionChange(fcaSubscriptionChange);
        assertFalse(result);
    }

    /**
     * The test case of unregistering subscription change callback
     * Expected result: Return code equals to true for registration and
     * false to unregistration
     */
    @Test
    void MRL_8824_UT_146_test_unregisterSubscriptionChange_false() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaSubscriptionChangeImpl fcaSubscriptionChange = new FcaSubscriptionChangeImpl();
        boolean result;

        // check case if service returns false
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerSubscriptionChange(fcaSubscriptionChange);
        assertTrue(result);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        result = controller.unregisterSubscriptionChange(fcaSubscriptionChange);
        assertFalse(result);
    }

    /**
     * The test case of registering unregistering two subscription change callbacks
     * and then unregistering them ("happy flow" - all the operations should complete successfully)
     * Expected result: Return code equals to true for all the 4 operations
     */
    @Test
    void MRL_8824_UT_147_test_unregisterSubscriptionChange_happy() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaSubscriptionChangeImpl fcaSubscriptionChange = new FcaSubscriptionChangeImpl();
        FcaSubscriptionChangeImpl fcaSubscriptionChange1 = new FcaSubscriptionChangeImpl();
        boolean result;

        // check unregister for two callbacks: 1) without real call to servise 2)with real call
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerSubscriptionChange(fcaSubscriptionChange);
        assertTrue(result);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerSubscriptionChange(fcaSubscriptionChange1);
        assertTrue(result);

        //unregister call to servise will not be performed because fcaSignalStatusChange1
        // is still registered
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.unregisterSubscriptionChange(fcaSubscriptionChange);
        assertTrue(result);

        // now unregister call to servise will be performed
        result = controller.unregisterSubscriptionChange(fcaSubscriptionChange1);
        assertTrue(result);
    }

    /**
     * The test case of double unregistering of the same subscription change callback
     * Expected result: Return code equals to true for registration, true for
     * the first unregistration and false for the second one
     */
    @Test
    void MRL_8824_UT_148_test_unregisterSubscriptionChange_twice() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        FcaSubscriptionChangeImpl fcaSubscriptionChange = new FcaSubscriptionChangeImpl();
        boolean result;

        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerSubscriptionChange(fcaSubscriptionChange);
        assertTrue(result);
        result = controller.unregisterSubscriptionChange(fcaSubscriptionChange);
        assertTrue(result);
        result = controller.unregisterSubscriptionChange(fcaSubscriptionChange);
        assertFalse(result);
    }

    /**
     * The test case of registering null error change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_149_test_registerErrorChange_null() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean result;

        // check behavior if we try to register null
        result = controller.registerErrorChange(null);
        assertFalse(result);
    }

    /**
     * The test case of registering error change callback
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_150_test_registerErrorChange_exception() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        ErrorCallBackImpl fcaErrorCallBack = new ErrorCallBackImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        result = controller.registerErrorChange(fcaErrorCallBack);
        assertFalse(result);
    }

    /**
     * The test case of registering error change callback and invocation of the
     * callback functions onWiFiFailStsChanged, onBUBFailStsChanged, onGPSFailStsChanged,
     * onEcallFailStsChanged, onAssistCallFailStsChanged, onIVACallFailStsChanged, onSystemFailStsChanged
     * Expected result: Return code of registration method equals to true,
     * field m_state equals to 0 after each callback function invocation
     */
    @Test
    void MRL_8824_UT_151_test_registerErrorChange_true() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        ErrorCallBackImpl fcaErrorCallBack = new ErrorCallBackImpl();
        boolean result;

        // check case if service returns true
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerErrorChange(fcaErrorCallBack);
        assertTrue(result);

        // check callback behavior
        m_state = 1;
        service.m_errorCallBack.onWiFiFailStsChanged(true);
        assertEquals(m_state, 0);
        m_state = 1;
        service.m_errorCallBack.onBUBFailStsChanged(0);
        assertEquals(m_state, 0);
        m_state = 1;
        service.m_errorCallBack.onGPSFailStsChanged(true);
        assertEquals(m_state, 0);
        m_state = 1;
        service.m_errorCallBack.onEcallFailStsChanged(true);
        assertEquals(m_state, 0);
        m_state = 1;
        service.m_errorCallBack.onSystemFailStsChanged(true);
        assertEquals(m_state, 0);
    }

    /**
     * The test case of registering error change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_152_test_registerErrorChange_false() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        ErrorCallBackImpl fcaErrorCallBack = new ErrorCallBackImpl();
        boolean result;

        // check case if service returns false
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        result = controller.registerErrorChange(fcaErrorCallBack);
        assertFalse(result);
    }

    /**
     * The test case of double registering of the same error change callback
     * Expected result: Return code equals to true for the first registration
     * and false for the second one
     */
    @Test
    void MRL_8824_UT_153_test_registerErrorChange_twice() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        ErrorCallBackImpl fcaErrorCallBack = new ErrorCallBackImpl();
        boolean result;

        // check case if service returns true
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerErrorChange(fcaErrorCallBack);
        assertTrue(result);
        result = controller.registerErrorChange(fcaErrorCallBack);
        assertFalse(result);
    }

    /**
     * The test case of unregistering null error change callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_154_test_unregisterErrorChange_null() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean result;

        // check behavior if we try to unregister null
        result = controller.unregisterErrorChange(null);
        assertFalse(result);
    }

    /**
     * The test case of unregistering error change callback
     * Expected result: Return code equals to true for registration and
     * false to unregistration due to thrown exception
     */
    @Test
    void MRL_8824_UT_155_test_unregisterErrorChange_exception() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        ErrorCallBackImpl fcaErrorCallBack = new ErrorCallBackImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerErrorChange(fcaErrorCallBack);
        assertTrue(result);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        result = controller.unregisterErrorChange(fcaErrorCallBack);
        assertFalse(result);
    }

    /**
     * The test case of unregistering error change callback
     * Expected result: Return code equals to true for registration and
     * false to unregistration
     */
    @Test
    void MRL_8824_UT_156_test_unregisterErrorChange_false() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        ErrorCallBackImpl fcaErrorCallBack = new ErrorCallBackImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerErrorChange(fcaErrorCallBack);
        assertTrue(result);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        result = controller.unregisterErrorChange(fcaErrorCallBack);
        assertFalse(result);
    }

    /**
     * The test case of registering unregistering two error change callbacks
     * and then unregistering them ("happy flow" - all the operations should complete successfully)
     * Expected result: Return code equals to true for all the 4 operations
     */
    @Test
    void MRL_8824_UT_157_test_unregisterErrorChange_happy() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        ErrorCallBackImpl fcaErrorCallBack = new ErrorCallBackImpl();
        ErrorCallBackImpl fcaErrorCallBack1 = new ErrorCallBackImpl();
        boolean result;

        // check unregister for two callbacks: 1) without real call to servise 2)with real call
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerErrorChange(fcaErrorCallBack);
        assertTrue(result);
        result = controller.registerErrorChange(fcaErrorCallBack1);
        assertTrue(result);

        //unregister call to servise will not be performed because fcaSignalStatusChange1
        // is still registered
        result = controller.unregisterErrorChange(fcaErrorCallBack);
        assertTrue(result);

        // now unregister call to servise will be performed
        result = controller.unregisterErrorChange(fcaErrorCallBack1);
        assertTrue(result);
    }

    /**
     * The test case of double unregistering of the same error change callback
     * Expected result: Return code equals to true for registration, true for
     * the first unregistration and false for the second one
     */
    @Test
    void MRL_8824_UT_158_test_unregisterErrorChange_twice() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        ErrorCallBackImpl fcaErrorCallBack = new ErrorCallBackImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerErrorChange(fcaErrorCallBack);
        assertTrue(result);
        result = controller.unregisterErrorChange(fcaErrorCallBack);
        assertTrue(result);
        result = controller.unregisterErrorChange(fcaErrorCallBack);
        assertFalse(result);
    }

    /**
     * The test case of registering null reset callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_159_test_registerResetCallback_null() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean result;

        // check behavior if we try to register null
        result = controller.registerResetCallback(null);
        assertFalse(result);
    }

    /**
     * The test case of registering reset callback
     * Expected result: Return code equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_160_test_registerResetCallback_exception() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        ResetCallBackImpl fcaResetCallBack = new ResetCallBackImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        result = controller.registerResetCallback(fcaResetCallBack);
        assertFalse(result);
    }

    /**
     * The test case of registering reset callback and invocation of the
     * callback functions onWiFiFailStsChanged, onBUBFailStsChanged, onGPSFailStsChanged,
     * onEcallFailStsChanged, onAssistCallFailStsChanged, onIVACallFailStsChanged, onSystemFailStsChanged
     * Expected result: Return code of registration method equals to true,
     * field m_state equals to 0 after each callback function invocation
     */
    @Test
    void MRL_8824_UT_161_test_registerResetCallback_true() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        ResetCallBackImpl fcaResetCallBack = new ResetCallBackImpl();
        boolean result;

        // check case if service returns true
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerResetCallback(fcaResetCallBack);
        assertTrue(result);

        // check callback behavior
        m_state = 1;
        service.m_resetCallBack.onResetAckReceived(0);
        assertEquals(m_state, 0);
        m_state = 1;
        service.m_resetCallBack.onResetFail(0);
        assertEquals(m_state, 0);
    }

    /**
     * The test case of registering reset callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_162_test_registerResetCallback_false() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        ResetCallBackImpl fcaResetCallBack = new ResetCallBackImpl();
        boolean result;

        // check case if service returns false
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        result = controller.registerResetCallback(fcaResetCallBack);
        assertFalse(result);
    }

    /**
     * The test case of double registering of the same reset callback
     * Expected result: Return code equals to true for the first registration
     * and false for the second one
     */
    @Test
    void MRL_8824_UT_163_test_registerResetCallback_twice() throws PropertyNotSupported, RemoteException{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        ResetCallBackImpl fcaResetCallBack = new ResetCallBackImpl();
        boolean result;

        // check case if service returns true
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerResetCallback(fcaResetCallBack);
        assertTrue(result);
        result = controller.registerResetCallback(fcaResetCallBack);
        assertFalse(result);
    }

    /**
     * The test case of unregistering null reset callback
     * Expected result: Return code equals to false
     */
    @Test
    void MRL_8824_UT_164_test_unregisterResetCallback_null() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        boolean result;

        // check behavior if we try to unregister null
        result = controller.unregisterResetCallback(null);
        assertFalse(result);
    }

    /**
     * The test case of unregistering reset callback
     * Expected result: Return code equals to true for registration and
     * false to unregistration due to thrown exception
     */
    @Test
    void MRL_8824_UT_165_test_unregisterResetCallback_exception() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        ResetCallBackImpl fcaResetCallBack = new ResetCallBackImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerResetCallback(fcaResetCallBack);
        assertTrue(result);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        result = controller.unregisterResetCallback(fcaResetCallBack);
        assertFalse(result);
    }

    /**
     * The test case of unregistering reset callback
     * Expected result: Return code equals to true for registration and
     * false to unregistration
     */
    @Test
    void MRL_8824_UT_166_test_unregisterResetCallback_false() throws PropertyNotSupported{
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        ResetCallBackImpl fcaResetCallBack = new ResetCallBackImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerResetCallback(fcaResetCallBack);
        assertTrue(result);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        result = controller.unregisterResetCallback(fcaResetCallBack);
        assertFalse(result);
    }

    /**
     * The test case of registering unregistering two reset callbacks
     * and then unregistering them ("happy flow" - all the operations should complete successfully)
     * Expected result: Return code equals to true for all the 4 operations
     */
    @Test
    void MRL_8824_UT_167_test_unregisterResetCallback_happy() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        ResetCallBackImpl fcaResetCallBack = new ResetCallBackImpl();
        ResetCallBackImpl fcaResetCallBack1 = new ResetCallBackImpl();
        boolean result;

        // check unregister for two callbacks: 1) without real call to servise 2)with real call
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerResetCallback(fcaResetCallBack);
        assertTrue(result);
        result = controller.registerResetCallback(fcaResetCallBack1);
        assertTrue(result);

        //unregister call to servise will not be performed because fcaSignalStatusChange1
        // is still registered
        result = controller.unregisterResetCallback(fcaResetCallBack);
        assertTrue(result);

        // now unregister call to servise will be performed
        result = controller.unregisterResetCallback(fcaResetCallBack1);
        assertTrue(result);
    }

    /**
     * The test case of double unregistering of the same reset callback
     * Expected result: Return code equals to true for registration, true for
     * the first unregistration and false for the second one
     */
    @Test
    void MRL_8824_UT_168_test_unregisterResetCallback_twice() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        ResetCallBackImpl fcaResetCallBack = new ResetCallBackImpl();
        boolean result;

        // check case if service throws RemoteException
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        result = controller.registerResetCallback(fcaResetCallBack);
        assertTrue(result);
        result = controller.unregisterResetCallback(fcaResetCallBack);
        assertTrue(result);
        result = controller.unregisterResetCallback(fcaResetCallBack);
        assertFalse(result);
    }

    /**
     * The test case of getting WiFi fail state
     * Expected result: Returned WiFi fail state equals to true
     */
    @Test
    void MRL_8824_UT_169_test_getWiFiFailSts_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result;

        result = controller.getWiFiFailSts();
        assertTrue(result);
    }

    /**
     * The test case of getting WiFi fail state
     * Expected result: Returned concierge enabled state equals to false
     */
    @Test
    void MRL_8824_UT_170_test_getWiFiFailSts_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result;

        result = controller.getWiFiFailSts();
        assertFalse(result);
    }

    /**
     * The test case of getting WiFi fail state
     * Expected result: Returned WiFi fail state equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_171_test_getWiFiFailSts_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result;

        result = controller.getWiFiFailSts();
        assertFalse(result);
    }

    /**
     * The test case of getting BUB fail state
     * Expected result: Returned BUB fail state equals to 1
     */
    @Test
    void MRL_8824_UT_172_test_getBUBFailSts_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        int result;

        result = controller.getBUBFailSts();
        assertEquals(result, 1);
    }

    /**
     * The test case of getting BUB fail state
     * Expected result: Returned BUB fail state equals to 2
     */
    @Test
    void MRL_8824_UT_173_test_getBUBFailSts_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        int result;

        result = controller.getBUBFailSts();
        assertEquals(result, 2);
    }

    /**
     * The test case of getting BUB fail state
     * Expected result: Returned BUB fail state equals to 0 due to thrown exception
     */
    @Test
    void MRL_8824_UT_174_test_getBUBFailSts_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        int result;

        result = controller.getBUBFailSts();
        assertEquals(result, 0);
    }

    /**
     * The test case of getting GPS fail state
     * Expected result: Returned GPS fail state equals to true
     */
    @Test
    void MRL_8824_UT_175_test_getGPSFailSts_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result;

        result = controller.getGPSFailSts();
        assertTrue(result);
    }

    /**
     * The test case of getting GPS fail state
     * Expected result: Returned GPS fail state equals to false
     */
    @Test
    void MRL_8824_UT_176_test_getGPSFailSts_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result;

        result = controller.getGPSFailSts();
        assertFalse(result);
    }

    /**
     * The test case of getting GPS fail state
     * Expected result: Returned GPS fail state equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_177_test_getGPSFailSts_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result;

        result = controller.getGPSFailSts();
        assertFalse(result);
    }

    /**
     * The test case of getting ECall fail state
     * Expected result: Returned ECall fail state equals to true
     */
    @Test
    void MRL_8824_UT_178_test_getEcallFailSts_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result;

        result = controller.getEcallFailSts();
        assertTrue(result);
    }

    /**
     * The test case of getting ECall fail state
     * Expected result: Returned ECall fail state equals to false
     */
    @Test
    void MRL_8824_UT_179_test_getEcallFailSts_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result;

        result = controller.getEcallFailSts();
        assertFalse(result);
    }

    /**
     * The test case of getting ECall fail state
     * Expected result: Returned ECall fail state equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_180_test_getEcallFailSts_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result;

        result = controller.getEcallFailSts();
        assertFalse(result);
    }

    /**
     * The test case of getting System fail state
     * Expected result: Returned System fail state equals to true
     */
    @Test
    void MRL_8824_UT_181_test_getSystemFailSts_true() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_TRUE);
        boolean result;

        result = controller.getSystemFailSts();
        assertTrue(result);
    }

    /**
     * The test case of getting System fail state
     * Expected result: Returned System fail state equals to false
     */
    @Test
    void MRL_8824_UT_182_test_getSystemFailSts_false() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_FALSE);
        boolean result;

        result = controller.getSystemFailSts();
        assertFalse(result);
    }

    /**
     * The test case of getting System fail state
     * Expected result: Returned System fail state equals to false due to thrown exception
     */
    @Test
    void MRL_8824_UT_183_test_getSystemFailSts_exception() throws PropertyNotSupported {
        IFcaTbmControlService service = IFcaTbmControlService.Stub.asInterface(null);
        TBMController controller = new TBMController(service);
        service.setRetMode(IFcaTbmControlService.TST_RETMODE_EXCEPTION);
        boolean result;

        result = controller.getSystemFailSts();
        assertFalse(result);
    }
}
