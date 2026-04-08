<template>

  <div class="rehabilitation-container">

    <!-- 搜索和新增区域 -->
    <el-card class="search-card">

      <el-row :gutter="20">
        <el-col :span="6">
          <el-input v-model="searchModel.eventName" placeholder="请输入计划名称" clearable></el-input>
        </el-col>
<!--        <el-col :span="6">-->
<!--          <el-select v-model="searchModel.creator" placeholder="请选择创建者" clearable>-->
<!--            <el-option label="自己" value="自己"></el-option>-->
<!--            <el-option label="副主任" value="副主任"></el-option>-->
<!--          </el-select>-->
<!--        </el-col>-->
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
    <el-card class="today-plan">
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
        <el-table-column label="打卡" width="100">
          <template slot-scope="scope">
            <el-checkbox v-model="scope.row.isCompleted" @change="toggleCompletion(scope.row)"></el-checkbox>
          </template>
        </el-table-column>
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
<!--        <el-form-item label="创建者" prop="creator">-->
<!--          <el-select v-model="planForm.creator">-->
<!--            <el-option label="自己" value="自己"></el-option>-->

<!--          </el-select>-->
<!--        </el-form-item>-->
        <el-form-item label="运动形式" prop="sportTypeId">
          <el-input v-model="planForm.sportTypeId"></el-input>
        </el-form-item>
<!--        <el-form-item label="适合疾病" prop="suitableDiseases">-->
<!--          <el-input v-model="planForm.suitable_diseases"></el-input>-->
<!--        </el-form-item>-->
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
<!--        <el-form-item label="关联用户" prop="userId">-->
<!--          <el-input v-model="planForm.userId" placeholder="请输入用户ID"></el-input>-->
<!--        </el-form-item>-->
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitPlan">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
// import { getSportList } from "@/api/sport";
import {
  getRehabilitationPlans,
  addRehabilitationPlan,
  updateRehabilitationPlan,
  deleteRehabilitationPlan,
  getTodayPlans,
  togglePlanCompletion, getRehabilitationPlanByUserId
} from "@/api/rehabilitation";

export default {
  data() {
    return {
      searchModel: {
        eventName: "",
        creator: "",
        status: "",
        pageNo: 1,
        pageSize: 10,
        userId:this.$store.getters.userId
        // userId:1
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
        suitableDiseases: "",
        method: "",
        userId: null
      },
      sportTypes: [],
      rules: {
        eventName: [
          { required: true, message: "请输入事件名称", trigger: "blur" }
        ],
        description: [
          { required: true, message: "请输入描述", trigger: "blur" }
        ],
        creator: [
          { required: true, message: "请选择创建者", trigger: "change" }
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
    // this.searchModel.userId=this.$store.getters.userId
    this.getPlanList();
    this.getTodayPlans();
    this.getSportTypes();
  },
  methods: {
    getPlanList() {


      getRehabilitationPlanByUserId(this.searchModel).then(response => {
        this.planList = response.data.rows;
        this.total = response.data.total;
      });
    },
    getTodayPlans() {
      const userId = this.$store.getters.userId;  // 从 Vuex 获取 userId
      getTodayPlans(userId).then(response => {
        this.todayPlanList = response.data || [];  // 处理可能的空数据
      }).catch(error => {
        console.error('获取今日计划失败:', error);
        this.$message.error('获取今日计划失败');
      });
    },
    // getSportTypes() {
    //   getSportList().then(response => {
    //     this.sportTypes = response.data.rows;
    //   });
    // },
    // handleSportTypeChange(sportId) {
    //   const selectedSport = this.sportTypes.find(sport => sport.id === sportId);
    //   if (selectedSport) {
    //     this.planForm.suitable_diseases = selectedSport.suitable_diseases || "";
    //     this.planForm.method = selectedSport.method || "";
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
        isDailyPlan: false,
        sport_type_id: null,
        suitableDiseases: "",
        method: "",
        userId: null
      };
      this.dialogVisible = true;
      this.$nextTick(() => {
        this.$refs.planFormRef.clearValidate();
      });
    },
    openEditDialog(row) {
      this.dialogTitle = "编辑康复计划";
      this.planForm = JSON.parse(JSON.stringify(row));
      this.dialogVisible = true;
      this.$nextTick(() => {
        this.$refs.planFormRef.clearValidate();
      });
    },
    submitPlan() {
      this.$refs.planFormRef.validate(valid => {
        if (valid) {
          if (this.planForm.id) {
            updateRehabilitationPlan(this.planForm).then(() => {
              this.$message.success("修改成功");
              this.dialogVisible = false;
              this.getPlanList();
              this.getTodayPlans();
            });
          } else {
            addRehabilitationPlan(this.planForm).then(() => {
              this.$message.success("新增成功");
              this.dialogVisible = false;
              this.getPlanList();
              this.getTodayPlans();
            });
          }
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
        });
      });
    },
    toggleCompletion(row) {
      togglePlanCompletion({
        plan_id: row.id,
        isCompleted: row.isCompleted
      }).then(() => {
        this.$message.success("更新成功");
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
      if (!cellValue) return "";
      const date = new Date(cellValue);
      return date.toLocaleString();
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
.rehabilitation-container {
  padding: 20px;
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
