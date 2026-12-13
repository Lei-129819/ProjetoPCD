# IscoT — Projeto de PCD 2026/27

## Grupo

| Nome         | Número |
|--------------|--------|
| João Almeida | 129819 |
| Tomás Rei    | 129831 |

## Como correr

### Ordem de arranque

1. **Servidor**
2. **Decisores e atuadores**
3. **Sensores**

### Argumentos

- **Servidor:** sem argumentos. Escuta na porta **8080**.
- **Clientes:** `<IP> <PORTO> <Area>`, por exemplo `localhost 8080 Kitchen`.

Áreas possíveis: `Kitchen`, `WC`, `LivingRoom`, `BedRoom`, `Garden`.

### Exemplo de demonstração

| Sensor | Decisor | Atuador(es) | Comportamento |
|--------|---------|-------------|---------------|
| `LightSensor` | `LightDecider` | `Light` | Acende abaixo de 30 lux, apaga acima de 60 lux |
| `HumiditySensor` | `HumidityDecider` | `Ventilator`, `ArCondicionado` | Ventilação liga acima de 70 %, desliga abaixo de 50 % |
| `TemperatureSensor` | `TemperatureDecider` | `ArCondicionado` | Aquece abaixo de 18 ºC, arrefece acima de 26 ºC. Desliga ao chegar a 20 ºC (a aquecer) ou a 24 ºC (a arrefecer) |
| `GroundMoistureSensor` | `GroundMoistureDecider` | `Rega` | Rega liga abaixo de 30 %, desliga acima de 60 % |

O ar condicionado só passa a modo ventilação se não estiver a aquecer nem a arrefecer.

Cada atuador mostra na janela o **histórico de ações** desde que foi ligado.

## Não implementado

- Extra 2.3: confirmações de execução (`ReceptionConfirmationMessage`).