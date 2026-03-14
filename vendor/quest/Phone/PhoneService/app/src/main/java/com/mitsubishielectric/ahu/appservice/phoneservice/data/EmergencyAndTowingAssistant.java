/**
 * @file        EmergencyAndTowingAssistant.java
 * @brief       This file consists for Emergency number and towing number assistance of a given country code.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar.A.V
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * @breif This file consists for Emergency number and towing number assistance of a given country code.
 */
public final class EmergencyAndTowingAssistant {
    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * HashMap to store the country code vs emergency number and towing number respectively.
     */
    private static Map<Integer, List<String>> sEmergencyLookUpMap = null;

    /**
     * @brief Constructor for EmergencyAndTowingAssistant.
     */
    private EmergencyAndTowingAssistant() {
        // Empty constructor to hide the implicit public one(SonarQube).
    }

    /**
     * This block is used to populate data.
     */
    static {
        Map<Integer, List<String>> hashMapLookUp = new HashMap<>();
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_AFGAHANISTAN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_AFGAHANISTAN,
                        EmergencyConstants.TOWING_CODE_AFGAHANISTAN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ALBANIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ALBANIA, EmergencyConstants.TOWING_CODE_ALBANIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ALGERIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ALGERIA, EmergencyConstants.TOWING_CODE_ALGERIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_AMERICAN_SAMOA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_AMERICAN_SAMOA,
                        EmergencyConstants.TOWING_CODE_AMERICAN_SAMOA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ANDORRA_SPAIN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ANDORRA_SPAIN,
                        EmergencyConstants.TOWING_CODE_ANDORRA_SPAIN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ANGOLA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ANGOLA,
                        EmergencyConstants.TOWING_CODE_ANGOLA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ANGUILLA_BARBADOS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ANGUILLA_BARBADOS,
                        EmergencyConstants.TOWING_CODE_ANGUILLA_BARBADOS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ANTARCTICA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ANTARCTICA,
                        EmergencyConstants.TOWING_CODE_ANTARCTICA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ANTIGUA_BARBADOS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ANTIGUA_BARBADOS,
                        EmergencyConstants.TOWING_CODE_ANTIGUA_BARBADOS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ARGENTINA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ARGENTINA,
                        EmergencyConstants.TOWING_CODE_ARGENTINA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ARMENIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ARMENIA,
                        EmergencyConstants.TOWING_CODE_ARMENIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ARUBA_BARBADOS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ARUBA_BARBADOS,
                        EmergencyConstants.TOWING_CODE_ARUBA_BARBADOS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_AUSTRALIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_AUSTRALIA,
                        EmergencyConstants.TOWING_CODE_AUSTRALIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_AUSTRALIA_OCEANIA_AUSTRALIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_AUSTRALIA_OCEANIA_AUSTRALIA,
                        EmergencyConstants.TOWING_CODE_AUSTRALIA_OCEANIA_AUSTRALIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_AUSTRIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_AUSTRIA, EmergencyConstants.TOWING_CODE_AUSTRIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_AZERBAIJAN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_AZERBAIJAN, EmergencyConstants.TOWING_CODE_AZERBAIJAN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_AZORES_PORTUGAL,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_AZORES_PORTUGAL,
                        EmergencyConstants.TOWING_CODE_AZORES_PORTUGAL));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BAHAMAS_BARBADOS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BAHAMAS_BARBADOS,
                        EmergencyConstants.TOWING_CODE_BAHAMAS_BARBADOS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BAHRAIN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BAHRAIN, EmergencyConstants.TOWING_CODE_BAHRAIN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BANGLADESH,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BANGLADESH, EmergencyConstants.TOWING_CODE_BANGLADESH));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BARBADOS_ISLANDS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BARBADOS_ISLANDS,
                        EmergencyConstants.TOWING_CODE_BARBADOS_ISLANDS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BELARUS_UKRAINE,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BELARUS_UKRAINE,
                        EmergencyConstants.TOWING_CODE_BELARUS_UKRAINE));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BELGIUM,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BELGIUM, EmergencyConstants.TOWING_CODE_BELGIUM));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BELIZE_BARBADOS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BELIZE_BARBADOS,
                        EmergencyConstants.TOWING_CODE_BELIZE_BARBADOS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BENIN_IVORY_COAST,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BENIN_IVORY_COAST,
                        EmergencyConstants.TOWING_CODE_BENIN_IVORY_COAST));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BERMUDA_BARBADOS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BERMUDA_BARBADOS,
                        EmergencyConstants.TOWING_CODE_BERMUDA_BARBADOS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BHUTAN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BHUTAN, EmergencyConstants.TOWING_CODE_BHUTAN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BOLIVIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BOLIVIA, EmergencyConstants.TOWING_CODE_BOLIVIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BOSNIA_HERZEGOVINA_SERBIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BOSNIA_HERZEGOVINA_SERBIA,
                        EmergencyConstants.TOWING_CODE_BOSNIA_HERZEGOVINA_SERBIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BOTSWANA_SOUTH_AFRICA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BOTSWANA_SOUTH_AFRICA,
                        EmergencyConstants.TOWING_CODE_BOTSWANA_SOUTH_AFRICA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BRAZIL,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BRAZIL,
                        EmergencyConstants.TOWING_CODE_BRAZIL));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BRITISH_INDIA_OCEAN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BRITISH_INDIA_OCEAN,
                        EmergencyConstants.TOWING_CODE_BRITISH_INDIA_OCEAN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BRITISH_VIRGIN_ISLANDS_BARBADOS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BRITISH_VIRGIN_ISLANDS_BARBADOS,
                        EmergencyConstants.TOWING_CODE_BRITISH_VIRGIN_ISLANDS_BARBADOS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BRUNEI,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BRUNEI, EmergencyConstants.TOWING_CODE_BRUNEI));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BULGARIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BULGARIA, EmergencyConstants.TOWING_CODE_BULGARIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BURKINA_FASO_IVORY_COAST,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BURKINA_FASO_IVORY_COAST,
                        EmergencyConstants.TOWING_CODE_BURKINA_FASO_IVORY_COAST));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BURMA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BURMA, EmergencyConstants.TOWING_CODE_BURMA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_BURUNDI,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_BURUNDI, EmergencyConstants.TOWING_CODE_BURUNDI));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_CAMBODIA_KAMPUCHEA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_CAMBODIA_KAMPUCHEA,
                        EmergencyConstants.TOWING_CODE_CAMBODIA_KAMPUCHEA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_CAMEROON,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_CAMEROON, EmergencyConstants.TOWING_CODE_CAMEROON));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_CANADA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_CANADA, EmergencyConstants.TOWING_CODE_CANADA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_CANARY_ISLANDS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_CANARY_ISLANDS,
                        EmergencyConstants.TOWING_CODE_CANARY_ISLANDS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_CAPE_VERDE,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_CAPE_VERDE, EmergencyConstants.TOWING_CODE_CAPE_VERDE));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_CAYMAN_ISLANDS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_CAYMAN_ISLANDS,
                        EmergencyConstants.TOWING_CODE_CAYMAN_ISLANDS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_CENTRAL_AFRICAN_REPUBLIC,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_CENTRAL_AFRICAN_REPUBLIC,
                        EmergencyConstants.TOWING_CODE_CENTRAL_AFRICAN_REPUBLIC));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_CEUTA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_CEUTA, EmergencyConstants.TOWING_CODE_CEUTA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_CHAD,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_CHAD, EmergencyConstants.TOWING_CODE_CHAD));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_CHILE,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_CHILE, EmergencyConstants.TOWING_CODE_CHILE));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_CHINA_MAINLAND,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_CHINA_MAINLAND,
                        EmergencyConstants.TOWING_CODE_CHINA_MAINLAND));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_COLOMBIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_COLOMBIA, EmergencyConstants.TOWING_CODE_COLOMBIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_COMOROS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_COMOROS, EmergencyConstants.TOWING_CODE_COMOROS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_CONGO,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_CONGO, EmergencyConstants.TOWING_CODE_CONGO));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_COSTA_RICA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_COSTA_RICA, EmergencyConstants.TOWING_CODE_COSTA_RICA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_CROATIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_CROATIA, EmergencyConstants.TOWING_CODE_CROATIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_CUBA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_CUBA, EmergencyConstants.TOWING_CODE_CUBA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_CYPRUS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_CYPRUS, EmergencyConstants.TOWING_CODE_CYPRUS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_CZECH_REPUBLIC,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_CZECH_REPUBLIC,
                        EmergencyConstants.TOWING_CODE_CZECH_REPUBLIC));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_DENMARK,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_DENMARK, EmergencyConstants.TOWING_CODE_DENMARK));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_DJIBOUTI,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_DJIBOUTI, EmergencyConstants.TOWING_CODE_DJIBOUTI));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_DOMINICA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_DOMINICA, EmergencyConstants.TOWING_CODE_DOMINICA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_DOMINICAN_REPUBLIC,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_DOMINICAN_REPUBLIC,
                        EmergencyConstants.TOWING_CODE_DOMINICAN_REPUBLIC));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ECUADOR,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ECUADOR, EmergencyConstants.TOWING_CODE_ECUADOR));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_EGYPT,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_EGYPT, EmergencyConstants.TOWING_CODE_EGYPT));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_EL_SALVADOR,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_EL_SALVADOR,
                        EmergencyConstants.TOWING_CODE_EL_SALVADOR));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_EQUATORIAL_GUINEA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_EQUATORIAL_GUINEA,
                        EmergencyConstants.TOWING_CODE_EQUATORIAL_GUINEA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ERITREA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ERITREA, EmergencyConstants.TOWING_CODE_ERITREA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ESTONIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ESTONIA, EmergencyConstants.TOWING_CODE_ESTONIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ETHOPIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ETHOPIA, EmergencyConstants.TOWING_CODE_ETHOPIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_FAROE_ISLANDS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_FAROE_ISLANDS,
                        EmergencyConstants.TOWING_CODE_FAROE_ISLANDS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_FALKLAND_ISLANDS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_FALKLAND_ISLANDS,
                        EmergencyConstants.TOWING_CODE_FALKLAND_ISLANDS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_FIJI,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_FIJI, EmergencyConstants.TOWING_CODE_FIJI));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_FINLAND,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_FINLAND, EmergencyConstants.TOWING_CODE_FINLAND));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_FRANCE,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_FRANCE, EmergencyConstants.TOWING_CODE_FRANCE));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_FRENCH_GUIANA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_FRENCH_GUIANA,
                        EmergencyConstants.TOWING_CODE_FRENCH_GUIANA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_FRENCH_POLYNESIA_TAHITI,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_FRENCH_POLYNESIA_TAHITI,
                        EmergencyConstants.TOWING_CODE_FRENCH_POLYNESIA_TAHITI));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_GABON,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_GABON, EmergencyConstants.TOWING_CODE_GABON));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_GAMBIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_GAMBIA, EmergencyConstants.TOWING_CODE_GAMBIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_GEORGIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_GEORGIA, EmergencyConstants.TOWING_CODE_GEORGIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_GERMANY,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_GERMANY, EmergencyConstants.TOWING_CODE_GERMANY));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_GHANA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_GHANA, EmergencyConstants.TOWING_CODE_GHANA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_GIBRALTAR,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_GIBRALTAR, EmergencyConstants.TOWING_CODE_GIBRALTAR));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_GREECE,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_GREECE, EmergencyConstants.TOWING_CODE_GREECE));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_GREENLAND,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_GREENLAND, EmergencyConstants.TOWING_CODE_GREENLAND));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_GRENADA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_GRENADA, EmergencyConstants.TOWING_CODE_GRENADA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_GUADELOUPE,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_GUADELOUPE, EmergencyConstants.TOWING_CODE_GUADELOUPE));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_GUAM,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_GUAM, EmergencyConstants.TOWING_CODE_GUAM));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_GUATEMALA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_GUATEMALA, EmergencyConstants.TOWING_CODE_GUATEMALA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_GUINEA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_GUINEA, EmergencyConstants.TOWING_CODE_GUINEA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_GUINEA_BISSAU,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_GUINEA_BISSAU,
                        EmergencyConstants.TOWING_CODE_GUINEA_BISSAU));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_GUYANA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_GUYANA, EmergencyConstants.TOWING_CODE_GUYANA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_HAITI,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_HAITI, EmergencyConstants.TOWING_CODE_HAITI));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_HONDURAS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_HONDURAS, EmergencyConstants.TOWING_CODE_HONDURAS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_HONG_KONG,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_HONG_KONG, EmergencyConstants.TOWING_CODE_HONG_KONG));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_HUNGARY,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_HUNGARY, EmergencyConstants.TOWING_CODE_HUNGARY));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ICELAND,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ICELAND, EmergencyConstants.TOWING_CODE_ICELAND));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_INDIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_INDIA, EmergencyConstants.TOWING_CODE_INDIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_INDONESIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_INDONESIA, EmergencyConstants.TOWING_CODE_INDONESIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_IRAN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_IRAN, EmergencyConstants.TOWING_CODE_IRAN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_IRAQ,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_IRAQ, EmergencyConstants.TOWING_CODE_IRAQ));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_IRELAND,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_IRELAND, EmergencyConstants.TOWING_CODE_IRELAND));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ISRAEL,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ISRAEL, EmergencyConstants.TOWING_CODE_ISRAEL));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ITALY,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ITALY, EmergencyConstants.TOWING_CODE_ITALY));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_IVORY_COAST,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_IVORY_COAST,
                        EmergencyConstants.TOWING_CODE_IVORY_COAST));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_JAMAICA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_JAMAICA, EmergencyConstants.TOWING_CODE_JAMAICA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_JAPAN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_JAPAN, EmergencyConstants.TOWING_CODE_JAPAN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_JORDAN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_JORDAN, EmergencyConstants.TOWING_CODE_JORDAN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_KAZAKHSTAN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_KAZAKHSTAN, EmergencyConstants.TOWING_CODE_KAZAKHSTAN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_KENYA_SOUTH_AFRICA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_KENYA_SOUTH_AFRICA,
                        EmergencyConstants.TOWING_CODE_KENYA_SOUTH_AFRICA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_KIRIBATI_GILBERT,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_KIRIBATI_GILBERT,
                        EmergencyConstants.TOWING_CODE_KIRIBATI_GILBERT));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_KUWAIT,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_KUWAIT, EmergencyConstants.TOWING_CODE_KUWAIT));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_KYRGHYSTAN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_KYRGHYSTAN, EmergencyConstants.TOWING_CODE_KYRGHYSTAN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_LAOS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_LAOS, EmergencyConstants.TOWING_CODE_LAOS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_LATVIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_LATVIA, EmergencyConstants.TOWING_CODE_LATVIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_LEBANON,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_LEBANON, EmergencyConstants.TOWING_CODE_LEBANON));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_LESOTHO_SOUTH_AFRICA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_LESOTHO_SOUTH_AFRICA,
                        EmergencyConstants.TOWING_CODE_LESOTHO_SOUTH_AFRICA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_LIBERIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_LIBERIA, EmergencyConstants.TOWING_CODE_LIBERIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_LIBYA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_LIBYA, EmergencyConstants.TOWING_CODE_LIBYA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_LIECHTENSTEIN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_LIECHTENSTEIN,
                        EmergencyConstants.TOWING_CODE_LIECHTENSTEIN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_LITHUANIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_LITHUANIA, EmergencyConstants.TOWING_CODE_LITHUANIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_LUXEMBOURG,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_LUXEMBOURG, EmergencyConstants.TOWING_CODE_LUXEMBOURG));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MACAO,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MACAO, EmergencyConstants.TOWING_CODE_MACAO));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MACEDONIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MACEDONIA, EmergencyConstants.TOWING_CODE_MACEDONIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MADAGASCAR,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MADAGASCAR, EmergencyConstants.TOWING_CODE_MADAGASCAR));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MALAWI_SOUTH_AFRICA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MALAWI_SOUTH_AFRICA,
                        EmergencyConstants.TOWING_CODE_MALAWI_SOUTH_AFRICA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MALAYSIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MALAYSIA, EmergencyConstants.TOWING_CODE_MALAYSIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MALDIVES,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MALDIVES, EmergencyConstants.TOWING_CODE_MALDIVES));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MALI,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MALI, EmergencyConstants.TOWING_CODE_MALI));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MALTA_GOZO,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MALTA_GOZO, EmergencyConstants.TOWING_CODE_MALTA_GOZO));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MARSHALL_ISLANDS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MARSHALL_ISLANDS,
                        EmergencyConstants.TOWING_CODE_MARSHALL_ISLANDS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MARTINIQUE,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MARTINIQUE, EmergencyConstants.TOWING_CODE_MARTINIQUE));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MAURITANIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MAURITANIA, EmergencyConstants.TOWING_CODE_MAURITANIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MAURITIUS_SOUTH_AFRICA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MAURITIUS_SOUTH_AFRICA,
                        EmergencyConstants.TOWING_CODE_MAURITIUS_SOUTH_AFRICA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MAYOTTE,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MAYOTTE, EmergencyConstants.TOWING_CODE_MAYOTTE));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MEXICO,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MEXICO, EmergencyConstants.TOWING_CODE_MEXICO));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MICRONESIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MICRONESIA, EmergencyConstants.TOWING_CODE_MICRONESIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MOLDOVA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MOLDOVA, EmergencyConstants.TOWING_CODE_MOLDOVA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MONACO,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MONACO, EmergencyConstants.TOWING_CODE_MONACO));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MONGOLIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MONGOLIA, EmergencyConstants.TOWING_CODE_MONGOLIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MONTENEGRO,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MONTENEGRO,
                        EmergencyConstants.TOWING_CODE_MONTENEGRO));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MOROCCO,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MOROCCO, EmergencyConstants.TOWING_CODE_MOROCCO));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_MOZAMBIQUE_SOUTH_AFRICA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_MOZAMBIQUE_SOUTH_AFRICA,
                        EmergencyConstants.TOWING_CODE_MOZAMBIQUE_SOUTH_AFRICA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_NAMBIA_SOUTH_AFRICA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_NAMBIA_SOUTH_AFRICA,
                        EmergencyConstants.TOWING_CODE_NAMBIA_SOUTH_AFRICA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_NAURU,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_NAURU, EmergencyConstants.TOWING_CODE_NAURU));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_NEPAL,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_NEPAL, EmergencyConstants.TOWING_CODE_NEPAL));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_NETHERLANDS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_NETHERLANDS,
                        EmergencyConstants.TOWING_CODE_NETHERLANDS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_NETHERLANDS_ANTILLES_CURACAO,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_NETHERLANDS_ANTILLES_CURACAO,
                        EmergencyConstants.TOWING_CODE_NETHERLANDS_ANTILLES_CURACAO));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_NEW_CALEDONIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_NEW_CALEDONIA,
                        EmergencyConstants.TOWING_CODE_NEW_CALEDONIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_NEW_ZEALAND,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_NEW_ZEALAND,
                        EmergencyConstants.TOWING_CODE_NEW_ZEALAND));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_NICARAGUA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_NICARAGUA,
                        EmergencyConstants.TOWING_CODE_NICARAGUA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_NIGER,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_NIGER,
                        EmergencyConstants.TOWING_CODE_NIGER));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_NIGERIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_NIGERIA,
                        EmergencyConstants.TOWING_CODE_NIGERIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_NORTH_KOREA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_NORTH_KOREA,
                        EmergencyConstants.TOWING_CODE_NORTH_KOREA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_NORWAY,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_NORWAY, EmergencyConstants.TOWING_CODE_NORWAY));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_OMAN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_OMAN, EmergencyConstants.TOWING_CODE_OMAN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_PAKISTAN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_PAKISTAN, EmergencyConstants.TOWING_CODE_PAKISTAN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_PANAMA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_PANAMA, EmergencyConstants.TOWING_CODE_PANAMA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_PAPUA_NEW_GUINEA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_PAPUA_NEW_GUINEA,
                        EmergencyConstants.TOWING_CODE_PAPUA_NEW_GUINEA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_PARAGUAY,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_PARAGUAY, EmergencyConstants.TOWING_CODE_PARAGUAY));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_PERU,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_PERU, EmergencyConstants.TOWING_CODE_PERU));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_PHILIPPINES,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_PHILIPPINES,
                        EmergencyConstants.TOWING_CODE_PHILIPPINES));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_PITCAIRN_ISLANDS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_PITCAIRN_ISLANDS,
                        EmergencyConstants.TOWING_CODE_PITCAIRN_ISLANDS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_POLAND,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_POLAND, EmergencyConstants.TOWING_CODE_POLAND));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_PORTUGAL,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_PORTUGAL, EmergencyConstants.TOWING_CODE_PORTUGAL));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_PUERTO_RICO,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_PUERTO_RICO,
                        EmergencyConstants.TOWING_CODE_PUERTO_RICO));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_QATAR,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_QATAR, EmergencyConstants.TOWING_CODE_QATAR));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_REPUBLIC_OF_SOUTH_SUDAN_WAS_SOUTH_SUDAN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_REPUBLIC_OF_SOUTH_SUDAN_WAS_SOUTH_SUDAN,
                        EmergencyConstants.TOWING_CODE_REPUBLIC_OF_SOUTH_SUDAN_WAS_SOUTH_SUDAN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_REUNION,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_REUNION, EmergencyConstants.TOWING_CODE_REUNION));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ROMANIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ROMANIA, EmergencyConstants.TOWING_CODE_ROMANIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_RUSSIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_RUSSIA, EmergencyConstants.TOWING_CODE_RUSSIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_RWANDA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_RWANDA, EmergencyConstants.TOWING_CODE_RWANDA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SAO_TOME,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SAO_TOME, EmergencyConstants.TOWING_CODE_SAO_TOME));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SAUDI_ARABIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SAUDI_ARABIA,
                        EmergencyConstants.TOWING_CODE_SAUDI_ARABIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SENEGAL,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SENEGAL, EmergencyConstants.TOWING_CODE_SENEGAL));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SERBIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SERBIA, EmergencyConstants.TOWING_CODE_SERBIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SEYCHELLES,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SEYCHELLES, EmergencyConstants.TOWING_CODE_SEYCHELLES));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SIERRA_LEONE,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SIERRA_LEONE,
                        EmergencyConstants.TOWING_CODE_SIERRA_LEONE));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SINGAPORE,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SINGAPORE, EmergencyConstants.TOWING_CODE_SINGAPORE));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SLOVAKIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SLOVAKIA, EmergencyConstants.TOWING_CODE_SLOVAKIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SLOVENIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SLOVENIA, EmergencyConstants.TOWING_CODE_SLOVENIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SOLOMON_ISLANDS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SOLOMON_ISLANDS,
                        EmergencyConstants.TOWING_CODE_SOLOMON_ISLANDS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SOMALIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SOMALIA, EmergencyConstants.TOWING_CODE_SOMALIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SOUTH_AFRICA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SOUTH_AFRICA,
                        EmergencyConstants.TOWING_CODE_SOUTH_AFRICA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SOUTH_KOREA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SOUTH_KOREA,
                        EmergencyConstants.TOWING_CODE_SOUTH_KOREA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SPAIN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SPAIN, EmergencyConstants.TOWING_CODE_SPAIN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SRI_LANKA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SRI_LANKA, EmergencyConstants.TOWING_CODE_SRI_LANKA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ST_HELENA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ST_HELENA,
                        EmergencyConstants.TOWING_CODE_ST_HELENA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ST_KITTS_AND_NEVIS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ST_KITTS_AND_NEVIS,
                        EmergencyConstants.TOWING_CODE_ST_KITTS_AND_NEVIS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ST_LUCIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ST_LUCIA, EmergencyConstants.TOWING_CODE_ST_LUCIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ST_PIERRE_MIQUELON,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ST_PIERRE_MIQUELON,
                        EmergencyConstants.TOWING_CODE_ST_PIERRE_MIQUELON));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ST_THOMAS_U_S_VIRGIN_ISLANDS,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ST_THOMAS_U_S_VIRGIN_ISLANDS,
                        EmergencyConstants.TOWING_CODE_ST_THOMAS_U_S_VIRGIN_ISLANDS));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ST_VINCENT,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ST_VINCENT, EmergencyConstants.TOWING_CODE_ST_VINCENT));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SUDAN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SUDAN, EmergencyConstants.TOWING_CODE_SUDAN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SURINAME,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SURINAME, EmergencyConstants.TOWING_CODE_SURINAME));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SWAZILAND,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SWAZILAND, EmergencyConstants.TOWING_CODE_SWAZILAND));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SWEDEN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SWEDEN, EmergencyConstants.TOWING_CODE_SWEDEN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SWITZERLAND,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SWITZERLAND,
                        EmergencyConstants.TOWING_CODE_SWITZERLAND));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_SYRIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_SYRIA, EmergencyConstants.TOWING_CODE_SYRIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_TAIWAN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_TAIWAN, EmergencyConstants.TOWING_CODE_TAIWAN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_TAJIKISTAN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_TAJIKISTAN, EmergencyConstants.TOWING_CODE_TAJIKISTAN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_TANZANIA_SOUTH_AFRICA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_TANZANIA_SOUTH_AFRICA,
                        EmergencyConstants.TOWING_CODE_TANZANIA_SOUTH_AFRICA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_THAILAND,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_THAILAND, EmergencyConstants.TOWING_CODE_THAILAND));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_TIMOR_LESTE_INDONESIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_TIMOR_LESTE_INDONESIA,
                        EmergencyConstants.TOWING_CODE_TIMOR_LESTE_INDONESIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_TOGO,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_TOGO, EmergencyConstants.TOWING_CODE_TOGO));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_TONGA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_TONGA, EmergencyConstants.TOWING_CODE_TONGA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_TRINIDAD_TOBAGO,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_TRINIDAD_TOBAGO,
                        EmergencyConstants.TOWING_CODE_TRINIDAD_TOBAGO));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_TUNISIA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_TUNISIA, EmergencyConstants.TOWING_CODE_TUNISIA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_TURKEY,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_TURKEY, EmergencyConstants.TOWING_CODE_TURKEY));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_TURKMENISTAN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_TURKMENISTAN,
                        EmergencyConstants.TOWING_CODE_TURKMENISTAN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_TURKS_CAICOS_ISLAND,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_TURKS_CAICOS_ISLAND,
                        EmergencyConstants.TOWING_CODE_TURKS_CAICOS_ISLAND));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_TUVALU,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_TUVALU, EmergencyConstants.TOWING_CODE_TUVALU));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_UGANDA_SOUTH_AFRICA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_UGANDA_SOUTH_AFRICA,
                        EmergencyConstants.TOWING_CODE_UGANDA_SOUTH_AFRICA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_UKRAINE,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_UKRAINE, EmergencyConstants.TOWING_CODE_UKRAINE));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_UNITED_ARAB_EMIRATES,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_UNITED_ARAB_EMIRATES,
                        EmergencyConstants.TOWING_CODE_UNITED_ARAB_EMIRATES));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_UNITED_KINGDOM,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_UNITED_KINGDOM,
                        EmergencyConstants.TOWING_CODE_UNITED_KINGDOM));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_UNITED_SATES_OF_AMERICA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_UNITED_STATES_OF_AMERICA,
                        EmergencyConstants.TOWING_CODE_UNITED_STATES_OF_AMERICA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_URUGUAY,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_URUGUAY, EmergencyConstants.TOWING_CODE_URUGUAY));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_UZBEKISTAN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_UZBEKISTAN,
                        EmergencyConstants.TOWING_CODE_UZBEKISTAN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_VANUATU,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_VANUATU, EmergencyConstants.TOWING_CODE_VANUATU));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_VATICAN_CITY,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_VATICAN_CITY,
                        EmergencyConstants.TOWING_CODE_VATICAN_CITY));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_VENEZUELA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_VENEZUELA, EmergencyConstants.TOWING_CODE_VENEZUELA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_VIETNAM,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_VIETNAM, EmergencyConstants.TOWING_CODE_VIETNAM));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_WALLIS_FUTUNA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_WALLIS_FUTUNA,
                        EmergencyConstants.TOWING_CODE_WALLIS_FUTUNA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_WESTERN_SAMOA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_WESTERN_SAMOA,
                        EmergencyConstants.TOWING_CODE_WESTERN_SAMOA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_WORLD,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_WORLD, EmergencyConstants.TOWING_CODE_WORLD));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_YEMEN,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_YEMEN, EmergencyConstants.TOWING_CODE_YEMEN));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ZAIRE,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ZAIRE, EmergencyConstants.TOWING_CODE_ZAIRE));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ZAMBIA_SOUTH_AFRICA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ZAMBIA_SOUTH_AFRICA,
                        EmergencyConstants.TOWING_CODE_ZAMBIA_SOUTH_AFRICA));
        hashMapLookUp.put(EmergencyConstants.COUNTRY_CODE_ZIMBABWE_SOUTH_AFRICA,
                Arrays.asList(EmergencyConstants.EMERGENCY_CODE_ZIMBABWE_SOUTH_AFRICA,
                        EmergencyConstants.TOWING_CODE_ZIMBABWE_SOUTH_AFRICA));

        sEmergencyLookUpMap = Collections.unmodifiableMap(hashMapLookUp);
    }

    /**
     * @brief This method is used to get corresponding emergency numbers for a given country code.
     * @param countryCode : represents the country code.
     * @return List : return as list of strings.
     */
    public static List<String> getEmergencyNumbers(int countryCode) {
        TraceLog.exitLog();
        List<String> stringList = null;
        if (countryCode >= PhoneServiceConstants.ARRAY_INDEX_ZERO) {
            stringList = sEmergencyLookUpMap.get(countryCode);
            if (stringList != null) {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_EMERGENCY_NUMBERS, stringList.size(),
                        "EmergencyNumbers :: " + stringList.toString());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "EmergencyNumbers :: " + stringList.toString());
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.EATA_GEN_STRING_LIST_NULL);
            }
        }
        TraceLog.exitLog();
        return stringList;
    }
}
