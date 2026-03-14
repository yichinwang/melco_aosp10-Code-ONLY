/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice;

import static java.util.Arrays.asList;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeDecInt;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;
import java.util.List;

public final class VehicleConfigManagerLog {

    public static final class LogID {
        public static final Integer GetByteNoReaderFailure = 1;
        public static final Integer GetIntNoReaderFailure = 2;
        public static final Integer GetStringNoReaderFailure = 3;
        public static final Integer GetByteArrayNoReaderFailure = 4;
        public static final Integer GetValueSizeNoReaderFailure = 5;
        public static final Integer SetByteNoWriterFailure = 6;
        public static final Integer SetIntNoWriterFailure = 7;
        public static final Integer SetStringNoWriterFailure = 8;
        public static final Integer SetByteArrayNoWriterFailure = 9;
        public static final Integer InitializeAllConfigNoWriterFailure = 10;
    }

    public static final List<LogFormat> logMessageFormats =
            asList(
                    new LogFormat(
                            LogID.GetByteNoReaderFailure,
                            "VehicleConfigManager.getByte failed: reader = null, pid = %d\n",
                            asList(new DisplayTypeDecInt("pid"))),
                    new LogFormat(
                            LogID.GetIntNoReaderFailure,
                            "VehicleConfigManager.getInt failed: reader = null, pid = %d\n",
                            asList(new DisplayTypeDecInt("pid"))),
                    new LogFormat(
                            LogID.GetStringNoReaderFailure,
                            "VehicleConfigManager.getString failed: reader = null, pid = %d\n",
                            asList(new DisplayTypeDecInt("pid"))),
                    new LogFormat(
                            LogID.GetByteArrayNoReaderFailure,
                            "VehicleConfigManager.getByteArray failed: reader = null, pid = %d\n",
                            asList(new DisplayTypeDecInt("pid"))),
                    new LogFormat(
                            LogID.GetValueSizeNoReaderFailure,
                            "VehicleConfigManager.getValueSizeInBytes failed: reader = null, pid = %d\n",
                            asList(new DisplayTypeDecInt("pid"))),
                    new LogFormat(
                            LogID.SetByteNoWriterFailure,
                            "VehicleConfigManager.setByte failed: writer = null, pid = %d\n",
                            asList(new DisplayTypeDecInt("pid"))),
                    new LogFormat(
                            LogID.SetIntNoWriterFailure,
                            "VehicleConfigManager.setInt failed: writer = null, pid = %d\n",
                            asList(new DisplayTypeDecInt("pid"))),
                    new LogFormat(
                            LogID.SetStringNoWriterFailure,
                            "VehicleConfigManager.setString failed: writer = null, pid = %d\n",
                            asList(new DisplayTypeDecInt("pid"))),
                    new LogFormat(
                            LogID.SetByteArrayNoWriterFailure,
                            "VehicleConfigManager.setByteArray failed: writer = null, pid = %d\n",
                            asList(new DisplayTypeDecInt("pid"))),
                    new LogFormat(
                            LogID.InitializeAllConfigNoWriterFailure,
                            "VehicleConfigManager.initializeAllConfig failed: writer = null, pid = %d\n",
                            asList(new DisplayTypeDecInt("pid"))));
}
