package com.test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITuner;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard;

import static com.mitsubishielectric.ahu.appservice.lib.hardware.radio.TunerAdapter_IntegrateTest.getTunerAdapter;

public class TestUtils {

    @SuppressWarnings("deprecation")
    public static RadioManager.ModuleProperties getSampleModuleProperties() {
        // FM/AM/DABは必ず入れる
        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                76000,
                95000,
                    100,
                    100,
                    true,    // 必ずFMはサポート
                    RadioStandard.DEEMPHASIS_UNKOWN,
                    RadioStandard.RDS_PTY_NONE
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                    522,
                    1629,
                    9,
                    9,
                    true,                   // 必ずAMはサポート
                    true,                  // TI Support (japan only)
                    false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        HashMap<String, Integer> map = new HashMap<String, Integer>();
        map.put(" 5A", new Integer(174928));
        map.put(" 5B", new Integer(176640));
        map.put(" 5C", new Integer(178352));
        map.put(" 5D", new Integer(180064));
        map.put(" 6A", new Integer(181936));

        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                    0,
                    0,
                    0,
                    0,
                    false,                              // 必ずDABは非サポート
                map,
                    RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        int[] supportedIdentifierTypes = {
            ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
            ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
            ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM");

        return new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melco",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812315",

            bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );
    }

    @SuppressWarnings("deprecation")
    public static RadioManager.ModuleProperties getHdSampleModuleProperties() {
        // FM/AM/DABは必ず入れる
        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM_HD,
                87500,
                108000,
                100,
                100,
                true,    // 必ずFMはサポート
                RadioStandard.DEEMPHASIS_D50,
                RadioStandard.RDS_TYPE_RDS
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM_HD,
                530,
                1710,
                10,
                10,
                true,                   // 必ずAMはサポート
                false,                  // TI Support (japan only)
                false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        HashMap<String, Integer> map = new HashMap<String, Integer>();
        map.put(" 5A", new Integer(174928));
        map.put(" 5B", new Integer(176640));
        map.put(" 5C", new Integer(178352));
        map.put(" 5D", new Integer(180064));
        map.put(" 6A", new Integer(181936));

        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                0,
                0,
                0,
                0,
                false,                              // 必ずDABは非サポート
                map,
                RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        int[] supportedIdentifierTypes = {
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
                ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
                ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);


        return new RadioManager.ModuleProperties(
                1,
                "UnitTest",

                "melco",
                "ExtendedRadioFramework",
                "00.00.01.00",
                "14564812315",

                bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
                supportedIdentifierTypes,
                vendorInfos,
                tunerProperties
        );
    }

    public static RadioManager.ProgramInfo getSampleProgramInfo(){

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, null , null);

        return programInfo;
    }

}

