# Diretrizes de engenharia
- Código Kotlin, HTML/CSS/JS puro e C++ modular; comentários técnicos em português explicando decisões, invariantes e riscos.
- Não alterar Tesseract nem introduzir serviços pagos.
- ESP32 é autoridade do controle térmico; falha de BLE não pode interromper controle local.
- Nunca apresentar simulação como telemetria real. Validar comandos e confirmar execução.
- Não versionar credenciais, chaves de assinatura ou IDs Brewfather.
- Atualizar CHANGELOG, documentação e evidências de testes em cada entrega. Não declarar testes não executados como aprovados.

- Manter README, central docs/README.md e BACKLOG.md alinhados ao código; distinguir implementado, compilado e homologado.
- Capturas de tela devem vir do software real; atualizar galeria quando mudar a interface e registrar origem (simulador/navegador/aparelho físico). Não usar imagens geradas como evidência.
