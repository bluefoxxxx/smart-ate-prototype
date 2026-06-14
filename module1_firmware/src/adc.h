/**
 * adc.h - ADC驱动头文件
 * STM8S103F3P6: ADC1, 通道AIN4 (PD3), 10-bit分辨率
 */

#ifndef __ADC_H
#define __ADC_H

#include "stm8s.h"

/* ADC参考电压 (VDD = 3.3V) */
#define VREF                    3.3f
#define ADC_MAX_VALUE           1023.0f

void ADC_Init(void);
uint16_t ADC_ReadRaw(void);
float ADC_ReadVoltage(void);

#endif /* __ADC_H */