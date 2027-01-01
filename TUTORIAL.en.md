# Build it yourself: Leapmotor C10 LED bar, step by step

[Español](TUTORIAL.md) · **English** · [Português](TUTORIAL.pt.md) · [中文](TUTORIAL.zh.md)

<p align="center"><img src="docs/tutorial/bar-on.jpg" width="720" alt="Test and use"/></p>

> [!NOTE]
> **A free project, made to share and help the Leapmotor community.** I sell nothing: buy the parts wherever you like. The installer key is free for the **[C10 Telegram group](https://t.me/GRUPO_LEAPMOTOR_C10_SPAIN)**: ask **[@juanludetoledo](https://t.me/juanludetoledo)** for it.

> [!WARNING]
> This changes the front lighting: check your car's **warranty** first. Work with the **car off** and, if you can, with the 12 V battery negative disconnected.

🎬 **Assembly videos:** coming soon on [YouTube @juanludetoledo](https://www.youtube.com/@juanludetoledo).

📄 PDF assembly manual: [PDF](docs/hardware/C10_LED_BAR_Assembly_manual_EN.pdf)

---

## 1. Does it fit my C10?

| Model | What to do |
|---|---|
| **MY24, MY25 and MY26** (2024-2026) | **This tutorial is for you.** They come with the narrow bar: swap it for the new one and make the cable. |
| **MY27** (2027) | **The bar already lights up from the factory.** Only if you want to control it with my app, unplug its cable and plug in the one from this controller. |

## 2. Parts

How to tell the two bars apart:

| 1 · MY24-MY26 | 2 · MY27 |
|---|---|
| <img src="docs/tutorial/bar-stock.jpg" width="420" alt="Narrow factory bar"/> | <img src="docs/tutorial/bar-new.jpg" width="420" alt="New wide bar"/> |
| Factory bar on MY24 to MY26: **narrow**, 4 brackets. Remove it. | The one to buy: **wide** bar, original from China. It is the one the MY27 already comes with. |

<p align="center"><img src="docs/tutorial/parts.jpg" width="720" alt="Parts"/></p>

| Part | Details |
|---|---|
| **Official LED bar** | Ref. `LP-APLF060-AA`. [Alibaba](https://www.alibaba.com/x/1lBZ7u1?ck=pdp), or ask the parts desk at a Leapmotor dealer |
| **6-pin connector** | Ask for it **together with the bar**. Also on [Amazon](https://amzn.eu/d/0do1MkeU): search **PB625-06027** |
| **ESP32-S3-DevKitC-1 N16R8** | The brain: Wi-Fi and Bluetooth, 16 MB, two USB-C ports. A P4, H2 or C6 will not work |
| **SN65HVD230** | CAN board: talks to the bar. **3.3 V** |
| **MPU6050** | Motion sensor. **3.3 V** |
| **12 V → 5 V USB-C converter** | Powers the ESP32 |
| **Fuse tap + 10 A fuse** | Same size as the car's fuses |
| **Sealed box** | With cable glands and a bit of foam |
| **Other** | 9 female-female DuPont wires, cable, conduit, heat-shrink, cloth tape and zip ties |

## 3. Bar connector

<p align="center"><img src="docs/tutorial/connector.png" width="420" alt="Bar connector"/></p>

Look at the connector from the front, **with the tab at the top**. 4 pins are used:

| Pin | Signal | Goes to |
|---|---|---|
| **1** | +12 V | Fuse FF41 |
| **2** | GND | Ground, on a chassis nut |
| **4** | CAN-L | `CANL` on the SN65HVD230 board |
| **5** | CAN-H | `CANH` on the SN65HVD230 board |
| 3 and 6 | — | Not used: insulate the ends |

> [!IMPORTANT]
> **Pin 4 → CAN-L. Pin 5 → CAN-H.** If you swap them, the bar will not respond.
>
> **Do not trust the colours, follow the pin number.** The ones in the drawing are just the ones I used. They change with the seller: the Amazon connector, for example, comes with 3 red and 3 black wires. It is listed as a Kia Sportage headlight connector; compare the photo with your connector before ordering.

## 4. Bench wiring

**CAN board → ESP32-S3** (TX to TX and RX to RX: do not cross them)

<p align="center"><img src="docs/tutorial/wiring-can.png" width="420" alt="CAN"/></p>

**MPU6050 sensor → ESP32-S3** (INT, XCL and XDA stay free)

<p align="center"><img src="docs/tutorial/wiring-mpu6050.png" width="420" alt="MPU6050"/></p>

> [!WARNING]
> Both boards run on **3.3 V**. Never 5 V or 12 V.

**Tip:** add a little fixative to the pins so vibration does not pull the wires out.

## 5. Flash the firmware

<p align="center"><img src="docs/tutorial/flashing.jpg" width="720" alt="Flash the firmware"/></p>

1. Connect the ESP32-S3 to a Windows computer through the USB-C marked **COM**, with a **data** cable.
2. Download the installer from **[Releases](https://github.com/juanludetoledo/C10-LED-Bar/releases)** and open it.
3. The installer finds the board by itself. Type your key: each key works for **one board only**.
4. Wait while it erases and writes. **Do not unplug the USB** until it says the flashing was successful.
5. Unplug it from the computer and carry on with the wiring.

## 6. Cable and sealed box

<p align="center"><img src="docs/tutorial/finished-box.jpg" width="720" alt="Cable and sealed box"/></p>

1. Extend the wires between the controller and the bar: **2.5 to 3 metres**. Measure your car before cutting.
2. Join **red to red** (bar pin 1 and converter +) and **black to black** (pin 2 and converter −).
3. Bring out the red wire for the fuse and the black one for the chassis **close to the controller**.
4. Foam at the bottom of the box, one hole with a gland for the cables and another for the antenna.
5. Protect everything with conduit and cloth tape.

## 7. Fitting it in the car

<p align="center"><img src="docs/tutorial/ff41.jpg" width="560" alt="FF41"/></p>

1. **Switch the car off.**
2. Remove the 4 upper screws, take out the original bar and fit the new one.
3. Find fuse **FF41** and check with a multimeter that it gives 12 V when the door opens.
4. Take out the original FF41, which is a **5 A** fuse, and put it at the **bottom** of the fuse tap; the new **10 A fuse goes on top**. Plug it into the FF41 slot.
5. Red to the fuse tap and black to a chassis nut.
6. Run the cable through the front with zip ties and plug the bar into **your** cable.
7. Fix the box next to the fuses, away from hot or moving parts.

> [!WARNING]
> The red wire **does not go straight to the battery**: it connects at fuse FF41. No power? Turn the fuse tap 180°.

<p align="center"><img src="docs/tutorial/in-the-car.jpg" width="460" alt="Fitting it in the car"/></p>

## 8. Test and use

- **It lights up when you open the door**, not with the key fob, and turns off when you lock the car.
- **Camping mode?** Turn it off in the app and enable **Remember off state**. No switch needed.
- **Android:** install the app ([manual](MANUAL.en.md)). **Android Auto** and widget included.
- **iPhone or any browser:** join the **`JUANLU_C10LED_WiFi`** network, password **`juanludetoledo`**, and open **`http://192.168.4.1`**.
- Consumption measured on my bench: about **1.2 A** at 12 V with steady light.

## 9. If something does not work

| Symptom | What to check |
|---|---|
| The ESP32 does not turn on | 10 A fuse, fuse tap (turn it 180°) and USB-C |
| The bar does not respond | Pins 4 and 5 swapped, or TX and RX crossed |
| The computer does not see the board | Charge-only USB cable, or wrong port: use **COM** |
| Sensor not detected | The **AD0 to GND** wire is missing, or SCL and SDA are swapped |

## 10. Support the project

If this helped and you feel like it, you can buy me a coffee on **[Ko-fi](https://ko-fi.com/juanludetoledo)** or **[PayPal](https://paypal.me/Juanludetoledo)**. Your support helps me keep researching and building projects like this one. And sharing it with another C10 owner already helps. Thank you!
