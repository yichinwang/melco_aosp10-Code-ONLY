/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.extnetservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.PumlTags.TAG_CLIENT;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.ATTR_CAPABILITIES;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.ATTR_TRANSPORT;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.ParcelUuid;
import android.os.RemoteException;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.NetworkCapabilitiesFlags;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.NetworkTransportFlags;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

/** ExtNetworkService utils. */
public final class Utils {

    private static final Logger mLogger = new Logger(Utils.class.getSimpleName(), TAG_CLIENT);

    private static final int UUID_TRIM_START = 4;
    private static final int UUID_TRIM_END = 4;

    private Utils() {}

    /**
     * Check object for null and transform result to string. Method is used just to avoid printing
     * to log {@link Object#toString()} values which are not overridden in cases if we just
     * interested in is object null or not.
     *
     * @param object which should be translated.
     * @return result is a <code>"null"</code> is object parameter is null or <code>"not null"
     * </code> string in other case.
     */
    @NonNull
    public static String isNull(@Nullable Object object) {
        return object == null ? "null" : "not null";
    }

    /**
     * Shorten {@link ParcelUuid#toString()} result. Method is used to avoid printing whole uuid
     * value.
     *
     * @param uuid to be shortened.
     * @return result is a shortened String representation of uuid or <code>
     *      Utils.isNull(obj)</code> if uuid is null.
     */
    @NonNull
    public static String shortenUuid(@Nullable ParcelUuid uuid) {
        return shortenUuid(uuid, UUID_TRIM_START, UUID_TRIM_END);
    }

    /**
     * Shorten {@link ParcelUuid#toString()} result. Method is used to avoid printing whole uuid
     * value.
     *
     * @param uuid to be shortened.
     * @param from_start is amount of symbols to be left at the start of the result
     * @param from_end is amount of symbols to be left at the end of the result
     * @return result is a shortened String representation of uuid or <code>
     *      Utils.isNull(obj)</code> if uuid is null.
     */
    @NonNull
    public static String shortenUuid(@Nullable ParcelUuid uuid, int from_start, int from_end) {
        String result;
        if (uuid == null) {
            result = isNull(uuid);
        } else {
            String uuidString = uuid.toString();
            if (from_start + from_end > uuidString.length()) {
                result = uuidString;
            } else {
                result =
                        uuidString.substring(0, from_start)
                                + ".."
                                + uuidString.substring(uuidString.length() - from_end);
            }
        }
        return result;
    }

    /**
     * Shorten {@link List<ParcelUuid>#toString()} result. Method is used to avoid printing whole
     * uuid values of the list.
     *
     * @param list to be shortened.
     * @return result is a Shortened String representation of list or <code>Utils.isNull(list)}
     *     </code> if list is null.
     */
    @NonNull
    public static String shortenUuidList(@Nullable List<ParcelUuid> list) {
        String result;
        if (list == null) {
            result = isNull(list);
        } else {
            result =
                    "["
                            + list.stream().map(Utils::shortenUuid).collect(Collectors.joining(","))
                            + "]";
        }
        return result;
    }

    /**
     * Check object for null and return shortened string description of instance. Method is used to
     * avoid printing canonical name, but still allow to see the class and instance identifier.
     *
     * @param obj to be described
     * @return <code>Utils.isNull(obj)</code> if obj is null, shortened instance representation with
     *     class name and identifier otherwise
     */
    public static String shortenInstanceOutput(Object obj) {
        String result;
        if (obj == null) {
            result = isNull(obj);
        } else {
            Class<?> objClass = obj.getClass();
            String className = objClass.getSimpleName();
            // Anonymous classes have empty simple names
            if (className.length() == 0) {
                String[] parts = objClass.getName().split("\\.");
                className = parts[parts.length - 1];
            }
            result = className + "@" + Integer.toHexString(System.identityHashCode(obj));
        }
        return result;
    }

    /**
     * Check if list is null and if it is not empty, return result as String
     *
     * @param list to be checked
     * @return "null" if list is null, "empty" if list is empty, "not empty" if list is not empty
     */
    public static String isEmpty(List<?> list) {
        String result;

        if (list == null) {
            result = isNull(list);
        } else {
            if (list.isEmpty()) {
                result = "empty";
            } else {
                result = "not empty";
            }
        }

        return result;
    }

    /**
     * Put quotes around string representation of object
     *
     * @param obj to be quoted
     * @return quoted string representation of object
     */
    public static String quote(Object obj) {
        return "\"" + obj + "\"";
    }

    /**
     * Get ParcelUuid by entity
     *
     * @param entity interface
     * @return uuid
     */
    public static ParcelUuid getParcelUuid(Entity entity) {
        ParcelUuid uuid = entity.getId();
        if (uuid == null) {
            mLogger.e("error getParcelUuid uuid is null");
        }
        return uuid;
    }

    /**
     * Parse integer value from string with specified radix and default value which will be returned
     * if parsing error occurred
     *
     * @param string for conversion
     * @param radix number radix
     * @param defaultValue default value which returned if error occurred
     * @return integer value converted from string
     */
    private static int parseIntWithRadix(@Nullable String string, int radix, int defaultValue) {
        int result = defaultValue;
        try {
            result = Integer.parseInt(string, radix);
        } catch (NumberFormatException e) {
            mLogger.e("Failed to parse Integer from String", e);
        }
        return result;
    }

    /**
     * Convert string into an integer if it possible otherwise returns passed default value
     *
     * @param string for conversion (decimal representation)
     * @param defaultValue default value which returned if error occurred
     * @return integer value converted from string
     */
    public static int getIntFromStr(@Nullable String string, int defaultValue) {
        return parseIntWithRadix(string, 10, defaultValue);
    }

    /**
     * Convert string into an integer if it possible otherwise returns {@link
     * Constants#INT_ERROR_VALUE}
     *
     * @param string for conversion (decimal representation)
     * @return integer value converted from string
     */
    public static int getIntFromStr(@Nullable String string) {
        return getIntFromStr(string, Constants.INT_ERROR_VALUE);
    }

    /**
     * Convert string into an integer if it possible otherwise returns passed default value
     *
     * @param string for conversion (hex representation)
     * @param defaultValue default value which returned if error occurred
     * @return integer value converted from string
     */
    public static int getIntFromHexStr(@Nullable String string, int defaultValue) {
        return parseIntWithRadix(string, 16, defaultValue);
    }

    /**
     * Convert string into an integer if it possible otherwise returns {@link
     * Constants#INT_ERROR_VALUE}
     *
     * @param string for conversion (hex representation)
     * @return integer value converted from string
     */
    public static int getIntFromHexStr(@Nullable String string) {
        return getIntFromHexStr(string, Constants.INT_ERROR_VALUE);
    }

    /**
     * Get integer value from Entity.extraData string map otherwise returns passed default value
     *
     * @param entity Entity object
     * @param key string for Entity map indexing
     * @param defaultValue default value which returned if error occurred
     * @return integer value converted from string
     */
    public static int getIntFromEntityExtraData(
            @NonNull Entity entity, @NonNull String key, int defaultValue) {
        String value = entity.getExtraData(key);
        int result;
        if (value == null) {
            mLogger.e(
                    "There is no extra data exists for entity "
                            + entity.getName()
                            + " and key "
                            + key);
            result = defaultValue;
        } else {
            result = parseIntWithRadix(value, 10, defaultValue);
        }
        return result;
    }

    /**
     * Get integer value from Entity.extraData string map otherwise returns {@link
     * Constants#INT_ERROR_VALUE}
     *
     * @param entity Entity object
     * @param key string for Entity map indexing
     * @return integer value converted from string
     */
    public static int getIntFromEntityExtraData(@NonNull Entity entity, @NonNull String key) {
        return getIntFromEntityExtraData(entity, key, Constants.INT_ERROR_VALUE);
    }

    /**
     * Get integer value from Entity.extraData string map otherwise returns passed default value
     *
     * @param entity Entity object
     * @param key string for Entity map indexing
     * @param radix value radix
     * @param defaultValue default value which returned if error occurred
     * @return integer value converted from string
     */
    public static int getIntFromEntityExtraDataWithRadix(
            @NonNull Entity entity, @NonNull String key, int radix, int defaultValue) {
        String value = entity.getExtraData(key);
        int result;
        if (value == null) {
            mLogger.e(
                    "There is no extra data exists for entity "
                            + entity.getName()
                            + " and key "
                            + key);
            result = defaultValue;
        } else {
            result = parseIntWithRadix(value, radix, defaultValue);
        }
        return result;
    }

    /**
     * Get integer value from Entity.extraData string map otherwise returns {@link
     * Constants#INT_ERROR_VALUE}
     *
     * @param entity Entity object
     * @param key string for Entity map indexing
     * @param radix value radix
     * @return integer value converted from string
     */
    public static int getIntFromEntityExtraDataWithRadix(
            @NonNull Entity entity, @NonNull String key, int radix) {
        return getIntFromEntityExtraDataWithRadix(entity, key, radix, Constants.INT_ERROR_VALUE);
    }

    /**
     * Performs logging only if something went wrong
     *
     * @param code corresponds to integer representation of {@link ResultCode}
     * @param log functional interface that represents logging function
     * @param prefix additional prefix for the message
     */
    public static void logIfNotOk(int code, Consumer<String> log, String prefix) {
        if (code != ResultCode.RC_OK.getCode()) {
            log.accept(prefix + ResultCode.getStringRepresentationFor(code));
        }
    }

    /**
     * Performs logging only if something went wrong
     *
     * @param code corresponds to integer representation of {@link ResultCode}
     * @param log functional interface that represents logging function
     */
    public static void logIfNotOk(int code, Consumer<String> log) {
        if (code != ResultCode.RC_OK.getCode()) {
            log.accept(ResultCode.getStringRepresentationFor(code));
        }
    }

    public static String getDecimalCapabilitiesString(IReader network) {
        long capsValue = 0L;
        String capsAttr = network.getAttributeValue(ATTR_CAPABILITIES);
        if (!TextUtils.isEmpty(capsAttr)) {
            try {
                capsValue = getCapsFromCapabilitiesString(capsAttr);
            } catch (IllegalArgumentException e) {
                mLogger.e("Failed to convert capabilities string");
            }
        }
        mLogger.d("getDecimalCapabilitiesString() result=" + Long.toHexString(capsValue));
        return Long.toString(capsValue);
    }

    public static String getDecimalTransportString(IReader network) {
        long transportValue = 0L;
        String transportArray = network.getAttributeValue(ATTR_TRANSPORT);
        if (!TextUtils.isEmpty(transportArray)) {
            try {
                transportValue = getTransportFromTransportString(transportArray);
            } catch (IllegalArgumentException e) {
                mLogger.e("Failed to convert transport string");
            }
        }
        mLogger.d("getDecimalTransportString() result=" + Long.toHexString(transportValue));
        return Long.toString(transportValue);
    }

    /**
     * Verifies if current build was created in userdebug mode.
     *
     * @return true if current build type is userdebug, false otherwise
     */
    public static boolean isUserdebugBuild() {
        return Constants.BUILD_TYPE_USERDEBUG.equals(Build.TYPE);
    }

    /**
     * Verifies if file exists in filesystem by specified path.
     *
     * @param path - path to file
     * @return true if file exists in filesystem and it is not directory, false otherwise
     */
    public static boolean fileExists(String path) {
        File file = new File(path);
        return file.exists() && !file.isDirectory();
    }

    /**
     * Invokes {@link IResultCallback#onFinish(int, String)} with passed result code and message, if
     * callback is not null.
     *
     * @param cb - callback to invoke
     * @param result - code of {@link ResultCode}
     * @param message - callback message
     */
    public static void onFinish(
            @Nullable IResultCallback cb, int result, @Nullable String message) {
        if (cb != null) {
            try {
                cb.onFinish(result, message);
            } catch (RemoteException e) {
                mLogger.e("Error has occurred during interaction with callback", e);
            }
        }
    }

    /**
     * Invokes {@link IResultCallback#onFinish(int, String)} with passed result code and message, if
     * callback is not null.
     *
     * @param cb - callback to invoke
     * @param result - {@link ResultCode}
     * @param message - callback message
     */
    public static void onFinish(
            @Nullable IResultCallback cb, @NonNull ResultCode result, @Nullable String message) {
        onFinish(cb, result.getCode(), message);
    }

    /**
     * Method for entire XML document parsing. Uses DOM parser.
     *
     * @param path path to XML configuration file in filesystem
     */
    public static Node getRootDocumentNode(String path) {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        try {
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        } catch (ParserConfigurationException e) {
            mLogger.e(e.getMessage());
        }
        DocumentBuilder builder = null;
        try {
            builder = factory.newDocumentBuilder();
        } catch (ParserConfigurationException e) {
            mLogger.e("Failed to get DocumentBuilder from factory", e);
        }
        Document document = null;
        if (builder != null) {
            try {
                document = builder.parse(new File(path));
            } catch (SAXException | IOException e) {
                mLogger.e("Failed to parse XML document", e);
            }
        }
        Node rootNode = null;
        if (document != null) {
            rootNode = document.getDocumentElement();
        }
        return rootNode;
    }

    /**
     * Method that creates NetworkCapabilities from capability and transport ExtraData
     *
     * @param networkCapabilities network capabilities str from ExtraData
     * @param networkTransport network transport str from ExtraData
     */
    public static NetworkCapabilities createNetworkCapabilities(
            String networkCapabilities, String networkTransport) {
        long capabilitiesLong = 0L;
        long transportLong = 0L;

        mLogger.d("createNetworkCapabilities()");

        if (!TextUtils.isEmpty(networkCapabilities)) {
            try {
                capabilitiesLong = Long.parseLong(networkCapabilities);
            } catch (NumberFormatException e) {
                mLogger.e("extractNetworkCapabilities Err netCap not parse to long");
            }
        }
        int[] capabilitiesArr = unpackBits(capabilitiesLong);
        NetworkCapabilities caps = new NetworkCapabilities();
        for (int capCur : capabilitiesArr) {
            caps.addCapability(capCur);
        }

        if (!TextUtils.isEmpty(networkTransport)) {
            try {
                transportLong = Long.parseLong(networkTransport);
            } catch (NumberFormatException e) {
                mLogger.e("extractNetworkCapabilities Err netTrans not parse to long");
            }
        }
        int[] transportArr = unpackBits(transportLong);
        for (int transCur : transportArr) {
            caps.addTransportType(transCur);
        }

        return caps;
    }

    /**
     * Method that unpacks long value to bit mask array
     *
     * @param val long value
     */
    public static int[] unpackBits(long val) {
        int size = Long.bitCount(val);
        int[] result = new int[size];
        int index = 0;
        int bitPos = 0;
        while (val > 0) {
            if ((val & 1) == 1) result[index++] = bitPos;
            val = val >> 1;
            bitPos++;
        }
        return result;
    }

    /**
     * Method that packs bit mask array to long value
     *
     * @param bits long value
     */
    public static long packBits(int[] bits) {
        long packed = 0;
        for (int b : bits) {
            packed |= (1L << b);
        }
        return packed;
    }

    private static long getCapsFromCapabilitiesString(String valueSequence) {
        String[] capsArr = valueSequence.split("\\s");
        long result = 0L;
        for (String cap : capsArr) {
            result |= 1L << NetworkCapabilitiesFlags.valueOf(cap).getBitPosition();
        }
        mLogger.d("getCapsFromCapabilitiesString() result=" + Long.toHexString(result));
        return result;
    }

    private static long getTransportFromTransportString(String valueSequence) {
        String[] transportArray = valueSequence.split("\\s");
        long result = 0L;
        for (String transport : transportArray) {
            result |= 1L << NetworkTransportFlags.valueOf(transport).getBitPosition();
        }
        mLogger.d("getTransportFromTransportString() result=" + Long.toHexString(result));
        return result;
    }

    /** SonarLint WA, force check regardless the annotation */
    public static boolean isNonNull(Object obj) {
        return obj != null;
    }
}
