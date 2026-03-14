/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.ota.common.LogdogAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.UpdateType;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.PrevMCPUUpdateResolver;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.UpdateArbiter;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.UpdateSyncLock;
import com.mitsubishielectric.ahu.appservice.ota.common.bootcontrol.BootControl;
import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.CpuComHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.VcpuInfoManager;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.HMIAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.ism.ISMAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.BrickCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.IPersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.SharedPersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.UpdateSyncRetryCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.VersionStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WhatsNew;
import com.mitsubishielectric.ahu.appservice.ota.common.rearcamera.RearCameraStateTracker;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.MCPUUpdaterGoogle;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.sxm.SiriusXMUpdater;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.VCPUUpdater;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.endpoint.EthernetEndpointUpdater;
import com.mitsubishielectric.ahu.appservice.ota.google.UsbLogdogFCAdapter;
import com.mitsubishielectric.ahu.appservice.ota.google.arbiter.ArbiterServiceController;
import com.mitsubishielectric.ahu.appservice.ota.google.copy.UsbCopyServiceAdapter;
import com.mitsubishielectric.ahu.appservice.ota.google.hmi.UsbHmINotifier;
import com.mitsubishielectric.ahu.appservice.ota.google.ism.ISMAdapterProxy;
import com.mitsubishielectric.ahu.appservice.ota.google.status.IUpdateStatusSetter;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UpdateStatusServiceImpl;
import com.mitsubishielectric.ahu.appservice.ota.google.sync.UpdateSync;
import com.mitsubishielectric.ahu.appservice.ota.google.unpack.Unpacker;

public class OuterFacade {
    private Initializer mInitializer;

    private ArbiterServiceController mArbiterServiceController;
    private BrickCounter mBrickCounter;
    private BootControl mBootControl;
    private UpdateSyncRetryCounter mUpdateSyncRetryCounter;
    private ConditionChecker mConditionChecker;
    private HMIAdapter mHMIAdapter;
    private ISMAdapter mIsmAdapter;
    private LogdogAdapter mLogdogAdapter;
    private UsbLogdogFCAdapter mUsbLogdogFCAdapter;
    private MCPUUpdaterGoogle mMCPUUpdater;
    private PersistentStore mPersistentStore;
    private IPersistentStore mSharedPersistentStore;
    private RearCameraStateTracker mRearCameraStateTracker;
    private UnpackProxy mUnpackProxy;
    private Unpacker mUnpacker;
    private UpdateArbiter mUpdateArbiter;
    private UpdateSyncLock mUpdateSyncLock;
    private UsbCopyServiceAdapter mUsbCopyServiceAdapter;
    private UsbHmINotifier mHMINotifier;
    private UpdateSync mUpdateSync;
    private VCPUUpdater mVCPUUpdater;
    private WhatsNew mWhatsNew;
    private SiriusXMUpdater mSiriusXMUpdater;
    private PackageInfoHelper mPackageInfoHelper;
    private VersionStore mVersionStore;
    private ConsistencyChecker mConsistencyChecker;
    private VcpuInfoManager mVcpuInfoManager;
    private PrevMCPUUpdateResolver mPrevMCPUUpdateResolver;
    private IUpdateStatusSetter mUpdateStatusSetter;
    private EthernetEndpointUpdater mEthernetEndpointUpdater;

    public OuterFacade(Context context, USBAbstractSM stateMachine, IUpdateStatusSetter updateStatusSetter) {
        mInitializer = new Initializer(context, stateMachine, this);
        mUpdateStatusSetter = updateStatusSetter;
    }

    public Initializer getInitializer() {
        return mInitializer;
    }

    public IUpdateStatusSetter getUpdateStatusSetter() {
        return mUpdateStatusSetter;
    }

    public ArbiterServiceController getArbitrationController() {
        getInitializer().initArbiterServiceController();
        return mArbiterServiceController;
    }

    public BrickCounter getBrickCounter() {
        getInitializer().initBrickCounter();
        return mBrickCounter;
    }

    public BootControl getBootControl() {
        getInitializer().initBootControl();
        return mBootControl;
    }

    public UpdateSyncRetryCounter getUpdateSyncRetryCounter() {
        getInitializer().initUpdateSyncRetryCounter();
        return mUpdateSyncRetryCounter;
    }

    public ConditionChecker getConditionChecker() {
        getInitializer().initConditionChecker();
        return mConditionChecker;
    }

    public HMIAdapter getHMIAdapter() {
        getInitializer().initHMIAdapter();
        return mHMIAdapter;
    }

    public ISMAdapter getIsmAdapter() {
        getInitializer().initISMAdapter();
        return mIsmAdapter;
    }

    public LogdogAdapter getLogdogAdapter() {
        getInitializer().initLogdogAdapter();
        return mLogdogAdapter;
    }

    public UsbLogdogFCAdapter getUsbLogdogFCAdapter() {
        getInitializer().initUsbLogdogFCAdapter();
        return mUsbLogdogFCAdapter;
    }

    public MCPUUpdaterGoogle getMCPUUpdater() {
        getInitializer().initMCPUUpdater();
        return mMCPUUpdater;
    }

    public PersistentStore getPersistentStore() {
        getInitializer().initPersistentStore();
        return mPersistentStore;
    }

    public IPersistentStore getSharedPersistentStore() {
        getInitializer().initSharedPersistentStore();
        return mSharedPersistentStore;
    }

    public RearCameraStateTracker getRearCameraStateTracker() {
        getInitializer().initRearCameraStateTracker();
        return mRearCameraStateTracker;
    }

    public UnpackProxy getUnpackProxy() {
        getInitializer().initUnpackProxy();
        return mUnpackProxy;
    }

    public Unpacker getUnpacker() {
        getInitializer().initUnpacker();
        return mUnpacker;
    }

    public UpdateArbiter getUpdateArbiter() {
        getInitializer().initUpdateArbiter();
        return mUpdateArbiter;
    }

    public UpdateSyncLock getUpdateSyncLock() {
        getInitializer().initUpdateSyncLockNeeded();
        return mUpdateSyncLock;
    }

    public UsbCopyServiceAdapter getUsbCopyServiceAdapter() {
        getInitializer().initUsbCopyServiceAdapter();
        return mUsbCopyServiceAdapter;
    }

    public UsbHmINotifier getHMINotifier() {
        getInitializer().initHMINotifier();
        return mHMINotifier;
    }

    public UpdateSync getUpdateSync() {
        getInitializer().initUpdateSync();
        return mUpdateSync;
    }

    public SiriusXMUpdater getSiriusXMUpdater() {
        getInitializer().initSiriusXMUpdater();
        return mSiriusXMUpdater;
    }

    public VCPUUpdater getVCPUUpdater() {
        getInitializer().initVCPUUpdater();
        return mVCPUUpdater;
    }

    public EthernetEndpointUpdater getEthernetEndpointUpdater() {
        getInitializer().initEthernetEndpointUpdater();
        return mEthernetEndpointUpdater;
    }

    public WhatsNew getWhatsNew() {
        getInitializer().initWhatsNew();
        return mWhatsNew;
    }

    public PackageInfoHelper getPackageInfoHelper() {
        getInitializer().initPackageInfoHelper();
        return mPackageInfoHelper;
    }

    public VersionStore getVersionStore() {
        getInitializer().initVersionStoreIfNeeded();
        return mVersionStore;
    }

    public ConsistencyChecker getConsistencyChecker() {
        getInitializer().initConsistencyCheckerIfNeeded();
        return mConsistencyChecker;
    }

    public VcpuInfoManager getVcpuInFoManager() {
        getInitializer().initVcpuInfoManagerIfNeeded();
        return mVcpuInfoManager;
    }

    public PrevMCPUUpdateResolver getPrevMCPUUpdateResolver() {
        getInitializer().initPrevMCPUUpdateResolver();
        return mPrevMCPUUpdateResolver;
    }

    public class Initializer {
        private Context mContext;
        private OuterFacade mFacade;
        private USBAbstractSM mUSBStateMachine;

        Initializer(Context context, USBAbstractSM stateMachine, OuterFacade facade) {
            mContext = context;
            mFacade = facade;
            mUSBStateMachine = stateMachine;
        }

        public synchronized Initializer initArbiterServiceController() {
            if (mArbiterServiceController == null) {
                mArbiterServiceController = new ArbiterServiceController(mUSBStateMachine);
            }
            return this;
        }

        public synchronized Initializer initBrickCounter() {
            if (mBrickCounter == null) {
                mBrickCounter = new BrickCounter(getPersistentStore());
            }
            return this;
        }

        public synchronized Initializer initBootControl() {
            if (mBootControl == null) {
                mBootControl = new BootControl();
            }
            return this;
        }

        public synchronized Initializer initUpdateSyncRetryCounter() {
            if (mUpdateSyncRetryCounter == null) {
                mUpdateSyncRetryCounter = new UpdateSyncRetryCounter(getSharedPersistentStore());
            }
            return this;
        }

        public synchronized Initializer initConditionChecker() {
            if (mConditionChecker == null) {
                mConditionChecker = new ConditionChecker(mUSBStateMachine, mContext);
            }
            return this;
        }

        public synchronized Initializer initHMIAdapter() {
            if (mHMIAdapter == null) {
                mHMIAdapter = new HMIAdapter(new HMIProxy(mUSBStateMachine), mContext);
            }
            return this;
        }

        public synchronized Initializer initISMAdapter() {
            if (mIsmAdapter == null) {
                mIsmAdapter = new ISMAdapterProxy(mUSBStateMachine);
                mIsmAdapter.connectToISM(mContext);
            }
            return this;
        }

        public synchronized Initializer initLogdogAdapter() {
            if (mLogdogAdapter == null) {
                mLogdogAdapter = new LogdogAdapter();
            }
            return this;
        }

        public synchronized Initializer initUsbLogdogFCAdapter() {
            if (mUsbLogdogFCAdapter == null) {
                mUsbLogdogFCAdapter = new UsbLogdogFCAdapter();
            }
            return this;
        }

        public synchronized Initializer initMCPUUpdater() {
            if (mMCPUUpdater == null) {
                UpdateListenerMCPU updateListenerProxy = new UpdateListenerMCPU(mUSBStateMachine);
                mMCPUUpdater = new MCPUUpdaterGoogle(updateListenerProxy, updateListenerProxy);
            }
            return this;
        }

        public synchronized Initializer initPersistentStore() {
            if (mPersistentStore == null) {
                mPersistentStore = new PersistentStore(mContext, UpdateType.TYPE_USB);
            }
            return this;
        }

        public synchronized Initializer initSharedPersistentStore() {
            if (mSharedPersistentStore == null) {
                mSharedPersistentStore = SharedPersistentStore.getInstance();
            }
            return this;
        }

        public synchronized Initializer initRearCameraStateTracker() {
            if (mRearCameraStateTracker == null) {
                mRearCameraStateTracker = new RearCameraStateTracker(getIsmAdapter());
            }
            return this;
        }

        public synchronized Initializer initUnpackProxy() {
            if (mUnpackProxy == null) {
                mUnpackProxy = new UnpackProxy(mUSBStateMachine);
            }
            return this;
        }

        public synchronized Initializer initUnpacker() {
            if (mUnpacker == null) {
                mUnpacker = new Unpacker(getUnpackProxy(), mContext);
            }
            return this;
        }

        public synchronized Initializer initUpdateArbiter() {
            if (mUpdateArbiter == null) {
                mUpdateArbiter = new UpdateArbiter();
            }
            return this;
        }

        private synchronized Initializer initUpdateSyncLockNeeded() {
            if (mUpdateSyncLock == null) {
                mUpdateSyncLock = new UpdateSyncLock();
            }
            return this;
        }

        public synchronized Initializer initUsbCopyServiceAdapter() {
            if (mUsbCopyServiceAdapter == null) {
                mUsbCopyServiceAdapter = new UsbCopyServiceAdapter(mContext);
                mUsbCopyServiceAdapter.setStateMachne(mUSBStateMachine);
            }
            return this;
        }

        public synchronized Initializer initHMINotifier() {
            if (mHMINotifier == null) {
                mHMINotifier = new UsbHmINotifier(getHMIAdapter());
            }
            return this;
        }

        public synchronized Initializer initUpdateSync() {
            if (mUpdateSync == null) {
                mUpdateSync = new UpdateSync(mUSBStateMachine, getUpdateSyncRetryCounter(), getBootControl());
            }
            return this;
        }

        public synchronized Initializer initVCPUUpdater() {
            if (mVCPUUpdater == null) {
                UpdateListenerVCPU updateListenerProxy = new UpdateListenerVCPU(mUSBStateMachine);
                mVCPUUpdater = new VCPUUpdater(updateListenerProxy, mContext);
            }
            return this;
        }

        public synchronized Initializer initSiriusXMUpdater() {
            if (mSiriusXMUpdater == null) {
                UpdateListenerSiriusXM updateListenerProxy = new UpdateListenerSiriusXM(mUSBStateMachine);
                String siriusFilePath = getPackageInfoHelper().getPackageInfo().getSiriusFilePath();
                mSiriusXMUpdater = new SiriusXMUpdater(updateListenerProxy, mContext, siriusFilePath);
            }
            return this;
        }

        public synchronized Initializer initEthernetEndpointUpdater() {
            if (mEthernetEndpointUpdater == null) {
                UpdateListenerEthernetEndpoint updateListenerProxy = new UpdateListenerEthernetEndpoint(mUSBStateMachine);
                mEthernetEndpointUpdater = new EthernetEndpointUpdater(updateListenerProxy, mContext);
            }
            return this;
        }

        public synchronized Initializer initWhatsNew() {
            if (mWhatsNew == null) {
                mWhatsNew = new WhatsNew(getPersistentStore());
            }
            return this;
        }

        public synchronized Initializer initPackageInfoHelper() {
            if (mPackageInfoHelper == null) {
                mPackageInfoHelper = new PackageInfoHelper(mPersistentStore, getHMINotifier());
            }
            return this;
        }

        public synchronized Initializer initVersionStoreIfNeeded() {
            if (mVersionStore == null) {
                mVersionStore = new VersionStore(getSharedPersistentStore(), getBootControl());
            }
            return this;
        }

        public synchronized Initializer initVcpuInfoManagerIfNeeded() {
            if (mVcpuInfoManager== null) {
                mVcpuInfoManager= new VcpuInfoManager(new CpuComHelper());
            }
            return this;
        }

        public synchronized Initializer initPrevMCPUUpdateResolver() {
            if (mPrevMCPUUpdateResolver == null) {
                mPrevMCPUUpdateResolver = new PrevMCPUUpdateResolver();
            }
            return this;
        }

        public synchronized Initializer initConsistencyCheckerIfNeeded() {
            if (mConsistencyChecker == null) {
                mConsistencyChecker = new ConsistencyChecker(mUSBStateMachine, getVersionStore(), getVcpuInFoManager());
            }
            return this;
        }
    }
}
