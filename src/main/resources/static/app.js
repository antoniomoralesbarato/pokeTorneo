(function () {
  'use strict';
  var params = new URLSearchParams(location.search);
  var codigo = (params.get('c') || '').trim().toLowerCase();
  var $ = function (id) { return document.getElementById(id); };
  var firma = '';
  var abiertos = new Set();
  var timer = null;
  var TABS = ['clasificacion', 'combates', 'equipos'];

  function h(tag, attrs, hijos) {
    var e = document.createElement(tag);
    if (attrs) Object.keys(attrs).forEach(function (k) {
      if (k === 'class') e.className = attrs[k]; else e.setAttribute(k, attrs[k]);
    });
    [].concat(hijos == null ? [] : hijos).forEach(function (n) {
      e.appendChild(typeof n === 'string' || typeof n === 'number' ? document.createTextNode(String(n)) : n);
    });
    return e;
  }
  function bonito(s) {
    return String(s).split('-').map(function (p) { return p.charAt(0).toUpperCase() + p.slice(1); }).join(' ');
  }
  function aviso(msg) { var a = $('aviso'); a.textContent = msg || ''; a.hidden = !msg; }
  function vaciar(e) { while (e.firstChild) e.removeChild(e.firstChild); }

  function pedir(ruta) {
    return fetch('/api/torneo/' + encodeURIComponent(codigo) + '/' + ruta, { headers: { Accept: 'application/json' } })
      .then(function (r) {
        if (r.status === 404) { var e = new Error('404'); e.noExiste = true; return r.json().then(function (j) { e.mensaje = j.error; throw e; }, function () { throw e; }); }
        if (!r.ok) throw new Error('HTTP ' + r.status);
        return r.json();
      });
  }

  function pintarClasificacion(d) {
    var p = $('panel-clasificacion'); vaciar(p);
    var filas = d.clasificacion.map(function (f) {
      return h('tr', { class: f.posicion <= 3 ? 'top' : '' }, [
        h('td', { class: 'pos' }, f.posicion), h('td', null, f.jugador), h('td', null, f.jugados),
        h('td', null, f.ganados), h('td', null, f.perdidos), h('td', { class: 'pts' }, f.puntos)]);
    });
    p.appendChild(h('div', { class: 'tabla-wrap' }, h('table', null, [
      h('thead', null, h('tr', null, ['#', 'Jugador', 'J', 'G', 'P', 'Pts'].map(function (t) { return h('th', { scope: 'col' }, t); }))),
      h('tbody', null, filas)])));
    p.appendChild(h('p', { class: 'suave' }, 'J = jugados · G = ganados · P = perdidos · Pts = puntos (3 por victoria). Los 3 primeros aparecen resaltados.'));
  }

  function pintarCombates(lista) {
    var p = $('panel-combates'); vaciar(p);
    if (!lista.length) { p.appendChild(h('p', { class: 'suave' }, 'Todavía no hay combates.')); return; }
    var rondaActual = null;
    lista.forEach(function (c, i) {
      if (c.ronda !== rondaActual) { rondaActual = c.ronda; p.appendChild(h('h3', { class: 'ronda' }, 'Ronda ' + c.ronda)); }
      var hecho = c.estado === 'FINALIZADO';
      var kids = [h('div', { class: 'vs' }, c.jugador1 + ' vs ' + c.jugador2),
        h('div', { class: 'res' + (hecho ? ' hecho' : '') },
          hecho ? 'Gana ' + c.ganador + (c.turnos != null ? ' en ' + c.turnos + ' turnos' : '') : 'Pendiente')];
      if (hecho && c.pokemon && c.pokemon.length) {
        var clave = c.ronda + '|' + c.jugador1 + '|' + c.jugador2;
        var det = h('details', null, [h('summary', null, 'Ver detalle'),
          h('ul', { class: 'lista-det' }, c.pokemon.map(function (u) {
            return h('li', null, u.jugador + ': ' + bonito(u.pokemon) + (u.ataques.length ? ' (' + u.ataques.map(bonito).join(', ') + ')' : ''));
          }))]);
        if (abiertos.has(clave)) det.open = true;
        det.addEventListener('toggle', function () { if (det.open) abiertos.add(clave); else abiertos.delete(clave); });
        kids.push(det);
      }
      p.appendChild(h('div', { class: 'tarjeta combate' }, kids));
    });
  }

  function pintarEquipos(lista) {
    var p = $('panel-equipos'); vaciar(p);
    if (!lista.length) { p.appendChild(h('p', { class: 'suave' }, 'Todavía no hay equipos.')); return; }
    lista.forEach(function (e) {
      var kids = [h('h3', { class: 'ronda' }, e.jugador)];
      if (!e.pokemon.length) kids.push(h('p', { class: 'suave' }, 'Sin Pokémon registrados.'));
      e.pokemon.forEach(function (m) {
        var extra = [m.habilidad ? 'Habilidad: ' + bonito(m.habilidad) : null, m.objeto ? 'Objeto: ' + bonito(m.objeto) : null].filter(Boolean).join(' · ');
        kids.push(h('div', { class: 'pokemon' }, [h('strong', null, bonito(m.nombre)),
          extra ? h('span', { class: 'suave' }, extra) : '',
          h('div', { class: 'chips' }, m.ataques.map(function (a) { return h('span', { class: 'chip' }, bonito(a)); }))]));
      });
      p.appendChild(h('div', { class: 'tarjeta' }, kids));
    });
  }

  function pintarResumen(d) {
    $('nombre-torneo').textContent = d.torneo;
    var est = $('estado'); est.textContent = d.finalizado ? 'Finalizado' : 'En juego'; est.className = 'insignia' + (d.finalizado ? ' fin' : '');
    var pr = $('progreso'); pr.max = Math.max(d.combatesTotales, 1); pr.value = d.combatesJugados;
    $('progreso-texto').textContent = d.combatesJugados + ' de ' + d.combatesTotales + ' combates jugados';
    var c = $('campeon');
    if (d.finalizado && d.clasificacion.length) { c.textContent = '🏆 Campeón: ' + d.clasificacion[0].jugador; c.hidden = false; } else c.hidden = true;
    $('actualizado').textContent = 'Actualizado a las ' + new Date().toLocaleTimeString('es-ES', { hour: '2-digit', minute: '2-digit', second: '2-digit' });
  }

  function mostrarEntrada(msg) {
    $('torneo').hidden = true; $('entrada').hidden = false; aviso(msg);
    if (timer) { clearInterval(timer); timer = null; }
  }

  function cargar() {
    return Promise.all([pedir('clasificacion'), pedir('combates'), pedir('equipos')]).then(function (r) {
      aviso('');
      $('entrada').hidden = true; $('torneo').hidden = false;
      var f = JSON.stringify(r);
      if (f !== firma) {
        firma = f;
        pintarResumen(r[0]); pintarClasificacion(r[0]); pintarCombates(r[1]); pintarEquipos(r[2]);
      } else {
        $('actualizado').textContent = 'Actualizado a las ' + new Date().toLocaleTimeString('es-ES', { hour: '2-digit', minute: '2-digit', second: '2-digit' });
      }
    }).catch(function (e) {
      if (e.noExiste) mostrarEntrada(e.mensaje || 'No existe ese torneo.');
      else aviso('No se pudo conectar con el servidor. Comprueba que estás en la misma wifi. Se mostrarán los últimos datos.');
    });
  }

  function seleccionar(nombre) {
    TABS.forEach(function (t) {
      var activa = t === nombre, b = $('tab-' + t);
      b.setAttribute('aria-selected', activa); b.tabIndex = activa ? 0 : -1; $('panel-' + t).hidden = !activa;
    });
  }
  TABS.forEach(function (t, i) {
    var b = $('tab-' + t);
    b.addEventListener('click', function () { seleccionar(t); });
    b.addEventListener('keydown', function (ev) {
      var n = ev.key === 'ArrowRight' ? (i + 1) % 3 : ev.key === 'ArrowLeft' ? (i + 2) % 3 : ev.key === 'Home' ? 0 : ev.key === 'End' ? 2 : -1;
      if (n < 0) return; ev.preventDefault(); seleccionar(TABS[n]); $('tab-' + TABS[n]).focus();
    });
  });

  if (!codigo) { mostrarEntrada(''); return; }
  $('refrescar').addEventListener('click', cargar);
  cargar();
  timer = setInterval(function () { if (!document.hidden) cargar(); }, 15000);
  document.addEventListener('visibilitychange', function () { if (!document.hidden) cargar(); });
})();
