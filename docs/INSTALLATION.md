# Instalação experimental v0.2.0-alpha
1. Compilar no Codemagic usando workflow termoio-android, main, macOS M2.
2. Baixar app-debug.apk após sucesso e conferir SHA256SUMS.txt.
3. Enviar o APK ao celular Android 8+ e permitir instalação desta fonte temporariamente.
4. Abrir TermoIO e testar três temas, quatro layouts, simulação, rotação e reinicialização.
5. Revogar a permissão de instalação de fontes desconhecidas após instalar.
A versão não controla hardware e não bloqueia o Android. Exportação/importação de arquivos e persistência precisam de teste físico no WebView. APK debug de máquinas diferentes pode ter assinatura diferente; se a atualização falhar, exportar os dados antes de desinstalar. Não restaurar o celular nesta fase.
