///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarPlayStartSessionInfo.java
/// @brief   Iap device configuration parameter class
/// @details
/// @version 1.0
/// @author  linwanyu
/// @date    2021-10-12
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                 DESCRIPTION
/// 2021-10-12                       linwanyu                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.ipod;

import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

public class CarPlayStartSessionInfo {
    public static final int CARPLAY_WIRELESS_WPA3_PERSIONAL_TRANSITION_MODE = 0x03;
    public static final int CARPLAY_WIRELESS_WPA3_PERSIONAL_ONLY            = 0x04;

    private static final String TAG = "CarPlayStartSessionInfo";

    private static final String STRING_NULL = "null";

    private static final int GET_ACCESSORY_IP_ADDR_TIME   = 500;
    private static final int MAX_RETRY_COUNT   = 5;

    public int mIsUsbConnected;
    public int mListenPort;
    public String mPublicKey;
    public String mAccessoryBtAddr;
    public String mWifissid;
    public String mApPasswd;
    public int mChannel;
    public String mCarplayStackVersion;
    public int mSecurityType;
    public String mIpV6Address = null;

    public CarPlayStartSessionInfo() {
        mIsUsbConnected = 0;
        mChannel = 0;
        // CACDF-131339 Set SecurityType to WPA3 Personal Transition Mode.
        mSecurityType = CARPLAY_WIRELESS_WPA3_PERSIONAL_TRANSITION_MODE;
    }

    public void setUsbConnected(int isUsbConnected) {
        mIsUsbConnected = isUsbConnected;
    }

    public int isUsbConnected() {
        return mIsUsbConnected;
    }

    public void setListenPort(int listenPort) {
        mListenPort = listenPort;
    }

    public int getListenPort() {
        return mListenPort;
    }

    public void setPublicKey(String publicKey) {
        mPublicKey = publicKey;
    }

    public String getPublicKey() {
        return mPublicKey;
    }

    public void setAccessoryBtAddr(String accessoryBtAddr) {
        mAccessoryBtAddr = accessoryBtAddr;
    }

    public String getAccessoryBtAddr() {
        return mAccessoryBtAddr;
    }

    public void setWifissid(String wifissid) {
        mWifissid = wifissid;
    }

    public String getWifissid() {
        return mWifissid;
    }

    public void setApPasswd(String apPasswd) {
        mApPasswd = apPasswd;
    }

    public String getApPasswd() {
        return mApPasswd;
    }

    public void setChannel(int channel) {
        mChannel = channel;
    }

    public int getChannel() {
        return mChannel;
    }

    public String getCarplayStackVersion() {
        return mCarplayStackVersion;
    }

    public void setCarplayStackVersion(String version) {
        mCarplayStackVersion = version;
    }

    public void setSecurityType(int securityType) {
        mSecurityType = securityType;
    }

    public int getSecurityType() {
        return mSecurityType;
    }

    /**
     * Get ip address.
     */
    public String getIpAddress() {
        return mIpV6Address;
    }

    /**
     * Get wired / wireless ip address.
     */
    public void getIpV6Address(boolean isUsbConnected, int usbPort) {
        LogUtil.info(TAG, "getIpV6Address start");
        try {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        String usbIp = "%usb" + usbPort;
                        // Currently, the wifi AP os wlan1, it maybe changed varied with different Vehicle.
                        String wifiIp = "%wlan1";
                        String ipAddress;
                        int needTryTime = MAX_RETRY_COUNT;
                        while (needTryTime > 0) {
                            Enumeration<NetworkInterface> interfs = NetworkInterface.getNetworkInterfaces();
                            while (interfs.hasMoreElements()) {
                                NetworkInterface interf = interfs.nextElement();
                                Enumeration<InetAddress> address = interf.getInetAddresses();
                                while (address.hasMoreElements()) {
                                    InetAddress  in = address.nextElement();
                                    if (in instanceof Inet6Address) {
                                        ipAddress = in.getHostAddress();
                                        LogUtil.info(TAG, "getIpV6Address ipv6:" + ipAddress);
                                        if ((-1 != ipAddress.indexOf(usbIp)) && isUsbConnected) {
                                            mIpV6Address = ipAddress.substring(0, ipAddress.indexOf(usbIp));
                                        } else if ((-1 != ipAddress.indexOf(wifiIp)) && !isUsbConnected) {
                                            mIpV6Address = ipAddress.substring(0, ipAddress.indexOf(wifiIp));
                                        } else {
                                            mIpV6Address = STRING_NULL;
                                        }
                                    }
                                }
                            }
                            if (mIpV6Address != STRING_NULL) {
                                needTryTime = 0;
                            } else {
                                --needTryTime;
                                Thread.sleep(GET_ACCESSORY_IP_ADDR_TIME);
                            }
                        }
                    } catch (Exception exception) {
                        LogUtil.info(TAG, "Failed to get IP address", exception);
                    }
                }
            }).start();
        } catch (Exception exception) {
            LogUtil.info(TAG, "getIpV6Address Failed", exception);
        }
        LogUtil.info(TAG, "getIpV6Address end");
    }
}
