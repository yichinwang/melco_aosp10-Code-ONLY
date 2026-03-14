/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.smm;

public class DLNDFailure {
    public int mError;
    public int mNetworkReason;
    public int mWillRetry;
    public int mRetryCounter;

    public DLNDFailure(int error, int networkReason, int willRetry, int retryCounter) {
        mError = error;
        mNetworkReason = networkReason;
        mWillRetry = willRetry;
        mRetryCounter = retryCounter;
    }

    private String getDescription_DMA_VAR_ERROR(int code) {
        switch (code) {
        case 0x6381: return "Network error: " + code;
        case 0x6380: return "General DL error: " + code;
        case 0x6502: return "External token provider failed: " + code;
        case 0x6396: return "DL canceled due to max retries to resume is reached: " + code;
        case 0x6391: return "DL rejected by user: " + code;
        case 0x6389: return "Timeout on user response to GUI choice screen: " + code;
        case 0x638C: return "Invalid DP because of purge update: " + code;
        case 0x6504: return "DP validation error: " + code;
        default: return "Unknown error code: " + code;
        }
    }

    private String getDescription_DMA_VAR_NETWORK_UI_REASONS(int code) {
        switch (code) {
        case 0: return "Success: " + code;
        case 1: return "Unknown error: " + code;
        case 2: return "Device is roaming: " + code;
        case 3: return "Network unavailable: " + code;
        case 4: return "Wi-Fi connection required: " + code;
        default: return "Unknown error code: " + code;
        }
    }

    @Override
    public String toString() {
        return  "DMA_VAR_ERROR: " + getDescription_DMA_VAR_ERROR(mError) +
                "\nDMA_VAR_NETWORK_UI_REASONS: " + getDescription_DMA_VAR_NETWORK_UI_REASONS(mNetworkReason) +
                "\nDMA_VAR_DL_WILL_RETRY: " + mWillRetry +
                "\nDMA_VAR_DL_RETRY_COUNTER: " + mRetryCounter;
    }
}
