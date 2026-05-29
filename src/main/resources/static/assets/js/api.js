/**
 * API client for MealPlan - llama al back-end Spring Boot.
 * Usa autenticación HTTP Basic + sesión (cookie JSESSIONID).
 */
window.API = (function () {
  const BASE = '';  // mismo origen que el frontend

  /**
   * Wrapper genérico para fetch con manejo de errores.
   */
  async function request(path, options = {}) {
    const opts = {
      method: 'GET',
      credentials: 'include',
      headers: { 'Content-Type': 'application/json' },
      ...options,
    };
    if (opts.body && typeof opts.body !== 'string') {
      opts.body = JSON.stringify(opts.body);
    }

    const res = await fetch(BASE + path, opts);

    // 401: no autenticado → redirige al login
    if (res.status === 401) {
      const path = window.location.pathname;
      // Las páginas de autenticación (login y registro) no deben redirigir:
      // el 401 de /api/auth/me es esperado cuando aún no hay sesión.
      const onAuthPage = path.endsWith('/login.html') || path.endsWith('/registro.html');
      if (!onAuthPage) {
        window.location.href = 'login.html';
      }
      throw new Error('No autenticado');
    }

    if (res.status === 204) return null;

    let data = null;
    try {
      data = await res.json();
    } catch (_) {}

    if (!res.ok) {
      const msg = (data && (data.mensaje || data.error)) || `Error ${res.status}`;
      const err = new Error(msg);
      err.status = res.status;
      err.detalles = data && data.detalles;
      throw err;
    }
    return data;
  }

  // ===== Autenticación =====
  const auth = {
    login: (email, password) => request('/api/auth/login', {
      method: 'POST',
      body: { email, password },
    }),
    logout: () => request('/api/auth/logout', { method: 'POST' }),
    me: () => request('/api/auth/me'),
    registro: (nombre, email, password) => request('/api/auth/registro', {
      method: 'POST',
      body: { nombre, email, password },
    }),
  };

  // ===== Categorías =====
  const categorias = {
    listar: () => request('/api/categorias'),
  };

  // ===== Ingredientes =====
  const ingredientes = {
    listar: () => request('/api/ingredientes'),
    obtener: (id) => request(`/api/ingredientes/${id}`),
    crear: (data) => request('/api/ingredientes', { method: 'POST', body: data }),
    actualizar: (id, data) => request(`/api/ingredientes/${id}`, { method: 'PUT', body: data }),
    eliminar: (id) => request(`/api/ingredientes/${id}`, { method: 'DELETE' }),
  };

  // ===== Recetas =====
  const recetas = {
    listar: () => request('/api/recetas'),
    obtener: (id) => request(`/api/recetas/${id}`),
    crear: (data) => request('/api/recetas', { method: 'POST', body: data }),
    actualizar: (id, data) => request(`/api/recetas/${id}`, { method: 'PUT', body: data }),
    eliminar: (id) => request(`/api/recetas/${id}`, { method: 'DELETE' }),
    toggleFavorita: (id) => request(`/api/recetas/${id}/favorita`, { method: 'PUT' }),
  };

  // ===== Planes =====
  const planes = {
    listar: () => request('/api/planes'),
    activo: () => request('/api/planes/activo'),
    obtener: (id) => request(`/api/planes/${id}`),
    crear: (data) => request('/api/planes', { method: 'POST', body: data }),
  };

  // ===== Comidas =====
  const comidas = {
    listar: (planId) => request(`/api/comidas?planId=${planId}`),
    obtener: (id) => request(`/api/comidas/${id}`),
    asignar: (data) => request('/api/comidas', { method: 'POST', body: data }),
    modificar: (id, data) => request(`/api/comidas/${id}`, { method: 'PUT', body: data }),
    eliminar: (id) => request(`/api/comidas/${id}`, { method: 'DELETE' }),
  };

  // ===== Lista de compras =====
  const listaCompras = {
    generar: (planId) => request(`/api/lista-compras?planId=${planId}`),
  };

  return { auth, categorias, ingredientes, recetas, planes, comidas, listaCompras };
})();

/**
 * Helpers UI globales.
 */
window.UI = {
  /** Muestra una notificación temporal */
  toast(msg, tipo = 'info') {
    const colores = {
      info: '#2E5C8A', success: '#2E7D32', error: '#C62828', warn: '#C28A2A'
    };
    const div = document.createElement('div');
    div.style.cssText = `
      position: fixed; top: 24px; right: 24px; z-index: 9999;
      background: ${colores[tipo] || colores.info}; color: white;
      padding: 14px 20px; border-radius: 8px;
      box-shadow: 0 6px 20px rgba(0,0,0,0.18);
      font: 500 14px/1.4 Inter, system-ui, sans-serif;
      max-width: 420px; animation: slideIn .3s ease;
    `;
    div.textContent = msg;
    document.body.appendChild(div);
    setTimeout(() => {
      div.style.opacity = '0';
      div.style.transition = 'opacity .3s';
      setTimeout(() => div.remove(), 300);
    }, 3500);
  },

  /** Formatea cantidad numérica (sin decimales si es entero) */
  num(n) {
    if (n == null) return '';
    const v = Number(n);
    return v % 1 === 0 ? v.toString() : v.toFixed(2);
  },

  /** Capitaliza tipo de comida o día */
  cap(s) {
    if (!s) return '';
    return s.charAt(0) + s.slice(1).toLowerCase();
  },

  /** Convierte enum a texto bonito */
  textoComida(t) {
    return { DESAYUNO: 'Desayuno', ALMUERZO: 'Almuerzo', CENA: 'Cena' }[t] || t;
  },
  textoDia(d) {
    return { LUNES: 'Lunes', MARTES: 'Martes', MIERCOLES: 'Miércoles',
             JUEVES: 'Jueves', VIERNES: 'Viernes', SABADO: 'Sábado', DOMINGO: 'Domingo' }[d] || d;
  },

  /** Escapa texto HTML */
  esc(text) {
    if (text == null) return '';
    const div = document.createElement('div');
    div.textContent = String(text);
    return div.innerHTML;
  },
};
