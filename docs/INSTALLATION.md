# Instalação Android

**Versão atual do código:** 0.7.1-alpha. **Última build confirmada:** v0.2.0-alpha, Codemagic #2. Não confundir código publicado com binário homologado.

1. No [Codemagic](https://codemagic.io/apps), inicie manualmente `termoio-android`, branch main.
2. Confirme sucesso dos testes e lint; baixe `app-debug.apk` e `SHA256SUMS.txt`.
3. Transfira o APK para Android 8+. Autorize temporariamente a fonte de instalação e instale.
4. Abra o aplicativo. A tela inicial Dispositivos é física e vazia até conexão. Simulador é opcional.
5. Revogue a permissão de instalação de fontes desconhecidas.
6. Consulte [manual de bancada](USER_GUIDE.md) antes de conectar o ESP32.

## Atualizações
APK debug pode ser assinado por chaves diferentes entre builds. Se o Android recusar atualização, não desinstale sem preservar os dados; a exportação/importação nativa ainda não está homologada. Não faça reset de fábrica no aparelho pessoal. Device Owner experimental somente em aparelho dedicado, conforme KIOSK.md.

## Permissões
Android 8–11: permissões de localização aproximada e precisa para descoberta BLE (e, conforme aparelho, serviço de localização ativo). Android 12+: dispositivos próximos. Ativar Bluetooth manualmente. Android 13+: autorize notificações para visualizar serviço contínuo. Sem permissão INTERNET no APK atual.
