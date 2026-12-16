(function(){
  'use strict';
  var api=window.TermoIOBackend, busy=false, scanning=false;
  var out=document.getElementById('error'), list=document.getElementById('devices');
  function call(method,args){return api.call(method,args).catch(function(e){out.textContent=e.message;throw e;});}
  function renderDevices(data){
    list.textContent='';
    data.forEach(function(d){
      var b=document.createElement('button');b.textContent=d.name+' / '+d.address;
      b.onclick=function(){scanning=false;call('ble.connect',{address:d.address}).catch(function(){});};
      list.appendChild(b);
    });
  }
  document.getElementById('permission').onclick=function(){call('ble.permissions').catch(function(){});};
  document.getElementById('scan').onclick=function(){out.textContent='';call('ble.scan').then(function(){scanning=true;}).catch(function(){});};
  document.getElementById('disconnect').onclick=function(){scanning=false;call('ble.disconnect').catch(function(){});};
  setInterval(function(){
    if(busy||!api.available)return;
    busy=true;
    call('ble.status').then(function(s){
      document.getElementById('temperature').textContent=s.fresh&&s.temperature!==null?s.temperature.toFixed(2)+' °C':'--.- °C';
      document.getElementById('status').textContent=s.state+(s.fresh&&s.temperature===null?' / sensor inválido':'')+' / não autenticado';
      if(scanning){if(s.state!=='scanning')scanning=false;return call('ble.devices').then(renderDevices);}
    }).catch(function(){document.getElementById('temperature').textContent='--.- °C';}).then(function(){busy=false;});
  },1000);
}());
