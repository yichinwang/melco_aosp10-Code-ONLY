/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Cclogo {

    static final String SERVICE_NAME = "cclogo";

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
     * See description of ::sxm_cclogo_extract_image() input params.
     */
    public static class CclogoExtractParam extends CObject {
        public com.sxm.sxedl.Cclogo.CclogoBckgndTypes bckgnd;
        public int id;
        public com.sxm.sxedl.Cclogo.CclogoTypes type;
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
        public com.sxm.sxedl.Cclogo.ImageDesc desc;
        public com.sxm.sxedl.Cclogo.ImageFormat format;
        /** Optional */
        public Integer size;
    }

    /**
     * See ::ccLogoImage.
     */
    public static class CcLogoImage extends CObject {
        public boolean fallbackFlag;
        public int id;
        public com.sxm.sxedl.Cclogo.Image img;
        public com.sxm.sxedl.Cclogo.CclogoTypes type;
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
     * Calls ::sxm_cclogo_extract_image
     * @param input See description of ::sxm_cclogo_extract_image() input params.
     * @param output See ::ccLogoImage.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Cclogo.SXMError extract(com.sxm.sxedl.Cclogo.CclogoExtractParam input, com.sxm.sxedl.Cclogo.CcLogoImage output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::hqccLogoChAssigntGroupInfo.
     */
    public static class HqCcLogoChAssigntGroupInfo extends CObject {
        /** Optional */
        public Integer baseEsid;
        /** Optional */
        public int[] logoID;
        /** Optional */
        public int[] logoVer;
    }

    /**
     * See ::ccLogoAssignmentData.
     */
    public static class CcLogoAssignmentData extends CObject {
        /** Optional */
        public Integer acnt;
        /** Optional */
        public com.sxm.sxedl.Cclogo.CclogoTypes atype;
        /** Optional */
        public com.sxm.sxedl.Cclogo.HqCcLogoChAssigntGroupInfo[] chAssignGroupInfo;
        /** Optional */
        public int[] logoID;
        /** Optional */
        public int[] logoVer;
        /** Optional */
        public Integer version;
    }

    /**
     * See ::ccLogoAssignmentTable.
     */
    public static class CcLogoAssignmentTable extends CObject {
        /** Optional */
        public com.sxm.sxedl.Cclogo.CcLogoAssignmentData catTable;
        /** Optional */
        public com.sxm.sxedl.Cclogo.CcLogoAssignmentData chTable;
        /** Optional */
        public com.sxm.sxedl.Cclogo.CcLogoAssignmentData superCatTable;
    }
    /**
     * Calls ::sxm_cclogo_extract_assignment_table
     * @param output See ::ccLogoAssignmentTable.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Cclogo.SXMError extractAssignmentTable(com.sxm.sxedl.Cclogo.CcLogoAssignmentTable output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See description of ::sxm_cclogo_extract_image_by_id() input params.
     */
    public static class CclogoExtractByIdParam extends CObject {
        public com.sxm.sxedl.Cclogo.CclogoBckgndTypes bckgnd;
        public int id;
        public com.sxm.sxedl.Cclogo.CclogoTypes type;
        public int version;
    }
    /**
     * Calls ::sxm_cclogo_extract_image_by_id
     * @param input See description of ::sxm_cclogo_extract_image_by_id() input params.
     * @param output See ::ccLogoImage.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Cclogo.SXMError extractById(com.sxm.sxedl.Cclogo.CclogoExtractByIdParam input, com.sxm.sxedl.Cclogo.CcLogoImage output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::logoTypes and description of ::sxm_cclogo_get_version() input params.
     */
    public static class CclogoVerExtractParam extends CObject {
        public com.sxm.sxedl.Cclogo.CclogoTypes type;
    }

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_cclogo_get_version
     * @param input See ::logoTypes and description of ::sxm_cclogo_get_version() input params.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Cclogo.SXMError extractVersion(com.sxm.sxedl.Cclogo.CclogoVerExtractParam input, com.sxm.sxedl.Cclogo.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_cclogo_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Cclogo.SXMError getDebugLevel(com.sxm.sxedl.Cclogo.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_cclogo_request
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Cclogo.SXMError request() throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_cclogo_reset_version_table
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Cclogo.SXMError resetVersionTable() throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_cclogo_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Cclogo.SXMError setDebugLevel(com.sxm.sxedl.Cclogo.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Data service start params
     */
    public static class DataServiceStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
    }
    /**
     * Calls ::sxm_cclogo_start
     * @param input Data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Cclogo.SXMError start(com.sxm.sxedl.Cclogo.DataServiceStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
        public com.sxm.sxedl.Cclogo.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.Cclogo.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_cclogo_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Cclogo.SXMError status(com.sxm.sxedl.Cclogo.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_cclogo_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Cclogo.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_cclogo_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Cclogo.SXMError version(com.sxm.sxedl.Cclogo.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::logoReqCbTypes.
     */
    public static enum CclogoDataChangeType {
        SXM_CCLOGO_ASSIGNMENT_CHANGE(0),
        SXM_CCLOGO_DEFAULT_CHANGE(1),
        SXM_CCLOGO_IMAGE_CHANGE(2),
        SXM_CCLOGO_IMAGE_DELETE(3);

        private int value;

        private CclogoDataChangeType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static CclogoDataChangeType fromValue(int typeCode) {
            for (CclogoDataChangeType c : CclogoDataChangeType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See description of data returned through ::sxm_cclogo_request callback.
     */
    public static class CclogoData extends CObject {
        public int id;
        public com.sxm.sxedl.Cclogo.CclogoTypes param;
        public com.sxm.sxedl.Cclogo.CclogoDataChangeType type;
        public int version;
    }

    /**
     * See ::sxm_cclogo_request callback.
     */
    public static class EvtDsCclogoData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.cclogo.data";
        @Override
        public String getName() { return NAME; }

        public static class Data extends CclogoData {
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
     * See ::sxm_cclogo_start callback.
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsCclogoStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.cclogo.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsCclogoData.class,
        EvtDsCclogoStatus.class
    };
}
