<!-- 搜索框和添加按钮，搜索框，以及用户名和手机号的输入框 -->
<template>
  <div>
    <el-card id="search">
      <el-row>
        <el-col :span="23">
          <!-- v-model绑定组件实现双向数据绑定，页面上用户输入的值会同步更新到该属性中 -->
          <el-input
            v-model="searchModel.name"
            placeholder="请输入昵称"
            clearable
          ></el-input>
          <el-input
            v-model="searchModel.id"
            placeholder="请输入ID"
            clearable
          ></el-input>
          <el-button
            @click="getBodyList"
            type="primary"
            round
            icon="el-icon-search"
            >查询</el-button
          >
        </el-col>
      </el-row>
    </el-card>

    <!-- 结果列表 -->
    <el-card>
      <el-table :data="bodyList" stripe style="width: 100%">
        <el-table-column type="index" label="序号" width="60"></el-table-column>
        <el-table-column label="健康状况" width="80">
          <template slot-scope="scope">
        <el-button
          @click="viewHealthAssessment(scope.row)"
          type="success"
          icon="el-icon-view"
          circle
        ></el-button>
          </template>
        </el-table-column>
        <el-table-column label="近期指标变化" width="80">
          <template slot-scope="scope">
            <el-button
              @click="viewHealth(scope.row)"
              type="success"
              icon="el-icon-view"
              circle
            ></el-button>
          </template>
        </el-table-column>
        <el-table-column label="进行康复评估" width="80">
        <template slot-scope="scope">
          <el-button
            @click="evaluation(scope.row.id)"
            type="primary"
            icon="el-icon-edit"
            circle
          ></el-button>
        </template>
        </el-table-column>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="name" label="昵称" width="80"></el-table-column>
        <el-table-column prop="age" label="年龄" width="80"></el-table-column>

        <el-table-column
          prop="gender"
          label="性别"
          width="80"
        ></el-table-column>

        <el-table-column
          prop="height"
          label="身高/cm"
          width="80"
        ></el-table-column>

        <el-table-column
          prop="weight"
          label="体重/kg"
          width="80"
        ></el-table-column>

        <el-table-column
          prop="bloodSugar"
          label="血糖"
          width="80"
        ></el-table-column>

        <el-table-column
          prop="bloodPressure"
          label="血压"
          width="80"
        ></el-table-column>

        <el-table-column
          prop="weight"
          label="体重/kg"
          width="80"
        ></el-table-column>

        <el-table-column
          prop="bloodLipid"
          label="血脂"
          width="80"
        ></el-table-column>

        <el-table-column
          prop="heartRate"
          label="心率/分钟"
          width="80"
        ></el-table-column>

        <el-table-column
          prop="vision"
          label="视力"
          width="80"
        ></el-table-column>

        <el-table-column
          prop="sleepDuration"
          label="睡眠时长"
          width="80"
        ></el-table-column>

        <el-table-column
          prop="sleepQuality"
          label="睡眠质量"
          width="80"
        ></el-table-column>

        <el-table-column
          prop="heartRate"
          label="心率/分钟"
          width="80"
        ></el-table-column>

        <el-table-column
          prop="heartRate"
          label="心率/分钟"
          width="80"
        ></el-table-column>

        <el-table-column prop="smoking" label="是否抽烟" width="80">
          <template slot-scope="scope">
            <span v-if="scope.row.smoking">是</span>
            <span v-else>否</span>
          </template></el-table-column
        >

        <el-table-column prop="drinking" label="是否喝酒" width="80">
          <template slot-scope="scope">
            <span v-if="scope.row.smoking">是</span>
            <span v-else>否</span>
          </template></el-table-column
        >

        <el-table-column prop="exercise" label="是否康复" width="80">
          <template slot-scope="scope">
            <span v-if="scope.row.smoking">是</span>
            <span v-else>否</span>
          </template></el-table-column
        >

        <el-table-column
          prop="foodTypes"
          label="喜好食物"
          width="80"
        ></el-table-column>

        <el-table-column
          prop="waterConsumption"
          label="饮水量"
          width="80"
        ></el-table-column>

        <el-table-column label="操作" width="180">
          <!-- 删除和修改按钮 -->
          <template slot-scope="scope">
            <el-button
              @click="openEditUi(scope.row.id)"
              type="primary"
              icon="el-icon-edit"
              circle
            ></el-button>
            <el-button
              @click="deleteBody(scope.row)"
              type="danger"
              icon="el-icon-delete"
              circle
            ></el-button>
<!--            <el-button-->
<!--              @click="viewHealthAssessment(scope.row)"-->
<!--              type="success"-->
<!--              icon="el-icon-view"-->
<!--              circle-->
<!--            ></el-button>-->
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog
      title="康复评估"
      :visible.sync="evaluationDialogVisible"
      width="70%"
    >

      <el-button type="primary" @click="addNewEvaluation" style="margin-bottom: 20px;">新增评估</el-button>
      <el-table :data="evaluationList" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="evaluationDate" label="评估日期" width="120"><template slot-scope="scope">
          {{ formatDate(scope.row.evaluationDate) }}
        </template></el-table-column>
        <el-table-column prop="description" label="评估内容"></el-table-column>
        <el-table-column label="操作" width="180">
          <template slot-scope="scope">
            <el-button
              @click="editEvaluation(scope.row)"
              type="primary"
              icon="el-icon-edit"
              circle
            ></el-button>
            <el-button
              @click="deleteEvaluation(scope.row.id)"
              type="danger"
              icon="el-icon-delete"
              circle
            ></el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 新增/编辑评估表单 -->
      <el-dialog
        :title="evaluationForm.id ? '编辑评估' : '新增评估'"
        :visible.sync="evaluationFormVisible"
        append-to-body
        width="50%"
      >
        <el-form :model="evaluationForm" ref="evaluationFormRef" label-width="100px">
          <el-form-item label="评估日期" prop="evaluationDate">
            <el-date-picker
              v-model="evaluationForm.evaluationDate"
              type="date"
              placeholder="选择日期"
              value-format="yyyy-MM-dd"
            ></el-date-picker>
          </el-form-item>
          <el-form-item label="评估内容" prop="content">
            <el-input
              v-model="evaluationForm.description"
              type="textarea"
              :rows="3"
            ></el-input>
          </el-form-item>
<!--          <el-form-item label="评估结果" prop="result">-->
<!--            <el-select v-model="evaluationForm.result" placeholder="请选择">-->
<!--              <el-option label="优秀" value="优秀"></el-option>-->
<!--              <el-option label="良好" value="良好"></el-option>-->
<!--              <el-option label="一般" value="一般"></el-option>-->
<!--              <el-option label="较差" value="较差"></el-option>-->
<!--            </el-select>-->
<!--          </el-form-item>-->
        </el-form>
        <div slot="footer" class="dialog-footer">
          <el-button @click="evaluationFormVisible = false">取 消</el-button>
          <el-button type="primary" @click="saveEvaluation">确 定</el-button>
        </div>
      </el-dialog>
    </el-dialog>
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
      <el-form :model="bodyForm" ref="bodyFormRef">
        <el-form-item label="昵称" prop="name" :label-width="formLabelWidth">
          <el-input v-model="bodyForm.name" autocomplete="off"></el-input>
        </el-form-item>

        <el-form-item label="年龄" prop="age" :label-width="formLabelWidth">
          <el-input v-model="bodyForm.age" autocomplete="off"></el-input>
        </el-form-item>

        <el-form-item label="性别" prop="gender" :label-width="formLabelWidth">
          <el-input v-model="bodyForm.gender" autocomplete="off"></el-input>
        </el-form-item>

        <el-form-item
          label="身高/cm"
          prop="height"
          :label-width="formLabelWidth"
        >
          <el-input v-model="bodyForm.height" autocomplete="off"></el-input>
        </el-form-item>

        <el-form-item
          label="体重/kg"
          prop="weight"
          :label-width="formLabelWidth"
        >
          <el-input v-model="bodyForm.weight" autocomplete="off"></el-input>
        </el-form-item>

        <el-form-item
          label="血糖"
          prop="bloodSugar"
          :label-width="formLabelWidth"
        >
          <el-input v-model="bodyForm.bloodSugar" autocomplete="off"></el-input>
        </el-form-item>

        <el-form-item
          label="血压"
          prop="bloodPressure"
          :label-width="formLabelWidth"
        >
          <el-input
            v-model="bodyForm.bloodPressure"
            autocomplete="off"
          ></el-input>
        </el-form-item>

        <el-form-item
          label="血脂"
          prop="bloodLipid"
          :label-width="formLabelWidth"
        >
          <el-input v-model="bodyForm.bloodLipid" autocomplete="off"></el-input>
        </el-form-item>

        <el-form-item
          label="心率/分钟"
          prop="weight"
          :label-width="formLabelWidth"
        >
          <el-input v-model="bodyForm.heartRate" autocomplete="off"></el-input>
        </el-form-item>

        <el-form-item label="视力" prop="vision" :label-width="formLabelWidth">
          <el-input v-model="bodyForm.vision" autocomplete="off"></el-input>
        </el-form-item>

        <el-form-item
          label="睡眠时长/h"
          prop="sleepDuration"
          :label-width="formLabelWidth"
        >
          <el-input
            v-model="bodyForm.sleepDuration"
            autocomplete="off"
          ></el-input>
        </el-form-item>

        <el-form-item
          label="睡眠质量"
          prop="sleepQuality"
          :label-width="formLabelWidth"
        >
          <el-radio-group v-model="bodyForm.sleepQuality">
            <el-radio :label="1">好</el-radio>
            <el-radio :label="2">一般</el-radio>
            <el-radio :label="3">差</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item
          label="是否吸烟"
          prop="smoking"
          :label-width="formLabelWidth"
        >
          <el-switch
            v-model="bodyForm.smoking"

          ></el-switch>
        </el-form-item>

        <el-form-item
          label="是否喝酒"
          prop="drinking"
          :label-width="formLabelWidth"
        >
          <el-switch
            v-model="bodyForm.drinking"

          ></el-switch>
        </el-form-item>

        <el-form-item
          label="是否康复"
          prop="exercise"
          :label-width="formLabelWidth"
        >
          <el-switch v-model="bodyForm.exercise"></el-switch>
        </el-form-item>

        <el-form-item
          label="喜好食物"
          prop="foodTypes"
          :label-width="formLabelWidth"
        >
          <el-select
            v-model="bodyForm.foodTypes"
            placeholder="请选择摄入较多的食物种类"
          >
            <el-option label="蔬菜" value="蔬菜"></el-option>
            <el-option label="水果" value="水果"></el-option>
            <el-option label="肉类" value="肉类"></el-option>
            <el-option label="鱼类" value="鱼类"></el-option>
            <el-option label="豆类" value="豆类"></el-option>
            <el-option label="谷物" value="谷物"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item
          label="饮水量/ml"
          prop="waterConsumption"
          :label-width="formLabelWidth"
        >
          <el-input
            v-model="bodyForm.waterConsumption"
            autocomplete="off"
          ></el-input>
        </el-form-item>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="updateBody">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import userApi from "@/api/userManage";
import {
  addRehabilitationEvaluation,
  deleteRehabilitationEvaluationById,
  getRehabilitationEvaluationById,
  getRehabilitationEvaluationsByUser,
  updateRehabilitationEvaluation,
  deleteRehabilitationEvaluation
} from "@/api/rehabilitationEvaluation";
export default {
  data() {
    return {
      DoctorId:this.$store.state.user.userId,
      evaluationDialogVisible: false,
      evaluationFormVisible: false,
      evaluationList: [],
      evaluationForm: {
        id: null,
        userId: null,
        evaluationDate: '',
        description: '',
        result: '',
        suggestions: ''
      },
      currentUserId: null,
      bodyForm: {}, // 初始化为一个空对象
      bodyList: [],
      // 左边宽度
      formLabelWidth: "135px",
      // 设置默认值不可见
      dialogFormVisible: false,
      title: "",
      total: 0,
      searchModel: {
        pageNo: 1,
        // 默认显示数量
        pageSize: 10,
      },
      // 表单规则配置
      rules: {
        bodyType: [
          { required: true, message: "请输入康复类型", trigger: "blur" },
        ],
      },
    };
  },
  methods: {
    updateBody() {
      let isOk = true;
      // 触发表单的验证
      this.$refs.bodyFormRef.validate((valid) => {
        // 这边只有校验失败的时候才会进来,在外面定义一个 isok,校验失败会将他改成 false
        isOk = valid;
      });

      if (isOk) {
        // 提交验证给后台
        userApi.updateBody(this.bodyForm).then((response) => {
          // 成功提示
          this.$message({
            message: response.message,
            type: "success",
          });
          // 关闭对话框
          this.dialogFormVisible = false;
          // 刷新表格数据
          this.getBodyList();
        });
      } else {
        console.log("error submit!!");
        return false;
      }
    },
    // 点击康复评估按钮
    evaluation(id) {
      this.currentUserId = id;
      this.getEvaluationList(id);
      this.evaluationDialogVisible = true;
    },

    // 获取评估列表
    getEvaluationList(userId) {
      getRehabilitationEvaluationsByUser(userId).then(response => {
        console.log("ssssssssssss",response);

        this.evaluationList = Array.isArray(response.data) ? response.data : [response.data];
      });
    },

    // 新增评估
    addNewEvaluation() {
      this.evaluationForm = {
        doctorId:this.DoctorId,
        id: null,
        userId: this.currentUserId,
        evaluationDate: new Date().toISOString().split('T')[0],
        description: '',
      };
      this.evaluationFormVisible = true;
    },

    // 编辑评估
    editEvaluation(row) {
      // this.evaluationForm.evaluationDate = this.formatDate(row.evaluationDate);
      // this.evaluationForm = JSON.parse(JSON.stringify(row));
      this.evaluationFormVisible = true;
    },

    // 保存评估
    saveEvaluation() {
      const api = this.evaluationForm.id
        ? updateRehabilitationEvaluation
        : addRehabilitationEvaluation;

      api(this.evaluationForm).then(response => {
        this.$message.success(response.message);
        this.evaluationFormVisible = false;
        this.getEvaluationList(this.currentUserId);
      });
    },

    // 删除评估
    deleteEvaluation(id) {
      this.$confirm('确认删除该评估记录吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteRehabilitationEvaluationById(id).then(response => {
          this.$message.success(response.message);
          this.getEvaluationList(this.currentUserId);
        });
      });
    },
    viewHealthAssessment(row) {
      // 存储当前用户身体信息到本地存储
      localStorage.setItem("currentUserBodyInfo", JSON.stringify(row));

      // 跳转到健康评估页面，携带用户ID作为参数
      this.$router.push({
        path: "/test/test2",
        query: {
          userId: row.id,
        },
      });
    },
    //TODO
    viewHealth(row) {
      // 方式1：使用path跳转（需匹配路由配置）
      this.$router.push(`/bodyChange/${row.id}`)

      // 方式2：使用命名路由+params（推荐）
      this.$router.push({
        name: 'bodyChange',
        params: { id: row.id }
      })

      // 方式3：使用query传参（需调整路由配置去掉:id）
      // this.$router.push({ path: '/bodyChange', query: { id: row.id } })
    },
    // evaluation(id){
    //   getRehabilitationEvaluationById(id).then((response) => {
    //     console.log(response);
    //   })
    // },

    clearForm() {
      this.bodyForm = {};
      // 清除表单校验的提示信息
      this.$refs.bodyFormRef.clearValidate();
    },
    handleSizeChange(pageSize) {
      // 数据更新
      this.searchModel.pageSize = pageSize;
      this.getBodyList();
    },
    handleCurrentChange(pageNo) {
      this.searchModel.pageNo = pageNo;
      this.getBodyList();
    },
    // 用于查询用户列表
    getBodyList() {
      userApi.getBodyList(this.searchModel).then((response) => {
        console.log(response);

        this.bodyList = response.data.rows;
        // 将查询结果中的 total 属性赋值给 total
        this.total = response.data.total;
        console.log(this.bodyList);
      });
    },

    openEditUi(id) {
      this.title = "修改身体信息";
      // 根据id查询用户数据
      userApi.getBodyById(id).then((response) => {
        this.bodyForm = response.data;
      });

      this.dialogFormVisible = true;
    },

    formatDate(date) {
      if (!date) return '';
      if (typeof date === 'string') return date; // 假设 API 返回的已经是正确格式
      const d = new Date(date);
      const year = d.getFullYear();
      const month = String(d.getMonth() + 1).padStart(2, '0');
      const day = String(d.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
    },

    deleteBody(body) {
      this.$confirm(`确认删除 ${body.name} 这个身体信息吗？`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(() => {
          userApi.deleteBodyById(body.id).then((response) => {
            this.$message({
              type: "success",
              message: response.message,
            });
            this.getBodyList();
          });
        })
        .catch(() => {
          this.$message({
            type: "info",
            message: "已取消删除",
          });
        });
    },
  },
  // 加载时就查询一次
  created() {
    this.getBodyList();
    console.log(this.bodyList);
  },
};
</script>
<style scoped>
#search .el-input {
  width: 200px;
  margin-right: 20px;
}
.el-dialog .el-input {
  width: 43%;
}

/* 很美观的CSS样式 */
/* body {
    background: linear-gradient(to right, lightblue, lightpink);
    margin: 0;
    padding: 0;
    font-family: Arial, Helvetica, sans-serif;
  } */

/* 很美观的CSS卡片 */
.el-card {
  width: 80%;
  margin: 20px auto;
  border-radius: 20px;
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.3);
  overflow: hidden;
}

/* 很美观的CSS表格 */
.el-table {
  width: 100%;
  border-collapse: collapse;
}

/* 很美观的CSS表格标题 */
.el-table-column {
  background-color: lightblue;
  color: white;
  padding: 10px;
  border: 1px solid white;
  text-align: center;
}

/* 很美观的CSS表格数据 */
.el-table-column[type="index"],
.el-table-column[prop="id"],
.el-table-column[prop="username"],
.el-table-column[prop="phone"],
.el-table-column[prop="email"] {
  background-color: white;
  color: black;
  padding: 10px;
  border: 1px solid lightblue;
  text-align: center;
}

/* 很美观的CSS表格数据悬停效果 */
.el-table-column[type="index"]:hover,
.el-table-column[prop="id"]:hover,
.el-table-column[prop="username"]:hover,
.el-table-column[prop="phone"]:hover,
.el-table-column[prop="email"]:hover {
  background-color: lightpink;
  color: white;
}

/* 很美观的CSS按钮悬停效果 */
.el-button:hover {
  transform: scale(1.2);
}

/* 和这个代码一样的CSS */
.el-pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 20px;
}

/* 和这个代码一样的CSS总数 */
.el-pagination__total {
  color: #606266;
  margin-right: 20px;
}

/* 和这个代码一样的CSS每页显示条数 */
.el-pagination__sizes {
  display: flex;
  align-items: center;
  margin-right: 20px;
}

/* 和这个代码一样的CSS每页显示条数选择器 */
.el-pagination__sizes .el-select {
  width: 100px;
}

/* 和这个代码一样的CSS上一页按钮 */
.el-pagination__prev {
  display: flex;
  align-items: center;
  margin-right: 10px;
}

/* 和这个代码一样的CSS上一页按钮图标 */
.el-pagination__prev .el-icon {
  font-size: 20px;
  color: #409eff;
}

/* 和这个代码一样的CSS页码 */
.el-pagination__pager {
  display: flex;
  align-items: center;
  margin-right: 10px;
}

/* 和这个代码一样的CSS页码按钮 */
.el-pagination__pager button {
  width: 30px;
  height: 30px;
  border-radius: 4px;
  border: none;
  background-color: white;
  color: #606266;
  margin: 2px;
  transition: all 0.3s ease-in-out;
}

/* 和这个代码一样的CSS页码按钮悬停效果 */
.el-pagination__pager button:hover {
  background-color: #409eff;
  color: white;
}

/* 和这个代码一样的CSS当前页码按钮 */
.el-pagination__pager button.is-active {
  background-color: #409eff;
  color: white;
}

/* 和这个代码一样的CSS下一页按钮 */
.el-pagination__next {
  display: flex;
  align-items: center;
  margin-right: 10px;
}

/* 和这个代码一样的CSS下一页按钮图标 */
.el-pagination__next .el-icon {
  font-size: 20px;
  color: #409eff;
}

/* 和这个代码一样的CSS跳转输入框 */
.el-pagination__jump {
  display: flex;
  align-items: center;
}

/* 和这个代码一样的CSS跳转输入框标签 */
.el-pagination__jump label {
  color: #606266;
}

/* 和这个代码一样的CSS跳转输入框输入框 */
.el-pagination__jump input {
  width: 50px;
  height: 30px;
  border-radius: 4px;
  border: none;
}
</style>
