(function(){
  'use strict';
  var api=window.TermoIOBackend, output=document.getElementById('output');
  function bind(id,method,args){document.getElementById(id).onclick=function(){
    output.textContent='Executando...';
    api.call(method,args).then(function(data){output.textContent=JSON.stringify(data,null,2);},function(e){output.textContent='Falha: '+e.message;});
  };}
  bind('status','diagnostics');
  bind('save','devices.save',{id:'sim_01',name:'Fermentador de teste',setpoint:18,hysteresis:0.5,mode:'cool'});
  bind('record','telemetry.record',{id:'sim_01',temperature:18.4});
  bind('list','devices.list');
  bind('history','telemetry.history',{id:'sim_01'});
}());
