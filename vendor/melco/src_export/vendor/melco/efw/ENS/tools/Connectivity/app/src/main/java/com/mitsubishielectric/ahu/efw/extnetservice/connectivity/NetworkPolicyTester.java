package com.mitsubishielectric.ahu.efw.extnetservice.connectivity;

import static android.content.Context.CONNECTIVITY_SERVICE;
import static android.net.NetworkCapabilities.NET_CAPABILITY_MELCOEXT;
import static android.net.NetworkCapabilities.NET_CAPABILITY_PRIVATE;
import static android.net.NetworkPolicyType.AID;
import static android.net.NetworkPolicyType.PACKAGE_BELONGS;
import static android.net.NetworkPolicyType.PACKAGE_MATCHES;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.createNetworkCapabilities;

import android.content.Context;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.NetworkPolicyRule;
import android.os.ConditionVariable;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class NetworkPolicyTester {
    private static final int CALLBACK_TIMEOUT = 1000;
    private static final String TAG = Utils.getTag("NetworkPolicyTester");
    private static final Logger mLog = new Logger(TAG);
    private static final boolean DBG = true;
    private final ConnectivityManager mConnectivityManager;
    private final List<NetworkPolicyTestData> mTests = new ArrayList<>();
    private final Context mContext;
    private final ExtNetworkControllerManager mExtNetworkControllerManager;
    private final int mAid;

    public NetworkPolicyTester(Context context, ExtNetworkControllerManager manager) {
        mLog.d("NetworkPolicyTester. Constructor (print for timestamp)");
        mContext = context;
        mExtNetworkControllerManager = manager;
        mAid = getPackageAid();
        mConnectivityManager =
                (ConnectivityManager) mContext.getSystemService(CONNECTIVITY_SERVICE);
        initTests();
    }

    public boolean runTests() {
        int testsPassed = 0;
        int counter = 1;

        // default policy test. not used in passed tests calculation due to unknown default settings
        // for this test
        runTest(new NetworkPolicyTestData(null, true, "default policy test", null));

        for (NetworkPolicyTestData test : mTests) {
            mLog.d("NetworkPolicyTester: test " + counter++);
            if (runTest(test)) {
                testsPassed++;
            }
        }

        mLog.d("Tests passed: " + testsPassed + ", tests failed: " + (mTests.size() - testsPassed));

        return testsPassed == mTests.size();
    }

    private void initTests() {
        List<NetworkPolicyRule> ruleList = new ArrayList<>(Collections.emptyList());
        ruleList.add(new NetworkPolicyRule(AID, String.valueOf(mAid), true));
        // temporary solution. new netCap requires android R for some reason
        NetworkCapabilities caps = createNetworkCapabilities(null, null);
        caps.addCapability(NET_CAPABILITY_MELCOEXT);
        caps.addCapability(NET_CAPABILITY_PRIVATE);
        mTests.add(new NetworkPolicyTestData(ruleList, false, "Aid blocked test", caps));

        ruleList = new ArrayList<>(Collections.emptyList());
        ruleList.add(new NetworkPolicyRule(AID, String.valueOf(mAid), false));
        mTests.add(new NetworkPolicyTestData(ruleList, true, "Aid not blocked test", caps));

        ruleList = new ArrayList<>(Collections.emptyList());
        ruleList.add(new NetworkPolicyRule(PACKAGE_MATCHES, ".*extnetservice.connect.*", true));
        mTests.add(new NetworkPolicyTestData(ruleList, false, "MATCHES blocked test", caps));

        ruleList = new ArrayList<>(Collections.emptyList());
        ruleList.add(new NetworkPolicyRule(PACKAGE_MATCHES, ".*extnetservice.connect.*", false));
        mTests.add(new NetworkPolicyTestData(ruleList, true, "MATCHES not blocked test", caps));

        ruleList = new ArrayList<>(Collections.emptyList());
        ruleList.add(
                new NetworkPolicyRule(
                        PACKAGE_BELONGS,
                        "com.mitsubishielectric.ahu.efw.extnetservice.connectivity",
                        true));
        mTests.add(new NetworkPolicyTestData(ruleList, false, "BELONGS blocked test", caps));

        ruleList = new ArrayList<>(Collections.emptyList());
        ruleList.add(
                new NetworkPolicyRule(
                        PACKAGE_BELONGS,
                        "com.mitsubishielectric.ahu.efw.extnetservice.connectivity",
                        false));
        mTests.add(new NetworkPolicyTestData(ruleList, true, "BELONGS not blocked test", caps));
    }

    private int getPackageAid() {
        PackageManager pm = mContext.getPackageManager();
        int uid = 0;
        try {
            uid = pm.getApplicationInfo(mContext.getPackageName(), 0).uid;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }

        mLog.d("getPackageAid: " + uid + ", package name: " + mContext.getPackageName());
        return uid;
    }

    private boolean runTest(NetworkPolicyTestData test) {
        boolean result = false;
        replacePolicies(test.getRules(), test.getCaps());

        List<Network> netList = Arrays.asList(mConnectivityManager.getAllNetworks());

        if (!netList.isEmpty()) {
            Network net = netList.get(0);
            String netDetailedState =
                    mConnectivityManager.getNetworkInfo(net).getDetailedState().toString();
            if (DBG) {
                mLog.d("test. network found: " + mConnectivityManager.getNetworkCapabilities(net));
                mLog.d("test. detailedState: " + netDetailedState);
            }
            if (!NetworkInfo.DetailedState.BLOCKED.toString().equals(netDetailedState)) {
                result = true;
            }
        }

        mLog.d(
                "test. "
                        + test.getTestName()
                        + " result: "
                        + result
                        + ", expected: "
                        + test.getExpResult());

        result = result == test.getExpResult();

        return result;
    }

    private void replacePolicies(List<NetworkPolicyRule> rules, NetworkCapabilities caps) {
        if (rules != null && caps != null) {
            if (mExtNetworkControllerManager != null) {
                ConditionVariable condVar = new ConditionVariable();
                IResultCallback callback =
                        new IResultCallback.Stub() {
                            @Override
                            public void onFinish(int i, String s) {
                                if (ResultCode.RC_OK.getCode() != i) {
                                    mLog.d(
                                            "replacePolicies() callback: "
                                                    + s
                                                    + ", status: "
                                                    + ResultCode.getStringRepresentationFor(i));
                                }
                                condVar.open();
                            }
                        };
                mExtNetworkControllerManager.replacePolicies(
                        ConnectivityManager.TYPE_ETHERNET, caps, rules, callback);

                if (!condVar.block(CALLBACK_TIMEOUT)) {
                    mLog.d("replacePolicies timeout");
                }

            } else {
                mLog.d("mNetworkPolicyExt == null");
            }
        } else {
            mLog.d("rules and caps are null. skipping replacing policies");
        }
    }

    private static class NetworkPolicyTestData {
        private final List<NetworkPolicyRule> mRuleList;
        private final boolean mExpResult;
        private final String mTestName;
        private final NetworkCapabilities mCaps;

        public NetworkPolicyTestData(
                List<NetworkPolicyRule> ruleList,
                boolean expectedResult,
                String testName,
                NetworkCapabilities caps) {
            mRuleList = ruleList;
            mExpResult = expectedResult;
            mTestName = testName;
            mCaps = caps;
        }

        public List<NetworkPolicyRule> getRules() {
            return mRuleList;
        }

        public boolean getExpResult() {
            return mExpResult;
        }

        public NetworkCapabilities getCaps() {
            return mCaps;
        }

        public String getTestName() {
            return mTestName;
        }
    }
}
