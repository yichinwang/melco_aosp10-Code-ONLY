/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface SportsLogo {

    static final String SERVICE_NAME = "sportslogo";

    /**
     * see ::SPORTS_LOGO_LEAGUE_ID. SXM_HQ_XXX members (college sports) are used only with enabled SXM_USE_HQ_SPORTSLOGO feature.
     */
    public static enum SportsLogoLeagueId {
        SXM_NFL(0),
        SXM_MLB(1),
        SXM_NBA(2),
        SXM_NHL(3),
        SXM_HQ_CFB(4),
        SXM_HQ_CBK(5),
        SXM_HQ_WCBK(6);

        private int value;

        private SportsLogoLeagueId(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SportsLogoLeagueId fromValue(int typeCode) {
            for (SportsLogoLeagueId c : SportsLogoLeagueId.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::sLogoAssignIdInfo.
     */
    public static class SportsLogoAssignIdInfo extends CObject {
        /** Optional */
        public Integer sportsLogoId;
        /** Optional */
        public Integer valid;
    }

    /**
     * See ::sportsLogoIdAssignmentInfoForLeague and ::sportsLogoIdAssignmentInfoForLeagueNCAA.
     */
    public static class SportsLogoIdAssignmentInfoForLeague extends CObject {
        /** Optional */
        public Integer laver;
        /** Optional */
        public com.sxm.sxedl.SportsLogo.SportsLogoLeagueId leagueId;
        /** Optional */
        public com.sxm.sxedl.SportsLogo.SportsLogoAssignIdInfo[] sportsLogoAssignLogoId;
    }

    /**
     * See ::sportsLogoIdAssignmentInfo.
     */
    public static class SportsLogoIdAssignmentInfo extends CObject {
        /** Optional */
        public com.sxm.sxedl.SportsLogo.SportsLogoIdAssignmentInfoForLeague[] assignmentInfoLeague;
        /** Optional */
        public com.sxm.sxedl.SportsLogo.SportsLogoIdAssignmentInfoForLeague[] assignmentInfoLeagueNCAA;
    }

    /**
     * See ::sLogoVerInfo.
     */
    public static class SportsLogoVerInfo extends CObject {
        /** Optional */
        public Integer logoVer;
        /** Optional */
        public Integer valid;
    }

    /**
     * See ::sportsLogoFileVersionInfo::logoVerInfo and ::sportsLogoFileVersionInfoNCAA.
     */
    public static class SportsLogoVerInfoArray extends CObject {
        /** Optional */
        public com.sxm.sxedl.SportsLogo.SportsLogoLeagueId leagueId;
        /** Optional */
        public com.sxm.sxedl.SportsLogo.SportsLogoVerInfo[] logoVerInfoArray;
    }

    /**
     * See ::sportsLogoFileVersionInfo.
     */
    public static class SportsLogoFileVersionInfo extends CObject {
        /** Optional */
        public com.sxm.sxedl.SportsLogo.SportsLogoVerInfo fallbackVerInfo;
        /** Optional */
        public com.sxm.sxedl.SportsLogo.SportsLogoVerInfoArray[] logoVerInfo;
    }

    /**
     * See ::SXMSportsLogoAssignmentTable
     */
    public static class SportsLogoAssignmentTable extends CObject {
        /** Optional */
        public com.sxm.sxedl.SportsLogo.SportsLogoIdAssignmentInfo assignmentInfo;
        /** Optional */
        public com.sxm.sxedl.SportsLogo.SportsLogoFileVersionInfo versionInfo;
        /** Optional */
        public com.sxm.sxedl.SportsLogo.SportsLogoVerInfoArray versionInfoNCAA;
    }

    /**
     * See ::SXMResultCode.
     */
    public static enum SXMError {
        SXM_ERR_OK(0),
        SXM_ERR_BUSY(1),
        SXM_ERR_ERROR(2),
        SXM_ERR_FAULT(3),
        SXM_ERR_INVAL(4),
        SXM_ERR_NOENT(5),
        SXM_ERR_NOMEM(6),
        SXM_ERR_PIPE(7),
        SXM_ERR_STATE(8),
        SXM_ERR_THREAD(9),
        SXM_ERR_TIMEOUT(10),
        SXM_ERR_CORRUPT(11),
        SXM_ERR_UNSUPPORTED(12),
        SXM_ERR_RESOURCE(13),
        SXM_ERR_UPDATING(14),
        SXM_ERR_RESET(15),
        SXM_ERR_NO_DB(16),
        SXM_ERR_BAD_DB(17),
        SXM_ERR_NO_LOCS(514),
        SXM_ERR_BAD_LOCS(515),
        SXM_ERR_NO_STATES(516),
        SXM_ERR_BAD_STATES(517),
        SXM_ERR_NO_SUBNOTIFICATION(518),
        SXM_ERR_BAD_CRC(600),
        SXM_ERR_PATHFILE_ERROR(601),
        SXM_ERR_LINK_ESTABLISHED(700),
        SXM_ERR_LINK_PENDING(701),
        SXM_ERR_LINK_LOSS(702),
        SXM_ERR_MOD_TEMP_CRITICAL(703),
        SXM_ERR_MOD_RECONFIGURATION(704),
        SXM_ERR_OTHER(65520),
        SXM_ERR_PARAM(65521);

        private int value;

        private SXMError(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SXMError fromValue(int typeCode) {
            for (SXMError c : SXMError.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }
    /**
     * Calls ::sxm_sportslogo_extract_assignment_table.
     * @param output See ::SXMSportsLogoAssignmentTable
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.SportsLogo.SXMError extractAssignmentTable(com.sxm.sxedl.SportsLogo.SportsLogoAssignmentTable output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * see ::SPORTS_LOGO_BTYPE.
     */
    public static enum SportsLogoBType {
        LIGHT(0),
        DARK(1);

        private int value;

        private SportsLogoBType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SportsLogoBType fromValue(int typeCode) {
            for (SportsLogoBType c : SportsLogoBType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See description of ::sxm_sportslogo_extract_league_logo() input params.
     */
    public static class SportsLogoExtractLeagueLogoParam extends CObject {
        public com.sxm.sxedl.SportsLogo.SportsLogoBType bType;
        public com.sxm.sxedl.SportsLogo.SportsLogoLeagueId leagueId;
    }

    /**
     * 
     */
    public static class ImageDesc extends CObject {
        /** Optional */
        public String file;
        /** Optional */
        public String module;
        /** Optional */
        public String type;
    }

    /**
     * 
     */
    public static enum ImageFormat {
        SXM_IMAGE_UNKNOWN(0),
        SXM_IMAGE_JPEG(1),
        SXM_IMAGE_PNG(2),
        SXM_IMAGE_SVG(3),
        SXM_IMAGE_WEBP(4),
        SXM_IMAGE_SVGZ(5);

        private int value;

        private ImageFormat(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ImageFormat fromValue(int typeCode) {
            for (ImageFormat c : ImageFormat.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class Image extends CObject {
        /** Optional */
        public com.sxm.sxedl.SportsLogo.ImageDesc desc;
        public com.sxm.sxedl.SportsLogo.ImageFormat format;
        /** Optional */
        public Integer size;
    }

    /**
     * See ::SXMSportsLogoImage.
     */
    public static class SportsLogoImage extends CObject {
        public boolean fallbackLogoFlag;
        public com.sxm.sxedl.SportsLogo.Image img;
        public int lId;
        public int lVer;
        public int ll;
    }
    /**
     * Calls ::sxm_sportslogo_extract_league_logo.
     * @param input See description of ::sxm_sportslogo_extract_league_logo() input params.
     * @param output See ::SXMSportsLogoImage.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.SportsLogo.SXMError extractLeagueLogo(com.sxm.sxedl.SportsLogo.SportsLogoExtractLeagueLogoParam input, com.sxm.sxedl.SportsLogo.SportsLogoImage output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See description of ::sxm_sportslogo_extract_logo_by_id() input params.
     */
    public static class SportsLogoExtractImageParam extends CObject {
        public com.sxm.sxedl.SportsLogo.SportsLogoBType bType;
        public int lId;
        public int lVer;
        public com.sxm.sxedl.SportsLogo.SportsLogoLeagueId leagueId;
    }
    /**
     * Calls ::sxm_sportslogo_extract_logo_by_id.
     * @param input See description of ::sxm_sportslogo_extract_logo_by_id() input params.
     * @param output See ::SXMSportsLogoImage.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.SportsLogo.SXMError extractLogo(com.sxm.sxedl.SportsLogo.SportsLogoExtractImageParam input, com.sxm.sxedl.SportsLogo.SportsLogoImage output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See description of ::sxm_sportslogo_extract_league_team_logo() input params.
     */
    public static class SportsLogoExtractLeagueTeamLogoParam extends CObject {
        public com.sxm.sxedl.SportsLogo.SportsLogoBType bType;
        public com.sxm.sxedl.SportsLogo.SportsLogoLeagueId leagueId;
        public int teamId;
    }
    /**
     * Calls ::sxm_sportslogo_extract_league_team_logo.
     * @param input See description of ::sxm_sportslogo_extract_league_team_logo() input params.
     * @param output See ::SXMSportsLogoImage.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.SportsLogo.SXMError extractTeamLogo(com.sxm.sxedl.SportsLogo.SportsLogoExtractLeagueTeamLogoParam input, com.sxm.sxedl.SportsLogo.SportsLogoImage output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See description of ::sxm_sportslogo_get_version() input params.
     */
    public static class SportsLogoVersionParam extends CObject {
        public com.sxm.sxedl.SportsLogo.SportsLogoLeagueId leagueId;
    }

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_sportslogo_get_version.
     * @param input See description of ::sxm_sportslogo_get_version() input params.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.SportsLogo.SXMError extractVersion(com.sxm.sxedl.SportsLogo.SportsLogoVersionParam input, com.sxm.sxedl.SportsLogo.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_sportslogo_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.SportsLogo.SXMError getDebugLevel(com.sxm.sxedl.SportsLogo.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_sportslogo_request.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.SportsLogo.SXMError request() throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_sportslogo_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.SportsLogo.SXMError setDebugLevel(com.sxm.sxedl.SportsLogo.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Data service start params
     */
    public static class DataServiceStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
    }
    /**
     * Calls ::sxm_sportslogo_start.
     * @param input Data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.SportsLogo.SXMError start(com.sxm.sxedl.SportsLogo.DataServiceStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static enum ServiceStatus {
        SXM_SERVICE_OK(0),
        SXM_SERVICE_STOPPED(1),
        SXM_SERVICE_STOPPING(2);

        private int value;

        private ServiceStatus(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ServiceStatus fromValue(int typeCode) {
            for (ServiceStatus c : ServiceStatus.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum ServiceSubStatus {
        SXM_SUBS_NONE(0),
        SXM_SUBS_PARTIAL(1),
        SXM_SUBS_FULL(2),
        SXM_SUBS_UNKNOWN(3);

        private int value;

        private ServiceSubStatus(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ServiceSubStatus fromValue(int typeCode) {
            for (ServiceSubStatus c : ServiceSubStatus.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class Status extends CObject {
        /** Optional */
        public com.sxm.sxedl.SportsLogo.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.SportsLogo.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_sportslogo_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.SportsLogo.SXMError status(com.sxm.sxedl.SportsLogo.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_sportslogo_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.SportsLogo.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_sportslogo_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.SportsLogo.SXMError version(com.sxm.sxedl.SportsLogo.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * see ::SXM_SPORTSLOGO_CALLBACK_DETAIL.
     */
    public static enum SportsLogoDataEventParam {
        SXM_SPORTSLOGO_ASSIGNMENT_TABLE(0),
        SXM_SPORTSLOGO_LOGO_FILE_UPDATE(1);

        private int value;

        private SportsLogoDataEventParam(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SportsLogoDataEventParam fromValue(int typeCode) {
            for (SportsLogoDataEventParam c : SportsLogoDataEventParam.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * see ::SXM_SPORTSLOGO_CALLBACK_TYPE.
     */
    public static enum SportsLogoDataEventType {
        SXM_SPORTSLOGO_UPDATE(0);

        private int value;

        private SportsLogoDataEventType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SportsLogoDataEventType fromValue(int typeCode) {
            for (SportsLogoDataEventType c : SportsLogoDataEventType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See description of data returned through ::sxm_sportslogo_request callback.
     */
    public static class SportsLogoDataEvent extends CObject {
        /** Optional */
        public Integer logoId;
        /** Optional */
        public Integer logoVer;
        /** Optional */
        public com.sxm.sxedl.SportsLogo.SportsLogoDataEventParam param;
        /** Optional */
        public com.sxm.sxedl.SportsLogo.SportsLogoDataEventType type;
    }

    /**
     * See ::sxm_sportslogo_request callback.
     */
    public static class EvtDsSportslogoData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.sportslogo.data";
        @Override
        public String getName() { return NAME; }

        public static class Data extends SportsLogoDataEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static class DsStatusEvent extends CObject {
        /** Optional */
        public Integer param;
        /** Optional */
        public Integer type;
    }

    /**
     * See ::sxm_sportslogo_start callback.
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsSportslogoStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.sportslogo.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsSportslogoData.class,
        EvtDsSportslogoStatus.class
    };
}
