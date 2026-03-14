package com.fca.uconnect.managers;

import java.util.HashMap;

import com.fca.uconnect.PropertyNotSupported;

/**
 * IUserDataManager is an interface to the radio controls for connected features such as
 * a connected phone.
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
 *          <td style="text - align: left; ">2021-07-09
 *          </td>
 *          <td style="text - align: left; ">3.1
 *          </td>
 *          <td style="text - align: left; ">DCR 18820
 *          </td>
 *          <td style="text - align: left; ">MY23, initial version.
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
 public interface IUserDataManager extends IFcaBaseInterface {

   /**
    * This interface version.
    */
   public static final String version = "3.2";
   
   public static enum USBPortUsage {
      DATA_TRANSFER, // TRANSFER_DATA: port is currently in use and the device is in transfer data mode 
      CHARGE_ONLY,   // CHARGE_ONLY: port is currently in use and the device is on charge only mode
      UNUSED         // UNUSED: port is NOT currently in use
   }

   public static enum PhoneCallStatus {   //all possible phone call status
      IDLE,
      DIALING,
      ACTIVE,
      ON_HOLD,
      RINGING,
      WAITING
   }

   public static enum BTProfile {
      HFP,
      A2DP,
      PBAP
   }

   /**
    * Return whether there is an active projection (AA/CP)
    * 
    * @return a boolean set to true if projection is active
    * @throws PropertyNotSupported if the platform does not support this API.
    * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_DATA_READ_LOW)
    */
   boolean getProjectionStatus() throws PropertyNotSupported;

   /**
    * Get power USB load for any USB of the vehicle
    * 
    * @return an HashMap where each entry's key is USB ID (a unique string id for each USB.
    * Unicity must be enforced vehicle wise)
    * and value is a float that represent the power load expressed in Watt unit
    *
    * @throws PropertyNotSupported if the platform does not support this API.
    * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_DATA_READ_LOW)
    */
   HashMap<String,Float> getUSBPowerLoadStatus() throws PropertyNotSupported;

   /**
    * Get USB port usage of all available USB ports.
    * 
    * @return an HashMap where each entry's key is USB ID and value is a USBPortUsage enum value
    *
    * @throws PropertyNotSupported if the platform does not support this API.
    * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_DATA_READ_LOW)
    */
   HashMap<String,USBPortUsage> getUSBPortUsage() throws PropertyNotSupported;

   /**
    * Get BT devices currently connected. Returns an HashMap with deviceID as key and BTProfile as value.
    * The length of the returned HashMap gives the number of total connected devices.
    * 
    * @return an HashMap where each entry's key is BT device ID (device unique identifier) and 
    * value is a BTProfile enum
    *
    * @throws PropertyNotSupported if the platform does not support this API.
    * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_DATA_READ_LOW)
    */
   HashMap<String, BTProfile> getConnectedDevices() throws PropertyNotSupported;

   /**
    * Get current device phone call status for all connected devices
    * 
    * @return a HashMap<String, PhoneCallStatus> where key is deviceID and value is the phone call status
    * for a given device 
    *
    * @throws PropertyNotSupported if the platform does not support this API.
    * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_DATA_READ_LOW)
    */
   HashMap<String, PhoneCallStatus> getDevicePhoneCallStatus() throws PropertyNotSupported;

    /**
     * Registers listening for User Data change callback
     *
     * @param callback implementation
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_DATA_READ_LOW
     */
    boolean registerUserDataCallback(FCAIUserDataCallback callback) throws PropertyNotSupported;

    /**
     * Unregisters listening for User Data change callback
     *
     * @param callback implementation
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_DATA_READ_LOW
     */
    boolean unregisterUserDataCallback(FCAIUserDataCallback callback);

   /**
   * Audio callbacks
   */
   public interface FCAIUserDataCallback {

       /**
        * @param isProjectionActive set to true if projection is active
        */
      public void onProjectionStatusChange(boolean isProjectionActive);

       /**
        * @param plugID is a unique string id for each plug. If plug is an USB port must use same identifier as usbID. (Unicity must be enforced vehicle wise)
        * @param loadValue is a float representing the power load expressed in Watt unit.
        */
      public void onPowerPlugLoadChange(String plugID, float loadValue);

       /**
        * @param usbID is a USB Identifier (a unique string id for each USB port, unicity must be enforced vehicle wise)
        * @param usage is a USBPortUsage enum value representing current port usage
        */
      public void onUSBPortUsageChange(String usbID, USBPortUsage usage);

       /**
        *
        * @param deviceID is a unique identifier for each device
        * @param btProfile is a struct containing BTProile data
        * @param isConnected is a boolean set to true if the device is currently connected,
        * when the connected state changes isConnected variable is modified accordingly.
        * In case of device disconnection isConnected is set to false. This is used in order to delete related deviceID from Connected devices data structures
        */
      public void onBTDeviceStatusChange(String deviceID, BTProfile btProfile, boolean isConnected);

       /**
        * @param deviceID is a unique identifier for each device
        * @param phoneCallStatus is current status from PhoneCallStatus enum values
        */
      public void onPhoneCallStatusChange(String deviceID, PhoneCallStatus phoneCallStatus);
   }  
   
 }