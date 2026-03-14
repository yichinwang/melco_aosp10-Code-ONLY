/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

/*
 IMPORTANGE LEGAL NOTICE: The TMC codes and tables supplied by SiriusXM
 contain licensed materials from TomTom and may be used solely in  connection
 with SiriusXM Traffic products.
 The TMC codes and tables may not be embedded in any vehicle navigation
 system, unless such vehicle already has licensed TMC codes from TomTom or
 another licensor as part of an existing map license.

 Licensed materials from TomTom including its maps and/or TMC codes and
 tables are used in production, testing or delivery of SiriusXM Traffic
 products. The following copyright notices apply to such materials:

 (c) 2006-2016 TomTom.  All rights reserved.  This material is proprietary
 and the subject of copyright protection, database right protection and
 other intellectual property rights owned or licensed to TomTom.
 The product includes information copied with permission from Canadian authorities,
 including
 (c) Canada Post Corporation and Department of Natural Resources Canada, All rights reserved.
 The use of this material is subject to the terms of a License Agreement.
 You will be held liable for any unauthorized copying or disclosure of this material.
 Adapted from Statistics Canada: Boundary Files, 2011 Census; Road Network File, 2014;
 and Census Population and Dwelling Count Highlight Tables, 2011 Census.
 This does not constitute an endorsement by Statistics Canada of this product.
*/

package com.sxm.sxedl;
public interface ApgTraffic {

    static final String SERVICE_NAME = "apgtraffic";

    /**
     * Apogee version.
     */
    public static class ApogeeVersion extends CObject {
        public int verLoc;
        public int verPtrn;
        public int verRamp;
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
     * Calls ::sxm_apgtraffic_get_version
     * @param output Apogee version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.ApgTraffic.SXMError extractVersion(com.sxm.sxedl.ApgTraffic.ApogeeVersion output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::sxm_apogee_extract_flow, ::sxm_apogee_extract_ramp, ::sxm_apogee_extract_ci.
     */
    public static class ApgTrafficExtractParam extends CObject {
        /** Optional */
        public int[] bsaref;
        /** Optional */
        public Boolean changed;
        public String name;
        /** Optional */
        public Integer subType;
        public int type;
    }

    /**
     * SXMPoint
     */
    public static class Point extends CObject {
        public double lat;
        public double lon;
    }

    /**
     * see ::SXMApogeeCIMessage.
     */
    public static class ApogeeCIEventGeo extends CObject {
        /** Optional */
        public String desc;
        /** Optional */
        public com.sxm.sxedl.ApgTraffic.Point geo;
    }

    /**
     * see ::SXMApogeeCIMessage.
     */
    public static class ApogeeCIEventTmc extends CObject {
        /** Optional */
        public Integer direction;
        /** Optional */
        public Integer extent;
        /** Optional */
        public Integer offset;
        /** Optional */
        public Integer start_offset;
        /** Optional */
        public Integer start_tmc;
        /** Optional */
        public Integer tmc;
    }

    /**
     * see ::SXMApogeeCIMessage, may be either tmc or ll.
     */
    public static class ApogeeCIMessage extends CObject {
        /** Optional */
        public Integer etype;
        /** Optional */
        public Integer event;
        /** Optional */
        public Integer id;
        /** Optional */
        public com.sxm.sxedl.ApgTraffic.ApogeeCIEventGeo ll;
        /** Optional */
        public Integer sequence;
        /** Optional */
        public Integer severity;
        /** Optional */
        public String text;
        /** Optional */
        public com.sxm.sxedl.ApgTraffic.ApogeeCIEventTmc tmc;
    }

    /**
     * 
     */
    public static class ApogeeCIMessageExtractObject extends CObject {
        /** Optional */
        public Integer bsaref;
        /** Optional */
        public com.sxm.sxedl.ApgTraffic.ApogeeCIMessage[] ci;
    }

    /**
     * Apogee CIMessage extract object.
     */
    public static class ApogeeCIMessageExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.ApgTraffic.ApogeeCIMessageExtractObject[] data;
    }
    /**
     * Calls ::sxm_apogee_begin, ::sxm_apogee_extract_ci and ::sxm_apogee_end
     * @param input See ::sxm_apogee_extract_flow, ::sxm_apogee_extract_ramp, ::sxm_apogee_extract_ci.
     * @param output Apogee CIMessage extract object.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.ApgTraffic.SXMError extractci(com.sxm.sxedl.ApgTraffic.ApgTrafficExtractParam input, com.sxm.sxedl.ApgTraffic.ApogeeCIMessageExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXMApogeeFlowVector.
     */
    public static class ApogeeFlowSingleLinear extends CObject {
        /** Optional */
        public int[] flow;
        /** Optional */
        public int[] speed;
    }

    /**
     * See ::SXMApogeeFlowVector, lanetype see ::sxm_apogee_get_lanes.
     */
    public static class ApogeeFlowVector extends CObject {
        /** Optional */
        public Boolean changed;
        /** Optional */
        public Integer lanetype;
        /** Optional */
        public com.sxm.sxedl.ApgTraffic.ApogeeFlowSingleLinear negative;
        /** Optional */
        public com.sxm.sxedl.ApgTraffic.ApogeeFlowSingleLinear positive;
        /** Optional */
        public Integer tmc_end;
        /** Optional */
        public Integer tmc_start;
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
     * c1, c2 see ::sxm_apogee_begin, offset in min for specified prediction, see ::sxm_apogee_get_predictive.
     */
    public static class ApogeeFlowExtractObject extends CObject {
        /** Optional */
        public Integer bsaref;
        /** Optional */
        public Integer c1;
        /** Optional */
        public Integer c2;
        /** Optional */
        public com.sxm.sxedl.ApgTraffic.ApogeeFlowVector[] flow;
        /** Optional */
        public Integer offset;
        /** Optional */
        public com.sxm.sxedl.ApgTraffic.Time time;
    }

    /**
     * Apogee flow extract object.
     */
    public static class ApogeeFlowExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.ApgTraffic.ApogeeFlowExtractObject[] data;
    }
    /**
     * Calls ::sxm_apogee_begin, ::sxm_apogee_extract_flow and ::sxm_apogee_end
     * @param input See ::sxm_apogee_extract_flow, ::sxm_apogee_extract_ramp, ::sxm_apogee_extract_ci.
     * @param output Apogee flow extract object.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.ApgTraffic.SXMError extractflow(com.sxm.sxedl.ApgTraffic.ApgTrafficExtractParam input, com.sxm.sxedl.ApgTraffic.ApogeeFlowExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * see ::SXMApogeeRampVector, index 0 - TMC-coded, 1 - SXM-coded.
     */
    public static class ApogeeRampVector extends CObject {
        /** Optional */
        public int[] flow;
        /** Optional */
        public Integer index;
        /** Optional */
        public int[] tmc;
        /** Optional */
        public int[] type;
    }

    /**
     * 
     */
    public static class ApogeeRampExtractObject extends CObject {
        /** Optional */
        public Integer bsaref;
        /** Optional */
        public com.sxm.sxedl.ApgTraffic.ApogeeRampVector[] ramp;
    }

    /**
     * Apogee ramp extract object.
     */
    public static class ApogeeRampExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.ApgTraffic.ApogeeRampExtractObject[] data;
    }
    /**
     * Calls ::sxm_apogee_begin, ::sxm_apogee_extract_ramp and ::sxm_apogee_end
     * @param input See ::sxm_apogee_extract_flow, ::sxm_apogee_extract_ramp, ::sxm_apogee_extract_ci.
     * @param output Apogee ramp extract object.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.ApgTraffic.SXMError extractramp(com.sxm.sxedl.ApgTraffic.ApgTrafficExtractParam input, com.sxm.sxedl.ApgTraffic.ApogeeRampExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Name of the apogee request to get BSAREF values.
     */
    public static class ApgExtractRequestParam extends CObject {
        public String name;
    }

    /**
     * See ::SXMApogeeRequest.
     */
    public static class ApgExtractRequestResult extends CObject {
        public int[] bsaref;
    }
    /**
     * Return a DL type which will be representing SXMApogeeRequest
     * @param input Name of the apogee request to get BSAREF values.
     * @param output See ::SXMApogeeRequest.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.ApgTraffic.SXMError extractrequest(com.sxm.sxedl.ApgTraffic.ApgExtractRequestParam input, com.sxm.sxedl.ApgTraffic.ApgExtractRequestResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_apgtraffic_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.ApgTraffic.SXMError getDebugLevel(com.sxm.sxedl.ApgTraffic.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::sxm_apogee_get_forecast.
     */
    public static class ApgGetForecastParam extends CObject {
        public int bsaref;
        public String name;
        /** Optional */
        public Integer subType;
    }

    /**
     * See ::sxm_apogee_get_forecast.
     */
    public static class ApgGetForecastResult extends CObject {
        /** Optional */
        public Integer count;
        /** Optional */
        public Integer delta;
        /** Optional */
        public com.sxm.sxedl.ApgTraffic.Time time;
    }
    /**
     * Calls ::sxm_apogee_get_forecast
     * @param input See ::sxm_apogee_get_forecast.
     * @param output See ::sxm_apogee_get_forecast.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.ApgTraffic.SXMError getforecast(com.sxm.sxedl.ApgTraffic.ApgGetForecastParam input, com.sxm.sxedl.ApgTraffic.ApgGetForecastResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::sxm_apogee_get_predictive.
     */
    public static class ApgGetPredictiveParam extends CObject {
        public int bsaref;
        public String name;
    }

    /**
     * See ::sxm_apogee_get_predictive.
     */
    public static class ApgGetPredictiveResult extends CObject {
        /** Optional */
        public int[] offset;
        /** Optional */
        public com.sxm.sxedl.ApgTraffic.Time time;
    }
    /**
     * Calls ::sxm_apogee_get_predictive
     * @param input See ::sxm_apogee_get_predictive.
     * @param output See ::sxm_apogee_get_predictive.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.ApgTraffic.SXMError getpredictive(com.sxm.sxedl.ApgTraffic.ApgGetPredictiveParam input, com.sxm.sxedl.ApgTraffic.ApgGetPredictiveResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_apogee_begin, ::sxm_apogee_get_stored_rampdata and ::sxm_apogee_end
     * @param input See ::sxm_apogee_extract_flow, ::sxm_apogee_extract_ramp, ::sxm_apogee_extract_ci.
     * @param output Apogee ramp extract object.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.ApgTraffic.SXMError getstoredrampdata(com.sxm.sxedl.ApgTraffic.ApgTrafficExtractParam input, com.sxm.sxedl.ApgTraffic.ApogeeRampExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * SXMMBR
     */
    public static class MBR extends CObject {
        public com.sxm.sxedl.ApgTraffic.Point ll;
        public com.sxm.sxedl.ApgTraffic.Point ur;
    }

    /**
     * See ::sxm_apogee_request; types: array of integers. The values of array should be associated with enum ApogeeDataType.
     */
    public static class ApgTrafficRequestParam extends CObject {
        public com.sxm.sxedl.ApgTraffic.MBR mbr;
        public String name;
        public int[] types;
    }
    /**
     * Calls ::sxm_apogee_add_bsas and ::sxm_apogee_modify
     * @param input See ::sxm_apogee_request; types: array of integers. The values of array should be associated with enum ApogeeDataType.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.ApgTraffic.SXMError modify(com.sxm.sxedl.ApgTraffic.ApgTrafficRequestParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class ApgTrafficRemoveParam extends CObject {
        public String name;
    }
    /**
     * Calls ::sxm_apogee_remove
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.ApgTraffic.SXMError remove(com.sxm.sxedl.ApgTraffic.ApgTrafficRemoveParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_apogee_add_bsas and ::sxm_apogee_request
     * @param input See ::sxm_apogee_request; types: array of integers. The values of array should be associated with enum ApogeeDataType.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.ApgTraffic.SXMError request(com.sxm.sxedl.ApgTraffic.ApgTrafficRequestParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_apgtraffic_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.ApgTraffic.SXMError setDebugLevel(com.sxm.sxedl.ApgTraffic.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class ApogeeSetFiterDebugParam extends CObject {
        /** Optional */
        public Integer dmi;
        /** Optional */
        public Integer dsi;
        /** Optional */
        public Boolean enable;
    }
    /**
     * Calls ::sxm_apogee_set_filter_debug
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.ApgTraffic.SXMError setfilterdebug(com.sxm.sxedl.ApgTraffic.ApogeeSetFiterDebugParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Data service start params
     */
    public static class DataServiceStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
    }
    /**
     * Calls ::sxm_apgtraffic_start
     * @param input Data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.ApgTraffic.SXMError start(com.sxm.sxedl.ApgTraffic.DataServiceStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
        public com.sxm.sxedl.ApgTraffic.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.ApgTraffic.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_apgtraffic_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.ApgTraffic.SXMError status(com.sxm.sxedl.ApgTraffic.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_apgtraffic_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.ApgTraffic.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_apgtraffic_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.ApgTraffic.SXMError version(com.sxm.sxedl.ApgTraffic.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum ApogeeDataType {
        SXM_APOGEE_REQ_FLOW(1),
        SXM_APOGEE_REQ_RAMPS(2),
        SXM_APOGEE_REQ_CONSTRUCTION(4),
        SXM_APOGEE_REQ_INCIDENT(8),
        SXM_APOGEE_REQ_REALTIME(15),
        SXM_APOGEE_REQ_P1(16),
        SXM_APOGEE_REQ_P2(32),
        SXM_APOGEE_REQ_P3(64),
        SXM_APOGEE_REQ_P4(128),
        SXM_APOGEE_REQ_PREDICTIVE(240),
        SXM_APOGEE_REQ_FORECAST(256),
        SXM_APOGEE_REQ_HISTORICAL(512);

        private int value;

        private ApogeeDataType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ApogeeDataType fromValue(int typeCode) {
            for (ApogeeDataType c : ApogeeDataType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class ApogeeDataEvent extends CObject {
        /** Optional */
        public Integer bsaref;
        /** Optional */
        public Boolean changed;
        /** Optional */
        public String name;
        /** Optional */
        public com.sxm.sxedl.ApgTraffic.ApogeeDataType[] types;
    }

    /**
     * See ::sxm_apogee_request callback.
     */
    public static class EvtDsApgtrafficData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.apgtraffic.data";
        @Override
        public String getName() { return NAME; }

        public static class Data extends ApogeeDataEvent {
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
     * See ::sxm_apogee_start callback.
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsApgtrafficStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.apgtraffic.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsApgtrafficData.class,
        EvtDsApgtrafficStatus.class
    };
}
