/* Painel de diagnóstico nativo separado: não altera o simulador aprovado.
 * Mensagens correlacionadas, timeout e confirmação explícita do backend.
 */
(function () {
  'use strict';
  var pending = {}, count = 0;
  var bridge = window.TermoIONative;
  if (bridge) bridge.onmessage = function (event) {
    var msg;
    try { msg = JSON.parse(event.data); } catch (_) { return; }
    var item = pending[msg.requestId];
    if (!item) return;
    clearTimeout(item.timer); delete pending[msg.requestId];
    if (msg.ok) item.resolve(msg.result); else item.reject(new Error(msg.error));
  };
  window.TermoIOBackend = {
    available: !!bridge,
    call: function (method, args) {
      return new Promise(function (resolve,reject) {
        if (!bridge) { reject(new Error('Bridge indisponível')); return; }
        var id = 'req_' + (++count);
        pending[id] = {resolve:resolve,reject:reject,timer:setTimeout(function () {
          delete pending[id]; reject(new Error('Tempo de resposta excedido'));
        },5000)};
        try { bridge.postMessage(JSON.stringify({requestId:id,method:method,args:args||{}})); }
        catch (e) { clearTimeout(pending[id].timer); delete pending[id]; reject(e); }
      });
    }
  };
}());
