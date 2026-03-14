/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface BCatImage {

    static final String SERVICE_NAME = "bcatimage";

    /**
     * 
     */
    public static class BCatImageExtractParam extends CObject {
        public int id;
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
        public com.sxm.sxedl.BCatImage.ImageDesc desc;
        public com.sxm.sxedl.BCatImage.ImageFormat format;
        /** Optional */
        public Integer size;
    }

    /**
     * See ::SXMBcatImage.
     */
    public static class BcatImage extends CObject {
        public int iId;
        public com.sxm.sxedl.BCatImage.BCatImageType iType;
        public int iVer;
        public com.sxm.sxedl.BCatImage.Image img;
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
     * Returns byte array containing image data
     * @param output See ::SXMBcatImage.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.BCatImage.SXMError extract(com.sxm.sxedl.BCatImage.BCatImageExtractParam input, com.sxm.sxedl.BCatImage.BcatImage output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class BCatImgCAssignImageIdInfo extends CObject {
        public int catAssignImageId;
        public int valid;
    }

    /**
     * 
     */
    public static class BCatImgAssignData extends CObject {
        public int backver;
        public com.sxm.sxedl.BCatImage.BCatImgCAssignImageIdInfo[] catAssignImageIdArray;
    }

    /**
     * 
     */
    public static class BCatImgFVerForImageIdInfo extends CObject {
        public int fileVerForImageId;
        public int valid;
    }

    /**
     * 
     */
    public static class BCatImageFileVerData extends CObject {
        public com.sxm.sxedl.BCatImage.BCatImgFVerForImageIdInfo[] fileVerForImageIdArray;
        public int updateFileVersion;
    }

    /**
     * 
     */
    public static class BCatImageAssignmentTable extends CObject {
        public com.sxm.sxedl.BCatImage.BCatImgAssignData assignmentInfo;
        public com.sxm.sxedl.BCatImage.BCatImageFileVerData versionInfo;
    }
    /**
     * Calls ::sxm_bcatimage_extract_assignment_table
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.BCatImage.SXMError extractAssignmentTable(com.sxm.sxedl.BCatImage.BCatImageAssignmentTable output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class BCatImgExtractByIdParam extends CObject {
        public int id;
        public int version;
    }
    /**
     * Calls ::sxm_bcatimage_extract_image_by_id. Returns byte array containing image data
     * @param output See ::SXMBcatImage.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.BCatImage.SXMError extractById(com.sxm.sxedl.BCatImage.BCatImgExtractByIdParam input, com.sxm.sxedl.BCatImage.BcatImage output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::BCAT_VERSION_TYPE_SPECIFIER
     */
    public static enum BCatVersionTypeSpecifier {
        ASSIGNMENT_TABLE_VERSION(0),
        IMAGE_FILE_VERSION(1);

        private int value;

        private BCatVersionTypeSpecifier(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static BCatVersionTypeSpecifier fromValue(int typeCode) {
            for (BCatVersionTypeSpecifier c : BCatVersionTypeSpecifier.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class BCatImageVersionExtractParam extends CObject {
        public com.sxm.sxedl.BCatImage.BCatVersionTypeSpecifier verSpecifier;
    }

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_bcatimage_get_version
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.BCatImage.SXMError extractVersion(com.sxm.sxedl.BCatImage.BCatImageVersionExtractParam input, com.sxm.sxedl.BCatImage.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_bcatimage_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.BCatImage.SXMError getDebugLevel(com.sxm.sxedl.BCatImage.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_bcatimage_request
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.BCatImage.SXMError request() throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_bcatimage_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.BCatImage.SXMError setDebugLevel(com.sxm.sxedl.BCatImage.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Data service start params
     */
    public static class DataServiceStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
    }
    /**
     * Calls ::sxm_bcatimage_start
     * @param input Data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.BCatImage.SXMError start(com.sxm.sxedl.BCatImage.DataServiceStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
        public com.sxm.sxedl.BCatImage.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.BCatImage.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_bcatimage_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.BCatImage.SXMError status(com.sxm.sxedl.BCatImage.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_bcatimage_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.BCatImage.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_bcatimage_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.BCatImage.SXMError version(com.sxm.sxedl.BCatImage.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXM_BCATIMAGE_CALLBACK_DETAIL
     */
    public static enum BCatImageDataChangeDetail {
        SXM_BCATIMAGE_ASSIGNMENT_TABLE(0),
        SXM_BCATIMAGE_IMAGE_FILE_UPDATE(1);

        private int value;

        private BCatImageDataChangeDetail(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static BCatImageDataChangeDetail fromValue(int typeCode) {
            for (BCatImageDataChangeDetail c : BCatImageDataChangeDetail.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::SXM_BCATIMAGE_CALLBACK_TYPE
     */
    public static enum BCatImageDataChangeType {
        SXM_BCATIMAGE_UPDATE(0);

        private int value;

        private BCatImageDataChangeType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static BCatImageDataChangeType fromValue(int typeCode) {
            for (BCatImageDataChangeType c : BCatImageDataChangeType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class BCatImgData extends CObject {
        public int catId;
        public com.sxm.sxedl.BCatImage.BCatImageDataChangeDetail param;
        public com.sxm.sxedl.BCatImage.BCatImageDataChangeType type;
    }

    /**
     * See ::sxm_bcatimage_request callback.
     */
    public static class EvtDsBcatimageData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.bcatimage.data";
        @Override
        public String getName() { return NAME; }

        public static class Data extends BCatImgData {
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
     * See ::sxm_bcatimage_start callback.
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsBcatimageStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.bcatimage.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsBcatimageData.class,
        EvtDsBcatimageStatus.class
    };
}
