# Móntala tú mismo: barra LED del Leapmotor C10, paso a paso

**Español** · [English](TUTORIAL.en.md) · [Português](TUTORIAL.pt.md) · [中文](TUTORIAL.zh.md)

<p align="center"><img src="docs/tutorial/bar-on.jpg" width="720" alt="Prueba y uso"/></p>

> [!NOTE]
> **Proyecto gratuito, hecho para compartir y ayudar a la comunidad Leapmotor.** No vendo nada: cada uno compra sus piezas donde quiera. La clave del instalador es gratis para el **[grupo de Telegram del C10](https://t.me/GRUPO_LEAPMOTOR_C10_SPAIN)**: pídesela a **[@juanludetoledo](https://t.me/juanludetoledo)**.

> [!WARNING]
> Es un cambio en el alumbrado delantero: consulta antes la **garantía** de tu coche. Trabaja con el **coche apagado** y, si puedes, con el negativo de la batería de 12 V desconectado.

🎬 **Vídeos del montaje:** próximamente en [YouTube @juanludetoledo](https://www.youtube.com/@juanludetoledo).

📄 Manual de montaje en PDF: [PDF](docs/hardware/C10_LED_BAR_Manual_montaje_ES.pdf)

---

## 1. ¿Sirve para mi C10?

| Modelo | ¿Qué hago? |
|---|---|
| **MY24, MY25 y MY26** (2024-2026) | **Este tutorial es para ti.** De origen trae la barra estrecha: se cambia por la nueva y se fabrica el cable. |
| **MY27** (2027) | **Ya trae la barra encendida de origen.** Solo si quieres manejarla con mi app, se desconecta su cable y se conecta el de esta centralita. |

## 2. Piezas

Así distingues las dos barras:

| 1 · MY24-MY26 | 2 · MY27 |
|---|---|
| <img src="docs/tutorial/bar-stock.jpg" width="420" alt="Barra estrecha de origen"/> | <img src="docs/tutorial/bar-new.jpg" width="420" alt="Barra ancha nueva"/> |
| De origen en MY24 a MY26: barra **estrecha**, 4 soportes. Se quita. | La que hay que comprar: barra **ancha**, original de China. Es la que ya trae el MY27. |

<p align="center"><img src="docs/tutorial/parts.jpg" width="720" alt="Piezas"/></p>

| Pieza | Detalle |
|---|---|
| **Barra LED oficial** | Ref. `LP-APLF060-AA`. [Alibaba](https://www.alibaba.com/x/1lBZ7u1?ck=pdp), o pregunta en recambios de un concesionario Leapmotor |
| **Conector de 6 pines** | Pídelo **junto con la barra**. También en [Amazon](https://amzn.eu/d/0do1MkeU): busca **PB625-06027** |
| **ESP32-S3-DevKitC-1 N16R8** | El cerebro: Wi-Fi y Bluetooth, 16 MB, dos puertos USB-C. Un P4, H2 o C6 no sirve |
| **SN65HVD230** | Placa CAN: habla con la barra. **3,3 V** |
| **MPU6050** | Sensor de movimiento. **3,3 V** |
| **Convertidor 12 V → 5 V USB-C** | Alimenta el ESP32 |
| **Portafusibles + fusible de 10 A** | Del tamaño de los fusibles del coche |
| **Caja estanca** | Con prensaestopas y un poco de esponja |
| **Varios** | 9 cables DuPont hembra-hembra, cable, tubo corrugado, termorretráctil, cinta de tela y bridas |

## 3. Conector de la barra

<p align="center"><img src="docs/tutorial/connector.png" width="420" alt="Conector de la barra"/></p>

Mira el conector de frente, **con la pestaña arriba**. Se usan 4 pines:

| Pin | Señal | Va a |
|---|---|---|
| **1** | +12 V | Fusible FF41 |
| **2** | GND | Masa, a una tuerca del chasis |
| **4** | CAN-L | `CANL` de la placa SN65HVD230 |
| **5** | CAN-H | `CANH` de la placa SN65HVD230 |
| 3 y 6 | — | No se usan: aísla sus puntas |

> [!IMPORTANT]
> **Pin 4 → CAN-L. Pin 5 → CAN-H.** Si los cruzas, la barra no responde.
>
> **No te fíes de los colores, guíate por el número de pin.** Los del dibujo son los que usé yo. Cambian según el vendedor: el conector de Amazon, por ejemplo, trae 3 cables rojos y 3 negros. Se anuncia como conector de faros de Kia Sportage; antes de pedirlo, compara la foto con tu conector.

## 4. Cableado en la mesa

**Placa CAN → ESP32-S3** (TX con TX y RX con RX: no se cruzan)

<p align="center"><img src="docs/tutorial/wiring-can.png" width="420" alt="CAN"/></p>

**Sensor MPU6050 → ESP32-S3** (INT, XCL y XDA quedan libres)

<p align="center"><img src="docs/tutorial/wiring-mpu6050.png" width="420" alt="MPU6050"/></p>

> [!WARNING]
> Las dos placas van a **3,3 V**. Nunca a 5 V ni a 12 V.

**Truco:** pon un poco de fijador en los pines para que los cables no se salgan con las vibraciones.

## 5. Grabar el programa

<p align="center"><img src="docs/tutorial/flashing.jpg" width="720" alt="Grabar el programa"/></p>

1. Conecta el ESP32-S3 al ordenador (Windows) por el USB-C marcado **COM**, con un cable **de datos**.
2. Descarga el instalador desde **[Releases](https://github.com/juanludetoledo/C10-LED-Bar/releases)** y ábrelo.
3. El instalador encuentra la placa solo. Escribe tu clave: cada clave vale para **una sola placa**.
4. Espera a que borre y grabe. **No desconectes el USB** hasta que diga que la grabación es correcta.
5. Desconéctala del ordenador y sigue con el cableado.

## 6. Cable y caja estanca

<p align="center"><img src="docs/tutorial/finished-box.jpg" width="720" alt="Cable y caja estanca"/></p>

1. Alarga los cables entre la centralita y la barra: **de 2,5 a 3 metros**. Mide en tu coche antes de cortar.
2. Une **rojo con rojo** (pin 1 de la barra y + del convertidor) y **negro con negro** (pin 2 y − del convertidor).
3. Saca el cable rojo hacia el fusible y el negro hacia el chasis **cerca de la centralita**.
4. Esponja en el fondo de la caja, un taladro con prensaestopas para los cables y otro para la antena.
5. Protege todo con tubo corrugado y cinta de tela.

## 7. Montaje en el coche

<p align="center"><img src="docs/tutorial/ff41.jpg" width="560" alt="FF41"/></p>

1. **Apaga el coche.**
2. Quita los 4 tornillos superiores, saca la barra original y coloca la nueva.
3. Localiza el fusible **FF41** y comprueba con el multímetro que da 12 V al abrir la puerta.
4. Saca el FF41 original, que es de **5 A**, y ponlo **abajo** en el portafusibles; el fusible nuevo de **10 A, arriba**. Enchúfalo en el hueco del FF41.
5. Rojo al portafusibles y negro a una tuerca del chasis.
6. Pasa el cable por el morro con bridas y conecta la barra a **tu** cable.
7. Sujeta la caja junto a los fusibles, lejos de piezas calientes o móviles.

> [!WARNING]
> El cable rojo **no va directo a la batería**: se conecta en el fusible FF41. ¿No llega corriente? Gira el portafusibles 180°.

<p align="center"><img src="docs/tutorial/in-the-car.jpg" width="460" alt="Montaje en el coche"/></p>

## 8. Prueba y uso

- **Se enciende al abrir la puerta**, no con el mando, y se apaga al cerrar el coche.
- **¿Modo Camping?** Apágala desde la app y activa **Recordar apagado**. No hace falta ningún interruptor.
- **Android:** instala la app ([manual](MANUAL.md)). **Android Auto** y widget incluidos.
- **iPhone u otro navegador:** conéctate al wifi **`JUANLU_C10LED_WiFi`**, contraseña **`juanludetoledo`**, y abre **`http://192.168.4.1`**.
- Consumo medido en mi banco de pruebas: unos **1,2 A** a 12 V con luz fija.

## 9. Si algo no funciona

| Síntoma | Qué revisar |
|---|---|
| El ESP32 no enciende | Fusible de 10 A, portafusibles (gíralo 180°) y USB-C |
| La barra no responde | Pines 4 y 5 invertidos, o TX y RX cruzados |
| El ordenador no ve la placa | Cable USB solo de carga, o puerto equivocado: usa el **COM** |
| No se detecta el sensor | Falta el cable de **AD0 a GND**, o SCL y SDA cambiados |

## 10. Apoyar el proyecto

Si te ha servido y te apetece, puedes invitarme a un café en **[Ko-fi](https://ko-fi.com/juanludetoledo)** o **[PayPal](https://paypal.me/Juanludetoledo)**. Tu apoyo me ayuda a seguir investigando y creando proyectos como este. Y si lo compartes con otro dueño de un C10, ya me estás ayudando. ¡Gracias!
