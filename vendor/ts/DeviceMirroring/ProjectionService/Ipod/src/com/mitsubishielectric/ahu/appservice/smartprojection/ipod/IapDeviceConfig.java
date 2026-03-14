///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    IapDeviceConfig.java
/// @brief   Iap device configuration parameter class
/// @details
/// @version 1.0
/// @author  wangbaoli
/// @date    2018-30-30
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                 DESCRIPTION
/// 2018-11-30                  wangbaoli                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.ipod;

import java.util.ArrayList;

public class IapDeviceConfig {

    public String mDeviceNode;
    public String mSerialNum;
    public int mTransport;
    public int mConnectMode;
    public int mWirelessCarPlayActive;
    public int mIapPortNum;
    public int mHubPortNum;
    public int mDeviceId;
    public String mBtMacAddress;

    public String mAccessoryName;
    public String mAccessoryModel;
    public String mAccessoryManufacturer;
    public String mAccessorySerialNumber;
    public int mAccessoryPid;
    public int mAccessoryVid;
    public String mAccessoryFwVersion;
    public String mAccessoryHwVersion;

    public int mVehicleEngineType;
    public String mVehicleDisplayName;

    public int mEapInfoNum;
    public ArrayList<EapInfo> mEapInfoList;

    public RouteGuidance mRouteGuidance;

    /**
     * iap stack config.
     */
    public IapDeviceConfig() {
        mEapInfoNum = 0;
        mWirelessCarPlayActive = 0;
        mEapInfoList = null;
        mRouteGuidance = null;
    }

    /**
     * set device node.
     */
    public void setDeviceNode(String deviceNode) {
        mDeviceNode = deviceNode;
    }

    /**
     * get device node.
     */
    public String getDeviceNode() {
        return mDeviceNode;
    }

    /**
     * set device id.
     */
    public void setDeviceId(int id) {
        mDeviceId = id;
    }

    /**
     * get device id.
     */
    public int getDeviceId() {
        return mDeviceId;
    }

    /**
     * set serial number.
     */
    public void setSerialNumber(String serialNumber) {
        mSerialNum = serialNumber;
    }

    /**
     * get serial number.
     */
    public String getSerialNumber() {
        return mSerialNum;
    }

    /**
     * set transport mode.
     */
    public void setTransportMode(int transportMode) {
        mTransport = transportMode;
    }

    /**
     * get transport mode.
     */
    public int getTransportMode() {
        return mTransport;
    }

    /**
     * set connect mode.
     */
    public void setConnectMode(int connectMode) {
        mConnectMode = connectMode;
    }

    /**
     * get connect mode.
     */
    public int getConnectMode() {
        return mConnectMode;
    }

    /**
     * set iap port number.
     */
    public void setIapPortNum(int port) {
        mIapPortNum = port;
    }

    /**
     * set hub port number.
     */
    public void setHubPortNum(int port) {
        mHubPortNum = port;
    }

    /**
     * get wireless carplay active.
     */
    public int getWirelessCarPlayActive() {
        return mWirelessCarPlayActive;
    }

    /**
     * set wireless carplay active.
     */
    public void setWirelessCarPlayActive(int isWirelessCarplayActive) {
        mWirelessCarPlayActive = isWirelessCarplayActive;
    }

    /**
     * get iap port number.
     */
    public int getIapPortNum() {
        return mIapPortNum;
    }

    /**
     * get hub port number.
     */
    public int getHubPortNum() {
        return mHubPortNum;
    }

    /**
     * set bt mac address.
     */
    public void setBtMacAddress(String btAddr) {
        mBtMacAddress = btAddr;
    }

    /**
     * get bt mac address.
     */
    public String getBtMacAddress() {
        return mBtMacAddress;
    }

    /**
     * set accessory name.
     */
    public void setAccessoryName(String name) {
        mAccessoryName = name;
    }

    /**
     * get accessory name.
     */
    public String getAccessoryName() {
        return mAccessoryName;
    }

    /**
     * set accessory model.
     */
    public void setAccessoryModel(String mode) {
        mAccessoryModel = mode;
    }

    /**
     * get accessory Model.
     */
    public String getAccessoryModel() {
        return mAccessoryModel;
    }

    /**
     * set accessory manugacturer.
     */
    public void setAccessoryManufacturer(String mnanufacturer) {
        mAccessoryManufacturer = mnanufacturer;
    }

    /**
     * get accessory manufacturer.
     */
    public String getAccessoryManufacturer() {
        return mAccessoryManufacturer;
    }

    /**
     * set accessory serial number.
     */
    public void setAccessorySerialNumber(String serialNumber) {
        mAccessorySerialNumber = serialNumber;
    }

    /**
     * get accessory serial number.
     */
    public String getAccessorySerialNumber() {
        return mAccessorySerialNumber;
    }

    /**
     * set accessory pid.
     */
    public void setAccessoryPid(int pid) {
        mAccessoryPid = pid;
    }

    /**
     * get accessory pid.
     */
    public int getAccessoryPid() {
        return mAccessoryPid;
    }

    /**
     * set accessory vid.
     */
    public void setAccessotyVid(int vid) {
        mAccessoryVid = vid;
    }

    /**
     * get accessory vid.
     */
    public int getAccessoryVid() {
        return mAccessoryVid;
    }

    /**
     * set accessory Fw version.
     */
    public void setAccessoryFwVersion(String version) {
        mAccessoryFwVersion = version;
    }

    /**
     * get accessory fw version.
     */
    public String getAccessoryFwVersion() {
        return mAccessoryFwVersion;
    }

    /**
     * set accessory HW verson.
     */
    public void setAccessoryHwVersion(String version) {
        mAccessoryHwVersion = version;
    }

    /**
     * get accessory Hw version.
     */
    public String getAccessoryHwVersion() {
        return mAccessoryHwVersion;
    }

    /**
     * set vehicle Engine type.
     */
    public void setVehicleEngineType(int type) {
        mVehicleEngineType = type;
    }

    /**
     * get vehicle engine type.
     */
    public int getVehicleEngineType() {
        return mVehicleEngineType;
    }

    /**
     * set vehicle display name.
     */
    public void setVehicleDisplayName(String name) {
        mVehicleDisplayName = name;
    }

    /**
     * get vehicle disaplay name.
     */
    public String getVehicleDisplayName() {
        return mVehicleDisplayName;
    }

    /**
     * set eap info num.
     */
    public void setEapInfoNum(int number) {
        mEapInfoNum = number;
    }

    /**
     * get eap info num.
     */
    public int getEapInfoNum() {
        return mEapInfoNum;
    }

    /**
     * set eap info list.
     */
    public void setEapInfoList(ArrayList<EapInfo> eapinfoList) {
        mEapInfoList = eapinfoList;
    }

    /**
     * get eap info list.
     */
    public ArrayList<EapInfo> getEapInfoList() {
        return mEapInfoList;
    }

    /**
     * set reoute guidance.
     */
    public void setRouteGuidance(RouteGuidance routeGuidance) {
        mRouteGuidance = routeGuidance;
    }

    /**
     * get route guidance.
     */
    public RouteGuidance getRouteGuidance() {
        return mRouteGuidance;
    }

    public class EapInfo {
        public int mEapId;
        public int mNativeTransportId;
        public int mEapMatchAction;
        public int mIsIap2ForNative;
        public int mSupportCarPlay;
        public String mEapName;

        public EapInfo() {
        }

        /**
         * set eap id.
         */
        public void setEapId(int id) {
            mEapId = id;
        }

        /**
         * get eap id.
         *
         * @return eap id
         */
        public int getEapId() {
            return mEapId;
        }

        /**
         * set NativeTransportId.
         *
         * @param transportId id
         */
        public void setNativeTransportId(int transportId) {
            mNativeTransportId = transportId;
        }

        /**
         * get NativeTransportId.
         *
         * @return NativeTransportId
         */
        public int getNativeTransportId() {
            return mNativeTransportId;
        }

        /**
         * set EapMatchAction.
         */
        public void setEapMatchAction(int action) {
            mEapMatchAction = action;
        }

        /**
         * get EapMatchAction.
         *
         * @return EapMatchAction
         */
        public int getEapMatchAction() {
            return mEapMatchAction;
        }

        /**
         * set IsIap2ForNative.
         */
        public void setIsIap2ForNative(int isIap2ForNative) {
            mIsIap2ForNative = isIap2ForNative;
        }

        /**
         * get IsIap2ForNative.
         *
         * @return IsIap2ForNative
         */
        public int getIsIap2ForNative() {
            return mIsIap2ForNative;
        }

        /**
         * set SupportCarPlay.
         */
        public void setSupportCarPlay(int supportCarPlay) {
            mSupportCarPlay = supportCarPlay;
        }

        /**
         * get SupportCarPlay.
         *
         * @return SupportCarPlay
         */
        public int getSupportCarPlay() {
            return mSupportCarPlay;
        }

        /**
         * set Eap name.
         */
        public void setEapName(String eapName) {
            mEapName = eapName;
        }

        /**
         * get eap name.
         *
         * @return name
         */
        public String getEapName() {
            return mEapName;
        }
    }

    public class RouteGuidance {
        public int mMaxCurrentRoadNameLength;
        public int mMaxDestinationNameLength;
        public int mMaxAfterManeuverRoadNameLength;
        public int mMaxManeuverDescriptionLength;
        public int mMaxGuidanceManeuverCapacity;
        public String mName;

        public RouteGuidance() {
        }

        /**
         * set MaxCurrentRoadNameLength.
         */
        public void setMaxCurrentRoadNameLength(int maxCurrentRoadNameLength) {
            mMaxCurrentRoadNameLength = maxCurrentRoadNameLength;
        }

        /**
         * get MaxCurrentRoadNameLength.
         *
         * @return MaxCurrentRoadNameLength
         */
        public int getMaxCurrentRoadNameLength() {
            return mMaxCurrentRoadNameLength;
        }

        /**
         * set MaxDestinationNameLength.
         */
        public void setMaxDestinationNameLength(int maxDestinationNameLength) {
            mMaxDestinationNameLength = maxDestinationNameLength;
        }

        /**
         * get MaxDestinationNameLength.
         *
         * @return MaxDestinationNameLength
         */
        public int getMaxDestinationNameLength() {
            return mMaxDestinationNameLength;
        }

        /**
         * set MaxAfterManeuverRoadNameLength.
         */
        public void setMaxAfterManeuverRoadNameLength(int maxAfterManeuverRoadNameLength) {
            mMaxAfterManeuverRoadNameLength = maxAfterManeuverRoadNameLength;
        }

        /**
         * get MaxAfterManeuverRoadNameLength.
         *
         * @return MaxAfterManeuverRoadNameLength
         */
        public int getMaxAfterManeuverRoadNameLength() {
            return mMaxAfterManeuverRoadNameLength;
        }

        /**
         * set MaxManeuverDescriptionLength.
         */
        public void setMaxManeuverDescriptionLength(int maxManeuverDescriptionLength) {
            mMaxManeuverDescriptionLength = maxManeuverDescriptionLength;
        }

        /**
         * get MaxManeuverDescriptionLength.
         *
         * @return MaxManeuverDescriptionLength
         */
        public int getMaxManeuverDescriptionLength() {
            return mMaxManeuverDescriptionLength;
        }

        /**
         * set name.
         */
        public void setName(String name) {
            mName = name;
        }

        /**
         * get name.
         *
         * @return name
         */
        public String getName() {
            return mName;
        }
    }
}