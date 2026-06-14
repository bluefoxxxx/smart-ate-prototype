# Module 1 - STM8S103F3P6 固件

## 开发环境
- **IDE:** IAR Embedded Workbench for STM8
- **库:** STM8 SPL (Standard Peripheral Library)
- **MCU:** STM8S103F3P6
- **烧录:** ST-LINK/V2

## IAR 项目配置步骤

1. 新建 IAR EWSTM8 项目，选择芯片 STM8S103F3P6
2. 将 SPL 库路径加入项目 `Options → C/C++ Compiler → Preprocessor → Additional include directories`
3. 将 `src/` 下所有 .c 文件加入项目源文件列表
4. 在 `stm8s_conf.h` 中启用以下模块宏:
   ```c
   #define _STM8S_CLK    (1)
   #define _STM8S_GPIO   (1)
   #define _STM8S_UART1  (1)
   #define _STM8S_ADC1   (1)
   ```
5. 编译选项设置:
   - Data Model: Small
   - Code Model: Small
   - 优化: Low (调试期) / High (发布期)

## 引脚连接

| STM8引脚 | 功能 | 连接目标 |
|----------|------|---------|
| PD3 (AIN4) | ADC输入 | 10K电位器中间引脚 |
| PD4 | GPIO输出 | 5V继电器控制端 |
| PD5 (UART1_TX) | 串口发送 | CH340G RX |
| PD6 (UART1_RX) | 串口接收 | CH340G TX |
| VDD | 3.3V电源 | 供电 |
| VSS | GND | 公共地 |

## 通信协议

### 上位机 → STM8 (指令)
| 字节 | 含义 |
|------|------|
| 0x01 | 启动测试 (继电器闭合, 开始采样) |
| 0x00 | 停止测试 (继电器断开, 停止采样) |

### STM8 → 上位机 (数据)
```
{"V": 3.25}\n
```
每条约100ms发送一次 (10Hz采样率)

## 源文件清单

| 文件 | 说明 |
|------|------|
| main.c | 系统初始化 + 主循环状态机 |
| gpio.c / gpio.h | 继电器控制 (PD4) |
| adc.c / adc.h | ADC采样 (PD3/AIN4) |
| uart.c / uart.h | UART1通信 + 指令解析 |
| stm8s_it.c / stm8s_it.h | 中断向量表 |