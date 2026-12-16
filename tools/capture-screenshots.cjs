// Captura reproduzível do frontend real, sem simular bridge nativa.
// Dependência isolada .docs-tools; não entra no APK.
const { chromium } = require('../.docs-tools/node_modules/playwright');
const http = require('node:http');
const fs = require('node:fs');
const path = require('node:path');
const assert = require('node:assert/strict');
const root=path.resolve(__dirname,'../frontend');
const output=path.resolve(__dirname,'../docs/screenshots');
const mime={'.html':'text/html; charset=utf-8','.css':'text/css; charset=utf-8','.js':'text/javascript; charset=utf-8'};
const server=http.createServer((req,res)=>{
  const f=path.resolve(root,'.'+new URL(req.url,'http://localhost').pathname);
  if(!f.startsWith(root+path.sep)||!fs.existsSync(f)||!fs.statSync(f).isFile()){res.writeHead(404);res.end();return;}
  res.writeHead(200,{'Content-Type':mime[path.extname(f)]||'application/octet-stream'});
  fs.createReadStream(f).pipe(res);
});
(async()=>{
  let browser;
  try{
    await new Promise((resolve,reject)=>{server.once('error',reject);server.listen(0,'127.0.0.1',resolve);});
    const origin='http://127.0.0.1:'+server.address().port;
    browser=await chromium.launch({headless:true});
    const page=await browser.newPage({viewport:{width:1280,height:900},deviceScaleFactor:1});
    const errors=[]; page.on('pageerror',e=>errors.push(e.message));
    await page.route('**/*',r=>r.request().url().startsWith(origin+'/')?r.continue():r.abort());
    fs.mkdirSync(output,{recursive:true});
    const entries=[];
    async function shot(name,title,kind){
      await page.waitForTimeout(120);
      assert.equal(errors.length,0,errors.join('; '));
      await page.screenshot({path:path.join(output,name+'.png'),fullPage:true,animations:'disabled'});
      entries.push({file:name+'.png',title,kind});
    }
    async function nav(p){await page.locator('[data-action="go:'+p+'"]').first.click();}
    await page.goto(origin+'/index.html');
    await page.locator('#view .card').first.waitFor();
    // Estado inicial e navegação são do próprio app; layouts via controles reais.
    await shot('dashboard-gauge','Painel Gauge','simulador');
    for(const [layout,title] of [['big','Industrial Big'],['trend','Process Trend'],['multi','Multi Device']]){
      await nav('appearance');
      await page.locator('[data-field="layout"]').selectOption(layout);
      await nav('dashboard');
      await shot('dashboard-'+layout,title,'simulador');
    }
    await nav('history');await shot('history','Histórico térmico','simulador');
    await nav('dashboard');await nav('appearance');
    await page.locator('[data-field="layout"]').selectOption('gauge');
    await nav('dashboard');await nav('control');await shot('control','Controle térmico','simulador');
    await nav('sim');await shot('simulation','Bancada virtual','simulador');
    await page.goto(origin+'/ble.html');await page.locator('#configForm').waitFor();
    await shot('ble-config','Monitor e configuração BLE (sem hardware)','interface nativa no navegador');
    fs.writeFileSync(path.join(output,'capture-manifest.json'),JSON.stringify({source:'frontend preparado a partir do ZIP aprovado + frontend-native',browser:browser.version(),viewport:'1280x900',entries},null,2));
    const gallery='# Capturas reais do frontend\n\nDados simulados; BLE sem hardware; não são capturas do APK.\n\n'+entries.map(e=>'## '+e.title+'\n\n!['+e.title+']('+e.file+')\n').join('\n');
    fs.writeFileSync(path.join(output,'gallery.md'),gallery);
    console.log(entries.map(e=>e.file).join('\n'));
  }finally{if(browser)await browser.close();server.close();}
})().catch(e=>{console.error(e);process.exitCode=1;});
