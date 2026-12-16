# Quiosque 0.7.5-alpha — modo de conveniência
Sistema → Ativar painel dedicado. Sem cadastro de PIN, senha ou código de recuperação. Android comum pode apresentar diálogo próprio de fixação de tela. Device Owner usa Lock Task.
Sistema → Sair do painel dedicado → popup "Sair do modo quiosque?" → Sim encerra Lock Task, libera tela sempre ligada e desativa início automático. Não cancela. Não altera controle térmico, pareamento BLE ou histórico.
Início automático continua opcional, exclusivamente Device Owner. Na migração das versões anteriores, as credenciais locais do quiosque são descartadas e o início automático anterior é desativado uma vez; reabilite explicitamente se desejado.
Não é barreira de autenticação: qualquer operador com acesso à interface pode sair. O PIN individual de pareamento ESP32 continua obrigatório para configuração BLE protegida.
Testar entrada, Não, Sim, reentrada e reboot. Provisionamento Device Owner apenas em aparelho dedicado, conforme requisitos Android. Sem homologação física nesta revisão.
