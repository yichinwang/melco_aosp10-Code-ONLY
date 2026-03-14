/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.MEDIA_HUB_INFORMATION_PROVIDER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.MediaHubInformationProviderEnum.CREATE_EXPECTED_PORT_GROUP_LIST;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.MediaHubInformationProviderEnum.FIND_PORT_INFO_IN_LIST_BY_DEVICE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.MediaHubInformationProviderEnum.GET_ERROR_CODE1;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.MediaHubInformationProviderEnum.GET_MEDIA_HUB_GROUP_INFORMATION_LIST;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.MediaHubInformationProviderEnum.GET_MEDIA_HUB_INFORMATION;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_BUSNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_CLASS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_DEVNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDPRODUCT;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDVENDOR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_LOC;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_SYSFS_ENT;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult.DEFAULT_VID_AND_PID;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdClient;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.service.IVehicleInfoProvider;
import com.mitsubishielectric.ahu.efw.cms.service.VehicleLine;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.GroupMode;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.Location;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult.ErrorCode;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubPortGroupInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubPortInformation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MediaHubInformationProvider {

    private static final int DESCRIPTOR_NUM_MBR = 2;
    private static final int DESCRIPTOR_NUM_REM = 7;

    private static final LogdogCMS mLog = new LogdogCMSImpl(MEDIA_HUB_INFORMATION_PROVIDER);

    private final MediaHubDescriptorProvider mMHDescriptorProvider;

    private final ICmsContext mContext;

    public MediaHubInformationProvider(
            @NonNull MediaHubDescriptorProvider mhDescriptorProvider,
            @NonNull ICmsContext context) {
        mMHDescriptorProvider = mhDescriptorProvider;
        mContext = context;
    }

    @NonNull
    public synchronized MediaHubInfoResult getMediaHubInformation() {
        mLog.m(GET_MEDIA_HUB_INFORMATION);

        List<InternalMHDescriptor> descriptorList =
                mMHDescriptorProvider.getMediaHubDescriptors().stream()
                        .filter(d -> VehicleLine.DEFAULT != d.getVehicleLine())
                        .filter(d -> d.getPid() > 0 && d.getVid() > 0)
                        .collect(Collectors.toList());

        List<InternalMHDescriptor> fullDescriptorList =
                mMHDescriptorProvider.getAllMediaHubDescriptors().stream()
                        .filter(d -> VehicleLine.DEFAULT != d.getVehicleLine())
                        .collect(Collectors.toList());

        if (descriptorList.isEmpty()) {
            VehicleLine vehicleLine =
                    mContext.getMelcoService(IVehicleInfoProvider.class).getVehicleLine();
            descriptorList =
                    fullDescriptorList.stream()
                            .filter(d -> d.getVehicleLine() == vehicleLine)
                            .filter(d -> d.getPid() > 0 && d.getVid() > 0)
                            .collect(Collectors.toList());
        }

        List<DeviceInformation> devices =
                mContext.getLocalService(IDeviceInfoManager.class).getDevices();
        List<DeviceInformation> mhdDevices = UsbUtils.findMediaHubs(fullDescriptorList, devices);

        List<MediaHubPortGroupInformation> groupList =
                getMediaHubGroupInformationList(mhdDevices, descriptorList);

        InternalMHDescriptor descriptor = descriptorList.stream().findFirst().orElse(null);
        int expVendorId = descriptor != null ? descriptor.getVid() : DEFAULT_VID_AND_PID;
        int expProductId = descriptor != null ? descriptor.getPid() : DEFAULT_VID_AND_PID;

        DeviceInformation info = mhdDevices.stream().findFirst().orElse(null);
        int actVendorId = DEFAULT_VID_AND_PID;
        int actProductId = DEFAULT_VID_AND_PID;
        if (info != null) {
            String idvendor = info.getExtraData(USB_IDVENDOR);
            if (idvendor != null) {
                actVendorId = Integer.parseInt(idvendor);
            }
            String idproduct = info.getExtraData(USB_IDPRODUCT);
            if (idproduct != null) {
                actProductId = Integer.parseInt(idproduct);
            }
        }

        boolean portDescriptorsExisted = updateActualPorts(groupList);
        ErrorCode errorCode = getErrorCode(mhdDevices, descriptorList, portDescriptorsExisted);

        return new MediaHubInfoResult(
                actVendorId, actProductId, expVendorId, expProductId, groupList, errorCode);
    }

    @NonNull
    private String getDevPath() {
        String result = "";
        DeviceInformation di =
                mContext.getLocalService(IDeviceInfoManager.class).getDevices().stream()
                        .filter(d -> getExtraData(d, USB_SYSFS_ENT, "").matches("\\d+-1$"))
                        .filter(d -> "9".equals(d.getExtraData(USB_CLASS)))
                        .findAny()
                        .orElse(null);
        if (di != null) {
            String bus = getDevFsStyleStr(getExtraData(di, USB_BUSNUM, ""));
            String dev = getDevFsStyleStr(getExtraData(di, USB_DEVNUM, ""));
            result = "/" + "dev/bus/usb/" + bus + "/" + dev;
        }
        return result;
    }

    @NonNull
    private static String getDevFsStyleStr(@NonNull String str) {
        StringBuilder result = new StringBuilder(str);
        while (result.length() < 3) {
            result.insert(0, "0");
        }
        return result.toString();
    }

    private boolean updateActualPorts(@NonNull List<MediaHubPortGroupInformation> groupList) {
        boolean result = false;
        String devFsPath = getDevPath();
        mLog.i(GET_MEDIA_HUB_INFORMATION, devFsPath);
        if (!devFsPath.isEmpty()) {
            byte[] response =
                    mContext.getLocalService(ICmsdClient.class).getMhDescriptor(devFsPath);

            byte[] descriptor = new byte[0];
            if (response.length >= 1) {
                int errorCode = response[0];
                if (errorCode > 0) {
                    descriptor = Arrays.copyOfRange(response, 1, response.length);
                }
                StringBuilder msg = new StringBuilder("e:" + errorCode);
                msg.append(" len:").append(descriptor.length).append(" descr:");
                for (byte b : descriptor) {
                    msg.append(" ").append(String.format("0x%X", b));
                }
                mLog.i(GET_MEDIA_HUB_INFORMATION, msg);
            }

            for (int port : getActivePort(descriptor)) {
                MediaHubPortInformation portInfo = findPortInfoByNum(groupList, port);
                if (portInfo == null) {
                    portInfo = createUnexpectedPort(groupList, port);
                }
                portInfo.setActual(true);
            }

            if (descriptor.length != 0) {
                result = true;
            }
        }

        return result;
    }

    @NonNull
    private List<Integer> getActivePort(@NonNull byte[] descriptor) {
        List<Integer> active = new ArrayList<>();

        if (descriptor.length > DESCRIPTOR_NUM_REM) {
            int removable = descriptor[DESCRIPTOR_NUM_REM] >> 1; // 0 is reserved
            int ports = Math.max(0, descriptor[DESCRIPTOR_NUM_MBR]);
            for (int i = 0; i < ports; ++i) {
                if ((removable & 0x01) == 0) {
                    active.add(i + 1);
                }
                removable = removable >> 1;
            }
        }
        return active;
    }

    @NonNull
    private static List<MediaHubPortGroupInformation> getMediaHubGroupInformationList(
            @NonNull List<DeviceInformation> devices,
            @NonNull List<InternalMHDescriptor> descriptors) {
        mLog.m(GET_MEDIA_HUB_GROUP_INFORMATION_LIST);
        List<MediaHubPortGroupInformation> result = createExpectedPortGroupList(descriptors);
        updateListAccordingToConnectedDevice(result, devices);
        return result;
    }

    @Nullable
    private static MediaHubPortInformation findPortInfoInListByDevice(
            @NonNull List<MediaHubPortGroupInformation> portGroupList,
            @NonNull DeviceInformation device) {
        String hubportnum = device.getExtraData(USB_HUBPORTNUM);
        if (hubportnum == null) {
            mLog.w(FIND_PORT_INFO_IN_LIST_BY_DEVICE, "Device port number is null!");
            return null;
        }

        int devPort = Integer.parseInt(hubportnum);
        String devLocation = device.getExtraData(USB_LOC);

        return portGroupList.stream()
                .flatMap(info -> info.getPorts().stream())
                .filter(p -> p.getPortNumber() == devPort)
                .filter(p -> p.getLocation().toString().equals(devLocation))
                .findFirst()
                .orElse(null);
    }

    @NonNull
    private static List<MediaHubPortGroupInformation> createExpectedPortGroupList(
            @NonNull List<InternalMHDescriptor> descriptors) {
        Map<Integer, MediaHubPortGroupInformation> groupToInfo = new ArrayMap<>();

        for (InternalMHDescriptor descriptor : descriptors) {
            int group = descriptor.getDescriptor().getUsb().getGroupId();

            MediaHubPortInformation portInformation =
                    new MediaHubPortInformation(
                            descriptor.getDescriptor().getPort(),
                            true,
                            false,
                            descriptor.getDescriptor().getLocation());

            groupToInfo
                    .computeIfAbsent(group, (key) -> new MediaHubPortGroupInformation(group))
                    .addPort(portInformation);
        }
        mLog.i(CREATE_EXPECTED_PORT_GROUP_LIST, groupToInfo.values().size());
        return new ArrayList<>(groupToInfo.values());
    }

    private static void updateListAccordingToConnectedDevice(
            @NonNull List<MediaHubPortGroupInformation> expGroupList,
            @NonNull List<DeviceInformation> devices) {
        for (DeviceInformation device : devices) {
            MediaHubPortInformation portInformation =
                    findPortInfoInListByDevice(expGroupList, device);
            if (portInformation == null) {
                String hubportnum = device.getExtraData(USB_HUBPORTNUM);
                if (hubportnum == null) {
                    mLog.w(FIND_PORT_INFO_IN_LIST_BY_DEVICE, "Device port number is null!");
                    continue;
                }
                int group = MediaHubDescriptor.Usb.UNKNOWN.getGroupId();
                int devPort = Integer.parseInt(hubportnum);
                String devLocation = device.getExtraData(USB_LOC);

                MediaHubPortInformation devPortInformation =
                        new MediaHubPortInformation(
                                devPort, false, false, Location.valueOf(devLocation));

                MediaHubPortGroupInformation portGroupInformation =
                        expGroupList.stream()
                                .filter(d -> d.getGroupNumber() == group)
                                .findFirst()
                                .orElse(null);

                if (portGroupInformation != null) {
                    portGroupInformation.addPort(devPortInformation);
                } else {
                    MediaHubPortGroupInformation info = new MediaHubPortGroupInformation(group);
                    info.addPort(devPortInformation);
                    expGroupList.add(info);
                }
            }
        }
    }

    @NonNull
    private static ErrorCode getErrorCode(
            @NonNull List<DeviceInformation> deviceList,
            @NonNull List<InternalMHDescriptor> descriptorList,
            boolean portDescriptorsExisted) {
        mLog.m(GET_ERROR_CODE1);
        ErrorCode result;
        if (descriptorList.isEmpty()) {
            result = ErrorCode.IS_NOT_LOADED;
        } else if (deviceList.isEmpty() || !portDescriptorsExisted) {
            result = ErrorCode.IS_NOT_DETECTED;
        } else {
            result = ErrorCode.OK;
        }
        return result;
    }

    @Nullable
    private static MediaHubPortInformation findPortInfoByNum(
            @NonNull List<MediaHubPortGroupInformation> groups, int portNum) {
        MediaHubPortInformation result = null;
        found:
        for (MediaHubPortGroupInformation groupInfo : groups) {
            for (MediaHubPortInformation portInfo : groupInfo.getPorts()) {
                if (portInfo.getPortNumber() == portNum) {
                    result = portInfo;
                    break found;
                }
            }
        }
        return result;
    }

    @NonNull
    private static MediaHubPortInformation createUnexpectedPort(
            @NonNull List<MediaHubPortGroupInformation> groupList, int port) {
        MediaHubPortInformation portInfo;
        portInfo = new MediaHubPortInformation(port, false, false, Location.UNKNOWN);
        groupList.stream()
                .filter(g -> g.getGroupNumber() == GroupMode.UNKNOWN.getGroupMode())
                .findAny()
                .orElse(new MediaHubPortGroupInformation(GroupMode.UNKNOWN.getGroupMode()))
                .addPort(portInfo);
        return portInfo;
    }

    @NonNull
    private static String getExtraData(
            @NonNull DeviceInformation d, @NonNull String key, @NonNull String def) {
        String result = d.getExtraData(key);
        if (result == null) {
            result = def;
        }
        return result;
    }
}
