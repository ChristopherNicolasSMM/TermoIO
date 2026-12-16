# Pacote de bancada 0.7.2-alpha
Não é release de produção. Instalar APK e firmware da mesma revisão. No Codemagic executar termoio-android e termoio-firmware; baixar APK, todos os binários, checksums e relatórios. A primeira gravação exige offsets extraídos do build PlatformIO; não adivinhar. Usar pio run -d firmware -t upload quando disponível.

## Ordem de ensaio
1. [Montagem e pinagem](HARDWARE_WIRING.md): USB, DS18B20, resistor e LED; sem cargas.
2. [Instalação](INSTALLATION.md) e [manual](USER_GUIDE.md): buscar, parear, ler configuração e calibrar.
3. [Homologação](USER_VALIDATION.md): testar perda de BLE, reboot, sensor, histórico e quiosque.
4. Confirmar tentativa repetida de salvar mesmos parâmetros, ACK antigo, timeout e firmware incompatível.
5. Guardar logs e versão de ambos. Não publicar como estável antes da validação.

Pendências: driver de relé, proteção elétrica independente, PIN administrativo/boot, quatro dashboards reais, capturas e binários homologados. Nenhuma carga de rede autorizada.
