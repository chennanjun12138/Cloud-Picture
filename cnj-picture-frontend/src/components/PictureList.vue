<template>
  <div class="picture-list">
    <!-- 图片列表 -->
    <a-list
      :grid="{ gutter: 16, xs: 1, sm: 2, md: 3, lg: 4, xl: 5, xxl: 6 }"
      :data-source="dataList"
      :loading="loading"
    >
      <template #renderItem="{ item: picture }">
        <a-list-item style="padding: 0">
          <!-- 单张图片 -->
          <a-card hoverable @click="doClickPicture(picture)">
            <template #cover>
              <img
                :alt="picture.name"
                :src="picture.thumbnailUrl ?? picture.url"
                style="height: 180px; object-fit: cover"
              />
            </template>
            <a-card-meta :title="picture.name">
              <template #description>
                <a-flex>
                  <a-tag color="green">
                    {{ picture.category ?? '默认' }}
                  </a-tag>
                  <a-tag v-for="tag in picture.tags" :key="tag">
                    {{ tag }}
                  </a-tag>
                </a-flex>
              </template>
            </a-card-meta>
            <div
              v-if="showInteraction"
              class="picture-interaction"
              @click="$event.stopPropagation()"
            >
              <span class="picture-stat" title="浏览量">
                <EyeOutlined />
                {{ picture.viewCount ?? 0 }}
              </span>
              <span class="picture-stat" title="下载量">
                <DownloadOutlined />
                {{ picture.downloadCount ?? 0 }}
              </span>
              <template v-if="picture.spaceId == null">
              <a-button
                type="text"
                size="small"
                class="interaction-button"
                :class="{ 'is-active': picture.hasLiked }"
                :disabled="isInteractionPending(picture.id)"
                title="点赞"
                @click.stop="doInteraction(picture, 'like')"
              >
                <template #icon>
                  <LikeFilled v-if="picture.hasLiked" />
                  <LikeOutlined v-else />
                </template>
                {{ picture.likeCount ?? 0 }}
              </a-button>
              <a-button
                type="text"
                size="small"
                class="interaction-button favorite-button"
                :class="{ 'is-active': picture.hasFavorited }"
                :disabled="isInteractionPending(picture.id)"
                title="收藏"
                @click.stop="doInteraction(picture, 'favorite')"
              >
                <template #icon>
                  <StarFilled v-if="picture.hasFavorited" />
                  <StarOutlined v-else />
                </template>
                {{ picture.favoriteCount ?? 0 }}
              </a-button>
              </template>
            </div>
            <template v-if="showOp" #actions>
              <search-outlined @click="(e) => doSearch(picture, e)" />
              <share-alt-outlined @click="(e) => doShare(picture, e)" />
              <edit-outlined v-if="canEdit" @click="(e) => doEdit(picture, e)" />
              <delete-outlined v-if="canDelete" @click="(e) => doDelete(picture, e)" />
            </template>
          </a-card>
        </a-list-item>
      </template>
    </a-list>
    <ShareModal ref="shareModalRef" title="分享图片" :link="shareLink" />
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import {
  DeleteOutlined,
  DownloadOutlined,
  EditOutlined,
  EyeOutlined,
  LikeFilled,
  LikeOutlined,
  SearchOutlined,
  ShareAltOutlined,
  StarFilled,
  StarOutlined,
} from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import { deletePictureUsingPost } from '@/api/pictureController'
import {
  favoritePictureUsingPost,
  likePictureUsingPost,
} from '@/api/pictureInteractionController'
import ShareModal from '@/components/ShareModal.vue'
import { ref } from 'vue'

interface Props {
  dataList?: API.PictureVO[]
  loading?: boolean
  showOp?: boolean
  showInteraction?: boolean
  canEdit?: boolean
  canDelete?: boolean
  onReload?: () => void
}

const props = withDefaults(defineProps<Props>(), {
  dataList: () => [],
  loading: false,
  showOp: false,
  showInteraction: false,
  canEdit: false,
  canDelete: false,
})

const router = useRouter()
// 跳转至图片详情页
const doClickPicture = (picture: API.PictureVO) => {
  router.push({
    path: `/picture/${picture.id}`,
  })
}

// 搜索
const doSearch = (picture: API.PictureVO, e: Event) => {
  // 阻止冒泡
  e.stopPropagation()
  // 打开新的页面
  window.open(`/search_picture?pictureId=${picture.id}`)
}
// 编辑
const doEdit = (picture: API.PictureVO, e: Event) => {
  // 阻止冒泡
  e.stopPropagation()
  // 跳转时一定要携带 spaceId
  router.push({
    path: '/add_picture',
    query: {
      id: picture.id,
      spaceId: picture.spaceId,
    },
  })
}

// 删除数据
const doDelete = async (picture: API.PictureVO, e: Event) => {
  // 阻止冒泡
  e.stopPropagation()
  const id = picture.id
  if (!id) {
    return
  }
  const res = await deletePictureUsingPost({ id })
  if (res.data.code === 0) {
    message.success('删除成功')
    //让外层刷新
    props.onReload?.()
  } else {
    message.error('删除失败')
  }
}
type InteractionType = 'like' | 'favorite'

// 同一张图片的点赞、收藏请求处理期间禁止重复操作
const interactionPending = ref<Set<number>>(new Set())
const isInteractionPending = (pictureId?: number) => {
  return pictureId !== undefined && interactionPending.value.has(pictureId)
}

const doInteraction = async (picture: API.PictureVO, type: InteractionType) => {
  const pictureId = picture.id
  if (pictureId === undefined || isInteractionPending(pictureId)) {
    return
  }

  const previousActive = type === 'like' ? picture.hasLiked : picture.hasFavorited
  const previousCount = type === 'like' ? picture.likeCount : picture.favoriteCount
  const nextActive = !(previousActive ?? false)
  const nextCount = Math.max(0, (previousCount ?? 0) + (nextActive ? 1 : -1))

  interactionPending.value = new Set(interactionPending.value).add(pictureId)
  // 乐观更新
  if (type === 'like') {
    picture.hasLiked = nextActive
    picture.likeCount = nextCount
  } else {
    picture.hasFavorited = nextActive
    picture.favoriteCount = nextCount
  }

  try {
    const res =
      type === 'like'
        ? await likePictureUsingPost({ pictureId, liked: nextActive })
        : await favoritePictureUsingPost({ pictureId, favorite: nextActive })
    if (res.data.code !== 0 || res.data.data !== nextActive) {
      throw new Error(res.data.message || '服务器操作失败')
    }
    // 我的点赞/收藏列表在取消后刷新，移除已取消的图片
    if (!nextActive) {
      props.onReload?.()
    }
  } catch (error: unknown) {
    // 请求失败时回滚
    if (type === 'like') {
      picture.hasLiked = previousActive
      picture.likeCount = previousCount
    } else {
      picture.hasFavorited = previousActive
      picture.favoriteCount = previousCount
    }
    const errorMessage = error instanceof Error ? error.message : '未知错误'
    message.error(`${type === 'like' ? '点赞' : '收藏'}失败：${errorMessage}`)
  } finally {
    const nextPending = new Set(interactionPending.value)
    nextPending.delete(pictureId)
    interactionPending.value = nextPending
  }
}

// 分享弹窗引用
const shareModalRef = ref()
// 分享链接
const shareLink = ref('')

// 分享
const doShare = (picture: API.PictureVO, e: Event) => {
  e.stopPropagation()
  shareLink.value = `${window.location.protocol}//${window.location.host}/picture/${picture.id}`
  if (shareModalRef.value) {
    shareModalRef.value.openModal()
  }
}
</script>

<style scoped>
.picture-interaction {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px 0;
}

.picture-stat {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: rgb(0 0 0 / 45%);
  font-size: 13px;
}

.interaction-button.is-active {
  color: #1677ff;
  background: #e6f4ff;
}

.favorite-button.is-active {
  color: #fa8c16;
  background: #fff7e6;
}
</style>
