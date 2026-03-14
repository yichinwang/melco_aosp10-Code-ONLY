/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.installconditions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

@RunWith(PowerMockRunner.class)
@PrepareForTest(fullyQualifiedNames = {
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.AppManagerServiceLog",
        "com.fca.uconnectservice.installconditions.InstallConditionsParser"})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.AppManagerServiceLog"})
public class InstallConditionsParserTest {

    private static Set<Condition> mPnet = new HashSet<>();
    private static Set<Condition> mPnet2 = new HashSet<>();
    private static Set<Condition> mAtlM = new HashSet<>();
    private static Set<Condition> mAtlH = new HashSet<>();
    private static Set<Condition> mCUSW = new HashSet<>();

    // {
    //     "PNET": [{"VC_VEH_LINE": "45"}, {"VC_HybridType": ["3", "4", "5"]}],
    //     "PNET2": [{"VC_VEH_LINE": "!49.1"}, {"VC_HybridType": "3.43"}],
    //     "ATL_M": [{"VC_VEH_LINE": "21474836470"}],
    //     "ATL_H": [{"VC_VEH_LINE": ["101", "107", "108", "109"]}, {"VC_HybridType": ["1", "3"]}],
    //     "CUSW": [{"VC_VEH_LINE": 9}]
    // }
    private static final String JSON =
            "{\"PNET\":[{\"VC_VEH_LINE\":\"45\"},{\"VC_HybridType\":[\"3\",\"4\",\"5\"]}],"
            + "\"PNET2\":[{\"VC_VEH_LINE\":\"!49.1\"},{\"VC_HybridType\":\"3.43\"}],"
            + "\"ATL_M\":[{\"VC_VEH_LINE\":\"21474836470\"}],"
            + "\"ATL_H\":[{\"VC_VEH_LINE\":[\"101\",\"107\",\"108\",\"109\"]},"
            + "{\"VC_HybridType\":[\"1\",\"3\"]}],"
            + "\"CUSW\":[{\"VC_VEH_LINE\":9}]}";

    // creation of resulting set with conditions according to JSON above
    static {
        Condition.Builder conditionBuilder = Condition.newBuilder();
        mPnet.add(conditionBuilder.setInverted(false).setName("VC_VEH_LINE").
                addAcceptableValue(new Long(45)).setType(Condition.EType.LONG).build());
        conditionBuilder = Condition.newBuilder();
        mPnet.add(conditionBuilder.setInverted(false).setName("VC_HybridType").
                addAcceptableValue(new Long(3)).addAcceptableValue(new Long(4)).
                addAcceptableValue(new Long(5)).setType(Condition.EType.LONG).build());
        conditionBuilder = Condition.newBuilder();
        mPnet2.add(conditionBuilder.setInverted(true).setName("VC_VEH_LINE").
                addAcceptableValue(new Float(49.1)).setType(Condition.EType.FLOAT).build());
        conditionBuilder = Condition.newBuilder();
        mPnet2.add(conditionBuilder.setInverted(false).setName("VC_HybridType").
                addAcceptableValue(new Float(3.43)).setType(Condition.EType.FLOAT).build());
        conditionBuilder = Condition.newBuilder();
        mAtlM.add(conditionBuilder.setInverted(false).setName("VC_VEH_LINE").
                addAcceptableValue(new Long(21474836470L)).setType(Condition.EType.LONG).build());
        conditionBuilder = Condition.newBuilder();
        mAtlH.add(conditionBuilder.setInverted(false).setName("VC_VEH_LINE").
                addAcceptableValue(new Long(101)).addAcceptableValue(new Long(107)).
                addAcceptableValue(new Long(108)).addAcceptableValue(new Long(109)).
                setType(Condition.EType.LONG).build());
        conditionBuilder = Condition.newBuilder();
        mAtlH.add(conditionBuilder.setInverted(false).setName("VC_HybridType").
                addAcceptableValue(new Long(1)).addAcceptableValue(new Long(3)).
                setType(Condition.EType.LONG).build());
        conditionBuilder = Condition.newBuilder();
        mCUSW.add(conditionBuilder.setInverted(false).setName("VC_VEH_LINE").
                addAcceptableValue(new Long(9)).setType(Condition.EType.LONG).build());
    }

    // {
        // "PNET": [{"VC_VEH_LINE": "string"}],
        // "PNET2": [{"VC_VEH_LINE": ["!49", "1"]}],
        // "ATL_M": [{"VC_VEH_LINE": ["21474836470", "33.3"]}],
        // "ATL_H": [{"VC_VEH_LINE": {}}],
        // "ATL_H2": [{"VC_VEH_LINE": "23", "val1":"subVal1","val2":"subVal2"}],
        // "ATL_M2": [],
        // "CUSW": [{"VC_VEH_LINE": []}],
        // "CUSW2": [{"TBM_PRESENT": "!1"}]
    // }
    private static final String JSON_WITH_BAD_CASES =
            "{\"PNET\":[{\"VC_VEH_LINE\":\"string\"}],"
            + "\"PNET2\":[{\"VC_VEH_LINE\":[\"!49\",\"1\"]}],"
            + "\"ATL_M\":[{\"VC_VEH_LINE\":[\"21474836470\",\"33.3\"]}],"
            + "\"ATL_H\":[{\"VC_VEH_LINE\":{}}],"
            + "\"ATL_H2\":[{\"VC_VEH_LINE\":\"23\",\"val1\":\"subVal1\",\"val2\":\"subVal2\"}],"
            + "\"ATL_M2\": [],"
            + "\"CUSW\":[{\"VC_VEH_LINE\":[]}],"
            + "\"CUSW2\":[{\"TBM_PRESENT\":\"!1\"}]}";

    private static final String EMTY_JSON = "{}";
    private static final String PNET = "PNET";
    private static final String PNET2 = "PNET2";
    private static final String ATL_M = "ATL_M";
    private static final String ATL_H = "ATL_H";
    private static final String ATL_H2 = "ATL_H2";
    private static final String ATL_M2 = "ATL_M2";
    private static final String CUSW = "CUSW";
    private static final String CUSW2 = "CUSW2";
    private static final String SOMETHING = "something";
    private Set<String> mJSONNames = new HashSet<>();

    @Before
    public void setup() throws Exception {
        mockStatic(MLog.class);

        mJSONNames.add(PNET);
        mJSONNames.add(PNET2);
        mJSONNames.add(ATL_M);
        mJSONNames.add(ATL_H);
        mJSONNames.add(CUSW);
    }

    private void verifyParseMetaData(Set<Condition> conditionsRes, Set<Condition> refConditions,
            int numInvokeZeroLength, int numInvokeJsonException) throws Exception {

        assertEquals(conditionsRes.size(),refConditions.size());

        Iterator<Condition> i1 = conditionsRes.iterator();
        Iterator<Condition> i2 = refConditions.iterator();

        while(i1.hasNext() && i2.hasNext()) {
            Condition val1 = i1.next();
            Condition val2 = i2.next();

            assertEquals(val1.getName(),val2.getName());
            assertEquals(val1.getType(),val2.getType());
            assertEquals(val1.getAcceptableValues(), val2.getAcceptableValues());
            assertEquals(val1.isInverted(),val2.isInverted());
        }
    }

    private void verifyBadParceMetaData(Set<Condition> conditions, int numInvokeZeroLength,
            int numInvokeJsonException) throws Exception{
        assertEquals(conditions, null);
    }

    @Test
    public void REF_27108_UT_001_get_defined_can_archi_keys() throws Exception {
        assertEquals(InstallConditionsParser.getDefinedCanArchiKeys(JSON), mJSONNames);
    }

    @Test
    public void REF_27108_UT_002_get_defined_can_archi_throw_exception() throws Exception {
        assertEquals(InstallConditionsParser.getDefinedCanArchiKeys(SOMETHING), null);
    }

    @Test
    public void REF_27108_UT_003_get_defined_can_archi_jsonObject_null() throws Exception {
        assertEquals(InstallConditionsParser.getDefinedCanArchiKeys(EMTY_JSON), new HashSet<>());
    }

    @Test
    public void REF_27108_UT_004_parce_meta_data_int() throws Exception {
        verifyParseMetaData(InstallConditionsParser.parseMetaData(JSON, PNET), mPnet, 0, 0);
    }

    @Test
    public void REF_27108_UT_005_parce_meta_data_iverse_float() throws Exception {
        verifyParseMetaData(InstallConditionsParser.parseMetaData(JSON, PNET2), mPnet2, 0, 0);
    }

    @Test
    public void REF_27108_UT_006_parce_meta_data_long() throws Exception {
        verifyParseMetaData(InstallConditionsParser.parseMetaData(JSON, ATL_M), mAtlM, 0, 0);
    }

    @Test
    public void REF_27108_UT_007_parce_meta_data_instanceof_number() throws Exception {
        verifyParseMetaData(InstallConditionsParser.parseMetaData(JSON, CUSW), mCUSW, 0, 0);
    }

    @Test
    public void REF_27108_UT_008_parce_meta_data_another() throws Exception {
        verifyBadParceMetaData(InstallConditionsParser.parseMetaData(JSON_WITH_BAD_CASES, PNET),
                0, 1);
    }

    @Test
    public void REF_27108_UT_009_parce_meta_data_first_val_is_inverted_but_second_not()
            throws Exception {
        verifyBadParceMetaData(InstallConditionsParser.parseMetaData(JSON_WITH_BAD_CASES, PNET2),
                0, 1);
    }

    @Test
    public void REF_27108_UT_010_parce_meta_data_different_types_in_the_same_array()
            throws Exception {
        verifyBadParceMetaData(InstallConditionsParser.parseMetaData(JSON_WITH_BAD_CASES, ATL_M),
                0, 1);
    }

    @Test
    public void REF_27108_UT_011_parce_meta_data_inerfaceof_another() throws Exception {
        verifyBadParceMetaData(InstallConditionsParser.parseMetaData(JSON_WITH_BAD_CASES, ATL_H),
                0, 1);
    }

    @Test
    public void REF_27108_UT_012_parce_meta_data_not_single_condition() throws Exception {
        verifyBadParceMetaData(InstallConditionsParser.parseMetaData(JSON_WITH_BAD_CASES, ATL_H2),
                0, 1);
    }

    @Test
    public void REF_27108_UT_013_parce_meta_data_get_empty_json_array() throws Exception {
        verifyBadParceMetaData(InstallConditionsParser.parseMetaData(JSON_WITH_BAD_CASES, ATL_M2),
                1, 0);
    }

    @Test
    public void REF_27108_UT_014_parce_meta_data_not_valid_json() throws Exception {
        verifyBadParceMetaData(InstallConditionsParser.parseMetaData(EMTY_JSON, SOMETHING),
                0, 1);
    }

    @Test
    public void REF_27108_UT_015_parce_meta_data_empty_array_of_values() throws Exception {
        verifyBadParceMetaData(InstallConditionsParser.parseMetaData(JSON_WITH_BAD_CASES, CUSW),
                0, 1);
    }

    @Test
    public void REF_27108_UT_016_parce_meta_data_tbm_present_inverted() throws Exception {
        verifyBadParceMetaData(InstallConditionsParser.parseMetaData(JSON_WITH_BAD_CASES, CUSW2),
                0, 1);
    }

    @Test
    public void REF_27108_UT_017_create_object() throws Exception {
        // for coverage line - class InstallConditionsParser
        assertNotNull(new InstallConditionsParser());
    }
}
