(function () {
  const page = document.body.dataset.page || 'dashboard';

  const navLinks = [
    { key: 'dashboard',     href: 'index.html',           label: 'Inicio',         icon: '⌂', group: 'General' },
    { key: 'planner',       href: 'planificador.html',    label: 'Plan semanal',   icon: '◫', group: 'General' },
    { key: 'shopping',      href: 'compras.html',         label: 'Compras',        icon: '≣', group: 'General' },
    { key: 'recipes',       href: 'recetas.html',         label: 'Recetas',        icon: '◉', group: 'Gestión' },
    { key: 'new-recipe',    href: 'receta-nueva.html',    label: 'Nueva receta',   icon: '+', group: 'Gestión' },
    { key: 'ingredients',   href: 'ingredientes.html',    label: 'Ingredientes',   icon: '◌', group: 'Gestión' },
    { key: 'settings',      href: 'configuracion.html',   label: 'Configuración',  icon: '⚙', group: 'Gestión' },
  ];

  const titles = {
    dashboard:        ['Resumen',          'Vista general'],
    recipes:          ['Recetas',          'Gestión de recetas'],
    'new-recipe':     ['Recetas',          'Nueva receta'],
    'recipe-detail':  ['Recetas',          'Detalle de receta'],
    'edit-recipe':    ['Recetas',          'Editar receta'],
    planner:          ['Plan semanal',     'Planificador'],
    'assign-meal':    ['Plan semanal',     'Asignar comida'],
    shopping:         ['Compras',          'Lista de compras'],
    ingredients:      ['Ingredientes',     'Gestión de ingredientes'],
    'new-ingredient': ['Ingredientes',     'Nuevo ingrediente'],
    'edit-ingredient':['Ingredientes',     'Editar ingrediente'],
    settings:         ['Configuración',    'Ajustes'],
  };

  // Estado del usuario en memoria de la página
  let usuarioActual = null;

  // Verifica sesión al cargar — si no hay sesión, redirige al login
  async function verificarSesion() {
    try {
      usuarioActual = await window.API.auth.me();
      return true;
    } catch (e) {
      // 401 ya redirige automáticamente desde api.js
      return false;
    }
  }

  function renderSidebar() {
    const sidebar = document.getElementById('sidebar');
    if (!sidebar) return;

    const groups = [...new Set(navLinks.map(item => item.group))];

    sidebar.innerHTML = `
      <div class="brand">
        <div class="brand__mark">MP</div>
        <div class="brand__text">
          <strong>Meal Planner</strong>
          <span>Organización semanal</span>
        </div>
      </div>

      <nav class="nav">
        ${groups.map(group => `
          <span class="nav__label">${group}</span>
          ${navLinks.filter(item => item.group === group).map(item => `
            <a class="nav__link ${page === item.key ? 'is-active' : ''}" href="${item.href}">
              <span class="nav__icon">${item.icon}</span>
              <span>${item.label}</span>
            </a>
          `).join('')}
        `).join('')}
      </nav>

      <div class="sidebar__meta">
        <span>Usuario activo</span>
        <strong id="sidebar-user">—</strong>
        <button id="logout-btn" class="button button--secondary" style="margin-top: 12px; width: 100%;">
          Cerrar sesión
        </button>
      </div>
    `;

    document.getElementById('logout-btn')?.addEventListener('click', async () => {
      try {
        await window.API.auth.logout();
      } catch (_) {}
      window.location.href = 'login.html';
    });
  }

  function renderTopbar() {
    const topbar = document.getElementById('topbar');
    if (!topbar) return;

    const current = titles[page] || titles.dashboard;
    const fechaHoy = new Date().toLocaleDateString('es-CO', {
      year: 'numeric', month: 'long'
    });

    topbar.innerHTML = `
      <div class="topbar__title">
        <span>${current[0]}</span>
        <strong>${current[1]}</strong>
      </div>
      <div class="topbar__right">
        <div class="topbar__chip" style="text-transform: capitalize;">${fechaHoy}</div>
        <div class="topbar__chip">
          <span class="avatar" id="topbar-avatar">··</span>
          <span id="topbar-username">Mi cuenta</span>
        </div>
      </div>
    `;
  }

  function actualizarUsuarioEnUI() {
    if (!usuarioActual) return;
    const nombre = usuarioActual.nombre || 'Usuario';
    const iniciales = nombre.split(' ').map(p => p[0]).slice(0, 2).join('').toUpperCase();
    const sUser = document.getElementById('sidebar-user');
    const tAvatar = document.getElementById('topbar-avatar');
    const tUser = document.getElementById('topbar-username');
    if (sUser) sUser.textContent = nombre;
    if (tAvatar) tAvatar.textContent = iniciales;
    if (tUser) tUser.textContent = nombre;
  }

  function initModals() {
    document.querySelectorAll('[data-open-modal]').forEach((trigger) => {
      trigger.addEventListener('click', function () {
        const target = document.getElementById(this.dataset.openModal);
        if (target) target.classList.add('is-open');
      });
    });

    document.querySelectorAll('[data-close-modal]').forEach((trigger) => {
      trigger.addEventListener('click', function () {
        const modal = this.closest('.modal');
        if (modal) modal.classList.remove('is-open');
      });
    });

    document.querySelectorAll('.modal').forEach((modal) => {
      modal.addEventListener('click', function (event) {
        if (event.target === modal) modal.classList.remove('is-open');
      });
    });
  }

  // Exponer usuario actual para otras páginas
  window.MealPlan = {
    getUsuario: () => usuarioActual,
    onReady: (callback) => {
      if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', callback);
      } else {
        callback();
      }
    },
  };

  async function init() {
    renderSidebar();
    renderTopbar();
    initModals();

    const sesionOk = await verificarSesion();
    if (sesionOk) {
      actualizarUsuarioEnUI();
      // Disparar evento para que cada página cargue sus datos
      document.dispatchEvent(new CustomEvent('mealplan:ready', { detail: usuarioActual }));
    }
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
  } else {
    init();
  }
})();
