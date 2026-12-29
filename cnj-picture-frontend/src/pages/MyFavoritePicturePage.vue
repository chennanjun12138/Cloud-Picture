<template>
  <div class="my-interaction-picture-page">
    <h2>我的收藏</h2>
    <PictureList
      :dataList="dataList"
      :loading="loading"
      :showInteraction="true"
      :onReload="fetchData"
    />
    <a-pagination
      v-model:current="searchParams.current"
      v-model:pageSize="searchParams.pageSize"
      style="text-align: right"
      :total="total"
      :showSizeChanger="true"
      :pageSizeOptions="['12', '20']"
      :show-total="() => `共 ${total} 张图片`"
      @change="onPageChange"
    />
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { message } from 'ant-design-vue'
import PictureList from '@/components/PictureList.vue'
import { listFavoritePictureVoByPageUsingPost } from '@/api/pictureInteractionController'

const dataList = ref<API.PictureVO[]>([])
const total = ref(0)
const loading = ref(true)
const searchParams = reactive<API.PageRequest>({
  current: 1,
  pageSize: 12,
  sortField: 'createTime',
  sortOrder: 'descend',
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await listFavoritePictureVoByPageUsingPost(searchParams)
    if (res.data.code === 0 && res.data.data) {
      dataList.value = res.data.data.records ?? []
      total.value = res.data.data.total ?? 0
    } else {
      message.error('获取收藏图片失败，' + res.data.message)
    }
  } catch (error: unknown) {
    const errorMessage = error instanceof Error ? error.message : '未知错误'
    message.error('获取收藏图片失败：' + errorMessage)
  } finally {
    loading.value = false
  }
}

const onPageChange = (page: number, pageSize: number) => {
  searchParams.current = page
  searchParams.pageSize = pageSize
  fetchData()
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.my-interaction-picture-page {
  margin-bottom: 16px;
}
</style>
