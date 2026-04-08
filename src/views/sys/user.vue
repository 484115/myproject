<template>
  <div>

    <el-card id="search">
      <el-row>
        <el-col :span="23">
          <el-input
            v-model="searchModel.username"
            placeholder="用户名"
            clearable
          ></el-input>
          <el-input
            v-model="searchModel.phone"
            placeholder="手机号"
            clearable
          ></el-input>
          <el-button
            @click="getUserList"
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

    <!-- 结果列表 -->
    <el-card>
      <el-table :data="userList" stripe style="width: 100%">
        <el-table-column
          type="index"
          label="序号"
          width="80"
        ></el-table-column>
        <el-table-column prop="id" label="用户ID" width="80"></el-table-column>
        <el-table-column
          prop="username"
          label="用户名"
          width="180"
        ></el-table-column>
        <el-table-column
          prop="name"
          label="姓名"
          width="180"
        ></el-table-column>
        <el-table-column
          prop="phone"
          label="电话"
          width="180"
        ></el-table-column>
        <el-table-column
          prop="diseaseId"
          label="患有疾病"
          width="180"
        >
          <template slot-scope="scope">
            {{ getDiseaseName(scope.row.diseaseId) }}
          </template>
        </el-table-column>
        <el-table-column prop="email" label="电子邮件"></el-table-column>
        <el-table-column label="操作" width="180">
          <template slot-scope="scope">
            <el-button
              @click="openEditUi(scope.row.id)"
              type="primary"
              icon="el-icon-edit"
              circle
            ></el-button>
            <el-button
              @click="deleteUser(scope.row)"
              type="danger"
              icon="el-icon-delete"
              circle
            ></el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 分页功能 -->
    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="searchModel.pageNo"
      :page-sizes="[5, 10, 20, 30]"
      :page-size="searchModel.pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
    >
    </el-pagination>

    <!-- 用户编辑信息弹出框 -->
    <el-dialog
      @close="clearForm"
      :title="title"
      :visible.sync="dialogFormVisible"
    >
      <el-form :model="userForm" ref="userFormRef" :rules="rules">
        <el-form-item
          label="用户名"
          prop="username"
          :label-width="formLabelWidth"
        >
          <el-input v-model="userForm.username" autocomplete="off"></el-input>
        </el-form-item>

        <el-form-item
          v-if="userForm.id == null || userForm.id == undefined"
          label="密码"
          prop="password"
          :label-width="formLabelWidth"
        >
          <el-input
            type="password"
            v-model="userForm.password"
            autocomplete="off"
          ></el-input>
        </el-form-item>

        <el-form-item label="联系电话" :label-width="formLabelWidth">
          <el-input v-model="userForm.phone" autocomplete="off"></el-input>
        </el-form-item>

        <el-form-item
          label="电子邮件"
          prop="email"
          :label-width="formLabelWidth"
        >
          <el-input v-model="userForm.email" autocomplete="off"></el-input>
        </el-form-item>

        <el-form-item label="用户角色" :label-width="formLabelWidth">
          <el-checkbox-group v-model="userForm.roleIdList" :max="1">
            <el-checkbox
              v-for="role in roleList"
              :label="role.roleId"
              :key="role.roleId"
            >{{ role.roleDesc }}</el-checkbox
            >
          </el-checkbox-group>
        </el-form-item>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="saveUser">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import userApi from "@/api/userManage";
import roleApi from "@/api/roleManage";
import { getDiseaseList } from "@/api/disease";

export default {
  data() {
    return {
      formLabelWidth: "135px",
      dialogFormVisible: false,
      userForm: {
        roleIdList: [], // 初始化为数组
      },
      title: "",
      total: 0,
      roleList: [],
      searchModel: {
        pageNo: 1,
        pageSize: 10,
      },
      userList: [],
      diseaseList: [],
      rules: {
        username: [
          { required: true, message: "请输入用户名", trigger: "blur" },
          { min: 2, max: 20, message: "长度需要在 2 到 20 个字符", trigger: "blur" },
        ],
        password: [
          { required: true, message: "请输入密码", trigger: "blur" },
          { min: 6, max: 20, message: "长度需要在 6 到 20 个字符", trigger: "blur" },
        ],
        email: [
          { required: true, message: "请输入电子邮件", trigger: "blur" },
          {
            validator: (rule, value, callback) => {
              const reg = /^([\w-\.]+@([\w-]+\.)+[\w-]{2,4})?$/;
              if (!reg.test(value)) {
                callback(new Error("输入的邮箱格式错误"));
              } else {
                callback();
              }
            },
            trigger: "blur",
          },
        ],
      },
    };
  },

  methods: {
    getDiseaseName(diseaseId) {
      if (!diseaseId) return "无";
      const disease = this.diseaseList.find((item) => item.id === diseaseId);
      return disease ? disease.name : "未知疾病";
    },
    getDiseaseList() {
      getDiseaseList().then((response) => {
        this.diseaseList = response.data;
      });
    },
    getAllRoleList() {
      roleApi.getAllRoleList().then((response) => {
        this.roleList = response.data;
      });
    },
    saveUser() {
      if (!Array.isArray(this.userForm.roleIdList)) {
        this.$message.error("用户角色格式错误");
        return;
      }

      this.$refs.userFormRef.validate((valid) => {
        if (valid) {
          userApi.saveUser(this.userForm).then((response) => {
            this.$message.success(response.message);
            this.dialogFormVisible = false;
            this.getUserList();
          });
        }
      });
    },
    clearForm() {
      this.userForm = { roleIdList: [] };
      this.$refs.userFormRef.clearValidate();
    },
    handleSizeChange(pageSize) {
      this.searchModel.pageSize = pageSize;
      this.getUserList();
    },
    handleCurrentChange(pageNo) {
      this.searchModel.pageNo = pageNo;
      this.getUserList();
    },
    getUserList() {
      userApi.getUserList(this.searchModel).then((response) => {
        this.userList = response.data.rows;
        this.total = response.data.total;
      });
    },
    openEditUi(id) {
      if (id == null) {
        this.title = "新增用户";
        this.userForm = { roleIdList: [] };
      } else {
        this.title = "修改用户";
        userApi.getUserById(id).then((response) => {
          this.userForm = response.data;
          if (!Array.isArray(this.userForm.roleIdList)) {
            this.userForm.roleIdList = [];
          }
        });
      }
      this.dialogFormVisible = true;
    },
    deleteUser(user) {
      this.$confirm(`确认删除 ${user.username} 这个账户吗？`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(() => {
          userApi.deleteUserById(user.id).then((response) => {
            this.$message.success(response.message);
            this.getUserList();
          });
        })
        .catch(() => {
          this.$message.info("已取消删除");
        });
    },
  },

  created() {
    this.getDiseaseList();
    this.getUserList();
    this.getAllRoleList();
  },
};
</script>

<style>
/* 样式保持不变，已在原代码中定义 */
</style>
