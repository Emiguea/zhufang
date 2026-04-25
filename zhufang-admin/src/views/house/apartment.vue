<template>
  <div class="apartment-container">
    <div class="search-box">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="公寓名称">
          <el-input
            v-model="searchForm.apartmentName"
            placeholder="请输入公寓名称"
            clearable
            style="width: 200px"
          ></el-input>
        </el-form-item>
        <el-form-item label="城市">
          <el-input
            v-model="searchForm.city"
            placeholder="请输入城市"
            clearable
            style="width: 150px"
          ></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 120px"
          >
            <el-option label="启用" :value="1"></el-option>
            <el-option label="停用" :value="0"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <i class="el-icon-search"></i> 搜索
          </el-button>
          <el-button @click="handleReset">
            <i class="el-icon-refresh"></i> 重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-box">
      <div class="operation-bar">
        <el-button type="primary" @click="handleAdd">
          <i class="el-icon-plus"></i> 新增公寓
        </el-button>
      </div>
      <el-table
        :data="tableData"
        v-loading="loading"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="apartmentName" label="公寓名称" width="200" />
        <el-table-column prop="address" label="地址" min-width="250" />
        <el-table-column prop="city" label="城市" width="100" />
        <el-table-column prop="totalRooms" label="房间总数" width="100" align="center" />
        <el-table-column prop="availableRooms" label="可租房间" width="100" align="center" />
        <el-table-column label="价格范围" width="150">
          <template #default="{ row }">
            ¥{{ row.minPrice }} - ¥{{ row.maxPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="text" size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button
              :type="row.status === 1 ? 'text' : 'text'"
              size="small"
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 1 ? '停用' : '启用' }}
            </el-button>
            <el-button
              type="text"
              size="small"
              class="text-danger"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-box">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pagination.pageNum"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pagination.pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
        >
        </el-pagination>
      </div>
    </div>

    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="600px"
      @close="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="公寓名称" prop="apartmentName">
          <el-input
            v-model="form.apartmentName"
            placeholder="请输入公寓名称"
          ></el-input>
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input
            v-model="form.address"
            type="textarea"
            :rows="2"
            placeholder="请输入详细地址"
          ></el-input>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="省份" prop="province">
              <el-input
                v-model="form.province"
                placeholder="省份"
              ></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="城市" prop="city">
              <el-input
                v-model="form.city"
                placeholder="城市"
              ></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="区县" prop="district">
              <el-input
                v-model="form.district"
                placeholder="区县"
              ></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入公寓描述"
          ></el-input>
        </el-form-item>
        <el-form-item label="交通信息" prop="traffic">
          <el-input
            v-model="form.traffic"
            type="textarea"
            :rows="2"
            placeholder="请输入交通信息"
          ></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import {
  getApartmentPage,
  createApartment,
  updateApartment,
  updateApartmentStatus,
  deleteApartment
} from '@/api/apartment'

export default {
  name: 'Apartment',
  data() {
    return {
      loading: false,
      dialogVisible: false,
      dialogTitle: '新增公寓',
      searchForm: {
        apartmentName: '',
        city: '',
        status: null
      },
      pagination: {
        pageNum: 1,
        pageSize: 10,
        total: 0
      },
      tableData: [],
      form: {
        id: null,
        apartmentName: '',
        address: '',
        province: '',
        city: '',
        district: '',
        description: '',
        traffic: '',
        status: 1
      },
      rules: {
        apartmentName: [{ required: true, message: '请输入公寓名称', trigger: 'blur' }],
        address: [{ required: true, message: '请输入地址', trigger: 'blur' }]
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const params = {
          ...this.searchForm,
          pageNum: this.pagination.pageNum,
          pageSize: this.pagination.pageSize
        }
        const res = await getApartmentPage(params)
        this.tableData = res.data || []
        this.pagination.total = res.total || 0
      } catch (error) {
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      this.pagination.pageNum = 1
      this.loadData()
    },
    handleReset() {
      this.searchForm = {
        apartmentName: '',
        city: '',
        status: null
      }
      this.handleSearch()
    },
    handleSizeChange(val) {
      this.pagination.pageSize = val
      this.loadData()
    },
    handleCurrentChange(val) {
      this.pagination.pageNum = val
      this.loadData()
    },
    handleAdd() {
      this.dialogTitle = '新增公寓'
      this.resetForm()
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑公寓'
      this.form = { ...row }
      this.dialogVisible = true
    },
    async handleToggleStatus(row) {
      const status = row.status === 1 ? 0 : 1
      const action = status === 1 ? '启用' : '停用'
      try {
        await this.$confirm(`确定要${action}该公寓吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await updateApartmentStatus(row.id, status)
        this.$message.success(`${action}成功`)
        this.loadData()
      } catch (error) {
        console.log(error)
      }
    },
    async handleDelete(row) {
      try {
        await this.$confirm('确定要删除该公寓吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteApartment(row.id)
        this.$message.success('删除成功')
        this.loadData()
      } catch (error) {
        console.log(error)
      }
    },
    async handleSubmit() {
      try {
        await this.$refs.formRef.validate()
        if (this.form.id) {
          await updateApartment(this.form)
          this.$message.success('更新成功')
        } else {
          await createApartment(this.form)
          this.$message.success('新增成功')
        }
        this.dialogVisible = false
        this.loadData()
      } catch (error) {
        console.error(error)
      }
    },
    resetForm() {
      this.$refs.formRef?.resetFields()
      this.form = {
        id: null,
        apartmentName: '',
        address: '',
        province: '',
        city: '',
        district: '',
        description: '',
        traffic: '',
        status: 1
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.apartment-container {
  .text-danger {
    color: #f56c6c;
  }
}
</style>