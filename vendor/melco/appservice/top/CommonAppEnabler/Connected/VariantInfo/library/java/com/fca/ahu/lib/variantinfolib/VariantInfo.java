/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.variantinfolib;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoserviceinterface.IFcaVariantInfoService;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoserviceinterface.IFcaFOTAStateChange;

import com.fca.uconnect.managers.IVariantInfo;
import com.fca.uconnect.PropertyNotSupported;

import java.util.Set;
import java.util.HashSet;

public final class VariantInfo implements IVariantInfo {

    private final IFcaVariantInfoService mService;

    private final Set<FcaFOTAStateChange> mFcaFOTACallbackList = new HashSet<>();

    private final IFcaFOTAStateChange mIFcaFOTACallback = new IFcaFOTAStateChange.Stub() {

        @Override
        public void onFOTAStateChanged(int state) {
            for (FcaFOTAStateChange callback : mFcaFOTACallbackList) {
                callback.onFOTAStateChanged(state);
            }
        }
    };

    public VariantInfo(IFcaVariantInfoService serviceConnection) {
        mService = serviceConnection;
    }

    /**
       * Gets the managet version.
       * @return manager version
       */

    @Override
    public String getManagerVersion() {
        return version;
    }

    /**
       * Gets the CAN architecture type from the vehicle.
       * @return VALUE_CAN_TYPE_*
       * @throws PropertyNotSupported when requested information is not available on the current architecture.
       */
    @Override
    public int getCANArchitectureType() throws PropertyNotSupported {
        try {
            return mService.getCANArchitectureType();
        } catch (RemoteException e) {
            return 0;
        }
    }

    /**
       * Gets a list of available ECUs from the vehicle.
       * @return String of ECU names (acronmyms).
       * @throws PropertyNotSupported when requested information is not available on the current architecture.
       */
    @Override
    public String[] getAvailableECUs() throws PropertyNotSupported {
        try {
            return mService.getAvailableECUs();
        } catch (RemoteException e) {
            return new String[] {};
        }
    }

    /**
       * Gets the Display variant from the vehicle.
       * @return a supplier defined string indicating the display size (informational).
       * @throws PropertyNotSupported when requested information is not available on the current architecture.
       */
    @Override
    public String getDisplayVariant() throws PropertyNotSupported {
        try {
            return mService.getDisplayVariant();
        } catch (RemoteException e) {
            return "";
        }
    }

    /**
     * Get the E Call phone number from the Market Config table.
     * @return String value for the Ecall field in Market Config.
     * @throws PropertyNotSupported if the property is not available.
     */
    @Override
    public String getECallPhoneNumber() throws PropertyNotSupported {
        try {
            return mService.getECallPhoneNumber();
        } catch (RemoteException e) {
            return "";
        }
    }

    /**
       * Gets the HU Part Number from the vehicle based on requested type.
       *
       * @param numType
       *      1 = CODEP (Atlantis/CUSW)
       *      2 = EBOM (PNET)
       *      3 = SUPPLIER determined (DEFAULT)
       * @return part number based on the requested type. Null if no number is available.
       * @throws PropertyNotSupported when requested information is not available on the current architecture.
       */
    @Override
    public String getHUPartNumber(int numType) throws PropertyNotSupported {
        try {
            return mService.getHUPartNumber(numType);
        } catch (RemoteException e) {
            return "";
        }
    }

    /**
     * Gets the HU serial number.
     *
     * @return HU serial number.
     * @throws PropertyNotSupported when requested information is not available on the current architecture.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    @Override
    public String getHUserialNumber() throws PropertyNotSupported {
        try {
            return mService.getHUSerialNumber();
        } catch (RemoteException e) {
            return "";
        }
    }

    /**
       * Gets the OS version from the vehicle.
       * @return  supplier defined string indicating the operating system version (informational).
       * @throws PropertyNotSupported when requested information is not available on the current architecture.
       */
    @Override
    public String getOSVersion() throws PropertyNotSupported {
        try {
            return mService.getOSVersion();
        } catch (RemoteException e) {
            return "";
        }
    }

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
    @Override
    public String getPlatformVariant() throws PropertyNotSupported {
        try {
            return mService.getPlatformVariant();
        } catch (RemoteException e) {
            return "";
        }
    }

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
    @Override
    public String getPlatformVersion() throws PropertyNotSupported {
        try {
            return mService.getPlatformVersion();
        } catch (RemoteException e) {
            return "";
        }
    }

    /**
       * Gets the SW Branch from the vehicle. Software branch is used if the firmware has been branched.
       *
       * @return supplier defined string indicating the software branch for the firmware (informational).
       * @throws PropertyNotSupported when requested information is not available on the current architecture.
       */
    @Override
    public String getSWBranch() throws PropertyNotSupported {
        try {
            return mService.getSWBranch();
        } catch (RemoteException e) {
            return "";
        }
    }

    /**
       * Gets if the TBM is present from the vehicle.
       * @return VALUE_STATE_*
       * @throws PropertyNotSupported when requested information is not available on the current architecture.
       */
    @Override
    public int getTBMPresent() throws PropertyNotSupported {
        try {
            return mService.getTBMPresent();
        } catch (RemoteException e) {
            return 0;
        }
    }

    /**
       * Gets if GPS is present from the vehicle.
       * @return VALUE_STATE_*
       * @throws PropertyNotSupported when requested information is not available on the current architecture.
       */
    @Override
    public int getGPSPresent() throws PropertyNotSupported {
        try {
            return mService.getGPSPresent();
        } catch (RemoteException e) {
            return 0;
        }
    }

    /**
     * Get the VIN, Vehicle Identification Number.
     *
     * Note: the implementation should get the VIN from the platform via the VIN signal on first
     * request and cache the value for servicing future requests.
     *
     * @return the VIN as a string.
     * @throws PropertyNotSupported when requested information is not available on the current architecture.
     */
    @Override
    public String getVIN() throws PropertyNotSupported {
        try {
            return mService.getVIN();
        } catch (RemoteException e) {
            return "";
        }
    }

    /**
     * Get the FOTA update state.
     *
     * @return the update state.
     * @throws PropertyNotSupported when requested information is not available on the current architecture.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    public int getFOTAUpdateState() throws PropertyNotSupported {
        try {
            return mService.getFOTAUpdateState();
        } catch (RemoteException e) {
            return 0;
        }
    }

    /**
     * Checks if navigation is present and active on the HU.
     *
     * @return true if navigation is present and active (not disabled).
     * @throws PropertyNotSupported when requested information is not available on the current architecture.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    public boolean isNavPresent() throws PropertyNotSupported {
        try {
            return mService.isNavPresent();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Plays the requested system tone.
     *
     * @param tone to play.
     * @return true for success otherwise false.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    @Override
    public boolean playTone(int tone) throws PropertyNotSupported {
        try {
            return mService.playTone(tone);
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Registers the callback for FOTA update state.
     *
     * @param callBack for state change.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    @Override
    public boolean registerFOTAStateChange(FcaFOTAStateChange callBack) throws PropertyNotSupported {
        boolean ret = true;

        if (callBack == null) {
            return false;
        }

        try {
            if (mFcaFOTACallbackList.isEmpty()) {
                ret = mService.registerFOTAStateChange(mIFcaFOTACallback);
            }
        } catch (RemoteException e) {
            return false;
        }

        ret = ret && mFcaFOTACallbackList.add(callBack);

        return ret;
    }

    /**
     * Unregisters the callback for FOTA update state.
     *
     * @param callBack for state change.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
     */
    @Override
    public boolean unregisterFOTAStateChange(FcaFOTAStateChange callBack) throws PropertyNotSupported {
        if (callBack == null) {
            return false;
        }

        boolean ret = mFcaFOTACallbackList.remove(callBack);
        boolean empty = mFcaFOTACallbackList.isEmpty();

        // Unregister this callback if list is now empty

        try {
            if (ret && empty) {
                ret = mService.unregisterFOTAStateChange(mIFcaFOTACallback);
            }
        } catch (RemoteException e) {
            return false;
        }

        return ret;
    }

}
