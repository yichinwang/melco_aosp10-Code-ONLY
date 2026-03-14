///
/// @file		RadioLog.cpp
/// @brief		RadioLog class source file
/// @author		K.Nagaoka
/// @date		2019/04/01
/// @version	(version, date, revision author, revision content)
/// @version	0.00,	2019/04/01,	K.Nagaoka,	Initial version
/// @internal
/// COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
///

// ***************************************************************************
// Include definition
// ***************************************************************************
#ifdef LOGDOG_SERIAL_SUPPORT
#include <stdarg.h>
#include <stdio.h>
#include <stdlib.h>
#include <android/log.h>
#include "LogdogSerial.h"
#else
#ifdef LOGCAT_OUTPUT_ON
#ifndef LOG_NDEBUG
#define LOG_NDEBUG 0
#endif
#define	LOG_TAG	"BroadcastradioHAL"
#endif
#include <log/log.h>
#endif
#include "RadioLog.h"
#include "RadioHALLog.h"

// ***************************************************************************
// Macro definition
// ***************************************************************************


// ***************************************************************************
// Constant definition (as for declaration a header file)
// ***************************************************************************


// ***************************************************************************
// Function definition
// ***************************************************************************


namespace android {
namespace hardware {
namespace broadcastradio {
namespace melco {
namespace V1_0 {
namespace implementation {

// ***************************************************************************
// @~english
// Initialize member variable<br>
// @brief		Constructor
// @~japanese	
// メンバ変数の初期化を行う<br>
// @brief		コンストラクタ
// @~
	RadioLog::RadioLog()
	{
		RadioHALLog::RegisterCallback(static_cast<LogCallbackFn>(outputSerialLog));
	}
	
// ***************************************************************************
// @~english
// Destruction processing<br>
// @brief		Destructor
// @~japanese
// 破棄処理を行う<br>
// @brief		デストラクタ
// @~
	RadioLog::~RadioLog()
	{
	}

// ***************************************************************************
// @~english
// Serial log output function<br>
// @brief		Serial log output function
// @param		[in] level	: log level
// @param		[in] pArg	: output string
// @param		void
// @~japanese
// シリアルログ出力<br>
// @brief		シリアルログ出力
// @param		[in] level	: ログレベル
// @param		[in] pArg	: 出力文字列ポインタ
// @param		void
// @~
	void RadioLog::outputSerialLog(const uint8_t level, const char* pArg)
	{
#ifdef LOGDOG_SERIAL_SUPPORT
		switch(level){
		case E_RADIOHAL_LOG_LEVEL_VERBOSE:
			__android_logdog_print(mitsubishielectric::ahu::logdoglib::ANDROID_LOGDOG_VERBOSE, "BroadcastradioHAL", pArg);
			break;
		case E_RADIOHAL_LOG_LEVEL_DEBUG:
			__android_logdog_print(mitsubishielectric::ahu::logdoglib::ANDROID_LOGDOG_DEBUG, "BroadcastradioHAL", pArg);
			break;
		case E_RADIOHAL_LOG_LEVEL_INFO:
			__android_logdog_print(mitsubishielectric::ahu::logdoglib::ANDROID_LOGDOG_INFO, "BroadcastradioHAL", pArg);
			break;
		case E_RADIOHAL_LOG_LEVEL_WARN:
			__android_logdog_print(mitsubishielectric::ahu::logdoglib::ANDROID_LOGDOG_WARN, "BroadcastradioHAL", pArg);
			break;
		case E_RADIOHAL_LOG_LEVEL_FATAL:
			__android_logdog_print(mitsubishielectric::ahu::logdoglib::ANDROID_LOGDOG_FATAL, "BroadcastradioHAL", pArg);
			break;
		default:
			break;
		}
#else
#ifdef LOGCAT_OUTPUT_ON
		switch(level) {
		case E_RADIOHAL_LOG_LEVEL_VERBOSE:
			// nop
			break;
		case E_RADIOHAL_LOG_LEVEL_DEBUG:
		case E_RADIOHAL_LOG_LEVEL_INFO:
		case E_RADIOHAL_LOG_LEVEL_WARN:
		case E_RADIOHAL_LOG_LEVEL_FATAL:
			ALOGV("%s", pArg);
			break;
		default:
			// nop
			break;
		}
#else
		// warning
		if((level == 0U) || (pArg == nullptr)){
		}
#endif
#endif
	}
}  // namespace implementation
}  // namespace V1_0
}  // namespace melco
}  // namespace broadcastradio
}  // namespace hardware
}  // namespace android
