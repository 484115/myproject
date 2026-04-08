<template>
  <div class="app-container">
    <el-card id="search">
      <el-row>
        <el-col :span="23">
          <el-input
            v-model="searchModel.name"
            placeholder="成员姓名"
            clearable
          ></el-input>
          <el-input
            v-model="searchModel.phone"
            placeholder="手机号"
            clearable
          ></el-input>
          <el-button
            @click="getMemberList"
            type="primary"
            round
            icon="el-icon-search"
          >查询</el-button
          >
        </el-col>
        <el-col :span="1">
          <el-button
            @click="openEditUi(null)"
            type="primary"
            icon="el-icon-plus"
            circle
          ></el-button>
        </el-col>
      </el-row>
    </el-card>

    <el-card>
      <el-table :data="memberList" stripe style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="80"></el-table-column>
        <el-table-column prop="name" label="姓名" width="120"></el-table-column>
        <el-table-column prop="relationship" label="关系" width="120"></el-table-column>
        <el-table-column prop="phone" label="电话" width="150"></el-table-column>
        <el-table-column prop="age" label="年龄" width="80"></el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button
              @click="openEditUi(scope.row.id)"
              type="primary"
              icon="el-icon-edit"
              circle
              size="mini"
            ></el-button>
            <el-button
              @click="deleteMember(scope.row)"
              type="danger"
              icon="el-icon-delete"
              circle
              size="mini"
            ></el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="searchModel.pageNo"
      :page-sizes="[5, 10, 20, 30]"
      :page-size="searchModel.pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
    ></el-pagination>

    <el-dialog
      @close="clearForm"
      :title="title"
      :visible.sync="dialogFormVisible"
    >
      <el-form :model="memberForm" ref="memberFormRef" :rules="rules">
        <el-form-item
          label="姓名"
          prop="name"
          :label-width="formLabelWidth"
        >
          <el-input v-model="memberForm.name" autocomplete="off"></el-input>
        </el-form-item>

        <el-form-item
          label="关系"
          prop="relationship"
          :label-width="formLabelWidth"
        >
          <el-input v-model="memberForm.relationship" autocomplete="off"></el-input>
        </el-form-item>

        <el-form-item
          label="电话"
          prop="phone"
          :label-width="formLabelWidth"
        >
          <el-input v-model="memberForm.phone" autocomplete="off"></el-input>
        </el-form-item>

        <el-form-item
          label="年龄"
          prop="age"
          :label-width="formLabelWidth"
        >
          <el-input v-model.number="memberForm.age" autocomplete="off"></el-input>
        </el-form-item>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="saveMember">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getFamilyMembers, deleteFamilyMember, addFamilyMember, updateFamilyMember } from '@/api/family'

export default {
  data() {
    return {
      formLabelWidth: '135px',
      dialogFormVisible: false,
      memberForm: {
        id: null,
        name: '',
        relationship: '',
        phone: '',
        age: null
      },
      title: '',
      loading: false,
      total: 0,
      searchModel: {
        pageNo: 1,
        pageSize: 10,
        name: '',
        phone: ''
      },
      memberList: [],
      rules: {
        name: [
          { required: true, message: '请输入姓名', trigger: 'blur' },
          { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
        ],
        relationship: [
          { required: true, message: '请输入关系', trigger: 'blur' }
        ],
        phone: [
          { required: true, message: '请输入电话', trigger: 'blur' },
          { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
        ],
        age: [
          { required: true, message: '请输入年龄', trigger: 'blur' },
          { type: 'number', message: '年龄必须为数字值' }
        ]
      }
    }
  },
  created() {
    this.getMemberList()
  },
  methods: {
    async getMemberList() {
      this.loading = true
      try {
        const params = {
          pageNum: this.searchModel.pageNo,
          pageSize: this.searchModel.pageSize,
          name: this.searchModel.name,
          phone: this.searchModel.phone
        }
        const response = await getFamilyMembers(params)
        this.memberList = response.data.records || []
        this.total = response.data.total || 0
      } catch (error) {
        console.error('获取家庭成员列表失败:', error)
      } finally {
        this.loading = false
      }
    },
    clearForm() {
      this.memberForm = {
        id: null,
        name: '',
        relationship: '',
        phone: '',
        age: null
      }
      this.$refs.memberFormRef?.clearValidate()
    },
    handleSizeChange(pageSize) {
      this.searchModel.pageSize = pageSize
      this.getMemberList()
    },
    handleCurrentChange(pageNo) {
      this.searchModel.pageNo = pageNo
      this.getMemberList()
    },
    openEditUi(id) {
      if (id == null) {
        this.title = '添加家庭成员'
      } else {
        this.title = '编辑家庭成员'
        const member = this.memberList.find(item => item.id === id)
        if (member) {
          this.memberForm = { ...member }
        }
      }
      this.dialogFormVisible = true
    },
    async saveMember() {
      this.$refs.memberFormRef.validate(async valid => {
        if (valid) {
          try {
            if (this.memberForm.id) {
              await updateFamilyMember(this.memberForm)
              this.$message.success('更新成功')
            } else {
              await addFamilyMember(this.memberForm)
              this.$message.success('添加成功')
            }
            this.dialogFormVisible = false
            this.getMemberList()
          } catch (error) {
            this.$message.error(this.memberForm.id ? '更新失败' : '添加失败')
            console.error('操作失败:', error)
          }
        }
      })
    },
    deleteMember(member) {
      this.$confirm(`确认删除 ${member.name} 这个家庭成员吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await deleteFamilyMember(member.id)
          this.$message.success('删除成功')
          this.getMemberList()
        } catch (error) {
          this.$message.error('删除失败')
          console.error('删除成员失败:', error)
        }
      }).catch(() => {
        this.$message.info('已取消删除')
      })
    }
  }
}
</script>

<style scoped>
#search .el-input {
  width: 200px;
  margin-right: 20px;
}
.el-dialog .el-input {
  width: 100%;
}
.pagination-container {
  margin-top: 20px;
  text-align: center;
}



.el-card {

  margin-bottom: 20px;
  border-radius: 10px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

/* 按钮悬停效果 */
.el-button:hover {
  transform: scale(1.05);
  transition: transform 0.2s;
}

/* 表格行悬停效果 */
.el-table--enable-row-hover .el-table__body tr:hover>td {
  background-color: #f5f7fa !important;
}

</style>
