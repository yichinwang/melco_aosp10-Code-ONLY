package com.fca.uconnect.managers;

import com.fca.uconnect.PropertyNotSupported;

/**
 * IUserComfortManager is an interface to the radio controls for user comfort features such as
 * lumbar support.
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
 *          <td style="text - align: left; ">MY23, initial version added to support data collection
 *          in Radio Usage Data.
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
 public interface IUserComfortManager extends IFcaBaseInterface {

   /**
    * This interface version.
    */
   public static final String version = "3.2";

    /**
     * Enum values extract from DBCs. The information sent through this API must be consistent
     * with the information the system is going to write on the can bus.
     */
   public static enum LumbarInOutStatus {
      NO_REQUEST_IN_OUT,
      LUMBAR_IN,
      LUMBAR_OUT,
      SNA_IN_OUT
   }

    /**
     * Enum values extract from DBCs. The information sent through this API must be consistent
     * with the information the system is going to write on the can bus.
     */
   public static enum LumbarUpDownStatus {
      NO_REQUEST_UP_DOWN,
      LUMBAR_UP,
      LUMBAR_DOWN,
      SNA_UP_DOWN
   }

    /**
     * Enum values extract from DBCs. The information sent through this API must be consistent
     * with the information the system is going to write on the can bus.
     */
   public static enum BolsterBackStatus {
      NO_REQUEST_BACK,
      BOLSTER_IN_BACK,
      BOLSTER_OUT_BACK,
      SNA_BACK
   }

    /**
     * Enum values extract from DBCs. The information sent through this API must be consistent
     * with the information the system is going to write on the can bus.
     */
   public static enum BolsterThighStatus {
      NO_REQUEST_THIGH,
      BOLSTER_IN_THIGH,
      BOLSTER_OUT_THIGH,
      SNA_THIGH
   }

    /**
     * Enum values extract from DBCs. The information sent through this API must be consistent
     * with the information the system is going to write on the can bus.
     */
   public static enum MassageControlStatus {
      NOT_PRESSED,
      PRESSED
   }

    /**
     * Enum values extract from DBCs. The information sent through this API must be consistent
     * with the information the system is going to write on the can bus.
     */
   public static enum MassageControl {
      GENERIC_REQ,
      UPPERBACK_MASSAGE_REQ,
      CUSHION_MASSAGE_REQ
   }

    /**
     * Enum values extract from DBCs. The information sent through this API must be consistent
     * with the information the system is going to write on the can bus.
     */
   public static enum MassageType {
      TYPE1,
      TYPE2,
      TYPE3,
      TYPE4,
      TYPE5,
      TYPE6,
      TYPE7
   }

    /**
     * Enum values extract from DBCs. The information sent through this API must be consistent
     * with the information the system is going to write on the can bus.
     */
   public static enum MassageIntensity {
      TYPE1,
      TYPE2,
      TYPE3
   }

   /**
    * Get current request status for Lumbar InOut for driver if isDriver is set to true,
    * for the passenger if isDriver is set to false
    * 
    * @return a LumbarInOutStatus value
    *
    * @throws PropertyNotSupported if the platform does not support this API.
    * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_COMFORT_READ_LOW)
    */
   LumbarInOutStatus getLumbarInOutRequestStatus(boolean isDriver) throws PropertyNotSupported;

   /**
    * Get current request status for Lumbar UpDown for driver if isDriver is set to true,
    * for the passenger if isDriver is set to false
    * 
    * @return a LumbarUpDownStatus value
    *
    * @throws PropertyNotSupported if the platform does not support this API.
    * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_COMFORT_READ_LOW)
    */
   LumbarUpDownStatus getLumbarUpDownRequestStatus(boolean isDriver) throws PropertyNotSupported;

   /**
    * Get current request status for Bolster Back for driver if isDriver is set to true,
    * for the passenger if isDriver is set to false
    * 
    * @return a BolsterBackStatus value
    *
    * @throws PropertyNotSupported if the platform does not support this API.
    * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_COMFORT_READ_LOW)
    */
   BolsterBackStatus getBolsterBackRequestStatus(boolean isDriver) throws PropertyNotSupported;

   /**
    * Get current request status for Bolster Thigh for driver if isDriver is set to true,
    * for the passenger if isDriver is set to false
    * 
    * @return a BolsterThighStatus value
    *
    * @throws PropertyNotSupported if the platform does not support this API.
    * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_COMFORT_READ_LOW)
    */
   BolsterThighStatus getBolsterThighRequestStatus(boolean isDriver) throws PropertyNotSupported;

   /**
    * Get current Massage status for driver if isDriver is set to true or for passenger if is isDriver is set to false,
    * MassageControl massageControl set to GENERIC_REQ, UPPERBACK_MASSAGE_REQ or CUSHION_MASSAGE_REQ
    *
    * @return a CurrentMassageStatus
    *
    * @throws PropertyNotSupported if the platform does not support this API.
    * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_COMFORT_READ_LOW)
    */
   CurrentMassageStatus getMassageStatus(boolean isDriver, MassageControl massageControl) throws PropertyNotSupported;

   /**
    * Registers listening for User Comfort change callback
    *
    * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
    * @return boolean value to determine success
    * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_COMFORT_READ_LOW
   */
   boolean registerUserComfortCallback(FCAIUserComfortCallback callback) throws PropertyNotSupported;

   /**
    * Unregisters listening for User Comfort change callback
    *
    * @param callback
    * @return boolean value to determine success
    * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_COMFORT_READ_LOW
    */
   boolean unregisterUserComfortCallback(FCAIUserComfortCallback callback);

   /**
   * Callbacks
   */
   public interface FCAIUserComfortCallback {
       /**
        *
        * @param isDriver is set to true if request change is related to driver, else set to false if request change is for passenger.
        * @param lumbarInOutStatus is current status for lumbar In Out
        * @return
        */
        public void onLumbarInOutRequestChange(boolean isDriver, LumbarInOutStatus lumbarInOutStatus);

       /**
        *
        * @param isDriver is set to true if request change is related to driver, else set to false if request change is for passenger.
        * @param lumbarUpDownStatus is current status for lumbar Up Down
        * @return
        */
        public void onLumbarUpDownRequestChange(boolean isDriver, LumbarUpDownStatus lumbarUpDownStatus);

       /**
        *
        * @param isDriver is set to true if request change is related to driver, else set to false if request change is for passenger.
        * @param bolsterBackStatus is current status for bolster Back
        * @return
        */
        public void onBolsterBackRequestChange(boolean isDriver, BolsterBackStatus bolsterBackStatus);

       /**
        *
        * @param isDriver is set to true if request change is related to driver, else set to false if request change is for passenger.
        * @param bolsterThighStatus is current status for bolster Thigh
        * @return
        */
      public void onBolsterThighRequestChange(boolean isDriver, BolsterThighStatus bolsterThighStatus);

       /**
        *
        * @param isDriver is set to true if request change is related to driver, else set to false if request change is for passenger.
        * @param massageControlStatus set to PRESSED if related massageControl is set to PRESSED, NOT_PRESSED otherwise
        * @param massageType set to current massageType for related massageControl
        * @param massageIntensity set to current massageIntensity for related massageIntensity
        * @param massageControl set to current massage control that is requesting change. massageControl must be set to
        *       GENERIC_REQ if this is not an upperBack_Massage_Req / Cushion_Massage_Req change otherwise to
        *           - UPPERBACK_MASSAGE_REQ if this is a request change for upperBack_Massage_Req.
        *           (massageControlStatus set to NOT_PRESSED = Massage UpperBack OFF, PRESSED = Massage UpperBack ON )
        *           - CUSHION_MASSAGE_REQ if this is a request change for Cushion_Massage_Req
        *           (massageControlStatus set as NOT_PRESSED = Cushion_Massage_Req OFF, PRESSED = Cushion_Massage_Req ON)
        */
      public void onMassageRequestChange(boolean isDriver, MassageControlStatus massageControlStatus, MassageType massageType, MassageIntensity massageIntensity, MassageControl massageControl);
   }    

   public interface CurrentMassageStatus {

      /**
         * Get massage control status (PRESSED or NOT_PRESSED)
         * 
         * @return MassageControlStatus massageControlStatus 
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public MassageControlStatus getMassageControlStatus() throws PropertyNotSupported;

        /**
         * Get current massage type
         * 
         * @return MassageType massageType 
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public MassageType getMassageType() throws PropertyNotSupported;

        /**
         * Get current massage intensity
         * 
         * @return MassageIntensity massageIntensity 
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public MassageIntensity getMassageIntensity() throws PropertyNotSupported;

         /**
         * Get current massage control
         * 
         * @return MassageControl massageControl 
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public MassageControl getMassageControl() throws PropertyNotSupported;

   }

 }