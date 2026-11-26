import { http, adminHttp, downloadExcel } from './http'

export const authApi = {
  register: (data) => http.post('/auth/register', data),
  login: (data) => http.post('/auth/login', data),
  logout: () => http.post('/auth/logout'),
  me: () => http.get('/auth/me'),
  verifySecurity: (data) => http.post('/auth/forgot/verify', data, { silent: true }),
  resetPassword: (data) => http.post('/auth/forgot/reset', data, { silent: true })
}

export const postApi = {
  list: (params) => http.get('/posts', { params }),
  detail: (pid) => http.get(`/posts/${pid}`),
  comments: (pid) => http.get(`/posts/${pid}/comments`),
  create: (data) => http.post('/posts', data),
  update: (pid, data) => http.put(`/posts/${pid}`, data),
  remove: (pid) => http.delete(`/posts/${pid}`),
  addComment: (pid, data) => http.post(`/posts/${pid}/comments`, data),
  deleteComment: (cid) => http.delete(`/comments/${cid}`)
}

export const merchantApi = {
  list: (params) => http.get('/merchants', { params }),
  options: (keyword) => http.get('/merchants/options', { params: { keyword } }),
  detail: (sid) => http.get(`/merchants/${sid}`),
  posts: (sid, params) => http.get(`/merchants/${sid}/posts`, { params })
}

export const meApi = {
  profile: (data) => http.put('/me/profile', data),
  password: (data) => http.put('/me/password', data),
  posts: (params) => http.get('/me/posts', { params }),
  comments: () => http.get('/me/comments')
}

export const uploadApi = {
  upload: (file, isAdmin = false) => {
    const form = new FormData()
    form.append('file', file)
    return (isAdmin ? adminHttp : http).post('/upload', form, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}

export const adminApi = {
  login: (data) => http.post('/admin/auth/login', data),
  stats: () => adminHttp.get('/admin/stats'),
  users: (params) => adminHttp.get('/admin/users', { params }),
  userDetail: (uid) => adminHttp.get(`/admin/users/${uid}`),
  deleteUser: (uid, mode) => adminHttp.delete(`/admin/users/${uid}`, { params: { mode } }),
  merchants: (params) => adminHttp.get('/admin/merchants', { params }),
  merchantDetail: (sid) => adminHttp.get(`/admin/merchants/${sid}`),
  merchantPosts: (sid, params) => adminHttp.get(`/admin/merchants/${sid}/posts`, { params }),
  createMerchant: (data) => adminHttp.post('/admin/merchants', data),
  updateMerchant: (sid, data) => adminHttp.put(`/admin/merchants/${sid}`, data),
  posts: (params) => adminHttp.get('/admin/posts', { params }),
  comments: (params) => adminHttp.get('/admin/comments', { params }),
  deleteComment: (cid) => adminHttp.delete(`/admin/comments/${cid}`),
  deletePost: (pid) => adminHttp.delete(`/admin/posts/${pid}`),
  changePostMerchant: (pid, sid) => adminHttp.put(`/admin/posts/${pid}/merchant`, { sid }),
  unlinkPostMerchant: (pid) => adminHttp.put(`/admin/posts/${pid}/unlink`),
  setPostFeatured: (pid, featured) => adminHttp.put(`/admin/posts/${pid}/featured`, { featured }),
  importImage: (url) => adminHttp.post('/admin/media/import', { url }),
  exportUsers: (keyword) => downloadExcel(`/admin/export/users?keyword=${encodeURIComponent(keyword || '')}`, '矿大外卖用户列表.xlsx'),
  exportPosts: (keyword) => downloadExcel(`/admin/export/posts?keyword=${encodeURIComponent(keyword || '')}`, '矿大外卖帖子列表.xlsx'),
  exportComments: (keyword, pid) => downloadExcel(
    `/admin/export/comments?keyword=${encodeURIComponent(keyword || '')}&pid=${pid || ''}`,
    '矿大外卖评论列表.xlsx'
  )
}
