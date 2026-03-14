/*
 * Copyright (C) 2017 Invensense, Inc.
 *
 * This software is licensed under the terms of the GNU General Public
 * License version 2, as published by the Free Software Foundation, and
 * may be copied, distributed, and modified under those terms.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 */

#include <linux/kernel.h>
#include <linux/device.h>
#include <linux/module.h>
#include <linux/slab.h>
#include <linux/i2c.h>
#include <linux/pm.h>
#include <linux/crc8.h>
#include <linux/atomic.h>
#include <linux/spinlock.h>
#include <linux/delay.h>
#include <linux/hrtimer.h>
#include <linux/ktime.h>
#ifdef CONFIG_RTC_INTF_ALARM
#include <linux/android_alarm.h>
#endif
#include <linux/irqreturn.h>
#include <linux/math64.h>
#include <linux/iio/iio.h>
#include <linux/iio/buffer.h>
#include <linux/iio/trigger.h>
#include <linux/iio/trigger_consumer.h>
#include <linux/iio/triggered_buffer.h>
#include <linux/iio/sysfs.h>

/* hack for using sptb100 standalone inside icm20789 */
/* #define SPTB100_STANDALONE_ICM20789 */

static inline ktime_t sptb100_get_time(void)
{
	ktime_t ts;

#ifdef CONFIG_RTC_INTF_ALARM
	/* Workaround for some platform on which monotonic clock and
	 * Android SystemClock has a gap.
	 */
	ts = alarm_get_elapsed_realtime();
#else
	ts = ktime_get_boottime();
#endif
	return ts;
}

#define SPTB100_ID_REG_GET(_reg)	((_reg) & 0x003F)
#define SPTB100_ID_REG			0x08
#define SPTB100_RESPONSE_WORD_LENGTH	3
#define SPTB100_CRC8_WORD_LENGTH	2
#define SPTB100_CRC8_POLYNOMIAL		0x31
#define SPTB100_CRC8_INIT		0xFF

enum sptb100_chip {
	SPTB100,
};

enum sptb100_mode {
	SPTB100_MODE_1,	// LP mode
	SPTB100_MODE_2,	// N mode
	SPTB100_MODE_3,	// LN mode
	SPTB100_MODE_4,	// ULN mode
	SPTB100_MODE_NB,
};

enum sptb100_attributes {
	SPTB100_ATTR_SAMP_AVAIL_FREQ,
	SPTB100_ATTR_MODE,
	SPTB100_ATTR_CALIBDATA,
};

enum sptb100_channel {
	SPTB100_CHANNEL_PRESSURE,
	SPTB100_CHANNEL_TEMPERATURE,
	SPTB100_CHANNEL_TIMESTAMP,
};

struct sptb100_state {
	struct i2c_client *client;
	enum sptb100_chip chip;
	atomic_t mode;
	struct iio_trigger *trig;
	struct hrtimer timer;
	ktime_t period;
	spinlock_t period_lock;
	int16_t cal[4];
};

struct sptb100_command {
	__be16 cmd;
	unsigned long wait_us;
	unsigned long wait_max_us;
	size_t response_word_nb;
};

static const struct sptb100_command sptb100_cmd_soft_reset = {
	.cmd = cpu_to_be16(0x805D),
	.wait_us = 0,
	.response_word_nb = 0,
};
static const struct sptb100_command sptb100_cmd_read_id = {
	.cmd = cpu_to_be16(0xEFC8),
	.wait_us = 0,
	.response_word_nb = 1,
};
static const struct sptb100_command sptb100_cmd_read_otp = {
	.cmd = cpu_to_be16(0xC7F7),
	.wait_us = 0,
	.response_word_nb = 1,
};
static const struct sptb100_command sptb100_cmd_measure[] = {
	[SPTB100_MODE_1] = {
		.cmd = cpu_to_be16(0x401A),
		.wait_us = 1800,
		.wait_max_us = 2000,
		.response_word_nb = 3,
	},
	[SPTB100_MODE_2] = {
		.cmd = cpu_to_be16(0x48A3),
		.wait_us = 6400,
		.wait_max_us = 6600,
		.response_word_nb = 3,
	},
	[SPTB100_MODE_3] = {
		.cmd = cpu_to_be16(0x5059),
		.wait_us = 23800,
		.wait_max_us = 24000,
		.response_word_nb = 3,
	},
	[SPTB100_MODE_4] = {
		.cmd = cpu_to_be16(0x58E0),
		.wait_us = 88000,
		.wait_max_us = 88200,
		.response_word_nb = 3,
	},
};

static const uint8_t sptb100_switch_mode_otp[] = {0xC5, 0x95, 0x00, 0x66, 0x9c};

static const char *sptb100_mode_strings[] = {
	[SPTB100_MODE_1] = "1",
	[SPTB100_MODE_2] = "2",
	[SPTB100_MODE_3] = "3",
	[SPTB100_MODE_4] = "4",
};

static const unsigned sptb100_min_freq = 1;
static const unsigned sptb100_max_freq[] = {
	[SPTB100_MODE_1] = 200,
	[SPTB100_MODE_2] = 150,
	[SPTB100_MODE_3] = 30,
	[SPTB100_MODE_4] = 11,
};

DECLARE_CRC8_TABLE(sptb100_crc8_table);

static inline int sptb100_i2c_xfer(struct i2c_adapter *adap,
				   struct i2c_msg *msgs, int num)
{
	int ret;

	ret = i2c_transfer(adap, msgs, num);
	if (ret < 0)
		return ret;

	if (ret == num)
		ret = 0;
	else
		ret = -EIO;

	return ret;
}

#ifdef SPTB100_STANDALONE_ICM20789
static int sptb100_hack_icm20789(struct i2c_client *client)
{
#define I2C_ADDR		0x68
#define REG_WHO_AM_I		0x75
#define REG_PWR_MGMT_1		0x6B
#define BIT_H_RESET		0x80
#define BIT_SLEEP		0x40
#define BIT_CLK_PLL		0x01
#define REG_USER_CTRL		0x6A
#define REG_INT_PIN_CFG		0x37
#define BIT_INT_LEVEL		0x80
#define BIT_INT_OPEN		0x40
#define BIT_BYPASS_EN		0x02
	uint8_t msg[2];
	struct i2c_msg write_reg[] = {
		{
			.addr = I2C_ADDR,
			.flags = 0,
			.len = 2,
			.buf = msg,
		},
	};
	struct i2c_msg read_reg[] = {
		{
			.addr = I2C_ADDR,
			.flags = 0,
			.len = 1,
			.buf = &msg[0],
		}, {
			.addr = I2C_ADDR,
			.flags = I2C_M_RD,
			.len = 1,
			.buf = &msg[1],
		},
	};
	int ret;

	/* verify whoami */
	msg[0] = REG_WHO_AM_I;
	ret = sptb100_i2c_xfer(client->adapter, read_reg, ARRAY_SIZE(read_reg));
	if (ret < 0)
		return ret;
	dev_info(&client->dev, "icm20789 whoami: %#x\n", msg[1]);

	/* reset and power on */
	msg[0] = REG_PWR_MGMT_1;
	msg[1] = BIT_H_RESET;
	ret = sptb100_i2c_xfer(client->adapter, write_reg, ARRAY_SIZE(write_reg));
	if (ret < 0)
		return ret;
	msleep(100);
	msg[0] = REG_PWR_MGMT_1;
	msg[1] = BIT_CLK_PLL;
	ret = sptb100_i2c_xfer(client->adapter, write_reg, ARRAY_SIZE(write_reg));
	if (ret < 0)
		return ret;
	msleep(100);
	msg[0] = REG_USER_CTRL;
	msg[1] = 0;
	ret = sptb100_i2c_xfer(client->adapter, write_reg, ARRAY_SIZE(write_reg));
	if (ret < 0)
		return ret;

	/* enable i2c bypass mode and open drain interrupt */
	msg[0] = REG_INT_PIN_CFG;
	msg[1] = BIT_INT_LEVEL | BIT_INT_OPEN | BIT_BYPASS_EN;
	ret = sptb100_i2c_xfer(client->adapter, write_reg, ARRAY_SIZE(write_reg));
	if (ret < 0)
		return ret;

	/* put chip to sleep */
	msg[0] = REG_PWR_MGMT_1;
	msg[1] = BIT_SLEEP;
	ret = sptb100_i2c_xfer(client->adapter, write_reg, ARRAY_SIZE(write_reg));
	if (ret < 0)
		return ret;

	return 0;
}
#endif

static int sptb100_send_cmd(struct sptb100_state *st,
			    const struct sptb100_command *cmd,
			    __be16 *buf, size_t buf_len)
{
	struct i2c_client *client = st->client;
	size_t size = cmd->response_word_nb * SPTB100_RESPONSE_WORD_LENGTH;
	uint8_t data[16];
	uint8_t *ptr;
	uint8_t *buf_ptr = (uint8_t *)buf;
	struct i2c_msg msgs[2] = {
		{
			.addr = st->client->addr,
			.flags = 0,
			.len = 2,
			.buf = (uint8_t *)&cmd->cmd,
		}, {
			.addr = st->client->addr,
			.flags = I2C_M_RD,
			.len = size,
			.buf = data,
		},
	};
	uint8_t crc;
	unsigned i;
	int ret;

	if (size > sizeof(data))
		return -EINVAL;

	if (cmd->response_word_nb > 0 &&
			(buf == NULL || buf_len < (cmd->response_word_nb * 2)))
		return -EINVAL;

	dev_dbg(&st->client->dev, "sending cmd %#x\n", be16_to_cpu(cmd->cmd));

	if (cmd->response_word_nb > 0 && cmd->wait_us == 0) {
		/* direct command-response without waiting */
		ret = sptb100_i2c_xfer(client->adapter, msgs, ARRAY_SIZE(msgs));
		if (ret)
			return ret;
	} else {
		/* transfer command write */
		ret = sptb100_i2c_xfer(client->adapter, &msgs[0], 1);
		if (ret)
			return ret;
		if (cmd->wait_us > 0)
			usleep_range(cmd->wait_us, cmd->wait_max_us);
		/* transfer response read if needed */
		if (cmd->response_word_nb > 0) {
			ret = sptb100_i2c_xfer(client->adapter, &msgs[1], 1);
			if (ret)
				return ret;
		} else {
			return 0;
		}
	}

	/* process read words with crc checking */
	for (i = 0; i < cmd->response_word_nb; ++i) {
		ptr = &data[i * SPTB100_RESPONSE_WORD_LENGTH];
		crc = crc8(sptb100_crc8_table, ptr, SPTB100_CRC8_WORD_LENGTH,
			   SPTB100_CRC8_INIT);
		if (crc != ptr[SPTB100_CRC8_WORD_LENGTH]) {
			dev_err(&client->dev, "crc error, recv=%#x calc=%#x\n",
				ptr[SPTB100_CRC8_WORD_LENGTH], crc);
			return -EIO;
		}
		*buf_ptr++ = ptr[0];
		*buf_ptr++ = ptr[1];
	}

	return 0;
}

static int sptb100_read_cal_otp(struct sptb100_state *st)
{
	__be16 val;
	int i;
	int ret;

	/* switch into OTP read mode */
	ret = i2c_master_send(st->client, sptb100_switch_mode_otp,
			      ARRAY_SIZE(sptb100_switch_mode_otp));
	if (ret < 0)
		return ret;
	if (ret != ARRAY_SIZE(sptb100_switch_mode_otp))
		return -EIO;

	/* read 4 calibration values */
	for (i = 0; i < 4; ++i) {
		ret = sptb100_send_cmd(st, &sptb100_cmd_read_otp,
				       &val, sizeof(val));
		if (ret)
			return ret;
		st->cal[i] = be16_to_cpu(val);
		dev_dbg(&st->client->dev, "cal #%d=%#x\n", i, st->cal[i]);
	}

	return 0;
}

static int sptb100_init_chip(struct sptb100_state *st)
{
	__be16 val;
	uint16_t id;
	int ret;

	/* read and check id */
	ret = sptb100_send_cmd(st, &sptb100_cmd_read_id, &val, sizeof(val));
	if (ret)
		return ret;
	id = be16_to_cpu(val);
	dev_info(&st->client->dev, "id reg=%#x\n", id);
	if (SPTB100_ID_REG_GET(id) != SPTB100_ID_REG) {
		dev_err(&st->client->dev, "invalid id\n");
		return -ENODEV;
	}

	/* read calibration data from OTP */
	ret = sptb100_read_cal_otp(st);
	if (ret)
		return ret;

	/* reset chip */
	ret = sptb100_send_cmd(st, &sptb100_cmd_soft_reset, NULL, 0);
	if (ret)
		return ret;

	return 0;
}

static irqreturn_t sptb100_read_measurement(int irq, void *p)
{
	struct iio_poll_func *pf = p;
	struct iio_dev *indio_dev = pf->indio_dev;
	struct sptb100_state *st = iio_priv(indio_dev);
	struct {
		__be16 measures[3];
		uint16_t padding;
		int64_t ts;
	} __packed data;
	int ret;

	ret = sptb100_send_cmd(st, &sptb100_cmd_measure[atomic_read(&st->mode)],
			       data.measures, sizeof(data.measures));
	if (ret) {
		dev_err(&st->client->dev, "measure command error %d\n", ret);
		goto error_out;
	}

	data.padding = 0;
	data.ts = ktime_to_ns(sptb100_get_time());
	ret = iio_push_to_buffers(indio_dev, (uint8_t *)&data);
	if (ret)
		dev_err(&st->client->dev, "iio push error %d\n", ret);

error_out:
	iio_trigger_notify_done(indio_dev->trig);
	return IRQ_HANDLED;
}

static enum hrtimer_restart sptb100_timer_handler(struct hrtimer *timer)
{
	struct sptb100_state *st = container_of(timer, struct sptb100_state,
						timer);
	ktime_t period;
	unsigned long flags;

	spin_lock_irqsave(&st->period_lock, flags);
	period = st->period;
	spin_unlock_irqrestore(&st->period_lock, flags);
	hrtimer_forward_now(timer, period);

	iio_trigger_poll(st->trig);

	return HRTIMER_RESTART;
}

static int sptb100_trig_set_state(struct iio_trigger *trig, bool state)
{
	struct iio_dev *indio_dev = iio_trigger_get_drvdata(trig);
	struct sptb100_state *st = iio_priv(indio_dev);
	ktime_t period;
	unsigned long flags;

	if (state) {
		spin_lock_irqsave(&st->period_lock, flags);
		period = st->period;
		spin_unlock_irqrestore(&st->period_lock, flags);
		hrtimer_start(&st->timer, period, HRTIMER_MODE_REL);
	} else {
		hrtimer_cancel(&st->timer);
	}

	return 0;
}

static const struct iio_trigger_ops sptb100_trigger_ops = {
	.owner = THIS_MODULE,
	.set_trigger_state = sptb100_trig_set_state,
};

static int sptb100_read_raw(struct iio_dev *indio_dev,
			    struct iio_chan_spec const *chan,
			    int *val, int *val2, long mask)
{
	struct sptb100_state *st = iio_priv(indio_dev);
	__be16 measures[3];
	int ret;

	switch (mask) {
	case IIO_CHAN_INFO_RAW:
		mutex_lock(&indio_dev->mlock);
		if (iio_buffer_enabled(indio_dev)) {
			ret = -EBUSY;
			goto out_info_raw;
		}
		ret = sptb100_send_cmd(st, &sptb100_cmd_measure[atomic_read(&st->mode)],
				       measures, sizeof(measures));
		if (ret)
			goto out_info_raw;
		switch (chan->type) {
		case IIO_PRESSURE:
			*val = (be16_to_cpu(measures[0]) << 8) |
					(be16_to_cpu(measures[1]) >> 8);
			ret = IIO_VAL_INT;
			break;
		case IIO_TEMP:
			*val = be16_to_cpu(measures[2]);
			ret = IIO_VAL_INT;
			break;
		default:
			ret = -EINVAL;
			break;
		};
out_info_raw:
		mutex_unlock(&indio_dev->mlock);
		break;
	case IIO_CHAN_INFO_SCALE:
		switch (chan->type) {
		case IIO_PRESSURE:
			*val = 1;
			ret = IIO_VAL_INT;
			break;
		case IIO_TEMP:
			*val = 1;
			ret = IIO_VAL_INT;
			break;
		default:
			ret = -EINVAL;
			break;
		}
		break;
	case IIO_CHAN_INFO_OFFSET:
		switch (chan->type) {
		case IIO_PRESSURE:
			*val = 0;
			ret = IIO_VAL_INT;
			break;
		case IIO_TEMP:
			*val = 0;
			ret = IIO_VAL_INT;
			break;
		default:
			ret = -EINVAL;
			break;
		}
		break;
	default:
		ret = -EINVAL;
		break;
	}

	return ret;
}

static int sptb100_validate_trigger(struct iio_dev *indio_dev,
				    struct iio_trigger *trig)
{
	struct sptb100_state *st = iio_priv(indio_dev);

	if (st->trig != trig)
		return -EINVAL;

	return 0;
}

static ssize_t sptb100_attr_show(struct device *dev,
				 struct device_attribute *attr, char *buf)
{
	struct sptb100_state *st = iio_priv(dev_to_iio_dev(dev));
	struct iio_dev_attr *this_attr = to_iio_dev_attr(attr);

	switch (this_attr->address) {
	case SPTB100_ATTR_SAMP_AVAIL_FREQ:
		return scnprintf(buf, PAGE_SIZE, "%u-%u\n", sptb100_min_freq,
				 sptb100_max_freq[atomic_read(&st->mode)]);
	case SPTB100_ATTR_MODE:
		return scnprintf(buf, PAGE_SIZE, "%s\n",
				 sptb100_mode_strings[atomic_read(&st->mode)]);
	case SPTB100_ATTR_CALIBDATA:
		return scnprintf(buf, PAGE_SIZE, "%d,%d,%d,%d\n",
				 st->cal[0], st->cal[1],
				 st->cal[2], st->cal[3]);
	default:
		return -EINVAL;
	}
}

static ssize_t sptb100_attr_store(struct device *dev,
				  struct device_attribute *attr,
				  const char *buf, size_t count)
{
	struct iio_dev *indio_dev = dev_to_iio_dev(dev);
	struct sptb100_state *st = iio_priv(indio_dev);
	struct iio_dev_attr *this_attr = to_iio_dev_attr(attr);
	unsigned val;
	int64_t min_period;
	int ret;
	unsigned long flags;

	switch (this_attr->address) {
	case SPTB100_ATTR_MODE:
		for (val = 0; val < SPTB100_MODE_NB; ++val) {
			if (sysfs_streq(buf, sptb100_mode_strings[val]))
				break;
		}
		if (val >= SPTB100_MODE_NB)
			return -EINVAL;
		min_period = div_u64(NSEC_PER_SEC, sptb100_max_freq[val]);
		mutex_lock(&indio_dev->mlock);
		if (!iio_buffer_enabled(indio_dev)) {
			/* first ensure period is aligned with new mode */
			spin_lock_irqsave(&st->period_lock, flags);
			if (ktime_to_ns(st->period) < min_period)
				st->period = ns_to_ktime(min_period);
			spin_unlock_irqrestore(&st->period_lock, flags);
			/* switch mode */
			atomic_set(&st->mode, val);
			ret = 0;
		} else {
			ret = -EBUSY;
		}
		mutex_unlock(&indio_dev->mlock);
		if (ret)
			return ret;
		break;
	default:
		return -EINVAL;
	}

	return count;
}

static ssize_t sptb100_period_show(struct device *dev,
				   struct device_attribute *attr, char *buf)
{
	struct sptb100_state *st = iio_priv(dev_to_iio_dev(dev));
	ktime_t period;
	uint32_t period_us;
	unsigned long flags;

	spin_lock_irqsave(&st->period_lock, flags);
	period = st->period;
	spin_unlock_irqrestore(&st->period_lock, flags);
	period_us = div_u64(ktime_to_ns(period), 1000UL);

	return scnprintf(buf, PAGE_SIZE, "%lu\n", USEC_PER_SEC / period_us);
}

static ssize_t sptb100_period_store(struct device *dev,
				    struct device_attribute *attr,
				    const char *buf, size_t count)
{
	struct sptb100_state *st = iio_priv(dev_to_iio_dev(dev));
	int32_t sampling_frequency;
	ktime_t period;
	unsigned long flags;

	if (kstrtoint(buf, 10, &sampling_frequency))
		return -EINVAL;
	if (sampling_frequency < sptb100_min_freq ||
			sampling_frequency > sptb100_max_freq[atomic_read(&st->mode)])
		return -EINVAL;

	period = ns_to_ktime(div_u64(NSEC_PER_SEC, sampling_frequency));
	spin_lock_irqsave(&st->period_lock, flags);
	st->period = period;
	spin_unlock_irqrestore(&st->period_lock, flags);

	if (hrtimer_active(&st->timer)) {
		hrtimer_cancel(&st->timer);
		hrtimer_start(&st->timer, period, HRTIMER_MODE_REL);
	}

	return count;
}

static IIO_DEV_ATTR_SAMP_FREQ(S_IRUGO | S_IWUSR, sptb100_period_show,
			      sptb100_period_store);
static IIO_DEVICE_ATTR(sampling_frequency_available, S_IRUGO, sptb100_attr_show,
		       NULL, SPTB100_ATTR_SAMP_AVAIL_FREQ);
static IIO_DEVICE_ATTR(mode, S_IRUGO | S_IWUSR, sptb100_attr_show,
		       sptb100_attr_store, SPTB100_ATTR_MODE);
static IIO_DEVICE_ATTR(calibdata, S_IRUGO, sptb100_attr_show, NULL,
		       SPTB100_ATTR_CALIBDATA);

static struct attribute *sptb100_attributes[] = {
	&iio_dev_attr_sampling_frequency.dev_attr.attr,
	&iio_dev_attr_sampling_frequency_available.dev_attr.attr,
	&iio_dev_attr_mode.dev_attr.attr,
	&iio_dev_attr_calibdata.dev_attr.attr,
	NULL,
};

static const struct attribute_group sptb100_attribute_group = {
	.attrs = sptb100_attributes,
};

static const struct iio_info sptb100_info = {
	.driver_module = THIS_MODULE,
	.read_raw = sptb100_read_raw,
	.attrs = &sptb100_attribute_group,
	.validate_trigger = sptb100_validate_trigger,
};

static const struct iio_chan_spec sptb100_channels[] = {
	{
		.type = IIO_PRESSURE,
		.info_mask_separate = BIT(IIO_CHAN_INFO_RAW),
		.info_mask_shared_by_type = BIT(IIO_CHAN_INFO_OFFSET) |
				BIT(IIO_CHAN_INFO_SCALE),
		.scan_index = SPTB100_CHANNEL_PRESSURE,
		.scan_type = {
			.sign = 'u',
			.realbits = 24,
			.storagebits = 32,
			.shift = 8,
			.endianness = IIO_BE,
		},
	}, {
		.type = IIO_TEMP,
		.info_mask_separate = BIT(IIO_CHAN_INFO_RAW),
		.info_mask_shared_by_type = BIT(IIO_CHAN_INFO_OFFSET) |
				BIT(IIO_CHAN_INFO_SCALE),
		.scan_index = SPTB100_CHANNEL_TEMPERATURE,
		.scan_type = {
			.sign = 'u',
			.realbits = 16,
			.storagebits = 32,
			.shift = 16,
			.endianness = IIO_BE,
		},
	},
	IIO_CHAN_SOFT_TIMESTAMP(SPTB100_CHANNEL_TIMESTAMP),
};

static int sptb100_probe(struct i2c_client *client,
			 const struct i2c_device_id *id)
{
	struct iio_dev *indio_dev;
	struct sptb100_state *st;
	int ret;

	if (!i2c_check_functionality(client->adapter, I2C_FUNC_I2C)) {
		dev_err(&client->dev, "plain i2c transactions not supported\n");
		return -ENODEV;
	}
	/* has to be done before the first I2C communication */
	crc8_populate_msb(sptb100_crc8_table, SPTB100_CRC8_POLYNOMIAL);

#ifdef SPTB100_STANDALONE_ICM20789
	/* sptb100 standalone use inside icm20789 hack */
	ret = sptb100_hack_icm20789(client);
	if (ret) {
		dev_err(&client->dev, "icm20789 hack error %d\n", ret);
		return ret;
	}
#endif

	indio_dev = iio_device_alloc(sizeof(*st));
	if (indio_dev == NULL) {
		dev_err(&client->dev, "memory allocation failed\n");
		return -ENOMEM;
	}
	i2c_set_clientdata(client, indio_dev);
	indio_dev->dev.parent = &client->dev;
	indio_dev->name = id->name;
	indio_dev->channels = sptb100_channels;
	indio_dev->num_channels = ARRAY_SIZE(sptb100_channels);
	indio_dev->info = &sptb100_info;

	st = iio_priv(indio_dev);
	st->client = client;
	st->chip = id->driver_data;
	hrtimer_init(&st->timer, CLOCK_BOOTTIME, HRTIMER_MODE_REL);
	st->timer.function = sptb100_timer_handler;
	spin_lock_init(&st->period_lock);
	atomic_set(&st->mode, SPTB100_MODE_1);
	st->period = ns_to_ktime(NSEC_PER_SEC / 5UL);

	ret = sptb100_init_chip(st);
	if (ret) {
		dev_err(&client->dev, "init chip error %d\n", ret);
		goto error_free_device;
	}

	ret = iio_triggered_buffer_setup(indio_dev, NULL,
					 sptb100_read_measurement, NULL);
	if (ret) {
		dev_err(&client->dev, "iio triggered buffer error %d\n", ret);
		goto error_free_device;
	}

	st->trig = iio_trigger_alloc("%s-dev%d", indio_dev->name,
				     indio_dev->id);
	if (st->trig == NULL) {
		ret = -ENOMEM;
		dev_err(&client->dev, "iio trigger alloc error\n");
		goto error_free_buffer;
	}
	st->trig->dev.parent = &client->dev;
	st->trig->ops = &sptb100_trigger_ops;
	iio_trigger_set_drvdata(st->trig, indio_dev);

	ret = iio_trigger_register(st->trig);
	if (ret) {
		dev_err(&client->dev, "iio trigger register error %d\n", ret);
		goto error_free_trigger;
	}
	iio_trigger_get(st->trig);
	indio_dev->trig = st->trig;

	ret = iio_device_register(indio_dev);
	if (ret) {
		dev_err(&client->dev, "iio device register error %d\n", ret);
		goto error_unregister_trigger;
	}

	return 0;

error_unregister_trigger:
	iio_trigger_unregister(st->trig);
error_free_trigger:
	iio_trigger_free(st->trig);
error_free_buffer:
	iio_triggered_buffer_cleanup(indio_dev);
error_free_device:
	iio_device_free(indio_dev);
	return ret;
}

static int sptb100_remove(struct i2c_client *client)
{
	struct iio_dev *indio_dev = i2c_get_clientdata(client);
	struct sptb100_state *st = iio_priv(indio_dev);

	iio_device_unregister(indio_dev);
	iio_trigger_unregister(st->trig);
	iio_trigger_free(st->trig);
	iio_triggered_buffer_cleanup(indio_dev);
	iio_device_free(indio_dev);

	return 0;
}

#ifdef CONFIG_PM_SLEEP
static int sptb100_suspend(struct device *dev)
{
	struct iio_dev *indio_dev = i2c_get_clientdata(to_i2c_client(dev));
	struct sptb100_state *st = iio_priv(indio_dev);

	mutex_lock(&indio_dev->mlock);
	if (iio_buffer_enabled(indio_dev))
		hrtimer_cancel(&st->timer);
	mutex_unlock(&indio_dev->mlock);

	return 0;
}

static int sptb100_resume(struct device *dev)
{
	struct iio_dev *indio_dev = i2c_get_clientdata(to_i2c_client(dev));
	struct sptb100_state *st = iio_priv(indio_dev);

	mutex_lock(&indio_dev->mlock);
	if (iio_buffer_enabled(indio_dev))
		hrtimer_start(&st->timer, ns_to_ktime(0), HRTIMER_MODE_REL);
	mutex_unlock(&indio_dev->mlock);

	return 0;
}
#endif

static UNIVERSAL_DEV_PM_OPS(sptb100_pm, sptb100_suspend, sptb100_resume, NULL);

static const struct of_device_id sptb100_of_match[] = {
	{
		.compatible = "sensirion,sptb100",
		.data = (void *)SPTB100,
	}, {
		.compatible = "invensense,icp10100",
		.data = (void *)SPTB100,
	},
	{ }
};
MODULE_DEVICE_TABLE(of, sptb100_of_match);

static const struct i2c_device_id sptb100_id[] = {
	{ "sptb100", SPTB100 },
	{ "icp10100", SPTB100 },
	{ }
};
MODULE_DEVICE_TABLE(i2c, sptb100_id);

static struct i2c_driver sptb100_driver = {
	.driver = {
		.owner = THIS_MODULE,
		.name = "sptb100",
		.pm = &sptb100_pm,
		.of_match_table = of_match_ptr(sptb100_of_match),
	},
	.probe = sptb100_probe,
	.remove = sptb100_remove,
	.id_table = sptb100_id,
};
module_i2c_driver(sptb100_driver);

MODULE_AUTHOR("Invensense Corporation");
MODULE_DESCRIPTION("Sensirion SPTB100 driver");
MODULE_LICENSE("GPL");
