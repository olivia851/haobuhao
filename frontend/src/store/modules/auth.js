const state = {
  authenticated: false,
  username: ''
}

const mutations = {
  SET_AUTH(state, { authenticated, username }) {
    state.authenticated = authenticated
    state.username = username || ''
  }
}

const actions = {
  login({ commit }, username) {
    commit('SET_AUTH', { authenticated: true, username })
  },
  logout({ commit }) {
    commit('SET_AUTH', { authenticated: false, username: '' })
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}
