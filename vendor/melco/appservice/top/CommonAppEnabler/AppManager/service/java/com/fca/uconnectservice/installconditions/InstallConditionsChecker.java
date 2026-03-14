/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.installconditions;

import android.annotation.NonNull;

import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnectservice.connections.fcacarservice.FcaCarServiceManager;
import com.fca.uconnectservice.connections.variantinfo.VarianInfoManager;
import com.fca.uconnectservice.log.AppManagerInstallerLog;
import com.fca.uconnectservice.log.LogUtil;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidValue;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.math.BigDecimal;
import java.util.Set;

class InstallConditionsChecker {
    private static ThreadLocal<Boolean> mIsTbmRequired = new ThreadLocal<>();

    /** "conditions" parameter is considered to be valid (the parser composes only valid ones) */
    static boolean check(@NonNull Set<Condition> conditions) {
        boolean res = false;
        mIsTbmRequired.set(Boolean.valueOf(false));

        for (Condition condition: conditions) {
            if (AppManagerConstants.TBM_PRESENT.equals(condition.getName())) {
                res = checkTbmCondition(condition);
            } else {
                res = checkLidCondition(condition);
            }

            // if at least a single condition check has failed, then InstallConditions fail as well
            if (!res) {
                break;
            }
        }

        return res;
    }

    /** must be invoked AFTER completion of check(). Denotes whether TBM_PRESENT=1 was found. */
    static boolean isTbmRequiredForProcessedConditions() {
        Boolean isTbmRequired = mIsTbmRequired.get();
        return isTbmRequired != null ? isTbmRequired.booleanValue() : false;
    }

    private static boolean checkTbmCondition(@NonNull Condition condition) {
        int currentTbmStat = VarianInfoManager.getInstance().getTBMPresent();
        // consider only the first acceptable value for TBM_PRESENT condition.
        // according to the logic of ICParser, array must contain at least one acceptable variable.
        int requiredTbmStat = condition.getAcceptableValues().toArray(new Number[0])[0].intValue();

        mIsTbmRequired.set(
                Boolean.valueOf(requiredTbmStat == AppManagerConstants.TBM_PRESENT_TRUE_VAL));

        boolean res = currentTbmStat == requiredTbmStat;
        if (!res) {
            MLog.i(AppManagerInstallerLog.FUNC_ID, AppManagerInstallerLog.LOG_ID_IC_FAILED_TBM,
                    currentTbmStat, requiredTbmStat);
        }

        return res;
    }

    @NonNull
    private static LidValue.Type getComparisionBaseType(
            @NonNull LidValue.Type lidType, @NonNull Condition.EType conditionType) {
        // NOTE: VAL_INT and VAL_LONG are handled identically
        LidValue.Type type = LidValue.Type.VAL_INT;
        if (lidType == LidValue.Type.VAL_FLOAT || conditionType == Condition.EType.FLOAT) {
            type = LidValue.Type.VAL_FLOAT;
        }
        return type;
    }

    private static boolean checkLidCondition(@NonNull Condition condition) {
        boolean res = false;
        LidValue lidValue = new FcaCarServiceManager().getLid(condition.getName());

        // fail conditions check if the required value and the current value have different types.
        if (lidValue == null) {
            return res;
        }

        Set<Number> acceptableValues = condition.getAcceptableValues();
        for (Number acceptableValue : acceptableValues) {
            final LidValue.Type type
                    = getComparisionBaseType(lidValue.getType(), condition.getType());
            if (condition.isInverted()) {
                res = (compareRequiredAndCurrentValues(
                        acceptableValue, lidValue.getValue(), type) != 0);

                // since an "inverted" acceptable value matches the current value, check is failed.
                if (!res) {
                    break;
                }
            } else {
                res = (compareRequiredAndCurrentValues(
                        acceptableValue, lidValue.getValue(), type) == 0);

                // since the processed acceptable value matches the current value, check is true.
                if (res) {
                    break;
                }
            }
        }

        if (!res) {
            LogUtil.logFailedIcLidCheck(condition.getName(), lidValue.getValue(), acceptableValues,
                    condition.isInverted());
        }

        return res;
    }

    private static int compareRequiredAndCurrentValues(@NonNull Number requiredVal,
            @NonNull Number currentVal, @NonNull LidValue.Type type) {
        switch (type) {
            case VAL_INT:
            case VAL_LONG:
                return Long.compare(requiredVal.longValue(), currentVal.longValue());
            case VAL_FLOAT:
                return BigDecimal.valueOf(requiredVal.floatValue())
                        .compareTo(BigDecimal.valueOf(currentVal.floatValue()));
            default:
        }

        return 0;  // not a case
    }
}
