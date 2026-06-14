/**
 * gpio.h - GPIO驱动头文件
 * STM8S103F3P6 / IAR for STM8 + SPL
 */

#ifndef __GPIO_H
#define __GPIO_H

#include "stm8s.h"

/* 继电器控制引脚: PD4, 推挽输出 */
#define RELAY_PORT              GPIOD
#define RELAY_PIN               GPIO_PIN_4

void GPIO_Init(void);
void Relay_On(void);
void Relay_Off(void);

#endif /* __GPIO_H */