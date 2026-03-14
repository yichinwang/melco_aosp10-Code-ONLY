/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UUID.h"
#include <uuid/uuid.h>

#include <cassert>

#include "Pack.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {

class uuid_impl {
public:
    explicit uuid_impl() { uuid_generate(this->m_value); }

    explicit uuid_impl(const std::string& value)
    {
        int result = uuid_parse(value.c_str(), m_value);
        assert(result == 0);
        (void)result;
    }

    explicit uuid_impl(const uuid_impl& other) { uuid_copy(this->m_value, other.m_value); }

    ~uuid_impl() = default;

    uuid_impl& operator=(const uuid_impl& other)
    {
        if (this != &other) {
            uuid_copy(this->m_value, other.m_value);
        }
        return *this;
    }

    std::string toString() const
    {
        const std::size_t kUUIDStringLength = 36;
        char s[kUUIDStringLength + 1];
        uuid_unparse(m_value, s);
        return std::string(s);
    }

    bool fromString(const std::string& value) { return uuid_parse(value.c_str(), m_value) == 0; }

    friend bool operator<(const uuid_impl& l, const uuid_impl& r)
    {
        return uuid_compare(l.m_value, r.m_value) < 0;
    }

    friend bool operator==(const uuid_impl& l, const uuid_impl& r)
    {
        return uuid_compare(l.m_value, r.m_value) == 0;
    }

public:
    uuid_t m_value;
};

UUID::UUID()
    : m_impl(new (std::nothrow) uuid_impl())
{
}

UUID::UUID(const UUID& other)
    : m_impl(new (std::nothrow) uuid_impl(*other.m_impl))
{
}

UUID::UUID(const std::string& value)
    : m_impl(new (std::nothrow) uuid_impl(value))
{
}

UUID& UUID::operator=(const UUID& other)
{
    if (this != &other) {
        m_impl.reset(new (std::nothrow) uuid_impl(*other.m_impl));
    }
    return *this;
}

UUID::UUID(UUID&& other)
    : m_impl(std::move(other.m_impl))
{
}

UUID& UUID::operator=(UUID&& other)
{
    m_impl = std::move(other.m_impl);
    return *this;
}

UUID::~UUID() {}

std::string UUID::toString() const { return m_impl->toString(); }

UUID UUID::getNull() { return UUID{"00000000-0000-0000-0000-000000000000"}; }

bool UUID::isNull() const { return uuid_is_null(m_impl->m_value) == 1; }

bool operator<(const UUID& l, const UUID& r) { return (*l.m_impl) < (*r.m_impl); };

bool operator==(const UUID& l, const UUID& r) { return (*l.m_impl) == (*r.m_impl); };

std::vector<uint8_t> toByteArray(const UUID& in) { return pack(in.toString()); }

std::size_t fromByteArray(const std::vector<uint8_t>& in, UUID& out)
{
    std::string value;
    std::size_t result = std::distance(in.begin(), unpack(in, value));
    out = UUID(value);
    return result;
}

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
