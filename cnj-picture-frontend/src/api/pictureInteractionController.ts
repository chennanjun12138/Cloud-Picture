// @ts-ignore
/* eslint-disable */
import request from '@/request'

/** likePicture POST /api/picture/like */
export async function likePictureUsingPost(
  body: API.PictureLikeRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseBoolean_>('/api/picture/like', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** favoritePicture POST /api/picture/favorite */
export async function favoritePictureUsingPost(
  body: API.PictureFavoriteRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseBoolean_>('/api/picture/favorite', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** getPictureInteractionStatus GET /api/picture/interaction/status */
export async function getPictureInteractionStatusUsingGet(
  params: API.getPictureInteractionStatusUsingGETParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponsePictureInteractionStatus_>('/api/picture/interaction/status', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** listLikePictureVOByPage POST /api/picture/like/list/page/vo */
export async function listLikePictureVoByPageUsingPost(
  body: API.PageRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponsePagePictureVO_>('/api/picture/like/list/page/vo', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** listFavoritePictureVOByPage POST /api/picture/favorite/list/page/vo */
export async function listFavoritePictureVoByPageUsingPost(
  body: API.PageRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponsePagePictureVO_>('/api/picture/favorite/list/page/vo', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}
