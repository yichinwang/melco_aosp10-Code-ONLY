/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;

import static com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CmdValidatorConstants.getCommandsForArchitecture;

/**
 * This class is responsible for creation AtlMiTbmNotificationValidator
 * and AtlHiTbmNotificationValidator
 */
public final class CommandValidatorBuilder {

    private CommandValidatorBuilder() {
    }

    public static ICpuCommandValidator getValidator(EArchitectureType architectureType) {
        return new CommandValidator(getCommandsForArchitecture(architectureType));
    }
}
