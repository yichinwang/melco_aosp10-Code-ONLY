package com.siriusxm.emmademo;

import androidx.annotation.Nullable;
import android.text.TextUtils;
import android.util.Log;

import com.siriusxm.emma.generated.IAnalyticsService;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.IConversionService;
import com.siriusxm.emma.generated.IDiagnosticsService;
import com.siriusxm.emma.generated.ISMCUService;
import com.siriusxm.emma.generated.ISatSystemService;
import com.siriusxm.emma.generated.ISearchService;
import com.siriusxm.emma.generated.ISportsService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.IVoiceSearchService;
import com.siriusxm.emma.generated.ServiceInfo;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.StdServiceInfoList;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;

public class ServiceUtil {

    public static final String TAG = ServiceUtil.class.getSimpleName();

    private static AtomicReference<IUserDataService> userDataService = new AtomicReference<>();
    private static AtomicReference<IAnalyticsService> analyticsService = new AtomicReference<>();
    private static AtomicReference<IAudioPlayerService> audioPlayerService = new AtomicReference<>();
    private static AtomicReference<ISportsService> sportsService = new AtomicReference<>();
    private static AtomicReference<ISatSystemService> satSystemService = new AtomicReference<>();
    private static AtomicReference<IDiagnosticsService> diagnosticsService = new AtomicReference<>();
    private static AtomicReference<ISearchService> searchService = new AtomicReference<>();
    private static AtomicReference<IVoiceSearchService> voiceSearchService = new AtomicReference<>();
    private static AtomicReference<IConversionService> conversionService = new AtomicReference<>();
    private static AtomicReference<ISMCUService> smcuService = new AtomicReference<>();

    private static ReentrantLock lock = new ReentrantLock();

    static void setupServices(ServiceManager serviceManager) {
        lock.lock();

        if(userDataService.compareAndSet(null, new IUserDataService())) {
            if(!serviceManager.getUserDataService(userDataService.get()).isSuccessful()) {
                throw new IllegalStateException("UserDataService is not valid");
            }
        }

        if(analyticsService.compareAndSet(null, new IAnalyticsService())) {
            if(!serviceManager.getAnalyticsService(analyticsService.get()).isSuccessful()) {
                throw new IllegalStateException("AnalyticsService is not valid");
            }
        }

        if(audioPlayerService.compareAndSet(null, new IAudioPlayerService())) {
            if(!serviceManager.getAudioPlayerService(audioPlayerService.get()).isSuccessful()) {
                throw new IllegalStateException("AudioPlayerService is not valid");
            }
        }

        if(sportsService.compareAndSet(null, new ISportsService())) {
            if(!serviceManager.getSportsService(sportsService.get()).isSuccessful()) {
                throw new IllegalStateException("SportsService is not valid");
            }
        }

        if(satSystemService.compareAndSet(null, new ISatSystemService())) {
            if(!serviceManager.getSatSystemService(satSystemService.get()).isSuccessful()) {
                throw new IllegalStateException("SatSystemService is not valid");
            }
        }

        if(diagnosticsService.compareAndSet(null, new IDiagnosticsService())) {
            if(!serviceManager.getDiagnosticsService(diagnosticsService.get()).isSuccessful()) {
                throw new IllegalStateException("DiagnosticsService is not valid");
            }
        }

        if(searchService.compareAndSet(null, new ISearchService())) {
            if(!serviceManager.getSearchService(searchService.get()).isSuccessful()) {
                throw new IllegalStateException("SearchService is not valid");
            }
        }

        if(voiceSearchService.compareAndSet(null, new IVoiceSearchService())) {
            if(!serviceManager.getVoiceSearchService(voiceSearchService.get()).isSuccessful()) {
                throw new IllegalStateException("VoiceSearchService is not valid");
            }
        }

        if(conversionService.compareAndSet(null, new IConversionService())) {
            if(!serviceManager.getConversionService(conversionService.get()).isSuccessful()) {
                throw new IllegalStateException("ConversionService is not valid");
            }
        }

        if(smcuService.compareAndSet(null, new ISMCUService())) {
            if(!serviceManager.getSMCUService(smcuService.get()).isSuccessful()) {
                throw new IllegalStateException("SMCUService is not valid");
            }
        }

        lock.unlock();
    }

    static void teardownServices() {
        lock.lock();

        if(userDataService.get() != null) {
            userDataService.get().delete();
            userDataService.set(null);
        }

        if(analyticsService.get() != null) {
            analyticsService.get().delete();
            analyticsService.set(null);
        }

        if(audioPlayerService.get() != null) {
            audioPlayerService.get().delete();
            audioPlayerService.set(null);
        }

        if(sportsService.get() != null) {
            sportsService.get().delete();
            sportsService.set(null);
        }

        if(satSystemService.get() != null) {
            satSystemService.get().delete();
            satSystemService.set(null);
        }

        if(diagnosticsService.get() != null) {
            diagnosticsService.get().delete();
            diagnosticsService.set(null);
        }

        if(searchService.get() != null) {
            searchService.get().delete();
            searchService.set(null);
        }

        if(voiceSearchService.get() != null) {
            voiceSearchService.get().delete();
            voiceSearchService.set(null);
        }

        if(conversionService.get() != null) {
            conversionService.get().delete();
            conversionService.set(null);
        }

        if(smcuService.get() != null) {
            smcuService.get().delete();
            smcuService.set(null);
        }
        lock.unlock();
    }

    @Nullable
    public static IUserDataService getUserDataService() throws IllegalStateException {
        lock.lock();
        try {
            return userDataService.get();
        }
        finally {
            lock.unlock();
        }
    }

    @Nullable
    public static IAnalyticsService getAnalyticsService() throws IllegalStateException {
        lock.lock();
        try {
            return analyticsService.get();
        }
        finally {
            lock.unlock();
        }
    }

    @Nullable
    public static IAudioPlayerService getAudioPlayerService() throws IllegalStateException {
        lock.lock();
        try {
            return audioPlayerService.get();
        }
        finally {
            lock.unlock();
        }
    }
	
	// Adding ISportsService instance
    @Nullable
    public static ISportsService getSportsService() throws IllegalStateException {
        lock.lock();
        try {
            return sportsService.get();
        }
        finally {
            lock.unlock();
        }
    }

    // Adding ISatSystemService instance
    @Nullable
    public static ISatSystemService getSatSystemService() throws IllegalStateException {
        lock.lock();
        try {
            return satSystemService.get();
        }
        finally {
            lock.unlock();
        }
    }

    // Adding IDiagnosticsService instance
    @Nullable
    public static IDiagnosticsService getDiagnosticsService() throws IllegalStateException {
        lock.lock();
        try {
            return diagnosticsService.get();
        }
        finally {
            lock.unlock();
        }
    }

    // Adding ISearchService instance
    @Nullable
    public static ISearchService getSearchService() throws IllegalStateException {
        lock.lock();
        try {
            return searchService.get();
        }
        finally {
            lock.unlock();
        }
    }

    @Nullable
    public static IVoiceSearchService getVoiceSearchService() throws IllegalStateException {
        lock.lock();
        try {
            return voiceSearchService.get();
        }
        finally {
            lock.unlock();
        }
    }

    @Nullable
    public static IConversionService getConversionService() throws IllegalStateException {
        lock.lock();
        try {
            return conversionService.get();
        }
        finally {
            lock.unlock();
        }
    }

    @Nullable
    public static ISMCUService getSmcuService() throws IllegalStateException {
        lock.lock();
        try {
            return smcuService.get();
        }
        finally {
            lock.unlock();
        }
    }

    static void listActiveServices() {
        final List<String> info = new ArrayList<String>();

        IUserDataService userDataService = getUserDataService();
        if(userDataService != null) {
            info.add("service: " + userDataService.getServiceName() + ", version: " + userDataService.getServiceVersion().getDisplayableVersion());
        }
        IAnalyticsService analyticsService = getAnalyticsService();
        if(analyticsService != null) {
            info.add("service: " + analyticsService.getServiceName() + ", version: " + analyticsService.getServiceVersion().getDisplayableVersion());
        }
        IAudioPlayerService audioPlayerService = getAudioPlayerService();
        if(audioPlayerService != null) {
            info.add("service: " + audioPlayerService.getServiceName() + ", version: " + audioPlayerService.getServiceVersion().getDisplayableVersion());
        }
        ISportsService sportsService = getSportsService();
        if(sportsService != null) {
            info.add("service: " + sportsService.getServiceName() + ", version: " + sportsService.getServiceVersion().getDisplayableVersion());
        }
        ISatSystemService satSystemService = getSatSystemService();
        if(satSystemService != null) {
            info.add("service: " + satSystemService.getServiceName() + ", version: " + satSystemService.getServiceVersion().getDisplayableVersion());
        }
        IDiagnosticsService diagnosticsService = getDiagnosticsService();
        if(diagnosticsService != null) {
            info.add("service: " + diagnosticsService.getServiceName() + ", version: " + diagnosticsService.getServiceVersion().getDisplayableVersion());
        }
        ISearchService searchService = getSearchService();
        if(searchService != null) {
            info.add("service: " + searchService.getServiceName() + ", version: " + searchService.getServiceVersion().getDisplayableVersion());
        }
        IVoiceSearchService voiceSearchService = getVoiceSearchService();
        if(voiceSearchService != null) {
            info.add("service: " + voiceSearchService.getServiceName() + ", version: " + voiceSearchService.getServiceVersion().getDisplayableVersion());
        }
        IConversionService conversionService = getConversionService();
        if(conversionService != null) {
            info.add("service: " + conversionService.getServiceName() + ", version: " + conversionService.getServiceVersion().getDisplayableVersion());
        }
        ISMCUService ismcuService = getSmcuService();
        if(ismcuService != null) {
            info.add("service: " + ismcuService.getServiceName() + ", version: " + ismcuService.getServiceVersion().getDisplayableVersion());
        }

        Log.i(TAG, "Active services:\n" + TextUtils.join(";\n", info));
    }

    static void listServices(ServiceManager serviceManager) {
        StdServiceInfoList serviceInfos = new StdServiceInfoList();
        serviceManager.getServiceInfoDirectory(serviceInfos);
        for(ServiceInfo serviceInfo : serviceInfos) {
            Log.i(TAG, "service: {description=" + serviceInfo.getDescription() +
                    ", isPublic=" + Boolean.toString(serviceInfo.getIsPublic()) +
                    ", serviceName=" + serviceInfo.getServiceName() +
                    ", shortDescription=" + serviceInfo.getShortDescription()
                    + "}");
        }
    }
}
