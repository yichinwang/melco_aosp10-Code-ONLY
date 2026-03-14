/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    Constants.java
/// @brief    alexaApp packageName and AppManagerService packagename classname
/// @details  alexaApp packageName and AppManagerService packagename classname
/// @version 1.0
/// @author  qiang.guo
/// @date    2022-05-19
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2022-05-19             qiang.guo         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.alexa;

public final class Constants {

    /**
     * Variable to store the constant value for alexa app restore action.
     */
    public static final String RESTORE_APP_MANAGER_ACTION = "com.fca.Uconnect.CommonApp.RESTORE_STATUS";

    /**
     * Variable to store the constant value of restore app manager package.
     */
    public static final String RESTORE_APP_MANAGER_PACKAGE = "com.fca.uconnectservice";

    /**
     * Variable to store the constant value of restore app manager class name.
     */
    public static final String RESTORE_APP_MANAGER_CLASS_NAME = "com.fca.uconnectservice.AppManagerService";

    /**
     * Variable to store the alexa app package name.
     */
    public static final String ALEXA_APP_PACKAGE_NAME = "com.fca.uconnect.AlexaInVehicleVoiceAssistantLow";

    /**
     * Variable to store the test alexa app package name.
     */
    public static final String TEST_ALEXA_APP_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.alexaadaptertestapplication";
}