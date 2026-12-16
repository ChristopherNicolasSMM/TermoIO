# Galeria do TermoIO

As capturas deverão vir do próprio frontend, não de mockups. O workflow manual `termoio-docs` cria PNGs com Playwright/Chromium usando o ZIP aprovado e os recursos nativos atuais. Dados simulados são identificados; o monitor BLE aparece sem hardware.

**Estado:** imagens ainda não publicadas. A captura local nesta revisão foi bloqueada pela política do navegador do ambiente. Não há imagens fictícias ou links quebrados na galeria.

## Gerar
No Codemagic, branch main, workflow termoio-docs. Baixe os artefatos PNG e o manifesto. Para rodar localmente com Node e Python:
```bash
bash tools/prepare-frontend.sh
npm install --prefix .docs-tools --no-save playwright@1.51.1
.docs-tools/node_modules/.bin/playwright install chromium
node tools/capture-screenshots.cjs
```
O script inicia servidor local, captura painel, quatro layouts, histórico, ajustes de controle, bancada virtual e tela BLE sem bridge. Em caso de falha de navegação ou JS, aborta sem inventar resultados.

## Publicar
Envie os PNGs de docs/screenshots e capture-manifest.json ao mesmo diretório no GitHub; o script também gera gallery.md com links relativos verificados na geração. Envie esse arquivo e substitua este índice por um link à galeria publicada (ou inclua a galeria no README principal). Não substituir capturas por imagens de IA. Capturas de navegador não são evidência de APK físico.
