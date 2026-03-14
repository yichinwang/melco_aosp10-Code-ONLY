/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.Ppp.DEFAULT_PATH_TO_CUSTOM_CHAP_SECRETS_FILE;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;

public final class PppConnectionCommand implements Parcelable {

    private static final String CHAT_CMD = "/vendor/odm/bin/chat ";
    private static final String CHAPSECRETS_PATH_PREFIX = "/data/vendor/ppp/chap-secrets-";
    private static final String CHAPSECRETS_ARG = "chapsecrets";
    private static final String DEFAULT_CHAP_SECRET = "*";
    private final String mTtyDeviceName;
    private final String mPathToChatScript;
    private final String mChatScript;
    private final String mPathToOptionsFile;
    private final String mOptions;
    private final String mCustomAtCommand;
    private final String mPathToChapSecretsFile;
    private int mPppId = 0;

    private String mChapUsername;
    private String mChapPassword;
    private String mChapServer;
    private String mChapIpAddress;

    public PppConnectionCommand(
            @NonNull String ttyDeviceName,
            String pathToChatScript,
            String chatScript,
            String pathToOptionsFile,
            String options,
            String customAtCommand,
            String pathToChapSecretsFile) {
        mTtyDeviceName = ttyDeviceName;
        mPathToChatScript = pathToChatScript;
        mChatScript = chatScript;
        mPathToOptionsFile = pathToOptionsFile;
        mOptions = options;
        mCustomAtCommand = customAtCommand;
        mPathToChapSecretsFile =
                pathToChapSecretsFile != null
                        ? pathToChapSecretsFile
                        : DEFAULT_PATH_TO_CUSTOM_CHAP_SECRETS_FILE;

        validateInputParameters();
    }

    public String getTtyDeviceName() {
        return mTtyDeviceName;
    }

    public String getChatScriptParameter() {
        String result;
        if (!TextUtils.isEmpty(mPathToChatScript)) {
            result = "-f " + mPathToChatScript;
        } else {
            result = getChatScriptForCommandLine(mChatScript);
        }
        return result;
    }

    public String getPathToOptionsFile() {
        return mPathToOptionsFile;
    }

    public String getOptions() {
        return mOptions;
    }

    public String getCustomAtCommand() {
        return mCustomAtCommand;
    }

    public void setPppId(int id) {
        mPppId = id;
    }

    public int getPppId() {
        return mPppId;
    }

    public String getChapUsername() {
        return mChapUsername;
    }

    public void setChapUsername(@Nullable String chapUsername) {
        mChapUsername = getChapParameterOrDefault(chapUsername);
    }

    public String getChapPassword() {
        return mChapPassword;
    }

    public void setChapPassword(@Nullable String chapPassword) {
        mChapPassword = getChapParameterOrDefault(chapPassword);
    }

    public String getChapServer() {
        return mChapServer;
    }

    public void setChapServer(String chapServer) {
        mChapServer = getChapParameterOrDefault(chapServer);
    }

    public String getChapIpAddress() {
        return mChapIpAddress;
    }

    public void setChapIpAddress(String chapIpAddress) {
        mChapIpAddress = getChapParameterOrDefault(chapIpAddress);
    }

    public boolean isChapCredentialsValid() {
        return !TextUtils.isEmpty(mChapUsername) && !TextUtils.isEmpty(mChapPassword);
    }

    private boolean isDefaultChapUsername() {
        return DEFAULT_CHAP_SECRET.equals(mChapUsername);
    }

    public String getPppCommand(boolean connect) {
        StringBuilder s = new StringBuilder();

        if (connect) {
            s.append(ToolId.TOOL_PPPD)
                    .append(" ")
                    .append(mTtyDeviceName)
                    .append(" ")
                    .append(CHAPSECRETS_ARG)
                    .append(" ");
            if (isChapCredentialsValid()) {
                s.append(CHAPSECRETS_PATH_PREFIX).append(getTtyBaseName());
                if (!isDefaultChapUsername()) {
                    s.append(" name").append(" ").append(mChapUsername);
                }
            } else {
                s.append(mPathToChapSecretsFile);
            }
            s.append(!TextUtils.isEmpty(mPathToOptionsFile) ? (" file " + mPathToOptionsFile) : "")
                    .append(!TextUtils.isEmpty(mOptions) ? (" " + mOptions) : "")
                    .append(" connect \"" + CHAT_CMD)
                    .append(
                            !TextUtils.isEmpty(mCustomAtCommand)
                                    ? getChatScriptForCommandLine(mCustomAtCommand)
                                    : getChatScriptParameter())
                    .append("\"")
                    .append(" &");
        } else {
            s.append(ToolId.TOOL_KILL).append(" -INT ").append(mPppId);
        }

        return s.toString();
    }

    public String getAddSecretsCommand() {
        StringBuilder s = new StringBuilder();
        if (isChapCredentialsValid()) {
            s.append(ToolId.SECRETS)
                    .append(" ")
                    .append(getTtyBaseName())
                    .append("\n")
                    .append(getChapParameterOrDefault(mChapUsername))
                    .append("\n")
                    .append(getChapParameterOrDefault(mChapServer))
                    .append("\n")
                    .append(getChapParameterOrDefault(mChapPassword))
                    .append("\n")
                    .append(getChapParameterOrDefault(mChapIpAddress));
        }
        return s.toString();
    }

    public String toString() {
        StringBuilder s = new StringBuilder();
        s.append(mTtyDeviceName)
                .append(" ")
                .append(
                        !TextUtils.isEmpty(mPathToChatScript)
                                ? (mPathToChatScript + " ")
                                : (mChatScript + " "))
                .append(mPathToChapSecretsFile)
                .append(!TextUtils.isEmpty(mPathToOptionsFile) ? (" " + mPathToOptionsFile) : "")
                .append(!TextUtils.isEmpty(mOptions) ? (" " + mOptions) : "")
                .append(!TextUtils.isEmpty(mCustomAtCommand) ? (" " + mCustomAtCommand) : "")
                .append(isChapCredentialsValid() ? " ChapCreds exist" : "");
        return s.toString();
    }

    private void validateInputParameters() {
        if (TextUtils.isEmpty(mTtyDeviceName)) {
            throw new IllegalArgumentException(
                    "Tty device name shall be supplied for Ppp connection");
        }

        if (TextUtils.isEmpty(mPathToChatScript)
                && TextUtils.isEmpty(mChatScript)
                && TextUtils.isEmpty(mCustomAtCommand)) {
            throw new IllegalArgumentException(
                    "Path to script, default chat script or custom AT commands shall be "
                            + "supplied for Ppp connection");
        }

        if (TextUtils.isEmpty(mPathToOptionsFile) && TextUtils.isEmpty(mOptions)) {
            throw new IllegalArgumentException(
                    "Ppp daemon options shall be supplied at least from one source: file or "
                            + "command line");
        }
    }

    private String getTtyBaseName() {
        String[] splitPath = getTtyDeviceName().split("/");
        return splitPath[splitPath.length - 1];
    }

    private String getChapParameterOrDefault(String parameter) {
        return TextUtils.isEmpty(parameter) ? DEFAULT_CHAP_SECRET : parameter;
    }

    private String getChatScriptForCommandLine(String chatScript) {
        return chatScript.replace("\n", " ").replace("\"", "\\\"");
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mTtyDeviceName);
        dest.writeString(mPathToChatScript);
        dest.writeString(mChatScript);
        dest.writeString(mPathToOptionsFile);
        dest.writeString(mOptions);
        dest.writeString(mCustomAtCommand);
        dest.writeString(mPathToChapSecretsFile);
        dest.writeInt(mPppId);
        dest.writeString(mChapUsername);
        dest.writeString(mChapPassword);
        dest.writeString(mChapServer);
        dest.writeString(mChapIpAddress);
    }

    private PppConnectionCommand(Parcel in) {
        mTtyDeviceName = in.readString();
        mPathToChatScript = in.readString();
        mChatScript = in.readString();
        mPathToOptionsFile = in.readString();
        mOptions = in.readString();
        mCustomAtCommand = in.readString();
        mPathToChapSecretsFile = in.readString();
        mPppId = in.readInt();
        mChapUsername = in.readString();
        mChapPassword = in.readString();
        mChapServer = in.readString();
        mChapIpAddress = in.readString();
    }

    public static final Parcelable.Creator<PppConnectionCommand> CREATOR =
            new Parcelable.Creator<PppConnectionCommand>() {
                public PppConnectionCommand createFromParcel(Parcel in) {
                    return new PppConnectionCommand(in);
                }

                public PppConnectionCommand[] newArray(int size) {
                    return new PppConnectionCommand[size];
                }
            };
}
