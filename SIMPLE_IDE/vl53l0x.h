
#ifndef VL53L0X_h
#define VL53L0X_h

#include <stdint.h>
#include "simpletools.h"

uint8_t last_status; // status of last I2C transmission

int vl53_init(i2c* i2cbus);
uint16_t vl53_readRangeSingleMillimeters(i2c* i2cbus);

#endif



