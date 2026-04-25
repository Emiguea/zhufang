<template>
  <div class="room-container">
    <div class="search-box">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="公寓">
          <el-select
            v-model="searchForm.apartmentId"
            placeholder="请选择公寓"
            clearable
            filterable
            style="width: 200px"
          >
            <el-option
              v-for="item in apartmentList"
              :key="item.id"
              :label="item.apartmentName"
              :value="item.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="房间号">
          <el-input
            v-model="searchForm.roomNumber"
            placeholder="请输入房间号"
            clearable
            style="width: 150px"
          ></el-input>
        </el-form-item>
        <el-form-item label="房型">
          <el-select
            v-model="searchForm.roomType"
            placeholder="请选择房型"
            clearable
            style="width: 120px"
          >
            <el-option
              v-for="item in roomTypeList"
              :key="item.id"
              :label="item.attrName"
              :value="item.attrName"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 120px"
          >
            <el-option label="可租" :value="1"></el-option>
            <el-option label="已租" :value="2"></el-option>
            <el-option label="不可租" :value="0"></el-option>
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
          <i class="el-icon-plus"></i> 新增房间
        </el-button>
      </div>
      <el-table
        :data="tableData"
        v-loading="loading"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="apartmentName" label="公寓" width="180" />
        <el-table-column prop="roomNumber" label="房间号" width="100" align="center" />
        <el-table-column prop="floor" label="楼层" width="80" align="center">
          <template #default="{ row }">
            {{ row.floor }}层
          </template>
        </el-table-column>
        <el-table-column prop="area" label="面积" width="80" align="center">
          <template #default="{ row }">
            {{ row.area }}㎡
          </template>
        </el-table-column>
        <el-table-column prop="price" label="租金" width="120" align="center">
          <template #default="{ row }">
            <span class="text-danger">¥{{ row.price }}</span>/月
          </template>
        </el-table-column>
        <el-table-column prop="deposit" label="押金" width="120" align="center">
          <template #default="{ row }">
            ¥{{ row.deposit }}
          </template>
        </el-table-column>
        <el-table-column prop="roomType" label="房型" width="80" align="center" />
        <el-table-column prop="orientation" label="朝向" width="80" align="center" />
        <el-table-column prop="decoration" label="装修" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="getRoomStatusTag(row.status)" size="small">
              {{ getRoomStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="text" size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button
              :type="row.status === ROOM_STATUS.AVAILABLE ? 'text' : 'text'"
              size="small"
              @click="handleToggleStatus(row)"
            >
              {{ row.status === ROOM_STATUS.AVAILABLE ? '设为不可租' : '设为可租' }}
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
      width="650px"
      @close="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属公寓" prop="apartmentId">
              <el-select
                v-model="form.apartmentId"
                placeholder="请选择公寓"
                filterable
                style="width: 100%"
              >
                <el-option
                  v-for="item in apartmentList"
                  :key="item.id"
                  :label="item.apartmentName"
                  :value="item.id"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="房间号" prop="roomNumber">
              <el-input
                v-model="form.roomNumber"
                placeholder="请输入房间号"
              ></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="楼层" prop="floor">
              <el-input-number
                v-model="form.floor"
                :min="1"
                :max="100"
                style="width: 100%"
              ></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="面积(㎡)" prop="area">
              <el-input-number
                v-model="form.area"
                :min="1"
                :precision="1"
                style="width: 100%"
              ></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="月租金(元)" prop="price">
              <el-input-number
                v-model="form.price"
                :min="0"
                :precision="2"
                style="width: 100%"
              ></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="押金(元)" prop="deposit">
              <el-input-number
                v-model="form.deposit"
                :min="0"
                :precision="2"
                style="width: 100%"
              ></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="房型" prop="roomType">
              <el-select
                v-model="form.roomType"
                placeholder="请选择房型"
                style="width: 100%"
              >
                <el-option
                  v-for="item in roomTypeList"
                  :key="item.id"
                  :label="item.attrName"
                  :value="item.attrName"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="朝向" prop="orientation">
              <el-select
                v-model="form.orientation"
                placeholder="请选择朝向"
                style="width: 100%"
              >
                <el-option
                  v-for="item in orientationList"
                  :key="item.id"
                  :label="item.attrName"
                  :value="item.attrName"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="装修" prop="decoration">
              <el-select
                v-model="form.decoration"
                placeholder="请选择装修"
                style="width: 100%"
              >
                <el-option
                  v-for="item in decorationList"
                  :key="item.id"
                  :label="item.attrName"
                  :value="item.attrName"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入房间描述"
          ></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="ROOM_STATUS.AVAILABLE">可租</el-radio>
            <el-radio :value="ROOM_STATUS.NOT_AVAILABLE">不可租</el-radio>
          </el-radio-group>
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
  getRoomPage,
  getRoomList,
  createRoom,
  updateRoom,
  updateRoomStatus,
  deleteRoom
} from '@/api/room'
import { getApartmentList } from '@/api/apartment'
import { getAttributeByType } from '@/api/attribute'
import { getRoomStatusText, getRoomStatusTag, ROOM_STATUS } from '@/utils/constants'

export default {
  name: 'Room',
  data() {
    return {
      loading: false,
      dialogVisible: false,
      dialogTitle: '新增房间',
      apartmentList: [],
      roomTypeList: [],
      orientationList: [],
      decorationList: [],
      searchForm: {
        apartmentId: null,
        roomNumber: '',
        roomType: '',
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
        apartmentId: null,
        roomNumber: '',
        floor: 1,
        area: 30,
        price: 3000,
        deposit: 6000,
        roomType: '',
        orientation: '',
        decoration: '',
        description: '',
        status: ROOM_STATUS.AVAILABLE
      },
      rules: {
        apartmentId: [{ required: true, message: '请选择公寓', trigger: 'change' }],
        roomNumber: [{ required: true, message: '请输入房间号', trigger: 'blur' }],
        price: [{ required: true, message: '请输入租金', trigger: 'blur' }],
        deposit: [{ required: true, message: '请输入押金', trigger: 'blur' }]
      }
    }
  },
  mounted() {
    this.loadApartmentList()
    this.loadAttributes()
    this.loadData()
  },
  methods: {
    async loadApartmentList() {
      try {
        const res = await getApartmentList()
        this.apartmentList = res.data || []
      } catch (error) {
        console.error(error)
      }
    },
    async loadAttributes() {
      try {
        const roomTypeRes = await getAttributeByType('room_type')
        this.roomTypeList = roomTypeRes.data || []
        
        const orientationRes = await getAttributeByType('orientation')
        this.orientationList = orientationRes.data || []
        
        const decorationRes = await getAttributeByType('decoration')
        this.decorationList = decorationRes.data || []
      } catch (error) {
        console.error(error)
      }
    },
    async loadData() {
      this.loading = true
      try {
        const params = {
          ...this.searchForm,
          pageNum: this.pagination.pageNum,
          pageSize: this.pagination.pageSize
        }
        const res = await getRoomPage(params)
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
        apartmentId: null,
        roomNumber: '',
        roomType: '',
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
      this.dialogTitle = '新增房间'
      this.resetForm()
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑房间'
      this.form = { ...row }
      this.dialogVisible = true
    },
    async handleToggleStatus(row) {
      const status = row.status === ROOM_STATUS.AVAILABLE ? ROOM_STATUS.NOT_AVAILABLE : ROOM_STATUS.AVAILABLE
      const action = status === ROOM_STATUS.AVAILABLE ? '设为可租' : '设为不可租'
      try {
        await this.$confirm(`确定要${action}吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await updateRoomStatus(row.id, status)
        this.$message.success('操作成功')
        this.loadData()
      } catch (error) {
        console.log(error)
      }
    },
    async handleDelete(row) {
      try {
        await this.$confirm('确定要删除该房间吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteRoom(row.id)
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
          await updateRoom(this.form)
          this.$message.success('更新成功')
        } else {
          await createRoom(this.form)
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
        apartmentId: null,
        roomNumber: '',
        floor: 1,
        area: 30,
        price: 3000,
        deposit: 6000,
        roomType: '',
        orientation: '',
        decoration: '',
        description: '',
        status: ROOM_STATUS.AVAILABLE
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.room-container {
  .text-danger {
    color: #f56c6c;
    font-weight: bold;
  }
}
</style>