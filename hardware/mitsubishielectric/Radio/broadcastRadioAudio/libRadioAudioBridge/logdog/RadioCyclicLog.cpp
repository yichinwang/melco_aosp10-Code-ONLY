///
/// @file		RadioCyclicLog.cpp
/// @brief		RadioCyclicLog class source file
/// @author		S.Kamei
/// @date		2021/08/20
/// @version	(version, date, revision author, revision content)
/// @version	0.00,	2021/08/20,	S.Kamei,	Initial version
/// @internal
/// COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
///

// ***************************************************************************
// Include definition
// ***************************************************************************
#include <log/log.h>

#include "RadioHALCyclicLog.h"
#include "RadioCyclicLog.h"

// ***************************************************************************
// Macro definition
// ***************************************************************************


// ***************************************************************************
// Constant definition (as for declaration a header file)
// ***************************************************************************


// ***************************************************************************
// Function definition
// ***************************************************************************


namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace nativeservice {
namespace broadcastRadioAudio {

// ***************************************************************************
// @~english
// Initialize member variable<br>
// @brief		Constructor
// @param		
// @~japanese
// メンバ変数の初期化を行う<br>
// @brief		コンストラクタ
// @param		
// @~
	RadioCyclicLog::RadioCyclicLog()
	{
#ifdef LOGDOG_CYCLIC_SUPPORT

		// Register callback
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIONoParam(static_cast<CyclicLogCallbackOutputHALRADIONoParam>(&outputHALRADIONoParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOResultParam(static_cast<CyclicLogCallbackOutputHALRADIOResultParam>(&outputHALRADIOResultParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOINTParam(static_cast<CyclicLogCallbackOutputHALRADIOINTParam>(&outputHALRADIOINTParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOINTU32Param(static_cast<CyclicLogCallbackOutputHALRADIOINTU32Param>(&outputHALRADIOINTU32Param));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOU32U32Param(static_cast<CyclicLogCallbackOutputHALRADIOU32U32Param>(&outputHALRADIOU32U32Param));

		int ret = 0;
		// HAL_RADIO instance cerate
		LogdogCyclic& rLogdogHAL = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO);
		ret = rLogdogHAL.initialize();
		if(ret != 0) {
			ALOGV("RadioCyclicLog::RadioCyclicLog rLogdogHAL.initialize() error.");
		}

		// HAL_RADIO_AUDIO instance cerate
		LogdogCyclic& rLogdogHALAudio = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_AUDIO);
		ret = rLogdogHALAudio.initialize();
		if(ret != 0) {
			ALOGV("RadioCyclicLog::RadioCyclicLog rLogdogHALAudio.initialize() error.");
		}
#endif
	}

// ***************************************************************************
// @~english
// Destruction processing<br>
// @brief		Destructor
// @~japanese
// 破棄処理を行う<br>
// @brief		デストラクタ
// @~
	RadioCyclicLog::~RadioCyclicLog()
	{
#ifdef LOGDOG_CYCLIC_SUPPORT
		int ret = 0;
		// HAL_RADIO instance terminate
		LogdogCyclic& rLogdogHAL = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO);
		ret = rLogdogHAL.terminate();
		if(ret != 0) {
			ALOGV("RadioCyclicLog::RadioCyclicLog rLogdogHAL.terminate() error.");
		}

		// HAL_RADIO_AUDIO instance terminate
		LogdogCyclic& rLogdogHALAudio = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_AUDIO);
		ret = rLogdogHALAudio.terminate();
		if(ret != 0) {
			ALOGV("RadioCyclicLog::RadioCyclicLog rLogdogHALAudio.terminate() error.");
		}
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for no parameter<br>
// @brief		RadioCyclicLog output for no parameter
// @param		[in] aLogId : Log Id
// @~japanese
// RadioCyclicLogパラメータ無出力<br>
// @brief		RadioCyclicLogパラメータ無出力
// @param		[in] aLogId : Log Id
// @~
	void RadioCyclicLog::outputHALRADIONoParam( const int aLogId ) {

#ifdef LOGDOG_CYCLIC_SUPPORT
		int logfuncid = getLogfuncid(aLogId);
	
		const int ret = LogdogCyclic::getInstance(logfuncid).write(
        LogdogCyclicData(aLogId)
        .make(), ::mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        ALOGV("LogdogCyclic.write() error. logId(0x%x)", aLogId);
	    }
#else
		(void)aLogId;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for Result parameter<br>
// @brief		RadioCyclicLog output for Result parameter
// @param		[in] aLogId : Log Id
// @param		[in] e_result : Result
// @~japanese
// RadioCyclicLogパラメータResult出力<br>
// @brief		RadioCyclicLogパラメータResult出力
// @param		[in] aLogId : Log Id
// @param		[in] e_result : Result
// @~
	void RadioCyclicLog::outputHALRADIOResultParam( const int aLogId , int32_t e_result ) {
#ifdef LOGDOG_CYCLIC_SUPPORT

		int logfuncid = getLogfuncid(aLogId);

		const int ret = LogdogCyclic::getInstance(logfuncid).write(
        LogdogCyclicData(aLogId)
		.put( static_cast<int>(e_result) )
        .make(), ::mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        ALOGV("LogdogCyclic.write() error. logId(0x%x)", aLogId);
	    }
#else
		(void)aLogId;
		(void)e_result;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for Result parameter<br>
// @brief		RadioCyclicLog output for Result parameter
// @param		[in] aLogId : Log Id
// @param		[in] iVal1 : int64_t value1
// @~japanese
// RadioCyclicLogパラメータResult出力<br>
// @brief		RadioCyclicLogパラメータResult出力
// @param		[in] aLogId : Log Id
// @param		[in] iVal1 : int64_t value1
// @~
	void RadioCyclicLog::outputHALRADIOINTParam( const int aLogId , int64_t iVal1 ) {
#ifdef LOGDOG_CYCLIC_SUPPORT

		int logfuncid = getLogfuncid(aLogId);

		const int ret = LogdogCyclic::getInstance(logfuncid).write(
        LogdogCyclicData(aLogId)
		.put(static_cast<const int64_t>(iVal1))
        .make(), ::mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        ALOGV("LogdogCyclic.write() error. logId(0x%x)", aLogId);
	    }
#else
		(void)aLogId;
		(void)iVal1;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for Result parameter<br>
// @brief		RadioCyclicLog output for Result parameter
// @param		[in] aLogId : Log Id
// @param		[in] iVal1  : int64_t value1
// @param		[in] u32Val2 : uint32_t value2
// @~japanese
// RadioCyclicLogパラメータResult出力<br>
// @brief		RadioCyclicLogパラメータResult出力
// @param		[in] aLogId : Log Id
// @param		[in] iVal1  : int64_t value1
// @param		[in] u32Val2 : uint32_t value2
// @~
	void RadioCyclicLog::outputHALRADIOINTU32Param( const int aLogId , int64_t iVal1 , uint32_t u32Val2 ) {
#ifdef LOGDOG_CYCLIC_SUPPORT

		int logfuncid = getLogfuncid(aLogId);

		const int ret = LogdogCyclic::getInstance(logfuncid).write(
        LogdogCyclicData(aLogId)
		.put(static_cast<const int64_t>(iVal1))
		.put(static_cast<const unsigned int>(u32Val2))
        .make(), ::mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        ALOGV("LogdogCyclic.write() error. logId(0x%x)", aLogId);
	    }
#else
		(void)aLogId;
		(void)iVal1;
		(void)u32Val2;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for Result parameter<br>
// @brief		RadioCyclicLog output for Result parameter
// @param		[in] aLogId : Log Id
// @param		[in] u32Val1  : uint32_t value1
// @param		[in] u32Val2 : uint32_t value2
// @~japanese
// RadioCyclicLogパラメータResult出力<br>
// @brief		RadioCyclicLogパラメータResult出力
// @param		[in] aLogId : Log Id
// @param		[in] u32Val1  : uint32_t value1
// @param		[in] u32Val2 : uint32_t value2
// @~
	void RadioCyclicLog::outputHALRADIOU32U32Param( const int aLogId , uint32_t u32Val1 , uint32_t u32Val2 ) {
#ifdef LOGDOG_CYCLIC_SUPPORT

		int logfuncid = getLogfuncid(aLogId);

		const int ret = LogdogCyclic::getInstance(logfuncid).write(
        LogdogCyclicData(aLogId)
		.put(static_cast<const unsigned int>(u32Val1))
		.put(static_cast<const unsigned int>(u32Val2))
        .make(), ::mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        ALOGV("LogdogCyclic.write() error. logId(0x%x)", aLogId);
	    }
#else
		(void)aLogId;
		(void)u32Val1;
		(void)u32Val2;
#endif
	}

// ***************************************************************************
// @~english
// Get LogFuncId<br>
// @brief		Get LogFuncId
// @param		[in] aLogId : Log Id
// @~japanese
// LogFuncId取得<br>
// @brief		LogFuncId取得
// @param		[in] aLogId : Log Id
// @~
	int RadioCyclicLog::getLogfuncid( const int aLogId)
	{
		int retId = RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_AUDIO;

		if((RadioHALCyclicLog::C_LOGID_LIBRADIOAUDIOBRIDGE_INITIALIZE == aLogId)
		|| (RadioHALCyclicLog::C_LOGID_LIBRADIOAUDIOBRIDGE_AUDIOOPEN == aLogId)
		|| (RadioHALCyclicLog::C_LOGID_LIBRADIOAUDIOBRIDGE_AUDIOCLOSE == aLogId)
		|| (RadioHALCyclicLog::C_LOGID_LIBRADIOAUDIOBRIDGE_AUDIOOUTPUTSTART == aLogId)
		|| (RadioHALCyclicLog::C_LOGID_LIBRADIOAUDIOBRIDGE_AUDIOOUTPUTSTOP == aLogId)
		|| (RadioHALCyclicLog::C_LOGID_LIBRADIOAUDIOBRIDGE_AUDIOWRITE == aLogId)
		|| (RadioHALCyclicLog::C_LOGID_LIBRADIOAUDIOBRIDGE_WRITEUNEXPECTED == aLogId)
		|| (RadioHALCyclicLog::C_LOGID_LIBRADIOAUDIOBRIDGE_WRITEERROR == aLogId))
		{
			retId = RadioHALCyclicLog::C_LOGFUNCID_HALRADIO;
		}

		return retId;
	}

}  // namespace broadcastRadioAudio
}  // namespace nativeservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
