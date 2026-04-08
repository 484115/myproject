// // store/modules/forum.js
// const state = {
//   categories: [],
//   topics: [],
//   replies: []
// }
//
// const mutations = {
//   SET_CATEGORIES(state, categories) {
//     state.categories = categories
//   },
//   SET_TOPICS(state, topics) {
//     state.topics = topics
//   },
//   ADD_TOPIC(state, topic) {
//     state.topics.unshift(topic)
//   },
//   SET_REPLIES(state, replies) {
//     state.replies = replies
//   },
//   ADD_REPLY(state, reply) {
//     state.replies.push(reply)
//   }
// }
//
// const actions = {
//   fetchCategories({ commit }) {
//     return new Promise((resolve, reject) => {
//       // API调用获取板块
//       getForumCategories().then(response => {
//         commit('SET_CATEGORIES', response.data)
//         resolve()
//       }).catch(error => {
//         reject(error)
//       })
//     })
//   },
//   createTopic({ commit }, topicData) {
//     return new Promise((resolve, reject) => {
//       // API调用创建帖子
//       createForumTopic(topicData).then(response => {
//         commit('ADD_TOPIC', response.data)
//         resolve(response)
//       }).catch(error => {
//         reject(error)
//       })
//     })
//   }
// }
//
// export default {
//   namespaced: true,
//   state,
//   mutations,
//   actions
// }
