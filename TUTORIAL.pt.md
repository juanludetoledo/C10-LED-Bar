# Monte você mesmo: barra LED do Leapmotor C10, passo a passo

[Español](TUTORIAL.md) · [English](TUTORIAL.en.md) · **Português** · [中文](TUTORIAL.zh.md)

<p align="center"><img src="docs/tutorial/bar-on.jpg" width="720" alt="Teste e utilização"/></p>

> [!NOTE]
> **Projeto gratuito, feito para partilhar e ajudar a comunidade Leapmotor.** Não vendo nada: cada um compra as peças onde quiser. A chave do instalador é grátis para o **[grupo de Telegram do C10](https://t.me/GRUPO_LEAPMOTOR_C10_SPAIN)**: peça-a a **[@juanludetoledo](https://t.me/juanludetoledo)**.

> [!WARNING]
> É uma alteração na iluminação dianteira: consulte antes a **garantia** do seu carro. Trabalhe com o **carro desligado** e, se puder, com o negativo da bateria de 12 V desligado.

🎬 **Vídeos da montagem:** em breve no [YouTube @juanludetoledo](https://www.youtube.com/@juanludetoledo).

📄 Manual de montagem em PDF: [PDF](docs/hardware/C10_LED_BAR_Manual_montagem_PT.pdf)

---

## 1. Serve para o meu C10?

| Modelo | O que fazer |
|---|---|
| **MY24, MY25 e MY26** (2024-2026) | **Este tutorial é para si.** Trazem de origem a barra estreita: troca-se pela nova e fabrica-se o cabo. |
| **MY27** (2027) | **Já traz a barra acesa de origem.** Só se quiser controlá-la com a minha app, desliga-se o cabo dela e liga-se o desta centralina. |

## 2. Peças

Como distinguir as duas barras:

| 1 · MY24-MY26 | 2 · MY27 |
|---|---|
| <img src="docs/tutorial/bar-stock.jpg" width="420" alt="Barra estreita de origem"/> | <img src="docs/tutorial/bar-new.jpg" width="420" alt="Barra larga nova"/> |
| De origem no MY24 a MY26: barra **estreita**, 4 suportes. Retira-se. | A que é preciso comprar: barra **larga**, original da China. É a que o MY27 já traz. |

<p align="center"><img src="docs/tutorial/parts.jpg" width="720" alt="Peças"/></p>

| Peça | Detalhe |
|---|---|
| **Barra LED oficial** | Ref. `LP-APLF060-AA`. [Alibaba](https://www.alibaba.com/x/1lBZ7u1?ck=pdp), ou pergunte nas peças de um concessionário Leapmotor |
| **Ficha de 6 pinos** | Peça-a **juntamente com a barra**. Também na [Amazon](https://amzn.eu/d/0do1MkeU): procure **PB625-06027** |
| **ESP32-S3-DevKitC-1 N16R8** | O cérebro: Wi-Fi e Bluetooth, 16 MB, duas portas USB-C. Um P4, H2 ou C6 não serve |
| **SN65HVD230** | Placa CAN: fala com a barra. **3,3 V** |
| **MPU6050** | Sensor de movimento. **3,3 V** |
| **Conversor 12 V → 5 V USB-C** | Alimenta o ESP32 |
| **Porta-fusíveis + fusível de 10 A** | Do tamanho dos fusíveis do carro |
| **Caixa estanque** | Com bucins e um pouco de esponja |
| **Diversos** | 9 cabos DuPont fêmea-fêmea, cabo, tubo corrugado, termorretrátil, fita de tecido e abraçadeiras |

## 3. Ficha da barra

<p align="center"><img src="docs/tutorial/connector.png" width="420" alt="Ficha da barra"/></p>

Veja a ficha de frente, **com a patilha para cima**. Usam-se 4 pinos:

| Pino | Sinal | Vai a |
|---|---|---|
| **1** | +12 V | Fusível FF41 |
| **2** | GND | Massa, numa porca do chassis |
| **4** | CAN-L | `CANL` da placa SN65HVD230 |
| **5** | CAN-H | `CANH` da placa SN65HVD230 |
| 3 e 6 | — | Não se usam: isole as pontas |

> [!IMPORTANT]
> **Pino 4 → CAN-L. Pino 5 → CAN-H.** Se os trocar, a barra não responde.
>
> **Não confie nas cores, siga o número do pino.** As do desenho são as que eu usei. Mudam consoante o vendedor: a ficha da Amazon, por exemplo, traz 3 cabos vermelhos e 3 pretos. É anunciada como ficha de faróis do Kia Sportage; antes de a pedir, compare a foto com a sua ficha.

## 4. Ligações na bancada

**Placa CAN → ESP32-S3** (TX com TX e RX com RX: não se cruzam)

<p align="center"><img src="docs/tutorial/wiring-can.png" width="420" alt="CAN"/></p>

**Sensor MPU6050 → ESP32-S3** (INT, XCL e XDA ficam livres)

<p align="center"><img src="docs/tutorial/wiring-mpu6050.png" width="420" alt="MPU6050"/></p>

> [!WARNING]
> As duas placas trabalham a **3,3 V**. Nunca a 5 V nem a 12 V.

**Truque:** ponha um pouco de fixador nos pinos para os cabos não saírem com as vibrações.

## 5. Gravar o programa

<p align="center"><img src="docs/tutorial/flashing.jpg" width="720" alt="Gravar o programa"/></p>

1. Ligue o ESP32-S3 ao computador (Windows) pelo USB-C marcado **COM**, com um cabo **de dados**.
2. Transfira o instalador em **[Releases](https://github.com/juanludetoledo/C10-LED-Bar/releases)** e abra-o.
3. O instalador encontra a placa sozinho. Escreva a sua chave: cada chave serve para **uma só placa**.
4. Espere que apague e grave. **Não desligue o USB** até dizer que a gravação está correta.
5. Desligue-a do computador e continue com as ligações.

## 6. Cabo e caixa estanque

<p align="center"><img src="docs/tutorial/finished-box.jpg" width="720" alt="Cabo e caixa estanque"/></p>

1. Prolongue os cabos entre a centralina e a barra: **de 2,5 a 3 metros**. Meça no seu carro antes de cortar.
2. Una **vermelho com vermelho** (pino 1 da barra e + do conversor) e **preto com preto** (pino 2 e − do conversor).
3. Tire o cabo vermelho para o fusível e o preto para o chassis **perto da centralina**.
4. Esponja no fundo da caixa, um furo com bucim para os cabos e outro para a antena.
5. Proteja tudo com tubo corrugado e fita de tecido.

## 7. Montagem no carro

<p align="center"><img src="docs/tutorial/ff41.jpg" width="560" alt="FF41"/></p>

1. **Desligue o carro.**
2. Retire os 4 parafusos superiores, tire a barra original e coloque a nova.
3. Localize o fusível **FF41** e confirme com o multímetro que dá 12 V ao abrir a porta.
4. Tire o FF41 original, que é de **5 A**, e ponha-o **em baixo** no porta-fusíveis; o fusível novo de **10 A, em cima**. Encaixe-o no lugar do FF41.
5. Vermelho ao porta-fusíveis e preto a uma porca do chassis.
6. Passe o cabo pela frente com abraçadeiras e ligue a barra ao **seu** cabo.
7. Fixe a caixa junto aos fusíveis, longe de peças quentes ou móveis.

> [!WARNING]
> O cabo vermelho **não vai direto à bateria**: liga-se no fusível FF41. Não chega corrente? Rode o porta-fusíveis 180°.

<p align="center"><img src="docs/tutorial/in-the-car.jpg" width="460" alt="Montagem no carro"/></p>

## 8. Teste e utilização

- **Acende ao abrir a porta**, não com o comando, e apaga ao fechar o carro.
- **Modo Camping?** Apague-a na app e ative **Lembrar desligado**. Não é preciso interruptor.
- **Android:** instale a app ([manual](MANUAL.pt.md)). **Android Auto** e widget incluídos.
- **iPhone ou outro navegador:** ligue-se ao wifi **`JUANLU_C10LED_WiFi`**, senha **`juanludetoledo`**, e abra **`http://192.168.4.1`**.
- Consumo medido na minha bancada: cerca de **1,2 A** a 12 V com luz fixa.

## 9. Se algo não funcionar

| Sintoma | O que verificar |
|---|---|
| O ESP32 não liga | Fusível de 10 A, porta-fusíveis (rode-o 180°) e USB-C |
| A barra não responde | Pinos 4 e 5 trocados, ou TX e RX cruzados |
| O computador não vê a placa | Cabo USB só de carga, ou porta errada: use a **COM** |
| Sensor não detetado | Falta o cabo de **AD0 a GND**, ou SCL e SDA trocados |

## 10. Apoiar o projeto

Se lhe foi útil e lhe apetecer, pode oferecer-me um café no **[Ko-fi](https://ko-fi.com/juanludetoledo)** ou no **[PayPal](https://paypal.me/Juanludetoledo)**. O seu apoio ajuda-me a continuar a investigar e a criar projetos como este. E partilhá-lo com outro dono de um C10 já é uma ajuda. Obrigado!
