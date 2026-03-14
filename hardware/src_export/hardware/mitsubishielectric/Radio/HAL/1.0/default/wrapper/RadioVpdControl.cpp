///
/// @file		RadioVpdControl.cpp
/// @brief		RadioVpdControl class source file
/// @author		K.Nagoaka
/// @date		2018/10/29
/// @version	(version, date, revision author, revision content)
/// @version	0.00,	2018/10/29,	K.Nagoaka,	Initial version
/// @internal
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
///

// ***************************************************************************
// Include definition
// ***************************************************************************
#ifdef VPD_SUPPORT
#include "ClientCreator.h"
#include "LibVehiclePwrLog.h"
#include "libMelcoCommon.h"
#endif
#include "RadioHALLog.h"
#include "RadioHALCyclicLog.h"
#include "RadioVpCallback.h"
#include "RadioVpdControl.h"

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

#ifdef VPD_SUPPORT
using ::com::mitsubishielectric::ahu::vehiclepwrmgr::lib::ClientCreator;
INativeClient*	RadioVpdControl::m_VpsClient = nullptr;
#endif

// ***************************************************************************
// @~english
// Initialize member variable<br>
// @brief		Constructor
// @~japanese
// メンバ変数の初期化を行う<br>
// @brief		コンストラクタ
// @~
	RadioVpdControl::RadioVpdControl()
	{
	}

// ***************************************************************************
// @~english
// Destruction processing<br>
// @brief		Destructor
// @~japanese
// 破棄処理を行う<br>
// @brief		デストラクタ
// @~
	RadioVpdControl::~RadioVpdControl()
	{
#ifdef VPD_SUPPORT
		com::mitsubishielectric::ahu::vehiclepwrmgr::lib::TerminateLibVehiclePwrLogMessages();
		com::mitsubishielectric::ahu::common::TerminateCommonLogMessages();
#endif
	}

// ***************************************************************************
// @~english
// Subscribe Callback to vehicle power lib<br>
// @brief		Send command to VCPU
// @param		[in] foreContrl	: foreControl thread instance
// @return		void
// @~japanese
// vehicle power libにcallbackをsubscribeする<br>
// @brief		vehicle power libにcallbackをsubscribeする
// @param		[in] foreContrl	: foreControl thread instance
// @return		void
// @~
	void RadioVpdControl::subscribeCallback(ForeControl* foreContrl)
	{
#ifdef VPD_SUPPORT
		if( nullptr != foreContrl ){
			foreContrl->RegisterCallback(static_cast<VpdCallbackFn>(sendNotificationVpd));
		}
		com::mitsubishielectric::ahu::common::InitializeCommonLogMessages();
		com::mitsubishielectric::ahu::vehiclepwrmgr::lib::InitializeLibVehiclePwrLogMessages();
		m_VpsClient = ClientCreator::CreateNativeClient();
		RadioVpCallback* radioVpCallback = new RadioVpCallback(foreContrl);
		if( (m_VpsClient != nullptr) && (radioVpCallback != nullptr) ) {
			RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioVpdControl::%s m_VpsClient subscribe\n", __func__);
			m_VpsClient->subscribe(radioVpCallback);
		} else {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioVpdControl::%s vehiclePowerDemon connect error\n", __func__ );
		}
#else
		if(foreContrl == nullptr){
		}

#endif
		return;
	}

// ***************************************************************************
// @~english
// Send notification to VehiclePowerDaemon process<br>
// @brief		Send notification to VehiclePowerDaemon
// @param		[in] noticeType	: type of notification
// @return		void
// @~japanese
// VehiclePowerDaemon通知処理<br>
// @brief		VehiclePowerDaemon通知処理
// @param		[in] noticeType	: 通知種別
// @return		void
// @~
	void RadioVpdControl::sendNotificationVpd(uint8_t noticeType)
	{
		RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioVpdControl::%s noticeType[%d]\n", __func__, noticeType);

#ifdef VPD_SUPPORT
		if( m_VpsClient == nullptr){
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioVpdControl::%s m_VpsClient is null\n", __func__);
		} else {
			if( 0U == noticeType ) {
				RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioVpdControl::%s call stopProcessingComplete\n", __func__);
				m_VpsClient->stopProcessingComplete();
			}
		}
#endif
		return;
	}

}  // namespace implementation
}  // namespace V1_0
}  // namespace melco
}  // namespace broadcastradio
}  // namespace hardware
}  // namespace android
