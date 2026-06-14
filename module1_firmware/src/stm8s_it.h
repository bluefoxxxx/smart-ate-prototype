/**
 * stm8s_it.h - 中断服务函数头文件
 */

#ifndef __STM8S_IT_H
#define __STM8S_IT_H

#include "stm8s.h"

/* 声明中断处理函数 (供 interrupt_vector.c 使用) */
INTERRUPT_HANDLER(UART1_RX_IRQHandler, 19);

#endif /* __STM8S_IT_H */