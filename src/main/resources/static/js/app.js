const API_BASE = '';
const STORAGE_KEYS = {
  token: 'gymlog.token',
  email: 'gymlog.email',
  filterDate: 'gymlog.filterDate',
};

const state = {
  token: localStorage.getItem(STORAGE_KEYS.token) || '',
  email: localStorage.getItem(STORAGE_KEYS.email) || '',
  currentUser: null,
  workouts: [],
  filterDate: localStorage.getItem(STORAGE_KEYS.filterDate) || '',
  activeDashboardTab: 'workouts',
  authMode: 'login',
  modalType: null,
  modalItem: null,
};

const dom = {};

document.addEventListener('DOMContentLoaded', init);

function init() {
  cacheDom();
  bindEvents();
  applyDefaultDate();
  setAuthMode('login');
  if (state.token && state.email) {
    bootstrapSession();
    return;
  }
  showAuthView();
}

function cacheDom() {
  Object.assign(dom, {
    authView: document.getElementById('authView'),
    dashboardView: document.getElementById('dashboardView'),
    authMessage: document.getElementById('authMessage'),
    dashboardMessage: document.getElementById('dashboardMessage'),
    loginTab: document.getElementById('loginTab'),
    registerTab: document.getElementById('registerTab'),
    loginForm: document.getElementById('loginForm'),
    registerForm: document.getElementById('registerForm'),
    logoutButton: document.getElementById('logoutButton'),
    workoutsTab: document.getElementById('workoutsTab'),
    profileTab: document.getElementById('profileTab'),
    workoutsView: document.getElementById('workoutsView'),
    profileView: document.getElementById('profileView'),
    dashboardTitle: document.getElementById('dashboardTitle'),
    dashboardSubtitle: document.getElementById('dashboardSubtitle'),
    currentProfileUsername: document.getElementById('currentProfileUsername'),
    currentProfileEmail: document.getElementById('currentProfileEmail'),
    currentProfileId: document.getElementById('currentProfileId'),
    editProfileButton: document.getElementById('editProfileButton'),
    totalWorkouts: document.getElementById('totalWorkouts'),
    selectedUserName: document.getElementById('selectedUserName'),
    trainingMinutes: document.getElementById('trainingMinutes'),
    latestWorkoutDate: document.getElementById('latestWorkoutDate'),
    workoutDateFilter: document.getElementById('workoutDateFilter'),
    refreshButton: document.getElementById('refreshButton'),
    clearFilterButton: document.getElementById('clearFilterButton'),
    workoutScope: document.getElementById('workoutScope'),
    workoutForm: document.getElementById('workoutForm'),
    workoutList: document.getElementById('workoutList'),
    modal: document.getElementById('modal'),
    modalLabel: document.getElementById('modalLabel'),
    modalTitle: document.getElementById('modalTitle'),
    modalForm: document.getElementById('modalForm'),
    modalFields: document.getElementById('modalFields'),
    closeModalButton: document.getElementById('closeModalButton'),
    workoutFieldsTemplate: document.getElementById('workoutFieldsTemplate'),
    userFieldsTemplate: document.getElementById('userFieldsTemplate'),
  });
}

function bindEvents() {
  dom.loginTab.addEventListener('click', () => setAuthMode('login'));
  dom.registerTab.addEventListener('click', () => setAuthMode('register'));

  dom.loginForm.addEventListener('submit', handleLoginSubmit);
  dom.registerForm.addEventListener('submit', handleRegisterSubmit);
  dom.logoutButton.addEventListener('click', logout);
  dom.workoutsTab.addEventListener('click', () => setDashboardTab('workouts'));
  dom.profileTab.addEventListener('click', () => setDashboardTab('profile'));
  dom.refreshButton.addEventListener('click', refreshData);
  dom.clearFilterButton.addEventListener('click', clearFilter);
  dom.editProfileButton.addEventListener('click', handleEditProfile);
  dom.workoutDateFilter.addEventListener('change', handleFilterChange);
  dom.workoutForm.addEventListener('submit', handleWorkoutCreateSubmit);
  dom.workoutList.addEventListener('click', handleWorkoutListClick);
  dom.modalForm.addEventListener('submit', handleModalSubmit);
  dom.closeModalButton.addEventListener('click', closeModal);
  dom.modal.addEventListener('click', handleModalBackdropClick);
}

function setAuthMode(mode) {
  state.authMode = mode;
  dom.loginTab.classList.toggle('active', mode === 'login');
  dom.registerTab.classList.toggle('active', mode === 'register');
  dom.loginForm.classList.toggle('hidden', mode !== 'login');
  dom.registerForm.classList.toggle('hidden', mode !== 'register');
  setMessage(dom.authMessage, mode === 'login' ? 'Enter your credentials to continue.' : 'Create a new account to start logging workouts.', 'info');
}

function showAuthView() {
  dom.authView.classList.remove('hidden');
  dom.dashboardView.classList.add('hidden');
}

function showDashboardView() {
  dom.authView.classList.add('hidden');
  dom.dashboardView.classList.remove('hidden');
}

function setDashboardTab(tab) {
  state.activeDashboardTab = tab;
  dom.workoutsTab.classList.toggle('active', tab === 'workouts');
  dom.profileTab.classList.toggle('active', tab === 'profile');
  dom.workoutsView.classList.toggle('hidden', tab !== 'workouts');
  dom.profileView.classList.toggle('hidden', tab !== 'profile');
}

function applyDefaultDate() {
  if (!state.filterDate) {
    state.filterDate = '';
  }
  dom.workoutDateFilter.value = state.filterDate;
  const today = new Date().toISOString().slice(0, 10);
  if (!dom.workoutForm.workoutDate.value) {
    dom.workoutForm.workoutDate.value = today;
  }
}

function setMessage(target, message, tone = 'info') {
  if (!target) {
    return;
  }
  target.textContent = message || '';
  target.dataset.tone = tone;
  target.classList.toggle('visible', Boolean(message));
}

function clearMessage(target) {
  setMessage(target, '', 'info');
}

function getErrorMessage(payload, fallback) {
  if (!payload) {
    return fallback;
  }
  if (typeof payload === 'string' && payload.trim()) {
    return payload;
  }
  if (typeof payload.message === 'string' && payload.message.trim()) {
    return payload.message;
  }
  if (typeof payload.error === 'string' && payload.error.trim()) {
    return payload.error;
  }
  return fallback;
}

async function api(path, options = {}) {
  const headers = new Headers(options.headers || {});
  if (!headers.has('Accept')) {
    headers.set('Accept', 'application/json');
  }
  if (state.token) {
    headers.set('Authorization', `Bearer ${state.token}`);
  }
  if (options.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }

  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
  });

  const contentType = response.headers.get('content-type') || '';
  let payload = null;
  if (response.status !== 204) {
    if (contentType.includes('application/json')) {
      payload = await response.json();
    } else {
      const text = await response.text();
      payload = text ? text : null;
    }
  }

  if (!response.ok) {
    throw new Error(getErrorMessage(payload, `Request failed with status ${response.status}`));
  }

  return payload;
}

async function handleLoginSubmit(event) {
  event.preventDefault();
  setMessage(dom.authMessage, 'Signing in...', 'info');
  const formData = new FormData(dom.loginForm);
  const payload = Object.fromEntries(formData.entries());

  try {
    const result = await api('/auth/login', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
    state.token = result.token;
    state.email = payload.email;
    persistSession();
    await bootstrapSession();
  } catch (error) {
    setMessage(dom.authMessage, error.message, 'error');
  }
}

async function handleRegisterSubmit(event) {
  event.preventDefault();
  setMessage(dom.authMessage, 'Creating account...', 'info');
  const formData = new FormData(dom.registerForm);
  const payload = Object.fromEntries(formData.entries());

  try {
    await api('/auth/register', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
    dom.registerForm.reset();
    setAuthMode('login');
    setMessage(dom.authMessage, 'Account created. You can log in now.', 'success');
  } catch (error) {
    setMessage(dom.authMessage, error.message, 'error');
  }
}

async function bootstrapSession() {
  showDashboardView();
  setDashboardTab('workouts');
  setMessage(dom.dashboardMessage, 'Loading your workspace...', 'info');

  try {
    await refreshData({ quiet: true });
    setMessage(dom.dashboardMessage, `Signed in as ${state.currentUser.username}.`, 'success');
  } catch (error) {
    logout(true);
    setMessage(dom.authMessage, error.message, 'error');
    showAuthView();
  }
}

async function refreshData(options = {}) {
  const quiet = Boolean(options.quiet);
  if (!quiet) {
    setMessage(dom.dashboardMessage, 'Refreshing data...', 'info');
  }

  state.currentUser = await api('/api/users/me');
  if (state.email !== state.currentUser.email) {
    state.email = state.currentUser.email;
    persistSession();
  }
  state.workouts = await loadWorkoutsForCurrentUser();
  renderDashboard();

  if (!quiet) {
    setMessage(dom.dashboardMessage, 'Data refreshed.', 'success');
  }
}

async function loadWorkoutsForCurrentUser() {
  if (!state.currentUser) {
    return [];
  }
  if (state.filterDate) {
    return await api(`/api/users/me/workouts/day?workoutDate=${encodeURIComponent(state.filterDate)}`);
  }
  return await api('/api/users/me/workouts');
}

function renderDashboard() {
  renderStats();
  renderWorkouts();
  renderProfileCard();
  dom.dashboardTitle.textContent = state.currentUser
    ? `Welcome back, ${state.currentUser.username}`
    : 'Your training workspace';
  dom.dashboardSubtitle.textContent = state.currentUser
    ? `Viewing workouts for ${state.currentUser.username}.`
    : 'No user selected.';
  dom.workoutScope.textContent = state.currentUser ? `Profile: ${state.currentUser.username}` : 'No profile loaded';
}

function renderStats() {
  dom.totalWorkouts.textContent = String(state.workouts.length);
  dom.trainingMinutes.textContent = String(state.workouts.reduce((sum, workout) => sum + Number(workout.durationMinutes || 0), 0));
  dom.selectedUserName.textContent = state.currentUser?.username || '-';

  if (!state.workouts.length) {
    dom.latestWorkoutDate.textContent = '-';
    return;
  }

  const latest = [...state.workouts].sort((left, right) => String(right.workoutDate).localeCompare(String(left.workoutDate)))[0];
  dom.latestWorkoutDate.textContent = formatDate(latest.workoutDate);
}

function renderProfileCard() {
  if (!dom.currentProfileUsername || !dom.currentProfileEmail || !dom.currentProfileId) {
    return;
  }
  dom.currentProfileUsername.textContent = state.currentUser?.username || '-';
  dom.currentProfileEmail.textContent = state.currentUser?.email || '-';
  dom.currentProfileId.textContent = state.currentUser ? `#${state.currentUser.id}` : '-';
  if (!dom.workoutForm.workoutDate.value) {
    dom.workoutForm.workoutDate.value = new Date().toISOString().slice(0, 10);
  }
}

function renderWorkouts() {
  if (!state.workouts.length) {
    dom.workoutList.innerHTML = `
      <div class="empty-state">
        <strong>No workouts yet.</strong>
        <p>Use the form above to add the first session for this user.</p>
      </div>
    `;
    return;
  }

  dom.workoutList.innerHTML = state.workouts
    .map((workout) => {
      const description = workout.workoutDescription ? escapeHtml(workout.workoutDescription) : 'No description provided.';
      return `
        <article class="entity-card" data-id="${workout.id}">
          <div class="entity-copy">
            <div class="entity-head">
              <strong>${escapeHtml(workout.workoutType)}</strong>
              <span class="entity-pill">#${workout.id}</span>
            </div>
            <p>${description}</p>
            <div class="entity-meta">
              <span>${formatDate(workout.workoutDate)}</span>
              <span>${workout.durationMinutes} min</span>
              <span>Profile ${workout.userId}</span>
            </div>
          </div>
          <div class="entity-actions">
            <button class="small-button" data-action="edit-workout" data-id="${workout.id}" type="button">Edit</button>
            <button class="small-button danger" data-action="delete-workout" data-id="${workout.id}" type="button">Delete</button>
          </div>
        </article>
      `;
    })
    .join('');
}

function handleEditProfile() {
  if (!state.currentUser) {
    return;
  }
  setDashboardTab('profile');
  openModal('user', state.currentUser);
}

async function handleWorkoutCreateSubmit(event) {
  event.preventDefault();
  if (!state.currentUser) {
    setMessage(dom.dashboardMessage, 'No active profile loaded.', 'error');
    return;
  }

  const formData = new FormData(dom.workoutForm);
  const payload = {
    workoutType: formData.get('workoutType'),
    workoutDescription: formData.get('workoutDescription'),
    workoutDate: formData.get('workoutDate'),
    durationMinutes: Number(formData.get('durationMinutes')),
  };

  try {
    await api('/api/workouts', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
    dom.workoutForm.reset();
    dom.workoutForm.workoutDate.value = new Date().toISOString().slice(0, 10);
    await refreshData({ quiet: true });
    setMessage(dom.dashboardMessage, 'Workout created.', 'success');
  } catch (error) {
    setMessage(dom.dashboardMessage, error.message, 'error');
  }
}

function handleWorkoutListClick(event) {
  const button = event.target.closest('button[data-action]');
  if (!button) {
    return;
  }

  const id = Number(button.dataset.id);
  const workout = state.workouts.find((item) => item.id === id);
  if (!workout) {
    return;
  }

  if (button.dataset.action === 'edit-workout') {
    openModal('workout', workout);
    return;
  }
  if (button.dataset.action === 'delete-workout') {
    deleteWorkout(workout);
  }
}

async function handleFilterChange(event) {
  state.filterDate = event.target.value;
  persistFilterDate();
  await refreshData({ quiet: true });
}

async function clearFilter() {
  state.filterDate = '';
  persistFilterDate();
  dom.workoutDateFilter.value = '';
  await refreshData({ quiet: true });
}

function getSelectedUser() {
  return state.currentUser;
}

async function deleteWorkout(workout) {
  const confirmed = window.confirm(`Delete workout #${workout.id}?`);
  if (!confirmed) {
    return;
  }

  try {
    await api(`/workouts/${workout.id}`, { method: 'DELETE' });
    await refreshData({ quiet: true });
    setMessage(dom.dashboardMessage, 'Workout deleted.', 'success');
  } catch (error) {
    setMessage(dom.dashboardMessage, error.message, 'error');
  }
}

function openModal(type, item) {
  state.modalType = type;
  state.modalItem = item;
  dom.modalFields.innerHTML = '';

  if (type === 'workout') {
    dom.modalLabel.textContent = 'Workout editor';
    dom.modalTitle.textContent = `Edit workout #${item.id}`;
    const fragment = dom.workoutFieldsTemplate.content.cloneNode(true);
    dom.modalFields.appendChild(fragment);

    dom.modalFields.querySelector('input[name="workoutType"]').value = item.workoutType || '';
    dom.modalFields.querySelector('input[name="workoutDate"]').value = item.workoutDate || '';
    dom.modalFields.querySelector('input[name="durationMinutes"]').value = item.durationMinutes || '';
    dom.modalFields.querySelector('textarea[name="workoutDescription"]').value = item.workoutDescription || '';
  } else if (type === 'user') {
    dom.modalLabel.textContent = 'Profile editor';
    dom.modalTitle.textContent = `Edit profile #${item.id}`;
    const fragment = dom.userFieldsTemplate.content.cloneNode(true);
    dom.modalFields.appendChild(fragment);

    dom.modalFields.querySelector('input[name="username"]').value = item.username || '';
    dom.modalFields.querySelector('input[name="email"]').value = item.email || '';
  }

  dom.modal.classList.remove('hidden');
  dom.modal.setAttribute('aria-hidden', 'false');
}

function closeModal() {
  state.modalType = null;
  state.modalItem = null;
  dom.modal.classList.add('hidden');
  dom.modal.setAttribute('aria-hidden', 'true');
}

function handleModalBackdropClick(event) {
  if (event.target.dataset.closeModal === 'true') {
    closeModal();
  }
}

async function handleModalSubmit(event) {
  event.preventDefault();

  if (!state.modalType || !state.modalItem) {
    return;
  }

  try {
    if (state.modalType === 'workout') {
      const payload = {
        workoutType: dom.modalFields.querySelector('input[name="workoutType"]').value,
        workoutDescription: dom.modalFields.querySelector('textarea[name="workoutDescription"]').value,
        workoutDate: dom.modalFields.querySelector('input[name="workoutDate"]').value,
        durationMinutes: Number(dom.modalFields.querySelector('input[name="durationMinutes"]').value),
      };
      await api(`/api/workouts/${state.modalItem.id}`, {
        method: 'PUT',
        body: JSON.stringify(payload),
      });
      closeModal();
      await refreshData({ quiet: true });
      setMessage(dom.dashboardMessage, 'Workout updated.', 'success');
      return;
    }

    if (state.modalType === 'user') {
      const payload = {
        username: dom.modalFields.querySelector('input[name="username"]').value,
        email: dom.modalFields.querySelector('input[name="email"]').value,
      };
      await api('/api/users/me', {
        method: 'PUT',
        body: JSON.stringify(payload),
      });
      closeModal();
      state.email = payload.email;
      persistSession();
      await refreshData({ quiet: true });
      setMessage(dom.dashboardMessage, 'User updated.', 'success');
    }
  } catch (error) {
    setMessage(dom.dashboardMessage, error.message, 'error');
  }
}

function logout(silent = false) {
  state.token = '';
  state.email = '';
  state.currentUser = null;
  state.workouts = [];
  state.filterDate = '';
  localStorage.removeItem(STORAGE_KEYS.token);
  localStorage.removeItem(STORAGE_KEYS.email);
  localStorage.removeItem(STORAGE_KEYS.filterDate);
  dom.loginForm.reset();
  dom.registerForm.reset();
  dom.workoutForm.reset();
  applyDefaultDate();
  showAuthView();
  setAuthMode('login');
  if (!silent) {
    setMessage(dom.authMessage, 'You have been logged out.', 'success');
  }
}

function persistSession() {
  localStorage.setItem(STORAGE_KEYS.token, state.token);
  localStorage.setItem(STORAGE_KEYS.email, state.email);
}

function persistFilterDate() {
  if (state.filterDate) {
    localStorage.setItem(STORAGE_KEYS.filterDate, state.filterDate);
  } else {
    localStorage.removeItem(STORAGE_KEYS.filterDate);
  }
}

function formatDate(value) {
  if (!value) {
    return '-';
  }
  const parsed = new Date(`${value}T00:00:00`);
  if (Number.isNaN(parsed.getTime())) {
    return value;
  }
  return new Intl.DateTimeFormat('uk-UA', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  }).format(parsed);
}

function escapeHtml(value) {
  return String(value)
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#39;');
}
