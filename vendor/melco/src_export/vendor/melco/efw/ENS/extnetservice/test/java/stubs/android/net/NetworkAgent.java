package android.net;

import android.content.Context;
import android.os.Looper;
import android.os.Message;

public abstract class NetworkAgent {
    private final NetworkInfo mNetInfo;
    private final NetworkCapabilities mNetCaps;
    private final LinkProperties mLinkProps;
    private final int mNetworkScore;
    static NetworkCapabilities sCaps = null;
    public int netId;

    public NetworkAgent(
            Looper mainLooper,
            Context context,
            String tagGlobal,
            NetworkInfo info,
            NetworkCapabilities caps,
            LinkProperties props,
            int baseScore,
            NetworkMisc misc) {
        mNetInfo = info;
        mNetCaps = caps;
        mLinkProps = props;
        mNetworkScore = baseScore;
        ConnectivityManager conMan = new ConnectivityManager();
        conMan.setNetworkAgent(this);
    }

    protected void sendNetworkInfo(NetworkInfo info) {}

    protected void sendLinkProperties(LinkProperties properties) {}

    protected void sendNetworkScore(int score) {}

    protected void sendNetworkCapabilities(NetworkCapabilities capabilities) {
        synchronized (this) {
            setCaps(capabilities);
        }
    }

    public void handleMessage(Message msg) {}

    public static void setCaps(NetworkCapabilities caps) {
        sCaps = caps;
    }

    public static NetworkCapabilities getsCaps() {
        return sCaps;
    }

    public NetworkInfo getNetworkInfo() {
        return mNetInfo;
    }

    public NetworkCapabilities getNetworkCapabilities() {
        return mNetCaps;
    }

    public LinkProperties getLinkProperties() {
        return mLinkProps;
    }

    public int getNetworkScore() {
        return mNetworkScore;
    }

    protected abstract void unwanted();
}
