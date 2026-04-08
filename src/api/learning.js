import request from '@/utils/request'; // 假设你已有封装好的 axios 实例

export function fetchNotes(keyword = '') {
  return request({
    url: '/notes/list',
    method: 'get',
    params: { keyword }
  });
}

export function saveNote(data) {
  return request({
    url: '/notes/save',
    method: 'post',
    data
  });
}

export function deleteNote(id) {
  return request({
    url: `/notes/delete/${id}`,
    method: 'delete'
  });
}
// === 新增：更新记录的 API ===
export function updateNote(data) {
  return request({
    url: `/notes/update`, // 请根据你的实际后端路由修改
    method: 'put',        // 或者 'post'
    data
  });
}