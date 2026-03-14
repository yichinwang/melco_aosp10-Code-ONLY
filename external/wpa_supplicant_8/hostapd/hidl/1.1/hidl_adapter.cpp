/*
 * hidl interface for wpa_supplicant daemon
 * Copyright (c) 2004-2016, Jouni Malinen <j@w1.fi>
 * Copyright (c) 2004-2016, Roshan Pius <rpius@google.com>
 *
 * This software may be distributed under the terms of the BSD license.
 * See README for more details.
 */

#include <algorithm>
#include <regex>

#include "hidl_adapter.h"

extern "C"
{
#include "utils/common.h"
}

namespace android {
namespace hardware {
namespace wifi {
namespace hostapd {
namespace V1_1 {
namespace implementation {

template <class CallbackType>
int registerForDeathAndAddCallbackHidlObjectToList(
    const android::sp<CallbackType> &callback,
    const std::function<void(const android::sp<CallbackType> &)>
	&on_hidl_died_fctor,
    std::vector<android::sp<CallbackType>> &callback_list)
{
	callback_list.push_back(callback);
	return 0;
}


HidlAdapter *HidlAdapter::instance_ = NULL;

HidlAdapter *HidlAdapter::getInstance()
{
	if (!instance_)
		instance_ = new HidlAdapter();
	return instance_;
}

void HidlAdapter::destroyInstance()
{
	if (instance_)
		delete instance_;
	instance_ = NULL;
}


void HidlAdapter::removeDissociationCallbackHidlObject(
    const android::sp<IHostapdDissociationCallback> &callback)
{
	dissociation_callbacks_.erase(
	    std::remove(
		dissociation_callbacks_.begin(), dissociation_callbacks_.end(),
		callback),
	    dissociation_callbacks_.end());
}

int HidlAdapter::addDissociationCallbackHidlObject(
    const android::sp<IHostapdDissociationCallback> &callback)
{
	wpa_printf(
	    MSG_ERROR, "Notifying disconnection callback registered");

	// Register for death notification before we add it to our list.
	auto on_hidl_died_fctor = std::bind(
	     &HidlAdapter::removeDissociationCallbackHidlObject, this,
	     std::placeholders::_1);
	return registerForDeathAndAddCallbackHidlObjectToList<
	      IHostapdDissociationCallback>(
	     callback, on_hidl_died_fctor, dissociation_callbacks_);
	return 0;
}


/**
 * Helper function to invoke the provided callback method on all the
 * registered |IHostapdDissociationCallback| callback hidl objects.
 *
 * @param method Pointer to the required hidl method from
 * |IHostapdDissociationCallback|.
 */
void HidlAdapter::callWithEachDissociationCallback(
    const std::function<Return<void>(android::sp<IHostapdDissociationCallback>)> &method)
{
	for (const auto &callback : dissociation_callbacks_) {
		if (!method(callback).isOk()) {
			wpa_printf(MSG_ERROR, "Failed to invoke HIDL callback");
		}
	}
}

int HidlAdapter::nitifyDissociationReason(struct hostapd_data *hapd, const unsigned char *mac,
											const unsigned char *txMac, int reason)
{
	//callWithEachDissociationCallback
	// Invoke the |onStatusChanged| method on all registered callbacks.

	callWithEachDissociationCallback(std::bind(
	    &IHostapdDissociationCallback::onStatusChanged, std::placeholders::_1, mac, txMac,
	    reason));
	return 0;
}

int HidlAdapter::nitifyAssociation(struct hostapd_data *hapd, const unsigned char* mac,
									const unsigned char* txMac)
{
	//callWithEachDissociationCallback
	// Invoke the |onConnect| method on all registered callbacks.

	callWithEachDissociationCallback(std::bind(
	    &IHostapdDissociationCallback::onConnect, std::placeholders::_1, mac, txMac
	));
	return 0;
}

}  // implementation
}  // namespace V1_1
}  // namespace hostapd
}  // namespace wifi
}  // namespace hardware
}  // namespace android