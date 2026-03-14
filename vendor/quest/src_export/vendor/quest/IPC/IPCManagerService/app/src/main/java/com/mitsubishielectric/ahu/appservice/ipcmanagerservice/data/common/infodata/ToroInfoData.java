package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;

public class ToroInfoData extends DefaultInfoCode {

    /**
     * @brief Default constructor for ToroInfoData
     */
    public ToroInfoData() {
        prepareAllDataForToro();
    }

    /**
     * @brief Method to prepare all data for Toro.
     */
    private void prepareAllDataForToro() {
        super.prepareDirectionIdList();
        super.prepareMediaInfoIdList();
        super.preparePhoneInfoCodeId();
        super.preparePhoneBrowsingInfoCodeId();
    }

    /**
     * @brief Method to Vehicle Model name
     * @return : vehicle model
     */
    @Override
    public String getModelName() {
        return IpcServiceManagerConstants.VehicleModel.TORO;
    }
}
