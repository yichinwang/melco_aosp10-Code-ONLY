/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.log.json;

interface IJSONLogger {

    /**
     * Logs the passed object to the LogdogCyclic.
     * An object can be either a complex JSON that is recursively unparsed for logging
     * or just any Java object. Please refer to the description of the {#@param value}.
     *
     * @param tag prefix (string) that is added to the beginning of each log entry
     * @param value object that needs to be unparsed and logged.
     *              1) If it is a complex JSON (JSONObject or JSONArray), then it is recursively
     *                 unparsed to literals (string, boolean, number), and every sub-value is
     *                 logged separately in the following format:
     *                     "tag" :
     *                     "Key name with the ':' delimeter that considers the hierarchy of JSON" :
     *                     "Literal Value".
     *                 Example (tag = upload_physical):
     *                     "upload_physical : Preset_Key : preset_data : preset_list[0] : band : 1"
     *
     *               2) Also, it is allowed to pass non JSON objects. In this case, they will be
     *                  logged in a single entry using Object.toString()
     */
    public void logJson(String tag, Object value);
}
