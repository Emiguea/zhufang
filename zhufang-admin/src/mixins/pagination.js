import { Toast } from 'vant'

export const paginationMixin = {
  data() {
    return {
      loading: false,
      finished: false,
      refreshing: false,
      pageNum: 1,
      pageSize: 10,
      total: 0,
      dataList: []
    }
  },
  methods: {
    async resetAndLoad() {
      this.pageNum = 1
      this.finished = false
      this.loading = false
      this.refreshing = true
      await this.loadData(true)
      this.refreshing = false
    },

    async loadData(reset = false) {
      if (this.loading || (this.finished && !reset)) {
        return
      }

      this.loading = true

      try {
        const result = await this.fetchData()
        const records = result?.data || []
        const total = result?.total || 0

        if (reset || this.pageNum === 1) {
          this.dataList.splice(0, this.dataList.length, ...records)
        } else {
          this.dataList.push(...records)
        }

        this.total = total
        this.finished = records.length < this.pageSize || this.dataList.length >= total
      } catch (error) {
        console.error('分页加载失败:', error)
        Toast.fail('加载失败，请重试')
      } finally {
        this.loading = false
      }
    },

    async onLoad() {
      if (!this.loading && !this.finished) {
        if (this.pageNum === 1 && this.dataList.length > 0) {
          this.pageNum++
        }
        await this.loadData()
        this.pageNum++
      }
    },

    async onRefresh() {
      await this.resetAndLoad()
    },

    async handleActionSuccess(message = '操作成功') {
      Toast.success(message)
      await this.resetAndLoad()
    }
  }
}