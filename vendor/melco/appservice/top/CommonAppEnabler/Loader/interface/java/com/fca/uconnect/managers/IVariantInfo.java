package com.fca.uconnect.managers;

import com.fca.uconnect.PropertyNotSupported;

/**
 * IVehicleVariantInfo provides access to platform information.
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
 *          <td style="text - align: left; ">2019-03-22
 *          </td>
 *          <td style="text - align: left; ">1.0
 *          </td>
 *          <td style="text - align: left; ">DCR 13822
 *          </td>
 *          <td style="text - align: left; ">MY21 R1, initial version.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2019-06-26
 *          </td>
 *          <td style="text - align: left; ">1.1
 *          </td>
 *          <td style="text - align: left; ">DCR 14223, 14224
 *          </td>
 *          <td style="text - align: left; ">MY21, added ECU name constants, HU part number constants, added
 *          clarification to all the supplier defined fields, added a get for VIN.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2019-08-30
 *          </td>
 *          <td style="text - align: left; ">1.2
 *          </td>
 *          <td style="text - align: left; ">DCR 14629
 *          </td>
 *          <td style="text - align: left; ">Added ability to get the FOTA state. Added get HU serial 
 *          number. Added method permissions. Added API to get the E Call phone number. Added playTone.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-01-13
 *          </td>
 *          <td style="text - align: left; ">1.3
 *          </td>
 *          <td style="text - align: left; ">DCR 15077
 *          </td>
 *          <td style="text - align: left; ">MY21, no changes. This version released  as part of the package.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-04-24
 *          </td>
 *          <td style="text - align: left; ">1.4
 *          </td>
 *          <td style="text - align: left; ">DCR 15836-15838
 *          </td>
 *          <td style="text - align: left; ">MY21, updated return value for getPlatformVariant and 
 *          getPlatformVersion.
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
 *          <td style="text - align: left; ">MY22, added TGWM for trailer navigation.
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
 *          <td style="text - align: left; ">MY23, added a navigation present API.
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
public interface IVariantInfo extends IFcaBaseInterface {
    /**
     * This interface version.
     */
    public static final String version = "3.2";
    
    public static final int VALUE_STATE_OFF = 0;
    public static final int VALUE_STATE_ON = 1;
    public static final int VALUE_STATE_SNA = 2;

    public static final int VALUE_CAN_TYPE_CORE_PNET = 0;
    public static final int VALUE_CAN_TYPE_CORE_PNET2 = 1;
    public static final int VALUE_CAN_TYPE_CORE_ATLANTIS_MID = 2;
    public static final int VALUE_CAN_TYPE_AR_ATLANTIS_MID = 3;
    public static final int VALUE_CAN_TYPE_CORE_ATLANTIS_HIGH = 4;
    public static final int VALUE_CAN_TYPE_CORE_CUSW = 5;
    
    /**
     * System tone for normal or accepted touch.
     */
    public static final int VALUE_TONE_SYSTEM_NORMAL = 0;
    /**
     * System tone for rejected touch.
     */
    public static final int VALUE_TONE_SYSTEM_REJECTION = 1;
    
    /**
     * Last FOTA process committed successfully.
     */
    public static final int VALUE_FOTA_STATE_UPDATE_SUCCESSFUL = 0; 
    /**
     * FOTA update failed for any reason that the update would not be committed.
     */
    public static final int VALUE_FOTA_STATE_UPDATE_FAILED = 1;  
    /**
     * FOTA update process is currently running.
     */
    public static final int VALUE_FOTA_STATE_UPDATE_RUNNING = 2;  
    
    /**
     * Amplifier ECU name
     */
    public static final String AMP_I = "AMP_I";

    /**
     * Common Body Controller ECU name
     */
    public static final String CBC_IN = "CBC_IN";

    /**
     * Comfort Rear Seats Module ECU name
     */
    public static final String CRSM = "CRSM";

    /**
     * Comfort Seats and Wheel Module ECU name
     */
    public static final String CSWM = "CSWM";

    /**
     * Door Control Module Driver ECU name
     */
    public static final String DCM_DR = "DCM_DR";

    /**
     * Door Control Module Passenger ECU name
     */
    public static final String DCM_PASS = "DCM_PASS";

    /**
     * Door Control Module Rear Left (for PSD feature only) ECU name
     */
    public static final String DCM_RL = "DCM_RL";

    /**
     * Door Control Module Rear Right (for PSD feature only) ECU name
     */
    public static final String DCM_RR = "DCM_RR";

    /**
     * In-dash DVD player Module ECU name
     */
    public static final String DVD_CDM = "DVD_CDM";

    /**
     * Folding Seat Module ECU name
     */
    public static final String FSM = "FSM";

    /**
     * Heating Ventilation Air Conditioning ECU name
     */
    public static final String HVAC = "HVAC";

    /**
     * Rear - Heating Ventilation Air Conditioning ECU name
     */
    public static final String HVAC_R = "HVAC_R";

    /**
     * Integrated Center Stack ECU name
     */
    public static final String ICS_I = "ICS_I";

    /**
     * Intrusion Module ECU name
     */
    public static final String ITM = "ITM";

    /**
     * Blind Spot Detection Module (Left Blind Spot Sensor) ECU name
     */
    public static final String LBSS = "LBSS";

    /**
     * Memory Seat Module ECU name
     */
    public static final String MSM = "MSM";

    /**
     * Power Lift Gate ECU name
     */
    public static final String PLG = "PLG";

    /**
     * Power Sliding Door - Left ECU name
     */
    public static final String PSD_LT = "PSD_LT";

    /**
     * Power Sliding Door - Right ECU name
     */
    public static final String PSD_RT = "PSD_RT";

    /**
     * Right Blind Spot Sensor ECU name
     */
    public static final String RBSS = "RBSS";

    /**
     * Video Entertainment System Screen 2 ECU name
     */
    public static final String VES2_I = "VES2_I";

    /**
     * Video Entertainment System Screen 1 ECU name
     */
    public static final String VES3_I = "VES3_I";

    /**
     * Vehicle System Interface Module ECU name
     */
    public static final String VSIM = "VSIM";

    /**
     * Active Damping Control Module ECU name
     */
    public static final String ADCM = "ADCM";

    /**
     * Advanced Front Lighting System ECU name
     */
    public static final String AFLS = "AFLS";

    /**
     * Automatic Headlamp Leveling Module ECU name
     */
    public static final String AHLM = "AHLM";

    /**
     * Air Suspension Control Module ECU name
     */
    public static final String ASCM = "ASCM";

    /**
     * Common Body Controller ECU name
     */
    public static final String CBC_PT = "CBC_PT";

    /**
     * Driver Assistance System Module ECU name
     */
    public static final String DASM = "DASM";

    /**
     * Engine Control Module ECU name
     */
    public static final String ECM = "ECM";

    /**
     * Electric Limited Slip Differential ECU name
     */
    public static final String ELSD = "ELSD";

    /**
     * Electric parking brake ECU name
     */
    public static final String EPB = "EPB";

    /**
     * Electronic pedestrian protection module ECU name
     */
    public static final String EPPM = "EPPM";

    /**
     * Electric Power Steering ECU name
     */
    public static final String EPS = "EPS";

    /**
     * Electronic Stability Module / Anti-Lock Brake ECU name
     */
    public static final String ESC = "ESC";

    /**
     * Electronic Shift Module ECU name
     */
    public static final String ESM = "ESM";

    /**
     * Final Drive Control Module ECU name
     */
    public static final String FDCM = "FDCM";

    /**
     * HAptic Lane Feedback ECU name
     */
    public static final String HALF = "HALF";

    /**
     * Instrument Cluster ECU name
     */
    public static final String IC = "IC";

    /**
     * Integrated trailer brake module ECU name
     */
    public static final String ITBM = "ITBM";
    
    /**
     * Trailer Gateway Module
     * 
     * This ECU is installed only on vehicles with Trailer360 camera feature.
     */
    public static final String TGWM = "TGWM";

    /**
     * Occupant Classification Module ECU name
     */
    public static final String OCM = "OCM";

    /**
     * Occupant Restraint Controller ECU name
     */
    public static final String ORC = "ORC";

    /**
     * Parktronics System ECU name
     */
    public static final String PTS = "PTS";

    /**
     * Belt Pre-Tensioner Driver ECU name
     */
    public static final String RBT_DR = "RBT_DR";

    /**
     * Belt Pre-Tensioner Passenger ECU name
     */
    public static final String RBT_PASS = "RBT_PASS";

    /**
     * Vehicle wireless interface (was KIN) ECU name
     */
    public static final String RF_HUB = "RF_HUB";

    /**
     * Steering Column Control Module ECU name
     */
    public static final String SCCM = "SCCM";

    /**
     * Automatic Transmission Controller ECU name
     */
    public static final String TCM = "TCM";

    /**
     * Tire Pressure Monitor (CORAX) ECU name
     */
    public static final String TPM = "TPM";

    /**
     * Vehicle System Interface Module ECU name
     */
    public static final String VSIM_C = "VSIM_C";

    /**
     * Driver Presense Detection Module ECU name
     */
    public static final String DPDM = "DPDM";

    /**
     * Active Tuned Mass Module ECU name
     */
    public static final String ATMM = "ATMM";

    /**
     * Braking System Module ECU name
     */
    public static final String BSM = "BSM";

    /**
     * Power Side Step Module ECU name
     */
    public static final String PSSM = "PSSM";

    /**
     * Drive Train Control Module ECU name
     */
    public static final String DTCM = "DTCM";

    /**
     * Telematics Gateway Module (ETM) ECU name
     */
    public static final String TGW = "TGW";

    /**
     * Gearbox Selector Module ECU name
     */
    public static final String GSM = "GSM";

    /**
     * Compact Disk Module ECU name
     */
    public static final String CDM = "CDM";

    /**
     * Personal Assistant Safety System Module PT Bus ECU name
     */
    public static final String PASS_PT = "PASS_PT";

    /**
     * Electric Steering Lock ECU name
     */
    public static final String ESL = "ESL";

    /**
     * Hybrid Control Processor ECU name
     */
    public static final String HCP = "HCP";

    /**
     * Active Noise Cancellation ECU name
     */
    public static final String ANC = "ANC";

    /**
     * Active Cruise Control ECU name
     */
    public static final String ACC = "ACC";

    /**
     * CAN I Track Mapping Module ECU name
     */
    public static final String TMM = "TMM";

    /**
     * Power Top Control Module ECU name
     */
    public static final String PTCM = "PTCM";

    /**
     * Rear Body Controller Module ECU name
     */
    public static final String RBC = "RBC";

    /**
     * Digital TV Module ECU name
     */
    public static final String DTV = "DTV";

    /**
     * CAN I Clock Module ECU name
     */
    public static final String CLOCK = "CLOCK";

    /**
     * Vehicle theft / tax module ECU name
     */
    public static final String VTM = "VTM";

    /**
     * Auxiliary Switch Bank Module ECU name
     */
    public static final String ASBS = "ASBS";

    /**
     * Trailer Tow Module ECU name
     */
    public static final String TTM = "TTM";

    /**
     * CAN I Memory Seat Module Passenger ECU name
     */
    public static final String MSM_PASS = "MSM_PASS";

    /**
     * Active Noise Cancellation interior ECU name
     */
    public static final String ANC_I = "ANC_I";

    /**
     * Electronic Boost Control Module ECU name
     */
    public static final String EBCM_ePT = "EBCM_ePT";

    /**
     * Occupant Restraint Controller ECU name
     */
    public static final String ORC_ePT = "ORC_ePT";

    /**
     * Electronic Shifter Module ECU name
     */
    public static final String ESM_ePT = "ESM_ePT";

    /**
     * Electronic Stability Control ECU name
     */
    public static final String ESC_ePT = "ESC_ePT";

    /**
     * Engine Controller Module ECU name
     */
    public static final String ECM_ePT = "ECM_ePT";

    /**
     * Hybrid Control Processor ECU name
     */
    public static final String HCP_ePT = "HCP_ePT";

    /**
     * On Board Charging Module ECU name 
     */
    public static final String OBCM_ePT = "OBCM_ePT";

    /**
     * Transmission Control Processor ECU name
     */
    public static final String AHCP_ePT = "AHCP_ePT";

    /**
     * Electric AC Compressor ECU name
     */
    public static final String EAC_ePT = "EAC_ePT";

    /**
     * Battery Pack Control Module ECU name
     */
    public static final String BPCM_ePT = "BPCM_ePT";

    /**
     * Auxiliary Power Module ECU name
     */
    public static final String APM_ePT = "APM_ePT";

    /**
     * Brake System Module - OBD ECU name
     */
    public static final String BSMO = "BSMO";

    /**
     * CAN I Upfitter Module ECU name
     */
    public static final String UPFM = "UPFM";

    /**
     * IntergratedCenter Stack Rear ECU name
     */
    public static final String ICS_R = "ICS_R";

    /**
     * Integrated Dual Charge Module ECU name
     */
    public static final String IDCM_ePT = "IDCM_ePT";

    /**
     * Central Vision Park Assist Module ECU name
     */
    public static final String CVPAM_ePT = "CVPAM_ePT";

    /**
     * Automatic High Beam Module ECU name
     */
    public static final String AHBM = "AHBM";

    /**
     * Rear View Camera Module ECU name
     */
    public static final String RVCM = "RVCM";

    /**
     * Central Vision Processing Module ECU name
     */
    public static final String CVPM = "CVPM";

    /**
     * Video Routing Module ECU name
     */
    public static final String VRM = "VRM";

    /**
     * Disassociated Center Stack Display ECU name
     */
    public static final String DCSD = "DCSD";

    /**
     * Security Gateway ECU name
     */
    public static final String SGW = "SGW";
    
    public static final int VALUE_HU_PARTNUMBER_CODEP    = 1;
    public static final int VALUE_HU_PARTNUMBER_EBOM     = 2;
    public static final int VALUE_HU_PARTNUMBER_SUPPLIER = 3;
    
    /**
     * Gets the CAN architecture type from the vehicle.
     * @return VALUE_CAN_TYPE_*
     * @throws PropertyNotSupported when requested information is not available on the current architecture.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    int getCANArchitectureType() throws PropertyNotSupported;
    
    /**
     * Gets a list of available ECUs from the vehicle.
     * @return String of ECU names (acronmyms).
     * @throws PropertyNotSupported when requested information is not available on the current architecture.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    String[] getAvailableECUs() throws PropertyNotSupported;
    
    /**
     * Gets the Display variant from the vehicle.
     * @return a supplier defined string indicating the display size (informational).
     * @throws PropertyNotSupported when requested information is not available on the current architecture.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    String getDisplayVariant() throws PropertyNotSupported;

    /**
     * Get the E Call phone number from the Market Config table.
     * @return String value for the Ecall field in Market Config.
     * @throws PropertyNotSupported if the property is not available.
     */
    String getECallPhoneNumber() throws PropertyNotSupported;
    
    /**
     * Gets the HU Part Number from the vehicle based on requested type.
     * 
     * @param numType
     *      1 = CODEP (Atlantis/CUSW)
     *      2 = EBOM (PNET)
     *      3 = SUPPLIER determined (DEFAULT)
     * @return part number based on the requested type. Null if no number is available.
     * @throws PropertyNotSupported when requested information is not available on the current architecture.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    String getHUPartNumber(int numType) throws PropertyNotSupported;
   
    /**
     * Gets the HU serial number.
     * 
     * @return HU serial number.
     * @throws PropertyNotSupported when requested information is not available on the current architecture.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    String getHUserialNumber() throws PropertyNotSupported;
                    
    /**
     * Gets the OS version from the vehicle.
     * @return  supplier defined string indicating the operating system version (informational).
     * @throws PropertyNotSupported when requested information is not available on the current architecture.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    String getOSVersion() throws PropertyNotSupported;
    
    /**
     * Gets the Platform Variant from the vehicle.
     * 
     * @return a string with the following fields and delimiter "[region]:[country]:[HU type]:[supplier]". 
     * 
     * Supplier shall be HARMAN, MELCO
     * 
     * For example,
     * NA:USA:R1H:HARMAN where NA is the region, USA is the country, R1H is the radio type, and 
     * HARMAN is the manufacturer.
     * 
     * @throws PropertyNotSupported when requested information is not available on the current architecture.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    String getPlatformVariant() throws PropertyNotSupported;
    
    /**
     * Gets the Platform Version from the vehicle.
     * 
     * @return a string with a max string length of 29 characters indicating the platform or firmware version.
     * 
     * The format of the platform or firmware version shall be:
     * 
     * Supplier - HAR OR MEL OR CONTI OR APTIV OR MM etc.
     * ECU Type - Radio or TBM Type - R1H OR R1L or VP2R OR R2H OR R2L OR TBM2 OR TBM2.0H etc.
     * Software Release Version - Supplier release number.
     * Date of Release - YYMMDD
     *    
     * Example:
     * HAR.R1H.R125.200318 Note: that R125 is R12.5. The . was removed as it is a delimiter for this string.
     * 
     * @throws PropertyNotSupported when requested information is not available on the current architecture.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    String getPlatformVersion() throws PropertyNotSupported;
    
    /**
     * Gets the SW Branch from the vehicle. Software branch is used if the firmware has been branched.
     * 
     * @return supplier defined string indicating the software branch for the firmware (informational).
     * @throws PropertyNotSupported when requested information is not available on the current architecture.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    String getSWBranch() throws PropertyNotSupported;
    
    /**
     * Gets if the TBM is present from the vehicle.
     * @return VALUE_STATE_*
     * @throws PropertyNotSupported when requested information is not available on the current architecture.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    int getTBMPresent() throws PropertyNotSupported;
    
    /**
     * Gets if GPS is present from the vehicle.
     * @return VALUE_STATE_*
     * @throws PropertyNotSupported when requested information is not available on the current architecture.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    int getGPSPresent() throws PropertyNotSupported;
    
    /**
     * Get the VIN, Vehicle Identification Number.
     * 
     * Note: the implementation should get the VIN from the platform via the VIN signal on first 
     * request and cache the value for servicing future requests.
     * 
     * @return the VIN as a string.
     * @throws PropertyNotSupported when requested information is not available on the current architecture.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_MEDIUM)
     */
    String getVIN() throws PropertyNotSupported;
    
    /**
     * Get the FOTA update state.
     * 
     * @return the update state.
     * @throws PropertyNotSupported when requested information is not available on the current architecture.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    int getFOTAUpdateState() throws PropertyNotSupported;
    
    /**
     * Checks if navigation is present and active on the HU.
     * 
     * @return true if navigation is present and active (not disabled).
     * @throws PropertyNotSupported when requested information is not available on the current architecture.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    boolean isNavPresent() throws PropertyNotSupported;
    
    /**
     * Plays the requested system tone.
     * 
     * @param tone to play.
     * @return true for success otherwise false.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    boolean playTone(int tone) throws PropertyNotSupported;
    
    /**
     * Registers the callback for FOTA update state.
     * 
     * @param callBack for state change.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    boolean registerFOTAStateChange(final FcaFOTAStateChange callBack) throws PropertyNotSupported;
    
    /**
     * Unregisters the callback for FOTA update state.
     * 
     * @param callBack for state change.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    boolean unregisterFOTAStateChange(final FcaFOTAStateChange callBack) throws PropertyNotSupported;
    
    public interface FcaFOTAStateChange {
 
        /**
         * FOTA update state.
         * 
         * @param state of the FOTA update.
         */
        abstract public void onFOTAStateChanged(int state);
    }
    
}