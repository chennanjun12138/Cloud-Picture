<template>
  <div id="pictureDetailPage">
    <a-row :gutter="[16, 16]">
      <!-- 图片展示区 -->
      <a-col :sm="24" :md="16" :xl="18">
        <a-card title="图片预览">
          <a-image style="max-height: 600px; object-fit: contain" :src="picture.url" />
        </a-card>
      </a-col>
      <!-- 图片信息区 -->
      <a-col :sm="24" :md="8" :xl="6">
        <a-card title="图片信息">
          <a-descriptions :column="1">
            <a-descriptions-item label="作者">
              <a-space>
                <a-avatar :size="24" :src="picture.user?.userAvatar" />
                <div>{{ picture.user?.userName }}</div>
              </a-space>
            </a-descriptions-item>
            <a-descriptions-item label="名称">
              {{ picture.name ?? '未命名' }}
            </a-descriptions-item>
            <a-descriptions-item label="简介">
              {{ picture.introduction ?? '-' }}
            </a-descriptions-item>
            <a-descriptions-item label="分类">
              {{ picture.category ?? '默认' }}
            </a-descriptions-item>
            <a-descriptions-item label="标签">
              <a-tag v-for="tag in picture.tags" :key="tag">
                {{ tag }}
              </a-tag>
            </a-descriptions-item>
            <a-descriptions-item label="格式">
              {{ picture.picFormat ?? '-' }}
            </a-descriptions-item>
            <a-descriptions-item label="宽度">
              {{ picture.picWidth ?? '-' }}
            </a-descriptions-item>
            <a-descriptions-item label="高度">
              {{ picture.picHeight ?? '-' }}
            </a-descriptions-item>
            <a-descriptions-item label="宽高比">
              {{ picture.picScale ?? '-' }}
            </a-descriptions-item>
            <a-descriptions-item label="大小">
              {{ formatSize(picture.picSize) }}
            </a-descriptions-item>
            <a-descriptions-item label="浏览量">
              {{ picture.viewCount ?? 0 }}
            </a-descriptions-item>
            <a-descriptions-item label="下载量">
              {{ picture.downloadCount ?? 0 }}
            </a-descriptions-item>
            <a-descriptions-item label="主色调">
              <a-space>
                {{ picture.picColor ?? '-' }}
                <div
                  v-if="picture.picColor"
                  :style="{
                    width: '16px',
                    height: '16px',
                    backgroundColor: toHexColor(picture.picColor),
                  }"
                />
              </a-space>
            </a-descriptions-item>
          </a-descriptions>
          <!-- 图片操作 -->
          <a-space wrap>
            <template v-if="picture.id && picture.spaceId == null">
              <a-button
                class="interaction-button"
                :class="{ 'like-active': picture.hasLiked }"
                :loading="likeLoading"
                :disabled="favoriteLoading"
                @click="() => doInteraction('like')"
              >
                <template #icon>
                  <LikeFilled v-if="picture.hasLiked" />
                  <LikeOutlined v-else />
                </template>
                点赞 {{ picture.likeCount ?? 0 }}
              </a-button>
              <a-button
                class="interaction-button"
                :class="{ 'favorite-active': picture.hasFavorited }"
                :loading="favoriteLoading"
                :disabled="likeLoading"
                @click="() => doInteraction('favorite')"
              >
                <template #icon>
                  <StarFilled v-if="picture.hasFavorited" />
                  <StarOutlined v-else />
                </template>
                收藏 {{ picture.favoriteCount ?? 0 }}
              </a-button>
            </template>
            <a-button type="primary" :loading="downloadLoading" @click="doDownload">
              免费下载
              <template #icon>
                <DownloadOutlined />
              </template>
            </a-button>
            <a-button
              :icon="h(ShareAltOutlined)"
              type="primary"
              ghost
              @click="doShare"
            >
              分享
            </a-button>
            <a-button v-if="canEdit" :icon="h(EditOutlined)" type="default" @click="doEdit">
              编辑
            </a-button>
            <a-button v-if="canDelete" :icon="h(DeleteOutlined)" danger @click="doDelete">
              删除
            </a-button>
          </a-space>
        </a-card>
      </a-col>
    </a-row>
    <ShareModal ref="shareModalRef" title="分享图片" :link="shareLink" />
  </div>
</template>

<script setup lang="ts">
import { computed, h, onMounted, ref } from 'vue'
import { message } from 'ant-design-vue'
import {
  deletePictureUsingPost,
  downloadPictureUsingGet,
  getPictureVoByIdUsingGet,
} from '@/api/pictureController'
import {
  favoritePictureUsingPost,
  getPictureInteractionStatusUsingGet,
  likePictureUsingPost,
} from '@/api/pictureInteractionController'
import { downloadImage, formatSize, toHexColor } from '@/utils'
import {
  DeleteOutlined,
  DownloadOutlined,
  EditOutlined,
  LikeFilled,
  LikeOutlined,
  ShareAltOutlined,
  StarFilled,
  StarOutlined,
} from '@ant-design/icons-vue'
import { useLoginUserStore } from '@/stores/useLoginUserStore'
import { useRouter } from 'vue-router'
import ShareModal from '@/components/ShareModal.vue'
import { SPACE_PERMISSION_ENUM } from '@/constants/space'
const props = defineProps<{
  id: string | number
}>()
const picture = ref<API.PictureVO>({})
const loginUserStore = useLoginUserStore()
const likeLoading = ref(false)
const favoriteLoading = ref(false)
const downloadLoading = ref(false)

// 通用权限检查函数
function createPermissionChecker(permission: string) {
  return computed(() => {
    return (picture.value.permissionList ?? []).includes(permission)
  })
}

// 定义权限检查
const canEdit = createPermissionChecker(SPACE_PERMISSION_ENUM.PICTURE_EDIT)
const canDelete = createPermissionChecker(SPACE_PERMISSION_ENUM.PICTURE_DELETE)


const router = useRouter()
// 编辑
const doEdit = () => {
  router.push({
    path: '/add_picture',
    query: {
      id: picture.value.id,
      spaceId: picture.value.spaceId,
    },
  })
}

// 删除
const doDelete = async () => {
  const id = picture.value.id
  if (!id) {
    return
  }
  const res = await deletePictureUsingPost({ id })
  if (res.data.code === 0) {
    message.success('删除成功')
  } else {
    message.error('删除失败')
  }
}
// 通过后端完成权限校验和 COS 下载，成功接收文件后更新展示计数
const doDownload = async () => {
  const pictureId = picture.value.id
  if (pictureId === undefined || downloadLoading.value) {
    return
  }
  downloadLoading.value = true
  try {
    const res = await downloadPictureUsingGet({ id: pictureId })
    const blob = res.data
    if (blob.type.includes('application/json')) {
      const error = JSON.parse(await blob.text())
      throw new Error(error.message || '下载失败')
    }
    const fileName = `${picture.value.name || `picture-${pictureId}`}.${picture.value.picFormat || 'jpg'}`
    downloadImage(blob, fileName)
    if (res.headers['x-download-counted'] === 'true') {
      picture.value.downloadCount = (picture.value.downloadCount ?? 0) + 1
    }
    message.success('下载成功')
  } catch (error: unknown) {
    const errorMessage = error instanceof Error ? error.message : '未知错误'
    message.error('下载失败：' + errorMessage)
  } finally {
    downloadLoading.value = false
  }
}

type InteractionType = 'like' | 'favorite'

// 点赞、收藏乐观更新，失败时恢复原状态
const doInteraction = async (type: InteractionType) => {
  const pictureId = picture.value.id
  const loading = type === 'like' ? likeLoading : favoriteLoading
  if (pictureId === undefined || loading.value || likeLoading.value || favoriteLoading.value) {
    return
  }

  const previousActive =
    type === 'like' ? picture.value.hasLiked : picture.value.hasFavorited
  const previousCount = type === 'like' ? picture.value.likeCount : picture.value.favoriteCount
  const nextActive = !(previousActive ?? false)
  const nextCount = Math.max(0, (previousCount ?? 0) + (nextActive ? 1 : -1))

  loading.value = true
  if (type === 'like') {
    picture.value.hasLiked = nextActive
    picture.value.likeCount = nextCount
  } else {
    picture.value.hasFavorited = nextActive
    picture.value.favoriteCount = nextCount
  }

  try {
    const res =
      type === 'like'
        ? await likePictureUsingPost({ pictureId, liked: nextActive })
        : await favoritePictureUsingPost({ pictureId, favorite: nextActive })
    if (res.data.code !== 0 || res.data.data !== nextActive) {
      throw new Error(res.data.message || '服务器操作失败')
    }
  } catch (error: unknown) {
    if (type === 'like') {
      picture.value.hasLiked = previousActive
      picture.value.likeCount = previousCount
    } else {
      picture.value.hasFavorited = previousActive
      picture.value.favoriteCount = previousCount
    }
    const errorMessage = error instanceof Error ? error.message : '未知错误'
    message.error(`${type === 'like' ? '点赞' : '收藏'}失败：${errorMessage}`)
  } finally {
    loading.value = false
  }
}

// 获取公共图片的互动状态
const fetchPictureInteractionStatus = async (pictureId: number) => {
  try {
    const res = await getPictureInteractionStatusUsingGet({ pictureId })
    if (res.data.code === 0 && res.data.data) {
      picture.value = {
        ...picture.value,
        ...res.data.data,
      }
    } else {
      message.error('获取图片互动状态失败，' + res.data.message)
    }
  } catch (error: unknown) {
    const errorMessage = error instanceof Error ? error.message : '未知错误'
    message.error('获取图片互动状态失败：' + errorMessage)
  }
}

// 获取图片详情
const fetchPictureDetail = async () => {
  try {
    // 雪花 ID 超出 JavaScript 安全整数范围，必须按字符串传递，避免精度丢失
    const pictureId = String(props.id ?? '')
    if (!/^[1-9]\d*$/.test(pictureId)) {
      message.error('图片 id 无效')
      return
    }
    const res = await getPictureVoByIdUsingGet({
      id: pictureId,
    })
    if (res.data.code === 0 && res.data.data) {
      picture.value = res.data.data
      if (picture.value.id !== undefined && picture.value.spaceId == null) {
        await fetchPictureInteractionStatus(picture.value.id)
      }
    } else {
      message.error('获取图片详情失败，' + res.data.message)
    }
  } catch (e: any) {
    message.error('获取图片详情失败：' + e.message)
  }
}
// ----- 分享操作 ----
const shareModalRef = ref()
// 分享链接
const shareLink = ref('')
// 分享
const doShare = () => {

  shareLink.value = `${window.location.protocol}//${window.location.host}/picture/${picture.value.id}`
  if (shareModalRef.value) {

    shareModalRef.value.openModal()
  }
}

onMounted(() => {
  fetchPictureDetail()
})
</script>

<style scoped>
#pictureDetailPage {
  margin-bottom: 16px;
}

.interaction-button.like-active {
  color: #1677ff;
  border-color: #1677ff;
  background: #e6f4ff;
}

.interaction-button.favorite-active {
  color: #fa8c16;
  border-color: #fa8c16;
  background: #fff7e6;
}
</style>
