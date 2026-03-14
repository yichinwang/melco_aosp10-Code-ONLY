/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiSwitcher.WLAN_DRIVER_TIMEOUT_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.InteractionServiceIdentificator.DEVICE_MANAGER;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.InteractionServiceIdentificator.DEVICE_MIRROR_MANAGER;
import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_SUCCESS;

import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import android.annotation.NonNull;
import android.bluetooth.BluetoothA2dpSink;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHeadsetClient;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothMapClient;
import android.bluetooth.BluetoothPbapClient;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.BluetoothProfile.ServiceListener;
import android.bluetooth.IBluetooth;
import android.bluetooth.IBluetoothProfileExtension;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.hardware.usb.UsbConfiguration;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.Binder;
import android.os.Handler;
import android.os.RemoteException;
import android.os.UserHandle;

import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;
import com.mitsubishielectric.ahu.efw.cms.broadcastreceiver.CmsBroadcastReceiver;
import com.mitsubishielectric.ahu.efw.cms.broadcastreceiver.ICmsBrReceiver;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothProfileListener;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothProfileListenerAdapter;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BtAdapterWrapper;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl;
import com.mitsubishielectric.ahu.efw.cms.btmanager.IBtManager;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.ICallbackManager;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.IInternalCallbackManager;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdClient;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdListener;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContext;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsStateMachineImpl;
import com.mitsubishielectric.ahu.efw.cms.mocks.CppClientMock;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockCallbackManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockCmsImpl;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockDeviceStorage;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockFirewallWrapper;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockIDeviceManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockStatePriorityTableProvider;
import com.mitsubishielectric.ahu.efw.cms.mocks.UsbManagerMock;
import com.mitsubishielectric.ahu.efw.cms.networkcontroller.ICppClient;
import com.mitsubishielectric.ahu.efw.cms.networkcontroller.INetworkController;
import com.mitsubishielectric.ahu.efw.cms.networkcontroller.NetworkControllerImpl;
import com.mitsubishielectric.ahu.efw.cms.service.IVehicleInfoProvider;
import com.mitsubishielectric.ahu.efw.cms.service.VehicleInfoProvider;
import com.mitsubishielectric.ahu.efw.cms.statemachine.IStateMachine;
import com.mitsubishielectric.ahu.efw.cms.statemachine.StateMachineData;
import com.mitsubishielectric.ahu.efw.cms.statemachine.StatePriorityTable;
import com.mitsubishielectric.ahu.efw.cms.statemachine.StateTransitionTable;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.IUsbManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.MHDescriptorReader;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.ClientWifiConnectionManager;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.WirelessLocalHotspotSwitcher;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager;
import com.mitsubishielectric.ahu.efw.lib.firewallmanager.IFirewallService;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;

import junit.framework.TestCase;

import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.mockito.verification.VerificationMode;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;

public abstract class BaseLogCompareTest extends TestCase {

    protected static final VerificationMode ONCE = times(1);

    public static final String FAKE_USB_DEVICE_SERIAL_01 = "FADE444FACE";
    private static final String BASE_TEST_DATA_PATH = "/";
    private static final String FAKE_USB_DEVICE_NAME = "/dev/bus/usb/003/014";
    private static final String FAKE_USB_DEVICE_MANUFACTURE = "Abidas";
    private static final String FAKE_USB_DEVICE_PRODUCT = "yPhone";
    private static final String FAKE_USB_DEVICE_VERSION = "1";
    private static final int NO_TIMEOUT = 0;

    private BluetoothAdapter mockBtAdapter;
    private PrintStream mDefaultSystemOutput;
    private ByteArrayOutputStream mOutput;
    private CallbackManager mCallbackManager;
    private ClientWifiConnectionManager mClientWifiConnectionManager;
    private DeviceInformationManager mDeviceInformationManager;
    private CmsContext mContext;
    private MockCmsImpl mService;
    private DeviceMirrorManager mDeviceMirrorManager;
    private MockIDeviceManager mDeviceManager;
    private CmsActionBroadcastReceiver mActionReceiver;
    private CmsBroadcastReceiver mCmsBroadcastReceiver;
    private HashMap<Integer, List<BluetoothDevice>> mProfileToConnectedDevices = new HashMap<>();
    private WirelessLocalHotspotSwitcher mWifiHotspotSwitcher;
    private CmsStateMachineImpl mCmsStateMachine;
    private BtManagerImpl mBtComponent;
    private WifiManagerImpl mCmsWifiManager;
    private FirewallServiceManager mFirewallServiceManagerMock;
    private ICmsdClient mCmsdClient;
    private VehicleConfigManager mVcmMock;
    private VehicleInfoProvider mProvider;

    public CmsContext getContext() {
        return mContext;
    }

    public MockCmsImpl getService() {
        return mService;
    }

    public CallbackManager getCallbackManager() {
        return mCallbackManager;
    }

    public DeviceInformationManager getDeviceInformationManager() {
        return mDeviceInformationManager;
    }

    public DeviceMirrorManager getDeviceMirrorManager() {
        return mDeviceMirrorManager;
    }

    public IDeviceManagerService getDeviceManagerService() {
        return mDeviceManager;
    }

    public CmsActionBroadcastReceiver getActionReceiver() {
        return mActionReceiver;
    }

    public CmsBroadcastReceiver getCmsBroadcastReceiver() {
        return mCmsBroadcastReceiver;
    }

    public WirelessLocalHotspotSwitcher getWirelessLocalHotspotSwitcher() {
        return mWifiHotspotSwitcher;
    }

    public FirewallServiceManager getFirewallServiceManagerMock() {
        return mFirewallServiceManagerMock;
    }

    protected WifiManager getWifiManager() {
        return (WifiManager) mContext.getSystemService(Context.WIFI_SERVICE);
    }

    protected WifiManagerImpl getCmsWifiManagerMock() {
        return mCmsWifiManager;
    }

    public void setMulithreadTest(boolean mulithreadTest) {
        mService.setMultithreadedTest(mulithreadTest);
    }

    public boolean setConnectedDevices(BluetoothDevice btDevice, int profile, boolean connect) {
        boolean result = true;
        List<BluetoothDevice> connectedDevices = mProfileToConnectedDevices
                .computeIfAbsent(profile, i -> new ArrayList<>());
        String newAddr = btDevice.getAddress();
        BluetoothDevice connected = connectedDevices.stream()
                .filter(cd -> cd.getAddress() != null && cd.getAddress().equals(newAddr))
                .findAny()
                .orElse(null);
        if (connect && connected == null) {
            connectedDevices.add(btDevice);
        } else if (!connect && connected != null) {
            connectedDevices.remove(connected);
        } else {
            result = false;
        }
        return result;
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();

        ByteArrayOutputStream empty = new ByteArrayOutputStream();
        System.setOut(new PrintStream(empty));

        mVcmMock = mock(VehicleConfigManager.class);
        mProvider = spy(new VehicleInfoProvider());
        mProvider.setVehicleConfigManager(mVcmMock);

        mContext = mockContext();
        mContext.getSharedPreferences()
                .edit()
                .putInt(WLAN_DRIVER_TIMEOUT_KEY, NO_TIMEOUT)
                .apply();

        SharedPreferences.Editor edit = mContext.getSharedPreferences().edit();

        edit.putInt("VBUS_DISABLE_DELAY", 1);
        edit.putInt("VBUS_ENABLE_DELAY", 1);
        edit.apply();

        mActionReceiver = spy(new CmsActionBroadcastReceiver(mContext));
        mockBtAdapter = mock(BluetoothAdapter.getDefaultAdapter().getClass());

        mDeviceMirrorManager = createDeviceMirrorManager();

        mDeviceManager = mock(MockIDeviceManager.class);
        Binder binder = new Binder();

        mService = new MockCmsImpl(mContext,
                mCallbackManager,
                mActionReceiver,
                mDeviceInformationManager,
                mDeviceMirrorManager);

        getContext().setRejectStateMachineRequestState(false);
        getContext().setSystemProperty("persist.vendor.ap_allowed", Boolean.toString(true));
        registerDeviceManager(mDeviceManager);
        registerDeviceMirrorManager(binder);

        mContext.getLocalService(IBtManager.class)
                .getBtProfileAdapter()
                .listenProfiles(getContext());
        mockCmsBroadcastReceiver(mContext);
        mockClientWifiConnectionManager(mContext);

        mDefaultSystemOutput = System.out;
        mOutput = new ByteArrayOutputStream();
        System.setOut(new PrintStream(mOutput));

        mWifiHotspotSwitcher = spy(new WirelessLocalHotspotSwitcher(mContext));

        mockStateMachineImpl(mContext);
    }

    private void mockStateMachineImpl(CmsContext context) {
        mCmsStateMachine = spy(new CmsStateMachineImpl());
        doAnswer(i -> mCmsStateMachine).when(context).getLocalService(IStateMachine.class);
    }

    private void mockCmsBroadcastReceiver(CmsContext context) {
        mCmsBroadcastReceiver = spy(new CmsBroadcastReceiver(context,
                mService,
                mCallbackManager,
                mDeviceInformationManager));
        doAnswer(i -> mCmsBroadcastReceiver)
                .when(context)
                .getLocalService(eq(ICmsBrReceiver.class));
    }

    private void mockClientWifiConnectionManager(CmsContext context) {
        mClientWifiConnectionManager = spy(new ClientWifiConnectionManager(mCallbackManager));
        doAnswer(i -> mClientWifiConnectionManager)
                .when(context)
                .getLocalService(eq(ClientWifiConnectionManager.class));
    }

    protected void registerDeviceMirrorManager(Binder binder) {
        mService.registerService(DEVICE_MIRROR_MANAGER, binder);
    }

    protected void registerDeviceManager(MockIDeviceManager deviceManager) {
        mService.registerService(DEVICE_MANAGER, deviceManager);
    }

    private DeviceInformationManager createDeviceInformationManager(
            ConnectionManagementService ctx) {
        DeviceInformationManager dim = spy(
                new DeviceInformationManager(new MockDeviceStorage(), ctx));
        doAnswer(i -> dim).when(ctx).getLocalService(eq(IDeviceInfoManager.class));
        return dim;
    }

    @Override
    protected void tearDown() throws Exception {
        try {
            super.tearDown();
        } finally {
            System.setOut(mDefaultSystemOutput);
            mOutput.close();
        }
    }

    protected void checkResult(String log) throws IOException {
        String path = BASE_TEST_DATA_PATH + log;
        InputStream resourceAsStream = BaseLogCompareTest.class
                .getResourceAsStream(path);

        assertNotNull("Resource cannot be read: " + path, resourceAsStream);
        BufferedReader r = new BufferedReader(new InputStreamReader(resourceAsStream));

        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = r.readLine()) != null) {
            sb.append(line);
            sb.append("\n");
        }

        assertEquals(sb.toString(), mOutput.toString().replace(" \n", "\n"));
    }

    private CmsContext mockContext() throws Exception {
        CmsContext context = spy(CmsContext.class);
        when(context.createHandler()).then(invocation -> createHandler());
        configureAssertManager(context);
        mCallbackManager = Mockito.spy(new MockCallbackManager());
        doAnswer(i -> mCallbackManager).when(context).getLocalService(eq(ICallbackManager.class));
        doAnswer(i -> mCallbackManager).when(context)
                .getLocalService(eq(IInternalCallbackManager.class));

        mDeviceInformationManager = createDeviceInformationManager(context);
        configureWifiManager(context);
        configureUsbManager(context);
        configureFirewall(context);

        configureResources(context);
        configureBtManager(context);

        final BluetoothManager btManager = null;
        doAnswer(i -> btManager).when(context)
                .getSystemService(BluetoothAdapter.BLUETOOTH_MANAGER_SERVICE);

        setupVehicleConfig(context, (byte) 53); // toro

        Runtime mockRuntime = mock(Runtime.class);
        Process mockProcess = mock(Process.class);
        InputStream mockStream = spy(new ByteArrayInputStream("teststring".getBytes()));

        when(mockRuntime.exec(anyString())).thenReturn(mockProcess);
        when(mockProcess.getInputStream()).thenReturn(mockStream);
        when(context.getSystemRuntime()).thenReturn(mockRuntime);

        Map<String, SharedPreferences> prefs = new HashMap<>();
        doAnswer(i -> {
            return prefs.computeIfAbsent(i.getArgument(0), k -> {
                SharedPreferences result = mock(SharedPreferences.class);

                Map<String, String> strProps = new HashMap<>();
                Map<String, Integer> intProps = new HashMap<>();
                when(result.getString(anyString(), any())).then(strInv -> {
                    String strResult = strProps.get((String) strInv.getArgument(0));
                    return strResult == null ? strInv.getArgument(1) : strResult;
                });
                when(result.getInt(anyString(), anyInt())).then(intInv -> {
                    Integer intVal = intProps.get((String) intInv.getArgument(0));
                    return intVal == null ? intInv.getArgument(1) : intVal;
                });

                SharedPreferences.Editor editor = mock(SharedPreferences.Editor.class);
                when(result.edit()).thenReturn(editor);

                when(editor.putString(anyString(), any())).then(editorStr -> {
                    strProps.put(editorStr.getArgument(0), editorStr.getArgument(1));
                    return editor;
                });
                when(editor.putInt(anyString(), anyInt())).then(editorInt -> {
                    intProps.put(editorInt.getArgument(0), editorInt.getArgument(1));
                    return editor;
                });

                return result;
            });
        }).when(context).getSharedPreferences(anyString(), anyInt());

        doAnswer(i -> createStatePriorityTable()).when(context).getStatePriorityTable();

        ExecutorService es = mock(ExecutorService.class);
        doAnswer(i -> {
            ((Runnable) i.getArgument(0)).run();
            return null;
        }).when(es).submit(Mockito.<Runnable>any());
        doAnswer(i -> {
            ((Runnable) i.getArgument(0)).run();
            return null;
        }).when(es).execute(any());
        doReturn(es).when(context).getSingleThreadExecutorByName(any());

        StateTransitionTable transitionTable = new StateTransitionTable(StateMachineData.TABLE,
                StateMachineData.EVENTS,
                StateMachineData.STATES);
        when(context.getTransitionTable()).thenReturn(transitionTable);

        when(context.checkFileExists(anyString())).thenReturn(true);

        mockCmsdClient(context);

        doAnswer(i -> null).when(context).sendBroadcastAsUser(any(Intent.class),
                any(UserHandle.class), anyString());
        doAnswer(i -> context).when(context).getApplicationContext();

        ICppClient cppClient = new CppClientMock();
        INetworkController networkController = new NetworkControllerImpl(context, cppClient);
        doAnswer(i -> networkController).when(context).getLocalService(INetworkController.class);

        return context;
    }

    private void mockCmsdClient(CmsContext context) {
        String interfaceName = context.getLocalService(IWifiManager.class).getApInterfaceName();
        mCmsdClient = mock(ICmsdClient.class);
        when(mCmsdClient.getApChannelList(interfaceName)).thenReturn(new int[]{1, 2, 3});
        when(mCmsdClient.getApCurrentChannel(interfaceName)).thenReturn(1);
        doNothing().when(mCmsdClient).registerListener(any(ICmsdListener.class));
        doNothing().when(mCmsdClient).unregisterListener(any(ICmsdListener.class));
        doAnswer(i -> mCmsdClient).when(context).getLocalService(eq(ICmsdClient.class));
        doReturn(new byte[]{9, 9, 0, 5, 0, 0, 0, 6, 0x32, 0x7f})
                .when(mCmsdClient)
                .getMhDescriptor(anyString());
    }

    protected void configureAssertManager(ConnectionManagementService context) {
        AssetManager am = mock(AssetManager.class);
        doAnswer(i -> am).when(context).getAndroidService(eq(AssetManager.class));
    }

    protected void setupVehicleConfig(ConnectionManagementService context, byte result) {
        doAnswer(i -> mProvider).when(context).getMelcoService(eq(IVehicleInfoProvider.class));
        Mockito.doAnswer(i -> {
            VCByte b = i.getArgument(1);
            b.value = result;
            return 0;
        }).when(mVcmMock).getByte(eq("PROXI_VEHICLE_LINE_CONFIGURATION"), any());
    }

    protected void setupByte(String param, byte byteVal) {
        Mockito.doAnswer(i -> {
            VCByte b = i.getArgument(1);
            b.value = byteVal;
            return ERR_SUCCESS;
        }).when(mVcmMock).getByte(eq(param), any());
    }

    protected void setupString(String param, String string) {
        doAnswer(i -> {
            ((VCString) i.getArgument(1)).value = string;
            return ERR_SUCCESS;
        }).when(mVcmMock).getString(eq(param), any());
    }

    protected Handler createHandler() {
        return new Handler();
    }

    protected DeviceMirrorManager createDeviceMirrorManager() {
        return mock(DeviceMirrorManager.class);
    }

    protected void configureFirewall(ConnectionManagementService context) throws RemoteException {
        IFirewallService.Stub.setDefaultImpl(mock(IFirewallService.Stub.class));

        MockFirewallWrapper firewallWrapperMock = new MockFirewallWrapper(context);
        firewallWrapperMock.setFirewallBinder(mock(IFirewallService.Stub.class));

        mFirewallServiceManagerMock = firewallWrapperMock.getFirewallServiceManagerMock();

        doReturn(FirewallServiceManager.PIN_RET_OK).
                when(mFirewallServiceManagerMock).pinRuleset(anyString(), anyMap());
        doReturn(FirewallServiceManager.PIN_RET_OK).
                when(mFirewallServiceManagerMock).unpinRuleset(anyString());
        doAnswer(i -> firewallWrapperMock).when(context).getMelcoService(eq(FirewallWrapper.class));

    }

    protected void configureUsbManager(ConnectionManagementService context) throws IOException {
        final UsbManager usbManager = mock(UsbManager.class);
        doAnswer(i -> usbManager).when(context).getSystemService(eq(Context.USB_SERVICE));
        when(usbManager.getDeviceList()).then(invocation -> {
            HashMap<String, UsbDevice> fakeDevList = new HashMap<>();
            UsbEndpoint usbEnd = new UsbEndpoint(2, 0, 4096, 15);
            UsbInterface usbInt = new UsbInterface(0, 0, "fake", 1, 2, 0);
            UsbConfiguration usbConf = new UsbConfiguration(0, "fake", 0, 0);
            UsbDevice dev = new UsbDevice(
                    FAKE_USB_DEVICE_NAME,
                    22,
                    33,
                    1,
                    1,
                    1,
                    FAKE_USB_DEVICE_MANUFACTURE,
                    FAKE_USB_DEVICE_PRODUCT,
                    FAKE_USB_DEVICE_VERSION,
                    FAKE_USB_DEVICE_SERIAL_01);
            usbInt.setEndpoints(new UsbEndpoint[]{usbEnd});
            usbConf.setInterfaces(new UsbInterface[]{usbInt});
            dev.setConfigurations(new UsbConfiguration[]{usbConf});

            UsbDevice spyDevice = spy(dev);

            Mockito.doReturn(666).when(spyDevice).getDeviceId();

            fakeDevList.put("ASD", spyDevice);
            return fakeDevList;
        });

        IConnectionManagementService iService = mock(ConnectionManagementServiceImpl.class);
        doAnswer(i -> iService).when(context).getLocalService(IConnectionManagementService.class);
        ICmsdClient cmsdClient = mock(ICmsdClient.class);
        doReturn(new byte[]{9, 9, 0, 5, 0, 0, 0, 6, 0x32, 0x7f})
                .when(cmsdClient)
                .getMhDescriptor(anyString());
        doAnswer(i -> cmsdClient).when(context).getLocalService(ICmsdClient.class);

        UsbManagerMock localUsbManager = spy(new UsbManagerMock(context));

        String devFs = BaseLogCompareTest.class.getResource("/FakeDevBusUsb").getPath();
        String sysFs = BaseLogCompareTest.class.getResource("/FakeSysBusUsbDevices").getPath();

        localUsbManager.setDevFs(devFs);
        localUsbManager.setSysFs(sysFs);

        doAnswer(i -> localUsbManager).when(context).getLocalService(eq(IUsbManager.class));
        doAnswer(i -> usbManager).when(context).getAndroidService(eq(UsbManager.class));

        AssetManager assertManager = context.getAndroidService(AssetManager.class);
        doAnswer(i -> getMediaHubDescriptorsStream())
                .when(assertManager).open(eq(MHDescriptorReader.FILE_NAME));
    }

    private void configureWifiManager(ConnectionManagementService context) {
        final WifiManager wifiManager = mock(WifiManager.class);
        when(wifiManager.getWifiApConfiguration()).then(i -> new WifiConfiguration());
        doAnswer(i -> wifiManager).when(context).getSystemService(eq(Context.WIFI_SERVICE));

        mCmsWifiManager = spy(new WifiManagerImpl(context));
        doAnswer(i -> mCmsWifiManager).when(context).getLocalService(IWifiManager.class);
    }

    private void configureResources(ConnectionManagementService context) {
        Resources resources = mock(Resources.class);
        when(resources.getInteger(R.integer.max_bluetooth_devices)).then(i -> 1);
        when(resources.getInteger(R.integer.service_delay_millis)).then(i -> 200);
        when(resources.getInteger(R.integer.service_retry_time)).then(i -> 200);
        when(resources.openRawResource(eq(R.raw.create_version_3))).thenReturn(
                BaseLogCompareTest.class.getResourceAsStream("/raw/create_version_2.sql"));
        when(resources.openRawResource(eq(R.raw.update_to_version_2))).thenReturn(
                BaseLogCompareTest.class.getResourceAsStream("/raw/update_to_version_2.sql"));

        doAnswer(i -> resources).when(context).getResources();
    }

    private void configureBtManager(ConnectionManagementService context) {
        final BluetoothProfileListenerAdapter btProfileAdapter
                = new BluetoothProfileListenerAdapter();

        BtAdapterWrapper btAdapterWrapper = new BtAdapterWrapper(() -> mockBtAdapter);
        mBtComponent = spy(new BtManagerImpl(context, btAdapterWrapper));
        when(mBtComponent.getRemoteDevice(anyString()))
                .then(i -> new BluetoothDevice((String) i.getArgument(0)));
        when(mBtComponent.getName()).then(i -> "MockAdapter");
        when(mBtComponent.getAddress()).then(i -> "C4:98:80:8D:B5:9A");
        when(mBtComponent.getRemoteDevice(anyString())).then(
                i -> createDefaultBtDevice((String) i.getArguments()[0]));

        doAnswer(getBtProfileProxyMethodMock())
                .when(mBtComponent)
                .getProfileProxy(Mockito.any(Context.class),
                        Mockito.any(BluetoothProfile.ServiceListener.class),
                        anyInt());

        when(mBtComponent.getBondedDevices()).then(i -> {
            HashSet<BluetoothDevice> result = new HashSet<>();
            for (int profile : mProfileToConnectedDevices.keySet()) {
                result.addAll(mProfileToConnectedDevices
                        .computeIfAbsent(profile, p -> Collections.emptyList()));
            }
            return result;
        });

        doAnswer(i -> btProfileAdapter).when(mBtComponent).getBtProfileAdapter();
        doAnswer(i -> mBtComponent).when(context).getLocalService(eq(IBtManager.class));

        doAnswer(i -> mBtComponent).when(context).getLocalService(IBtManager.class);
    }

    protected void configureProfileListener(@NonNull ServiceListener serviceListener,
            @NonNull Integer profileType) {
        BluetoothProfile profile = createProfileMock(profileType);

        Mockito.when(profile.getConnectedDevices())
                .then(invocation -> mProfileToConnectedDevices
                        .computeIfAbsent(profileType, i -> new ArrayList<>()));

        Mockito.when(((IBluetoothProfileExtension) profile).connect(any(BluetoothDevice.class)))
                .then(invocation -> setConnectedDevices(
                        (BluetoothDevice) invocation.getArguments()[0], profileType, true));

        Mockito.when(((IBluetoothProfileExtension) profile).disconnect(any(BluetoothDevice.class)))
                .then(invocation -> setConnectedDevices(
                        (BluetoothDevice) invocation.getArguments()[0], profileType, false));

        Mockito.when(profile.getConnectionState(any(BluetoothDevice.class))).then(i -> {
            BluetoothDevice btDevice = i.getArgument(0);
            boolean connected = profile.getConnectedDevices().contains(btDevice);
            return connected
                    ? BluetoothProfile.STATE_CONNECTED
                    : BluetoothProfile.STATE_DISCONNECTED;
        });

        serviceListener.onServiceConnected(profileType, profile);
    }

    protected void mockBluetoothManagerService(IBluetooth iBluetooth) {
        BluetoothManager mock = Mockito.mock(
                BluetoothManager.class);

        doAnswer(i -> mock).when(getContext())
                .getService(eq(BluetoothAdapter.BLUETOOTH_MANAGER_SERVICE));
    }

    private static BluetoothProfile createProfileMock(@NonNull Integer profileType) {
        BluetoothProfile profile = null;
        switch (profileType) {

            case BluetoothProfile.A2DP_SINK:
                profile = mock(BluetoothA2dpSink.class);
                break;

            case BluetoothProfile.HEADSET_CLIENT:
                profile = mock(BluetoothHeadsetClient.class);
                break;


            case BluetoothProfile.MAP_CLIENT:
                profile = mock(BluetoothMapClient.class);
                break;

            case BluetoothProfile.PBAP_CLIENT:
                profile = mock(BluetoothPbapClient.class);
                break;

            default:
                fail("Profile type: " + profileType + " is not supported by tests");
        }
        return profile;
    }

    @NonNull
    private Answer getBtProfileProxyMethodMock() {
        return invocation -> {
            Object[] args = invocation.getArguments();
            if (args.length < 3) {
                fail("getProfileProxy must take 3 parameters");
            }
            if (false == args[0] instanceof ConnectionManagementService
                    || false == args[1] instanceof ServiceListener
                    || false == args[2] instanceof Integer) {
                fail("getProfileProxy must take non null context"
                        + ", service listener and integer profile type");
            }
            configureProfileListener((ServiceListener) args[1], (Integer) args[2]);
            return null;
        };
    }

    private StatePriorityTable createStatePriorityTable() throws Exception {
        MockStatePriorityTableProvider provider = new MockStatePriorityTableProvider(mContext,
                "state-priority-table/state-priority-table.csv");

        return provider.readTable();
    }

    protected UsbDevice getDefaultUsbDevice() {
        return getUsbDeviceWithCustomSerialNumber("1234567890");
    }

    protected UsbDevice getUsbDeviceWithCustomSerialNumber(String serialNumber) {
        UsbDevice result = new UsbDevice("usbDevice", 1, 2, 3, 4, 5,
                "ManufacturerName", "ProductName", "2", serialNumber);
        result.setConfigurations(new UsbConfiguration[0]);
        return result;
    }

    protected static Intent getUsbIntent(UsbDevice extraDevice) {
        Intent result = new Intent(UsbManager.ACTION_USB_DEVICE_ATTACHED);
        result.putExtra(UsbManager.EXTRA_DEVICE, extraDevice);
        return result;
    }

    protected static BluetoothDevice createDefaultBtDevice(String mac) {
        return new BluetoothDevice(mac);
    }

    protected BluetoothDevice createBtDevice(String mac, @NonNull int[] profiles) {
        BluetoothDevice mock = createDefaultBtDevice(mac);

        connectDevice(profiles, mock);

        return mock;
    }

    protected void connectDevice(@NonNull int[] profiles, BluetoothDevice mock) {
        for (int profile : profiles) {
            setConnectedDevices(mock, profile, true);
        }
    }

    protected BluetoothProfileListener getPbapProfile() {
        return getContext().getLocalService(IBtManager.class)
                .getBtProfileAdapter()
                .getProfileListener(BluetoothProfile.PBAP_CLIENT);
    }

    protected BluetoothProfileListener getMapProfile() {
        return getContext().getLocalService(IBtManager.class)
                .getBtProfileAdapter()
                .getProfileListener(BluetoothProfile.MAP_CLIENT);
    }

    protected BluetoothProfileListener getHfpProfile() {
        return getContext().getLocalService(IBtManager.class)
                .getBtProfileAdapter()
                .getProfileListener(BluetoothProfile.HEADSET_CLIENT);
    }

    protected BluetoothProfileListener<?> getA2dpProfile() {
        return getContext().getLocalService(IBtManager.class)
                .getBtProfileAdapter()
                .getProfileListener(BluetoothProfile.A2DP_SINK);
    }

    protected void checkProfiles(int expectedA2dpSinkDevices,
            int expectedHeadsedDevices,
            int expectedMapDevices,
            int expectedPbapDevices) {
        assertEquals(expectedA2dpSinkDevices, getA2dpProfile().getConnectedDevices().size());
        assertEquals(expectedHeadsedDevices, getHfpProfile().getConnectedDevices().size());
        assertEquals(expectedMapDevices, getMapProfile().getConnectedDevices().size());
        assertEquals(expectedPbapDevices, getPbapProfile().getConnectedDevices().size());
    }

    public static InputStream getMediaHubDescriptorsStream() {
        InputStream is = InternalUsbDeviceTest
                .class
                .getResourceAsStream("/media-hub-descriptor/media-hub-descriptors");

        assertNotNull(is);
        return is;
    }

    protected ICmsdClient getCmsdClientMock() {
        return mCmsdClient;
    }
}
