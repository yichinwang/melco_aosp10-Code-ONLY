/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.smm;

public class InstallDone {
    public int mReportResult;

    public InstallDone(int reportResult) {
        mReportResult = reportResult;
    }

    private String getDescription_REPORT_RESULT(int code) {
        switch (code) {
            case 1200: return "SCOMO operation; success " + code;
            case 1405: return "SCOMO operation; failed " + code;
            case 1407: return "SCOMO DP validation failed " + code;
            case 1452: return "SCOMO operation; partial success " + code;
            case 200:  return "FOTA operation success " + code;
            case 1455: return "Failed ZIP validation " + code;
            case 1456: return "Failed: Update file expired " + code;
            case 1457: return "Update cannot be read from the USB " + code;
            case 1458: return "Update format is invalid " + code;
            case 1470: return "SCOMO DP certificate validation failed " + code;
            case 1471: return "SCOMO DP certificate expired " + code;
            default: return "Unknown installation result, code = " + code;
        }
    }

    @Override
    public String toString() {
        return  "DMA_VAR_REPORT_RESULT: " + getDescription_REPORT_RESULT(mReportResult);
    }
}
