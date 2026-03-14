/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "struct_lid.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace fcacarlib {

static int AirbagIndLamp__bitChangeFromATL[] = {1, 2};
static int AirbagIndLamp__fromATLto[] = {2, 1};
static int AirbagIndLamp__bitChangeFromATLH[] = {1, 2};
static int AirbagIndLamp__fromATLHto[] = {2, 1};
static int AutomaticOilChange__bitChangeFromATL[] = {1};
static int AutomaticOilChange__fromATLto[] = {0};
static int CabinPreCondReqStat__bitChangeFromATLH[] = {2, 3, 4, 5, 6, 7, 15, 8, 9};
static int CabinPreCondReqStat__fromATLHto[] = {1, 1, 1, 2, 3, 5, 5, 5, 5};
static int Day_Night_Mode__bitChangeFromATL[] = {0, 1};
static int Day_Night_Mode__fromATLto[] = {1, 0};
static int Day_Night_Mode__bitChangeFromATLH[] = {0, 1};
static int Day_Night_Mode__fromATLHto[] = {1, 0};
static int DriveStyleSts__bitChangeFromATLH[] = {1, 3, 4, 5, 12, 6, 7, 8, 9, 10, 11, 12, 13};
static int DriveStyleSts__fromATLHto[] = {5, 1, 3, 7, 7, 5, 6, 6, 11, 9, 10, 0, 11};
static int EPBHoldSts__bitChangeFromPN2[] = {5, 6};
static int EPBHoldSts__fromPN2to[] = {4, 5};
static int EPBHoldSts__bitChangeFromATL[] = {5, 11, 2, 3};
static int EPBHoldSts__fromATLto[] = {2, 3, 4, 5};
static int EPBHoldSts__bitChangeFromATLH[] = {5, 11, 2, 3};
static int EPBHoldSts__fromATLHto[] = {2, 3, 4, 5};
static int ETC_IND_LMP__bitChangeFromATL[] = {1, 2, 3};
static int ETC_IND_LMP__fromATLto[] = {2, 1, 2};
static int ETC_IND_LMP__bitChangeFromATLH[] = {1, 2, 3};
static int ETC_IND_LMP__fromATLHto[] = {2, 1, 2};
static int EconShftRq__bitChangeFromPN[] = {1, 2};
static int EconShftRq__fromPNto[] = {2, 1};
static int EngRun_Stat__bitChangeFromATL[] = {0, 1, 2, 3};
static int EngRun_Stat__fromATLto[] = {3, 2, 1, 5};
static int EngRun_Stat__bitChangeFromATLH[] = {1, 2, 3};
static int EngRun_Stat__fromATLHto[] = {2, 1, 7};
static int FT_DRV_ATC_TEMP__bitChangeFromATL[] = {1, 62, 0, 63};
static int FT_DRV_ATC_TEMP__fromATLto[] = {0, 126, 127, 127};
static int FT_DRV_ATC_TEMP__bitChangeFromATLH[] = {1, 62, 0, 63};
static int FT_DRV_ATC_TEMP__fromATLHto[] = {0, 126, 127, 127};
static int FT_PSG_ATC_TEMP__bitChangeFromATL[] = {1, 62, 0, 63};
static int FT_PSG_ATC_TEMP__fromATLto[] = {0, 126, 127, 127};
static int FT_PSG_ATC_TEMP__bitChangeFromATLH[] = {1, 62, 0, 63};
static int FT_PSG_ATC_TEMP__fromATLHto[] = {0, 126, 127, 127};
static int Gr_Target__bitChangeFromATL[] = {9, 14};
static int Gr_Target__fromATLto[] = {10, 11};
static int Gr_Target__bitChangeFromATLH[] = {9, 14};
static int Gr_Target__fromATLHto[] = {10, 11};
static int IMPACT_Tgl__bitChangeFromATL[] = {0, 1};
static int IMPACT_Tgl__fromATLto[] = {1, 0};
static int IMPACT_Tgl__bitChangeFromATLH[] = {0, 1};
static int IMPACT_Tgl__fromATLHto[] = {1, 0};
static int IgnPosSts__bitChangeFromPN[] = {0};
static int IgnPosSts__fromPNto[] = {1};
static int IgnPosSts__bitChangeFromPN2[] = {0};
static int IgnPosSts__fromPN2to[] = {1};
static int LRWS_ST__bitChangeFromATL[] = {0, 1};
static int LRWS_ST__fromATLto[] = {2, 0};
static int LRWS_ST__bitChangeFromATLH[] = {0, 1};
static int LRWS_ST__fromATLHto[] = {2, 0};
static int PRNDL_DISP__bitChangeFromATL[] = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 13, 14, 15};
static int PRNDL_DISP__fromATLto[] = {78, 49, 50, 51, 52, 53, 54, 55, 56, 57, 80, 82, 255};
static int PRNDL_DISP__bitChangeFromATLH[] = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 13, 14, 15};
static int PRNDL_DISP__fromATLHto[] = {78, 49, 50, 51, 52, 53, 54, 55, 56, 57, 80, 82, 255};
static int PRND_STAT__bitChangeFromATL[] = {1, 2, 3, 6, 7, 8, 9, 0};
static int PRND_STAT__fromATLto[] = {0, 1, 2, 5, 5, 5, 5, 7};
static int PRND_STAT__bitChangeFromATLH[] = {1, 2, 3, 6, 7, 8, 9, 0};
static int PRND_STAT__fromATLHto[] = {0, 1, 2, 5, 5, 5, 5, 7};
static int PassengerBELT__bitChangeFromATL[] = {2, 3, 7};
static int PassengerBELT__fromATLto[] = {0, 2, 3};
static int PassengerBELT__bitChangeFromATLH[] = {2, 3, 7};
static int PassengerBELT__fromATLHto[] = {0, 2, 3};
static int PowerMode__bitChangeFromATL[] = {1};
static int PowerMode__fromATLto[] = {0};
static int PowerMode__bitChangeFromATLH[] = {1};
static int PowerMode__fromATLHto[] = {0};
static int PowerUnit__bitChangeFromATLH[] = {0, 1, 2};
static int PowerUnit__fromATLHto[] = {2, 0, 1};
static int PressureUnit__bitChangeFromATL[] = {2, 1};
static int PressureUnit__fromATLto[] = {1, 2};
static int PressureUnit__bitChangeFromATLH[] = {2, 1};
static int PressureUnit__fromATLHto[] = {1, 2};
static int SHFT_PROG__bitChangeFromATL[] = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 12};
static int SHFT_PROG__fromATLto[] = {65, 64, 250, 4, 7, 254, 4, 1, 3, 7, 7, 252};
static int SHFT_PROG__bitChangeFromATLH[] = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 12, 13};
static int SHFT_PROG__fromATLHto[] = {65, 64, 250, 4, 7, 254, 4, 1, 3, 7, 7, 252, 11};
static int SRS_IndLmp_Rq__bitChangeFromATL[] = {1, 2};
static int SRS_IndLmp_Rq__fromATLto[] = {2, 1};
static int SRS_IndLmp_Rq__bitChangeFromATLH[] = {1, 2};
static int SRS_IndLmp_Rq__fromATLHto[] = {2, 1};
static int SRS_LMP_STAT__bitChangeFromATL[] = {1, 2, 3};
static int SRS_LMP_STAT__fromATLto[] = {0, 1, 2};
static int SRS_LMP_STAT__bitChangeFromATLH[] = {1, 2, 3};
static int SRS_LMP_STAT__fromATLHto[] = {0, 1, 2};
static int SpeedUnit__bitChangeFromATL[] = {0, 1};
static int SpeedUnit__fromATLto[] = {1, 0};
static int SpeedUnit__bitChangeFromATLH[] = {0, 1};
static int SpeedUnit__fromATLHto[] = {1, 0};
static int TX_WARN__bitChangeFromATL[] = {26, 1, 23, 17, 34, 38, 47};
static int TX_WARN__fromATLto[] = {2, 4, 5, 6, 11, 12, 13};
static int TX_WARN__bitChangeFromATLH[] = {26, 1, 23, 17, 34, 38, 47};
static int TX_WARN__fromATLHto[] = {2, 4, 5, 6, 11, 12, 13};
static int TX_WARN2__bitChangeFromATL[] = {31, 32, 33, 36, 37, 12, 51, 52, 43, 16};
static int TX_WARN2__fromATLto[] = {9, 10, 11, 12, 13, 15, 20, 21, 22, 23};
static int TX_WARN2__bitChangeFromATLH[] = {31, 32, 33, 36, 37, 12, 51, 52, 43, 16};
static int TX_WARN2__fromATLHto[] = {9, 10, 11, 12, 13, 15, 20, 21, 22, 23};
static int TerrainModeStat_ECM__bitChangeFromPN[] = {1, 3, 10, 11, 15};
static int TerrainModeStat_ECM__fromPNto[] = {3, 14, 11, 10, 31};
static int TerrainModeStat_ECM__bitChangeFromATL[] = {15};
static int TerrainModeStat_ECM__fromATLto[] = {31};
static int TireFL__bitChangeFromATL[] = {2, 3, 4};
static int TireFL__fromATLto[] = {1, 2, 3};
static int TireFL__bitChangeFromATLH[] = {2, 3, 4};
static int TireFL__fromATLHto[] = {1, 2, 3};
static int TireFR__bitChangeFromATL[] = {2, 3, 4};
static int TireFR__fromATLto[] = {1, 2, 3};
static int TireFR__bitChangeFromATLH[] = {2, 3, 4};
static int TireFR__fromATLHto[] = {1, 2, 3};
static int TireRL__bitChangeFromATL[] = {2, 3, 4};
static int TireRL__fromATLto[] = {1, 2, 3};
static int TireRL__bitChangeFromATLH[] = {2, 3, 4};
static int TireRL__fromATLHto[] = {1, 2, 3};
static int TireRR__bitChangeFromATL[] = {2, 3, 4};
static int TireRR__fromATLto[] = {1, 2, 3};
static int TireRR__bitChangeFromATLH[] = {2, 3, 4};
static int TireRR__fromATLHto[] = {1, 2, 3};
static int TurnIndLvr_Stat__bitChangeFromATL[] = {1, 2};
static int TurnIndLvr_Stat__fromATLto[] = {2, 1};
static int WPR_SYS_HIGH__bitChangeFromATL[] = {3};
static int WPR_SYS_HIGH__fromATLto[] = {1};
static int WPR_SYS_HIGH__bitChangeFromATLH[] = {3};
static int WPR_SYS_HIGH__fromATLHto[] = {1};
static int WPR_SYS_LOW__bitChangeFromATL[] = {2};
static int WPR_SYS_LOW__fromATLto[] = {1};
static int WPR_SYS_LOW__bitChangeFromATLH[] = {2};
static int WPR_SYS_LOW__fromATLHto[] = {1};
static int WPR_SYS_MIST__bitChangeFromATL[] = {5};
static int WPR_SYS_MIST__fromATLto[] = {1};
static int WPR_SYS_MIST__bitChangeFromATLH[] = {5};
static int WPR_SYS_MIST__fromATLHto[] = {1};
static int WPR_SYS_WASH__bitChangeFromATL[] = {4};
static int WPR_SYS_WASH__fromATLto[] = {1};
static int WPR_SYS_WASH__bitChangeFromATLH[] = {4};
static int WPR_SYS_WASH__fromATLHto[] = {1};

static StructCanSignal ABS_BrkEvt_signals[] = {
	{
		{"ABS_BrkEvt", "ABS_BrkEvt", "ABSActive", "ABSActive"},
		{"ESP_A1", "ESP_A1", "BRAKE1", "BRAKE_FD_2"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal ABS_IND_STAT_signals[] = {
	{
		{"ABS_IND_STAT", "ABS_IND_STAT", "ABS_IND_STAT", "ABS_IND_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "ABS_IND_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal ABS_IndLmp_On_Rq_signals[] = {
	{
		{"ABS_IndLmp_On_Rq", "ABS_IndLmp_On_Rq", "ABSFailSts", "ABSFailSts"},
		{"ESP_B1", "ESP_B1", "BRAKE8", "BRAKE_FD_5"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal ACC_DistSwDec_signals[] = {
	{
		{"ACC_DistSwDec", "ACC_DistSwDec", "ACC_DistSwDec", "ACC_DistSwDec"},
		{"SCCM_CrsCtrl", "SCCM_CrsCtrl", "SCCM_CRS_CTRL", "BCM_FD_13"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal ACC_DistSwInc_signals[] = {
	{
		{"ACC_DistSwInc", "ACC_DistSwInc", "ACC_DistSwInc", "ACC_DistSwInc"},
		{"SCCM_CrsCtrl", "SCCM_CrsCtrl", "SCCM_CRS_CTRL", "BCM_FD_13"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal ACC_On_signals[] = {
	{
		{"ACC_On", "ACC_On", "ACC_On", "ACC_On"},
		{"SCCM_CrsCtrl", "SCCM_CrsCtrl", "SCCM_CRS_CTRL", "BCM_FD_13"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal ACC_WARN_STAT_signals[] = {
	{
		{nullptr, nullptr, "ACC_WARN_STAT", "ACC_WARN_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal AC_Stat_signals[] = {
	{
		{"AC_Stat", "AC_Stat", "HVACAC_Sts", "HVACAC_Sts"},
		{"HVAC_A1", "HVAC_A1", "STATUS_CLIMATE2", "STATUS_CLIMATE2"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal ADC_DrvMd_CfgSts_signals[] = {
	{
		{"ADC_DrvMd_CfgSts", "ADC_DrvMd_CfgSts_TMI", nullptr, nullptr},
		{"CBC_I6", "CBC_I7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal ADC_Stat_signals[] = {
	{
		{"ADC_Stat", "ADC_Stat", nullptr, nullptr},
		{"ADS_A1", "ADS_A1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal ADS_MODE_REQ_signals[] = {
	{
		{"ADS_MODE_REQ", "ADS_MODE_REQ", nullptr, nullptr},
		{"Radio_A1", "Radio_A1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal ADS_SrvSys_signals[] = {
	{
		{"ADS_SrvSys", "ADS_SrvSys", nullptr, "ADS_SrvSys"},
		{"ADS_A1", "ADS_A1", nullptr, "ASCM_FD_2"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal AFTER_RUN_STATUS_signals[] = {
	{
		{"AFTER_RUN_STATUS", "AFTER_RUN_STATUS", nullptr, nullptr},
		{"GW_LIN_C_I6", "GW_LIN_C_I6", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal AHBFault_signals[] = {
	{
		{nullptr, "AHB_Fault", "AHBFault", "AHBFault"},
		{nullptr, "CBC_PT8", "HAPTIC1", "ADAS_FD_INFO2"},
		{nullptr, "C", "BH", "FD8"}
	}
};
static StructCanSignal AIR_BAG_STAT_signals[] = {
	{
		{"SRS_LMP_STAT", "SRS_LMP_STAT", "AIR_BAG_STAT", "AIR_BAG_STAT"},
		{"IC_A1", "IC_A1", "IPC_LMPS2", "IPC_FD_3"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal AMB_TEMP_AVG_signals[] = {
	{
		{"AMB_TEMP_AVG", "AMB_TEMP_AVG", nullptr, nullptr},
		{"CBC_I3", "CBC_I3", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal AMB_TEMP_AVG_F_signals[] = {
	{
		{"AMB_TEMP_AVG_F", "AMB_TEMP_AVG_F", "ExternalTemperatureF", "ExternalTemperatureF"},
		{"AMB_TEMP_DISP", "AMB_TEMP_DISP", "STATUS_BH_BCM2", "BCM_FD_10"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal APM_FailureReason_signals[] = {
	{
		{"APM_FailureReason", nullptr, "APM_FailureReason", nullptr},
		{"HybridRMS_Charging", nullptr, "HybridRMS_Charging", nullptr},
		{"C", nullptr, "C1", nullptr}
	}
};
static StructCanSignal APM_OperModeStatus_signals[] = {
	{
		{"APM_OperModeStatus", nullptr, "APM_OperModeStatus", nullptr},
		{"HybridRMS_Charging", nullptr, "HybridRMS_Charging", nullptr},
		{"C", nullptr, "C1", nullptr}
	}
};
static StructCanSignal APM_OutputPower_signals[] = {
	{
		{"APM_OutputPower", nullptr, "APM_OutputPower", "APM_OutputPower"},
		{"HybridRMS_Charging", nullptr, "HybridRMS_Charging", "HYBRID_RM_MOTORS_2"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal ASCM_DesiredLevel_signals[] = {
	{
		{nullptr, nullptr, nullptr, "ASCM_DesiredLevel"},
		{nullptr, nullptr, nullptr, "ASCM_FD_2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal ASCM_HMI_Stat_signals[] = {
	{
		{nullptr, "ASCM_HMI_Stat", nullptr, "ASCM_HMI_Stat"},
		{nullptr, "ASCM_2", nullptr, "ASCM_FD_2"},
		{nullptr, "C", nullptr, "FD8"}
	}
};
static StructCanSignal ASCM_Srv_signals[] = {
	{
		{"ASCM_Srv", "ASCM_Srv", nullptr, "ASCM_Srv"},
		{"ASCM_2", "ASCM_2", nullptr, "ASCM_FD_2"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal ASCM_Stat_signals[] = {
	{
		{"ASCM_Stat", "ASCM_Stat", nullptr, "ASCM_Stat"},
		{"GW_C_I_11", "GW_C_I_11", nullptr, "ASCM_FD_2"},
		{"BH", "BH", nullptr, "FD8"}
	}
};
static StructCanSignal ASCM_SysFail_signals[] = {
	{
		{"ASCM_SysFail", "ASCM_SysFail", nullptr, "ASCM_SysFail"},
		{"ASCM_2", "ASCM_2", nullptr, "ASCM_FD_2"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal ASRActive_signals[] = {
	{
		{"ASRActive", "ASRActive", "ASRActive", "ASRActive"},
		{"ESP_A2", "ESP_A2", "BRAKE7", "BRAKE_FD_4"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal AWD_service_stat_signals[] = {
	{
		{"AWD_SERVICE_STAT", "AWD_SERVICE_STAT", "AWD_SERVICE_STAT", "AWD_SERVICE_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "AWD_SERVICE_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal A_EV_Miles_signals[] = {
	{
		{"A_EV_Miles", nullptr, nullptr, "A_EV_Miles"},
		{"IC_TripData_1", nullptr, nullptr, "IPC_FD_11"},
		{"C", nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal A_Hybrid_Miles_signals[] = {
	{
		{"A_Hybrid_Miles", nullptr, nullptr, "A_Hybrid_Miles"},
		{"IC_TripData_2", nullptr, nullptr, "IPC_FD_11"},
		{"C", nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal A_KMpL_signals[] = {
	{
		{"A_KMpL", "A_KMpL", "AverageFuelConsumptionAPlus", "A_KMpL"},
		{"IC_TripData_2", "IC_TripData_2", "TRIP_A", "IPC_FD_12"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal A_MPG_signals[] = {
	{
		{"A_MPG", "A_MPG", "AverageFuelConsumptionAPlus", "A_KMpL"},
		{"IC_TripData_1", "IC_TripData_1", "TRIP_A", "IPC_FD_12"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal A_Total_Dist_Kilometers_signals[] = {
	{
		{"A_Total_Dist_Kilometers", "A_Total_Dist_Kilometers", "PartialOdometerAPlus", "PartialOdometerAPlus"},
		{"IC_TripData_3", "IC_TripData_3", "TRIP_A", "IPC_FD_6"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal A_Total_Dist_Miles_signals[] = {
	{
		{"A_Total_Dist_Miles", "A_Total_Dist_Miles", "PartialOdometerAPlus", "PartialOdometerAPlus"},
		{"IC_TripData_3", "IC_TripData_3", "TRIP_A", "IPC_FD_6"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal AccelPdlPosn_signals[] = {
	{
		{"AccelPdlPosn", "AccelPdlPosn", "GasPedalPosition", "GasPedalPosition_W"},
		{"ECM_A2", "ECM_A2", "ENGINE1", "ENGINE_FD_2"},
		{"C", "C", "C1", "FD8"}
	},
	{
		{"AccelPdlPosn_OBD", "AccelPdlPosn_OBD", nullptr, nullptr},
		{"ECM_A2", "ECM_SKIM_OBD", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal AccelerationSts_signals[] = {
	{
		{nullptr, nullptr, nullptr, "AccelerationSts"},
		{nullptr, nullptr, nullptr, "IPC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Acceleration_Req_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Acceleration_Req"},
		{nullptr, nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal AcceleratorSts_signals[] = {
	{
		{"AcceleratorSts", "AcceleratorSts", "AcceleratorSts", "AcceleratorSts"},
		{"SCCM_CrsCtrl", "SCCM_CrsCtrl", "SCCM_CRS_CTRL", "BCM_FD_13"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal ActlAccelPdlPosn_signals[] = {
	{
		{"ActlAccelPdlPosn", "ActlAccelPdlPosn", "ActualPedalPos", "PdlPosActual"},
		{"ECM_A5", "ECM_A5", "ENGINE5", "ENGINE_FD_5"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal ActualRearDifferentialTorqueLock_signals[] = {
	{
		{nullptr, nullptr, nullptr, "ACT_R_DIF_TRQ"},
		{nullptr, nullptr, nullptr, "DRIVETRAIN_FD_1"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Acustic_Configuration_signals[] = {
	{
		{nullptr, nullptr, "Acustic_Configuration", "Acustic_Configuration"},
		{nullptr, nullptr, "Proxy", "Proxy"},
		{nullptr, nullptr, "Proxy", "Proxy"}
	}
};
static StructCanSignal AdaptiveCruiseEngaged_signals[] = {
	{
		{"ACC_Engd", "ACC_Engd", "ACCEngaged", "ACCEngaged"},
		{"DAS_A3", "DAS_A3", "BRAKE8", "BRAKE_FD_5"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal Adblue_FL_LVL_signals[] = {
	{
		{"Adblue_FL_LVL", "Adblue_FL_LVL", "ReagentWarningLevelReq", nullptr},
		{"ECM_DIESEL", "ECM_DIESEL", "ENGINE9", nullptr},
		{"C", "C", "C1", nullptr}
	},
	{
		{nullptr, nullptr, "ReagentWarningLevelReq", nullptr},
		{nullptr, nullptr, "STATUS_CCAN9", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal Adblue_Stat_signals[] = {
	{
		{"Adblue_Stat", "Adblue_Stat", "ReagentWarningQualityReq", nullptr},
		{"ECM_DIESEL", "ECM_DIESEL", "ENGINE9", nullptr},
		{"C", "C", "C1", nullptr}
	}
};
static StructCanSignal AirFuelRatio_signals[] = {
	{
		{"AirFuelRatio", "AirFuelRatio", nullptr, nullptr},
		{"GW_C_I_12", "GW_C_I_12", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal AirPress_Outsd_signals[] = {
	{
		{"AirPress_Outsd", "AirPress_Outsd", nullptr, nullptr},
		{"ECM_B3", "ECM_B3", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal AirbagIndLamp_signals[] = {
	{
		{"SRS_IndLmp_Rq", "SRS_IndLmp_Rq", "AirBagFailSts", "AirBagFailSts"},
		{"ORC_A1", "ORC_A1", "AIRBAG1", "ORC_FD_1"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal AirboxSrvRq_signals[] = {
	{
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr}
	}
};
static StructCanSignal AllowClimateSchd1_signals[] = {
	{
		{nullptr, nullptr, "AllowClimateSchd1", "AllowClimateSchd1"},
		{nullptr, nullptr, "HU_ClimateSchedule1", "CLIMATE_SCHEDULE_HU1"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal AllowClimateSchd1_Sts_signals[] = {
	{
		{nullptr, nullptr, "AllowClimateSchd1_Sts", "AllowClimateSchd1_Sts"},
		{nullptr, nullptr, "HCP_ClimateSchedule1", "CLIMATE_SCHEDULE_HCP1"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal AllowClimateSchd2_signals[] = {
	{
		{nullptr, nullptr, "AllowClimateSchd2", "AllowClimateSchd2"},
		{nullptr, nullptr, "HU_ClimateSchedule2", "CLIMATE_SCHEDULE_HU1"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal AllowClimateSchd2_Sts_signals[] = {
	{
		{nullptr, nullptr, "AllowClimateSchd2_Sts", "AllowClimateSchd2_Sts"},
		{nullptr, nullptr, "HCP_ClimateSchedule2", "CLIMATE_SCHEDULE_HCP1"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal AlternatorFail_VDCM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "AlternatorFail_VDCM"},
		{nullptr, nullptr, nullptr, "VDCM_PWT2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Antinclination_Sensor_signals[] = {
	{
		{nullptr, nullptr, "Antinclination_Sensor", "Antinclination_Sensor"},
		{nullptr, nullptr, "Proxy", "Proxy"},
		{nullptr, nullptr, "Proxy", "Proxy"}
	}
};
static StructCanSignal AutomaticOilChange_signals[] = {
	{
		{"MntncSts", "MntncSts", "OilLifeSts", "MntncSts"},
		{"ECM_B5", "ECM_B5", "STATUS_CCAN4", "ENGINE_FD_7"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal Autoshow_Off_Rd_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Autoshow_Off_Rd"},
		{nullptr, nullptr, nullptr, "IPC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Autoshow_Off_Rd_Req_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Autoshow_Off_Rd_Req"},
		{nullptr, nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal AverageTempC_signals[] = {
	{
		{"AMB_TEMP_AVG_C", "AMB_TEMP_AVG_C", "ExternalTemperatureC", "ExternalTemperatureC"},
		{"AMB_TEMP_DISP", "AMB_TEMP_DISP", "STATUS_BH_BCM2", "BCM_FD_10"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal AverageTempF_signals[] = {
	{
		{nullptr, nullptr, "ExternalTemperatureF", "ExternalTemperatureF"},
		{nullptr, nullptr, "STATUS_BH_BCM2", "BCM_FD_10"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal AvgFuelEcon_signals[] = {
	{
		{nullptr, nullptr, "FuelConsumption_GAG", "FuelConsumption_GAG"},
		{nullptr, nullptr, "STATUS_CCAN4", "ENGINE_FD_6"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal AvgFuelEcon_3_signals[] = {
	{
		{nullptr, nullptr, nullptr, "FuelConsumption_GAG_3"},
		{nullptr, nullptr, nullptr, "ENGINE_FD_2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal AvgFuelLevel_signals[] = {
	{
		{"AvgFuelLvl", "AvgFuelLvl", nullptr, nullptr},
		{"GW_C_I2", "GW_C_I2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal Avg_Fuel_Econ_signals[] = {
	{
		{"Avg_Fuel_Econ", "Avg_Fuel_Econ", "Avg_Fuel_Econ", "Avg_Fuel_Econ"},
		{"GW_C_I_12", "GW_C_I_12", "CLUSTER3", "IPC_FD_11"},
		{"BH", "C", "BH", "FD8"}
	}
};
static StructCanSignal AxlLckrSts_signals[] = {
	{
		{"AxlLckrSts", "AxleLckrSts", nullptr, nullptr},
		{"FDCM_1", "DTCM_B1", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal AxleLckrEVICDisplay_signals[] = {
	{
		{"AxleLockerEVICDisplay", nullptr, nullptr, nullptr},
		{"FDCM_1", nullptr, nullptr, nullptr},
		{"C", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal BARO_ENG_signals[] = {
	{
		{"BARO_ENG", "BARO_ENG", "AtmosphericPressure", "AtmosphericPressure_W"},
		{"ECM_CRUISE_MAP", "ECM_CRUISE_MAP", "MOT_TRANSM4", "ENGINE_FD_1"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal BPCMCellOverWrn_signals[] = {
	{
		{"BPCMCellOverWrn", nullptr, "BPCMCellOverWrn", "Warning_CellOvervoltage"},
		{"HybridRMS_Warnings", nullptr, "HybridRMS_Warnings", "HVBATTERY_RM_CHARGING1"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal BPCMCellUnderWrn_signals[] = {
	{
		{"BPCMCellUnderWrn", nullptr, "BPCMCellUnderWrn", "Warning_CellUndervoltage"},
		{"HybridRMS_Warnings", nullptr, "HybridRMS_Warnings", "HVBATTERY_RM_CHARGING1"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal BPCMHighSOCWrn_signals[] = {
	{
		{"BPCMHighSOCWrn", nullptr, "BPCMHighSOCWrn", "Warning_HighSOC"},
		{"HybridRMS_Warnings", nullptr, "HybridRMS_Warnings", "HVBATTERY_RM_CHARGING1"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal BPCMInsulWrn_signals[] = {
	{
		{"BPCMInsulWrn", nullptr, "BPCMInsulWrn", "Warning_Insulation"},
		{"HybridRMS_Warnings", nullptr, "HybridRMS_Warnings", "HVBATTERY_RM_CHARGING1"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal BPCMMaxTempWrn_signals[] = {
	{
		{"BPCMMaxTempWrn", nullptr, "BPCMMaxTempWrn", "Warning_PackTempHigh"},
		{"HybridRMS_Warnings", nullptr, "HybridRMS_Warnings", "HVBATTERY_RM_CHARGING1"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal BPCMOverChrgWrn_signals[] = {
	{
		{"BPCMOverChrgWrn", nullptr, "BPCMOverChrgWrn", "Warning_Overcharging"},
		{"HybridRMS_Warnings", nullptr, "HybridRMS_Warnings", "HVBATTERY_RM_CHARGING1"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal BPCMOverVoltWrn_signals[] = {
	{
		{"BPCMOverVoltWrn", nullptr, "BPCMOverVoltWrn", "Warning_PackOvervoltage"},
		{"HybridRMS_Warnings", nullptr, "HybridRMS_Warnings", "HVBATTERY_RM_CHARGING1"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal BPCMSOCLowWrn_signals[] = {
	{
		{"BPCMSOCLowWrn", nullptr, "BPCMSOCLowWrn", "Warning_LowSOC"},
		{"HybridRMS_Warnings", nullptr, "HybridRMS_Warnings", "HVBATTERY_RM_CHARGING1"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal BRAKE_PAD_STAT_signals[] = {
	{
		{"BRAKE_PAD_STAT", "BRAKE_PAD_STAT", "BRAKE_PAD_STAT", "BRAKE_PAD_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "BRAKE_PAD_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal BRK_IND_STAT_signals[] = {
	{
		{"BRK_IND_STAT", "BRK_IND_STAT", "BRK_IND_STAT", "BRK_IND_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "BRK_IND_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal B_EV_Kilometers_signals[] = {
	{
		{"B_EV_Kilometers", nullptr, nullptr, "B_EV_Kilometers"},
		{"IC_TripData_4", nullptr, nullptr, "IPC_FD_12"},
		{"C", nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal B_EV_Miles_signals[] = {
	{
		{"B_EV_Miles", nullptr, nullptr, "B_EV_Miles"},
		{"IC_TripData_4", nullptr, nullptr, "IPC_FD_12"},
		{"C", nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal B_Hybrid_Kilometers_signals[] = {
	{
		{"B_Hybrid_Kilometers", nullptr, nullptr, "B_Hybrid_Kilometers"},
		{"IC_TripData_5", nullptr, nullptr, "IPC_FD_12"},
		{"C", nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal B_Hybrid_Miles_signals[] = {
	{
		{"B_Hybrid_Miles", nullptr, nullptr, "B_Hybrid_Miles"},
		{"IC_TripData_5", nullptr, nullptr, "IPC_FD_12"},
		{"C", nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal B_KMpL_signals[] = {
	{
		{"B_KMpL", "B_KMpL", "AverageFuelConsumptionBPlus", "B_KMpL"},
		{"IC_TripData_5", "IC_TripData_5", "TRIP_B", "IPC_FD_13"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal B_MPG_signals[] = {
	{
		{"B_MPG", "B_MPG", "AverageFuelConsumptionBPlus", "AverageFuelConsumptionBPlus"},
		{"IC_TripData_4", "IC_TripData_4", "TRIP_B", "IPC_FD_6"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal B_Total_Dist_Kilometers_signals[] = {
	{
		{"B_Total_Dist_Kilometers", "B_Total_Dist_Kilometers", "PartialOdometerBPlus", "PartialOdometerBPlus"},
		{"IC_TripData_6", "IC_TripData_6", "TRIP_B", "IPC_FD_6"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal B_Total_Dist_Miles_signals[] = {
	{
		{"B_Total_Dist_Miles", "B_Total_Dist_Miles", "PartialOdometerBPlus", "PartialOdometerBPlus"},
		{"IC_TripData_6", "IC_TripData_6", "TRIP_B", "IPC_FD_6"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal BackliteFailSts_signals[] = {
	{
		{nullptr, nullptr, "BackliteFailSts", "BackliteFailSts"},
		{nullptr, nullptr, "PTCM_1", "PTCM_1"},
		{nullptr, nullptr, "BH", "BH2"}
	}
};
static StructCanSignal BackliteSts_signals[] = {
	{
		{nullptr, nullptr, "BackliteSts", "BackliteSts"},
		{nullptr, nullptr, "PTCM_1", "PTCM_1"},
		{nullptr, nullptr, "BH", "BH2"}
	}
};
static StructCanSignal BatPwrUsage_signals[] = {
	{
		{"BatPwrUsage", nullptr, "BatPwrUsage", "BatteryPowerUsage"},
		{"HCP_1", nullptr, "HCP_1", "HYBRID_DISPLAY"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal BatPwrUsageDisp_signals[] = {
	{
		{"BatPwrUsageDisp", "BatPwrUsageDisp", "BatPwrUsageDisp", nullptr},
		{"HCP_DISP", "HCP_DISP", "HCP_DISP", nullptr},
		{"C", "BH", "C1", nullptr}
	},
	{
		{nullptr, nullptr, "BatPwrUsageDisp", nullptr},
		{nullptr, nullptr, "HCP_DISP", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal BattPowerUse_Display_signals[] = {
	{
		{nullptr, nullptr, nullptr, "BattPowerUse_Display"},
		{nullptr, nullptr, nullptr, "HYBRID_POWERTRAIN5"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Batt_CabinPriority1_signals[] = {
	{
		{"Batt_CabinPriority1", "Batt_CabinPriority1", "Batt_CabinPriority1", "Batt_CabinPriority1"},
		{"HU_Schedule1", "HU_Schedule1", "HU_Schedule1", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Batt_CabinPriority1_Sts_signals[] = {
	{
		{"Batt_CabinPriority1_Sts", "Batt_CabinPriority1_Sts", "Batt_CabinPriority1_Sts", "Batt_CabinPriority1_Sts"},
		{"HCP_Schedule1", "HCP_Schedule1", "HCP_Schedule1", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Batt_CabinPriority2_signals[] = {
	{
		{"Batt_CabinPriority2", "Batt_CabinPriority2", "Batt_CabinPriority2", "Batt_CabinPriority2"},
		{"HU_Schedule2", "HU_Schedule2", "HU_Schedule2", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Batt_CabinPriority2_Sts_signals[] = {
	{
		{"Batt_CabinPriority2_Sts", "Batt_CabinPriority2_Sts", "Batt_CabinPriority2_Sts", "Batt_CabinPriority2_Sts"},
		{"HCP_Schedule2", "HCP_Schedule2", "HCP_Schedule2", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Batt_CabinPriority3_signals[] = {
	{
		{"Batt_CabinPriority3", "Batt_CabinPriority3", "Batt_CabinPriority3", "Batt_CabinPriority3"},
		{"HU_Schedule3", "HU_Schedule3", "HU_Schedule3", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Batt_CabinPriority3_Sts_signals[] = {
	{
		{"Batt_CabinPriority3_Sts", "Batt_CabinPriority3_Sts", "Batt_CabinPriority3_Sts", "Batt_CabinPriority3_Sts"},
		{"HCP_Schedule3", "HCP_Schedule3", "HCP_Schedule3", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Batt_ST_Crit_signals[] = {
	{
		{"Batt_ST_Crit", "Batt_ST_Crit", "Batt_ST_Crit", "Batt_ST_Crit"},
		{"PN14_STAT", "PN14_STAT", "STATUS_LIN", "STATUS_LIN"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal Battery_signals[] = {
	{
		{"BATT_VOLT", "BATT_VOLT", "BatteryVoltageLevelHP", "Battery_Volt_1"},
		{"CBC_I3", "CBC_I3", "BATTERY_INFO", "BCM_FD_3"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal BatteryCurrentLevel_signals[] = {
	{
		{nullptr, nullptr, "BatteryCurrentLevel", nullptr},
		{nullptr, nullptr, "BATTERY_INFO", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal BatteryPowerUse_Display_signals[] = {
	{
		{nullptr, nullptr, nullptr, "BatteryPowerUse_Display"},
		{nullptr, nullptr, nullptr, "HYBRID_DISPLAY"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal BatteryPowerUse_DisplayV_signals[] = {
	{
		{nullptr, nullptr, nullptr, "BatteryPowerUse_DisplayV"},
		{nullptr, nullptr, nullptr, "HYBRID_DISPLAY"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal BatteryVoltageLevel_signals[] = {
	{
		{nullptr, nullptr, "BatteryVoltageLevel", nullptr},
		{nullptr, nullptr, "STATUS_BH_BCM2", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal Battery_Volt_2_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Battery_Volt_2"},
		{nullptr, nullptr, nullptr, "BCM_FD_3"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Battery_charge_stat_signals[] = {
	{
		{"BATTERY_CHARGE_STAT", "BATTERY_CHARGE_STAT", "BATTERY_CHARGE_STAT", "BATTERY_CHARGE_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "BATTERY_CHARGE_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal BoostPressureIndication_signals[] = {
	{
		{nullptr, nullptr, "BoostPressureIndication", "BoostPressureIndication"},
		{nullptr, nullptr, "ENGINE7", "ENGINE_FD_6"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal BoostVacGauge_signals[] = {
	{
		{"BoostVacGauge", "BoostVacGauge", nullptr, nullptr},
		{"GW_C_I_12", "GW_C_I_12", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal BrakeFluid_signals[] = {
	{
		{"BRK_FLUID_LO", "BRK_FLUID_LO", "BrakeFluidLevelSts", "BrakeFluidLevelSts"},
		{"CBC_PT1", "CBC_PT1", "STATUS_BH_BCM1", "BCM_FD_9"},
		{"C", "C", "BH", "FD8"}
	},
	{
		{nullptr, nullptr, "BrakeFluidLevelSts", "BrakeFluidLevelSts_BSM"},
		{nullptr, nullptr, "BODY4", "BCM_FD_9"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal BrakeIndicationLampStatus_signals[] = {
	{
		{"BrkIndLmp_On_Rq_ESC", "BrkIndLmp_On_Rq_ESC", "EBDFailSts", "EBDFailSts"},
		{"ESP_B1", "ESP_B1", "BRAKE8", "BRAKE_FD_5"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal BrakePedal_signals[] = {
	{
		{"BrkPdl_Stat", "BrkPdl_Stat", "BrakePedalSwitchNCSts", "BrkPdl_Stat"},
		{"ESP_A1", "ESP_A1", "BCM_COMMAND", "BRAKE_FD_7"},
		{"C", "C", "C1", "FD8"}
	},
	{
		{nullptr, nullptr, "BrkPdl_Stat", nullptr},
		{nullptr, nullptr, "STATUS_CCAN7", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal BrakePedalPressure_signals[] = {
	{
		{nullptr, nullptr, nullptr, "BrakePedalPressure"},
		{nullptr, nullptr, nullptr, "BRAKE_FD_2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Brake_System_Families_signals[] = {
	{
		{nullptr, nullptr, "Brake_System_Families", "Brake_System_Families"},
		{nullptr, nullptr, "Proxy", "Proxy"},
		{nullptr, nullptr, "Proxy", "Proxy"}
	}
};
static StructCanSignal BrkPdl_Flt_signals[] = {
	{
		{"BrkPdl_Flt", "BrkPdl_Flt", "BrakePedalSwitchNOSts", "BrkPdl_Flt"},
		{"ESP_A1", "ESP_A1", "BCM_COMMAND", "BRAKE_FD_7"},
		{"C", "C", "BH", "FD8"}
	},
	{
		{nullptr, nullptr, "BrakePedalSwitchNOSts", nullptr},
		{nullptr, nullptr, "BCM_COMMAND", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal BrkPrss_TMC_signals[] = {
	{
		{"BrkPrss_TMC", "BrkPrss_TMC", "MasterCylinderPressure", "BrakeBoostPressure"},
		{"ESP_A3", "ESP_A3", "BRAKE1", "BRAKE_FD_2"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal BrkTrq_signals[] = {
	{
		{"BrkTrq", "BrkTrq", "BrkTrq", "BrkTrq"},
		{"ESP_A8", "ESP_A8", "BRAKE_TRANSM1", "BRAKE_FD_1"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal Brk_Stat_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Brk_Stat"},
		{nullptr, nullptr, nullptr, "BRAKE_FD_2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal CARGO_LT_STAT_signals[] = {
	{
		{nullptr, nullptr, "CARGO_LT_STAT", "CARGO_LT_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal CATALYST_TEMP_STAT_signals[] = {
	{
		{"CATALYST_TEMP_STAT", "CATALYST_TEMP_STAT", "CATALYST_TEMP_STAT", "CATALYST_TEMP_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	}
};
static StructCanSignal CC_SetSpdDsplMPH_signals[] = {
	{
		{"CC_SetSpdDsplMPH", "CC_SetSpdDsplMPH", "CC_SetSpdDspl_MPH", "CC_SetSpdDspl_MPH"},
		{"ECM_B2", "ECM_B2", "ENGINE10", "ENGINE_FD_3"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal CC_SetSpdDspl_MPH_VDCM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "CC_SetSpdDspl_MPH_VDCM"},
		{nullptr, nullptr, nullptr, "VDCM_PWT2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal CFG_Feature_signals[] = {
	{
		{"CFG_FEATURE", "CFG_FEATURE", nullptr, nullptr},
		{"CFG_RQ", "CFG_RQ", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal CFG_SET_signals[] = {
	{
		{"CFG_SET", "CFG_SET", nullptr, nullptr},
		{"CFG_RQ", "CFG_RQ", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal CFG_STAT_RQ_signals[] = {
	{
		{"CFG_STAT_RQ", "CFG_STAT_RQ", nullptr, nullptr},
		{"CFG_RQ", "CFG_RQ", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal CHRGSystemFail_signals[] = {
	{
		{"CHRG_FAIL", "CHRG_FAIL", "AlternatorFail", "AlternatorFail_W"},
		{"ECM_B3", "ECM_B3", "STATUS_CCAN3", "ENGINE_FD_2"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal CLS_LkSw_Psd_D_signals[] = {
	{
		{"CLS_LkSw_Psd_D", "CLS_LkSw_Psd_D", nullptr, "D_LkSw_Psd"},
		{"DCM_D_MSG", "DCM_D_MSG", nullptr, "DRIVER_DOOR"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal CLS_LkSw_Psd_P_signals[] = {
	{
		{"CLS_LkSw_Psd_P", "CLS_LkSw_Psd_P", nullptr, "P_LkSw_Psd"},
		{"DCM_P_MSG", "DCM_P_MSG", nullptr, "PASS_DOOR"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal CLS_UnlkSw_Psd_D_signals[] = {
	{
		{"CLS_UnlkSw_Psd_D", "CLS_UnlkSw_Psd_D", nullptr, "D_UnlkSw_Psd"},
		{"DCM_D_MSG", "DCM_D_MSG", nullptr, "DRIVER_DOOR"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal CLS_UnlkSw_Psd_P_signals[] = {
	{
		{"CLS_UnlkSw_Psd_P", "CLS_UnlkSw_Psd_P", nullptr, "D_UnlkSw_Psd"},
		{"DCM_P_MSG", "DCM_P_MSG", nullptr, "DRIVER_DOOR"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal CMP_DIR_signals[] = {
	{
		{"CMP_DIR", "CMP_DIR", "CMP_DIR", "CMP_DIR"},
		{"COMPASS_A1", "COMPASS_A1", "COMPASS_A1", "BCM_FD_11"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal CNG_GaLvl_signals[] = {
	{
		{"CNG_GaLvl", nullptr, nullptr, nullptr},
		{"ECM_CNG1", nullptr, nullptr, nullptr},
		{"C", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal CNG_LO_signals[] = {
	{
		{"CNG_LO", nullptr, nullptr, nullptr},
		{"ECM_CNG1", nullptr, nullptr, nullptr},
		{"C", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal COOLENT_LEVEL_STAT_signals[] = {
	{
		{"COOLENT_LEVEL_STAT", "Expecting", "COOLENT_LEVEL_STAT", "COOLENT_LEVEL_STAT"},
		{"IPC_LMPS", "Expecting", "IPC_LMPS", "IPC_FD_3"},
		{"BH", nullptr, "BH", "FD8"}
	}
};
static StructCanSignal COOLING_REQUIRED_STATUS_signals[] = {
	{
		{"COOLING_REQUIRED_STATUS", "COOLING_REQUIRED_STATUS", nullptr, nullptr},
		{"GW_LIN_C_I6", "GW_LIN_C_I6", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal CRUISE_EGD_signals[] = {
	{
		{"CRUISE_EGD", "CRUISE_EGD", "CruiseControlSts", "CruiseControlSts"},
		{"GW_C_I3", "GW_C_I3", "ENGINE10", "ENGINE_FD_3"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal CRUISE_SET_STAT_signals[] = {
	{
		{nullptr, nullptr, "CRUISE_SET_STAT", "CRUISE_SET_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal CabinPreCondReqStat_signals[] = {
	{
		{"CabinPreCondReqStat", nullptr, nullptr, "CabinConditioningSts"},
		{"HCP_1000", nullptr, nullptr, "HYBRID_HVAC"},
		{"C", nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal CapoteFailSts_signals[] = {
	{
		{nullptr, nullptr, "CapoteFailSts", "CapoteFailSts"},
		{nullptr, nullptr, "PTCM_1", "PTCM_1"},
		{nullptr, nullptr, "BH", "BH2"}
	}
};
static StructCanSignal CapoteSts_signals[] = {
	{
		{nullptr, nullptr, "CapoteSts", "CapoteSts"},
		{nullptr, nullptr, "PTCM_1", "PTCM_1"},
		{nullptr, nullptr, "BH", "BH2"}
	}
};
static StructCanSignal Car_Shape_Configuration_signals[] = {
	{
		{nullptr, nullptr, "Car_Shape_Configuration", "Car_Shape_Configuration"},
		{nullptr, nullptr, "Proxy", "Proxy"},
		{nullptr, nullptr, "Proxy", "Proxy"}
	}
};
static StructCanSignal ChargeNow_signals[] = {
	{
		{"ChargeNow", "ChargeNow", "ChargeNow", "ChargeNow"},
		{"Radio_A1", "Radio_A1", "RADIO_B9", "TELEMATIC_FD_15"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal ChargeUntilFull1_signals[] = {
	{
		{"ChargeUntilFull1", "ChargeUntilFull1", "ChargeUntilFull1", "ChargeUntilFull1"},
		{"HU_Schedule1", "HU_Schedule1", "HU_Schedule1", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal ChargeUntilFull1_Sts_signals[] = {
	{
		{"ChargeUntilFull1_Sts", "ChargeUntilFull1_Sts", "ChargeUntilFull1_Sts", "ChargeUntilFull1_Sts"},
		{"HCP_Schedule1", "HCP_Schedule1", "HCP_Schedule1", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal ChargeUntilFull2_signals[] = {
	{
		{"ChargeUntilFull2", "ChargeUntilFull2", "ChargeUntilFull2", "ChargeUntilFull2"},
		{"HU_Schedule2", "HU_Schedule2", "HU_Schedule2", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal ChargeUntilFull2_Sts_signals[] = {
	{
		{"ChargeUntilFull2_Sts", "ChargeUntilFull2_Sts", "ChargeUntilFull2_Sts", "ChargeUntilFull2_Sts"},
		{"HCP_Schedule2", "HCP_Schedule2", "HCP_Schedule2", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal ChargeUntilFull3_signals[] = {
	{
		{"ChargeUntilFull3", "ChargeUntilFull3", "ChargeUntilFull3", "ChargeUntilFull3"},
		{"HU_Schedule3", "HU_Schedule3", "HU_Schedule3", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal ChargeUntilFull3_Sts_signals[] = {
	{
		{"ChargeUntilFull3_Sts", "ChargeUntilFull3_Sts", "ChargeUntilFull3_Sts", "ChargeUntilFull3_Sts"},
		{"HCP_Schedule3", "HCP_Schedule3", "HCP_Schedule3", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal ChargingDestinationPwr_signals[] = {
	{
		{nullptr, nullptr, nullptr, "ChargingDestinationPwr"},
		{nullptr, nullptr, nullptr, "TELEMATIC_FD_15"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal ChargingDestinationVoltage_signals[] = {
	{
		{nullptr, nullptr, nullptr, "ChargingDestinationVoltage"},
		{nullptr, nullptr, nullptr, "TELEMATIC_FD_15"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal ChargingLevel_signals[] = {
	{
		{"ChargingLevel", "ChargingLevel", "ChargingLevel", "ChargingLevelForDisplay"},
		{"GW_C_I_14", "HCP_1000", "HCP_1000", "HYBRID_DISPLAY"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal ChargingSysSts_signals[] = {
	{
		{"ChargingSysSts", "NANA Hybrid Only", "ChargingSysSts", "ChargeSystemSts_DPT"},
		{"GW_C_I_14", "NANA Hybrid Only", "HCP_1000", "HYBRID_DISPLAY"},
		{"BH", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal ChrgSysFault_signals[] = {
	{
		{"ChrgSysFault", "NANA Hybrid Only", "ChrgSysFault", "ChargeSystemFault_DPT"},
		{"HCP_1000", "NANA Hybrid Only", "HCP_1000", "HYBRID_DISPLAY"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal Clear_Trailer_TPM_Settings_signals[] = {
	{
		{"Clear_Trailer_TPM_Settings", "Clear_Trailer_TPM_Settings", nullptr, "Clear_Trailer_TPM_Settings"},
		{"Radio_A4", "Radio_A4", nullptr, "Radio_A4"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal ClimateSchd1_Day_signals[] = {
	{
		{nullptr, nullptr, "ClimateSchd1_Day", "ClimateSchd1_Day"},
		{nullptr, nullptr, "HU_ClimateSchedule1", "CLIMATE_SCHEDULE_HU1"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal ClimateSchd1_Day_Sts_signals[] = {
	{
		{nullptr, nullptr, "ClimateSchd1_Day_Sts", "ClimateSchd1_Day_Sts"},
		{nullptr, nullptr, "HCP_ClimateSchedule1", "CLIMATE_SCHEDULE_HCP1"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal ClimateSchd1_Departure_Hr_signals[] = {
	{
		{nullptr, nullptr, "ClimateSchd1_Departure_Hr", "ClimateSchd1_Departure_Hr"},
		{nullptr, nullptr, "HU_ClimateSchedule1", "CLIMATE_SCHEDULE_HU1"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal ClimateSchd1_Departure_Hr_Sts_signals[] = {
	{
		{nullptr, nullptr, "ClimateSchd1_Departure_Hr_Sts", "ClimateSchd1_Departure_Hr_Sts"},
		{nullptr, nullptr, "HCP_ClimateSchedule1", "CLIMATE_SCHEDULE_HCP1"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal ClimateSchd1_Departure_Min_signals[] = {
	{
		{nullptr, nullptr, "ClimateSchd1_Departure_Min", "ClimateSchd1_Departure_Min"},
		{nullptr, nullptr, "HU_ClimateSchedule1", "CLIMATE_SCHEDULE_HU1"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal ClimateSchd1_Departure_Min_Sts_signals[] = {
	{
		{nullptr, nullptr, "ClimateSchd1_Departure_Min_Sts", "ClimateSchd1_Departure_Min_Sts"},
		{nullptr, nullptr, "HCP_ClimateSchedule1", "CLIMATE_SCHEDULE_HCP1"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal ClimateSchd2_Day_signals[] = {
	{
		{nullptr, nullptr, "ClimateSchd2_Day", "ClimateSchd2_Day"},
		{nullptr, nullptr, "HU_ClimateSchedule2", "CLIMATE_SCHEDULE_HU1"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal ClimateSchd2_Day_Sts_signals[] = {
	{
		{nullptr, nullptr, "ClimateSchd2_Day_Sts", "ClimateSchd2_Day_Sts"},
		{nullptr, nullptr, "HCP_ClimateSchedule2", "CLIMATE_SCHEDULE_HCP1"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal ClimateSchd2_Departure_Hr_signals[] = {
	{
		{nullptr, nullptr, "ClimateSchd2_Departure_Hr", "ClimateSchd2_Departure_Hr"},
		{nullptr, nullptr, "HU_ClimateSchedule2", "CLIMATE_SCHEDULE_HU1"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal ClimateSchd2_Departure_Hr_Sts_signals[] = {
	{
		{nullptr, nullptr, "ClimateSchd2_Departure_Hr_Sts", "ClimateSchd2_Departure_Hr_Sts"},
		{nullptr, nullptr, "HCP_ClimateSchedule2", "CLIMATE_SCHEDULE_HCP1"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal ClimateSchd2_Departure_Min_signals[] = {
	{
		{nullptr, nullptr, "ClimateSchd2_Departure_Min", "ClimateSchd2_Departure_Min"},
		{nullptr, nullptr, "HU_ClimateSchedule2", "CLIMATE_SCHEDULE_HU1"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal ClimateSchd2_Departure_Min_Sts_signals[] = {
	{
		{nullptr, nullptr, "ClimateSchd2_Departure_Min_Sts", "ClimateSchd2_Departure_Min_Sts"},
		{nullptr, nullptr, "HCP_ClimateSchedule2", "CLIMATE_SCHEDULE_HCP1"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal Climate_Cabin_Temp1_signals[] = {
	{
		{nullptr, nullptr, "Climate_Cabin_Temp1", "Climate_Cabin_Temp1"},
		{nullptr, nullptr, "HU_ClimateSchedule1", "CLIMATE_SCHEDULE_HU1"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal Climate_Cabin_Temp1_Sts_signals[] = {
	{
		{nullptr, nullptr, "Climate_Cabin_Temp1_Sts", "Climate_Cabin_Temp1_Sts"},
		{nullptr, nullptr, "HCP_ClimateSchedule1", "CLIMATE_SCHEDULE_HCP1"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal Climate_Cabin_Temp2_signals[] = {
	{
		{nullptr, nullptr, "Climate_Cabin_Temp2", "Climate_Cabin_Temp2"},
		{nullptr, nullptr, "HU_ClimateSchedule2", "CLIMATE_SCHEDULE_HU1"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal Climate_Cabin_Temp2_Sts_signals[] = {
	{
		{nullptr, nullptr, "Climate_Cabin_Temp2_Sts", "Climate_Cabin_Temp2_Sts"},
		{nullptr, nullptr, "HCP_ClimateSchedule2", "CLIMATE_SCHEDULE_HCP1"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal Close_Backlite_ButtonSts_signals[] = {
	{
		{nullptr, nullptr, "Close_Backlite_ButtonSts", "Close_Backlite_ButtonSts"},
		{nullptr, nullptr, "CTRL_PTCM", "CTRL_PTCM"},
		{nullptr, nullptr, "BH", "BH2"}
	}
};
static StructCanSignal Close_Capote_ButtonSts_signals[] = {
	{
		{nullptr, nullptr, "Close_Capote_ButtonSts", "Close_Capote_ButtonSts"},
		{nullptr, nullptr, "CTRL_PTCM", "CTRL_PTCM"},
		{nullptr, nullptr, "BH", "BH2"}
	}
};
static StructCanSignal Close_Tonneau_ButtonSts_signals[] = {
	{
		{nullptr, nullptr, "Close_Tonneau_ButtonSts", "Close_Tonneau_ButtonSts"},
		{nullptr, nullptr, "CTRL_PTCM", "CTRL_PTCM"},
		{nullptr, nullptr, "BH", "BH2"}
	}
};
static StructCanSignal Cluster_display_type_signals[] = {
	{
		{nullptr, nullptr, "Cluster_display_type", "Cluster_display_type"},
		{nullptr, nullptr, "Proxy", "Proxy"},
		{nullptr, nullptr, "Proxy", "Proxy"}
	}
};
static StructCanSignal Command_01_signals[] = {
	{
		{"Command_01", "Command_01", "Command_01Sts", "Command_01Sts"},
		{"SWS_8", "SWS_8", "SWC", "BCM_FD_14"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Command_02_signals[] = {
	{
		{"Command_02", "Command_02", "Command_02Sts", "Command_02Sts"},
		{"SWS_8", "SWS_8", "SWC", "BCM_FD_14"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Command_03_signals[] = {
	{
		{"Command_03", "Command_03", "Command_03Sts", "Command_03Sts"},
		{"SWS_8", "SWS_8", "SWC", "BCM_FD_14"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Command_04_signals[] = {
	{
		{"Command_04", "Command_04", "Command_04Sts", "Command_04Sts"},
		{"SWS_8", "SWS_8", "SWC", "BCM_FD_14"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Command_05_signals[] = {
	{
		{"Command_05", "Command_05", "Command_05Sts", "Command_05Sts"},
		{"SWS_8", "SWS_8", "SWC", "BCM_FD_14"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Command_07_signals[] = {
	{
		{"Command_07", "Command_07", "Command_07Sts", "Command_07Sts"},
		{"SWS_8", "SWS_8", "SWC", "BCM_FD_14"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Command_08_signals[] = {
	{
		{"Command_08", "Command_08", "Command_08Sts", "Command_08Sts"},
		{"SWS_8", "SWS_8", "SWC", "BCM_FD_14"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Command_09_signals[] = {
	{
		{"Command_09", "Command_09", "Command_09Sts", "Command_09Sts"},
		{"SWS_8", "SWS_8", "SWC", "BCM_FD_14"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Command_10_signals[] = {
	{
		{"Command_10", "Command_10", "Command_10Sts", "Command_10Sts"},
		{"SWS_8", "SWS_8", "SWC", "BCM_FD_14"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Command_11_signals[] = {
	{
		{"Command_11", "Command_11", "Command_11Sts", "Command_11Sts"},
		{"SWS_8", "SWS_8", "SWC", "BCM_FD_14"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal Command_12_signals[] = {
	{
		{"Command_12", "Command_12", "Command_12Sts", "Command_12Sts"},
		{"SWS_8", "SWS_8", "SWC", "BCM_FD_14"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal Command_13_signals[] = {
	{
		{"Command_13", "Command_13", "Command_13Sts", "Command_13Sts"},
		{"SWS_8", "SWS_8", "SWC", "BCM_FD_14"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal Command_14_signals[] = {
	{
		{"Command_14", "Command_14", "Command_14Sts", "Command_14Sts"},
		{"SWS_8", "SWS_8", "SWC", "BCM_FD_14"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal Command_15_signals[] = {
	{
		{"Command_15", "Command_15", "Command_15Sts", "Command_15Sts"},
		{"SWS_8", "SWS_8", "SWC", "BCM_FD_14"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal CompStat_signals[] = {
	{
		{"CompStat", nullptr, "CompStat", "CompStat"},
		{"GW_LIN_C_I5", nullptr, "STATUS_HCP", "STATUS_HCP"},
		{"BH", nullptr, "BH", "BH2"}
	}
};
static StructCanSignal CompressorSts_signals[] = {
	{
		{nullptr, nullptr, "CompressorSts", "CompressorSts"},
		{nullptr, nullptr, "STATUS_CCAN3", "ENGINE_FD_7"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal Connected_Services_Presence_signals[] = {
	{
		{"EC_AudTel4B", "EC_AudTel4B  EC18_Byte5", "Connected_Services_Presence", "Connected_Services_Presence"},
		{"EcuCfg18", "EcuCfg18", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal ConsumptionUnit_signals[] = {
	{
		{"ConsumptionUnit", "ConsumptionUnit", "ConsumptionUnit", "Consum_Unit"},
		{"GW_LIN_C_I2", "GW_LIN_C_I2", "IPC_VEHICLE_SETUP", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal ConsumptionUnit_Req_signals[] = {
	{
		{nullptr, nullptr, "ConsumptionUnit_Req", "Consum_Unit_Req"},
		{nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP", "TELEMATIC_VEHICLE_SETUP"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal CruiseControlLampSts_signals[] = {
	{
		{nullptr, nullptr, nullptr, "CruiseControlLampSts"},
		{nullptr, nullptr, nullptr, "ENGINE_FD_3"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal CruiseControlLampSts_VDCM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "CruiseControlLampSts_VDCM"},
		{nullptr, nullptr, nullptr, "VDCM_PWT2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal CruiseControlOnOffSts_signals[] = {
	{
		{"CruiseControlOnOffSts", "CruiseControlOnOffSts", "CruiseControlOnOffSts", "CruiseControlOnOffSts"},
		{"SCCM_CrsCtrl", "SCCM_CrsCtrl", "SCCM_CRS_CTRL", "BCM_FD_13"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal CruiseControlSts_VDCM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "CruiseControlSts_VDCM"},
		{nullptr, nullptr, nullptr, "VDCM_PWT2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Cruise_Lamp_Stat_signals[] = {
	{
		{"NCConlyNA_DASMSts", "NCConlyNA_DASMSts", "CruiseControlLampSts", "CruiseControlLampSts"},
		{"DAS_A4", "DAS_A4", "ENGINE10", "ENGINE_FD_3"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal CrusCnclSwitch_signals[] = {
	{
		{"CrusCnclSwitch", "CrusCnclSwitch", "CrusCnclSwitch", "CrusCnclSwitch"},
		{"SCCM_CrsCtrl", "SCCM_CrsCtrl", "SCCM_CRS_CTRL", "BCM_FD_13"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal CurrentGear_signals[] = {
	{
		{"Gr", "CurrentGear", nullptr, nullptr},
		{"GW_C1", "TCM_A7", nullptr, nullptr},
		{"BH", "C", nullptr, nullptr}
	}
};
static StructCanSignal DC_EstChargeTime1_signals[] = {
	{
		{nullptr, nullptr, nullptr, "DC_EstChargeTime1"},
		{nullptr, nullptr, nullptr, "VDCM_HMI"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal DC_EstChargeTime2_signals[] = {
	{
		{nullptr, nullptr, nullptr, "DC_EstChargeTime2"},
		{nullptr, nullptr, nullptr, "VDCM_HMI"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal DC_PwrLev_signals[] = {
	{
		{nullptr, nullptr, nullptr, "DC_PwrLev"},
		{nullptr, nullptr, nullptr, "IPC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal DC_PwrLev_Req_signals[] = {
	{
		{nullptr, nullptr, nullptr, "DC_PwrLev_Req"},
		{nullptr, nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal DOORS_STAT_signals[] = {
	{
		{nullptr, nullptr, "DOORS_STAT", "DOORS_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal DRIVE_STYLE_SELECTOR_signals[] = {
	{
		{nullptr, nullptr, "DRIVE_STYLE_SELECTOR", "DRIVE_STYLE_SELECTOR"},
		{nullptr, nullptr, "Proxy", "Proxy"},
		{nullptr, nullptr, "Proxy", "Proxy"}
	}
};
static StructCanSignal DRV_AJAR_signals[] = {
	{
		{"DRV_AJAR", "DRV_AJAR", "DriverDoorSts", "DriverDoorSts"},
		{"CBC_I2", "CBC_I2", "STATUS_BH_BCM1", "STATUS_BH_BCM1"},
		{"BH", "BH", "BH", "BH2"}
	},
	{
		{nullptr, nullptr, "E1DriverDoorSts", nullptr},
		{nullptr, nullptr, "ELATCH1", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal DR_LKD_signals[] = {
	{
		{"DR_LKD", "DR_LKD", "DoorLockLastElSts", "DoorLockLastElSts"},
		{"CBC_I2", "CBC_I2", "STATUS_BH_BCM1", "BCM_FD_9"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Damping_Tuning_Set_signals[] = {
	{
		{nullptr, nullptr, "Damping_Tuning_Set", "Damping_Tuning_Set"},
		{nullptr, nullptr, "Proxy", "Proxy"},
		{nullptr, nullptr, "Proxy", "Proxy"}
	}
};
static StructCanSignal Damping_system_stat_signals[] = {
	{
		{"DAMPING_SYSTEM_STAT", "DAMPING_SYSTEM_STAT", "DAMPING_SYSTEM_STAT", "DAMPING_SYSTEM_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "DAMPING_SYSTEM_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal Day_Night_Mode_signals[] = {
	{
		{"DAY_LGT_MD", "DAY_LGT_MD", "InternalLightSts", "DAY_LGT_MD"},
		{"CBC_I2", "CBC_I2", "STATUS_BH_BCM2", "BCM_FD_10"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal DaysToService_signals[] = {
	{
		{nullptr, "DaysToService", "DaysToService", "DaysToService"},
		{nullptr, "ServiceInfo", "SERVICEINFO2", "IPC_FD_2"},
		{nullptr, "BH", "BH", "FD8"}
	}
};
static StructCanSignal DeceleratorSts_signals[] = {
	{
		{"DeceleratorSts", "DeceleratorSts", "DeceleratorSts", "DeceleratorSts"},
		{"SCCM_CrsCtrl", "SCCM_CrsCtrl", "SCCM_CRS_CTRL", "BCM_FD_13"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal Def_stat_signals[] = {
	{
		{"DEF_STAT", "DEF_STAT", "DEF_STAT", "DEF_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "DEF_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal Displacement_signals[] = {
	{
		{"DISPLACEMENT", "DISPLACEMENT", "Engine_Type", "Engine_Type"},
		{"ENG_CFG", "ENG_CFG", "Proxy", "Proxy"},
		{"C", "C", "Proxy", "Proxy"}
	}
};
static StructCanSignal DistanceToCharge_signals[] = {
	{
		{nullptr, nullptr, nullptr, "DistanceToCharge"},
		{nullptr, nullptr, nullptr, "TELEMATIC_FD_15"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal DistanceToService_signals[] = {
	{
		{nullptr, nullptr, "DistanceToService", "DistanceToService"},
		{nullptr, nullptr, "SERVICEINFO2", "IPC_FD_2"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal DistanceUnit_signals[] = {
	{
		{"DistanceUnit", "DistanceUnit", "DistanceUnit", "Dist_Unit"},
		{"GW_LIN_C_I2", "GW_LIN_C_I2", "IPC_VEHICLE_SETUP", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Do_Not_Repeat1_signals[] = {
	{
		{"Do_Not_Repeat1", "Do_Not_Repeat1", "Do_Not_Repeat1", "Do_Not_Repeat1"},
		{"HU_Schedule1", "HU_Schedule1", "HU_Schedule1", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Do_Not_Repeat1_Sts_signals[] = {
	{
		{"Do_Not_Repeat1_Sts", "Do_Not_Repeat1_Sts", "Do_Not_Repeat1_Sts", "Do_Not_Repeat1_Sts"},
		{"HCP_Schedule1", "HCP_Schedule1", "HCP_Schedule1", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Do_Not_Repeat2_signals[] = {
	{
		{"Do_Not_Repeat2", "Do_Not_Repeat2", "Do_Not_Repeat2", "Do_Not_Repeat2"},
		{"HU_Schedule2", "HU_Schedule2", "HU_Schedule2", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Do_Not_Repeat2_Sts_signals[] = {
	{
		{"Do_Not_Repeat2_Sts", "Do_Not_Repeat2_Sts", "Do_Not_Repeat2_Sts", "Do_Not_Repeat2_Sts"},
		{"HCP_Schedule2", "HCP_Schedule2", "HCP_Schedule2", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Do_Not_Repeat3_signals[] = {
	{
		{"Do_Not_Repeat3", "Do_Not_Repeat3", "Do_Not_Repeat3", "Do_Not_Repeat3"},
		{"HU_Schedule3", "HU_Schedule3", "HU_Schedule3", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Do_Not_Repeat3_Sts_signals[] = {
	{
		{"Do_Not_Repeat3_Sts", "Do_Not_Repeat3_Sts", "Do_Not_Repeat3_Sts", "Do_Not_Repeat3_Sts"},
		{"HCP_Schedule3", "HCP_Schedule3", "HCP_Schedule3", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal DoorLockStatus_signals[] = {
	{
		{"DR_LK_STAT", "DR_LK_STAT", "DoorLockLastElSts", "DoorLockLastElSts"},
		{"CBC_I2", "CBC_I2", "STATUS_BH_BCM1", "BCM_FD_9"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal DpfDefWarningStatus_signals[] = {
	{
		{nullptr, "PFW", "DPFSts", nullptr},
		{nullptr, "ECM_DIESEL", "STATUS_CCAN4", nullptr},
		{nullptr, "C", "BH", nullptr}
	}
};
static StructCanSignal DriveStyleSts_signals[] = {
	{
		{nullptr, nullptr, "DriveStyleSts", "DriveModeSts"},
		{nullptr, nullptr, "BODY2", "TRANSM_FD_4"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal DriverBelt_signals[] = {
	{
		{"DRV_SEATBELT", "DRV_SEATBELT", "SBR1RowDriverSeatSts", "SBR1RowDriverSeatSts"},
		{"ORC_A1", "ORC_A1", "AIRBAG1", "ORC_FD_1"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal DriverPowerReq_signals[] = {
	{
		{nullptr, nullptr, "DriverPowerReq", nullptr},
		{nullptr, nullptr, "ENGINE4", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal DrvMdHMI_2_signals[] = {
	{
		{"DrvMdHMI_2", nullptr, nullptr, nullptr},
		{"CBC_I6", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal DrvMdHMI_3_signals[] = {
	{
		{"DrvMdHMI_3", nullptr, nullptr, nullptr},
		{"CBC_I6", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal DrvMdHMI_4_signals[] = {
	{
		{"DrvMdHMI_4", nullptr, nullptr, nullptr},
		{"CBC_I6", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal DrvRqShftROT_signals[] = {
	{
		{"DrvRqShftROT", "DRV_RQ_SHFT", "ShiftLeverPositionReq", nullptr},
		{"SBW_ROT1", nullptr, "SC", nullptr},
		{"C", nullptr, "C1", nullptr}
	}
};
static StructCanSignal Dsbl_Loss_Of_Com_signals[] = {
	{
		{"Dsbl_Loss_Of_Com", "Dsbl_Loss_Of_Com", nullptr, nullptr},
		{"TGW_CFG_11", "TGW_CFG_11", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal EBL_STAT_signals[] = {
	{
		{"EBL_Stat", "EBL_Stat", "RHeatedWindowSts", "EBL_Stat"},
		{"HVAC_A1", "HVAC_A1", "EXTERNAL_LIGHTS", "BCM_FD_27"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal EB_Power_signals[] = {
	{
		{"EB_Pwr", nullptr, nullptr, nullptr},
		{"ECM_DIESEL2", nullptr, nullptr, nullptr},
		{"C", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal ECMDriverInstruction_signals[] = {
	{
		{"ECM_MSG_RQ", "ECM_MSG_RQ", nullptr, nullptr},
		{"ECM_B8", "ECM_B8", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal ECO_MODE_STAT_signals[] = {
	{
		{nullptr, nullptr, "ECO_MODE_STAT", "ECO_MODE_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal EC_AudTel3B_signals[] = {
	{
		{"EC_AudTel3B", "EC_AudTel3B", nullptr, nullptr},
		{"EcuCfg16", "EcuCfg16", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal EC_Cluster1A_signals[] = {
	{
		{"EC_Cluster1A", "EC_Cluster1A", nullptr, nullptr},
		{"EcuCfg4", "EcuCfg4", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal EC_MirrStat_signals[] = {
	{
		{"EC_MirrStat", "EC_MirrStat", nullptr, "EC_MirrStat"},
		{"CBC_I1", "CBC_I1", nullptr, "BODY_CNTRL3"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal ECharge_SOC_signals[] = {
	{
		{nullptr, "Echarge_SOCRange_Cnfm", "ECharge_SOC_Range", "ECharge_SOC"},
		{nullptr, "HCP_1", "IPC_VEHICLE_SETUP4", "IPC_VEHICLE_SETUP"},
		{nullptr, "C", "BH", "FD8"}
	}
};
static StructCanSignal ELDActive_signals[] = {
	{
		{nullptr, nullptr, "ELDActive", nullptr},
		{nullptr, nullptr, "BRAKE7", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal ELEC_STAB_STAT_signals[] = {
	{
		{"ELEC_STAB_STAT", "ELEC_STAB_STAT", "ELEC_STAB_STAT", "ELEC_STAB_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "ELEC_STAB_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal EModeSwPsd_signals[] = {
	{
		{"EModeSwPsd", nullptr, nullptr, nullptr},
		{"TGW_A1", nullptr, nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal EPBHoldSts_signals[] = {
	{
		{"EPBSts", "EPBSts", "EPBSts", "EPBSts"},
		{"EPB_1", "EPB_1", "STATUS_CCAN5", "BRAKE_FD_4"},
		{"C", "C", "BH", "FD8"}
	},
	{
		{nullptr, nullptr, "EPBSts", ""},
		{nullptr, nullptr, "STATUS_EPB", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal EPB_WARN_STAT_signals[] = {
	{
		{"EPB_WARN_STAT", "EPB_WARN_STAT", "EPB_WARN_STAT", "EPB_WARN_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "EPB_WARN_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal EPS_Configuration_Families_signals[] = {
	{
		{nullptr, nullptr, "EPS_Configuration_Families", nullptr},
		{nullptr, nullptr, "Proxy", nullptr},
		{nullptr, nullptr, "Proxy", nullptr}
	}
};
static StructCanSignal EPS_DrvMd_CfgSts_signals[] = {
	{
		{"EPS_DrvMd_CfgSts", "EPS_DrvMd_CfgSts_TMI", nullptr, nullptr},
		{"CBC_I6", "CBC_I7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal EPS_MODE_REQ_signals[] = {
	{
		{"EPS_MODE_REQ", "EPS_MODE_REQ", nullptr, nullptr},
		{"Radio_A1", "Radio_A1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal EPS_MODE_STAT_signals[] = {
	{
		{"EPS_MODE_STAT", "EPS_MODE_STAT", nullptr, nullptr},
		{"GW_LIN_C_I2", "GW_LIN_C_I2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal EPS_Stat_signals[] = {
	{
		{"EPS_STAT", "EPS_STAT", "EPS_STAT", "EPS_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "EPS_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal EPS_Warn_Disp_Rq_signals[] = {
	{
		{"EPS_Warn_Disp_Rq", "EPS_Warn_Disp_Rq", "EPS_Warn_Disp_Rq", "EPS_Warn_Disp_Rq"},
		{"GW_LIN_C_I2", "EPS_A1", "C2_IGW1", "EPS_FD_2"},
		{"BH", "C", "C1", "FD8"}
	},
	{
		{nullptr, "EPS_Warn_Disp_Rq", nullptr, nullptr},
		{nullptr, "GW_LIN_C_I2", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal ESCActive_Timer_signals[] = {
	{
		{"BrkIntrvntn_Actv_ESP", "BrkIntrvntn_Actv_ESP", "ESCActive", "ESCActive"},
		{"ESP_A1", "ESP_A1", "BRAKE1", "BRAKE_FD_2"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal ESC_CtrlLmp_Info_signals[] = {
	{
		{"ESC_CtrlLmp_Info", "ESC_CtrlLmp_Info", "ESCFailSts", "ESCFailSts"},
		{"ESP_B1", "ESP_B1", "BRAKE8", "BRAKE_FD_5"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal ESC_DrvMd_CfgSts_signals[] = {
	{
		{"ESC_DrvMd_CfgSts", "ESC_DrvMd_CfgSts_TMI", nullptr, nullptr},
		{"CBC_I6", "CBC_I7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal ESC_OFF_Hrd_Sft_Button_sts_signals[] = {
	{
		{"ESC_OFF_Hrd_Sft_Button_sts", "ESC_OFF_Hrd_Sft_Button_sts", nullptr, nullptr},
		{"GW_LIN_C_I2", "GW_LIN_C_I2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal ESC_OFF_STAT_signals[] = {
	{
		{nullptr, nullptr, "ESC_OFF_STAT", "ESC_OFF_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal ESC_Sft_btn_status_signals[] = {
	{
		{"ESC_Sft_btn_status", "ESC_Sft_btn_status", nullptr, nullptr},
		{"Radio_A1", "Radio_A1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal ESC_sftbtn_launch_sel_signals[] = {
	{
		{"ESC_sftbtn_launch_sel", "ESC_sftbtn_launch_sel", nullptr, nullptr},
		{"GW_LIN_C_I2", "GW_LIN_C_I2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal ESP_Off_IndLmp_On_Rq_signals[] = {
	{
		{"ESP_Off_IndLmp_On_Rq", "ESP_Off_IndLmp_On_Rq", nullptr, nullptr},
		{"GW_C_I3", "ESP_B1", nullptr, nullptr},
		{"BH", "C", nullptr, nullptr}
	}
};
static StructCanSignal ESS_ENG_ST_signals[] = {
	{
		{"ESS_ENG_ST", "ESS_ENG_ST", "ESS_ENG_ST", "ESS_ENG_ST_W"},
		{"GW_C_I7", "GW_C_I7", "STATUS_CCAN3", "ENGINE_FD_2"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal ESS_ENG_ST_PHEV_signals[] = {
	{
		{nullptr, "ESS_ENG_ST_PHEV", nullptr, nullptr},
		{nullptr, "ECM_A1_PHEV", nullptr, nullptr},
		{nullptr, "C", nullptr, nullptr}
	}
};
static StructCanSignal ESave_signals[] = {
	{
		{nullptr, "Echarge_Type_Cnfm", "ESave", "ESave"},
		{nullptr, "HCP_1", "IPC_VEHICLE_SETUP2", "IPC_VEHICLE_SETUP"},
		{nullptr, "C", "BH", "FD8"}
	}
};
static StructCanSignal ESaveReq_signals[] = {
	{
		{nullptr, nullptr, "ESaveReq", "ESave_req"},
		{nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP2", "TELEMATIC_VEHICLE_SETUP"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal ETCM_Present_signals[] = {
	{
		{"NetCfg_ITBM", "NetCfg_ITBM", nullptr, nullptr},
		{"NET_CFG_PT", "NET_CFG_PT", nullptr, nullptr},
		{"BH", "B", nullptr, nullptr}
	}
};
static StructCanSignal ETC_Control_Stat_signals[] = {
	{
		{"ETC_CONTROL_STAT", "ETC_CONTROL_STAT", "ETC_CONTROL_STAT", "ETC_CONTROL_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "ETC_CONTROL_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal ETC_IND_LMP_signals[] = {
	{
		{"ETC_IND_LMP", "ETC_IND_LMP", "ETCFailSts", "ETCFailSts"},
		{"ECM_INDICATORS", "ECM_INDICATORS", "STATUS_ECM", "ENGINE_FD_7"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal EV_ConsumptionUnit_signals[] = {
	{
		{nullptr, nullptr, "EVConsumptionUnit", nullptr},
		{nullptr, nullptr, "IPC_VEHICLE_SETUP2", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal EV_ConsumptionUnit_Req_signals[] = {
	{
		{nullptr, nullptr, "EV_ConsumptionUnit_Req", nullptr},
		{nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP2", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal EXH_BRK_STAT_signals[] = {
	{
		{nullptr, nullptr, "EXH_BRK_STAT", "EXH_BRK_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal E_Mode_Sts_signals[] = {
	{
		{"E_Mode_Sts", nullptr, nullptr, nullptr},
		{"CBC_I6", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal Ecall_Button_Config_signals[] = {
	{
		{nullptr, nullptr, "Ecall_Button_Config", "Ecall_Button_Config"},
		{nullptr, nullptr, "Proxy", "Proxy"},
		{nullptr, nullptr, "Proxy", "Proxy"}
	}
};
static StructCanSignal Echarge_SOC_req_signals[] = {
	{
		{nullptr, nullptr, "ECharge_SOC_Range_Req", "Echarge_SOC_req"},
		{nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP4", "TELEMATIC_VEHICLE_SETUP"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal EcoIndexOnIPC_signals[] = {
	{
		{nullptr, nullptr, "EcoIndexOnIPC", nullptr},
		{nullptr, nullptr, "STATUS_TELEMATIC", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal EconShftRq_signals[] = {
	{
		{"EconShftRq", nullptr, "GearShiftIndication", "GearShiftIndication"},
		{"ECM_B2", nullptr, "STATUS_CCAN4", "ENGINE_FD_6"},
		{"C", nullptr, "BH", "FD8"}
	}
};
static StructCanSignal ElecClntHtrInletTemp_signals[] = {
	{
		{"ElecClntHtrInletTemp", nullptr, nullptr, "ElecClntHtrInletTemp"},
		{"HCP_2", nullptr, nullptr, "HYBRID_HVAC"},
		{"C", nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal ElecCoolantHtrPwr_signals[] = {
	{
		{"ElecCoolantHtrPwr", nullptr, nullptr, "ElecCoolantHtrPwr"},
		{"GW_LIN_C_I4", nullptr, nullptr, "STATUS_HCP"},
		{"BH", nullptr, nullptr, "BH2"}
	}
};
static StructCanSignal Electric_Dist_Kilometers_signals[] = {
	{
		{"Electric_Dist_Kilometers", "Electric_Dist_Kilometers", "Electric_Dist_Kilometers", "Electric_Dist_Kilometers"},
		{"IC_TripData_8", "IC_TripData_8", "TRIP_D", "IPC_FD_10"},
		{"C", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Electric_Dist_Miles_signals[] = {
	{
		{"Electric_Dist_Miles", "Electric_Dist_Miles", "Electric_Dist_Miles", "Electric_Dist_Miles"},
		{"IC_TripData_7", "IC_TripData_7", "TRIP_D", "IPC_FD_10"},
		{"C", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Electric_Wrench_Stat_signals[] = {
	{
		{"ELECTRIC_WRENCH_STAT", "ELECTRIC_WRENCH_STAT", "ELECTRIC_WRENCH_STAT", "ELECTRIC_WRENCH_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "BH", "BH", "FD8"}
	},
	{
		{nullptr, "ELECTRIC_WRENCH_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal ElectrochromicFailSts_signals[] = {
	{
		{nullptr, nullptr, "ElectrochromicFailSts", "ElectrochromicFailSts"},
		{nullptr, nullptr, "PTCM_1", "PTCM_1"},
		{nullptr, nullptr, "BH", "BH2"}
	}
};
static StructCanSignal ElectrochromicSts_signals[] = {
	{
		{nullptr, nullptr, "ElectrochromicSts", "ElectrochromicSts"},
		{nullptr, nullptr, "PTCM_1", "PTCM_1"},
		{nullptr, nullptr, "BH", "BH2"}
	}
};
static StructCanSignal Enable_ClimateSchd1_signals[] = {
	{
		{nullptr, nullptr, "Enable_ClimateSchd1", "Enable_ClimateSchd1"},
		{nullptr, nullptr, "HU_ClimateSchedule1", "CLIMATE_SCHEDULE_HU1"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal Enable_ClimateSchd1_Sts_signals[] = {
	{
		{nullptr, nullptr, "Enable_ClimateSchd1_Sts", "Enable_ClimateSchd1_Sts"},
		{nullptr, nullptr, "HCP_ClimateSchedule1", "CLIMATE_SCHEDULE_HCP1"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal Enable_ClimateSchd2_signals[] = {
	{
		{nullptr, nullptr, "Enable_ClimateSchd2", "Enable_ClimateSchd2"},
		{nullptr, nullptr, "HU_ClimateSchedule2", "CLIMATE_SCHEDULE_HU1"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal Enable_ClimateSchd2_Sts_signals[] = {
	{
		{nullptr, nullptr, "Enable_ClimateSchd2_Sts", "Enable_ClimateSchd2_Sts"},
		{nullptr, nullptr, "HCP_ClimateSchedule2", "CLIMATE_SCHEDULE_HCP1"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal Enable_Schedule1_signals[] = {
	{
		{"Enable_Schedule1", "Enable_Schedule1", "Enable_Schedule1", "Enable_Schedule1"},
		{"HU_Schedule1", "HU_Schedule1", "HU_Schedule1", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Enable_Schedule2_signals[] = {
	{
		{"Enable_Schedule2", "Enable_Schedule2", "Enable_Schedule2", "Enable_Schedule2"},
		{"HU_Schedule2", "HU_Schedule2", "HU_Schedule2", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Enable_Schedule3_signals[] = {
	{
		{"Enable_Schedule3", "Enable_Schedule3", "Enable_Schedule3", "Enable_Schedule3"},
		{"HU_Schedule3", "HU_Schedule3", "HU_Schedule3", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal End_Time_Hr1_signals[] = {
	{
		{"End_Time_Hr1", "End_Time_Hr1", "End_Time_Hr1", "End_Time_Hr1"},
		{"HU_Schedule1", "HU_Schedule1", "HU_Schedule1", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal End_Time_Hr1_Sts_signals[] = {
	{
		{"End_Time_Hr1_Sts", "End_Time_Hr1_Sts", "End_Time_Hr1_Sts", "End_Time_Hr1_Sts"},
		{"HCP_Schedule1", "HCP_Schedule1", "HCP_Schedule1", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal End_Time_Hr2_signals[] = {
	{
		{"End_Time_Hr2", "End_Time_Hr2", "End_Time_Hr2", "End_Time_Hr2"},
		{"HU_Schedule2", "HU_Schedule2", "HU_Schedule2", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal End_Time_Hr2_Sts_signals[] = {
	{
		{"End_Time_Hr2_Sts", "End_Time_Hr2_Sts", "End_Time_Hr2_Sts", "End_Time_Hr2_Sts"},
		{"HCP_Schedule2", "HCP_Schedule2", "HCP_Schedule2", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal End_Time_Hr3_signals[] = {
	{
		{"End_Time_Hr3", "End_Time_Hr3", "End_Time_Hr3", "End_Time_Hr3"},
		{"HU_Schedule3", "HU_Schedule3", "HU_Schedule3", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal End_Time_Hr3_Sts_signals[] = {
	{
		{"End_Time_Hr3_Sts", "End_Time_Hr3_Sts", "End_Time_Hr3_Sts", "End_Time_Hr3_Sts"},
		{"HCP_Schedule3", "HCP_Schedule3", "HCP_Schedule3", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal End_Time_Min1_signals[] = {
	{
		{"End_Time_Min1", "End_Time_Min1", "End_Time_Min1", "End_Time_Min1"},
		{"HU_Schedule1", "HU_Schedule1", "HU_Schedule1", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal End_Time_Min1_Sts_signals[] = {
	{
		{"End_Time_Min1_Sts", "End_Time_Min1_Sts", "End_Time_Min1_Sts", "End_Time_Min1_Sts"},
		{"HCP_Schedule1", "HCP_Schedule1", "HCP_Schedule1", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal End_Time_Min2_signals[] = {
	{
		{"End_Time_Min2", "End_Time_Min2", "End_Time_Min2", "End_Time_Min2"},
		{"HU_Schedule2", "HU_Schedule2", "HU_Schedule2", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal End_Time_Min2_Sts_signals[] = {
	{
		{"End_Time_Min2_Sts", "End_Time_Min2_Sts", "End_Time_Min2_Sts", "End_Time_Min2_Sts"},
		{"HCP_Schedule2", "HCP_Schedule2", "HCP_Schedule2", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal End_Time_Min3_signals[] = {
	{
		{"End_Time_Min3", "End_Time_Min3", "End_Time_Min3", "End_Time_Min3"},
		{"HU_Schedule3", "HU_Schedule3", "HU_Schedule3", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal End_Time_Min3_Sts_signals[] = {
	{
		{"End_Time_Min3_Sts", "End_Time_Min3_Sts", "End_Time_Min3_Sts", "End_Time_Min3_Sts"},
		{"HCP_Schedule3", "HCP_Schedule3", "HCP_Schedule3", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal EngCoolTemp_signals[] = {
	{
		{"EngCoolTemp", "EngCoolTemp", "EngineWaterTemp", "EngineWaterTemp"},
		{"GW_C_I2", "GW_C_I2", "STATUS_CCAN3", "ENGINE_FD_6"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal EngDrvMdStat_signals[] = {
	{
		{"EngDrvMdStat", nullptr, nullptr, nullptr},
		{"GW_LIN_C_I2", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal EngLoad_OBD_signals[] = {
	{
		{"EngLoad_OBD", "EngLoad_OBD", "LoadOBD", "LoadOBD"},
		{"ECM_SKIM_OBD", "ECM_SKIM_OBD", "OBD_CONTENT_FRAME", "OBD_CONTENT_FRAME"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal EngOilIndLmp_On_Rq_signals[] = {
	{
		{"EngOilIndLmp_On_Rq", "EngOilIndLmp_On_Rq", "OilPressureSts", "OilPressureSts"},
		{"ECM_INDICATORS", "ECM_INDICATORS", "STATUS_ECM", "ENGINE_FD_7"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal EngPwrUsageDisp_signals[] = {
	{
		{"EngPwrUsageDisp", "EngPwrUsageDisp", "EngPwrUsageDisp", "EnginePowerUse_Display"},
		{"HCP_DISP", "HCP_DISP", "HCP_DISP", "HYBRID_DISPLAY"},
		{"C", "BH", "C1", "FD8"}
	},
	{
		{nullptr, nullptr, "EngPwrUsageDisp", nullptr},
		{nullptr, nullptr, "HCP_DISP", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal EngRun_Stat_signals[] = {
	{
		{"EngRun_Stat", "EngRun_Stat", "EngineSts", "EngineSts_W"},
		{"GW_C_I_10", "GW_C_I_10", "STATUS_CCAN3", "ENGINE_FD_2"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal EngTrq_Rq_ESC_signals[] = {
	{
		{"EngTrq_Rq_ESC", "EngTrq_Rq_ESC", "EngineFrictionTorque", "EngineFrictionTorque_W"},
		{"ESP_A2", "ESP_A2", "ENGINE4", "ENGINE_FD_2"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal Eng_DrvMdRq_signals[] = {
	{
		{"Eng_DrvMdRq", nullptr, nullptr, nullptr},
		{"Radio_A1", nullptr, nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal EngineAspiration_signals[] = {
	{
		{"ENG_ASP", "ENG_ASP", "Engine_Type", "Engine_Type"},
		{"ENG_CFG", "ENG_CFG", "Proxy", "Proxy"},
		{"C", "C", "Proxy", "Proxy"}
	}
};
static StructCanSignal EngineOilLevel_signals[] = {
	{
		{nullptr, nullptr, "EngineOilLevel", "EngineOilLevel"},
		{nullptr, nullptr, "STATUS_CCAN7", "ENGINE_FD_3"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal EngineOilMin_signals[] = {
	{
		{nullptr, nullptr, "EngineOilMin", "EngineOilMin"},
		{nullptr, nullptr, "STATUS_CCAN5", "ENGINE_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal EngineOilOverTemp_signals[] = {
	{
		{"OIL_TEMP_IND_RQ", "OIL_TEMP_IND_RQ", "OIL_TEMP_IND_RQ", "OIL_TEMP_IND_RQ"},
		{"ECM_INDICATORS", "ECM_INDICATORS", "ENGINE10", "ENGINE_FD_3"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal EngineOilOverfill_signals[] = {
	{
		{nullptr, nullptr, "EngineOilOverfill", "EngineOilOverfill"},
		{nullptr, nullptr, "STATUS_CCAN1", "ENGINE_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal EngineOilTemp_signals[] = {
	{
		{"EngOilTemp", "EngOilTemp", "EngineOilTemperature", "EngineOilTemperature"},
		{"ECM_INDICATORS", "ECM_INDICATORS", "ENGINE11", "ENGINE_FD_3"},
		{"C", "C", "C1", "FD8"}
	},
	{
		{"EngOilTemp", "EngOilTemp", nullptr, nullptr},
		{"GW_C_I5", "GW_C_I5", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal EngineOilTemp_MP_signals[] = {
	{
		{nullptr, nullptr, "EngineOilTemp", nullptr},
		{nullptr, nullptr, "ENGINE7", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal EnginePowerUse_Display_signals[] = {
	{
		{nullptr, nullptr, nullptr, "EnginePowerUse_Display"},
		{nullptr, nullptr, nullptr, "HYBRID_POWERTRAIN5"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal EngineRPM_signals[] = {
	{
		{"EngRPM", "EngRPM", "EngineSpeed", "EngineSpeed"},
		{"GW_C1", "GW_C1", "STATUS_CCAN5", "STATUS_CCAN5"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal EngineSpeedFailSts_W_signals[] = {
	{
		{nullptr, nullptr, nullptr, "EngineSpeedFailSts_W"},
		{nullptr, nullptr, nullptr, "ENGINE_FD_2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal EngineSpeed_W_signals[] = {
	{
		{nullptr, nullptr, nullptr, "EngineSpeed_W"},
		{nullptr, nullptr, nullptr, "ENGINE_FD_2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal EngineTorqueDriverReq_signals[] = {
	{
		{nullptr, nullptr, "EngineTorqueDriverReq", nullptr},
		{nullptr, nullptr, "ENGINE3", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal EngineWaterTempFailSts_signals[] = {
	{
		{nullptr, nullptr, "EngineWaterTempFailSts", nullptr},
		{nullptr, nullptr, "ENGINE6", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal EngineWaterTempWarningLightSts_signals[] = {
	{
		{nullptr, nullptr, "EngineWaterTempWarningLightSts", nullptr},
		{nullptr, nullptr, "STATUS_ECM", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal Engine_MIL_Stat_signals[] = {
	{
		{"ENGINE_MIL_STAT", "ENGINE_MIL_STAT", "ENGINE_MIL_STAT", "ENGINE_MIL_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "ENGINE_MIL_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal Engine_Temp_Stat_signals[] = {
	{
		{"ENGINE_TEMP_STAT", "ENGINE_TEMP_STAT", "ENGINE_TEMP_STAT", "ENGINE_TEMP_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "ENGINE_TEMP_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal Engine_Torque_MAX_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Engine_Torque_Parameter_MAX"},
		{nullptr, nullptr, nullptr, "Proxy"},
		{nullptr, nullptr, nullptr, "Proxy"}
	}
};
static StructCanSignal EnhancedSoundSts_signals[] = {
	{
		{nullptr, nullptr, nullptr, "EnhancedSoundSts"},
		{nullptr, nullptr, nullptr, "IPC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal EnhancedSound_Req_signals[] = {
	{
		{nullptr, nullptr, nullptr, "EnhancedSound_Req"},
		{nullptr, nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal ErrSys_1_signals[] = {
	{
		{"ErrSys_1", "ErrSys_1_TMI", nullptr, nullptr},
		{"CBC_I6", "CBC_I7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal ErrSys_2_signals[] = {
	{
		{"ErrSys_2", "ErrSys_2_TMI", nullptr, nullptr},
		{"CBC_I6", "CBC_I7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal ErrSys_3_signals[] = {
	{
		{"ErrSys_3", "ErrSys_3_TMI", nullptr, nullptr},
		{"CBC_I6", "CBC_I7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal ErrSys_4_signals[] = {
	{
		{"ErrSys_4", "ErrSys_4_TMI", nullptr, nullptr},
		{"CBC_I6", "CBC_I7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal ErrSys_5_signals[] = {
	{
		{"ErrSys_5", "ErrSys_5_TMI", nullptr, nullptr},
		{"CBC_I6", "CBC_I7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal ErrSys_7_signals[] = {
	{
		{"ErrSys_7", nullptr, nullptr, nullptr},
		{"CBC_I6", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal EstTimeofChrg_DC_Fast_100_signals[] = {
	{
		{nullptr, nullptr, "EstTimeofChrg_DC_Fast_100", nullptr},
		{nullptr, nullptr, "HCP_DISP2", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal EstTimeofChrg_DC_Fast_80_signals[] = {
	{
		{nullptr, nullptr, "EstTimeofChrg_DC_Fast_80", nullptr},
		{nullptr, nullptr, "HCP_DISP2", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal EstTimeofChrg_Lv1_signals[] = {
	{
		{"EstTimeofChrg_Lv1", "EstTimeofChrg_Lv1", "EstTimeofChrg_Lv1", "Lv1_EstChargeTime"},
		{"GW_C_I_14", "HCP_1000", "HCP_1000", "HYBRID_DISPLAY"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal EstTimeofChrg_Lv2_signals[] = {
	{
		{"EstTimeofChrg_Lv2", "EstTimeofChrg_Lv2", "EstTimeofChrg_Lv2", "Lv2_EstChargeTime"},
		{"GW_C_I_14", "HCP_1000", "HCP_1000", "HYBRID_DISPLAY"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Est_HVBatSOC_HCP_signals[] = {
	{
		{nullptr, nullptr, "Est_HVBatSOC_HCP", nullptr},
		{nullptr, nullptr, "HCP_DISP2", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal Est_HVBatSOC_VDCM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Est_HVBatSOC_VDCM"},
		{nullptr, nullptr, nullptr, "VDCM_HMI"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Est_Range_signals[] = {
	{
		{"Est_Range", "Est_Range", "Est_Range", "Est_Range_Disp"},
		{"HCP_1", "HCP_1", "HCP_1", "IPC_FD_5"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal Est_Range_ChrgStopTime_signals[] = {
	{
		{nullptr, nullptr, "Est_Range_ChrgStopTime", "Est_Range_ChrgStopTime"},
		{nullptr, nullptr, "HCP_DISP2", "VDCM_HMI"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal Est_Range_Long_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Est_Range_Disp_Long"},
		{nullptr, nullptr, nullptr, "IPC_FD_5"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal ExhaustTemperature_signals[] = {
	{
		{nullptr, nullptr, "ExhaustTemperature", "ExhaustTemperature"},
		{nullptr, nullptr, "STATUS_ECM", "ENGINE_FD_7"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal ExteriorRearReleaseSwitchSts_signals[] = {
	{
		{"ExteriorRearReleaseSwitchSts", nullptr, "TrunkHandleReleaseSts", "ExteriorRearReleaseSwitchSts"},
		{"CBC_I2", nullptr, "RFHUB3", "BCM_FD_10"},
		{"BH", nullptr, "BH", "FD8"}
	}
};
static StructCanSignal ExternalLightSensorLevel_signals[] = {
	{
		{nullptr, "DAY_LGT_Act", "ExternalLightSensorLevel", nullptr},
		{nullptr, "CBC_PT4", "IPC_VEHICLE_SETUP", nullptr},
		{nullptr, "C", "BH", nullptr}
	}
};
static StructCanSignal FANRequestNCA_signals[] = {
	{
		{nullptr, nullptr, "FANRequestNCA", nullptr},
		{nullptr, nullptr, "TRANSM_MOT2", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal FCW_System_Stat_signals[] = {
	{
		{"FCW_SYSTEM_STAT", "FCW_SYSTEM_STAT", "FCW_SYSTEM_STAT", "FCW_SYSTEM_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "BH", "BH", "FD8"}
	},
	{
		{nullptr, "FCW_SYSTEM_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal FL_HS_RQ_TGW_signals[] = {
	{
		{"FL_HS_RQ_TGW", "FL_HS_RQ_TGW", "FL_HS_Cmd_Tlm", nullptr},
		{"TGW_A1", "TGW_A1", "CENTERSTACK1", nullptr},
		{"BH", "BH", "BH", nullptr}
	},
	{
		{nullptr, nullptr, "FL_HS_Cmd_Tlm", nullptr},
		{nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal FL_VS_RQ_TGW_signals[] = {
	{
		{"FL_VS_RQ_TGW", "FL_VS_RQ_TGW", "FL_VS_Cmd_Tlm", nullptr},
		{"TGW_A1", "TGW_A1", "TELEMATIC_VEHICLE_SETUP2", nullptr},
		{"BH", "BH", "BH", nullptr}
	}
};
static StructCanSignal FPDM_Present_signals[] = {
	{
		{nullptr, nullptr, nullptr, "CAN node 91 (FPDM)"},
		{nullptr, nullptr, nullptr, "Proxy"},
		{nullptr, nullptr, nullptr, "Proxy"}
	}
};
static StructCanSignal FR_HS_RQ_TGW_signals[] = {
	{
		{"FR_HS_RQ_TGW", "FR_HS_RQ_TGW", "FR_HS_Cmd_Tlm", nullptr},
		{"TGW_A1", "TGW_A1", "CENTERSTACK1", nullptr},
		{"BH", "BH", "BH", nullptr}
	},
	{
		{nullptr, nullptr, "FR_HS_Cmd_Tlm", nullptr},
		{nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal FR_VS_RQ_TGW_signals[] = {
	{
		{"FR_VS_RQ_TGW", "FR_VS_RQ_TGW", "FR_VS_Cmd_Tlm", nullptr},
		{"TGW_A1", "TGW_A1", "TELEMATIC_VEHICLE_SETUP2", nullptr},
		{"BH", "BH", "BH", nullptr}
	}
};
static StructCanSignal FRfShVlvSts_signals[] = {
	{
		{"FRfShVlvSts", nullptr, "FRfShVlvSts", "FRfShVlvSts"},
		{"GW_LIN_C_I4", nullptr, "STATUS_HCP", "STATUS_HCP"},
		{"BH", nullptr, "BH", "BH2"}
	}
};
static StructCanSignal FT_DRV_ATC_TEMP_signals[] = {
	{
		{"FT_DRV_ATC_TEMP", "FT_DRV_ATC_TEMP", "HVACDRVTemp", "HVACDRVTemp"},
		{"FT_HVAC_ICS_STAT", "FT_HVAC_ICS_STAT", "STATUS_CLIMATE3", "STATUS_CLIMATE3"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal FT_DRV_ATC_TEMP_MAS_signals[] = {
	{
		{nullptr, "FT_DRV_ATC_TEMP", nullptr, nullptr},
		{nullptr, "FT_HVAC_ICS_STAT", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal FT_FOG_STAT_signals[] = {
	{
		{nullptr, nullptr, "FT_FOG_STAT", "FT_FOG_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal FT_HVAC_BLW_FN_SP_signals[] = {
	{
		{"FT_HVAC_BLW_FN_SP", "FT_HVAC_BLW_FN_SP", "HVACBlower_Sts", "HVACBlower_Sts"},
		{"FT_HVAC_ICS_STAT", "FT_HVAC_ICS_STAT", "STATUS_CLIMATE2", "STATUS_CLIMATE2"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal FT_HVAC_CTRL_STAT_signals[] = {
	{
		{"FT_HVAC_CTRL_STAT", "FT_HVAC_CTRL_STAT", "HVACControl_Sts", "HVACControl_Sts"},
		{"FT_HVAC_ICS_STAT", "FT_HVAC_ICS_STAT", "STATUS_CLIMATE2", "STATUS_CLIMATE2"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal FT_HVAC_MD_STAT_signals[] = {
	{
		{"FT_HVAC_MD_STAT", "FT_HVAC_MD_STAT", "HVACMode_Sts", "HVACMode_Sts"},
		{"FT_HVAC_ICS_STAT", "FT_HVAC_ICS_STAT", "STATUS_CLIMATE2", "STATUS_CLIMATE2"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal FT_PSG_ATC_TEMP_signals[] = {
	{
		{"FT_PSG_ATC_TEMP", "FT_PSG_ATC_TEMP", "HVACPSNTemp", "HVACPSNTemp"},
		{"FT_HVAC_ICS_STAT", "FT_HVAC_ICS_STAT", "STATUS_CLIMATE3", "STATUS_CLIMATE3"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal FT_PSG_ATC_TEMP_MAS_signals[] = {
	{
		{nullptr, "FT_PSG_ATC_TEMP", nullptr, nullptr},
		{nullptr, "FT_HVAC_ICS_STAT", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal FT_PSG_MTC_TEMP_signals[] = {
	{
		{"FT_PSG_MTC_TEMP", nullptr, "HVACPSNTemp", "HVACPSNTemp"},
		{"FT_HVAC_ICS_STAT", nullptr, "STATUS_CLIMATE3", "STATUS_CLIMATE3"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal FUEL_CUT_OFF_STAT_signals[] = {
	{
		{nullptr, nullptr, "FUEL_CUT_OFF_STAT", "FUEL_CUT_OFF_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal F_DiscTemp_signals[] = {
	{
		{nullptr, nullptr, nullptr, "F_DiscTemp"},
		{nullptr, nullptr, nullptr, "BRAKE_FD_7"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Forward_Facing_Camera_signals[] = {
	{
		{nullptr, nullptr, "Forward_Facing_Camera", "Forward_Facing_Camera"},
		{nullptr, nullptr, "Proxy", "Proxy"},
		{nullptr, nullptr, "Proxy", "Proxy"}
	}
};
static StructCanSignal Four_WD_Service_Stat_signals[] = {
	{
		{"FOUR_WD_SERVICE_STAT", "FOUR_WD_SERVICE_STAT", "FOUR_WD_SERVICE_STAT", "FOUR_WD_SERVICE_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "FOUR_WD_SERVICE_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal FrontAxleTrqEst_signals[] = {
	{
		{nullptr, nullptr, "FrontAxleTrqEst", nullptr},
		{nullptr, nullptr, "HYBRID1", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal FrontFogLightSts_signals[] = {
	{
		{"FT_FOG_RQ", "FT_FOG_RQ", "FrontFogLightSts", "FrontFogLightSts"},
		{"CBC_PT1", "CBC_PT1", "EXTERNAL_LIGHTS", "BCM_FD_9"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal FrontLeftLevel_signals[] = {
	{
		{nullptr, "FL_Lvl", nullptr, "FL_Lvl"},
		{nullptr, "GW_C_I_11", nullptr, "ASCM_FD_1"},
		{nullptr, "BH", nullptr, "FD8"}
	}
};
static StructCanSignal FrontRightLevel_signals[] = {
	{
		{nullptr, "FR_Lvl", nullptr, "FR_Lvl"},
		{nullptr, "GW_C_I_11", nullptr, "ASCM_FD_1"},
		{nullptr, "BH", nullptr, "FD8"}
	}
};
static StructCanSignal FrontWindowsEnable_signals[] = {
	{
		{nullptr, nullptr, "FrontWindowsEnable", "FrontWindowsEnable"},
		{nullptr, nullptr, "PTCM_1", "PTCM_1"},
		{nullptr, nullptr, "BH", "BH2"}
	}
};
static StructCanSignal Front_Int_SD_LT_Sw_signals[] = {
	{
		{"Front_Int_SD_LT_Sw", nullptr, nullptr, nullptr},
		{"GW_LIN_C_I3", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal Front_Int_SD_RT_Sw_signals[] = {
	{
		{"Front_Int_SD_RT_Sw", nullptr, nullptr, nullptr},
		{"GW_LIN_C_I3", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal FtAxlePrcntgAWD_signals[] = {
	{
		{nullptr, "FtAxlePrcntgAWD", nullptr, "FtAxlePrcntgAWD"},
		{nullptr, "ECM_B7", nullptr, "VDCM_PWT"},
		{nullptr, "C", nullptr, "FD8"}
	}
};
static StructCanSignal Ft_RrAxleLkIndRq_signals[] = {
	{
		{"Ft_RrAxleLockerIndRq", nullptr, nullptr, nullptr},
		{"FDCM_1", nullptr, nullptr, nullptr},
		{"C", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal Ft_RrCouplingTrq_Actual_signals[] = {
	{
		{nullptr, nullptr, "Ft_RrCouplingTrq_Actual", "Ft_RrCouplingTrq_Actual"},
		{nullptr, nullptr, "DRIVETRAIN1", "DRIVETRAIN_FD_1"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal Ft_RrCouplingTrq_Desired_signals[] = {
	{
		{nullptr, nullptr, "Ft_RrCouplingTrq_Desired", "Ft_RrCouplingTrq_Desired"},
		{nullptr, nullptr, "DRIVETRAIN1", "DRIVETRAIN_FD_1"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal Ft_RrCouplingTrq_percentage_signals[] = {
	{
		{nullptr, nullptr, "Ft_RrCouplingTrq_percentage", nullptr},
		{nullptr, nullptr, "DRIVETRAIN2", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal Ft_Rr_SyncReq_signals[] = {
	{
		{nullptr, nullptr, "Ft_Rr_SyncReq", nullptr},
		{nullptr, nullptr, "DRIVETRAIN1", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal FuelCons_signals[] = {
	{
		{"FuelCons", "FuelCons", "FuelConsumption_GAG", "FuelConsumption_GAG"},
		{"ECM_INDICATORS", "ECM_INDICATORS", "STATUS_CCAN4", "ENGINE_FD_6"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal FuelLevel_signals[] = {
	{
		{nullptr, nullptr, "FuelLevel", "FuelLevel"},
		{nullptr, nullptr, "STATUS_BH_BCM1", "BCM_FD_9"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal FuelLvlLow_signals[] = {
	{
		{"FuelLvlLow", "FuelLvlLow", "LowFuelWarningSts", "LowFuelWarningSts"},
		{"IC_A1", "IC_A1", "STATUS_BH_BCM1", "BCM_FD_9"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal FuelType_signals[] = {
	{
		{"FUEL_TYPE", "FUEL_TYPE", "Fuel_Type", "Fuel_Type"},
		{"GW_C_I2", "ENG_CFG", "Proxy", "Proxy"},
		{"BH", "C", "Proxy", "Proxy"}
	},
	{
		{nullptr, "FUEL_TYPE", nullptr, nullptr},
		{nullptr, "GW_C_I2", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal Fuel_Cap_Stat_signals[] = {
	{
		{"FUEL_CAP_STAT", "FUEL_CAP_STAT", "FUEL_CAP_STAT", "FUEL_CAP_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "FUEL_CAP_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal FunctionLamp_signals[] = {
	{
		{"FunctionLamp", "FunctionLamp", nullptr, nullptr},
		{"EPB_1", "EPB_1", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal GF_Charge_signals[] = {
	{
		{"GF_Charge", "GF_Charge", nullptr, "GF_Charge"},
		{"PCM_EDR2", "PCM_EDR2", nullptr, "ENGINE_FD_8"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal GPS_Date_Day_signals[] = {
	{
		{"GPS_Date_Day", nullptr, "GPS_Date_Day", "GPS_Date_Day"},
		{"GPS_POS3", nullptr, "GPS_POS3", "TELEMATIC_FD_1"},
		{"BH", nullptr, "C5", "FD8"}
	}
};
static StructCanSignal GPS_Date_Month_signals[] = {
	{
		{"GPS_Date_Month", nullptr, "GPS_Date_Month", "GPS_Date_Month"},
		{"GPS_POS3", nullptr, "GPS_POS3", "TELEMATIC_FD_1"},
		{"BH", nullptr, "C5", "FD8"}
	}
};
static StructCanSignal GPS_Date_Year_signals[] = {
	{
		{"GPS_Date_Year", nullptr, "GPS_Date_Year", "GPS_Date_Year"},
		{"GPS_POS3", nullptr, "GPS_POS3", "TELEMATIC_FD_1"},
		{"BH", nullptr, "C5", "FD8"}
	}
};
static StructCanSignal GPS_Lat_signals[] = {
	{
		{"GPS_Lat", "GPS_Lat", "GPS_Lat", "GPS_Lat"},
		{"GPS_POS1", "GPS_POS1", "GPS_POS1", "TELEMATIC_FD_9"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal GPS_Long_signals[] = {
	{
		{"GPS_Long", "GPS_Long", "GPS_Long", "GPS_Long"},
		{"GPS_POS1", "GPS_POS1", "GPS_POS1", "TELEMATIC_FD_9"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal GPS_UTC_Hour_signals[] = {
	{
		{"GPS_UTC_Hour", nullptr, "GPS_UTC_Hour", "GPS_UTC_Hour"},
		{"GPS_POS3", nullptr, "GPS_POS3", "TELEMATIC_FD_1"},
		{"BH", nullptr, "C5", "FD8"}
	}
};
static StructCanSignal GPS_UTC_Minute_signals[] = {
	{
		{"GPS_UTC_Minute", nullptr, "GPS_UTC_Minute", "GPS_UTC_Minute"},
		{"GPS_POS3", nullptr, "GPS_POS3", "TELEMATIC_FD_1"},
		{"BH", nullptr, "C5", "FD8"}
	}
};
static StructCanSignal GPS_UTC_Second_signals[] = {
	{
		{"GPS_UTC_Second", nullptr, "GPS_UTC_Second", "GPS_UTC_Second"},
		{"GPS_POS3", nullptr, "GPS_POS3", "TELEMATIC_FD_1"},
		{"BH", nullptr, "C5", "FD8"}
	}
};
static StructCanSignal GasPedalPositionFailSts_VDCM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "GasPedalPositionFailSts_VDCM"},
		{nullptr, nullptr, nullptr, "VDCM_PWT2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal GasPedalPositionFailSts_W_signals[] = {
	{
		{nullptr, nullptr, nullptr, "GasPedalPositionFailSts_W"},
		{nullptr, nullptr, nullptr, "ENGINE_FD_2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal GasPedalPosition_VDCM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "GasPedalPosition_VDCM"},
		{nullptr, nullptr, nullptr, "VDCM_PWT2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Gas_Range_signals[] = {
	{
		{"Gas_Range", "Gas_Range", "AutonomyDistance", "Gas_Range"},
		{"GW_LIN_C_I5", "IC_A5", "TRIP_A_B", "IPC_FD_13"},
		{"BH", "C", "BH", "FD8"}
	}
};
static StructCanSignal Gate_Req_PE_signals[] = {
	{
		{"Gate_Req_PE", "Gate_Req_PE", "Gate_Req_PE", "Gate_Req_PE"},
		{"PLG_A1", "PLG_A1", "POWER_LIFT", "BCM_FD_11"},
		{"BH", "BH", "BH", "FD8"}
	},
	{
		{nullptr, "Gate_Req_PE", nullptr, nullptr},
		{nullptr, "CBC_PT8", nullptr, nullptr},
		{nullptr, "C2", nullptr, nullptr}
	}
};
static StructCanSignal GbxOilTempFront_signals[] = {
	{
		{nullptr, nullptr, nullptr, "GbxOilTempFront"},
		{nullptr, nullptr, nullptr, "VDCM_HMI"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal GbxOilTempRear_signals[] = {
	{
		{nullptr, nullptr, nullptr, "GbxOilTempRear"},
		{nullptr, nullptr, nullptr, "VDCM_HMI"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal GearEngagedForDisplay_signals[] = {
	{
		{nullptr, nullptr, nullptr, "GearEngagedForDisplay"},
		{nullptr, nullptr, nullptr, "TRANSM_FD_2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal GearEngagedForDisplay_VDCM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "GearEngagedForDisplay_VDCM"},
		{nullptr, nullptr, nullptr, "VDCM_PWT2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal GearEngaged_VDCM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "GearEngaged_VDCM"},
		{nullptr, nullptr, nullptr, "VDCM_PWT2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Gear_Box_Type_signals[] = {
	{
		{nullptr, nullptr, "Gear_Box_Type", "Gear_Box_Type"},
		{nullptr, nullptr, "Proxy", "Proxy"},
		{nullptr, nullptr, "Proxy", "Proxy"}
	}
};
static StructCanSignal GlobDrvMdRq_signals[] = {
	{
		{"GlobDrvMdRq", "GlobDrvMdRq", nullptr, nullptr},
		{"Radio_A2", "Radio_A2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal GlobDrvMdSts_signals[] = {
	{
		{"GlobDrvMdSts", "TerrainModeDesiredStat_ECM_CBC", nullptr, nullptr},
		{"CBC_I2", "StW_Actn_Rq", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal Gr_Target_signals[] = {
	{
		{"Gr_Target", "Gr_Target", "TargetGear", "TargetGear"},
		{"GW_C_I7", "GW_C_I7", "TRANSM2", "TRANSM_FD_1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal HDCAutoDisabled_signals[] = {
	{
		{nullptr, nullptr, "HDCAutoDisabled", nullptr},
		{nullptr, nullptr, "BRAKE9", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal HDCAutoDisabledBrakes_signals[] = {
	{
		{nullptr, nullptr, "HDCAutoDisabledBrakes", nullptr},
		{nullptr, nullptr, "BRAKE9", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal HDCDisabled_signals[] = {
	{
		{nullptr, nullptr, "HDCDisabled", nullptr},
		{nullptr, nullptr, "BRAKE9", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal HDCEnabled_signals[] = {
	{
		{nullptr, nullptr, "HDCEnabled", nullptr},
		{nullptr, nullptr, "BRAKE9", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal HDCIntervention_signals[] = {
	{
		{nullptr, nullptr, "HDCIntervention", nullptr},
		{nullptr, nullptr, "BRAKE9", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal HDCSpeed_signals[] = {
	{
		{"HILL_DES_RQ", "HILL_DES_RQ", nullptr, nullptr},
		{"GW_I_C1", "GW_I_C1", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal HDCUnavailable4WDlow_signals[] = {
	{
		{nullptr, nullptr, "HDCUnavailable4WDlow", nullptr},
		{nullptr, nullptr, "BRAKE9", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal HDCUserFdBck_signals[] = {
	{
		{nullptr, nullptr, "HDCUserFdBck", "HDCUserFdBck"},
		{nullptr, nullptr, "BRAKE9", "BRAKE_FD_5"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal HDLT_LVL_STAT_signals[] = {
	{
		{nullptr, nullptr, "HDLT_LVL_STAT", "HDLT_LVL_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal HEV_EVT_MD_signals[] = {
	{
		{"HEV_EVT_MD", "HEV_EVT_MD", "HEV_EVT_MD", "Hybrid_EVT_ModeSts"},
		{"HCP_1", "HCP_1", "HCP_1", "HYBRID_POWERTRAIN5"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal HEV_LMP_RQ_signals[] = {
	{
		{"HEV_LMP_RQ", nullptr, "HEV_LMP_RQ", nullptr},
		{"HCP_1", nullptr, "HCP_1", nullptr},
		{"C", nullptr, "C1", nullptr}
	}
};
static StructCanSignal HIBEAM_ON_signals[] = {
	{
		{"HIBEAM_ON", "HIBEAM_ON", "HighBeamSts", "HighBeamSts"},
		{"CBC_PT1", "CBC_PT1", "EXTERNAL_LIGHTS", "BCM_FD_9"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal HILL_DES_STAT_signals[] = {
	{
		{"HILL_DES_STAT", "HILL_DES_STAT", "HILL_DESCENT_STAT", "HILL_DES_STAT"},
		{"GW_C_I2", "ESP_B1", "IPC_LMPS2", "BRAKE_FD_1"},
		{"C", "C", "BH", "FD8"}
	},
	{
		{nullptr, "HILL_DES_STAT", nullptr, nullptr},
		{nullptr, "GW_C_I2", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal HILL_DES_STAT_DT_signals[] = {
	{
		{"HILL_DES_STAT", "HILL_DES_STAT", "HILL_DESCENT_STAT", "HILL_DES_STAT"},
		{"GW_C_I2", "ESP_B1", "IPC_LMPS2", "BRAKE_FD_1"},
		{"C2", "C2", "BH", "FD8"}
	}
};
static StructCanSignal HI_BEAM_STAT_signals[] = {
	{
		{nullptr, nullptr, "HI_BEAM_STAT", "HI_BEAM_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal HOOD_AJAR_STATUS_signals[] = {
	{
		{"HdAjar", "HdAjar", "BonnetSts", "BonnetSts"},
		{"CBC_PT4", "CBC_PT4", "STATUS_BH_BCM1", "STATUS_BH_BCM1"},
		{"C", "C", "BH", "BH2"}
	}
};
static StructCanSignal HP_DrvMd_CfgSts_signals[] = {
	{
		{"HP_DrvMd_CfgSts", nullptr, nullptr, nullptr},
		{"CBC_I6", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal HP_EngPwrMd_BLACK_signals[] = {
	{
		{"HP_EngPwrMd_BLACK", nullptr, nullptr, nullptr},
		{"ECM_B10", nullptr, nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal HP_MODE_SEL_signals[] = {
	{
		{"HP_MODE_SEL", nullptr, nullptr, nullptr},
		{"Radio_A1", nullptr, nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal HP_MODE_STS_signals[] = {
	{
		{"HP_MODE_STS", nullptr, nullptr, nullptr},
		{"GW_LIN_C_I2", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal HSW_RQ_TGW_signals[] = {
	{
		{"HSW_RQ_TGW", "HSW_RQ_TGW", "HSW_Cmd_Tlm", nullptr},
		{"TGW_A1", "TGW_A1", "CENTERSTACK1", nullptr},
		{"BH", "BH", "BH", nullptr}
	},
	{
		{nullptr, nullptr, "HSW_Cmd_Tlm", nullptr},
		{nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal HTAuxPmpMontrngRPM_signals[] = {
	{
		{"HTAuxPmpMontrngRPM", nullptr, "HTAuxPmpMontrngRPM", "HTAuxPmpMontrngRPM"},
		{"HCP_2", nullptr, "HCP_2", "HYBRID_HVAC"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal HTAuxPmpRPMAct_signals[] = {
	{
		{"HTAuxPmpRPMAct", nullptr, "HTAuxPmpRPMAct", "HTAuxPmpRPMAct"},
		{"GW_LIN_C_I4", nullptr, "STATUS_HCP", "STATUS_HCP"},
		{"BH", nullptr, "BH", "BH2"}
	}
};
static StructCanSignal HTCabVlvPosn_signals[] = {
	{
		{"HTCabVlvPosn", nullptr, nullptr, nullptr},
		{"GW_LIN_C_I4", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal HTShtOffVlvReq_signals[] = {
	{
		{"HTShtOffVlvReq", nullptr, nullptr, "HTShtOffVlvReq"},
		{"GW_LIN_C_I4", nullptr, nullptr, "STATUS_HCP"},
		{"BH", nullptr, nullptr, "BH2"}
	}
};
static StructCanSignal HVACPwrUsageDisp_signals[] = {
	{
		{"HVACPwrUsageDisp", "HVACPwrUsageDisp", "HVACPwrUsageDisp", "HVACPowerUse_Display"},
		{"HCP_DISP", "HCP_DISP", "HCP_DISP", "HYBRID_DISPLAY"},
		{"C", "BH", "C1", "FD8"}
	}
};
static StructCanSignal HVAC_ECO_Mode_Sel_signals[] = {
	{
		{nullptr, nullptr, nullptr, "HVAC_ECO_Mode_Sel"},
		{nullptr, nullptr, nullptr, "IPC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal HVAC_ECO_Mode_Sel_Req_signals[] = {
	{
		{nullptr, nullptr, nullptr, "HVAC_ECO_Mode_Sel_Req"},
		{nullptr, nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal HVBatCellVltMax_signals[] = {
	{
		{"HVBatCellVltMax", nullptr, "HVBatCellVltMax", "HVBatCellVoltage_Max"},
		{"HybridRMS_CellVoltage25", nullptr, "HybridRMS_CellVoltage25", "HVBATTERY1"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal HVBatCellVltMin_signals[] = {
	{
		{"HVBatCellVltMin", nullptr, "HVBatCellVltMin", "HVBatCellVoltage_Min"},
		{"HybridRMS_CellVoltage25", nullptr, "HybridRMS_CellVoltage25", "HVBATTERY1"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal HVBatCntctrStat_signals[] = {
	{
		{"HVBatCntctrStat", "HVBatCntctrStat", "HVBatCntctrStat", nullptr},
		{"HCP_1000", "HCP_1000", "HCP_1000", nullptr},
		{"C", "C", "C1", nullptr}
	}
};
static StructCanSignal HVBatCrnt_signals[] = {
	{
		{"HVBatCrnt", nullptr, "HVBatCrnt", nullptr},
		{"HybridRMS_BatteryStatus", nullptr, "HybridRMS_BatteryStatus", nullptr},
		{"C", nullptr, "C1", nullptr}
	}
};
static StructCanSignal HVBatIsolStat_signals[] = {
	{
		{"HVBatIsolStat", nullptr, "HVBatIsolStat", "IsolationSts_HVBattery"},
		{"HybridRMS_BatteryStatus", nullptr, "HybridRMS_BatteryStatus", "HVBATTERY1"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal HVBatMod_NumMaxVlt_signals[] = {
	{
		{"HVBatMod_NumMaxVlt", nullptr, "HVBatMod_NumMaxVlt", "HVBatModuleVoltage_NumMax"},
		{"HybridRMS_CellVoltage25", nullptr, "HybridRMS_CellVoltage25", "HVBATTERY1"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal HVBatMod_NumMinVlt_signals[] = {
	{
		{"HVBatMod_NumMinVlt", nullptr, "HVBatMod_NumMinVlt", "HVBatModuleVoltage_NumMin"},
		{"HybridRMS_CellVoltage25", nullptr, "HybridRMS_CellVoltage25", "HVBATTERY1"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal HVBatPk_CellNumMaxVlt_signals[] = {
	{
		{"HVBatPk_CellNumMaxVlt", nullptr, "HVBatPk_CellNumMaxVlt", nullptr},
		{"HybridRMS_BatteryStatus", nullptr, "HybridRMS_BatteryStatus", nullptr},
		{"C", nullptr, "C1", nullptr}
	}
};
static StructCanSignal HVBatPk_CellNumMinVlt_signals[] = {
	{
		{"HVBatPk_CellNumMinVlt", nullptr, "HVBatPk_CellNumMinVlt", nullptr},
		{"HybridRMS_BatteryStatus", nullptr, "HybridRMS_BatteryStatus", nullptr},
		{"C", nullptr, "C1", nullptr}
	}
};
static StructCanSignal HVBatSOCV_HCP_signals[] = {
	{
		{"HVBatSOCV_HCP", "HVBatSOCV_HCP", "HVBatSOCV_HCP", nullptr},
		{"HCP_DISP", "HCP_DISP", "HCP_DISP", nullptr},
		{"C", "C", "C1", nullptr}
	},
	{
		{nullptr, nullptr, "HVBatSOCV_HCP", nullptr},
		{nullptr, nullptr, "STATUS_HCP2", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal HVBatSOC_HCP_signals[] = {
	{
		{"HVBatSOC_HCP", "HVBatSOC_HCP", "HVBatSOC_HCP", "HVBatterySOC_Display"},
		{"HCP_DISP", "HCP_DISP", "HCP_DISP", "HYBRID_DISPLAY"},
		{"C", "C", "C1", "FD8"}
	},
	{
		{nullptr, nullptr, "HVBatSOC_HCP", nullptr},
		{nullptr, nullptr, "STATUS_HCP2", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal HVBatSOH_signals[] = {
	{
		{nullptr, nullptr, "HVBatSOH", "BMS_HV_SOH"},
		{nullptr, nullptr, "BPCM_HV_SOC", "BATTERY_HV"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal HVBatVlt_signals[] = {
	{
		{"HVBatVlt", nullptr, "HVBatVlt", "HVBatteryVoltage"},
		{"HybridRMS_BatteryStatus", nullptr, "HybridRMS_BatteryStatus", "HVBATTERY1"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal HVBat_CoolantLvlLo_signals[] = {
	{
		{"HVBat_CoolantLvlLo", nullptr, "HVBat_CoolantLvlLo", nullptr},
		{"HCP_2", nullptr, "HCP_2", nullptr},
		{"C", nullptr, "C1", nullptr}
	}
};
static StructCanSignal HVBatteryTempForDisplay_signals[] = {
	{
		{nullptr, nullptr, nullptr, "HVBatteryTempForDisplay"},
		{nullptr, nullptr, nullptr, "VDCM_HMI"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal HVILWrn_signals[] = {
	{
		{"HVILWrn", nullptr, nullptr, "Warning_HVIL"},
		{"HybridRMS_Warnings", nullptr, nullptr, "HVBATTERY_RM_CHARGING1"},
		{"C", nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal HVY_EXH_STAT_signals[] = {
	{
		{nullptr, nullptr, "HVY_EXH_STAT", "HVY_EXH_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal HV_Battery_Capacity_signals[] = {
	{
		{nullptr, nullptr, "HV_Battery_Capacity", "HV_Battery_Capacity"},
		{nullptr, nullptr, "Proxy", "Proxy"},
		{nullptr, nullptr, "Proxy", "Proxy"}
	}
};
static StructCanSignal HV_Battery_Pack_signals[] = {
	{
		{nullptr, nullptr, nullptr, "HV_Battery_Pack"},
		{nullptr, nullptr, nullptr, "Proxy"},
		{nullptr, nullptr, nullptr, "Proxy"}
	}
};
static StructCanSignal HiBmLvr_Stat_signals[] = {
	{
		{"HiBmLvr_Stat", "HiBmLvr_Stat", "HiBmLvr_Stat", "HiBmLvr_Stat"},
		{"StW_Actn_Rq", "StW_Actn_Rq", "STEERING_COLUMN", "STEERING_COLUMN"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal HybridDriveModeSts_signals[] = {
	{
		{nullptr, "DriveMdStat", "DriveMdstat", "DriveModeSts_EPT"},
		{nullptr, "HCP_C1", "HCP_C1", "HYBRID_POWERTRAIN1"},
		{nullptr, "C", "C1", "FD8"}
	}
};
static StructCanSignal Hybrid_Dist_Kilometers_signals[] = {
	{
		{"Hybrid_Dist_Kilometers", "Hybrid_Dist_Kilometers", "Hybrid_Dist_Kilometers", "Hybrid_Dist_Kilometers"},
		{"IC_TripData_8", "IC_TripData_8", "TRIP_D", "IPC_FD_10"},
		{"C", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Hybrid_Dist_Miles_signals[] = {
	{
		{"Hybrid_Dist_Miles", "Hybrid_Dist_Miles", "Hybrid_Dist_Miles", "Hybrid_Dist_Miles"},
		{"IC_TripData_7", "IC_TripData_7", "TRIP_D", "IPC_FD_10"},
		{"C", "BH", "BH", "FD8"}
	}
};
static StructCanSignal IBS_I_BATT_signals[] = {
	{
		{"IBS_I_BATT", "IBS_I_BATT", "IBS_I_BATT", "IBS3_IBATT"},
		{"PN14_IBS_DATA", "PN14_IBS_DATA", "LIN_BCM_IGW2", "IBS3_DATA_1"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal IBS_SOC_signals[] = {
	{
		{"IBS_SOC", "IBS_SOC", "IBS_SOC", "IBS3_SOC"},
		{"PN14_STAT", "PN14_STAT", "LIN_BCM_IGW3", "IBS3_DATA_2"},
		{"C", "BH", "C1", "FD8"}
	}
};
static StructCanSignal IBS_T_BATT_signals[] = {
	{
		{"IBS_T_BATT", "IBS_T_BATT", "IBS_T_BATT", "IBS3_T_BATT"},
		{"PN14_IBS_DATA", "PN14_IBS_DATA", "LIN_BCM_IGW2", "IBS3_DATA_2"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal IBS_V_BATT_signals[] = {
	{
		{"IBS_V_BATT", "IBS_V_BATT", "IBS_V_BATT", "IBS3_VBATT"},
		{"PN14_IBS_DATA", "PN14_IBS_DATA", "LIN_BCM_IGW2", "IBS3_DATA_1"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal ICS_KNOB1_DIR_signals[] = {
	{
		{"ICS_KNOB1_DIR", "ICS_KNOB1_DIR", "Radio_Knob1_DIR", "Radio_Knob1_DIR"},
		{"ICS_KNOBS", "ICS_KNOBS", "CLIMATIC_PANEL", "CLIMATIC_PANEL"},
		{"BH", "BH", "BH", "BH2"}
	},
	{
		{nullptr, nullptr, "Radio_Knob1_DIR", nullptr},
		{nullptr, nullptr, "TELEMATIC_COMMAND", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal ICS_KNOB1_VAL_signals[] = {
	{
		{"ICS_KNOB1_VAL", "ICS_KNOB1_VAL", "Radio_Knob1_VAL", "Radio_Knob1_VAL"},
		{"ICS_KNOBS", "ICS_KNOBS", "CLIMATIC_PANEL", "CLIMATIC_PANEL"},
		{"BH", "BH", "BH", "BH2"}
	},
	{
		{nullptr, nullptr, "Radio_Knob1_VAL", nullptr},
		{nullptr, nullptr, "TELEMATIC_COMMAND", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal ICS_KNOB2_DIR_signals[] = {
	{
		{"ICS_KNOB2_DIR", "ICS_KNOB2_DIR", "Radio_Knob2_DIR", "Radio_Knob2_DIR"},
		{"ICS_KNOBS", "ICS_KNOBS", "CLIMATIC_PANEL", "CLIMATIC_PANEL"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal ICS_KNOB2_VAL_signals[] = {
	{
		{"ICS_KNOB2_VAL", "ICS_KNOB2_VAL", "Radio_Knob2_VAL", "Radio_Knob2_VAL"},
		{"ICS_KNOBS", "ICS_KNOBS", "CLIMATIC_PANEL", "CLIMATIC_PANEL"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal ICS_KNOB3_DIR_signals[] = {
	{
		{"ICS_KNOB3_DIR", "ICS_KNOB3_DIR", nullptr, nullptr},
		{"ICS_KNOBS", "ICS_KNOBS", nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal ICS_KNOB3_VAL_signals[] = {
	{
		{"ICS_KNOB3_VAL", "ICS_KNOB3_VAL", "Radio_Knob1_VAL", "Radio_Knob1_VAL"},
		{"ICS_KNOBS", "ICS_KNOBS", "CLIMATIC_PANEL", "CLIMATIC_PANEL"},
		{"BH", nullptr, "BH", "BH2"}
	},
	{
		{nullptr, nullptr, "Radio_Knob1_VAL", nullptr},
		{nullptr, nullptr, "TELEMATIC_COMMAND", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal ICS_R_L_BlowerDown_signals[] = {
	{
		{"ICS_R_L_BlowerDown", nullptr, nullptr, "Rear_Climate_9"},
		{"ICS_R1", nullptr, nullptr, "CENTERSTACK_R"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal ICS_R_L_BlowerUp_signals[] = {
	{
		{"ICS_R_L_BlowerUp", nullptr, nullptr, "Rear_Climate_8"},
		{"ICS_R1", nullptr, nullptr, "CENTERSTACK_R"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal ICS_R_L_TempDown_signals[] = {
	{
		{"ICS_R_L_TempDown", nullptr, nullptr, "Rear_Climate_5"},
		{"ICS_R1", nullptr, nullptr, "CENTERSTACK_R"},
		{"BH", nullptr, nullptr, "BH2"}
	}
};
static StructCanSignal ICS_R_L_TempUp_signals[] = {
	{
		{"ICS_R_L_TempUp", nullptr, nullptr, "Rear_Climate_4"},
		{"ICS_R1", nullptr, nullptr, "CENTERSTACK_R"},
		{"BH", nullptr, nullptr, "BH2"}
	}
};
static StructCanSignal ICS_btn_0_signals[] = {
	{
		{"ICS_btn_0", "ICS_btn_0", "Radio_btn4", "Radio_btn4"},
		{"ICS_MSG", "ICS_MSG", "CLIMATIC_PANEL", "CLIMATIC_PANEL"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal ICS_btn_1_signals[] = {
	{
		{"ICS_btn_1", "ICS_btn_1", "Radio_btn1", "Radio_btn1"},
		{"ICS_MSG", "ICS_MSG", "CLIMATIC_PANEL", "CLIMATIC_PANEL"},
		{"BH", "BH", "BH", "BH2"}
	},
	{
		{nullptr, nullptr, "Radio_btn1", nullptr},
		{nullptr, nullptr, "TELEMATIC_COMMAND", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal ICS_btn_12_signals[] = {
	{
		{"ICS_btn_12", "TerrainModeInterfaceButton_CBC", nullptr, nullptr},
		{"ICS_MSG", "CBC_PT7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	},
	{
		{"ICS_btn_12", "TerrainModeInterfaceButton_CBC", nullptr, nullptr},
		{"ICS_MSG", "CBC_PT7", nullptr, nullptr},
		{"BH", "C", nullptr, nullptr}
	}
};
static StructCanSignal ICS_btn_12_DT_signals[] = {
	{
		{"ICS_btn_12", "TerrainModeInterfaceButton_CBC", nullptr, nullptr},
		{"ICS_MSG", "CBC_PT7", nullptr, nullptr},
		{"BH", "C2", nullptr, nullptr}
	}
};
static StructCanSignal ICS_btn_13_signals[] = {
	{
		{"ICS_btn_13", nullptr, nullptr, nullptr},
		{"ICS_MSG", nullptr, nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal ICS_btn_16_signals[] = {
	{
		{"ICS_btn_16", "ICS_btn_16", nullptr, nullptr},
		{"ICS_MSG", "ICS_MSG", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal ICS_btn_17_signals[] = {
	{
		{"ICS_btn_17", nullptr, nullptr, nullptr},
		{"ICS_MSG", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal ICS_btn_18_signals[] = {
	{
		{"ICS_btn_18", "ICS_btn_18", "LKA_RequestSts", nullptr},
		{"ICS_MSG", "ICS_MSG", "BODY_CNTRL1", nullptr},
		{"BH", "BH", "C1", nullptr}
	}
};
static StructCanSignal ICS_btn_24_signals[] = {
	{
		{"ICS_btn_24", "ICS_btn_24", "Climate_btn0", nullptr},
		{"ICS_MSG", "ICS_MSG", "CLIMATIC_PANEL", nullptr},
		{"BH", "BH", "BH", nullptr}
	}
};
static StructCanSignal ICS_btn_26_signals[] = {
	{
		{"ICS_btn_26", "ICS_btn_26", "Climate_btn2", "Climate_btn_2"},
		{"ICS_MSG", "ICS_MSG", "CLIMATIC_PANEL", "CENTERSTACK2"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal ICS_btn_27_signals[] = {
	{
		{"ICS_btn_27", "ICS_btn_27", "Climate_btn3", "Climate_btn_3"},
		{"ICS_MSG", "ICS_MSG", "CLIMATIC_PANEL", "CENTERSTACK2"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal ICS_btn_28_signals[] = {
	{
		{"ICS_btn_28", "ICS_btn_28", "Climate_btn4", "Climate_btn_4"},
		{"ICS_MSG", "ICS_MSG", "CLIMATIC_PANEL", "CENTERSTACK2"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal ICS_btn_29_signals[] = {
	{
		{"ICS_btn_29", "ICS_btn_29", "Climate_btn5", "Climate_btn_5"},
		{"ICS_MSG", "ICS_MSG", "CLIMATIC_PANEL", "CENTERSTACK2"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal ICS_btn_30_signals[] = {
	{
		{"ICS_btn_30", "ICS_btn_30", "Climate_btn6", "Climate_btn_6"},
		{"ICS_MSG", "ICS_MSG", "CLIMATIC_PANEL", "CENTERSTACK2"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal ICS_btn_31_signals[] = {
	{
		{"ICS_btn_31", "ICS_btn_31", "Climate_btn7", "Climate_btn_7"},
		{"ICS_MSG", "ICS_MSG", "CLIMATIC_PANEL", "CENTERSTACK2"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal ICS_btn_32_signals[] = {
	{
		{"ICS_btn_32", "ICS_btn_32", "Climate_btn8", "Climate_btn_8"},
		{"ICS_MSG", "ICS_MSG", "CLIMATIC_PANEL", "CENTERSTACK2"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal ICS_btn_33_signals[] = {
	{
		{"ICS_btn_33", "ICS_btn_33", "Climate_btn9", "Climate_btn_9"},
		{"ICS_MSG", "ICS_MSG", "CLIMATIC_PANEL", "CENTERSTACK2"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal ICS_btn_40_signals[] = {
	{
		{"ICS_btn_40", nullptr, nullptr, nullptr},
		{"ICS_MSG", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal ICS_btn_5_signals[] = {
	{
		{"ICS_btn_5", "ICS_btn_5", "Radio_btn2", "Radio_btn2"},
		{"ICS_MSG", "ICS_MSG", "CLIMATIC_PANEL", "CLIMATIC_PANEL"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal ICS_btn_9_signals[] = {
	{
		{"ICS_btn_9", "ICS_btn_9", "Radio_btn3", "Radio_btn3"},
		{"ICS_MSG", "ICS_MSG", "CLIMATIC_PANEL", "CLIMATIC_PANEL"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal IGN_OFF_TIME_LNG_signals[] = {
	{
		{"IGN_OFF_TIME_LNG", "IGN_OFF_TIME_LNG", nullptr, "IGN_OFF_TIME_LNG"},
		{"CBC_I5", "CBC_I5", nullptr, "BODY_CNTRL3"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal IMPACT_A_signals[] = {
	{
		{nullptr, nullptr, "IMPACT_A", nullptr},
		{nullptr, nullptr, "IMPACT_INFO", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal IMPACT_B_signals[] = {
	{
		{"IMPACT_B", "IMPACT_B", "IMPACT_B", "IMPACT_B"},
		{"ORC_A2", "ORC_A2", "IMPACT_INFO", "IMPACT_INFO"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal IMPACT_C_signals[] = {
	{
		{"IMPACT_C", "IMPACT_C", "IMPACT_C", "IMPACT_C"},
		{"ORC_A2", "ORC_A2", "IMPACT_INFO", "IMPACT_INFO"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal IMPACT_D_signals[] = {
	{
		{nullptr, nullptr, "IMPACT_D", nullptr},
		{nullptr, nullptr, "IMPACT_INFO", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal IMPACT_E_signals[] = {
	{
		{nullptr, nullptr, "IMPACT_E", nullptr},
		{nullptr, nullptr, "IMPACT_INFO", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal IMPACT_F_signals[] = {
	{
		{"Impact_F", "Impact_F", "IMPACT_F", "IMPACT_F"},
		{"ORC_A2", "ORC_A2", "IMPACT_INFO", "IMPACT_INFO"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal IMPACT_G_signals[] = {
	{
		{nullptr, nullptr, "IMPACT_G", nullptr},
		{nullptr, nullptr, "IMPACT_INFO", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal IMPACT_H_signals[] = {
	{
		{nullptr, nullptr, "IMPACT_H", nullptr},
		{nullptr, nullptr, "IMPACT_INFO", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal IMPACT_I_signals[] = {
	{
		{"IMPACT_I", "IMPACT_I", "IMPACT_I", "IMPACT_I"},
		{"ORC_A2", "ORC_A2", "IMPACT_INFO", "IMPACT_INFO"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal IMPACT_K_signals[] = {
	{
		{"IMPACT_K", "IMPACT_K", "IMPACT_K", "IMPACT_K"},
		{"ORC_A2", "ORC_A2", "IMPACT_INFO", "IMPACT_INFO"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal IMPACT_L_signals[] = {
	{
		{"IMPACT_L", nullptr, "IMPACT_L", nullptr},
		{"ORC_A2", nullptr, "IMPACT_INFO", nullptr},
		{"C", nullptr, "C1", nullptr}
	}
};
static StructCanSignal IMPACT_M_signals[] = {
	{
		{"IMPACT_M", "IMPACT_M", "IMPACT_M", "IMPACT_M"},
		{"ORC_A2", "ORC_A2", "IMPACT_INFO", "IMPACT_INFO"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal IMPACT_N_signals[] = {
	{
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr}
	}
};
static StructCanSignal IMPACT_O_signals[] = {
	{
		{nullptr, nullptr, "IMPACT_O", nullptr},
		{nullptr, nullptr, "IMPACT_INFO", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal IMPACT_Tgl_signals[] = {
	{
		{"Impact_Tgl", "Impact_Tgl", "IMPACTConfirm", "IMPACTConfirm"},
		{"ORC_A2", "ORC_A2", "IMPACT_INFO", "IMPACT_INFO"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal IMPACT_X_signals[] = {
	{
		{"IMPACT_X", "IMPACT_X", nullptr, nullptr},
		{"ORC_A2", "ORC_A2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal ITBM_BRK_SW_signals[] = {
	{
		{"ITBM_BRK_SW", "ITBM_BRK_SW", nullptr, nullptr},
		{"ITBM_A1", "ITBM_A1", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal ITBM_BrkStyle_signals[] = {
	{
		{"ITBM_BrkStyle", "ITBM_BrkStyle", nullptr, "ITBM_BrkStyle"},
		{"GW_C_I3", "GW_C_I3", nullptr, "BCM_FD_29"},
		{"BH", "BH", nullptr, "FD8"}
	}
};
static StructCanSignal ITBM_GAIN_STAT_signals[] = {
	{
		{"ITBM_GAIN_STAT", "ITBM_GAIN_STAT", nullptr, "ITBM_GAIN_STAT"},
		{"ITBM_A1", "ITBM_A1", nullptr, "BCM_FD_29"},
		{"C", nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal ITBM_TrlrStat_signals[] = {
	{
		{"ITBM_TrlrStat", "ITBM_TrlrStat ", nullptr, "ITBM_TrlrStat "},
		{"ITBM_A2", "ITBM_A1", nullptr, "ITBM_A1"},
		{"BH", "C", nullptr, "FD8"}
	}
};
static StructCanSignal IgnPosSts_signals[] = {
	{
		{"IgnPos", "IgnPos", "IgnPosSts", "IgnPosSts"},
		{"RFHUB_A1", "RFHUB_A1", "RFHUB1", "RFHUB_FD_1"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal Inst_Fuel_Econ_signals[] = {
	{
		{"Inst_Fuel_Econ", "Inst_Fuel_Econ", nullptr, nullptr},
		{"GW_C_I_12", "GW_C_I_12", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal InstantaneousFuelConsumption1_signals[] = {
	{
		{nullptr, nullptr, "InstantaneousFuelConsumption1", "InstantaneousFuelConsumption1"},
		{nullptr, nullptr, "TRIP_A_B", "IPC_FD_1"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal InstantaneousFuelConsumption2_signals[] = {
	{
		{nullptr, nullptr, "InstantaneousFuelConsumption2", "InstantaneousFuelConsumption2"},
		{nullptr, nullptr, "TRIP_A_B", "IPC_FD_1"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal InstantaneousFuelConsumption3_signals[] = {
	{
		{nullptr, nullptr, "InstantaneousFuelConsumption3", "InstantaneousFuelConsumption3"},
		{nullptr, nullptr, "TRIP_A_B", "IPC_FD_1"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal IntakePressure_2_signals[] = {
	{
		{nullptr, nullptr, "MAP_4_BAR", "MAP_4_BAR"},
		{nullptr, nullptr, "ENGINE15", "ENGINE_FD_8"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal IntkAirTemp_signals[] = {
	{
		{"IntkAirTemp", "IntkAirTemp", "IntakeAirTemperature", "IntakeAirTemperature_W"},
		{"ECM_B3", "ECM_B3", "MOT_TRANSM4", "ENGINE_FD_2"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal IntkAirTempIntrClr_signals[] = {
	{
		{"IntkAirTempIntrClr", "IntkAirTempIntrClr", nullptr, nullptr},
		{"ECM_A5", "ECM_A5", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal IsolationResistance_signals[] = {
	{
		{"IsolationResistance", nullptr, "IsolationResistance", "IsolationResistance"},
		{"HybridRMS_Charging", nullptr, "HybridRMS_Charging", "HVBATTERY_RM_CHARGING1"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal KeepHotCold_signals[] = {
	{
		{nullptr, nullptr, nullptr, "KeepHotCold"},
		{nullptr, nullptr, nullptr, "TELEMATIC_FD_15"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal KeepHotCold_Req_signals[] = {
	{
		{nullptr, nullptr, nullptr, "KeepHotCold_Req"},
		{nullptr, nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal KeepHotCold_Sts_signals[] = {
	{
		{nullptr, nullptr, nullptr, "KeepHotCold_Sts"},
		{nullptr, nullptr, nullptr, "IPC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal KeepHotCold_VDCM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "KeepHotCold_VDCM"},
		{nullptr, nullptr, nullptr, "VDCM_HMI"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal KeyInIgn_signals[] = {
	{
		{"KeyInIgn", "KeyInIgn", "KeyInIgnSts", "KeyInIgnSts"},
		{"CBC_I4", "CBC_I4", "BCM_COMMAND", "BCM_FD_2"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal LANE_DEPART_STAT_signals[] = {
	{
		{nullptr, nullptr, "LANE_DEPART_STAT", "LANE_DEPART_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal LDW_LEDControlSts_signals[] = {
	{
		{"LDW_LEDControlSts", nullptr, "LDW_RequestSts", nullptr},
		{"GW_C_I9", nullptr, "CENTERSTACK1", nullptr},
		{"BH", nullptr, "BH", nullptr}
	}
};
static StructCanSignal LHFWheelSpeed_signals[] = {
	{
		{nullptr, nullptr, "LHFWheelSpeed", "LHFWheelSpeed"},
		{nullptr, nullptr, "WHEEL_SPEED", "BRAKE_FD_3"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal LHF_Spin_signals[] = {
	{
		{"WhlDir_FL_Stat", "WhlDir_FL_Stat", "LHF_Spin", "LHF_Spin"},
		{"ESP_A6", "ESP_A6", "WHEEL_INFO", "BRAKE_FD_3"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal LHRWheelSpeed_signals[] = {
	{
		{nullptr, nullptr, "LHRWheelSpeed", "LHRWheelSpeed"},
		{nullptr, nullptr, "WHEEL_SPEED", "BRAKE_FD_3"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal LHR_Spin_signals[] = {
	{
		{"WhlDir_RL_Stat", "WhlDir_RL_Stat", "LHR_Spin", "LHR_Spin"},
		{"ESP_A6", "ESP_A6", "WHEEL_INFO", "BRAKE_FD_3"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal LHTurnLightFault_1_signals[] = {
	{
		{"TurnLmp_FL_Flt", "TurnLmp_FL_Flt", "LHTurnLightFault", "L_TurnLightActivationSts"},
		{"CBC_PT4", "CBC_PT4", "EXTERNAL_LIGHTS", "EXTERNAL_LIGHTS"},
		{"C", "C", "BH", "BH2"}
	}
};
static StructCanSignal LHTurnLightFault_2_signals[] = {
	{
		{"TurnLmp_RL_Flt", "TurnLmp_RL_Flt", "TrailerLHTurnSignalFailSts", "TrailerLHTurnSignalFailSts"},
		{"CBC_PT4", "CBC_PT4", "STATUS_TTM", "STATUS_TTM"},
		{"C", "C", "BH", "BH2"}
	}
};
static StructCanSignal LIFT_GATE_STAT_signals[] = {
	{
		{nullptr, nullptr, "LIFT_GATE_STAT", "LIFT_GATE_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal LOBEAM_ON_signals[] = {
	{
		{"LOBEAM_ON", "LOBEAM_ON", "LowBeamSts", "LowBeamSts"},
		{"CBC_PT1", "CBC_PT1", "EXTERNAL_LIGHTS", "BCM_FD_9"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal LRWS_ST_signals[] = {
	{
		{"LRWS_ST", "LRWS_ST", "LwsCalibration", "LwsCalibration"},
		{"GW_C_I6", "GW_C_I6", "GE", "EPS_FD_1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal LRW_PLRTY_signals[] = {
	{
		{"LRW_PLRTY", "LRW_PLRTY", nullptr, nullptr},
		{"SCCM_STW_ANGL_STAT", "SCCM_STW_ANGL_STAT", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal LTR_CoolantTemp_signals[] = {
	{
		{"LTR_CoolantTemp", "LTR_CoolantTemp", nullptr, nullptr},
		{"ECM_A5", "ECM_A5", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal LTR_TARGET_TEMP_signals[] = {
	{
		{"LTR_TARGET_TEMP", "LTR_TARGET_TEMP", nullptr, nullptr},
		{"GW_LIN_C_I6", "GW_LIN_C_I6", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal LT_DIST_signals[] = {
	{
		{"LT_DIST", "LT_DIST", nullptr, nullptr},
		{"GW_C_I5", "GW_C_I5", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal LT_EXH_STAT_signals[] = {
	{
		{nullptr, nullptr, "LT_EXH_STAT", "LT_EXH_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal L_R_AJAR_signals[] = {
	{
		{"L_R_AJAR", "L_R_AJAR", "LHRDoorSts", "LHRDoorSts"},
		{"CBC_I2", "CBC_I2", "STATUS_BH_BCM1", "STATUS_BH_BCM1"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal L_R_Req_PE_signals[] = {
	{
		{"L_R_Req_PE", nullptr, nullptr, nullptr},
		{"PSD_LT_1", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal Lane_Sense_Stat_signals[] = {
	{
		{"LANE_SENSE_STAT", "LANE_SENSE_STAT", "LANE_SENSE_STAT", "LANE_SENSE_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "LANE_SENSE_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal LatAcceleration_signals[] = {
	{
		{"LatAcceleration", "LatAcceleration", "LatAcceleration", "LatAcceleration"},
		{"ORC_YRS_DATA", "ORC_YRS_DATA", "ORC_PITCH_DATA", "ORC_FD_3"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal LatAccelerationFailSts_BSM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "LatAccelerationFailSts_BSM"},
		{nullptr, nullptr, nullptr, "BRAKE_FD_2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal LaunchRPMsetting2_ESC_signals[] = {
	{
		{"LaunchRPMsetting2_ESC", "LaunchRPMsetting2_ESC", nullptr, nullptr},
		{"GW_C_I6", "GW_C_I6", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal Launch_RPM_Selected_Setting2_signals[] = {
	{
		{"Launch_RPM_Selected_Setting2", "Launch_RPM_Selected_Setting2", nullptr, nullptr},
		{"Radio_A2", "Radio_A2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal Launch_Sft_Btn_status_signals[] = {
	{
		{"Launch_Sft_Btn_status", "Launch_Sft_Btn_status", nullptr, nullptr},
		{"Radio_A1", "Radio_A1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal Limit_Max_Power_Sel_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Limit_Max_Power_Sel"},
		{nullptr, nullptr, nullptr, "IPC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Limit_Max_Power_Sel_Req_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Limit_Max_Power_Sel_Req"},
		{nullptr, nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal LongAcceleration_signals[] = {
	{
		{"LongAcceleration", "LongAcceleration", "LongAcceleration", "LongAcceleration"},
		{"ORC_YRS_DATA", "ORC_YRS_DATA", "ORC_PITCH_DATA", "GW_B_1"},
		{"C", "C", "C1", "BH2"}
	}
};
static StructCanSignal LongAccelerationFailSts_BSM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "LongAccelerationFailSts_BSM"},
		{nullptr, nullptr, nullptr, "BRAKE_FD_2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal LwsAngleType_signals[] = {
	{
		{nullptr, nullptr, "LwsAngleType", "LwsAngleType"},
		{nullptr, nullptr, "GE", "EPS_FD_1"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal LwsSpeed_signals[] = {
	{
		{nullptr, nullptr, "LwsSpeed", "LwsSpeed"},
		{nullptr, nullptr, "GE", "EPS_FD_1"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal MAP_ENG_signals[] = {
	{
		{"MAP_ENG", "MAP_ENG", nullptr, nullptr},
		{"ECM_CRUISE_MAP", "ECM_CRUISE_MAP", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal MCPA_MotorTempForDisplay_signals[] = {
	{
		{nullptr, nullptr, nullptr, "MCPA_MotorTempForDisplay"},
		{nullptr, nullptr, nullptr, "VDCM_HMI"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal MCPB_MotorTempForDisplay_signals[] = {
	{
		{nullptr, nullptr, nullptr, "MCPB_MotorTempForDisplay"},
		{nullptr, nullptr, nullptr, "VDCM_HMI"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal MCPC_MotorTempForDisplay_signals[] = {
	{
		{nullptr, nullptr, nullptr, "MCPC_MotorTempForDisplay"},
		{nullptr, nullptr, nullptr, "VDCM_HMI"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal MIL_OnRq_BPCM_signals[] = {
	{
		{"MIL_OnRq_BPCM", nullptr, "MIL_OnRq_BPCM", nullptr},
		{"HCP_1000", nullptr, "HCP_1000", nullptr},
		{"C", nullptr, "C1", nullptr}
	}
};
static StructCanSignal MOOD_LGT_INTS_signals[] = {
	{
		{"MOOD_LGT_INTS", "MOOD_LGT_INTS", nullptr, "MOOD_LGT_INTS"},
		{"CBC_I2", "CBC_I2", nullptr, "BCM_FD_27"},
		{"BH", "BH", nullptr, "FD8"}
	}
};
static StructCanSignal MRM_Status_signals[] = {
	{
		{nullptr, nullptr, nullptr, "MRM_Status"},
		{nullptr, nullptr, nullptr, "ADAS_FD_INFO"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal MRM_Status_C2_signals[] = {
	{
		{nullptr, nullptr, nullptr, "MRM_Status_C2"},
		{nullptr, nullptr, nullptr, "ADAS_FD_INFO_C2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal MaxEngineTorque_signals[] = {
	{
		{nullptr, nullptr, "MaxEngineTorque", nullptr},
		{nullptr, nullptr, "ENGINE3", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal MdsAct_signals[] = {
	{
		{"MdsAct", "MdsAct", nullptr, "MdsAct"},
		{"ECM_ENG_TRQ", "ECM_ENG_TRQ", nullptr, "ENGINE_FD_8"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal MemRq_FobNum_signals[] = {
	{
		{nullptr, nullptr, "MemRq_FobNum", nullptr},
		{nullptr, nullptr, "RFHUB4", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal Mem_D_Pos_Rq_signals[] = {
	{
		{"Mem_D_Pos_Rq", "Mem_D_Pos_Rq", "Mem_D_Pos_Rq", "Mem_D_Pos_Rq"},
		{"MEM_D_POS", "MEM_D_POS", "MEM_D_POS", "MEM_D_POS"},
		{"BH", "BH", "BH", "BH2"}
	},
	{
		{nullptr, nullptr, nullptr, "Mem_Driv_Pos_Rq"},
		{nullptr, nullptr, nullptr, "MEM_SEAT3a"},
		{nullptr, nullptr, nullptr, "BH2"}
	}
};
static StructCanSignal Mem_D_Rc_Rq_signals[] = {
	{
		{"Mem_D_Rc_Rq", "Mem_D_Rc_Rq", "Mem_D_Rc_Rq", "Mem_D_Rc_Rq"},
		{"MEM_D_POS", "MEM_D_POS", "MEM_D_POS", "MEM_D_POS"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal Mem_D_Sv_Rq_signals[] = {
	{
		{"Mem_D_Sv_Rq", "Mem_D_Sv_Rq", "Mem_D_Sv_Rq", "Mem_D_Sv_Rq"},
		{"MEM_D_POS", "MEM_D_POS", "MEM_D_POS", "MEM_D_POS"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal MilLampStat_signals[] = {
	{
		{"MIL_OnRq", "MIL_OnRq", "EMSFailSts", "EMSFailSts"},
		{"ECM_INDICATORS", "GW_C_I3", "STATUS_ECM", "ENGINE_FD_7"},
		{"C", "BH", "C1", "FD8"}
	},
	{
		{nullptr, "MIL_OnRq", nullptr, nullptr},
		{nullptr, "ECM_INDICATORS", nullptr, nullptr},
		{nullptr, "C2", nullptr, nullptr}
	}
};
static StructCanSignal MirrAdj_P_Dn_signals[] = {
	{
		{"MirrAdj_P_Dn", "MirrAdj_P_Dn", nullptr, "MirrAdj_P_Dn"},
		{"Win_Mirr_Adj", "Win_Mirr_Adj", nullptr, "Win_Mirr_Adj"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal MirrAdj_P_Lt_signals[] = {
	{
		{"MirrAdj_P_Lt", "MirrAdj_P_Lt", nullptr, "MirrAdj_P_Lt"},
		{"Win_Mirr_Adj", "Win_Mirr_Adj", nullptr, "Win_Mirr_Adj"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal MirrAdj_P_Rt_signals[] = {
	{
		{"MirrAdj_P_Rt", "MirrAdj_P_Rt", nullptr, "MirrAdj_P_Rt"},
		{"Win_Mirr_Adj", "Win_Mirr_Adj", nullptr, "Win_Mirr_Adj"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal MirrAdj_P_Up_signals[] = {
	{
		{"MirrAdj_P_Up", "MirrAdj_P_Up", nullptr, "MirrAdj_P_Up"},
		{"Win_Mirr_Adj", "Win_Mirr_Adj", nullptr, "Win_Mirr_Adj"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal MirrFld_Rq_P_signals[] = {
	{
		{"MirrFld_Rq_P", "MirrFld_Rq_P", nullptr, "MirrFld_Rq_P"},
		{"Win_Mirr_Adj", "Win_Mirr_Adj", nullptr, "Win_Mirr_Adj"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal Model_Equipement_signals[] = {
	{
		{nullptr, nullptr, "Model_Equipement", "Model_Equipement"},
		{nullptr, nullptr, "Proxy", "Proxy"},
		{nullptr, nullptr, "Proxy", "Proxy"}
	}
};
static StructCanSignal Motor1PowerUse_Display_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Motor1PowerUse_Display"},
		{nullptr, nullptr, nullptr, "HYBRID_POWERTRAIN5"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Motor2PowerUse_Display_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Motor2PowerUse_Display"},
		{nullptr, nullptr, nullptr, "HYBRID_POWERTRAIN5"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Motor3PowerUse_Display_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Motor3PowerUse_Display"},
		{nullptr, nullptr, nullptr, "HYBRID_POWERTRAIN5"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal MotorsPowerUse_Display_signals[] = {
	{
		{nullptr, nullptr, nullptr, "MotorsPowerUse_Display"},
		{nullptr, nullptr, nullptr, "HYBRID_POWERTRAIN5"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal MtrAPwrUsageDisp_signals[] = {
	{
		{nullptr, "MtrAPwrUsageDisp", nullptr, "MotorAPowerUse_Display"},
		{nullptr, "HCP_DISP", nullptr, "HYBRID_DISPLAY"},
		{nullptr, "BH", nullptr, "FD8"}
	}
};
static StructCanSignal MtrBPwrUsageDisp_signals[] = {
	{
		{nullptr, "MtrBPwrUsageDisp", nullptr, "MotorBPowerUse_Display"},
		{nullptr, "HCP_DISP", nullptr, "HYBRID_DISPLAY"},
		{nullptr, "BH", nullptr, "FD8"}
	}
};
static StructCanSignal MtrPwrUsageDisp_signals[] = {
	{
		{"MtrPwrUsageDisp", "MtrPwrUsageDisp", "MtrPwrUsageDisp", nullptr},
		{"HCP_DISP", "HCP_DISP", "HCP_DISP", nullptr},
		{"C", "C", "C1", nullptr}
	}
};
static StructCanSignal NAT_GAS_STAT_signals[] = {
	{
		{nullptr, nullptr, "NAT_GAS_STAT", "NAT_GAS_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal N_Turb_signals[] = {
	{
		{nullptr, nullptr, "TurbineSpeed", "TurbineSpeed"},
		{nullptr, nullptr, "TRANSM_MOT2", "TRANSM_FD_2"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal NetCfg_VRM_signals[] = {
	{
		{"NetCfg_VRM", "NetCfg_VRM", "CAN node 127 (VRM)", "CAN node 127 (VRM)"},
		{"NET_CFG_INT", "NET_CFG_INT", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal Next_Charge_EndDay_signals[] = {
	{
		{"Next_Charge_EndDay", "Next_Charge_EndDay", "Next_Charge_EndDay", "Next_Charge_EndDay"},
		{"CHARGE_SCHEDULE_NEXT", "CHARGE_SCHEDULE_NEXT", "HCP_ScheduleNext", "CHARGE_SCHEDULE_NEXT"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Next_Charge_End_Time_Hr_signals[] = {
	{
		{"Next_Charge_End_Time_Hr", "Next_Charge_End_Time_Hr", "Next_Charge_End_Time_Hr", "Next_Charge_End_Time_Hr"},
		{"CHARGE_SCHEDULE_NEXT", "CHARGE_SCHEDULE_NEXT", "HCP_ScheduleNext", "CHARGE_SCHEDULE_NEXT"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Next_Charge_End_Time_Min_signals[] = {
	{
		{"Next_Charge_End_Time_Min", "Next_Charge_End_Time_Min", "Next_Charge_End_Time_Min", "Next_Charge_End_Time_Min"},
		{"CHARGE_SCHEDULE_NEXT", "CHARGE_SCHEDULE_NEXT", "HCP_ScheduleNext", "CHARGE_SCHEDULE_NEXT"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Next_Charge_StartDay_signals[] = {
	{
		{"Next_Charge_StartDay", "Next_Charge_StartDay", "Next_Charge_StartDay", "Next_Charge_StartDay"},
		{"CHARGE_SCHEDULE_NEXT", "CHARGE_SCHEDULE_NEXT", "HCP_ScheduleNext", "CHARGE_SCHEDULE_NEXT"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Next_Charge_Start_Time_Hr_signals[] = {
	{
		{"Next_Charge_Start_Time_Hr", "Next_Charge_Start_Time_Hr", "Next_Charge_Start_Time_Hr", "Next_Charge_Start_Time_Hr"},
		{"CHARGE_SCHEDULE_NEXT", "CHARGE_SCHEDULE_NEXT", "HCP_ScheduleNext", "CHARGE_SCHEDULE_NEXT"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Next_Charge_Start_Time_Min_signals[] = {
	{
		{"Next_Charge_Start_Time_Min", "Next_Charge_Start_Time_Min", "Next_Charge_Start_Time_Min", "Next_Charge_Start_Time_Min"},
		{"CHARGE_SCHEDULE_NEXT", "CHARGE_SCHEDULE_NEXT", "HCP_ScheduleNext", "CHARGE_SCHEDULE_NEXT"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Next_Climate_Day_signals[] = {
	{
		{"Next_Climate_Day", "Next_Climate_Day", "Next_Climate_Day", "Next_Climate_Day"},
		{"CHARGE_SCHEDULE_NEXT", "CHARGE_SCHEDULE_NEXT", "HCP_ScheduleNext", "CHARGE_SCHEDULE_NEXT"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Next_Climate_Time_Hr_signals[] = {
	{
		{"Next_Climate_Time_Hr", "Next_Climate_Time_Hr", "Next_Climate_Time_Hr", "Next_Climate_Time_Hr"},
		{"CHARGE_SCHEDULE_NEXT", "CHARGE_SCHEDULE_NEXT", "HCP_ScheduleNext", "CHARGE_SCHEDULE_NEXT"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Next_Climate_Time_Min_signals[] = {
	{
		{"Next_Climate_Time_Min", "Next_Climate_Time_Min", "Next_Climate_Time_Min", "Next_Climate_Time_Min"},
		{"CHARGE_SCHEDULE_NEXT", "CHARGE_SCHEDULE_NEXT", "HCP_ScheduleNext", "CHARGE_SCHEDULE_NEXT"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Next_SchCabin_Temp_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Next_SchCabin_Temp"},
		{nullptr, nullptr, nullptr, "CHARGE_SCHEDULE_NEXT"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal NumTrlAxles_signals[] = {
	{
		{"Number_of_Trl_Axles", "Number_of_Trl_Axles", nullptr, "Number_of_Trl_Axles"},
		{"Radio_A4", "Radio_A4", nullptr, "Radio_A4"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal NumTrlAxles_TTPM_signals[] = {
	{
		{"Number_of_Trl_Axles_TTPM", "Number_of_Trl_Axles_TTPM", nullptr, "Number_of_Trl_Axles_TTPM"},
		{"TPM_A6", "TPM_A6", nullptr, "TPM_A6"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal NumTrlTires_signals[] = {
	{
		{"Number_of_Trl_Tires", "Number_of_Trl_Tires", nullptr, "Number_of_Trl_Tires"},
		{"Radio_A4", "Radio_A4", nullptr, "Radio_A4"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal NumTrlTires_TTPM_signals[] = {
	{
		{"Number_of_Trl_Tires_TTPM", "Number_of_Trl_Tires_TTPM", nullptr, "Number_of_Trl_Tires_TTPM"},
		{"TPM_A6", "TPM_A6", nullptr, "TPM_A6"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal OILTempChime_signals[] = {
	{
		{"OIL_TEMP_CHM_RQ", "OIL_TEMP_CHM_RQ", nullptr, "OIL_TEMP_CHM_RQ"},
		{"ECM_INDICATORS", "ECM_INDICATORS", nullptr, "ENGINE_FD_3"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal OIL_IND_LMP_FLSH_signals[] = {
	{
		{"OIL_IND_LMP_FLSH", "OIL_IND_LMP_FLSH", nullptr, "OIL_IND_LMP_FLSH"},
		{"ECM_INDICATORS", "ECM_INDICATORS", nullptr, "ENGINE_FD_3"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal OIL_LEVEL_STAT_signals[] = {
	{
		{"OIL_LEVEL_STAT", "OIL_LEVEL_STAT", "OIL_LEVEL_STAT", "OIL_LEVEL_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	}
};
static StructCanSignal OIL_PRESS_signals[] = {
	{
		{"OIL_PRESS", "OIL_PRESS", "OIL_PRESS", "OIL_PRESS"},
		{"ECM_INDICATORS", "ECM_INDICATORS", "ENGINE13", "ENGINE_FD_8"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal Odometer_signals[] = {
	{
		{"ODO", "ODO", "TotalOdometer", "TotalOdometer"},
		{"GW_C4", "GW_C4", "TRIP_A_B", "TRIP_A_B"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal OffRd_FL_Lvl_signals[] = {
	{
		{nullptr, "OffRd_FL_Lvl", nullptr, nullptr},
		{nullptr, "ADS_A3", nullptr, nullptr},
		{nullptr, "C", nullptr, nullptr}
	}
};
static StructCanSignal OffRd_FR_Lvl_signals[] = {
	{
		{nullptr, "OffRd_FR_Lvl", nullptr, nullptr},
		{nullptr, "ADS_A3", nullptr, nullptr},
		{nullptr, "C", nullptr, nullptr}
	}
};
static StructCanSignal OffRd_RL_Lvl_signals[] = {
	{
		{nullptr, "OffRd_RL_Lvl", nullptr, nullptr},
		{nullptr, "ADS_A3", nullptr, nullptr},
		{nullptr, "C", nullptr, nullptr}
	}
};
static StructCanSignal OffRd_RR_Lvl_signals[] = {
	{
		{nullptr, "OffRd_RR_Lvl", nullptr, nullptr},
		{nullptr, "ADS_A3", nullptr, nullptr},
		{nullptr, "C", nullptr, nullptr}
	}
};
static StructCanSignal OilLifeLeft_signals[] = {
	{
		{"OilLifeLeft", "OilLifeLeft", nullptr, "OilLifeLeft"},
		{"ECM_B5", "ECM_B5", nullptr, "ENGINE_FD_3"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal Oil_Pressure_Stat_signals[] = {
	{
		{"OIL_PRESSURE_STAT", "OIL_PRESSURE_STAT", "OIL_PRESSURE_STAT", "OIL_PRESSURE_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "OIL_PRESSURE_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal Oil_Temp_Stat_signals[] = {
	{
		{"OIL_TEMP_STAT", "OIL_TEMP_STAT", "OIL_TEMP_STAT", "OIL_TEMP_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "OIL_TEMP_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal Open_Backlite_ButtonSts_signals[] = {
	{
		{nullptr, nullptr, "Open_Backlite_ButtonSts", "Open_Backlite_ButtonSts"},
		{nullptr, nullptr, "CTRL_PTCM", "CTRL_PTCM"},
		{nullptr, nullptr, "BH", "BH2"}
	}
};
static StructCanSignal Open_Capote_ButtonSts_signals[] = {
	{
		{nullptr, nullptr, "Open_Capote_ButtonSts", "Open_Capote_ButtonSts"},
		{nullptr, nullptr, "CTRL_PTCM", "CTRL_PTCM"},
		{nullptr, nullptr, "BH", "BH2"}
	}
};
static StructCanSignal Open_Tonneau_ButtonSts_signals[] = {
	{
		{nullptr, nullptr, "Open_Tonneau_ButtonSts", "Open_Tonneau_ButtonSts"},
		{nullptr, nullptr, "CTRL_PTCM", "CTRL_PTCM"},
		{nullptr, nullptr, "BH", "BH2"}
	}
};
static StructCanSignal OperationalModeSts_signals[] = {
	{
		{nullptr, nullptr, "OperationalModeSts", "OperationalModeSts"},
		{nullptr, nullptr, "STATUS_BH_BCM1", "BCM_FD_2"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal OverSteering_signals[] = {
	{
		{nullptr, nullptr, "OverSteering", "OverSteering"},
		{nullptr, nullptr, "BRAKE3", "BRAKE_FD_2"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal Over_Temp_Stat_signals[] = {
	{
		{"OVER_TEMP_STAT", "OVER_TEMP_STAT", "OVER_TEMP_STAT", "OVER_TEMP_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "OVER_TEMP_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal PANEL_INTS_signals[] = {
	{
		{"PANEL_INTS", "PANEL_INTS", "InternalLightLevel", "PANEL_INTS"},
		{"CBC_I2", "CBC_I2", "STATUS_BH_BCM2", "BCM_FD_10"},
		{"BH", "BH", "BH", "FD8"}
	},
	{
		{nullptr, nullptr, "InternalLightLevel", nullptr},
		{nullptr, nullptr, "STATUS_BH_IPC", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal PARK_BRAKE_STAT_signals[] = {
	{
		{nullptr, nullptr, "PARK_BRAKE_STAT", "PARK_BRAKE_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal PARK_BRK_EGD_signals[] = {
	{
		{nullptr, nullptr, "ParkBrakeSts", "ParkBrakeSts"},
		{nullptr, nullptr, "STATUS_BH_BCM1", "BCM_FD_9"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal PARK_LMP_ON_signals[] = {
	{
		{"PARK_LMP_ON", "PARK_LMP_ON", nullptr, nullptr},
		{"CBC_PT1", "CBC_I1", nullptr, nullptr},
		{"C", "BH", nullptr, nullptr}
	}
};
static StructCanSignal POS_LIGHT_STAT_signals[] = {
	{
		{nullptr, nullptr, "POS_LIGHT_STAT", "POS_LIGHT_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal PPPA_STAT_signals[] = {
	{
		{"PPPA_STAT", nullptr, "APARequestSts", "APARequestSts"},
		{"GW_C_I9", nullptr, "CENTERSTACK1", "BCM_FD_12"},
		{"BH", nullptr, "BH", "FD8"}
	}
};
static StructCanSignal PRNDL_DISP_signals[] = {
	{
		{"PRNDL_DISP", "PRNDL_DISP", "GearEngaged", "GearEngaged"},
		{"GW_C_I3", "GW_C_I3", "TRANSM2", "TRANSM_FD_4"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal PRND_STAT_signals[] = {
	{
		{"PRND_STAT", "PRND_STAT", "ShiftLeverPosition", "ShiftLeverPosition"},
		{"GW_C_I3", "GW_C_I3", "STATUS_CCAN5", "TRANSM_FD_4"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal PSD_LT_DrStat_signals[] = {
	{
		{"PSD_LT_DrStat", nullptr, nullptr, nullptr},
		{"PSD_LT_1", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal PSD_RT_DrStat_signals[] = {
	{
		{"PSD_RT_DrStat", nullptr, nullptr, nullptr},
		{"PSD_RT_1", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal PSG_ODS_STAT_signals[] = {
	{
		{"PSG_ODS_STAT", "PSG_ODS_STAT", nullptr, nullptr},
		{"ORC_A1", "ORC_A1", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal PSI_EnableSts_signals[] = {
	{
		{"PSI_EnableSts", "PSI_EnableSts", nullptr, nullptr},
		{"GW_LIN_C_I2", "GW_LIN_C_I2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal PSI_Gr1_RPM_signals[] = {
	{
		{"PSI_Gr1_RPM", "PSI_Gr1_RPM", nullptr, nullptr},
		{"ECM_B8", "ECM_B8", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal PSI_Gr1_RPM_SET_signals[] = {
	{
		{"PSI_Gr1_RPM_SET", "PSI_Gr1_RPM_SET", nullptr, nullptr},
		{"Radio_A1", "Radio_A1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal PSI_Gr2_RPM_signals[] = {
	{
		{"PSI_Gr2_RPM", "PSI_Gr2_RPM", nullptr, nullptr},
		{"ECM_B8", "ECM_B8", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal PSI_Gr2_RPM_SET_signals[] = {
	{
		{"PSI_Gr2_RPM_SET", "PSI_Gr2_RPM_SET", nullptr, nullptr},
		{"Radio_A1", "Radio_A1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal PSI_Gr3_RPM_signals[] = {
	{
		{"PSI_Gr3_RPM", "PSI_Gr3_RPM", nullptr, nullptr},
		{"ECM_B8", "ECM_B8", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal PSI_Gr3_RPM_SET_signals[] = {
	{
		{"PSI_Gr3_RPM_SET", "PSI_Gr3_RPM_SET", nullptr, nullptr},
		{"Radio_A1", "Radio_A1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal PSI_Gr4_RPM_signals[] = {
	{
		{"PSI_Gr4_RPM", "PSI_Gr4_RPM", nullptr, nullptr},
		{"ECM_B8", "ECM_B8", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal PSI_Gr4_RPM_SET_signals[] = {
	{
		{"PSI_Gr4_RPM_SET", "PSI_Gr4_RPM_SET", nullptr, nullptr},
		{"Radio_A1", "Radio_A1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal PSI_Gr5_RPM_signals[] = {
	{
		{"PSI_Gr5_RPM", "PSI_Gr5_RPM", nullptr, nullptr},
		{"ECM_B8", "ECM_B8", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal PSI_Gr5_RPM_SET_signals[] = {
	{
		{"PSI_Gr5_RPM_SET", "PSI_Gr5_RPM_SET", nullptr, nullptr},
		{"Radio_A1", "Radio_A1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal PSI_Max_RPM_signals[] = {
	{
		{"PSI_Max_RPM", "PSI_Max_RPM", nullptr, nullptr},
		{"ECM_B9", "ECM_B9", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal PSI_RPM_Reset_signals[] = {
	{
		{"PSI_RPM_Reset", "PSI_RPM_Reset", nullptr, nullptr},
		{"Radio_A1", "Radio_A1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal PSI_Rq_signals[] = {
	{
		{"PSI_Rq", "PSI_Rq", nullptr, nullptr},
		{"Radio_A1", "Radio_A1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal PS_SysType_signals[] = {
	{
		{"PS_SysType", "PS_SysType", nullptr, nullptr},
		{"GW_LIN_C_I2", "GW_LIN_C_I2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal PTS_STAT_signals[] = {
	{
		{"PTS_STAT", nullptr, "PAMRequestSts", "PAMRequestSts"},
		{"GW_C_I7", nullptr, "CENTERSTACK1", "BCM_FD_12"},
		{"BH", nullptr, "BH", "FD8"}
	}
};
static StructCanSignal PW_Adj_P_signals[] = {
	{
		{"PW_Adj_P", "PW_Adj_P", nullptr, "PW_Adj_P"},
		{"Win_Mirr_Adj", "Win_Mirr_Adj", nullptr, "Win_Mirr_Adj"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal PW_Adj_RL_signals[] = {
	{
		{"PW_Adj_RL", "PW_Adj_RL", nullptr, "PW_Adj_RL"},
		{"Win_Mirr_Adj", "Win_Mirr_Adj", nullptr, "Win_Mirr_Adj"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal PW_Adj_RR_signals[] = {
	{
		{"PW_Adj_RR", "PW_Adj_RR", nullptr, "PW_Adj_RR"},
		{"Win_Mirr_Adj", "Win_Mirr_Adj", nullptr, "Win_Mirr_Adj"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal PW_LKOUT_signals[] = {
	{
		{"PW_LKOUT", "PW_LKOUT", nullptr, "PW_LKOUT"},
		{"DCM_D_MSG", "DCM_D_MSG", nullptr, "DRIVER_DOOR"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal PaddlesModeReq_signals[] = {
	{
		{"PaddlesModeReq", "PaddlesModeReq", nullptr, nullptr},
		{"Radio_A1", "Radio_A1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal PaddlesModeSts_signals[] = {
	{
		{"PaddlesModeSts", "PaddlesModeSts", nullptr, nullptr},
		{"GW_LIN_C_I2", "TRNS_STAT", nullptr, nullptr},
		{"BH", "C", nullptr, nullptr}
	}
};
static StructCanSignal Paddles_DrvMd_CfgSts_signals[] = {
	{
		{"Paddles_DrvMd_CfgSts", "Paddles_DrvMd_CfgSts_TMI", nullptr, nullptr},
		{"CBC_I6", "CBC_I7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal Pass_Door_Ajar_Status_signals[] = {
	{
		{"PSG_AJAR", "PSG_AJAR", "PsngrDoorSts", "PsngrDoorSts"},
		{"CBC_I2", "CBC_I2", "STATUS_BH_BCM1", "STATUS_BH_BCM1"},
		{"BH", "BH", "BH", "BH2"}
	},
	{
		{nullptr, nullptr, "PsngrDoorSts", nullptr},
		{nullptr, nullptr, "ELATCH2", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal PassengerBELT_signals[] = {
	{
		{"PSG_SEATBELT", "PSG_SEATBELT", "SBR1RowPsngrSeatSts", "SBR1RowPsngrSeatSts"},
		{"ORC_A1", "ORC_A1", "AIRBAG1", "ORC_FD_1"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal PdlPosActual_VDCM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "PdlPosActual_VDCM"},
		{nullptr, nullptr, nullptr, "VDCM_PWT2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal PitchAngle_signals[] = {
	{
		{"Pitch_Angle", "Pitch_Angle", "PitchAngle", "PitchAngle"},
		{"GW_C_I_10", "GW_C_I_10", "BODY8", "BCM_FD_4"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal PowerLevel_signals[] = {
	{
		{nullptr, nullptr, "PowerLevel", "PwrLev"},
		{nullptr, nullptr, "IPC_VEHICLE_SETUP2", "IPC_VEHICLE_SETUP"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal PowerLevelReq_signals[] = {
	{
		{nullptr, nullptr, "PowerLevelReq", "PwrLevReq"},
		{nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP2", "TELEMATIC_VEHICLE_SETUP"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal PowerMode_signals[] = {
	{
		{"CmdIgnStat", "CmdIgnStat", "CmdIgnSts", "CmdIgnSts"},
		{"CBC_I4", "CBC_I4", "STATUS_BH_BCM2", "BCM_FD_10"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal PowerUnit_signals[] = {
	{
		{"PowerUnit", "PowerUnit", nullptr, "HP_Unit"},
		{"GW_LIN_C_I2", "GW_LIN_C_I2", nullptr, "IPC_VEHICLE_SETUP"},
		{"BH", "BH", nullptr, "FD8"}
	}
};
static StructCanSignal Power_Top_Control_Module_signals[] = {
	{
		{nullptr, nullptr, "CAN node 101 (PTCM)", "CAN node 101 (PTCM)"},
		{nullptr, nullptr, "Proxy", "Proxy"},
		{nullptr, nullptr, "Proxy", "Proxy"}
	}
};
static StructCanSignal PowertrainPrplsnActv_signals[] = {
	{
		{nullptr, nullptr, "PowertrainPrplsnActv", "PowertrainPrplsnActv"},
		{nullptr, nullptr, "ENGINE1", "ENGINE_FD_2"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal PowertrainPrplsnActv_VDCM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "PowertrainPrplsnActv_VDCM"},
		{nullptr, nullptr, nullptr, "VDCM_PWT2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal PrcntCplt_signals[] = {
	{
		{"PrcntCplt", "PrcntCplt", nullptr, nullptr},
		{"ECM_DIESEL", "ECM_DIESEL", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal PreHtIndLmp_On_Rq_signals[] = {
	{
		{"PreHtIndLmp_On_Rq", "PreHtIndLmp_On_Rq", nullptr, nullptr},
		{"ECM_DIESEL", "ECM_DIESEL", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal PressureUnit_signals[] = {
	{
		{"PressureUnit", "PressureUnit", "TyrePressureUnit", "TyrePress_Unit"},
		{"GW_LIN_C_I2", "GW_LIN_C_I2", "IPC_VEHICLE_SETUP2", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Program_Single_TPM_signals[] = {
	{
		{"Program_Single_TPM", "Program_Single_TPM", nullptr, "Program_Single_TPM"},
		{"Radio_A4", "Radio_A4", nullptr, "Radio_A4"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal PrplsnSysAtv_signals[] = {
	{
		{"PrplsnSysAtv", "PrplsnSysAtv", "PrplsnSysAtv", "PropulsionSystemActive"},
		{"HCP_1000", "HCP_1000", "HCP_1000", "HYBRID_POWERTRAIN1"},
		{"C", "C", "C1", "FD"}
	}
};
static StructCanSignal PwrtrnHV_IsolStat_signals[] = {
	{
		{"PwrtrnHV_IsolStat", nullptr, "PwrtrnHV_IsolStat", "IsolationSts_HVPowertrain"},
		{"HybridRMS_BatteryStatus", nullptr, "HybridRMS_BatteryStatus", "HVBATTERY1"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal RACE_CLDWN_BATT_STAT_signals[] = {
	{
		{"RACE_CLDWN_BATT_STAT", "RACE_CLDWN_BATT_STAT", nullptr, nullptr},
		{"GW_LIN_C_I6", "GW_LIN_C_I6", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal RACE_CLDWN_DEAC_TIME_signals[] = {
	{
		{"RACE_CLDWN_DEAC_TIME", "RACE_CLDWN_DEAC_TIME", nullptr, nullptr},
		{"GW_LIN_C_I6", "GW_LIN_C_I6", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal RACE_CLDWN_ON_OFF_REQ_signals[] = {
	{
		{"RACE_CLDWN_ON_OFF_REQ", "RACE_CLDWN_ON_OFF_REQ", nullptr, nullptr},
		{"Radio_A2", "Radio_A2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal RACE_CLDWN_SEL_signals[] = {
	{
		{"RACE_CLDWN_SEL", "RACE_CLDWN_SEL", nullptr, nullptr},
		{"GW_LIN_C_I6", "GW_LIN_C_I6", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal RAD_FAN1_STAT_signals[] = {
	{
		{"RAD_FAN1_STAT", "RAD_FAN1_STAT", nullptr, "FanStatus"},
		{"ECM_SKIM_OBD", "ECM_SKIM_OBD", nullptr, "ENGINE_FD_3"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal RECIRC_STAT_signals[] = {
	{
		{"RECIRC_STAT", "RECIRC_STAT", "HVACRecirc_Sts", "HVACRecirc_Sts"},
		{"HVAC_A1", "HVAC_A1", "STATUS_CLIMATE2", "STATUS_CLIMATE2"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal REF_VEH_SPEED_signals[] = {
	{
		{nullptr, nullptr, nullptr, "REF_VEH_SPEED"},
		{nullptr, nullptr, nullptr, "BRAKE_FD_1"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal RHFWheelSpeed_signals[] = {
	{
		{nullptr, nullptr, "RHFWheelSpeed", "RHFWheelSpeed"},
		{nullptr, nullptr, "WHEEL_SPEED", "BRAKE_FD_3"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal RHF_Spin_signals[] = {
	{
		{"WhlDir_FR_Stat", "WhlDir_FR_Stat", "RHF_Spin", "RHF_Spin"},
		{"ESP_A6", "ESP_A6", "WHEEL_INFO", "BRAKE_FD_3"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal RHRWheelSpeed_signals[] = {
	{
		{nullptr, nullptr, "RHRWheelSpeed", "RHRWheelSpeed"},
		{nullptr, nullptr, "WHEEL_SPEED", "BRAKE_FD_3"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal RHR_Spin_signals[] = {
	{
		{"WhlDir_RR_Stat", "WhlDir_RR_Stat", "RHR_Spin", "RHR_Spin"},
		{"ESP_A6", "ESP_A6", "WHEEL_INFO", "BRAKE_FD_3"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal RHTurnLightFault_1_signals[] = {
	{
		{"TurnLmp_FR_Flt", "TurnLmp_FR_Flt", "RHTurnLightFault", "RHTurnSignalSts"},
		{"CBC_PT4", "CBC_PT4", "EXTERNAL_LIGHTS", "BCM_FD_9"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal RHTurnLightFault_2_signals[] = {
	{
		{"TurnLmp_RR_Flt", "TurnLmp_RR_Flt", "RHTurnLightFault", "RHTurnSignalSts"},
		{"CBC_PT4", "CBC_PT4", "EXTERNAL_LIGHTS", "BCM_FD_9"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal RL_HEAT_STAT_signals[] = {
	{
		{nullptr, "RL_HEAT_STAT", nullptr, nullptr},
		{nullptr, "CSWM_A1", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal RL_HndlSw_signals[] = {
	{
		{"RL_HndlSw", nullptr, nullptr, nullptr},
		{"DCM_RL_1", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal RRM_VP_LEVEL_signals[] = {
	{
		{nullptr, nullptr, "RRM_VP_LEVEL", "RRM_VP_LEVEL"},
		{nullptr, nullptr, "Proxy", "Proxy"},
		{nullptr, nullptr, "Proxy", "Proxy"}
	}
};
static StructCanSignal RR_DR_UNLKD_signals[] = {
	{
		{"RR_DR_UNLKD", "RR_DR_UNLKD", "RHatchSts", "RHatchSts"},
		{"CBC_I2", "CBC_I2", "STATUS_BH_BCM1", "STATUS_BH_BCM1"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal RR_HEAT_STAT_signals[] = {
	{
		{nullptr, "RR_HEAT_STAT", nullptr, nullptr},
		{nullptr, "CSWM_A1", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal RR_HndlSw_signals[] = {
	{
		{"RR_HndlSw", nullptr, nullptr, nullptr},
		{"DCM_RR_1", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal RT_DIST_signals[] = {
	{
		{"RT_DIST", "RT_DIST", nullptr, nullptr},
		{"GW_C_I5", "GW_C_I5", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal R_DiscTemp_signals[] = {
	{
		{nullptr, nullptr, nullptr, "R_DiscTemp"},
		{nullptr, nullptr, nullptr, "BRAKE_FD_7"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal R_FOG_RQ_signals[] = {
	{
		{"R_FOG_RQ", "R_FOG_RQ", "RearFogLightSts", "RearFogLightSts"},
		{"CBC_PT1", "CBC_I2", "EXTERNAL_LIGHTS", "BCM_FD_9"},
		{"C", "BH", "BH", "FD8"}
	}
};
static StructCanSignal R_HVAC_BLW_FN_SP_signals[] = {
	{
		{"R_HVAC_BLW_FN_SP", nullptr, nullptr, "RearHVACBlower_Sts"},
		{"R_HVAC_ICS_STAT", nullptr, nullptr, "STATUS_CLIMATE8"},
		{"BH", nullptr, nullptr, "BH2"}
	}
};
static StructCanSignal R_HVAC_CTRL_STAT_signals[] = {
	{
		{"R_HVAC_CTRL_STAT", nullptr, nullptr, "RearHVACControl_Sts"},
		{"R_HVAC_ICS_STAT", nullptr, nullptr, "STATUS_CLIMATE8"},
		{"BH", nullptr, nullptr, "BH2"}
	}
};
static StructCanSignal R_HVAC_MD_STAT_signals[] = {
	{
		{"R_HVAC_MD_STAT", nullptr, nullptr, nullptr},
		{"R_HVAC_ICS_STAT", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal R_R_AJAR_signals[] = {
	{
		{"R_R_AJAR", "R_R_AJAR", "RHRDoorSts", "RHRDoorSts"},
		{"CBC_I2", "CBC_I2", "STATUS_BH_BCM1", "STATUS_BH_BCM1"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal R_R_Req_PE_signals[] = {
	{
		{"R_R_Req_PE", nullptr, nullptr, nullptr},
		{"PSD_RT_1", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal RadioTractionControl_Ind_signals[] = {
	{
		{"RadioTractionControl_Ind", nullptr, nullptr, nullptr},
		{"GW_LIN_C_I2", nullptr, nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal ReagentRemainingDist_signals[] = {
	{
		{nullptr, nullptr, "ReagentRemainDist", nullptr},
		{nullptr, nullptr, "STATUS_CCAN9", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal RearAxleTrqEst_signals[] = {
	{
		{nullptr, nullptr, "RearAxleTrqEst", nullptr},
		{nullptr, nullptr, "HYBRID1", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal RearLeftLevel_signals[] = {
	{
		{"RL_Lvl", "RL_Lvl", nullptr, "RL_Lvl"},
		{"GW_C_I_11", "GW_C_I_11", nullptr, "ASCM_FD_1"},
		{"BH", "BH", nullptr, "FD8"}
	}
};
static StructCanSignal RearModeCntrl_signals[] = {
	{
		{"RearModeCntrl", nullptr, nullptr, nullptr},
		{"ICS_R1", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal RearRightLevel_signals[] = {
	{
		{"RR_Lvl", "RR_Lvl", nullptr, "RR_Lvl"},
		{"GW_C_I_11", "GW_C_I_11", nullptr, "ASCM_FD_1"},
		{"BH", "BH", nullptr, "FD8"}
	}
};
static StructCanSignal Rear_ICS_HVACPowerCntrl_signals[] = {
	{
		{"Rear_ICS_HVACPowerCntrl", nullptr, nullptr, nullptr},
		{"ICS_R1", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal Rel_Pdl_ENG_signals[] = {
	{
		{"Rel_Pdl_ENG", "Rel_Pdl_ENG", nullptr, nullptr},
		{"ECM_CRUISE_MAP", "ECM_CRUISE_MAP", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal Rel_Thrt_ENG_signals[] = {
	{
		{"Rel_Thrt_ENG", "Rel_Thrt_ENG", nullptr, nullptr},
		{"ECM_CRUISE_MAP", "ECM_CRUISE_MAP", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal RemSt_Inhibit_signals[] = {
	{
		{"RemSt_Inhibit", "RemSt_Inhibit", "RemSt_InhibitSts", "RemSt_InhibitSts"},
		{"CBC_PT4", "CBC_PT4", "BODY4", "BCM_FD_10"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal RemoteStart_signals[] = {
	{
		{"RemStActv", "RemStActv", "RemStActvSts", "RemStActvSts"},
		{"CBC_I4", "CBC_I4", "STATUS_BH_BCM2", "STATUS_BH_BCM2"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal ResetTripAPlusACK_signals[] = {
	{
		{nullptr, nullptr, "ResetTripAPlusACK", nullptr},
		{nullptr, nullptr, "TRIP_A", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal ResetTripBPlusACK_signals[] = {
	{
		{nullptr, nullptr, "ResetTripBPlusACK", nullptr},
		{nullptr, nullptr, "TRIP_B", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal ResumeSwitch_signals[] = {
	{
		{"ResumeSwitch", nullptr, "ResumeSwitch", "ResumeSwitch"},
		{"SCCM_CrsCtrl", nullptr, "SCCM_CRS_CTRL", "BCM_FD_13"},
		{"C", nullptr, "C1", "FD8"}
	}
};
static StructCanSignal ReverseGearStatus_signals[] = {
	{
		{"REV_GEAR", "REV_GEAR", "ReverseGearSts", nullptr},
		{"CBC_I2", "CBC_I2", "STATUS_CCAN4", nullptr},
		{"BH", "BH", "BH", nullptr}
	}
};
static StructCanSignal RollAngle_signals[] = {
	{
		{"Roll_Angle", "Roll_Angle", "RollAngle", "RollAngle"},
		{"GW_C_I_10", "GW_C_I_10", "BODY8", "BCM_FD_4"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Roof_Elec_ButtonSts_signals[] = {
	{
		{nullptr, nullptr, "Roof_Elec_ButtonSts", "Roof_Elec_ButtonSts"},
		{nullptr, nullptr, "CTRL_PTCM", "CTRL_PTCM"},
		{nullptr, nullptr, "BH", "BH2"}
	}
};
static StructCanSignal RrAxleLkIndRq_signals[] = {
	{
		{"RrAxleLockerIndRq", nullptr, nullptr, nullptr},
		{"FDCM_1", nullptr, nullptr, nullptr},
		{"C", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal RrLkTrq_signals[] = {
	{
		{nullptr, nullptr, nullptr, "RrLkTrq"},
		{nullptr, nullptr, nullptr, "ELSDM_FD_1"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal RunFlatTireLow_signals[] = {
	{
		{"RunFlatTire_Low", "RunFlatTireLow", nullptr, nullptr},
		{"TPM_A2", "TPM_A1", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal SD_LO_Status_signals[] = {
	{
		{"SD_LO_Status", nullptr, nullptr, nullptr},
		{"CBC_I6", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal SEAT_BELT_STAT_signals[] = {
	{
		{nullptr, nullptr, "SEAT_BELT_STAT", "SEAT_BELT_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal SHFT_PROG_signals[] = {
	{
		{"SHFT_PROG", "SHFT_PROG", "DriveModeSts", "DriveModeSts"},
		{"TRNS_STAT", "GW_C_I2", "TRANSM2", "TRANSM_FD_4"},
		{"C", "BH", "C1", "FD8"}
	},
	{
		{"SHFT_PROG", nullptr, nullptr, nullptr},
		{"GW_C_I2", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal SOC_Max_Lev_signals[] = {
	{
		{nullptr, nullptr, nullptr, "SOC_Max_Lev"},
		{nullptr, nullptr, nullptr, "IPC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal SOC_Max_Lev_Req_signals[] = {
	{
		{nullptr, nullptr, nullptr, "SOC_Max_Lev_Req"},
		{nullptr, nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal SPEED_CTRL_STAT_signals[] = {
	{
		{nullptr, nullptr, "SPEED_CTRL_STAT", "SPEED_CTRL_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal SPEED_LMT_STAT_signals[] = {
	{
		{nullptr, nullptr, "SPEED_LMT_STAT", "SPEED_LMT_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal SRS_IndLmp_Rq_signals[] = {
	{
		{"SRS_IndLmp_Rq", "SRS_IndLmp_Rq", "AirBagFailSts", "AirBagFailSts"},
		{"ORC_A1", "ORC_A1", "AIRBAG1", "ORC_FD_1"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal SRS_LMP_STAT_signals[] = {
	{
		{"SRS_LMP_STAT", nullptr, "AirBagLamp_FailSts", "AirBagLamp_FailSts"},
		{"IC_A1", nullptr, "CLUSTER2", "IPC_FD_4"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal SRT_1000ftTmB_signals[] = {
	{
		{"SRT_1000ftTmB ", "SRT_1000ftTmB ", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_1000ftTmC_signals[] = {
	{
		{"SRT_1000ftTmC ", "SRT_1000ftTmC ", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_1000ftTmL_signals[] = {
	{
		{"SRT_1000ftTmL ", "SRT_1000ftTmL ", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_1000ftTm_B_signals[] = {
	{
		{"SRT_1000ftTm_B", "SRT_1000ftTm_B", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_1000ftTm_C_signals[] = {
	{
		{"SRT_1000ftTm_C", "SRT_1000ftTm_C", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_1000ftTm_L_signals[] = {
	{
		{"SRT_1000ftTm_L", "SRT_1000ftTm_L", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_100MPHTMB_signals[] = {
	{
		{"SRT_100mphTmB", "SRT_100mphTmB", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_100MPHTMC_signals[] = {
	{
		{"SRT_100mphTmC", "SRT_100mphTmC", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_100MPHTML_signals[] = {
	{
		{"SRT_100mphTmL", "SRT_100mphTmL", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_100MPHTM_B_signals[] = {
	{
		{"SRT_100mphTm_B", "SRT_100mphTm_B", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_100MPHTM_C_signals[] = {
	{
		{"SRT_100mphTm_C", "SRT_100mphTm_C", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_100MPHTM_L_signals[] = {
	{
		{"SRT_100mphTm_L", "SRT_100mphTm_L", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_330ftTmB_signals[] = {
	{
		{"SRT_330ftTmB", "SRT_330ftTmB", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_330ftTmC_signals[] = {
	{
		{"SRT_330ftTmC", "SRT_330ftTmC", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_330ftTmL_signals[] = {
	{
		{"SRT_330ftTmL", "SRT_330ftTmL", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_330ftTm_B_signals[] = {
	{
		{"SRT_330ftTm_B", "SRT_330ftTm_B", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_330ftTm_C_signals[] = {
	{
		{"SRT_330ftTm_C", "SRT_330ftTm_C", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_330ftTm_L_signals[] = {
	{
		{"SRT_330ftTm_L", "SRT_330ftTm_L", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_60FTTMB_signals[] = {
	{
		{"SRT_60ftTmB", "SRT_60ftTmB", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_60FTTMC_signals[] = {
	{
		{"SRT_60ftTmC", "SRT_60ftTmC", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_60FTTML_signals[] = {
	{
		{"SRT_60ftTmL", "SRT_60ftTmL", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_60FTTM_B_signals[] = {
	{
		{"SRT_60ftTm_B", "SRT_60ftTm_B", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_60FTTM_C_signals[] = {
	{
		{"SRT_60ftTm_C", "SRT_60ftTm_C", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_60FTTM_L_signals[] = {
	{
		{"SRT_60ftTm_L", "SRT_60ftTm_L", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_60MPHTMB_signals[] = {
	{
		{"SRT_60mphTmB", "SRT_60mphTmB", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_60MPHTMC_signals[] = {
	{
		{"SRT_60mphTmC", "SRT_60mphTmC", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_60MPHTML_signals[] = {
	{
		{"SRT_60mphTmL", "SRT_60mphTmL", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_60MPHTM_B_signals[] = {
	{
		{"SRT_60mphTm_B", "SRT_60mphTm_B", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_60MPHTM_C_signals[] = {
	{
		{"SRT_60mphTm_C", "SRT_60mphTm_C", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_60MPHTM_L_signals[] = {
	{
		{"SRT_60mphTm_L", "SRT_60mphTm_L", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_BRKDISTC_M_signals[] = {
	{
		{"SRT_BrkDistC_M", "SRT_BrkDistC_M", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_BRKDISTC_US_signals[] = {
	{
		{"SRT_BrkDistC_US", "SRT_BrkDistC_US", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_BRKDISTL_M_signals[] = {
	{
		{"SRT_BrkDistL_M", "SRT_BrkDistL_M", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_BRKDISTL_US_signals[] = {
	{
		{"SRT_BrkDistL_US", "SRT_BrkDistL_US", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_BRKSPDC_M_signals[] = {
	{
		{"SRT_BrkSpdC_M", "SRT_BrkSpdC_M", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_BRKSPDC_US_signals[] = {
	{
		{"SRT_BrkSpdC_US", "SRT_BrkSpdC_US", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_BRKSPDL_M_signals[] = {
	{
		{"SRT_BrkSpdL_M", "SRT_BrkSpdL_M", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_BRKSPDL_US_signals[] = {
	{
		{"SRT_BrkSpdL_US", "SRT_BrkSpdL_US", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_BrkDistB_M_signals[] = {
	{
		{"SRT_BrkDistB_M", "SRT_BrkDistB_M", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_BrkDistB_US_signals[] = {
	{
		{"SRT_BrkDistB_US", "SRT_BrkDistB_US", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_BrkSpdB_M_signals[] = {
	{
		{"SRT_BrkSpdB_M", "SRT_BrkSpdB_M", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_BrkSpdB_US_signals[] = {
	{
		{"SRT_BrkSpdB_US", "SRT_BrkSpdB_US", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_BrkTm_B_signals[] = {
	{
		{"SRT_BrkTm_B", "SRT_BrkTm_B", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_BrkTm_C_signals[] = {
	{
		{"SRT_BrkTm_C", "SRT_BrkTm_C", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_BrkTm_L_signals[] = {
	{
		{"SRT_BrkTm_L", "SRT_BrkTm_L", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_CTRL3_signals[] = {
	{
		{"SRT_CTRL3", "SRT_CTRL3", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_EIGHTHTMB_signals[] = {
	{
		{"SRT_eighthTmB", "SRT_eighthTmB", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_EIGHTHTMC_signals[] = {
	{
		{"SRT_eighthTmC", "SRT_eighthTmC", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_EIGHTHTML_signals[] = {
	{
		{"SRT_eighthTmL", "SRT_eighthTmL", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_EIGHTHTM_B_signals[] = {
	{
		{"SRT_eighthTm_B", "SRT_eighthTm_B", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_EIGHTHTM_C_signals[] = {
	{
		{"SRT_eighthTm_C", "SRT_eighthTm_C", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_EIGHTHTM_L_signals[] = {
	{
		{"SRT_eighthTm_L", "SRT_eighthTm_L", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_ETHSPDB_M_signals[] = {
	{
		{"SRT_EthSpdB_M", "SRT_EthSpdB_M", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_ETHSPDB_US_signals[] = {
	{
		{"SRT_EthSpdB_US", "SRT_EthSpdB_US", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_ETHSPDC_M_signals[] = {
	{
		{"SRT_EthSpdC_M", "SRT_EthSpdC_M", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_ETHSPDC_US_signals[] = {
	{
		{"SRT_EthSpdC_US", "SRT_EthSpdC_US", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_ETHSPDL_M_signals[] = {
	{
		{"SRT_EthSpdL_M", "SRT_EthSpdL_M", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_ETHSPDL_US_signals[] = {
	{
		{"SRT_EthSpdL_US", "SRT_EthSpdL_US", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_QRTSPDB_M_signals[] = {
	{
		{"SRT_QrtSpdB_M", "SRT_QrtSpdB_M", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_QRTSPDB_US_signals[] = {
	{
		{"SRT_QrtSpdB_US", "SRT_QrtSpdB_US", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_QRTSPDC_M_signals[] = {
	{
		{"SRT_QrtSpdC_M", "SRT_QrtSpdC_M", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_QRTSPDC_US_signals[] = {
	{
		{"SRT_QrtSpdC_US", "SRT_QrtSpdC_US", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_QRTSPDL_M_signals[] = {
	{
		{"SRT_QrtSpdL_M", "SRT_QrtSpdL_M", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_QRTSPDL_US_signals[] = {
	{
		{"SRT_QrtSpdL_US", "SRT_QrtSpdL_US", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_QUARTERTMB_signals[] = {
	{
		{"SRT_quarterTmB", "SRT_quarterTmB", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_QUARTERTMC_signals[] = {
	{
		{"SRT_quarterTmC", "SRT_quarterTmC", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_QUARTERTML_signals[] = {
	{
		{"SRT_quarterTmL", "SRT_quarterTmL", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_QUARTERTM_B_signals[] = {
	{
		{"SRT_quarterTm_B", "SRT_quarterTm_B", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_QUARTERTM_C_signals[] = {
	{
		{"SRT_quarterTm_C", "SRT_quarterTm_C", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_QUARTERTM_L_signals[] = {
	{
		{"SRT_quarterTm_L", "SRT_quarterTm_L", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_REACTTMC_signals[] = {
	{
		{"SRT_ReactTmC", "SRT_ReactTmC", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_REACTTML_signals[] = {
	{
		{"SRT_ReactTmL", "SRT_ReactTmL", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_REACTTM_B_signals[] = {
	{
		{"SRT_ReactTm_B", "SRT_ReactTm_B", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_REACTTM_C_signals[] = {
	{
		{"SRT_ReactTm_C", "SRT_ReactTm_C", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_REACTTM_L_signals[] = {
	{
		{"SRT_ReactTm_L", "SRT_ReactTm_L", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal SRT_ReactTmB_signals[] = {
	{
		{"SRT_ReactTmB", "SRT_ReactTmB", nullptr, nullptr},
		{"IC_SRT", "IC_SRT", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal STOP_START_STAT_signals[] = {
	{
		{"STOP_START_STAT", "STOP_START_STAT", "STOP_START_STAT", "STOP_START_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "STOP_START_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal STR_DIR_LT_STAT_signals[] = {
	{
		{nullptr, nullptr, "STR_DIR_LT_STAT", "STR_DIR_LT_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal SYSTEM_STATUS_signals[] = {
	{
		{"SYSTEM_STATUS", "SYSTEM_STATUS", nullptr, nullptr},
		{"GW_LIN_C_I6", "GW_LIN_C_I6", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal Schedule_Confirmed1_signals[] = {
	{
		{"Schedule_Confirmed1", "Schedule_Confirmed1", "Schedule_Confirmed1", "Schedule_Confirmed1"},
		{"HCP_Schedule1", "HCP_Schedule1", "HCP_Schedule1", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Schedule_Confirmed2_signals[] = {
	{
		{"Schedule_Confirmed2", "Schedule_Confirmed2", "Schedule_Confirmed2", "Schedule_Confirmed2"},
		{"HCP_Schedule2", "HCP_Schedule2", "HCP_Schedule2", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Schedule_Confirmed3_signals[] = {
	{
		{"Schedule_Confirmed3", "Schedule_Confirmed3", "Schedule_Confirmed3", "Schedule_Confirmed3"},
		{"HCP_Schedule3", "HCP_Schedule3", "HCP_Schedule3", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Schedule_Day1_signals[] = {
	{
		{"Schedule_Day1", "Schedule_Day1", "Schedule_Day1", "Schedule_Day1"},
		{"HU_Schedule1", "HU_Schedule1", "HU_Schedule1", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Schedule_Day1_Sts_signals[] = {
	{
		{"Schedule_Day1_Sts", "Schedule_Day1_Sts", "Schedule_Day1_Sts", "Schedule_Day1_Sts"},
		{"HCP_Schedule1", "HCP_Schedule1", "HCP_Schedule1", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Schedule_Day2_signals[] = {
	{
		{"Schedule_Day2", "Schedule_Day2", "Schedule_Day2", "Schedule_Day2"},
		{"HU_Schedule2", "HU_Schedule2", "HU_Schedule2", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Schedule_Day2_Sts_signals[] = {
	{
		{"Schedule_Day2_Sts", "Schedule_Day2_Sts", "Schedule_Day2_Sts", "Schedule_Day2_Sts"},
		{"HCP_Schedule2", "HCP_Schedule2", "HCP_Schedule2", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Schedule_Day3_signals[] = {
	{
		{"Schedule_Day3", "Schedule_Day3", "Schedule_Day3", "Schedule_Day3"},
		{"HU_Schedule3", "HU_Schedule3", "HU_Schedule3", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Schedule_Day3_Sts_signals[] = {
	{
		{"Schedule_Day3_Sts", "Schedule_Day3_Sts", "Schedule_Day3_Sts", "Schedule_Day3_Sts"},
		{"HCP_Schedule3", "HCP_Schedule3", "HCP_Schedule3", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Schedule_Type1_signals[] = {
	{
		{"Schedule_Type1", "Schedule_Type1", "Schedule_Type1", "Schedule_Type1"},
		{"HU_Schedule1", "HU_Schedule1", "HU_Schedule1", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Schedule_Type1_Sts_signals[] = {
	{
		{"Schedule_Type1_Sts", "Schedule_Type1_Sts", "Schedule_Type1_Sts", "Schedule_Type1_Sts"},
		{"HCP_Schedule1", "HCP_Schedule1", "HCP_Schedule1", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Schedule_Type2_signals[] = {
	{
		{"Schedule_Type2", "Schedule_Type2", "Schedule_Type2", "Schedule_Type2"},
		{"HU_Schedule2", "HU_Schedule2", "HU_Schedule2", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Schedule_Type2_Sts_signals[] = {
	{
		{"Schedule_Type2_Sts", "Schedule_Type2_Sts", "Schedule_Type2_Sts", "Schedule_Type2_Sts"},
		{"HCP_Schedule2", "HCP_Schedule2", "HCP_Schedule2", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Schedule_Type3_signals[] = {
	{
		{"Schedule_Type3", "Schedule_Type3", "Schedule_Type3", "Schedule_Type3"},
		{"HU_Schedule3", "HU_Schedule3", "HU_Schedule3", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Schedule_Type3_Sts_signals[] = {
	{
		{"Schedule_Type3_Sts", "Schedule_Type3_Sts", "Schedule_Type3_Sts", "Schedule_Type3_Sts"},
		{"HCP_Schedule3", "HCP_Schedule3", "HCP_Schedule3", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal SelSpdLmp_signals[] = {
	{
		{nullptr, nullptr, nullptr, "SelSpdLmp"},
		{nullptr, nullptr, nullptr, "BRAKE_FD_1"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Selec_Speed_Control_Feature_signals[] = {
	{
		{nullptr, nullptr, "Selec_Speed_Control_Feature", "Selec_Speed_Control_Feature"},
		{nullptr, nullptr, "Proxy", "Proxy"},
		{nullptr, nullptr, "Proxy", "Proxy"}
	}
};
static StructCanSignal SelectSpeedStatus_signals[] = {
	{
		{nullptr, nullptr, nullptr, "SelectSpdSts"},
		{nullptr, nullptr, nullptr, "BRAKE_FD_1"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal SelectedTPMTrailer_Number_signals[] = {
	{
		{"SelectedTPMTrailer_Number", "SelectedTPMTrailer_Number", nullptr, "SelectedTPMTrailer_Number"},
		{"Radio_A4", "Radio_A4", nullptr, "Radio_A4"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal Selector_Logic_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Selector_Logic"},
		{nullptr, nullptr, nullptr, "Proxy"},
		{nullptr, nullptr, nullptr, "Proxy"}
	}
};
static StructCanSignal Service_ACC_Stat_signals[] = {
	{
		{"SERVICE_ACC_STAT", "SERVICE_ACC_STAT", "SERVICE_ACC_STAT", "SERVICE_ACC_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "SERVICE_ACC_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal Service_Stat_signals[] = {
	{
		{"SERVICE_STAT", "SERVICE_STAT", "SERVICE_STAT", "SERVICE_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "SERVICE_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal ShiftInProgress_signals[] = {
	{
		{nullptr, nullptr, "ShiftInProgress", "ShiftInProgress"},
		{nullptr, nullptr, "TRANSM2", "TRANSM_FD_4"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal ShiftLeverPositionReq_signals[] = {
	{
		{nullptr, nullptr, "ShiftLeverPositionReq", "ShiftLeverPositionReq"},
		{nullptr, nullptr, "SC", "AGSM_FD_2"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal ShiftLeverPosition_VDCM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "ShiftLeverPosition_VDCM"},
		{nullptr, nullptr, nullptr, "VDCM_PWT2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Slip_Control_Sel_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Slip_Control_Sel"},
		{nullptr, nullptr, nullptr, "IPC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Slip_Control_Sel_Req_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Slip_Control_Sel_Req"},
		{nullptr, nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Slope_signals[] = {
	{
		{nullptr, nullptr, "Slope", "Slope"},
		{nullptr, nullptr, "BSM_YRS_DATA", "BRAKE_FD_2"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal SpStSwStat_signals[] = {
	{
		{"SpStSwStat", "SpStSwStat", "SpStSwStat", "SpStSwStat"},
		{"GW_C_I7", "GW_C_I7", "STATUS_CCAN3", "ENGINE_FD_7"},
		{"BH", "BH", "BH", "FD8"}
	},
	{
		{nullptr, "SpStSwStat", "SpStSwStat", nullptr},
		{nullptr, "ECM_B2", "ENGINE9", nullptr},
		{nullptr, "C", "C1", nullptr}
	}
};
static StructCanSignal SpSt_Pad1_signals[] = {
	{
		{"SpSt_Pad1", "SpSt_Pad1", "SpSt_Pad1", "SpSt_Pad1"},
		{"ICS_MSG", "GW_LIN_I_C1", "BODY4", "BCM_FD_10"},
		{"BH", "C", "C1", "FD8"}
	}
};
static StructCanSignal SpSt_Pad2_signals[] = {
	{
		{"SpSt_Pad2", "SpSt_Pad2", "SpSt_Pad2", nullptr},
		{"ICS_MSG", "GW_LIN_I_C1", "BODY4", nullptr},
		{"BH", "C", "C1", nullptr}
	}
};
static StructCanSignal SpeedLimit_Value_signals[] = {
	{
		{nullptr, "SpeedLimit_Value", nullptr, nullptr},
		{nullptr, "Radio_A2", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal SpeedUnit_signals[] = {
	{
		{"SpeedUnit", "SpeedUnit", "Speed_Unit", "Speed_Unit"},
		{"GW_LIN_C_I2", "GW_LIN_C_I2", "IPC_VEHICLE_SETUP3", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Speedometer_signals[] = {
	{
		{"VEH_SPEED", "VEH_SPEED", "VehicleSpeedVSOSig", "VehicleSpeedVSOSig"},
		{"GW_C1", "GW_C1", "STATUS_CCAN3", "BRAKE_FD_2"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Start_TPM_Programming_signals[] = {
	{
		{"Start_TPM_Programming", "Start_TPM_Programming", nullptr, "Start_TPM_Programming"},
		{"Radio_A4", "Radio_A4", nullptr, "Radio_A4"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal Start_Time_Hr1_signals[] = {
	{
		{"Start_Time_Hr1", "Start_Time_Hr1", "Start_Time_Hr1", "Start_Time_Hr1"},
		{"HU_Schedule1", "HU_Schedule1", "HU_Schedule1", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Start_Time_Hr1_Sts_signals[] = {
	{
		{"Start_Time_Hr1_Sts", "Start_Time_Hr1_Sts", "Start_Time_Hr1_Sts", "Start_Time_Hr1_Sts"},
		{"HCP_Schedule1", "HCP_Schedule1", "HCP_Schedule1", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Start_Time_Hr2_signals[] = {
	{
		{"Start_Time_Hr2", "Start_Time_Hr2", "Start_Time_Hr2", "Start_Time_Hr2"},
		{"HU_Schedule2", "HU_Schedule2", "HU_Schedule2", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Start_Time_Hr2_Sts_signals[] = {
	{
		{"Start_Time_Hr2_Sts", "Start_Time_Hr2_Sts", "Start_Time_Hr2_Sts", "Start_Time_Hr2_Sts"},
		{"HCP_Schedule2", "HCP_Schedule2", "HCP_Schedule2", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Start_Time_Hr3_signals[] = {
	{
		{"Start_Time_Hr3", "Start_Time_Hr3", "Start_Time_Hr3", "Start_Time_Hr3"},
		{"HU_Schedule3", "HU_Schedule3", "HU_Schedule3", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Start_Time_Hr3_Sts_signals[] = {
	{
		{"Start_Time_Hr3_Sts", "Start_Time_Hr3_Sts", "Start_Time_Hr3_Sts", "Start_Time_Hr3_Sts"},
		{"HCP_Schedule3", "HCP_Schedule3", "HCP_Schedule3", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Start_Time_Min1_signals[] = {
	{
		{"Start_Time_Min1", "Start_Time_Min1", "Start_Time_Min1", "Start_Time_Min1"},
		{"HU_Schedule1", "HU_Schedule1", "HU_Schedule1", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Start_Time_Min1_Sts_signals[] = {
	{
		{"Start_Time_Min1_Sts", "Start_Time_Min1_Sts", "Start_Time_Min1_Sts", "Start_Time_Min1_Sts"},
		{"HCP_Schedule1", "HCP_Schedule1", "HCP_Schedule1", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Start_Time_Min2_signals[] = {
	{
		{"Start_Time_Min2", "Start_Time_Min2", "Start_Time_Min2", "Start_Time_Min2"},
		{"HU_Schedule2", "HU_Schedule2", "HU_Schedule2", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Start_Time_Min2_Sts_signals[] = {
	{
		{"Start_Time_Min2_Sts", "Start_Time_Min2_Sts", "Start_Time_Min2_Sts", "Start_Time_Min2_Sts"},
		{"HCP_Schedule2", "HCP_Schedule2", "HCP_Schedule2", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal Start_Time_Min3_signals[] = {
	{
		{"Start_Time_Min3", "Start_Time_Min3", "Start_Time_Min3", "Start_Time_Min3"},
		{"HU_Schedule3", "HU_Schedule3", "HU_Schedule3", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Start_Time_Min3_Sts_signals[] = {
	{
		{"Start_Time_Min3_Sts", "Start_Time_Min3_Sts", "Start_Time_Min3_Sts", "Start_Time_Min3_Sts"},
		{"HCP_Schedule3", "HCP_Schedule3", "HCP_Schedule3", "CHARGE_SCHEDULE_HCP1"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal SteeringWheelAngle_signals[] = {
	{
		{"LRW", "LRW", "LWSAngle", "LwsAngle"},
		{"GW_C_I6", "GW_C_I6", "STATUS_CCAN5", "EPS_FD_1"},
		{"BH", "BH", "BH", "FD8"}
	},
	{
		{nullptr, nullptr, "LwsAngle", nullptr},
		{nullptr, nullptr, "GE", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal Steering_Ratio_Rack_Pinion_Type_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Steering_Ratio_Rack_Pinion_Type"},
		{nullptr, nullptr, nullptr, "Proxy"},
		{nullptr, nullptr, nullptr, "Proxy"}
	}
};
static StructCanSignal Stop_And_Start_signals[] = {
	{
		{nullptr, "SpStPrsnt", "Stop_And_Start", "Stop_And_Start"},
		{nullptr, "GW_C_I2", "Proxy", "Proxy"},
		{nullptr, "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal Stop_TPM_Programming_signals[] = {
	{
		{"Stop_TPM_Programming", "Stop_TPM_Programming", nullptr, "Stop_TPM_Programming"},
		{"Radio_A4", "Radio_A4", nullptr, "Radio_A4"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal Submit_ClimateSchd1_signals[] = {
	{
		{nullptr, nullptr, "Submit_ClimateSchd1", "Submit_ClimateSchd1"},
		{nullptr, nullptr, "HU_ClimateSchedule1", "CLIMATE_SCHEDULE_HU1"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal Submit_ClimateSchd2_signals[] = {
	{
		{nullptr, nullptr, "Submit_ClimateSchd2", "Submit_ClimateSchd2"},
		{nullptr, nullptr, "HU_ClimateSchedule2", "CLIMATE_SCHEDULE_HU1"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal Submit_Schedule1_signals[] = {
	{
		{"Submit_Schedule1", "Submit_Schedule1", "Submit_Schedule1", "Submit_Schedule1"},
		{"HU_Schedule1", "HU_Schedule1", "HU_Schedule1", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Submit_Schedule2_signals[] = {
	{
		{"Submit_Schedule2", "Submit_Schedule2", "Submit_Schedule2", "Submit_Schedule2"},
		{"HU_Schedule2", "HU_Schedule2", "HU_Schedule2", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Submit_Schedule3_signals[] = {
	{
		{"Submit_Schedule3", "Submit_Schedule3", "Submit_Schedule3", "Submit_Schedule3"},
		{"HU_Schedule3", "HU_Schedule3", "HU_Schedule3", "CHARGE_SCHEDULE_HU1"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal SumTorqueStatic_signals[] = {
	{
		{nullptr, nullptr, nullptr, "SumTorqueStatic"},
		{nullptr, nullptr, nullptr, "PT_TORQUE_FD_1"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal SumTorqueStatic_VDCM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "SumTorqueStatic_VDCM"},
		{nullptr, nullptr, nullptr, "WHEEL_TORQUE_FD_1"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal SuspStiffnessRaceETMSts_signals[] = {
	{
		{nullptr, nullptr, nullptr, "SuspStiffnessRaceETMSts"},
		{nullptr, nullptr, nullptr, "IPC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal SuspStiffnessRaceETM_Req_signals[] = {
	{
		{nullptr, nullptr, nullptr, "SuspStiffnessRaceETM_Req"},
		{nullptr, nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal SuspStiffnessSportETMSts_signals[] = {
	{
		{nullptr, nullptr, nullptr, "SuspStiffnessSportETMSts"},
		{nullptr, nullptr, nullptr, "IPC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal SuspStiffnessSportETM_Req_signals[] = {
	{
		{nullptr, nullptr, nullptr, "SuspStiffnessSportETM_Req"},
		{nullptr, nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal SwayBarEVICDisplay_signals[] = {
	{
		{nullptr, nullptr, nullptr, "SwayBarEVICDisplay"},
		{nullptr, nullptr, nullptr, "SWAY_FD_1"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal SwayBar_Sts_signals[] = {
	{
		{"SwayBar_Sts", "SwayBar_Sts", nullptr, "SwayBar_Sts"},
		{"ASBS_1", "ASBS_1", nullptr, "SWAY_FD_1"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TCASERANGESTATUS_signals[] = {
	{
		{"TCASERANGESTATUS", nullptr, nullptr, "TCASERANGESTATUS"},
		{"DTCM_A1", nullptr, nullptr, "DRIVETRAIN_FD_3"},
		{"C", nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal TCASE_FAIL_signals[] = {
	{
		{"TCASE_FAIL", "TCASE_FAIL", nullptr, nullptr},
		{"DTCM_B1", "DTCM_B1", nullptr, nullptr},
		{"C", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal TCASE_STAT_signals[] = {
	{
		{"TCASE_STAT", "TCASE_STAT", "AWDSysStat", "AWDSysStat"},
		{"DTCM_A1", "GW_C_I3", "DRIVETRAIN1", "DRIVETRAIN_FD_1"},
		{"C", "BH", "C1", "FD8"}
	},
	{
		{"TCASE_STAT", nullptr, nullptr, nullptr},
		{"DTCM_A1", nullptr, nullptr, nullptr},
		{"C", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal TCM_ManMd_signals[] = {
	{
		{"TCM_ManMd", "TCM_ManMd", "ShiftModeSts", "ShiftModeSts"},
		{"TRNS_SPD", "TRNS_SPD", "STATUS_CCAN3", "TRANSM_FD_4"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal TCaseAWD_DrvMdRq_signals[] = {
	{
		{"TCaseAWD_DrvMdRq", nullptr, nullptr, nullptr},
		{"Radio_A2", nullptr, nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal THEFT_ALARM_STAT_signals[] = {
	{
		{nullptr, nullptr, "THEFT_ALARM_STAT", "THEFT_ALARM_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal TLG_AJAR_signals[] = {
	{
		{"TLG_AJAR", "TLG_AJAR", "RHatchSts", "RHatchSts"},
		{"CBC_I2", "CBC_I2", "STATUS_BH_BCM1", "STATUS_BH_BCM1"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal TOW_HAUL_STAT_signals[] = {
	{
		{nullptr, nullptr, "TOW_HAUL_STAT", "TOW_HAUL_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal TPMActivitySts_signals[] = {
	{
		{nullptr, nullptr, "TPMActivitySts", "TPMActivitySts"},
		{nullptr, nullptr, "STATUS_TPM1", "RFHUB_FD_3"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal TPMLearnHornChirp_signals[] = {
	{
		{"TPMLearnHornChirp", "TPMLearnHornChirp", nullptr, "TPMLearnHornChirp"},
		{"TPM_A6", "TPM_A6", nullptr, "TPM_A6"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal TPMSensor_Programmed_signals[] = {
	{
		{"TPMSensor_Programmed", "TPMSensor_Programmed", nullptr, "TPMSensor_Programmed"},
		{"TPM_A6", "TPM_A6", nullptr, "TPM_A6"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal TPM_IndLmpOnRq_signals[] = {
	{
		{"TPM_IndLmpOnRq", "TPM_IndLmpOnRq", "TyrePressureSystemFailSts", "TyrePressureSystemFailSts"},
		{"TPM_A2", "TPM_A2", "STATUS_CCAN6", "RFHUB_FD_3"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal TPM_Prog_Not_Complete_signals[] = {
	{
		{"TPM_Prog_Not_Complete", "TPM_Prog_Not_Complete", nullptr, "TPM_Prog_Not_Complete"},
		{"TPM_A6", "TPM_A6", nullptr, "TPM_A6"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal TPM_Programming_Complete_signals[] = {
	{
		{"TPM_Programming_Complete", "TPM_Programming_Complete", nullptr, "TPM_Programming_Complete"},
		{"TPM_A6", "TPM_A6", nullptr, "TPM_A6"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal TRAC_PSD_signals[] = {
	{
		{"TRAC_PSD", "TRAC_PSD", "ESP_DSBL", "TRAC_PSD"},
		{"GW_I_C1", "GW_I_C1", "BRAKE6", "BCM_FD_12"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal TRK_OPN_STAT_signals[] = {
	{
		{nullptr, nullptr, "TRK_OPN_STAT", "TRK_OPN_STAT"},
		{nullptr, nullptr, "IPC_LMPS2", "IPC_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal TSCActive_signals[] = {
	{
		{nullptr, nullptr, "TSCActive", "TSCActive"},
		{nullptr, nullptr, "BRAKE8", "BRAKE_FD_5"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal TX_FAULT_signals[] = {
	{
		{"TX_FAULT", "TX_FAULT", "TransmissionFailSts", "TransmissionFailSts"},
		{"TRNS_STAT2", "TRNS_STAT2", "TRANSM2", "TRANSM_FD_4"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal TX_TEMP_signals[] = {
	{
		{"TX_TEMP", "TX_TEMP", "TransmissionTemperature", "TransmissionTemperature"},
		{"TRNS_STAT2", "GW_C_I5", "TRANSM_MOT2", "TRANSM_FD_2"},
		{"C", "BH", "C1", "FD8"}
	},
	{
		{"TX_TEMP", nullptr, nullptr, nullptr},
		{"GW_C_I5", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal TX_WARN_signals[] = {
	{
		{"TX_WARN", "TX_WARN", "TransmissionWarnings", "TransmissionWarnings"},
		{"TRNS_STAT2", "TRNS_STAT2", "TRANSM2", "TRANSM_FD_4"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal TX_WARN2_signals[] = {
	{
		{"TX_WARN2", "TX_WARN2", "TransmissionWarnings", "TransmissionWarnings"},
		{"TCM_A7", "TCM_A7", "TRANSM2", "TRANSM_FD_4"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal TYRE_PRESSURE_SYSTEM_signals[] = {
	{
		{nullptr, nullptr, "TYRE_PRESSURE_SYSTEM", "TYRE_PRESSURE_SYSTEM"},
		{nullptr, nullptr, "Proxy", "Proxy"},
		{nullptr, nullptr, "Proxy", "Proxy"}
	}
};
static StructCanSignal TargetGear_VDCM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "TargetGear_VDCM"},
		{nullptr, nullptr, nullptr, "VDCM_PWT2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Tcase2WD_Stat_signals[] = {
	{
		{"Tcase2WD_Stat", "Tcase2WD_Stat", nullptr, nullptr},
		{"DTCM_B1", "GW_C_I_14", nullptr, nullptr},
		{"C", "BH", nullptr, nullptr}
	}
};
static StructCanSignal Tcase4Lock_signals[] = {
	{
		{"Tcase4Lock", "Tcase4Lock", nullptr, nullptr},
		{"DTCM_B1", "GW_C_I_14", nullptr, nullptr},
		{"C", "BH", nullptr, nullptr}
	}
};
static StructCanSignal Tcase4Low_signals[] = {
	{
		{"Tcase4Low", "Tcase4Low", "TerSt_SWITCH2", "TerSt_SWITCH2"},
		{"DTCM_B1", "DTCM_B1", "DRIVETRAIN2", "DRIVETRAIN_FD_2"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal TcaseAWD_signals[] = {
	{
		{"TcaseAWD", "TcaseAWD", nullptr, nullptr},
		{"DTCM_B1", "GW_C_I_14", nullptr, nullptr},
		{"C", "BH", nullptr, nullptr}
	}
};
static StructCanSignal TcaseLampStatus_signals[] = {
	{
		{"TCASE_SRV_RQ", "TCASE_SRV_RQ", "CCMFailSts", "CCMFailSts"},
		{"DTCM_B1", "DTCM_B1", "DRIVETRAIN1", "DRIVETRAIN_FD_1"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal TcaseNtrlStat_signals[] = {
	{
		{"TcaseNtrlStat", "TcaseNtrlStat", "TerSt_SWITCH1", "TerSt_SWITCH1"},
		{"DTCM_B1", "DTCM_B1", "DRIVETRAIN2", "DRIVETRAIN_FD_2"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal TemperatureUnit_signals[] = {
	{
		{"TemperatureUnit", "TemperatureUnit", "TemperatureUnit", "Temp_Unit"},
		{"GW_LIN_C_I2", "GW_LIN_C_I2", "IPC_VEHICLE_SETUP", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal TerAWD_DrvMd_CfgSts_signals[] = {
	{
		{"TerAWD_DrvMd_CfgSts", nullptr, nullptr, nullptr},
		{"CBC_I6", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal TerrainModeStat_ECM_signals[] = {
	{
		{"TerMdStat", "TerrainModeStat_ECM", "TerrainModeStat_ECM", "TerrainModeStat_ECM"},
		{"GW_C_I_11", "CBC_I4", "ENGINE15", "ENGINE_FD_6"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal TerrainModeStat_VDCM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "TerrainModeStat_VDCM"},
		{nullptr, nullptr, nullptr, "VDCM_PWT2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Terrain_HMI_Rq_ECM_signals[] = {
	{
		{nullptr, nullptr, "Terrain_HMI_Rq_ECM", "Terrain_HMI_Rq_ECM"},
		{nullptr, nullptr, "ENGINE15", "ENGINE_FD_6"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal TimeAttackSts_signals[] = {
	{
		{nullptr, nullptr, nullptr, "TimeAttackSts"},
		{nullptr, nullptr, nullptr, "IPC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal TimeAttack_Req_signals[] = {
	{
		{nullptr, nullptr, nullptr, "TimeAttack_Req"},
		{nullptr, nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal TimeToCharge_signals[] = {
	{
		{nullptr, nullptr, nullptr, "TimeToCharge"},
		{nullptr, nullptr, nullptr, "TELEMATIC_FD_15"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal TireFL_signals[] = {
	{
		{"Tire_FL", "TireFL", "InflationState_LHF_Tyre", "InflationState_LHF_Tyre"},
		{"TPM_A2", "TPM_A1", "STATUS_CCAN6", "RFHUB_FD_3"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal TireFL_240_signals[] = {
	{
		{nullptr, nullptr, "InflationState_LHF_Tyre1", "InflationState_LHF_Tyre"},
		{nullptr, nullptr, "STATUS_CCAN13", "RFHUB_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal TireFR_signals[] = {
	{
		{"Tire_FR", "TireFR", "InflationState_RHF_Tyre", "InflationState_RHF_Tyre"},
		{"TPM_A2", "TPM_A1", "STATUS_CCAN6", "RFHUB_FD_3"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal TireFR_240_signals[] = {
	{
		{nullptr, nullptr, "InflationState_RHF_Tyre1", "InflationState_RHF_Tyre"},
		{nullptr, nullptr, "STATUS_CCAN13", "RFHUB_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal TirePressFL_signals[] = {
	{
		{"TirePrssFL", "TirePressFL", "PressureValue_LHF_Tyre", "PressureValue_LHF_Tyre"},
		{"TPM_A2", "TPM_A1", "STATUS_TPM1", "RFHUB_FD_3"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal TirePressFL_240_signals[] = {
	{
		{nullptr, nullptr, "PressureValue_LHF_Tyre", "PressureValue_LHF_Tyre"},
		{nullptr, nullptr, "STATUS_CCAN13", "RFHUB_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal TirePressFR_signals[] = {
	{
		{"TirePrssFR", "TirePressFR", "PressureValue_RHF_Tyre", "PressureValue_RHF_Tyre"},
		{"TPM_A2", "TPM_A1", "STATUS_TPM1", "RFHUB_FD_3"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal TirePressFR_240_signals[] = {
	{
		{nullptr, nullptr, "PressureValue_RHF_Tyre", "PressureValue_RHF_Tyre"},
		{nullptr, nullptr, "STATUS_CCAN13", "RFHUB_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal TirePressRL_signals[] = {
	{
		{"TirePrssRL", "TirePressRL", "PressureValue_LHR_Tyre", "PressureValue_LHR_Tyre"},
		{"TPM_A2", "TPM_A1", "STATUS_TPM1", "RFHUB_FD_3"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal TirePressRL_240_signals[] = {
	{
		{nullptr, nullptr, "PressureValue_LHR_Tyre", "PressureValue_LHR_Tyre"},
		{nullptr, nullptr, "STATUS_CCAN13", "RFHUB_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal TirePressRR_signals[] = {
	{
		{"TirePrssRR", "TirePressRR", "PressureValue_RHR_Tyre", "PressureValue_RHR_Tyre"},
		{"TPM_A2", "TPM_A1", "STATUS_TPM1", "RFHUB_FD_3"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal TirePressRR_240_signals[] = {
	{
		{nullptr, nullptr, "PressureValue_RHR_Tyre", "PressureValue_RHR_Tyre"},
		{nullptr, nullptr, "STATUS_CCAN13", "RFHUB_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal TirePressSpr_signals[] = {
	{
		{"TirePressSpr", "TirePressSpr", nullptr, nullptr},
		{"TPM_A1", "TPM_A1", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal TireRL_signals[] = {
	{
		{"Tire_RL", "TireRL", "InflationState_LHR_Tyre", "InflationState_LHR_Tyre"},
		{"TPM_A2", "TPM_A1", "STATUS_CCAN6", "RFHUB_FD_3"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal TireRL_240_signals[] = {
	{
		{nullptr, nullptr, "InflationState_LHR_Tyre1", "InflationState_LHR_Tyre"},
		{nullptr, nullptr, "STATUS_CCAN13", "RFHUB_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal TireRR_signals[] = {
	{
		{"Tire_RR", "TireRR", "InflationState_RHR_Tyre", "InflationState_RHR_Tyre"},
		{"TPM_A2", "TPM_A1", "STATUS_CCAN6", "RFHUB_FD_3"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal TireRR_240_signals[] = {
	{
		{nullptr, nullptr, "InflationState_RHR_Tyre1", "InflationState_RHR_Tyre"},
		{nullptr, nullptr, "STATUS_CCAN13", "RFHUB_FD_3"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal TireSpr_signals[] = {
	{
		{"TireSpr", "TireSpr", nullptr, nullptr},
		{"TPM_A1", "TPM_A1", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal Tire_Pressure_Stat_signals[] = {
	{
		{"TIRE_PRESSURE_STAT", "TIRE_PRESSURE_STAT", "TIRE_PRESSURE_STAT", "TIRE_PRESSURE_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "TIRE_PRESSURE_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal TonneauFailSts_signals[] = {
	{
		{nullptr, nullptr, "TonneauFailSts", "TonneauFailSts"},
		{nullptr, nullptr, "PTCM_1", "PTCM_1"},
		{nullptr, nullptr, "BH", "BH2"}
	}
};
static StructCanSignal TonneauSts_signals[] = {
	{
		{nullptr, nullptr, "TonneauSts", "TonneauSts"},
		{nullptr, nullptr, "PTCM_1", "PTCM_1"},
		{nullptr, nullptr, "BH", "BH2"}
	}
};
static StructCanSignal Torque_signals[] = {
	{
		{"EngTrqStatic", "EngTrqStatic", "EngineTorque", "EngineFrictionTorque_W"},
		{"ECM_A1", "ECM_A1", "ENGINE4", "ENGINE_FD_2"},
		{"C", "C", "C1", "FD8"}
	},
	{
		{"EngTrqStatic", "EngTrqStatic", nullptr, nullptr},
		{"GW_C1", "GW_C1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal TorqueUnit_signals[] = {
	{
		{"TorqueUnit", "TorqueUnit", "TorqueUnit", "Torque_Unit"},
		{"GW_LIN_C_I2", "GW_LIN_C_I2", "IPC_VEHICLE_SETUP3", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Torque_DT_signals[] = {
	{
		{"EngTrqStatic", "EngTrqStatic", "EngineTorque", nullptr},
		{"ECM_A1", "GW_C1", "ENGINE4", nullptr},
		{"C2", "BH", "C1", nullptr}
	}
};
static StructCanSignal Torque_Stat_signals[] = {
	{
		{"TORQUE_STAT", "TORQUE_STAT", "TORQUE_STAT", "TORQUE_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS2", "IPC_FD_3"},
		{"BH", "BH", "BH", "FD8"}
	},
	{
		{nullptr, "TORQUE_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal Torque_Vectoring_Sel_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Torque_Vectoring_Sel"},
		{nullptr, nullptr, nullptr, "IPC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Torque_Vectoring_Sel_Req_signals[] = {
	{
		{nullptr, nullptr, nullptr, "Torque_Vectoring_Sel_Req"},
		{nullptr, nullptr, nullptr, "TELEMATIC_VEHICLE_SETUP"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal Total_Range_signals[] = {
	{
		{"Total_Range", "Total_Range", nullptr, "Total_Range"},
		{"GW_LIN_C_I5", "GW_LIN_C_I5", nullptr, "IPC_FD_13"},
		{"BH", "BH", nullptr, "FD8"}
	},
	{
		{"Total_Range", "Total_Range", nullptr, nullptr},
		{"IC_A5", "IC_A5", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal TrailerBrake_signals[] = {
	{
		{"ITBM_OP_PWR", "ITBM_OP_PWR", nullptr, "ITBM_OP_PWR"},
		{"ITBM_A1", "ITBM_A1", nullptr, "BCM_FD_29"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrailerConnectedSts_signals[] = {
	{
		{"TrailerConnectedSts", "TrailerConnectedSts", "TrailerConnectionSts", "TrailerConnectionSts"},
		{"TGWM_A1", "TGWM_A1", "STATUS_TTM", "STATUS_TTM"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal TrailerLightCheck_signals[] = {
	{
		{"TrlrLgtChkReq", "TrlrLgtChkReq", nullptr, "UCONREQ_TBM_TrailerLightCheck"},
		{"IC_A5", "IC_A5", nullptr, "TBM_FD_1"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrailerNumber_signals[] = {
	{
		{"SelTrlrNum", "SelTrlrNum", nullptr, "SelTrlrNum"},
		{"ITBM_A2", "ITBM_A2", nullptr, "BCM_FD_29"},
		{"C", "C", nullptr, "FD8"}
	},
	{
		{"SelTrlrNum", "SelTrlrNum", nullptr, nullptr},
		{"ITBM_A2", "ITBM_A2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal TrailerStyle_signals[] = {
	{
		{"SelTrlrStyle", "SelTrlrStyle", nullptr, "SelTrlrStyle"},
		{"ITBM_A2", "ITBM_A2", nullptr, "BCM_FD_29"},
		{"C", "C", nullptr, "FD8"}
	},
	{
		{"SelTrlrStyle", "SelTrlrStyle", nullptr, nullptr},
		{"ITBM_A2", "ITBM_A2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal TrailerTirePress1_signals[] = {
	{
		{"TrailerTirePress1", "TrailerTirePress1", nullptr, "TrailerTirePress1"},
		{"TPM_A4", "TPM_A4", nullptr, "TPM_A4"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrailerTirePress10_signals[] = {
	{
		{"TrailerTirePress10", "TrailerTirePress10", nullptr, "TrailerTirePress10"},
		{"TPM_A5", "TPM_A5", nullptr, "TPM_A5"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrailerTirePress11_signals[] = {
	{
		{"TrailerTirePress11", "TrailerTirePress11", nullptr, "TrailerTirePress11"},
		{"TPM_A5", "TPM_A5", nullptr, "TPM_A5"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrailerTirePress12_signals[] = {
	{
		{"TrailerTirePress12", "TrailerTirePress12", nullptr, "TrailerTirePress12"},
		{"TPM_A5", "TPM_A5", nullptr, "TPM_A5"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrailerTirePress2_signals[] = {
	{
		{"TrailerTirePress2", "TrailerTirePress2", nullptr, "TrailerTirePress2"},
		{"TPM_A4", "TPM_A4", nullptr, "TPM_A4"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrailerTirePress3_signals[] = {
	{
		{"TrailerTirePress3", "TrailerTirePress3", nullptr, "TrailerTirePress3"},
		{"TPM_A4", "TPM_A4", nullptr, "TPM_A4"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrailerTirePress4_signals[] = {
	{
		{"TrailerTirePress4", "TrailerTirePress4", nullptr, "TrailerTirePress4"},
		{"TPM_A4", "TPM_A4", nullptr, "TPM_A4"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrailerTirePress5_signals[] = {
	{
		{"TrailerTirePress5", "TrailerTirePress5", nullptr, "TrailerTirePress5"},
		{"TPM_A4", "TPM_A4", nullptr, "TPM_A4"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrailerTirePress6_signals[] = {
	{
		{"TrailerTirePress6", "TrailerTirePress6", nullptr, "TrailerTirePress6"},
		{"TPM_A4", "TPM_A4", nullptr, "TPM_A4"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrailerTirePress7_signals[] = {
	{
		{"TrailerTirePress7", "TrailerTirePress7", nullptr, "TrailerTirePress7"},
		{"TPM_A5", "TPM_A5", nullptr, "TPM_A5"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrailerTirePress8_signals[] = {
	{
		{"TrailerTirePress8", "TrailerTirePress8", nullptr, "TrailerTirePress8"},
		{"TPM_A5", "TPM_A5", nullptr, "TPM_A5"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrailerTirePress9_signals[] = {
	{
		{"TrailerTirePress9", "TrailerTirePress9", nullptr, "TrailerTirePress9"},
		{"TPM_A5", "TPM_A5", nullptr, "TPM_A5"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal Trailer_Configured_signals[] = {
	{
		{"Trailer_Configured", "Trailer_Configured", nullptr, "Trailer_Configured"},
		{"TPM_A6", "TPM_A6", nullptr, "TPM_A6"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal Trailer_Not_Configured_signals[] = {
	{
		{"Trailer_Not_Configured", "Trailer_Not_Configured", nullptr, "Trailer_Not_Configured"},
		{"TPM_A6", "TPM_A6", nullptr, "TPM_A6"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal TransOverTemp_signals[] = {
	{
		{"TxTemp_Excess", "TxTemp_Excess", "OilTemperatureSts", "OilTemperatureSts"},
		{"TRNS_STAT2", "TRNS_STAT2", "TRANSM2", "TRANSM_FD_4"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal Trans_DrvMd_CfgSts_signals[] = {
	{
		{"Trans_DrvMd_CfgSts", "Trans_DrvMd_CfgSts_ECM", nullptr, nullptr},
		{"CBC_I6", "ECM_B13", nullptr, nullptr},
		{"BH", "C", nullptr, nullptr}
	}
};
static StructCanSignal Trans_Trq_Ratio_signals[] = {
	{
		{"Trans_Trq_Ratio", "Trans_Trq_Ratio", "TorqueAmpTransmission", "TorqueAmpTransmission"},
		{"TCM_ENG_TRQ", "TCM_ENG_TRQ", "TRANSM1", "TRANSM_FD_1"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal TransmissionFailSts_VDCM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "TransmissionFailSts_VDCM"},
		{nullptr, nullptr, nullptr, "VDCM_PWT2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal TransmissionTemperatureFailSts_signals[] = {
	{
		{nullptr, nullptr, "TransmissionTemperatureFailSts", nullptr},
		{nullptr, nullptr, "TRANSM_MOT2", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};
static StructCanSignal TransmissionType_signals[] = {
	{
		{"TRANS_TYPE", "TRANS_TYPE", "ShiftModeSts", "ShiftModeSts"},
		{"ENG_CFG", "ENG_CFG", "STATUS_CCAN3", "TRANSM_FD_4"},
		{"C", "C", "BH", "FD8"}
	}
};
static StructCanSignal TransmissionWarnings_VDCM_signals[] = {
	{
		{nullptr, nullptr, nullptr, "TransmissionWarnings_VDCM"},
		{nullptr, nullptr, nullptr, "VDCM_PWT2"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal TravelDistance_signals[] = {
	{
		{nullptr, nullptr, "TravelDistance", "TravelDistance"},
		{nullptr, nullptr, "STATUS_CCAN2", "BRAKE_FD_4"},
		{nullptr, nullptr, "BH", "FD8"}
	}
};
static StructCanSignal TrboBstPress_signals[] = {
	{
		{"TrboBstPress", "TrboBstPress", nullptr, nullptr},
		{"ECM_DIESEL2", "ECM_DIESEL2", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal TrlTPMSetPress_signals[] = {
	{
		{"TrlTPMSetPress", "TrlTPMSetPress", nullptr, "TrlTPMSetPress"},
		{"Radio_A4", "Radio_A4", nullptr, "Radio_A4"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal TrlTPMSetPress_TTPM_signals[] = {
	{
		{"TrlTPMSetPress_TTPM", "TrlTPMSetPress_TTPM", nullptr, "TrlTPMSetPress_TTPM"},
		{"TPM_A6", "TPM_A6", nullptr, "TPM_A6"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal TrlTire10Stat_signals[] = {
	{
		{"TrlTire10_Stat", "TrlTire10_Stat", nullptr, "TrlTire10_Stat"},
		{"TPM_A5", "TPM_A5", nullptr, "TPM_A5"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrlTire11Stat_signals[] = {
	{
		{"TrlTire11_Stat", "TrlTire11_Stat", nullptr, "TrlTire11_Stat"},
		{"TPM_A5", "TPM_A5", nullptr, "TPM_A5"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrlTire12Stat_signals[] = {
	{
		{"TrlTire12_Stat", "TrlTire12_Stat", nullptr, "TrlTire12_Stat"},
		{"TPM_A5", "TPM_A5", nullptr, "TPM_A5"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrlTire1Stat_signals[] = {
	{
		{"TrlTire1_Stat", "TrlTire1_Stat", nullptr, "TrlTire1_Stat"},
		{"TPM_A4", "TPM_A4", nullptr, "TPM_A4"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrlTire2Stat_signals[] = {
	{
		{"TrlTire2_Stat", "TrlTire2_Stat", nullptr, "TrlTire2_Stat"},
		{"TPM_A4", "TPM_A4", nullptr, "TPM_A4"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrlTire3Stat_signals[] = {
	{
		{"TrlTire3_Stat", "TrlTire3_Stat", nullptr, "TrlTire3_Stat"},
		{"TPM_A4", "TPM_A4", nullptr, "TPM_A4"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrlTire4Stat_signals[] = {
	{
		{"TrlTire4_Stat", "TrlTire4_Stat", nullptr, "TrlTire4_Stat"},
		{"TPM_A4", "TPM_A4", nullptr, "TPM_A4"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrlTire5Stat_signals[] = {
	{
		{"TrlTire5_Stat", "TrlTire5_Stat", nullptr, "TrlTire5_Stat"},
		{"TPM_A4", "TPM_A4", nullptr, "TPM_A4"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrlTire6Stat_signals[] = {
	{
		{"TrlTire6_Stat", "TrlTire6_Stat", nullptr, "TrlTire6_Stat"},
		{"TPM_A4", "TPM_A4", nullptr, "TPM_A4"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrlTire7Stat_signals[] = {
	{
		{"TrlTire7_Stat", "TrlTire7_Stat", nullptr, "TrlTire7_Stat"},
		{"TPM_A5", "TPM_A5", nullptr, "TPM_A5"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrlTire8Stat_signals[] = {
	{
		{"TrlTire8_Stat", "TrlTire8_Stat", nullptr, "TrlTire8_Stat"},
		{"TPM_A5", "TPM_A5", nullptr, "TPM_A5"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrlTire9Stat_signals[] = {
	{
		{"TrlTire9_Stat", "TrlTire9_Stat", nullptr, "TrlTire9_Stat"},
		{"TPM_A5", "TPM_A5", nullptr, "TPM_A5"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrlrLgtChkSts_signals[] = {
	{
		{"TrlrLgtChkSts", "TrlrLgtChkSts", nullptr, "Trailer_Light_Check_Status"},
		{"CBC_PT10", "CBC_PT10", nullptr, "BCM_FD_29"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal TrlrStyle_1_signals[] = {
	{
		{"TrlrStyle_1", "TrlrStyle_1", nullptr, "TrlrStyle_1"},
		{"ITBM_A2", "ITBM_A2", nullptr, "BCM_FD_29"},
		{"C", "C", nullptr, "FD8"}
	},
	{
		{"TrlrStyle_1", "TrlrStyle_1", nullptr, nullptr},
		{"ITBM_A2", "ITBM_A2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal TrlrStyle_2_signals[] = {
	{
		{"TrlrStyle_2", "TrlrStyle_2", nullptr, "TrlrStyle_2"},
		{"ITBM_A2", "ITBM_A2", nullptr, "BCM_FD_29"},
		{"C", "C", nullptr, "FD8"}
	},
	{
		{"TrlrStyle_2", "TrlrStyle_2", nullptr, nullptr},
		{"ITBM_A2", "ITBM_A2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal TrlrStyle_3_signals[] = {
	{
		{"TrlrStyle_3", "TrlrStyle_3", nullptr, "TrlrStyle_3"},
		{"ITBM_A2", "ITBM_A2", nullptr, "BCM_FD_29"},
		{"C", "C", nullptr, "FD8"}
	},
	{
		{"TrlrStyle_3", "TrlrStyle_3", nullptr, nullptr},
		{"ITBM_A2", "ITBM_A2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal TrlrStyle_4_signals[] = {
	{
		{"TrlrStyle_4", "TrlrStyle_4", nullptr, "TrlrStyle_4"},
		{"ITBM_A2", "ITBM_A2", nullptr, "BCM_FD_29"},
		{"C", "C", nullptr, "FD8"}
	},
	{
		{"TrlrStyle_4", "TrlrStyle_4", nullptr, nullptr},
		{"ITBM_A2", "ITBM_A2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal TrlrTripDist_signals[] = {
	{
		{"TrlrTripDist", "TrlrTripDist", nullptr, "TrlrTripDist"},
		{"ITBM_A2", "ITBM_A2", nullptr, "BCM_FD_29"},
		{"C", "C ", nullptr, "FD8"}
	}
};
static StructCanSignal TrnsLampStat_signals[] = {
	{
		{"MIL_OnRq_TCM", "MIL_OnRq_TCM", "EMSFailSts", "EMSFailSts"},
		{"TRNS_STAT2", "TRNS_STAT2", "STATUS_ECM", "ENGINE_FD_7"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal Trns_DrvMdReq_signals[] = {
	{
		{"Trns_DrvMdReq", "Trns_DrvMdReq", nullptr, nullptr},
		{"Radio_A2", "Radio_A2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal TurnIndLvr_Stat_signals[] = {
	{
		{"TurnIndLvr_Stat", "TurnIndLvr_Stat", "TurnIndicatorSts", "TurnIndLvr_Stat"},
		{"StW_Actn_Rq", "StW_Actn_Rq", "BCM_COMMAND", "STEERING_COLUMN"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal TurnInd_LT_ON_signals[] = {
	{
		{"TurnInd_LT_ON", "TurnInd_LT_ON", "LHTurnSignalSts", "LHTurnSignalSts"},
		{"CBC_PT1", "CBC_I1", "EXTERNAL_LIGHTS", "BCM_FD_9"},
		{"BH", "BH", "BH", "FD8"}
	},
	{
		{"TurnInd_LT_ON", nullptr, nullptr, nullptr},
		{"CBC_I1", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal TurnInd_RT_ON_signals[] = {
	{
		{"TurnInd_RT_ON", "TurnInd_RT_ON", "RHTurnSignalSts", "RHTurnSignalSts"},
		{"CBC_PT1", "CBC_I1", "EXTERNAL_LIGHTS", "BCM_FD_9"},
		{"BH", "BH", "BH", "FD8"}
	},
	{
		{"TurnInd_RT_ON", nullptr, nullptr, nullptr},
		{"CBC_I1", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal UnderSteering_signals[] = {
	{
		{nullptr, nullptr, "UnderSteering", "UnderSteering"},
		{nullptr, nullptr, "BRAKE3", "BRAKE_FD_2"},
		{nullptr, nullptr, "C1", "FD8"}
	}
};
static StructCanSignal VC_ABSM_signals[] = {
	{
		{"VC_ABSM", "VC_ABSM", nullptr, nullptr},
		{"VehCfg7", "VehCfg7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_ACC_DLY_CSO_signals[] = {
	{
		{"VC_ACC_DLY_CSO", "VC_ACC_DLY_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_ACC_Type_signals[] = {
	{
		{"VC_ACC_Type", "VC_ACC_Type", "Adaptive_Cruise_Control", "Adaptive_Cruise_Control"},
		{"VehCfg7", "VehCfg7", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_AC_Prsnt_signals[] = {
	{
		{"VC_AC_Prsnt", "VC_AC_Prsnt", "CAN node 10 (ECC/ACM/MCM/MHM)", "CAN node 10 (ECC/ACM/MCM/MHM)"},
		{"VehCfg2", "VehCfg2", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_ADJ_PDL_PRSNT_signals[] = {
	{
		{"VC_ADJ_PDL_PRSNT", "VC_ADJ_PDL_PRSNT", nullptr, nullptr},
		{"VehCfg3", "VehCfg3", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_ADR_PRSNT_signals[] = {
	{
		{"VC_ADR_PRSNT", "VC_ADR_PRSNT", nullptr, nullptr},
		{"VehCfg7", "VehCfg7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_AFLS_CSO_signals[] = {
	{
		{"VC_AFLS_CSO", "VC_AFLS_CSO", "CorneringEnable", "CorneringEnable"},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VC_AIRBAG_ON_CSO_signals[] = {
	{
		{"VC_AIRBAG_ON_CSO", "VC_AIRBAG_ON_CSO", "Front_Passenger_Bag", "Front_Passenger_Bag"},
		{"VehCfgCSM2", "VehCfgCSM2", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_AMB_DMR_CSO_signals[] = {
	{
		{"VC_AMB_DMR_CSO", "VC_AMB_DMR_CSO", "AmbientLightingLevel", "AmbientLightingLevel"},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VC_AQS_Prsnt_signals[] = {
	{
		{"VC_AQS_Prsnt", "VC_AQS_Prsnt", nullptr, nullptr},
		{"VehCfg6", "VehCfg6", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_ARC_PRSNT_signals[] = {
	{
		{"VC_ARC_PRSNT", "VC_ARC_PRSNT", nullptr, nullptr},
		{"VehCfg8", "VehCfg8", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_ASCM_TJ_CSO_signals[] = {
	{
		{"VC_ASCM_TJ_CSO", "VC_ASCM_TJ_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_ASCM_WRN_CSO_signals[] = {
	{
		{"VC_ASCM_WRN_CSO", "VC_ASCM_WRN_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_AS_ERS_signals[] = {
	{
		{"VC_AS_ERS", "VC_AS_ERS", "ERS_ Autostick _Presence", "ERS_ Autostick _Presence"},
		{"VehCfg7", "VehCfg7", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_AUTO_AERO_CSO_signals[] = {
	{
		{"VC_AUTO_AERO_CSO", "VC_AUTO_AERO_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_AUTO_HB_signals[] = {
	{
		{"VC_AUTO_HB", "VC_AUTO_HB", "AHBM", "AHBM"},
		{"VehCfg1", "VehCfg1", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_AUTO_HB_CSO_signals[] = {
	{
		{"VC_AUTO_HB_CSO", "VC_AUTO_HB_CSO", "AutoHighBeamEnable", "AutoHighBeamEnable"},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VC_AUTO_HL_signals[] = {
	{
		{"VC_AUTO_HL", "VC_AUTO_HL", nullptr, nullptr},
		{"VehCfg3", "VehCfg3", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_AUTO_PRK_CSO_signals[] = {
	{
		{"VC_AUTO_PRK_CSO", "VC_AUTO_PRK_CSO", "AutoParkBrake", "AutoParkBrake"},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VC_AUTO_SS_CSO_signals[] = {
	{
		{"VC_AUTO_SS_CSO", "VC_AUTO_SS_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_AUX_SWS_CSO_signals[] = {
	{
		{"VC_AUX_SWS_CSO", "VC_AUX_SWS_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_AXLE_RATIO_signals[] = {
	{
		{"VC_AXLE_RATIO", "VC_AXLE_RATIO", "Axle_Ratio", "Axle_Ratio"},
		{"VehCfg4", "VehCfg4", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_AmbLtgPrsnt_signals[] = {
	{
		{"VC_AmbLtgPrsnt", "VC_AmbLtgPrsnt", "Ambient_Lighting_Function", "Ambient_Lighting_Function"},
		{"VehCfg5", "VehCfg5", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_AmbTempLct_signals[] = {
	{
		{"VC_AmbTempLct", "VC_AmbTempLct", nullptr, nullptr},
		{"VehCfg5", "VehCfg5", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_AnlgDrSnsr_signals[] = {
	{
		{"VC_AnlgDrSnsr", "VC_AnlgDrSnsr", nullptr, nullptr},
		{"VehCfg6", "VehCfg6", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_AutoParkPrsnt_signals[] = {
	{
		{"VC_AutoParkPrsnt", "VC_AutoParkPrsnt", nullptr, nullptr},
		{"VehCfg3", "VehCfg3", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_AxleLockerPrsnt_signals[] = {
	{
		{"VC_AxleLockerPrsnt", "VC_AxleLockerPrsnt", "Drive_Type_Variant", "Drive_Type_Variant"},
		{"VehCfg7", "VehCfg7", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_BLIND_SPOT_CSO_signals[] = {
	{
		{"VC_BLIND_SPOT_CSO", "VC_BLIND_SPOT_CSO", "BSDEnable", "BSDEnable"},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VC_BODY_STYLE_signals[] = {
	{
		{"VC_BODY_STYLE", "VC_BODY_STYLE", nullptr, nullptr},
		{"VehCfg1", "VehCfg1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_BSM_TRLR_CSO_signals[] = {
	{
		{"VC_BSM_TRLR_CSO", "VC_BSM_TRLR_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_Base_TPM_signals[] = {
	{
		{"VC_Base_TPM", "VC_Base_TPM", "TPMS_Variant", "TPMS_Variant"},
		{"VehCfg3", "VehCfg3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_Brake_Type_signals[] = {
	{
		{"VC_Brake_Type", "VC_Brake_Type", nullptr, "Brake_Type_Variant"},
		{"VehCfg7", "VehCfg7", nullptr, "Proxy"},
		{"BH", "BH", nullptr, "Proxy"}
	}
};
static StructCanSignal VC_BrkTyp_signals[] = {
	{
		{"VC_BrkTyp", "VC_BrkTyp", nullptr, "Brake_Type_Variant"},
		{"VehCfg6", "VehCfg6", nullptr, "Proxy"},
		{"BH", "BH", nullptr, "Proxy"}
	}
};
static StructCanSignal VC_CAPACITY_CSO_signals[] = {
	{
		{"VC_CAPACITY_CSO", "VC_CAPACITY_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_CHILLER_PRSNT_signals[] = {
	{
		{"VC_CHILLER_PRSNT", "VC_CHILLER_PRSNT", nullptr, nullptr},
		{"VehCfg8", "VehCfg8", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_CHMCM_Prsnt_signals[] = {
	{
		{"VC_CHMCM_Prsnt", "VC_CHMCM_Prsnt", nullptr, nullptr},
		{"VehCfg1", "VehCfg1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_CHMSL_LINE_CSO_signals[] = {
	{
		{"VC_CHMSL_LINE_CSO", "VC_CHMSL_LINE_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_CLK_DSP_CSO_signals[] = {
	{
		{"VC_CLK_DSP_CSO", "VC_CLK_DSP_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_CMP_CAL_CSO_signals[] = {
	{
		{"VC_CMP_CAL_CSO", "VC_CMP_CAL_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_CMP_DISP_signals[] = {
	{
		{"VC_CMP_DISP", "VC_CMP_DISP", "Compass_Display", "Compass_Display"},
		{"VehCfg3", "VehCfg3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_CMP_VAR_CSO_signals[] = {
	{
		{"VC_CMP_VAR_CSO", "VC_CMP_VAR_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_CMRA_GRDLNS_CSO_signals[] = {
	{
		{"VC_CMRA_GRDLNS_CSO", "VC_CMRA_GRDLNS_CSO", "DynamicGridSts", nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", "STATUS_LIN", nullptr},
		{"BH", "BH", "BH", nullptr}
	}
};
static StructCanSignal VC_CMS_signals[] = {
	{
		{"VC_CMS", "VC_CMS", nullptr, nullptr},
		{"VehCfg3", "VehCfg3", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_CONS_CSO_signals[] = {
	{
		{"VC_CONS_CSO", "VC_CONS_CSO", "ConsumptionUnit", "Consum_Unit"},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VC_COUNTRY_signals[] = {
	{
		{"VC_COUNTRY", "VC_COUNTRY", "Country_Code", "Country_Code"},
		{"VehCfg1", "VehCfg1", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_CRUISE_PRSNT_signals[] = {
	{
		{"VC_CRUISE_PRSNT", "VC_CRUISE_PRSNT", "Cruise_Control", "Cruise_Control"},
		{"VehCfg2", "VehCfg2", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_ChassisType_signals[] = {
	{
		{"VC_ChassisType", "VC_ChassisType", nullptr, nullptr},
		{"VehCfg3", "VehCfg3", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_ChildDisp_Prsnt_signals[] = {
	{
		{"VC_ChildDisp_Prsnt", "VC_ChildDisp_Prsnt", nullptr, nullptr},
		{"VehCfg5", "VehCfg5", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_DCS_CSO_signals[] = {
	{
		{"VC_DCS_CSO", "VC_DCS_CSO", "RemStNrmlStEnbl", "RemStNrmlStEnbl"},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP2", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VC_DISTANCE_CSO_signals[] = {
	{
		{"VC_DISTANCE_CSO", "VC_DISTANCE_CSO", "DistanceUnit", "Dist_Unit"},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VC_DRL_CSO_signals[] = {
	{
		{"VC_DRL_CSO", "VC_DRL_CSO", "DRLEnable", "DRLEnable"},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VC_DRVMD_Prsnt_signals[] = {
	{
		{"VC_DRVMD_Prsnt", "VC_DRVMD_Prsnt", "Drive_Modes", "Drive_Modes"},
		{"VehCfg2", "VehCfg2", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_DR_LK_CSO_signals[] = {
	{
		{"VC_DR_LK_CSO", "VC_DR_LK_CSO", "SpeedLockDoorEnable", "SpeedLockDoorEnable"},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VC_DR_UNLK_CSO_signals[] = {
	{
		{"VC_DR_UNLK_CSO", "VC_DR_UNLK_CSO", "SpeedLockDoorEnable", "SpeedLockDoorEnable"},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VC_DSBL_CLK_DISP_signals[] = {
	{
		{"VC_DSBL_CLK_DISP", "VC_DSBL_CLK_DISP", "Digital_Clock", "Digital_Clock"},
		{"VehCfg3", "VehCfg3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_DST_Present_signals[] = {
	{
		{"VC_DST_Present", "VC_DST_Present", "DST_Presence", "DST_Presence"},
		{"VehCfg7", "VehCfg7", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_DampingPrsnt_signals[] = {
	{
		{"VC_DampingPrsnt", "VC_DampingPrsnt", nullptr, nullptr},
		{"VehCfg7", "VehCfg7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_DrAlrPrsnt_signals[] = {
	{
		{"VC_DrAlrPrsnt", "VC_DrAlrPrsnt", nullptr, nullptr},
		{"VehCfg3", "VehCfg3", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_Drag_Prsnt_signals[] = {
	{
		{"VC_DRAG_PRESENT", nullptr, nullptr, nullptr},
		{"VehCfg8", nullptr, nullptr, nullptr},
		{"BH", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal VC_DualFuelSens_signals[] = {
	{
		{"VC_DualFuelSens", "VC_DualFuelSens", "Dual_Fuel_Sensor", "Dual_Fuel_Sensor"},
		{"VehCfg3", "VehCfg3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_EASY_EXIT_CSO_signals[] = {
	{
		{"VC_EASY_EXIT_CSO", "VC_EASY_EXIT_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_ECO_Indicator_signals[] = {
	{
		{"VC_ECO_Indicator", "VC_ECO_Indicator", nullptr, "ECO_Mode_Presence"},
		{"VehCfg2", "VehCfg2", nullptr, "Proxy"},
		{"BH", "BH", nullptr, "Proxy"}
	}
};
static StructCanSignal VC_ELV_Prsnt_signals[] = {
	{
		{"VC_ELV_Prsnt", "VC_ELV_Prsnt", nullptr, nullptr},
		{"VehCfg3", "VehCfg3", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_ENTRY_EXIT_CSO_signals[] = {
	{
		{"VC_ENTRY_EXIT_CSO", "VC_ENTRY_EXIT_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_EPB_ON_CSO_signals[] = {
	{
		{"VC_EPB_ON_CSO", "VC_EPB_ON_CSO", "Electronic_Brake_System_Type_Variant", "Electronic_Brake_System_Type_Variant"},
		{"VehCfgCSM2", "VehCfgCSM2", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_EPB_SERV_CSO_signals[] = {
	{
		{"VC_EPB_SERV_CSO", "VC_EPB_SERV_CSO", "EPB_MaintenanceMode", "EPB_MaintenanceMode"},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP2", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VC_EPS_CSO_signals[] = {
	{
		{"VC_EPS_CSO", "VC_EPS_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_ESAVE_CSO_signals[] = {
	{
		{"VC_ESAVE_CSO", "VC_ESAVE_CSO", "eSave_Menu", "eSave_Menu"},
		{"VehCfgCSM3", "VehCfgCSM3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_ESCDrvMd_Prsnt_signals[] = {
	{
		{"VC_ESCDrvMd_Prsnt", "VC_ESCDrvMd_Prsnt", nullptr, nullptr},
		{"VehCfg2", "VehCfg2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_ESCL_PRSNT_signals[] = {
	{
		{"VC_ESCL_PRSNT", "VC_ESCL_PRSNT", nullptr, nullptr},
		{"VehCfg3", "VehCfg3", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_EmodePrsnt_signals[] = {
	{
		{"VC_EmodePrsnt", "VC_EmodePrsnt", "Advanced_Driver_Program_Kind_Button ", "Advanced_Driver_Program_Kind_Button"},
		{"VehCfg1", "VehCfg1", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_EngPowerDrvMd_Prsnt_signals[] = {
	{
		{"VC_EngPowerDrvMd_Prsnt", "VC_EngPowerDrvMd_Prsnt", nullptr, "Advanced_Driver_Program_Kind_Button"},
		{"VehCfg2", "VehCfg2", nullptr, "Proxy"},
		{"BH", "BH", nullptr, "Proxy"}
	}
};
static StructCanSignal VC_FCW_signals[] = {
	{
		{"VC_FCW", "VC_FCW", "Forward_Collision_Mitigation", "Forward_Collision_Mitigation"},
		{"VehCfg3", "VehCfg3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_FCW_BRK_CSO_signals[] = {
	{
		{"VC_FCW_BRK_CSO", "VC_FCW_BRK_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_FCW_CSO_signals[] = {
	{
		{"VC_FCW_CSO", "VC_FCW_CSO", "FSFCWPlusSetting", "FSFCWPlusSetting"},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP2", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VC_FCW_SW_CSO_signals[] = {
	{
		{"VC_FCW_SW_CSO", "VC_FCW_SW_CSO", "Forward_Collision_Mitigation", "Forward_Collision_Mitigation"},
		{"VehCfgCSM2", "VehCfgCSM2", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_FG_PRSNT_signals[] = {
	{
		{"VC_FG_PRSNT", "VC_FG_PRSNT", "Flipper_Glass", nullptr},
		{"VehCfg2", "VehCfg2", "Proxy", nullptr},
		{"BH", "BH", "Proxy", nullptr}
	}
};
static StructCanSignal VC_FLSH_LMP_LK_CSO_signals[] = {
	{
		{"VC_FLSH_LMP_LK_CSO", "VC_FLSH_LMP_LK_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_FLSH_LMP_SLDR_CSO_signals[] = {
	{
		{"VC_FLSH_LMP_SLDR_CSO", "VC_FLSH_LMP_SLDR_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_FOBIKsafeENBL_signals[] = {
	{
		{"VC_FOBIKsafeENBL", "VC_FOBIKsafeENBL", "FOB_Safe", "FOB_Safe"},
		{"VehCfg3", "VehCfg3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_FUEL_CAP_signals[] = {
	{
		{"VC_FUEL_CAP", "VC_FUEL_CAP", "Tank_Fuel_Capacity", "Tank_Fuel_Capacity"},
		{"VehCfg3", "VehCfg3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_FUEL_SAV_CSO_signals[] = {
	{
		{"VC_FUEL_SAV_CSO", "VC_FUEL_SAV_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_FULL_SPARE_signals[] = {
	{
		{"VC_FULL_SPARE", "VC_FULL_SPARE", "TPMS_Variant", "TPMS_Variant"},
		{"VehCfg2", "VehCfg2", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_FullSpeedRange_FCW_signals[] = {
	{
		{"VC_FullSpeedRange_FCW", "VC_FullSpeedRange_FCW", "Forward_Collision_Mitigation", "Forward_Collision_Mitigation"},
		{"VehCfg7", "VehCfg7", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_Glovebox_signals[] = {
	{
		{"VC_Glovebox", "VC_Glovebox", nullptr, nullptr},
		{"VehCfg7", "VehCfg7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_HANDS_FREE_LFT_CSO_signals[] = {
	{
		{"VC_HANDS_FREE_LFT_CSO", "VC_HANDS_FREE_LFT_CSO", "Key_Less_Go", "Key_Less_Go"},
		{"VehCfgCSM2", "VehCfgCSM2", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_HANDS_FREE_SLDR_CSO_signals[] = {
	{
		{"VC_HANDS_FREE_SLDR_CSO", "VC_HANDS_FREE_SLDR_CSO", "Key_Less_Go", "Key_Less_Go"},
		{"VehCfgCSM2", "VehCfgCSM2", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_HDC_Prsnt_signals[] = {
	{
		{"VC_HDC_Prsnt", "VC_HDC_Prsnt", "Hill_Descendent_Control", "Hill_Descendent_Control"},
		{"VehCfg1", "VehCfg1", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_HID_HL_signals[] = {
	{
		{"VC_HID_HL", "VC_HID_HL", nullptr, nullptr},
		{"VehCfg3", "VehCfg3", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_HL_DRP_CSO_signals[] = {
	{
		{"VC_HL_DRP_CSO", "VC_HL_DRP_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_HL_OFF_DLY_CSO_signals[] = {
	{
		{"VC_HL_OFF_DLY_CSO", "VC_HL_OFF_DLY_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_HL_WPR_CSO_signals[] = {
	{
		{"VC_HL_WPR_CSO", "VC_HL_WPR_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_HOLD_N_GO_CSO_signals[] = {
	{
		{"VC_HOLD_N_GO_CSO", "VC_HOLD_N_GO_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_HRN_RMT_LK_CSO_signals[] = {
	{
		{"VC_HRN_RMT_LK_CSO", "VC_HRN_RMT_LK_CSO", "SoundHornLock", "SoundHornLock"},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VC_HRN_RMT_LWR_CSO_signals[] = {
	{
		{"VC_HRN_RMT_LWR_CSO", "VC_HRN_RMT_LWR_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_HRN_RMT_ST_CSO_signals[] = {
	{
		{"VC_HRN_RMT_ST_CSO", "VC_HRN_RMT_ST_CSO", "SoundHornRemoteStart", "SoundHornRemoteStart"},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VC_HSA_CSO_signals[] = {
	{
		{"VC_HSA_CSO", "VC_HSA_CSO", "HHDisablingCommandSts", nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", "CLUSTER2", nullptr},
		{"BH", "BH", "C1", nullptr}
	}
};
static StructCanSignal VC_HVAC_Config_signals[] = {
	{
		{"VC_HVAC_Config", "VC_HVAC_Config", "Climate_Type", "Climate_Type"},
		{"VehCfg3", "VehCfg3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_HdRstPrsnt_signals[] = {
	{
		{"VC_HdRstPrsnt", "VC_HdRstPrsnt", nullptr, nullptr},
		{"VehCfg1", "VehCfg1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_HybridType_signals[] = {
	{
		{"VC_HybridType", "VC_HybridType", "Hybrid_Type", "Hybrid_Type"},
		{"VehCfg7", "VehCfg7", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_ILL_APPRCH_CSO_signals[] = {
	{
		{"VC_ILL_APPRCH_CSO", "VC_ILL_APPRCH_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_IntEC_MIRR_signals[] = {
	{
		{"VC_IntEC_MIRR", "VC_IntEC_MIRR", nullptr, "EC_Mirror"},
		{"VehCfg3", "VehCfg3", nullptr, "Proxy"},
		{"BH", "BH", nullptr, "Proxy"}
	}
};
static StructCanSignal VC_KG_Prsnt_signals[] = {
	{
		{"VC_KG_Prsnt", "VC_KG_Prsnt", "Key_Less_Go", "Key_Less_Go"},
		{"VehCfg3", "VehCfg3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_LDW_signals[] = {
	{
		{"VC_LDW", "VC_LDW", nullptr, "Half_HMI_Setting"},
		{"VehCfg7", "VehCfg7", nullptr, "Proxy"},
		{"BH", "BH", nullptr, "Proxy"}
	}
};
static StructCanSignal VC_LDW_ON_CSO_signals[] = {
	{
		{"VC_LDW_ON_CSO", "VC_LDW_ON_CSO", "LDW_RequestSts", nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", "CENTERSTACK1", nullptr},
		{"BH", "BH", "BH", nullptr}
	}
};
static StructCanSignal VC_LDW_TRQ_CSO_signals[] = {
	{
		{"VC_LDW_TRQ_CSO", "VC_LDW_TRQ_CSO", "LDW_Intensity", "LDW_Intensity"},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP2", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VC_LDW_WRN_CSO_signals[] = {
	{
		{"VC_LDW_WRN_CSO", "VC_LDW_WRN_CSO", "LDW_Sensibility", "LDW_Sensibility"},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP2", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VC_LGHT_RMT_LWR_CSO_signals[] = {
	{
		{"VC_LGHT_RMT_LWR_CSO", "VC_LGHT_RMT_LWR_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_LHD_RHD_signals[] = {
	{
		{"VC_LHD_RHD", "VC_LHD_RHD", "Driver_Side", "Driver_Side"},
		{"VehCfg1", "VehCfg1", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_LUCI_PRSNT_signals[] = {
	{
		{"VC_LUCI_PRSNT", "VC_LUCI_PRSNT", nullptr, nullptr},
		{"VehCfg5", "VehCfg5", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_LgtLdPressFtTr_signals[] = {
	{
		{"VC_LgtLdPressFtTr", "VC_LgtLdPressFtTr", nullptr, nullptr},
		{"VehCfg2", "VehCfg2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_LgtLdPressRrTr_signals[] = {
	{
		{"VC_LgtLdPressRrTr", "VC_LgtLdPressRrTr", nullptr, nullptr},
		{"VehCfg2", "VehCfg2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_Liftgate_Trunk_signals[] = {
	{
		{"VC_Liftgate_Trunk", "VC_Liftgate_Trunk", "Trunk_Door_Kind", "Trunk_Door_Kind"},
		{"VehCfg3", "VehCfg3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_MAX_VEH_SPD_signals[] = {
	{
		{"VC_MAX_VEH_SPD", "VC_MAX_VEH_SPD", nullptr, "Speed_Limiter_Treshold"},
		{"VehCfg1", "VehCfg1", nullptr, "Proxy"},
		{"BH", "BH", nullptr, "Proxy"}
	}
};
static StructCanSignal VC_MOC_Type_signals[] = {
	{
		{"VC_MOC_Type", "VC_MOC_Type", nullptr, nullptr},
		{"VehCfg7", "VehCfg7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_MODEL_YEAR_signals[] = {
	{
		{"VC_MODEL_YEAR", "VC_MODEL_YEAR", "Model_Year", "Model_Year"},
		{"VehCfg1", "VehCfg1", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_MaseratiMd_signals[] = {
	{
		{"VC_MaseratiMd", "VC_MaseratiMd", nullptr, nullptr},
		{"VehCfg2", "VehCfg2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_MaxLdPressFtTr_signals[] = {
	{
		{"VC_MaxLdPressFtTr", "VC_MaxLdPressFtTr", nullptr, "FtTrPlacardPress"},
		{"VehCfg2", "VehCfg2", nullptr, "GW_B_4"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal VC_MaxLdPressRrTr_signals[] = {
	{
		{"VC_MaxLdPressRrTr", "VC_MaxLdPressRrTr", nullptr, "RrTrPlacardPress"},
		{"VehCfg2", "VehCfg2", nullptr, "GW_B_4"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal VC_MemoryDRVMD_Prsnt_signals[] = {
	{
		{"VC_MemoryDRVMD_Prsnt", "VC_MemoryDRVMD_Prsnt", nullptr, nullptr},
		{"VehCfg2", "VehCfg2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_NAV_TRN_CSO_signals[] = {
	{
		{"VC_NAV_TRN_CSO", "VC_NAV_TRN_CSO", "Nav_Repetition", "Nav_Repetition"},
		{"VehCfgCSM1", "VehCfgCSM1", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_NonReg_TPIS_signals[] = {
	{
		{"VC_NonReg_TPIS", "VC_NonReg_TPIS", nullptr, nullptr},
		{"VehCfg5", "VehCfg5", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_OFFRoadModePrsnt_signals[] = {
	{
		{"VC_OFFRoadModePrsnt", "VC_OFFRoadModePrsnt", nullptr, nullptr},
		{"VehCfg8", "VehCfg8", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_OFFroad_Camera_signals[] = {
	{
		{"VC_OFFroad_Camera", "VC_OFFroad_Camera", nullptr, nullptr},
		{"VehCfg8", "VehCfg8", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_OffRoad_signals[] = {
	{
		{"VC_OffRoad", "VC_OffRoad", "Terrain_Selector_Modes", "Terrain_Selector_Modes"},
		{"VehCfg2", "VehCfg2", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_OffRoadPg_signals[] = {
	{
		{"VC_OffRoadPg", "VC_OffRoadPg", "Off_Road_Pages", "Off_Road_Pages"},
		{"VehCfg5", "VehCfg5", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_PADDLE_SHIFT_CSO_signals[] = {
	{
		{"VC_PADDLE_SHIFT_CSO", "VC_PADDLE_SHIFT_CSO", "Gear_Box_Paddles", "Gear_Box_Paddles"},
		{"VehCfgCSM2", "VehCfgCSM2", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_PADS_Prsnt_signals[] = {
	{
		{"VC_PADS_Prsnt", "VC_PADS_Prsnt", nullptr, nullptr},
		{"VehCfg2", "VehCfg2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_PBTyp_signals[] = {
	{
		{"VC_PBTyp", "VC_PBTyp", "Parking_Brake_Type", "Parking_Brake_Type"},
		{"VehCfg7", "VehCfg7", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_PCS_CSO_signals[] = {
	{
		{"VC_PCS_CSO", "VC_PCS_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_PDDL_PRSNT_signals[] = {
	{
		{"VC_PDDL_PRSNT", "VC_PDDL_PRSNT", "Gear_Box_Paddles", "Gear_Box_Paddles"},
		{"VehCfg3", "VehCfg3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_PER_SHFT_ENBL_CSO_signals[] = {
	{
		{"VC_PER_SHFT_ENBL_CSO", "VC_PER_SHFT_ENBL_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_PER_SHFT_RPM_CSO_signals[] = {
	{
		{"VC_PER_SHFT_RPM_CSO", "VC_PER_SHFT_RPM_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_PE_CSO_signals[] = {
	{
		{"VC_PE_CSO", "VC_PE_CSO", "PassiveEntry", "PassiveEntry"},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VC_PE_Prsnt_signals[] = {
	{
		{"VC_PE_Prsnt", "VC_PE_Prsnt", "Passive_Entry", "Passive_Entry"},
		{"VehCfg3", "VehCfg3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_PLG_CHM_CSO_signals[] = {
	{
		{"VC_PLG_CHM_CSO", "VC_PLG_CHM_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_POLICE_signals[] = {
	{
		{"VC_POLICE", "VC_POLICE", nullptr, nullptr},
		{"VehCfg3", "VehCfg3", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_POLICE_PE_CSO_signals[] = {
	{
		{"VC_POLICE_PE_CSO", "VC_POLICE_PE_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_POWER_CSO_signals[] = {
	{
		{"VC_POWER_CSO", "VC_POWER_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_PPPA_Prsnt_signals[] = {
	{
		{"VC_PPPA_Prsnt", "VC_PPPA_Prsnt", "Semi_Automatic_Parking_System", "Semi_Automatic_Parking_System"},
		{"VehCfg5", "VehCfg5", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_PP_Prsnt_signals[] = {
	{
		{"VC_PP_Prsnt", "VC_PP_Prsnt", nullptr, nullptr},
		{"VehCfg1", "VehCfg1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_PRESSURE_CSO_signals[] = {
	{
		{"VC_PRESSURE_CSO", "VC_PRESSURE_CSO", "TyrePressureUnit", nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP2", nullptr},
		{"BH", "BH", "BH", nullptr}
	}
};
static StructCanSignal VC_PRK_ASST_TYPE_CSO_signals[] = {
	{
		{"VC_PRK_ASST_TYPE_CSO", "VC_PRK_ASST_TYPE_CSO", "Park_With_Stop", "Park_with_Stop"},
		{"VehCfgCSM2", "VehCfgCSM2", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_PRK_AST_BRK_CSO_signals[] = {
	{
		{"VC_PRK_AST_BRK_CSO", "VC_PRK_AST_BRK_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_PRK_AST_CSO_signals[] = {
	{
		{"VC_PRK_AST_CSO", "VC_PRK_AST_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_PRK_FT_VOL_CSO_signals[] = {
	{
		{"VC_PRK_FT_VOL_CSO", "VC_PRK_FT_VOL_CSO", "PamChimeVolumeFront", "PamChimeVolumeFront"},
		{"VehCfgCSM1", "VehCfgCSM1", "IPC_VEHICLE_SETUP", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal VC_PRK_RR_VOL_CSO_signals[] = {
	{
		{"VC_PRK_RR_VOL_CSO", "VC_PRK_RR_VOL_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_PTO_CSO_signals[] = {
	{
		{"VC_PTO_CSO", "VC_PTO_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_PTS_Config_signals[] = {
	{
		{"VC_PTS_Config", "VC_PTS_Config", "PAM_Configuration", "PAM_Configuration"},
		{"VehCfg1", "VehCfg1", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_PTS_DispTyp_signals[] = {
	{
		{"VC_PTS_DispTyp", "VC_PTS_DispTyp", nullptr, nullptr},
		{"VehCfg1", "VehCfg1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_PWR_FLD_MRR_CSO_signals[] = {
	{
		{"VC_PWR_FLD_MRR_CSO", "VC_PWR_FLD_MRR_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_PWR_LFT_GT_signals[] = {
	{
		{"VC_PWR_LFT_GT", "VC_PWR_LFT_GT", "CAN node 69 (PLGM)", "CAN node 69 (PLGM)"},
		{"VehCfg3", "VehCfg3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_PWR_LT_SLDR_signals[] = {
	{
		{"VC_PWR_LT_SLDR", "VC_PWR_LT_SLDR", nullptr, nullptr},
		{"VehCfg3", "VehCfg3", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_PWR_RT_SLDR_signals[] = {
	{
		{"VC_PWR_RT_SLDR", "VC_PWR_RT_SLDR", nullptr, nullptr},
		{"VehCfg3", "VehCfg3", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_ParkStopPrsnt_signals[] = {
	{
		{"VC_ParkStopPrsnt", "VC_ParkStopPrsnt", "Park_With_Stop", "Park_with_Stop"},
		{"VehCfg5", "VehCfg5", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_PdlsMdPrsnt_signals[] = {
	{
		{"VC_PdlsMdPrsnt", "VC_PdlsMdPrsnt", nullptr, nullptr},
		{"VehCfg7", "VehCfg7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_Prem_TPM_signals[] = {
	{
		{"VC_Prem_TPM", "VC_Prem_TPM", "TPMS_Variant", "TPMS_Variant"},
		{"VehCfg3", "VehCfg3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_PwrIvtrTyp_signals[] = {
	{
		{"VC_PwrIvtrTyp", "VC_PwrIvtrTyp", nullptr, nullptr},
		{"VehCfg2", "VehCfg2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_RAIN_WPR_CSO_signals[] = {
	{
		{"VC_RAIN_WPR_CSO", "VC_RAIN_WPR_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_RDY_DRV_CSO_signals[] = {
	{
		{"VC_RDY_DRV_CSO", "VC_RDY_DRV_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_REAR_CMRA_CSO_signals[] = {
	{
		{"VC_REAR_CMRA_CSO", "VC_REAR_CMRA_CSO", "Rear_View_Camera", "Rear_View_Camera"},
		{"VehCfgCSM1", "VehCfgCSM1", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_REAR_CMRA_DLY_CSO_signals[] = {
	{
		{"VC_REAR_CMRA_DLY_CSO", "VC_REAR_CMRA_DLY_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_RKE_MEM_CSO_signals[] = {
	{
		{"VC_RKE_MEM_CSO", "VC_RKE_MEM_CSO", "RKEMemoryLinkEnable", "RKEMemoryLinkEnable"},
		{"VehCfgCSM2", "VehCfgCSM2", "IPC_VEHICLE_SETUP2", "IPC_VEHICLE_SETUP"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VC_RKE_PRSNT_signals[] = {
	{
		{"VC_RKE_PRSNT", "VC_RKE_PRSNT", "RKE", "RKE"},
		{"VehCfg3", "VehCfg3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_RKE_UNLK_CSO_signals[] = {
	{
		{"VC_RKE_UNLK_CSO", "VC_RKE_UNLK_CSO", "RKE", "RKE"},
		{"VehCfgCSM2", "VehCfgCSM2", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_RR_DuallyPrsnt_signals[] = {
	{
		{"VC_RR_DuallyPrsnt", "VC_RR_DuallyPrsnt", nullptr, nullptr},
		{"VehCfg5", "VehCfg5", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_RVCM_Prsnt_signals[] = {
	{
		{"VC_RVCM_Prsnt", "VC_RVCM_Prsnt", "Rear_View_Camera", "Rear_View_Camera"},
		{"VehCfg1", "VehCfg1", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_RainSnsPrsnt_signals[] = {
	{
		{"VC_RainSnsPrsnt", "VC_RainSnsPrsnt", "Rain_Sensor", "Rain_Sensor"},
		{"VehCfg2", "VehCfg2", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_RearDoorLocks2DCM_signals[] = {
	{
		{"VC_RearDoorLocks2DCM", "VC_RearDoorLocks2DCM", nullptr, nullptr},
		{"VehCfg5", "VehCfg5", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_RedKey_signals[] = {
	{
		{"VC_RedKey", "VC_RedKey", nullptr, nullptr},
		{"VehCfg7", "VehCfg7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_RemStPrsnt_signals[] = {
	{
		{"VC_RemStPrsnt", "VC_RemStPrsnt", "Remote_start", "Remote_start"},
		{"VehCfg1", "VehCfg1", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_RunFlatTirePrsnt_signals[] = {
	{
		{"VC_RunFlatTirePrsnt", "VC_RunFlatTirePrsnt", nullptr, nullptr},
		{"VehCfg2", "VehCfg2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_SBR_Prsnt_signals[] = {
	{
		{"VC_SBR_Prsnt", "VC_SBR_Prsnt", "SBR_Unit", "SBR_Unit"},
		{"VehCfg5", "VehCfg5", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_SCR_Prsnt_signals[] = {
	{
		{"VC_SCR_Prsnt", "VC_SCR_Prsnt", "SCR_Presence", "SCR_Presence"},
		{"VehCfg1", "VehCfg1", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_SKIM_PRSNT_signals[] = {
	{
		{"VC_SKIM_PRSNT", "VC_SKIM_PRSNT", "Immobilizer", "Immobilizer"},
		{"VehCfg2", "VehCfg2", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_SLD_DR_ALRT_CSO_signals[] = {
	{
		{"VC_SLD_DR_ALRT_CSO", "VC_SLD_DR_ALRT_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_SLD_DR_CHM_CSO_signals[] = {
	{
		{"VC_SLD_DR_CHM_CSO", "VC_SLD_DR_CHM_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_SPEED_CSO_signals[] = {
	{
		{"VC_SPEED_CSO", "VC_SPEED_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_SPEED_WARNING_CSO_signals[] = {
	{
		{"VC_SPEED_WARNING_CSO", "VC_SPEED_WARNING_CSO", "Over_Speed_Warning", "Over_Speed_Warning"},
		{"VehCfgCSM2", "VehCfgCSM2", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_SPORT_PRSNT_signals[] = {
	{
		{"VC_SPORT_PRSNT", "VC_SPORT_PRSNT", nullptr, nullptr},
		{"VehCfg3", "VehCfg3", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_SRT_PRSNT_signals[] = {
	{
		{"VC_SRT_PRSNT", "VC_SRT_PRSNT", "SRT", "SRT"},
		{"VehCfg3", "VehCfg3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_SSC_Prsnt_signals[] = {
	{
		{"VC_SSC_Prsnt", "VC_SSC_Prsnt", "Selec_Speed_Control_Feature", nullptr},
		{"VehCfg1", "VehCfg1", "Proxy", nullptr},
		{"BH", "BH", "Proxy", nullptr}
	}
};
static StructCanSignal VC_STP_PRSNT_signals[] = {
	{
		{"VC_STP_PRSNT", "VC_STP_PRSNT", nullptr, nullptr},
		{"VehCfg7", "VehCfg7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_SUNR_Prsnt_signals[] = {
	{
		{"VC_SUNR_Prsnt", "VC_SUNR_Prsnt", "Open_Roof", "Open_Roof"},
		{"VehCfg7", "VehCfg7", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_SVC_DELAY_CSO_signals[] = {
	{
		{"VC_SVC_DELAY_CSO", "VC_SVC_DELAY_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_SVC_GRIDLINES_CSO_signals[] = {
	{
		{"VC_SVC_GRIDLINES_CSO", "VC_SVC_GRIDLINES_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_SVC_Prsnt_signals[] = {
	{
		{"VC_SVC_Prsnt", "VC_SVC_Prsnt", nullptr, nullptr},
		{"VehCfg7", "VehCfg7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_SecLkPrsnt_signals[] = {
	{
		{"VC_SecLkPrsnt", "VC_SecLkPrsnt", nullptr, nullptr},
		{"VehCfg3", "VehCfg3", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_SecPrkPrsnt_signals[] = {
	{
		{"VC_SecPrkPrsnt", "VC_SecPrkPrsnt", nullptr, nullptr},
		{"VehCfg2", "VehCfg2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_ShftInd_Prsnt_signals[] = {
	{
		{"VC_ShftInd_Prsnt", "VC_ShftInd_Prsnt", nullptr, nullptr},
		{"VehCfg2", "VehCfg2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_ShftrTyp_signals[] = {
	{
		{"VC_ShftrTyp", "VC_ShftrTyp", "Shifter_Type_Variant", "Shifter_Type_Variant"},
		{"VehCfg1", "VehCfg1", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_SmartAlternator_signals[] = {
	{
		{"VC_SmartAlternator", "VC_SmartAlternator", "IAM_Unit", "IAM_Unit"},
		{"VehCfg7", "VehCfg7", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_SpdLmt_PRSNT_signals[] = {
	{
		{"VC_SpdLmt_PRSNT", "VC_SpdLmt_PRSNT", "Speed_Limiter", "Speed_Limiter"},
		{"VehCfg5", "VehCfg5", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_SpecialPKG_signals[] = {
	{
		{"VC_SpecialPKG", "VC_SpecialPKG", nullptr, nullptr},
		{"VehCfg1", "VehCfg1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_SpecialPKG_IC_signals[] = {
	{
		{"VC_SpecialPKG_IC", "VC_SpecialPKG_IC", "Special_Package_VP", "Special_Package_VP"},
		{"VehCfg2", "VehCfg2", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_Strng_Rt_0_signals[] = {
	{
		{"VC_Strng_Rt_0", "VC_Strng_Rt_0", nullptr, nullptr},
		{"VehCfg5", "VehCfg5", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_Strng_Rt_Mns1_signals[] = {
	{
		{"VC_Strng_Rt_Mns1", "VC_Strng_Rt_Mns1", nullptr, nullptr},
		{"VehCfg6", "VehCfg6", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_Strng_Rt_Mns2_signals[] = {
	{
		{"VC_Strng_Rt_Mns2", "VC_Strng_Rt_Mns2", nullptr, nullptr},
		{"VehCfg6", "VehCfg6", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_Strng_Rt_Mns3_signals[] = {
	{
		{"VC_Strng_Rt_Mns3", "VC_Strng_Rt_Mns3", nullptr, nullptr},
		{"VehCfg6", "VehCfg6", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_Strng_Rt_Mns4_signals[] = {
	{
		{"VC_Strng_Rt_Mns4", "VC_Strng_Rt_Mns4", nullptr, nullptr},
		{"VehCfg6", "VehCfg6", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_Strng_Rt_Mns5_signals[] = {
	{
		{"VC_Strng_Rt_Mns5", "VC_Strng_Rt_Mns5", nullptr, nullptr},
		{"VehCfg6", "VehCfg6", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_Strng_Rt_pls1_signals[] = {
	{
		{"VC_Strng_Rt_pls1", "VC_Strng_Rt_pls1", nullptr, nullptr},
		{"VehCfg5", "VehCfg5", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_Strng_Rt_pls2_signals[] = {
	{
		{"VC_Strng_Rt_pls2", "VC_Strng_Rt_pls2", nullptr, nullptr},
		{"VehCfg5", "VehCfg5", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_Strng_Rt_pls3_signals[] = {
	{
		{"VC_Strng_Rt_pls3", "VC_Strng_Rt_pls3", nullptr, nullptr},
		{"VehCfg5", "VehCfg5", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_Strng_Rt_pls4_signals[] = {
	{
		{"VC_Strng_Rt_pls4", "VC_Strng_Rt_pls4", nullptr, nullptr},
		{"VehCfg5", "VehCfg5", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_Strng_Rt_pls5_signals[] = {
	{
		{"VC_Strng_Rt_pls5", "VC_Strng_Rt_pls5", nullptr, nullptr},
		{"VehCfg5", "VehCfg5", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_SunShade_Present_signals[] = {
	{
		{"VC_SunShade_Present", "VC_SunShade_Present", nullptr, nullptr},
		{"VehCfg3", "VehCfg3", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_SuspPrsnt_signals[] = {
	{
		{"VC_SuspPrsnt", "VC_SuspPrsnt", nullptr, nullptr},
		{"VehCfg7", "VehCfg7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_Suspension_Type_signals[] = {
	{
		{"VC_Suspension_Type", "VC_Suspension_Type", "Suspension_Configuration_Front", "Suspension_Configuration_Front"},
		{"VehCfg7", "VehCfg7", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_TCASE_HI_RATIO_signals[] = {
	{
		{"VC_TCASE_HI_RATIO", "VC_TCASE_HI_RATIO", "Tcase_High_Ratio", "Tcase_High_Ratio"},
		{"VehCfg4", "VehCfg4", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_TCASE_LO_RATIO_signals[] = {
	{
		{"VC_TCASE_LO_RATIO", "VC_TCASE_LO_RATIO", "Tcase_Low_Ratio", "Tcase_Low_Ratio"},
		{"VehCfg4", "VehCfg4", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_TEEN_AUTO_HB_CSO_signals[] = {
	{
		{"VC_TEEN_AUTO_HB_CSO", "VC_TEEN_AUTO_HB_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TEEN_BLIND_SPOT_CSO_signals[] = {
	{
		{"VC_TEEN_BLIND_SPOT_CSO", "VC_TEEN_BLIND_SPOT_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TEEN_FCW_BRK_CSO_signals[] = {
	{
		{"VC_TEEN_FCW_BRK_CSO", "VC_TEEN_FCW_BRK_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TEEN_FCW_SENS_CSO_signals[] = {
	{
		{"VC_TEEN_FCW_SENS_CSO", "VC_TEEN_FCW_SENS_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TEEN_FT_PRK_VOL_CSO_signals[] = {
	{
		{"VC_TEEN_FT_PRK_VOL_CSO", "VC_TEEN_FT_PRK_VOL_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TEEN_FUEL_POPUP_CSO_signals[] = {
	{
		{"VC_TEEN_FUEL_POPUP_CSO", "VC_TEEN_FUEL_POPUP_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TEEN_FUEL_WRN_CSO_signals[] = {
	{
		{"VC_TEEN_FUEL_WRN_CSO", "VC_TEEN_FUEL_WRN_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TEEN_LGHT_WPR_CSO_signals[] = {
	{
		{"VC_TEEN_LGHT_WPR_CSO", "VC_TEEN_LGHT_WPR_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TEEN_MAX_SPEED_CSO_signals[] = {
	{
		{"VC_TEEN_MAX_SPEED_CSO", "VC_TEEN_MAX_SPEED_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TEEN_PLG_CHIME_CSO_signals[] = {
	{
		{"VC_TEEN_PLG_CHIME_CSO", "VC_TEEN_PLG_CHIME_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TEEN_PRK_ASST_CSO_signals[] = {
	{
		{"VC_TEEN_PRK_ASST_CSO", "VC_TEEN_PRK_ASST_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TEEN_RAIN_WPR_CSO_signals[] = {
	{
		{"VC_TEEN_RAIN_WPR_CSO", "VC_TEEN_RAIN_WPR_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TEEN_RR_PRK_VOL_CSO_signals[] = {
	{
		{"VC_TEEN_RR_PRK_VOL_CSO", "VC_TEEN_RR_PRK_VOL_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TEEN_SLD_DR_ALRT_CSO_signals[] = {
	{
		{"VC_TEEN_SLD_DR_ALRT_CSO", "VC_TEEN_SLD_DR_ALRT_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TEEN_SLD_DR_CHM_CSO_signals[] = {
	{
		{"VC_TEEN_SLD_DR_CHM_CSO", "VC_TEEN_SLD_DR_CHM_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TEMP_CSO_signals[] = {
	{
		{"VC_TEMP_CSO", "VC_TEMP_CSO", "TemperatureUnit_Req", nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", "TELEMATIC_VEHICLE_SETUP", nullptr},
		{"BH", "BH", "BH", nullptr}
	}
};
static StructCanSignal VC_TEMP_DISP_signals[] = {
	{
		{"VC_TEMP_DISP", "VC_TEMP_DISP", "Temperature_Display", "Temperature_Display"},
		{"VehCfg3", "VehCfg3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_TIRE_CIRCUMF_signals[] = {
	{
		{"VC_TIRE_CIRCUMF", "VC_TIRE_CIRCUMF", "Tyre_Size", "Tyre_Size"},
		{"VehCfg4", "VehCfg4", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_TLC_PRSNT_signals[] = {
	{
		{"VC_TLC_PRSNT", "VC_TLC_PRSNT", nullptr, "Trailer_Light_Check"},
		{"VehCfg8", "VehCfg8", nullptr, "Proxy"},
		{"BH", "BH", nullptr, "Proxy"}
	}
};
static StructCanSignal VC_TLT_MRR_CSO_signals[] = {
	{
		{"VC_TLT_MRR_CSO", "VC_TLT_MRR_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TORQUE_CSO_signals[] = {
	{
		{"VC_TORQUE_CSO", "VC_TORQUE_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TPMS_Configuration_signals[] = {
	{
		{"VC_TPMS_Configuration", "VC_TPMS_Configuration", "TPMS_Configuration", "TPMS_Configuration"},
		{"VehCfg7", "VehCfg7", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_TRLR_CSO_signals[] = {
	{
		{"VC_TRLR_CSO", "VC_TRLR_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TRLR_NAME_CSO_signals[] = {
	{
		{"VC_TRLR_NAME_CSO", "VC_TRLR_NAME_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TRLR_TYPE_CSO_signals[] = {
	{
		{"VC_TRLR_TYPE_CSO", "VC_TRLR_TYPE_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TRNS_MD_CSO_signals[] = {
	{
		{"VC_TRNS_MD_CSO", "VC_TRNS_MD_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TSBM_Prsnt_signals[] = {
	{
		{"VC_TSBM_Prsnt", "VC_TSBM_Prsnt", nullptr, nullptr},
		{"VehCfg7", "VehCfg7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TcaseTyp_signals[] = {
	{
		{"VC_TcaseTyp", "VC_TcaseTyp", nullptr, nullptr},
		{"VehCfg3", "VehCfg3", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TeenKey_signals[] = {
	{
		{"VC_TeenKey", "VC_TeenKey", nullptr, nullptr},
		{"VehCfg7", "VehCfg7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_ThatchamPrsnt_signals[] = {
	{
		{"VC_ThatchamPrsnt", "VC_ThatchamPrsnt", nullptr, nullptr},
		{"VehCfg2", "VehCfg2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TireCircumfFT_signals[] = {
	{
		{"VC_TireCircumfFT", "VC_TireCircumfFT", nullptr, nullptr},
		{"VehCfg6", "VehCfg6", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TrailerTPM_Prsnt_signals[] = {
	{
		{"VC_TrailerTPM_Prsnt", "VC_TrailerTPM_Prsnt", nullptr, "Trailer_TPMS"},
		{"VehCfg8", "VehCfg8", nullptr, "Proxy"},
		{"BH", "B", nullptr, "Proxy"}
	}
};
static StructCanSignal VC_TransType_signals[] = {
	{
		{"VC_TransType", "VC_TransType", "Gear_Box_Type_Variant", "Gear_Box_Type_Variant"},
		{"VehCfg7", "VehCfg7", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_Trans_Equipped_signals[] = {
	{
		{"VC_Trans_Equipped", "VC_Trans_Equipped", nullptr, "Gear_Box_Type"},
		{"VehCfg7", "VehCfg7", nullptr, "Proxy"},
		{"BH", "BH", nullptr, "Proxy"}
	}
};
static StructCanSignal VC_Trans_N_Hold_Prsnt_signals[] = {
	{
		{"VC_Trans_N_Hold_Prsnt", "VC_Trans_N_Hold_Prsnt", nullptr, nullptr},
		{"VehCfg7", "VehCfg7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_TrnsDrvMdPrsnt_signals[] = {
	{
		{"VC_TrnsDrvMdPrsnt", "VC_TrnsDrvMdPrsnt", nullptr, nullptr},
		{"VehCfg7", "VehCfg7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_UNIT_SET_CSO_signals[] = {
	{
		{"VC_UNIT_SET_CSO", "VC_UNIT_SET_CSO", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_US_METRIC_CSO_signals[] = {
	{
		{"VC_US_METRIC_CSO", "VC_US_METRIC_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_VEH_BRAND_signals[] = {
	{
		{"VC_VEH_BRAND", "VC_VEH_BRAND", "Brand_Configuration_2", "Brand_Configuration_2"},
		{"VehCfg3", "VehCfg3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_VEH_LINE_signals[] = {
	{
		{"VC_VEH_LINE", "VC_VEH_LINE", "Vehicle_Line_Configuration", "Vehicle_Line_Configuration"},
		{"VehCfg1", "VehCfg1", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_VehCfg1_Stat_signals[] = {
	{
		{"VC_VehCfg1_Stat", "VC_VehCfg1_Stat", nullptr, nullptr},
		{"VehCfg1", "VehCfg1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_VehCfg2_Stat_signals[] = {
	{
		{"VC_VehCfg2_Stat", "VC_VehCfg2_Stat", nullptr, nullptr},
		{"VehCfg2", "VehCfg2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_VehCfg3_Stat_signals[] = {
	{
		{"VC_VehCfg3_Stat", "VC_VehCfg3_Stat", nullptr, nullptr},
		{"VehCfg3", "VehCfg3", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_VehCfg4_Stat_signals[] = {
	{
		{"VC_VehCfg4_Stat", "VC_VehCfg4_Stat", nullptr, nullptr},
		{"VehCfg4", "VehCfg4", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_VehCfg5_Stat_signals[] = {
	{
		{"VC_VehCfg5_Stat", "VC_VehCfg5_Stat", nullptr, nullptr},
		{"VehCfg5", "VehCfg5", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_VehCfg6_Stat_signals[] = {
	{
		{"VC_VehCfg6_Stat", "VC_VehCfg6_Stat", nullptr, nullptr},
		{"VehCfg6", "VehCfg6", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_VehCfg7_Stat_signals[] = {
	{
		{"VC_VehCfg7_Stat", "VC_VehCfg7_Stat", nullptr, nullptr},
		{"VehCfg7", "VehCfg7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_VehCfgCSO1_Stat_signals[] = {
	{
		{"VC_VehCfgCSO1_Stat", "VC_VehCfgCSO1_Stat", nullptr, nullptr},
		{"VehCfgCSM1", "VehCfgCSM1", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_VehCfgCSO2_Stat_signals[] = {
	{
		{"VC_VehCfgCSO2_Stat", "VC_VehCfgCSO2_Stat", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_WHL_ALGN_CSO_signals[] = {
	{
		{"VC_WHL_ALGN_CSO", "VC_WHL_ALGN_CSO", nullptr, nullptr},
		{"VehCfgCSM2", "VehCfgCSM2", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_WHL_BASE_signals[] = {
	{
		{"VC_WHL_BASE", "VC_WHL_BASE", "Wheelbase", "Wheelbase"},
		{"VehCfg3", "VehCfg3", "Proxy", "Proxy"},
		{"BH", "BH", "Proxy", "Proxy"}
	}
};
static StructCanSignal VC_WIN_EXPR_FEAT_signals[] = {
	{
		{"VC_WIN_EXPR_FEAT", "VC_WIN_EXPR_FEAT", nullptr, nullptr},
		{"VehCfg3", "VehCfg3", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_WTS_Prsnt_signals[] = {
	{
		{"VC_WTS_Prsnt", "VC_WTS_Prsnt", nullptr, nullptr},
		{"VehCfg5", "VehCfg5", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VC_XWD_signals[] = {
	{
		{"VC_XWD", "VC_XWD", "Drive_Type_Variant", nullptr},
		{"VehCfg1", "VehCfg1", "Proxy", nullptr},
		{"BH", "BH", "Proxy", nullptr}
	}
};
static StructCanSignal VC_eShifter_Prsnt_signals[] = {
	{
		{"VC_eShifter_Prsnt", "VC_eShifter_Prsnt", nullptr, nullptr},
		{"VehCfg7", "VehCfg7", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VEH_INT_TEMP_signals[] = {
	{
		{nullptr, nullptr, nullptr, "VEH_INT_TEMP"},
		{nullptr, nullptr, nullptr, "BCM_FD_26"},
		{nullptr, nullptr, nullptr, "FD8"}
	}
};
static StructCanSignal VehAccel_X_signals[] = {
	{
		{"VehAccel_X", "VehAccel_X", "LongAcceleration_BSM", "LongAcceleration_BSM"},
		{"GW_C_I6", "GW_C_I6", "STATUS_CCAN1", "BRAKE_FD_2"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VehAccel_X_Offset_signals[] = {
	{
		{"VehAccel_X_Offset", "VehAccel_X_Offset", nullptr, nullptr},
		{"ESP_A4", "ESP_A4", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal VehAccel_Y_signals[] = {
	{
		{"VehAccel_Y", "VehAccel_Y", "LatAcceleration_BSM", "LatAcceleration_BSM"},
		{"ESP_A4", "ESP_A4", "STATUS_CCAN1", "BRAKE_FD_2"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{"VehAccel_Y", nullptr, nullptr, nullptr},
		{"ESP_A4", nullptr, nullptr, nullptr},
		{"C", nullptr, nullptr, nullptr}
	}
};
static StructCanSignal VehAccel_Y_Offset_signals[] = {
	{
		{"VehAccel_Y_Offset", "VehAccel_Y_Offset", nullptr, nullptr},
		{"ESP_A4", "ESP_A4", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal VehPerfAccelPeak_X_Neg_signals[] = {
	{
		{"VehPerfAccelPeak_X_Neg", "VehPerfAccelPeak_X_Neg", nullptr, nullptr},
		{"IC_A4", "IC_A4", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal VehPerfAccelPeak_X_Pos_signals[] = {
	{
		{"VehPerfAccelPeak_X_Pos", "VehPerfAccelPeak_X_Pos", nullptr, nullptr},
		{"IC_A4", "IC_A4", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal VehPerfAccelPeak_Y_Neg_signals[] = {
	{
		{"VehPerfAccelPeak_Y_Neg", "VehPerfAccelPeak_Y_Neg", nullptr, nullptr},
		{"IC_A4", "IC_A4", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal VehPerfAccelPeak_Y_Pos_signals[] = {
	{
		{"VehPerfAccelPeak_Y_Pos", "VehPerfAccelPeak_Y_Pos", nullptr, nullptr},
		{"IC_A4", "IC_A4", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal VehPerfAccel_X_signals[] = {
	{
		{"VehPerfAccel_X", "VehPerfAccel_X", nullptr, nullptr},
		{"GW_C_I8", "GW_C_I8", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VehPerfAccel_Y_signals[] = {
	{
		{"VehPerfAccel_Y", "VehPerfAccel_Y", nullptr, nullptr},
		{"GW_C_I8", "GW_C_I8", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal VehSpdDisp_signals[] = {
	{
		{"VehSpdDisp", "VehSpdDisp", "VehicleSpeedVSOSig", "VehSpdDisp"},
		{"GW_C_I7", "GW_C_I7", "STATUS_CCAN3", "IPC_FD_5"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal VehSpd_MPH_signals[] = {
	{
		{"VehSpd_MPH", "VehSpd_MPH", "VehicleSpeedVSOSig", "VehSpd_MPH"},
		{"GW_C_I7", "GW_C_I7", "STATUS_CCAN3", "IPC_FD_5"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal WPR_SYS_HIGH_signals[] = {
	{
		{"WPR_SYS_HIGH", "WPR_SYS_HIGH", "FrontWiperReq", "FrontWiperReq"},
		{"CBC_I5", "CBC_I5", "BODY3", "BCM_FD_6"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal WPR_SYS_INT_signals[] = {
	{
		{"WPR_SYS_INT", "WPR_SYS_INT", "FrontWiperReq", "FrontWiperReq"},
		{"CBC_I5", "CBC_I5", "BODY3", "BCM_FD_6"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal WPR_SYS_LOW_signals[] = {
	{
		{"WPR_SYS_LOW", "WPR_SYS_LOW", "FrontWiperReq", "FrontWiperReq"},
		{"CBC_I5", "CBC_I5", "BODY3", "BCM_FD_6"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal WPR_SYS_MIST_signals[] = {
	{
		{"WPR_SYS_MIST", "WPR_SYS_MIST", "FrontWiperReq", "FrontWiperReq"},
		{"CBC_I5", "CBC_I5", "BODY3", "BCM_FD_6"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal WPR_SYS_OFF_signals[] = {
	{
		{"WPR_SYS_OFF", "WPR_SYS_OFF", "FrontWiperReq", "FrontWiperReq"},
		{"CBC_I5", "CBC_I5", "BODY3", "BCM_FD_6"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal WPR_SYS_WASH_signals[] = {
	{
		{"WPR_SYS_WASH", "WPR_SYS_WASH", "FrontWiperReq", "FrontWiperReq"},
		{"CBC_I5", "CBC_I5", "BODY3", "BCM_FD_6"},
		{"BH", "BH", "C1", "FD8"}
	}
};
static StructCanSignal WakeRsn_signals[] = {
	{
		{"WakeupRsn_CBC", "WakeupRsn_CBC", nullptr, nullptr},
		{"NM_CBC", "NM_CBC", nullptr, nullptr},
		{"BH", "BH", nullptr, nullptr}
	}
};
static StructCanSignal WarningLightEvent_signals[] = {
	{
		{"EngOilIndLmp_On_Rq", "EngOilIndLmp_On_Rq", "OilPressureSts", "OilPressureSts"},
		{"ECM_INDICATORS", "ECM_INDICATORS", "STATUS_ECM", "ENGINE_FD_7"},
		{"C", "C", "C1", "FD8"}
	}
};
static StructCanSignal Water_In_Fuel_Stat_signals[] = {
	{
		{"WATER_IN_FUEL_STAT", "WATER_IN_FUEL_STAT", "WATER_IN_FUEL_STAT", "WATER_IN_FUEL_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "C", "BH", "FD8"}
	},
	{
		{nullptr, "WATER_IN_FUEL_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal WhlPlsCnt_FL_signals[] = {
	{
		{"WhlPlsCnt_FL", "WhlPlsCnt_FL", "LHF_FastPulseCounter", "LHF_FastPulseCounter"},
		{"GW_C_I8", "GW_C_I8", "STATUS_CCAN2", "STATUS_CCAN2"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal WhlPlsCnt_FR_signals[] = {
	{
		{"WhlPlsCnt_FR", "WhlPlsCnt_FR", "RHF_FastPulseCounter", "RHF_FastPulseCounter"},
		{"GW_C_I8", "GW_C_I8", "STATUS_CCAN2", "STATUS_CCAN2"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal WhlPlsCnt_RL_signals[] = {
	{
		{"WhlPlsCnt_RL", "WhlPlsCnt_RL", "LHR_FastPulseCounter", "LHR_FastPulseCounter"},
		{"GW_C_I8", "GW_C_I8", "STATUS_CCAN2", "STATUS_CCAN2"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal WhlPlsCnt_RR_signals[] = {
	{
		{"WhlPlsCnt_RR", "WhlPlsCnt_RR", "RHR_FastPulseCounter", "RHR_FastPulseCounter"},
		{"GW_C_I8", "GW_C_I8", "STATUS_CCAN2", "STATUS_CCAN2"},
		{"BH", "BH", "BH", "BH2"}
	}
};
static StructCanSignal WhlRPM_FL_signals[] = {
	{
		{"WhlRPM_FL", "WhlRPM_FL", nullptr, "WheelRPM_FL"},
		{"ESP_A6", "ESP_A6", nullptr, "BRAKE_FD_2"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal WhlRPM_FR_signals[] = {
	{
		{"WhlRPM_FR", "WhlRPM_FR", nullptr, "WheelRPM_FR"},
		{"ESP_A6", "ESP_A6", nullptr, "BRAKE_FD_2"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal WhlRPM_RL_signals[] = {
	{
		{"WhlRPM_RL", "WhlRPM_RL", nullptr, nullptr},
		{"ESP_A6", "ESP_A6", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal WhlRPM_RR_signals[] = {
	{
		{"WhlRPM_RR", "WhlRPM_RR", nullptr, nullptr},
		{"ESP_A6", "ESP_A6", nullptr, nullptr},
		{"C", "C", nullptr, nullptr}
	}
};
static StructCanSignal WinPos_D_Sts_signals[] = {
	{
		{"WinPos_D_Sts", "WinPos_D_Sts", nullptr, "WinPos_D_Sts"},
		{"DCM_D_MSG", "DCM_D_MSG", nullptr, "DRIVER_DOOR"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal WinPos_P_Sts_signals[] = {
	{
		{"WinPos_P_Sts", "WinPos_P_Sts", nullptr, "WinPos_P_Sts"},
		{"DCM_P_MSG", "DCM_P_MSG", nullptr, "PASS_DOOR"},
		{"BH", "BH", nullptr, "BH2"}
	}
};
static StructCanSignal Windshield_Fluid_Stat_signals[] = {
	{
		{"WINDSHIELD_FLUID_STAT", "WINDSHIELD_FLUID_STAT", "WINDSHIELD_FLUID_STAT", "WINDSHIELD_FLUID_STAT"},
		{"IPC_LMPS", "IPC_LMPS", "IPC_LMPS", "IPC_FD_3"},
		{"BH", "BH", "BH", "FD8"}
	},
	{
		{nullptr, "WINDSHIELD_FLUID_STAT", nullptr, nullptr},
		{nullptr, "IPC_LMPS", nullptr, nullptr},
		{nullptr, "BH", nullptr, nullptr}
	}
};
static StructCanSignal WirelessPadSts_signals[] = {
	{
		{nullptr, nullptr, "WirelessPadSts", nullptr},
		{nullptr, nullptr, "LIN_BCM_IGW1", nullptr},
		{nullptr, nullptr, "BH", nullptr}
	}
};
static StructCanSignal WprSw6Posn_signals[] = {
	{
		{"WprSw6Posn", "WprSw6Posn", nullptr, "WprSw6Posn"},
		{"StW_Actn_Rq", "StW_Actn_Rq", nullptr, "STEERING_COLUMN"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal WprWashSw_Psd_signals[] = {
	{
		{"WprWashSw_Psd", "WprWashSw_Psd", nullptr, "WprWashSw_Psd"},
		{"StW_Actn_Rq", "StW_Actn_Rq", nullptr, "STEERING_COLUMN"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal WprWash_R_Sw_Posn_V3_signals[] = {
	{
		{"WprWash_R_Sw_Posn_V3", "WprWash_R_Sw_Posn_V3", nullptr, "WprWash_R_Sw_Posn_V3"},
		{"StW_Actn_Rq", "StW_Actn_Rq", nullptr, "STEERING_COLUMN"},
		{"C", "C", nullptr, "FD8"}
	}
};
static StructCanSignal WtrFuelIndLmp_On_Rq_signals[] = {
	{
		{"WtrFuelIndLmp_On_Rq", "WtrFuelIndLmp_On_Rq", "FuelWaterPresentSts", nullptr},
		{"ECM_DIESEL", "ECM_DIESEL", "STATUS_ECM", nullptr},
		{"C", "C", "C1", nullptr}
	}
};
static StructCanSignal YawRate_signals[] = {
	{
		{"VehYawRate_Raw", "VehYawRate_Raw", "YawRate_BSM", "YawRate_BSM"},
		{"GW_C_I6", "GW_C_I6", "STATUS_CCAN1", "BRAKE_FD_2"},
		{"BH", "BH", "BH", "FD8"}
	}
};
static StructCanSignal Zacceleration_signals[] = {
	{
		{nullptr, nullptr, "ZAcceleration", nullptr},
		{nullptr, nullptr, "ORC_PITCH_DATA", nullptr},
		{nullptr, nullptr, "C1", nullptr}
	}
};

StructLID gStructLIDs[] = {
	{
		"ABS_BrkEvt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ABS_BrkEvt_signals
	},
	{
		"ABS_IND_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		ABS_IND_STAT_signals
	},
	{
		"ABS_IndLmp_On_Rq",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ABS_IndLmp_On_Rq_signals
	},
	{
		"ACC_DistSwDec",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ACC_DistSwDec_signals
	},
	{
		"ACC_DistSwInc",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ACC_DistSwInc_signals
	},
	{
		"ACC_On",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ACC_On_signals
	},
	{
		"ACC_WARN_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ACC_WARN_STAT_signals
	},
	{
		"AC_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AC_Stat_signals
	},
	{
		"ADC_DrvMd_CfgSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ADC_DrvMd_CfgSts_signals
	},
	{
		"ADC_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ADC_Stat_signals
	},
	{
		"ADS_MODE_REQ",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ADS_MODE_REQ_signals
	},
	{
		"ADS_SrvSys",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ADS_SrvSys_signals
	},
	{
		"AFTER_RUN_STATUS",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AFTER_RUN_STATUS_signals
	},
	{
		"AHBFault",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AHBFault_signals
	},
	{
		"AIR_BAG_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AIR_BAG_STAT_signals
	},
	{
		"AMB_TEMP_AVG",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"C", "C", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AMB_TEMP_AVG_signals
	},
	{
		"AMB_TEMP_AVG_F",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"F", "F", "F", "F"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AMB_TEMP_AVG_F_signals
	},
	{
		"APM_FailureReason",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		APM_FailureReason_signals
	},
	{
		"APM_OperModeStatus",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		APM_OperModeStatus_signals
	},
	{
		"APM_OutputPower",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"W", nullptr, "W", "W"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		APM_OutputPower_signals
	},
	{
		"ASCM_DesiredLevel",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ASCM_DesiredLevel_signals
	},
	{
		"ASCM_HMI_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ASCM_HMI_Stat_signals
	},
	{
		"ASCM_Srv",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ASCM_Srv_signals
	},
	{
		"ASCM_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ASCM_Stat_signals
	},
	{
		"ASCM_SysFail",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ASCM_SysFail_signals
	},
	{
		"ASRActive",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, "Na", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ASRActive_signals
	},
	{
		"AWD_service_stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		AWD_service_stat_signals
	},
	{
		"A_EV_Miles",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mile", nullptr, nullptr, "Mile"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		A_EV_Miles_signals
	},
	{
		"A_Hybrid_Miles",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mile", nullptr, nullptr, "Mile"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		A_Hybrid_Miles_signals
	},
	{
		"A_KMpL",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kmpl", "kmpl", "km/l or l/100km", "km/l or l/100km"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		A_KMpL_signals
	},
	{
		"A_MPG",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mpg", "mpg", "km/l or l/100km", "km/l or l/100km"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		A_MPG_signals
	},
	{
		"A_Total_Dist_Kilometers",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"km", "km", "km or mi.", "km or mi"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		A_Total_Dist_Kilometers_signals
	},
	{
		"A_Total_Dist_Miles",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mile", "mile", "km or mi.", "km or mi"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		A_Total_Dist_Miles_signals
	},
	{
		"AccelPdlPosn",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"percent", "percent", "percent", "percent"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		AccelPdlPosn_signals
	},
	{
		"AccelerationSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AccelerationSts_signals
	},
	{
		"Acceleration_Req",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Acceleration_Req_signals
	},
	{
		"AcceleratorSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AcceleratorSts_signals
	},
	{
		"ActlAccelPdlPosn",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"percent", "percent", "percent", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ActlAccelPdlPosn_signals
	},
	{
		"ActualRearDifferentialTorqueLock",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "Nm"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ActualRearDifferentialTorqueLock_signals
	},
	{
		"Acustic_Configuration",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_ACUSTIC_CONFIGURATION", "PROXI_ACUSTIC_CONFIGURATION"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Acustic_Configuration_signals
	},
	{
		"AdaptiveCruiseEngaged",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AdaptiveCruiseEngaged_signals
	},
	{
		"Adblue_FL_LVL",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"percent", "percent", "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Adblue_FL_LVL_signals
	},
	{
		"Adblue_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Adblue_Stat_signals
	},
	{
		"AirFuelRatio",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Lambda", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AirFuelRatio_signals
	},
	{
		"AirPress_Outsd",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kpa", "kpa", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AirPress_Outsd_signals
	},
	{
		"AirbagIndLamp",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 2, 2},
		"PN",
		{nullptr, nullptr, AirbagIndLamp__bitChangeFromATL, AirbagIndLamp__bitChangeFromATLH},
		{nullptr, nullptr, AirbagIndLamp__fromATLto, AirbagIndLamp__fromATLHto},
		1,
		AirbagIndLamp_signals
	},
	{
		"AirboxSrvRq",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"Not Found any R1 MY21",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AirboxSrvRq_signals
	},
	{
		"AllowClimateSchd1",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AllowClimateSchd1_signals
	},
	{
		"AllowClimateSchd1_Sts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AllowClimateSchd1_Sts_signals
	},
	{
		"AllowClimateSchd2",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AllowClimateSchd2_signals
	},
	{
		"AllowClimateSchd2_Sts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AllowClimateSchd2_Sts_signals
	},
	{
		"AlternatorFail_VDCM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AlternatorFail_VDCM_signals
	},
	{
		"Antinclination_Sensor",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_ANTINCLINATION_SENSOR", "PROXI_ANTINCLINATION_SENSOR"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Antinclination_Sensor_signals
	},
	{
		"AutomaticOilChange",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 1, 0},
		"PN",
		{nullptr, nullptr, AutomaticOilChange__bitChangeFromATL, nullptr},
		{nullptr, nullptr, AutomaticOilChange__fromATLto, nullptr},
		1,
		AutomaticOilChange_signals
	},
	{
		"Autoshow_Off_Rd",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Autoshow_Off_Rd_signals
	},
	{
		"Autoshow_Off_Rd_Req",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Autoshow_Off_Rd_Req_signals
	},
	{
		"AverageTempC",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"C", "C", "degreesC", "degreesC"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AverageTempC_signals
	},
	{
		"AverageTempF",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "F", "F"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AverageTempF_signals
	},
	{
		"AvgFuelEcon",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "litres/hour", "litres/hour"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AvgFuelEcon_signals
	},
	{
		"AvgFuelEcon_3",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "litres/hour"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AvgFuelEcon_3_signals
	},
	{
		"AvgFuelLevel",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"liters", "liters", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AvgFuelLevel_signals
	},
	{
		"Avg_Fuel_Econ",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kmpl", "kmpl", "kmpl", "kmpl"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Avg_Fuel_Econ_signals
	},
	{
		"AxlLckrSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AxlLckrSts_signals
	},
	{
		"AxleLckrEVICDisplay",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		AxleLckrEVICDisplay_signals
	},
	{
		"BARO_ENG",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kpa", "kpa", "mbar", "mbar"},
		{1.0, 1.0, 0.1, 0.1},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BARO_ENG_signals
	},
	{
		"BPCMCellOverWrn",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BPCMCellOverWrn_signals
	},
	{
		"BPCMCellUnderWrn",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BPCMCellUnderWrn_signals
	},
	{
		"BPCMHighSOCWrn",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BPCMHighSOCWrn_signals
	},
	{
		"BPCMInsulWrn",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BPCMInsulWrn_signals
	},
	{
		"BPCMMaxTempWrn",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BPCMMaxTempWrn_signals
	},
	{
		"BPCMOverChrgWrn",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BPCMOverChrgWrn_signals
	},
	{
		"BPCMOverVoltWrn",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BPCMOverVoltWrn_signals
	},
	{
		"BPCMSOCLowWrn",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BPCMSOCLowWrn_signals
	},
	{
		"BRAKE_PAD_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		BRAKE_PAD_STAT_signals
	},
	{
		"BRK_IND_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		BRK_IND_STAT_signals
	},
	{
		"B_EV_Kilometers",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"km", nullptr, nullptr, "km"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		B_EV_Kilometers_signals
	},
	{
		"B_EV_Miles",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mile", nullptr, nullptr, "Mile"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		B_EV_Miles_signals
	},
	{
		"B_Hybrid_Kilometers",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"km", nullptr, nullptr, "km"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		B_Hybrid_Kilometers_signals
	},
	{
		"B_Hybrid_Miles",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mile", nullptr, nullptr, "Mile"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		B_Hybrid_Miles_signals
	},
	{
		"B_KMpL",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kmpl", "kmpl", "km/l or l/100km", "km/l or l/100km"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		B_KMpL_signals
	},
	{
		"B_MPG",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mpg", "mpg", "km/l or l/100km", "km/l or l/100km"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		B_MPG_signals
	},
	{
		"B_Total_Dist_Kilometers",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"km", "km", "km or mi.", "km or mi."},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		B_Total_Dist_Kilometers_signals
	},
	{
		"B_Total_Dist_Miles",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mile", "mile", "km or mi.", "km or mi"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		B_Total_Dist_Miles_signals
	},
	{
		"BackliteFailSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BackliteFailSts_signals
	},
	{
		"BackliteSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BackliteSts_signals
	},
	{
		"BatPwrUsage",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{"BatteryPowerUsageV", nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kW", nullptr, "kW", "kW"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BatPwrUsage_signals
	},
	{
		"BatPwrUsageDisp",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kW", nullptr, "kW", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		BatPwrUsageDisp_signals
	},
	{
		"BattPowerUse_Display",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "kW"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BattPowerUse_Display_signals
	},
	{
		"Batt_CabinPriority1",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Batt_CabinPriority1_signals
	},
	{
		"Batt_CabinPriority1_Sts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Batt_CabinPriority1_Sts_signals
	},
	{
		"Batt_CabinPriority2",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Batt_CabinPriority2_signals
	},
	{
		"Batt_CabinPriority2_Sts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Batt_CabinPriority2_Sts_signals
	},
	{
		"Batt_CabinPriority3",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Batt_CabinPriority3_signals
	},
	{
		"Batt_CabinPriority3_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Batt_CabinPriority3_Sts_signals
	},
	{
		"Batt_ST_Crit",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Batt_ST_Crit_signals
	},
	{
		"Battery",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Volts", "Volts", "Volt", "Volt"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Battery_signals
	},
	{
		"BatteryCurrentLevel",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "A", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BatteryCurrentLevel_signals
	},
	{
		"BatteryPowerUse_Display",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{"BatteryPowerUse_DisplayV", nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "kW"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BatteryPowerUse_Display_signals
	},
	{
		"BatteryPowerUse_DisplayV",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BatteryPowerUse_DisplayV_signals
	},
	{
		"BatteryVoltageLevel",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Volts", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BatteryVoltageLevel_signals
	},
	{
		"Battery_Volt_2",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "Volt"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Battery_Volt_2_signals
	},
	{
		"Battery_charge_stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Battery_charge_stat_signals
	},
	{
		"BoostPressureIndication",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "mbar", "mbar"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BoostPressureIndication_signals
	},
	{
		"BoostVacGauge",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kPA", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BoostVacGauge_signals
	},
	{
		"BrakeFluid",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		BrakeFluid_signals
	},
	{
		"BrakeIndicationLampStatus",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BrakeIndicationLampStatus_signals
	},
	{
		"BrakePedal",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		BrakePedal_signals
	},
	{
		"BrakePedalPressure",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "bar"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BrakePedalPressure_signals
	},
	{
		"Brake_System_Families",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_BRAKE_SYSTEM_FAMILIES", "PROXI_BRAKE_SYSTEM_FAMILIES"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Brake_System_Families_signals
	},
	{
		"BrkPdl_Flt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		BrkPdl_Flt_signals
	},
	{
		"BrkPrss_TMC",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"bar", "bar", "bar", "bar"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BrkPrss_TMC_signals
	},
	{
		"BrkTrq",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Nm", "Nm", "Nm", "Nm"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		BrkTrq_signals
	},
	{
		"Brk_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Brk_Stat_signals
	},
	{
		"CARGO_LT_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CARGO_LT_STAT_signals
	},
	{
		"CATALYST_TEMP_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CATALYST_TEMP_STAT_signals
	},
	{
		"CC_SetSpdDsplMPH",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mph", "mph", "mph", "mph"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CC_SetSpdDsplMPH_signals
	},
	{
		"CC_SetSpdDspl_MPH_VDCM",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "mph"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CC_SetSpdDspl_MPH_VDCM_signals
	},
	{
		"CFG_Feature",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CFG_Feature_signals
	},
	{
		"CFG_SET",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CFG_SET_signals
	},
	{
		"CFG_STAT_RQ",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CFG_STAT_RQ_signals
	},
	{
		"CHRGSystemFail",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CHRGSystemFail_signals
	},
	{
		"CLS_LkSw_Psd_D",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CLS_LkSw_Psd_D_signals
	},
	{
		"CLS_LkSw_Psd_P",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CLS_LkSw_Psd_P_signals
	},
	{
		"CLS_UnlkSw_Psd_D",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CLS_UnlkSw_Psd_D_signals
	},
	{
		"CLS_UnlkSw_Psd_P",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CLS_UnlkSw_Psd_P_signals
	},
	{
		"CMP_DIR",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CMP_DIR_signals
	},
	{
		"CNG_GaLvl",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"percent", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CNG_GaLvl_signals
	},
	{
		"CNG_LO",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CNG_LO_signals
	},
	{
		"COOLENT_LEVEL_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		COOLENT_LEVEL_STAT_signals
	},
	{
		"COOLING_REQUIRED_STATUS",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		COOLING_REQUIRED_STATUS_signals
	},
	{
		"CRUISE_EGD",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CRUISE_EGD_signals
	},
	{
		"CRUISE_SET_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CRUISE_SET_STAT_signals
	},
	{
		"CabinPreCondReqStat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 9},
		"PN",
		{nullptr, nullptr, nullptr, CabinPreCondReqStat__bitChangeFromATLH},
		{nullptr, nullptr, nullptr, CabinPreCondReqStat__fromATLHto},
		1,
		CabinPreCondReqStat_signals
	},
	{
		"CapoteFailSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CapoteFailSts_signals
	},
	{
		"CapoteSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CapoteSts_signals
	},
	{
		"Car_Shape_Configuration",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_CAR_SHAPE_CONFIGURATION", "PROXI_CAR_SHAPE_CONFIGURATION"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Car_Shape_Configuration_signals
	},
	{
		"ChargeNow",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ChargeNow_signals
	},
	{
		"ChargeUntilFull1",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ChargeUntilFull1_signals
	},
	{
		"ChargeUntilFull1_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ChargeUntilFull1_Sts_signals
	},
	{
		"ChargeUntilFull2",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ChargeUntilFull2_signals
	},
	{
		"ChargeUntilFull2_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ChargeUntilFull2_Sts_signals
	},
	{
		"ChargeUntilFull3",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ChargeUntilFull3_signals
	},
	{
		"ChargeUntilFull3_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ChargeUntilFull3_Sts_signals
	},
	{
		"ChargingDestinationPwr",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ChargingDestinationPwr_signals
	},
	{
		"ChargingDestinationVoltage",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ChargingDestinationVoltage_signals
	},
	{
		"ChargingLevel",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		800,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ChargingLevel_signals
	},
	{
		"ChargingSysSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		800,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ChargingSysSts_signals
	},
	{
		"ChrgSysFault",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ChrgSysFault_signals
	},
	{
		"Clear_Trailer_TPM_Settings",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Clear_Trailer_TPM_Settings_signals
	},
	{
		"ClimateSchd1_Day",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ClimateSchd1_Day_signals
	},
	{
		"ClimateSchd1_Day_Sts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ClimateSchd1_Day_Sts_signals
	},
	{
		"ClimateSchd1_Departure_Hr",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "Hours"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ClimateSchd1_Departure_Hr_signals
	},
	{
		"ClimateSchd1_Departure_Hr_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "Hours"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ClimateSchd1_Departure_Hr_Sts_signals
	},
	{
		"ClimateSchd1_Departure_Min",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ClimateSchd1_Departure_Min_signals
	},
	{
		"ClimateSchd1_Departure_Min_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ClimateSchd1_Departure_Min_Sts_signals
	},
	{
		"ClimateSchd2_Day",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ClimateSchd2_Day_signals
	},
	{
		"ClimateSchd2_Day_Sts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ClimateSchd2_Day_Sts_signals
	},
	{
		"ClimateSchd2_Departure_Hr",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "Hours"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ClimateSchd2_Departure_Hr_signals
	},
	{
		"ClimateSchd2_Departure_Hr_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "Hours"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ClimateSchd2_Departure_Hr_Sts_signals
	},
	{
		"ClimateSchd2_Departure_Min",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ClimateSchd2_Departure_Min_signals
	},
	{
		"ClimateSchd2_Departure_Min_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ClimateSchd2_Departure_Min_Sts_signals
	},
	{
		"Climate_Cabin_Temp1",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "C"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Climate_Cabin_Temp1_signals
	},
	{
		"Climate_Cabin_Temp1_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "C"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Climate_Cabin_Temp1_Sts_signals
	},
	{
		"Climate_Cabin_Temp2",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "C"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Climate_Cabin_Temp2_signals
	},
	{
		"Climate_Cabin_Temp2_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "C"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Climate_Cabin_Temp2_Sts_signals
	},
	{
		"Close_Backlite_ButtonSts",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Close_Backlite_ButtonSts_signals
	},
	{
		"Close_Capote_ButtonSts",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Close_Capote_ButtonSts_signals
	},
	{
		"Close_Tonneau_ButtonSts",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Close_Tonneau_ButtonSts_signals
	},
	{
		"Cluster_display_type",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_CLUSTER_DISPLAY_TYPE", "PROXI_CLUSTER_DISPLAY_TYPE"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Cluster_display_type_signals
	},
	{
		"Command_01",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Command_01_signals
	},
	{
		"Command_02",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Command_02_signals
	},
	{
		"Command_03",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Command_03_signals
	},
	{
		"Command_04",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Command_04_signals
	},
	{
		"Command_05",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Command_05_signals
	},
	{
		"Command_07",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Command_07_signals
	},
	{
		"Command_08",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Command_08_signals
	},
	{
		"Command_09",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Command_09_signals
	},
	{
		"Command_10",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Command_10_signals
	},
	{
		"Command_11",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Command_11_signals
	},
	{
		"Command_12",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Command_12_signals
	},
	{
		"Command_13",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Command_13_signals
	},
	{
		"Command_14",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Command_14_signals
	},
	{
		"Command_15",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Command_15_signals
	},
	{
		"CompStat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CompStat_signals
	},
	{
		"CompressorSts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CompressorSts_signals
	},
	{
		"Connected_Services_Presence",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_CONNECTED_SERVICES_PRESENCE", "PROXI_CONNECTED_SERVICES_PRESENCE"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Connected_Services_Presence_signals
	},
	{
		"ConsumptionUnit",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ConsumptionUnit_signals
	},
	{
		"ConsumptionUnit_Req",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ConsumptionUnit_Req_signals
	},
	{
		"CruiseControlLampSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CruiseControlLampSts_signals
	},
	{
		"CruiseControlLampSts_VDCM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CruiseControlLampSts_VDCM_signals
	},
	{
		"CruiseControlOnOffSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CruiseControlOnOffSts_signals
	},
	{
		"CruiseControlSts_VDCM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CruiseControlSts_VDCM_signals
	},
	{
		"Cruise_Lamp_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Cruise_Lamp_Stat_signals
	},
	{
		"CrusCnclSwitch",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CrusCnclSwitch_signals
	},
	{
		"CurrentGear",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		CurrentGear_signals
	},
	{
		"DC_EstChargeTime1",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DC_EstChargeTime1_signals
	},
	{
		"DC_EstChargeTime2",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DC_EstChargeTime2_signals
	},
	{
		"DC_PwrLev",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DC_PwrLev_signals
	},
	{
		"DC_PwrLev_Req",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DC_PwrLev_Req_signals
	},
	{
		"DOORS_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DOORS_STAT_signals
	},
	{
		"DRIVE_STYLE_SELECTOR",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_DRIVE_STYLE_SELECTOR", "PROXI_DRIVE_STYLE_SELECTOR"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DRIVE_STYLE_SELECTOR_signals
	},
	{
		"DRV_AJAR",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		DRV_AJAR_signals
	},
	{
		"DR_LKD",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DR_LKD_signals
	},
	{
		"Damping_Tuning_Set",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_DAMPING_TUNING_SET", "PROXI_DAMPING_TUNING_SET"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Damping_Tuning_Set_signals
	},
	{
		"Damping_system_stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Damping_system_stat_signals
	},
	{
		"Day_Night_Mode",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 2, 2},
		"PN",
		{nullptr, nullptr, Day_Night_Mode__bitChangeFromATL, Day_Night_Mode__bitChangeFromATLH},
		{nullptr, nullptr, Day_Night_Mode__fromATLto, Day_Night_Mode__fromATLHto},
		1,
		Day_Night_Mode_signals
	},
	{
		"DaysToService",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, "day", "day", "day"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DaysToService_signals
	},
	{
		"DeceleratorSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DeceleratorSts_signals
	},
	{
		"Def_stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Def_stat_signals
	},
	{
		"Displacement",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_ENGINE_TYPE", "PROXI_ENGINE_TYPE"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{"liters", "liters", "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Displacement_signals
	},
	{
		"DistanceToCharge",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DistanceToCharge_signals
	},
	{
		"DistanceToService",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "km_or_mi", "km or mi"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DistanceToService_signals
	},
	{
		"DistanceUnit",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DistanceUnit_signals
	},
	{
		"Do_Not_Repeat1",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Do_Not_Repeat1_signals
	},
	{
		"Do_Not_Repeat1_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Do_Not_Repeat1_Sts_signals
	},
	{
		"Do_Not_Repeat2",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Do_Not_Repeat2_signals
	},
	{
		"Do_Not_Repeat2_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Do_Not_Repeat2_Sts_signals
	},
	{
		"Do_Not_Repeat3",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Do_Not_Repeat3_signals
	},
	{
		"Do_Not_Repeat3_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Do_Not_Repeat3_Sts_signals
	},
	{
		"DoorLockStatus",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DoorLockStatus_signals
	},
	{
		"DpfDefWarningStatus",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DpfDefWarningStatus_signals
	},
	{
		"DriveStyleSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 13},
		"ATL",
		{nullptr, nullptr, nullptr, DriveStyleSts__bitChangeFromATLH},
		{nullptr, nullptr, nullptr, DriveStyleSts__fromATLHto},
		1,
		DriveStyleSts_signals
	},
	{
		"DriverBelt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DriverBelt_signals
	},
	{
		"DriverPowerReq",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "KW", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DriverPowerReq_signals
	},
	{
		"DrvMdHMI_2",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DrvMdHMI_2_signals
	},
	{
		"DrvMdHMI_3",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DrvMdHMI_3_signals
	},
	{
		"DrvMdHMI_4",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DrvMdHMI_4_signals
	},
	{
		"DrvRqShftROT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		DrvRqShftROT_signals
	},
	{
		"Dsbl_Loss_Of_Com",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Dsbl_Loss_Of_Com_signals
	},
	{
		"EBL_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EBL_STAT_signals
	},
	{
		"EB_Power",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kW", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EB_Power_signals
	},
	{
		"ECMDriverInstruction",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"Not Found any R1 MY21",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ECMDriverInstruction_signals
	},
	{
		"ECO_MODE_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ECO_MODE_STAT_signals
	},
	{
		"EC_AudTel3B",
		true,
		{VALUE_TYPE_LONG, VALUE_TYPE_LONG},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EC_AudTel3B_signals
	},
	{
		"EC_Cluster1A",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EC_Cluster1A_signals
	},
	{
		"EC_MirrStat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EC_MirrStat_signals
	},
	{
		"ECharge_SOC",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH-WL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ECharge_SOC_signals
	},
	{
		"ELDActive",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ELDActive_signals
	},
	{
		"ELEC_STAB_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		ELEC_STAB_STAT_signals
	},
	{
		"EModeSwPsd",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EModeSwPsd_signals
	},
	{
		"EPBHoldSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 2, 4, 4},
		"PN",
		{nullptr, EPBHoldSts__bitChangeFromPN2, EPBHoldSts__bitChangeFromATL, EPBHoldSts__bitChangeFromATLH},
		{nullptr, EPBHoldSts__fromPN2to, EPBHoldSts__fromATLto, EPBHoldSts__fromATLHto},
		2,
		EPBHoldSts_signals
	},
	{
		"EPB_WARN_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		EPB_WARN_STAT_signals
	},
	{
		"EPS_Configuration_Families",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_EPS_CONFIGURATION_FAMILIES", nullptr},
		{nullptr, nullptr, "Byte", nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EPS_Configuration_Families_signals
	},
	{
		"EPS_DrvMd_CfgSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EPS_DrvMd_CfgSts_signals
	},
	{
		"EPS_MODE_REQ",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EPS_MODE_REQ_signals
	},
	{
		"EPS_MODE_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EPS_MODE_STAT_signals
	},
	{
		"EPS_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		EPS_Stat_signals
	},
	{
		"EPS_Warn_Disp_Rq",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		EPS_Warn_Disp_Rq_signals
	},
	{
		"ESCActive_Timer",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ESCActive_Timer_signals
	},
	{
		"ESC_CtrlLmp_Info",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ESC_CtrlLmp_Info_signals
	},
	{
		"ESC_DrvMd_CfgSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ESC_DrvMd_CfgSts_signals
	},
	{
		"ESC_OFF_Hrd_Sft_Button_sts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ESC_OFF_Hrd_Sft_Button_sts_signals
	},
	{
		"ESC_OFF_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ESC_OFF_STAT_signals
	},
	{
		"ESC_Sft_btn_status",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ESC_Sft_btn_status_signals
	},
	{
		"ESC_sftbtn_launch_sel",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ESC_sftbtn_launch_sel_signals
	},
	{
		"ESP_Off_IndLmp_On_Rq",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ESP_Off_IndLmp_On_Rq_signals
	},
	{
		"ESS_ENG_ST",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ESS_ENG_ST_signals
	},
	{
		"ESS_ENG_ST_PHEV",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ESS_ENG_ST_PHEV_signals
	},
	{
		"ESave",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ESave_signals
	},
	{
		"ESaveReq",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ESaveReq_signals
	},
	{
		"ETCM_Present",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ETCM_Present_signals
	},
	{
		"ETC_Control_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		ETC_Control_Stat_signals
	},
	{
		"ETC_IND_LMP",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 3, 3},
		"PN",
		{nullptr, nullptr, ETC_IND_LMP__bitChangeFromATL, ETC_IND_LMP__bitChangeFromATLH},
		{nullptr, nullptr, ETC_IND_LMP__fromATLto, ETC_IND_LMP__fromATLHto},
		1,
		ETC_IND_LMP_signals
	},
	{
		"EV_ConsumptionUnit",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EV_ConsumptionUnit_signals
	},
	{
		"EV_ConsumptionUnit_Req",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EV_ConsumptionUnit_Req_signals
	},
	{
		"EXH_BRK_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EXH_BRK_STAT_signals
	},
	{
		"E_Mode_Sts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		E_Mode_Sts_signals
	},
	{
		"Ecall_Button_Config",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_ECALL_BUTTON_CONFIG", "PROXI_ECALL_BUTTON_CONFIG"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Ecall_Button_Config_signals
	},
	{
		"Echarge_SOC_req",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Echarge_SOC_req_signals
	},
	{
		"EcoIndexOnIPC",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EcoIndexOnIPC_signals
	},
	{
		"EconShftRq",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{2, 0, 0, 0},
		"ATL",
		{EconShftRq__bitChangeFromPN, nullptr, nullptr, nullptr},
		{EconShftRq__fromPNto, nullptr, nullptr, nullptr},
		1,
		EconShftRq_signals
	},
	{
		"ElecClntHtrInletTemp",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"C", nullptr, nullptr, "degreesC"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ElecClntHtrInletTemp_signals
	},
	{
		"ElecCoolantHtrPwr",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kW", nullptr, nullptr, "kW"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ElecCoolantHtrPwr_signals
	},
	{
		"Electric_Dist_Kilometers",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"km", nullptr, "km", "km"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Electric_Dist_Kilometers_signals
	},
	{
		"Electric_Dist_Miles",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mile", nullptr, "miles", "miles"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Electric_Dist_Miles_signals
	},
	{
		"Electric_Wrench_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Electric_Wrench_Stat_signals
	},
	{
		"ElectrochromicFailSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ElectrochromicFailSts_signals
	},
	{
		"ElectrochromicSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ElectrochromicSts_signals
	},
	{
		"Enable_ClimateSchd1",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Enable_ClimateSchd1_signals
	},
	{
		"Enable_ClimateSchd1_Sts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Enable_ClimateSchd1_Sts_signals
	},
	{
		"Enable_ClimateSchd2",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Enable_ClimateSchd2_signals
	},
	{
		"Enable_ClimateSchd2_Sts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Enable_ClimateSchd2_Sts_signals
	},
	{
		"Enable_Schedule1",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Enable_Schedule1_signals
	},
	{
		"Enable_Schedule2",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Enable_Schedule2_signals
	},
	{
		"Enable_Schedule3",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Enable_Schedule3_signals
	},
	{
		"End_Time_Hr1",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Hours", "Hours"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		End_Time_Hr1_signals
	},
	{
		"End_Time_Hr1_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Hours", "Hours"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		End_Time_Hr1_Sts_signals
	},
	{
		"End_Time_Hr2",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Hours", "Hours"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		End_Time_Hr2_signals
	},
	{
		"End_Time_Hr2_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Hours", "Hours"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		End_Time_Hr2_Sts_signals
	},
	{
		"End_Time_Hr3",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Hours", "Hours"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		End_Time_Hr3_signals
	},
	{
		"End_Time_Hr3_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Hours", "Hours"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		End_Time_Hr3_Sts_signals
	},
	{
		"End_Time_Min1",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "min", "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		End_Time_Min1_signals
	},
	{
		"End_Time_Min1_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "min", "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		End_Time_Min1_Sts_signals
	},
	{
		"End_Time_Min2",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "min", "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		End_Time_Min2_signals
	},
	{
		"End_Time_Min2_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "min", "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		End_Time_Min2_Sts_signals
	},
	{
		"End_Time_Min3",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "min", "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		End_Time_Min3_signals
	},
	{
		"End_Time_Min3_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "min", "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		End_Time_Min3_Sts_signals
	},
	{
		"EngCoolTemp",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"C", "C", "degreesC", "degreesC"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EngCoolTemp_signals
	},
	{
		"EngDrvMdStat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EngDrvMdStat_signals
	},
	{
		"EngLoad_OBD",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"percent", "percent", "percent", "percent"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EngLoad_OBD_signals
	},
	{
		"EngOilIndLmp_On_Rq",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EngOilIndLmp_On_Rq_signals
	},
	{
		"EngPwrUsageDisp",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kW", nullptr, "kW", "kW"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		EngPwrUsageDisp_signals
	},
	{
		"EngRun_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 4, 3},
		"PN",
		{nullptr, nullptr, EngRun_Stat__bitChangeFromATL, EngRun_Stat__bitChangeFromATLH},
		{nullptr, nullptr, EngRun_Stat__fromATLto, EngRun_Stat__fromATLHto},
		1,
		EngRun_Stat_signals
	},
	{
		"EngTrq_Rq_ESC",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Nm", "Nm", "Nm", "Nm"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EngTrq_Rq_ESC_signals
	},
	{
		"Eng_DrvMdRq",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Eng_DrvMdRq_signals
	},
	{
		"EngineAspiration",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_ENGINE_TYPE", "PROXI_ENGINE_TYPE"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EngineAspiration_signals
	},
	{
		"EngineOilLevel",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EngineOilLevel_signals
	},
	{
		"EngineOilMin",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EngineOilMin_signals
	},
	{
		"EngineOilOverTemp",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EngineOilOverTemp_signals
	},
	{
		"EngineOilOverfill",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EngineOilOverfill_signals
	},
	{
		"EngineOilTemp",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"C", "C", "C", "degreesC"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		EngineOilTemp_signals
	},
	{
		"EngineOilTemp_MP",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EngineOilTemp_MP_signals
	},
	{
		"EnginePowerUse_Display",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EnginePowerUse_Display_signals
	},
	{
		"EngineRPM",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"RPM", "RPM", "RPM", "RPM"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EngineRPM_signals
	},
	{
		"EngineSpeedFailSts_W",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EngineSpeedFailSts_W_signals
	},
	{
		"EngineSpeed_W",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "rpm"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EngineSpeed_W_signals
	},
	{
		"EngineTorqueDriverReq",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Nm", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EngineTorqueDriverReq_signals
	},
	{
		"EngineWaterTempFailSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EngineWaterTempFailSts_signals
	},
	{
		"EngineWaterTempWarningLightSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EngineWaterTempWarningLightSts_signals
	},
	{
		"Engine_MIL_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Engine_MIL_Stat_signals
	},
	{
		"Engine_Temp_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Engine_Temp_Stat_signals
	},
	{
		"Engine_Torque_MAX",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, "PROXI_ENGINE_TORQUE_PARAMETER_MAX"},
		{nullptr, nullptr, nullptr, "Byte"},
		0,
		{nullptr, nullptr, nullptr, "Nm"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH-WL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Engine_Torque_MAX_signals
	},
	{
		"EnhancedSoundSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EnhancedSoundSts_signals
	},
	{
		"EnhancedSound_Req",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EnhancedSound_Req_signals
	},
	{
		"ErrSys_1",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ErrSys_1_signals
	},
	{
		"ErrSys_2",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ErrSys_2_signals
	},
	{
		"ErrSys_3",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ErrSys_3_signals
	},
	{
		"ErrSys_4",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ErrSys_4_signals
	},
	{
		"ErrSys_5",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ErrSys_5_signals
	},
	{
		"ErrSys_7",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ErrSys_7_signals
	},
	{
		"EstTimeofChrg_DC_Fast_100",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "min", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EstTimeofChrg_DC_Fast_100_signals
	},
	{
		"EstTimeofChrg_DC_Fast_80",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "min", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EstTimeofChrg_DC_Fast_80_signals
	},
	{
		"EstTimeofChrg_Lv1",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"min", nullptr, "min", "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EstTimeofChrg_Lv1_signals
	},
	{
		"EstTimeofChrg_Lv2",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"min", nullptr, "min", "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		EstTimeofChrg_Lv2_signals
	},
	{
		"Est_HVBatSOC_HCP",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "perc", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Est_HVBatSOC_HCP_signals
	},
	{
		"Est_HVBatSOC_VDCM",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "perc"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Est_HVBatSOC_VDCM_signals
	},
	{
		"Est_Range",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"km", nullptr, "km", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Est_Range_signals
	},
	{
		"Est_Range_ChrgStopTime",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "km", "km"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Est_Range_ChrgStopTime_signals
	},
	{
		"Est_Range_Long",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "km,mi"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Est_Range_Long_signals
	},
	{
		"ExhaustTemperature",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "degreesC", "degreesC"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ExhaustTemperature_signals
	},
	{
		"ExteriorRearReleaseSwitchSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ExteriorRearReleaseSwitchSts_signals
	},
	{
		"ExternalLightSensorLevel",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ExternalLightSensorLevel_signals
	},
	{
		"FANRequestNCA",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FANRequestNCA_signals
	},
	{
		"FCW_System_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		FCW_System_Stat_signals
	},
	{
		"FL_HS_RQ_TGW",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		FL_HS_RQ_TGW_signals
	},
	{
		"FL_VS_RQ_TGW",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FL_VS_RQ_TGW_signals
	},
	{
		"FPDM_Present",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, "PROXI_CAN_NODE_91"},
		{nullptr, nullptr, nullptr, "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FPDM_Present_signals
	},
	{
		"FR_HS_RQ_TGW",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		FR_HS_RQ_TGW_signals
	},
	{
		"FR_VS_RQ_TGW",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FR_VS_RQ_TGW_signals
	},
	{
		"FRfShVlvSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FRfShVlvSts_signals
	},
	{
		"FT_DRV_ATC_TEMP",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"degrees", "degrees", "degrees", "degrees"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 4, 4},
		"PN",
		{nullptr, nullptr, FT_DRV_ATC_TEMP__bitChangeFromATL, FT_DRV_ATC_TEMP__bitChangeFromATLH},
		{nullptr, nullptr, FT_DRV_ATC_TEMP__fromATLto, FT_DRV_ATC_TEMP__fromATLHto},
		1,
		FT_DRV_ATC_TEMP_signals
	},
	{
		"FT_DRV_ATC_TEMP_MAS",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FT_DRV_ATC_TEMP_MAS_signals
	},
	{
		"FT_FOG_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FT_FOG_STAT_signals
	},
	{
		"FT_HVAC_BLW_FN_SP",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"bar", "bar", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FT_HVAC_BLW_FN_SP_signals
	},
	{
		"FT_HVAC_CTRL_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FT_HVAC_CTRL_STAT_signals
	},
	{
		"FT_HVAC_MD_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FT_HVAC_MD_STAT_signals
	},
	{
		"FT_PSG_ATC_TEMP",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"degrees", "degrees", "degrees", "degrees"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 4, 4},
		"PN",
		{nullptr, nullptr, FT_PSG_ATC_TEMP__bitChangeFromATL, FT_PSG_ATC_TEMP__bitChangeFromATLH},
		{nullptr, nullptr, FT_PSG_ATC_TEMP__fromATLto, FT_PSG_ATC_TEMP__fromATLHto},
		1,
		FT_PSG_ATC_TEMP_signals
	},
	{
		"FT_PSG_ATC_TEMP_MAS",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FT_PSG_ATC_TEMP_MAS_signals
	},
	{
		"FT_PSG_MTC_TEMP",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"degrees", "degrees", "degrees", "degrees"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FT_PSG_MTC_TEMP_signals
	},
	{
		"FUEL_CUT_OFF_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FUEL_CUT_OFF_STAT_signals
	},
	{
		"F_DiscTemp",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "C"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		F_DiscTemp_signals
	},
	{
		"Forward_Facing_Camera",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_FORWARD_FACING_CAMERA", "PROXI_FORWARD_FACING_CAMERA"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Forward_Facing_Camera_signals
	},
	{
		"Four_WD_Service_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Four_WD_Service_Stat_signals
	},
	{
		"FrontAxleTrqEst",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Nm", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FrontAxleTrqEst_signals
	},
	{
		"FrontFogLightSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FrontFogLightSts_signals
	},
	{
		"FrontLeftLevel",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, "mm", nullptr, "mm"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FrontLeftLevel_signals
	},
	{
		"FrontRightLevel",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, "mm", nullptr, "mm"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FrontRightLevel_signals
	},
	{
		"FrontWindowsEnable",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FrontWindowsEnable_signals
	},
	{
		"Front_Int_SD_LT_Sw",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Front_Int_SD_LT_Sw_signals
	},
	{
		"Front_Int_SD_RT_Sw",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Front_Int_SD_RT_Sw_signals
	},
	{
		"FtAxlePrcntgAWD",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, "percent", nullptr, "percent"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FtAxlePrcntgAWD_signals
	},
	{
		"Ft_RrAxleLkIndRq",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Ft_RrAxleLkIndRq_signals
	},
	{
		"Ft_RrCouplingTrq_Actual",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Nm", "Nm"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Ft_RrCouplingTrq_Actual_signals
	},
	{
		"Ft_RrCouplingTrq_Desired",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Nm", "Nm"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Ft_RrCouplingTrq_Desired_signals
	},
	{
		"Ft_RrCouplingTrq_percentage",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "percent", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Ft_RrCouplingTrq_percentage_signals
	},
	{
		"Ft_Rr_SyncReq",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Ft_Rr_SyncReq_signals
	},
	{
		"FuelCons",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"microLiterPerMilliSec", "microLiterPerMilliSec", "litres/hour", "litres/hour"},
		{1.0, 1.0, 0.036, 0.036},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FuelCons_signals
	},
	{
		"FuelLevel",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "percent", "percent"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FuelLevel_signals
	},
	{
		"FuelLvlLow",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FuelLvlLow_signals
	},
	{
		"FuelType",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		FuelType_signals
	},
	{
		"Fuel_Cap_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Fuel_Cap_Stat_signals
	},
	{
		"FunctionLamp",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		FunctionLamp_signals
	},
	{
		"GF_Charge",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mg/cycle/cyl", "mg/cycle/cyl", nullptr, "mg/cycle/cyl"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		GF_Charge_signals
	},
	{
		"GPS_Date_Day",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Days", nullptr, "Days", "Days"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		GPS_Date_Day_signals
	},
	{
		"GPS_Date_Month",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Months", nullptr, "Months", "Months"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		GPS_Date_Month_signals
	},
	{
		"GPS_Date_Year",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Years", nullptr, "Years", "Years"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		GPS_Date_Year_signals
	},
	{
		"GPS_Lat",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mas", "mas", "mas", "mas"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		GPS_Lat_signals
	},
	{
		"GPS_Long",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mas", "mas", "mas", "mas"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		GPS_Long_signals
	},
	{
		"GPS_UTC_Hour",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"hr", nullptr, "h", "h"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		GPS_UTC_Hour_signals
	},
	{
		"GPS_UTC_Minute",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"min", nullptr, "min", "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		GPS_UTC_Minute_signals
	},
	{
		"GPS_UTC_Second",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", nullptr, "s", "s"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		GPS_UTC_Second_signals
	},
	{
		"GasPedalPositionFailSts_VDCM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		GasPedalPositionFailSts_VDCM_signals
	},
	{
		"GasPedalPositionFailSts_W",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		GasPedalPositionFailSts_W_signals
	},
	{
		"GasPedalPosition_VDCM",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "perc"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		GasPedalPosition_VDCM_signals
	},
	{
		"Gas_Range",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"km", nullptr, "km or mi", "km"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Gas_Range_signals
	},
	{
		"Gate_Req_PE",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Gate_Req_PE_signals
	},
	{
		"GbxOilTempFront",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "C"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		GbxOilTempFront_signals
	},
	{
		"GbxOilTempRear",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "C"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		GbxOilTempRear_signals
	},
	{
		"GearEngagedForDisplay",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		GearEngagedForDisplay_signals
	},
	{
		"GearEngagedForDisplay_VDCM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		GearEngagedForDisplay_VDCM_signals
	},
	{
		"GearEngaged_VDCM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		GearEngaged_VDCM_signals
	},
	{
		"Gear_Box_Type",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_GEAR_BOX_TYPE", "PROXI_GEAR_BOX_TYPE"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Gear_Box_Type_signals
	},
	{
		"GlobDrvMdRq",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		GlobDrvMdRq_signals
	},
	{
		"GlobDrvMdSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		GlobDrvMdSts_signals
	},
	{
		"Gr_Target",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 2, 2},
		"PN",
		{nullptr, nullptr, Gr_Target__bitChangeFromATL, Gr_Target__bitChangeFromATLH},
		{nullptr, nullptr, Gr_Target__fromATLto, Gr_Target__fromATLHto},
		1,
		Gr_Target_signals
	},
	{
		"HDCAutoDisabled",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HDCAutoDisabled_signals
	},
	{
		"HDCAutoDisabledBrakes",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HDCAutoDisabledBrakes_signals
	},
	{
		"HDCDisabled",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HDCDisabled_signals
	},
	{
		"HDCEnabled",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HDCEnabled_signals
	},
	{
		"HDCIntervention",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HDCIntervention_signals
	},
	{
		"HDCSpeed",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HDCSpeed_signals
	},
	{
		"HDCUnavailable4WDlow",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HDCUnavailable4WDlow_signals
	},
	{
		"HDCUserFdBck",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HDCUserFdBck_signals
	},
	{
		"HDLT_LVL_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HDLT_LVL_STAT_signals
	},
	{
		"HEV_EVT_MD",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HEV_EVT_MD_signals
	},
	{
		"HEV_LMP_RQ",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HEV_LMP_RQ_signals
	},
	{
		"HIBEAM_ON",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HIBEAM_ON_signals
	},
	{
		"HILL_DES_STAT",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		HILL_DES_STAT_signals
	},
	{
		"HILL_DES_STAT_DT",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HILL_DES_STAT_DT_signals
	},
	{
		"HI_BEAM_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HI_BEAM_STAT_signals
	},
	{
		"HOOD_AJAR_STATUS",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HOOD_AJAR_STATUS_signals
	},
	{
		"HP_DrvMd_CfgSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HP_DrvMd_CfgSts_signals
	},
	{
		"HP_EngPwrMd_BLACK",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"hp", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HP_EngPwrMd_BLACK_signals
	},
	{
		"HP_MODE_SEL",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HP_MODE_SEL_signals
	},
	{
		"HP_MODE_STS",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HP_MODE_STS_signals
	},
	{
		"HSW_RQ_TGW",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		HSW_RQ_TGW_signals
	},
	{
		"HTAuxPmpMontrngRPM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HTAuxPmpMontrngRPM_signals
	},
	{
		"HTAuxPmpRPMAct",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"RPM", nullptr, "rpm", "rpm"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HTAuxPmpRPMAct_signals
	},
	{
		"HTCabVlvPosn",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"percent", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HTCabVlvPosn_signals
	},
	{
		"HTShtOffVlvReq",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HTShtOffVlvReq_signals
	},
	{
		"HVACPwrUsageDisp",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kW", nullptr, "kW", "kW"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HVACPwrUsageDisp_signals
	},
	{
		"HVAC_ECO_Mode_Sel",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HVAC_ECO_Mode_Sel_signals
	},
	{
		"HVAC_ECO_Mode_Sel_Req",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HVAC_ECO_Mode_Sel_Req_signals
	},
	{
		"HVBatCellVltMax",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Volts", nullptr, "Volts", "Volts"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HVBatCellVltMax_signals
	},
	{
		"HVBatCellVltMin",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Volts", nullptr, "Volts", "Volts"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HVBatCellVltMin_signals
	},
	{
		"HVBatCntctrStat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HVBatCntctrStat_signals
	},
	{
		"HVBatCrnt",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"A", nullptr, "Amp", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HVBatCrnt_signals
	},
	{
		"HVBatIsolStat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HVBatIsolStat_signals
	},
	{
		"HVBatMod_NumMaxVlt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HVBatMod_NumMaxVlt_signals
	},
	{
		"HVBatMod_NumMinVlt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HVBatMod_NumMinVlt_signals
	},
	{
		"HVBatPk_CellNumMaxVlt",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Volts", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HVBatPk_CellNumMaxVlt_signals
	},
	{
		"HVBatPk_CellNumMinVlt",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Volts", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HVBatPk_CellNumMinVlt_signals
	},
	{
		"HVBatSOCV_HCP",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		HVBatSOCV_HCP_signals
	},
	{
		"HVBatSOC_HCP",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{"HVBatterySOC_DisplayV", nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"percent", nullptr, "percent", "percent"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		HVBatSOC_HCP_signals
	},
	{
		"HVBatSOH",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "percent", "percent"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HVBatSOH_signals
	},
	{
		"HVBatVlt",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Volts", nullptr, "Volt", "Volts"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HVBatVlt_signals
	},
	{
		"HVBat_CoolantLvlLo",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HVBat_CoolantLvlLo_signals
	},
	{
		"HVBatteryTempForDisplay",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "C"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HVBatteryTempForDisplay_signals
	},
	{
		"HVILWrn",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HVILWrn_signals
	},
	{
		"HVY_EXH_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HVY_EXH_STAT_signals
	},
	{
		"HV_Battery_Capacity",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_HV_BATTERY_CAPACITY", "PROXI_HV_BATTERY_CAPACITY"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HV_Battery_Capacity_signals
	},
	{
		"HV_Battery_Pack",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, "PROXI_HV_BATTERY_PACK"},
		{nullptr, nullptr, nullptr, "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HV_Battery_Pack_signals
	},
	{
		"HiBmLvr_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HiBmLvr_Stat_signals
	},
	{
		"HybridDriveModeSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		HybridDriveModeSts_signals
	},
	{
		"Hybrid_Dist_Kilometers",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"km", nullptr, "km", "km"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Hybrid_Dist_Kilometers_signals
	},
	{
		"Hybrid_Dist_Miles",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mile", nullptr, "miles", "miles"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Hybrid_Dist_Miles_signals
	},
	{
		"IBS_I_BATT",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"A", "A", nullptr, "A"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IBS_I_BATT_signals
	},
	{
		"IBS_SOC",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"percent", "percent", "percent", "percent"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IBS_SOC_signals
	},
	{
		"IBS_T_BATT",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"C", "C", "C", "degreesC"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IBS_T_BATT_signals
	},
	{
		"IBS_V_BATT",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Volts", "Volts", "V", "V"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IBS_V_BATT_signals
	},
	{
		"ICS_KNOB1_DIR",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		ICS_KNOB1_DIR_signals
	},
	{
		"ICS_KNOB1_VAL",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		ICS_KNOB1_VAL_signals
	},
	{
		"ICS_KNOB2_DIR",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_KNOB2_DIR_signals
	},
	{
		"ICS_KNOB2_VAL",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_KNOB2_VAL_signals
	},
	{
		"ICS_KNOB3_DIR",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_KNOB3_DIR_signals
	},
	{
		"ICS_KNOB3_VAL",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		ICS_KNOB3_VAL_signals
	},
	{
		"ICS_R_L_BlowerDown",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_R_L_BlowerDown_signals
	},
	{
		"ICS_R_L_BlowerUp",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_R_L_BlowerUp_signals
	},
	{
		"ICS_R_L_TempDown",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_R_L_TempDown_signals
	},
	{
		"ICS_R_L_TempUp",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_R_L_TempUp_signals
	},
	{
		"ICS_btn_0",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_btn_0_signals
	},
	{
		"ICS_btn_1",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		ICS_btn_1_signals
	},
	{
		"ICS_btn_12",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		ICS_btn_12_signals
	},
	{
		"ICS_btn_12_DT",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_btn_12_DT_signals
	},
	{
		"ICS_btn_13",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_btn_13_signals
	},
	{
		"ICS_btn_16",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_btn_16_signals
	},
	{
		"ICS_btn_17",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_btn_17_signals
	},
	{
		"ICS_btn_18",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_btn_18_signals
	},
	{
		"ICS_btn_24",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_btn_24_signals
	},
	{
		"ICS_btn_26",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_btn_26_signals
	},
	{
		"ICS_btn_27",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_btn_27_signals
	},
	{
		"ICS_btn_28",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_btn_28_signals
	},
	{
		"ICS_btn_29",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_btn_29_signals
	},
	{
		"ICS_btn_30",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_btn_30_signals
	},
	{
		"ICS_btn_31",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_btn_31_signals
	},
	{
		"ICS_btn_32",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_btn_32_signals
	},
	{
		"ICS_btn_33",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_btn_33_signals
	},
	{
		"ICS_btn_40",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_btn_40_signals
	},
	{
		"ICS_btn_5",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_btn_5_signals
	},
	{
		"ICS_btn_9",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "0.0", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ICS_btn_9_signals
	},
	{
		"IGN_OFF_TIME_LNG",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"min", "min", nullptr, "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IGN_OFF_TIME_LNG_signals
	},
	{
		"IMPACT_A",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IMPACT_A_signals
	},
	{
		"IMPACT_B",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IMPACT_B_signals
	},
	{
		"IMPACT_C",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IMPACT_C_signals
	},
	{
		"IMPACT_D",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IMPACT_D_signals
	},
	{
		"IMPACT_E",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IMPACT_E_signals
	},
	{
		"IMPACT_F",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IMPACT_F_signals
	},
	{
		"IMPACT_G",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IMPACT_G_signals
	},
	{
		"IMPACT_H",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IMPACT_H_signals
	},
	{
		"IMPACT_I",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IMPACT_I_signals
	},
	{
		"IMPACT_K",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IMPACT_K_signals
	},
	{
		"IMPACT_L",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IMPACT_L_signals
	},
	{
		"IMPACT_M",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IMPACT_M_signals
	},
	{
		"IMPACT_N",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"Not Found any R1 MY21",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IMPACT_N_signals
	},
	{
		"IMPACT_O",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IMPACT_O_signals
	},
	{
		"IMPACT_Tgl",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 2, 2},
		"PN",
		{nullptr, nullptr, IMPACT_Tgl__bitChangeFromATL, IMPACT_Tgl__bitChangeFromATLH},
		{nullptr, nullptr, IMPACT_Tgl__fromATLto, IMPACT_Tgl__fromATLHto},
		1,
		IMPACT_Tgl_signals
	},
	{
		"IMPACT_X",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IMPACT_X_signals
	},
	{
		"ITBM_BRK_SW",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ITBM_BRK_SW_signals
	},
	{
		"ITBM_BrkStyle",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ITBM_BrkStyle_signals
	},
	{
		"ITBM_GAIN_STAT",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ITBM_GAIN_STAT_signals
	},
	{
		"ITBM_TrlrStat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ITBM_TrlrStat_signals
	},
	{
		"IgnPosSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{1, 1, 0, 0},
		"ATLH",
		{IgnPosSts__bitChangeFromPN, IgnPosSts__bitChangeFromPN2, nullptr, nullptr},
		{IgnPosSts__fromPNto, IgnPosSts__fromPN2to, nullptr, nullptr},
		1,
		IgnPosSts_signals
	},
	{
		"Inst_Fuel_Econ",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kmpl", "kmpl", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Inst_Fuel_Econ_signals
	},
	{
		"InstantaneousFuelConsumption1",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		InstantaneousFuelConsumption1_signals
	},
	{
		"InstantaneousFuelConsumption2",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		InstantaneousFuelConsumption2_signals
	},
	{
		"InstantaneousFuelConsumption3",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		InstantaneousFuelConsumption3_signals
	},
	{
		"IntakePressure_2",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "kPa", "kPa"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IntakePressure_2_signals
	},
	{
		"IntkAirTemp",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"C", "C", "C", "C"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IntkAirTemp_signals
	},
	{
		"IntkAirTempIntrClr",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, "C", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IntkAirTempIntrClr_signals
	},
	{
		"IsolationResistance",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kOhm", nullptr, "kOhm", "kOhm"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		IsolationResistance_signals
	},
	{
		"KeepHotCold",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		KeepHotCold_signals
	},
	{
		"KeepHotCold_Req",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		KeepHotCold_Req_signals
	},
	{
		"KeepHotCold_Sts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		KeepHotCold_Sts_signals
	},
	{
		"KeepHotCold_VDCM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		KeepHotCold_VDCM_signals
	},
	{
		"KeyInIgn",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		KeyInIgn_signals
	},
	{
		"LANE_DEPART_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LANE_DEPART_STAT_signals
	},
	{
		"LDW_LEDControlSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LDW_LEDControlSts_signals
	},
	{
		"LHFWheelSpeed",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Km/h", "Km/h"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LHFWheelSpeed_signals
	},
	{
		"LHF_Spin",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LHF_Spin_signals
	},
	{
		"LHRWheelSpeed",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Km/h", "Km/h"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LHRWheelSpeed_signals
	},
	{
		"LHR_Spin",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LHR_Spin_signals
	},
	{
		"LHTurnLightFault_1",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LHTurnLightFault_1_signals
	},
	{
		"LHTurnLightFault_2",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LHTurnLightFault_2_signals
	},
	{
		"LIFT_GATE_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LIFT_GATE_STAT_signals
	},
	{
		"LOBEAM_ON",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LOBEAM_ON_signals
	},
	{
		"LRWS_ST",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 2, 2},
		"PN",
		{nullptr, nullptr, LRWS_ST__bitChangeFromATL, LRWS_ST__bitChangeFromATLH},
		{nullptr, nullptr, LRWS_ST__fromATLto, LRWS_ST__fromATLHto},
		1,
		LRWS_ST_signals
	},
	{
		"LRW_PLRTY",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LRW_PLRTY_signals
	},
	{
		"LTR_CoolantTemp",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"C", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LTR_CoolantTemp_signals
	},
	{
		"LTR_TARGET_TEMP",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"C", "C", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LTR_TARGET_TEMP_signals
	},
	{
		"LT_DIST",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"cm", "cm", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LT_DIST_signals
	},
	{
		"LT_EXH_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LT_EXH_STAT_signals
	},
	{
		"L_R_AJAR",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		L_R_AJAR_signals
	},
	{
		"L_R_Req_PE",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		L_R_Req_PE_signals
	},
	{
		"Lane_Sense_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Lane_Sense_Stat_signals
	},
	{
		"LatAcceleration",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mPerSecSq", "mPerSecSq", "mPerSecSq", "mPerSecSq"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LatAcceleration_signals
	},
	{
		"LatAccelerationFailSts_BSM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LatAccelerationFailSts_BSM_signals
	},
	{
		"LaunchRPMsetting2_ESC",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"rpm", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LaunchRPMsetting2_ESC_signals
	},
	{
		"Launch_RPM_Selected_Setting2",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"rpm", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Launch_RPM_Selected_Setting2_signals
	},
	{
		"Launch_Sft_Btn_status",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Launch_Sft_Btn_status_signals
	},
	{
		"Limit_Max_Power_Sel",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Limit_Max_Power_Sel_signals
	},
	{
		"Limit_Max_Power_Sel_Req",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Limit_Max_Power_Sel_Req_signals
	},
	{
		"LongAcceleration",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mPerSecSq", "mPerSecSq", "mPerSecSq", "mPerSecSq"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LongAcceleration_signals
	},
	{
		"LongAccelerationFailSts_BSM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LongAccelerationFailSts_BSM_signals
	},
	{
		"LwsAngleType",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LwsAngleType_signals
	},
	{
		"LwsSpeed",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "degrees/s", "degrees/s"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		LwsSpeed_signals
	},
	{
		"MAP_ENG",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kPA", "kPA", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MAP_ENG_signals
	},
	{
		"MCPA_MotorTempForDisplay",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "C"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MCPA_MotorTempForDisplay_signals
	},
	{
		"MCPB_MotorTempForDisplay",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "C"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MCPB_MotorTempForDisplay_signals
	},
	{
		"MCPC_MotorTempForDisplay",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "C"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MCPC_MotorTempForDisplay_signals
	},
	{
		"MIL_OnRq_BPCM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MIL_OnRq_BPCM_signals
	},
	{
		"MOOD_LGT_INTS",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"percent", "percent", nullptr, "percent"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MOOD_LGT_INTS_signals
	},
	{
		"MRM_Status",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MRM_Status_signals
	},
	{
		"MRM_Status_C2",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MRM_Status_C2_signals
	},
	{
		"MaxEngineTorque",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Nm", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MaxEngineTorque_signals
	},
	{
		"MdsAct",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MdsAct_signals
	},
	{
		"MemRq_FobNum",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MemRq_FobNum_signals
	},
	{
		"Mem_D_Pos_Rq",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Mem_D_Pos_Rq_signals
	},
	{
		"Mem_D_Rc_Rq",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Mem_D_Rc_Rq_signals
	},
	{
		"Mem_D_Sv_Rq",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Mem_D_Sv_Rq_signals
	},
	{
		"MilLampStat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		MilLampStat_signals
	},
	{
		"MirrAdj_P_Dn",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MirrAdj_P_Dn_signals
	},
	{
		"MirrAdj_P_Lt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MirrAdj_P_Lt_signals
	},
	{
		"MirrAdj_P_Rt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MirrAdj_P_Rt_signals
	},
	{
		"MirrAdj_P_Up",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MirrAdj_P_Up_signals
	},
	{
		"MirrFld_Rq_P",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MirrFld_Rq_P_signals
	},
	{
		"Model_Equipement",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_MODEL_EQUIPAMENT", "PROXI_MODEL_EQUIPAMENT"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Model_Equipement_signals
	},
	{
		"Motor1PowerUse_Display",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "kW"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Motor1PowerUse_Display_signals
	},
	{
		"Motor2PowerUse_Display",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "kW"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Motor2PowerUse_Display_signals
	},
	{
		"Motor3PowerUse_Display",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "kW"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Motor3PowerUse_Display_signals
	},
	{
		"MotorsPowerUse_Display",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "kW"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MotorsPowerUse_Display_signals
	},
	{
		"MtrAPwrUsageDisp",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "kW"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MtrAPwrUsageDisp_signals
	},
	{
		"MtrBPwrUsageDisp",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "kW"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MtrBPwrUsageDisp_signals
	},
	{
		"MtrPwrUsageDisp",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kW", nullptr, "kW", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		MtrPwrUsageDisp_signals
	},
	{
		"NAT_GAS_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		NAT_GAS_STAT_signals
	},
	{
		"N_Turb",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "RPM", "RPM"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		N_Turb_signals
	},
	{
		"NetCfg_VRM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_CAN_NODE_127", "PROXI_CAN_NODE_127"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		NetCfg_VRM_signals
	},
	{
		"Next_Charge_EndDay",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Next_Charge_EndDay_signals
	},
	{
		"Next_Charge_End_Time_Hr",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Hours", "Hours"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Next_Charge_End_Time_Hr_signals
	},
	{
		"Next_Charge_End_Time_Min",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "min", "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Next_Charge_End_Time_Min_signals
	},
	{
		"Next_Charge_StartDay",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Next_Charge_StartDay_signals
	},
	{
		"Next_Charge_Start_Time_Hr",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Hours", "Hours"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Next_Charge_Start_Time_Hr_signals
	},
	{
		"Next_Charge_Start_Time_Min",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "min", "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Next_Charge_Start_Time_Min_signals
	},
	{
		"Next_Climate_Day",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Next_Climate_Day_signals
	},
	{
		"Next_Climate_Time_Hr",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Hours", "Hours"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Next_Climate_Time_Hr_signals
	},
	{
		"Next_Climate_Time_Min",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "min", "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Next_Climate_Time_Min_signals
	},
	{
		"Next_SchCabin_Temp",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "C"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Next_SchCabin_Temp_signals
	},
	{
		"NumTrlAxles",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		NumTrlAxles_signals
	},
	{
		"NumTrlAxles_TTPM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		NumTrlAxles_TTPM_signals
	},
	{
		"NumTrlTires",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		NumTrlTires_signals
	},
	{
		"NumTrlTires_TTPM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		NumTrlTires_TTPM_signals
	},
	{
		"OILTempChime",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		OILTempChime_signals
	},
	{
		"OIL_IND_LMP_FLSH",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		OIL_IND_LMP_FLSH_signals
	},
	{
		"OIL_LEVEL_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		OIL_LEVEL_STAT_signals
	},
	{
		"OIL_PRESS",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kpag", "kpag", "kpag", "kPaG"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		OIL_PRESS_signals
	},
	{
		"Odometer",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"km", "km", "km", "km"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Odometer_signals
	},
	{
		"OffRd_FL_Lvl",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, "mm", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		OffRd_FL_Lvl_signals
	},
	{
		"OffRd_FR_Lvl",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, "mm", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		OffRd_FR_Lvl_signals
	},
	{
		"OffRd_RL_Lvl",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, "mm", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		OffRd_RL_Lvl_signals
	},
	{
		"OffRd_RR_Lvl",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, "mm", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		OffRd_RR_Lvl_signals
	},
	{
		"OilLifeLeft",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"percent", "percent", nullptr, "percent"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		OilLifeLeft_signals
	},
	{
		"Oil_Pressure_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Oil_Pressure_Stat_signals
	},
	{
		"Oil_Temp_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Oil_Temp_Stat_signals
	},
	{
		"Open_Backlite_ButtonSts",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Open_Backlite_ButtonSts_signals
	},
	{
		"Open_Capote_ButtonSts",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Open_Capote_ButtonSts_signals
	},
	{
		"Open_Tonneau_ButtonSts",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Open_Tonneau_ButtonSts_signals
	},
	{
		"OperationalModeSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		OperationalModeSts_signals
	},
	{
		"OverSteering",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "percent", "perc"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		OverSteering_signals
	},
	{
		"Over_Temp_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Over_Temp_Stat_signals
	},
	{
		"PANEL_INTS",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"percent", "percent", nullptr, "percent"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		PANEL_INTS_signals
	},
	{
		"PARK_BRAKE_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PARK_BRAKE_STAT_signals
	},
	{
		"PARK_BRK_EGD",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PARK_BRK_EGD_signals
	},
	{
		"PARK_LMP_ON",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PARK_LMP_ON_signals
	},
	{
		"POS_LIGHT_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		POS_LIGHT_STAT_signals
	},
	{
		"PPPA_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PPPA_STAT_signals
	},
	{
		"PRNDL_DISP",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 13, 13},
		"PN",
		{nullptr, nullptr, PRNDL_DISP__bitChangeFromATL, PRNDL_DISP__bitChangeFromATLH},
		{nullptr, nullptr, PRNDL_DISP__fromATLto, PRNDL_DISP__fromATLHto},
		1,
		PRNDL_DISP_signals
	},
	{
		"PRND_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 8, 8},
		"PN",
		{nullptr, nullptr, PRND_STAT__bitChangeFromATL, PRND_STAT__bitChangeFromATLH},
		{nullptr, nullptr, PRND_STAT__fromATLto, PRND_STAT__fromATLHto},
		1,
		PRND_STAT_signals
	},
	{
		"PSD_LT_DrStat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PSD_LT_DrStat_signals
	},
	{
		"PSD_RT_DrStat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PSD_RT_DrStat_signals
	},
	{
		"PSG_ODS_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PSG_ODS_STAT_signals
	},
	{
		"PSI_EnableSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PSI_EnableSts_signals
	},
	{
		"PSI_Gr1_RPM",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"rpm", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PSI_Gr1_RPM_signals
	},
	{
		"PSI_Gr1_RPM_SET",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"rpm", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PSI_Gr1_RPM_SET_signals
	},
	{
		"PSI_Gr2_RPM",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"rpm", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PSI_Gr2_RPM_signals
	},
	{
		"PSI_Gr2_RPM_SET",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"rpm", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PSI_Gr2_RPM_SET_signals
	},
	{
		"PSI_Gr3_RPM",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"rpm", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PSI_Gr3_RPM_signals
	},
	{
		"PSI_Gr3_RPM_SET",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"rpm", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PSI_Gr3_RPM_SET_signals
	},
	{
		"PSI_Gr4_RPM",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"rpm", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PSI_Gr4_RPM_signals
	},
	{
		"PSI_Gr4_RPM_SET",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"rpm", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PSI_Gr4_RPM_SET_signals
	},
	{
		"PSI_Gr5_RPM",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"rpm", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PSI_Gr5_RPM_signals
	},
	{
		"PSI_Gr5_RPM_SET",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"rpm", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PSI_Gr5_RPM_SET_signals
	},
	{
		"PSI_Max_RPM",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"rpm", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PSI_Max_RPM_signals
	},
	{
		"PSI_RPM_Reset",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PSI_RPM_Reset_signals
	},
	{
		"PSI_Rq",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PSI_Rq_signals
	},
	{
		"PS_SysType",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PS_SysType_signals
	},
	{
		"PTS_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PTS_STAT_signals
	},
	{
		"PW_Adj_P",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PW_Adj_P_signals
	},
	{
		"PW_Adj_RL",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PW_Adj_RL_signals
	},
	{
		"PW_Adj_RR",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PW_Adj_RR_signals
	},
	{
		"PW_LKOUT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PW_LKOUT_signals
	},
	{
		"PaddlesModeReq",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PaddlesModeReq_signals
	},
	{
		"PaddlesModeSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PaddlesModeSts_signals
	},
	{
		"Paddles_DrvMd_CfgSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Paddles_DrvMd_CfgSts_signals
	},
	{
		"Pass_Door_Ajar_Status",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Pass_Door_Ajar_Status_signals
	},
	{
		"PassengerBELT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 3, 3},
		"PN",
		{nullptr, nullptr, PassengerBELT__bitChangeFromATL, PassengerBELT__bitChangeFromATLH},
		{nullptr, nullptr, PassengerBELT__fromATLto, PassengerBELT__fromATLHto},
		1,
		PassengerBELT_signals
	},
	{
		"PdlPosActual_VDCM",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "perc"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PdlPosActual_VDCM_signals
	},
	{
		"PitchAngle",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"degrees", "degrees", "degrees", "degrees"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PitchAngle_signals
	},
	{
		"PowerLevel",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PowerLevel_signals
	},
	{
		"PowerLevelReq",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PowerLevelReq_signals
	},
	{
		"PowerMode",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 1, 1},
		"PN",
		{nullptr, nullptr, PowerMode__bitChangeFromATL, PowerMode__bitChangeFromATLH},
		{nullptr, nullptr, PowerMode__fromATLto, PowerMode__fromATLHto},
		1,
		PowerMode_signals
	},
	{
		"PowerUnit",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 3},
		"PN",
		{nullptr, nullptr, nullptr, PowerUnit__bitChangeFromATLH},
		{nullptr, nullptr, nullptr, PowerUnit__fromATLHto},
		1,
		PowerUnit_signals
	},
	{
		"Power_Top_Control_Module",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_CAN_NODE_101", "PROXI_CAN_NODE_101"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Power_Top_Control_Module_signals
	},
	{
		"PowertrainPrplsnActv",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PowertrainPrplsnActv_signals
	},
	{
		"PowertrainPrplsnActv_VDCM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PowertrainPrplsnActv_VDCM_signals
	},
	{
		"PrcntCplt",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"percent", "percent", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PrcntCplt_signals
	},
	{
		"PreHtIndLmp_On_Rq",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PreHtIndLmp_On_Rq_signals
	},
	{
		"PressureUnit",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 2, 2},
		"PN",
		{nullptr, nullptr, PressureUnit__bitChangeFromATL, PressureUnit__bitChangeFromATLH},
		{nullptr, nullptr, PressureUnit__fromATLto, PressureUnit__fromATLHto},
		1,
		PressureUnit_signals
	},
	{
		"Program_Single_TPM",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Program_Single_TPM_signals
	},
	{
		"PrplsnSysAtv",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PrplsnSysAtv_signals
	},
	{
		"PwrtrnHV_IsolStat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		PwrtrnHV_IsolStat_signals
	},
	{
		"RACE_CLDWN_BATT_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RACE_CLDWN_BATT_STAT_signals
	},
	{
		"RACE_CLDWN_DEAC_TIME",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RACE_CLDWN_DEAC_TIME_signals
	},
	{
		"RACE_CLDWN_ON_OFF_REQ",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RACE_CLDWN_ON_OFF_REQ_signals
	},
	{
		"RACE_CLDWN_SEL",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RACE_CLDWN_SEL_signals
	},
	{
		"RAD_FAN1_STAT",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"percent", "percent", nullptr, "percent"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RAD_FAN1_STAT_signals
	},
	{
		"RECIRC_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RECIRC_STAT_signals
	},
	{
		"REF_VEH_SPEED",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "kph"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		REF_VEH_SPEED_signals
	},
	{
		"RHFWheelSpeed",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Km/h", "Km/h"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RHFWheelSpeed_signals
	},
	{
		"RHF_Spin",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RHF_Spin_signals
	},
	{
		"RHRWheelSpeed",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Km/h", "Km/h"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RHRWheelSpeed_signals
	},
	{
		"RHR_Spin",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RHR_Spin_signals
	},
	{
		"RHTurnLightFault_1",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RHTurnLightFault_1_signals
	},
	{
		"RHTurnLightFault_2",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RHTurnLightFault_2_signals
	},
	{
		"RL_HEAT_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RL_HEAT_STAT_signals
	},
	{
		"RL_HndlSw",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RL_HndlSw_signals
	},
	{
		"RRM_VP_LEVEL",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_RRM_VP_LEVEL", "PROXI_RRM_VP_LEVEL"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RRM_VP_LEVEL_signals
	},
	{
		"RR_DR_UNLKD",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RR_DR_UNLKD_signals
	},
	{
		"RR_HEAT_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RR_HEAT_STAT_signals
	},
	{
		"RR_HndlSw",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RR_HndlSw_signals
	},
	{
		"RT_DIST",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"cm", "cm", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RT_DIST_signals
	},
	{
		"R_DiscTemp",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "C"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		R_DiscTemp_signals
	},
	{
		"R_FOG_RQ",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		R_FOG_RQ_signals
	},
	{
		"R_HVAC_BLW_FN_SP",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"bar", nullptr, nullptr, "Bars"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		R_HVAC_BLW_FN_SP_signals
	},
	{
		"R_HVAC_CTRL_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		R_HVAC_CTRL_STAT_signals
	},
	{
		"R_HVAC_MD_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		R_HVAC_MD_STAT_signals
	},
	{
		"R_R_AJAR",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		R_R_AJAR_signals
	},
	{
		"R_R_Req_PE",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		R_R_Req_PE_signals
	},
	{
		"RadioTractionControl_Ind",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RadioTractionControl_Ind_signals
	},
	{
		"ReagentRemainingDist",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "km", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ReagentRemainingDist_signals
	},
	{
		"RearAxleTrqEst",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Nm", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RearAxleTrqEst_signals
	},
	{
		"RearLeftLevel",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mm", "mm", nullptr, "mm"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RearLeftLevel_signals
	},
	{
		"RearModeCntrl",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RearModeCntrl_signals
	},
	{
		"RearRightLevel",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mm", "mm", nullptr, "mm"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RearRightLevel_signals
	},
	{
		"Rear_ICS_HVACPowerCntrl",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Rear_ICS_HVACPowerCntrl_signals
	},
	{
		"Rel_Pdl_ENG",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Volts", "Volts", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Rel_Pdl_ENG_signals
	},
	{
		"Rel_Thrt_ENG",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Volts", "Volts", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Rel_Thrt_ENG_signals
	},
	{
		"RemSt_Inhibit",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "0.0"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RemSt_Inhibit_signals
	},
	{
		"RemoteStart",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RemoteStart_signals
	},
	{
		"ResetTripAPlusACK",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ResetTripAPlusACK_signals
	},
	{
		"ResetTripBPlusACK",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ResetTripBPlusACK_signals
	},
	{
		"ResumeSwitch",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ResumeSwitch_signals
	},
	{
		"ReverseGearStatus",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ReverseGearStatus_signals
	},
	{
		"RollAngle",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"degrees", "degrees", "degrees", "degrees"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RollAngle_signals
	},
	{
		"Roof_Elec_ButtonSts",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Roof_Elec_ButtonSts_signals
	},
	{
		"RrAxleLkIndRq",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RrAxleLkIndRq_signals
	},
	{
		"RrLkTrq",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "Nm"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RrLkTrq_signals
	},
	{
		"RunFlatTireLow",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		RunFlatTireLow_signals
	},
	{
		"SD_LO_Status",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SD_LO_Status_signals
	},
	{
		"SEAT_BELT_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SEAT_BELT_STAT_signals
	},
	{
		"SHFT_PROG",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 12, 13},
		"PN",
		{nullptr, nullptr, SHFT_PROG__bitChangeFromATL, SHFT_PROG__bitChangeFromATLH},
		{nullptr, nullptr, SHFT_PROG__fromATLto, SHFT_PROG__fromATLHto},
		2,
		SHFT_PROG_signals
	},
	{
		"SOC_Max_Lev",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SOC_Max_Lev_signals
	},
	{
		"SOC_Max_Lev_Req",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SOC_Max_Lev_Req_signals
	},
	{
		"SPEED_CTRL_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SPEED_CTRL_STAT_signals
	},
	{
		"SPEED_LMT_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SPEED_LMT_STAT_signals
	},
	{
		"SRS_IndLmp_Rq",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 2, 2},
		"PN",
		{nullptr, nullptr, SRS_IndLmp_Rq__bitChangeFromATL, SRS_IndLmp_Rq__bitChangeFromATLH},
		{nullptr, nullptr, SRS_IndLmp_Rq__fromATLto, SRS_IndLmp_Rq__fromATLHto},
		1,
		SRS_IndLmp_Rq_signals
	},
	{
		"SRS_LMP_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 3, 3},
		"PN",
		{nullptr, nullptr, SRS_LMP_STAT__bitChangeFromATL, SRS_LMP_STAT__bitChangeFromATLH},
		{nullptr, nullptr, SRS_LMP_STAT__fromATLto, SRS_LMP_STAT__fromATLHto},
		1,
		SRS_LMP_STAT_signals
	},
	{
		"SRT_1000ftTmB",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Sec", "Sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_1000ftTmB_signals
	},
	{
		"SRT_1000ftTmC",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Sec", "Sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_1000ftTmC_signals
	},
	{
		"SRT_1000ftTmL",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Sec", "Sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_1000ftTmL_signals
	},
	{
		"SRT_1000ftTm_B",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Sec", "Sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_1000ftTm_B_signals
	},
	{
		"SRT_1000ftTm_C",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Sec", "Sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_1000ftTm_C_signals
	},
	{
		"SRT_1000ftTm_L",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Sec", "Sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_1000ftTm_L_signals
	},
	{
		"SRT_100MPHTMB",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_100MPHTMB_signals
	},
	{
		"SRT_100MPHTMC",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_100MPHTMC_signals
	},
	{
		"SRT_100MPHTML",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_100MPHTML_signals
	},
	{
		"SRT_100MPHTM_B",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_100MPHTM_B_signals
	},
	{
		"SRT_100MPHTM_C",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_100MPHTM_C_signals
	},
	{
		"SRT_100MPHTM_L",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_100MPHTM_L_signals
	},
	{
		"SRT_330ftTmB",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_330ftTmB_signals
	},
	{
		"SRT_330ftTmC",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_330ftTmC_signals
	},
	{
		"SRT_330ftTmL",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_330ftTmL_signals
	},
	{
		"SRT_330ftTm_B",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_330ftTm_B_signals
	},
	{
		"SRT_330ftTm_C",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_330ftTm_C_signals
	},
	{
		"SRT_330ftTm_L",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_330ftTm_L_signals
	},
	{
		"SRT_60FTTMB",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_60FTTMB_signals
	},
	{
		"SRT_60FTTMC",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_60FTTMC_signals
	},
	{
		"SRT_60FTTML",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_60FTTML_signals
	},
	{
		"SRT_60FTTM_B",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_60FTTM_B_signals
	},
	{
		"SRT_60FTTM_C",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_60FTTM_C_signals
	},
	{
		"SRT_60FTTM_L",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_60FTTM_L_signals
	},
	{
		"SRT_60MPHTMB",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_60MPHTMB_signals
	},
	{
		"SRT_60MPHTMC",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_60MPHTMC_signals
	},
	{
		"SRT_60MPHTML",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_60MPHTML_signals
	},
	{
		"SRT_60MPHTM_B",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_60MPHTM_B_signals
	},
	{
		"SRT_60MPHTM_C",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_60MPHTM_C_signals
	},
	{
		"SRT_60MPHTM_L",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_60MPHTM_L_signals
	},
	{
		"SRT_BRKDISTC_M",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"m", "m", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_BRKDISTC_M_signals
	},
	{
		"SRT_BRKDISTC_US",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"yards", "yards", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_BRKDISTC_US_signals
	},
	{
		"SRT_BRKDISTL_M",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"m", "m", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_BRKDISTL_M_signals
	},
	{
		"SRT_BRKDISTL_US",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"yards", "yards", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_BRKDISTL_US_signals
	},
	{
		"SRT_BRKSPDC_M",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kmph", "kmph", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_BRKSPDC_M_signals
	},
	{
		"SRT_BRKSPDC_US",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mph", "mph", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_BRKSPDC_US_signals
	},
	{
		"SRT_BRKSPDL_M",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kmph", "kmph", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_BRKSPDL_M_signals
	},
	{
		"SRT_BRKSPDL_US",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mph", "mph", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_BRKSPDL_US_signals
	},
	{
		"SRT_BrkDistB_M",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"m", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_BrkDistB_M_signals
	},
	{
		"SRT_BrkDistB_US",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"yards", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_BrkDistB_US_signals
	},
	{
		"SRT_BrkSpdB_M",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"km/h", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_BrkSpdB_M_signals
	},
	{
		"SRT_BrkSpdB_US",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mph", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_BrkSpdB_US_signals
	},
	{
		"SRT_BrkTm_B",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_BrkTm_B_signals
	},
	{
		"SRT_BrkTm_C",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_BrkTm_C_signals
	},
	{
		"SRT_BrkTm_L",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_BrkTm_L_signals
	},
	{
		"SRT_CTRL3",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Na", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_CTRL3_signals
	},
	{
		"SRT_EIGHTHTMB",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_EIGHTHTMB_signals
	},
	{
		"SRT_EIGHTHTMC",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_EIGHTHTMC_signals
	},
	{
		"SRT_EIGHTHTML",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_EIGHTHTML_signals
	},
	{
		"SRT_EIGHTHTM_B",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_EIGHTHTM_B_signals
	},
	{
		"SRT_EIGHTHTM_C",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_EIGHTHTM_C_signals
	},
	{
		"SRT_EIGHTHTM_L",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_EIGHTHTM_L_signals
	},
	{
		"SRT_ETHSPDB_M",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kmph", "kmph", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_ETHSPDB_M_signals
	},
	{
		"SRT_ETHSPDB_US",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mph", "mph", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_ETHSPDB_US_signals
	},
	{
		"SRT_ETHSPDC_M",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kmph", "kmph", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_ETHSPDC_M_signals
	},
	{
		"SRT_ETHSPDC_US",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mph", "mph", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_ETHSPDC_US_signals
	},
	{
		"SRT_ETHSPDL_M",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kmph", "kmph", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_ETHSPDL_M_signals
	},
	{
		"SRT_ETHSPDL_US",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mph", "mph", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_ETHSPDL_US_signals
	},
	{
		"SRT_QRTSPDB_M",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kmph", "kmph", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_QRTSPDB_M_signals
	},
	{
		"SRT_QRTSPDB_US",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mph", "mph", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_QRTSPDB_US_signals
	},
	{
		"SRT_QRTSPDC_M",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kmph", "kmph", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_QRTSPDC_M_signals
	},
	{
		"SRT_QRTSPDC_US",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mph", "mph", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_QRTSPDC_US_signals
	},
	{
		"SRT_QRTSPDL_M",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kmph", "kmph", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_QRTSPDL_M_signals
	},
	{
		"SRT_QRTSPDL_US",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mph", "mph", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_QRTSPDL_US_signals
	},
	{
		"SRT_QUARTERTMB",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_QUARTERTMB_signals
	},
	{
		"SRT_QUARTERTMC",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_QUARTERTMC_signals
	},
	{
		"SRT_QUARTERTML",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_QUARTERTML_signals
	},
	{
		"SRT_QUARTERTM_B",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_QUARTERTM_B_signals
	},
	{
		"SRT_QUARTERTM_C",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_QUARTERTM_C_signals
	},
	{
		"SRT_QUARTERTM_L",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_QUARTERTM_L_signals
	},
	{
		"SRT_REACTTMC",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_REACTTMC_signals
	},
	{
		"SRT_REACTTML",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_REACTTML_signals
	},
	{
		"SRT_REACTTM_B",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_REACTTM_B_signals
	},
	{
		"SRT_REACTTM_C",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_REACTTM_C_signals
	},
	{
		"SRT_REACTTM_L",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_REACTTM_L_signals
	},
	{
		"SRT_ReactTmB",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"sec", "sec", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SRT_ReactTmB_signals
	},
	{
		"STOP_START_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		STOP_START_STAT_signals
	},
	{
		"STR_DIR_LT_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		STR_DIR_LT_STAT_signals
	},
	{
		"SYSTEM_STATUS",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SYSTEM_STATUS_signals
	},
	{
		"Schedule_Confirmed1",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Schedule_Confirmed1_signals
	},
	{
		"Schedule_Confirmed2",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Schedule_Confirmed2_signals
	},
	{
		"Schedule_Confirmed3",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Schedule_Confirmed3_signals
	},
	{
		"Schedule_Day1",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Schedule_Day1_signals
	},
	{
		"Schedule_Day1_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Schedule_Day1_Sts_signals
	},
	{
		"Schedule_Day2",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Schedule_Day2_signals
	},
	{
		"Schedule_Day2_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Schedule_Day2_Sts_signals
	},
	{
		"Schedule_Day3",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Schedule_Day3_signals
	},
	{
		"Schedule_Day3_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Schedule_Day3_Sts_signals
	},
	{
		"Schedule_Type1",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Schedule_Type1_signals
	},
	{
		"Schedule_Type1_Sts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Schedule_Type1_Sts_signals
	},
	{
		"Schedule_Type2",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Schedule_Type2_signals
	},
	{
		"Schedule_Type2_Sts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Schedule_Type2_Sts_signals
	},
	{
		"Schedule_Type3",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Schedule_Type3_signals
	},
	{
		"Schedule_Type3_Sts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Schedule_Type3_Sts_signals
	},
	{
		"SelSpdLmp",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SelSpdLmp_signals
	},
	{
		"Selec_Speed_Control_Feature",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_SELEC_SPEED_CONTROL_FEATURE", "PROXI_SELEC_SPEED_CONTROL_FEATURE"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Selec_Speed_Control_Feature_signals
	},
	{
		"SelectSpeedStatus",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SelectSpeedStatus_signals
	},
	{
		"SelectedTPMTrailer_Number",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SelectedTPMTrailer_Number_signals
	},
	{
		"Selector_Logic",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, "PROXI_SELECTOR_LOGIC"},
		{nullptr, nullptr, nullptr, "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Selector_Logic_signals
	},
	{
		"Service_ACC_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Service_ACC_Stat_signals
	},
	{
		"Service_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Service_Stat_signals
	},
	{
		"ShiftInProgress",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ShiftInProgress_signals
	},
	{
		"ShiftLeverPositionReq",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ShiftLeverPositionReq_signals
	},
	{
		"ShiftLeverPosition_VDCM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		ShiftLeverPosition_VDCM_signals
	},
	{
		"Slip_Control_Sel",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Slip_Control_Sel_signals
	},
	{
		"Slip_Control_Sel_Req",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Slip_Control_Sel_Req_signals
	},
	{
		"Slope",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "percent", "percent"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Slope_signals
	},
	{
		"SpStSwStat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		SpStSwStat_signals
	},
	{
		"SpSt_Pad1",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SpSt_Pad1_signals
	},
	{
		"SpSt_Pad2",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SpSt_Pad2_signals
	},
	{
		"SpeedLimit_Value",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SpeedLimit_Value_signals
	},
	{
		"SpeedUnit",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 2, 2},
		"PN",
		{nullptr, nullptr, SpeedUnit__bitChangeFromATL, SpeedUnit__bitChangeFromATLH},
		{nullptr, nullptr, SpeedUnit__fromATLto, SpeedUnit__fromATLHto},
		1,
		SpeedUnit_signals
	},
	{
		"Speedometer",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"kmph", "kmph", "Km/h", "km/h"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Speedometer_signals
	},
	{
		"Start_TPM_Programming",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Start_TPM_Programming_signals
	},
	{
		"Start_Time_Hr1",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Hours", "Hours"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Start_Time_Hr1_signals
	},
	{
		"Start_Time_Hr1_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Hours", "Hours"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Start_Time_Hr1_Sts_signals
	},
	{
		"Start_Time_Hr2",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Hours", "Hours"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Start_Time_Hr2_signals
	},
	{
		"Start_Time_Hr2_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Hours", "Hours"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Start_Time_Hr2_Sts_signals
	},
	{
		"Start_Time_Hr3",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Hours", "Hours"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Start_Time_Hr3_signals
	},
	{
		"Start_Time_Hr3_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Hours", "Hours"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Start_Time_Hr3_Sts_signals
	},
	{
		"Start_Time_Min1",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "min", "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Start_Time_Min1_signals
	},
	{
		"Start_Time_Min1_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "min", "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Start_Time_Min1_Sts_signals
	},
	{
		"Start_Time_Min2",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "min", "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Start_Time_Min2_signals
	},
	{
		"Start_Time_Min2_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "min", "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Start_Time_Min2_Sts_signals
	},
	{
		"Start_Time_Min3",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "min", "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Start_Time_Min3_signals
	},
	{
		"Start_Time_Min3_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "min", "min"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Start_Time_Min3_Sts_signals
	},
	{
		"SteeringWheelAngle",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"degrees", "degrees", "degrees", "degrees"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		SteeringWheelAngle_signals
	},
	{
		"Steering_Ratio_Rack_Pinion_Type",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, "PROXI_STEERING_RATIO_RACK_PINION_TYPE"},
		{nullptr, nullptr, nullptr, "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Steering_Ratio_Rack_Pinion_Type_signals
	},
	{
		"Stop_And_Start",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_STOP_AND_START", "PROXI_STOP_AND_START"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Stop_And_Start_signals
	},
	{
		"Stop_TPM_Programming",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Stop_TPM_Programming_signals
	},
	{
		"Submit_ClimateSchd1",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Submit_ClimateSchd1_signals
	},
	{
		"Submit_ClimateSchd2",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Submit_ClimateSchd2_signals
	},
	{
		"Submit_Schedule1",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Submit_Schedule1_signals
	},
	{
		"Submit_Schedule2",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Submit_Schedule2_signals
	},
	{
		"Submit_Schedule3",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Submit_Schedule3_signals
	},
	{
		"SumTorqueStatic",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "Nm"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SumTorqueStatic_signals
	},
	{
		"SumTorqueStatic_VDCM",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "Nm"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SumTorqueStatic_VDCM_signals
	},
	{
		"SuspStiffnessRaceETMSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SuspStiffnessRaceETMSts_signals
	},
	{
		"SuspStiffnessRaceETM_Req",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SuspStiffnessRaceETM_Req_signals
	},
	{
		"SuspStiffnessSportETMSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SuspStiffnessSportETMSts_signals
	},
	{
		"SuspStiffnessSportETM_Req",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SuspStiffnessSportETM_Req_signals
	},
	{
		"SwayBarEVICDisplay",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SwayBarEVICDisplay_signals
	},
	{
		"SwayBar_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		SwayBar_Sts_signals
	},
	{
		"TCASERANGESTATUS",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TCASERANGESTATUS_signals
	},
	{
		"TCASE_FAIL",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TCASE_FAIL_signals
	},
	{
		"TCASE_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		TCASE_STAT_signals
	},
	{
		"TCM_ManMd",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TCM_ManMd_signals
	},
	{
		"TCaseAWD_DrvMdRq",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TCaseAWD_DrvMdRq_signals
	},
	{
		"THEFT_ALARM_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		THEFT_ALARM_STAT_signals
	},
	{
		"TLG_AJAR",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TLG_AJAR_signals
	},
	{
		"TOW_HAUL_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TOW_HAUL_STAT_signals
	},
	{
		"TPMActivitySts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TPMActivitySts_signals
	},
	{
		"TPMLearnHornChirp",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TPMLearnHornChirp_signals
	},
	{
		"TPMSensor_Programmed",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TPMSensor_Programmed_signals
	},
	{
		"TPM_IndLmpOnRq",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TPM_IndLmpOnRq_signals
	},
	{
		"TPM_Prog_Not_Complete",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TPM_Prog_Not_Complete_signals
	},
	{
		"TPM_Programming_Complete",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TPM_Programming_Complete_signals
	},
	{
		"TRAC_PSD",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TRAC_PSD_signals
	},
	{
		"TRK_OPN_STAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TRK_OPN_STAT_signals
	},
	{
		"TSCActive",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TSCActive_signals
	},
	{
		"TX_FAULT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TX_FAULT_signals
	},
	{
		"TX_TEMP",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"C", "C", "C", "degreesC"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		TX_TEMP_signals
	},
	{
		"TX_WARN",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 7, 7},
		"PN",
		{nullptr, nullptr, TX_WARN__bitChangeFromATL, TX_WARN__bitChangeFromATLH},
		{nullptr, nullptr, TX_WARN__fromATLto, TX_WARN__fromATLHto},
		1,
		TX_WARN_signals
	},
	{
		"TX_WARN2",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 10, 10},
		"PN",
		{nullptr, nullptr, TX_WARN2__bitChangeFromATL, TX_WARN2__bitChangeFromATLH},
		{nullptr, nullptr, TX_WARN2__fromATLto, TX_WARN2__fromATLHto},
		1,
		TX_WARN2_signals
	},
	{
		"TYRE_PRESSURE_SYSTEM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_TYRE_PRESSURE_SYSTEM", "PROXI_TYRE_PRESSURE_SYSTEM"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TYRE_PRESSURE_SYSTEM_signals
	},
	{
		"TargetGear_VDCM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TargetGear_VDCM_signals
	},
	{
		"Tcase2WD_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Tcase2WD_Stat_signals
	},
	{
		"Tcase4Lock",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Tcase4Lock_signals
	},
	{
		"Tcase4Low",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Tcase4Low_signals
	},
	{
		"TcaseAWD",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TcaseAWD_signals
	},
	{
		"TcaseLampStatus",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TcaseLampStatus_signals
	},
	{
		"TcaseNtrlStat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TcaseNtrlStat_signals
	},
	{
		"TemperatureUnit",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TemperatureUnit_signals
	},
	{
		"TerAWD_DrvMd_CfgSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TerAWD_DrvMd_CfgSts_signals
	},
	{
		"TerrainModeStat_ECM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{5, 0, 1, 0},
		"ATLH",
		{TerrainModeStat_ECM__bitChangeFromPN, nullptr, TerrainModeStat_ECM__bitChangeFromATL, nullptr},
		{TerrainModeStat_ECM__fromPNto, nullptr, TerrainModeStat_ECM__fromATLto, nullptr},
		1,
		TerrainModeStat_ECM_signals
	},
	{
		"TerrainModeStat_VDCM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TerrainModeStat_VDCM_signals
	},
	{
		"Terrain_HMI_Rq_ECM",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Terrain_HMI_Rq_ECM_signals
	},
	{
		"TimeAttackSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TimeAttackSts_signals
	},
	{
		"TimeAttack_Req",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TimeAttack_Req_signals
	},
	{
		"TimeToCharge",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TimeToCharge_signals
	},
	{
		"TireFL",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{"TyrePressureSystemFailSts", nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 3, 3},
		"PN",
		{nullptr, nullptr, TireFL__bitChangeFromATL, TireFL__bitChangeFromATLH},
		{nullptr, nullptr, TireFL__fromATLto, TireFL__fromATLHto},
		1,
		TireFL_signals
	},
	{
		"TireFL_240",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TireFL_240_signals
	},
	{
		"TireFR",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{"TyrePressureSystemFailSts", nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 3, 3},
		"PN",
		{nullptr, nullptr, TireFR__bitChangeFromATL, TireFR__bitChangeFromATLH},
		{nullptr, nullptr, TireFR__fromATLto, TireFR__fromATLHto},
		1,
		TireFR_signals
	},
	{
		"TireFR_240",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TireFR_240_signals
	},
	{
		"TirePressFL",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{"TyrePressureSystemFailSts", nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", "bar", "bar"},
		{1.0, 1.0, 14.5038, 14.5038},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TirePressFL_signals
	},
	{
		"TirePressFL_240",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "bar", "bar"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TirePressFL_240_signals
	},
	{
		"TirePressFR",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{"TyrePressureSystemFailSts", nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", "bar", "bar"},
		{1.0, 1.0, 14.5038, 14.5038},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TirePressFR_signals
	},
	{
		"TirePressFR_240",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "bar", "bar"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TirePressFR_240_signals
	},
	{
		"TirePressRL",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{"TyrePressureSystemFailSts", nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", "bar", "bar"},
		{1.0, 1.0, 14.5038, 14.5038},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TirePressRL_signals
	},
	{
		"TirePressRL_240",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "bar", "bar"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TirePressRL_240_signals
	},
	{
		"TirePressRR",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{"TyrePressureSystemFailSts", nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", "bar", "bar"},
		{1.0, 1.0, 14.5038, 14.5038},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TirePressRR_signals
	},
	{
		"TirePressRR_240",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "bar", "bar"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TirePressRR_240_signals
	},
	{
		"TirePressSpr",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TirePressSpr_signals
	},
	{
		"TireRL",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{"TyrePressureSystemFailSts", nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 3, 3},
		"PN",
		{nullptr, nullptr, TireRL__bitChangeFromATL, TireRL__bitChangeFromATLH},
		{nullptr, nullptr, TireRL__fromATLto, TireRL__fromATLHto},
		1,
		TireRL_signals
	},
	{
		"TireRL_240",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TireRL_240_signals
	},
	{
		"TireRR",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{"TyrePressureSystemFailSts", nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 3, 3},
		"PN",
		{nullptr, nullptr, TireRR__bitChangeFromATL, TireRR__bitChangeFromATLH},
		{nullptr, nullptr, TireRR__fromATLto, TireRR__fromATLHto},
		1,
		TireRR_signals
	},
	{
		"TireRR_240",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TireRR_240_signals
	},
	{
		"TireSpr",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TireSpr_signals
	},
	{
		"Tire_Pressure_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Tire_Pressure_Stat_signals
	},
	{
		"TonneauFailSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TonneauFailSts_signals
	},
	{
		"TonneauSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TonneauSts_signals
	},
	{
		"Torque",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, "Nm", nullptr, "Nm"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Torque_signals
	},
	{
		"TorqueUnit",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TorqueUnit_signals
	},
	{
		"Torque_DT",
		false,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, "Nm", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Torque_DT_signals
	},
	{
		"Torque_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Torque_Stat_signals
	},
	{
		"Torque_Vectoring_Sel",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Torque_Vectoring_Sel_signals
	},
	{
		"Torque_Vectoring_Sel_Req",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Torque_Vectoring_Sel_Req_signals
	},
	{
		"Total_Range",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"km", nullptr, nullptr, "km"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Total_Range_signals
	},
	{
		"TrailerBrake",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"percent", nullptr, nullptr, "percent"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrailerBrake_signals
	},
	{
		"TrailerConnectedSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrailerConnectedSts_signals
	},
	{
		"TrailerLightCheck",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrailerLightCheck_signals
	},
	{
		"TrailerNumber",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		TrailerNumber_signals
	},
	{
		"TrailerStyle",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		TrailerStyle_signals
	},
	{
		"TrailerTirePress1",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", nullptr, "psi"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrailerTirePress1_signals
	},
	{
		"TrailerTirePress10",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrailerTirePress10_signals
	},
	{
		"TrailerTirePress11",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrailerTirePress11_signals
	},
	{
		"TrailerTirePress12",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrailerTirePress12_signals
	},
	{
		"TrailerTirePress2",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", nullptr, "psi"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrailerTirePress2_signals
	},
	{
		"TrailerTirePress3",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", nullptr, "psi"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrailerTirePress3_signals
	},
	{
		"TrailerTirePress4",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", nullptr, "psi"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrailerTirePress4_signals
	},
	{
		"TrailerTirePress5",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", nullptr, "psi"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrailerTirePress5_signals
	},
	{
		"TrailerTirePress6",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", nullptr, "psi"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrailerTirePress6_signals
	},
	{
		"TrailerTirePress7",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrailerTirePress7_signals
	},
	{
		"TrailerTirePress8",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrailerTirePress8_signals
	},
	{
		"TrailerTirePress9",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrailerTirePress9_signals
	},
	{
		"Trailer_Configured",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Trailer_Configured_signals
	},
	{
		"Trailer_Not_Configured",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Trailer_Not_Configured_signals
	},
	{
		"TransOverTemp",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TransOverTemp_signals
	},
	{
		"Trans_DrvMd_CfgSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Trans_DrvMd_CfgSts_signals
	},
	{
		"Trans_Trq_Ratio",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Trans_Trq_Ratio_signals
	},
	{
		"TransmissionFailSts_VDCM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TransmissionFailSts_VDCM_signals
	},
	{
		"TransmissionTemperatureFailSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TransmissionTemperatureFailSts_signals
	},
	{
		"TransmissionType",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TransmissionType_signals
	},
	{
		"TransmissionWarnings_VDCM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TransmissionWarnings_VDCM_signals
	},
	{
		"TravelDistance",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "m", "m"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TravelDistance_signals
	},
	{
		"TrboBstPress",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, "kpag", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN2",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrboBstPress_signals
	},
	{
		"TrlTPMSetPress",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrlTPMSetPress_signals
	},
	{
		"TrlTPMSetPress_TTPM",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", nullptr, "psi"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrlTPMSetPress_TTPM_signals
	},
	{
		"TrlTire10Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrlTire10Stat_signals
	},
	{
		"TrlTire11Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrlTire11Stat_signals
	},
	{
		"TrlTire12Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrlTire12Stat_signals
	},
	{
		"TrlTire1Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrlTire1Stat_signals
	},
	{
		"TrlTire2Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrlTire2Stat_signals
	},
	{
		"TrlTire3Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrlTire3Stat_signals
	},
	{
		"TrlTire4Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrlTire4Stat_signals
	},
	{
		"TrlTire5Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrlTire5Stat_signals
	},
	{
		"TrlTire6Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrlTire6Stat_signals
	},
	{
		"TrlTire7Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrlTire7Stat_signals
	},
	{
		"TrlTire8Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrlTire8Stat_signals
	},
	{
		"TrlTire9Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrlTire9Stat_signals
	},
	{
		"TrlrLgtChkSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrlrLgtChkSts_signals
	},
	{
		"TrlrStyle_1",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		TrlrStyle_1_signals
	},
	{
		"TrlrStyle_2",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		TrlrStyle_2_signals
	},
	{
		"TrlrStyle_3",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		TrlrStyle_3_signals
	},
	{
		"TrlrStyle_4",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		TrlrStyle_4_signals
	},
	{
		"TrlrTripDist",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"km", nullptr, nullptr, "km"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrlrTripDist_signals
	},
	{
		"TrnsLampStat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		TrnsLampStat_signals
	},
	{
		"Trns_DrvMdReq",
		false,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Trns_DrvMdReq_signals
	},
	{
		"TurnIndLvr_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 2, 0},
		"PN",
		{nullptr, nullptr, TurnIndLvr_Stat__bitChangeFromATL, nullptr},
		{nullptr, nullptr, TurnIndLvr_Stat__fromATLto, nullptr},
		1,
		TurnIndLvr_Stat_signals
	},
	{
		"TurnInd_LT_ON",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		TurnInd_LT_ON_signals
	},
	{
		"TurnInd_RT_ON",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		TurnInd_RT_ON_signals
	},
	{
		"UnderSteering",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "percent", "perc"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		UnderSteering_signals
	},
	{
		"VC_ABSM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ABSM_signals
	},
	{
		"VC_ACC_DLY_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ACC_DLY_CSO_signals
	},
	{
		"VC_ACC_Type",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_ADAPTIVE_CRUISE_CONTROL", "PROXI_ADAPTIVE_CRUISE_CONTROL"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ACC_Type_signals
	},
	{
		"VC_AC_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_CAN_NODE_10", "PROXI_CAN_NODE_10"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_AC_Prsnt_signals
	},
	{
		"VC_ADJ_PDL_PRSNT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ADJ_PDL_PRSNT_signals
	},
	{
		"VC_ADR_PRSNT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ADR_PRSNT_signals
	},
	{
		"VC_AFLS_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_AFLS_CSO_signals
	},
	{
		"VC_AIRBAG_ON_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_FRONT_PASSENGER_BAG", "PROXI_FRONT_PASSENGER_BAG"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_AIRBAG_ON_CSO_signals
	},
	{
		"VC_AMB_DMR_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_AMB_DMR_CSO_signals
	},
	{
		"VC_AQS_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_AQS_Prsnt_signals
	},
	{
		"VC_ARC_PRSNT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ARC_PRSNT_signals
	},
	{
		"VC_ASCM_TJ_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ASCM_TJ_CSO_signals
	},
	{
		"VC_ASCM_WRN_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ASCM_WRN_CSO_signals
	},
	{
		"VC_AS_ERS",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_ERS_AUTOSTICK_PRESENCE", "PROXI_ERS_AUTOSTICK_PRESENCE"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_AS_ERS_signals
	},
	{
		"VC_AUTO_AERO_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_AUTO_AERO_CSO_signals
	},
	{
		"VC_AUTO_HB",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_AHBM", "PROXI_AHBM"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_AUTO_HB_signals
	},
	{
		"VC_AUTO_HB_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_AUTO_HB_CSO_signals
	},
	{
		"VC_AUTO_HL",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_AUTO_HL_signals
	},
	{
		"VC_AUTO_PRK_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_AUTO_PRK_CSO_signals
	},
	{
		"VC_AUTO_SS_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_AUTO_SS_CSO_signals
	},
	{
		"VC_AUX_SWS_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_AUX_SWS_CSO_signals
	},
	{
		"VC_AXLE_RATIO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_AXLE_RATIO", "PROXI_AXLE_RATIO"},
		{nullptr, nullptr, "Int", "Int"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_AXLE_RATIO_signals
	},
	{
		"VC_AmbLtgPrsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_AMBIENT_LIGHTING_FUNCTION", "PROXI_AMBIENT_LIGHTING_FUNCTION"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_AmbLtgPrsnt_signals
	},
	{
		"VC_AmbTempLct",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_AmbTempLct_signals
	},
	{
		"VC_AnlgDrSnsr",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_AnlgDrSnsr_signals
	},
	{
		"VC_AutoParkPrsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_AutoParkPrsnt_signals
	},
	{
		"VC_AxleLockerPrsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_DRIVE_TYPE_VARIANT", "PROXI_DRIVE_TYPE_VARIANT"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_AxleLockerPrsnt_signals
	},
	{
		"VC_BLIND_SPOT_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_BLIND_SPOT_CSO_signals
	},
	{
		"VC_BODY_STYLE",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_BODY_STYLE_signals
	},
	{
		"VC_BSM_TRLR_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_BSM_TRLR_CSO_signals
	},
	{
		"VC_Base_TPM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_TPMS_VARIANT", "PROXI_TPMS_VARIANT"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Base_TPM_signals
	},
	{
		"VC_Brake_Type",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, "PROXI_BRAKE_TYPE_VARIANT"},
		{nullptr, nullptr, nullptr, "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Brake_Type_signals
	},
	{
		"VC_BrkTyp",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, "PROXI_BRAKE_TYPE_VARIANT"},
		{nullptr, nullptr, nullptr, "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_BrkTyp_signals
	},
	{
		"VC_CAPACITY_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_CAPACITY_CSO_signals
	},
	{
		"VC_CHILLER_PRSNT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_CHILLER_PRSNT_signals
	},
	{
		"VC_CHMCM_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_CHMCM_Prsnt_signals
	},
	{
		"VC_CHMSL_LINE_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_CHMSL_LINE_CSO_signals
	},
	{
		"VC_CLK_DSP_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_CLK_DSP_CSO_signals
	},
	{
		"VC_CMP_CAL_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_CMP_CAL_CSO_signals
	},
	{
		"VC_CMP_DISP",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_COMPASS_DISPLAY", "PROXI_COMPASS_DISPLAY"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_CMP_DISP_signals
	},
	{
		"VC_CMP_VAR_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_CMP_VAR_CSO_signals
	},
	{
		"VC_CMRA_GRDLNS_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_CMRA_GRDLNS_CSO_signals
	},
	{
		"VC_CMS",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_CMS_signals
	},
	{
		"VC_CONS_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_CONS_CSO_signals
	},
	{
		"VC_COUNTRY",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_COUNTRY_CODE", "PROXI_COUNTRY_CODE"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_COUNTRY_signals
	},
	{
		"VC_CRUISE_PRSNT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_CRUISE_CONTROL", "PROXI_CRUISE_CONTROL"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_CRUISE_PRSNT_signals
	},
	{
		"VC_ChassisType",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ChassisType_signals
	},
	{
		"VC_ChildDisp_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ChildDisp_Prsnt_signals
	},
	{
		"VC_DCS_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_DCS_CSO_signals
	},
	{
		"VC_DISTANCE_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_DISTANCE_CSO_signals
	},
	{
		"VC_DRL_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_DRL_CSO_signals
	},
	{
		"VC_DRVMD_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_DRIVE_MODES", "PROXI_DRIVE_MODES"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_DRVMD_Prsnt_signals
	},
	{
		"VC_DR_LK_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_DR_LK_CSO_signals
	},
	{
		"VC_DR_UNLK_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_DR_UNLK_CSO_signals
	},
	{
		"VC_DSBL_CLK_DISP",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_DIGITAL_CLOCK", "PROXI_DIGITAL_CLOCK"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_DSBL_CLK_DISP_signals
	},
	{
		"VC_DST_Present",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_DST_PRESENCE", "PROXI_DST_PRESENCE"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_DST_Present_signals
	},
	{
		"VC_DampingPrsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_DampingPrsnt_signals
	},
	{
		"VC_DrAlrPrsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_DrAlrPrsnt_signals
	},
	{
		"VC_Drag_Prsnt",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Drag_Prsnt_signals
	},
	{
		"VC_DualFuelSens",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_DUAL_FUEL_SENSOR", "PROXI_DUAL_FUEL_SENSOR"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_DualFuelSens_signals
	},
	{
		"VC_EASY_EXIT_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_EASY_EXIT_CSO_signals
	},
	{
		"VC_ECO_Indicator",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, "PROXI_ECO_MODE_PRESENCE"},
		{nullptr, nullptr, nullptr, "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ECO_Indicator_signals
	},
	{
		"VC_ELV_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ELV_Prsnt_signals
	},
	{
		"VC_ENTRY_EXIT_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ENTRY_EXIT_CSO_signals
	},
	{
		"VC_EPB_ON_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_ELECTRONIC_BRAKE_SYSTEM_TYPE_VARIANT", "PROXI_ELECTRONIC_BRAKE_SYSTEM_TYPE_VARIANT"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_EPB_ON_CSO_signals
	},
	{
		"VC_EPB_SERV_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_EPB_SERV_CSO_signals
	},
	{
		"VC_EPS_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_EPS_CSO_signals
	},
	{
		"VC_ESAVE_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_ESAVE_MENU", "PROXI_ESAVE_MENU"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ESAVE_CSO_signals
	},
	{
		"VC_ESCDrvMd_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ESCDrvMd_Prsnt_signals
	},
	{
		"VC_ESCL_PRSNT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ESCL_PRSNT_signals
	},
	{
		"VC_EmodePrsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_ADVANCED_DRIVER_PROGRAM_KIND_BUTTON", "PROXI_ADVANCED_DRIVER_PROGRAM_KIND_BUTTON"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_EmodePrsnt_signals
	},
	{
		"VC_EngPowerDrvMd_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, "PROXI_ADVANCED_DRIVER_PROGRAM_KIND_BUTTON"},
		{nullptr, nullptr, nullptr, "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_EngPowerDrvMd_Prsnt_signals
	},
	{
		"VC_FCW",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_FORWARD_COLLISION_MITIGATION", "PROXI_FORWARD_COLLISION_MITIGATION"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_FCW_signals
	},
	{
		"VC_FCW_BRK_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_FCW_BRK_CSO_signals
	},
	{
		"VC_FCW_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_FCW_CSO_signals
	},
	{
		"VC_FCW_SW_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_FORWARD_COLLISION_MITIGATION", "PROXI_FORWARD_COLLISION_MITIGATION"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_FCW_SW_CSO_signals
	},
	{
		"VC_FG_PRSNT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_FLIPPER_GLASS", nullptr},
		{nullptr, nullptr, "Byte", nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_FG_PRSNT_signals
	},
	{
		"VC_FLSH_LMP_LK_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_FLSH_LMP_LK_CSO_signals
	},
	{
		"VC_FLSH_LMP_SLDR_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_FLSH_LMP_SLDR_CSO_signals
	},
	{
		"VC_FOBIKsafeENBL",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_FOB_SAFE", "PROXI_FOB_SAFE"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_FOBIKsafeENBL_signals
	},
	{
		"VC_FUEL_CAP",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_TANK_FUEL_CAPACITY", "PROXI_TANK_FUEL_CAPACITY"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{"liters", "liters", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_FUEL_CAP_signals
	},
	{
		"VC_FUEL_SAV_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_FUEL_SAV_CSO_signals
	},
	{
		"VC_FULL_SPARE",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_TPMS_VARIANT", "PROXI_TPMS_VARIANT"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_FULL_SPARE_signals
	},
	{
		"VC_FullSpeedRange_FCW",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_FORWARD_COLLISION_MITIGATION", "PROXI_FORWARD_COLLISION_MITIGATION"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_FullSpeedRange_FCW_signals
	},
	{
		"VC_Glovebox",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Glovebox_signals
	},
	{
		"VC_HANDS_FREE_LFT_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_KEY_LESS_GO", "PROXI_KEY_LESS_GO"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_HANDS_FREE_LFT_CSO_signals
	},
	{
		"VC_HANDS_FREE_SLDR_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_KEY_LESS_GO", "PROXI_KEY_LESS_GO"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_HANDS_FREE_SLDR_CSO_signals
	},
	{
		"VC_HDC_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_HILL_DESCENDENT_CONTROL", "PROXI_HILL_DESCENDENT_CONTROL"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_HDC_Prsnt_signals
	},
	{
		"VC_HID_HL",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_HID_HL_signals
	},
	{
		"VC_HL_DRP_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_HL_DRP_CSO_signals
	},
	{
		"VC_HL_OFF_DLY_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_HL_OFF_DLY_CSO_signals
	},
	{
		"VC_HL_WPR_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_HL_WPR_CSO_signals
	},
	{
		"VC_HOLD_N_GO_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_HOLD_N_GO_CSO_signals
	},
	{
		"VC_HRN_RMT_LK_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_HRN_RMT_LK_CSO_signals
	},
	{
		"VC_HRN_RMT_LWR_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_HRN_RMT_LWR_CSO_signals
	},
	{
		"VC_HRN_RMT_ST_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_HRN_RMT_ST_CSO_signals
	},
	{
		"VC_HSA_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_HSA_CSO_signals
	},
	{
		"VC_HVAC_Config",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_CLIMATE_TYPE", "PROXI_CLIMATE_TYPE"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_HVAC_Config_signals
	},
	{
		"VC_HdRstPrsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_HdRstPrsnt_signals
	},
	{
		"VC_HybridType",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_HYBRID_TYPE", "PROXI_HYBRID_TYPE"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_HybridType_signals
	},
	{
		"VC_ILL_APPRCH_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ILL_APPRCH_CSO_signals
	},
	{
		"VC_IntEC_MIRR",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, "PROXI_EC_MIRROR"},
		{nullptr, nullptr, nullptr, "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_IntEC_MIRR_signals
	},
	{
		"VC_KG_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_KEY_LESS_GO", "PROXI_KEY_LESS_GO"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_KG_Prsnt_signals
	},
	{
		"VC_LDW",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, "PROXI_HALF_HMI_SETTING"},
		{nullptr, nullptr, nullptr, "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_LDW_signals
	},
	{
		"VC_LDW_ON_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_LDW_ON_CSO_signals
	},
	{
		"VC_LDW_TRQ_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_LDW_TRQ_CSO_signals
	},
	{
		"VC_LDW_WRN_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_LDW_WRN_CSO_signals
	},
	{
		"VC_LGHT_RMT_LWR_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_LGHT_RMT_LWR_CSO_signals
	},
	{
		"VC_LHD_RHD",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_DRIVER_SIDE", "PROXI_DRIVER_SIDE"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_LHD_RHD_signals
	},
	{
		"VC_LUCI_PRSNT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_LUCI_PRSNT_signals
	},
	{
		"VC_LgtLdPressFtTr",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_LgtLdPressFtTr_signals
	},
	{
		"VC_LgtLdPressRrTr",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_LgtLdPressRrTr_signals
	},
	{
		"VC_Liftgate_Trunk",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_TRUNK_DOOR_KIND", "PROXI_TRUNK_DOOR_KIND"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Liftgate_Trunk_signals
	},
	{
		"VC_MAX_VEH_SPD",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, "PROXI_SPEED_LIMITER_TRESHOLD"},
		{nullptr, nullptr, nullptr, "Byte"},
		0,
		{"kmph", "kmph", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_MAX_VEH_SPD_signals
	},
	{
		"VC_MOC_Type",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_MOC_Type_signals
	},
	{
		"VC_MODEL_YEAR",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_MODEL_YEAR", "PROXI_MODEL_YEAR"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{"ModelYear", "ModelYear", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_MODEL_YEAR_signals
	},
	{
		"VC_MaseratiMd",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_MaseratiMd_signals
	},
	{
		"VC_MaxLdPressFtTr",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", nullptr, "psi/bit"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_MaxLdPressFtTr_signals
	},
	{
		"VC_MaxLdPressRrTr",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"psi", "psi", nullptr, "psi/bit"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_MaxLdPressRrTr_signals
	},
	{
		"VC_MemoryDRVMD_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_MemoryDRVMD_Prsnt_signals
	},
	{
		"VC_NAV_TRN_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_NAV_REPETITION", "PROXI_NAV_REPETITION"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_NAV_TRN_CSO_signals
	},
	{
		"VC_NonReg_TPIS",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_NonReg_TPIS_signals
	},
	{
		"VC_OFFRoadModePrsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_OFFRoadModePrsnt_signals
	},
	{
		"VC_OFFroad_Camera",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_OFFroad_Camera_signals
	},
	{
		"VC_OffRoad",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_TERRAIN_SELECTOR_MODES", "PROXI_TERRAIN_SELECTOR_MODES"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_OffRoad_signals
	},
	{
		"VC_OffRoadPg",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_OFF_ROAD_PAGES", "PROXI_OFF_ROAD_PAGES"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_OffRoadPg_signals
	},
	{
		"VC_PADDLE_SHIFT_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_GEAR_BOX_PADDLES", "PROXI_GEAR_BOX_PADDLES"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PADDLE_SHIFT_CSO_signals
	},
	{
		"VC_PADS_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PADS_Prsnt_signals
	},
	{
		"VC_PBTyp",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_PARKING_BRAKE_TYPE", "PROXI_PARKING_BRAKE_TYPE"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PBTyp_signals
	},
	{
		"VC_PCS_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PCS_CSO_signals
	},
	{
		"VC_PDDL_PRSNT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_GEAR_BOX_PADDLES", "PROXI_GEAR_BOX_PADDLES"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PDDL_PRSNT_signals
	},
	{
		"VC_PER_SHFT_ENBL_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PER_SHFT_ENBL_CSO_signals
	},
	{
		"VC_PER_SHFT_RPM_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PER_SHFT_RPM_CSO_signals
	},
	{
		"VC_PE_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PE_CSO_signals
	},
	{
		"VC_PE_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_PASSIVE_ENTRY", "PROXI_PASSIVE_ENTRY"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PE_Prsnt_signals
	},
	{
		"VC_PLG_CHM_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PLG_CHM_CSO_signals
	},
	{
		"VC_POLICE",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_POLICE_signals
	},
	{
		"VC_POLICE_PE_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_POLICE_PE_CSO_signals
	},
	{
		"VC_POWER_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_POWER_CSO_signals
	},
	{
		"VC_PPPA_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_SEMI_AUTOMATIC_PARKING_SYSTEM", "PROXI_SEMI_AUTOMATIC_PARKING_SYSTEM"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PPPA_Prsnt_signals
	},
	{
		"VC_PP_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PP_Prsnt_signals
	},
	{
		"VC_PRESSURE_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PRESSURE_CSO_signals
	},
	{
		"VC_PRK_ASST_TYPE_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_PARK_WITH_STOP", "PROXI_PARK_WITH_STOP"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PRK_ASST_TYPE_CSO_signals
	},
	{
		"VC_PRK_AST_BRK_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PRK_AST_BRK_CSO_signals
	},
	{
		"VC_PRK_AST_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PRK_AST_CSO_signals
	},
	{
		"VC_PRK_FT_VOL_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PRK_FT_VOL_CSO_signals
	},
	{
		"VC_PRK_RR_VOL_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PRK_RR_VOL_CSO_signals
	},
	{
		"VC_PTO_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PTO_CSO_signals
	},
	{
		"VC_PTS_Config",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_PAM_CONFIGURATION", "PROXI_PAM_CONFIGURATION"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PTS_Config_signals
	},
	{
		"VC_PTS_DispTyp",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PTS_DispTyp_signals
	},
	{
		"VC_PWR_FLD_MRR_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PWR_FLD_MRR_CSO_signals
	},
	{
		"VC_PWR_LFT_GT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_CAN_NODE_69", "PROXI_CAN_NODE_69"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PWR_LFT_GT_signals
	},
	{
		"VC_PWR_LT_SLDR",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PWR_LT_SLDR_signals
	},
	{
		"VC_PWR_RT_SLDR",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PWR_RT_SLDR_signals
	},
	{
		"VC_ParkStopPrsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_PARK_WITH_STOP", "PROXI_PARK_WITH_STOP"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ParkStopPrsnt_signals
	},
	{
		"VC_PdlsMdPrsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PdlsMdPrsnt_signals
	},
	{
		"VC_Prem_TPM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_TPMS_VARIANT", "PROXI_TPMS_VARIANT"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Prem_TPM_signals
	},
	{
		"VC_PwrIvtrTyp",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_PwrIvtrTyp_signals
	},
	{
		"VC_RAIN_WPR_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_RAIN_WPR_CSO_signals
	},
	{
		"VC_RDY_DRV_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_RDY_DRV_CSO_signals
	},
	{
		"VC_REAR_CMRA_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_REAR_VIEW_CAMERA", "PROXI_REAR_VIEW_CAMERA"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_REAR_CMRA_CSO_signals
	},
	{
		"VC_REAR_CMRA_DLY_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_REAR_CMRA_DLY_CSO_signals
	},
	{
		"VC_RKE_MEM_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_RKE_MEM_CSO_signals
	},
	{
		"VC_RKE_PRSNT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_RKE", "PROXI_RKE"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_RKE_PRSNT_signals
	},
	{
		"VC_RKE_UNLK_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_RKE", "PROXI_RKE"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_RKE_UNLK_CSO_signals
	},
	{
		"VC_RR_DuallyPrsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_RR_DuallyPrsnt_signals
	},
	{
		"VC_RVCM_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_REAR_VIEW_CAMERA", "PROXI_REAR_VIEW_CAMERA"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_RVCM_Prsnt_signals
	},
	{
		"VC_RainSnsPrsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_RAIN_SENSOR", "PROXI_RAIN_SENSOR"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_RainSnsPrsnt_signals
	},
	{
		"VC_RearDoorLocks2DCM",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_RearDoorLocks2DCM_signals
	},
	{
		"VC_RedKey",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_RedKey_signals
	},
	{
		"VC_RemStPrsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_REMOTE_START", "PROXI_REMOTE_START"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_RemStPrsnt_signals
	},
	{
		"VC_RunFlatTirePrsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_RunFlatTirePrsnt_signals
	},
	{
		"VC_SBR_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_SBR_UNIT", "PROXI_SBR_UNIT"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SBR_Prsnt_signals
	},
	{
		"VC_SCR_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_SCR_PRESENCE", "PROXI_SCR_PRESENCE"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SCR_Prsnt_signals
	},
	{
		"VC_SKIM_PRSNT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_IMMOBILIZER", "PROXI_IMMOBILIZER"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SKIM_PRSNT_signals
	},
	{
		"VC_SLD_DR_ALRT_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SLD_DR_ALRT_CSO_signals
	},
	{
		"VC_SLD_DR_CHM_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SLD_DR_CHM_CSO_signals
	},
	{
		"VC_SPEED_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SPEED_CSO_signals
	},
	{
		"VC_SPEED_WARNING_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_OVER_SPEED_WARNING", "PROXI_OVER_SPEED_WARNING"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SPEED_WARNING_CSO_signals
	},
	{
		"VC_SPORT_PRSNT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SPORT_PRSNT_signals
	},
	{
		"VC_SRT_PRSNT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_SRT", "PROXI_SRT"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SRT_PRSNT_signals
	},
	{
		"VC_SSC_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_SELEC_SPEED_CONTROL_FEATURE", nullptr},
		{nullptr, nullptr, "Byte", nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SSC_Prsnt_signals
	},
	{
		"VC_STP_PRSNT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_STP_PRSNT_signals
	},
	{
		"VC_SUNR_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_OPEN_ROOF", "PROXI_OPEN_ROOF"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SUNR_Prsnt_signals
	},
	{
		"VC_SVC_DELAY_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SVC_DELAY_CSO_signals
	},
	{
		"VC_SVC_GRIDLINES_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SVC_GRIDLINES_CSO_signals
	},
	{
		"VC_SVC_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SVC_Prsnt_signals
	},
	{
		"VC_SecLkPrsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SecLkPrsnt_signals
	},
	{
		"VC_SecPrkPrsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SecPrkPrsnt_signals
	},
	{
		"VC_ShftInd_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ShftInd_Prsnt_signals
	},
	{
		"VC_ShftrTyp",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_SHIFTER_TYPE_VARIANT", "PROXI_SHIFTER_TYPE_VARIANT"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ShftrTyp_signals
	},
	{
		"VC_SmartAlternator",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_IAM_UNIT", "PROXI_IAM_UNIT"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SmartAlternator_signals
	},
	{
		"VC_SpdLmt_PRSNT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_SPEED_LIMITER", "PROXI_SPEED_LIMITER"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SpdLmt_PRSNT_signals
	},
	{
		"VC_SpecialPKG",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SpecialPKG_signals
	},
	{
		"VC_SpecialPKG_IC",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_SPECIAL_PACKAGE_VP", "PROXI_SPECIAL_PACKAGE_VP"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SpecialPKG_IC_signals
	},
	{
		"VC_Strng_Rt_0",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Strng_Rt_0_signals
	},
	{
		"VC_Strng_Rt_Mns1",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Strng_Rt_Mns1_signals
	},
	{
		"VC_Strng_Rt_Mns2",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Strng_Rt_Mns2_signals
	},
	{
		"VC_Strng_Rt_Mns3",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Strng_Rt_Mns3_signals
	},
	{
		"VC_Strng_Rt_Mns4",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Strng_Rt_Mns4_signals
	},
	{
		"VC_Strng_Rt_Mns5",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Strng_Rt_Mns5_signals
	},
	{
		"VC_Strng_Rt_pls1",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Strng_Rt_pls1_signals
	},
	{
		"VC_Strng_Rt_pls2",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Strng_Rt_pls2_signals
	},
	{
		"VC_Strng_Rt_pls3",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Strng_Rt_pls3_signals
	},
	{
		"VC_Strng_Rt_pls4",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Strng_Rt_pls4_signals
	},
	{
		"VC_Strng_Rt_pls5",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Strng_Rt_pls5_signals
	},
	{
		"VC_SunShade_Present",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SunShade_Present_signals
	},
	{
		"VC_SuspPrsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_SuspPrsnt_signals
	},
	{
		"VC_Suspension_Type",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_SUSPENSION_CONFIGURATION_FRONT", "PROXI_SUSPENSION_CONFIGURATION_FRONT"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Suspension_Type_signals
	},
	{
		"VC_TCASE_HI_RATIO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_TCASE_HIGH_RATIO", "PROXI_TCASE_HIGH_RATIO"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TCASE_HI_RATIO_signals
	},
	{
		"VC_TCASE_LO_RATIO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_TCASE_LOW_RATIO", "PROXI_TCASE_LOW_RATIO"},
		{nullptr, nullptr, "Int", "Int"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TCASE_LO_RATIO_signals
	},
	{
		"VC_TEEN_AUTO_HB_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TEEN_AUTO_HB_CSO_signals
	},
	{
		"VC_TEEN_BLIND_SPOT_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TEEN_BLIND_SPOT_CSO_signals
	},
	{
		"VC_TEEN_FCW_BRK_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TEEN_FCW_BRK_CSO_signals
	},
	{
		"VC_TEEN_FCW_SENS_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TEEN_FCW_SENS_CSO_signals
	},
	{
		"VC_TEEN_FT_PRK_VOL_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TEEN_FT_PRK_VOL_CSO_signals
	},
	{
		"VC_TEEN_FUEL_POPUP_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TEEN_FUEL_POPUP_CSO_signals
	},
	{
		"VC_TEEN_FUEL_WRN_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TEEN_FUEL_WRN_CSO_signals
	},
	{
		"VC_TEEN_LGHT_WPR_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TEEN_LGHT_WPR_CSO_signals
	},
	{
		"VC_TEEN_MAX_SPEED_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TEEN_MAX_SPEED_CSO_signals
	},
	{
		"VC_TEEN_PLG_CHIME_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TEEN_PLG_CHIME_CSO_signals
	},
	{
		"VC_TEEN_PRK_ASST_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TEEN_PRK_ASST_CSO_signals
	},
	{
		"VC_TEEN_RAIN_WPR_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TEEN_RAIN_WPR_CSO_signals
	},
	{
		"VC_TEEN_RR_PRK_VOL_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TEEN_RR_PRK_VOL_CSO_signals
	},
	{
		"VC_TEEN_SLD_DR_ALRT_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TEEN_SLD_DR_ALRT_CSO_signals
	},
	{
		"VC_TEEN_SLD_DR_CHM_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TEEN_SLD_DR_CHM_CSO_signals
	},
	{
		"VC_TEMP_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TEMP_CSO_signals
	},
	{
		"VC_TEMP_DISP",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_TEMPERATURE_DISPLAY", "PROXI_TEMPERATURE_DISPLAY"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TEMP_DISP_signals
	},
	{
		"VC_TIRE_CIRCUMF",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_TYRE_SIZE", "PROXI_TYRE_SIZE"},
		{nullptr, nullptr, "Int", "Int"},
		0,
		{"mm", "mm", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TIRE_CIRCUMF_signals
	},
	{
		"VC_TLC_PRSNT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, "PROXI_TRAILER_LIGHT_CHECK"},
		{nullptr, nullptr, nullptr, "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TLC_PRSNT_signals
	},
	{
		"VC_TLT_MRR_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TLT_MRR_CSO_signals
	},
	{
		"VC_TORQUE_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TORQUE_CSO_signals
	},
	{
		"VC_TPMS_Configuration",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_TPMS_CONFIGURATION", "PROXI_TPMS_CONFIGURATION"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TPMS_Configuration_signals
	},
	{
		"VC_TRLR_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TRLR_CSO_signals
	},
	{
		"VC_TRLR_NAME_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TRLR_NAME_CSO_signals
	},
	{
		"VC_TRLR_TYPE_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TRLR_TYPE_CSO_signals
	},
	{
		"VC_TRNS_MD_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TRNS_MD_CSO_signals
	},
	{
		"VC_TSBM_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TSBM_Prsnt_signals
	},
	{
		"VC_TcaseTyp",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TcaseTyp_signals
	},
	{
		"VC_TeenKey",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TeenKey_signals
	},
	{
		"VC_ThatchamPrsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_ThatchamPrsnt_signals
	},
	{
		"VC_TireCircumfFT",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mm", "mm", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TireCircumfFT_signals
	},
	{
		"VC_TrailerTPM_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, "PROXI_TRAILER_TPMS"},
		{nullptr, nullptr, nullptr, "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TrailerTPM_Prsnt_signals
	},
	{
		"VC_TransType",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_GEAR_BOX_TYPE_VARIANT", "PROXI_GEAR_BOX_TYPE_VARIANT"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TransType_signals
	},
	{
		"VC_Trans_Equipped",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, "PROXI_GEAR_BOX_TYPE"},
		{nullptr, nullptr, nullptr, "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Trans_Equipped_signals
	},
	{
		"VC_Trans_N_Hold_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_Trans_N_Hold_Prsnt_signals
	},
	{
		"VC_TrnsDrvMdPrsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_TrnsDrvMdPrsnt_signals
	},
	{
		"VC_UNIT_SET_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_UNIT_SET_CSO_signals
	},
	{
		"VC_US_METRIC_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_US_METRIC_CSO_signals
	},
	{
		"VC_VEH_BRAND",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_BRAND_CONFIGURATION_2", "PROXI_BRAND_CONFIGURATION_2"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_VEH_BRAND_signals
	},
	{
		"VC_VEH_LINE",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_VEHICLE_LINE_CONFIGURATION", "PROXI_VEHICLE_LINE_CONFIGURATION"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_VEH_LINE_signals
	},
	{
		"VC_VehCfg1_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_VehCfg1_Stat_signals
	},
	{
		"VC_VehCfg2_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_VehCfg2_Stat_signals
	},
	{
		"VC_VehCfg3_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_VehCfg3_Stat_signals
	},
	{
		"VC_VehCfg4_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_VehCfg4_Stat_signals
	},
	{
		"VC_VehCfg5_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_VehCfg5_Stat_signals
	},
	{
		"VC_VehCfg6_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_VehCfg6_Stat_signals
	},
	{
		"VC_VehCfg7_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_VehCfg7_Stat_signals
	},
	{
		"VC_VehCfgCSO1_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_VehCfgCSO1_Stat_signals
	},
	{
		"VC_VehCfgCSO2_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_VehCfgCSO2_Stat_signals
	},
	{
		"VC_WHL_ALGN_CSO",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_WHL_ALGN_CSO_signals
	},
	{
		"VC_WHL_BASE",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_WHEELBASE", "PROXI_WHEELBASE"},
		{nullptr, nullptr, "Byte", "Byte"},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_WHL_BASE_signals
	},
	{
		"VC_WIN_EXPR_FEAT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_WIN_EXPR_FEAT_signals
	},
	{
		"VC_WTS_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_WTS_Prsnt_signals
	},
	{
		"VC_XWD",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, "PROXI_DRIVE_TYPE_VARIANT", nullptr},
		{nullptr, nullptr, "Byte", nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_XWD_signals
	},
	{
		"VC_eShifter_Prsnt",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VC_eShifter_Prsnt_signals
	},
	{
		"VEH_INT_TEMP",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, "C"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATLH",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VEH_INT_TEMP_signals
	},
	{
		"VehAccel_X",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{"LongAccelerationFailSts_BSM", nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mPerSecSq", "mPerSecSq", "mPerSecSq", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VehAccel_X_signals
	},
	{
		"VehAccel_X_Offset",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mPerSecSq", "mPerSecSq", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VehAccel_X_Offset_signals
	},
	{
		"VehAccel_Y",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{"LatAccelerationFailSts_BSM", nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mPerSecSq", "mPerSecSq", "mPerSecSq", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		VehAccel_Y_signals
	},
	{
		"VehAccel_Y_Offset",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mPerSecSq", "mPerSecSq", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VehAccel_Y_Offset_signals
	},
	{
		"VehPerfAccelPeak_X_Neg",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mPerSecSq", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VehPerfAccelPeak_X_Neg_signals
	},
	{
		"VehPerfAccelPeak_X_Pos",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mPerSecSq", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VehPerfAccelPeak_X_Pos_signals
	},
	{
		"VehPerfAccelPeak_Y_Neg",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mPerSecSq", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VehPerfAccelPeak_Y_Neg_signals
	},
	{
		"VehPerfAccelPeak_Y_Pos",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mPerSecSq", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VehPerfAccelPeak_Y_Pos_signals
	},
	{
		"VehPerfAccel_X",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mpsecsq", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VehPerfAccel_X_signals
	},
	{
		"VehPerfAccel_Y",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"mpsecsq", nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VehPerfAccel_Y_signals
	},
	{
		"VehSpdDisp",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Km/h", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VehSpdDisp_signals
	},
	{
		"VehSpd_MPH",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "Km/h", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		VehSpd_MPH_signals
	},
	{
		"WPR_SYS_HIGH",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 1, 1},
		"PN",
		{nullptr, nullptr, WPR_SYS_HIGH__bitChangeFromATL, WPR_SYS_HIGH__bitChangeFromATLH},
		{nullptr, nullptr, WPR_SYS_HIGH__fromATLto, WPR_SYS_HIGH__fromATLHto},
		1,
		WPR_SYS_HIGH_signals
	},
	{
		"WPR_SYS_INT",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		WPR_SYS_INT_signals
	},
	{
		"WPR_SYS_LOW",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 1, 1},
		"PN",
		{nullptr, nullptr, WPR_SYS_LOW__bitChangeFromATL, WPR_SYS_LOW__bitChangeFromATLH},
		{nullptr, nullptr, WPR_SYS_LOW__fromATLto, WPR_SYS_LOW__fromATLHto},
		1,
		WPR_SYS_LOW_signals
	},
	{
		"WPR_SYS_MIST",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 1, 1},
		"PN",
		{nullptr, nullptr, WPR_SYS_MIST__bitChangeFromATL, WPR_SYS_MIST__bitChangeFromATLH},
		{nullptr, nullptr, WPR_SYS_MIST__fromATLto, WPR_SYS_MIST__fromATLHto},
		1,
		WPR_SYS_MIST_signals
	},
	{
		"WPR_SYS_OFF",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		WPR_SYS_OFF_signals
	},
	{
		"WPR_SYS_WASH",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 1, 1},
		"PN",
		{nullptr, nullptr, WPR_SYS_WASH__bitChangeFromATL, WPR_SYS_WASH__bitChangeFromATLH},
		{nullptr, nullptr, WPR_SYS_WASH__fromATLto, WPR_SYS_WASH__fromATLHto},
		1,
		WPR_SYS_WASH_signals
	},
	{
		"WakeRsn",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		WakeRsn_signals
	},
	{
		"WarningLightEvent",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		WarningLightEvent_signals
	},
	{
		"Water_In_Fuel_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Water_In_Fuel_Stat_signals
	},
	{
		"WhlPlsCnt_FL",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Impulse", "Impulse", "pulse", "pulse"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		WhlPlsCnt_FL_signals
	},
	{
		"WhlPlsCnt_FR",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Impulse", "Impulse", "pulse", "pulse"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		WhlPlsCnt_FR_signals
	},
	{
		"WhlPlsCnt_RL",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Impulse", "Impulse", "pulse", "pulse"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		WhlPlsCnt_RL_signals
	},
	{
		"WhlPlsCnt_RR",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"Impulse", "Impulse", "pulse", "pulse"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		WhlPlsCnt_RR_signals
	},
	{
		"WhlRPM_FL",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"rpm", "rpm", nullptr, "Rev/s"},
		{1.0, 1.0, 1.0, 0.0166666666666667},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		WhlRPM_FL_signals
	},
	{
		"WhlRPM_FR",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"rpm", "rpm", nullptr, "Rev/s"},
		{1.0, 1.0, 1.0, 0.0166666666666667},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		WhlRPM_FR_signals
	},
	{
		"WhlRPM_RL",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"rpm", "rpm", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		WhlRPM_RL_signals
	},
	{
		"WhlRPM_RR",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"rpm", "rpm", nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		WhlRPM_RR_signals
	},
	{
		"WinPos_D_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"percent", nullptr, nullptr, "percent"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		WinPos_D_Sts_signals
	},
	{
		"WinPos_P_Sts",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"percent", nullptr, nullptr, "percent"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		WinPos_P_Sts_signals
	},
	{
		"Windshield_Fluid_Stat",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		2,
		Windshield_Fluid_Stat_signals
	},
	{
		"WirelessPadSts",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		WirelessPadSts_signals
	},
	{
		"WprSw6Posn",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		WprSw6Posn_signals
	},
	{
		"WprWashSw_Psd",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		WprWashSw_Psd_signals
	},
	{
		"WprWash_R_Sw_Posn_V3",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		WprWash_R_Sw_Posn_V3_signals
	},
	{
		"WtrFuelIndLmp_On_Rq",
		true,
		{VALUE_TYPE_INT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, nullptr, nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		WtrFuelIndLmp_On_Rq_signals
	},
	{
		"YawRate",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_FLOAT},
		{"YawRateFailSts_BSM", nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{"DegreesPerSec", "DegreesPerSec", "deg/s", "deg/s"},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"PN",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		YawRate_signals
	},
	{
		"Zacceleration",
		true,
		{VALUE_TYPE_FLOAT, VALUE_TYPE_INT},
		{nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		0,
		{nullptr, nullptr, "mPerSecSq", nullptr},
		{1.0, 1.0, 1.0, 1.0},
		{0.0, 0.0, 0.0, 0.0},
		{0, 0, 0, 0},
		"ATL",
		{nullptr, nullptr, nullptr, nullptr},
		{nullptr, nullptr, nullptr, nullptr},
		1,
		Zacceleration_signals
	}
};

}  // namespace fcacarlib
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

