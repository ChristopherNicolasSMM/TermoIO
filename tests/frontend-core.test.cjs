// Testes de regressão do simulador aprovado, sem navegador ou dependências npm.
// Os testes verificam apenas o modelo virtual; não certificam o firmware físico.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');
const path = require('node:path');
const context = {window:{}, localStorage:{getItem:()=>null,setItem:()=>{}}, console};
vm.createContext(context);
vm.runInContext(fs.readFileSync(path.join(__dirname,'../frontend/js/core.js'),'utf8'),context);
const T = context.window.T, d = T.s.devices[0];
let passed=0;
function check(name, fn) { fn(); passed++; console.log('PASS '+name); }
check('refrigeracao inicial',()=>assert.equal(d.relay,true));
check('desliga no alvo',()=>{T.set(d,'temp',18);assert.equal(d.relay,false);assert.equal(d.remaining,300)});
check('protecao compressor',()=>{T.set(d,'temp',20);assert.equal(d.relay,false);for(let i=0;i<299;i++)T.tick();assert.equal(d.relay,false);T.tick();assert.equal(d.relay,true)});
check('falha sensor',()=>{T.set(d,'sensor',false);assert.equal(d.relay,false)});
check('aquecimento',()=>{T.set(d,'sensor',true);T.set(d,'mode','heat');T.set(d,'temp',16);assert.equal(d.relay,true);T.set(d,'temp',18);assert.equal(d.relay,false)});
check('monitoramento',()=>{T.set(d,'mode','monitor');assert.equal(d.relay,false)});
check('bloqueio comando offline',()=>{T.s.bt=false;assert.equal(T.set(d,'target',30),false);assert.equal(d.target,18)});
console.log(passed+' testes aprovados');
