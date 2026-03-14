/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import android.content.Context;
import android.net.wifi.WifiManager;

import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.appservice.ota.common.LogdogAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.UpdateType;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.PrevMCPUUpdateResolver;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.UpdateArbiter;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.UpdateSyncLock;
import com.mitsubishielectric.ahu.appservice.ota.common.bootcontrol.BootControl;
import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.CpuComHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.VcpuInfoManager;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.HMIAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.IHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.RegularUpdateHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.SilentUpdateHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.ism.ISMAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.BrickCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.ConnectionCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.DownloadFailedClock;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.DownloadRetryCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.FOTAErrorStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.IPersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.InstallRetryCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStoreEngMode;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.PostponeCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.SharedPersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.VersionStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.UpdateSyncRetryCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WhatsNew;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WifiConfig;
import com.mitsubishielectric.ahu.appservice.ota.common.rearcamera.RearCameraStateTracker;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdater;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.endpoint.EthernetEndpointUpdater;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.MCPUUpdaterRB;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.sxm.SiriusXMUpdater;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.VCPUUpdater;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.EVcpuUpdatePhase;
import com.mitsubishielectric.ahu.appservice.ota.common.usb.USBReceiver;
import com.mitsubishielectric.ahu.appservice.ota.common.xml.ReleaseNotesXMLParser;
import com.mitsubishielectric.ahu.appservice.ota.rb.battery.BatteryHelper;
import com.mitsubishielectric.ahu.appservice.ota.rb.condition.ConditionChecker;
import com.mitsubishielectric.ahu.appservice.ota.rb.condition.TBMFreeUpdateTrigger;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.DoorStateHandler;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.OutsideRTCListener;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.TBMUpdateAvailableHandler;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeDatabase;
import com.mitsubishielectric.ahu.appservice.ota.rb.manager.UpdateStateManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.net.NetworkSelectionManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.net.WiFiClientHelper;
import com.mitsubishielectric.ahu.appservice.ota.rb.net.WiFiClientManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.persist.LogSnapshotMaxCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.persist.OutOfSyncMessageCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.persist.PersistentRetryCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.persist.PowerLossResumeCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.InteractiveClockManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.PersistUpdateScheduler;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.UpdateScheduler;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.tcclient.TCClientManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.treexml.TreeXmlHelper;
import com.mitsubishielectric.ahu.appservice.ota.rb.unpack.Unpacker;
import com.mitsubishielectric.ahu.appservice.ota.rb.usb.USBReceiverProxy;
import com.mitsubishielectric.ahu.appservice.ota.rb.WifiLogdogFCAdapter;

import java.util.List;

public class OuterFacade {
    private Initializer mInitializer;

    private EngModeDatabase mEngModeDatabase;
    private Unpacker mUnpacker;
    private IUpdater mMCPUUpdater;
    private IUpdater mVCPUUpdater;
    private IUpdater mSiriusXMUpdater;
    private IUpdater mEthernetEndpointUpdater;
    private InteractiveClockManager mInteractiveClockManager;
    private ServerUrlResolver mServerUrlResolver;
    private SmmAdapter mSmmAdapter;
    private TBMUpdateAvailableHandler mTbmUpdateAvailableHandler;
    private OutsideRTCListener mOutsideRTCListener;
    private OutOfSyncMessageCounter mOutOfSyncMessageCounter;
    private LogSnapshotMaxCounter mLogSnapshotMaxCounter;
    private IHMINotifier mHMINotifier;
    private HMIAdapter mHMIAdapter;
    private BrickCounter mBrickCounter;
    private BootControl mBootControl;
    private UpdateSyncRetryCounter mUpdateSyncRetryCounter;
    private PostponeCounter mPostponeCounter;
    private DoorStateHandler mDoorStateHandler;
    private WhatsNew mWhatsNew;
    private UpdateScheduler mUpdateScheduler;
    private PersistUpdateScheduler mPersistUpdateScheduler;
    private LogdogAdapter mLogdogAdapter;
    private PrefsPersister mPrefsPersister;
    private RearCameraStateTracker mRearCameraStateTracker;
    private ISMAdapter mIsmAdapter;
    private ConditionChecker mConditionChecker;
    private BatteryHelper mBatteryHelper;
    private NetworkSelectionManager mNetworkSelectionManager;
    private WiFiClientManager mWiFiClientManager;
    private WiFiClientHelper mWiFiClientHelper;
    private WifiConfig mWifiConfig;
    private ConnectionCounter mConnectionCounter;
    private DownloadRetryCounter mDownloadRetryCounter;
    private InstallRetryCounter mInstallRetryCounter;
    private PowerLossResumeCounter mPowerLossResumeCounter;
    private FOTAErrorStore mFOTAErrorStore;
    private VersionStore mVersionStore;
    private DownloadFailedClock mDownloadFailedClock;
    private ReportTimeoutHandler mReportTimeoutHandler;
    private TBMFreeUpdateTrigger mTBMFreeUpdateTrigger;
    private UpdateStateManager mUpdateStateManager;
    private CheckUpdateTimeoutHandler mCheckUpdateTimeoutHandler;
    private UpdateArbiter mUpdateArbiter;
    private UpdateSyncLock mUpdateSyncLock;
    private ArbiterServiceController mArbiterServiceController;
    private WifiLogdogFCAdapter mWifiLogdogFCAdapter;
    private PackageInfoHelper mPackageInfoHelper;
    private ReleaseNotesXMLParser mReleaseNotesXMLParser;
    private USBReceiver mUSBReceiver;
    private ConsistencyChecker mConsistencyChecker;
    private VcpuInfoManager mVcpuInfoManager;
    private IPersistentStore mSharedPersistentStore;
    private TreeXmlHelper mTreeXmlHelper;
    private PrevMCPUUpdateResolver mPrevMCPUUpdateResolver;
    private TCClientManager mTCClientManager;

    public OuterFacade(Context context, FOTAStateMachine stateMachine, UpdateType updateType) {
        mInitializer = new Initializer(context, stateMachine, updateType);
    }

    public Initializer getInitializer() {
        return mInitializer;
    }

    public OuterFacade setSilentUpdateEnabled(boolean isSilent) {
        if (isSilent) {
            mHMINotifier = new SilentUpdateHMINotifier(mHMIAdapter);
        }

        return this;
    }

    protected OuterFacade setVcpuUpdaterWithPhases(List<EVcpuUpdatePhase> updatePhases) {
        getInitializer().initVCPUUpdater(updatePhases);
        return this;
    }

    public EngModeDatabase getEngModeDatabase() {
        getInitializer().initEngModeDatabaseIfNeeded();
        return mEngModeDatabase;
    }

    public Unpacker getUnpacker() {
        getInitializer().initUnpackerIfNeeded();
        return mUnpacker;
    }

    public IUpdater getMCPUUpdater() {
        getInitializer().initMCPUUpdaterIfNeeded();
        return mMCPUUpdater;
    }

    public IUpdater getVCPUUpdater() {
        getInitializer().initVCPUUpdaterIfNeeded();
        return mVCPUUpdater;
    }

    public IUpdater getSiriusXMUpdater() {
        getInitializer().initSiriusXMUpdaterIfNeeded();
        return mSiriusXMUpdater;
    }

    public IUpdater getEthernetEndpointUpdater() {
        getInitializer().initEthernetEndpointUpdater();
        return mEthernetEndpointUpdater;
    }

    public InteractiveClockManager getInteractiveClockManager() {
        getInitializer().initInteractiveClockManagerIfNeeded();
        return mInteractiveClockManager;
    }

    public SmmAdapter getSmmAdapter() {
        getInitializer().initSmmAdapterIfNeeded();
        return mSmmAdapter;
    }

    public TBMUpdateAvailableHandler getTbmUpdateAvailableHandler() {
        getInitializer().initTbmUpdateAvailableHandlerIfNeeded();
        return mTbmUpdateAvailableHandler;
    }

    public OutsideRTCListener getOutsideRTCListener() {
        getInitializer().initOutsideRTCListenerIfNeeded();
        return mOutsideRTCListener;
    }

    public OutOfSyncMessageCounter getOutOfSyncMessageCounter() {
        getInitializer().initOutOfSyncMessageCounterIfNeeded();
        return mOutOfSyncMessageCounter;
    }

    public LogSnapshotMaxCounter getLogSnapshotCounter() {
        getInitializer().initLogSnapshotCounterIfNeeded();
        return mLogSnapshotMaxCounter;
    }

    public IHMINotifier getHMINotifier() {
        getInitializer().initHMINotifierIfNeeded();
        return mHMINotifier;
    }

    public HMIAdapter getHMIAdapter() {
        getInitializer().initHMIAdapterIfNeeded();
        return mHMIAdapter;
    }

    public BrickCounter getBrickCounter() {
        getInitializer().initBrickCounterIfNeeded();
        return mBrickCounter;
    }

    public BootControl getBootControl() {
        getInitializer().initBootControlIfNeeded();
        return mBootControl;
    }

    public UpdateSyncRetryCounter getUpdateSyncRetryCounter() {
        getInitializer().initUpdateSyncRetryCounterIfNeeded();
        return mUpdateSyncRetryCounter;
    }

    public PostponeCounter getPostponeCounter() {
        getInitializer().initPostponeCounterIfNeeded();
        return mPostponeCounter;
    }

    public DoorStateHandler getDoorStateHandler() {
        getInitializer().initDoorStateHandlerIfNeeded();
        return mDoorStateHandler;
    }

    public WhatsNew getWhatsNew() {
        getInitializer().initWhatsNewIfNeeded();
        return mWhatsNew;
    }

    public UpdateScheduler getUpdateScheduler() {
        getInitializer().initUpdateSchedulerIfNeeded();
        return mUpdateScheduler;
    }

    public PersistUpdateScheduler getPersistUpdateScheduler() {
        getInitializer().initScheduleManagerIfNeeded();
        return mPersistUpdateScheduler;
    }

    public LogdogAdapter getLogdogAdapter() {
        getInitializer().initLogdogAdapterIfNeeded();
        return mLogdogAdapter;
    }

    public PrefsPersister getPrefsPersister() {
        getInitializer().initPrefsPersisterIfNeeded();
        return mPrefsPersister;
    }

    public RearCameraStateTracker getRearCameraStateTracker() {
        getInitializer().initRearCameraStateTrackerIfNeeded();
        return mRearCameraStateTracker;
    }

    public ISMAdapter getIsmAdapter() {
        getInitializer().initIsmAdapterIfNeeded();
        return mIsmAdapter;
    }

    public ConditionChecker getConditionChecker() {
        getInitializer().initConditionCheckerIfNeeded();
        return mConditionChecker;
    }

    public BatteryHelper getBatteryHelper() {
        getInitializer().initBatteryHelperIfNeeded();
        return mBatteryHelper;
    }

    public NetworkSelectionManager getNetworkSelectionManager() {
        getInitializer().initNetworkSelectionManagerIfNeeded();
        return mNetworkSelectionManager;
    }

    public WiFiClientManager getWiFiClientManager() {
        getInitializer().initWiFiClientManagerIfNeeded();
        return mWiFiClientManager;
    }

    public WiFiClientHelper getWiFiClientHelper() {
        getInitializer().initWiFiClientHelperIfNeeded();
        return mWiFiClientHelper;
    }

    public WifiConfig getWifiConfig() {
        getInitializer().initWifiConfigIfNeeded();
        return mWifiConfig;
    }

    public ConnectionCounter getConnectionCounter() {
        getInitializer().initConnectionCounterIfNeeded();
        return mConnectionCounter;
    }

    public DownloadRetryCounter getDownloadRetryCounter() {
        getInitializer().initDownloadRetryCounter();
        return mDownloadRetryCounter;
    }

    public InstallRetryCounter getInstallRetryCounter() {
        getInitializer().initInstallRetryCounterIfNeeded();
        return mInstallRetryCounter;
    }

    public PowerLossResumeCounter getPowerLossResumeCounter() {
        getInitializer().initPowerLossResumeCounterIfNeeded();
        return mPowerLossResumeCounter;
    }

    public FOTAErrorStore getFOTAErrorStore() {
        getInitializer().initFOTAErrorStoreIfNeeded();
        return mFOTAErrorStore;
    }

    public VersionStore getVersionStore() {
        getInitializer().initVersionStoreIfNeeded();
        return mVersionStore;
    }

    public DownloadFailedClock getDownloadFailedClock() {
        getInitializer().initDownloadFailedClockIfNeeded();
        return mDownloadFailedClock;
    }

    public ReportTimeoutHandler getReportTimeoutHandler() {
        getInitializer().initReportTimeoutHandlerIfNeeded();
        return mReportTimeoutHandler;
    }

    public TBMFreeUpdateTrigger getTBMFreeUpdateTrigger() {
        getInitializer().initTBMFreeUpdateTriggerIfNeeded();
        return mTBMFreeUpdateTrigger;
    }

    public UpdateStateManager getUpdateStateManager() {
        getInitializer().initUpdateStateManagerIfNeeded();
        return mUpdateStateManager;
    }

    public CheckUpdateTimeoutHandler getCheckUpdateTimeoutHandler() {
        getInitializer().initCheckUpdateTimeoutHandlerIfNeeded();
        return mCheckUpdateTimeoutHandler;
    }

    public UpdateArbiter getUpdateArbiter() {
        getInitializer().initUpdateArbiterIfNeeded();
        return mUpdateArbiter;
    }

    public UpdateSyncLock getUpdateSyncLock() {
        getInitializer().initUpdateSyncLockNeeded();
        return mUpdateSyncLock;
    }

    public ArbiterServiceController getArbitrationController() {
        getInitializer().initArbiterServiceControllerIfNeeded();
        return mArbiterServiceController;
    }

    public WifiLogdogFCAdapter getLogdogFCAdapter() {
        getInitializer().initLogdogFCAdapterIfNeeded();
        return mWifiLogdogFCAdapter;
    }

    public PackageInfoHelper getPackageInfoHelper() {
        getInitializer().initPackageInfoHelper();
        return mPackageInfoHelper;
    }

    public ReleaseNotesXMLParser getReleaseNotesXMLParser() {
        getInitializer().initReleaseNotesXMLParser();
        return mReleaseNotesXMLParser;
    }

    public VcpuInfoManager getVcpuInFoManager() {
        getInitializer().initVcpuInfoManagerIfNeeded();
        return mVcpuInfoManager;
    }

    public PrevMCPUUpdateResolver getPrevMCPUUpdateResolver() {
        getInitializer().initPrevMCPUUpdateResolver();
        return mPrevMCPUUpdateResolver;
    }

    public TreeXmlHelper getTreeXmlHelper() {
        getInitializer().initTreeXmlHelperIfNeeded();
        return mTreeXmlHelper;
    }

    public ConsistencyChecker getConsistencyChecker() {
        getInitializer().initConsistencyCheckerIfNeeded();
        return mConsistencyChecker;
    }

    public IPersistentStore getSharedPersistentStore() {
        getInitializer().initSharedPersistentStore();
        return mSharedPersistentStore;
    }

    public TCClientManager getTCClientManager() {
        getInitializer().initTCClientManagerIfNeeded();
        return mTCClientManager;
    }

    public class Initializer {
        private Context mContext;
        private FOTAStateMachine mFotaStateMachine;
        private UpdateType mUpdateType;
        private PersistentStore mPersistentStore;
        private PersistentStoreEngMode mPersistentStoreEngMode;

        Initializer(Context context, FOTAStateMachine stateMachine, UpdateType updateType) {
            mContext = context;
            mFotaStateMachine = stateMachine;
            mUpdateType = updateType;
            mPersistentStore = new PersistentStore(mContext, mUpdateType);
            mPersistentStoreEngMode = new PersistentStoreEngMode(mContext);
        }

        public synchronized Initializer initUnpackerIfNeeded() {

            if (mUnpacker == null) {
                mUnpacker = new Unpacker(mFotaStateMachine, mContext);
            }
            return this;
        }

        public synchronized Initializer initMCPUUpdaterIfNeeded() {
            if (mMCPUUpdater == null) {
                UpdaterListenerProxy proxy = new UpdaterListenerProxy(mFotaStateMachine);
                mMCPUUpdater = new MCPUUpdaterRB(proxy);
            }
            return this;
        }

        public synchronized Initializer initVCPUUpdaterIfNeeded() {
            if (mVCPUUpdater == null) {
                mVCPUUpdater = new VCPUUpdater(new UpdaterListenerProxy(mFotaStateMachine), mContext,
                        getPackageInfoHelper().getPackageInfo());
            }
            return this;
        }

        public synchronized Initializer initVCPUUpdater(List<EVcpuUpdatePhase> updatePhases) {
            mVCPUUpdater = new VCPUUpdater(new UpdaterListenerProxy(mFotaStateMachine), mContext, updatePhases);
            return this;
        }

        public synchronized Initializer initSiriusXMUpdaterIfNeeded() {
            if (mSiriusXMUpdater == null) {
                mSiriusXMUpdater = new SiriusXMUpdater(
                        new UpdaterListenerProxy(mFotaStateMachine),
                        mContext,
                        getPackageInfoHelper().getPackageInfo().getSiriusFilePath());
            }
            return this;
        }

        public synchronized Initializer initEthernetEndpointUpdater() {
            if (mEthernetEndpointUpdater == null) {
                UpdaterListenerProxy updateListenerProxy = new UpdaterListenerProxy(mFotaStateMachine);
                mEthernetEndpointUpdater = new EthernetEndpointUpdater(updateListenerProxy, mContext);
            }
            return this;
        }

        public synchronized Initializer  initInteractiveClockManagerIfNeeded() {
            if (mInteractiveClockManager == null) {
                mInteractiveClockManager = new InteractiveClockManager(getOutsideRTCListener());
            }
            return this;
        }

        public synchronized Initializer initServerUrlResolver() {
            if (mServerUrlResolver == null) {
                mServerUrlResolver = new ServerUrlResolver(getEngModeDatabase(), getSmmAdapter());
            }
            return this;
        }

        public synchronized Initializer initSmmAdapterIfNeeded() {
            if (mSmmAdapter == null) {
                mSmmAdapter = new SmmAdapter(mFotaStateMachine, mFotaStateMachine.getFacade());
            }
            return this;
        }

        public synchronized Initializer initTbmUpdateAvailableHandlerIfNeeded() {
            if (mTbmUpdateAvailableHandler == null) {
                mTbmUpdateAvailableHandler =
                        new TBMUpdateAvailableHandler(
                                new TBMUpdateAvailableListenerProxy(mFotaStateMachine));
            }
            return this;
        }

        public synchronized Initializer initOutsideRTCListenerIfNeeded() {
            if (mOutsideRTCListener == null) {
                mOutsideRTCListener = new OutsideRTCListener(mFotaStateMachine);
            }
            return this;
        }

        public synchronized Initializer initOutOfSyncMessageCounterIfNeeded() {
            if (mOutOfSyncMessageCounter == null) {
                mOutOfSyncMessageCounter = new OutOfSyncMessageCounter(mPersistentStore);
            }
            return this;
        }

        public synchronized Initializer initLogSnapshotCounterIfNeeded() {
            if (mLogSnapshotMaxCounter == null) {
                mLogSnapshotMaxCounter = new LogSnapshotMaxCounter(mPersistentStore);
            }
            return this;
        }

        public synchronized Initializer initHMINotifierIfNeeded() {
            if (mHMINotifier == null) {
                mHMINotifier = new RegularUpdateHMINotifier(getHMIAdapter(), Const.CATEGORY_WIFI_UPDATE);
            }
            return this;
        }

        public synchronized Initializer initHMIAdapterIfNeeded() {
            if (mHMIAdapter == null) {
                mHMIAdapter = new HMIAdapter(new HMIProxy(mFotaStateMachine), mContext);
            }
            return this;
        }

        public synchronized Initializer initBrickCounterIfNeeded() {
            if (mBrickCounter == null) {
                mBrickCounter = new BrickCounter(mPersistentStore);
            }
            return this;
        }

        public synchronized Initializer initBootControlIfNeeded() {
            if (mBootControl == null) {
                mBootControl = new BootControl();
            }
            return this;
        }

        public synchronized Initializer initUpdateSyncRetryCounterIfNeeded() {
            if (mUpdateSyncRetryCounter == null) {
                mUpdateSyncRetryCounter = new UpdateSyncRetryCounter(getSharedPersistentStore());
            }
            return this;
        }

        public synchronized Initializer initPostponeCounterIfNeeded() {
            if (mPostponeCounter == null) {
                mPostponeCounter = new PostponeCounter(mPersistentStore);
            }
            return this;
        }

        public synchronized Initializer initDoorStateHandlerIfNeeded() {
            if (mDoorStateHandler == null) {
                mDoorStateHandler = new DoorStateHandler(new DoorStateProxy(mFotaStateMachine));
            }
            return this;
        }

        public Initializer initWhatsNewIfNeeded() {
            if (mWhatsNew == null) {
                mWhatsNew = new WhatsNew(mPersistentStore);
            }
            return this;
        }

        public synchronized Initializer initUpdateSchedulerIfNeeded() {
            if (mUpdateScheduler == null) {
                mUpdateScheduler = new UpdateScheduler(mFotaStateMachine);
            }
            return this;
        }

        public synchronized Initializer initScheduleManagerIfNeeded() {
            if (mPersistUpdateScheduler == null) {
                mPersistUpdateScheduler = new PersistUpdateScheduler(mPersistentStore,
                        getInteractiveClockManager(), getUpdateScheduler());
            }
            return this;
        }

        public synchronized Initializer initLogdogAdapterIfNeeded() {
            if (mLogdogAdapter == null) {
                mLogdogAdapter = new LogdogAdapter();
            }
            return this;
        }

        public synchronized Initializer initPrefsPersisterIfNeeded() {
            if (mPrefsPersister == null) {
                mPrefsPersister = new PrefsPersister(mPersistentStore);
            }
            return this;
        }

        public synchronized Initializer initEngModeDatabaseIfNeeded() {
            if (mEngModeDatabase == null) {
                mEngModeDatabase = new EngModeDatabase(mPersistentStoreEngMode);
            }
            return this;
        }

        public synchronized Initializer initRearCameraStateTrackerIfNeeded() {
            if (mRearCameraStateTracker == null) {
                mRearCameraStateTracker = new RearCameraStateTracker(getIsmAdapter());
            }
            return this;
        }

        public synchronized Initializer initIsmAdapterIfNeeded() {
            if (mIsmAdapter == null) {
                mIsmAdapter = new WifiIsmAdapter(mFotaStateMachine);
                mIsmAdapter.connectToISM(mContext);
            }
            return this;
        }

        public synchronized Initializer initConditionCheckerIfNeeded() {
            if (mConditionChecker == null) {
                mConditionChecker = new ConditionChecker(getBatteryHelper());
            }
            return this;
        }

        public synchronized Initializer initBatteryHelperIfNeeded() {
            if (mBatteryHelper == null) {
                mBatteryHelper = new BatteryHelper();
            }
            return this;
        }

        public synchronized Initializer initNetworkSelectionManagerIfNeeded() {
            if (mNetworkSelectionManager == null) {
                mNetworkSelectionManager = new NetworkSelectionManager(mFotaStateMachine, mFotaStateMachine.getFacade());
            }
            return this;
        }

        public synchronized Initializer initWiFiClientManagerIfNeeded() {
            if (mWiFiClientManager == null) {
                mWiFiClientManager = new WiFiClientManager();
            }
            return this;
        }

        public synchronized Initializer initWiFiClientHelperIfNeeded() {
            if (mWiFiClientHelper == null) {
                mWiFiClientHelper = new WiFiClientHelper(getConnectionCounter());
            }
            return this;
        }

        public synchronized Initializer initWifiConfigIfNeeded() {
            if (mWifiConfig == null) {
                mWifiConfig = new WifiConfig(mPersistentStore);
            }
            return this;
        }

        public synchronized Initializer initConnectionCounterIfNeeded() {
            if (mConnectionCounter == null) {
                mConnectionCounter = new ConnectionCounter(mPersistentStore);
            }
            return this;
        }

        public synchronized Initializer initDownloadRetryCounter() {
            if (mDownloadRetryCounter == null) {
                mDownloadRetryCounter = new DownloadRetryCounter(new PersistentRetryCounter(mContext));
            }
            return this;
        }

        public synchronized Initializer initInstallRetryCounterIfNeeded() {
            if (mInstallRetryCounter == null) {
                mInstallRetryCounter = new InstallRetryCounter(mPersistentStore);

            }
            return this;
        }

        public synchronized Initializer initPowerLossResumeCounterIfNeeded() {
            if (mPowerLossResumeCounter == null) {
                mPowerLossResumeCounter = new PowerLossResumeCounter(mPersistentStore);
            }
            return this;
        }

        public synchronized Initializer initFOTAErrorStoreIfNeeded() {
            if (mFOTAErrorStore == null) {
                mFOTAErrorStore = new FOTAErrorStore(getSharedPersistentStore());
            }
            return this;
        }

        public synchronized Initializer initVersionStoreIfNeeded() {
            if (mVersionStore == null) {
                mVersionStore = new VersionStore(getSharedPersistentStore(), getBootControl());
            }
            return this;
        }

        public synchronized Initializer initDownloadFailedClockIfNeeded() {
            if (mDownloadFailedClock == null) {
                mDownloadFailedClock = new DownloadFailedClock(new PersistentRetryCounter(mContext));
            }
            return this;
        }

        public synchronized Initializer initReportTimeoutHandlerIfNeeded() {

            if (mReportTimeoutHandler == null) {
                mReportTimeoutHandler = new ReportTimeoutHandler(mFotaStateMachine);
            }
            return this;
        }

        public synchronized Initializer initTBMFreeUpdateTriggerIfNeeded() {
            if (mTBMFreeUpdateTrigger == null) {
                mTBMFreeUpdateTrigger = new TBMFreeUpdateTrigger(mFotaStateMachine, mPersistentStore, getEngModeDatabase());
            }
            return this;
        }

        public synchronized Initializer initUpdateStateManagerIfNeeded() {
            if (mUpdateStateManager == null) {
                mUpdateStateManager = new UpdateStateManager(mPersistentStore);
            }
            return this;
        }

        public synchronized Initializer initCheckUpdateTimeoutHandlerIfNeeded() {
            if (mCheckUpdateTimeoutHandler == null) {
                mCheckUpdateTimeoutHandler = new CheckUpdateTimeoutHandler(mFotaStateMachine);
            }
            return this;
        }

        public synchronized Initializer initUpdateArbiterIfNeeded() {
            if (mUpdateArbiter == null) {
                mUpdateArbiter = new UpdateArbiter();
                mUpdateArbiter.resetFOTALockIfNeeded();
            }
            return this;
        }

        private synchronized Initializer initUpdateSyncLockNeeded() {
            if (mUpdateSyncLock == null) {
                mUpdateSyncLock = new UpdateSyncLock();
            }
            return this;
        }

        public synchronized Initializer initArbiterServiceControllerIfNeeded() {
            if (mArbiterServiceController == null) {
                mArbiterServiceController = new ArbiterServiceController(mFotaStateMachine);
                mArbiterServiceController.connectArbiterService();
            }
            return this;
        }

        public synchronized Initializer initLogdogFCAdapterIfNeeded() {
            if (mWifiLogdogFCAdapter == null) {
                mWifiLogdogFCAdapter = new WifiLogdogFCAdapter();
            }
            return this;
        }

        public synchronized Initializer initPackageInfoHelper() {
            if (mPackageInfoHelper == null) {
                mPackageInfoHelper = new PackageInfoHelper(mPersistentStore, getHMINotifier());
            }
            return this;
        }

        public synchronized Initializer initReleaseNotesXMLParser() {
            if (mReleaseNotesXMLParser == null) {
                mReleaseNotesXMLParser = new ReleaseNotesXMLParser();
            }
            return this;
        }

        public synchronized Initializer initUSBReceiverIfNeeded() {
            if (mUSBReceiver == null && !MelcoPL.isProductEnabled()) {
                mUSBReceiver = new USBReceiver(new USBReceiverProxy(getEngModeDatabase()), mContext);
            }
            return this;
        }

        public synchronized Initializer initVcpuInfoManagerIfNeeded() {
            if (mVcpuInfoManager== null) {
                mVcpuInfoManager= new VcpuInfoManager(new CpuComHelper());
            }
            return this;
        }

        public synchronized Initializer initConsistencyCheckerIfNeeded() {
            if (mConsistencyChecker == null) {
                mConsistencyChecker = new ConsistencyChecker(mFotaStateMachine, getVersionStore(), getVcpuInFoManager());
            }
            return this;
        }

        public synchronized Initializer initSharedPersistentStore() {
            if (mSharedPersistentStore == null) {
                mSharedPersistentStore = SharedPersistentStore.getInstance();
            }
            return this;
        }

        public synchronized Initializer initPrevMCPUUpdateResolver() {
            if (mPrevMCPUUpdateResolver == null) {
                mPrevMCPUUpdateResolver = new PrevMCPUUpdateResolver();
            }
            return this;
        }

        public synchronized Initializer initTreeXmlHelperIfNeeded() {
            if (mTreeXmlHelper == null) {
                mTreeXmlHelper = new TreeXmlHelper(getSmmAdapter());
            }
            return this;
        }

        public synchronized Initializer initTCClientManagerIfNeeded() {
            if (mTCClientManager == null) {
                mTCClientManager = new TCClientManager(mContext, mFotaStateMachine.getFacade());
            }
            return this;
        }
    }
}
