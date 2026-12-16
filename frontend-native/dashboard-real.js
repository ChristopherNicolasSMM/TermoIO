(function(){
'use strict';
var api=window.TermoIOBackend,el=function(id){return document.getElementById(id);},busy=false,history=[],lastHistory=0;
var layout=el('layout');layout.value=localStorage.getItem('realLayout')||'gauge';
function draw(s){
var valid=s.fresh&&typeof s.temperature==='number',active=s.address?'ble_'+s.address.replace(/:/g,'').toUpperCase():null;
el('panel').className=layout.value;el('reading').textContent=valid?s.temperature.toFixed(2)+' °C':'--.- °C';
el('link').textContent=s.state+(s.address?' · '+s.address:'');
el('details').textContent=valid?'Alvo: '+(s.target===null?'--':s.target)+' °C · '+(s.fault?'Falha':s.waiting?'Proteção compressor':s.demand?'Demanda ativa':'Sem demanda'):'Sem leitura atual.';
el('trend').hidden=layout.value!=='trend';el('range').textContent='';el('cards').textContent='';
if(layout.value==='trend'){
var samples=history.filter(function(r){return r.id===active;}).slice().reverse(),values=samples.map(function(r){return r.temperature;});
var lo=Math.min.apply(null,values),hi=Math.max.apply(null,values);
el('curve').setAttribute('points',values.map(function(t,i){return (10+300*i/Math.max(1,values.length-1))+','+(130-120*(t-lo)/Math.max(0.1,hi-lo));}).join(' '));
el('range').textContent=values.length?'Histórico recebido: '+lo.toFixed(2)+' a '+hi.toFixed(2)+' °C':'Sem histórico físico.';
}
if(layout.value==='multi'){
var seen={};history.forEach(function(r){if(seen[r.id])return;seen[r.id]=true;var card=document.createElement('p');card.textContent=r.name+' · última leitura armazenada '+r.temperature.toFixed(2)+' °C · '+new Date(r.timestamp_ms).toLocaleString('pt-BR');el('cards').appendChild(card);});
}
}
var last={state:'idle',fresh:false};layout.onchange=function(){localStorage.setItem('realLayout',layout.value);draw(last);};
function poll(){if(busy||!api.available)return;busy=true;api.call('ble.status').then(function(s){last=s;if(Date.now()-lastHistory>10000){return api.call('physical.history').then(function(h){history=h;lastHistory=Date.now();});}}).then(function(){draw(last);},function(){last={state:'indisponível',fresh:false};draw(last);}).then(function(){busy=false;});}
draw(last);poll();setInterval(poll,1000);
}());