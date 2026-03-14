/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.rpc;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.IllegalArgumentException;

// This class is responsible for parsing and validating incoming rpc requests over CLI
// Also, it composes answers following rpc format
public class RpcParser {

    // composes an RPC message based on the specified id and message body
    public static String composeRpcResponse(int id, String text) {
        String resStr = "";
        JSONObject resultJson = new JSONObject();
        try {
            resultJson.put("result", text);
            resultJson.put("id", id);
            resStr = resultJson.toString();
        } catch (JSONException e) {
            resStr = e.toString();
        }
        return resStr;
    }

    // retrieves mandatory and optional parameters from the CLI request
    // an invalid RpcRequest object is returned if the validation fails
    public static RpcRequest parseRpcRequest(String input) {

        RpcRequest res = new RpcRequest();
        try {
            JSONObject jsonObj = new JSONObject(input);

            // "id" is a mandatory parameter
            if (jsonObj.has("id")) {
                res.setId(jsonObj.getInt("id"));
            }
            else {
                throw new IllegalArgumentException("'id' parameter must be specified");
            }

            // "mode" is an optional parameter. It is set to "SECURITY_TESTING" if not specified
            if (jsonObj.has("mode")) {
                switch(jsonObj.getInt("mode")) {
                    case 1:
                        res.setMode(RpcRequest.MODE.FUNCTIONAL);
                        break;
                    case 2:
                        res.setMode(RpcRequest.MODE.SECURITY);
                        break;
                    default:
                        res.setMode(RpcRequest.MODE.SECURITY);
                }
            }
            else {
                res.setMode(RpcRequest.MODE.SECURITY);
            }

            // "manager" is a mandatory parameter
            if (jsonObj.has("manager")) {
                res.setManager(jsonObj.getString("manager"));
            }
            else {
                throw new IllegalArgumentException("'manager' parameter must be specified");
            }

            // "method" is a mandatory parameter
            if (jsonObj.has("method")) {
                res.setMethod(jsonObj.getString("method"));
            }
            else {
                throw new IllegalArgumentException("'method' parameter must be specified");
            }

            // "params" is a mandatory parameter only if the "FUNCTIONAL" mode is specified.
            if (res.getMode() != RpcRequest.MODE.SECURITY) {
                if (jsonObj.has("params")) {
                    // the further processing and validating of a list of arguments is delegated
                    // to the specific ManagerTest
                    res.setArguments(jsonObj.getJSONArray("params"));
                }
                else {
                    throw new IllegalArgumentException(
                            "'params' parameter must be specified in the FUNCTIONAL mode");
                }
            }
        } catch (JSONException e) {
            res.setErrorMsg(e.toString());
        } catch (IllegalArgumentException e) {
            res.setErrorMsg(e.getMessage());
        }

        return res;
    }

}
