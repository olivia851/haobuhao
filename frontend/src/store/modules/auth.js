const state = {
  authenticated: false,
  username: ''
}

const mutations = {
  SET_AUTH(state, { authenticated, username }) {
    state.authenticated = authenticated
    state.username = username || ''
    if (authenticated) {
      sessionStorage.setItem('username', username)
    } else {
      sessionStorage.removeItem('username')
    }
  },
  INIT_AUTH_FROM_STORAGE(state) {
    const username = sessionStorage.getItem('username')
    if (username) {
      state.authenticated = true
      state.username = username
    } else {
      state.authenticated = false
      state.username = ''
    }
  }
}

const actions = {
  login({ commit }, username) {
    commit('SET_AUTH', { authenticated: true, username })
  },
  logout({ commit }) {
    commit('SET_AUTH', { authenticated: false, username: '' })
  },
  initAuth({ commit }) {
    commit('INIT_AUTH_FROM_STORAGE')
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}
