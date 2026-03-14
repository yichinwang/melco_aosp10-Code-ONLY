/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp;

import com.fca.uconnect.loader.ILoader;
import com.fca.uconnect.loader.ManagerLoader;
import com.fca.uconnect.loader.ILoader.ILoaderCallback;

import static androidx.core.app.NotificationCompat.PRIORITY_MIN;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Binder;
import android.os.IBinder;
import android.text.TextUtils;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.fca.uconnect.testapp.rpc.RpcParser;
import com.fca.uconnect.testapp.rpc.RpcRequest;
import com.fca.uconnect.testapp.tests.ManagerTest;
import com.fca.uconnect.testapp.tests.UserComfortManagerTest;
import com.fca.uconnect.testapp.tests.UserDataManagerTest;
import com.fca.uconnect.testapp.tests.ProfilesManagerTest;
import com.fca.uconnect.testapp.tests.VariantInfoManagerTest;
import com.fca.uconnect.testapp.tests.PersistFileManagerTest;
import com.fca.uconnect.testapp.tests.FrontCameraManagerTest;
import com.fca.uconnect.testapp.tests.LockoutManagerTest;
import com.fca.uconnect.testapp.tests.HardKeyManagerTest;
import com.fca.uconnect.testapp.tests.AudioManagerTest;
import com.fca.uconnect.testapp.tests.EventNotificationManagerTest;
import com.fca.uconnect.testapp.tests.SecureKeyManagerTest;
import com.fca.uconnect.testapp.tests.PowerModeManagerTest;
import com.fca.uconnect.testapp.tests.FcaSecureTimeManagerTest;
import com.fca.uconnect.testapp.tests.RSEManagerTest;
import com.fca.uconnect.testapp.tests.SettingsManagerTest;
import com.fca.uconnect.testapp.tests.TBMControllerTest;
import com.fca.uconnect.testapp.tests.VoiceRecognitionManagerTest;
import com.fca.uconnect.testapp.tests.can.EVManagerTest;
import com.fca.uconnect.testapp.tests.can.SRTManagerTest;
import com.fca.uconnect.testapp.tests.can.VehicleACNManagerTest;
import com.fca.uconnect.testapp.tests.can.VehicleComfortManagerTest;
import com.fca.uconnect.testapp.tests.can.VehicleConfigManagerTest;
import com.fca.uconnect.testapp.tests.can.VehicleCruiseControlManagerTest;
import com.fca.uconnect.testapp.tests.can.VehicleDriveStatusManagerTest;
import com.fca.uconnect.testapp.tests.can.VehicleExtrasManagerTest;
import com.fca.uconnect.testapp.tests.can.VehicleHVACManagerTest;
import com.fca.uconnect.testapp.tests.can.VehicleInputManagerTest;
import com.fca.uconnect.testapp.tests.can.VehiclePowerTrainManagerTest;
import com.fca.uconnect.testapp.tests.can.VehicleStatusManagerTest;
import com.fca.uconnect.testapp.tests.can.VehicleTripManagerTest;
import com.fca.uconnect.testapp.tests.can.VehicleUnitsManagerTest;
import com.fca.uconnect.testapp.tests.can.VehicleWarningManagerTest;
import com.fca.uconnect.testapp.tests.AppEventManagerTest;
import com.fca.uconnect.testapp.tests.nonuconnect.LidDataProviderServiceTest;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.ILidDataProvider;

import java.lang.SecurityException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;


public class MainService extends Service {

    private final Map<String, ManagerInstance<? extends ManagerTest>> mCaeManagers =
            new TreeMap<>();
    private final Map<String, ManagerInstance<? extends ManagerTest>> mNonUconnectManagers =
            new TreeMap<>();

    private CountDownLatch initLatch;
    private CountDownLatch managerLoadLatch;
    private ExecutorService executorSrv;

    public MainService() {
        mCaeManagers.put("IUserComfortManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IUserComfortManager",
                UserComfortManagerTest.class));
        mCaeManagers.put("IUserDataManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IUserDataManager",
                UserDataManagerTest.class));
        mCaeManagers.put("IProfilesManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IProfilesManager",
                ProfilesManagerTest.class));
        mCaeManagers.put("IVariantInfo",
                new ManagerInstance<>("com.fca.uconnect.managers.IVariantInfo",
                VariantInfoManagerTest.class));
        mCaeManagers.put("IPersistFileManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IPersistFileManager",
                PersistFileManagerTest.class));
        mCaeManagers.put("IFrontCameraManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IFrontCameraManager",
                FrontCameraManagerTest.class));
        mCaeManagers.put("ILockoutManager",
                new ManagerInstance<>("com.fca.uconnect.managers.ILockoutManager",
                LockoutManagerTest.class));
        mCaeManagers.put("IHardKeyManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IHardKeyManager",
                HardKeyManagerTest.class));
        mCaeManagers.put("IAudioManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IAudioManager",
                AudioManagerTest.class));
        mCaeManagers.put("IEventNotificationManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IEventNotificationManager",
                EventNotificationManagerTest.class));
        mCaeManagers.put("ISecureKeyManager",
                new ManagerInstance<>("com.fca.uconnect.managers.ISecureKeyManager",
                SecureKeyManagerTest.class));
        mCaeManagers.put("IPowerModeManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IPowerModeManager",
                PowerModeManagerTest.class));
        mCaeManagers.put("IFcaSecureTimeManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IFcaSecureTimeManager",
                FcaSecureTimeManagerTest.class));
        mCaeManagers.put("IRSEManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IRSEManager",
                RSEManagerTest.class));
        mCaeManagers.put("ISettingsManager",
                new ManagerInstance<>("com.fca.uconnect.managers.ISettingsManager",
                SettingsManagerTest.class));
        mCaeManagers.put("ITBMController",
                new ManagerInstance<>("com.fca.uconnect.managers.ITBMController",
                TBMControllerTest.class));
        mCaeManagers.put("IVoiceRecognitionManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IVoiceRecognitionManager",
                VoiceRecognitionManagerTest.class));
        mCaeManagers.put("IEVManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IEVManager",
                EVManagerTest.class));
        mCaeManagers.put("ISRTManager",
                new ManagerInstance<>("com.fca.uconnect.managers.ISRTManager",
                SRTManagerTest.class));
        mCaeManagers.put("IVehicleACNManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IVehicleACNManager",
                VehicleACNManagerTest.class));
        mCaeManagers.put("IVehicleComfortManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IVehicleComfortManager",
                VehicleComfortManagerTest.class));
        mCaeManagers.put("IVehicleConfigManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IVehicleConfigManager",
                VehicleConfigManagerTest.class));
        mCaeManagers.put("IVehicleCruiseControlManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IVehicleCruiseControlManager",
                VehicleCruiseControlManagerTest.class));
        mCaeManagers.put("IVehicleDriveStatusManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IVehicleDriveStatusManager",
                VehicleDriveStatusManagerTest.class));
        mCaeManagers.put("IVehicleExtrasManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IVehicleExtrasManager",
                VehicleExtrasManagerTest.class));
        mCaeManagers.put("IVehicleHVACManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IVehicleHVACManager",
                VehicleHVACManagerTest.class));
        mCaeManagers.put("IVehicleInputManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IVehicleInputManager",
                VehicleInputManagerTest.class));
        mCaeManagers.put("IVehiclePowerTrainManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IVehiclePowerTrainManager",
                VehiclePowerTrainManagerTest.class));
        mCaeManagers.put("IVehicleStatusManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IVehicleStatusManager",
                VehicleStatusManagerTest.class));
        mCaeManagers.put("IVehicleTripManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IVehicleTripManager",
                VehicleTripManagerTest.class));
        mCaeManagers.put("IVehicleUnitsManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IVehicleUnitsManager",
                VehicleUnitsManagerTest.class));
        mCaeManagers.put("IVehicleWarningManager",
                new ManagerInstance<>("com.fca.uconnect.managers.IVehicleWarningManager",
                VehicleWarningManagerTest.class));

        mNonUconnectManagers.put("LidDataProviderService",
                new ManagerInstance<>("com.mitsubishielectric.ahu.appservice.fcacarservice",
                "com.mitsubishielectric.ahu.appservice.fcacarservice.LidDataProviderService",
                LidDataProviderServiceTest.class));

        // this CountDownLatch blocks all incoming requests untill all managers are bounded
        initLatch = new CountDownLatch(mCaeManagers.size() + mNonUconnectManagers.size());
    }

    public class MainServiceBinder extends Binder {
        public Set<String> getAvailableCaeManagers() {
            try {
                initLatch.await();
                // sorting is performed after initialization of this list in constructor because
                // this data will not change
                return mCaeManagers.keySet();
            } catch (InterruptedException e) {
                ResponsePrinter.print(MainService.this,
                        ResponsePrinter.RPC_DEF_ID,
                        "getAvailableCaeManagers(): InterruptedException",
                        Log.ERROR);
            }
            return new HashSet<>(Collections.singletonList("Error occurred"));
        }

        public Set<String> getAvailableConnectedManagers() {
            try {
                initLatch.await();
                // sorting is performed after initialization of this list in constructor because
                // this data will not change
                return mCaeManagers.entrySet().stream()
                        .filter(e -> !filterCANManagers(e.getValue()))
                        .map(Map.Entry::getKey)
                        .collect(Collectors.toCollection(TreeSet::new));
            } catch (InterruptedException e) {
                ResponsePrinter.print(MainService.this,
                        ResponsePrinter.RPC_DEF_ID,
                        "getAvailableConnectedManagers(): InterruptedException",
                        Log.ERROR);
            }
            return new HashSet<>(Collections.singletonList("Error occurred"));
        }

        public Set<String> getAvailableCANManagers() {
            try {
                initLatch.await();
                // sorting is performed after initialization of this list in constructor because
                // this data will not change
                return mCaeManagers.entrySet().stream()
                        .filter(e -> filterCANManagers(e.getValue()))
                        .map(Map.Entry::getKey)
                        .collect(Collectors.toCollection(TreeSet::new));
            } catch (InterruptedException e) {
                ResponsePrinter.print(MainService.this,
                        ResponsePrinter.RPC_DEF_ID,
                        "getAvailableCANManagers(): InterruptedException",
                        Log.ERROR);
            }
            return new HashSet<>(Collections.singletonList("Error occurred"));
        }

        private boolean filterCANManagers(ManagerInstance manager) {
            return  manager.testCls.getPackage().getName().endsWith("can");
        }

        // managerId corresponds to the arrayList index of a corresponding element in mCaeManagers
        public Set<String> getAvailableMethods(String managerName) {
            Set<String> res = new HashSet<>(Collections.singletonList("Error occurred"));
            try {
                initLatch.await();
                // sorting is performed after retrieving of this list over reflection
                // during init process
                if (mNonUconnectManagers.containsKey(managerName)) {
                    res = mNonUconnectManagers.get(managerName).methods.keySet();
                } else if (mCaeManagers.containsKey(managerName)) {
                    res = mCaeManagers.get(managerName).methods.keySet();
                }
            } catch (InterruptedException e) {
                ResponsePrinter.print(MainService.this,
                        ResponsePrinter.RPC_DEF_ID,
                        "getAvailableMethods(" + managerName + "): InterruptedException",
                        Log.ERROR);
            }
            return res;
        }

        public void processGuiRequest(String managerName, String methodName) {
            try {
                initLatch.await();
            } catch (InterruptedException e) {
                ResponsePrinter.print(MainService.this,
                        ResponsePrinter.RPC_DEF_ID,
                        "invokeMethodWithDefParams(" + managerName + "," +
                        methodName+ "): InterruptedException",
                        Log.ERROR);
            }

            executorSrv.execute(() -> processGuiRequestAsync(managerName, methodName));
        }

        public void processCliRequest(String jsonObj) {
            try {
                initLatch.await();
            } catch (InterruptedException e) {
                ResponsePrinter.print(MainService.this,
                        ResponsePrinter.RPC_DEF_ID,
                        "invokeMethodWithDefParams(jsonObj): InterruptedException",
                        Log.ERROR);
            }

            executorSrv.execute(() -> processCliRequestAsync(jsonObj));
        }

        // parsingFoo might be null if a resulting object can be parsed just with toString() method
        public String invokeMethod(Object instance, Method method, Object[] arguments,
                IResultObjectParsingFunction parsingFoo) {
            try {
                initLatch.await();
            } catch (InterruptedException e) {
                ResponsePrinter.print(MainService.this,
                        ResponsePrinter.RPC_DEF_ID,
                        "invokeMethod(" + method.getName() + "): InterruptedException",
                        Log.ERROR);
            }

            return MethodInvocationExecutor.invokeMethod(
                    instance, method, arguments, parsingFoo);
        }

        private void processGuiRequestAsync(String managerName, String methodName) {
            // emulate rpc request
            RpcRequest rpcRequest = new RpcRequest();
            rpcRequest.setManager(managerName);
            rpcRequest.setMethod(methodName);
            // set SECURITY mode in order to pass default arguments to method
            rpcRequest.setMode(RpcRequest.MODE.SECURITY);
            rpcRequest.setId(ResponsePrinter.RPC_GUI_ID);

            processRpcRequest(rpcRequest);
        }

        private void processCliRequestAsync(String jsonObj) {
            // validate data of the rpc request
            RpcRequest rpcRequest = RpcParser.parseRpcRequest(jsonObj);
            if (!rpcRequest.isValid()) {
                ResponsePrinter.print(MainService.this,
                        ResponsePrinter.RPC_DEF_ID,
                        "processCliRequestAsync(): RpcRequest is invalid! " +
                        rpcRequest.getErrorMsg(),
                        Log.WARN);
                return;
            }

            processRpcRequest(rpcRequest);
        }

        private void processRpcRequest(RpcRequest rpcRequest) {
            String managerName = rpcRequest.getManager();
            ManagerInstance<? extends ManagerTest> manager = null;

            if (mNonUconnectManagers.containsKey(managerName)) {
                /** Processes requests to AIDL interfaces that are not part of Uconnect API.
                 *  It is designed to test API that Connected/CAN provides to 1stPartyApps. */
                 manager = mNonUconnectManagers.get(managerName);
            } else if (mCaeManagers.containsKey(managerName)) {
                manager = mCaeManagers.get(managerName);
            } else {
                ResponsePrinter.print(MainService.this,
                        ResponsePrinter.RPC_DEF_ID,
                        "processRpcRequest(rpcRequest): invalid manager name has been passed = " +
                        managerName,
                        // if invalid manager or method name is passed, consider it as
                        // algorithm error
                        Log.WARN);
                return;
            }

            ManagerTest test = createManagerTest(manager);
            // stop request processing if test is not available
            if (test == null) {
                return;
            }

            // print all methods by manager
            if (rpcRequest.getMethod().equals("*")) {
                String allMethods = TextUtils.join("\n",
                        getAvailableMethods(managerName).toArray());
                ResponsePrinter.print(MainService.this, rpcRequest.getId(), allMethods, Log.INFO);
                return;
            }

            if (test.invokeInternalMethodIfRequested(rpcRequest.getMethod(),
                    rpcRequest.getArguments())) {
                /* If the specific implementation of ManagerTest considers the obtained RpcRequest
                 * as an internal request that is meant for configuring specific ManagerTest,
                 * then skip request to the related UconnectManager and just delegate this
                 * RpcRequest to ManagerTest. */
                ResponsePrinter.print(MainService.this, rpcRequest.getId(),
                        test.getInfoMessage(), Log.INFO);
                return;
            } else {
                if (test.getErrorMessage() != null) {
                    ResponsePrinter.print(MainService.this, rpcRequest.getId(),
                            test.getErrorMessage(), Log.WARN);
                }
            }

            Method method = manager.methods.get(rpcRequest.getMethod());
            if (method == null) {
                ResponsePrinter.print(MainService.this,
                        ResponsePrinter.RPC_DEF_ID,
                        "processRpcRequest(rpcRequest): invalid method name has been passed = " +
                                rpcRequest.getMethod(),
                        // if invalid manager or method name is passed, consider it as
                        // algorithm error
                        Log.WARN);
                return;
            }

            Object[] arguments = null;

            if (method.getParameterCount() == 0) {
                arguments = new Object[0];
            } else if (rpcRequest.getMode() != RpcRequest.MODE.SECURITY) {
                arguments = test.getArgumentsByMethod(method, rpcRequest.getArguments());
            } else {
                arguments = test.getDefArgumentsByMethod(method);
            }

            // If null has been returned, then parsing error has occurred.
            // Rpc request processing must be ended. All messages that uncover details of an error
            // must be retrieved and printed.
            if (arguments == null) {
                ResponsePrinter.print(MainService.this,
                    rpcRequest.getId(), test.getErrorMessage(), Log.WARN);
                return;
            }

            // if a FcaCallback of the requested ManagerTest has been interacted with
            // (reg/unreg API has been requested), then retrieve it and initialize
            // in order to get it properly logged
            FcaCallback cb = test.getFcaCallback();
            if (cb != null) {
                cb.setContext(MainService.this);
                cb.setLogId(rpcRequest.getId());
            }

            if (manager.managerInstance != null) {
                String result = invokeMethod(manager.managerInstance, method, arguments,
                        test.getParsingFunctionByMethod(method));
                ResponsePrinter.print(MainService.this,
                    rpcRequest.getId(), result, Log.INFO);
            } else {
                ResponsePrinter.print(MainService.this,
                        ResponsePrinter.RPC_DEF_ID,
                        "ManagerInstance is null, it seems that the requested manager has not been initialized. Cannot invoke method",
                        Log.ERROR);
            }
        }

        // this method returns null if there is no manager with specified name
        // (or some exception occurred during object creation)
        // in this case, warning msg must be printed and rpc request is ended
        private ManagerTest createManagerTest(ManagerInstance<? extends ManagerTest> manager) {
            ManagerTest res = null;

            try {
                res = manager.testCls.newInstance();
            } catch (IllegalAccessException e) {
                ResponsePrinter.print(MainService.this,
                        ResponsePrinter.RPC_DEF_ID,
                        "createManagerTest(" + manager.fullQualifiedName +
                        "): IllegalAccessException",
                        Log.ERROR);
            } catch (InstantiationException e) {
                ResponsePrinter.print(MainService.this,
                        ResponsePrinter.RPC_DEF_ID,
                        "createManagerTest(" + manager.fullQualifiedName +
                        "): InstantiationException",
                        Log.ERROR);
            }
            return res;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return new MainServiceBinder();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        startForeground(1, createGreetingsNotification());

        executorSrv = Executors.newSingleThreadExecutor();

        // bind to all uconnect managers and retrieve available methods
        executorSrv.execute(() -> {
            // must be executed sequentially because they use the same "managerLoadLatch"
            bindToManagersAndRetrieveMethods();
            bindToNonUconnectManagersAndRetrieveMethods();
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        executorSrv.shutdown();
        try {
            if (!executorSrv.awaitTermination(500, TimeUnit.MILLISECONDS)) {
                executorSrv.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorSrv.shutdownNow();
        }
    }

    private final ILoaderCallback mILoaderCallback = new ILoaderCallback() {
        @Override
        public void onManagerFailure(String managerName) {
            ResponsePrinter.print(MainService.this,
                    ResponsePrinter.RPC_DEF_ID,
                    "onManagerLoadFailure: " + managerName,
                    Log.ERROR);
            initLatch.countDown();
            managerLoadLatch.countDown();
        }
        @Override
        public void onManagerReady(String fullQualifiedManagerName, Object managerInstance) {
            String managerName = fullQualifiedManagerName.replace(
                    ManagerInstance.UCONNECT_PACKAGE_NAME_PREFIX, "");
            mCaeManagers.get(managerName).managerInstance = managerInstance;
            ResponsePrinter.print(MainService.this,
                    ResponsePrinter.RPC_DEF_ID,
                    "onManagerConnected: " + managerName,
                    Log.INFO, false);
            initLatch.countDown();
            managerLoadLatch.countDown();
        }
    };

    private final ServiceConnection mNonUconnectConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            // remove '.' from the name of the manager
            String managerName = name.getShortClassName().substring(1);

            mNonUconnectManagers.get(managerName).managerInstance =
                    ILidDataProvider.Stub.asInterface(service);
            ResponsePrinter.print(MainService.this,
                    ResponsePrinter.RPC_DEF_ID,
                    "onManagerConnected: " + managerName,
                    Log.INFO, false);
            initLatch.countDown();
            managerLoadLatch.countDown();
        }

        private void onManagerFailure(String managerName) {
            ResponsePrinter.print(MainService.this,
                    ResponsePrinter.RPC_DEF_ID,
                    "onManagerLoadFailure: " + managerName,
                    Log.ERROR);
            initLatch.countDown();
            managerLoadLatch.countDown();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            onManagerFailure(name.getClassName());
        }

        @Override
        public void onBindingDied(ComponentName name) {
            onManagerFailure(name.getClassName());
        }

        @Override
        public void onNullBinding(ComponentName name) {
            onManagerFailure(name.getClassName());
        }
    };

    private void bindToNonUconnectManagersAndRetrieveMethods() {
        for (Map.Entry<String, ManagerInstance<? extends ManagerTest>> kv:
                mNonUconnectManagers.entrySet()) {
            managerLoadLatch = new CountDownLatch(1);

            try {
                Intent bindingIntent = new Intent();
                bindingIntent.setClassName(
                        kv.getValue().packageName, kv.getValue().fullQualifiedName);
                bindService(bindingIntent, mNonUconnectConnection, BIND_AUTO_CREATE);
            } catch (SecurityException ex) {
                for (int i = 0; i < mNonUconnectManagers.size(); i++) {
                    initLatch.countDown();
                }

                ResponsePrinter.print(MainService.this,
                        ResponsePrinter.RPC_DEF_ID,
                        "the signature of app is not a platform now, so the test application is currently in the 2nd-party application mode",
                        Log.WARN);
                return;
            }

            // wait until this manager is loaded before attempting to retrieve the list of managers
            try {
                managerLoadLatch.await();
            } catch (InterruptedException e) {
                ResponsePrinter.print(MainService.this,
                        ResponsePrinter.RPC_DEF_ID,
                        "bindToManagersAndRetrieveMethods(): InterruptedException",
                        Log.ERROR);
            }

            if (kv.getValue().managerInstance == null) {
                ResponsePrinter.print(MainService.this,
                        ResponsePrinter.RPC_DEF_ID,
                        "ManagerInstance is null, it seems that the requested manager has not been initialized. Cannot retrieve methods of " +
                        kv.getKey(),
                        Log.ERROR);
                continue;
            }

            Method[] methods = kv.getValue().managerInstance.getClass().getDeclaredMethods();
            kv.getValue().methods.putAll(Arrays.stream(methods)
                    .filter(method -> isMethodAvailable(method))
                    .collect(Collectors.toMap(Method::getName,method -> method)));

            // there is no need in additional sorting because TreeMap is used
            //manager.methods.sort(new ManagerInstance.MethodComparator());
        }
    }

    private void bindToManagersAndRetrieveMethods() {
        for (Map.Entry<String, ManagerInstance<? extends ManagerTest>> kv:
             mCaeManagers.entrySet()) {
            ILoader mLoader = new ManagerLoader();
            managerLoadLatch = new CountDownLatch(1);

            mLoader.getManager(kv.getValue().fullQualifiedName, mILoaderCallback, MainService.this);

            // wait until this manager is loaded before attempting to retrieve the list of managers
            try {
                managerLoadLatch.await();
            } catch (InterruptedException e) {
                ResponsePrinter.print(MainService.this,
                        ResponsePrinter.RPC_DEF_ID,
                        "bindToManagersAndRetrieveMethods(): InterruptedException",
                        Log.ERROR);
            }

            if (kv.getValue().managerInstance == null) {
                ResponsePrinter.print(MainService.this,
                        ResponsePrinter.RPC_DEF_ID,
                        "ManagerInstance is null, it seems that the requested manager has not been initialized. Cannot retrieve methods of " +
                        kv.getKey(),
                        Log.ERROR);
                continue;
            }

            Method[] methods = kv.getValue().managerInstance.getClass().getDeclaredMethods();
            kv.getValue().methods.putAll(Arrays.stream(methods)
                    .filter(method -> isMethodAvailable(method))
                    .collect(Collectors.toMap(Method::getName,method -> method)));

            // there is no need in additional sorting because TreeMap is used
            //manager.methods.sort(new ManagerInstance.MethodComparator());
        }
    }

    private boolean isMethodAvailable(Method method) {
        return Modifier.isPublic(method.getModifiers()) && !method.getName().startsWith("lambda");
    }

    private Notification createGreetingsNotification() {
        NotificationManager notificationManager = (NotificationManager) getSystemService(
                Context.NOTIFICATION_SERVICE);

        // create notification channel
        String channelId = "main_service_channelid";
        String channelName = "main_service_channel";
        NotificationChannel channel = new NotificationChannel(channelId, channelName,
                NotificationManager.IMPORTANCE_HIGH);
        channel.setImportance(NotificationManager.IMPORTANCE_NONE);
        channel.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);
        notificationManager.createNotificationChannel(channel);

        NotificationCompat.Builder notificationBuilder =
                new NotificationCompat.Builder(this, channelId);
        Notification notification = notificationBuilder.setOngoing(true)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setPriority(PRIORITY_MIN)
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .setContentText("CAE_testApp's service is up and running!")
                .build();

        return notification;
    }
}
