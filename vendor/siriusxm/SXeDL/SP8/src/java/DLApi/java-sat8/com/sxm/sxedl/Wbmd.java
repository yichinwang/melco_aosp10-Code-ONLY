/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Wbmd {

    static final String SERVICE_NAME = "wbmd";

    /**
     * See input params of ::sxm_wbmd_act_extract().
     */
    public static class WbmdActExtractParam extends CObject {
        public int mRef;
    }

    /**
     * See ::SXM_WBMD_ACT.
     */
    public static class WbmdAct extends CObject {
        /** Optional */
        public Integer actionCode;
        /** Optional */
        public String actionParam0;
        /** Optional */
        public String actionParam1;
        /** Optional */
        public String actionParam2;
        /** Optional */
        public String actionParam3;
        /** Optional */
        public String actionParam4;
        /** Optional */
        public String actionParam5;
        /** Optional */
        public String actionParam6;
        /** Optional */
        public String actionParam7;
        /** Optional */
        public Integer mRef;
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
     * Calls ::sxm_wbmd_act_extract
     * @param input See input params of ::sxm_wbmd_act_extract().
     * @param output See ::SXM_WBMD_ACT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractAct(com.sxm.sxedl.Wbmd.WbmdActExtractParam input, com.sxm.sxedl.Wbmd.WbmdAct output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See input params of ::sxm_wbmd_act_count_for_list_extract(), ::sxm_wbmd_act_list_extract().
     */
    public static class WbmdActListExtractParam extends CObject {
        /** Optional */
        public Integer count;
        public int sid;
    }

    /**
     * See output data of ::sxm_wbmd_act_count_for_list_extract(), ::sxm_wbmd_act_list_extract().
     */
    public static class WbmdActExtractListResult extends CObject {
        /** Optional */
        public Integer maxCount;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdAct[] retList;
    }
    /**
     * Calls ::sxm_wbmd_act_count_for_list_extract, ::sxm_wbmd_act_list_extract. Caller may limit number of items to extract by passing WbmdActListExtractParam::count value
     * @param input See input params of ::sxm_wbmd_act_count_for_list_extract(), ::sxm_wbmd_act_list_extract().
     * @param output See output data of ::sxm_wbmd_act_count_for_list_extract(), ::sxm_wbmd_act_list_extract().
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractActList(com.sxm.sxedl.Wbmd.WbmdActListExtractParam input, com.sxm.sxedl.Wbmd.WbmdActExtractListResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdExtractAudioCategoryIn extends CObject {
        public int catId;
        /** Optional */
        public Boolean subscribedOnly;
    }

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
        public com.sxm.sxedl.Wbmd.ImageDesc desc;
        public com.sxm.sxedl.Wbmd.ImageFormat format;
        /** Optional */
        public Integer size;
    }

    /**
     * See ::SXMBcatImage.
     */
    public static class BcatImage extends CObject {
        public int iId;
        public com.sxm.sxedl.Wbmd.BCatImageType iType;
        public int iVer;
        public com.sxm.sxedl.Wbmd.Image img;
    }

    /**
     * See ::SXM_WBMD_SIDLIST.
     */
    public static class WbmdSidList extends CObject {
        /** Optional */
        public Integer sid;
    }

    /**
     * See ::SXM_WBMD_CAT.
     */
    public static class WbmdCat extends CObject {
        /** Optional */
        public String catDesc;
        /** Optional */
        public Integer catId;
        /** Optional */
        public String catName;
        /** Optional */
        public String catShortName;
        /** Optional */
        public String catTxt1;
        /** Optional */
        public Integer listOrder;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdSidList[] sidList;
    }

    /**
     * See ::SXMAudioCategoryObjectWbmd.
     */
    public static class WbmdAudioCategoryObject extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.BcatImage bcatImage;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdCat catInfo;
    }
    /**
     * Calls ::sxm_audio_extract_category_wbmd
     * @param output See ::SXMAudioCategoryObjectWbmd.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractAudioCategory(com.sxm.sxedl.Wbmd.WbmdExtractAudioCategoryIn input, com.sxm.sxedl.Wbmd.WbmdAudioCategoryObject output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdExtractAudioCategoryListIn extends CObject {
        /** Optional */
        public Boolean subscribedOnly;
    }

    /**
     * See ::SXM_WBMD_ALL_CAT.
     */
    public static class WbmdAllCat extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdCat[] cat;
    }

    /**
     * See ::SXMAudioCategoryListWbmd.
     */
    public static class WbmdAudioCategoryList extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdAllCat catList;
    }
    /**
     * Calls ::sxm_audio_extract_category_list_wbmd
     * @param output See ::SXMAudioCategoryListWbmd.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractAudioCategoryList(com.sxm.sxedl.Wbmd.WbmdExtractAudioCategoryListIn input, com.sxm.sxedl.Wbmd.WbmdAudioCategoryList output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::logoBckgndTypes
     */
    public static enum CclogoBckgndTypes {
        SXM_CCLOGO_BCKGND_LIGHT(0),
        SXM_CCLOGO_BCKGND_DARK(1);

        private int value;

        private CclogoBckgndTypes(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static CclogoBckgndTypes fromValue(int typeCode) {
            for (CclogoBckgndTypes c : CclogoBckgndTypes.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class WbmdExtractAudioChannelIn extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.CclogoBckgndTypes bckgnd;
        public int sid;
        /** Optional */
        public Boolean subscribedOnly;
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
        public com.sxm.sxedl.Wbmd.Image img;
        public com.sxm.sxedl.Wbmd.CclogoTypes type;
    }

    /**
     * See ::SXM_WBMD_AFLAGS_BITS.
     */
    public static class WbmdChannelAttributes extends CObject {
        /** Optional */
        public Boolean disallowIRNav;
        /** Optional */
        public Boolean unsupported;
    }

    /**
     * See ::SXM_WBMD_CHANNEL_ENTRY.
     */
    public static class WbmdChannelEntry extends CObject {
        /** Optional */
        public int[] aff2;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdChannelAttributes aflags;
        /** Optional */
        public Integer chnConType;
        /** Optional */
        public String chnDesc;
        /** Optional */
        public Integer chnListOrder;
        /** Optional */
        public String chnName;
        /** Optional */
        public Integer chnNum;
        /** Optional */
        public Integer chnPopularity;
        /** Optional */
        public String chnShortDesc;
        /** Optional */
        public String chnShortName;
        /** Optional */
        public String chnTxt1;
        /** Optional */
        public Integer iRNavClass;
        /** Optional */
        public Integer lang;
        /** Optional */
        public Integer playOnSelect;
        /** Optional */
        public Integer primaryCat;
        /** Optional */
        public Integer sid;
        /** Optional */
        public Integer xL;
    }

    /**
     * See ::SXM_WBMD_CHANNEL_HEADER.
     */
    public static class WbmdChannelHeader extends CObject {
        /** Optional */
        public Integer backSkipDur;
        /** Optional */
        public Boolean freeToAir;
        /** Optional */
        public Integer fwdSkipDur;
        /** Optional */
        public Integer maxBackSkip;
        /** Optional */
        public Integer maxFwdSkip;
        /** Optional */
        public Integer maxLovedSongCount;
        /** Optional */
        public Integer maxLovedSongsDur;
        /** Optional */
        public int[] recommendationValues;
    }

    /**
     * See ::SXMAudioChannelObjectWbmd.
     */
    public static class WbmdAudioChannelObject extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.ChannelAttr attr;
        /** Optional */
        public com.sxm.sxedl.Wbmd.CcLogoImage catLogo;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdChannelEntry chEntry;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdChannelHeader chHeader;
        /** Optional */
        public com.sxm.sxedl.Wbmd.CcLogoImage chanLogo;
        /** Optional */
        public com.sxm.sxedl.Wbmd.CcLogoImage scatLogo;
    }
    /**
     * Calls ::sxm_audio_extract_channel_wbmd
     * @param output See ::SXMAudioChannelObjectWbmd.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractAudioChannel(com.sxm.sxedl.Wbmd.WbmdExtractAudioChannelIn input, com.sxm.sxedl.Wbmd.WbmdAudioChannelObject output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdExtractAudioChannelListIn extends CObject {
        /** Optional */
        public Integer category;
        /** Optional */
        public Boolean subscribedOnly;
    }

    /**
     * See ::SXMAttribInfo.
     */
    public static class WbmdChannelAttrInfo extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.ChannelAttr attr;
    }

    /**
     * See ::SXM_WBMD_CHANNEL.
     */
    public static class WbmdChannel extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdChannelEntry[] chn;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdChannelHeader header;
    }

    /**
     * See ::SXMAudioChannelListWbmd.
     */
    public static class WbmdAudioChannelList extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdChannelAttrInfo[] attribInfo;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdChannel channelInfo;
    }
    /**
     * Calls ::sxm_audio_extract_channel_list_wbmd
     * @param output See ::SXMAudioChannelListWbmd.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractAudioChannelList(com.sxm.sxedl.Wbmd.WbmdExtractAudioChannelListIn input, com.sxm.sxedl.Wbmd.WbmdAudioChannelList output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdExtractAudioContentIn extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.CclogoBckgndTypes bckgnd;
        public int sid;
        /** Optional */
        public Boolean subscribedSidOnlyFiter;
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
        public com.sxm.sxedl.Wbmd.SportsBias bflag;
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
        public com.sxm.sxedl.Wbmd.MusicProgram music;
        /** Optional */
        public com.sxm.sxedl.Wbmd.OtherProgram other;
        /** Optional */
        public com.sxm.sxedl.Wbmd.SportsProgram sports;
        /** Optional */
        public com.sxm.sxedl.Wbmd.TrafficProgram traffic;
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
        public com.sxm.sxedl.Wbmd.Pid dpid;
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
        public com.sxm.sxedl.Wbmd.PixImageClass imageClass;
        public com.sxm.sxedl.Wbmd.Image img;
        public int pid;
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
     * See ::SXMAudioContentObjectWbmd.
     */
    public static class WbmdAudioContentObject extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdAudioChannelObject ch;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdCut cut;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdCut cutLA;
        /** Optional */
        public com.sxm.sxedl.Wbmd.PixImage pix;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdProgram prog;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdProgram progLA;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdSegment seg;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdSegment segLA;
    }
    /**
     * Calls ::sxm_audio_extract_content_wbmd
     * @param output See ::SXMAudioContentObjectWbmd.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractAudioContent(com.sxm.sxedl.Wbmd.WbmdExtractAudioContentIn input, com.sxm.sxedl.Wbmd.WbmdAudioContentObject output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdExtractAudioNowPlayContentIn extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.CclogoBckgndTypes bckgnd;
    }
    /**
     * Calls ::sxm_audio_extract_now_playing_content_wbmd
     * @param output See ::SXMAudioContentObjectWbmd.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractAudioNowPlayContent(com.sxm.sxedl.Wbmd.WbmdExtractAudioNowPlayContentIn input, com.sxm.sxedl.Wbmd.WbmdAudioContentObject output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdExtractAudioSuperCategoryIn extends CObject {
        public int superCatId;
    }

    /**
     * See ::SXM_WBMD_CATLIST.
     */
    public static class WbmdCatList extends CObject {
        /** Optional */
        public Integer catId;
        /** Optional */
        public String catTxt1;
    }

    /**
     * See ::SXM_WBMD_SUPERCAT.
     */
    public static class WbmdSuperCat extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdCatList[] catList;
        /** Optional */
        public Integer listOrder;
        /** Optional */
        public String superCatDesc;
        /** Optional */
        public Integer superCatId;
        /** Optional */
        public String superCatName;
        /** Optional */
        public String superCatShortName;
        /** Optional */
        public String superCatTxt1;
    }

    /**
     * See ::SXMAudioSuperCategoryObjectWbmd.
     */
    public static class WbmdAudioSuperCategoryObject extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdSuperCat superCatInfo;
    }
    /**
     * Calls ::sxm_audio_extract_super_category_wbmd
     * @param output See ::SXMAudioSuperCategoryObjectWbmd.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractAudioSuperCategory(com.sxm.sxedl.Wbmd.WbmdExtractAudioSuperCategoryIn input, com.sxm.sxedl.Wbmd.WbmdAudioSuperCategoryObject output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXM_WBMD_ALL_SUPERCAT.
     */
    public static class WbmdAllSuperCat extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdSuperCat[] cat;
    }

    /**
     * See ::SXMAudioSuperCategoryListWbmd.
     */
    public static class WbmdAudioSuperCategoryList extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdAllSuperCat superCatList;
    }
    /**
     * Calls ::sxm_audio_extract_super_category_list_wbmd
     * @param output See ::SXMAudioSuperCategoryListWbmd.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractAudioSuperCategoryList(com.sxm.sxedl.Wbmd.WbmdAudioSuperCategoryList output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdCatExtractParam extends CObject {
        public int catId;
    }
    /**
     * Calls ::sxm_wbmd_cat_extract
     * @param output See ::SXM_WBMD_CAT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractCat(com.sxm.sxedl.Wbmd.WbmdCatExtractParam input, com.sxm.sxedl.Wbmd.WbmdCat output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_wbmd_cat_all_extract
     * @param output See ::SXM_WBMD_ALL_CAT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractCatAll(com.sxm.sxedl.Wbmd.WbmdAllCat output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXMWbmdtableState.
     */
    public static enum WbmdTableState {
        SXM_WBMD_TABLE_STATE_NOT_AVAIL(0),
        SXM_WBMD_TABLE_STATE_COLLECTING(1),
        SXM_WBMD_TABLE_STATE_AVAIL(2);

        private int value;

        private WbmdTableState(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static WbmdTableState fromValue(int typeCode) {
            for (WbmdTableState c : WbmdTableState.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::SXM_WBMD_VER_CAT.
     */
    public static class WbmdVerCat extends CObject {
        public com.sxm.sxedl.Wbmd.WbmdTableState catMemTabState;
        public int catMemTabVer;
        public com.sxm.sxedl.Wbmd.WbmdTableState catTabState;
        public int catTabVer;
    }
    /**
     * Calls ::sxm_wbmd_cat_ver_extract
     * @param output See ::SXM_WBMD_VER_CAT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractCatVersion(com.sxm.sxedl.Wbmd.WbmdVerCat output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_wbmd_ch_all_extract
     * @param output See ::SXM_WBMD_CHANNEL.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractChAll(com.sxm.sxedl.Wbmd.WbmdChannel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdChExtractEntryChParam extends CObject {
        /** Optional */
        public Integer ch;
    }
    /**
     * Calls ::sxm_wbmd_ch_entry_extract_ch
     * @param output See ::SXM_WBMD_CHANNEL_ENTRY.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractChEntryCh(com.sxm.sxedl.Wbmd.WbmdChExtractEntryChParam input, com.sxm.sxedl.Wbmd.WbmdChannelEntry output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdExtractChEntryListParam extends CObject {
        /** Optional */
        public int[] idsList;
    }

    /**
     * See ::SXM_WBMD_CHANNEL_ENTRY.
     */
    public static class WbmdChannelEntryList extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdChannelEntry[] chn;
    }
    /**
     * Calls ::sxm_wbmd_ch_entry_chlist_extract
     * @param output See ::SXM_WBMD_CHANNEL_ENTRY.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractChEntryChanlist(com.sxm.sxedl.Wbmd.WbmdExtractChEntryListParam input, com.sxm.sxedl.Wbmd.WbmdChannelEntryList output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdChExtractEntrySidParam extends CObject {
        /** Optional */
        public Integer sid;
    }
    /**
     * Calls ::sxm_wbmd_ch_entry_extract_sid
     * @param output See ::SXM_WBMD_CHANNEL_ENTRY.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractChEntrySid(com.sxm.sxedl.Wbmd.WbmdChExtractEntrySidParam input, com.sxm.sxedl.Wbmd.WbmdChannelEntry output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_wbmd_ch_entry_sidlist_extract
     * @param output See ::SXM_WBMD_CHANNEL_ENTRY.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractChEntrySidlist(com.sxm.sxedl.Wbmd.WbmdExtractChEntryListParam input, com.sxm.sxedl.Wbmd.WbmdChannelEntryList output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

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
     * 
     */
    public static enum ChanSortBy {
        SORT_SIDNUM(0),
        SORT_CHNUM(1);

        private int value;

        private ChanSortBy(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ChanSortBy fromValue(int typeCode) {
            for (ChanSortBy c : ChanSortBy.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class WbmdExtractChSortSidlistParam extends CObject {
        public int catId;
        /** Optional */
        public com.sxm.sxedl.Wbmd.Overrides overrides;
        /** Optional */
        public int[] sidList;
        public com.sxm.sxedl.Wbmd.ChanSortBy sort;
    }
    /**
     * Calls ::sxm_wbmd_ch_entry_sort_sidnum_sidlist_extract, ::sxm_wbmd_ch_entry_sort_chnum_sidlist_extract
     * @param output See ::SXM_WBMD_CHANNEL.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractChEntrySortSidlist(com.sxm.sxedl.Wbmd.WbmdExtractChSortSidlistParam input, com.sxm.sxedl.Wbmd.WbmdChannel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_wbmd_ch_header_extract
     * @param output See ::SXM_WBMD_CHANNEL_HEADER.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractChHeader(com.sxm.sxedl.Wbmd.WbmdChannelHeader output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXM_WBMD_VER_CH.
     */
    public static class WbmdVerCh extends CObject {
        public com.sxm.sxedl.Wbmd.WbmdTableState chTabState;
        public int chTabVer;
    }
    /**
     * Calls ::sxm_wbmd_ch_ver_extract
     * @param output See ::SXM_WBMD_VER_CH.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractChVersion(com.sxm.sxedl.Wbmd.WbmdVerCh output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXM_WBMD_ID
     */
    public static class WbmdId extends CObject {
        /** Optional */
        public Integer catId;
        /** Optional */
        public Integer chnNum;
        /** Optional */
        public Integer sid;
        /** Optional */
        public Integer wAttr;
    }

    /**
     * See ::SXM_WBMD_CHANNEL_ATTR.
     */
    public static class WbmdChanAttr extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdChannelHeader header;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdId[] wbmdId;
    }
    /**
     * Calls ::sxm_wbmd_ch_wattr_sort_sidnum_sidlist_extract, ::sxm_wbmd_ch_wattr_sort_chnum_sidlist_extract
     * @param output See ::SXM_WBMD_CHANNEL_ATTR.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractChWattrSortSidlist(com.sxm.sxedl.Wbmd.WbmdExtractChSortSidlistParam input, com.sxm.sxedl.Wbmd.WbmdChanAttr output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdCutExtractParam extends CObject {
        public int mRef;
    }
    /**
     * Calls ::sxm_wbmd_cut_extract
     * @param output See ::SXM_WBMD_CUT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractCut(com.sxm.sxedl.Wbmd.WbmdCutExtractParam input, com.sxm.sxedl.Wbmd.WbmdCut output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdCutExtractListParam extends CObject {
        /** Optional */
        public Integer count;
        public int sid;
    }

    /**
     * 
     */
    public static class WbmdCutExtractListResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdCut[] retList;
    }
    /**
     * Calls ::sxm_wbmd_cut_count_for_list_extract, ::sxm_wbmd_cut_list_extract. Caller may limit number of items to extract by passing WbmdCutExtractListParam::count value
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractCutList(com.sxm.sxedl.Wbmd.WbmdCutExtractListParam input, com.sxm.sxedl.Wbmd.WbmdCutExtractListResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::CACHE_TYPE_SPECIFIER.
     */
    public static enum WbmdCacheTypeSpecifier {
        SXM_TRIGGER_CACHE(0),
        SXM_ARM_CACHE(1),
        SXM_NOW_PLAY_CACHE(2),
        SXM_NON_ACTION_CACHE_TYPE_MAX(3),
        SXM_ACTION_ARM_CACHE(4),
        SXM_ACTION_TRIGGER_CACHE(5);

        private int value;

        private WbmdCacheTypeSpecifier(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static WbmdCacheTypeSpecifier fromValue(int typeCode) {
            for (WbmdCacheTypeSpecifier c : WbmdCacheTypeSpecifier.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class WbmdCutNotificationExtractParam extends CObject {
        public int mRef;
        public com.sxm.sxedl.Wbmd.WbmdCacheTypeSpecifier type;
    }

    /**
     * 
     */
    public static enum WbmdMrefType {
        SXM_CUT_MREF_TYPE(0),
        SXM_SEG_MREF_TYPE(1),
        SXM_PGM_MREF_TYPE(2),
        SXM_ACT_MREF_TYPE(3);

        private int value;

        private WbmdMrefType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static WbmdMrefType fromValue(int typeCode) {
            for (WbmdMrefType c : WbmdMrefType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::SXM_WBMD_MREF_NOTIFICATION.
     */
    public static class WbmdMrefNotification extends CObject {
        /** Optional */
        public Boolean clear;
        /** Optional */
        public Boolean ephemeral;
        /** Optional */
        public Boolean live;
        /** Optional */
        public Integer mRef;
        public com.sxm.sxedl.Wbmd.WbmdMrefType mrefType;
        /** Optional */
        public Integer offset;
        /** Optional */
        public Boolean playPoint;
        public int sid;
    }
    /**
     * Calls ::sxm_wbmd_cut_notification_extract
     * @param output See ::SXM_WBMD_MREF_NOTIFICATION.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractCutNotification(com.sxm.sxedl.Wbmd.WbmdCutNotificationExtractParam input, com.sxm.sxedl.Wbmd.WbmdMrefNotification output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdCutNotBySidExtractParam extends CObject {
        public int sid;
        public com.sxm.sxedl.Wbmd.WbmdCacheTypeSpecifier type;
    }
    /**
     * Calls ::sxm_wbmd_cut_not_extract_by_sid
     * @param output See ::SXM_WBMD_MREF_NOTIFICATION.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractCutNotificationBySid(com.sxm.sxedl.Wbmd.WbmdCutNotBySidExtractParam input, com.sxm.sxedl.Wbmd.WbmdMrefNotification output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdEvtExtractParam extends CObject {
        public int evtId;
    }

    /**
     * See ::SXM_WBMD_EVT.
     */
    public static class WbmdEvt extends CObject {
        /** Optional */
        public String evtGroup;
        /** Optional */
        public Integer evtId;
        /** Optional */
        public Integer evtLeagueID;
        /** Optional */
        public String evtTitle;
        /** Optional */
        public int[] mRef;
    }
    /**
     * Calls ::sxm_wbmd_evt_extract
     * @param output See ::SXM_WBMD_EVT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractEvt(com.sxm.sxedl.Wbmd.WbmdEvtExtractParam input, com.sxm.sxedl.Wbmd.WbmdEvt output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXM_WBMD_ALL_EVT.
     */
    public static class WbmdEvtAll extends CObject {
        public com.sxm.sxedl.Wbmd.WbmdEvt[] evt;
    }
    /**
     * Calls ::sxm_wbmd_evt_all_extract
     * @param output See ::SXM_WBMD_ALL_EVT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractEvtAll(com.sxm.sxedl.Wbmd.WbmdEvtAll output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXM_WBMD_EXT_CHANNEL_ENTRY.
     */
    public static class WbmdExtChannelEntry extends CObject {
        /** Optional */
        public Integer categoryId;
        /** Optional */
        public String chnDesc;
        /** Optional */
        public Integer chnListOrder;
        /** Optional */
        public String chnName;
        /** Optional */
        public Integer chnNum;
        /** Optional */
        public String chnSDesc;
        /** Optional */
        public String chnShortName;
        /** Optional */
        public String chnTxt1;
        /** Optional */
        public Integer eSid;
        /** Optional */
        public Integer lang;
    }

    /**
     * See ::SXM_WBMD_EXT_CHANNEL.
     */
    public static class WbmdExtChannel extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdExtChannelEntry[] chn;
    }
    /**
     * Calls ::sxm_wbmd_ext_ch_all_extract
     * @param output See ::SXM_WBMD_EXT_CHANNEL.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractExtChAll(com.sxm.sxedl.Wbmd.WbmdExtChannel output) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * See ::SXM_WBMD_VER_EXT_CH.
     */
    public static class WbmdVerExtCh extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdTableState extChTabState;
        /** Optional */
        public Integer extChTabVer;
    }
    /**
     * Calls ::sxm_wbmd_ext_ch_ver_extract
     * @param output See ::SXM_WBMD_VER_EXT_CH.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractExtChVersion(com.sxm.sxedl.Wbmd.WbmdVerExtCh output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXM_EXT_EXTRACT_FILTER.
     */
    public static enum WbmdExtExtractFilterType {
        SXM_WBMD_EXT_EXTRACT_FILTER_NONE(0),
        SXM_WBMD_EXT_EXTRACT_FILTER_PLAYTIME(1),
        SXM_WBMD_EXT_EXTRACT_FILTER_ESID(2),
        SXM_WBMD_EXT_EXTRACT_FILTER_ESID_AND_PLAYTIME(3),
        SXM_WBMD_EXT_EXTRACT_FILTER_NEW(4),
        SXM_WBMD_EXT_EXTRACT_FILTER_NEW_PLAYTIME(5),
        SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID(6),
        SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID_AND_PLAYTIME(7);

        private int value;

        private WbmdExtExtractFilterType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static WbmdExtExtractFilterType fromValue(int typeCode) {
            for (WbmdExtExtractFilterType c : WbmdExtExtractFilterType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See input params of ::sxm_wbmd_ext_pg_count_for_list_extract(), ::sxm_wbmd_ext_pg_list_extract(), ::sxm_wbmd_ext_cut_count_for_list_extract(), ::sxm_wbmd_ext_cut_list_extract().
     */
    public static class WbmdExtListExtractParam extends CObject {
        /** Optional */
        public Integer count;
        /** Optional */
        public Integer eSid;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdExtExtractFilterType extExtractFilter;
        /** Optional */
        public Integer playTime;
    }

    /**
     * See ::SXM_WBMD_EXT_CUT.
     */
    public static class WbmdExtCut extends CObject {
        /** Optional */
        public String album;
        /** Optional */
        public String artist;
        /** Optional */
        public Integer artistID;
        /** Optional */
        public com.sxm.sxedl.Wbmd.Pid dpid;
        /** Optional */
        public Integer eSid;
        /** Optional */
        public String info;
        /** Optional */
        public Integer pid;
        /** Optional */
        public Integer playPoint;
        /** Optional */
        public Integer playTime;
        /** Optional */
        public String score;
        /** Optional */
        public String song;
    }

    /**
     * See output data of ::sxm_wbmd_ext_cut_count_for_list_extract(), ::sxm_wbmd_ext_cut_list_extract().
     */
    public static class WbmdExtCutExtractListResult extends CObject {
        /** Optional */
        public Integer maxCount;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdExtCut[] retList;
    }
    /**
     * Calls ::sxm_wbmd_ext_cut_count_for_list_extract, ::sxm_wbmd_ext_cut_list_extract. Caller may limit number of items to extract by passing WbmdExtListExtractParam::count value
     * @param input See input params of ::sxm_wbmd_ext_pg_count_for_list_extract(), ::sxm_wbmd_ext_pg_list_extract(), ::sxm_wbmd_ext_cut_count_for_list_extract(), ::sxm_wbmd_ext_cut_list_extract().
     * @param output See output data of ::sxm_wbmd_ext_cut_count_for_list_extract(), ::sxm_wbmd_ext_cut_list_extract().
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractExtCutList(com.sxm.sxedl.Wbmd.WbmdExtListExtractParam input, com.sxm.sxedl.Wbmd.WbmdExtCutExtractListResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXM_WBMD_EXT_PROGRAM.
     */
    public static class WbmdExtProgram extends CObject {
        /** Optional */
        public Integer bias;
        /** Optional */
        public Integer eSid;
        /** Optional */
        public Integer hTeam;
        /** Optional */
        public String[] keyword;
        /** Optional */
        public String lang;
        /** Optional */
        public Integer league;
        /** Optional */
        public Integer playTime;
        /** Optional */
        public String progDesc;
        /** Optional */
        public String progTitle;
        /** Optional */
        public Integer vTeam;
    }

    /**
     * See output data of ::sxm_wbmd_ext_pg_count_for_list_extract(), ::sxm_wbmd_ext_pg_list_extract().
     */
    public static class WbmdExtPgExtractListResult extends CObject {
        /** Optional */
        public Integer maxCount;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdExtProgram[] retList;
    }
    /**
     * Calls ::sxm_wbmd_ext_pg_count_for_list_extract, ::sxm_wbmd_ext_pg_list_extract. Caller may limit number of items to extract by passing WbmdExtListExtractParam::count value
     * @param input See input params of ::sxm_wbmd_ext_pg_count_for_list_extract(), ::sxm_wbmd_ext_pg_list_extract(), ::sxm_wbmd_ext_cut_count_for_list_extract(), ::sxm_wbmd_ext_cut_list_extract().
     * @param output See output data of ::sxm_wbmd_ext_pg_count_for_list_extract(), ::sxm_wbmd_ext_pg_list_extract().
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractExtPgList(com.sxm.sxedl.Wbmd.WbmdExtListExtractParam input, com.sxm.sxedl.Wbmd.WbmdExtPgExtractListResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXM_WBMD_EXT_VER.
     */
    public static class WbmdExtVer extends CObject {
        /** Optional */
        public Integer extCatMemVer;
        /** Optional */
        public Integer extChVer;
        /** Optional */
        public Integer integratedVer;
    }
    /**
     * Calls ::sxm_wbmd_ext_ver_extract
     * @param output See ::SXM_WBMD_EXT_VER.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractExtVersion(com.sxm.sxedl.Wbmd.WbmdExtVer output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See input params of ::sxm_wbmd_flashpad_extract().
     */
    public static class WbmdFlashPadExtractParam extends CObject {
        public String campaignId;
    }

    /**
     * See ::SXM_WBMD_FLASHPAD_ENTRY.
     */
    public static class WbmdFlashPadEntry extends CObject {
        /** Optional */
        public Integer alpha;
        /** Optional */
        public Integer beta;
        /** Optional */
        public String id;
        /** Optional */
        public String text1;
        /** Optional */
        public String text2;
        /** Optional */
        public String text3;
    }
    /**
     * Calls ::sxm_wbmd_flashpad_extract
     * @param input See input params of ::sxm_wbmd_flashpad_extract().
     * @param output See ::SXM_WBMD_FLASHPAD_ENTRY.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractFlashPad(com.sxm.sxedl.Wbmd.WbmdFlashPadExtractParam input, com.sxm.sxedl.Wbmd.WbmdFlashPadEntry output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdPgForMrefExtractParam extends CObject {
        public int mRef;
    }
    /**
     * Calls ::sxm_wbmd_pg_for_mref_extract
     * @param output See ::SXM_WBMD_PROGRAM.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractPgForMref(com.sxm.sxedl.Wbmd.WbmdPgForMrefExtractParam input, com.sxm.sxedl.Wbmd.WbmdProgram output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdPgExtractForMrefListParam extends CObject {
        public int[] mRefList;
    }

    /**
     * 
     */
    public static class WbmdPgExtractListResult extends CObject {
        public com.sxm.sxedl.Wbmd.WbmdProgram[] retList;
    }
    /**
     * Calls ::sxm_wbmd_pg_for_mref_list_extract. WbmdPgExtractListResult::retList may contain less entries than was requested if some entries not found for requested mRef(s)
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractPgForMrefList(com.sxm.sxedl.Wbmd.WbmdPgExtractForMrefListParam input, com.sxm.sxedl.Wbmd.WbmdPgExtractListResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdPgExtractForSidParam extends CObject {
        /** Optional */
        public Integer count;
        public int sid;
    }
    /**
     * Calls ::sxm_wbmd_pg_count_for_sid_extract, ::sxm_wbmd_pg_list_for_sid_extract. Caller may limit number of items to extract by passing WbmdPgExtractForSidParam::count value
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractPgForSid(com.sxm.sxedl.Wbmd.WbmdPgExtractForSidParam input, com.sxm.sxedl.Wbmd.WbmdPgExtractListResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdPgNotificationExtractParam extends CObject {
        public int mRef;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdCacheTypeSpecifier type;
    }
    /**
     * Calls ::sxm_wbmd_pg_notification_extract
     * @param output See ::SXM_WBMD_MREF_NOTIFICATION.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractPgNotification(com.sxm.sxedl.Wbmd.WbmdPgNotificationExtractParam input, com.sxm.sxedl.Wbmd.WbmdMrefNotification output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdPgNotBySidExtractParam extends CObject {
        public int sid;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdCacheTypeSpecifier type;
    }
    /**
     * Calls ::sxm_wbmd_pg_not_extract_by_sid
     * @param output See ::SXM_WBMD_MREF_NOTIFICATION.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractPgNotificationBySid(com.sxm.sxedl.Wbmd.WbmdPgNotBySidExtractParam input, com.sxm.sxedl.Wbmd.WbmdMrefNotification output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdSegForMrefExtractParam extends CObject {
        public int mRef;
    }
    /**
     * Calls ::sxm_wbmd_seg_for_mref_extract
     * @param output See ::SXM_WBMD_SEGMENT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractSegForMref(com.sxm.sxedl.Wbmd.WbmdSegForMrefExtractParam input, com.sxm.sxedl.Wbmd.WbmdSegment output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdSegExtractForMrefListParam extends CObject {
        public int[] mRefList;
    }

    /**
     * 
     */
    public static class WbmdSegExtractListResult extends CObject {
        public com.sxm.sxedl.Wbmd.WbmdSegment[] retList;
    }
    /**
     * Calls ::sxm_wbmd_seg_for_mref_list_extract. WbmdSegExtractListResult::retList may contain less entries than was requested if some entries not found for requested mRef(s)
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractSegForMrefList(com.sxm.sxedl.Wbmd.WbmdSegExtractForMrefListParam input, com.sxm.sxedl.Wbmd.WbmdSegExtractListResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdSegExtractForSidParam extends CObject {
        /** Optional */
        public Integer count;
        public int sid;
    }
    /**
     * Calls ::sxm_wbmd_seg_count_for_sid_extract, ::sxm_wbmd_seg_list_for_sid_extract. Caller may limit number of items to extract by passing WbmdSegExtractForSidParam::count value
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractSegForSid(com.sxm.sxedl.Wbmd.WbmdSegExtractForSidParam input, com.sxm.sxedl.Wbmd.WbmdSegExtractListResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdSegNotificationExtractParam extends CObject {
        public int mRef;
        public com.sxm.sxedl.Wbmd.WbmdCacheTypeSpecifier type;
    }
    /**
     * Calls ::sxm_wbmd_seg_notification_extract
     * @param output See ::SXM_WBMD_MREF_NOTIFICATION.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractSegNotification(com.sxm.sxedl.Wbmd.WbmdSegNotificationExtractParam input, com.sxm.sxedl.Wbmd.WbmdMrefNotification output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdSegNotBySidExtractParam extends CObject {
        public int sid;
        public com.sxm.sxedl.Wbmd.WbmdCacheTypeSpecifier type;
    }
    /**
     * Calls ::sxm_wbmd_seg_not_extract_by_sid
     * @param output See ::SXM_WBMD_MREF_NOTIFICATION.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractSegNotificationBySid(com.sxm.sxedl.Wbmd.WbmdSegNotBySidExtractParam input, com.sxm.sxedl.Wbmd.WbmdMrefNotification output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WbmdSuperCatExtractParam extends CObject {
        public int superCatId;
    }
    /**
     * Calls ::sxm_wbmd_super_cat_extract
     * @param output See ::SXM_WBMD_SUPERCAT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractSuperCat(com.sxm.sxedl.Wbmd.WbmdSuperCatExtractParam input, com.sxm.sxedl.Wbmd.WbmdSuperCat output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_wbmd_super_cat_all_extract
     * @param output See ::SXM_WBMD_ALL_SUPERCAT.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractSuperCatAll(com.sxm.sxedl.Wbmd.WbmdAllSuperCat output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXM_WBMD_SUPERCATID_LIST.
     */
    public static class WbmdSuperCatIdList extends CObject {
        /** Optional */
        public int[] superCatId;
    }
    /**
     * Calls ::sxm_wbmd_cat_get_supercat_id_extract
     * @param output See ::SXM_WBMD_SUPERCATID_LIST.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractSuperCatId(com.sxm.sxedl.Wbmd.WbmdCatExtractParam input, com.sxm.sxedl.Wbmd.WbmdSuperCatIdList output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXM_WBMD_VER.
     */
    public static class WbmdVer extends CObject {
        /** Optional */
        public Integer catMemVer;
        /** Optional */
        public Integer catPhonVer;
        /** Optional */
        public Integer catVer;
        /** Optional */
        public Integer chPhonVer;
        /** Optional */
        public Integer chVer;
        /** Optional */
        public Integer cityPhonVer;
        /** Optional */
        public Integer cityVer;
        /** Optional */
        public Integer leaguePhonVer;
        /** Optional */
        public Integer leagueVer;
        /** Optional */
        public Integer logoCatVer;
        /** Optional */
        public Integer logoChVer;
        /** Optional */
        public Integer logoHqCatVer;
        /** Optional */
        public Integer logoHqChVer;
        /** Optional */
        public Integer logoHqSuperCatVer;
        /** Optional */
        public Integer logoSuperCatVer;
        /** Optional */
        public Integer teamPhonVer;
        /** Optional */
        public Integer teamVer;
    }
    /**
     * Calls ::sxm_wbmd_ver_extract
     * @param output See ::SXM_WBMD_VER.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError extractVersion(com.sxm.sxedl.Wbmd.WbmdVer output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_wbmd_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError getDebugLevel(com.sxm.sxedl.Wbmd.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_wbmd_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError setDebugLevel(com.sxm.sxedl.Wbmd.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * See ::sxm_wbmd_ext_cache_time_set().
     */
    public static class WbmdExtCacheTimeParam extends CObject {
        public int duration;
    }
    /**
     * Calls ::sxm_wbmd_ext_cache_time_set
     * @param input See ::sxm_wbmd_ext_cache_time_set().
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError setExtCacheTime(com.sxm.sxedl.Wbmd.WbmdExtCacheTimeParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
        public com.sxm.sxedl.Wbmd.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.Wbmd.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_wbmd_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError status(com.sxm.sxedl.Wbmd.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_wbmd_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_wbmd_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wbmd.SXMError version(com.sxm.sxedl.Wbmd.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See the second parameter of ::SXM_WBMD_TYPE_EXT_CHN_UPDATED callback.
     */
    public static enum WbmdExtEvtChannelUpdateTypes {
        SXM_WBMD_PARAM_EXT_CHN_UPDATED_FULL(2);

        private int value;

        private WbmdExtEvtChannelUpdateTypes(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static WbmdExtEvtChannelUpdateTypes fromValue(int typeCode) {
            for (WbmdExtEvtChannelUpdateTypes c : WbmdExtEvtChannelUpdateTypes.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See parameters of IP Streaming (Ext) Tables callback types.
     */
    public static class WbmdExtEvtParam extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdExtEvtChannelUpdateTypes channelUpdateType;
        /** Optional */
        public Integer playTime;
        /** Optional */
        public Integer version;
    }

    /**
     * 
     */
    public static enum WbmdDataEventType {
        SXM_WBMD_TYPE_CHN_UPDATED(0),
        SXM_WBMD_TYPE_CAT_UPDATED(255),
        SXM_WBMD_TYPE_VER_UPDATED(256),
        SXM_WBMD_TYPE_EXT_VER_UPDATED(320),
        SXM_WBMD_TYPE_EXT_CUT_UPDATED(321),
        SXM_WBMD_TYPE_EXT_PROGRAM_UPDATED(322),
        SXM_WBMD_TYPE_EXT_CHN_UPDATED(323),
        SXM_WBMD_TYPE_ACTION_UPDATED(368),
        SXM_WBMD_TYPE_FLASHPAD_UPDATED(373),
        SXM_WBMD_TYPE_EVT_UPDATED(384),
        SXM_WBMD_TYPE_CUT_TRIGGER_SENT(512),
        SXM_WBMD_TYPE_CUT_ARM_SENT(513),
        SXM_WBMD_TYPE_CUT_PLAY_NOW_SENT(514),
        SXM_WBMD_TYPE_SEGMENT_TRIGGER_SENT(515),
        SXM_WBMD_TYPE_SEGMENT_ARM_SENT(516),
        SXM_WBMD_TYPE_SEGMENT_PLAY_NOW_SENT(517),
        SXM_WBMD_TYPE_PROGRAM_TRIGGER_SENT(518),
        SXM_WBMD_TYPE_PROGRAM_ARM_SENT(519),
        SXM_WBMD_TYPE_PROGRAM_PLAY_NOW_SENT(520),
        SXM_WBMD_TYPE_ACTION_ARM_SENT(523),
        SXM_WBMD_TYPE_ACTION_TRIGGER_SENT(524),
        SXM_WBMD_TYPE_CUT_TRIGGER_PEND(768),
        SXM_WBMD_TYPE_CUT_ARM_PEND(769),
        SXM_WBMD_TYPE_CUT_PLAY_NOW_PEND(770),
        SXM_WBMD_TYPE_SEGMENT_TRIGGER_PEND(771),
        SXM_WBMD_TYPE_SEGMENT_ARM_PEND(772),
        SXM_WBMD_TYPE_SEGMENT_PLAY_NOW_PEND(773),
        SXM_WBMD_TYPE_PROGRAM_TRIGGER_PEND(774),
        SXM_WBMD_TYPE_PROGRAM_ARM_PEND(775),
        SXM_WBMD_TYPE_PROGRAM_PLAY_NOW_PEND(776),
        SXM_WBMD_TYPE_ALL_TRIGGER_PEND(777),
        SXM_WBMD_TYPE_ALL_PLAY_NOW_PEND(778),
        SXM_WBMD_TYPE_CUT_DATA(1024),
        SXM_WBMD_TYPE_SEGMENT_DATA(1025),
        SXM_WBMD_TYPE_PROGRAM_DATA(1026),
        SXM_WBMD_TYPE_ERROR_NOTIFICATION(2048),
        SXM_WBMD_TYPE_NEW_LIVE_ENTRY_NOTIFICATION(16384),
        SXM_WBMD_TYPE_CUT_DEF_UPDATED(16385);

        private int value;

        private WbmdDataEventType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static WbmdDataEventType fromValue(int typeCode) {
            for (WbmdDataEventType c : WbmdDataEventType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class WbmdDataEvent extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdExtEvtParam extParam;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdMrefNotification notification;
        /** Optional */
        public Integer param;
        /** Optional */
        public com.sxm.sxedl.Wbmd.WbmdDataEventType type;
    }

    /**
     * See ::sxm_wbmd_request callback.
     */
    public static class EvtDsWbmdData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.wbmd.data";
        @Override
        public String getName() { return NAME; }

        public static class Data extends WbmdDataEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static class WbmdPlayNowEvent extends CObject {
        /** Optional */
        public Integer sid;
    }

    /**
     * See ::SXM_WBMD_TYPE_ALL_PLAY_NOW_SENT.
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsWbmdPlayNow implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.wbmd.play.now";
        @Override
        public String getName() { return NAME; }

        public static class Data extends WbmdPlayNowEvent {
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
     * See ::sxm_wbmd_start callback.
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsWbmdStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.wbmd.status";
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
    public static class WbmdTriggerEvent extends CObject {
        /** Optional */
        public Integer sid;
    }

    /**
     * See ::SXM_WBMD_TYPE_ALL_TRIGGER_SENT.
     */
    public static class EvtDsWbmdTrigger implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.wbmd.trigger";
        @Override
        public String getName() { return NAME; }

        public static class Data extends WbmdTriggerEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsWbmdData.class,
        EvtDsWbmdPlayNow.class,
        EvtDsWbmdStatus.class,
        EvtDsWbmdTrigger.class
    };
}
