///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    IpodWireController.java
/// @brief   Ipod iap operation class.
/// @details Ipod iap operation class.
/// @version 1.0
/// @author  xiaoyu-wang
/// @date    2018-07-05
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                        DESCRIPTION
/// 2018-07-05                       xiaoyu-wang                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Iterator;

import android.content.Context;
import android.content.Intent;
import android.hardware.usb.UsbConfiguration;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbManager;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.ModeController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.ProjectionProperties;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapDeviceConfig;
import java.io.File;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.lang.NumberFormatException;

/**
 * Ipod iap operation class.
 */
public class IpodWireController extends WirePhoneController {

    /**
     * Find hidraw point sh command.
     */
    private static final String CHECK_USB_SHELL = "sh /system/etc/devicemirror/check_usb.sh ";

    /**
     * Hidraw point in SystemProperties.
     */
    private static final String DEBUG_IPOD_HIDRAW = "debug.ipod.point.hidraw";

    private static final String DEBUG_IPOD_PCMCARD = "debug.ipod.point.pcm";

    /**
     * Replease point for device.
     */
    private static final String DEBUG_IPOD_POINT = "point";

    /**
     * The head of the Usb Device name.
     */
    private static final String DEV_BUS_USB = "/dev/bus/usb/";

    /**
     * Rear usb point in SystemProperties.
     */
    private static final String SYS_USB_REAR = "debug.ipod.usb.rear";

    /**
     * Front usb point in SystemProperties.
     */
    private static final String SYS_USB_FRONT = "debug.ipod.usb.front";

    /**
     * current disconnecting device.
     */
    private UsbDevice mCurDisconnectingDevice = null;
    public static final String TAG = "IpodWireController";

    /**
     * The device list of the connected iPod.
     */
    private ConcurrentHashMap<String, DeviceMirrorDevice> mDeviceList = new ConcurrentHashMap
            <String, DeviceMirrorDevice>();

    private static final int USB_FRONT_PORT = 3;
    /**
     * Iap Controller For the operation of iap authentication.
     */
    private IapController mIapController;

    private Context mContext = null;

    @Override
    public void init(Context context, LinkController linkController) {
        super.init(context, linkController);
        mContext = context;
        LogUtil.info(TAG, "IpodWireController init");
    }

    @Override
    public int connect(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "connect iPod");
        // Intent intent = new Intent();
        // intent.setClassName("smartprojrction.ts.com.applemusictest",
        //        "smartprojrction.ts.com.applemusictest.MainActivity");
        // mContext.startActivity(intent);

        if (linkDevice == null || linkDevice.getUsbDevice() == null) {
            return 0;
        }
        if (mDeviceList.containsKey(linkDevice.getUsbDevice().getSerialNumber())) {
            LogUtil.info(TAG, "The device is connected");
            return 0;
        }
        String hidraw = configUsbDevice(linkDevice.getUsbDevice());
        if (hidraw == null || hidraw.equals("")) {
            LogUtil.warning(TAG, "configUsbDevice hidraw is null!");
            if (mLinkController != null) {
                linkDevice.setDeviceHandle(-1);
                DeviceMirrorDevice tmpDevice = new DeviceMirrorDevice();
                tmpDevice.copy(linkDevice);
                mDeviceList.put(tmpDevice.getUsbDevice().getSerialNumber(), tmpDevice);
                mLinkController.onIpodConnectFail(linkDevice);
                mLinkController.onIpodDisconnected(linkDevice);
            }
            return super.connect(linkDevice);
        }
        IapDeviceConfig iapDeviceConfig = new IapDeviceConfig();

        if (mLinkController != null) {
            mLinkController.getVehicleDataConfig(iapDeviceConfig);
        }
        String serialNum = "";
        if (linkDevice != null) {
            if (linkDevice.getUsbDevice() != null) {
                serialNum =  linkDevice.getUsbDevice().getSerialNumber();
            } else if (linkDevice.getBluetoothDevice() != null) {
                serialNum =  linkDevice.getBluetoothDevice().getAddress();
                serialNum = serialNum.replace(":", "");
            }
        }
        String portStr = ModeController.getInstance(mContext).confirmUsbPort(linkDevice);
        LogUtil.debug(TAG, "ModeController confirmUsbPort port = " + portStr);
        int port = USB_FRONT_PORT;
        try {
            port = Integer.parseInt(portStr);
        } catch (NumberFormatException ex) {
            ex.printStackTrace();
        }
        int hubPort = -1;
        hubPort = linkDevice.getPortNo();

        LogUtil.info(TAG, "iapDeviceConfig portNum : " + port
            + " hubPort :" + hubPort);
        iapDeviceConfig.setAccessoryName("Uconnect");
        iapDeviceConfig.setDeviceNode(hidraw);
        iapDeviceConfig.setSerialNumber(serialNum);
        iapDeviceConfig.setConnectMode(0);
        iapDeviceConfig.setTransportMode(IpodIapConst.TransportMode.TRANSPORT_MODE_USB);
        iapDeviceConfig.setIapPortNum(port);
        iapDeviceConfig.setHubPortNum(hubPort);
        iapDeviceConfig.setDeviceId(linkDevice.getDeviceId());
        int deviceHandle = mIapController.iap_init(iapDeviceConfig);
        if (deviceHandle < 0) {
            LogUtil.info(TAG,"deviceHandle error:" + deviceHandle);
            if (mLinkController != null) {
                mLinkController.onIpodConnectFail(linkDevice);
            }
            return super.connect(linkDevice);
        }
        linkDevice.setDeviceHandle(deviceHandle);
        //CACDF-15218
        DeviceMirrorDevice device = new DeviceMirrorDevice();
        device.copy(linkDevice);
        LogUtil.info(TAG,"connect devId:" + device.getDeviceId() + " dev:" + device);
        mDeviceList.put(device.getUsbDevice().getSerialNumber(), device);
        if (mLinkController != null) {
            mLinkController.updateDeviceStatus(linkDevice,
                    DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING,null);
        }
        return super.connect(linkDevice);
    }

    private static final int IPOD_USB_CONFIGURATION_ID = 2;

    private String configUsbDevice(UsbDevice device) {
        UsbManager usbManager = (UsbManager) mContext.getSystemService(Context.USB_SERVICE);
        if (device == null || usbManager == null) {
            return "";
        }
        int cfgCount = device.getConfigurationCount();
        UsbConfiguration config = null;
        for (int index = 0; index < cfgCount; index++) {
            config = device.getConfiguration(index);
            // LogUtil.debug(TAG, "index " + index + " config: " + device.getConfiguration(index));
            if (config != null && config.getId() == IPOD_USB_CONFIGURATION_ID) {
                break;
            }
        }
        if (config != null) {
            UsbDeviceConnection connection = usbManager.openDevice(device);
            if (connection != null) {
                connection.setConfiguration(config);
                connection.close();
            } else {
                LogUtil.warning(TAG, "configUsbDevice can't open usb device");
                return "";
            }
        } else {
            LogUtil.warning(TAG, "configUsbDevice can't get usb configuration");
            return "";
        }
        String name = device.getDeviceName();
        String cmd = CHECK_USB_SHELL + name;
        // mIapController.execShellCmd(cmd);
        getHidrawAndPcmCard(name);
        String deviceId = getDeviceId(name);
        LogUtil.info(TAG, "configUsbDevice deviceID:" + deviceId);
        String key = DEBUG_IPOD_HIDRAW.replace(DEBUG_IPOD_POINT, deviceId);
        String hidraw = ProjectionProperties.getInstance().get(key, "");
        LogUtil.info(TAG, "connect iPod name : " + name);
        LogUtil.info(TAG, "connect iPod hidraw : " + hidraw);
        return hidraw;
    }

    /**
     * Get audio card id by usb device name.
     *
     * @param deviceName
     *            usb device name.
     * @return Audio card id
     */
    public int getIpodAudioCardId(String deviceName) {
        LogUtil.info(TAG, "getIpodAudioCardId deviceName :  " + deviceName);
        String deviceId = getDeviceId(deviceName);
        String pcmKey = DEBUG_IPOD_PCMCARD.replace(DEBUG_IPOD_POINT, deviceId);
        String pcmCardId = ProjectionProperties.getInstance().get(pcmKey, "");
        int audioCardId = getPcmCardId(pcmCardId);
        LogUtil.info(TAG, "getIpodAudioCardId audioCardId :  " + audioCardId);
        return audioCardId;
    }

    /**
     * Get audio card id.
     *
     * @param pcmNode
     *            pcm node.
     * @return Audio card id
     */
    private int getPcmCardId(String pcmNode) {
        LogUtil.info(TAG, "getPcmCardId pcm node = " + pcmNode);
        int cardId = 1;
        if (!pcmNode.isEmpty()) {
            String headStr = "dev/snd/pcmC";
            int startIndex = pcmNode.indexOf(headStr);
            String subStr = pcmNode.substring(startIndex + headStr.length());
            int endIndex = subStr.indexOf("D");
            String idStr = subStr.substring(0, endIndex);
            cardId = Integer.parseInt(idStr);
            LogUtil.info(TAG, "getPcmCardId pcm audioCardId  = " + cardId);
        }
        return cardId;
    }

    /**
     * Get device id by usb device name.
     *
     * @param deviceName
     *            usb device name.
     * @return device id
     */
    private String getDeviceId(String deviceName) {
        String deviceId = "";
        try {
            if (deviceName != null) {
                String temp = deviceName.replace(DEV_BUS_USB, "");
                final String busDevSplit = "/";
                String[] list = temp.split(busDevSplit);
                int busNum = Integer.valueOf(list[0]);
                int devNum = Integer.valueOf(list[1]);
                final String usbPoint = "usb";
                final String devPoint = "dev";
                deviceId = usbPoint + busNum + devPoint + devNum;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return deviceId;
    }

    @Override
    public synchronized int disConnect(DeviceMirrorDevice linkDevice, StatusConst.ConnectErrorCode connectErrorCode) {
        if (linkDevice == null || linkDevice.getUsbDevice() == null) {
            return 0;
        }
        if (null != mCurDisconnectingDevice) {
            if (mCurDisconnectingDevice.getSerialNumber()
                .equals(linkDevice.getUsbDevice().getSerialNumber())) {
                LogUtil.info(TAG, "disConnect:current device is disconnecting");
                return 0;
            }
        }
        mCurDisconnectingDevice = linkDevice.getUsbDevice();
        if (!mDeviceList.containsKey(mCurDisconnectingDevice.getSerialNumber())) {
            LogUtil.info(TAG, "The device is not connected!");
            mCurDisconnectingDevice = null;
            return 0;
        }
        String name = linkDevice.getUsbDevice().getDeviceName();
        String deviceId = getDeviceId(name);
        String key = DEBUG_IPOD_HIDRAW.replace(DEBUG_IPOD_POINT, deviceId);
        String hidraw = ProjectionProperties.getInstance().get(key, "");
        int deviceHandle = getDeviceHandle(linkDevice);
        LogUtil.info(TAG, "disConnect iPod name : " + name + "handle:" + deviceHandle);
        LogUtil.info(TAG, "disConnect iPod hidraw : " + hidraw);
        if (deviceHandle != -1) {
            mIapController.iap_deinit(deviceHandle);
        }
        if (mLinkController != null) {
            mLinkController.onIpodDisconnected(linkDevice);
        }
        linkDevice.setDeviceHandle(-1);
        clearDevice(name);
        mDeviceList.remove(linkDevice.getUsbDevice().getSerialNumber());
        LogUtil.info(TAG, "disConnect iPod name : " + name);
        mCurDisconnectingDevice = null;
        return super.disConnect(linkDevice, connectErrorCode);
    }

    private int getDeviceHandle(DeviceMirrorDevice device) {
        int deviceHandle = -1 ;
        if (mDeviceList.containsKey(device.getUsbDevice().getSerialNumber())) {
            deviceHandle = mDeviceList.get(device.getUsbDevice().getSerialNumber())
                .getDeviceHandle();
        }
        return deviceHandle;
    }

    /**
     * Set Iap Controller.
     *
     * @param iapController
     *            Iap Controller
     */
    public void setIapController(IapController iapController) {
        mIapController = iapController;
    }

    /**
     * Get the current Ipod connection device.
     *
     * @return the current Ipod connection device
     */
    // public DeviceMirrorDevice getCurIpodDevice(int deviceId) {
    //     LogUtil.info(TAG, "getCurIpodDevice deviceId : " + deviceId);
    //     return mDeviceList.get(deviceId);
    // }
    public DeviceMirrorDevice getCurIpodDevice(String strSerialNumber) {
        LogUtil.info(TAG, "getCurIpodDevice deviceId: " + strSerialNumber);
        return mDeviceList.get(strSerialNumber);
    }

    /**
     * Clear the device point info by device name.
     *
     * @param deviceName
     *            usb device name
     */
    private void clearDevice(String deviceName) {
        String name = ProjectionProperties.getInstance().get(SYS_USB_REAR, "");
        LogUtil.info(TAG, "clearDevice SYS_USB_REAR name : " + name);
        if (name.equals(deviceName)) {
            ProjectionProperties.getInstance().set(SYS_USB_REAR, "");
        } else {
            ProjectionProperties.getInstance().set(SYS_USB_FRONT, "");
        }
    }

    /**
     * Check the device point is rear or front by device name.
     *
     * @param deviceName
     *            usb device name
     * @return true is front, false is rear.
     */
    public boolean isFrontUsb(String deviceName) {
        String name = ProjectionProperties.getInstance().get(SYS_USB_REAR, "");
        LogUtil.info(TAG, "isFrontUsb SYS_USB_REAR name : " + name);
        if (name.equals(deviceName)) {
            return false;
        }
        return true;
    }

    /**
     * Get the device via iPod's handle.
     *
     * @param devHandle
     *            iPod's handle
     * @return instance of device.
     */
    public DeviceMirrorDevice getCuriPodViaHandle(int devHandle) {
        // HashMap<String, DeviceMirrorDevice>
        DeviceMirrorDevice findDev = null;
        for (DeviceMirrorDevice dev : mDeviceList.values()) {
            if (dev.getDeviceHandle() == devHandle) {
                findDev = dev;
                break;
            }
        }

        return findDev;
    }

    /**
     * Get iPod hidraw and pcm info via device name.
     * this function is replace check_usb.sh.
     *
     * @param deviceName
     *            the device name like /dev/bus/usb/001/010
     * @return boolean. if true it means get info success, if false need driver check device node.
     */
    private boolean getHidrawAndPcmCard(String deviceName) {
        int busNum = 0;
        int devNum = 0;
        int[] temp = getBusNumAndDevNum(deviceName);
        busNum = temp[1];
        devNum = temp[0];
        LogUtil.info(TAG, "bus:" + String.valueOf(busNum)
            + " devnum is:" + String.valueOf(devNum) + "device:" + deviceName);
        String strDevicePath = "/sys/bus/usb/devices/" + String.valueOf(busNum) + "-1/";
        // first open path and get all devnum file content
        File devPath = new File(strDevicePath);
        if (!devPath.exists()) {
            LogUtil.info(TAG, "getHidrawAndPcmCard open " + strDevicePath + " failed");
            return false;
        }
        // get usb device path via device num
        String strUsbDevPath = getPathViaDevnum(devPath, devNum);
        if (null == strUsbDevPath) {
            LogUtil.info(TAG, "getPathViaDevnum failed");
            return false;
        }
        String strCurDevPath = strDevicePath + strUsbDevPath;
        LogUtil.info(TAG, "getHidrawAndPcmCard cur device path is:" + strCurDevPath);
        // this place need set property:debug.ipod.usb.rear Logic

        boolean ret = getHidrawNumberAndPcmNameSubTask(strCurDevPath, busNum, devNum);
        if (!ret) {
            LogUtil.info(TAG, "get hidraw and pcm failed");
            return false;
        }
        LogUtil.info(TAG, "get pcm and hidraw success");
        return true;
    }

    private static final String DEVNUM_FILE_NAME = "devnum";

    private boolean checkTheFirstCharIsNum(String strFileName) {
        boolean ret = false;

        if (strFileName.charAt(0) >= '0' && strFileName.charAt(0) <= '9') {
            ret = true;
        }
        return ret;
    }

    private String getPathViaDevnum(File devPath, int devnum) {
        File[] filelist = devPath.listFiles();
        String path = null;
        if (null == filelist) {
            LogUtil.error(TAG, "getPathViaDevnum failed, the path:" + devPath.getName() + " is empty");
            return path;
        }
        for (File subFile : filelist) {
            if (subFile.isDirectory()) {
                // just check the first char of directory is number
                if (checkTheFirstCharIsNum(subFile.getName())) {
                    // find the number directory
                    LogUtil.info(TAG, "getPathViaDevnum path:" + subFile.getName());
                    File devnumFile = getDevNumFile(subFile);
                    if (null != devnumFile) {
                        if (checkDevNum(devnumFile, devnum)) {
                            // find the path
                            path = subFile.getName();
                            break;
                        }
                    }
                } else {
                    continue;
                }
            } else {
                // just check directory
                LogUtil.info(TAG, "not mediahub getPathViaDevnum path:" + subFile.getName());
                String filename = subFile.getName();
                if (null != filename && filename.equals(DEVNUM_FILE_NAME)) {
                    if (checkDevNum(subFile, devnum)) {
                        // find the path
                        path = "";
                        break;
                    }
                }
                continue;
            }
        }

        return path;
    }

    private File getDevNumFile(File directory) {
        File[] fileList = directory.listFiles();
        if (null == fileList) {
            LogUtil.error(TAG, "getDevNumFile the path is Empty");
            return null;
        }

        for (File subFile : fileList) {
            if (!subFile.isDirectory()) {
                String filename = subFile.getName();
                if (filename.equals(DEVNUM_FILE_NAME)) {
                    return subFile;
                }
            } else {
                // just check file
                continue;
            }
        }

        return null;
    }

    private boolean checkDevNum(File thefile, int devnum) {
        LogUtil.info(TAG, "will checkDevNum:" + String.valueOf(devnum));
        boolean ret = false;
        String strContent = "";
        try (BufferedReader reader = new BufferedReader(new FileReader(thefile))) {
            strContent = reader.readLine();
            if (null == strContent) {
                return false;
            }
            int content = Integer.parseInt(strContent);
            if (devnum == content) {
                ret = true;
            }
        } catch (IOException exc) {
            LogUtil.info(TAG, "checkDevNum read file devnum failed");
            return false;
        } catch (NumberFormatException exc) {
            LogUtil.info(TAG, "checkDevNum trans String to int exception " + strContent);
            return false;
        }
        return ret;
    }

    private static final byte FIND_NONE = 0;
    //                        0001
    private static final byte FIND_HIDRAW = 1;
    //                        0010
    private static final byte FIND_PCMNAME = 2;
    //                        0011
    private static final byte FIND_ALL = 3;

    private boolean getHidrawNumberAndPcmNameSubTask(String strCurDevicePath, int busnum, int devnum) {
        boolean ret = false;
        File fcurDevicePath = new File(strCurDevicePath);
        // check the file is exist
        if (!fcurDevicePath.exists()) {
            LogUtil.error(TAG, strCurDevicePath + " is not exist!");
            return ret;
        }

        File[] filelist = fcurDevicePath.listFiles();
        if (null == filelist) {
            LogUtil.error(TAG, strCurDevicePath + " is a empty path, need driver investigation");
            return ret;
        }

        int findResult = FIND_NONE;
        // make pcmKey and hidrawkey
        String devicename = "usb" + String.valueOf(busnum) + "dev" + String.valueOf(devnum);
        String strHidrawKey = "debug.ipod." + devicename + ".hidraw";
        String strPcmKey = "debug.ipod." + devicename + ".pcm";
        for (File subPath : filelist) {
            if (subPath.isDirectory() && checkTheFirstCharIsNum(subPath.getName())) {
                // the path where have pcm and hidraw like this:
                //  ./3-1.1:2.0/sound/card1/pcmC1D0c
                // 3-1.1:2.2/0003:05AC:12A8.0001/hidraw/hidraw0
                // so we just check the path which first char is number
                String targetPath = strCurDevicePath + "/" + subPath.getName();
                findResult = findHidrawNoAndPcmNameInTargetPath(targetPath, findResult,
                        strHidrawKey, strPcmKey);
                if (FIND_ALL == findResult) {
                    LogUtil.info(TAG, "find hidraw and pcm success");
                    ret = true;
                    break;
                }
            } else {
                continue;
            }
        }

        return ret;
    }

    private static final String PCM_TARGET_PATH = "sound";
    private static final String HIDRAW_TARGET_PATH = "hidraw";

    private int findHidrawNoAndPcmNameInTargetPath(String targetPath, int curResult,
                                                   String strHidrawKey, String strPcmKey) {
        File targetFile = new File(targetPath);
        int findResult = curResult;
        File[] filelist = targetFile.listFiles();
        if (null == filelist) {
            LogUtil.error(TAG, targetPath + " is a empty path");
            return findResult;
        }

        LogUtil.info(TAG, "the path of findHidrawNoAndPcmNameInTargetPath:" + targetPath);
        for (File subFile : filelist) {
            boolean isHidrawFound = ((findResult & FIND_HIDRAW) == FIND_HIDRAW);
            boolean isPcmFound = ((findResult & FIND_PCMNAME) == FIND_PCMNAME);
            if (subFile.isDirectory()) {
                if (checkTheFirstCharIsNum(subFile.getName()) && !isHidrawFound) {
                    // this path may be have hidrawNo
                    String strMakeHidrawPath = targetPath + "/" + subFile.getName()
                            + "/" + HIDRAW_TARGET_PATH;
                    boolean ret = findHidraw(strMakeHidrawPath, strHidrawKey);
                    LogUtil.info(TAG, "check " + strMakeHidrawPath + " have hidraw:" + ret);
                    if (ret) {
                        findResult += FIND_HIDRAW;
                    }
                } else if (subFile.getName().equals(PCM_TARGET_PATH) && !isPcmFound) {
                    // this path may be have pcmcard
                    String strMakePcmPath = targetPath + "/" + subFile.getName();
                    boolean ret = findPcmCardInfo(strMakePcmPath, strPcmKey);
                    if (ret) {
                        findResult += FIND_PCMNAME;
                    }
                } else if (FIND_ALL == findResult) {
                    break;
                }
            } else {
                continue;
            }
        }

        return findResult;
    }

    private static final String HIDRAW_DEVICE_PATH = "/dev/";

    private boolean findHidraw(String hidrawPath, String strHidrawKey) {
        boolean ret = false;
        // check the path is exist
        File hidrawFile = new File(hidrawPath);
        if (!hidrawFile.exists()) {
            LogUtil.error(TAG, hidrawPath + " is not exist");
            return ret;
        }

        File[] filelist = hidrawFile.listFiles();
        if (null == filelist) {
            LogUtil.error(TAG, hidrawPath + " is a empty path");
            return ret;
        }

        // create a regex
        String strRegexFormat = "hidraw(\\d+)";
        Pattern pat = Pattern.compile(strRegexFormat);
        for (File subFile : filelist) {
            Matcher mat = pat.matcher(subFile.getName());
            if (mat.find()) {
                // find the hidraw set property and set ret is true
                ret = true;
                String devName = HIDRAW_DEVICE_PATH + subFile.getName();
                LogUtil.info(TAG, "find hidraw is:" + devName);
                ProjectionProperties.getInstance().set(strHidrawKey, devName);
                break;
            }
        }
        LogUtil.info(TAG, "findHidraw will check path:" + hidrawPath + " ret:" + ret);
        return ret;
    }

    private boolean findPcmCardInfo(String pcmPath, String strPcmKey) {
        boolean ret = false;
        File soundFile = new File(pcmPath);
        if (!soundFile.exists()) {
            LogUtil.error(TAG, "find pcmCardInfo:" + pcmPath + " is not exist");
            return ret;
        }

        File[] filelist = soundFile.listFiles();
        if (null == filelist) {
            LogUtil.error(TAG, "find pcmCardInfo:" + pcmPath + " is a empty path");
            return ret;
        }

        // create strRegex for card(\d)
        String strCardRegexFormat = "card(\\d+)";
        Pattern cardPat = Pattern.compile(strCardRegexFormat);
        for (File subFile : filelist) {
            if (subFile.isDirectory()) {
                Matcher cardMat = cardPat.matcher(subFile.getName());
                if (cardMat.find()) {
                    ret = findPcmCardInfoInCardPath(subFile, strPcmKey);
                    if (ret) {
                        break;
                    }
                }
            }
        }

        LogUtil.info(TAG, "find PcmInfo in:" + pcmPath + " ret:" + ret);
        return ret;
    }

    private static final String PCM_DEVICE_PATH = "/dev/snd/";

    private boolean findPcmCardInfoInCardPath(File cardFile, String strPcmKey) {
        boolean ret = false;
        File[] filelist = cardFile.listFiles();
        if (null == filelist) {
            LogUtil.error(TAG, "find PcmCardinfo " + cardFile.getName() + " is a empty path");
            return ret;
        }

        String strPcmRegexFormat = "pcmC(.+)";
        Pattern pat = Pattern.compile(strPcmRegexFormat);
        for (File subFile : filelist) {
            Matcher mat = pat.matcher(subFile.getName());
            if (mat.find()) {
                LogUtil.info(TAG, "find pcm name:" + subFile.getName());
                // make pcm devicepath
                String strPcmPath = PCM_DEVICE_PATH + subFile.getName();
                ProjectionProperties.getInstance().set(strPcmKey, strPcmPath);
                ret = true;
                break;
            }
        }

        return ret;
    }

    private int[] getBusNumAndDevNum(String deviceName) {
        String[] splitString = deviceName.split("/");
        int length = splitString.length;
        String devNumString = splitString[length - 1];
        String busNumString = splitString[length - 2];
        int[] devNumAndbusNum = {-1, -1};
        try {
            // 0 is devNum
            devNumAndbusNum[0] = Integer.parseInt(devNumString);
            // 1 is busNum
            devNumAndbusNum[1] = Integer.parseInt(busNumString);
        } catch (NumberFormatException exc) {
            LogUtil.info(TAG, "getBusNumAndDevNum trans String to int exception " + devNumString + " " + busNumString);
        }
        return devNumAndbusNum;
    }
}
