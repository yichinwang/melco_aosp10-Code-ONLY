/**
 * @file        RadioStationListSortCommon.java
 * @brief       This class is for sorting the radio station list
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarath C G
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.stub;

import android.annotation.SuppressLint;
import android.icu.text.Transliterator;
import android.util.Log;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioMetadata;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;


/**
 * @brief RadioStationListSortCommon class is for sorting the common lists.
 */
@SuppressLint("NewApi")
public final class RadioStationListSortCommon {
    private static final Transliterator TRANSLITERATOR = Transliterator.getInstance("Latin-ASCII");

    private static final int SERVICELINK_FILTER_STATUS_UNKOWN = RadioConstants.DEFAULT_INT;
    private static final int SERVICELINK_FILTER_STATUS_HIDE = RadioConstants.DEFAULT_VALUE;
    private static final int SERVICELINK_FILTER_STATUS_SHOW = RadioConstants.DEFAULT_ONE;

    /**
     * @brief ServiceNameSort Class
     */
    public static final class ServiceNameSort {

        /**
         * ProgramInfo
         */
        private RadioManager.ProgramInfo mInfo;

        /**
         * Normalized name
         */
        private String mNormalizedName;

        /**
         * @brief Constructor.
         * @param info : ProgramInfo.
         */
        public ServiceNameSort(@NonNull RadioManager.ProgramInfo info) {
            TraceLog.entryLog();
            mInfo = info;
            // Trim top space
            String trimText = info.getServiceName().trim();
            // Normalize strings
            String normalizeText = TRANSLITERATOR.transliterate(trimText);
            // Convert uppercase letters to lowercase
            mNormalizedName = normalizeText.toLowerCase(Locale.ROOT);
            TraceLog.exitLog();
        }

        /**
         * @brief method to get program info.
         * @return RadioManager.ProgramInfo : alternative stations for the current broadcasting station.
         */
        public RadioManager.ProgramInfo getInfo() {
            return this.mInfo;
        }

        /**
         * @brief method to get normalized name.
         * @return string : normalized name.
         */
        public String getNormalizedName() {
            return this.mNormalizedName;
        }
    }

    /**
     * @brief ComponentLabelSort Class
     */
    public static final class ComponentLabelSort {

        /**
         * ProgramInfo
         */
        private RadioManager.ProgramInfo mInfo;

        /**
         * mComponent Label
         */
        private String mComponentLabel;

        /**
         * Normalized name
         */
        private String mNormalizedName;

        /**
         * @brief Constructor
         * @param info : ProgramInfo
         */
        public ComponentLabelSort(@NonNull RadioManager.ProgramInfo info) {
            TraceLog.entryLog();
            mInfo = info;
            RadioMetadata metaData = info.getMetadata();
            if (metaData != null) {
                mComponentLabel = metaData.getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME);
                if (mComponentLabel == null) {
                    mComponentLabel = RadioConstants.EMPTY_STRING;
                }
            } else {
                mComponentLabel = RadioConstants.EMPTY_STRING;
            }
            if (mComponentLabel.length() != RadioConstants.DEFAULT_VALUE) {
                // Trim top space
                String trimText = mComponentLabel.trim();
                // Normalize strings
                String normalizeText = TRANSLITERATOR.transliterate(trimText);
                // Convert uppercase letters to lowercase
                mNormalizedName = normalizeText.toLowerCase(Locale.ROOT);
            } else {
                mNormalizedName = RadioConstants.EMPTY_STRING;
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to get alternative stations for the current broadcasting station.
         * @return RadioManager.ProgramInfo : alternative stations for the current broadcasting station.
         */
        public RadioManager.ProgramInfo getInfo() {
            return this.mInfo;
        }

        /**
         * @brief Method to get component label.
         * @return string : component label.
         */
        public String getComponentLabel() {
            return this.mComponentLabel;
        }

        /**
         * @brief Method to get normalized name.
         * @return string : normalized name.
         */
        public String getNormalizedName() {
            return this.mNormalizedName;
        }
    }

    /**
     * @brief This class is for Frequency comparison.
     */
    public static final class CompFrequency implements Comparator<RadioManager.ProgramInfo> {

        /**
         * @brief Method to compare frequency.
         * @return int : compared result.
         */
        public int compare(RadioManager.ProgramInfo cDest, RadioManager.ProgramInfo cSrc) {
            return Integer.compare(cDest.getFrequency(), cSrc.getFrequency());
        }
    }

    /**
     * @brief This class is for Signal Strength comparison.
     */
    public static final class CompSignalStrength implements Comparator<RadioManager.ProgramInfo> {

        /**
         * @brief Method to compare signal strength.
         * @param cDest : program info destination.
         * @param cSrc : program info source.
         * @return int : compared result.
         */
        public int compare(RadioManager.ProgramInfo cDest, RadioManager.ProgramInfo cSrc) {
            return Integer.compare(cSrc.getSignalStrength(), cDest.getSignalStrength());
        }
    }

    /**
     * @brief This class is for Service name comparison
     */
    public static final class CompServiceName implements Comparator<ServiceNameSort> {

        /**
         * @brief Method to compare service name.
         * @param cDest : service name sort destination.
         * @param cSrc : service name sort source.
         * @return int : compared result.
         */
        public int compare(ServiceNameSort cDest, ServiceNameSort cSrc) {
            TraceLog.entryLog();
            RadioManager.ProgramInfo infoDest = cDest.getInfo();
            RadioManager.ProgramInfo infoSrc = cSrc.getInfo();
            int result;
            if (infoDest.getServiceName().length() != RadioConstants.DEFAULT_VALUE) {
                if (infoSrc.getServiceName().length() != RadioConstants.DEFAULT_VALUE) {
                    // Compare with normalized strings, and if they are the same,
                    // compare the strings before normalization
                    result = cDest.getNormalizedName().compareTo(cSrc.getNormalizedName());
                    if (result == RadioConstants.DEFAULT_VALUE) {
                        result = infoDest.getServiceName().compareTo(infoSrc.getServiceName());
                        if (result == RadioConstants.DEFAULT_VALUE) {
                            // If there is no name, give priority to frequency
                            result = Integer.compare(infoDest.getFrequency(), infoSrc.getFrequency());
                        }
                    }
                } else {
                    // Named stations will be given priority
                    result = RadioConstants.DEFAULT_INT;
                }
            } else {
                // Named stations will be given priority
                if (infoSrc.getServiceName().length() != RadioConstants.DEFAULT_VALUE) {
                    result = RadioConstants.DEFAULT_ONE;
                } else {
                    // If there is no name, give priority to frequency
                    result = Integer.compare(infoDest.getFrequency(), infoSrc.getFrequency());
                }
            }
            TraceLog.log(Log.INFO, RadioConstants.TAG, "CompServiceName result: " + result);
            TraceLog.exitLog();
            return result;
        }
    }

    /**
     * @brief This class is for Component Label comparison.
     */
    public static final class CompComponentLabel implements Comparator<ComponentLabelSort> {

        /**
         * @brief Method to compare component label.
         * @param cDest : component label sort destination.
         * @param cSrc : component label sort source.
         * @return int : compared result.
         */
        public int compare(ComponentLabelSort cDest, ComponentLabelSort cSrc) {
            TraceLog.entryLog();
            RadioManager.ProgramInfo infoDest = cDest.getInfo();
            RadioManager.ProgramInfo infoSrc = cSrc.getInfo();
            int result;
            if (cDest.getComponentLabel().length() != RadioConstants.DEFAULT_VALUE) {
                if (cSrc.getComponentLabel().length() != RadioConstants.DEFAULT_VALUE) {
                    // Compare with normalized strings, and if they are the same,
                    // compare the strings before normalization
                    result = cDest.getNormalizedName().compareTo(cSrc.getNormalizedName());
                    if (result == RadioConstants.DEFAULT_VALUE) {
                        result = cDest.getComponentLabel().compareTo(cSrc.getComponentLabel());
                        if (result == RadioConstants.DEFAULT_VALUE) {
                            // If there is no name, give priority to SCIds
                            if (infoDest.getSCIdS() < infoSrc.getSCIdS()) {
                                result = RadioConstants.DEFAULT_INT;
                            } else if (infoDest.getSCIdS() > infoSrc.getSCIdS()) {
                                result = RadioConstants.DEFAULT_ONE;
                            } else {
                                // If there is no name, give priority to frequency
                                result = Integer.compare(infoDest.getFrequency(), infoSrc.getFrequency());
                            }
                        }
                    }
                } else {
                    // Named stations will be given priority
                    result = RadioConstants.DEFAULT_INT;
                }
            } else {
                // Named stations will be given priority
                if (cSrc.getComponentLabel().length() != RadioConstants.DEFAULT_VALUE) {
                    result = RadioConstants.DEFAULT_ONE;
                } else {
                    // If there is no name, give priority to SCIds
                    if (infoDest.getSCIdS() < infoSrc.getSCIdS()) {
                        result = RadioConstants.DEFAULT_INT;
                    } else if (infoDest.getSCIdS() > infoSrc.getSCIdS()) {
                        result = RadioConstants.DEFAULT_ONE;
                    } else {
                        // If there is no name, give priority to frequency
                        result = Integer.compare(infoDest.getFrequency(), infoSrc.getFrequency());
                    }
                }
            }
            TraceLog.log(Log.INFO, RadioConstants.TAG, "CompComponentLabel result: " + result);
            TraceLog.exitLog();
            return result;
        }
    }

    /**
     * @brief Filter to displayable number using signal strength.
     * @param list     : StationList.
     * @param maxSize  : maxSize.
     * @return ArrayList : Filtered List.
     */
    public static @NonNull List<RadioManager.ProgramInfo> createFilteredSignalStrengthList(
            @NonNull List<RadioManager.ProgramInfo> list, int maxSize) {
        TraceLog.entryLog();
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        ArrayList<RadioManager.ProgramInfo> resultList;
        ArrayList<RadioManager.ProgramInfo> newList = new ArrayList<>(list);
        logUtility.info(RadioServiceLogIds.RADIO_SORT_COMMON_SIGNAL_STRENGTH_SORT_LIST_SIZE, newList.size());
        if (newList.size() < maxSize) {
            resultList = newList;
        } else {
            // Sort by SignalStrength
            Collections.sort(newList, new CompSignalStrength());

            // Add up to the maximum number to the list
            ArrayList<RadioManager.ProgramInfo> filteredList = new ArrayList<>();
            for (int i = RadioConstants.DEFAULT_VALUE; i < maxSize; i++) {
                filteredList.add(newList.get(i));
            }
            resultList = filteredList;
        }
        TraceLog.exitLog();
        logUtility.info(RadioServiceLogIds
                .RADIO_SORT_COMMON_SIGNAL_STRENGTH_SORT_RESULT_LIST_SIZE, resultList.size());
        return resultList;
    }

    /**
     * @brief Method to Combine PrimaryComponentService and SecondaryComponentService.
     * @param primaryList   : PrimaryComponentService List.
     * @param secondaryList : SecondaryComponentService List.
     * @return ArrayList : CombineList.
     */
    public static @NonNull List<RadioManager.ProgramInfo> combinePrimaryAndSecondary(
            @NonNull List<ServiceNameSort> primaryList, @NonNull List<ComponentLabelSort> secondaryList) {
        TraceLog.entryLog();
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        logUtility.info(RadioServiceLogIds.RADIO_SORT_COMMON_PRIMARY_SEC_AFTER_SORT,
                new Integer[]{primaryList.size(), secondaryList.size()});
        // Combine Secondary after Primary
        ArrayList<RadioManager.ProgramInfo> newList = new ArrayList<>();
        if (!primaryList.isEmpty()) {
            for (ServiceNameSort sortPrimary : primaryList) {

                RadioManager.ProgramInfo infoPrimary = sortPrimary.getInfo();
                newList.add(infoPrimary);

                if (infoPrimary.getDabSCIdSType() == RadioStandard.DAB_SCIDS_TYPE_PRIMARYWITHSECONDARY) {

                    for (ComponentLabelSort sortSecondary : secondaryList) {

                        RadioManager.ProgramInfo infoSecondary = sortSecondary.getInfo();
                        if ((infoPrimary.getBroadcastId() == infoSecondary.getBroadcastId())
                                && (infoPrimary.getFrequency() == infoSecondary.getFrequency())) {
                            newList.add(infoSecondary);
                        }
                    }
                }
            }
        } else {
            logUtility.info(RadioServiceLogIds.RADIO_SORT_COMMON_PRIMARY_EMPTY);
            for (ComponentLabelSort sortSecondary : secondaryList) {
                RadioManager.ProgramInfo infoSecondary = sortSecondary.getInfo();
                newList.add(infoSecondary);
            }
        }
        TraceLog.exitLog();
        return newList;
    }

    /**
     * @brief Method to same station filtering.
     * @param list : StationList.
     * @return ArrayList : Filtered List.
     */
    public static @NonNull List<RadioManager.ProgramInfo> createFilteredServiceLinkList(
            @NonNull List<RadioManager.ProgramInfo> list) {
        TraceLog.entryLog();
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        logUtility.info(RadioServiceLogIds.RADIO_SORT_COMMON_CREATE_FILTERED_ENTRY, list.size());
        ArrayList<RadioManager.ProgramInfo> newList = new ArrayList<>();
        int[] aryLinkFilerStatus = new int[list.size()];
        Arrays.fill(aryLinkFilerStatus, SERVICELINK_FILTER_STATUS_UNKOWN);
        for (int i = RadioConstants.DEFAULT_VALUE; i < list.size(); i++) {

            if (aryLinkFilerStatus[i] == SERVICELINK_FILTER_STATUS_UNKOWN) {

                RadioManager.ProgramInfo stationDest = list.get(i);
                int no = i;
                RadioManager.ServiceId idDest = stationDest.getServiceId();
                if ((stationDest.getBand() == RadioStandard.BAND_FM) && (!stationDest.isRds())) {
                    // Case of FM without RDS
                    // NOP

                } else if ((stationDest.getBand() == RadioStandard.BAND_DAB)
                        && (idDest.getLogicalIdType() == ProgramSelector.IDENTIFIER_TYPE_INVALID)) {
                    // Case of Frequency only DAB
                    // NOP

                } else if ((stationDest.getBand() != RadioStandard.BAND_FM)
                        && (stationDest.getBand() != RadioStandard.BAND_DAB)) {
                    // Case of AM
                    // NOP

                } else {
                    // Priority is given to stations with the same identifier with strong signal strength
                    int signalLv = stationDest.getSignalStrength();
                    for (int j = i + RadioConstants.DEFAULT_ONE; j < list.size(); j++) {

                        if (aryLinkFilerStatus[j] == SERVICELINK_FILTER_STATUS_UNKOWN) {
                            RadioManager.ProgramInfo stationSrc = list.get(j);
                            RadioManager.ServiceId idSrc = stationSrc.getServiceId();
                            if ((idDest.getLogicalId() == idSrc.getLogicalId())
                                    && (idDest.getLogicalIdType() == idSrc.getLogicalIdType())) {

                                // For DAB, check if ServiceName is the same
                                // Otherwise only ID is checked
                                boolean flgCheck = true;
                                if ((stationDest.getBand() == RadioStandard.BAND_DAB)
                                        && (!stationDest.getServiceName().equals(stationSrc.getServiceName()))) {
                                    flgCheck = false;
                                }
                                if (flgCheck) {
                                    aryLinkFilerStatus[j] = SERVICELINK_FILTER_STATUS_HIDE;
                                    if (signalLv < stationSrc.getSignalStrength()) {
                                        no = j;
                                        signalLv = stationSrc.getSignalStrength();
                                    }
                                }
                            }
                        }
                    }
                }
                if (no != i) {
                    aryLinkFilerStatus[i] = SERVICELINK_FILTER_STATUS_HIDE;
                }
                aryLinkFilerStatus[no] = SERVICELINK_FILTER_STATUS_SHOW;
                RadioManager.ProgramInfo stationTarget = list.get(no);
                newList.add(stationTarget);
            }
        }
        logUtility.info(RadioServiceLogIds.RADIO_SORT_COMMON_CREATE_FILTERED_NEW_LIST_SIZE, newList.size());
        TraceLog.log(Log.INFO, RadioConstants.TAG,
                "createFilteredServiceLinkList newListSize " + newList.size());
        TraceLog.exitLog();
        return newList;
    }
}
