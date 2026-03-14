/**
 * @file MainStatusChangeNotification.java
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *     generate command related to Main Status change notification.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Vivek V T
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.PropertyValueConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ism.IIsmManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ism.IsmManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *     generate command related to Main Status change Notification.
 */
public class MainStatusChangeNotification extends AbstractCommand {

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private HashMap<Integer, Integer> mPropertyValueMap = PropertyValueConstant.getInstance()
        .getProprtyValue();

    /**
     * Member variable to store instance of IIsmManager.
     */
    private IIsmManager mIsmManager;


    /**
     * instance of Util
     */
    private Util mUtil = new Util();

    /**
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    protected MainStatusChangeNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor
     */
    public MainStatusChangeNotification() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_INTERACTION_STATUS);
        super.setSubCmd(VCpuCommands.SUBCMD_MAIN_STATUS_CHANGE_NOTIFICATION);
        exitLog();
    }


    /**
     * @brief Parameterized constructor
     */
    public MainStatusChangeNotification(int settingId, int settingValue) {

        entryLog();
        mIsmManager = IsmManager.getInstance();
        super.setCmd(VCpuCommands.CMD_INTERACTION_STATUS);
        super.setSubCmd(VCpuCommands.SUBCMD_MAIN_STATUS_CHANGE_NOTIFICATION);
        super.setData(fillData(settingId, settingValue));

        exitLog();
    }

    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte[] : byte array
     * @brief Method to fill the data.
     */
    private byte[] fillData(int settingId, int settingValue) {

        byte[] vehicleSettingData = new byte[VsmServiceConstants
            .MAIN_STATUS_CHANGE_NOTIFICATION_DATA_LENGTH];

        entryLog();
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY:

                ArrayList<SettingsListItem> keyOffOptionsList = SettingDataSource.getInstance()
                    .getKeyOffOptionsSettings();

                for (SettingsListItem listItem : keyOffOptionsList) {
                    if (listItem.getSettingId() == VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY) {
                        int value = getRadioOffDelayValue(listItem.getSettingPossibleValues()[settingValue]);
                        if (null != mIsmManager) {
                            mIsmManager.setswitchOffTimeoutSettingValueChanged(value);
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "ROFFswitchOffTime" + value);
                        }

                        byte delayLow = (byte) (value & 0xFF);
                        byte delayhigh = (byte) (value >> 8);

                        vehicleSettingData = new byte[]{
                            VehicleServiceConstants.MAIN_STATUS_DATA_TYPE_RADIO_OFF_DELAY,
                            delayhigh,
                            delayLow,
                        };
                        break;
                    }
                }

                break;
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY:
                int value = getRadioOffDelayValue(settingValue);

                if (null != mIsmManager) {
                    mIsmManager.setswitchOffTimeoutSettingValueChanged(value);
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "ROFFswitchOffTime" + value);
                }

                byte delayLow = (byte) (value & 0xFF);
                byte delayhigh = (byte) (value >> 8);

                vehicleSettingData = new byte[]{
                    VehicleServiceConstants.MAIN_STATUS_DATA_TYPE_RADIO_OFF_DELAY,
                    delayhigh,
                    delayLow,
                };
                break;

            default:
                break;
        }

        exitLog();
        return vehicleSettingData;
    }

    /**
     * @return int : Radio Off Delay value
     * @brief Method to get Radio Off Delay Value value as per the kind.
     */
    public int getRadioOffDelayValue(int kind) {
        entryLog();
        int value;
        switch (kind) {
            case VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_TWENTY_MIN:
                value = VehicleServiceConstants.RadioOffDelayId.TWENTY_MIN;
                break;
            case VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_SIXTY_MIN:
                value = VehicleServiceConstants.RadioOffDelayId.SIXTY_MIN;
                break;
            case VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_ONE_EIGHTY_MIN:
                value = VehicleServiceConstants.RadioOffDelayId.ONE_EIGHTY_MIN;
                break;
            case VsmServiceInterfaceConstants.RadioOffDelayOptions.RADIO_OFF_DELAY_ZERO_MIN:
                value = VehicleServiceConstants.RadioOffDelayId.ZERO_MIN;
                break;
            case VsmServiceInterfaceConstants.RadioOffDelayOptions.RADIO_OFF_DELAY_FOURTY_FIVE_SEC:
                value = VehicleServiceConstants.RadioOffDelayId.FOURTY_FIVE_SEC;
                break;
            case VsmServiceInterfaceConstants.RadioOffDelayOptions.RADIO_OFF_DELAY_FIVE_MIN:
                value = VehicleServiceConstants.RadioOffDelayId.FIVE_MIN;
                break;
            case VsmServiceInterfaceConstants.RadioOffDelayOptions.RADIO_OFF_DELAY_TEN_MIN:
                value = VehicleServiceConstants.RadioOffDelayId.TEN_MIN;
                break;
            default:
                value = VehicleServiceConstants.RadioOffDelayId.ZERO_MIN;
                break;
        }
        exitLog();
        return value;
    }

}
