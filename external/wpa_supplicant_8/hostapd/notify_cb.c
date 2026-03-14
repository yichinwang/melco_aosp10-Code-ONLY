/*
 * hostapd / main()
 * Copyright (c) 2002-2019, Jouni Malinen <j@w1.fi>
 *
 * This software may be distributed under the terms of the BSD license.
 * See README for more details.
 */

#include "utils/includes.h"
#ifndef CONFIG_NATIVE_WINDOWS
#include <syslog.h>
#include <grp.h>
#endif /* CONFIG_NATIVE_WINDOWS */

#include "utils/common.h"
#include "utils/eloop.h"
#include "utils/uuid.h"
#include "crypto/random.h"
#include "crypto/tls.h"
#include "common/version.h"
#include "common/dpp.h"
#include "drivers/driver.h"
#include "eap_server/eap.h"
#include "eap_server/tncs.h"
#include "ap/hostapd.h"
#include "ap/ap_config.h"
#include "ap/ap_drv_ops.h"
#include "ap/dpp_hostapd.h"
#include "fst/fst.h"
#include "config_file.h"
#include "eap_register.h"
#include "ctrl_iface.h"
#ifdef CONFIG_CTRL_IFACE_HIDL
#include "hidl.h"
#endif /* CONFIG_CTRL_IFACE_HIDL */

//std::vector<android::sp<ISupplicantCallback>> supplicant_callbacks_;

int notify_hostapd_connect(struct hostapd_data *hapd, const u8 * mac, const  u8 * txMac) {

	wpa_printf(MSG_ERROR, "func call: notify_hostapd_connect");
	hostapd_hidl_notify_connect(hapd, mac, txMac);
	return 0;
}

int notify_hostapd_disconnect_reason(struct hostapd_data *hapd, const u8 * mac, const  u8 * txMac, int reason) {

	wpa_printf(MSG_ERROR, "func call: notify_hostapd_disconnect_reason");
	hostapd_hidl_notify_disconnect_reason(hapd, mac, txMac, reason);
	return 0;
}