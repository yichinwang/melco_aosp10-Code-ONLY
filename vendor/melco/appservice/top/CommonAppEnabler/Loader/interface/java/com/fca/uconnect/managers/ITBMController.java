package com.fca.uconnect.managers;

import com.fca.uconnect.CallSequenceInvalid;
import com.fca.uconnect.NoCallActive;
import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.TimeoutException;

/**
 * TBM Controller provides an interface to the TBM, Telematics Box Module.
 * 
 * @author Fiat Chrysler Automobiles
 * 
 * <b>Change Log</b> 
 * 
 *<table>
 *      <tr>
 *          <th class="colFirst" scope="col">Date</th>
 *          <th class="colFirst" scope="col">Version</th>
 *          <th class="colFirst" scope="col">CR</th>
 *          <th class="colLast" scope="col">Description</th>
 *      </tr>
 *      <tr>
 *          <td style="text-align: left;">2019-03-22
 *          </td>
 *          <td style="text-align: left;">1.0
 *          </td>
 *          <td style="text-align: left;">DCR 13822
 *          </td>
 *          <td style="text-align: left;">MY21 R1, initial version.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text-align: left;">2019-06-26
 *          </td>
 *          <td style="text-align: left;">1.1
 *          </td>
 *          <td style="text-align: left;">DCR 14223, 14224
 *          </td>
 *          <td style="text-align: left;">MY21, removed Assist and IVA call fail status as no CAN signals 
 *          available from the TBM, changed any return Boolean to boolean, added getters for all fail status
 *          callbacks, added call state auto bcall loading, added SNA for support on Atlantis, removed 
 *          callTerminateReason from onCallStateChange, added password as a parameter to 
 *          onWiFiPasswordChanged callback, added listener for reset.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text-align: left;">2019-09-13
 *          </td>
 *          <td style="text-align: left;">1.2
 *          </td>
 *          <td style="text-align: left;">DCR 14629
 *          </td>
 *          <td style="text-align: left;">MY21, removed getWiFiOnOff, onWiFiOnOffChanged, moved onWiFiStsChanged(int)
 *          from FcaSignalStatusChange to FcaWiFiStateChange to support VF658 behavior. Removed startECall as no
 *          use-cases could be found to support having two methods. Added method permissions. Removed
 *          TYPE_CALL_AutoAssistCall. Added a timeout exception to getWiFiPassword.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-01-13
 *          </td>
 *          <td style="text - align: left; ">1.3
 *          </td>
 *          <td style="text - align: left; ">DCR 15077
 *          </td>
 *          <td style="text - align: left; ">MY21, added comments that data is cleaned up on factory reset.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-04-24
 *          </td>
 *          <td style="text - align: left; ">1.4
 *          </td>
 *          <td style="text - align: left; ">DCR 15836-15838
 *          </td>
 *          <td style="text - align: left; ">MY21, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-04-27
 *          </td>
 *          <td style="text - align: left; ">1.5
 *          </td>
 *          <td style="text - align: left; ">DCR 15834-15835
 *          </td>
 *          <td style="text - align: left; ">MY21, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-06-08
 *          </td>
 *          <td style="text - align: left; ">2.0
 *          </td>
 *          <td style="text - align: left; ">DCR 16054-16055
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-07-21
 *          </td>
 *          <td style="text - align: left; ">2.1
 *          </td>
 *          <td style="text - align: left; ">DCR 16346-16347
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-07-21
 *          </td>
 *          <td style="text - align: left; ">2.2
 *          </td>
 *          <td style="text - align: left; ">DCR 16562-16563
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-12-09
 *          </td>
 *          <td style="text - align: left; ">2.3
 *          </td>
 *          <td style="text - align: left; ">DCR 17648-17649
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-02-07
 *          </td>
 *          <td style="text - align: left; ">2.4
 *          </td>
 *          <td style="text - align: left; ">DCR 17816-17941
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-02-07
 *          </td>
 *          <td style="text - align: left; ">2.5
 *          </td>
 *          <td style="text - align: left; ">DCR 18410
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-05-13
 *          </td>
 *          <td style="text - align: left; ">3.0
 *          </td>
 *          <td style="text - align: left; ">DCR 18784
 *          </td>
 *          <td style="text - align: left; ">MY23, version number updated as part of the package release.
 *          use-case.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-07-02
 *          </td>
 *          <td style="text - align: left; ">3.1
 *          </td>
 *          <td style="text - align: left; ">DCR 18820
 *          </td>
 *          <td style="text - align: left; ">MY23, includes changes from 2.6 DCR 18819-18820 and 
 *          2.7 DCR 18872. Version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *             <td style="text - align: left; ">2021-10-25
 *             </td>
 *             <td style="text - align: left; ">3.2
 *             </td>
 *             <td style="text - align: left; ">DCR 19975
 *             </td>
 *             <td style="text - align: left; ">MY23, version number updated as part of the package
 *              release.
 *            </td>
 *      </tr>
 *</table>
 *  
 */
public interface ITBMController extends IFcaBaseInterface {
    /**
     * This interface version.
     */
    public static final String version = "3.2";
    
	/**
	 *  Reset_Type
	 */
	static final int TYPE_RESET_RESTORE_APP             = 1;
	static final int TYPE_RESET_CLEAR_PERSONAL_DATA     = 2;
	static final int TYPE_RESET_RESTORE_DEFAULT_SETTING = 3;
	
	/**
	 * Call_Type definitions based on PNET.
	 * 
	 * Note: SNA supported in ATL and not in PNET.
	 */
	static final int TYPE_CALL_NoCall         = 0;
	static final int TYPE_CALL_ASSIST         = 1;
	static final int TYPE_CALL_Concierge      = 2;
	static final int TYPE_CALL_ECall          = 3;
	static final int TYPE_CALL_Callback       = 4;
	static final int TYPE_CALL_ACNCall        = 5;
	static final int TYPE_CALL_ASSIST_1       = 6;
	static final int TYPE_CALL_ASSIST_2       = 7;
	static final int TYPE_CALL_ASSIST_3       = 8;
	static final int TYPE_CALL_ASSIST_4       = 9;
	static final int TYPE_CALL_SNA            = 10;
	/**
	 * The IVA signal comes from the TBM_Status message.
	 * 
	 * An IVA call type is returned by the API when the IVA signal is 1 or 2.
	 */
	static final int TYPE_CALL_IVA            = 50;

	/**
	 * Call_State values. Values are persisted by the TBM controller.
	 * 
	 * Call termination reasons will not be defined here. The HU only needs to know if the call is 
	 * in-progress or not.
	 */
	static final int STATE_CALL_NOT_AVAILABLE    = 0;
	static final int STATE_CALL_IDLE             = 1;
	static final int STATE_CALL_DIALING          = 2;
	static final int STATE_CALL_ATTEMPT_FAIL     = 3;
	static final int STATE_CALL_CALL_ESTABLISHED = 4;
	static final int STATE_CALL_FAIL             = 5;
	static final int STATE_CALL_ENDED            = 6;
	static final int STATE_CALL_CALLBACK_WAIT    = 7;
	static final int STATE_CALL_INCOMING_CALL    = 8;
	static final int STATE_CALL_LOADING          = 9;
	static final int STATE_CALL_MENU             = 10;
	/**
	 * Automatic assist call triggered by vehicle failure conditions. 
	 * 
	 * This state is not defined in PNET.
	 */
	static final int STATE_CALL_AUTO_BCALL_LOADING     = 11; 
	/**
	 * Call upgrade is used when an Ecall pre-empts an existing Assist call. It is used so Audio 
	 * fall back does not happen in between calls.
	 * 
	 * This state is not defined in Atlantis and should be mapped to a value of 11 based on 
	 * values in GLOB_CON_2.
	 */
	static final int STATE_CALL_CALL_UPGRADE     = 12; 
	/**
	 * SNA is not defined for PNET.
	 */
	static final int STATE_CALL_SNA              = 15;
	
	/**
	 * LTESts
	 */
	static final int STATE_LTE_NONE    = 0;
	static final int STATE_LTE_2G      = 1;
	static final int STATE_LTE_3G      = 2;
	static final int STATE_LTE_4G      = 3;
	static final int STATE_LTE_E       = 4;
	static final int STATE_LTE_H_PLUS  = 5;
	static final int STATE_LTE_UNKNOWN = 6;

	/**
	 * Sig_Stat
	 */
	static final int SIGNAL_STRENGTH_LEVEL_0   = 0;
	static final int SIGNAL_STRENGTH_LEVEL_1   = 1;
	static final int SIGNAL_STRENGTH_LEVEL_2   = 2;
	static final int SIGNAL_STRENGTH_LEVEL_3   = 3;
	static final int SIGNAL_STRENGTH_LEVEL_4   = 4;
	static final int SIGNAL_STRENGTH_LEVEL_5   = 5;
	static final int SIGNAL_STRENGTH_LEVEL_SNA = 7;
	
	/**
	 * WiFi Hotspot feature is not subscribed and/or WiFi Hotspot is not enabled.
	 */
	static final int WIFI_STS_OFF = 0;
	/**
	 * WiFi Hotspot feature is subscribed and WiFi Hotspot is enabled.
	 */
	static final int WIFI_STS_ON = 1;
	/**
     * WiFi Hotspot feature status from TBM has not been received.
     */
	static final int WIFI_STS_SNA = 3;
	
    /**
     * Set WiFi on or off or request WiFi.
     * 
     * @param wifi to turn wifi on (true) or off (false).
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH)
     */
    abstract public boolean setWiFiOnOff(boolean wifi) throws PropertyNotSupported;
	
    /**
     * Get the privacy mode on/off state.
     * 
     * @return true for privacy mode on and false for privacy mode off.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
    abstract public boolean getPrivacyMode() throws PropertyNotSupported;
    
    /**
     * Set privacy mode on or off.
     * 
     * @param privacyMode to turn privacy mode on (true) or off (false).
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH)
     */
    abstract public boolean setPrivacyMode(boolean privacyMode) throws PropertyNotSupported;
    
	/**
     * Get the SSID value for the WiFi in the TBM.
     * 
     * @return SSID for the TBM WiFi.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
	abstract public String getWiFiSSID() throws PropertyNotSupported;

	/**
	 * Set the SSID value for the WiFi in the TBM.
	 * 
	 * @param SSID for the WiFi in the TBM.
	 * @return true for success that the command was executed. Use the call back to know
	 * when the actual change is made by the TBM.
	 * @throws PropertyNotSupported if the method is not implemented on a platform.
	 * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH)
	 */
	abstract public boolean setWiFiSSID(final String WiFiSSID) throws PropertyNotSupported;
	
    /**
     * Get the password for the WiFi in the TBM.
     * 
     * @return TBM WiFi Password.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws TimeoutException if the TBM does not respond within the limits of the supplier set
     * timer.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
	abstract public String getWiFiPassword() throws PropertyNotSupported, TimeoutException;
	
    /**
     * Set the password for the WiFi in the TBM.
     * 
     * @param Password for the TBM WiFi.
     * @return true for success that the command was executed. Use the call back to know
     * when the actual change is made by the TBM.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH)
     */
	abstract public boolean setWiFiPassword(final String Password) throws PropertyNotSupported;
 
	/**
	 * Get the current list of devices connected to the WiFi in the TBM.
	 * 
	 * Usage:
     * String[] localDevices;
     * RegisterDeviceListListener
     *    (new connectedDevicesListener(
     *        onChange(String[] devices){localDevices = devices});
     * localDevices = GetWiFiConnectedDeviceList();
	 * 
	 * @return an array of devices display names connected to the TBM WiFi.
	 * @throws PropertyNotSupported if the method is not implemented on a platform.
	 * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
	 */
	abstract public String[] getWiFiConnectedDeviceList() throws PropertyNotSupported;

	/**
	 * Ask the TBM to perform a reset.
	 * 
	 * This API and its callback will generally be called by the app manager intents 
	 * com.fca.Uconnect.CommonApp.CLEAR_PERSONAL_DATA_RTN and 
	 * com.fca.Uconnect.CommonApp.APP_RTN.
	 * 
	 * Possible call sequences are:
	 * 
	 * Clear Personal Data Tier 1 App (button click)
     * Tier 1 app requests  TBMController.tbmReset( Clear Personal Data )
     * Tier 1 app waits for success ack (TBMController.onResetAckReceived( Clear Personal Data  ) NEW
     * Tier 1 app requests  TBMController.tbmReset( Restore App )
     * Tier 1 app waits for success ack (TBMController.onResetAckReceived( Restore App  ) NEW
     * Tier 1 app requests HU clear personal data and app rtn
     *
     * Clear Personal Data 2nd Party App  (from a remote request)
     * 2nd Party App requests  App Manager.Clear_Personal_Data_RTN
     * App Manager requests  TBMController.tbmReset( Clear Personal Data )
     * App Manager waits for success ack (TBMController.onResetAckReceived( Clear Personal Data  ) NEW
     * App Manager app requests  TBMController.tbmReset( Restore App )
     * App Manager waits for success ack (TBMController.onResetAckReceived( Restore App  ) NEW
     * App Manager requests HU clear personal data and app rtn
     *
     * App Reset (button click)
     * Tier 1 app requests  TBMController.tbmReset( Restore App )
     * Tier 1 app waits for success ack (TBMController.onResetAckReceived( Restore App  ) NEW
     * Tier 1 app requests HU  app rtn
     *
     * App Reset 2nd Party App  (from a remote request)
     * 2nd Party App requests  App Manager.App_Rtn
     * App Manager app requests  TBMController.tbmReset( Restore App )
     * App Manager waits for success ack (TBMController.onResetAckReceived( Restore App  ) NEW
     * App Manager requests HU app rtn
	 * 
	 * @param Reset_Type
	 * @return true for success.
	 * @throws PropertyNotSupported if the method is not implemented on a platform.
	 * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH)
	 */
	abstract public boolean tbmReset(final int Reset_Type) throws PropertyNotSupported;

	/**
	 * Trigger an Assist Call. 
	 * 
	 * The number of call centers is hard coded in the Assist app.
	 * 
	 * @param Call_Type 
	 * @return true for success. 
	 * @throws PropertyNotSupported if the method is not implemented on a platform.
	 * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH)
	 */
	abstract public boolean makeAssistCall(final int Call_Type) throws PropertyNotSupported;
	
    /**
     * Trigger an E Call or SOS call.
     * 
     * Inform TBM to start dialing the E call. As a side-effect, this will disconnect BT and Projection Devices.  
     * 
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH)
     */	
    abstract public boolean makeEcall() throws PropertyNotSupported;
	
    /**
     * Trigger an IVA, In Vehicle Activation call.  
     * 
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH)
     */
    abstract public boolean makeIVAcall() throws PropertyNotSupported;
 
    /**
     * Inform TBM to start dialing the Assist call. As a side-effect, this will disconnect BT and Projection Devices.  
     * It is up to the app to verify User intention to continue with the disconnect.
     * 
     * The makeAssistCall must be called prior to this API.
     * 
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the 
     * required predecessor state changes.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH)
     */
    abstract public boolean startAssistCall() throws PropertyNotSupported, CallSequenceInvalid;
    
    /**
     * Inform TBM to start dialing the IVA call. As a side-effect, this will disconnect BT and Projection Devices.  
     * It is up to the app to verify User intention to continue with the disconnect.
     * 
     * The makeIVACall must be called prior to this API.
     * 
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the 
     * required predecessor state changes.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH)
     */
    abstract public boolean startIVACall() throws PropertyNotSupported, CallSequenceInvalid;
 
    /**
     * Cancels a pending Ecall (pre-dialing state only).
     *   
     * After the call is ended, BT and projection will be re-enabled after receiving callState 
     * idle from TBM.
     * 
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the 
     * required predecessor state changes.
	 * @throws NoCallActive if a call has not been started.
	 * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH)
     */
    abstract public boolean cancelECall() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive; 
    
    /**
     * Cancels an assist call (any state).  
     * 
     * After the call is ended, BT and projection will be re-enabled after receiving callState 
     * idle from TBM.
     * 
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the 
     * required predecessor state changes.
	 * @throws NoCallActive if a call has not been started.
	 * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH)
     */
    abstract public boolean cancelAssistCall() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive; 
    
    /**
     * Cancels an IVA call (any state).  
     * 
     * After the call is ended, BT and projection will be re-enabled after receiving callState 
     * idle from TBM.
     * 
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the 
     * required predecessor state changes.
	 * @throws NoCallActive if a call has not been started.
	 * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH)
     */
    abstract public boolean cancelIVACall() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive; 
    
    /**
     * Terminates an Ecall after the call is ended.
	 *
	 * Terminate indicates to the TBM that there will not be a recall. Terminate 
	 * closes all call sessions when the customer enters declines to start another Ecall.
     * 
     * BT and projection will be re-enabled after receiving callState idle from TBM.
     * 
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the 
     * required predecessor state changes.
	 * @throws NoCallActive if a call has not been started.
	 * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH)
     */
    abstract public boolean terminateECall() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive;
    
    /**
     * Terminates an Assist call after the call is ended.
	 *
	 * Terminate indicates to the TBM that there will not be a recall. Terminate 
	 * closes all call sessions when the customer enters declines to start another assist call.
     * 
     * BT and projection will be re-enabled after receiving callState idle from TBM.
     * 
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the 
     * required predecessor state changes.
	 * @throws NoCallActive if a call has not been started.
	 * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH)
     */
    abstract public boolean terminateAssistCall() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive;
	
    /**
     * Terminates an IVA call after the call is ended.
	 *
	 * Terminate indicates to the TBM that there will not be a recall. Terminate 
	 * closes all call sessions when the customer enters declines to start another IVA call.
     * 
     * BT and projection will be re-enabled after receiving callState idle from TBM.
     * 
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the 
     * required predecessor state changes.
	 * @throws NoCallActive if a call has not been started.
	 * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH)
     */
    abstract public boolean terminateIVACall() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive;
    
	/**
	 * Get the current value of CallState.
	 * 
	 * @return int CallState.
	 * @throws PropertyNotSupported if the method is not implemented on a platform.
	 * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
	 */
	abstract public int getCallState() throws PropertyNotSupported;
	
	/**
	 * Get the current value of CallType.
	 * 
	 * This API requires special logic for IVA calls. See constant definitions for IVA
	 * call type.
	 * 
	 * @return Int CallType
	 * @throws PropertyNotSupported if the method is not implemented on a platform.
	 * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
	 */
	abstract public int getCallType() throws PropertyNotSupported;
	
    /**
     * Get WiFi subscription status.
     * 
     * This API is used to check if the WiFi Hotspot feature is subscribed
     * and WiFi Hotspot is enabled. Called after the request to turn WiFi On /Off.
     * 
     * @return WiFiSts
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
	abstract public int getWiFiSts() throws PropertyNotSupported;

	/**
	 * Get LTE status value.
	 * 
	 * @return LTESts
	 * @throws PropertyNotSupported if the method is not implemented on a platform.
	 * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
	 */
	abstract public int getLTESts() throws PropertyNotSupported;
	
	/**
	 * Get Signal status value.
	 * 
	 * @return SigStat
	 * @throws PropertyNotSupported if the method is not implemented on a platform.
	 * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
	 */
	abstract public int  getSigStat() throws PropertyNotSupported;

	/**
	 * Get whether concierge is enabled.
	 * 
	 * @return true if conciergeEnabled
	 * @throws PropertyNotSupported if the method is not implemented on a platform.
	 * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
	 */
	abstract public boolean getConciergeEnabled() throws PropertyNotSupported;

	/**
	 * Get whether Call provisioning is enabled.
	 * 
	 * @param Call_Type
	 * @return true if CallProvisioningEnabled.
	 * @throws PropertyNotSupported if the method is not implemented on a platform.
	 * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
	 */
	abstract public boolean getCallProvisioningEnabled(final int Call_Type) throws PropertyNotSupported;
	
	/**
     * Get WiFi fail status. 
     * 
     * The get should be used to get the initial state in-case a failure occurred before app
     * start.
     * 
     * @return wifiFailSts, true for  WiFi failed and false if WiFi did has not failed.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
    abstract public boolean getWiFiFailSts();
    
    /**
     * Get BUB (Built In Battery) fail status.
     * 
     * The get should be used to get the initial state in-case a failure occurred before app
     * start.
     * 
     * @return bubFailSts, refer to DBC for actual return values.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
    abstract public int getBUBFailSts();
    
    /**
     * Get the GPs fail status.
     * 
     * The get should be used to get the initial state in-case a failure occurred before app
     * start.
     * 
     * @return gpsFailSts
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
    abstract public boolean getGPSFailSts();
    
    /**
     * Get the ECall fail status. 
     * 
     * The get should be used to get the initial state in-case a failure occurred before app
     * start.
     * 
     * @return sosFailSts
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
    abstract public boolean getEcallFailSts();
    
    /**
     * Get the system fail status. 
     * 
     * The get should be used to get the initial state in-case a failure occurred before app
     * start.
     * 
     * @return systemFailSts
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
    abstract public boolean getSystemFailSts();
    
    /**
     * Registers a call back for an app reset or clear personal data.
     * 
     * @param callBack for TBM ack or failure.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
    abstract public boolean registerResetCallback(final FcaResetCallBack callBack)
            throws PropertyNotSupported;

    /**
     * Unregisters a call back for an app reset or clear personal data.
     * 
     * @param callBack for TBM ack or failure.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
    abstract public boolean unregisterResetCallback(final FcaResetCallBack callBack)
            throws PropertyNotSupported;
    
	/**
     * Registers a call back for WiFi state Changes.
     * 
     * @param fcaWiFiStateChange is a WiFi call back instance.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
    abstract public boolean registerWiFiStateChange(final FcaWiFiStateChange fcaWiFiStateChange)
            throws PropertyNotSupported;

    /**
     * Unregisters a call back for WiFi state Changes.
     * 
     * @param fcaWiFiStateChange is a WiFi call back instance.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
    abstract public boolean unregisterWiFiStateChange(final FcaWiFiStateChange fcaWiFiStateChange)
            throws PropertyNotSupported;
	
    /**
     * Registers a call back for privacy mode Changes.
     * 
     * @param fcaPrivacyModeChange is a privacy mode call back instance.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
    abstract public boolean registerPrivacyModeChange(final FcaPrivacyModeChange fcaPrivacyModeChange)
            throws PropertyNotSupported;

    /**
     * Unregisters a call back for privacy mode Changes.
     * 
     * @param fcaPrivacyModeChange is a privacy mode call back instance.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
    abstract public boolean unregisterPrivacyModeChange(final FcaPrivacyModeChange fcaPrivacyModeChange)
            throws PropertyNotSupported;
    
	/**
     * Registers a listener for Signal Status Changes.
     * 
     * @param listener, a SignalStatusListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
    abstract public boolean registerSignalStatusChange(final FcaSignalStatusChange fcaSignalStatusChange)
            throws PropertyNotSupported;

    /**
     * Unregisters a listener for Signal State Changes.
     * 
     * @param listener, a SignalStatusListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
    abstract public boolean unregisterSignalStatusChange(final FcaSignalStatusChange fcaSignalStatusChange)
            throws PropertyNotSupported;

    /**
     * Register a listener to DeviceList changes.
     * 
     * @param listener for the DeviceList.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
    abstract public boolean registerDeviceListChange(final FcaDeviceListChange fcaDeviceListChange)
            throws PropertyNotSupported;
    
    /**
     * Remove a listener to DeviceList changes.
     * 
     * @param listener for the DeviceList.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
    abstract public boolean unregisterDeviceListChange(final FcaDeviceListChange fcaDeviceListChange)
            throws PropertyNotSupported;
	
    /**
     * Registers a listener to Call State changes.
     * 
     * @param call state listener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
    abstract public boolean registerCallChange(final FcaCallStateChange fcaCallStateChange)
            throws PropertyNotSupported;

    /**
     * Unregisters a listener to Call State Changes.
     * 
     * @param call state listener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
    abstract public boolean unregisterCallChange(final FcaCallStateChange fcaCallStateChange)
            throws PropertyNotSupported;
	
	/**
	 * Registers a listener for Subscription Status Changes.
	 * 
	 * @param listener, a SubscriptionListener.
	 * @return true for success.
	 * @throws PropertyNotSupported if the method is not implemented on a platform.
	 * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
	 */
	abstract public boolean registerSubscriptionChange(final FcaSubscriptionChange subscriptionChange)
	        throws PropertyNotSupported;

	/**
	 * Unregisters a listener for Subscription Status Changes.
	 * 
	 * @param listener, a SubscriptionListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
	 */
	abstract public boolean unregisterSubscriptionChange(final FcaSubscriptionChange subscriptionChange)
	        throws PropertyNotSupported;

	/**
	 * Registers a listener for TBM Errors.
	 * 
	 * @param listener, an ErrorListener.
	 * @return true for success.
	 * @throws PropertyNotSupported if the method is not implemented on a platform.
	 * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
	 */
	abstract public boolean registerErrorChange(final ErrorCallBack errorCallBack)
	        throws PropertyNotSupported;
	
	/**
     * Unregisters a listener for TBM Errors.
     * 
     * @param listener, an ErrorListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH)
     */
    abstract public boolean unregisterErrorChange(final ErrorCallBack errorCallBack)
            throws PropertyNotSupported;
   
    /**
     * Call Back definition for WiFi state changes.
     */
    public interface FcaWiFiStateChange {
        /**
         * Notification the WiFi SSID changed.
         * 
         * @param ssid WiFi changed to.
         */
        abstract public void onWiFiSSIDChanged(String ssid);
        
        /**
         * Notification the WiFi password changed.
         * 
         * @param password WiFi changed to
         */
        abstract public void onWiFiPasswordChanged(String password);
        
        /**
         * Notification 
         * 
         * @param wifiSts, see DBC for status values.
         */
        abstract public void onWiFiStsChanged(int wifiSts);
    }
    
    public interface FcaResetCallBack {
        /**
         * Notification the reset state changed. The state change is indicated by the 
         * reset ack signal received from the TBM.
         * 
         *  @param Reset_Type
         */
        abstract public void onResetAckReceived(final int Reset_Type);
        
        abstract public void onResetFail(final int Reset_Type);
    }

    /**
     * Call Back definition for privacy mode changes.
     */
    public interface FcaPrivacyModeChange {
        /**
         * Notification the privacy mode changed.
         * 
         * @param privacyMode setting changed to on (true) or off (false).
         */
        abstract public void onPrivacyModeChanged(boolean privacyMode);
    }
    
    /**
     * Call Back definition for call state changes.
     * 
     * Note: as specified in CFTS041, for an Assist call when the TBM trigger is sent and RVC is active 
     * the TBM Controller should not send the FcaCallStateChange.onCallStateChange() callback. The TBM trigger 
     * should be cached by the firmware and sent when RVC is not active.
     */
    public interface FcaCallStateChange {
        
        /**
         * Notification the call state changed.
         * 
         * This API requires special logic for IVA calls. See constant definitions for IVA
         * call type.
         * 
         * @param callType int of call_type
         * @param callState int of call_state
         */
        abstract public void onCallStateChanged(int callType, int callState);
    }
    
    
    /**
     * Call Back definition for WiFi connected device changes.
     */
    public interface FcaDeviceListChange {
        
        /**
         * Notification that a connected device changed.
         * 
         * @param deviceList, a String array of connected device display names.
         */
        abstract public void onDeviceListChanged(final String[] deviceList);
    }
    
    /**
     * Call Back definition for subscription changes.
     */
    public interface FcaSubscriptionChange {
        
        /**
         * Notification 
         * 
         * @param conciergeEnabled
         */
        abstract public void onConciergeChanged(boolean conciergeEnabled); 
                
        /**
         * Notification 
         * 
         * @param provisioningEnabled
         */
        abstract public void onCallProvisioningChanged(boolean provisioningEnabled);
    }
    
    /**
     * Call Back definition for signal status changes.
     */
    public interface FcaSignalStatusChange {
              
        /**
         * Notification 
         * 
         * @param lteSts
         */
        abstract public void onLTEStsChanged(int lteSts);
		
		/**
         * Notification 
         * 
         * @param SigStat
         */
        abstract public void onSigStatChanged(int sigStat);
    }
    
    /**
     * Call Back definition for error state changes.
     * 
     * Any user notifications (i.e. pop-ups) will be handled by the TBM Controller service in the 
     * firmware.
	 *
	 * Note: these callbacks should not be used for error states 
     */
    public interface ErrorCallBack {
        
        /**
         * Notification 
         * 
         * @param wifiFailSts, true for WiFi failed and false if WiFi has not failed.
         */
        abstract public void onWiFiFailStsChanged(boolean wifiFailSts);
        
        /**
         * Notification (Built In Battery)
         * 
         * @param bubFailSts, refer to DBC for actual return values.
         */
        abstract public void onBUBFailStsChanged(int bubFailSts);
        
        /**
         * Notification 
         * 
         * @param gpsFailSts
         */
        abstract public void onGPSFailStsChanged(boolean gpsFailSts);
        
        /**
         * Notification 
         * 
         * @param sosFailSts
         */
        abstract public void onEcallFailStsChanged(boolean sosFailSts);
        
        /**
         * Notification 
         * 
         * @param systemFailSts
         */
        abstract public void onSystemFailStsChanged(boolean systemFailSts);
    }
}