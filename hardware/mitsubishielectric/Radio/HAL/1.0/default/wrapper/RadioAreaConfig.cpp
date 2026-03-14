///
/// @file		RadioAreaConfig.cpp
/// @brief		RadioAreaConfig class source file
/// @author		K.Nagaoka
/// @date		2019/04/16
/// @version	(version, date, revision author, revision content)
/// @version	0.00,	2019/04/16,	K.Nagaoka,	Initial version
/// @internal
/// COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
///

// ***************************************************************************
// Include definition
// ***************************************************************************

#include "RadioAreaConfig.h"


// ***************************************************************************
// Name space definition
// ***************************************************************************

namespace android {
namespace hardware {
namespace broadcastradio {
namespace melco {
namespace V1_0 {
namespace implementation {



// ***************************************************************************
// Constant definition (as for declaration a header file)
// ***************************************************************************


/// @~english	@brief	Market config table
/// @~japanese	@brief	市場構成テーブル
/// @~
const T_MARKET_CONF	RadioAreaConfig::CT_MARKET_CONF[E_AREA_CONF_MARKET_NUM] = {
	// North America
	// AM min.	AM max.	AM Seek	AM Manual	FM min.	FM max.	FM Seek	FM Manual
	//					step	step						step	step
	{	530,	1710,	10,		10,			87700,	107900,	200,	200,
	//  RDS		PI		PS		AF		TA		PTY		PTY31	RT		EON
		true,	true,	true,	false,	true,	true,	true,	true,	true,
	//  Mono	Analog	Digital	RegAF	DAB imp	FM imp	DAB exp	FM exp
		false,	false,	false,	true,	false,	false,	false,	false,
	//  FMBack  DAB
		false,  false	},

	// Europe
	// AM min.	AM max.	AM Seek	AM Manual	FM min.	FM max.	FM Seek	FM Manual
	//					step	step						step	step
	{	531,	1611,	9,		9,			87500,	108000,	100,	50,
	//  RDS		PI		PS		AF		TA		PTY		PTY31	RT		EON
		true,	true,	true,	true,	true,	true,	true,	true,	true,
	//  Mono	Analog	Digital	RegAF	DAB imp	FM imp	DAB exp	FM exp
		false,	false,	false,	true,	true,	true,	true,	true,
	//  FMBack  DAB
		false,  false	},

	// South America
	// AM min.	AM max.	AM Seek	AM Manual	FM min.	FM max.	FM Seek	FM Manual
	//					step	step						step	step
	{	530,	1710,	10,		10,			87500,	108000,	200,	100,
	//  RDS		PI		PS		AF		TA		PTY		PTY31	RT		EON
		true,	true,	true,	false,	true,	true,	false,	true,	true,
	//  Mono	Analog	Digital	RegAF	DAB imp	FM imp	DAB exp	FM exp
		false,	false,	false,	false,	false,	false,	false,	false,
	//  FMBack  DAB
		false,  false	},

	// Australia
	// AM min.	AM max.	AM Seek	AM Manual	FM min.	FM max.	FM Seek	FM Manual
	//					step	step						step	step
	{	531,	1701,	9,		9,			87500,	108000,	100,	100,
	//  RDS		PI		PS		AF		TA		PTY		PTY31	RT		EON
		true,	true,	true,	true,	true,	true,	true,	true,	true,
	//  Mono	Analog	Digital	RegAF	DAB imp	FM imp	DAB exp	FM exp
		false,	false,	false,	true,	false,	false,	false,	false,
	//  FMBack  DAB
		false,  false	},

	// ROW
	// AM min.	AM max.	AM Seek	AM Manual	FM min.	FM max.	FM Seek	FM Manual
	//					step	step						step	step
	{	531,	1602,	9,		9,			87500,	108000,	100,	100,
	//  RDS		PI		PS		AF		TA		PTY		PTY31	RT		EON
		true,	true,	true,	false,	true,	true,	true,	true,	true,
	//  Mono	Analog	Digital	RegAF	DAB imp	FM imp	DAB exp	FM exp
		false,	false,	false,	false,	false,	false,	false,	false,
	//  FMBack  DAB
		false,  false	},

	// Japan
	// AM min.	AM max.	AM Seek	AM Manual	FM min.	FM max.	FM Seek	FM Manual
	//					step	step						step	step
	{	522,	1629,	9,		9,			76000,	95000,	100,	100,
	//  RDS		PI		PS		AF		TA		PTY		PTY31	RT		EON
		false,	false,	false,	false,	true,	false,	false,	false,	true,
	//  Mono	Analog	Digital	RegAF	DAB imp	FM imp	DAB exp	FM exp
		false,	false,	false,	false,	false,	false,	false,	false,
	//  FMBack  DAB
		false,  false	},

	// South Korea
	// AM min.	AM max.	AM Seek	AM Manual	FM min.	FM max.	FM Seek	FM Manual
	//					step	step						step	step
	{	531,	1602,	9,		9,			87500,	108000,	100,	100,
	//  RDS		PI		PS		AF		TA		PTY		PTY31	RT		EON
		false,	false,	false,	false,	true,	false,	false,	false,	true,
	//  Mono	Analog	Digital	RegAF	DAB imp	FM imp	DAB exp	FM exp
		false,	false,	false,	false,	false,	false,	false,	false,
	//  FMBack  DAB
		false,  false	},

	// China
	// AM min.	AM max.	AM Seek	AM Manual	FM min.	FM max.	FM Seek	FM Manual
	//					step	step						step	step
	{	531,	1629,	9,		9,			87500,	108000,	100,	100,
	//  RDS		PI		PS		AF		TA		PTY		PTY31	RT		EON
		false,	false,	false,	false,	true,	false,	false,	false,	true,
	//  Mono	Analog	Digital	RegAF	DAB imp	FM imp	DAB exp	FM exp
		false,	false,	false,	false,	false,	false,	false,	false,
	//  FMBack  DAB
		false,  false	},

	// Brazil
	// AM min.	AM max.	AM Seek	AM Manual	FM min.	FM max.	FM Seek	FM Manual
	//					step	step						step	step
	{	530,	1710,	10,		10,			76000,	108000,	100,	100,
	//  RDS		PI		PS		AF		TA		PTY		PTY31	RT		EON
		true,	true,	true,	false,	true,	true,	true,	true,	true,
	//  Mono	Analog	Digital	RegAF	DAB imp	FM imp	DAB exp	FM exp
		false,	false,	false,	false,	false,	false,	false,	false,
	//  FMBack  DAB
		false,  false	},
};

/// @~english	@brief	Country config table
/// @~japanese	@brief	国構成テーブル
/// @~
const E_AREA_CONF_MARKET RadioAreaConfig::CT_COUNTRY_CONF[C_COUNTRY_CODE_MAX] = {
	E_AREA_CONF_MARKET_RO,	// 0	WORLD
	E_AREA_CONF_MARKET_RO,	// 1	AFGAHANISTAN
	E_AREA_CONF_MARKET_NA,	// 2	United States of America
	E_AREA_CONF_MARKET_RO,	// 3	ALGERIA
	E_AREA_CONF_MARKET_NA,	// 4	CANADA
	E_AREA_CONF_MARKET_EU,	// 5	UNITED KINGDOM
	E_AREA_CONF_MARKET_JP,	// 6	JAPAN
	E_AREA_CONF_MARKET_EU,	// 7	GERMANY
	E_AREA_CONF_MARKET_EU,	// 8	SWITZERLAND
	E_AREA_CONF_MARKET_RO,	// 9	MALAYSIA
	E_AREA_CONF_MARKET_AU,	// 10	AUSTRALIA
	E_AREA_CONF_MARKET_RO,	// 11	INDONESIA
	E_AREA_CONF_MARKET_NA,	// 12	ARUBA (Barbados)
	E_AREA_CONF_MARKET_SA,	// 13	VENEZUELA
	E_AREA_CONF_MARKET_NA,	// 14	MEXICO
	E_AREA_CONF_MARKET_BR,	// 15	BRAZIL
	E_AREA_CONF_MARKET_CH,	// 16	CHINA MAINLAND
	E_AREA_CONF_MARKET_RO,	// 17	EGYPT
	E_AREA_CONF_MARKET_RO,	// 18	BAHRAIN
	E_AREA_CONF_MARKET_NA,	// 19	BARBADOS & ISLANDS
	E_AREA_CONF_MARKET_EU,	// 20	BELARUS (Ukraine)
	E_AREA_CONF_MARKET_EU,	// 21	BELGIUM
	E_AREA_CONF_MARKET_NA,	// 22	BELIZE (Barbados)
	E_AREA_CONF_MARKET_RO,	// 23	BENIN (Ivory Coast)
	E_AREA_CONF_MARKET_NA,	// 24	BERMUDA (Barbados)
	E_AREA_CONF_MARKET_SA,	// 25	BOLIVIA
	E_AREA_CONF_MARKET_EU,	// 26	BOSNIA-HERZEGOVINA (Serbia)
	E_AREA_CONF_MARKET_EU,	// 27	BOTSWANA (South Africa)
	E_AREA_CONF_MARKET_RO,	// 28	AZERBAIJAN
	E_AREA_CONF_MARKET_RO,	// 29	BRITISH INDIA OCEAN
	E_AREA_CONF_MARKET_NA,	// 30	BRITISH VIRGIN ISLANDS (Barbados)
	E_AREA_CONF_MARKET_RO,	// 31	BRUNEI
	E_AREA_CONF_MARKET_EU,	// 32	BULGARIA
	E_AREA_CONF_MARKET_RO,	// 33	BURKINA FASO (Ivory Coast)
	E_AREA_CONF_MARKET_RO,	// 34	BURMA
	E_AREA_CONF_MARKET_RO,	// 35	BURUNDI
	E_AREA_CONF_MARKET_RO,	// 36	BHUTAN
	E_AREA_CONF_MARKET_RO,	// 37	CAMBODIA/KAMPUCHEA
	E_AREA_CONF_MARKET_RO,	// 38	CAMEROON
	E_AREA_CONF_MARKET_RO,	// 39	AMERICAN SAMOA
	E_AREA_CONF_MARKET_RO,	// 40	CANARY ISLANDS
	E_AREA_CONF_MARKET_RO,	// 41	CAPE VERDE
	E_AREA_CONF_MARKET_NA,	// 42	CAYMAN ISLANDS
	E_AREA_CONF_MARKET_RO,	// 43	CENTRAL AFRICAN REPUBLIC
	E_AREA_CONF_MARKET_RO,	// 44	CHAD
	E_AREA_CONF_MARKET_SA,	// 45	CHILE
	E_AREA_CONF_MARKET_EU,	// 46	AZORES (Portugal)
	E_AREA_CONF_MARKET_SA,	// 47	COLOMBIA
	E_AREA_CONF_MARKET_RO,	// 48	COMOROS
	E_AREA_CONF_MARKET_RO,	// 49	CONGO
	E_AREA_CONF_MARKET_SA,	// 50	COSTA RICA
	E_AREA_CONF_MARKET_EU,	// 51	CROATIA
	E_AREA_CONF_MARKET_NA,	// 52	CUBA
	E_AREA_CONF_MARKET_RO,	// 53	CUETA
	E_AREA_CONF_MARKET_EU,	// 54	CYPRUS
	E_AREA_CONF_MARKET_EU,	// 55	CZECH. REPUBLIC
	E_AREA_CONF_MARKET_EU,	// 56	DENMARK
	E_AREA_CONF_MARKET_NA,	// 58	DOMINICA
	E_AREA_CONF_MARKET_SA,	// 59	DOMINICAN REPUBLIC
	E_AREA_CONF_MARKET_SA,	// 60	ECUADOR
	E_AREA_CONF_MARKET_NA,	// 61	BAHAMAS (Barbados)
	E_AREA_CONF_MARKET_SA,	// 62	EL SALVADOR
	E_AREA_CONF_MARKET_RO,	// 63	EQUATORIAL GUINEA
	E_AREA_CONF_MARKET_RO,	// 64	ERITREA
	E_AREA_CONF_MARKET_EU,	// 65	ESTONIA
	E_AREA_CONF_MARKET_RO,	// 66	ETHOPIA
	E_AREA_CONF_MARKET_RO,	// 67	FAROE ISLANDS
	E_AREA_CONF_MARKET_RO,	// 68	FAUKLAND ISLANDS
	E_AREA_CONF_MARKET_EU,	// 69	FIJI
	E_AREA_CONF_MARKET_EU,	// 70	FINLAND
	E_AREA_CONF_MARKET_EU,	// 71	FRANCE
	E_AREA_CONF_MARKET_RO,	// 72	FRENCH GUIANA
	E_AREA_CONF_MARKET_RO,	// 73	FRENCH POLYNESIA / TAHITI
	E_AREA_CONF_MARKET_RO,	// 74	GABON
	E_AREA_CONF_MARKET_RO,	// 75	GAMBIA
	E_AREA_CONF_MARKET_EU,	// 76	GEORGIA
	E_AREA_CONF_MARKET_NA,	// 77	ANGUILLA (Barbados)
	E_AREA_CONF_MARKET_RO,	// 78	GHANA
	E_AREA_CONF_MARKET_EU,	// 79	GIBRALTAR
	E_AREA_CONF_MARKET_EU,	// 80	GREECE
	E_AREA_CONF_MARKET_EU,	// 81	GREENLAND
	E_AREA_CONF_MARKET_NA,	// 82	GRENADA
	E_AREA_CONF_MARKET_RO,	// 83	GUADELOUPE
	E_AREA_CONF_MARKET_NA,	// 84	GUAM
	E_AREA_CONF_MARKET_SA,	// 85	GUATEMALA
	E_AREA_CONF_MARKET_RO,	// 86	GUINEA
	E_AREA_CONF_MARKET_RO,	// 87	GUINEA - BISSAU
	E_AREA_CONF_MARKET_SA,	// 88	GUYANA
	E_AREA_CONF_MARKET_NA,	// 89	HAITI
	E_AREA_CONF_MARKET_SA,	// 90	HONDURAS
	E_AREA_CONF_MARKET_CH,	// 91	HONG KONG
	E_AREA_CONF_MARKET_EU,	// 92	HUNGARY
	E_AREA_CONF_MARKET_EU,	// 93	ICELAND
	E_AREA_CONF_MARKET_RO,	// 94	INDIA
	E_AREA_CONF_MARKET_RO,	// 95	ARMENIA
	E_AREA_CONF_MARKET_RO,	// 96	IRAN
	E_AREA_CONF_MARKET_RO,	// 97	IRAQ
	E_AREA_CONF_MARKET_EU,	// 98	IRELAND
	E_AREA_CONF_MARKET_RO,	// 99	ISRAEL
	E_AREA_CONF_MARKET_EU,	// 100	ITALY
	E_AREA_CONF_MARKET_RO,	// 101	IVORY COAST
	E_AREA_CONF_MARKET_NA,	// 102	JAMAICA
	E_AREA_CONF_MARKET_RO,	// 103	ANGOLA
	E_AREA_CONF_MARKET_RO,	// 104	JORDAN
	E_AREA_CONF_MARKET_EU,	// 105	KAZAKHSTAN
	E_AREA_CONF_MARKET_RO,	// 106	KENYA (South Africa)
	E_AREA_CONF_MARKET_RO,	// 107	KIRIBATI/GILBERT
	E_AREA_CONF_MARKET_RO,	// 108	KUWAIT
	E_AREA_CONF_MARKET_EU,	// 109	KYRGHYSTAN
	E_AREA_CONF_MARKET_RO,	// 110	LAOS
	E_AREA_CONF_MARKET_EU,	// 111	LATVIA
	E_AREA_CONF_MARKET_RO,	// 112	LEBANON
	E_AREA_CONF_MARKET_EU,	// 113	LESOTHO (South Africa)
	E_AREA_CONF_MARKET_RO,	// 114	LIBERIA
	E_AREA_CONF_MARKET_RO,	// 115	LIBYA
	E_AREA_CONF_MARKET_EU,	// 116	LITHUANIA
	E_AREA_CONF_MARKET_CH,	// 117	MACAO
	E_AREA_CONF_MARKET_RO,	// 118	MALAGASY/MADASGAR
	E_AREA_CONF_MARKET_RO,	// 119	MALAWI (South Africa)
	E_AREA_CONF_MARKET_NA,	// 120	ANTIGUA (Barbados)
	E_AREA_CONF_MARKET_RO,	// 121	MALDIVES
	E_AREA_CONF_MARKET_RO,	// 122	MALI
	E_AREA_CONF_MARKET_EU,	// 123	MALTA & GOZO
	E_AREA_CONF_MARKET_RO,	// 124	MARSHALL ISLANDS
	E_AREA_CONF_MARKET_RO,	// 125	MARTINIQUE
	E_AREA_CONF_MARKET_EU,	// 126	MAURITANIA
	E_AREA_CONF_MARKET_RO,	// 127	MAURITIUS (South Africa)
	E_AREA_CONF_MARKET_RO,	// 128	MAYOTTE
	E_AREA_CONF_MARKET_EU,	// 129	AUSTRIA
	E_AREA_CONF_MARKET_RO,	// 130	MICRONESIA
	E_AREA_CONF_MARKET_EU,	// 132	MOLDOVA
	E_AREA_CONF_MARKET_EU,	// 133	MONACO
	E_AREA_CONF_MARKET_RO,	// 134	MONGOLIA
	E_AREA_CONF_MARKET_RO,	// 135	MOROCCO
	E_AREA_CONF_MARKET_RO,	// 136	MOZAMBIQUE (South Africa)
	E_AREA_CONF_MARKET_RO,	// 137	NAMBIA (South Africa)
	E_AREA_CONF_MARKET_RO,	// 138	NAURU
	E_AREA_CONF_MARKET_RO,	// 139	NEPAL
	E_AREA_CONF_MARKET_EU,	// 140	NETHERLANDS
	E_AREA_CONF_MARKET_NA,	// 141	NETHERLANDS ANTILLES/CURACAO
	E_AREA_CONF_MARKET_RO,	// 142	NEW CALEDONIA
	E_AREA_CONF_MARKET_RO,	// 143	NEW ZEALAND
	E_AREA_CONF_MARKET_SA,	// 144	NICARAGUA
	E_AREA_CONF_MARKET_RO,	// 145	NIGER
	E_AREA_CONF_MARKET_RO,	// 146	NIGERIA
	E_AREA_CONF_MARKET_RO,	// 147	NORTH KOREA
	E_AREA_CONF_MARKET_EU,	// 148	NORWAY
	E_AREA_CONF_MARKET_RO,	// 149	OMAN
	E_AREA_CONF_MARKET_RO,	// 150	PAKISTAN
	E_AREA_CONF_MARKET_SA,	// 151	PANAMA
	E_AREA_CONF_MARKET_RO,	// 152	PAPUA NEW GUINEA
	E_AREA_CONF_MARKET_SA,	// 153	PARAGUAY
	E_AREA_CONF_MARKET_SA,	// 154	PERU
	E_AREA_CONF_MARKET_RO,	// 155	PHILIPPINES
	E_AREA_CONF_MARKET_RO,	// 156	PITCAIRN ISLANDS
	E_AREA_CONF_MARKET_EU,	// 157	POLAND
	E_AREA_CONF_MARKET_EU,	// 158	PORTUGAL
	E_AREA_CONF_MARKET_NA,	// 159	PUERTO RICO
	E_AREA_CONF_MARKET_RO,	// 160	QATAR
	E_AREA_CONF_MARKET_EU,	// 161	ROMANIA
	E_AREA_CONF_MARKET_EU,	// 162	RUSSIA
	E_AREA_CONF_MARKET_RO,	// 163	RWANDA
	E_AREA_CONF_MARKET_RO,	// 164	SAO TOME
	E_AREA_CONF_MARKET_RO,	// 165	SAUDI ARABIA
	E_AREA_CONF_MARKET_RO,	// 166	SENEGAL
	E_AREA_CONF_MARKET_EU,	// 167	SERBIA
	E_AREA_CONF_MARKET_RO,	// 168	SEYCHELLES
	E_AREA_CONF_MARKET_RO,	// 169	SIERRA LEONE
	E_AREA_CONF_MARKET_RO,	// 170	SINGAPORE
	E_AREA_CONF_MARKET_EU,	// 171	SLOVAKIA
	E_AREA_CONF_MARKET_EU,	// 172	SLOVENIA
	E_AREA_CONF_MARKET_RO,	// 173	SOLOMON ISLANDS
	E_AREA_CONF_MARKET_RO,	// 174	SOMALIA
	E_AREA_CONF_MARKET_RO,	// 175	SOUTH AFRICA
	E_AREA_CONF_MARKET_SK,	// 176	SOUTH KOREA
	E_AREA_CONF_MARKET_EU,	// 177	SPAIN
	E_AREA_CONF_MARKET_RO,	// 178	SRI LANKA
	E_AREA_CONF_MARKET_NA,	// 179	ST. KITTS AND NEVIS
	E_AREA_CONF_MARKET_NA,	// 180	ST. LUCIA
	E_AREA_CONF_MARKET_NA,	// 181	ST. PIERRE & MIQUELON
	E_AREA_CONF_MARKET_NA,	// 182	ST. THOMAS & U.S. VIRGIN ISLANDS
	E_AREA_CONF_MARKET_NA,	// 183	ST. VINCENT
	E_AREA_CONF_MARKET_RO,	// 184	SUDAN
	E_AREA_CONF_MARKET_RO,	// 185	SURINAME
	E_AREA_CONF_MARKET_RO,	// 186	SWAZILAND
	E_AREA_CONF_MARKET_EU,	// 187	SWEDEN
	E_AREA_CONF_MARKET_NA,	// 188	ANTARCTICA
	E_AREA_CONF_MARKET_RO,	// 189	SYRIA
	E_AREA_CONF_MARKET_CH,	// 190	TAIWAN
	E_AREA_CONF_MARKET_EU,	// 191	TAJIKISTAN
	E_AREA_CONF_MARKET_RO,	// 192	TANZANIA (South Africa)
	E_AREA_CONF_MARKET_RO,	// 193	THAILAND
	E_AREA_CONF_MARKET_RO,	// 194	TOGO
	E_AREA_CONF_MARKET_RO,	// 195	TONGA
	E_AREA_CONF_MARKET_NA,	// 196	TRINIDAD & TOBAGO
	E_AREA_CONF_MARKET_RO,	// 197	TUNISIA
	E_AREA_CONF_MARKET_EU,	// 198	TURKEY
	E_AREA_CONF_MARKET_EU,	// 199	TURKMENISTAN
	E_AREA_CONF_MARKET_NA,	// 200	TURKS & CAICOS ISLAND
	E_AREA_CONF_MARKET_RO,	// 201	TUVALU
	E_AREA_CONF_MARKET_RO,	// 202	UGANDA (South Africa)
	E_AREA_CONF_MARKET_EU,	// 203	UKRAINE
	E_AREA_CONF_MARKET_RO,	// 204	UNITED ARAB EMIRATES
	E_AREA_CONF_MARKET_EU,	// 205	ANDORRA (Spain)
	E_AREA_CONF_MARKET_EU,	// 206	ALBANIA
	E_AREA_CONF_MARKET_SA,	// 207	URUGUAY
	E_AREA_CONF_MARKET_EU,	// 208	UZBEKISTAN
	E_AREA_CONF_MARKET_RO,	// 209	VANUATU
	E_AREA_CONF_MARKET_EU,	// 210	VATICAN CITY
	E_AREA_CONF_MARKET_SA,	// 211	ARGENTINA
	E_AREA_CONF_MARKET_RO,	// 212	VIETNAM
	E_AREA_CONF_MARKET_RO,	// 213	WALLIS & FUTUNA
	E_AREA_CONF_MARKET_RO,	// 214	WESTERN SAMOA
	E_AREA_CONF_MARKET_RO,	// 215	YEMEN
	E_AREA_CONF_MARKET_RO,	// 217	ZAIRE
	E_AREA_CONF_MARKET_RO,	// 218	ZAMBIA (South Africa)
	E_AREA_CONF_MARKET_RO,	// 219	ZIMBABWE (South Africa)
	E_AREA_CONF_MARKET_EU,	// 220	LUXEMBOURG
	E_AREA_CONF_MARKET_EU,	// 221	REUNION
	E_AREA_CONF_MARKET_EU,	// 222	LIECHTENSTEIN
	E_AREA_CONF_MARKET_EU,	// 223	MACEDONIA
	E_AREA_CONF_MARKET_EU,	// 224	MONTENEGRO
	E_AREA_CONF_MARKET_RO,	// 225	MADAGASCAR
	E_AREA_CONF_MARKET_RO	// 226	REPUBLIC OF SOUTH SUDAN (was South Sudan)
};

const T_DAB_ENTRY_CONF	RadioAreaConfig::CT_DAB_ENTRY_CONF[AreaConfig::E_AREA_CONF_DAB_ENTRY_NUM] = {
	{"5A",	174928},
	{"5B",	176640},
	{"5C",	178352},
	{"5D",	180064},
	{"6A",	181936},
	{"6B",	183648},
	{"6C",	185360},
	{"6D",	187072},
	{"7A",	188928},
	{"7B",	190640},
	{"7C",	192352},
	{"7D",	194064},
	{"8A",	195936},
	{"8B",	197648},
	{"8C",	199360},
	{"8D",	201072},
	{"9A",	202928},
	{"9B",	204640},
	{"9C",	206352},
	{"9D",	208064},
	{"10A",	209936},
	{"10B",	211648},
	{"10C",	213360},
	{"10D",	215072},
	{"10N",	210096},
	{"11A",	216928},
	{"11B",	218640},
	{"11C",	220352},
	{"11D",	222064},
	{"11N",	217088},
	{"12A",	223936},
	{"12B",	225648},
	{"12C",	227360},
	{"12D",	229072},
	{"12N",	224096},
	{"13A",	230784},
	{"13B",	232496},
	{"13C",	234208},
	{"13D",	235776},
	{"13E",	237488},
	{"13F",	239200}
};

const T_DAB_ENTRY_CONF	RadioAreaConfig::CT_DAB_ENTRY_CONF_SILILABS[AreaConfig::E_AREA_CONF_DAB_ENTRY_NUM] = {
	{"5A",	174928},
	{"5B",	176640},
	{"5C",	178352},
	{"5D",	180064},
	{"6A",	181936},
	{"6B",	183648},
	{"6C",	185360},
	{"6D",	187072},
	{"7A",	188928},
	{"7B",	190640},
	{"7C",	192352},
	{"7D",	194064},
	{"8A",	195936},
	{"8B",	197648},
	{"8C",	199360},
	{"8D",	201072},
	{"9A",	202928},
	{"9B",	204640},
	{"9C",	206352},
	{"9D",	208064},
	{"10A",	209936},
	{"10N",	210096},
	{"10B",	211648},
	{"10C",	213360},
	{"10D",	215072},
	{"11A",	216928},
	{"11N",	217088},
	{"11B",	218640},
	{"11C",	220352},
	{"11D",	222064},
	{"12A",	223936},
	{"12N",	224096},
	{"12B",	225648},
	{"12C",	227360},
	{"12D",	229072},
	{"13A",	230784},
	{"13B",	232496},
	{"13C",	234208},
	{"13D",	235776},
	{"13E",	237488},
	{"13F",	239200}
};

// ***************************************************************************
// Function definition
// ***************************************************************************


// ***************************************************************************
// Public member function definition
// ***************************************************************************

// ***************************************************************************
// @~english
// @brief		Constructor
// @~japanese	
// @brief		コンストラクタ
// @~
RadioAreaConfig::RadioAreaConfig()
{
}

// ***************************************************************************
// @~english
// @brief		Destructor
// @~japanese
// @brief		デストラクタ
// @~
RadioAreaConfig::~RadioAreaConfig()
{
}

// ***************************************************************************
// @~english
// Get structure of market config corresponding to country cord
// @brief		Get market config
// @param		void
// @return		T_MARKET_CONF : Market config structure
// @~japanese
// 国コードに対応した市場構成の構造体を取得する
// @brief		市場構成取得
// @param		void
// @return		T_MARKET_CONF : 市場構成構造体
// @~
const T_MARKET_CONF& RadioAreaConfig::GetMarketConf(void)
{
	const int32_t	C_COUNTRY_CODE_DUMMY		= 7;	// Germany (For debug)
	
	int32_t i32CountryCode = C_COUNTRY_CODE_DUMMY;

	return CT_MARKET_CONF[CT_COUNTRY_CONF[i32CountryCode]];
}

// ***************************************************************************
// @~english
// Get DAB frequency entry list
// @brief		Get DAB frequency entry list
// @param		void
// @return		T_DAB_ENTRY_CONF : DAB frequency entry list
// @~japanese
// DABの周波数エントリリストを取得する
// @brief		DAB周波数エントリリスト取得
// @param		void
// @return		T_MARKET_CONF : DAB周波数エントリリスト
// @~
const T_DAB_ENTRY_CONF* RadioAreaConfig::GetDABEntryConf(void)
{
	return CT_DAB_ENTRY_CONF;
}

// ***************************************************************************
// @~english
// Get DAB frequency entry list for DABTuner(Siliconlabs)
// @brief		Get DAB frequency entry list
// @param		void
// @return		T_DAB_ENTRY_CONF : DAB frequency entry list
// @~japanese
// DABTuner(Siliconlabs)用DABの周波数エントリリストを取得する
// @brief		DAB周波数エントリリスト取得
// @param		void
// @return		T_MARKET_CONF : DAB周波数エントリリスト
// @~
const T_DAB_ENTRY_CONF* RadioAreaConfig::GetSiliLabsDABEntryConf(void)
{
	return CT_DAB_ENTRY_CONF_SILILABS;
}

// ***************************************************************************
// @~english
// Register GetMarketConf/GetDABEntryConf/GetSiliLabsDABEntryConf callback to AreaConfig
// @brief		Register GetMarketConf/GetDABEntryConf/GetSiliLabsDABEntryConf callback to AreaConfig
// @param		void
// @return		void
// @~japanese
// RadioAreaConfigの関数をAreaConfigのコールバック関数に登録する
// @brief		RadioAreaConfigの関数をAreaConfigのコールバック関数に登録する
// @param		void
// @return		T_MARKET_CONF : DAB周波数エントリリスト
// @~
void RadioAreaConfig::RegisterCallback(void)
{
	AreaConfig::RegisterGetMarketConfCallback(GetMarketConf);
	AreaConfig::RegisterGetDABEntryConfCallback(GetDABEntryConf);
	AreaConfig::RegisterGetSiliLabsDABEntryConfCallback(GetSiliLabsDABEntryConf);
}


}  // namespace implementation
}  // namespace V1_0
}  // namespace melco
}  // namespace broadcastradio
}  // namespace hardware
}  // namespace android
