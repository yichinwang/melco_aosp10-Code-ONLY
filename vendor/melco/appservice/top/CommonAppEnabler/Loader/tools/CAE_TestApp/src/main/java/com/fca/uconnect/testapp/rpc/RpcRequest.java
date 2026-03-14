/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.rpc;

import org.json.JSONObject;
import org.json.JSONArray;

// This class encapsulates all data that can be passed over CLI in rpc format
// and be used during corresponding command execution
// please check isValid() method before processing this data (and getErrorMsg() to get error msg)
public class RpcRequest {

    public enum MODE {
        FUNCTIONAL,
        SECURITY
    }

    private boolean isValid = true;
    private String errorMsg;

    private int id;
    private String manager;
    private String method;
    private JSONArray arguments = new JSONArray();
    private MODE mode = MODE.SECURITY;

    public boolean isValid() {
        return isValid;
    }

    public void setErrorMsg(String errorMsg) {
        isValid = false;
        this.errorMsg = errorMsg;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setManager(String manager) {
        this.manager = manager;
    }

    public String getManager() {
        return manager;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getMethod() {
        return method;
    }

    public void setArguments(JSONArray jsonArr) {
        arguments = jsonArr;
    }

    public JSONArray getArguments() {
        return arguments;
    }

    public void setMode(MODE mode) {
        this.mode = mode;
    }

    public MODE getMode() {
        return mode;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}
