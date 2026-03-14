/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Audio {

    static final String SERVICE_NAME = "audio";

    /**
     * 
     */
    public static enum CurrentAudioMode {
        AUDIO_MODE_INDETERMINATE(0),
        AUDIO_MODE_LIVE_AUDIO_ACTIVE(1),
        AUDIO_MODE_IR_ACTIVE(2),
        AUDIO_MODE_SF_ACTIVE(3),
        AUDIO_MODE_TM_ACTIVE(4),
        AUDIO_MODE_TS_ACTIVE(5),
        AUDIO_MODE_CS_ACTIVE(6),
        AUDIO_MODE_ALERT_ACTIVE(7),
        AUDIO_MODE_TONE_ACTIVE(8),
        AUDIO_MODE_AD_ACTIVE(9),
        AUDIO_MODE_INVALID(10);

        private int value;

        private CurrentAudioMode(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static CurrentAudioMode fromValue(int typeCode) {
            for (CurrentAudioMode c : CurrentAudioMode.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class AMTGetActiveModeOut extends CObject {
        public com.sxm.sxedl.Audio.CurrentAudioMode mode;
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
     * Calls ::sxm_audio_mode_tracker_get_active_mode.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError amtGetActiveMode(com.sxm.sxedl.Audio.AMTGetActiveModeOut output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_audio_mode_tracker_get_prev_active_mode.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError amtGetPrevActiveMode(com.sxm.sxedl.Audio.AMTGetActiveModeOut output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Unpacked SXe bitmask of channel attributes.
     */
    public static class ChannelAttr extends CObject {
        /** Optional */
        public Boolean freetoair;
        /** Optional */
        public Boolean locked;
        /** Optional */
        public Boolean mature;
        /** Optional */
        public Boolean skipped;
        /** Optional */
        public Boolean unavailable;
        /** Optional */
        public Boolean unsubscribed;
    }
    /**
     * Calls ::sxm_audio_check_overrides.
     * @param input Unpacked SXe bitmask of channel attributes.
     * @param output Unpacked SXe bitmask of channel attributes.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError checkOverrides(com.sxm.sxedl.Audio.ChannelAttr input, com.sxm.sxedl.Audio.ChannelAttr output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum CsReqType {
        CS_STOP_SCAN(0),
        CS_ABORT_SCAN(1),
        CS_SKIP_FORWARD(2),
        CS_SKIP_BACK(3);

        private int value;

        private CsReqType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static CsReqType fromValue(int typeCode) {
            for (CsReqType c : CsReqType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class CsOpReq extends CObject {
        public com.sxm.sxedl.Audio.CsReqType reqType;
    }

    /**
     * 
     */
    public static enum CsReqStatusCode {
        CS_REQ_SUCCESS(0),
        CS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM(1),
        CS_REQ_FAIL_SERVICE_NOT_RUNNING_OK(2),
        CS_REQ_FAIL_PROBLEM_QUEUEING_REQUEST(3),
        CS_REQ_FAIL_NOT_SUPPORTED(4);

        private int value;

        private CsReqStatusCode(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static CsReqStatusCode fromValue(int typeCode) {
            for (CsReqStatusCode c : CsReqStatusCode.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }
    /**
     * Calls ::sxm_cs_issue_op_req.
     */
    public com.sxm.sxedl.Audio.CsReqStatusCode cs(com.sxm.sxedl.Audio.CsOpReq input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * See ::BCAT_IMAGE_TYPE
     */
    public static enum BCatImageType {
        PORTRAIT(0),
        LANDSCAPE(1);

        private int value;

        private BCatImageType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static BCatImageType fromValue(int typeCode) {
            for (BCatImageType c : BCatImageType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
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
        public com.sxm.sxedl.Audio.ImageDesc desc;
        public com.sxm.sxedl.Audio.ImageFormat format;
        /** Optional */
        public Integer size;
    }

    /**
     * See ::SXMBcatImage.
     */
    public static class BcatImage extends CObject {
        public int iId;
        public com.sxm.sxedl.Audio.BCatImageType iType;
        public int iVer;
        public com.sxm.sxedl.Audio.Image img;
    }

    /**
     * Unpacked SXe bitmask of channel restrictions.
     */
    public static class RecordRestriction extends CObject {
        public boolean channelRestricted;
        public boolean contentRestricted;
    }

    /**
     * See SXMChannelBas.
     */
    public static class ChannelBas extends CObject {
        public com.sxm.sxedl.Audio.ChannelAttr attr;
        public int cat;
        public String catl;
        public String catm;
        public String cats;
        public int id;
        public String namel;
        public String namem;
        public String names;
        public int refcat;
        public com.sxm.sxedl.Audio.RecordRestriction rr;
        public int sid;
    }

    /**
     * See ::logoTypes
     */
    public static enum CclogoTypes {
        SXM_CCLOGO_CHANNEL_TABLE(0),
        SXM_CCLOGO_SUPER_CATEGORY_TABLE(1),
        SXM_CCLOGO_CATEGORY_TABLE(2),
        SXM_CCLOGO_FALLBACK(3);

        private int value;

        private CclogoTypes(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static CclogoTypes fromValue(int typeCode) {
            for (CclogoTypes c : CclogoTypes.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::ccLogoImage.
     */
    public static class CcLogoImage extends CObject {
        public boolean fallbackFlag;
        public int id;
        public com.sxm.sxedl.Audio.Image img;
        public com.sxm.sxedl.Audio.CclogoTypes type;
    }

    /**
     * See SXMPadMeta.
     */
    public static class PadMeta extends CObject {
        /** Optional */
        public String albumname;
        /** Optional */
        public Integer artistid;
        /** Optional */
        public String content;
        /** Optional */
        public Integer leaguebroadcastid;
        /** Optional */
        public Integer showid;
        /** Optional */
        public Integer songid;
        /** Optional */
        public Integer teambroadcastbias;
        /** Optional */
        public int[] teambroadcastid;
        /** Optional */
        public Integer traffic;
    }

    /**
     * See SXMPad.
     */
    public static class Pad extends CObject {
        public String artistb;
        public String artiste;
        public com.sxm.sxedl.Audio.PadMeta padmeta;
        public int pid;
        public com.sxm.sxedl.Audio.RecordRestriction rr;
        public String songb;
        public String songe;
    }

    /**
     * See SXMPixImageClass.
     */
    public static enum PixImageClass {
        SXM_IMAGE_CONTENT(0),
        SXM_IMAGE_PIX_DEFAULT(1);

        private int value;

        private PixImageClass(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static PixImageClass fromValue(int typeCode) {
            for (PixImageClass c : PixImageClass.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See SXMPixImage.
     */
    public static class PixImage extends CObject {
        public int action;
        public String caption;
        public int duration;
        public int id;
        public com.sxm.sxedl.Audio.PixImageClass imageClass;
        public com.sxm.sxedl.Audio.Image img;
        public int pid;
    }

    /**
     * See music field of ::SXMPid.
     */
    public static class MusicProgram extends CObject {
        /** Optional */
        public Integer songid;
        /** Optional */
        public Integer subtype;
    }

    /**
     * See other field of ::SXMPid.
     */
    public static class OtherProgram extends CObject {
        /** Optional */
        public Integer id;
        /** Optional */
        public Integer subtype;
        /** Optional */
        public Integer type;
    }

    /**
     * 
     */
    public static enum SportsBias {
        SPORTS_BIAS_NOBIAS(0),
        SPORTS_BIAS_HOME(1),
        SPORTS_BIAS_AWAY(2),
        SPORTS_BIAS_ALTERNATE(3);

        private int value;

        private SportsBias(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SportsBias fromValue(int typeCode) {
            for (SportsBias c : SportsBias.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See sports field of ::SXMPid.
     */
    public static class SportsProgram extends CObject {
        /** Optional */
        public Integer away;
        /** Optional */
        public com.sxm.sxedl.Audio.SportsBias bflag;
        /** Optional */
        public Integer home;
        /** Optional */
        public Integer league;
    }

    /**
     * See traffic field of ::SXMPid.
     */
    public static class TrafficProgram extends CObject {
        /** Optional */
        public Integer id;
    }

    /**
     * See ::SXMPid.
     */
    public static class Pid extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.MusicProgram music;
        /** Optional */
        public com.sxm.sxedl.Audio.OtherProgram other;
        /** Optional */
        public com.sxm.sxedl.Audio.SportsProgram sports;
        /** Optional */
        public com.sxm.sxedl.Audio.TrafficProgram traffic;
    }

    /**
     * See ::SXM_WBMD_CUT.
     */
    public static class WbmdCut extends CObject {
        /** Optional */
        public String album;
        /** Optional */
        public String artist;
        /** Optional */
        public Integer artistID;
        /** Optional */
        public com.sxm.sxedl.Audio.Pid dpid;
        /** Optional */
        public Integer ephimeral;
        /** Optional */
        public String info;
        /** Optional */
        public Integer ipFlag;
        /** Optional */
        public Integer mRef;
        /** Optional */
        public Integer nav;
        /** Optional */
        public Integer pid;
        /** Optional */
        public Integer promoKey;
        /** Optional */
        public String score;
        /** Optional */
        public String song;
    }

    /**
     * See ::SXM_WBMD_PROGRAM.
     */
    public static class WbmdProgram extends CObject {
        /** Optional */
        public Integer bias;
        /** Optional */
        public Integer duration;
        /** Optional */
        public Integer first;
        /** Optional */
        public Integer hTeam;
        /** Optional */
        public Integer ipFlag;
        /** Optional */
        public String[] keyword;
        /** Optional */
        public String lang;
        /** Optional */
        public Integer league;
        /** Optional */
        public Integer mRef;
        /** Optional */
        public Integer nav;
        /** Optional */
        public String progDesc;
        /** Optional */
        public String progTitle;
        /** Optional */
        public Integer promo;
        /** Optional */
        public String score;
        /** Optional */
        public Integer start;
        /** Optional */
        public Integer vTeam;
    }

    /**
     * See ::SXM_WBMD_SEGMENT.
     */
    public static class WbmdSegment extends CObject {
        /** Optional */
        public Integer ipFlag;
        /** Optional */
        public String[] keyword;
        /** Optional */
        public Integer mRef;
        /** Optional */
        public Integer nav;
        /** Optional */
        public Integer segArtistId;
        /** Optional */
        public String segDesc;
        /** Optional */
        public String segTitle;
    }

    /**
     * See CS_CUR_TRACK_META_INFO_STRUCT.
     */
    public static class CsCurTrackMetaInfo extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.BcatImage background;
        public com.sxm.sxedl.Audio.ChannelBas c;
        /** Optional */
        public com.sxm.sxedl.Audio.CcLogoImage logo;
        public com.sxm.sxedl.Audio.Pad p;
        /** Optional */
        public com.sxm.sxedl.Audio.PixImage pix;
        /** Optional */
        public com.sxm.sxedl.Audio.WbmdCut wbmdCutInfo;
        /** Optional */
        public com.sxm.sxedl.Audio.WbmdProgram wbmdProgInfo;
        /** Optional */
        public com.sxm.sxedl.Audio.WbmdSegment wbmdSegInfo;
    }
    /**
     * Calls ::sxm_cs_extract_cur_track_meta_info.
     * @param output See CS_CUR_TRACK_META_INFO_STRUCT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError csExtractCurTrackMetaInfo(com.sxm.sxedl.Audio.CsCurTrackMetaInfo output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Unpacked bitmask of SXe overrides
     */
    public static class Overrides extends CObject {
        /** Optional */
        public Boolean locked;
        /** Optional */
        public Boolean mature;
        /** Optional */
        public Boolean skipped;
        /** Optional */
        public Boolean unrestricted;
        /** Optional */
        public Boolean unsubscribed;
    }
    /**
     * Calls ::sxm_cs_get_overrides.
     * @param output Unpacked bitmask of SXe overrides
     */
    public com.sxm.sxedl.Audio.CsReqStatusCode csGetOverrides(com.sxm.sxedl.Audio.Overrides output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_cs_set_overrides.
     * @param input Unpacked bitmask of SXe overrides
     */
    public com.sxm.sxedl.Audio.CsReqStatusCode csSetOverrides(com.sxm.sxedl.Audio.Overrides input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Num of seconds to play a track before going to next scan track. Valid values are from 2 to 15 seconds
     */
    public static class CsStartAll extends CObject {
        public int playSeconds;
    }
    /**
     * Calls ::sxm_cs_start_all_chan_scan.
     * @param input Num of seconds to play a track before going to next scan track. Valid values are from 2 to 15 seconds
     */
    public com.sxm.sxedl.Audio.CsReqStatusCode csStartAllChanScan(com.sxm.sxedl.Audio.CsStartAll input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class CsStartCategory extends CObject {
        public int catID;
        public int playSeconds;
    }
    /**
     * Calls ::sxm_cs_start_category_scan.
     */
    public com.sxm.sxedl.Audio.CsReqStatusCode csStartCategoryScan(com.sxm.sxedl.Audio.CsStartCategory input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class CsStartChannelList extends CObject {
        public int playSeconds;
        public int sidCount;
        public int[] sidList;
    }
    /**
     * Calls ::sxm_cs_start_channel_list_scan.
     */
    public com.sxm.sxedl.Audio.CsReqStatusCode csStartChannelListScan(com.sxm.sxedl.Audio.CsStartChannelList input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_audio_disable_diag_signal_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError disableDiagSignalStatus() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class DisableTuneStartIn extends CObject {
    }
    /**
     * Calls ::sxm_audio_disable_tune_start.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError disableTuneStart(com.sxm.sxedl.Audio.DisableTuneStartIn input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_audio_enable_diag_signal_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError enableDiagSignalStatus() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class EnableTuneStartIn extends CObject {
    }
    /**
     * Calls ::sxm_audio_enable_tune_start.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError enableTuneStart(com.sxm.sxedl.Audio.EnableTuneStartIn input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class ExtractCategoryIn extends CObject {
        /** Optional */
        public Integer id;
        /** Optional */
        public Boolean subscribedOnly;
    }

    /**
     * See SXMCategory.
     */
    public static class Category extends CObject {
        public String catl;
        public String catm;
        public String cats;
        public int id;
    }

    /**
     * See SXMIdSid.
     */
    public static class IdSid extends CObject {
        public int id;
        public int sid;
    }

    /**
     * See SXMAudioCategoryObject.
     */
    public static class AudioCategoryObject extends CObject {
        public com.sxm.sxedl.Audio.BcatImage background;
        public com.sxm.sxedl.Audio.Category cat;
        public com.sxm.sxedl.Audio.IdSid[] idsids;
    }
    /**
     * Calls ::sxm_audio_extract_category_filtered.
     * @param output See SXMAudioCategoryObject.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractCategory(com.sxm.sxedl.Audio.ExtractCategoryIn input, com.sxm.sxedl.Audio.AudioCategoryObject output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class ExtractCategoryListIn extends CObject {
        /** Optional */
        public Boolean subscribedOnly;
    }

    /**
     * See SXMAudioCategoryList
     */
    public static class CategoryList extends CObject {
        public com.sxm.sxedl.Audio.Category[] cat;
    }
    /**
     * Calls ::sxm_audio_extract_category_list_filtered.
     * @param output See SXMAudioCategoryList
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractCategoryList(com.sxm.sxedl.Audio.ExtractCategoryListIn input, com.sxm.sxedl.Audio.CategoryList output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class ExtractContentIn extends CObject {
        /** Optional */
        public Boolean channelBackgroundNeeded;
        /** Optional */
        public Boolean channelLogoNeeded;
        /** Optional */
        public Boolean pixNeeded;
        public int sid;
    }

    /**
     * 
     */
    public static enum ChannelContentType {
        CH_CONTENT_TYPE_MUSIC_BY_PID(0),
        CH_CONTENT_TYPE_MUSIC_BY_ARTIST_TITLE(1),
        CH_CONTENT_TYPE_TALK_BY_PID(2),
        CH_CONTENT_TYPE_TALK_BY_ARTIST_TITLE(3),
        CH_CONTENT_TYPE_LIVE_BY_PID(4),
        CH_CONTENT_TYPE_LIVE_BY_ARTIST_TITLE(5);

        private int value;

        private ChannelContentType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ChannelContentType fromValue(int typeCode) {
            for (ChannelContentType c : ChannelContentType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See SXMChannel.
     */
    public static class Channel extends CObject {
        public com.sxm.sxedl.Audio.ChannelAttr attr;
        public int catid;
        public String catl;
        public String catm;
        public String cats;
        /** Optional */
        public com.sxm.sxedl.Audio.ChannelContentType cct;
        /** Optional */
        public Integer clo;
        /** Optional */
        public String descl;
        /** Optional */
        public String descs;
        public int id;
        /** Optional */
        public Integer irnc;
        public String namel;
        public String namem;
        public String names;
        /** Optional */
        public Integer pos;
        public int refcat;
        public com.sxm.sxedl.Audio.RecordRestriction rr;
        public int sid;
        /** Optional */
        public Integer src;
        /** Optional */
        public int[] ymal;
    }

    /**
     * See SXMAudioChannelObject.
     */
    public static class AudioChannelObject extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.BcatImage background;
        public com.sxm.sxedl.Audio.Channel channel;
        /** Optional */
        public com.sxm.sxedl.Audio.CcLogoImage logo;
    }
    /**
     * Calls ::sxm_sxi_extract_channel.
     * @param output See SXMAudioChannelObject.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractChannel(com.sxm.sxedl.Audio.ExtractContentIn input, com.sxm.sxedl.Audio.AudioChannelObject output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::CHAN_BROWSE_TYPE.
     */
    public static enum ChanBrowseType {
        BROWSE_BY_SID(0),
        BROWSE_BY_CHANID(1),
        BROWSE_NEXT_CHAN_IN_CAT(2),
        BROWSE_PREV_CHAN_IN_CAT(3),
        BROWSE_FIRST_CHAN_IN_NEXT_CAT(4),
        BROWSE_FIRST_CHAN_IN_PREV_CAT(5);

        private int value;

        private ChanBrowseType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ChanBrowseType fromValue(int typeCode) {
            for (ChanBrowseType c : ChanBrowseType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class ExtractChannelBrowseIn extends CObject {
        public com.sxm.sxedl.Audio.ChanBrowseType browseType;
        /** Optional */
        public Integer catId;
        /** Optional */
        public Boolean channelBackgroundNeeded;
        /** Optional */
        public Boolean channelLogoNeeded;
        /** Optional */
        public Integer chidOrSid;
        /** Optional */
        public com.sxm.sxedl.Audio.Overrides overrides;
        /** Optional */
        public Boolean pixNeeded;
    }

    /**
     * See SXMLAPad.
     */
    public static class LaPad extends CObject {
        public com.sxm.sxedl.Audio.PadMeta padmeta;
        public int pid;
    }

    /**
     * See SXMAudioContentObject.
     */
    public static class AudioContentObject extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.AudioChannelObject channel;
        /** Optional */
        public com.sxm.sxedl.Audio.LaPad lapad;
        /** Optional */
        public com.sxm.sxedl.Audio.Pad pad;
        /** Optional */
        public com.sxm.sxedl.Audio.PixImage pix;
    }
    /**
     * Calls ::sxm_audio_extract_channel_browse.
     * @param output See SXMAudioContentObject.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractChannelBrowse(com.sxm.sxedl.Audio.ExtractChannelBrowseIn input, com.sxm.sxedl.Audio.AudioContentObject output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class ExtractChannelListIn extends CObject {
        /** Optional */
        public Integer category;
        /** Optional */
        public Boolean subscribedOnly;
    }

    /**
     * See ::SXMChannelId and ::SXMChannelIdName.
     */
    public static class ChannelId extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.ChannelAttr attr;
        /** Optional */
        public Integer catid;
        /** Optional */
        public Integer id;
        /** Optional */
        public String namel;
        /** Optional */
        public Integer sid;
    }

    /**
     * See ::SXMAudioChannelIdList and ::SXMAudioChannelIdNameList.
     */
    public static class ChannelIdList extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.ChannelId[] chn;
    }
    /**
     * Calls ::sxm_sxi_extract_channel_id_list.
     * @param output See ::SXMAudioChannelIdList and ::SXMAudioChannelIdNameList.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractChannelIdList(com.sxm.sxedl.Audio.ExtractChannelListIn input, com.sxm.sxedl.Audio.ChannelIdList output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_sxi_extract_channel_id_name_list.
     * @param output See ::SXMAudioChannelIdList and ::SXMAudioChannelIdNameList.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractChannelIdNameList(com.sxm.sxedl.Audio.ExtractChannelListIn input, com.sxm.sxedl.Audio.ChannelIdList output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Unpacked bitmask of SIDs.
     */
    public static class ChannelList extends CObject {
        public int[] sids;
    }
    /**
     * Calls ::sxm_sxi_extract_channel_list_filtered.
     * @param output Unpacked bitmask of SIDs.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractChannelList(com.sxm.sxedl.Audio.ExtractChannelListIn input, com.sxm.sxedl.Audio.ChannelList output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_audio_extract_content.
     * @param output See SXMAudioContentObject.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractContent(com.sxm.sxedl.Audio.ExtractContentIn input, com.sxm.sxedl.Audio.AudioContentObject output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See SXMTrackIdStatus.
     */
    public static class TrackIdStatus extends CObject {
        public int id;
        public int status;
    }

    /**
     * See IR_CUR_PLAYBACK_META_INFO_STRUCT.
     */
    public static class CurPlaybackMetaInfo extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.BcatImage background;
        public com.sxm.sxedl.Audio.Channel c;
        public com.sxm.sxedl.Audio.TrackIdStatus is;
        /** Optional */
        public com.sxm.sxedl.Audio.CcLogoImage logo;
        public com.sxm.sxedl.Audio.Pad p;
        /** Optional */
        public com.sxm.sxedl.Audio.PixImage pix;
        /** Optional */
        public com.sxm.sxedl.Audio.WbmdCut wbmdCutInfo;
        /** Optional */
        public com.sxm.sxedl.Audio.WbmdProgram wbmdProgInfo;
        /** Optional */
        public com.sxm.sxedl.Audio.WbmdSegment wbmdSegInfo;
    }
    /**
     * Calls ::sxm_ir_extract_cur_playback_meta_info.
     * @param output See IR_CUR_PLAYBACK_META_INFO_STRUCT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractCurPlaybackMetaInfo(com.sxm.sxedl.Audio.CurPlaybackMetaInfo output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum PlaybackState {
        SXI_STREAM_INACTIVE(0),
        SXI_STREAM_PAUSED(1),
        SXI_STREAM_BEING_PLAYED(2),
        SXI_STREAM_NAV_FORWARD(3),
        SXI_STREAM_NAV_BACKWARD(4);

        private int value;

        private PlaybackState(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static PlaybackState fromValue(int typeCode) {
            for (PlaybackState c : PlaybackState.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See SXM_TRACK_INFO_STRUCT.
     */
    public static class TrackInfo extends CObject {
        public int duration;
        public int reserved;
        public int reserved1;
        public com.sxm.sxedl.Audio.PlaybackState state;
        public int timeb;
        public int timer;
        public int times;
        public int tracks;
    }

    /**
     * See IR_CUR_PLAYBACK_PROGRESS_INFO_STRUCT.
     */
    public static class CurPlaybackProgressInfo extends CObject {
        public com.sxm.sxedl.Audio.TrackInfo r;
    }
    /**
     * Calls ::sxm_ir_extract_cur_playback_progress_info.
     * @param output See IR_CUR_PLAYBACK_PROGRESS_INFO_STRUCT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractCurPlaybackProgressInfo(com.sxm.sxedl.Audio.CurPlaybackProgressInfo output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum IndicationCode {
        IC_NOMINAL(0),
        IC_ADD_UPDATE(1),
        IC_DELETE(2),
        IC_FAIL(3),
        IC_NO_CHAN(4),
        IC_CHECK_ANTENNA(5),
        IC_NO_SIGNAL(6),
        IC_SUB_UPDATE(7),
        IC_CHAN_UNAVAIL(8),
        IC_CHAN_UNSUB(9),
        IC_CHAN_LOCKED(10),
        IC_CHAN_MATURE(11),
        IC_RESOURCE_LIMIT(30),
        IC_NO_TRACKS(31),
        IC_SCAN_NOMINAL(32),
        IC_CHAN_AUDIO_UNAVAIL(33),
        IC_RECORD_FAIL(34),
        IC_SCAN_ABORTED(35),
        IC_TUNEMIX_NOMINAL(36),
        IC_BULLETIN_NOMINAL(37),
        IC_BULLETIN_UNAVAIL(38),
        IC_FLASH_EVENT_NOMINAL(39),
        IC_FLASH_EVENT_UNAVAIL(40),
        IC_SEEK_END(41),
        IC_L2_RECONFIG(170);

        private int value;

        private IndicationCode(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static IndicationCode fromValue(int typeCode) {
            for (IndicationCode c : IndicationCode.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See SXMDisplay.
     */
    public static class Display extends CObject {
        public com.sxm.sxedl.Audio.IndicationCode code;
        /** Optional */
        public Integer id;
        /** Optional */
        public String namel;
        /** Optional */
        public String namem;
        /** Optional */
        public String names;
    }
    /**
     * Calls ::sxm_audio_extract_display.
     * @param output See SXMDisplay.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractDisplay(com.sxm.sxedl.Audio.Display output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See SXMAudioStartComponent
     */
    public static enum AudioStartComponent {
        SXM_AUDIO_STC_NONE(0),
        SXM_AUDIO_STC_INIT(1),
        SXM_AUDIO_STC_START(2),
        SXM_AUDIO_STC_GMD(3),
        SXM_AUDIO_STC_WBMD(4),
        SXM_AUDIO_STC_CCLOGO(5),
        SXM_AUDIO_STC_BCATIMAGE(6),
        SXM_AUDIO_STC_SPORTSLOGOS(7),
        SXM_AUDIO_STC_PIX(8);

        private int value;

        private AudioStartComponent(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static AudioStartComponent fromValue(int typeCode) {
            for (AudioStartComponent c : AudioStartComponent.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::SXMAudioStartError.
     */
    public static class AudioStartError extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.SXMError code;
        /** Optional */
        public com.sxm.sxedl.Audio.AudioStartComponent component;
    }

    /**
     * See ::SXMAudioErrno.
     */
    public static class AudioErrno extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.AudioStartError audioStart;
    }
    /**
     * Calls ::sxm_audio_extract_errno.
     * @param output See ::SXMAudioErrno.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractErrno(com.sxm.sxedl.Audio.AudioErrno output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum ModuleEventType {
        MODULE_EVENT_TYPE_OTHERS_NONFATAL(-1),
        MODULE_EVENT_TYPE_FATAL(0),
        MODULE_EVENT_TYPE_OVERTEMP(1),
        MODULE_EVENT_TYPE_RECONFIGURATION(2);

        private int value;

        private ModuleEventType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ModuleEventType fromValue(int typeCode) {
            for (ModuleEventType c : ModuleEventType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See SXMEvent.
     */
    public static class Event extends CObject {
        public String eventText;
        public int eventTime;
        public com.sxm.sxedl.Audio.ModuleEventType eventType;
    }
    /**
     * Calls ::sxm_audio_extract_event.
     * @param output See SXMEvent.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractEvent(com.sxm.sxedl.Audio.Event output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GameListIn extends CObject {
        public int leagueId;
    }

    /**
     * See GAME_INFO_STRUCT.
     */
    public static class GameInfo extends CObject {
        /** Optional */
        public Integer chanID;
        /** Optional */
        public com.sxm.sxedl.Audio.WbmdProgram gameInfo;
        /** Optional */
        public Integer sid;
        /** Optional */
        public com.sxm.sxedl.Audio.SportsBias sportsTeamBroadcastBias;
        /** Optional */
        public int[] sportsTeamBroadcastIds;
    }

    /**
     * 
     */
    public static class GameListOut extends CObject {
        public com.sxm.sxedl.Audio.GameInfo[] games;
    }
    /**
     * Calls ::sxm_gz_begin, ::sxm_gz_extract_game_list and ::sxm_gz_end.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractGameList(com.sxm.sxedl.Audio.GameListIn input, com.sxm.sxedl.Audio.GameListOut output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See SXMLeague.
     */
    public static class League extends CObject {
        public int id;
        public String ln;
        public String lt;
        public int sfe;
        public int sft;
        public String sn;
    }

    /**
     * 
     */
    public static class LeagueInfoList extends CObject {
        public com.sxm.sxedl.Audio.League[] leagues;
    }
    /**
     * Calls ::sxm_gz_begin, ::sxm_gz_extract_league_count, ::sxm_gz_extract_league_info and ::sxm_gz_end.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractLeagueInfoList(com.sxm.sxedl.Audio.LeagueInfoList output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See LEAGUE_INFO_STRUCT.
     */
    public static class LeagueInfo extends CObject {
        public int activeGameCount;
        public com.sxm.sxedl.Audio.League league;
    }

    /**
     * 
     */
    public static class LeagueListOut extends CObject {
        public com.sxm.sxedl.Audio.LeagueInfo[] leagues;
    }
    /**
     * Calls ::sxm_gz_begin, ::sxm_gz_extract_league_count, ::sxm_gz_extract_league_list and ::sxm_gz_end.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractLeagueList(com.sxm.sxedl.Audio.LeagueListOut output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum ModuleId {
        REFERENCE_RECEIVER(0),
        GEN8_CE_TEST_PRODUCT(1),
        X28B(2),
        X28Bf(3),
        X28A(4),
        X28Af(5),
        X28N(6),
        X28Nf(7),
        ENDEAVOR_CE_PRODUCT(8);

        private int value;

        private ModuleId(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ModuleId fromValue(int typeCode) {
            for (ModuleId c : ModuleId.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum TunerId {
        BROADCOM_MODEL_TBD(0),
        NXP_MODEL_TBD(1),
        ADI_MODEL_TBD(2);

        private int value;

        private TunerId(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static TunerId fromValue(int typeCode) {
            for (TunerId c : TunerId.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See SXMRadio.
     */
    public static class Radio extends CObject {
        public int blen;
        public int capabilities;
        public int capfwVersion;
        public int copfwVersionA;
        public int copfwVersionB;
        public int copfwVersionC;
        public int[] ivsmId;
        public int max_smf;
        public int max_sptfl;
        public int max_tmix;
        public int moduleHwVersion;
        public com.sxm.sxedl.Audio.ModuleId moduleId;
        public int[] productionData;
        public String radioIdString;
        public int sxi8VersionA;
        public int sxi8VersionB;
        public int tunerFWVersionA;
        public int tunerFWVersionB;
        public int tunerFWVersionC;
        public int tunerHwVersion;
        public com.sxm.sxedl.Audio.TunerId tunerId;
    }
    /**
     * Calls ::sxm_audio_extract_radio.
     * @param output See SXMRadio.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractRadio(com.sxm.sxedl.Audio.Radio output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::MOD_TEMPERATURE_STATUS.
     */
    public static enum ModTemperature {
        MOD_TEMP_BELOW_WARNING_TRESHOLD(0),
        MOD_TEMP_ABOVE_WARNING_TRESHOLD(1);

        private int value;

        private ModTemperature(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ModTemperature fromValue(int typeCode) {
            for (ModTemperature c : ModTemperature.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See SXMModTempStatus.
     */
    public static class ModTempStatus extends CObject {
        /** Optional */
        public Boolean tempReadingChanged;
        /** Optional */
        public com.sxm.sxedl.Audio.ModTemperature tempStatus;
    }

    /**
     * 
     */
    public static enum AudioDecoderOutputType {
        MONO(0),
        STEREO(1);

        private int value;

        private AudioDecoderOutputType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static AudioDecoderOutputType fromValue(int typeCode) {
            for (AudioDecoderOutputType c : AudioDecoderOutputType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum DecoderType {
        DECODER_NONE(0),
        DECODER_HAWAII(1),
        DECODER_AAC(2),
        DECODER_PAC(3),
        DECODER_RESERVED1(4),
        DECODER_INTERNAL_TONE(5),
        DECODER_RESERVED0(6);

        private int value;

        private DecoderType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static DecoderType fromValue(int typeCode) {
            for (DecoderType c : DecoderType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum ActiveDemodulator {
        HIGH_BAND_SATELLITE_1B(0),
        HIGH_BAND_SATELLITE_2B(1),
        HIGH_BAND_TERRESTRIAL_B(2),
        HIGH_BAND_TERRESTRIAL_A(3),
        HIGH_BAND_SATELLITE_2A(4),
        HIGH_BAND_SATELLITE_1A(5),
        LOW_BAND_SATELLITE_2(6),
        LOW_BAND_TERRESTRIAL(7),
        LOW_BAND_SATELLITE_1(8),
        NO_ACTIVE_DEMOD_DETERMINED(255);

        private int value;

        private ActiveDemodulator(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ActiveDemodulator fromValue(int typeCode) {
            for (ActiveDemodulator c : ActiveDemodulator.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * Unpacked bitmask of lock status. Field 'rawValue' contains packed bitmask from SXe.
     */
    public static class LockStatus extends CObject {
        /** Optional */
        public Integer rawValue;
        /** Optional */
        public Boolean s1Qpsk;
        /** Optional */
        public Boolean s1Tdm;
        /** Optional */
        public Boolean s2Qpsk;
        /** Optional */
        public Boolean s2Tdm;
        /** Optional */
        public Boolean terrMcm;
        /** Optional */
        public Boolean terrTdm;
    }

    /**
     * Unpacked bitmask of High Band Overlay lock status. Field 'rawValue' contains packed bitmask from SXe.
     */
    public static class HighBandOverlayLockStatus extends CObject {
        /** Optional */
        public Boolean pipeA;
        /** Optional */
        public Boolean pipeB;
        /** Optional */
        public Integer rawValue;
        /** Optional */
        public Boolean s1Atdm;
        /** Optional */
        public Boolean s1Btdm;
        /** Optional */
        public Boolean s2Atdm;
        /** Optional */
        public Boolean s2Btdm;
        /** Optional */
        public Boolean tAtdm;
        /** Optional */
        public Boolean tBtdm;
    }

    /**
     * 
     */
    public static enum SignalStrengthStatus {
        SXI_SIG_STRENGTH_NO_SIGNAL(0),
        SXI_SIG_STRENGTH_VERY_WEAK(1),
        SXI_SIG_STRENGTH_WEAK(2),
        SXI_SIG_STRENGTH_MARGINAL(3),
        SXI_SIG_STRENGTH_GOOD(4);

        private int value;

        private SignalStrengthStatus(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SignalStrengthStatus fromValue(int typeCode) {
            for (SignalStrengthStatus c : SignalStrengthStatus.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * Unpacked bitmask of tuner status. Field 'rawValue' contains packed bitmask from SXe.
     */
    public static class TunerStatus extends CObject {
        /** Optional */
        public Boolean antDetect;
        /** Optional */
        public Boolean antOver;
        /** Optional */
        public Boolean antUnder;
        /** Optional */
        public Boolean ifAgc;
        /** Optional */
        public Boolean pllLock;
        /** Optional */
        public Boolean pulseBlocker;
        /** Optional */
        public Integer rawValue;
        /** Optional */
        public Boolean rfAgc;
    }

    /**
     * Extracted SXMSignal.highband_quality field
     */
    public static class HighBandSignalQuality extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.ActiveDemodulator activeDemod;
        /** Optional */
        public Integer berSat1A;
        /** Optional */
        public Integer berSat1B;
        /** Optional */
        public Integer berSat2A;
        /** Optional */
        public Integer berSat2B;
        /** Optional */
        public Integer berTerrA;
        /** Optional */
        public Integer berTerrB;
        /** Optional */
        public Integer cnSat1A;
        /** Optional */
        public Integer cnSat1B;
        /** Optional */
        public Integer cnSat2A;
        /** Optional */
        public Integer cnSat2B;
        /** Optional */
        public Integer cnTerrA;
        /** Optional */
        public Integer cnTerrB;
        /** Optional */
        public Integer demodFreqSat1A;
        /** Optional */
        public Integer demodFreqSat1B;
        /** Optional */
        public Integer demodFreqSat2A;
        /** Optional */
        public Integer demodFreqSat2B;
        /** Optional */
        public Integer demodFreqTerrA;
        /** Optional */
        public Integer demodFreqTerrB;
        /** Optional */
        public Integer iFAGCBackoff;
        /** Optional */
        public com.sxm.sxedl.Audio.LockStatus lockStatusA;
        /** Optional */
        public com.sxm.sxedl.Audio.LockStatus lockStatusB;
        /** Optional */
        public Integer mfc;
        /** Optional */
        public com.sxm.sxedl.Audio.HighBandOverlayLockStatus oLockStatus;
        /** Optional */
        public Integer oberSat1A;
        /** Optional */
        public Integer oberSat1B;
        /** Optional */
        public Integer oberSat2A;
        /** Optional */
        public Integer oberSat2B;
        /** Optional */
        public Integer oberTerrA;
        /** Optional */
        public Integer oberTerrB;
        /** Optional */
        public Integer rFAGCBackoff;
        /** Optional */
        public Integer rSCorrWordRateSatA;
        /** Optional */
        public Integer rSCorrWordRateSatB;
        /** Optional */
        public Integer rSCorrWordRateTerrA;
        /** Optional */
        public Integer rSCorrWordRateTerrB;
        /** Optional */
        public Integer rSWordErrorRate;
        /** Optional */
        public Integer rSWordErrorRateA;
        /** Optional */
        public Integer rSWordErrorRateB;
        /** Optional */
        public Integer rSWordErrorRateSatA;
        /** Optional */
        public Integer rSWordErrorRateSatB;
        /** Optional */
        public Integer rSWordErrorRateTerrA;
        /** Optional */
        public Integer rSWordErrorRateTerrB;
        /** Optional */
        public Integer referenceFreqOffset;
        /** Optional */
        public Integer rssi;
        /** Optional */
        public com.sxm.sxedl.Audio.SignalStrengthStatus signalStrength;
        /** Optional */
        public com.sxm.sxedl.Audio.TunerStatus tunerStatus;
        /** Optional */
        public Integer turboWordErrorRatePipe0A;
        /** Optional */
        public Integer turboWordErrorRatePipe0B;
        /** Optional */
        public Integer turboWordErrorRatePipe1A;
        /** Optional */
        public Integer turboWordErrorRatePipe1B;
        /** Optional */
        public Integer turboWordErrorRatePipe2A;
        /** Optional */
        public Integer turboWordErrorRatePipe2B;
        /** Optional */
        public Integer turboWordErrorRatePipe3A;
        /** Optional */
        public Integer turboWordErrorRatePipe3B;
    }

    /**
     * Unpacked bitmask of Low Band Overlay lock status. Field 'rawValue' contains packed bitmask from SXe.
     */
    public static class LowBandOverlayLockStatus extends CObject {
        /** Optional */
        public Boolean pipe;
        /** Optional */
        public Integer rawValue;
        /** Optional */
        public Boolean s1tdm;
        /** Optional */
        public Boolean s2tdm;
        /** Optional */
        public Boolean ttdm;
    }

    /**
     * Extracted SXMSignal.lowband_quality field
     */
    public static class LowBandSignalQuality extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.ActiveDemodulator activeDemod;
        /** Optional */
        public Integer berSat1;
        /** Optional */
        public Integer berSat2;
        /** Optional */
        public Integer berTerr;
        /** Optional */
        public Integer cnSat1;
        /** Optional */
        public Integer cnSat2;
        /** Optional */
        public Integer cnTerr;
        /** Optional */
        public Integer demodFreqSat1;
        /** Optional */
        public Integer demodFreqSat2;
        /** Optional */
        public Integer demodFreqTerr;
        /** Optional */
        public Integer iFAGCBackoff;
        /** Optional */
        public com.sxm.sxedl.Audio.LockStatus lockStatus;
        /** Optional */
        public Integer mfc;
        /** Optional */
        public com.sxm.sxedl.Audio.LowBandOverlayLockStatus oLockStatus;
        /** Optional */
        public int[] oberPipe;
        /** Optional */
        public Integer rFAGCBackoff;
        /** Optional */
        public Integer rSWordErrorRate;
        /** Optional */
        public Integer referenceFreqOffset;
        /** Optional */
        public Integer rsCorrWordRate;
        /** Optional */
        public Integer rssi;
        /** Optional */
        public com.sxm.sxedl.Audio.SignalStrengthStatus signalStrength;
        /** Optional */
        public com.sxm.sxedl.Audio.TunerStatus tunerStatus;
        /** Optional */
        public Integer turboWordErrorRatePipe0;
        /** Optional */
        public Integer turboWordErrorRatePipe1;
        /** Optional */
        public Integer turboWordErrorRatePipe2;
        /** Optional */
        public Integer turboWordErrorRatePipe3;
    }

    /**
     * Extracted SXMSignal.overlay_quality field according to SXi Implementation Guide Section 7.1.3 Displaying Diagnostic Data
     */
    public static class OverlayQuality extends CObject {
        public double oberS1A;
        public double oberS1B;
        public double oberS2A;
        public double oberS2B;
        public double oberTA;
        public double oberTB;
        public int receiver_state;
        public double turboWordErrorRate0A;
        public double turboWordErrorRate0B;
        public double turboWordErrorRate1A;
        public double turboWordErrorRate1B;
        public double turboWordErrorRate2A;
        public double turboWordErrorRate2B;
    }

    /**
     * Extracted SXMSignal.quality field according to SXi Implementation Guide Section 7.1.3 Displaying Diagnostic Data
     */
    public static class SignalQuality extends CObject {
        public double ber_s1;
        public double ber_s2;
        public double ber_t;
        public double cn1a;
        public double cn1b;
        public double cn2a;
        public double cn2b;
        public int ensa_lock_status;
        public int ensb_lock_status;
        public double rss;
        public int rssi;
        public double rst;
        public double rsw;
        public int signal_strengths;
        public int tf;
        public int tuner_status;
    }

    /**
     * See SXMSignal.
     */
    public static class Signal extends CObject {
        /** Optional */
        public Integer HbAim1;
        /** Optional */
        public Integer LbAim1;
        /** Optional */
        public Integer antenna;
        /** Optional */
        public Boolean audio_presence;
        /** Optional */
        public Integer bars;
        /** Optional */
        public Integer bitrate;
        /** Optional */
        public int[] decoderConfigBitRate;
        /** Optional */
        public int[] decoderError;
        /** Optional */
        public com.sxm.sxedl.Audio.AudioDecoderOutputType[] decoderMonoStereo;
        /** Optional */
        public com.sxm.sxedl.Audio.DecoderType[] decoderType;
        /** Optional */
        public com.sxm.sxedl.Audio.HighBandSignalQuality highband_quality;
        /** Optional */
        public com.sxm.sxedl.Audio.LowBandSignalQuality lowband_quality;
        /** Optional */
        public com.sxm.sxedl.Audio.OverlayQuality overlay_quality;
        /** Optional */
        public com.sxm.sxedl.Audio.SignalQuality quality;
    }

    /**
     * See SXMSubscription.
     */
    public static class Subscription extends CObject {
        public com.sxm.sxedl.Audio.IndicationCode code;
        public int extended_status;
        public String idString;
        public int[] ivsm_id;
        public int status;
    }

    /**
     * See ::SXMTime.
     */
    public static class Time extends CObject {
        public int day;
        public int hour;
        public int min;
        public int mon;
        public int sec;
        public int year;
    }

    /**
     * See SXMAudioRadioAllObject.
     */
    public static class AudioRadioAllObject extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.Display display;
        /** Optional */
        public com.sxm.sxedl.Audio.Event event;
        /** Optional */
        public com.sxm.sxedl.Audio.ModTempStatus modTempStatus;
        /** Optional */
        public com.sxm.sxedl.Audio.Radio radio;
        /** Optional */
        public com.sxm.sxedl.Audio.Signal signal;
        /** Optional */
        public com.sxm.sxedl.Audio.Subscription subscription;
        /** Optional */
        public com.sxm.sxedl.Audio.Time time;
    }
    /**
     * Calls ::sxm_audio_extract_radio_all.
     * @param output See SXMAudioRadioAllObject.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractRadioAll(com.sxm.sxedl.Audio.AudioRadioAllObject output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * The last tuned SID.
     */
    public static class AudioSidExtractResult extends CObject {
        /** Optional */
        public Integer id;
    }
    /**
     * Calls ::sxm_audio_extract_sid.
     * @param output The last tuned SID.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractSid(com.sxm.sxedl.Audio.AudioSidExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_audio_extract_signal.
     * @param output See SXMSignal.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractSignal(com.sxm.sxedl.Audio.Signal output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_audio_extract_subscription.
     * @param output See SXMSubscription.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractSubscription(com.sxm.sxedl.Audio.Subscription output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class TeamInfoIn extends CObject {
        public int sportsTeamBroadcastId;
    }

    /**
     * See SXMTeam.
     */
    public static class Team extends CObject {
        public int id;
        public String ln;
        public String mn;
        public String sn;
        public int[] sports;
        public int[] tiers;
    }
    /**
     * Calls ::sxm_gz_begin, ::sxm_gz_extract_team_info and ::sxm_gz_end.
     * @param output See SXMTeam.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractTeamInfo(com.sxm.sxedl.Audio.TeamInfoIn input, com.sxm.sxedl.Audio.Team output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class TeamInfoListIn extends CObject {
        public int leagueId;
    }

    /**
     * 
     */
    public static class TeamInfoListOut extends CObject {
        public com.sxm.sxedl.Audio.Team[] teams;
    }
    /**
     * Calls ::sxm_gz_begin, ::sxm_gz_extract_team_count, ::sxm_gz_extract_team_info_for_league and ::sxm_gz_end.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractTeamList(com.sxm.sxedl.Audio.TeamInfoListIn input, com.sxm.sxedl.Audio.TeamInfoListOut output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_audio_extract_time.
     * @param output See ::SXMTime.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractTime(com.sxm.sxedl.Audio.Time output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See input params of ::sxm_audio_get_category()
     */
    public static class AudioGetUserCategoryParam extends CObject {
        public int catId;
    }

    /**
     * See ::SXMAudioGetCategoryObject and input params of ::sxm_audio_set_category()
     */
    public static class AudioUserCategory extends CObject {
        public int catId;
        public String catl;
        public int[] sids;
    }
    /**
     * Calls ::sxm_audio_get_category.
     * @param input See input params of ::sxm_audio_get_category()
     * @param output See ::SXMAudioGetCategoryObject and input params of ::sxm_audio_set_category()
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError getCategory(com.sxm.sxedl.Audio.AudioGetUserCategoryParam input, com.sxm.sxedl.Audio.AudioUserCategory output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Sets lock object
     */
    public static class AudioLockObject extends CObject {
        public int[] locked;
        public int[] skipped;
    }
    /**
     * Calls ::sxm_audio_get_lock.
     * @param output Sets lock object
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError getLock(com.sxm.sxedl.Audio.AudioLockObject output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_audio_get_overrides.
     * @param output Unpacked bitmask of SXe overrides
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError getOverrides(com.sxm.sxedl.Audio.Overrides output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See SXMAudioSoundObject
     */
    public static class AudioSoundObject extends CObject {
        /** Optional */
        public int[] equ;
        /** Optional */
        public Boolean mute;
        /** Optional */
        public int[] tone;
        /** Optional */
        public Integer volume;
    }
    /**
     * Calls ::sxm_audio_get_sound.
     * @param output See SXMAudioSoundObject
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError getSound(com.sxm.sxedl.Audio.AudioSoundObject output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_audio_get_valid_sids_from_list.
     * @param input Unpacked bitmask of SIDs.
     * @param output Unpacked bitmask of SIDs.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError getValidSids(com.sxm.sxedl.Audio.ChannelList input, com.sxm.sxedl.Audio.ChannelList output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class ConfigureParam extends CObject {
        /** Optional */
        public int[] teamsList;
    }
    /**
     * Calls ::sxm_gz_configure.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError gzConfigure(com.sxm.sxedl.Audio.ConfigureParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static enum IrReqType {
        IR_ILLEGAL(0),
        IR_LIVE(1),
        IR_PLAY(2),
        IR_PAUSE(3),
        IR_NEXT(4),
        IR_PREV(5),
        IR_JUMP_TO_START(6),
        IR_JUMP_TO_PLAYBACK_ID(7),
        IR_JUMP_TO_TIME_OFFSET(8),
        IR_JUMP_NEXT_RESUME(9),
        IR_JUMP_PREV_RESUME(10),
        IR_JUMP_TO_START_RESUME(11),
        IR_JUMP_TO_PLAYBACK_ID_RESUME(12),
        IR_JUMP_TO_TIME_OFFSET_RESUME(13),
        IR_JUMP_TO_MREF_RESUME(14);

        private int value;

        private IrReqType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static IrReqType fromValue(int typeCode) {
            for (IrReqType c : IrReqType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class IrOpReq extends CObject {
        /** Optional */
        public Integer mRef;
        /** Optional */
        public Integer playbackId;
        public com.sxm.sxedl.Audio.IrReqType reqType;
        /** Optional */
        public Integer timeOffset;
    }

    /**
     * 
     */
    public static enum IrOpOutCode {
        IR_REQ_SUCCESS(0),
        IR_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM(1),
        IR_REQ_FAIL_SERVICE_NOT_RUNNING_OK(2),
        IR_REQ_FAIL_PROBLEM_QUEUEING_REQUEST(3),
        IR_REQ_FAIL_CUR_CH_INVALID_FOR_REQ(4),
        IR_REQ_FAIL_NOT_SUPPORTED(5);

        private int value;

        private IrOpOutCode(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static IrOpOutCode fromValue(int typeCode) {
            for (IrOpOutCode c : IrOpOutCode.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }
    /**
     * Calls ::sxm_ir_issue_op_req.
     */
    public com.sxm.sxedl.Audio.IrOpOutCode ir(com.sxm.sxedl.Audio.IrOpReq input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_ir_extract_ir_channel.
     * @param output See SXMChannel.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError irExtractChannel(com.sxm.sxedl.Audio.Channel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See SXMTrackDur.
     */
    public static class TrackDur extends CObject {
        public int duration;
    }

    /**
     * See IR_STORED_TRACK_INFO_STRUCT.
     */
    public static class IrStoredTrackInfo extends CObject {
        public int chNum;
        public com.sxm.sxedl.Audio.TrackDur rd;
        public com.sxm.sxedl.Audio.TrackIdStatus ris;
        public com.sxm.sxedl.Audio.Pad rp;
        public int sid;
        /** Optional */
        public com.sxm.sxedl.Audio.WbmdCut wbmdCutInfo;
        /** Optional */
        public com.sxm.sxedl.Audio.WbmdProgram wbmdProgInfo;
        /** Optional */
        public com.sxm.sxedl.Audio.WbmdSegment wbmdSegInfo;
    }

    /**
     * Output of Audio::irExtractIrList Audio::tmExtractIrList method.
     */
    public static class IrExtractListOut extends CObject {
        public com.sxm.sxedl.Audio.IrStoredTrackInfo[] tracks;
    }
    /**
     * Calls ::sxm_ir_get_list_entry_count and ::sxm_ir_extract_ir_list.
     * @param output Output of Audio::irExtractIrList Audio::tmExtractIrList method.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError irExtractIrList(com.sxm.sxedl.Audio.IrExtractListOut output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class LeagueVersion extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_gmd_table_begin, ::sxm_gmd_league_version_extract and ::sxm_gmd_table_end.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError leagueVersion(com.sxm.sxedl.Audio.LeagueVersion output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Parameter for Audio::pixExtractImage.
     */
    public static class PixIn extends CObject {
        public int pid;
        public int sid;
    }
    /**
     * Calls ::sxm_pix_extract_image.
     * @param input Parameter for Audio::pixExtractImage.
     * @param output See SXMPixImage.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError pixExtractImage(com.sxm.sxedl.Audio.PixIn input, com.sxm.sxedl.Audio.PixImage output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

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
        public com.sxm.sxedl.Audio.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.Audio.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_pix_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError pixStatus(com.sxm.sxedl.Audio.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DataBaseVersion extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_pix_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError pixVersion(com.sxm.sxedl.Audio.DataBaseVersion output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class PresetVersion extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_gmd_table_begin, ::sxm_gmd_preset_version_extract and ::sxm_gmd_table_end.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError presetVersion(com.sxm.sxedl.Audio.PresetVersion output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See SXMPreset.
     */
    public static class Preset extends CObject {
        public int[] bank1;
        public int[] bank2;
        public int[] bank3;
        public int[] bank4;
        public int bc1;
        public int bc2;
        public int bc3;
        public int bc4;
        public String en;
        public int id;
        public String ln;
        public String mn;
        public int order;
        public boolean purpose_convenience;
        public boolean purpose_scanning;
        public int seq;
        public String sn;
    }

    /**
     * 
     */
    public static class Presets extends CObject {
        public com.sxm.sxedl.Audio.Preset[] presets;
    }
    /**
     * Calls ::sxm_sxi_global_preset_count and ::sxm_sxi_global_preset_ix.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError presets(com.sxm.sxedl.Audio.Presets output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See SXMSxeVerNum.
     */
    public static class SxeVerNum extends CObject {
        public int day;
        public int inc_ver;
        public int major_ver;
        public int minor_ver;
        public int month;
        public int year;
    }
    /**
     * Calls ::sxm_sdk_get_version.
     * @param output See SXMSxeVerNum.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError sdkVersion(com.sxm.sxedl.Audio.SxeVerNum output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class SeekMonCbParam extends CObject {
        public boolean enable;
    }
    /**
     * Calls ::sxm_seek_application_callback_enable.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError seekAppCallbackEnable(com.sxm.sxedl.Audio.SeekMonCbParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * See ::SEEK_MONITORING_TMI
     */
    public static enum SeekMonTmiEnum {
        SEEK_MON_TMI_SONG_ID(0),
        SEEK_MON_TMI_ARTIST_ID(1),
        SEEK_MON_TMI_LEAGUE_BCAST_ID(2),
        SEEK_MON_TMI_TEAM_BCAST_ID(3);

        private int value;

        private SeekMonTmiEnum(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SeekMonTmiEnum fromValue(int typeCode) {
            for (SeekMonTmiEnum c : SeekMonTmiEnum.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class SeekMonDefParam extends CObject {
        public int monId;
        public com.sxm.sxedl.Audio.SeekMonTmiEnum monTmi;
        public int[] monValuesList;
    }
    /**
     * Calls ::sxm_seek_define.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError seekDefine(com.sxm.sxedl.Audio.SeekMonDefParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class ParamId extends CObject {
        public int id;
    }

    /**
     * See ::SXMSeek
     */
    public static class Seek extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.ChannelAttr attr;
        /** Optional */
        public Integer channel;
        /** Optional */
        public Integer id;
        /** Optional */
        public Boolean is_end;
        /** Optional */
        public com.sxm.sxedl.Audio.PadMeta m;
        /** Optional */
        public Integer matched;
        /** Optional */
        public Integer pid;
        /** Optional */
        public Integer sid;
        /** Optional */
        public Integer tmi;
    }

    /**
     * See ::SEEK_MATCH_STRUCT
     */
    public static class SeekMonMatch extends CObject {
        /** Optional */
        public Integer id;
        /** Optional */
        public com.sxm.sxedl.Audio.Seek seek;
    }
    /**
     * Calls ::sxm_seek_extract_match.
     * @param output See ::SEEK_MATCH_STRUCT
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError seekExtractMatch(com.sxm.sxedl.Audio.ParamId input, com.sxm.sxedl.Audio.SeekMonMatch output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class SeekMonMatchList extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.SeekMonMatch[] matches;
    }
    /**
     * Calls ::sxm_seek_extract_match_count and ::sxm_seek_extract_match_list.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError seekExtractMatchList(com.sxm.sxedl.Audio.SeekMonMatchList output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_seek_get_overrides.
     * @param output Unpacked bitmask of SXe overrides
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError seekGetOverrides(com.sxm.sxedl.Audio.Overrides output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_seek_set_overrides.
     * @param input Unpacked bitmask of SXe overrides
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError seekSetOverrides(com.sxm.sxedl.Audio.Overrides input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class SeekMonUnDefParam extends CObject {
        public int monId;
    }
    /**
     * Calls ::sxm_seek_undefine.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError seekUndefine(com.sxm.sxedl.Audio.SeekMonUnDefParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_seek_undefine_all.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError seekUndefineAll() throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_audio_set_category.
     * @param input See ::SXMAudioGetCategoryObject and input params of ::sxm_audio_set_category()
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError setCategory(com.sxm.sxedl.Audio.AudioUserCategory input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_audio_set_lock.
     * @param input Sets lock object
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError setLock(com.sxm.sxedl.Audio.AudioLockObject input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls sxm_audio_get_overrides ::sxm_audio_set_overrides.
     * @param input Unpacked bitmask of SXe overrides
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError setOverrides(com.sxm.sxedl.Audio.Overrides input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class SetSmartFavoriteIn extends CObject {
        public int[] sids;
    }
    /**
     * Calls ::sxm_audio_set_smart_favorite.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError setSmartFavorite(com.sxm.sxedl.Audio.SetSmartFavoriteIn input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_audio_set_sound.
     * @param input See SXMAudioSoundObject
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError setSound(com.sxm.sxedl.Audio.AudioSoundObject input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Negative offset in minutes from UTC to local time
     */
    public static class UtcOffset extends CObject {
        public int mins;
    }
    /**
     * Calls ::sxm_time_set_utc_offset.
     * @param input Negative offset in minutes from UTC to local time
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError setUtcOffset(com.sxm.sxedl.Audio.UtcOffset input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static enum SfReqType {
        SF_SPORTS_FLASH_EVENT_PLAYBACK_START(0),
        SF_SPORTS_FLASH_EVENT_PLAYBACK_ABORT(1),
        SF_SPORTS_FLASH_EVENT_REMAIN_ON_CHANNEL(2),
        SF_LIVE(3),
        SF_PLAY(4),
        SF_PAUSE(5),
        SF_NEXT(6),
        SF_PREV(7),
        SF_JUMP_TO_START(8),
        SF_JUMP_TO_TIME_OFFSET(9),
        SF_JUMP_NEXT_RESUME(10),
        SF_JUMP_PREV_RESUME(11),
        SF_JUMP_TO_START_RESUME(12),
        SF_JUMP_TO_TIME_OFFSET_RESUME(13);

        private int value;

        private SfReqType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SfReqType fromValue(int typeCode) {
            for (SfReqType c : SfReqType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class SfOpReq extends CObject {
        /** Optional */
        public Integer flashEventId;
        public com.sxm.sxedl.Audio.SfReqType reqType;
        /** Optional */
        public Integer timeOffset;
    }

    /**
     * 
     */
    public static enum SfReqStatusCode {
        SF_REQ_SUCCESS(0),
        SF_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM(1),
        SF_REQ_FAIL_SERVICE_NOT_RUNNING_OK(2),
        SF_REQ_FAIL_SERVICE_NOT_CONFIGURED(3),
        SF_REQ_FAIL_PROBLEM_QUEUEING_REQUEST(4),
        SF_REQ_FAIL_NOT_SUPPORTED(5);

        private int value;

        private SfReqStatusCode(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SfReqStatusCode fromValue(int typeCode) {
            for (SfReqStatusCode c : SfReqStatusCode.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }
    /**
     * Calls ::sxm_sf_issue_op_req.
     */
    public com.sxm.sxedl.Audio.SfReqStatusCode sf(com.sxm.sxedl.Audio.SfOpReq input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class SfCleanUpEventListIn extends CObject {
        public int eventId;
    }

    /**
     * 
     */
    public static class SfNumOfEvents extends CObject {
        /** Optional */
        public Integer numOfEvents;
    }
    /**
     * Calls ::sxm_sf_list_remove_specified_and_older_for_same_game.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError sfCleanUpEventList(com.sxm.sxedl.Audio.SfCleanUpEventListIn input, com.sxm.sxedl.Audio.SfNumOfEvents output) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class SfConfigureIn extends CObject {
        public int[] sidList;
    }
    /**
     * Calls ::sxm_sf_configure.
     */
    public com.sxm.sxedl.Audio.SfReqStatusCode sfConfigure(com.sxm.sxedl.Audio.SfConfigureIn input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * See SF_CUR_PLAYBACK_META_INFO_STRUCT.
     */
    public static class SfCurPlaybackMetaInfo extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.BcatImage background;
        public com.sxm.sxedl.Audio.Channel c;
        public com.sxm.sxedl.Audio.TrackIdStatus is;
        /** Optional */
        public com.sxm.sxedl.Audio.CcLogoImage logo;
        public com.sxm.sxedl.Audio.Pad p;
        /** Optional */
        public com.sxm.sxedl.Audio.PixImage pix;
        /** Optional */
        public com.sxm.sxedl.Audio.WbmdCut wbmdCutInfo;
        /** Optional */
        public com.sxm.sxedl.Audio.WbmdProgram wbmdProgInfo;
        /** Optional */
        public com.sxm.sxedl.Audio.WbmdSegment wbmdSegInfo;
    }
    /**
     * Calls ::sxm_sf_begin, ::sxm_sf_extract_cur_playback_meta_info and ::sxm_sf_end.
     * @param output See SF_CUR_PLAYBACK_META_INFO_STRUCT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError sfExtractCurPlaybackMetaInfo(com.sxm.sxedl.Audio.SfCurPlaybackMetaInfo output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See SF_CUR_PLAYBACK_PROGRESS_INFO_STRUCT.
     */
    public static class SfCurPlaybackProgressInfo extends CObject {
        public com.sxm.sxedl.Audio.TrackInfo r;
    }
    /**
     * Calls ::sxm_sf_begin, ::sxm_sf_extract_cur_playback_progress_info and ::sxm_sf_end.
     * @param output See SF_CUR_PLAYBACK_PROGRESS_INFO_STRUCT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError sfExtractCurPlaybackProgressInfo(com.sxm.sxedl.Audio.SfCurPlaybackProgressInfo output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum SfEventExtractQualifier {
        FLASH_EVENT_NEW(0),
        FLASH_EVENT_PLAYED(1),
        FLASH_EVENT_ALL(2);

        private int value;

        private SfEventExtractQualifier(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SfEventExtractQualifier fromValue(int typeCode) {
            for (SfEventExtractQualifier c : SfEventExtractQualifier.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class SfExtractEventListIn extends CObject {
        public com.sxm.sxedl.Audio.SfEventExtractQualifier eventType;
    }

    /**
     * 
     */
    public static enum FlashEventStatus {
        SPORTS_FLASH_EVENT_NEW(0),
        SPORTS_FLASH_EVENT_EXPIRED(1),
        SPORTS_FLASH_EVENT_PLAYED(2);

        private int value;

        private FlashEventStatus(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static FlashEventStatus fromValue(int typeCode) {
            for (FlashEventStatus c : FlashEventStatus.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See SXMFlashStatus.
     */
    public static class FlashStatus extends CObject {
        public int cutMref;
        public int eventdata;
        public int eventid;
        public int sid;
        public com.sxm.sxedl.Audio.FlashEventStatus status;
    }

    /**
     * 
     */
    public static class SfExtractEventListOut extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.FlashStatus[] eventList;
    }
    /**
     * Calls ::sxm_sf_list_get_event_count, ::sxm_sf_begin, ::sxm_sf_extract_event_list and ::sxm_sf_end.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError sfExtractEventList(com.sxm.sxedl.Audio.SfExtractEventListIn input, com.sxm.sxedl.Audio.SfExtractEventListOut output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_sf_begin, ::sxm_sf_extract_game_count, ::sxm_sf_extract_game_list and ::sxm_sf_end.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError sfExtractGameList(com.sxm.sxedl.Audio.GameListIn input, com.sxm.sxedl.Audio.GameListOut output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_sf_begin, ::sxm_sf_extract_sports_league_count, ::sxm_sf_extract_league_list and ::sxm_sf_end.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError sfExtractLeagueList(com.sxm.sxedl.Audio.LeagueListOut output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_sf_begin, ::sxm_sf_extract_sports_league_count, ::sxm_sf_extract_sports_league_info and ::sxm_sf_end.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError sfExtractSportsLeagueInfo(com.sxm.sxedl.Audio.LeagueInfoList output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_sf_begin, ::sxm_sf_extract_sports_team_count, ::sxm_sf_extract_sports_team_info and ::sxm_sf_end.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError sfExtractSportsTeamInfo(com.sxm.sxedl.Audio.TeamInfoListIn input, com.sxm.sxedl.Audio.TeamInfoListOut output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_sf_begin, ::sxm_sf_extract_team_info and ::sxm_sf_end.
     * @param output See SXMTeam.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError sfExtractTeamInfo(com.sxm.sxedl.Audio.TeamInfoIn input, com.sxm.sxedl.Audio.Team output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_sf_teams_configure.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError sfTeamsConfigure(com.sxm.sxedl.Audio.ConfigureParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Audio tune parameters. See ::SXMAudio8StartParam.
     */
    public static class AudioTuneParams extends CObject {
        public com.sxm.sxedl.Audio.Overrides overrides;
        public int sid;
        public com.sxm.sxedl.Audio.AudioSoundObject sound;
    }

    /**
     * 
     */
    public static class WbmdRequestParam extends CObject {
        /** Optional */
        public Boolean filterBadMref;
        /** Optional */
        public Boolean filterData;
        /** Optional */
        public Boolean filterFollowup;
        /** Optional */
        public Boolean filterIndividualMrefCB;
        /** Optional */
        public Boolean filterPend;
        /** Optional */
        public Boolean filterRepeatMref;
    }

    /**
     * Enabled WBMD services.
     */
    public static class WbmdAudioServices extends CObject {
        /** Optional */
        public Boolean bcatimage;
        /** Optional */
        public Boolean cclogo;
        /** Optional */
        public Boolean pix;
        /** Optional */
        public Boolean slogo;
    }

    /**
     * Audio start params.
     */
    public static class AudioStartParams extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.AudioTuneParams audioTuneParams;
        /** Optional */
        public Integer dbgLvl;
        /** Optional */
        public Boolean preferLineupEvents;
        /** Optional */
        public com.sxm.sxedl.Audio.WbmdRequestParam wbmdRequest;
        /** Optional */
        public com.sxm.sxedl.Audio.WbmdAudioServices wbmdServices;
    }
    /**
     * Starts audio.
     * @param input Audio start params.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError start(com.sxm.sxedl.Audio.AudioStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static enum PowerDownMode {
        POWER_MODE_DOWN(0),
        POWER_MODE_FACTORY_DEFAULT(1);

        private int value;

        private PowerDownMode(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static PowerDownMode fromValue(int typeCode) {
            for (PowerDownMode c : PowerDownMode.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * Audio stop params.
     */
    public static class AudioStopParams extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.PowerDownMode pdMode;
    }
    /**
     * Stops audio.
     * @param input Audio stop params.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError stop(com.sxm.sxedl.Audio.AudioStopParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class TeamVersion extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_gmd_table_begin, ::sxm_gmd_team_version_extract and ::sxm_gmd_table_end.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError teamVersion(com.sxm.sxedl.Audio.TeamVersion output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class TimeEpochBias extends CObject {
        public int epochBias;
    }
    /**
     * Calls ::sxm_sxe_time_set_epoch_bias.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError timeSetEpochBias(com.sxm.sxedl.Audio.TimeEpochBias input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static enum TmReqType {
        TM_LIVE(0),
        TM_PLAY(1),
        TM_PAUSE(2),
        TM_NEXT(3),
        TM_PREV(4),
        TM_JUMP_TO_START(5),
        TM_OP_RESERVED0(6),
        TM_JUMP_TO_TIME_OFFSET(7),
        TM_JUMP_NEXT_RESUME(8),
        TM_JUMP_PREV_RESUME(9),
        TM_JUMP_TO_START_RESUME(10),
        TM_OP_RESERVED1(11),
        TM_JUMP_TO_TIME_OFFSET_RESUME(12),
        TM_OP_RESERVED2(13),
        TM_OP_RESERVED3(14);

        private int value;

        private TmReqType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static TmReqType fromValue(int typeCode) {
            for (TmReqType c : TmReqType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class TmOpReq extends CObject {
        /** Optional */
        public Integer mRef;
        /** Optional */
        public Integer playbackId;
        public com.sxm.sxedl.Audio.TmReqType reqType;
        /** Optional */
        public Integer timeOffset;
    }

    /**
     * 
     */
    public static enum TmReqStatusCode {
        TM_REQ_SUCCESS(0),
        TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM(1),
        TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK(2),
        TM_REQ_FAIL_PROBLEM_QUEUEING_REQUEST(3),
        TM_REQ_FAIL_NOT_ENOUGH_QUALIFIED_MUSIC_CHANNELS(4),
        TM_REQ_FAIL_NOT_SUPPORTED(5);

        private int value;

        private TmReqStatusCode(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static TmReqStatusCode fromValue(int typeCode) {
            for (TmReqStatusCode c : TmReqStatusCode.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }
    /**
     * Calls ::sxm_tm_issue_op_req.
     */
    public com.sxm.sxedl.Audio.TmReqStatusCode tm(com.sxm.sxedl.Audio.TmOpReq input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class TmChannelDefine extends CObject {
        public int[] sidList;
    }

    /**
     * 
     */
    public static class TmChannelDefineOut extends CObject {
        public int[] remSidList;
    }
    /**
     * Calls ::sxm_tm_channel_define.
     */
    public com.sxm.sxedl.Audio.TmReqStatusCode tmChannelDefine(com.sxm.sxedl.Audio.TmChannelDefine input, com.sxm.sxedl.Audio.TmChannelDefineOut output) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_tm_channel_tune.
     */
    public com.sxm.sxedl.Audio.TmReqStatusCode tmChannelTune() throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_tm_channel_undefine.
     */
    public com.sxm.sxedl.Audio.TmReqStatusCode tmChannelUndefine() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * See TM_CUR_CHANNEL_INFO_STRUCT.
     */
    public static class TmCurChannelInfo extends CObject {
        public com.sxm.sxedl.Audio.AudioChannelObject tmChannelObj;
    }
    /**
     * Calls ::sxm_tm_extract_cur_tm_channel.
     * @param output See TM_CUR_CHANNEL_INFO_STRUCT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError tmExtractCurChannel(com.sxm.sxedl.Audio.TmCurChannelInfo output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See TM_CUR_PLAYBACK_META_INFO_STRUCT.
     */
    public static class TmCurPlaybackMetaInfo extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.BcatImage background;
        public com.sxm.sxedl.Audio.Channel c;
        public com.sxm.sxedl.Audio.TrackIdStatus is;
        /** Optional */
        public com.sxm.sxedl.Audio.CcLogoImage logo;
        public com.sxm.sxedl.Audio.Pad p;
        /** Optional */
        public com.sxm.sxedl.Audio.PixImage pix;
        /** Optional */
        public com.sxm.sxedl.Audio.WbmdCut wbmdCutInfo;
        /** Optional */
        public com.sxm.sxedl.Audio.WbmdProgram wbmdProgInfo;
        /** Optional */
        public com.sxm.sxedl.Audio.WbmdSegment wbmdSegInfo;
    }
    /**
     * Calls ::sxm_tm_extract_cur_playback_meta_info.
     * @param output See TM_CUR_PLAYBACK_META_INFO_STRUCT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError tmExtractCurPlaybackMetaInfo(com.sxm.sxedl.Audio.TmCurPlaybackMetaInfo output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See TM_CUR_PLAYBACK_PROGRESS_INFO_STRUCT.
     */
    public static class TmCurPlaybackProgressInfo extends CObject {
        public com.sxm.sxedl.Audio.TrackInfo r;
    }
    /**
     * Calls ::sxm_tm_extract_cur_playback_progress_info.
     * @param output See TM_CUR_PLAYBACK_PROGRESS_INFO_STRUCT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError tmExtractCurPlaybackProgressInfo(com.sxm.sxedl.Audio.TmCurPlaybackProgressInfo output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_tm_get_list_entry_count and ::sxm_tm_extract_ir_list.
     * @param output Output of Audio::irExtractIrList Audio::tmExtractIrList method.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError tmExtractIrList(com.sxm.sxedl.Audio.IrExtractListOut output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_tm_get_overrides.
     * @param output Unpacked bitmask of SXe overrides
     */
    public com.sxm.sxedl.Audio.TmReqStatusCode tmGetOverrides(com.sxm.sxedl.Audio.Overrides output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See TM_QUALIFIED_MUSIC_CHAN_INFO_STRUCT.
     */
    public static class TmQualifiedMusicChanInfoStruct extends CObject {
        public int[] sidList;
    }
    /**
     * Calls ::sxm_tm_get_qual_music_ch_list.
     * @param output See TM_QUALIFIED_MUSIC_CHAN_INFO_STRUCT.
     */
    public com.sxm.sxedl.Audio.TmReqStatusCode tmGetQualMusicChList(com.sxm.sxedl.Audio.TmQualifiedMusicChanInfoStruct output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_tm_set_overrides.
     * @param input Unpacked bitmask of SXe overrides
     */
    public com.sxm.sxedl.Audio.TmReqStatusCode tmSetOverrides(com.sxm.sxedl.Audio.Overrides input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class TrafficVersion extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_gmd_table_begin, ::sxm_gmd_traffic_version_extract and ::sxm_gmd_table_end.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError trafficVersion(com.sxm.sxedl.Audio.TrafficVersion output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class TuneSidChanIn extends CObject {
        public int id;
        /** Optional */
        public com.sxm.sxedl.Audio.Overrides overrides;
    }

    /**
     * 
     */
    public static enum AtuReqStatus {
        ATU_REQ_SUCCESS(0),
        ATU_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM(1),
        ATU_REQ_FAIL_SERVICE_NOT_RUNNING_OK(2),
        ATU_REQ_FAIL_PROBLEM_QUEUEING_REQUEST(3);

        private int value;

        private AtuReqStatus(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static AtuReqStatus fromValue(int typeCode) {
            for (AtuReqStatus c : AtuReqStatus.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }
    /**
     * Calls ::sxm_audio_tune.
     */
    public com.sxm.sxedl.Audio.AtuReqStatus tuneChan(com.sxm.sxedl.Audio.TuneSidChanIn input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class TuneChanUpDnIn extends CObject {
        public int catID;
        public int id;
        /** Optional */
        public com.sxm.sxedl.Audio.Overrides overrides;
    }
    /**
     * Calls ::sxm_audio_tune_chan_dn.
     */
    public com.sxm.sxedl.Audio.AtuReqStatus tuneChanDn(com.sxm.sxedl.Audio.TuneChanUpDnIn input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_audio_tune_chan_up.
     */
    public com.sxm.sxedl.Audio.AtuReqStatus tuneChanUp(com.sxm.sxedl.Audio.TuneChanUpDnIn input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_audio_tune_sid.
     */
    public com.sxm.sxedl.Audio.AtuReqStatus tuneSid(com.sxm.sxedl.Audio.TuneSidChanIn input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_audio_tune_sid_down.
     */
    public com.sxm.sxedl.Audio.AtuReqStatus tuneSidDown(com.sxm.sxedl.Audio.TuneSidChanIn input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_audio_tune_sid_up.
     */
    public com.sxm.sxedl.Audio.AtuReqStatus tuneSidUp(com.sxm.sxedl.Audio.TuneSidChanIn input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static enum AMTCallbackDetail {
        AMT_DETAIL_NONE(0);

        private int value;

        private AMTCallbackDetail(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static AMTCallbackDetail fromValue(int typeCode) {
            for (AMTCallbackDetail c : AMTCallbackDetail.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum AMTCallbackType {
        AMT_LIVE_MODE_ENTERED(0),
        AMT_LIVE_MODE_EXITED(1),
        AMT_IR_MODE_ENTERED(2),
        AMT_IR_MODE_EXITED(3),
        AMT_TM_MODE_ENTERED(4),
        AMT_TM_MODE_EXITED(5),
        AMT_SF_MODE_ENTERED(6),
        AMT_SF_MODE_EXITED(7),
        AMT_CS_MODE_ENTERED(8),
        AMT_CS_MODE_EXITED(9),
        AMT_ALERT_MODE_ENTERED(10),
        AMT_ALERT_MODE_EXITED(11),
        AMT_TONE_MODE_ENTERED(12),
        AMT_TONE_MODE_EXITED(13);

        private int value;

        private AMTCallbackType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static AMTCallbackType fromValue(int typeCode) {
            for (AMTCallbackType c : AMTCallbackType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class EvtAMTData extends CObject {
        public com.sxm.sxedl.Audio.AMTCallbackDetail detail;
        public com.sxm.sxedl.Audio.AMTCallbackType type;
    }

    /**
     * See SXMAudioCallbacks::content(type = ::SXM_AUDIO_CALLBACK_AUDIO_MODE_TRACKER, ...).
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtAudioAmt implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.amt";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtAMTData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static enum AtuCallbackDetail {
        ATU_DETAIL_NONE(0),
        ATU_FAIL_SXI_ERROR(1),
        ATU_CHANNEL_SELECT_FAIL(2),
        ATU_CHANNEL_SELECT_SUCCESS(3),
        ATU_BUSY_PROCESSING_PREV_REQ(4),
        INVALID_ATU_CALLBACK_DETAIL(6);

        private int value;

        private AtuCallbackDetail(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static AtuCallbackDetail fromValue(int typeCode) {
            for (AtuCallbackDetail c : AtuCallbackDetail.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum AtuCallbackType {
        ATU_OPERATION_SUCCESS(0),
        ATU_OPERATION_FAIL(1);

        private int value;

        private AtuCallbackType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static AtuCallbackType fromValue(int typeCode) {
            for (AtuCallbackType c : AtuCallbackType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class EvtAudioAtuData extends CObject {
        public com.sxm.sxedl.Audio.AtuCallbackDetail detail;
        /** Optional */
        public com.sxm.sxedl.Audio.IndicationCode reasonCode;
        /** Optional */
        public Integer sidCh;
        public com.sxm.sxedl.Audio.AtuCallbackType type;
    }

    /**
     * See SXMAudioCallbacks::content(type = ::SXM_AUDIO_CALLBACK_AUDIO_TUNE, ...).
     */
    public static class EvtAudioAtu implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.atu";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtAudioAtuData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static class EvtCriticalData extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.SXMError err;
        /** Optional */
        public com.sxm.sxedl.Audio.Event evt;
    }

    /**
     * Audio critical notification.
     */
    public static class EvtAudioCritical implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.critical";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtCriticalData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static enum CsCallbackDetail {
        CS_DETAIL_NONE(0),
        CS_FAIL_SXI_TIMEOUT(1),
        CS_START_SUCCESS(2),
        CS_START_FAIL(3),
        CS_NEXT_CHN_IN_PROGRESS(4),
        CS_NEXT_CHN_SUCCESS(5),
        CS_NEXT_CHN_FAIL(6),
        CS_SKIP_FORWARD_SUCCESS(7),
        CS_SKIP_FORWARD_FAIL(8),
        CS_SKIP_BACK_SUCCESS(9),
        CS_SKIP_BACK_FAIL(10),
        CS_STOP_SUCCESS(11),
        CS_ABORT_SUCCESS(12),
        CS_ABORT_FAIL(13),
        CS_ABORT_TUNEMIX(14),
        CS_BUSY_PROCESSING_PREV_REQ(15),
        CS_FAIL_SXI_ERROR(16),
        CS_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE(17);

        private int value;

        private CsCallbackDetail(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static CsCallbackDetail fromValue(int typeCode) {
            for (CsCallbackDetail c : CsCallbackDetail.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum CSEventType {
        CS_OPERATION_REQ_SUCCESS(0),
        CS_OPERATION_REQ_FAIL(1),
        CS_OPERATION_NEXT_CHN_IN_PROGRESS(2),
        CS_OPERATION_NEXT_CHN_SUCCESS(3),
        CS_OPERATION_NEXT_CHN_FAIL(4),
        CS_NO_SCAN_CONTENT_AVAILABLE(5),
        CS_TRACK_METADATA_AVAILABLE(6),
        CS_ABORTED_BY_MODULE(7);

        private int value;

        private CSEventType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static CSEventType fromValue(int typeCode) {
            for (CSEventType c : CSEventType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class EvtCSData extends CObject {
        public com.sxm.sxedl.Audio.CsCallbackDetail detail;
        /** Optional */
        public Integer sidinfo;
        public com.sxm.sxedl.Audio.CSEventType type;
    }

    /**
     * See SXMAudioCallbacks::content(type = ::SXM_AUDIO_CALLBACK_CHANNEL_SCAN, ...).
     */
    public static class EvtAudioCs implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.cs";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtCSData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static class EvtContentData extends CObject {
        public int sid;
    }

    /**
     * See SXMAudioCallbacks::content(type = ::SXM_AUDIO_CALLBACK_CURRENT, ...).
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtAudioCurrent implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.current";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtContentData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static enum GzEventType {
        GZ_ENTRY_ADDED(0),
        GZ_ENTRY_REMOVED(1),
        GZ_SPORTS_LEAGUE_INFO_UPDATE_OTA(2),
        GZ_SPORTS_TEAM_INFO_UPDATE_OTA(3);

        private int value;

        private GzEventType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GzEventType fromValue(int typeCode) {
            for (GzEventType c : GzEventType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class EvtGZData extends CObject {
        /** Optional */
        public Integer leagueID;
        public com.sxm.sxedl.Audio.GzEventType type;
    }

    /**
     * See SXMAudioCallbacks::content(type = ::SXM_AUDIO_CALLBACK_GAME_ZONE, ...).
     */
    public static class EvtAudioGz implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.gz";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtGZData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static enum IREventDetail {
        IR_DETAIL_NONE(0),
        IR_FAIL_SXI_TIMEOUT(1),
        IR_LIVE_FAIL(2),
        IR_LIVE_SUCCESS(3),
        IR_PLAY_FAIL(4),
        IR_PLAY_SUCCESS(5),
        IR_PAUSE_FAIL(6),
        IR_PAUSE_SUCCESS(7),
        IR_NEXT_FAIL(8),
        IR_NEXT_SUCCESS(9),
        IR_PREV_FAIL(10),
        IR_PREV_SUCCESS(11),
        IR_JUMP_TO_START_FAIL(12),
        IR_JUMP_TO_START_SUCCESS(13),
        IR_JUMP_TO_PLAYBACK_ID_FAIL(14),
        IR_JUMP_TO_PLAYBACK_ID_SUCCESS(15),
        IR_JUMP_TO_TIME_OFFSET_FAIL(16),
        IR_JUMP_TO_TIME_OFFSET_SUCCESS(17),
        IR_JUMP_NEXT_RESUME_FAIL(18),
        IR_JUMP_NEXT_RESUME_SUCCESS(19),
        IR_JUMP_PREV_RESUME_FAIL(20),
        IR_JUMP_PREV_RESUME_SUCCESS(21),
        IR_JUMP_TO_START_RESUME_FAIL(22),
        IR_JUMP_TO_START_RESUME_SUCCESS(23),
        IR_JUMP_TO_PLAYBACK_ID_RESUME_FAIL(24),
        IR_JUMP_TO_PLAYBACK_ID_RESUME_SUCCESS(25),
        IR_JUMP_TO_TIME_OFFSET_RESUME_FAIL(26),
        IR_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS(27),
        IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE(29),
        IR_JUMP_TO_MREF_RESUME_FAIL(30),
        IR_JUMP_TO_MREF_RESUME_SUCCESS(31),
        INVALID_IR_CALLBACK_DETAIL(32);

        private int value;

        private IREventDetail(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static IREventDetail fromValue(int typeCode) {
            for (IREventDetail c : IREventDetail.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum IREventType {
        IR_LIST_NEW_ENTRY_ADDED(0),
        IR_LIST_ONE_OR_MORE_OLD_ENTRY_REMOVED(1),
        IR_LIST_NEW_ENTRY_UPDATED(2),
        IR_LIST_OLDEST_ENTRY_UPDATED(3),
        IR_CH_CHANGE_LIST_FLUSHED(4),
        IR_PLAYBACK_METADATA(5),
        IR_PLAYBACK_INFO(6),
        IR_OPERATION_SUCCESS(7),
        IR_OPERATION_FAIL(8),
        INVALID_IR_CALLBACK_TYPE(10);

        private int value;

        private IREventType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static IREventType fromValue(int typeCode) {
            for (IREventType c : IREventType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class EvtIRData extends CObject {
        /** Optional */
        public Integer curNumOfEntries;
        /** Optional */
        public com.sxm.sxedl.Audio.IREventDetail detail;
        public com.sxm.sxedl.Audio.IREventType type;
    }

    /**
     * See SXMAudioCallbacks::content(type = ::SXM_AUDIO_CALLBACK_INSTANT_REPLAY, ...).
     */
    public static class EvtAudioIr implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.ir";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtIRData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static enum LineupEventType {
        SXM_AUDIO_CALLBACK_CHANNEL_LINEUP_UPDATE_WBMD(30),
        SXM_AUDIO_CALLBACK_CHANNEL_LINEUP_PARTIAL_UPDATE_WBMD(31),
        SXM_AUDIO_CALLBACK_CHANNEL_LINEUP(32),
        SXM_AUDIO_CALLBACK_CHANNEL_REMOVED(33),
        SXM_AUDIO_CALLBACK_CHANNEL_ADDED(34),
        SXM_AUDIO_CALLBACK_CHANNEL_MODIFY(35);

        private int value;

        private LineupEventType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static LineupEventType fromValue(int typeCode) {
            for (LineupEventType c : LineupEventType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class EvtLineupData extends CObject {
        public int detail;
        public com.sxm.sxedl.Audio.LineupEventType type;
    }

    /**
     * See SXMAudioCallbacks::lineup(...).
     */
    public static class EvtAudioLineup implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.lineup";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtLineupData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static class EvtLookAheadData extends CObject {
        public int sid;
    }

    /**
     * See SXMAudioCallbacks::lookahead(type = ::SXM_AUDIO_CALLBACK_LOOKAHEAD, ...).
     */
    public static class EvtAudioLookahead implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.lookahead";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtLookAheadData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static enum NavigationEventType {
        SXM_AUDIO_CALLBACK_ERROR(0),
        SXM_AUDIO_CALLBACK_RADIO(1),
        SXM_AUDIO_CALLBACK_CATEGORY(2),
        SXM_AUDIO_CALLBACK_SUPER_CATEGORY(3),
        SXM_AUDIO_CALLBACK_CURRENT(4),
        SXM_AUDIO_CALLBACK_OTHER(5),
        SXM_AUDIO_CALLBACK_PRESET(6),
        SXM_AUDIO_CALLBACK_TRAFFIC(7),
        SXM_AUDIO_CALLBACK_SPORT_LEAGUE(8),
        SXM_AUDIO_CALLBACK_SPORT_TEAM(9),
        SXM_AUDIO_CALLBACK_EXT_CURRENT(21),
        SXM_AUDIO_CALLBACK_EXT_OTHER(22),
        SXM_AUDIO_CALLBACK_EXT_METADATA(23);

        private int value;

        private NavigationEventType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static NavigationEventType fromValue(int typeCode) {
            for (NavigationEventType c : NavigationEventType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class EvtNavigationData extends CObject {
        public int detail;
        public com.sxm.sxedl.Audio.NavigationEventType type;
    }

    /**
     * See SXMAudioCallbacks::navigation(...).
     */
    public static class EvtAudioNav implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.nav";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtNavigationData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * See SXMAudioCallbacks::content(type = ::SXM_AUDIO_CALLBACK_OTHER, ...).
     */
    public static class EvtAudioOther implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.other";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtContentData {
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
     * See callback of ::sxm_pix_start.
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtAudioPix implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.pix";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static class EvtPixRequestData extends CObject {
        public int pid;
        public int sid;
    }

    /**
     * See callback of ::sxm_pix_request(requestFilter = ::SXM_PIX_REQUEST_FILTER_ALL).
     */
    public static class EvtAudioPixRequest implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.pix.request";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtPixRequestData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static enum EvtRadioCode {
        SXM_AUDIO_RADIO_RADIO(1),
        SXM_AUDIO_RADIO_SUBS(4),
        SXM_AUDIO_RADIO_TIME(8),
        SXM_AUDIO_RADIO_DISPLAY(16),
        SXM_AUDIO_RADIO_SIGNAL(32),
        SXM_AUDIO_RADIO_EVENT(64),
        SXM_AUDIO_RADIO_MOD_TEMP_UPDATE(4096);

        private int value;

        private EvtRadioCode(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static EvtRadioCode fromValue(int typeCode) {
            for (EvtRadioCode c : EvtRadioCode.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class EvtRadioData extends CObject {
        public com.sxm.sxedl.Audio.EvtRadioCode code;
    }

    /**
     * See SXMAudioCallbacks::radio(type = ::SXM_AUDIO_CALLBACK_RADIO, ...).
     */
    public static class EvtAudioRadio implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.radio";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtRadioData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * See ::SEEK_CALLBACK_DETAIL
     */
    public static enum SeekEventDetail {
        SEEK_DETAIL_NONE(0),
        SEEK_DETAIL_GROUP_MONITOR_ID(1),
        SEEK_DETAIL_GROUP_ALL(2);

        private int value;

        private SeekEventDetail(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SeekEventDetail fromValue(int typeCode) {
            for (SeekEventDetail c : SeekEventDetail.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::SEEK_CALLBACK_TYPE
     */
    public static enum SeekEventType {
        SEEK_MATCH_FOUND(0),
        SEEK_MATCH_UPDATED(1),
        SEEK_MATCH_EXPIRED(2),
        SEEK_MATCHES_GROUP_REMOVED(3);

        private int value;

        private SeekEventType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SeekEventType fromValue(int typeCode) {
            for (SeekEventType c : SeekEventType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class EvtSeekData extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.SeekEventDetail detail;
        /** Optional */
        public Integer matchId;
        /** Optional */
        public Integer monitorId;
        public com.sxm.sxedl.Audio.SeekEventType type;
    }

    /**
     * See SXMAudioCallbacks::content(type = ::SXM_AUDIO_CALLBACK_SEEK, ...).
     */
    public static class EvtAudioSeek implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.seek";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtSeekData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static enum SfCallbackDetail {
        SF_DETAIL_NONE(0),
        SF_FAIL_SXI_TIMEOUT(1),
        SF_CONFIG_SUCCESS(2),
        SF_CONFIG_SUCCESS_ONE_OR_MORE_SID_OUTSIDE_RANGE(3),
        SF_CONFIG_SUCCESS_ONE_OR_MORE_SID_NOT_VALID_SF_SID(4),
        SF_CONFIG_SUCCESS_SF_ON_PLAING_SID_NOT_IN_SID_LIST(5),
        SF_FLASH_EVENT_PLAYBACK_START_SUCCESS(6),
        SF_FLASH_EVENT_PLAYBACK_START_FAIL(7),
        SF_FLASH_EVENT_REMAIN_ON_CHANNEL_SUCCESS(8),
        SF_FLASH_EVENT_REMAIN_ON_CHANNEL_FAIL(9),
        SF_FLASH_EVENT_PLAYBACK_ABORT_SUCCESS(10),
        SF_FLASH_EVENT_PLAYBACK_ABORT_FAIL(11),
        SF_FLASH_EVENT_INVALID_FLASH_EVENT_ID(12),
        SF_LIVE_SUCCESS(14),
        SF_LIVE_FAIL(15),
        SF_PLAY_SUCCESS(16),
        SF_PLAY_FAIL(17),
        SF_PAUSE_SUCCESS(18),
        SF_PAUSE_FAIL(19),
        SF_NEXT_SUCCESS(20),
        SF_NEXT_FAIL(21),
        SF_PREV_SUCCESS(22),
        SF_PREV_FAIL(23),
        SF_JUMP_TO_START_SUCCESS(24),
        SF_JUMP_TO_START_FAIL(25),
        SF_JUMP_TO_TIME_OFFSET_SUCCESS(26),
        SF_JUMP_TO_TIME_OFFSET_FAIL(27),
        SF_JUMP_NEXT_RESUME_SUCCESS(28),
        SF_JUMP_NEXT_RESUME_FAIL(29),
        SF_JUMP_PREV_RESUME_SUCCESS(30),
        SF_JUMP_PREV_RESUME_FAIL(31),
        SF_JUMP_TO_START_RESUME_SUCCESS(32),
        SF_JUMP_TO_START_RESUME_FAIL(33),
        SF_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS(34),
        SF_JUMP_TO_TIME_OFFSET_RESUME_FAIL(35),
        SF_BUSY_PROCESSING_PREV_REQ(36),
        SF_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE(37);

        private int value;

        private SfCallbackDetail(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SfCallbackDetail fromValue(int typeCode) {
            for (SfCallbackDetail c : SfCallbackDetail.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum SfEventType {
        SF_SERVICE_CONFIG_SUCCESS(0),
        SF_SERVICE_CONFIG_FAIL(1),
        SF_OPERATION_REQ_SUCCESS(2),
        SF_OPERATION_REQ_FAIL(3),
        SF_PLAYBACK_INFO(4),
        SF_PLAYBACK_METADATA(5),
        SF_SPORTS_FLASH_EVENT_ADDED(6),
        SF_SPORTS_FLASH_EVENT_REMOVED(7),
        SF_SPORTS_FLASH_EVENT_PLAYED(8),
        SF_MODE_SUSPENDED_CH_UNAVAILABLE(9),
        SF_SPORTS_FLASH_PLAYBACK_MODE_EXITED(10),
        SF_SPORTS_LEAGUE_TABLES_OTA_UPDATE(11),
        SF_SPORTS_TEAM_TABLES_OTA_UPDATE(12),
        SF_ENTRY_ADDED(13),
        SF_ENTRY_REMOVED(14),
        SF_CALLBACK_TYPE_INVALID(15);

        private int value;

        private SfEventType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SfEventType fromValue(int typeCode) {
            for (SfEventType c : SfEventType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class EvtSFData extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.SfCallbackDetail detail;
        /** Optional */
        public Integer eventid;
        /** Optional */
        public Integer leaguebroadcastid;
        /** Optional */
        public Integer sid;
        public com.sxm.sxedl.Audio.SfEventType type;
    }

    /**
     * See SXMAudioCallbacks::content(type = ::SXM_AUDIO_CALLBACK_SPORTS_FLASH, ...).
     */
    public static class EvtAudioSf implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.sf";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtSFData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static enum StatusMonitorItem {
        ; // empty enum
        private int value;

        private StatusMonitorItem(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static StatusMonitorItem fromValue(int typeCode) {
            for (StatusMonitorItem c : StatusMonitorItem.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class EvtAudioSmonData extends CObject {
        public com.sxm.sxedl.Audio.StatusMonitorItem statusMonitorItem;
    }

    /**
     * See SXMAudioCallbacks::smon(type = ::SXM_AUDIO_CALLBACK_SMON, ...).
     */
    public static class EvtAudioSmon implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.smon";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtAudioSmonData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static enum StatusCode {
        SXE_STARTING(0),
        SXE_STARTED(1),
        SXE_STOPPING(2),
        SXE_STOPPED(3),
        SXE_ERROR(4);

        private int value;

        private StatusCode(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static StatusCode fromValue(int typeCode) {
            for (StatusCode c : StatusCode.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class EvtStatusData extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.AudioErrno audioErrno;
        public com.sxm.sxedl.Audio.StatusCode code;
        /** Optional */
        public com.sxm.sxedl.Audio.SXMError err;
    }

    /**
     * Audio status.
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtAudioStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtStatusData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static enum TmCallbackDetail {
        TM_DETAIL_NONE(0),
        TM_CH_DEFINE_FAIL(1),
        TM_CH_DEFINE_SUCCESS(2),
        TM_CH_UNDEFINE_FAIL(3),
        TM_CH_UNDEFINE_SUCCESS(4),
        TM_FAIL_SXI_TIMEOUT(5),
        TM_REQ_FAIL_NOT_IN_TM_MODE(6),
        TM_CHANNEL_SELECT_FAIL(7),
        TM_CHANNEL_SELECT_SUCCESS(8),
        TM_PLAY_FAIL(9),
        TM_PLAY_SUCCESS(10),
        TM_LIVE_FAIL(11),
        TM_LIVE_SUCCESS(12),
        TM_PAUSE_FAIL(13),
        TM_PAUSE_SUCCESS(14),
        TM_NEXT_FAIL(15),
        TM_NEXT_SUCCESS(16),
        TM_PREV_FAIL(17),
        TM_PREV_SUCCESS(18),
        TM_JUMP_TO_START_FAIL(19),
        TM_JUMP_TO_START_SUCCESS(20),
        TM_CALLBACK_RESERVED1(21),
        TM_CALLBACK_RESERVED2(22),
        TM_JUMP_TO_TIME_OFFSET_FAIL(23),
        TM_JUMP_TO_TIME_OFFSET_SUCCESS(24),
        TM_JUMP_NEXT_RESUME_FAIL(25),
        TM_JUMP_NEXT_RESUME_SUCCESS(26),
        TM_JUMP_PREV_RESUME_FAIL(27),
        TM_JUMP_PREV_RESUME_SUCCESS(28),
        TM_JUMP_TO_START_RESUME_FAIL(29),
        TM_JUMP_TO_START_RESUME_SUCCESS(30),
        TM_CALLBACK_RESERVED3(31),
        TM_CALLBACK_RESERVED4(32),
        TM_JUMP_TO_TIME_OFFSET_RESUME_FAIL(33),
        TM_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS(34),
        TM_INVALID_TUNE_MIX_CHANNEL(35),
        TM_BUSY_PROCESSING_PREV_REQ(36),
        TM_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE(37),
        INVALID_TM_CALLBACK_DETAIL(42);

        private int value;

        private TmCallbackDetail(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static TmCallbackDetail fromValue(int typeCode) {
            for (TmCallbackDetail c : TmCallbackDetail.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum TMEventType {
        TM_LIST_NEW_ENTRY_ADDED(0),
        TM_LIST_ONE_OR_MORE_OLD_ENTRY_REMOVED(1),
        TM_LIST_NEW_ENTRY_UPDATED(2),
        TM_LIST_OLDEST_ENTRY_UPDATED(3),
        TM_IR_LIST_FLUSHED(4),
        TM_PLAYBACK_METADATA(5),
        TM_PLAYBACK_INFO(6),
        TM_MODE_SUSPENDED_CH_UNAVAILABLE(7),
        TM_OPERATION_SUCCESS(8),
        TM_OPERATION_FAIL(9),
        TM_CALLBACK_TYPE_INVALID(10);

        private int value;

        private TMEventType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static TMEventType fromValue(int typeCode) {
            for (TMEventType c : TMEventType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class EvtTMData extends CObject {
        /** Optional */
        public Integer curNumOfEntries;
        public com.sxm.sxedl.Audio.TmCallbackDetail detail;
        public com.sxm.sxedl.Audio.TMEventType type;
    }

    /**
     * See SXMAudioCallbacks::content(type = ::SXM_AUDIO_CALLBACK_TUNE_MIX, ...).
     */
    public static class EvtAudioTm implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.tm";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtTMData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtAudioAmt.class,
        EvtAudioAtu.class,
        EvtAudioCritical.class,
        EvtAudioCs.class,
        EvtAudioCurrent.class,
        EvtAudioGz.class,
        EvtAudioIr.class,
        EvtAudioLineup.class,
        EvtAudioLookahead.class,
        EvtAudioNav.class,
        EvtAudioOther.class,
        EvtAudioPix.class,
        EvtAudioPixRequest.class,
        EvtAudioRadio.class,
        EvtAudioSeek.class,
        EvtAudioSf.class,
        EvtAudioSmon.class,
        EvtAudioStatus.class,
        EvtAudioTm.class
    };
}
