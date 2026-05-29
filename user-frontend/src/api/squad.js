import request from '@/utils/request'

export function getSquads() {
  return request({
    url: '/squads',
    method: 'get'
  })
}

export function createSquad(data) {
  return request({
    url: '/squads',
    method: 'post',
    data
  })
}

export function joinSquad(id) {
  return request({
    url: `/squads/${id}/join`,
    method: 'post'
  })
}

export function getSquadDetail(id) {
  return request({
    url: `/squads/${id}`,
    method: 'get'
  })
}

export function quitSquad(id) {
  return request({
    url: `/squads/${id}/quit`,
    method: 'post'
  })
}

export function cancelSquad(id) {
  return request({
    url: `/squads/${id}/cancel`,
    method: 'post'
  })
}
