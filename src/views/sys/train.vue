<template>
  <div>

    <el-card id="search">
      <el-row>
        <el-col :span="23">
          <el-input
            v-model="searchModel.userId"
            placeholder="用户ID"
            clearable
          ></el-input>
          <el-button
            @click="getTrainingList"
            type="primary"
            round
            icon="el-icon-search"
          >查询</el-button>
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
      <el-table :data="trainingList" stripe style="width: 100%">
        <el-table-column prop="id" label="指导ID" width="100"></el-table-column>
        <el-table-column prop="userId" label="用户ID" width="100"></el-table-column>
<!--        <el-table-column prop="doctorId" label="医生ID" width="100"></el-table-column>-->
        <el-table-column prop="trainingContent" label="训练内容"></el-table-column>

        <el-table-column prop="trainingDate" label="训练日期" width="120">
          <template slot-scope="scope">
            {{ formatDate(scope.row.trainingDate) }}
          </template>
        </el-table-column>

        <!-- 新增示例视频列 -->
        <el-table-column label="示例视频" width="180">
          <template slot-scope="scope">
            <el-button
              type="primary"
              icon="el-icon-video-camera"
              circle
              @click="viewVideo(scope.row.video)"
              :disabled="!scope.row.video"
            ></el-button>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="180">
          <template slot-scope="scope">
            <el-button
              @click="openEditUi(scope.row.id)"
              type="primary"
              icon="el-icon-edit"
              circle
            ></el-button>
            <el-button
              @click="deleteTraining(scope.row)"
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

    <!-- 编辑对话框 -->
    <el-dialog
      @close="clearForm"
      :title="title"
      :visible.sync="dialogFormVisible"
    >
      <el-form :model="trainingForm" ref="trainingFormRef" :rules="rules">

        <el-form-item label="用户ID" prop="userId" :label-width="formLabelWidth">
          <el-input v-model.number="trainingForm.userId" autocomplete="off"></el-input>
        </el-form-item>

        <el-form-item label="训练内容" prop="trainingContent" :label-width="formLabelWidth">
          <el-input
            type="textarea"
            :rows="4"
            v-model="trainingForm.trainingContent"
            autocomplete="off"
          ></el-input>
        </el-form-item>

        <el-form-item label="训练日期" prop="trainingDate" :label-width="formLabelWidth">
          <el-date-picker
            v-model="trainingForm.trainingDate"
            type="date"
            placeholder="选择日期"
            value-format="yyyy-MM-dd"
          ></el-date-picker>
        </el-form-item>

        <!-- 上传视频 -->
        <el-form-item label="上传视频" :label-width="formLabelWidth">
          <el-upload
            ref="videoUpload"
            action="http://localhost:8080/file/upload"
            :limit="1"
            :on-success="handleVideoUploadSuccess"
            :on-remove="handleVideoRemove"
            accept="video/*"
            :show-file-list="false"
          >
            <el-button type="primary">上传视频</el-button>
          </el-upload>
          <span v-if="trainingForm.video">已上传: {{ trainingForm.video }}</span>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="saveTraining">确 定</el-button>
      </div>
    </el-dialog>
    <el-dialog
      :visible.sync="videoDialogVisible"
      width="50%"
      title="播放示例视频"
      @close="stopVideo"
    >
      <div v-if="currentVideoUrl">
        <video
          ref="videoPlayer"
          :src="currentVideoUrl"
          controls
          autoplay
          style="width: 100%;"
        ></video>
      </div>
      <div v-else>
        <p>视频加载失败</p>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import rehabilitationApi from "@/api/rehabilitationApi";
import  userApi from  "@/api/userManage"
import {getPatientsByDoctorId,getTrainByDoctorId} from "@/api/user"
export default {
  data() {
    return {
      UserId:this.$store.state.user.userId,
      doctorId:null,
      videoDialogVisible: false, // 控制视频对话框的显示/隐藏
      currentVideoUrl: "", // 当前播放的视频 URL
      formLabelWidth: "135px",
      dialogFormVisible: false,
      trainingForm: {
        video: "", // 新增视频字段
      },
      title: "",
      total: 0,
      trainingList: [],

      searchModel: {
        pageNo: 1,
        pageSize: 10,
        userId: null,
      },

      rules: {
        userId: [
          { required: true, message: "请输入用户ID", trigger: "blur" },
          { type: "number", message: "用户ID必须为数字", trigger: "blur" },
        ],
        trainingContent: [
          { required: true, message: "请输入训练内容", trigger: "blur" },
          {
            min: 5,
            max: 1000,
            message: "长度需要在 5 到 1000 个字符",
            trigger: "blur",
          },
        ],
        trainingDate: [
          { required: true, message: "请选择训练日期", trigger: "blur" },
        ],
      },
    };
  },

  methods: {

    handleVideoUploadSuccess(response) {
      this.$message.success("视频上传成功");
      // 后端返回的视频URL
      this.trainingForm.video = response; // 假设后端返回的视频访问URL
    },

    // 移除视频回调
    handleVideoRemove() {
      this.trainingForm.video = ""; // 清空视频URL
    },
    // 播放视频
    viewVideo(videoUrl) {
      if (videoUrl) {
        this.currentVideoUrl = videoUrl;
        this.videoDialogVisible = true; // 打开对话框
      } else {
        this.$message.error("无效的视频链接");
      }
    },
    // 停止播放视频
    stopVideo() {
      this.videoDialogVisible = false;
      const videoPlayer = this.$refs.videoPlayer;
      if (videoPlayer) {
        videoPlayer.pause(); // 停止视频播放
      }
    },
    formatDate(date) {
      if (!date) return "";
      const d = new Date(date);
      const year = d.getFullYear();
      const month = String(d.getMonth() + 1).padStart(2, "0");
      const day = String(d.getDate()).padStart(2, "0");
      return `${year}-${month}-${day}`;
    },

    handleSizeChange(pageSize) {
      this.searchModel.pageSize = pageSize;
      this.getTrainingList();
    },

    handleCurrentChange(pageNo) {
      this.searchModel.pageNo = pageNo;
      this.getTrainingList();
    },

    // getTrainingList() {
    //   rehabilitationApi
    //     .getTrainingList(
    //       this.searchModel.pageNo,
    //       this.searchModel.pageSize,
    //       this.searchModel.userId
    //     )
    //     .then((response) => {
    //       this.trainingList = response.data.records;
    //       this.total = response.data.total;
    //     });
    // },
    //TODO  刚查询完根据当前用户查询医生id   下一步如果医生id为空展示全部训练信息 否则 根据医生id展示训练信息
    //跟据UserId查询DoctorId
    async getDoctorId() {
      try {
        const response = await userApi.getUserById(this.UserId);
        this.doctorId = response.data.doctorId;
        console.log("dddddddddddd", response.data);
        console.log(this.doctorId);
        await this.getTrainingList();
      } catch (error) {
        console.error("Error fetching doctorId:", error);
      }
    },

    async getTrainingList() {
      try {
        console.log("doctorId", this.doctorId);
        if (this.doctorId!= null) {
          const response = await rehabilitationApi.getTrainingList(
            this.searchModel.pageNo,
            this.searchModel.pageSize,
            this.searchModel.userId
          );
          this.trainingList = response.data.records;
          this.total = response.data.total;
        } else {
          const response = await getTrainByDoctorId(this.UserId);
          this.trainingList = response.data;
          this.total = 20;
        }
      } catch (error) {
        console.error("Error fetching training list:", error);
      }
    },
    openEditUi(id) {
      if (id == null) {
        this.title = "新增训练计划";
        this.trainingForm = { video: "" }; // 初始化视频字段
      } else {
        this.title = "修改训练计划";
        rehabilitationApi.getTrainingDetail(id).then((response) => {
          const data = response.data;

          // 转换日期为字符串格式
          if (data.trainingDate) {
            const d = new Date(data.trainingDate);
            const year = d.getFullYear();
            const month = String(d.getMonth() + 1).padStart(2, "0");
            const day = String(d.getDate()).padStart(2, "0");
            data.trainingDate = `${year}-${month}-${day}`;
          }

          this.trainingForm = data;
        });
      }
      this.dialogFormVisible = true;
    },

    saveTraining() {
      this.$refs.trainingFormRef.validate((valid) => {
        if (valid) {
          if (this.trainingForm.id) {
            // 更新
            rehabilitationApi
              .updateTraining(this.trainingForm.id, this.trainingForm)
              .then(() => {
                this.$message({
                  message: "更新成功",
                  type: "success",
                });
                this.dialogFormVisible = false;
                this.getTrainingList();
              });
          } else {
            // 新增
            rehabilitationApi.createTraining(this.trainingForm).then(() => {
              this.$message({
                message: "创建成功",
                type: "success",
              });
              this.dialogFormVisible = false;
              this.getTrainingList();
            });
          }
        }
      });
    },

    deleteTraining(training) {
      this.$confirm(
        `确认删除 ID为 ${training.id} 的训练计划吗？`,
        "提示",
        {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        }
      )
        .then(() => {
          rehabilitationApi.deleteTraining(training.id).then(() => {
            this.$message({
              type: "success",
              message: "删除成功",
            });
            this.getTrainingList();
          });
        })
        .catch(() => {
          this.$message({
            type: "info",
            message: "已取消删除",
          });
        });
    },

    clearForm() {
      this.trainingForm = {};
      this.$refs.trainingFormRef.clearValidate();
    },
  },

  created() {
    this.getDoctorId();
    // this.getTrainingList();

  },
};
</script>

<style>
#search .el-input {
  width: 200px;
  margin-right: 20px;
}
.el-dialog .el-input {
  width: 80%;
}
</style>
