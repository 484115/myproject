<template>
  <div class="user-rehabilitation-container">

    <!-- 用户列表 -->
    <el-card class="user-list-card">
      <div slot="header" class="clearfix">
        <span>用户列表</span>
      </div>

      <!-- 搜索区域 -->
      <el-row :gutter="20" class="search-row">
        <el-col :span="6">
          <el-input v-model="userSearchModel.username" placeholder="请输入姓名" clearable></el-input>
        </el-col>
        <el-col :span="6">
          <el-input v-model="userSearchModel.phone" placeholder="请输入电话" clearable></el-input>
        </el-col>
        <el-col :span="6">
          <el-button type="primary" @click="getUserList">搜索</el-button>
        </el-col>
      </el-row>

      <!-- 用户表格 -->
      <el-table :data="userList" style="width: 100%">
        <el-table-column prop="name" label="姓名" width="120"></el-table-column>
        <el-table-column prop="age" label="年龄" width="100"></el-table-column>
        <el-table-column prop="phone" label="电话"></el-table-column>
        <el-table-column label="操作" width="180">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="showRehabilitationPlans(scope.row)">康复计划</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        @size-change="handleUserSizeChange"
        @current-change="handleUserCurrentChange"
        :current-page="userSearchModel.pageNo"
        :page-sizes="[5, 10, 20, 30]"
        :page-size="userSearchModel.pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="userTotal"
      ></el-pagination>
    </el-card>


    <!-- 康复计划对话框 -->
    <el-dialog title="康复计划管理" :visible.sync="planDialogVisible" width="80%" top="5vh">

      <div v-if="currentUser">
        <h3>用户: {{ currentUser.username }} ({{ currentUser.phone }})
        {{currentUser.id}}
        </h3>

        <!-- 搜索和新增区域 -->
        <el-card class="search-card">
          <el-row :gutter="20">
            <el-col :span="6">
              <el-input v-model="searchModel.eventName" placeholder="请输入计划名称" clearable></el-input>
            </el-col>
            <el-col :span="6">
              <el-select v-model="searchModel.status" placeholder="请选择状态" clearable>
                <el-option label="未开始" value="未开始"></el-option>
                <el-option label="进行中" value="进行中"></el-option>
                <el-option label="已结束" value="已结束"></el-option>
                <el-option label="无打扰" value="无打扰"></el-option>
              </el-select>
            </el-col>
            <el-col :span="6">
              <el-button type="primary" @click="getPlanList">搜索</el-button>
              <el-button type="success" @click="openAddDialog">新增计划</el-button>
            </el-col>
          </el-row>
        </el-card>

        <!-- 今日计划 -->
        <el-card class="today-plan" v-if="todayPlanList.length > 0">
          <div slot="header" class="clearfix">
            <span>今日计划</span>
          </div>
          <el-table :data="todayPlanList" style="width: 100%">
            <el-table-column prop="eventName" label="事件" width="120"></el-table-column>
            <el-table-column prop="description" label="描述"></el-table-column>
            <el-table-column prop="sportTypeId" label="运动形式" width="120"></el-table-column>
            <el-table-column prop="method" label="方法" width="120"></el-table-column>
            <el-table-column prop="isCompleted" label="状态" width="100">
              <template slot-scope="scope">
                <div>
                  <el-tag v-if="scope.row.isCompleted" type="success">
                    已完成
                  </el-tag>
                  <el-tag v-else type="warning">
                    未完成
                  </el-tag>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="creator" label="创建者" width="100"></el-table-column>
<!--            <el-table-column label="打卡" width="100">-->
<!--              <template slot-scope="scope">-->
<!--                <el-checkbox v-model="scope.row.isCompleted" @change="toggleCompletion(scope.row)"></el-checkbox>-->
<!--              </template>-->
<!--            </el-table-column>-->
          </el-table>
        </el-card>

        <!-- 总计划 -->
        <el-card class="total-plan">
          <div slot="header" class="clearfix">
            <span>总计划</span>
          </div>
          <el-table :data="planList" style="width: 100%">
            <el-table-column prop="eventName" label="事件" width="120"></el-table-column>
            <el-table-column prop="description" label="描述"></el-table-column>
            <el-table-column prop="sportTypeId" label="运动形式"></el-table-column>
            <el-table-column prop="creator" label="创建者" width="100"></el-table-column>
            <el-table-column prop="startTime" label="开始时间" width="150" :formatter="formatDate"></el-table-column>
            <el-table-column prop="endTime" label="结束时间" width="150" :formatter="formatDate"></el-table-column>
            <el-table-column prop="frequency" label="频率" width="120"></el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template slot-scope="scope">
                <el-tag :type="getStatusTagType(scope.row.status)">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180">
              <template slot-scope="scope">
                <el-button size="mini" @click="openEditDialog(scope.row)">编辑</el-button>
                <el-button size="mini" type="danger" @click="deletePlan(scope.row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <el-pagination
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            :current-page="searchModel.pageNo"
            :page-sizes="[5, 10, 20, 30]"
            :page-size="searchModel.pageSize"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
          ></el-pagination>
        </el-card>

        <!-- 新增/编辑计划对话框 -->
        <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="50%">

          <el-form :model="planForm" :rules="rules" ref="planFormRef" label-width="100px">
            <el-form-item label="事件名称" prop="eventName">
              <el-input v-model="planForm.eventName"></el-input>
            </el-form-item>
            <el-form-item label="描述" prop="description">
              <el-input v-model="planForm.description" type="textarea"></el-input>
            </el-form-item>
            <el-form-item label="运动形式" prop="sportTypeId">
              <el-input v-model="planForm.sportTypeId"></el-input>
            </el-form-item>
            <el-form-item label="方法" prop="method">
              <el-input v-model="planForm.method" type="textarea"></el-input>
            </el-form-item>
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker
                v-model="planForm.startTime"
                type="datetime"
                placeholder="选择开始时间"
                value-format="yyyy-MM-dd HH:mm:ss"
              ></el-date-picker>
            </el-form-item>
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker
                v-model="planForm.endTime"
                type="datetime"
                placeholder="选择结束时间"
                value-format="yyyy-MM-dd HH:mm:ss"
              ></el-date-picker>
            </el-form-item>
            <el-form-item label="频率" prop="frequency">
              <el-select v-model="planForm.frequency" placeholder="请选择频率">
                <el-option label="每天一次" value="每1天完成一次"></el-option>
                <el-option label="每三天一次" value="每3天完成一次"></el-option>
                <el-option label="每周一次" value="每7天完成一次"></el-option>
                <el-option label="每月一次" value="每30天完成一次"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="状态" prop="status">
              <el-select v-model="planForm.status" placeholder="请选择状态">
                <el-option label="未开始" value="未开始"></el-option>
                <el-option label="进行中" value="进行中"></el-option>
                <el-option label="已结束" value="已结束"></el-option>
                <el-option label="无打扰" value="无打扰"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="今日计划" prop="isDailyPlan">
              <el-switch
                v-model="planForm.isDailyPlan"
                :active-value="1"
                :inactive-value="0"
              ></el-switch>
            </el-form-item>
          </el-form>
          <div slot="footer" class="dialog-footer">
            <el-button @click="dialogVisible = false">取 消</el-button>
            <el-button type="primary" @click="submitPlan">确 定</el-button>
          </div>
        </el-dialog>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  getRehabilitationPlans,
  addRehabilitationPlan,
  updateRehabilitationPlan,
  deleteRehabilitationPlan,
  getTodayPlans,
  togglePlanCompletion,
  getRehabilitationPlanByUserId
} from "@/api/rehabilitation";
import userManage from "@/api/userManage";
import {getPatientsByDoctorId,getTrainByDoctorId,getProcessByDoctorId,getUserByDoctorId} from "@/api/user"
import userApi from "@/api/userManage";
export default {
  data() {
    return {
      UserId:this.$store.state.user.userId,
      doctorId:null,
      // 用户列表相关
      userList: [],
      userTotal: 0,
      currentUser: null,
      userSearchModel: {
        username: "",
        phone: "",
        pageNo: 1,
        pageSize: 10
      },
      planDialogVisible: false,

      // 康复计划相关
      searchModel: {
        eventName: "",
        status: "",
        pageNo: 1,
        pageSize: 10,
        userId: null
      },
      planList: [],
      todayPlanList: [],
      total: 0,
      dialogVisible: false,
      dialogTitle: "",
      planForm: {
        id: "",
        eventName: "",
        description: "",
        creator: this.$store.getters.name,
        startTime: "",
        endTime: "",
        frequency: "每1天完成一次",
        status: "未开始",
        isDailyPlan: 0,
        sportTypeId: null,
        method: "",
        userId: null
      },
      rules: {
        eventName: [
          { required: true, message: "请输入事件名称", trigger: "blur" }
        ],
        description: [
          { required: true, message: "请输入描述", trigger: "blur" }
        ],
        startTime: [
          { required: true, message: "请选择开始时间", trigger: "change" }
        ],
        endTime: [
          { required: true, message: "请选择结束时间", trigger: "change" }
        ],
        frequency: [
          { required: true, message: "请选择频率", trigger: "change" }
        ]
      }
    };
  },
  created() {
    this.getDoctorId();
    // this.getUserList();
  },
  methods: {
    async getDoctorId() {
      try {
        const response = await userApi.getUserById(this.UserId);
        this.doctorId = response.data.doctorId;
        console.log("dddddddddddd", response.data);
        console.log(this.doctorId);
        await this.getUserList();
      } catch (error) {
        console.error("Error fetching doctorId:", error);
      }
    },
    async getUserList() {
      try {
        console.log("doctorId", this.doctorId);
        if (this.doctorId === undefined) {
          // 确保 doctorId 被初始化
          await this.getDoctorId();
        }

        if (this.doctorId == null) {
          const response = await getUserByDoctorId(this.UserId);
          this.userList = response.data;
          this.total = 10;
        } else {
          const response = await userManage.getUserList(this.userSearchModel);
          this.userList = response.data.rows;
          this.userTotal = response.data.total;
        }
      } catch (error) {
        console.error("获取用户列表失败", error);
        this.$message.error("获取用户列表失败");
      }
    },
    // 用户列表相关方法
    // async getUserList() {
    //   try {
    //     const response = await userManage.getUserList(this.userSearchModel);
    //     this.userList = response.data.rows;
    //     this.userTotal = response.data.total;
    //   } catch (error) {
    //     console.error('获取用户列表失败', error);
    //     this.$message.error('获取用户列表失败');
    //   }
    // },
    handleUserSizeChange(val) {
      this.userSearchModel.pageSize = val;
      this.getUserList();
    },
    handleUserCurrentChange(val) {
      this.userSearchModel.pageNo = val;
      this.getUserList();
    },

    // 康复计划相关方法
    showRehabilitationPlans(user) {
      // consloe.log(user);
      this.currentUser = user;
      this.searchModel.userId = user.id;

      this.getPlanList();
      this.getTodayPlans();
      this.planDialogVisible = true;
    },
    async getPlanList() {
      try {
        const response = await getRehabilitationPlanByUserId(this.searchModel);
        this.planList = response.data.rows;
        this.total = response.data.total;
      } catch (error) {
        console.error('获取康复计划列表失败', error);
        this.$message.error('获取康复计划列表失败');
      }
    },
    // getTodayPlans() {
    //   const userId = this.$store.getters.userId;  // 从 Vuex 获取 userId
    //   getTodayPlans(userId).then(response => {
    //     this.todayPlanList = response.data || [];  // 处理可能的空数据
    //   }).catch(error => {
    //     console.error('获取今日计划失败:', error);
    //     this.$message.error('获取今日计划失败');
    //   });
    // },
    async getTodayPlans() {
      try {
        // 从Vuex获取userId（假设存储的是id字段）
        const userId = this.currentUser.id;

        // 调用修改后的API，通过路径参数传递userId
        const response = await getTodayPlans(userId);

        this.todayPlanList = response.data || []; // 添加默认值防止undefined
      } catch (error) {
        console.error('获取今日计划失败', error);
        this.$message.error('获取今日计划失败');
      }
    },
    // async getTodayPlans() {
    //   try {
    //     const response = await getTodayPlans({userId: this.currentUser.id});
    //     this.todayPlanList = response.data;
    //   } catch (error) {
    //     console.error('获取今日计划失败', error);
    //     this.$message.error('获取今日计划失败');
    //   }
    // },
    openAddDialog() {
      this.dialogTitle = "新增康复计划";
      this.planForm = {
        id: "",
        eventName: "",
        description: "",
        creator: this.$store.getters.name,
        startTime: "",
        endTime: "",
        frequency: "每1天完成一次",
        status: "未开始",
        isDailyPlan: 0,
        sportTypeId: null,
        method: "",
        userId: this.currentUser.id
      };
      this.dialogVisible = true;
      this.$nextTick(() => {
        this.$refs.planFormRef?.clearValidate();
      });
    },
    openEditDialog(row) {
      this.dialogTitle = "编辑康复计划";
      this.planForm = JSON.parse(JSON.stringify(row));
      this.dialogVisible = true;
      this.$nextTick(() => {
        this.$refs.planFormRef?.clearValidate();
      });
    },
    submitPlan() {
      this.$refs.planFormRef.validate(valid => {
        if (valid) {
          const action = this.planForm.id ? updateRehabilitationPlan : addRehabilitationPlan;
          action(this.planForm).then(() => {
            this.$message.success(this.planForm.id ? "修改成功" : "新增成功");
            this.dialogVisible = false;
            this.getPlanList();
            this.getTodayPlans();
          }).catch(error => {
            console.error('操作失败', error);
            this.$message.error('操作失败');
          });
        }
      });
    },
    deletePlan(id) {
      this.$confirm("确认删除该计划吗?", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(() => {
        deleteRehabilitationPlan(id).then(() => {
          this.$message.success("删除成功");
          this.getPlanList();
          this.getTodayPlans();
        }).catch(error => {
          console.error('删除失败', error);
          this.$message.error('删除失败');
        });
      }).catch(() => {
        this.$message.info("已取消删除");
      });
    },
    toggleCompletion(row) {
      togglePlanCompletion({
        plan_id: row.id,
        is_completed: row.isCompleted ? 1 : 0
      }).then(() => {
        this.$message.success("更新成功");
        this.getTodayPlans();
      }).catch(error => {
        console.error('更新状态失败', error);
        this.$message.error('更新状态失败');
        // 回滚状态
        row.isCompleted = !row.isCompleted;
      });
    },
    handleSizeChange(val) {
      this.searchModel.pageSize = val;
      this.getPlanList();
    },
    handleCurrentChange(val) {
      this.searchModel.pageNo = val;
      this.getPlanList();
    },
    formatDate(row, column, cellValue) {
      if (!cellValue) return "-";
      try {
        const date = new Date(cellValue);
        return date.toLocaleString();
      } catch (e) {
        return cellValue;
      }
    },
    getStatusTagType(status) {
      switch (status) {
        case "进行中":
          return "success";
        case "已结束":
          return "info";
        case "未开始":
          return "warning";
        case "无打扰":
          return "";
        default:
          return "";
      }
    }
  }
};
</script>

<style scoped>
.user-rehabilitation-container {
  padding: 20px;
}

.user-list-card {
  margin-bottom: 20px;
}

.search-row {
  margin-bottom: 20px;
}

.search-card {
  margin-bottom: 20px;
}

.today-plan {
  margin-bottom: 20px;
}

.total-plan {
  margin-bottom: 20px;
}

.el-pagination {
  margin-top: 20px;
  text-align: center;
}
</style>
