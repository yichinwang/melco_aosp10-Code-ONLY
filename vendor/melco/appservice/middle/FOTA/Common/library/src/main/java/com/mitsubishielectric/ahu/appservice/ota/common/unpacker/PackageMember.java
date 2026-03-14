/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.unpacker;

import android.util.Pair;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class PackageMember {
    private final String TAG = getClass().getSimpleName();
    private PackageOffsets mMCPUOffsets;
    private PackageOffsets mVCPUOffsets;
    private int mHeaderSize = 0;

    List<Pair<String, Integer>> mMembers = new ArrayList<>();

    public void parse(JSONArray members) throws JSONException {
        for (int i = 0; i < members.length(); i++) {
            JSONObject member = members.getJSONObject(i);
            mMembers.add(new Pair<String, Integer>(member.getString("name"), member.getInt("size")));
        }
    }

    public void setHeaderSize(int mHeaderSize) {
        this.mHeaderSize = mHeaderSize;
    }

    /**
     * Count offset and sizes in bytes of FWEK and payload
     * for specific update type inside package.
     * Order of files in package:
     *         FWEK_MCPU, MCPU
     *         FWEK_VCPU, VCPU
     */
    private void countOffsets() {
        if (mMCPUOffsets == null && mVCPUOffsets == null) {
            mMCPUOffsets = countMCPUOffsets();
            CommonLog.w(LibOtaCommonLog.LogID.PU_SIZE_OFFSET, "var MCPU_FWEK_offset value " +
                    Long.toString(mMCPUOffsets.FWEK_offset));
            CommonLog.w(LibOtaCommonLog.LogID.PU_SIZE_OFFSET, "var MCPU_FWEK_size value " +
                    Long.toString(mMCPUOffsets.FWEK_size));
            CommonLog.w(LibOtaCommonLog.LogID.PU_SIZE_OFFSET, "var MCPU_payload_offset value " +
                    Long.toString(mMCPUOffsets.payload_offset));
            CommonLog.w(LibOtaCommonLog.LogID.PU_SIZE_OFFSET, "var MCPU_payload_size value " +
                    Long.toString(mMCPUOffsets.payload_size));

            mVCPUOffsets = countVCPUOffsets(mMCPUOffsets);
            CommonLog.w(LibOtaCommonLog.LogID.PU_SIZE_OFFSET, "var VPU_FWEK_offset value " +
                    Long.toString(mVCPUOffsets.FWEK_offset));
            CommonLog.w(LibOtaCommonLog.LogID.PU_SIZE_OFFSET, "var VCPU_FWEK_size value " +
                    Long.toString(mVCPUOffsets.FWEK_size));
            CommonLog.w(LibOtaCommonLog.LogID.PU_SIZE_OFFSET, "var VCPU_payload_offset value " +
                    Long.toString(mVCPUOffsets.payload_offset));
            CommonLog.w(LibOtaCommonLog.LogID.PU_SIZE_OFFSET, "var VCPU_payload_size value " +
                    Long.toString(mVCPUOffsets.payload_size));
        }
    }

    private PackageOffsets countMCPUOffsets() {
        PackageOffsets retval = new PackageOffsets();
        retval.FWEK_offset = mHeaderSize;
        retval.FWEK_size = mMembers.get(0).second;
        retval.payload_size = mMembers.get(1).second;
        retval.payload_offset = retval.FWEK_offset + retval.FWEK_size;
        return retval;
    }

    private PackageOffsets countVCPUOffsets(PackageOffsets MCPUOffsets) {
        PackageOffsets retval = new PackageOffsets();
        retval.FWEK_offset = MCPUOffsets.payload_offset + MCPUOffsets.payload_size;
        retval.FWEK_size = mMembers.get(2).second;
        retval.payload_size = mMembers.get(3).second;
        retval.payload_offset = retval.FWEK_offset + retval.FWEK_size;
        return retval;
    }

    public PackageOffsets getOffsets(EEcuType updateType) {
        countOffsets();
        if (mMCPUOffsets.isValid() && mVCPUOffsets.isValid()) {
            if (updateType == EEcuType.MCPU) {
                return mMCPUOffsets;
            } else if (updateType == EEcuType.VCPU) {
                return mVCPUOffsets;
            } else {
                return new PackageOffsets();
            }
        } else {
            return null;
        }
    }

    static class PackageOffsets {
        long FWEK_offset = 0;
        long FWEK_size = 0;
        long payload_offset = 0;
        long payload_size = 0;

        public boolean isValid() {
            return FWEK_offset > 0 && FWEK_size > 0
            && payload_offset > 0 && payload_size > 0;
        }
    }
}
