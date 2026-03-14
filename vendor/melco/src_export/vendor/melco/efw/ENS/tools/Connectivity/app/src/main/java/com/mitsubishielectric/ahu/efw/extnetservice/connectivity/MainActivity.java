package com.mitsubishielectric.ahu.efw.extnetservice.connectivity;

import static android.net.ConnectivityManager.NetworkCallback;
import static android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET;
import static android.net.NetworkCapabilities.NET_CAPABILITY_MELCOEXT;
import static android.net.NetworkCapabilities.NET_CAPABILITY_PRIVATE;
import static android.net.NetworkCapabilities.TRANSPORT_ETHERNET;
import static android.net.NetworkCapabilities.TRANSPORT_NCM;
import static com.mitsubishielectric.ahu.efw.extnetservice.connectivity.Utils.CONDVAR_WAIT_TIME;
import static com.mitsubishielectric.ahu.efw.extnetservice.connectivity.Utils.toStringOrNull;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.CHAP_IP_ADDRESS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.CHAP_PASSWORD;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.CHAP_SERVER;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.CHAP_USERNAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.DNS_SERVERS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IP_PREFIX;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.LOWERS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.MAC_ADDRESS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_CHAT_SCRIPT;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_CUSTOM_AT_COMMAND;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_OPTIONS_FILE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_TTY_CONTROL_DEVICE_PATH;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_TTY_DEVICE_PATH;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.SYSFS_REAL_DEVICE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.VLANPLG_VID;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.MODEM_CAR;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.MODEM_DSR;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.MODEM_DTR;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.MODEM_RTS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.USE_CHAP_AUTH;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.USE_CUSTOM_AT_COMMAND;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.PIN_RET_FAIL;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.PIN_RET_OK;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.RULE_ADB_OVER_WIFI;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.RULE_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.RULE_EQTOOL;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.RULE_EXTERNAL_LOGGING;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.RULE_NUANCE_TOOL;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.RULE_WIFI_ANDROID_AUTO;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.RULE_WIFI_CARPLAY;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.NetworkRequest;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.ConditionVariable;
import android.os.Handler;
import android.os.IBinder;
import android.os.ParcelUuid;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import android.support.design.widget.BottomSheetBehavior;
import android.support.v4.content.res.ResourcesCompat;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.Toolbar;
import android.text.TextUtils;
import android.util.Pair;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TabHost;
import android.widget.TextView;
import android.widget.Toast;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.adapters.BaseTextAdapter;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.adapters.NdiAdapter;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.adapters.NetworkAdapter;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.adapters.NetworkInterfaceAdapter;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.interfaces.ConnectionCallback;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.interfaces.ITCPConnect;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.interfaces.OnMessageReceived;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.interfaces.ResultCallback;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.plugin.DefaultPlugin;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.plugin.FutureResultCallback;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.plugin.TestPlugin;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxIpRule;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.DefaultController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.ChainHolder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.DeviceMatcher;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.PluginsHelper;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.Reader;
import com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class MainActivity extends AppCompatActivity
        implements ConnectionCallback, View.OnClickListener, ResultCallback, OnMessageReceived {

    public static final String TAG = Utils.getTag(MainActivity.class.getSimpleName());
    public static final String TEST_FLAG_NAME = "TestFlag";
    public static final String TEST_EXTRA_DATA_NAME = "Test_field";
    public static final String TEST_EXTRA_DATA_VALUE = "Test_field_value";
    public static final String OPTIONS_FILE = "/data/vendor/ppp/options.txt";
    public static final String CHAT_SCRIPT = "/data/vendor/ppp/chat.txt";
    public static final String TTY_DEVICE_PATH = "/dev/ttyACM0";
    public static final String TTY_CONTROL_DEVICE_PATH = "/dev/ttyACM1";

    private static final Logger mLog = new Logger(TAG);

    private ConnectivityManager mConnectivityManager;
    private ConnectivityChangeReceiver mConnectivityChangeReceiver;
    private ITCPConnect mITCPConnect;
    private RecyclerView mRvLogcat,
            mRvNetwork,
            mRvNetworkInterface,
            mRvIpRoute,
            mRvNdi,
            mRvMonitor,
            mRvTcp;
    private TextView mTextPermission;
    private NetworkInterfaceAdapter mNetworkInterfaceAdapter;
    private BaseTextAdapter mLogcatAdapter, mRouteAdapter, mMonitorAdapter, mTcpAdapter;
    private NetworkAdapter mNetworkAdapter;
    private NdiAdapter mNdiAdapter;
    private BottomSheetBehavior<LinearLayout> mBottomSheet;
    private EditText mEditFilter;
    private List<String> mLogs = new ArrayList<>();
    private List<String> mFilterLogs = new ArrayList<>();
    private String[] mFilter = new String[] {}, mIgnoreFilter = new String[] {};
    private ExtNetworkManager mExtNetworkManager;
    private FirewallServiceManager mFirewallManager;
    private TabHost mTabHost;
    private List<NetworkInterface> mNetworkInterfaces = new ArrayList<>();
    private List<String> mMonitorList = new ArrayList<>();
    private List<String> mTcpList = new ArrayList<>();
    private Drawable mDrawableChecked, mDrawableFailed;
    private boolean mTcpStatus = false;
    private EditText mEditIp, mEditPort;
    private List<Network> mNetworks;
    private DefaultPlugin mIpRulePlugin;
    private boolean mIpRulePluginRegistered;
    private EditText mIpPrefixForRule;
    private EditText mTableForRule;
    private EditText mDevForRoute;
    private EditText mIpPrefixForRoute;
    private EditText mGatewayForRoute;
    private EditText mProtoForRoute;
    private EditText mScopeForRoute;
    private EditText mTableForRoute;
    private EditText mSrcForRoute;
    private EditText mRulesetPort;

    private String mIfaceNameForRule;
    private String mIfaceForFilter;
    private String mRulesSetNames[];
    private int mRuleSetPos;
    private List<LinuxIpRule> mAddedIpRules = new ArrayList<>();
    private boolean mEthWasStarted;
    private DefaultPlugin mPlugin = new DefaultPlugin();
    private boolean mModemCtrlFlagsState = false;
    private int mPppPid;

    private static final String LINK_NAME = "eth_link";
    private static final String ETH_LINK_NAME = LINK_NAME;
    private static final String ETH_PN_NAME = "eth_pathnode";
    private static final String ETH_PN_EPMS_NAME = "epms_eth_pathnode";
    private static final String ETH_PATH_NAME = "eth_path";
    private static final String VLAN1_LINK_NAME = "VLAN1_TEST_APP";
    private static final String LUF_LINK_NAME = "hac_luf";
    private static final String TCU_LINK_NAME = "tcu_link";
    private static final int ETH_CHAIN_LEN = 4;
    private IntentReceiver mReceiver = new IntentReceiver();

    private final LinuxRoute mLinuxRoute =
            new LinuxRoute("::0/0", null, "eth0", null, null, null, null);
    private boolean mRouteAdded;

    private ServiceConnection mEsmServiceConnection =
            new ServiceConnection() {
                public void onServiceConnected(ComponentName name, IBinder binder) {
                    mLog.d("onServiceConnected");
                    ExtSrvManager.setBinder(binder);
                    IBinder ensBinder =
                            ExtSrvManager.getInstance().getService(Const.EXTNETWORK_SERVICE);
                    ExtNetworkManager.setBinder(ensBinder);
                    initMonitor();
                }

                public void onServiceDisconnected(ComponentName name) {
                    mLog.d("onServiceDisconnected");
                }
            };

    private View.OnFocusChangeListener mOnFocusChangeListener =
            new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    if (hasFocus) {
                        mBottomSheet.setPeekHeight(0);
                    } else {
                        mBottomSheet.setPeekHeight(75);
                    }
                }
            };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        init();
        initTab();
        Handler handler = new Handler();
        handler.postDelayed(
                () -> {
                    if (Utils.checkPermission(MainActivity.this)) {
                        //   getLogcat();
                    } else {
                        mRvLogcat.setVisibility(View.GONE);
                        mTextPermission.setVisibility(View.VISIBLE);
                    }
                    defaultFilter();
                },
                1000);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.action_refresh:
                connectionChange();
                break;
            case R.id.action_exit:
                MainActivity.this.finish();
                break;
            case R.id.action_lock:
                showDialogInterface(true);
                break;
            case R.id.action_unlock:
                showDialogInterface(false);
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    private void init() {
        connectToEsm();
        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));

        mExtNetworkManager = ExtNetworkManager.getInstance();

        mTextPermission = (TextView) findViewById(R.id.text_permission);
        LinearLayout linearBottomSheet = (LinearLayout) findViewById(R.id.bottom_sheet);
        mBottomSheet = BottomSheetBehavior.from(linearBottomSheet);
        linearBottomSheet.setOnClickListener(this);
        ImageView imageClear = (ImageView) findViewById(R.id.image_clear);
        imageClear.setOnClickListener(this);
        mEditFilter = (EditText) findViewById(R.id.edit_filter);
        Button btnFilter = (Button) findViewById(R.id.btn_filter);
        btnFilter.setOnClickListener(this);
        Button btnDefault = (Button) findViewById(R.id.btn_default);
        btnDefault.setOnClickListener(this);

        mRvLogcat = (RecyclerView) findViewById(R.id.recycler_view_logcat);
        mRvLogcat.setLayoutManager(new LinearLayoutManager(this));
        mLogcatAdapter = new BaseTextAdapter(this, TypeResult.ROUTE);
        mLogcatAdapter.setResultCallback(this);
        mRvLogcat.setAdapter(mLogcatAdapter);

        mRvNetwork = (RecyclerView) findViewById(R.id.recycler_view_network);
        mRvNetwork.setLayoutManager(new LinearLayoutManager(this));
        mNetworkAdapter = new NetworkAdapter(this, TypeResult.NETWORK);
        mNetworkAdapter.setResultCallback(this);
        mRvNetwork.setAdapter(mNetworkAdapter);
        mRvNetwork.setNestedScrollingEnabled(true);

        mRvNetworkInterface = (RecyclerView) findViewById(R.id.recycler_view_network_interface);
        mRvNetworkInterface.setLayoutManager(new LinearLayoutManager(this));
        mNetworkInterfaceAdapter = new NetworkInterfaceAdapter(this, TypeResult.NETWORKINTERFACE);
        mNetworkInterfaceAdapter.setResultCallback(this);
        mRvNetworkInterface.setAdapter(mNetworkInterfaceAdapter);
        mRvNetworkInterface.setNestedScrollingEnabled(true);

        mRvIpRoute = (RecyclerView) findViewById(R.id.recycler_view_route);
        mRvIpRoute.setLayoutManager(new LinearLayoutManager(this));
        mRouteAdapter = new BaseTextAdapter(this, TypeResult.ROUTE);
        mRouteAdapter.setResultCallback(this);
        mRvIpRoute.setAdapter(mRouteAdapter);

        mRvNdi = (RecyclerView) findViewById(R.id.recycler_view_ndi);
        mRvNdi.setLayoutManager(new LinearLayoutManager(this));
        mNdiAdapter = new NdiAdapter(this, TypeResult.NDI);
        mNdiAdapter.setResultCallback(this);
        mRvNdi.setAdapter(mNdiAdapter);

        mRvMonitor = (RecyclerView) findViewById(R.id.recycler_view_monitor);
        mRvMonitor.setLayoutManager(new LinearLayoutManager(this));
        mMonitorAdapter = new BaseTextAdapter(this, TypeResult.MONITOR);
        mMonitorAdapter.setResultCallback(this);
        mRvMonitor.setAdapter(mMonitorAdapter);
        mRvMonitor.setNestedScrollingEnabled(true);

        mRvTcp = (RecyclerView) findViewById(R.id.recycler_view_tcp);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        mRvTcp.setLayoutManager(linearLayoutManager);
        mTcpAdapter = new BaseTextAdapter(this, TypeResult.TCP);
        mTcpAdapter.setResultCallback(this);
        mRvTcp.setAdapter(mTcpAdapter);
        mRvTcp.setNestedScrollingEnabled(true);

        mEditIp = (EditText) findViewById(R.id.edit_ip);
        mEditPort = (EditText) findViewById(R.id.edit_port);
        findViewById(R.id.edit_filter).setOnFocusChangeListener(mOnFocusChangeListener);
        mEditIp.setOnFocusChangeListener(mOnFocusChangeListener);
        mEditPort.setOnFocusChangeListener(mOnFocusChangeListener);
        findViewById(R.id.edit_message).setOnFocusChangeListener(mOnFocusChangeListener);

        mIpPrefixForRule = findViewById(R.id.set_ip_prefix);
        mTableForRule = findViewById(R.id.set_table);
        mDevForRoute = findViewById(R.id.dev_route);
        mIpPrefixForRoute = findViewById(R.id.ip_prefix_route);
        mGatewayForRoute = findViewById(R.id.gateway_route);
        mProtoForRoute = findViewById(R.id.proto_route);
        mScopeForRoute = findViewById(R.id.scope_route);
        mTableForRoute = findViewById(R.id.table_route);
        mSrcForRoute = findViewById(R.id.src_route);
        mRulesetPort = findViewById(R.id.ruleset_port);

        mDrawableChecked = ResourcesCompat.getDrawable(getResources(), R.drawable.ic_checked, null);
        mDrawableFailed = ResourcesCompat.getDrawable(getResources(), R.drawable.ic_failed, null);

        IntentFilter filter = new IntentFilter();
        filter.addAction(
                "com.mitsubishielectric.ahu.efw.extnetservice.connectivity.intent.action.TEST");
        this.registerReceiver(mReceiver, filter);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initTab() {
        mTabHost = (TabHost) findViewById(R.id.tabHost);
        mTabHost.setup();
        setNewTab(mTabHost, "tab1", R.string.activity_main_tab_title_1, R.id.first_tab);
        setNewTab(mTabHost, "tab2", R.string.activity_main_tab_title_2, R.id.second_tab);
        setNewTab(mTabHost, "tab3", R.string.activity_main_tab_title_3, R.id.third_tab);
        setNewTab(mTabHost, "tab4", R.string.activity_main_tab_title_4, R.id.fourth_tab);
        setNewTab(mTabHost, "tab5", R.string.activity_main_tab_title_5, R.id.fifth_tab);
        setNewTab(mTabHost, "tab6", R.string.activity_main_tab_title_6, R.id.sixth_tab);
        setNewTab(mTabHost, "tab7", R.string.activity_main_tab_title_7, R.id.seventh_tab);
        mTabHost.setOnTabChangedListener(
                tabId -> {
                    for (int i = 0; i < mTabHost.getTabWidget().getChildCount(); i++) {
                        TextView tv =
                                mTabHost.getTabWidget().getChildAt(i).findViewById(R.id.textView);
                        tv.setTextColor(Color.WHITE);
                    }
                    TextView tv = mTabHost.getCurrentTabView().findViewById(R.id.textView);
                    tv.setTextColor(getResources().getColor(R.color.colorAccent));
                    if (tabId.equals("tab1")) {
                        updateNetworksInfo();
                        getNetworkInterfaces();
                    } else if (tabId.equals("tab2")) {
                        getIpRoute();
                        getServiceNetwork();
                    } else if (tabId.equals("tab3")) {
                        getMonitor();
                    } else if (tabId.equals("tab4")) {
                        final String[] networkNames = getNetworkNames();
                        ArrayAdapter<String> adapter =
                                new ArrayAdapter<>(this, R.layout.spinner_item_text, networkNames);
                        adapter.setDropDownViewResource(
                                android.R.layout.simple_spinner_dropdown_item);

                        Spinner spinner = findViewById(R.id.list_networks_to_bind);
                        spinner.setAdapter(adapter);
                        spinner.setPrompt("Bind to");
                        spinner.setOnItemSelectedListener(
                                new AdapterView.OnItemSelectedListener() {
                                    @Override
                                    public void onItemSelected(
                                            AdapterView<?> parent,
                                            View view,
                                            int position,
                                            long id) {
                                        Network network = mNetworks.get(position);
                                        boolean success =
                                                mConnectivityManager.bindProcessToNetwork(network);
                                        Toast toast =
                                                Toast.makeText(
                                                        getBaseContext(),
                                                        (success ? "Successfully" : "Error")
                                                                + " bound to "
                                                                + mConnectivityManager
                                                                        .getLinkProperties(network),
                                                        Toast.LENGTH_LONG);
                                        LinearLayout toastLayout = (LinearLayout) toast.getView();
                                        TextView toastTV = (TextView) toastLayout.getChildAt(0);
                                        toastTV.setTextSize(25);
                                        toast.show();
                                    }

                                    @Override
                                    public void onNothingSelected(AdapterView<?> arg0) {}
                                });
                        mEditIp.setText(Utils.loadData(this, "ip"));
                        mEditPort.setText(Utils.loadData(this, "port"));
                        mTcpAdapter.updateList(mTcpList);
                    } else if ("tab6".equals(tabId)) {
                        initIpRulesTab();
                    }
                });
        mTabHost.setCurrentTab(0);
        updateNetworksInfo();
        getNetworkInterfaces();
    }

    private void initIpRulesTab() {
        List<String> ifaces = new ArrayList<>();
        mExtNetworkManager
                .getAllNetworksDeviceInformation()
                .forEach(dev -> ifaces.add(dev.getIfname()));
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item_text, ifaces);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        Spinner spinner = findViewById(R.id.list_available_interfaces);
        spinner.setAdapter(adapter);
        spinner.setPrompt("Select interface name");
        spinner.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent, View view, int position, long id) {
                        mIfaceNameForRule = ifaces.get(position);
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> arg0) {}
                });
        // init filter widgets:
        Spinner fileter_ifaces = findViewById(R.id.list_available_interfaces_filter);
        fileter_ifaces.setAdapter(adapter);
        fileter_ifaces.setPrompt("Select  fileter interface name");
        fileter_ifaces.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent, View view, int position, long id) {
                        mIfaceForFilter = ifaces.get(position);
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> arg0) {}
                });

        mRulesSetNames =
                new String[] {
                    "all available rules sets",
                    RULE_CARPLAY,
                    RULE_WIFI_CARPLAY,
                    RULE_WIFI_ANDROID_AUTO,
                    RULE_NUANCE_TOOL,
                    RULE_EXTERNAL_LOGGING,
                    RULE_EQTOOL,
                    RULE_ADB_OVER_WIFI
                };
        mRuleSetPos = 0;

        ArrayAdapter<String> adapter_rulesets =
                new ArrayAdapter<>(this, R.layout.spinner_item_text, mRulesSetNames);
        adapter_rulesets.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        Spinner ruleSet = findViewById(R.id.list_ruleset_fileter);
        ruleSet.setAdapter(adapter_rulesets);
        ruleSet.setPrompt("Select  rules set name");
        ruleSet.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent, View view, int position, long id) {
                        mRuleSetPos = position;
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> arg0) {}
                });
    }

    public void addRule(View view) {
        performIpRuleCommand(true);
    }

    public void removeRule(View view) {
        performIpRuleCommand(false);
    }

    private void performIpRuleCommand(boolean status) {
        Utils.hideKeyboard(this);
        initPluginIfNeeded();
        if (mIpRulePluginRegistered) {
            String iface = mIfaceNameForRule;
            String ipPrefix = mIpPrefixForRule.getText().toString().trim();
            String table = mTableForRule.getText().toString().trim();
            AtomicReference<LinuxIpRule> ipRuleAtomicReference = new AtomicReference<>(null);
            try {
                ipRuleAtomicReference.set(new LinuxIpRule(iface, ipPrefix, table));
            } catch (Exception e) {
                String errorMessage = "Caught an exception during LinuxIpRule creation: " + e;
                mLog.e(errorMessage);
            }
            IResultCallback callback =
                    new IResultCallback.Stub() {
                        @Override
                        public void onFinish(int i, String s) {
                            String result =
                                    "Result of "
                                            + (status ? "addIpRule" : "removeIpRule")
                                            + "("
                                            + iface
                                            + ", "
                                            + ipPrefix
                                            + ", "
                                            + table
                                            + "): "
                                            + ResultCode.getStringRepresentationFor(i);
                            mLog.d(result);
                            MainActivity.this.runOnUiThread(
                                    () -> {
                                        Toast toast =
                                                Toast.makeText(
                                                        getBaseContext(),
                                                        result,
                                                        Toast.LENGTH_LONG);
                                        LinearLayout toastLayout = (LinearLayout) toast.getView();
                                        TextView toastTV = (TextView) toastLayout.getChildAt(0);
                                        toastTV.setTextSize(25);
                                        toast.show();
                                    });
                            if (i == ResultCode.RC_OK.getCode()) {
                                modifyIpRuleList(ipRuleAtomicReference.get(), status);
                            }
                        }
                    };
            mIpRulePlugin.performIpRuleCmd(ipRuleAtomicReference.get(), callback, status);
        } else {
            mLog.e("Failed to register plugin. Can not perform addIpRule()");
        }
    }

    public void addRoute(View view) {
        performIpRouteCommand(view, true);
    }

    public void removeRoute(View view) {
        performIpRouteCommand(view, false);
    }

    private void performIpRouteCommand(View v, boolean add) {
        DefaultPlugin plugin = new DefaultPlugin();
        String ipPrefix = "";
        String dev = "";
        String gateway = "";
        String proto = "";
        String scope = "";
        String table = "";
        String src = "";

        ipPrefix = mIpPrefixForRoute.getText().toString().trim();
        table = mTableForRoute.getText().toString().trim();

        if (add) {
            dev = mDevForRoute.getText().toString().trim();
            gateway = mGatewayForRoute.getText().toString().trim();
            proto = mProtoForRoute.getText().toString().trim();
            scope = mScopeForRoute.getText().toString().trim();
            src = mSrcForRoute.getText().toString().trim();
        }

        try {
            final LinuxRoute route =
                    new LinuxRoute(ipPrefix, gateway, dev, proto, scope, table, src);

            mExtNetworkManager.registerPlugin(plugin);
            ExtNetworkControllerManager controller = plugin.getController();

            if (controller == null || route == null) {
                checkedStatus(v, false);
                return;
            }

            if (add) {
                controller.addRoute(
                        route,
                        new IResultCallback.Stub() {
                            @Override
                            public void onFinish(int i, String s) throws RemoteException {
                                processRouteCommandResult(v, i, route, true);
                            }
                        });
            } else {
                controller.removeRoute(
                        route,
                        new IResultCallback.Stub() {
                            @Override
                            public void onFinish(int i, String s) throws RemoteException {
                                processRouteCommandResult(v, i, route, false);
                            }
                        });
            }
        } catch (Exception ex) {
            mLog.d("can't init route " + ex);
        }
    }

    private void processRouteCommandResult(
            View view, int resultCode, LinuxRoute route, boolean isAdd) {
        String text =
                (resultCode == ResultCode.RC_OK.getCode() ? "Successfully " : "Failed to ")
                        + (isAdd ? "add " : "remove ")
                        + "Route ["
                        + route.toCommand(isAdd)
                        + "] with "
                        + ResultCode.getStringRepresentationFor(resultCode);
        runOnUiThread(() -> Toast.makeText(MainActivity.this, text, Toast.LENGTH_SHORT).show());
        checkedStatus(view, resultCode == ResultCode.RC_OK.getCode());
    }

    public void testFirewallRulesetPin(View view) {
        Boolean result = false;

        FirewallServiceManager firewallManager = getFirewallManager();
        Map<Integer, String> params = new HashMap<>();
        params.put(FirewallServiceManager.PARAM_IN_INTERFACE, mIfaceForFilter);
        params.put(FirewallServiceManager.PARAM_DST_PORT, mRulesetPort.getText().toString().trim());

        logActiveRuleset(firewallManager, "testPinRuleset");
        try {
            int pinResult = PIN_RET_FAIL;

            for (String ruleset : getFirewallRuleSet()) {
                mLog.d("testPinRuleset:  " + ruleset);
                pinResult = firewallManager.pinRuleset(ruleset, params);

                if (PIN_RET_OK != pinResult) {
                    break;
                }
            }

            result = (pinResult == PIN_RET_OK);
            mLog.d("testPinRuleset: result: " + pinResult);
        } catch (RemoteException e) {
            mLog.d("testPinRuleset: pinRuleset: RemoteException: " + e.getMessage());
        }

        logActiveRuleset(firewallManager, "testPinRuleset");
        checkedStatus(view, result);
    }

    public FirewallServiceManager getFirewallManager() {
        if (mFirewallManager == null) {
            IBinder firewallBinder = ExtSrvManager.getInstance().getService(Const.FIREWALL_SERVICE);
            FirewallServiceManager.setBinder(firewallBinder);
            mFirewallManager = FirewallServiceManager.getInstance();
        }
        return mFirewallManager;
    }

    private void logActiveRuleset(FirewallServiceManager firewallManager, String prefix) {
        try {
            String[] ruleset = firewallManager.getActiveRuleset();
            mLog.d(prefix + ": getActiveRuleset: " + Arrays.toString(ruleset));
        } catch (RemoteException e) {
            mLog.d(prefix + ": getActiveRuleset: RemoteException: " + e.getMessage());
        }
    }

    List<String> getFirewallRuleSet() {
        final int allRules = 0;
        List<String> result = null;
        if (allRules == mRuleSetPos) {
            result = Arrays.asList(mRulesSetNames).subList(1, mRulesSetNames.length);
        } else {
            result = new ArrayList<String>();
            result.add(mRulesSetNames[mRuleSetPos]);
        }
        return result;
    }

    public void testFirewallRulesetUnpin(View view) {
        boolean result = false;
        FirewallServiceManager firewallManager = getFirewallManager();
        logActiveRuleset(firewallManager, "testUnpinRuleset");

        try {
            int unpinResult = PIN_RET_FAIL;
            for (String ruleset : getFirewallRuleSet()) {
                unpinResult = firewallManager.unpinRuleset(ruleset);
                if (PIN_RET_OK != unpinResult) {
                    break;
                }
            }

            result = unpinResult == PIN_RET_OK;

            mLog.d("testUnpinRuleset: unpinRuleset carplay: " + unpinResult);

        } catch (RemoteException e) {
            mLog.d("testUnpinRuleset: pinRuleset: RemoteException: " + e.getMessage());
        }
        logActiveRuleset(firewallManager, "testUnpinRuleset");

        checkedStatus(view, result);
    }

    private void initPluginIfNeeded() {
        if (mIpRulePlugin == null) {
            mIpRulePlugin = new DefaultPlugin();
        }
        if (!mIpRulePluginRegistered) {
            int registerResult = mExtNetworkManager.registerPlugin(mIpRulePlugin);
            if (registerResult == ResultCode.RC_OK.getCode()) {
                mLog.d(
                        "Plugin for IP Rule operations was registered successfully: "
                                + ResultCode.getStringRepresentationFor(registerResult));
                mIpRulePluginRegistered = true;
            }
        }
    }

    private void modifyIpRuleList(LinuxIpRule ipRule, boolean status) {
        if (status) {
            mAddedIpRules.add(ipRule);
        } else {
            mAddedIpRules.stream()
                    .filter(r -> r.toString().equals(ipRule.toString()))
                    .findFirst()
                    .ifPresent(rule -> mAddedIpRules.remove(rule));
        }
        MainActivity.this.runOnUiThread(MainActivity.this::updateListOfRulesView);
    }

    private void updateListOfRulesView() {
        List<String> ipRules = new ArrayList<>();
        mAddedIpRules.forEach(rule -> ipRules.add(rule.toString()));
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, R.layout.spinner_item_text, ipRules);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        Spinner spinner = findViewById(R.id.list_added_ip_rules);
        spinner.setAdapter(adapter);
        spinner.setPrompt("List of IP Rules");
        spinner.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent, View view, int position, long id) {}

                    @Override
                    public void onNothingSelected(AdapterView<?> arg0) {}
                });
    }

    private ExtNetworkControllerManager getController() {
        if (mPlugin.getController() == null) {
            mExtNetworkManager.registerPlugin(mPlugin);
        }
        return mPlugin.getController();
    }

    public void registerEthStartup(View view) {
        if (!mEthWasStarted) {
            ExtNetworkControllerManager controller = getController();
            ExtNetworkManager.setBinder(controller.getService().asBinder());
            PluginsHelper pluginsHelper = new PluginsHelper(controller);
            ChainHolder chainHolder =
                    pluginsHelper.buildEntityChains(
                            new Reader(getApplicationContext(), R.xml.testconfig),
                            new DefaultController());
            chainHolder.registerStartupChains();
            mEthWasStarted = true;
        }
    }

    public void registerEthDetected(View view) {
        MainActivity.this.runOnUiThread(
                () -> {
                    Toast toast =
                            Toast.makeText(
                                    getBaseContext(), "Not Implemented Yet!", Toast.LENGTH_LONG);
                    LinearLayout toastLayout = (LinearLayout) toast.getView();
                    TextView toastTV = (TextView) toastLayout.getChildAt(0);
                    toastTV.setTextSize(25);
                    toast.show();
                });
    }

    private List<Network> getNetworks() {
        mLog.e("getNetworks()");
        List<Network> networks = Collections.emptyList();
        if (mConnectivityManager == null) {
            mConnectivityManager = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        }
        if (mConnectivityManager != null) {
            networks = Arrays.asList(mConnectivityManager.getAllNetworks());
        } else {
            mLog.e("getNetworks() error, could not retreive ConnectivityManager");
        }
        mNetworks = networks;
        mLog.e("getNetworks(). networks size: " + mNetworks.size());
        return networks;
    }

    private String[] getNetworkNames() {
        return getNetworks().stream()
                .map(
                        n -> {
                            String name;
                            try {
                                name = mConnectivityManager.getNetworkInfo(n).getSubtypeName();
                            } catch (NullPointerException e) {
                                name = "empty";
                            }
                            return name;
                        })
                .toArray(String[]::new);
    }

    private void setNewTab(TabHost tabHost, String tag, int title, int contentID) {
        TabHost.TabSpec tabSpec = tabHost.newTabSpec(tag);
        tabSpec.setIndicator(getTabIndicator(tabHost.getContext(), title));
        tabSpec.setContent(contentID);
        tabHost.addTab(tabSpec);
    }

    private View getTabIndicator(Context context, int title) {
        View view = LayoutInflater.from(context).inflate(R.layout.tab_layout, null);
        TextView tv = view.findViewById(R.id.textView);
        tv.setText(title);
        tv.setTextColor(Color.WHITE);
        return view;
    }

    private void connectToEsm() {
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(Const.ESM_PACKAGE, Const.ESM_SERVICE));
        try {
            bindService(intent, mEsmServiceConnection, BIND_AUTO_CREATE);
        } catch (SecurityException e) {
            Toast.makeText(this, e.toString(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_default:
                defaultFilter();
                break;
            case R.id.btn_filter:
                updateFilter();
                break;
            case R.id.bottom_sheet:
                if (mBottomSheet.getState() == BottomSheetBehavior.STATE_EXPANDED) {
                    mBottomSheet.setState(BottomSheetBehavior.STATE_COLLAPSED);
                } else {
                    mBottomSheet.setState(BottomSheetBehavior.STATE_EXPANDED);
                }
                break;
            case R.id.image_clear:
                mEditFilter.setText("");
                break;
        }
    }

    private void defaultFilter() {
        mEditFilter.setText("ENServ, ENSClient, ethernet/softap0");
        updateFilter();
    }

    private void initReceiver() {
        mConnectivityChangeReceiver = new ConnectivityChangeReceiver(this);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.net.conn.CONNECTIVITY_CHANGE");
        intentFilter.setPriority(100);
        registerReceiver(mConnectivityChangeReceiver, intentFilter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        mLog.d("onResume");
        initReceiver();
    }

    @Override
    public void connectionChange() {
        mLog.d("connectionChange");
        updateNetworksInfo();
        getNetworkInterfaces();
        getIpRoute();
        getServiceNetwork();
        getMonitor();
    }

    @Override
    protected void onStop() {
        super.onStop();
        mLog.d("onStop");
        if (mITCPConnect != null) {
            mITCPConnect.stopTCP();
        }
        if (mConnectivityChangeReceiver != null) {
            unregisterReceiver(mConnectivityChangeReceiver);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mEsmServiceConnection != null) {
            unbindService(mEsmServiceConnection);
        }
        this.unregisterReceiver(mReceiver);
    }

    @Override
    public void listIsEmpty(boolean status, TypeResult typeResult) {
        int recyclerId = 0;
        int textId = 0;
        switch (typeResult) {
            case LOGCAT:
                recyclerId = R.id.recycler_view_logcat;
                textId = R.id.text_empty_logcat;
                break;
            case NETWORK:
                recyclerId = R.id.recycler_view_network;
                textId = R.id.text_empty_network;
                break;
            case NETWORKINTERFACE:
                recyclerId = R.id.recycler_view_network_interface;
                textId = R.id.text_empty_network_interface;
                break;
            case ROUTE:
                recyclerId = R.id.recycler_view_route;
                textId = R.id.text_empty_route;
                break;
            case NDI:
                recyclerId = R.id.recycler_view_ndi;
                textId = R.id.text_empty_ndi;
                break;
            case MONITOR:
                recyclerId = R.id.recycler_view_monitor;
                textId = R.id.text_empty_monitor;
                break;
            case TCP:
                recyclerId = R.id.recycler_view_tcp;
                textId = R.id.text_empty_tcp;
                break;
        }
        findViewById(recyclerId).setVisibility(status ? View.GONE : View.VISIBLE);
        findViewById(textId).setVisibility(status ? View.VISIBLE : View.GONE);
    }

    public void testExtNetworkService(View v) {
        checkedStatus(v, mExtNetworkManager != null && mExtNetworkManager.asBinder() != null);
    }

    private void toast(String msg) {
        Toast.makeText(getBaseContext(), msg, Toast.LENGTH_LONG).show();
    }

    private void setChapExtradata(Entity link, ExtNetworkControllerManager controller) {
        String username = "cl1";
        String password = "somepass";

        FutureResultCallback cb = new FutureResultCallback();
        controller.setExtraData(link.getId(), Constants.ExtraData.CHAP_USERNAME, username, cb);
        mLog.d(
                "set CHAP username: "
                        + username
                        + " "
                        + ResultCode.getStringRepresentationFor(cb.get()));
        boolean result = cb.get() == ResultCode.RC_OK.getCode();
        cb.reset();
        controller.setExtraData(link.getId(), Constants.ExtraData.CHAP_PASSWORD, password, cb);
        mLog.d(
                "set CHAP password: "
                        + password
                        + " "
                        + ResultCode.getStringRepresentationFor(cb.get()));
        result &= cb.get() == ResultCode.RC_OK.getCode();
        cb.reset();
        controller.setFlag(link.getId(), Constants.ExtraDataFlags.USE_CHAP_AUTH, true, cb);
        mLog.d("set USE_CHAP flag: " + ResultCode.getStringRepresentationFor(cb.get()));
        result &= cb.get() == ResultCode.RC_OK.getCode();
        toast("set CHAP auth: " + username + "/" + password + (result ? " success" : " fail"));
    }

    private void testEnablePppInternal(View view, boolean withAuth) {
        DefaultPlugin plugin = new DefaultPlugin();
        boolean result = false;
        mLog.d("testEnablePpp. ");

        int registerResult = mExtNetworkManager.registerPlugin(plugin);
        if (registerResult == ResultCode.RC_OK.getCode()) {
            mLog.d(
                    "Test Plugin was registered successfully: "
                            + ResultCode.getStringRepresentationFor(registerResult));
        } else {
            mLog.d(
                    "Failed to register test plugin: "
                            + ResultCode.getStringRepresentationFor(registerResult));
        }
        List<Entity> entities =
                mExtNetworkManager.getEntitiesByQuery(
                        new EntityQuery().eqType(Entity.EntityType.LINK).eqName(TCU_LINK_NAME));

        mLog.d("nodes=" + entities);

        Entity link = entities.iterator().hasNext() ? entities.iterator().next() : null;
        if (link != null && plugin != null) {
            if (withAuth) {
                mLog.d("set CHAP auth data");
                setChapExtradata(link, plugin.getController());
            }

            mLog.d("testEnablePpp. checking is status changed");
            plugin.setAvailableWithRequest(link, true);

            entities =
                    mExtNetworkManager.getEntitiesByQuery(
                            new EntityQuery().eqType(Entity.EntityType.LINK).eqName(TCU_LINK_NAME));
            if (entities.iterator().hasNext()) {
                link = entities.iterator().next();
                if (link.isAvailable()) {
                    result = true;
                    mLog.d("testEnablePpp success! current status: " + true);
                }
            }
        } else {
            mLog.d("Failed to get link Entity by name: " + TCU_LINK_NAME);
        }

        mLog.d("testEnablePpp. result: " + result);
        checkedStatus(view, result);
    }

    public void testEnablePpp(View view) {
        testEnablePppInternal(view, false);
    }

    public void testEnablePppWithAuth(View view) {
        testEnablePppInternal(view, true);
    }

    public void testDisablePpp(View view) {
        DefaultPlugin plugin = new DefaultPlugin();
        boolean result = false;
        mLog.d("testDisablePpp. ");

        int registerResult = mExtNetworkManager.registerPlugin(plugin);
        if (registerResult == ResultCode.RC_OK.getCode()) {
            mLog.d(
                    "Test Plugin was registered successfully: "
                            + ResultCode.getStringRepresentationFor(registerResult));
        } else {
            mLog.d(
                    "Failed to register test plugin: "
                            + ResultCode.getStringRepresentationFor(registerResult));
        }
        List<Entity> entities =
                mExtNetworkManager.getEntitiesByQuery(
                        new EntityQuery().eqType(Entity.EntityType.LINK).eqName(TCU_LINK_NAME));

        Entity link = entities.iterator().hasNext() ? entities.iterator().next() : null;

        mLog.d("nodes=" + entities);

        if (link != null && plugin != null) {

            mLog.d("testDisablePpp. checking is status changed");
            plugin.setAvailableWithRequest(link, false);

            entities =
                    mExtNetworkManager.getEntitiesByQuery(
                            new EntityQuery().eqType(Entity.EntityType.LINK).eqName(TCU_LINK_NAME));
            if (entities.iterator().hasNext()) {
                link = entities.iterator().next();
                if (!link.isAvailable()) {
                    result = true;
                    resetExtraData(link);
                    mLog.d("testDisablePpp success! current status: " + true);
                }
            }
        } else {
            mLog.d("Failed to get link Entity by name: " + TCU_LINK_NAME);
        }

        mLog.d("testDisablePpp. result: " + result);
        checkedStatus(view, result);
    }

    private void resetExtraData(Entity link) {
        ExtNetworkControllerManager controller = ExtNetworkControllerManager.getInstance();
        controller.setFlagWithoutRequest(link.getId(), USE_CHAP_AUTH, false);
        controller.setExtraDataWithoutRequest(link.getId(), CHAP_USERNAME, null);
        controller.setExtraDataWithoutRequest(link.getId(), CHAP_SERVER, null);
        controller.setExtraDataWithoutRequest(link.getId(), CHAP_PASSWORD, null);
        controller.setExtraDataWithoutRequest(link.getId(), CHAP_IP_ADDRESS, null);
    }

    public void testCheckPpp(View view) {
        boolean result = false;
        mLog.d("testCheckPpp");

        List<Entity> entities =
                mExtNetworkManager.getEntitiesByQuery(
                        new EntityQuery().eqType(Entity.EntityType.LINK).eqName(LUF_LINK_NAME));

        Entity link = entities.iterator().hasNext() ? entities.iterator().next() : null;

        mLog.d("nodes=" + entities);

        if (link != null) {

            entities =
                    mExtNetworkManager.getEntitiesByQuery(
                            new EntityQuery().eqType(Entity.EntityType.LINK).eqName(LUF_LINK_NAME));

            if (entities.iterator().hasNext()) {
                link = entities.iterator().next();

                List<NetworkDeviceInformation> nets =
                        mExtNetworkManager.getAllNetworksDeviceInformation();
                mLog.d("nets: " + nets);
                NetworkDeviceInformation deviceInfo = DeviceMatcher.matchDevice(link);
                mLog.d("deviceInfo: " + deviceInfo);
                if (link.isAvailable()) {
                    result = true;
                    mLog.d("testCheckPpp success! current status: " + true);
                }
            }
        } else {
            mLog.d("Failed to get link Entity by name: " + LUF_LINK_NAME);
        }

        mLog.d("testCheckPpp. result: " + result);
        checkedStatus(view, result);
    }

    public void testSetAtPpp(View view) {
        boolean result = false;
        DefaultPlugin plugin = new DefaultPlugin();
        mLog.d("testSetAtPpp");

        int registerResult = mExtNetworkManager.registerPlugin(plugin);
        if (registerResult == ResultCode.RC_OK.getCode()) {
            mLog.d(
                    "Test Plugin was registered successfully: "
                            + ResultCode.getStringRepresentationFor(registerResult));
        } else {
            mLog.d(
                    "Failed to register test plugin: "
                            + ResultCode.getStringRepresentationFor(registerResult));
        }

        List<Entity> entities =
                mExtNetworkManager.getEntitiesByQuery(
                        new EntityQuery().eqType(Entity.EntityType.LINK).eqName(TCU_LINK_NAME));

        Entity link = entities.iterator().hasNext() ? entities.iterator().next() : null;

        mLog.d("nodes=" + entities);

        if (link != null) {
            String chatTcu =
                    "ABORT 'BUSY'\n"
                            + "ABORT 'NO CARRIER'\n"
                            + "ABORT 'NO DIALTONE'\n"
                            + "ABORT 'ERROR'\n"
                            + "\n\n"
                            + "'' 'AT+CGDCONT=1,\"IP\"'\n"
                            + "'OK' 'ATD*99***1#'\n"
                            + "'CONNECT' ''\n";

            mLog.d("set custom AT commands=" + chatTcu);

            result = plugin.setExtraDataWithRequest(link, PPPD_CUSTOM_AT_COMMAND, chatTcu);
            result &= plugin.setFlagWithRequest(link, USE_CUSTOM_AT_COMMAND, true);

        } else {
            mLog.d("Failed to get link Entity by name: " + TCU_LINK_NAME);
        }

        mLog.d("testSetAtPpp. result: " + result);
        checkedStatus(view, result);
    }

    public void testCheckSysfsRealPathWasSetLuf(View view) {
        checkedStatus(view, testCheckSysfsRealPathWasSet(LUF_LINK_NAME));
    }

    public void testCheckSysfsRealPathWasSetTcu(View view) {
        checkedStatus(view, testCheckSysfsRealPathWasSet(TCU_LINK_NAME));
    }

    //////////////////////

    public void testSetWithWithoutRequest(View view) {
        int passCount = 0;
        mLog.d("testSetWithWithoutRequest");

        passCount += testSetAvailableWithoutRequest();
        passCount += testSetAvailableWithRequest();
        passCount += testSetFlagWithoutRequest();
        passCount += testSetFlagWithRequest();
        passCount += testSetExtraDataWithoutRequest();
        passCount += testSetExtraDataWithRequest();

        checkedStatus(view, passCount == 6);
    }

    //    // Temporary removed
    //    public void testAddRemoveVlan(View view) {
    //        boolean result = false;
    //        mLog.d("testAddRemoveVlan start");
    //        DefaultPlugin plugin = initDefaultPlugin();
    //
    //
    //        if(plugin != null) {
    //            mLog.d("testAddRemoveVlan plugin created and != null");
    //            result = plugin.testAddVlan() && plugin.testRemoveVlan();
    //        } else {
    //            mLog.d("testAddRemoveVlan plugin == null");
    //        }
    //
    //        removeEntitiesByLinkName(VLAN1_LINK_NAME);
    //
    //        checkedStatus(view, result);
    //    }

    public void testRegisterListener(View v) {
        boolean status = false;
        if (mExtNetworkManager != null && mExtNetworkManager.asBinder() != null) {
            ILinkEventListener iLinkEventListener =
                    new ILinkEventListener.Stub() {
                        @Override
                        public void onAddMonitoringTarget(ParcelUuid parcelUuid) {}

                        @Override
                        public void onAddUnknownInterface(String s) {}

                        @Override
                        public void onChangeLinkStateUnknownInterface(String s, boolean b)
                                throws RemoteException {}

                        @Override
                        public void onIpAddrAttachUnknownInterface(
                                String s, LinkAddress linkAddress) throws RemoteException {}

                        @Override
                        public void onIpAddrDetachUnknownInterface(
                                String s, LinkAddress linkAddress) throws RemoteException {}

                        @Override
                        public void onChangeLinkState(ParcelUuid parcelUuid, boolean b) {}

                        @Override
                        public void onIpAddrAttach(
                                ParcelUuid parcelUuid, LinkAddress linkAddress) {}

                        @Override
                        public void onIpAddrDetach(
                                ParcelUuid parcelUuid, LinkAddress linkAddress) {}

                        @Override
                        public void onRemoveLinkMonitoringTarget(ParcelUuid parcelUuid) {}

                        @Override
                        public void onRemoveUnknownInterface(String s) {}
                    };
            EntityQuery entityQuery = new EntityQuery().eqType(Entity.EntityType.PATH);
            int result =
                    mExtNetworkManager.registerLinkEventListener(iLinkEventListener, entityQuery);
            if (result == ResultCode.RC_OK.getCode()) {
                result = mExtNetworkManager.unregisterLinkEventListener(iLinkEventListener);
                if (result == ResultCode.RC_OK.getCode()) {
                    status = true;
                }
            }
        }
        checkedStatus(v, status);
    }

    public void testGetNetworkDeviceInformation(View v) {
        boolean status = false;
        if (mExtNetworkManager != null && mExtNetworkManager.asBinder() != null) {
            NetworkDeviceInformation info = mExtNetworkManager.getNetworkDeviceInformation("eth0");
            if (info != null && info.isEmpty()) {
                status = true;
            }
            Toast.makeText(getBaseContext(), info.toString(), Toast.LENGTH_LONG).show();
        }
        checkedStatus(v, status);
    }

    public void testGetAllNetworkDeviceInformation(View v) {
        boolean status = false;
        mLog.d("testGetAllNetworkDeviceInformation");
        if (mExtNetworkManager != null && mExtNetworkManager.asBinder() != null) {
            Map<String, Boolean> interfaces = mExtNetworkManager.getNetworkInterfaces();
            if (interfaces != null) {
                mLog.d("got " + interfaces.size() + " interfaces");
                mLog.d("interfaces: " + interfaces.toString());
            }
            List<NetworkDeviceInformation> allInfo =
                    mExtNetworkManager.getAllNetworksDeviceInformation();
            if (allInfo != null && !allInfo.isEmpty()) {
                status = true;
                mLog.d("Found: " + allInfo.size() + "devices");
                for (NetworkDeviceInformation netInfo : allInfo) {
                    if ("usb".equals(netInfo.getBusType())) {
                        mLog.d(
                                "usb device found! busNum: "
                                        + netInfo.getBus()
                                        + ", portNum: "
                                        + netInfo.getPortNumber()
                                        + ", serial: "
                                        + netInfo.getSerialNumber()
                                        + ", productId: "
                                        + Integer.toHexString(netInfo.getDeviceId())
                                        + ", vendorId: "
                                        + Integer.toHexString(netInfo.getVendorId())
                                        + ", modalias: "
                                        + netInfo.getModAlias()
                                        + ", ifname: "
                                        + netInfo.getIfname());
                    }
                }

            } else {
                mLog.d("testGetAllNetworkDeviceInformatio: is null or empty");
            }

        } else {
            mLog.d("testGetAllNetworkDeviceInformatio: ens is null");
        }
        checkedStatus(v, status);
    }

    public void testReadNativeIFConfig(View v) {
        if (mExtNetworkManager != null && mExtNetworkManager.asBinder() != null) {
            List<IReader> netConfigs = readNetworks(R.xml.nativeifconfig);
            checkedStatus(v, !netConfigs.isEmpty());
        }
    }

    public void testReadVlanConfig(View v) {
        if (mExtNetworkManager != null && mExtNetworkManager.asBinder() != null) {
            List<IReader> netConfigs = readNetworks(R.xml.vlanconfig);
            checkedStatus(v, !netConfigs.isEmpty());
        }
    }

    public void testRegisterPlugin(View v) {
        boolean status = false;
        mLog.d("testRegisterPlugin begin");
        if (mExtNetworkManager != null && mExtNetworkManager.asBinder() != null) {
            mLog.d("ENS manager is fine");
            TestPlugin testPlugin = new TestPlugin(readNetworks(R.xml.vlanconfig));
            mLog.d("TestPlugin has been created");
            int result = mExtNetworkManager.registerPlugin(testPlugin);
            status = result == ResultCode.RC_OK.getCode();
        }
        checkedStatus(v, status);
    }

    private static NetFilterCommand buildNetFilterCommand() {
        NetFilterCommand command = new NetFilterCommand();
        command.setAction(NetFilterCommand.Action.APPEND)
                .setChain(NetFilterCommand.Chain.OUTPUT)
                .setTable(NetFilterCommand.Table.FILTER)
                .setTarget(NetFilterCommand.Target.ACCEPT)
                .setTemplate("-o eth0 -m owner --uid-owner 2908");
        return command;
    }

    public void testAddIpFilter(View v) {
        boolean status = false;
        mLog.d("testAddIpFilter begin");
        if (mExtNetworkManager != null) {
            mLog.d("ENS manager is fine");
            ExtNetworkControllerManager controllerManager = getController();
            NetFilterCommand command = buildNetFilterCommand();
            FutureResultCallback cb = new FutureResultCallback();
            controllerManager.addIpFilter(command, cb);
            int result = cb.get();
            mLog.d("addIpFilter: " + command + " " + ResultCode.getStringRepresentationFor(result));
            Toast.makeText(
                            getBaseContext(),
                            cb.getExecutionTime() + "ms Adding: " + command,
                            Toast.LENGTH_LONG)
                    .show();
            status = result == ResultCode.RC_OK.getCode();
        }
        checkedStatus(v, status);
    }

    public void testRemoveIpFilter(View v) {
        boolean status = false;
        mLog.d("testRemoveIpFilter begin");
        if (mExtNetworkManager != null) {
            mLog.d("ENS manager is fine");
            ExtNetworkControllerManager controllerManager = getController();
            NetFilterCommand command = buildNetFilterCommand();
            FutureResultCallback cb = new FutureResultCallback();
            controllerManager.removeIpFilter(command, cb);
            int result = cb.get();
            mLog.d(
                    "removeIpFilter: "
                            + command.toCommand(false)
                            + " "
                            + ResultCode.getStringRepresentationFor(result));
            Toast.makeText(
                            getBaseContext(),
                            cb.getExecutionTime() + "ms Removing: " + command.toCommand(false),
                            Toast.LENGTH_LONG)
                    .show();
            status = result == ResultCode.RC_OK.getCode();
        }
        checkedStatus(v, status);
    }

    public void testCheckVlanId(View v) {
        boolean status = false;
        mLog.d("testReadVlanId begin");

        if (mExtNetworkManager != null) {
            EntityQuery linkQuery = new EntityQuery().isLink().hasExtraData(VLANPLG_VID);
            List<Entity> vlanLinks = mExtNetworkManager.getEntitiesByQuery(linkQuery);
            if (!vlanLinks.isEmpty()) {
                mLog.d("Found " + vlanLinks.size() + " valid vlan links");
                status = true;
                for (Entity link : vlanLinks) {
                    mLog.d(
                            "Link name: "
                                    + link.getName()
                                    + " , VlanId value: "
                                    + link.getExtraData(VLANPLG_VID));
                }
            } else {
                mLog.d("No valid vlan links found. Test failed");
            }

        } else {
            mLog.d("Ens manager is null");
        }

        checkedStatus(v, status);
    }

    public void printEntities(View v) {
        boolean status = false;
        if (mExtNetworkManager != null) {
            EntityQuery linkQuery = new EntityQuery();
            List<Entity> entities = mExtNetworkManager.getEntitiesByQuery(linkQuery);
            if (!entities.isEmpty()) {
                status = true;
                mLog.d("Got " + entities.size() + " entities total");
                for (Entity e : entities) {
                    mLog.d(
                            "name: "
                                    + e.getName()
                                    + ", type: "
                                    + e.getType().toString()
                                    + ", lowers: "
                                    + toStringOrNull(e.getExtraData(LOWERS))
                                    + ", uuid: "
                                    + e.getId()
                                    + ", isAvailable: "
                                    + e.isAvailable());
                }
            } else {
                mLog.d("No entities available in EntityManager");
            }
        }
        checkedStatus(v, status);
    }

    public void testSetModemFlags(View view) {
        String toastMessage = "";
        boolean status = false;
        mLog.d("start testSetModemFlags");
        if (mExtNetworkManager != null) {
            List<Entity> entities =
                    mExtNetworkManager.getEntitiesByQuery(
                            new EntityQuery().isLink().eqName(TCU_LINK_NAME));
            if (!entities.isEmpty()) {
                mLog.d("TCU Link was found");
                Entity link = entities.get(0);
                //                if (link.isAvailable()) {
                int execOk = ResultCode.RC_OK.getCode();
                PluginCallback dtrCb = new PluginCallback();
                PluginCallback rtsCb = new PluginCallback();
                getController()
                        .setFlag(
                                link.getId(),
                                Constants.ExtraDataFlags.MODEM_CTL_DTR,
                                mModemCtrlFlagsState,
                                dtrCb);
                getController()
                        .setFlag(
                                link.getId(),
                                Constants.ExtraDataFlags.MODEM_CTL_RTS,
                                mModemCtrlFlagsState,
                                rtsCb);
                if (dtrCb.getResultCode() == execOk && rtsCb.getResultCode() == execOk) {
                    status = true;
                    toastMessage = "Successfully set DTR and RTS flags to " + mModemCtrlFlagsState;
                    mModemCtrlFlagsState = !mModemCtrlFlagsState;
                } else {
                    toastMessage = "Failed to set DTR and RTS flags to " + mModemCtrlFlagsState;
                }
                //                } else {
                //                    toastMessage = "Failed to set DTR and RTS flags. Please enable
                // PPP at first";
                //                }
            } else {
                toastMessage = "Appropriate Link Entity not found. Please enable PPP at first";
            }
        } else {
            toastMessage = "ENS manager is NULL";
        }
        Toast.makeText(getBaseContext(), toastMessage, Toast.LENGTH_LONG).show();
        checkedStatus(view, status);
    }

    public void testGetModemFlags(View view) {
        String toastMessage = "";
        boolean status = false;
        mLog.d("start testGetModemFlags");
        if (mExtNetworkManager != null) {
            List<Entity> entities =
                    mExtNetworkManager.getEntitiesByQuery(
                            new EntityQuery().isLink().eqName(TCU_LINK_NAME));
            if (!entities.isEmpty()) {
                mLog.d("TCU Link was found");
                Entity link = entities.get(0);
                //                if (link.isAvailable()) {
                int execOk = ResultCode.RC_OK.getCode();
                PluginCallback syncCb = new PluginCallback();
                getController()
                        .setFlag(
                                link.getId(),
                                Constants.ExtraDataFlags.SYNC_MODEM_FLAGS,
                                true,
                                syncCb);
                if (syncCb.getResultCode() == execOk) {
                    mLog.d("Request to SYNC flags executed successfully");
                    try {
                        // Wait just in case. onFlagChanged() is an alternative.
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    Entity target = mExtNetworkManager.getEntity(link.getId());
                    if (target != null) {
                        status = true;
                        toastMessage =
                                "Get modem flags result:\n"
                                        + "DTR: "
                                        + target.hasFlag(MODEM_DTR)
                                        + ", RTS:"
                                        + target.hasFlag(MODEM_RTS)
                                        + ",\nCAR: "
                                        + target.hasFlag(MODEM_CAR)
                                        + ", DSR: "
                                        + target.hasFlag(MODEM_DSR);
                    } else {
                        toastMessage = "ERROR: Link was dropped from EntityManager";
                    }
                } else {
                    toastMessage = "Request to SYNC modem flags FAILED";
                }
                //                } else {
                //                    toastMessage = "Failed to get modem flags. Please enable PPP
                // at first";
                //                }
            } else {
                toastMessage = "Appropriate Link Entity not found. Please enable PPP at first";
            }
        } else {
            toastMessage = "ENS manager is NULL";
        }
        Toast.makeText(getBaseContext(), toastMessage, Toast.LENGTH_LONG).show();
        checkedStatus(view, status);
    }

    public void testGetEth0Lan(View v) {
        boolean status = false;
        ConditionVariable condVar = new ConditionVariable();

        // printAvailableNetworks();
        NetworkRequest.Builder builder = new NetworkRequest.Builder();
        // set capabilities
        builder.addCapability(NET_CAPABILITY_INTERNET);
        builder.addCapability(NET_CAPABILITY_MELCOEXT);
        builder.addCapability(NET_CAPABILITY_PRIVATE);
        builder.addTransportType(TRANSPORT_ETHERNET);
        builder.addTransportType(TRANSPORT_NCM);
        NetworkRequest networkRequest = builder.build();
        NetworkCallback callback =
                new NetworkCallback() {
                    @Override
                    public void onAvailable(Network network) {
                        NetworkCapabilities netCaps =
                                mConnectivityManager.getNetworkCapabilities(network);
                        LinkProperties linkProps = mConnectivityManager.getLinkProperties(network);

                        mLog.d(
                                "testGetEth0LanVlan. onAvailable. netInfo: "
                                        + toStringOrNull(netCaps)
                                        + ", linkProps: "
                                        + toStringOrNull(linkProps));
                        condVar.open();
                    }
                };

        mConnectivityManager.requestNetwork(networkRequest, callback);

        if (!condVar.block(CONDVAR_WAIT_TIME)) {
            mLog.d("testGetEth0LanVlan get eth0 timeout");
        } else {
            status = true;
        }

        checkedStatus(v, status);
    }

    public void testCheckNetPolicyRules(View v) {
        NetworkPolicyTester tester = new NetworkPolicyTester(this, getController());

        checkedStatus(v, tester.runTests());
    }

    public void testSetAvailable(View view) {
        DefaultPlugin plugin = new DefaultPlugin();
        boolean result = false;
        int registerResult = mExtNetworkManager.registerPlugin(plugin);
        if (registerResult == ResultCode.RC_OK.getCode()) {
            mLog.d(
                    "Test Plugin was registered successfully: "
                            + ResultCode.getStringRepresentationFor(registerResult));
        } else {
            mLog.d(
                    "Failed to register test plugin: "
                            + ResultCode.getStringRepresentationFor(registerResult));
        }
        List<Entity> entities =
                mExtNetworkManager.getEntitiesByQuery(new EntityQuery().eqName(LINK_NAME));

        mLog.d("testSetAvailable. found: " + entities.size() + " links");
        Entity link = entities.iterator().hasNext() ? entities.iterator().next() : null;

        if (link != null && plugin != null) {
            boolean linkStatus = link.isAvailable();
            mLog.d("testSetAvailable. switching to: " + !linkStatus);
            plugin.setAvailableWithRequest(link, !linkStatus);
            entities = mExtNetworkManager.getEntitiesByQuery(new EntityQuery().eqName(LINK_NAME));
            if (entities.iterator().hasNext()) {
                link = entities.iterator().next();
                if (link.isAvailable() == !linkStatus) {
                    result = true;
                    mLog.d("switch success! current status: " + !linkStatus);
                }
            }
        } else {
            mLog.d("Failed to get link Entity by name: " + LINK_NAME);
        }

        checkedStatus(view, result);
    }

    public void checkPppSpecific(View view) {
        boolean result = false;

        mLog.d("checkPppSpecific.");

        List<Entity> entities =
                mExtNetworkManager.getEntitiesByQuery(new EntityQuery().eqName(TCU_LINK_NAME));
        Entity link = entities.iterator().hasNext() ? entities.iterator().next() : null;

        if (link != null) {
            String optionsFile = link.getExtraData(PPPD_OPTIONS_FILE);
            String chatScript = link.getExtraData(PPPD_CHAT_SCRIPT);
            String devicePath = link.getExtraData(PPPD_TTY_DEVICE_PATH);
            String controlDevicePath = link.getExtraData(PPPD_TTY_CONTROL_DEVICE_PATH);
            if (OPTIONS_FILE.equals(optionsFile)
                    && CHAT_SCRIPT.equals(chatScript)
                    && TTY_DEVICE_PATH.equals(devicePath)
                    && TTY_CONTROL_DEVICE_PATH.equals(controlDevicePath)) {
                result = true;
                mLog.d("checkPppSpecific. Passed");
            } else {
                mLog.d(
                        "checkPppSpecific. Failed. optionsFile: "
                                + optionsFile
                                + ", chatScript: "
                                + chatScript
                                + ", devicePath: "
                                + devicePath
                                + ", controlDevicePath: "
                                + controlDevicePath);
            }
        }

        checkedStatus(view, result);
    }

    public void checkEthChain(View view) {
        boolean result = true;
        int chainLen = 0;

        mLog.d("checkEthChain");

        List<Entity> entities = mExtNetworkManager.getEntitiesByQuery(new EntityQuery());

        for (Entity entity : entities) {
            switch (entity.getName()) {
                case ETH_LINK_NAME:
                    result = checkEthLink(entity);
                    chainLen++;
                    break;
                case ETH_PN_NAME:
                    result =
                            runCompareTest(
                                    "EthPnLowers", ETH_LINK_NAME, entity.getExtraData(LOWERS));
                    chainLen++;
                    break;
                case ETH_PN_EPMS_NAME:
                    // nothing really useful here
                    chainLen++;
                    break;
                case ETH_PATH_NAME:
                    result = checkEthPath(entity);
                    chainLen++;
                    break;
                default:
                    break;
            }
            if (!result) {
                mLog.d("checkEthChain. " + entity.getName() + " check failed. Test stopped");
                break;
            }
        }

        if (!runCompareTest("ChainLen", String.valueOf(ETH_CHAIN_LEN), String.valueOf(chainLen))) {
            result = false;
        }
        mLog.d("checkEthChain. result: " + (result ? "Ok" : "FAILED"));

        checkedStatus(view, result);
    }

    private boolean checkEthPath(Entity path) {
        String dnsServers = "192.168.44.1";
        String lowers = "eth_pathnode epms_eth_pathnode";

        int mask = 0;
        mLog.d("checkEthPath. Start");
        if (!runCompareTest("pathName", ETH_PATH_NAME, path.getName())) mask |= 1 << 0;
        if (!runCompareTest("dns servers", dnsServers, path.getExtraData(DNS_SERVERS)))
            mask |= 1 << 1;
        if (!runCompareTest("lowers", lowers, path.getExtraData(LOWERS))) mask |= 1 << 2;

        mLog.d(String.format("checkEthPath. tests result: 0x%04X", mask));
        return mask == 0;
    }

    private boolean checkEthLink(Entity link) {
        String ipPrefix = "192.168.44.10/24";
        int routesSize = 2;
        String routeIpPrefix = "192.168.44.0/24";
        String routeSrc = "192.168.44.10";
        String routeIpGateway = "0.0.0.0/0";
        String routeGateway = "192.168.44.1";
        String macAddr = "EC:FA:03:00:87:11";
        int mask = 0;

        mLog.d("checkEthLink. Start");
        if (!runCompareTest("linkName", ETH_LINK_NAME, link.getName())) mask |= 1 << 0;
        if (!runCompareTest("ip", ipPrefix, link.getExtraData(IP_PREFIX))) mask |= 1 << 1;

        List<LinuxRoute> routes = link.getExtraData(LinuxRoute.class);
        if (runCompareTest(
                "routes size", String.valueOf(routesSize), String.valueOf(routes.size()))) {
            LinuxRoute route = routes.get(0);
            if (!runCompareTest("route ip", routeIpPrefix, route.getIpPrefix())) mask |= 1 << 3;
            if (!runCompareTest("route src", routeSrc, route.getSrc())) mask |= 1 << 4;

            route = routes.get(1);
            if (!runCompareTest("route ip", routeIpGateway, route.getIpPrefix())) mask |= 1 << 5;
            if (!runCompareTest("route gateway", routeGateway, route.getGateway())) mask |= 1 << 6;
        } else {
            mask |= 1 << 2;
        }

        if (!runCompareTest("macAddr", macAddr, link.getExtraData(MAC_ADDRESS))) mask |= 1 << 7;

        mLog.d(String.format("checkEthLink. tests result: 0x%04X", mask));

        return mask == 0;
    }

    private boolean runCompareTest(String name, @NonNull String base, String actual) {
        boolean result = false;
        if (base.equals(actual)) {
            printCompareTestResultOk(name);
            result = true;
        } else {
            printCompareTestResultFail(name, base, actual);
        }
        return result;
    }

    private void printCompareTestResultOk(String name) {
        printCompareTestResult(true, name, null, null);
    }

    private void printCompareTestResultFail(String name, String base, String actual) {
        printCompareTestResult(false, name, base, actual);
    }

    private void printCompareTestResult(boolean status, String name, String base, String actual) {
        String str = "Test: " + name;
        if (status) {
            str += " OK";
        } else {
            str += " FAIL. base: " + base + ", actual: " + actual;
        }
        mLog.d(str);
    }

    private int testSetAvailableWithoutRequest() {
        int result = 0;

        DefaultPlugin plugin = initDefaultPlugin();
        List<Entity> entities =
                mExtNetworkManager.getEntitiesByQuery(new EntityQuery().eqName(VLAN1_LINK_NAME));
        Entity link = entities.iterator().hasNext() ? entities.iterator().next() : null;

        if (link != null && plugin != null) {
            boolean linkStatus = link.isAvailable();
            mLog.d("testSetAvailableWithoutRequest. Switching  to " + !linkStatus);
            int setAvailableCounter = plugin.getSetAvailableCounter();
            int resultCode = plugin.setAvailableWithoutRequest(link, !linkStatus);

            if (resultCode == ResultCode.RC_OK.getCode()) {
                entities =
                        mExtNetworkManager.getEntitiesByQuery(
                                new EntityQuery().eqName(VLAN1_LINK_NAME));

                if (entities.iterator().hasNext()) {
                    link = entities.iterator().next();
                    if (link.isAvailable() == !linkStatus
                            && setAvailableCounter == plugin.getSetAvailableCounter()) {
                        result = 1;
                        mLog.d("testSetAvailableWithoutRequest: >>>>> success");
                    } else {
                        mLog.d("testSetAvailableWithoutRequest: >>>>> fail");
                    }
                }
            }
        } else {
            mLog.d("testSetAvailableWithoutRequest: Plugin or entity is null");
        }

        removeEntitiesByLinkName(VLAN1_LINK_NAME);

        return result;
    }

    private int testSetAvailableWithRequest() {
        int result = 0;

        DefaultPlugin plugin = initDefaultPlugin();
        List<Entity> entities =
                mExtNetworkManager.getEntitiesByQuery(new EntityQuery().eqName(VLAN1_LINK_NAME));
        Entity link = entities.iterator().hasNext() ? entities.iterator().next() : null;

        if (link != null && plugin != null) {
            boolean linkStatus = link.isAvailable();
            mLog.d("testSetAvailableWithRequest: Switching  to " + !linkStatus);
            int setAvailableCounter = plugin.getSetAvailableCounter();
            plugin.setAvailableWithRequest(link, !linkStatus);

            entities =
                    mExtNetworkManager.getEntitiesByQuery(
                            new EntityQuery().eqName(VLAN1_LINK_NAME));

            if (entities.iterator().hasNext()) {
                link = entities.iterator().next();
                if (link.isAvailable() == !linkStatus
                        && ++setAvailableCounter == plugin.getSetAvailableCounter()) {
                    result = 1;
                    mLog.d("testSetAvailableWithRequest: >>>>> success!");
                } else {
                    mLog.d(
                            "testSetAvailableWithRequest: >>>>> fail!. isAvailable: "
                                    + link.isAvailable()
                                    + ", linkStatus: "
                                    + linkStatus
                                    + ", counterLoca;: "
                                    + setAvailableCounter
                                    + ", counter: "
                                    + plugin.getSetAvailableCounter());
                }
            }
        } else {
            mLog.d("testSetAvailableWithRequest:  Plugin or entity is null");
        }

        removeEntitiesByLinkName(VLAN1_LINK_NAME);

        return result;
    }

    private int testSetFlagWithoutRequest() {
        int result = 0;

        DefaultPlugin plugin = initDefaultPlugin();
        List<Entity> entities =
                mExtNetworkManager.getEntitiesByQuery(new EntityQuery().eqName(VLAN1_LINK_NAME));
        Entity link = entities.iterator().hasNext() ? entities.iterator().next() : null;

        if (link != null && plugin != null) {
            boolean flagStatus = link.hasFlag(TEST_FLAG_NAME);
            mLog.d("testSetFlagWithoutRequest: Set flag " + TEST_FLAG_NAME);
            int setFlagCounter = plugin.getSetFlagCounter();
            int resultCode = plugin.setFlagWithoutRequest(link, TEST_FLAG_NAME, true);

            if (resultCode == ResultCode.RC_OK.getCode()) {
                entities =
                        mExtNetworkManager.getEntitiesByQuery(
                                new EntityQuery().eqName(VLAN1_LINK_NAME));

                for (Entity e : entities) {
                    if (e.hasFlag(TEST_FLAG_NAME) == !flagStatus
                            && setFlagCounter == plugin.getSetFlagCounter()) {
                        result = 1;
                        mLog.d("testSetFlagWithoutRequest: >>>>> success");
                    } else {
                        mLog.d("testSetFlagWithoutRequest: >>>>> fail");
                    }
                }
            }
        } else {
            mLog.d("testSetFlagWithoutRequest: Plugin or entity is null");
        }

        removeEntitiesByLinkName(VLAN1_LINK_NAME);

        return result;
    }

    private int testSetFlagWithRequest() {
        int result = 0;

        DefaultPlugin plugin = initDefaultPlugin();
        List<Entity> entities =
                mExtNetworkManager.getEntitiesByQuery(new EntityQuery().eqName(VLAN1_LINK_NAME));
        Entity link = entities.iterator().hasNext() ? entities.iterator().next() : null;

        if (link != null && plugin != null) {
            boolean flagStatus = link.hasFlag(TEST_FLAG_NAME);
            mLog.d("testSetFlagWithRequest: Set flag " + TEST_FLAG_NAME);
            int setFlagCounter = plugin.getSetFlagCounter();
            plugin.setFlagWithRequest(link, TEST_FLAG_NAME, true);

            entities =
                    mExtNetworkManager.getEntitiesByQuery(
                            new EntityQuery().eqName(VLAN1_LINK_NAME));

            for (Entity e : entities) {
                if (e.hasFlag(TEST_FLAG_NAME) == !flagStatus
                        && ++setFlagCounter == plugin.getSetFlagCounter()) {
                    result = 1;
                    mLog.d("testSetFlagWithRequest: >>>>> success");
                } else {
                    mLog.d("testSetFlagWithRequest: >>>>> fail");
                }
            }

        } else {
            mLog.d("testSetFlagWithRequest: Plugin or entity is null");
        }

        removeEntitiesByLinkName(VLAN1_LINK_NAME);

        return result;
    }

    private int testSetExtraDataWithoutRequest() {
        int result = 0;

        DefaultPlugin plugin = initDefaultPlugin();
        List<Entity> entities =
                mExtNetworkManager.getEntitiesByQuery(new EntityQuery().eqName(VLAN1_LINK_NAME));
        Entity link = entities.iterator().hasNext() ? entities.iterator().next() : null;

        if (link != null && plugin != null) {
            mLog.d(
                    "testSetExtraDataWithoutRequest: Set ExtraData: "
                            + TEST_EXTRA_DATA_NAME
                            + ", "
                            + TEST_EXTRA_DATA_VALUE);
            int setExtraDataCounter = plugin.getSetExtraDataCounter();
            int resultCode =
                    plugin.setExtraDataWithoutRequest(
                            link, TEST_EXTRA_DATA_NAME, TEST_EXTRA_DATA_VALUE);

            if (resultCode == ResultCode.RC_OK.getCode()) {
                entities =
                        mExtNetworkManager.getEntitiesByQuery(
                                new EntityQuery().eqName(VLAN1_LINK_NAME));

                for (Entity e : entities) {
                    String fieldValue =
                            e.getExtraData(TEST_EXTRA_DATA_NAME) == null
                                    ? "null"
                                    : e.getExtraData(TEST_EXTRA_DATA_NAME);

                    if (TEST_EXTRA_DATA_VALUE.equals(fieldValue)
                            && setExtraDataCounter == plugin.getSetExtraDataCounter()) {
                        result = 1;
                        mLog.d("testSetExtraDataWithoutRequest: >>>>> success");
                    } else {
                        mLog.d("testSetExtraDataWithoutRequest: >>>>> failed");
                    }
                }
            }
        } else {
            mLog.d("testSetExtraDataWithoutRequest: Plugin or entity is null");
        }

        removeEntitiesByLinkName(VLAN1_LINK_NAME);

        return result;
    }

    private int testSetExtraDataWithRequest() {
        int result = 0;

        DefaultPlugin plugin = initDefaultPlugin();
        List<Entity> entities =
                mExtNetworkManager.getEntitiesByQuery(new EntityQuery().eqName(VLAN1_LINK_NAME));

        Entity link = entities.iterator().hasNext() ? entities.iterator().next() : null;

        if (link != null && plugin != null) {
            mLog.d(
                    "testSetExtraDataWithRequest: Set ExtraData: "
                            + TEST_EXTRA_DATA_NAME
                            + ", "
                            + TEST_EXTRA_DATA_VALUE);
            int setExtraDataCounter = plugin.getSetExtraDataCounter();
            plugin.setExtraDataWithRequest(link, TEST_EXTRA_DATA_NAME, TEST_EXTRA_DATA_VALUE);

            entities =
                    mExtNetworkManager.getEntitiesByQuery(
                            new EntityQuery().eqName(VLAN1_LINK_NAME));

            for (Entity e : entities) {
                String fieldValue =
                        e.getExtraData(TEST_EXTRA_DATA_NAME) == null
                                ? "null"
                                : e.getExtraData(TEST_EXTRA_DATA_NAME);
                if (TEST_EXTRA_DATA_VALUE.equals(fieldValue)
                        && ++setExtraDataCounter == plugin.getSetExtraDataCounter()) {
                    result = 1;
                    mLog.d("testSetExtraDataWithRequest: >>>>> success");
                } else {
                    mLog.d("testSetExtraDataWithRequest: >>>>> fail");
                }
            }
        } else {
            mLog.d("testSetExtraDataWithRequest: Plugin or entity is null");
        }

        removeEntitiesByLinkName(VLAN1_LINK_NAME);

        return result;
    }

    private void printAvailableNetworks() {
        mLog.d("printAvailableNetworks. ");
        if (mConnectivityManager == null) {
            mConnectivityManager = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        }
        List<Network> networks = getNetworks();
        if (networks != null) {
            mLog.d("printAvailableNetworks. networks arr size: " + networks.size());
        }
        for (Network net : networks) {
            NetworkCapabilities netCaps = mConnectivityManager.getNetworkCapabilities(net);
            LinkProperties linkProps = mConnectivityManager.getLinkProperties(net);
            mLog.d(
                    "printAvailableNetworks. netInfo: "
                            + toStringOrNull(netCaps)
                            + ", linkProps: "
                            + toStringOrNull(linkProps));
        }
    }

    private void removeEntitiesByLinkName(String linkName) {
        List<Entity> entities =
                mExtNetworkManager.getEntitiesByQuery(new EntityQuery().eqName(linkName));
        mLog.d("got " + entities.size() + " entities from query");

        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        ExtNetworkControllerManager conMan = ExtNetworkControllerManager.getInstance();
        for (Entity e : entities) {
            conMan.removeEntity(
                    e.getId(),
                    new IResultCallback.Stub() {
                        @Override
                        public void onFinish(int i, String s) {
                            mLog.d(
                                    "remove entity: "
                                            + e.toString()
                                            + " "
                                            + ResultCode.getStringRepresentationFor(i));
                        }
                    });
        }
    }

    private DefaultPlugin initDefaultPlugin() {
        DefaultPlugin plugin = new DefaultPlugin();
        int registerResult = mExtNetworkManager.registerPlugin(plugin);

        if (registerResult == ResultCode.RC_OK.getCode()) {
            mLog.d(
                    "Test Plugin was registered successfully: "
                            + ResultCode.getStringRepresentationFor(registerResult));
            plugin.prepareTestConfig();
        } else {
            mLog.d(
                    "Failed to register test plugin: "
                            + ResultCode.getStringRepresentationFor(registerResult));
            plugin = null;
        }

        return plugin;
    }

    @SuppressLint("StaticFieldLeak")
    private void getLogcat() {
        mLog.d("getLogcat");
        String[] command = new String[] {"logcat"};
        new AsyncTask<Void, String, Void>() {

            @Override
            protected Void doInBackground(Void... params) {
                try {
                    Process process = Runtime.getRuntime().exec(command);
                    BufferedReader reader =
                            new BufferedReader(new InputStreamReader(process.getInputStream()));
                    String line = "";
                    while ((line = reader.readLine()) != null) {
                        publishProgress(line);
                    }
                } catch (IOException e) {
                }
                return null;
            }

            @Override
            protected void onProgressUpdate(String... values) {
                mLogs.add(values[0]);
                if (mFilter.length > 0) {
                    if (checkFilter(values[0].toLowerCase())) {
                        mFilterLogs.add(values[0]);
                        mLogcatAdapter.updateList(mFilterLogs);
                        mRvLogcat.scrollToPosition(mFilterLogs.size() - 1);
                    }
                } else {
                    mFilterLogs.add(values[0]);
                    mLogcatAdapter.updateList(mFilterLogs);
                    mRvLogcat.scrollToPosition(mFilterLogs.size() - 1);
                }
            }
        }.execute();
    }

    private List<NetworkInfo> getNetworksInfo(List<Network> networks) {
        return networks.stream()
                .map(net -> mConnectivityManager.getNetworkInfo(net))
                .collect(Collectors.toList());
    }

    private void updateNetworksInfo() {
        mNetworkAdapter.updateList(getNetworksInfo(getNetworks()));
    }

    private void getNetworkInterfaces() {
        try {
            mNetworkInterfaces = Collections.list(NetworkInterface.getNetworkInterfaces());
        } catch (SocketException e) {
            e.printStackTrace();
            mNetworkInterfaces = Collections.emptyList();
        }
        mNetworkInterfaceAdapter.updateList(mNetworkInterfaces);
    }

    private List<String> execute(String command) throws IOException {
        final String[] argList = command.split(" ");
        mLog.d("Executing " + Arrays.toString(argList));
        Process process = Runtime.getRuntime().exec(argList);
        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        List<String> lines = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
            lines.add(line);
        }
        return lines;
    }

    private Pair<String, String> retrieveIfnameAndLookup(String ipRuleEntry) {
        mLog.d("Rule: " + ipRuleEntry);

        Pattern pattern = Pattern.compile("[\\s\\S]+oif ([\\d\\w.]+)[\\s\\S]* lookup ([\\d\\w]+)");
        Matcher matcher = pattern.matcher(ipRuleEntry);

        Pair<String, String> result = new Pair<>("", "");
        if (matcher.find()) {
            try {
                mLog.d(matcher.group(1) + " " + matcher.group(2));
                result = new Pair<>(matcher.group(1), matcher.group(2));
            } catch (Exception e) {
                mLog.d(e.getMessage());
            }
        }
        return result;
    }

    private void getIpRoute() {
        final String getIpRules = "ip rule";
        final String getIpRouteTable = "ip route show table ";
        try {
            List<String> rules = execute(getIpRules);
            List<Pair<String, String>> ifLookupList =
                    rules.stream()
                            .filter(s -> s.contains("oif"))
                            .map(this::retrieveIfnameAndLookup)
                            .distinct()
                            .collect(Collectors.toList());
            List<String> output = new ArrayList<>();
            for (Pair<String, String> ifl : ifLookupList) {
                output.add("<b>----- " + ifl.first + "/" + ifl.second + "</b>");
                List<String> routes = execute(getIpRouteTable + ifl.second);
                output.addAll(routes);
            }
            output.add("<b>----- local</b>");
            output.addAll(execute(getIpRouteTable + "local"));
            mRouteAdapter.updateList(output);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void getServiceNetwork() {
        mNdiAdapter.updateList(mExtNetworkManager.getAllNetworksDeviceInformation());
    }

    private void updateFilter() {
        Utils.hideKeyboard(MainActivity.this);
        String filter = mEditFilter.getText().toString();
        if (!TextUtils.isEmpty(filter)) {
            String type[] = filter.toLowerCase().split("/");
            mFilter = type[0].split(",");
            if (type.length > 1) {
                mIgnoreFilter = type[1].split(",");
            } else {
                mIgnoreFilter = new String[] {};
            }
        } else {
            mFilter = new String[] {};
            mIgnoreFilter = new String[] {};
        }
        mFilterLogs.clear();
        if (mFilter.length > 0) {
            for (String l : mLogs) {
                for (String fil : mFilter) {
                    if (l.toLowerCase().contains(fil)) {
                        boolean status = true;
                        for (String b : mIgnoreFilter) {
                            if (l.toLowerCase().contains(b)) {
                                status = false;
                            }
                        }
                        if (status) {
                            mFilterLogs.add(l);
                        }
                    }
                }
            }
            mLogcatAdapter.updateList(mFilterLogs);
            mRvLogcat.scrollToPosition(mFilterLogs.size() - 1);
        } else {
            mFilterLogs.clear();
            mFilterLogs.addAll(mLogs);
            mLogcatAdapter.updateList(mFilterLogs);
            mRvLogcat.scrollToPosition(mFilterLogs.size() - 1);
        }
    }

    private boolean checkFilter(String text) {
        boolean result = false;
        for (String fil : mFilter) {
            if (text.contains(fil)) {
                result = true;
                break;
            }
        }
        if (mIgnoreFilter.length > 0) {
            for (String i : mIgnoreFilter) {
                if (text.contains(i)) {
                    result = false;
                    break;
                }
            }
        }
        return result;
    }

    private void lockPackage(boolean status, String ifName) {
        //        ExtNetworkControllerManager extNetworkControllerManager = null;
        //        if (mExtNetworkManager != null && mExtNetworkManager.asBinder() != null) {
        //            DefaultPlugin defaultPlugin = new DefaultPlugin();
        //            int result = mExtNetworkManager.registerPlugin(defaultPlugin);
        //            if (result == ResultCode.RC_OK.getCode()) {
        //                extNetworkControllerManager = defaultPlugin.mController;
        //            }
        //        }
        //        if (extNetworkControllerManager != null) {
        //            int result = 1;
        //            if (status) {
        //                result = extNetworkControllerManager.setPackageNameBlock(
        //                        getApplicationContext().getPackageName(), ifName);
        //                mLog.d("setPackageNameBlock result " + result);
        //            } else {
        //                result = extNetworkControllerManager.unsetPackageNameBlock(
        //                        getApplicationContext().getPackageName(), ifName);
        //                mLog.d("unsetPackageNameBlock result " + result);
        //            }
        //            Toast.makeText(this, "Internet connect: " + Utils.
        //                    isNetworkAvailable(MainActivity.this) + " result: " +
        //                    ResultCode.getStringRepresentationFor(result),
        // Toast.LENGTH_LONG).show();
        //            connectionChange();
        //        }
    }

    private void showDialogInterface(boolean status) {
        if (!mNetworkInterfaces.isEmpty()) {
            AlertDialog.Builder builderSingle = new AlertDialog.Builder(this);
            builderSingle.setTitle("Select Interface");

            final ArrayAdapter<String> arrayAdapter =
                    new ArrayAdapter<>(this, android.R.layout.select_dialog_item);
            for (NetworkInterface ni : mNetworkInterfaces) {
                arrayAdapter.add(ni.getName());
            }

            builderSingle.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

            builderSingle.setAdapter(
                    arrayAdapter,
                    (dialog, which) -> {
                        lockPackage(status, arrayAdapter.getItem(which));
                        dialog.dismiss();
                    });
            builderSingle.show();
        }
    }

    private void checkedStatus(View view, boolean status) {
        if (status) {
            ((Button) view)
                    .setCompoundDrawablesWithIntrinsicBounds(mDrawableChecked, null, null, null);
            ((TextView) findViewById(R.id.text_result)).setText("good");
        } else {
            ((Button) view)
                    .setCompoundDrawablesWithIntrinsicBounds(mDrawableFailed, null, null, null);
            ((TextView) findViewById(R.id.text_result)).setText("failed");
        }
    }

    private List<IReader> readNetworks(int xmlId) {
        IReader pluginConf = new Reader(this, xmlId);
        List<IReader> networks = pluginConf.getChildElements("Network");
        mLog.d("readNetworks size:" + networks.size());
        return networks;
    }

    private void getMonitor() {
        mMonitorAdapter.updateList(mMonitorList);
    }

    private void initMonitor() {
        if (mExtNetworkManager != null && mExtNetworkManager.asBinder() != null) {
            ILinkEventListener iLinkEventListener =
                    new ILinkEventListener.Stub() {
                        @Override
                        public void onAddMonitoringTarget(ParcelUuid parcelUuid) {
                            if (parcelUuid != null) {
                                Entity entity = mExtNetworkManager.getEntity(parcelUuid);
                                if (entity != null) {
                                    String ifName = entity.getExtraData(Constants.ExtraData.IFNAME);
                                    if (!TextUtils.isEmpty(ifName)) {
                                        mMonitorList.add("<b>onAddMonitoringTarget: </b>" + ifName);
                                    }
                                }
                            }
                            runOnUiThread(
                                    () -> {
                                        getMonitor();
                                    });
                        }

                        @Override
                        public void onAddUnknownInterface(String s) {
                            mMonitorList.add("<b>onAddUnknownInterface: </b>" + s);
                            runOnUiThread(
                                    () -> {
                                        getMonitor();
                                    });
                        }

                        @Override
                        public void onChangeLinkStateUnknownInterface(String s, boolean b)
                                throws RemoteException {
                            mMonitorList.add(
                                    "<b>onChangeLinkStateUnknownInterface: </b>"
                                            + s
                                            + "state: "
                                            + b);
                            runOnUiThread(
                                    () -> {
                                        getMonitor();
                                    });
                        }

                        @Override
                        public void onIpAddrAttachUnknownInterface(
                                String s, LinkAddress linkAddress) throws RemoteException {
                            mMonitorList.add(
                                    "<b>onIpAddrAttachUnknownInterface: </b>"
                                            + s
                                            + "addr: "
                                            + linkAddress.toString());
                            runOnUiThread(
                                    () -> {
                                        getMonitor();
                                    });
                        }

                        @Override
                        public void onIpAddrDetachUnknownInterface(
                                String s, LinkAddress linkAddress) throws RemoteException {
                            mMonitorList.add(
                                    "<b>onIpAddrDetachUnknownInterface: </b>"
                                            + s
                                            + "addr: "
                                            + linkAddress.toString());
                            runOnUiThread(
                                    () -> {
                                        getMonitor();
                                    });
                        }

                        @Override
                        public void onChangeLinkState(ParcelUuid parcelUuid, boolean b) {
                            if (parcelUuid != null) {
                                Entity entity = mExtNetworkManager.getEntity(parcelUuid);
                                if (entity != null) {
                                    String ifName = entity.getExtraData(Constants.ExtraData.IFNAME);
                                    if (!TextUtils.isEmpty(ifName)) {
                                        mMonitorList.add(
                                                "<b>onChangeLinkState: </b>"
                                                        + ifName
                                                        + " status: "
                                                        + b);
                                    }
                                }
                            }
                            runOnUiThread(
                                    () -> {
                                        getMonitor();
                                    });
                        }

                        @Override
                        public void onIpAddrAttach(ParcelUuid parcelUuid, LinkAddress linkAddress) {
                            if (parcelUuid != null && linkAddress != null) {
                                Entity entity = mExtNetworkManager.getEntity(parcelUuid);
                                if (entity != null) {
                                    String ifName = entity.getExtraData(Constants.ExtraData.IFNAME);
                                    if (!TextUtils.isEmpty(ifName)
                                            && linkAddress.getAddress() != null) {
                                        mMonitorList.add(
                                                "<b>onIpAddrAttach: </b>"
                                                        + ifName
                                                        + " ip: "
                                                        + linkAddress
                                                                .getAddress()
                                                                .getHostAddress());
                                    }
                                }
                            }
                            runOnUiThread(
                                    () -> {
                                        getMonitor();
                                    });
                        }

                        @Override
                        public void onIpAddrDetach(ParcelUuid parcelUuid, LinkAddress linkAddress) {
                            if (parcelUuid != null && linkAddress != null) {
                                Entity entity = mExtNetworkManager.getEntity(parcelUuid);
                                if (entity != null) {
                                    String ifName = entity.getExtraData(Constants.ExtraData.IFNAME);
                                    if (!TextUtils.isEmpty(ifName)
                                            && linkAddress.getAddress() != null) {
                                        mMonitorList.add(
                                                "<b>onIpAddrDetach: </b>"
                                                        + ifName
                                                        + " ip: "
                                                        + linkAddress
                                                                .getAddress()
                                                                .getHostAddress());
                                    }
                                }
                            }
                            runOnUiThread(
                                    () -> {
                                        getMonitor();
                                    });
                        }

                        @Override
                        public void onRemoveLinkMonitoringTarget(ParcelUuid parcelUuid) {
                            if (parcelUuid != null) {
                                Entity entity = mExtNetworkManager.getEntity(parcelUuid);
                                if (entity != null) {
                                    String ifName = entity.getExtraData(Constants.ExtraData.IFNAME);
                                    if (!TextUtils.isEmpty(ifName)) {
                                        mMonitorList.add(
                                                "<b>onRemoveLinkMonitoringTarget: </b>" + ifName);
                                    }
                                }
                            }
                            getMonitor();
                        }

                        @Override
                        public void onRemoveUnknownInterface(String s) {
                            mMonitorList.add("<b>onRemoveUnknownInterface: </b>" + s);
                            runOnUiThread(
                                    () -> {
                                        getMonitor();
                                    });
                        }
                    };
            mExtNetworkManager.registerLinkEventListener(iLinkEventListener, new EntityQuery());
        }
    }

    private boolean isStringInt(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    public void tcpConnect(View view) {
        //        if (radioClient.isChecked()) {
        tcpClientConnect();
        //        }
        //        if (radioServer.isChecked()) {
        //            tcpServerConnect();
        //        }
    }

    public void tcpClientConnect() {
        Utils.hideKeyboard(this);
        mITCPConnect = new TCPClient(this);
        String ip = mEditIp.getText().toString().trim();
        String port = mEditPort.getText().toString().trim();
        if (!TextUtils.isEmpty(ip) && !TextUtils.isEmpty(port) && isStringInt(port)) {
            Utils.saveData(this, "ip", ip);
            Utils.saveData(this, "port", port);
            mITCPConnect.connect(ip, Integer.parseInt(port));
        }
    }

    public void tcpServerConnect() {
        Utils.hideKeyboard(this);
        mITCPConnect = new TCPServer(this);
        String port = ((EditText) findViewById(R.id.edit_port)).getText().toString().trim();
        if (!TextUtils.isEmpty(port)) {
            if (isStringInt(port)) {
                Utils.saveData(this, "port", port);
                mITCPConnect.connect(null, Integer.parseInt(port));
            }
        }
    }

    private void updateStatusTcp() {
        if (mTcpStatus) {
            ((TextView) findViewById(R.id.text_status_connect)).setText("Connected");
            ((TextView) findViewById(R.id.text_status_connect)).setTextColor(Color.GREEN);
        } else {
            ((TextView) findViewById(R.id.text_status_connect)).setText("Disconnected");
            ((TextView) findViewById(R.id.text_status_connect)).setTextColor(Color.RED);
        }
    }

    public void tcpDisconnect(View view) {
        mITCPConnect.stopTCP();
        mTcpStatus = false;
        updateStatusTcp();
    }

    public void tcpSend(View view) {
        if (mTcpStatus) {
            String mess = ((EditText) findViewById(R.id.edit_message)).getText().toString();
            if (!TextUtils.isEmpty(mess)) {
                mITCPConnect.sendMessage(mess);
                ((EditText) findViewById(R.id.edit_message)).setText("");
            } else {
                Toast.makeText(this, "Message is empty!", Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, "TCP not connected!", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void messageReceived(String message) {
        mTcpList.add(message);
        mTcpAdapter.updateList(mTcpList);
        mRvTcp.scrollToPosition(mTcpList.size() - 1);
    }

    @Override
    public void changeTcpConnect(boolean status) {
        mTcpStatus = status;
        updateStatusTcp();
    }

    private boolean testCheckSysfsRealPathWasSet(String linkName) {

        mLog.d("testCheckSysfsRealPathWasSet for link: " + linkName);
        boolean result = false;
        List<Entity> entityList =
                mExtNetworkManager.getEntitiesByQuery(new EntityQuery().isLink().eqName(linkName));
        if (!entityList.isEmpty()) {
            Entity link = entityList.get(0);
            String sysfsRealDevice = link.getExtraData(SYSFS_REAL_DEVICE);
            if (sysfsRealDevice != null) {
                result = true;
                mLog.d("testCheckSysfsRealPathWasSet. path was set: " + sysfsRealDevice);
            } else {
                mLog.d("testCheckSysfsRealPathWasSet. path is null ");
            }
        }

        return result;
    }

    public void testConnectToEns(View view) {
        ServiceConnection connection =
                new ServiceConnection() {
                    @Override
                    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                        Toast.makeText(
                                        MainActivity.this,
                                        "ERROR: bindService() ALLOWED! Binder=" + iBinder,
                                        Toast.LENGTH_LONG)
                                .show();
                        unbindService(this);
                    }

                    @Override
                    public void onServiceDisconnected(ComponentName componentName) {
                        unbindService(this);
                    }

                    @Override
                    public void onNullBinding(ComponentName name) {
                        Toast.makeText(
                                        MainActivity.this,
                                        "bindService() REJECTED! Class: "
                                                + name.getShortClassName(),
                                        Toast.LENGTH_LONG)
                                .show();
                        unbindService(this);
                    }
                };
        Intent ensConnectIntent = new Intent();
        ensConnectIntent.setClassName(Const.EXTNETWORK_PACKAGE, Const.EXTNETWORK_SERVICE);
        boolean result = bindService(ensConnectIntent, connection, Context.BIND_AUTO_CREATE);
        if (!result) {
            Toast.makeText(
                            this,
                            "bindService() failed: Can not find ENS by name!",
                            Toast.LENGTH_LONG)
                    .show();
        }
    }

    public void testAddPpp(View view) {
        switchPppStatus(true);
    }

    public void testRemovePpp(View view) {
        switchPppStatus(false);
    }

    private void switchPppStatus(boolean isAdd) {
        List<NetworkDeviceInformation> netDevInfos =
                mExtNetworkManager.getAllNetworksDeviceInformation();
        String pppIfname = "ppp0";
        boolean isPppAlreadyUp =
                netDevInfos.stream().anyMatch(n -> pppIfname.equals(n.getIfname()));
        if (isPppAlreadyUp != isAdd) {
            DefaultPlugin plugin = new DefaultPlugin();
            mExtNetworkManager.registerPlugin(plugin);
            if (plugin.getController() != null) {
                String toastText = "";
                if (isAdd) {
                    int pppPid = plugin.testAddPpp();
                    if (pppPid != 0) {
                        mPppPid = pppPid;
                        toastText = "addPpp() SUCCESS: PID=" + pppPid;
                    } else {
                        toastText = "addPpp() FAILED!";
                    }
                } else {
                    if (plugin.testRemovePpp(mPppPid)) {
                        toastText = "removePpp() SUCCESS!";
                    } else {
                        toastText = "removePpp() FAILED!";
                    }
                }
                Toast.makeText(this, toastText, Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(
                            this,
                            isAdd
                                    ? "ppp0 interface already present!"
                                    : "ppp0 interface not present!",
                            Toast.LENGTH_LONG)
                    .show();
        }
    }

    public void testManageRoutes(View view) {
        DefaultPlugin plugin = new DefaultPlugin();
        mExtNetworkManager.registerPlugin(plugin);
        ExtNetworkControllerManager controller = plugin.getController();
        if (controller != null) {
            if (mRouteAdded) {
                controller.removeRoute(
                        mLinuxRoute,
                        new IResultCallback.Stub() {
                            @Override
                            public void onFinish(int i, String s) {
                                processRouteCommandResult(i, mLinuxRoute, false);
                            }
                        });
            } else {
                controller.addRoute(
                        mLinuxRoute,
                        new IResultCallback.Stub() {
                            @Override
                            public void onFinish(int i, String s) {
                                processRouteCommandResult(i, mLinuxRoute, true);
                            }
                        });
            }
        }
    }

    private void processRouteCommandResult(int resultCode, LinuxRoute route, boolean isAdd) {
        String text =
                (resultCode == ResultCode.RC_OK.getCode() ? "Successfully " : "Failed to ")
                        + (isAdd ? "add " : "remove ")
                        + "Route ["
                        + route.toCommand(isAdd)
                        + "] with "
                        + ResultCode.getStringRepresentationFor(resultCode);
        runOnUiThread(() -> Toast.makeText(MainActivity.this, text, Toast.LENGTH_SHORT).show());
        if (resultCode == ResultCode.RC_OK.getCode()) {
            mRouteAdded = isAdd;
        }
    }
}
