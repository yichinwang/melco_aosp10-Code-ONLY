/**
 * @file      RadioObjectConverter.java
 * @brief     This is the class for converting radio framework object to
 *            radio service objects and vice-versa
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioAnnouncement;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioMetadata;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceDabLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.DatabaseManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabComponentInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabServiceInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.TunerUseStatus;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * @brief Class for converting radio framework and radio service objects.
 */
public class RadioObjectConverter {

    /**
     * Constant to keep null log message for program_info.
     */
    private static final String LOG_PROGRAM_INFO_NULL = "programInfo is null";

    /**
     * Member variable for keeping the instance of RadioObjectConverter.
     */
    private static RadioObjectConverter sRadioObjectConverter;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility =
            LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);

    /**
     * @brief  This method is called to get the RadioObjectConverter instance.
     * @return RadioObjectConverter : Returns the RadioObjectConverter instance.
     */
    public static synchronized RadioObjectConverter getInstance() {
        TraceLog.entryLog();
        if (sRadioObjectConverter == null) {
            synchronized (RadioObjectConverter.class) {
                if (sRadioObjectConverter == null) {
                    sRadioObjectConverter = new RadioObjectConverter();
                }
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "RadioObjectConverter instance is not null");
        }
        TraceLog.exitLog();
        return sRadioObjectConverter;
    }

    /**
     * @brief  This method converts ProgramInfo to StationInfo.
     * @param  programInfo : Instance of ProgramInfo.
     * @return StationInfo : Returns instance of StationInfo.
     */
    public StationInfo convertToStationInfo(RadioManager.ProgramInfo programInfo) {
        TraceLog.entryLog();
        StationInfo stationInfo = new StationInfo();
        if (programInfo != null) {
            int bandMode = programInfo.getBand();

            StationIdInfo stationIdInfoForDab = new StationIdInfo();
            if (bandMode == RadioConstants.Band.BAND_DAB) {
                RadioManager.ServiceId primaryServiceId = programInfo.getPrimaryServiceId();
                stationIdInfoForDab.setBand(primaryServiceId.getBand());
                stationIdInfoForDab.setLogicalid(primaryServiceId.getLogicalId());
                stationIdInfoForDab.setLogicalidtype(primaryServiceId.getLogicalIdType());
                stationIdInfoForDab.setPhysicalid(primaryServiceId.getPhysicalId());
                stationIdInfoForDab.setPhysicalidtype(primaryServiceId.getPhysicalIdType());
                stationInfo.setPrimaryId(convertToStationIdInfo(programInfo.getPrimaryServiceId()));
            }
            int stationComponentType = programInfo.getDabSCIdSType();
            String componentShortLabel = programInfo.getMetadata()
                    .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT);
            String componentLabel = programInfo.getMetadata()
                    .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME);

            DabComponentInfo dabComponentInfo = new DabComponentInfo();
            dabComponentInfo.setSCIdSType(stationComponentType);
            dabComponentInfo.setLabel(componentLabel);
            dabComponentInfo.setShortLabel(componentShortLabel);
            dabComponentInfo.setPrimaryId(stationIdInfoForDab);

            int broadcastId = programInfo.getBroadcastId();
            String serviceName = programInfo.getServiceName();
            String serviceShortName = programInfo.getServiceShortName();

            DabServiceInfo dabServiceInfo = new DabServiceInfo();
            dabServiceInfo.setId(broadcastId);
            dabServiceInfo.setLabel(serviceName);
            dabServiceInfo.setShortLabel(serviceShortName);

            RadioMetadata metadata = programInfo.getMetadata();
            int stationLogoId = 0;
            if (metadata != null) {
                stationLogoId = metadata.getBitmapId(RadioMetadata.METADATA_KEY_ICON);
            }


            EnsembleInfo ensembleInfo = new EnsembleInfo();
            ensembleInfo.setName(programInfo.getEnsembleName());
            ensembleInfo.setId(programInfo.getEnsembleId());

            mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_CONVERTER_PTY_CODE,
                    programInfo.getPtyCode());
            PtyInfo ptyInfo = new PtyInfo();
            ptyInfo.setCode(programInfo.getPtyCode());

            String genreName = DatabaseManager.getDatabaseManagerInstance()
                    .getPtyInfo(programInfo.getPtyCode()).getGenre();
            int frequency = programInfo.getFrequency();
            boolean trafficProgram = programInfo.isTrafficProgram();
            boolean trafficAnnouncementActive = programInfo.isTrafficAnnouncementActive();

            stationInfo.setBandMode(bandMode);
            stationInfo.setFrequency(frequency);
            stationInfo.setStationName(serviceName);
            stationInfo.setStationShortName(serviceShortName);
            stationInfo.setGenreName(genreName);
            stationInfo.setTp(trafficProgram);
            stationInfo.setTa(trafficAnnouncementActive);
            stationInfo.setId(convertToStationIdInfo(programInfo.getServiceId()));
            stationInfo.setStationLogoId(stationLogoId);
            stationInfo.setDabLink(programInfo.isDabLink());
            stationInfo.setFmLink(programInfo.isFmLink());
            stationInfo.setDabComponentInfo(dabComponentInfo);
            stationInfo.setDabServiceInfo(dabServiceInfo);
            stationInfo.setEnsembleInfo(ensembleInfo);
            stationInfo.setServiceLink(programInfo.isServiceLink());
            stationInfo.setRds(programInfo.isRds());
            stationInfo.setBroadcastId(broadcastId);
            stationInfo.setPty(ptyInfo);
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, LOG_PROGRAM_INFO_NULL);
        }
        TraceLog.exitLog();
        return stationInfo;
    }

    /**
     * @brief This method is used to get the reception status.
     * @param programInfo : Instance of ProgramInfo.
     * @return int : Returns the reception status.
     */
    public int getReceptionStatus(RadioManager.ProgramInfo programInfo) {
        TraceLog.entryLog();
        int receptionStatus = RadioConstants.Reception.RECEPTION_UNKNOWN;
        if ((programInfo.getServiceName() != null)
                && (!programInfo.getServiceName().isEmpty()) && (!programInfo.isMuted())) {
            receptionStatus = RadioConstants.Reception.RECEPTION_VALID;
        } else if (programInfo.isMuted()) {
            receptionStatus = RadioConstants.Reception.RECEPTION_LOSS_SHORT;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "programInfo");
        }
        return receptionStatus;
    }

    /**
     * @brief  This method converts ProgramInfo to StationInfo.
     * @param  programInfo : Instance of ProgramInfo.
     * @return StationInfo : Returns instance of StationInfo.
     */
    public StationInfoForDiag convertToStationInfoForDiag(RadioManager.ProgramInfo programInfo) {
        TraceLog.entryLog();
        StationInfoForDiag stationInfo = new StationInfoForDiag();
        if (programInfo != null) {
            mLogUtility.info(RadioServiceDabLogIds.NOTIFY_DAB_LINKING, programInfo.isDabLink());
            mLogUtility.info(RadioServiceDabLogIds.NOTIFY_FM_LINKING, programInfo.isFmLink());
            mLogUtility.info(RadioServiceDabLogIds.NOTIFY_SERVICE_LINKING, programInfo.isServiceLink());
            mLogUtility.info(RadioServiceDabLogIds.NOTIFY_GET_SERVICE_LINK_STATUS, programInfo.getServiceLinkStatus());
            int bandMode = programInfo.getBand();

            StationIdInfo stationIdInfoForDab = new StationIdInfo();
            if (bandMode == RadioConstants.Band.BAND_DAB) {
                RadioManager.ServiceId primaryServiceId = programInfo.getPrimaryServiceId();
                stationIdInfoForDab.setBand(primaryServiceId.getBand());
                stationIdInfoForDab.setLogicalid(primaryServiceId.getLogicalId());
                stationIdInfoForDab.setLogicalidtype(primaryServiceId.getLogicalIdType());
                stationIdInfoForDab.setPhysicalid(primaryServiceId.getPhysicalId());
                stationIdInfoForDab.setPhysicalidtype(primaryServiceId.getPhysicalIdType());
                stationInfo.setPrimaryId(convertToStationIdInfo(programInfo.getPrimaryServiceId()));
            }
            int stationComponentType = programInfo.getDabSCIdSType();
            String componentShortLabel = programInfo.getMetadata()
                    .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT);
            String componentLabel = programInfo.getMetadata()
                    .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME);

            DabComponentInfo dabComponentInfo = new DabComponentInfo();
            dabComponentInfo.setSCIdSType(stationComponentType);
            dabComponentInfo.setLabel(componentLabel);
            dabComponentInfo.setShortLabel(componentShortLabel);
            dabComponentInfo.setPrimaryId(stationIdInfoForDab);
            int broadcastId = programInfo.getBroadcastId();
            String serviceName = programInfo.getServiceName();
            String serviceShortName = programInfo.getServiceShortName();
            DabServiceInfo dabServiceInfo = new DabServiceInfo();
            dabServiceInfo.setId(broadcastId);
            dabServiceInfo.setLabel(serviceName);
            dabServiceInfo.setShortLabel(serviceShortName);

            RadioMetadata metadata = programInfo.getMetadata();
            int stationLogoId = RadioConstants.ZERO_VALUE;
            if (metadata != null) {
                stationLogoId = metadata.getBitmapId(RadioMetadata.METADATA_KEY_ICON);
            }
            EnsembleInfo ensembleInfo = new EnsembleInfo();
            ensembleInfo.setName(programInfo.getEnsembleName());
            ensembleInfo.setId(programInfo.getEnsembleId());

            mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_CONVERTER_DIAG_PTY_CODE,
                    programInfo.getPtyCode());
            PtyInfo ptyInfo = new PtyInfo();
            ptyInfo.setCode(programInfo.getPtyCode());

            stationInfo.setBandMode(bandMode);
            stationInfo.setFrequency(programInfo.getFrequency());
            stationInfo.setStationName(serviceName);
            stationInfo.setStationShortName(serviceShortName);
            stationInfo.setGenreName(DatabaseManager.getDatabaseManagerInstance()
                    .getPtyInfo(programInfo.getPtyCode()).getGenre());
            stationInfo.setTp(programInfo.isTrafficProgram());
            stationInfo.setTa(programInfo.isTrafficAnnouncementActive());
            stationInfo.setId(convertToStationIdInfo(programInfo.getServiceId()));
            stationInfo.setStationLogoId(stationLogoId);
            stationInfo.setDabLink(programInfo.isDabLink());
            stationInfo.setFmLink(programInfo.isFmLink());
            stationInfo.setDabComponentInfo(dabComponentInfo);
            stationInfo.setDabServiceInfo(dabServiceInfo);
            stationInfo.setEnsembleInfo(ensembleInfo);
            stationInfo.setServiceLink(programInfo.isServiceLink());
            stationInfo.setRds(programInfo.isRds());
            stationInfo.setBroadcastId(broadcastId);
            stationInfo.setPty(ptyInfo);
            mLogUtility.info(RadioServiceDabLogIds.NOTIFY_TP_STATUS, programInfo.isTrafficProgram());
            mLogUtility.info(RadioServiceDabLogIds.NOTIFY_TA_STATUS, programInfo.isTrafficAnnouncementActive());
            mLogUtility.info(RadioServiceDabLogIds.NOTIFY_GET_STATION_INFO, stationInfo.toString());
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, LOG_PROGRAM_INFO_NULL);
        }
        TraceLog.exitLog();
        return stationInfo;
    }

    /**
     * @brief  This method converts ServiceId to StationIdInfo.
     * @param  serviceId : Instance of ServiceId.
     * @return StationIdInfo : Returns instance of StationIdInfo.
     */
    public StationIdInfo convertToStationIdInfo(RadioManager.ServiceId serviceId) {
        TraceLog.entryLog();
        StationIdInfo stationIdInfo = null;
        if (serviceId != null) {
            stationIdInfo = new StationIdInfo();
            int band = serviceId.getBand();
            long logicalId = serviceId.getLogicalId();
            int logicalIdType = serviceId.getLogicalIdType();
            long physicalId = serviceId.getPhysicalId();
            int physicalIdType = serviceId.getPhysicalIdType();
            stationIdInfo.setBand(band);
            stationIdInfo.setLogicalid(logicalId);
            stationIdInfo.setLogicalidtype(logicalIdType);
            stationIdInfo.setPhysicalid(physicalId);
            stationIdInfo.setPhysicalidtype(physicalIdType);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "band: " + band + " logicalId: " + logicalId
                    + " physicalId: " + physicalId + " logicalIdType: " + logicalIdType
                    + " physicalIdType: " + physicalIdType);
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "serviceId is null");
        }
        TraceLog.exitLog();
        return stationIdInfo;
    }

    /**
     * @brief  This method converts StationIdInfo to ServiceId.
     * @param  stationIdInfo : Instance of station id.
     * @return ServiceId : Returns instance of service id.
     */
    public RadioManager.ServiceId convertToServiceIdInfo(StationIdInfo stationIdInfo) {
        TraceLog.entryLog();
        RadioManager.ServiceId serviceId = null;
        if (stationIdInfo != null) {
            int band = stationIdInfo.getBand();
            long logicalId = stationIdInfo.getLogicalid();
            int logicalIdType = stationIdInfo.getLogicalidtype();
            long physicalId = stationIdInfo.getPhysicalid();
            int physicalIdType = stationIdInfo.getPhysicalidtype();
            serviceId = new RadioManager.ServiceId(
                    band, logicalId, logicalIdType, physicalId, physicalIdType);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "band: " + band + " logicalId: " + logicalId
                    + " physicalId: " + physicalId + " logicalIdType: " + logicalIdType
                    + " physicalIdType: " + physicalIdType);
            TraceLog.exitLog();
        }
        return serviceId;
    }

    /**
     * @brief  This method converts metadata in ProgramInfo to MetaInfo.
     * @param  programInfo :  Instance of ProgramInfo.
     * @return MetaInfo : Instance of MetaInfo.
     */
    public MetaInfo convertToRadioMetaInfo(RadioManager.ProgramInfo programInfo) {
        TraceLog.entryLog();
        MetaInfo metaInfo = null;
        if (programInfo != null) {
            RadioMetadata radioMetadata = programInfo.getMetadata();
            if (radioMetadata != null) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "radioMetadata: " + radioMetadata.toString());
                String title = radioMetadata.getString(RadioMetadata.METADATA_KEY_TITLE);
                String composition = radioMetadata.getString(RadioMetadata.METADATA_KEY_ITEM_COMPOSITION);
                String movement = radioMetadata.getString(RadioMetadata.METADATA_KEY_ITEM_MOVEMENT);
                String artist = radioMetadata.getString(RadioMetadata.METADATA_KEY_ARTIST);
                String composer = radioMetadata.getString(RadioMetadata.METADATA_KEY_ITEM_COMPOSER);
                String conductor = radioMetadata.getString(RadioMetadata.METADATA_KEY_ITEM_CONDUCTOR);
                String band = radioMetadata.getString(RadioMetadata.METADATA_KEY_ITEM_BAND);
                String comment = radioMetadata.getString(RadioMetadata.METADATA_KEY_ITEM_COMMENT);
                String album = radioMetadata.getString(RadioMetadata.METADATA_KEY_ALBUM);
                String stationName = radioMetadata.getString(
                        RadioMetadata.METADATA_KEY_STATION_NAME);
                String icon = radioMetadata.getString(RadioMetadata.METADATA_KEY_ICON);
                String radioText = radioMetadata.getString(RadioMetadata.METADATA_KEY_RDS_RT);
                int albumArtId = radioMetadata.getInt(RadioMetadata.METADATA_KEY_ART);
                String genre = radioMetadata.getString(RadioMetadata.METADATA_KEY_ITEM_GENRE);
                TraceLog.log(Log.INFO, RadioConstants.TAG, "title: " + title + " artist: "
                        + artist + " album: " + album + " stationName: " + stationName + " composer: "
                        + composer + " conductor: " + conductor + " band: " + band + " comment: "
                        + comment + " composition: " + composition + " movement: " + movement
                        + " icon: " + icon + " radiotext: " + radioText
                        + " albumartid: " + albumArtId + "genre: " + genre);

                mLogUtility.info(RadioServiceLogIds.RADIO_FW_CONVERT_TO_RARDIO_META_INFO,
                        "title: " + title + " artist: "
                                + artist + " album: " + album + " stationName: " + stationName + " composer: "
                                + composer + " conductor: " + conductor + " band: " + band + " comment: "
                                + comment + " composition: " + composition + " movement: " + movement
                                + " icon: " + icon + " radiotext: " + radioText
                                + " albumartid: " + albumArtId + " genre: " + genre);

                metaInfo = new MetaInfo();
                metaInfo.setAlbum(album);
                metaInfo.setArtist(artist);
                metaInfo.setTitle(title);
                metaInfo.setProgramName(stationName);
                metaInfo.setIcon(icon);
                metaInfo.setComposition(composition);
                metaInfo.setMovement(movement);
                metaInfo.setComposer(composer);
                metaInfo.setConductor(conductor);
                metaInfo.setBand(band);
                metaInfo.setComment(comment);
                metaInfo.setRadioText(radioText);
                metaInfo.setStationInfo(convertToStationInfo(programInfo));
                metaInfo.setAlbumArtId(albumArtId);
                metaInfo.setGenre(genre);

            } else {
                mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "radioMetadata is null");
            }
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, LOG_PROGRAM_INFO_NULL);
        }

        TraceLog.exitLog();
        return metaInfo;
    }

    /**
     * @brief  This method converts set of announcement types to a list of announcement setting information.
     * @param  type : list of announcement types.
     * @return List: Returns the list of announcement setting information.
     */
    public List<AnnouncementSettingInfo> convertToAnnouncementSettingInfoList(Set<Integer> type) {
        TraceLog.entryLog();
        List<AnnouncementSettingInfo> announcementSettingInfoList = new ArrayList<>();
        for (int announcementType : type) {
            AnnouncementSettingInfo settingInfo = new AnnouncementSettingInfo();
            settingInfo.setType(announcementType);
            switch (announcementType) {
                case RadioAnnouncement.TYPE_RDS_PTY_ALARM:
                case RadioAnnouncement.TYPE_DAB_ALARM:
                    settingInfo.setPriority(RadioConstants.AnnouncementPriority.ANNOUNCEMENT_PRIORITY_CRITICAL);
                    settingInfo.setAutoInterrupt(true);
                    break;

                case RadioAnnouncement.TYPE_RDS_TRAFFIC:
                case RadioAnnouncement.TYPE_RDS_PTY_NEWS:
                case RadioAnnouncement.TYPE_RDS_PTY_SPORTS:
                case RadioAnnouncement.TYPE_RDS_PTY_WEATHER:
                case RadioAnnouncement.TYPE_RDS_PTY_OTHER:
                case RadioAnnouncement.TYPE_DAB_ROAD_TRAFFIC_FLASH:
                case RadioAnnouncement.TYPE_DAB_TRANSPORT_FLASH:
                case RadioAnnouncement.TYPE_DAB_WARNING_AND_SERVICE:
                case RadioAnnouncement.TYPE_DAB_NEWS_FLASH:
                case RadioAnnouncement.TYPE_DAB_AREA_WEATHER_FLASH:
                case RadioAnnouncement.TYPE_DAB_EVENT_ANNOUNCEMENTS:
                case RadioAnnouncement.TYPE_DAB_SPECIAL_EVENT:
                case RadioAnnouncement.TYPE_DAB_PROGRAM_INFORMATION:
                case RadioAnnouncement.TYPE_DAB_SPORT_REPORT:
                case RadioAnnouncement.TYPE_DAB_FIANANCIAL_REPORT:
                case RadioAnnouncement.TYPE_DAB_OTHER:
                case RadioAnnouncement.TYPE_HDRADIO_TRANSPORTATION:
                case RadioAnnouncement.TYPE_AM_TRAFFIC_INFOMATION:
                    settingInfo.setPriority(RadioConstants.AnnouncementPriority.ANNOUNCEMENT_PRIORITY_NORMAL);
                    settingInfo.setAutoInterrupt(false);
                    break;

                default:
                    mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "Invalid announcement type");
                    break;
            }
            announcementSettingInfoList.add(settingInfo);
        }
        TraceLog.exitLog();
        return announcementSettingInfoList;
    }

    /**
     * @brief  This method converts RadioManager.TunerUseStatus to TunerUseStatus.
     * @param  fwTunerUseStatus : RadioManager.TunerUseStatus object.
     * @return TunerUseStatus : Instance of TunerUseStatus.
     */
    public TunerUseStatus convertToTunerUseStatus(RadioManager.TunerUseStatus fwTunerUseStatus) {
        TunerUseStatus tunerUseStatus = new TunerUseStatus();
        tunerUseStatus.setBand(fwTunerUseStatus.getBand());
        tunerUseStatus.setTunerStatusType(fwTunerUseStatus.getStatus());
        tunerUseStatus.setTunerType(fwTunerUseStatus.getTuner());
        return tunerUseStatus;
    }
}
