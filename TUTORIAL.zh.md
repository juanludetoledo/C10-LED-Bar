# 自己动手：零跑 C10 前 LED 灯条安装教程

[Español](TUTORIAL.md) · [English](TUTORIAL.en.md) · [Português](TUTORIAL.pt.md) · **中文**

<p align="center"><img src="docs/tutorial/bar-on.jpg" width="720" alt="测试与使用"/></p>

> [!NOTE]
> **免费项目，为分享和帮助零跑车友社区而做。** 我不卖任何东西：零件请自行购买。安装程序密钥对 **[C10 Telegram 群](https://t.me/GRUPO_LEAPMOTOR_C10_SPAIN)** 免费：请向 **[@juanludetoledo](https://t.me/juanludetoledo)** 索取。

> [!WARNING]
> 本改装涉及前部灯光：请先确认车辆的**保修**条款。操作时请**关闭车辆**，如有可能请断开 12 V 电瓶负极。

🎬 **安装视频：** 即将发布于 [YouTube @juanludetoledo](https://www.youtube.com/@juanludetoledo)。

📄 PDF 安装手册: [PDF](docs/hardware/C10_LED_BAR_Assembly_manual_ZH.pdf)

---

## 1. 适用于我的 C10 吗？

| 车型 | 怎么做 |
|---|---|
| **MY24、MY25、MY26**（2024-2026） | **本教程适合你。** 原车为窄灯条：更换为新灯条并自制线束。 |
| **MY27**（2027） | **原厂灯条已可点亮。** 只有想用我的 App 控制时，才需拔下原车线束，接上本控制器的线束。 |

## 2. 零件

如何区分两种灯条：

| 1 · MY24-MY26 | 2 · MY27 |
|---|---|
| <img src="docs/tutorial/bar-stock.jpg" width="420" alt="原车窄灯条"/> | <img src="docs/tutorial/bar-new.jpg" width="420" alt="新的宽灯条"/> |
| MY24 至 MY26 原车灯条：**窄**，4 个支架，需拆下。 | 需要购买的灯条：**宽**，中国原厂件，MY27 已标配。 |

<p align="center"><img src="docs/tutorial/parts.jpg" width="720" alt="零件"/></p>

| 零件 | 说明 |
|---|---|
| **原厂 LED 灯条** | 型号 `LP-APLF060-AA`。[Alibaba](https://www.alibaba.com/x/1lBZ7u1?ck=pdp)，或咨询零跑经销商配件部 |
| **6 针插头** | 请卖家**随灯条一起寄来**。也可在 [Amazon](https://amzn.eu/d/0do1MkeU) 搜索 **PB625-06027** |
| **ESP32-S3-DevKitC-1 N16R8** | 主控：Wi-Fi 和蓝牙，16 MB，两个 USB-C 口。P4、H2、C6 不可用 |
| **SN65HVD230** | CAN 模块，与灯条通信。**3.3 V** |
| **MPU6050** | 运动传感器。**3.3 V** |
| **12 V → 5 V USB-C 转换器** | 为 ESP32 供电 |
| **取电器 + 10 A 保险丝** | 与车上保险丝尺寸相同 |
| **防水盒** | 带防水接头和少许海绵 |
| **其他** | 9 根母对母杜邦线、电线、波纹管、热缩管、布胶带和扎带 |

## 3. 灯条插头

<p align="center"><img src="docs/tutorial/connector.png" width="420" alt="灯条插头"/></p>

从正面看插头，**卡扣朝上**。使用 4 针：

| 针脚 | 信号 | 接到 |
|---|---|---|
| **1** | +12 V | 保险丝 FF41 |
| **2** | GND | 搭铁，车身螺母 |
| **4** | CAN-L | SN65HVD230 的 `CANL` |
| **5** | CAN-H | SN65HVD230 的 `CANH` |
| 3 和 6 | — | 不使用：线头做好绝缘 |

> [!IMPORTANT]
> **4 针 → CAN-L，5 针 → CAN-H。** 接反时灯条无响应。
>
> **不要看颜色，请按针脚编号接线。** 图中颜色只是我所用的线色。 不同卖家线色不同：例如 Amazon 的插头为 3 红 3 黑。该插头标注为起亚 Sportage 大灯插头；下单前请与你的插头对比图片。

## 4. 桌面接线

**CAN 模块 → ESP32-S3**（TX 接 TX，RX 接 RX，不要交叉）

<p align="center"><img src="docs/tutorial/wiring-can.png" width="420" alt="CAN"/></p>

**MPU6050 传感器 → ESP32-S3**（INT、XCL、XDA 悬空）

<p align="center"><img src="docs/tutorial/wiring-mpu6050.png" width="420" alt="MPU6050"/></p>

> [!WARNING]
> 两个模块都使用 **3.3 V**，切勿接 5 V 或 12 V。

**小技巧：** 在针脚处涂一点固定胶，防止震动导致线脱落。

## 5. 刷写固件

<p align="center"><img src="docs/tutorial/flashing.jpg" width="720" alt="刷写固件"/></p>

1. 用**数据线**通过标有 **COM** 的 USB-C 口将 ESP32-S3 连接到 Windows 电脑。
2. 从 **[Releases](https://github.com/juanludetoledo/C10-LED-Bar/releases)** 下载安装程序并打开。
3. 安装程序会自动找到开发板。输入密钥：每个密钥只能用于**一块板**。
4. 等待擦除和写入。在提示刷写成功之前**不要拔下 USB**。
5. 从电脑上拔下，继续接线。

## 6. 线束与防水盒

<p align="center"><img src="docs/tutorial/finished-box.jpg" width="720" alt="线束与防水盒"/></p>

1. 延长控制器与灯条之间的线：**2.5 至 3 米**。剪线前请先在车上测量。
2. **红接红**（灯条 1 针和转换器 +），**黑接黑**（2 针和转换器 −）。
3. 在**靠近控制器**处引出接保险丝的红线和接车身的黑线。
4. 盒底垫海绵，开一个孔装防水接头走线，另一个孔装天线。
5. 用波纹管和布胶带保护所有线束。

## 7. 装车

<p align="center"><img src="docs/tutorial/ff41.jpg" width="560" alt="FF41"/></p>

1. **关闭车辆。**
2. 拧下上方 4 颗螺丝，取下原灯条，装上新灯条。
3. 找到保险丝 **FF41**，用万用表确认开门时有 12 V。
4. 取下原车 FF41（**5 A**），插在取电器**下方**；新的 **10 A 保险丝插在上方**。将取电器插入 FF41 位置。
5. 红线接取电器，黑线接车身螺母。
6. 用扎带将线束沿车头走线，把灯条接到**你做的**线束。
7. 将盒子固定在保险丝盒旁，远离高温或活动部件。

> [!WARNING]
> 红线**不要直接接电瓶**：应接在 FF41 保险丝处。没有电？将取电器旋转 180°。

<p align="center"><img src="docs/tutorial/in-the-car.jpg" width="460" alt="装车"/></p>

## 8. 测试与使用

- **开车门时点亮**（不是按遥控钥匙时），锁车后熄灭。
- **露营模式？** 在 App 中关闭灯条并开启“记住关闭状态”。无需开关。
- **Android：** 安装 App（[手册](MANUAL.zh.md)），支持 **Android Auto** 和桌面小部件。
- **iPhone 或其他浏览器：** 连接 Wi-Fi **`JUANLU_C10LED_WiFi`**，密码 **`juanludetoledo`**，打开 **`http://192.168.4.1`**。
- 我在测试台上实测：常亮时 12 V 约 **1.2 A**。

## 9. 故障排查

| 现象 | 检查 |
|---|---|
| ESP32 不亮 | 10 A 保险丝、取电器（旋转 180°）和 USB-C |
| 灯条无反应 | 4、5 针接反，或 TX 与 RX 交叉 |
| 电脑找不到开发板 | USB 线只能充电，或插错口：请用 **COM** 口 |
| 检测不到传感器 | 缺少 **AD0 到 GND** 的线，或 SCL 与 SDA 接反 |

## 10. 支持项目

如果对你有帮助，欢迎在 **[Ko-fi](https://ko-fi.com/juanludetoledo)** 或 **[PayPal](https://paypal.me/Juanludetoledo)** 请我喝杯咖啡。你的支持能让我继续研究和制作这样的项目。分享给其他 C10 车主也是一种帮助。谢谢！
