package com.mitsubishielectric.ahu.efw.extnetservice.connectivity;

import static android.content.Context.CONNECTIVITY_SERVICE;
import static android.os.ParcelUuid.*;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.os.Bundle;
import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class IntentReceiver extends BroadcastReceiver {
    public static final String TAG = Utils.getTag(IntentReceiver.class.getSimpleName());
    private static final Logger mLog = new Logger(TAG);
    private int mRequestId = -1;
    private Context mContext;

    @Override
    public void onReceive(Context context, Intent intent) {
        mContext = context;
        mLog.d("onReceive");
        String data = intent.getStringExtra("data");
        if (!data.isEmpty()) {
            mLog.d("ReceivedDataFromIntent: " + data);
        }

        JSONObject json = null;
        String method = null;
        JSONObject params = null;
        try {
            mLog.d("Input data: " + data);
            json = new JSONObject(data);
            mRequestId = json.getInt("id");
            method = json.getString("method");
            params = json.getJSONObject("params");

        } catch (JSONException ex) {
            ex.printStackTrace();
            mLog.e("Wrong Json format. Reason:");
            mLog.e(ex.getMessage());
            printUsagePrompt();
            return;
        }

        try {
            switch (method) {
                case "getEntitiesByQuery":
                    {
                        String entityQuery = params.getString("entityQuery");
                        process_getEntitiesByQuery(entityQuery);
                        break;
                    }
                case "getEntity":
                    {
                        String uuidStr = params.getString("parcelUuid");
                        process_getEntity(ParcelUuid.fromString(uuidStr));
                        break;
                    }
                case "getLowerEntities":
                    {
                        String uuidStr = params.getString("parcelUuid");
                        process_getLowerEntities(ParcelUuid.fromString(uuidStr));
                        break;
                    }
                case "getAllNetworksDeviceInformation":
                    {
                        process_getAllNetworksDeviceInformation();
                        break;
                    }
                case "getNetworkInterfaces":
                    process_getNetworkInterfaces();
                    break;
                case "getUpperEntities":
                    {
                        String uuidStr = params.getString("parcelUuid");
                        process_getUpperEntities(ParcelUuid.fromString(uuidStr));
                    }
                    break;
                case "registerEntityEventListener":
                    // int registerEntityEventListener(IEntityEventListener listener, EntityQuery
                    // filter)
                    break;
                case "registerLinkEventListener":
                    // int registerLinkEventListener(@NonNull ILinkEventListener iLinkEventListener,
                    // @NonNull EntityQuery entityQuery)
                    break;
                case "unregisterEntityEventListener":
                    // int unregisterEntityEventListen1er(IEntityEventListener listener)
                    break;
                case "unregisterLinkEventListener":
                    // int unregisterLinkEventListener(@NonNull ILinkEventListener
                    // iLinkEventListener)
                    break;
                case "updateEntityEventFilter":
                    // int updateEntityEventFilter(IEntityEventListener listener, EntityQuery
                    // filter)
                    break;
                case "getLinkProperties":
                    // int getLinkProperties(String iface, ILinkPropertiesCallback
                    // iLinkPropertiesCallback)
                    String iface = params.getString("iface");
                    process_getLinkProperties(iface);
                    break;
            }
        } catch (JSONException e) {
            mLog.e("Wrong Json format Missing. Reason:");
            mLog.e(e.getMessage());
        }

        mLog.d("Request processed");
    }

    private void process_getUpperEntities(ParcelUuid parcelUuid) {
        mLog.d("getUpperEntities(" + parcelUuid + ")");

        ExtNetworkManager mExtNetworkManager = ExtNetworkManager.getInstance();
        List<Entity> entitiesByQuery = mExtNetworkManager.getUpperEntities(parcelUuid);

        JSONObject resObj = packEntitiesToJsonObject(entitiesByQuery);
        setResult(0, resObj, mRequestId);
    }

    private void process_getAllNetworksDeviceInformation() {
        mLog.d("getAllNetworksDeviceInformation()");

        ExtNetworkManager mExtNetworkManager = ExtNetworkManager.getInstance();
        List<NetworkDeviceInformation> informations =
                mExtNetworkManager.getAllNetworksDeviceInformation();
        JSONArray deviceInformation = new JSONArray();

        for (NetworkDeviceInformation info : informations) deviceInformation.put(info.toString());

        JSONObject resultObj = new JSONObject();

        try {
            resultObj.put("deveceInformation", deviceInformation);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        setResult(0, resultObj, mRequestId);
    }

    private void process_getLowerEntities(ParcelUuid parcelUuid) {
        mLog.d("getLowerEntities(" + parcelUuid + ")");

        ExtNetworkManager mExtNetworkManager = ExtNetworkManager.getInstance();
        List<Entity> entitiesByQuery = mExtNetworkManager.getLowerEntities(parcelUuid);

        JSONObject resObj = packEntitiesToJsonObject(entitiesByQuery);
        setResult(0, resObj, mRequestId);
    }

    private JSONObject packEntitiesToJsonObject(List<Entity> entitiesByQuery) {
        JSONArray array = new JSONArray();

        for (Entity entity : entitiesByQuery) {
            array.put(entityToJSONString(entity));
        }

        JSONObject resObj = new JSONObject();

        try {
            resObj.put("entities", array);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return resObj;
    }

    private void process_getEntity(ParcelUuid uuid) {

        mLog.d("getEntity(" + uuid + ")");

        ExtNetworkManager mExtNetworkManager = ExtNetworkManager.getInstance();
        Entity entity = mExtNetworkManager.getEntity(uuid);

        JSONObject resObj = new JSONObject();
        try {
            resObj.put("entity", entity);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        setResult(0, resObj, mRequestId);
    }

    private void process_getEntitiesByQuery(String query) {
        mLog.d("getEntitiesByQuery(" + query + ")");
        ExtNetworkManager mExtNetworkManager = ExtNetworkManager.getInstance();
        List<Entity> entitiesByQuery =
                mExtNetworkManager.getEntitiesByQuery(buildQuieryFromString(query));

        JSONObject resObj = packEntitiesToJsonObject(entitiesByQuery);
        setResult(0, resObj, mRequestId);
    }

    private String entityToJSONString(Entity entity) {
        return entity.toString();
    }

    private EntityQuery buildQuieryFromString(String query) {
        throw new UnsupportedOperationException();
    }

    private void process_getLinkProperties(String iface) {
        /*        ???? int getLinkProperties(String iface, ILinkPropertiesCallback iLinkPropertiesCallback)
               {"jsonrpc": "2.0", "method": "getLinkProperties", "params": {"iface": "eh0", "id": 43}
        <-- {"jsonrpc": "2.0", "result": [{"name":"Eth0", "state":true}], "id": 43}*/
        mLog.d("getLinkProperties(" + iface + ")");
        ConnectivityManager conManager = getConnectivityManager();
        Network[] networks = conManager.getAllNetworks();
        for (Network network : networks) {
            final String interfaceName = conManager.getLinkProperties(network).getInterfaceName();
            if (interfaceName.equals(iface)) {
                JSONObject result = new JSONObject();
                try {
                    result.put("LinkProperties", conManager.getLinkProperties(network).toString());
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                setResult(0, result, mRequestId);
            }
        }
    }

    private ConnectivityManager getConnectivityManager() {
        return (ConnectivityManager) mContext.getSystemService(CONNECTIVITY_SERVICE);
    }

    private void process_getNetworkInterfaces() {
        mLog.d("calling getNetworkInterfaces()");

        ExtNetworkManager mExtNetworkManager = ExtNetworkManager.getInstance();
        Map<String, Boolean> interfaces = mExtNetworkManager.getNetworkInterfaces();
        JSONObject result = new JSONObject();

        try {
            JSONArray jsonInterfaces = new JSONArray();

            for (Map.Entry<String, Boolean> pair : interfaces.entrySet()) {
                JSONObject interfaceState = new JSONObject();

                interfaceState.put("interface", pair.getKey());
                interfaceState.put("availability", pair.getValue());

                jsonInterfaces.put(interfaceState);
            }

            result.put("interfaces", jsonInterfaces);

        } catch (JSONException e) {
            e.printStackTrace();
        }
        setResult(0, result, mRequestId);
    }

    private void printUsagePrompt() {
        String example =
                "adb shell am broadcast -n com.mitsubishielectric.ahu.testapp.testapp/.IntentReceiver --es data \\\"\\{\\ \\\"method\\\":\\ \\\"getChargeUntilFull1_Sts\\\",\\ \\\"params\\\":\\ \\ \\\"id\\\":\\ 43\\}\\\"";

        mLog.e("Working example: " + example);
        mLog.e("!!Keep escape chars!!");
    }

    private static final Bundle responseBundle = new Bundle();

    private void setErrorResult(int result, int errorCode, String errorMsg, int requestId) {
        JSONObject resultJson = new JSONObject();
        try {
            JSONObject errorJson = new JSONObject();
            errorJson.put("code", errorCode);
            errorJson.put("message", errorMsg);
            resultJson.put("error", errorJson);
            resultJson.put("id", requestId);
        } catch (JSONException e) {
            e.printStackTrace();
        } finally {
            setResult(result, resultJson.toString(), responseBundle);
            mLog.e(resultJson.toString());
        }
    }

    private void setResult(int result, JSONObject data, int requestId) {
        JSONObject resultJson = new JSONObject();
        try {
            resultJson.put("result", data);
            resultJson.put("id", requestId);
        } catch (JSONException e) {
            e.printStackTrace();
        } finally {
            setResult(result, resultJson.toString(), responseBundle);
            mLog.d(resultJson.toString());
        }
    }
}
