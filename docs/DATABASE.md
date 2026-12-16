# Banco local v0.3.0-alpha
SQLiteOpenHelper, schema 1, sem dependências adicionais. Room permanece planejado: a escolha inicial reduz risco de build e permite testar o contrato antes de adotar ORM.
- devices: id, nome e origem (simulation/physical).
- device_configs: relação 1:1, setpoint, histerese e modo.
- telemetry: relação N:1, timestamp em milissegundos UTC e temperatura.
- app_settings: reservada para preferências nativas; sem API nesta entrega.
Chaves estrangeiras habilitadas, gravações parametrizadas, cadastro/configuração em transação, índice por dispositivo/tempo. Histórico limitado às 100 últimas leituras na consulta. Retenção automática e migração Room pendentes. Não armazena segredos.
O painel de diagnóstico grava dados virtuais manualmente; não existe sincronização automática com o simulador aprovado nesta versão.
