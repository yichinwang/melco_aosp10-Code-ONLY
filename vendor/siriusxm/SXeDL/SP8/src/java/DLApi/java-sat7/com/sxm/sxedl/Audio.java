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
        AUDIO_MODE_TWN_ACTIVE(5),
        AUDIO_MODE_TS_ACTIVE(6),
        AUDIO_MODE_CS_ACTIVE(7);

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
     * See SXMIgsImageClass.
     */
    public static enum IgsImageClass {
        SXM_IMAGE_CATEGORY(0),
        SXM_IMAGE_CHANNEL(1);

        private int value;

        private IgsImageClass(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static IgsImageClass fromValue(int typeCode) {
            for (IgsImageClass c : IgsImageClass.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See SXMIgsImageType.
     */
    public static enum ImageType {
        SXM_IGS_PRIMARY(0),
        SXM_IGS_SECONDARY(1),
        SXM_IGS_BACKGROUND(2),
        SXM_IGS_UNKNOWN(3);

        private int value;

        private ImageType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ImageType fromValue(int typeCode) {
            for (ImageType c : ImageType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * SXMIgsImageId.
     */
    public static class IgsImageId extends CObject {
        public int ref_id;
        /** Optional */
        public Integer rev_num;
        /** Optional */
        public Integer seq_num;
        public com.sxm.sxedl.Audio.IgsImageClass sxmClass;
        public com.sxm.sxedl.Audio.ImageType type;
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
     * See SXMIgsImage.
     */
    public static class IgsImage extends CObject {
        /** Optional */
        public Integer id;
        public com.sxm.sxedl.Audio.IgsImageClass imageClass;
        public com.sxm.sxedl.Audio.IgsImageId imageID;
        public com.sxm.sxedl.Audio.Image img;
    }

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
     * 
     */
    public static enum EpgRecordingOption {
        EPG_PROGRAM_RECORD_UNDEFINED(0),
        EPG_PROGRAM_RECORD_NONE(1),
        EPG_PROGRAM_RECORD_RESTRICTED(2),
        EPG_PROGRAM_RECORD_APPROVED(3),
        EPG_PROGRAM_RECORD_ALWAYS(4);

        private int value;

        private EpgRecordingOption(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static EpgRecordingOption fromValue(int typeCode) {
            for (EpgRecordingOption c : EpgRecordingOption.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class EpgProgramFlags extends CObject {
        /** Optional */
        public Boolean featured;
        /** Optional */
        public Boolean highlighted;
        /** Optional */
        public Boolean live;
        /** Optional */
        public Boolean new_this;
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
     * See ::SXMEPGProgram.
     */
    public static class EPGProgram extends CObject {
        public int duration;
        public com.sxm.sxedl.Audio.EpgRecordingOption eRecordingOption;
        public com.sxm.sxedl.Audio.EpgProgramFlags flags;
        public String lpname;
        public int original_air_date;
        public String pdesc;
        public int program_id;
        public String sdesc;
        public int series_id;
        public int sid;
        public String spname;
        public com.sxm.sxedl.Audio.Time start_time;
        public int[] topic;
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
        public com.sxm.sxedl.Audio.IgsImage background;
        public com.sxm.sxedl.Audio.ChannelBas c;
        /** Optional */
        public com.sxm.sxedl.Audio.IgsImage logo;
        public com.sxm.sxedl.Audio.Pad p;
        /** Optional */
        public com.sxm.sxedl.Audio.PixImage pix;
        /** Optional */
        public com.sxm.sxedl.Audio.EPGProgram program;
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
        public Boolean freetoair;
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
        public com.sxm.sxedl.Audio.IgsImage background;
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
        /** Optional */
        public Boolean programNeeded;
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
        public com.sxm.sxedl.Audio.IgsImage background;
        public com.sxm.sxedl.Audio.Channel channel;
        /** Optional */
        public com.sxm.sxedl.Audio.IgsImage logo;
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
        /** Optional */
        public Boolean programNeeded;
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
        /** Optional */
        public com.sxm.sxedl.Audio.EPGProgram program;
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
        public com.sxm.sxedl.Audio.IgsImage background;
        public com.sxm.sxedl.Audio.Channel c;
        public com.sxm.sxedl.Audio.TrackIdStatus is;
        /** Optional */
        public com.sxm.sxedl.Audio.IgsImage logo;
        public com.sxm.sxedl.Audio.Pad p;
        /** Optional */
        public com.sxm.sxedl.Audio.PixImage pix;
        /** Optional */
        public com.sxm.sxedl.Audio.EPGProgram program;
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
     * See SXMReplay.
     */
    public static class Replay extends CObject {
        public int duration;
        public int id;
        public int position;
        public int state;
        public int timeb;
        public int timer;
        public int times;
        public int tracks;
    }

    /**
     * See IR_CUR_PLAYBACK_PROGRESS_INFO_STRUCT.
     */
    public static class CurPlaybackProgressInfo extends CObject {
        public com.sxm.sxedl.Audio.Replay r;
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
        IC_SEEK_END(41);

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
     * See SXMEvent.
     */
    public static class Event extends CObject {
        public int code;
        public int[] data;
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
     * See SXMLinkExtendedStats
     */
    public static class LinkExtendedStats extends CObject {
        public int audio_count;
        public int chksum_error;
        public int data_count;
        public int data_error;
        public int drop_bytes;
        public int keep_alive_count;
        public int len_error;
        public int link_count;
        public int link_error;
        public int seq_error;
        public int sxi_count;
        public int sxi_error;
        public int type_error;
    }

    /**
     * See SXMLink
     */
    public static class Link extends CObject {
        public int audio_drop;
        public int audio_sent;
        public int ctimeout;
        public int data_drop;
        public int data_sent;
        /** Optional */
        public com.sxm.sxedl.Audio.LinkExtendedStats ext_status;
    }
    /**
     * Calls ::sxm_sxi_extract_link.
     * @param output See SXMLink
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractLink(com.sxm.sxedl.Audio.Link output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXMPackage and ::SXM8Package.
     */
    public static class Package extends CObject {
        /** Optional */
        public int[] buffer;
    }
    /**
     * Calls ::sxm_audio_extract_package.
     * @param output See ::SXMPackage and ::SXM8Package.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractPackage(com.sxm.sxedl.Audio.Package output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Unpacked bitmask of module capabilities. Field 'rawValue' contains packed bitmask from SXe.
     */
    public static class Capabilites extends CObject {
        public boolean advIR;
        public boolean expSmartFavs;
        public boolean extended;
        public boolean ipAuth;
        public boolean ir;
        public int rawValue;
        public boolean recording;
        public boolean slave;
    }

    /**
     * See ::SXMRadio.
     */
    public static class Radio extends CObject {
        public int[] bb_rev;
        public int blen;
        public com.sxm.sxedl.Audio.Capabilites cap;
        public int[] hdec_rev;
        public int[] hw_rev;
        public int max_smf;
        public int max_sptfl;
        public int max_tmix;
        public int max_twnow;
        public int[] rf_rev;
        public int[] spl_rev;
        public int[] sw_rev;
        public int[] sxi_rev;
        public int[] type;
    }
    /**
     * Calls ::sxm_audio_extract_radio.
     * @param output See ::SXMRadio.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError extractRadio(com.sxm.sxedl.Audio.Radio output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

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
        public Integer aim1;
        /** Optional */
        public Integer aim2;
        /** Optional */
        public Integer antenna;
        /** Optional */
        public Boolean audio_presence;
        /** Optional */
        public Integer bars;
        /** Optional */
        public Integer bitrate;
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
        public int day;
        public int extended_status;
        public String id;
        public int ivsm_id;
        public int month;
        public String phone;
        public int reason;
        public int status;
        public String text;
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
        public com.sxm.sxedl.Audio.Package pkg;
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
     * Parameter for Audio::igsGetGraphic.
     */
    public static class IgsIn extends CObject {
        public int id;
        public com.sxm.sxedl.Audio.IgsImageClass imageClass;
        public com.sxm.sxedl.Audio.ImageType imageType;
    }
    /**
     * Calls ::sxm_igs_get_graphic.
     * @param input Parameter for Audio::igsGetGraphic.
     * @param output See SXMIgsImage.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError igsGetGraphic(com.sxm.sxedl.Audio.IgsIn input, com.sxm.sxedl.Audio.IgsImage output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_igs_get_graphic.
     * @param input SXMIgsImageId.
     * @param output See SXMIgsImage.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError igsGetGraphicByRef(com.sxm.sxedl.Audio.IgsImageId input, com.sxm.sxedl.Audio.IgsImage output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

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
     * Calls ::sxm_igs_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError igsStatus(com.sxm.sxedl.Audio.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DataBaseVersion extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_igs_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError igsVersion(com.sxm.sxedl.Audio.DataBaseVersion output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum IrReqType {
        IR_LIVE(0),
        IR_PLAY(1),
        IR_PAUSE(2),
        IR_NEXT(3),
        IR_PREV(4),
        IR_JUMP_TO_START(5),
        IR_JUMP_TO_PLAYBACK_ID(6),
        IR_JUMP_TO_TIME_OFFSET(7),
        IR_JUMP_NEXT_RESUME(8),
        IR_JUMP_PREV_RESUME(9),
        IR_JUMP_TO_START_RESUME(10),
        IR_JUMP_TO_PLAYBACK_ID_RESUME(11),
        IR_JUMP_TO_TIME_OFFSET_RESUME(12),
        IR_JUMP_TO_MREF(13),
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
        IR_REQ_FAIL_SERVICE_NOT_RUNNING_OK(1),
        IR_REQ_FAIL_PROBLEM_QUEUEING_REQUEST(2),
        IR_REQ_FAIL_CUR_CH_INVALID_FOR_REQ(3),
        IR_REQ_FAIL_NOT_SUPPORTED(4);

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
     * See IR_CUR_CHANNEL_INFO_STRUCT.
     */
    public static class IrCurChannelInfo extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.AudioChannelObject irChannelObj;
    }
    /**
     * Calls ::sxm_ir_extract_ir_channel.
     * @param output See IR_CUR_CHANNEL_INFO_STRUCT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError irExtractChannel(com.sxm.sxedl.Audio.IrCurChannelInfo output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See SXMReplayInfo.
     */
    public static class ReplayInfo extends CObject {
        public int buffer;
        public int fromLivePoiontToEndOfBufSec;
        public int newest_dur;
        public int newest_id;
        public int oldest_dur;
        public int oldest_id;
        public int state;
        public int toLivePointSec;
    }
    /**
     * Calls ::sxm_ir_extract_cur_ir_buffer_info.
     * @param output See SXMReplayInfo.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError irExtractCurIrBufferInfo(com.sxm.sxedl.Audio.ReplayInfo output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum IrListSpecifierDirection {
        TOWARD_NEWEST_FROM_PLAYBACK_ID(0),
        TOWARD_OLDEST_FROM_PLAYBACK_ID(1),
        PLAYBACK_ID_NOT_USED(2);

        private int value;

        private IrListSpecifierDirection(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static IrListSpecifierDirection fromValue(int typeCode) {
            for (IrListSpecifierDirection c : IrListSpecifierDirection.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum IrListEntrySpecifierLocation {
        OLDEST(0),
        NEWEST(1),
        USE_PLAYBACK_ID(2);

        private int value;

        private IrListEntrySpecifierLocation(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static IrListEntrySpecifierLocation fromValue(int typeCode) {
            for (IrListEntrySpecifierLocation c : IrListEntrySpecifierLocation.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * Parameter for Audio::irExtractIrList and Audio::tmExtractIrList methods.
     */
    public static class IrExtractListIn extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.IrListSpecifierDirection getDirection;
        /** Optional */
        public Integer playbackId;
        public com.sxm.sxedl.Audio.IrListEntrySpecifierLocation startEntry;
    }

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
     * @param input Parameter for Audio::irExtractIrList and Audio::tmExtractIrList methods.
     * @param output Output of Audio::irExtractIrList Audio::tmExtractIrList method.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError irExtractIrList(com.sxm.sxedl.Audio.IrExtractListIn input, com.sxm.sxedl.Audio.IrExtractListOut output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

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
     * Calls ::sxm_pix_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError pixStatus(com.sxm.sxedl.Audio.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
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
     * Calls ::sxm_sxi_global_preset_version.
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
        SEEK_MON_TMI_TEAM_BCAST_ID(3),
        SEEK_MON_TMI_MARKET_BCAST_ID(4);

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
    public static class SeekMonRepTmis extends CObject {
        /** Optional */
        public Boolean isAlbumName;
        /** Optional */
        public Boolean isArtistId;
        /** Optional */
        public Boolean isContentInfo;
        /** Optional */
        public Boolean isLeagueBcastId;
        /** Optional */
        public Boolean isMarketBcastId;
        /** Optional */
        public Boolean isShowId;
        /** Optional */
        public Boolean isSongId;
        /** Optional */
        public Boolean isSportsBcastBias;
        /** Optional */
        public Boolean isTeamBcastIds;
    }

    /**
     * 
     */
    public static class SeekMonDefParam extends CObject {
        public int monId;
        public com.sxm.sxedl.Audio.SeekMonTmiEnum monTmi;
        public int[] monValuesList;
        public com.sxm.sxedl.Audio.SeekMonRepTmis repTmiFlags;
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
     * See ::SXMAudioSetCategoryObject
     */
    public static class AudioSetCategoryObject extends CObject {
        public String catl;
        public int[] sids;
    }

    /**
     * 
     */
    public static class AudioSetCategoryParam extends CObject {
        public int id;
        public com.sxm.sxedl.Audio.AudioSetCategoryObject set;
    }
    /**
     * Calls ::sxm_audio_set_category.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError setCategory(com.sxm.sxedl.Audio.AudioSetCategoryParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_audio_set_lock.
     * @param input Sets lock object
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError setLock(com.sxm.sxedl.Audio.AudioLockObject input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
        public com.sxm.sxedl.Audio.IgsImage background;
        public com.sxm.sxedl.Audio.Channel c;
        public com.sxm.sxedl.Audio.TrackIdStatus is;
        /** Optional */
        public com.sxm.sxedl.Audio.IgsImage logo;
        public com.sxm.sxedl.Audio.Pad p;
        /** Optional */
        public com.sxm.sxedl.Audio.PixImage pix;
        /** Optional */
        public com.sxm.sxedl.Audio.EPGProgram program;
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
        public com.sxm.sxedl.Audio.Replay r;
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
        SXI_FLASH_EVENT_ALERT(0),
        SXI_FLASH_EVENT_EXPIRY(1),
        SXI_FLASH_EVENT_PLAYED(2);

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
        public int channel;
        public int chattr;
        public int eventdata;
        public int eventid;
        public String namel;
        public String namem;
        public String names;
        public int pid;
        public int sid;
        public com.sxm.sxedl.Audio.FlashEventStatus status;
        public int type;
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
     * Audio start params.
     */
    public static class AudioStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
        /** Optional */
        public Boolean igs;
        /** Optional */
        public Boolean pix;
        /** Optional */
        public Boolean preferLineupEvents;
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
    public static enum ChangeType {
        SXI_MONITOR_DISABLED(0),
        SXI_MONITOR_ENABLED(1),
        SXI_MONITOR_ALL_DISABLED(2);

        private int value;

        private ChangeType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ChangeType fromValue(int typeCode) {
            for (ChangeType c : ChangeType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum StatusMonitorItem {
        SXI_MONITOR_SIGNAL_STATUS(0),
        SXI_MONITOR_ANTENNA_AIMING(3),
        SXI_MONITOR_DECODER_BITRATE(11),
        SXI_MONITOR_SIGNAL(12),
        SXI_MONITOR_OVERLAY_SIGNAL(13),
        SXI_MONITOR_MODULE_VERSION(14),
        SXI_MONITOR_GPS_DATA(16),
        SXI_MONITOR_LINK_INFO(17),
        SXI_MONITOR_SCAN_AVAILABLE_ITEMS(18),
        SXI_MONITOR_AUDIO_PRESENCE(19);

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
    public static class StatusMonitorIn extends CObject {
        public com.sxm.sxedl.Audio.ChangeType changeType;
        public com.sxm.sxedl.Audio.StatusMonitorItem[] monitors;
    }
    /**
     * Calls ::sxm_sxi_status_mon.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError statusMonitor(com.sxm.sxedl.Audio.StatusMonitorIn input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
    public static class SubNotificationCalcIn extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.Subscription s;
        /** Optional */
        public Integer sn_state;
        /** Optional */
        public com.sxm.sxedl.Audio.Time sxmtime;
    }

    /**
     * See SXMSubscriptionNotification.
     */
    public static class SubscriptionNotification extends CObject {
        public String longmessage;
        public String longphone;
        public String shortmessage;
        public String shortphone;
    }

    /**
     * 
     */
    public static class SubNotificationCalcOut extends CObject {
        public com.sxm.sxedl.Audio.SubscriptionNotification sn;
        public int sn_state;
    }
    /**
     * Calls ::sxm_sub_notification_calc.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError subNotificationCalc(com.sxm.sxedl.Audio.SubNotificationCalcIn input, com.sxm.sxedl.Audio.SubNotificationCalcOut output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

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
        TM_JUMP_TO_PLAYBACK_ID(6),
        TM_JUMP_TO_TIME_OFFSET(7),
        TM_JUMP_NEXT_RESUME(8),
        TM_JUMP_PREV_RESUME(9),
        TM_JUMP_TO_START_RESUME(10),
        TM_JUMP_TO_PLAYBACK_ID_RESUME(11),
        TM_JUMP_TO_TIME_OFFSET_RESUME(12),
        TM_JUMP_TO_MREF(13),
        TM_JUMP_TO_MREF_RESUME(14);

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
        public int tmChNumber;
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
     * 
     */
    public static class TmChannelTune extends CObject {
        public int tmChNumber;
    }
    /**
     * Calls ::sxm_tm_channel_tune.
     */
    public com.sxm.sxedl.Audio.TmReqStatusCode tmChannelTune(com.sxm.sxedl.Audio.TmChannelTune input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class TmChannelUndefine extends CObject {
        public int tmChNumber;
    }
    /**
     * Calls ::sxm_tm_channel_undefine.
     */
    public com.sxm.sxedl.Audio.TmReqStatusCode tmChannelUndefine(com.sxm.sxedl.Audio.TmChannelUndefine input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
        public com.sxm.sxedl.Audio.IgsImage background;
        public com.sxm.sxedl.Audio.Channel c;
        public com.sxm.sxedl.Audio.TrackIdStatus is;
        /** Optional */
        public com.sxm.sxedl.Audio.IgsImage logo;
        public com.sxm.sxedl.Audio.Pad p;
        /** Optional */
        public com.sxm.sxedl.Audio.PixImage pix;
        /** Optional */
        public com.sxm.sxedl.Audio.EPGProgram program;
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
        public com.sxm.sxedl.Audio.Replay r;
    }
    /**
     * Calls ::sxm_tm_extract_cur_playback_progress_info.
     * @param output See TM_CUR_PLAYBACK_PROGRESS_INFO_STRUCT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError tmExtractCurPlaybackProgressInfo(com.sxm.sxedl.Audio.TmCurPlaybackProgressInfo output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_tm_get_list_entry_count and ::sxm_tm_extract_ir_list.
     * @param input Parameter for Audio::irExtractIrList and Audio::tmExtractIrList methods.
     * @param output Output of Audio::irExtractIrList Audio::tmExtractIrList method.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError tmExtractIrList(com.sxm.sxedl.Audio.IrExtractListIn input, com.sxm.sxedl.Audio.IrExtractListOut output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class OverridesIn extends CObject {
        public int chnum;
    }

    /**
     * 
     */
    public static class OverrideObject extends CObject {
        public int chnum;
        public com.sxm.sxedl.Audio.Overrides overrides;
    }
    /**
     * Calls ::sxm_tm_get_overrides.
     */
    public com.sxm.sxedl.Audio.TmReqStatusCode tmGetOverrides(com.sxm.sxedl.Audio.OverridesIn input, com.sxm.sxedl.Audio.OverrideObject output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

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
     */
    public com.sxm.sxedl.Audio.TmReqStatusCode tmSetOverrides(com.sxm.sxedl.Audio.OverrideObject input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class TrafficVersion extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_sxi_global_traffic_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError trafficVersion(com.sxm.sxedl.Audio.TrafficVersion output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum TsReqType {
        TS_START_SCAN_SF(0),
        TS_START_SCAN_SF_MUSIC_ONLY(1),
        TS_STOP_SCAN(2),
        TS_ABORT_SCAN(3),
        TS_SKIP_BACK(4),
        TS_SKIP_FORWARD(5),
        TS_SKIP_OPPOSITE_TO_SCAN_DIR(6);

        private int value;

        private TsReqType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static TsReqType fromValue(int typeCode) {
            for (TsReqType c : TsReqType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class TsOpReq extends CObject {
        public com.sxm.sxedl.Audio.TsReqType reqType;
    }

    /**
     * 
     */
    public static enum TsReqStatusCode {
        TS_REQ_SUCCESS(0),
        TS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM(1),
        TS_REQ_FAIL_SERVICE_NOT_RUNNING_OK(2),
        TS_REQ_FAIL_SERVICE_NOT_CONFIGURED(3),
        TS_REQ_FAIL_PROBLEM_QUEUEING_REQUEST(4),
        TS_REQ_FAIL_NOT_SUPPORTED(5);

        private int value;

        private TsReqStatusCode(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static TsReqStatusCode fromValue(int typeCode) {
            for (TsReqStatusCode c : TsReqStatusCode.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }
    /**
     * Calls ::sxm_ts_issue_op_req.
     */
    public com.sxm.sxedl.Audio.TsReqStatusCode ts(com.sxm.sxedl.Audio.TsOpReq input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class TsConfigureIn extends CObject {
        public int playSeconds;
        public int[] sidList;
    }
    /**
     * Calls ::sxm_ts_configure.
     */
    public com.sxm.sxedl.Audio.TsReqStatusCode tsConfigure(com.sxm.sxedl.Audio.TsConfigureIn input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * See TS_CUR_TRACK_META_INFO_STRUCT.
     */
    public static class TsCurTrackMetaInfo extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.IgsImage background;
        public com.sxm.sxedl.Audio.Channel c;
        public com.sxm.sxedl.Audio.TrackIdStatus is;
        /** Optional */
        public com.sxm.sxedl.Audio.IgsImage logo;
        public com.sxm.sxedl.Audio.Pad p;
        /** Optional */
        public com.sxm.sxedl.Audio.PixImage pix;
        /** Optional */
        public com.sxm.sxedl.Audio.EPGProgram program;
    }
    /**
     * Calls ::sxm_ts_extract_cur_track_meta_info.
     * @param output See TS_CUR_TRACK_META_INFO_STRUCT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError tsExtractCurTrackMetaInfo(com.sxm.sxedl.Audio.TsCurTrackMetaInfo output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_ts_get_overrides.
     * @param output Unpacked bitmask of SXe overrides
     */
    public com.sxm.sxedl.Audio.TsReqStatusCode tsGetOverrides(com.sxm.sxedl.Audio.Overrides output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_ts_set_overrides.
     * @param input Unpacked bitmask of SXe overrides
     */
    public com.sxm.sxedl.Audio.TsReqStatusCode tsSetOverrides(com.sxm.sxedl.Audio.Overrides input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
     * 
     */
    public static enum TwnReqType {
        TWN_BULLETIN_PLAYBACK_START(0),
        TWN_BULLETIN_PLAYBACK_ABORT(1),
        TWN_PLAY(2),
        TWN_PAUSE(3),
        TWN_NEXT(4),
        TWN_PREV(5),
        TWN_JUMP_TO_START(6),
        TWN_JUMP_TO_TIME_OFFSET(7),
        TWN_JUMP_NEXT_RESUME(8),
        TWN_JUMP_PREV_RESUME(9),
        TWN_JUMP_TO_START_RESUME(10),
        TWN_JUMP_TO_TIME_OFFSET_RESUME(11);

        private int value;

        private TwnReqType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static TwnReqType fromValue(int typeCode) {
            for (TwnReqType c : TwnReqType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class TwnOpReq extends CObject {
        public com.sxm.sxedl.Audio.TwnReqType reqType;
        /** Optional */
        public Integer timeOffset;
    }

    /**
     * 
     */
    public static enum TwnReqStatusCode {
        TWN_REQ_SUCCESS(0),
        TWN_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM(1),
        TWN_REQ_FAIL_SERVICE_NOT_RUNNING_OK(2),
        TWN_REQ_FAIL_SERVICE_NOT_CONFIGURED(3),
        TWN_REQ_FAIL_NO_BULLETIN_AVAILABLE(4),
        TWN_REQ_FAIL_PROBLEM_QUEUEING_REQUEST(5),
        TWN_REQ_FAIL_NOT_SUPPORTED(6);

        private int value;

        private TwnReqStatusCode(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static TwnReqStatusCode fromValue(int typeCode) {
            for (TwnReqStatusCode c : TwnReqStatusCode.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }
    /**
     * Calls ::sxm_twn_issue_op_req.
     */
    public com.sxm.sxedl.Audio.TwnReqStatusCode twn(com.sxm.sxedl.Audio.TwnOpReq input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class TwnConfigureIn extends CObject {
        /** Optional */
        public Integer marketBroadcastId;
    }
    /**
     * Calls ::sxm_twn_configure. If TwnConfigureIn.marketBroadcastId is not passed in, ::sxm_twn_configure will be called with ::TWN_CONFIGURE_MARKET_BROADCAST_ID_NONE.
     */
    public com.sxm.sxedl.Audio.TwnReqStatusCode twnConfigure(com.sxm.sxedl.Audio.TwnConfigureIn input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static enum TwnBulletinStatusCode {
        NO_BULLETIN_AVAILABLE(0),
        NEW_BULLETN_AVAILABLE(1),
        PLAYED_BULLETIN_AVAILABLE(2);

        private int value;

        private TwnBulletinStatusCode(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static TwnBulletinStatusCode fromValue(int typeCode) {
            for (TwnBulletinStatusCode c : TwnBulletinStatusCode.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See TWN_BULLETIN_STATUS.
     */
    public static class TwnExtractBulletinStatus extends CObject {
        public com.sxm.sxedl.Audio.TwnBulletinStatusCode status;
    }
    /**
     * Calls ::sxm_twn_begin, ::sxm_twn_extract_bulletin_status and ::sxm_twn_end.
     * @param output See TWN_BULLETIN_STATUS.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError twnExtractBulletinStatus(com.sxm.sxedl.Audio.TwnExtractBulletinStatus output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See TWN_CUR_PLAYBACK_META_INFO_STRUCT.
     */
    public static class TwnCurPlaybackMetaInfo extends CObject {
        /** Optional */
        public com.sxm.sxedl.Audio.IgsImage background;
        public com.sxm.sxedl.Audio.Channel c;
        public com.sxm.sxedl.Audio.TrackIdStatus is;
        /** Optional */
        public com.sxm.sxedl.Audio.IgsImage logo;
        public com.sxm.sxedl.Audio.Pad p;
        /** Optional */
        public com.sxm.sxedl.Audio.PixImage pix;
        /** Optional */
        public com.sxm.sxedl.Audio.EPGProgram program;
    }
    /**
     * Calls ::sxm_twn_begin, ::sxm_twn_extract_cur_playback_meta_info and ::sxm_twn_end.
     * @param output See TWN_CUR_PLAYBACK_META_INFO_STRUCT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError twnExtractCurPlaybackMetaInfo(com.sxm.sxedl.Audio.TwnCurPlaybackMetaInfo output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See TWN_CUR_PLAYBACK_PROGRESS_INFO_STRUCT.
     */
    public static class TwnCurPlaybackProgressInfo extends CObject {
        public com.sxm.sxedl.Audio.Replay r;
    }
    /**
     * Calls ::sxm_twn_begin, ::sxm_twn_extract_cur_playback_progress_info and ::sxm_twn_end.
     * @param output See TWN_CUR_PLAYBACK_PROGRESS_INFO_STRUCT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError twnExtractCurPlaybackProgressInfo(com.sxm.sxedl.Audio.TwnCurPlaybackProgressInfo output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class TwnMarketsIdList extends CObject {
        public int[] markets;
    }
    /**
     * Calls ::sxm_twn_begin, ::sxm_twn_extract_market_id_count, ::sxm_twn_extract_market_id_list and ::sxm_twn_end.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError twnExtractMarketIdList(com.sxm.sxedl.Audio.TwnMarketsIdList output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class TwnMarketNameExtractParam extends CObject {
        public int marketId;
    }

    /**
     * 
     */
    public static class TwnMarketName extends CObject {
        public String name;
    }
    /**
     * Calls ::sxm_twn_begin, ::sxm_twn_extract_market_name and ::sxm_twn_end.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError twnExtractMarketName(com.sxm.sxedl.Audio.TwnMarketNameExtractParam input, com.sxm.sxedl.Audio.TwnMarketName output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_twn_get_overrides.
     * @param output Unpacked bitmask of SXe overrides
     */
    public com.sxm.sxedl.Audio.TwnReqStatusCode twnGetOverrides(com.sxm.sxedl.Audio.Overrides output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_twn_set_overrides.
     * @param input Unpacked bitmask of SXe overrides
     */
    public com.sxm.sxedl.Audio.TwnReqStatusCode twnSetOverrides(com.sxm.sxedl.Audio.Overrides input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * See SXMTraffic.
     */
    public static class Traffic extends CObject {
        public String abbr;
        public String full;
        public int id;
    }

    /**
     * 
     */
    public static class TrafficMarkets extends CObject {
        public com.sxm.sxedl.Audio.Traffic[] markets;
    }
    /**
     * Calls ::sxm_twn_begin, ::sxm_twn_extract_market_id_count, ::sxm_twn_extract_market_info and ::sxm_twn_end.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Audio.SXMError twnTrafficMarkets(com.sxm.sxedl.Audio.TrafficMarkets output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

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
        AMT_TWN_MODE_ENTERED(8),
        AMT_TWN_MODE_EXITED(9),
        AMT_TS_MODE_ENTERED(10),
        AMT_TS_MODE_EXITED(11),
        AMT_CS_MODE_ENTERED(12),
        AMT_CS_MODE_EXITED(13);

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
        CS_STOP_SUCCESS(4),
        CS_ABORT_SUCCESS(5),
        CS_SKIP_FORWARD_SUCCESS(6),
        CS_SKIP_BACK_SUCCESS(7),
        CS_BUSY_PROCESSING_PREV_REQ(8),
        CS_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE(9);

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
        CS_NO_SCAN_CONTENT_AVAILABLE(2),
        CS_TRACK_METADATA_AVAILABLE(3),
        CS_ABORTED_BY_MODULE(4),
        CS_SERVICE_STOPPED(5);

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
        GZ_SPORTS_TEAM_INFO_UPDATE_OTA(3),
        GZ_SERVICE_STOPPED(4);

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
    public static class DsStatusEvent extends CObject {
        /** Optional */
        public Integer param;
        /** Optional */
        public Integer type;
    }

    /**
     * See callback of ::sxm_igs_start.
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtAudioIgs implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.igs";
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
    public static class EvtIgsRequestData extends CObject {
        public int id;
        public com.sxm.sxedl.Audio.IgsImageClass sxmClass;
        public com.sxm.sxedl.Audio.ImageType type;
    }

    /**
     * See callback of ::sxm_igs_request.
     */
    public static class EvtAudioIgsRequest implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.igs.request";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtIgsRequestData {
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
        IR_LIVE_SUCCESS(2),
        IR_PLAY_SUCCESS(3),
        IR_PAUSE_SUCCESS(4),
        IR_NEXT_SUCCESS(5),
        IR_PREV_SUCCESS(6),
        IR_JUMP_TO_START_SUCCESS(7),
        IR_JUMP_TO_PLAYBACK_ID_SUCCESS(8),
        IR_JUMP_TO_TIME_OFFSET_SUCCESS(9),
        IR_JUMP_NEXT_RESUME_SUCCESS(10),
        IR_JUMP_PREV_RESUME_SUCCESS(11),
        IR_JUMP_TO_START_RESUME_SUCCESS(12),
        IR_JUMP_TO_PLAYBACK_ID_RESUME_SUCCESS(13),
        IR_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS(14),
        IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE(15),
        IR_JUMP_TO_MREF_FAIL(16),
        IR_JUMP_TO_MREF_SUCCESS(17),
        IR_JUMP_TO_MREF_RESUME_FAIL(18),
        IR_JUMP_TO_MREF_RESUME_SUCCESS(19);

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
        IR_SERVICE_STOPPED(9);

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
        SXM_AUDIO_CALLBACK_CHANNEL_LINEUP_UPDATE_WBMD(34),
        SXM_AUDIO_CALLBACK_CHANNEL_LINEUP_PARTIAL_UPDATE_WBMD(35),
        SXM_AUDIO_CALLBACK_CHANNEL_LINEUP(36),
        SXM_AUDIO_CALLBACK_CHANNEL_REMOVED(37),
        SXM_AUDIO_CALLBACK_CHANNEL_ADDED(38),
        SXM_AUDIO_CALLBACK_CHANNEL_MODIFY(39);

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
        SXM_AUDIO_CALLBACK_EXT_CURRENT(22),
        SXM_AUDIO_CALLBACK_EXT_OTHER(23),
        SXM_AUDIO_CALLBACK_EXT_METADATA(24);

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
        SXM_AUDIO_RADIO_PACKAGE(2),
        SXM_AUDIO_RADIO_SUBS(4),
        SXM_AUDIO_RADIO_TIME(8),
        SXM_AUDIO_RADIO_DISPLAY(16),
        SXM_AUDIO_RADIO_SIGNAL(32),
        SXM_AUDIO_RADIO_EVENT(64);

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
        SEEK_DETAIL_GROUP_ALL(2),
        SEEK_DETAIL_GC(3);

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
        SEEK_MATCHES_GROUP_REMOVED(3),
        SEEK_SERVICE_STOPPED(4);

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
        SF_FLASH_EVENT_PLAYBACK_START_SUCCESS(3),
        SF_FLASH_EVENT_PLAYBACK_START_FAIL(4),
        SF_FLASH_EVENT_REMAIN_ON_CHANNEL_SUCCESS(5),
        SF_FLASH_EVENT_PLAYBACK_ABORT_SUCCESS(6),
        SF_FLASH_EVENT_INVALID_FLASH_EVENT_ID(7),
        SF_LIVE_SUCCESS(8),
        SF_PLAY_SUCCESS(9),
        SF_PAUSE_SUCCESS(10),
        SF_NEXT_SUCCESS(11),
        SF_PREV_SUCCESS(12),
        SF_JUMP_TO_START_SUCCESS(13),
        SF_JUMP_TO_TIME_OFFSET_SUCCESS(14),
        SF_JUMP_NEXT_RESUME_SUCCESS(15),
        SF_JUMP_PREV_RESUME_SUCCESS(16),
        SF_JUMP_TO_START_RESUME_SUCCESS(17),
        SF_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS(18),
        SF_BUSY_PROCESSING_PREV_REQ(19),
        SF_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE(20);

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
        SF_SERVICE_STOPPED(15);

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
        TM_CH_UNDEFINE_SUCCESS(3),
        TM_FAIL_SXI_TIMEOUT(4),
        TM_CHANNEL_SELECT_FAIL(5),
        TM_CHANNEL_SELECT_SUCCESS(6),
        TM_PLAY_SUCCESS(7),
        TM_LIVE_SUCCESS(8),
        TM_PAUSE_SUCCESS(9),
        TM_NEXT_SUCCESS(10),
        TM_PREV_SUCCESS(11),
        TM_JUMP_TO_START_SUCCESS(12),
        TM_JUMP_TO_PLAYBACK_ID_SUCCESS(13),
        TM_JUMP_TO_TIME_OFFSET_SUCCESS(14),
        TM_JUMP_NEXT_RESUME_SUCCESS(15),
        TM_JUMP_PREV_RESUME_SUCCESS(16),
        TM_JUMP_TO_START_RESUME_SUCCESS(17),
        TM_JUMP_TO_PLAYBACK_ID_RESUME_SUCCESS(18),
        TM_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS(19),
        TM_INVALID_TUNE_MIX_CHANNEL(20),
        TM_BUSY_PROCESSING_PREV_REQ(21),
        TM_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE(22),
        TM_JUMP_TO_MREF_FAIL(23),
        TM_JUMP_TO_MREF_SUCCESS(24),
        TM_JUMP_TO_MREF_RESUME_FAIL(25),
        TM_JUMP_TO_MREF_RESUME_SUCCESS(26);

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
        TM_SERVICE_STOPPED(10);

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
        /** Optional */
        public Integer secondaryId;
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

    /**
     * 
     */
    public static enum TsCallbackDetail {
        TS_DETAIL_NONE(0),
        TS_FAIL_SXI_TIMEOUT(1),
        TS_START_SUCCESS(2),
        TS_START_FAIL(3),
        TS_STOP_SUCCESS(4),
        TS_ABORT_SUCCESS(5),
        TS_SKIP_FORWARD_SUCCESS(6),
        TS_SKIP_BACK_SUCCESS(7),
        TS_SKIP_OPP_DIR_SUCCESS(8),
        TS_BUSY_PROCESSING_PREV_REQ(9),
        TS_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE(10);

        private int value;

        private TsCallbackDetail(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static TsCallbackDetail fromValue(int typeCode) {
            for (TsCallbackDetail c : TsCallbackDetail.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum TsEventType {
        TS_SERVICE_CONFIG_SUCCESS(0),
        TS_SERVICE_CONFIG_FAIL(1),
        TS_OPERATION_REQ_SUCCESS(2),
        TS_OPERATION_REQ_FAIL(3),
        TS_TRACK_METADATA_AVAILABLE(4),
        TS_TRACK_COUNT_AVAILABLE(5),
        TS_ABORTED_BY_MODULE(6),
        TS_SERVICE_STOPPED(7);

        private int value;

        private TsEventType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static TsEventType fromValue(int typeCode) {
            for (TsEventType c : TsEventType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class EvtTSData extends CObject {
        public com.sxm.sxedl.Audio.TsCallbackDetail detail;
        /** Optional */
        public Integer sid;
        /** Optional */
        public Integer tracks;
        public com.sxm.sxedl.Audio.TsEventType type;
    }

    /**
     * See SXMAudioCallbacks::content(type = ::SXM_AUDIO_CALLBACK_TUNE_SCAN, ...).
     */
    public static class EvtAudioTs implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.ts";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtTSData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static enum TwnCallbackDetail {
        TWN_DETAIL_NONE(0),
        TWN_FAIL_SXI_TIMEOUT(1),
        TWN_BULLETIN_START_SUCCESS(2),
        TWN_BULLETIN_START_FAIL(3),
        TWN_BULLETIN_ABORT_SUCCESS(4),
        TWN_PLAY_SUCCESS(5),
        TWN_PAUSE_SUCCESS(6),
        TWN_NEXT_SUCCESS(7),
        TWN_PREV_SUCCESS(8),
        TWN_JUMP_TO_START_SUCCESS(9),
        TWN_JUMP_TO_TIME_OFFSET_SUCCESS(10),
        TWN_JUMP_NEXT_RESUME_SUCCESS(11),
        TWN_JUMP_PREV_RESUME_SUCCESS(12),
        TWN_JUMP_TO_START_RESUME_SUCCESS(13),
        TWN_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS(14),
        TWN_BUSY_PROCESSING_PREV_REQ(15),
        TWN_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE(16);

        private int value;

        private TwnCallbackDetail(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static TwnCallbackDetail fromValue(int typeCode) {
            for (TwnCallbackDetail c : TwnCallbackDetail.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum TwnEventType {
        TWN_SERVICE_CONFIG_SUCCESS(0),
        TWN_SERVICE_CONFIG_FAIL(1),
        TWN_OPERATION_REQ_SUCCESS(2),
        TWN_OPERATION_REQ_FAIL(3),
        TWN_PLAYBACK_INFO(4),
        TWN_PLAYBACK_METADATA(5),
        TWN_BULLETIN_STATUS_UPDATE(6),
        TWN_BULLETIN_MODE_EXITED(7),
        TWN_TRAFFIC_AND_WETHER_TABLES_OTA_UPDATE(8),
        TWN_SERVICE_STOPPED(9);

        private int value;

        private TwnEventType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static TwnEventType fromValue(int typeCode) {
            for (TwnEventType c : TwnEventType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class EvtTWNData extends CObject {
        public com.sxm.sxedl.Audio.TwnCallbackDetail detail;
        public com.sxm.sxedl.Audio.TwnEventType type;
    }

    /**
     * See SXMAudioCallbacks::content(type = ::SXM_AUDIO_CALLBACK_TRAFF_AND_WEATHER, ...).
     */
    public static class EvtAudioTwn implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.audio.twn";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtTWNData {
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
        EvtAudioIgs.class,
        EvtAudioIgsRequest.class,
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
        EvtAudioTm.class,
        EvtAudioTs.class,
        EvtAudioTwn.class
    };
}
