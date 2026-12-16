(function(){
  'use strict';
  var api=window.TermoIOBackend, busy=false, scanning=false;
  var out=document.getElementById('error'), list=document.getElementById('devices');
  function call(method,args){return api.call(method,args).catch(function(e){out.textContent=e.message;throw e;});}
  function renderDevices(data){
    list.textContent='';
    data.forEach(function(d){
      var b=document.createElement('button');b.textContent=d.name+' / '+d.address;
      b.onclick=function(){call('ble.connect',{address:d.address}).catch(function(){});};
      list.appendChild(b);
    });
  }
  document.getElementById('permission').onclick=function(){call('ble.permissions').catch(function(){});};
  document.getElementById('scan').onclick=function(){out.textContent='';call('ble.scan').then(function(){scanning=true;}).catch(function(){});};
  document.getElementById('disconnect').onclick=function(){scanning=false;call('ble.disconnect').catch(function(){});};
  var snapshot=null,lastRaw=null,lastConfig=null,loaded=false,readingConfig=false,activeAddress=null;
  function el(id){return document.getElementById(id);}
  el('pair').onclick=function(){call('ble.pair').catch(function(){});};
  el('readConfig').onclick=function(){loaded=false;lastConfig=null;readingConfig=true;call('ble.config.read').catch(function(){readingConfig=false;});};
  el('calculate').onclick=function(){
    if(lastRaw===null||el('reference').value===''){out.textContent='Leitura bruta atual e referência necessárias';return;}
    var correction=Math.round((Number(el('reference').value)-lastRaw)*100)/100;
    if(Math.abs(correction)>10){out.textContent='Correção fora da faixa';return;}
    el('offset').value=correction;
  };
  el('configForm').onsubmit=function(e){
    e.preventDefault();if(!loaded)return;
    if(!confirm('Aplicar parâmetros ao controlador de bancada?'))return;
    var a={address:activeAddress,enabled:el('enabled').checked,resume:el('resume').checked};
    ['mode','target','hysteresis','offset','low','high','delay'].forEach(function(k){a[k]=Number(el(k).value);});
    el('saveConfig').disabled=true;call('ble.config.save',a).catch(function(){});
  };
  el('restore').onclick=function(){call('ble.restore').catch(function(){});};
  el('startMonitor').onclick=function(){call('ble.monitor.start').then(function(){out.textContent='Serviço solicitado; confira notificação Android.';}).catch(function(){});};
  el('stopMonitor').onclick=function(){call('ble.monitor.stop').catch(function(){});};
  setInterval(function(){
    if(busy||!api.available)return;
    busy=true;
    call('ble.status').then(function(s){
      document.getElementById('temperature').textContent=s.fresh&&s.temperature!==null?s.temperature.toFixed(2)+' °C':'--.- °C';
      document.getElementById('status').textContent=s.state+(s.fresh&&s.temperature===null?' / sensor inválido':'')+(s.bonded?' / vínculo BLE presente':' / não pareado');
      document.getElementById('calibration').textContent=s.fresh&&s.offset!==null?
        'Bruta: '+(s.raw===null?'--':s.raw.toFixed(2))+' °C | Correção: '+s.offset.toFixed(2)+' °C | Alvo: '+s.target.toFixed(2)+' °C | '+(s.fault?'Proteção ativa':s.waiting?'Atraso compressor':s.demand?'Demanda LED ligada':'Demanda LED desligada'):'Calibração: indisponível';
      lastRaw=s.fresh?s.raw:null;
      if(!s.fresh)el('temperature').textContent='--.- °C';
      if(activeAddress!==s.address){activeAddress=s.address;loaded=false;lastConfig=null;readingConfig=false;}
      var sessions=el('sessions');sessions.textContent='';(s.sessions||[]).forEach(function(d){var button=document.createElement('button');button.textContent=d.address+' · '+(d.fresh&&typeof d.temperature==='number'?d.temperature.toFixed(2)+' °C':d.state)+(d.address===activeAddress?' · selecionado':'');button.onclick=function(){loaded=false;lastConfig=null;el('saveConfig').disabled=true;call('ble.select',{address:d.address}).catch(function(){});};sessions.appendChild(button);});
      snapshot=s.config;
      if(!snapshot){loaded=false;lastConfig=null;}
      if(readingConfig&&s.operation==='idle')readingConfig=false;
      if(snapshot&&!readingConfig&&JSON.stringify(snapshot)!==lastConfig){
        lastConfig=JSON.stringify(snapshot);
        ['mode','target','hysteresis','offset','low','high','delay'].forEach(function(k){el(k).value=snapshot[k];});
        el('enabled').checked=snapshot.enabled;el('resume').checked=snapshot.resume;loaded=true;
      }
      el('saveConfig').disabled=!loaded||readingConfig||!s.bonded||s.state!=='subscribed'||s.operation!=='idle';
      el('configStatus').textContent='Configuração: '+(s.configResult==='verified_state'?'Estado relido e correspondente':s.configResult)+' / '+s.operation;
      el('startMonitor').disabled=!!s.continuous;el('stopMonitor').disabled=!s.continuous;
      if(scanning){if(s.scanState!=='scanning')scanning=false;return call('ble.devices').then(renderDevices);}
    }).catch(function(){document.getElementById('temperature').textContent='--.- °C';}).then(function(){busy=false;});
  },1000);
}());
