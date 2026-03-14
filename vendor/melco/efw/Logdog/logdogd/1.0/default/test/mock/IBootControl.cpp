/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <android/hardware/boot/1.0/IBootControl.h>

#include <array>

namespace sandbox {

struct BootSlot {
    BootSlot(bool _bootable, const char* _suff)
        : bootable(_bootable)
        , suff(_suff)
    {
    }

    bool bootable;
    const char* suff;
};

std::array<BootSlot, 2> bootSlots = {BootSlot{true, "a"}, BootSlot{true, "b"}};

size_t currentBootSlot = 0;

using ::android::hardware::boot::V1_0::BoolResult;
using ::android::hardware::boot::V1_0::CommandResult;

struct BootControl : public ::android::hardware::boot::V1_0::IBootControl {
    virtual bool isRemote() const override { return false; }

    virtual ::android::hardware::Return<uint32_t> getNumberSlots() override;

    virtual ::android::hardware::Return<uint32_t> getCurrentSlot() override;

    virtual ::android::hardware::Return<void> markBootSuccessful(
        markBootSuccessful_cb _hidl_cb) override;

    virtual ::android::hardware::Return<void> setActiveBootSlot(
        uint32_t slot,
        setActiveBootSlot_cb _hidl_cb) override;

    virtual ::android::hardware::Return<void> setSlotAsUnbootable(
        uint32_t slot,
        setSlotAsUnbootable_cb _hidl_cb) override;

    virtual ::android::hardware::Return<BoolResult> isSlotBootable(uint32_t slot) override;

    virtual ::android::hardware::Return<BoolResult> isSlotMarkedSuccessful(uint32_t slot) override;

    virtual ::android::hardware::Return<void> getSuffix(uint32_t slot,
                                                        getSuffix_cb _hidl_cb) override;
};

::android::hardware::Return<uint32_t> BootControl::getNumberSlots()
{
    return ::android::hardware::Return<uint32_t>(sandbox::bootSlots.size());
}

::android::hardware::Return<uint32_t> BootControl::getCurrentSlot()
{
    return ::android::hardware::Return<uint32_t>(sandbox::currentBootSlot);
}

::android::hardware::Return<void> BootControl::markBootSuccessful(markBootSuccessful_cb _hidl_cb)
{
    _hidl_cb(CommandResult{true, ::android::hardware::hidl_string("")});
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<void> BootControl::setActiveBootSlot(uint32_t slot,
                                                                 setActiveBootSlot_cb _hidl_cb)
{
    if (slot < sandbox::bootSlots.size()) {
        sandbox::currentBootSlot = slot;
        _hidl_cb(CommandResult{true, ::android::hardware::hidl_string("")});
    }
    else {
        _hidl_cb(CommandResult{false, ::android::hardware::hidl_string("invalid slot")});
    }
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<void> BootControl::setSlotAsUnbootable(uint32_t slot,
                                                                   setSlotAsUnbootable_cb _hidl_cb)
{
    if (slot < sandbox::bootSlots.size()) {
        sandbox::bootSlots[slot].bootable = false;
        _hidl_cb(CommandResult{true, ::android::hardware::hidl_string("")});
    }
    else {
        _hidl_cb(CommandResult{false, ::android::hardware::hidl_string("invalid slot")});
    }
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<BoolResult> BootControl::isSlotBootable(uint32_t slot)
{
    BoolResult r = BoolResult::INVALID_SLOT;
    if (slot < sandbox::bootSlots.size()) {
        r = sandbox::bootSlots[slot].bootable ? BoolResult::TRUE : BoolResult::FALSE;
    }
    return ::android::hardware::Return<BoolResult>(r);
}

::android::hardware::Return<BoolResult> BootControl::isSlotMarkedSuccessful(uint32_t /*slot*/)
{
    return ::android::hardware::Return<BoolResult>(BoolResult::TRUE);
}

::android::hardware::Return<void> BootControl::getSuffix(uint32_t slot, getSuffix_cb _hidl_cb)
{
    if (slot < sandbox::bootSlots.size()) {
        ::android::hardware::hidl_string slotSuffix(sandbox::bootSlots[slot].suff);
        _hidl_cb(slotSuffix);
    }
    else {
        ::android::hardware::hidl_string slotSuffix("");
        _hidl_cb(slotSuffix);
    }
    return ::android::hardware::Return<void>();
}

}  // namespace sandbox

namespace android {
namespace hardware {
namespace boot {
namespace V1_0 {

::android::sp<IBootControl> IBootControl::getService(const std::string& /*serviceName*/,
                                                     bool /*getStub*/)
{
    static sandbox::BootControl bootControl;
    return &bootControl;
}

}  // namespace V1_0
}  // namespace boot
}  // namespace hardware
}  // namespace android
