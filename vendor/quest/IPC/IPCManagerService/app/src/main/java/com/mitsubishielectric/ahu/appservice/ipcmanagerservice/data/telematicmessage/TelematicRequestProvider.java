/**
 * @file      TelematicRequestProvider.java
 * @brief     This is Base class for the Request data provide for the IPC queue manager
 *            for telematic request data.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.browsing.BrowsingInfoReqDataManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.browsing.TelematicBrowsingRequest;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio.DjD2DtTelematicAudioRequest;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio.DjD2DtTelematicInfoCodeRequest;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio.MetaDataTelematicRequest;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio.MxAudioTelematicRequest;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.DjD2DtTelematicPhoneRequest;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.MxPhoneTelematicRequest;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhoneInfoRequestForCherokee;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhoneMessageRequest;

/**
 * @brief Class to provide the different telematic request object in the form of
 *        Builder reference.
 */
public class TelematicRequestProvider {

    /**
     * @brief Default constructor of the class.
     */
    private TelematicRequestProvider(){}

    /**
     * @brief Builder class to provide the instance of the
     *        request class object.
     */
    public static class Builder {

        /**
         * @brief Default constructor.
         */
        private Builder(){}

        /**
         * @brief Method to provide the Toro telelmatic request object.
         * @return  Builder intance of the builder class.
         */
        public static TelematicMessageRequest.Builder getTelematicBuilder() {
            return TelematicMessageRequest.Builder.newInstance();
        }

        /**
         * @brief Method to provide the Toro telelmatic request object.
         * @return  Builder intance of the builder class.
         */
        public static DuvTelematicMessageRequest.Builder getTurnByTurnTelematicBuilderForDuv() {
            return DuvTelematicMessageRequest.Builder.newInstance();
        }

        /**
         * @brief Method to provide the Request object class for the CherokeeTelematic
         *        request object.
         * @return Builder instance for the CherokeeTelematicRequest builder.
         */
        public static CherokeeTelematicRequest.Builder getCherokeeTelematicBuilder() {
            return CherokeeTelematicRequest.Builder.newInstance();
        }

        /**
         * @brief Method to provide the Request object class for the 500BEVTelematic
         *        request object.
         * @return Builder instance for the 500BevTelematic request builder.
         */
        public static BevTelematicMessageRequest.Builder get500BevTelematicBuilder() {
            return BevTelematicMessageRequest.Builder.newInstance();
        }

        /**
         * @brief Method to provide the Request object class for the Telematic Browsing
         *        request object.
         * @return Builder instance for the Telematic Browsing request builder.
         */
        public static TelematicBrowsingRequest.Builder getBrowsingBuilder(BrowsingInfoReqDataManager manager) {
            return TelematicBrowsingRequest.Builder.newInstance(manager);
        }

        /**
         * @breif Method to get the phone details request builder.
         * @return Request instance.
         */
        public static PhoneMessageRequest.Builder getPhoneDetailsBuilder() {
            return PhoneMessageRequest.Builder.newInstance();
        }

        /**
         * @breif Method to get the phone details request builder.
         * @return Request instance.
         */
        public static TelematicMessageRequest.Builder getDisplayInformationBuilder() {
            return TelematicMessageRequest.Builder.newInstance();
        }

        /**
         * @breif Method to get the phone details request builder.
         * @return Request instance.
         */
        public static PhoneInfoRequestForCherokee.Builder getPhoneInfoBuilderForCherokee() {
            return PhoneInfoRequestForCherokee.Builder.newInstance();
        }

        /**
         * @breif Method to get the phone details request builder for Mx Vehicle type.
         * @return Request instance.
         */
        public static MxAudioTelematicRequest.Builder getMxAudioBuilder() {
            return MxAudioTelematicRequest.Builder.newInstance();
        }

        /**
         * @breif Method to get the phone details request builder for Mx Vehicle type.
         * @return Request instance.
         */
        public static MxPhoneTelematicRequest.Builder getMxPhoneBuilder() {
            return MxPhoneTelematicRequest.Builder.newInstance();
        }

        /**
         * @breif Method to get the cluster button request builder.
         * @return Request instance.
         */
        public static ClusterButtonTelematicRequest.Builder getClusterButtonRequestBuilder() {
            return ClusterButtonTelematicRequest.Builder.newInstance();
        }

        /**
         * @breif Method to get the phone details request builder for Mx Vehicle type.
         * @return Request instance.
         */
        public static MetaDataTelematicRequest.Builder getMetaDataRequestBuilder() {
            return MetaDataTelematicRequest.Builder.newInstance();
        }

        /**
         * @brief Method to provide the Request object class for the DjD2DtTelematicAudioRequest
         *        request object.
         * @return Builder instance for the DjD2DtTelematicAudioRequest builder.
         */
        public static DjD2DtTelematicAudioRequest.Builder getDjDtD2AudioRequestBuilder() {
            return DjD2DtTelematicAudioRequest.Builder.newInstance();
        }

        /**
         * @brief Method to provide the Request object class for the DjD2DtTelematicPhoneRequest
         *        request object.
         * @return Builder instance for the DjD2DtTelematicPhoneRequest builder.
         */
        public static DjD2DtTelematicPhoneRequest.Builder getDjDtD2PhoneRequestBuilder() {
            return DjD2DtTelematicPhoneRequest.Builder.newInstance();
        }

        /**
         * @brief Method to provide the infocode Request object class for the
         *        D2DjDtTelematicInfoCodeRequestvrequest object.
         * @return Builder instance for the DjD2DtTelematicInfoCodeRequest builder.
         */
        public static DjD2DtTelematicInfoCodeRequest.Builder getDjDtD2InfoCodeRequestBuilder() {
            return DjD2DtTelematicInfoCodeRequest.Builder.newInstance();
        }
    }
}
