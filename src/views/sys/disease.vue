<template>
  <div class="app-container">
    <el-card>
      <div slot="header" class="clearfix">
        <span>疾病管理</span>
        <el-button
          style="float: right"
          type="primary"
          icon="el-icon-plus"
          @click="handleCreate">
          新增疾病
        </el-button>
      </div>

      <el-table :data="diseaseList" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="name" label="疾病名称" />
        <el-table-column prop="description" label="疾病描述" />
        <el-table-column label="操作" width="180" align="center">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="text"
              icon="el-icon-edit"
              @click="handleEdit(scope.row)">
              编辑
            </el-button>
            <el-button
              size="mini"
              type="text"
              icon="el-icon-delete"
              style="color: #f56c6c"
              @click="handleDelete(scope.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 编辑对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="50%">
      <el-form :model="diseaseForm" :rules="rules" ref="diseaseForm">
        <el-form-item label="疾病名称" prop="name" label-width="120px">
          <el-input v-model="diseaseForm.name" placeholder="请输入疾病名称" />
        </el-form-item>
        <el-form-item label="疾病描述" prop="description" label-width="120px">
          <el-input
            v-model="diseaseForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入疾病描述" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确认</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {getDiseaseList, addDisease, updateDisease, deleteDisease} from '@/api/disease'

export default {
  name: 'DiseaseManagement',
  data() {
    return {
      diseaseList: [],
      dialogVisible: false,
      dialogTitle: '',
      diseaseForm: {
        id: null,
        name: '',
        description: ''
      },
      rules: {
        name: [
          {required: true, message: '请输入疾病名称', trigger: 'blur'},
          {min: 2, max: 50, message: '长度在2-50个字符', trigger: 'blur'}
        ],
        description: [
          {required: true, message: '请输入疾病描述', trigger: 'blur'}
        ]
      }
    }
  },
  created() {
    this.fetchData()
  },
  methods: {
    fetchData() {
      getDiseaseList().then(response => {
        this.diseaseList = response.data
      })
    },
    handleCreate() {
      this.dialogTitle = '新增疾病'
      this.diseaseForm = {id: null, name: '', description: ''}
      this.dialogVisible = true
      this.$nextTick(() => {
        this.$refs.diseaseForm.clearValidate()
      })
    },
    handleEdit(row) {
      this.dialogTitle = '编辑疾病'
      this.diseaseForm = {...row}
      this.dialogVisible = true
    },
    handleDelete(row) {
      this.$confirm('确认删除该疾病吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteDisease(row.id).then(() => {
          this.$message.success('删除成功')
          this.fetchData()
        })
      })
    },
    submitForm() {
      this.$refs.diseaseForm.validate(valid => {
        if (valid) {
          const isEdit = this.diseaseForm.id !== null
          const operation = isEdit
            ? updateDisease(this.diseaseForm)
            : addDisease(this.diseaseForm)

          operation.then(() => {
            this.$message.success(isEdit ? '更新成功' : '添加成功')
            this.dialogVisible = false
            this.fetchData()
          })
        }
      })
    }
  }
}
</script>

<style scoped>
.app-container {
  padding: 20px;
}
</style>
