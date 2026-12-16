# Modo quiosque v0.7.0-alpha

Sistema → Ativar painel dedicado usa startLockTask. Sem Device Owner, é fixação de tela do Android, sujeita à confirmação e saída do sistema. Com Device Owner, a Activity configura allowlist do próprio pacote. Sair solicita confirmação nativa. Não há PIN próprio, launcher HOME ou boot automático implementado ainda.

Provisionamento experimental somente em aparelho dedicado sem contas e com backup: instalar APK, habilitar ADB conforme procedimento do Android e executar `adb shell dpm set-device-owner io.termoio.app/.TermoAdminReceiver`. Pode exigir aparelho recém-configurado; não restaurar celular pessoal para testar. Verificar possibilidade de remoção do administrador/recuperação antes de provisionar. Não habilitar automaticamente nem bloquear configurações essenciais. Não considerar segurança de quiosque completa antes do PIN, recuperação e testes.
