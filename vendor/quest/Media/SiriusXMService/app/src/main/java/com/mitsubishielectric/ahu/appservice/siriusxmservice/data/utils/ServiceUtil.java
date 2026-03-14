/*
 * @file      ServiceUtil.java
 * @brief     ServiceUtil is used to get the services inside the service manager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.util.Log;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.IConversionService;
import com.siriusxm.emma.generated.IDiagnosticsService;
import com.siriusxm.emma.generated.ISMCUService;
import com.siriusxm.emma.generated.ISatSystemService;
import com.siriusxm.emma.generated.ISportsService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.StdServiceInfoList;

/**
 * @brief ServiceUtil is used to get the services inside the service manager class.
 */
public class ServiceUtil {

    /**
     * @brief Default constructor.
     */
    private ServiceUtil() {}

    /**
     * @brief  This method is used to list the services inside service manager.
     * @param  serviceManager : Instance of the service manager class.
     * @return Integer        : The size of the services.
     */
    public static int listServices(ServiceManager serviceManager) {
        TraceLog.entryLog();
        int size = 0;
        StdServiceInfoList serviceInfos = new StdServiceInfoList();
        if (serviceManager.getServiceInfoDirectory(serviceInfos).isSuccessful()) {
            size = serviceInfos.size();
        }
        TraceLog.exitLog();
        return size;
    }

    /**
     * @brief     This method is called to get the IAudioPlayerService instance.
     * @param     serviceManager        : Service manager instance variable.
     * @return    audioPlayerService    : Instance variable of IAudioPlayerService.
     */
    public static IAudioPlayerService getAudioPlayerService(ServiceManager serviceManager) {
        IAudioPlayerService audioPlayerService = new IAudioPlayerService();
        if (!serviceManager.getAudioPlayerService(audioPlayerService).isSuccessful()) {
            throw new IllegalStateException("AudioPlayerService is not valid");
        }
        return audioPlayerService;
    }

    /**
     * @brief     This method is called to get the IUserDataService instance.
     * @param     serviceManager        : Service manager instance variable.
     * @return    userDataService       : IUserDataService instance variable.
     */
    public static IUserDataService getUserDataService(ServiceManager serviceManager) {
        IUserDataService userDataService = null;
        if (serviceManager != null) {
            userDataService = new IUserDataService();
            if (!serviceManager.getUserDataService(userDataService).isSuccessful()) {
                throw new IllegalStateException("UserDataService is not valid");
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "serviceManager is null");
        }
        return userDataService;
    }

    /**
     * @brief     This method is called to get the ISportsService instance.
     * @param     serviceManager        : service manager instance variable.
     * @return    sportsService         : IUserDataService instance variable.
     */
    public static ISportsService getSportsService(ServiceManager serviceManager) {
        ISportsService sportsService = new ISportsService();
        if (!serviceManager.getSportsService(sportsService).isSuccessful()) {
            throw new IllegalStateException("SportsService is not valid");
        }
        return sportsService;
    }

    /**
     * @brief     This method is called to get the IDiagnosticsService instance.
     * @param     serviceManager        : Service manager instance variable.
     * @return    sportsService         : IUserDataService instance variable.
     */
    public static IDiagnosticsService getDiagnosticsService(ServiceManager serviceManager) {
        IDiagnosticsService diagnosticsService = new IDiagnosticsService();
        if (!serviceManager.getDiagnosticsService(diagnosticsService).isSuccessful()) {
            throw new IllegalStateException("DiagnosticsService is not valid");
        }
        return diagnosticsService;
    }

    /**
     * @brief     This method is called to get the ISatSystemService instance.
     * @param     serviceManager        : Service manager instance variable.
     * @return    satSystemService      : ISatSystemService instance variable.
     */
    public static ISatSystemService getSatSystemService(ServiceManager serviceManager) {
        ISatSystemService satSystemService = new ISatSystemService();
        if (!serviceManager.getSatSystemService(satSystemService).isSuccessful()) {
            throw new IllegalStateException("SatSystemService is not valid");
        }
        return satSystemService;
    }

    /**
     * @brief     This method is called to get the IConversionService instance.
     * @param     serviceManager        : Service manager instance variable.
     * @return    conversionService     : IConversionService instance variable.
     * @exception IllegalStateException : Throws when IConversionService service is not valid.
     */
    public static IConversionService getConversionService(ServiceManager serviceManager) {
        IConversionService conversionService = new IConversionService();
        if (!serviceManager.getConversionService(conversionService).isSuccessful()) {
            throw new IllegalStateException("IConversionService is not valid");
        }
        return conversionService;
    }

    /**
     * @brief     This method is called to get the ISMCUService instance.
     * @param     serviceManager   : Service manager instance variable.
     * @return    ISMCUService     : ISMCUService instance variable.
     * @exception IllegalStateException : Throws when IConversionService service is not valid.
     */
    public static ISMCUService getSmcuService(ServiceManager serviceManager) {
        ISMCUService ismcuService = new ISMCUService();
        if (!serviceManager.getSMCUService(ismcuService).isSuccessful()) {
            throw new IllegalStateException("ISMCUService is not valid");
        }
        return ismcuService;
    }
}
