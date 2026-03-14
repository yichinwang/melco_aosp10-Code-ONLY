/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.ATTR_COND;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.ATTR_NAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.ATTR_VALUE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.COND_PARAM_TYPE_CARLINE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.COND_PARAM_TYPE_DEBUG;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.COND_PARAM_TYPE_NET_CFG_TBM;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.COND_PARAM_TYPE_TBM_PRESENT;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.COND_PARAM_TYPE_TBM_SECOND_GEN;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.COND_PARAM_VALUE_ABSENT;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.COND_PARAM_VALUE_PRESENT;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.EMPTY_STRING;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.SPACE_DELIMITER;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_AND_CONDITION;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_OR_CONDITION;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_PARAM;

import android.annotation.NonNull;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BinaryOperator;

/**
 * Evaluates condition expressions of all XML network elements, checks network entities status for
 * the current vehicle configuration.
 */
final class ConditionResolver {

    private static final Logger mLogger =
            new Logger(ConditionResolver.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);

    private final VehicleInformationProvider mVehicleInformationProvider;
    private final List<IReader> mConditions;

    public ConditionResolver(
            @NonNull VehicleInformationProvider vehicleInformationProvider,
            List<IReader> conditions) {
        mVehicleInformationProvider = vehicleInformationProvider;
        mConditions = new ArrayList<>(conditions);
    }

    /**
     * Evaluates condition expression for passed network topology item from XML configuration (Link,
     * PathNode or Path).
     *
     * @param topologyItem topology item of particular network (Link, PathNode or Path)
     * @return result of condition expression evaluation
     */
    public boolean isTopologyItemAllowed(IReader topologyItem) {
        boolean result;
        String conditionName = topologyItem.getAttributeValue(ATTR_COND);
        if (TextUtils.isEmpty(conditionName)) {
            result = true;
        } else {
            IReader condition =
                    mConditions.stream()
                            .filter(c -> conditionName.equals(getConditionName(c)))
                            .findFirst()
                            .orElse(Constants.NULL_READER);
            result = evaluateNetworkCondition(condition);
        }
        return result;
    }

    /**
     * Performs initial check for consistency, prepares data for recursive tree traversal
     *
     * @param conditionConf IReader condition node
     * @return evaluated condition, true if condition expression is absent or network allowed,
     *     otherwise false
     */
    private boolean evaluateNetworkCondition(IReader conditionConf) {
        boolean result = false;
        if (conditionConf.isEmpty()) {
            result = true;
        } else {
            List<IReader> rootExpressionList = conditionConf.getAllChildElements();
            if (rootExpressionList.size() == 1) {
                IReader rootExpr = rootExpressionList.get(0);
                if (ExprType.isConditionNode(rootExpr.getName())) {
                    result = evaluateCondition(rootExpr);
                } else {
                    logWrongExpressionNode(rootExpr);
                }
            } else {
                mLogger.e(
                        "Ambiguous condition expression, Entities with cond="
                                + getConditionName(conditionConf)
                                + " will be disabled");
            }
        }
        return result;
    }

    /**
     * Recursive evaluation of all condition tree nodes
     *
     * @param parentExpr parent condition node
     * @return true if whole branch evaluated to true, otherwise false
     */
    private boolean evaluateCondition(IReader parentExpr) {
        ExprType parentExprType = ExprType.getEnum(parentExpr.getName());
        boolean result = ExprType.AND.equals(parentExprType);
        for (IReader childExpr : parentExpr.getAllChildElements()) {
            if (TAG_PARAM.equals(childExpr.getName())) {
                result = parentExprType.eval(result, evaluateParam(childExpr));
            } else if (ExprType.isConditionNode(childExpr.getName())) {
                result = parentExprType.eval(result, evaluateCondition(childExpr));
            } else {
                logWrongExpressionNode(childExpr);
                result = false;
                break;
            }
        }
        return result;
    }

    private static void logWrongExpressionNode(IReader exprNode) {
        String msg = "Wrong expression element: " + exprNode.getName();
        mLogger.e(msg);
    }

    /**
     * Evaluates Param element of condition tree
     *
     * @param param IReader param element
     * @return true if param matched, otherwise false
     */
    private boolean evaluateParam(IReader param) {
        boolean result = false;
        String paramType = param.getAttributeValue(ATTR_NAME);
        String paramValue = param.getAttributeValue(ATTR_VALUE);
        switch (paramType) {
            case COND_PARAM_TYPE_CARLINE:
                String[] carlines = paramValue.split(SPACE_DELIMITER);
                result =
                        Arrays.asList(carlines)
                                .contains(mVehicleInformationProvider.getCurrentCarline());
                break;
            case COND_PARAM_TYPE_TBM_PRESENT:
            case COND_PARAM_TYPE_TBM_SECOND_GEN:
            case COND_PARAM_TYPE_NET_CFG_TBM:
                boolean selectedTcuTypePresent = mVehicleInformationProvider.hasTcu(paramType);
                boolean evaluateTrueIfAbsent = COND_PARAM_VALUE_ABSENT.equalsIgnoreCase(paramValue);
                boolean evaluateTrueIfPresent =
                        COND_PARAM_VALUE_PRESENT.equalsIgnoreCase(paramValue);
                result =
                        evaluateTrueIfAbsent != evaluateTrueIfPresent
                                && selectedTcuTypePresent ^ evaluateTrueIfAbsent;
                break;
            case COND_PARAM_TYPE_DEBUG:
                boolean isDebugOnly = Boolean.parseBoolean(paramValue);
                result = !isDebugOnly || !mVehicleInformationProvider.isProductEnabled();
                break;
            default:
                break;
        }
        return result;
    }

    private static String getConditionName(IReader condition) {
        return condition.getAttributeValue(ATTR_NAME);
    }

    /** Encapsulates binary logic that will be executed on Condition tree nodes */
    private enum ExprType {
        AND(TAG_AND_CONDITION, (a, b) -> a && b),
        OR(TAG_OR_CONDITION, (a, b) -> a || b),
        NOT_LOGIC_EXPR(EMPTY_STRING, null);

        private final String mCondString;
        private final BinaryOperator<Boolean> mOp;

        ExprType(String conditionString, BinaryOperator<Boolean> op) {
            mCondString = conditionString;
            mOp = op;
        }

        public String getCondString() {
            return mCondString;
        }

        public boolean eval(boolean a, boolean b) {
            return mOp.apply(a, b);
        }

        public static ExprType getEnum(String condString) {
            return Arrays.stream(ExprType.values())
                    .filter(expr -> expr.getCondString().equals(condString))
                    .findAny()
                    .orElse(NOT_LOGIC_EXPR);
        }

        public static boolean isConditionNode(@NonNull String condString) {
            return !condString.isEmpty()
                    && Arrays.stream(values())
                            .map(ExprType::getCondString)
                            .anyMatch(s -> s.equals(condString));
        }
    }
}
