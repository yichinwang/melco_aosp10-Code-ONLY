///
/// @file		RadioVehicleConfig.cpp
/// @brief		RadioVehicleConfig class source file
/// @author		K.Nagoaka
/// @date		2019/3/18
/// @version	(version, date, revision author, revision content)
/// @version	0.00,	2019/3/18,	K.Nagoaka,	Initial version
/// @internal
/// COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
///

// ***************************************************************************
// Include definition
// ***************************************************************************
#include "RadioVehicleConfig.h"
#include "RadioHALLog.h"
#include "RadioHALCyclicLog.h"
#ifdef VC_SUPPORT
#include "libVehicleConfig.h"
#endif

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
	RadioVehicleConfig::RadioVehicleConfig()
		: m_FM2Presence(0U)
		, m_DABPresence(0U)
	{
	#ifdef VC_SUPPORT
		com::mitsubishielectric::ahu::vehicleconfig::InitializeLibVehicleConfigLogMessages();
		m_libVehicleConfigReader = IVehicleConfigReader::create();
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
	RadioVehicleConfig::~RadioVehicleConfig()
	{
	#ifdef VC_SUPPORT
		com::mitsubishielectric::ahu::vehicleconfig::TerminateLibVehicleConfigLogMessages();
	#endif
	}

// ***************************************************************************
// @~english
// Read PROXI from VehicleConfig<br>
// @brief		Read PROXI from VehicleConfig
// @param		void
// @return		void
// @~japanese
// VehicleConfigからRadioHALに必要なPROXIを読み出す<br>
// @brief		VehicleConfigからRadioHALに必要なPROXIを読み出す
// @param		void
// @return		void
// @~
	void RadioVehicleConfig::readProxi()
	{
#ifdef VC_SUPPORT

		if (m_libVehicleConfigReader){
			m_libVehicleConfigReader->getByte("PROXI_FM2_PRESENCE", m_FM2Presence);
			m_libVehicleConfigReader->getByte("PROXI_DAB_PRESENCE", m_DABPresence);
		}
#endif
		RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioVehicleConfig::%s m_FM2Presence(%d) m_DABPresence(%d)", __func__, m_FM2Presence, m_DABPresence);
		RadioHALCyclicLog::outputHALRADIOUINT8Param2(RadioHALCyclicLog::C_LOGID_READ_PROXI
																	, m_FM2Presence
																	, m_DABPresence);

		return;
	}

// ***************************************************************************
// @~english
// Get FM2Pesence<br>
// @brief		Get FM2Pesence
// @param		void
// @return		uint8_t:FM2Presence
// @~japanese
// FM2Presence情報取得<br>
// @brief		PROXIから読み出したFM2Presenceを取得する
// @param		void
// @return		uint8_t:FM2Presence
// @~
	uint8_t RadioVehicleConfig::getFM2Presence() const{
		return m_FM2Presence;
	}

// ***************************************************************************
// @~english
// Get DABPresence<br>
// @brief		Get DABPresence
// @param		void
// @return		uint8_t:DABPresence
// @~japanese
// DABPresence情報取得<br>
// @brief		PROXIから読み出したDABPresenceを取得する
// @param		void
// @return		uint8_t:DABPresence
// @~
	uint8_t RadioVehicleConfig::getDABPresence() const{
		return m_DABPresence;
	}

}  // namespace implementation
}  // namespace V1_0
}  // namespace melco
}  // namespace broadcastradio
}  // namespace hardware
}  // namespace android
