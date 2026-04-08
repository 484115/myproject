  <template>
    <div class="user-info">
      <h1 class="title">个人信息</h1>

      <el-card  class="info-card">
        <!-- 头像展示与上传 -->
        <div class="avatar-container">
          <el-upload
            class="avatar-uploader"
            :action=uploadUrl
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :before-upload="beforeAvatarUpload"
            :disabled="!isEditing"
          >
            <img v-if="user.avatar" :src="user.avatar" class="avatar" alt="用户头像" />
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
            <div v-if="isEditing" class="avatar-edit-hint"></div>
          </el-upload>
        </div>

        <el-form :model="user" label-width="120px" class="form" :disabled="!isEditing">
          <!-- 保持原有表单内容不变 -->
          <el-form-item label="姓名">
            <el-input v-if="isEditing" v-model="user.name" placeholder="请输入姓名" />
            <span v-else class="info-value">{{ user.name }}</span>
          </el-form-item>
          <el-form-item
            v-if="role !== 'admin' && role !== 'doctor'"
            label="患有疾病"
          >
            <el-input v-if="isEditing" v-model="user.diseaseName" disabled />
            <span v-else class="info-value">{{ user.diseaseName }}</span>
          </el-form-item>
          <el-form-item label="性别">
            <el-radio-group v-if="isEditing" v-model="user.gender">
              <el-radio label="男">男</el-radio>
              <el-radio label="女">女</el-radio>
            </el-radio-group>
            <span v-else class="info-value">{{ user.gender }}</span>
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-if="isEditing" v-model="user.email" placeholder="请输入邮箱" />
            <span v-else class="info-value">{{ user.email }}</span>
          </el-form-item>
          <el-form-item label="手机号码">
            <el-input v-if="isEditing" v-model="user.phone" placeholder="请输入手机号码" />
            <span v-else class="info-value">{{ user.phone }}</span>
          </el-form-item>
          <el-form-item label="地址">
            <el-input v-if="isEditing" v-model="user.address" placeholder="请输入地址" />
            <span v-else class="info-value">{{ user.address }}</span>
          </el-form-item>
        </el-form>
      </el-card>
      <div class="button-container">
        <el-button v-if="!isEditing" type="primary" @click="toggleEditMode" class="edit-button">修改</el-button>
        <el-button v-if="isEditing" type="success" @click="saveUserInfo" class="save-button">保存</el-button>
        <el-button v-if="isEditing" type="warning" @click="cancelEdit" class="cancel-button">取消</el-button>
        <el-button type="info" @click="fetchUserInfo" class="refresh-button">刷新</el-button>
      </div>
    </div>
  </template>

  <script>
  import { mapMutations } from "vuex";
  import userApi from "@/api/userManage";

  export default {
    name: "UserInfoDisplay",
    data() {
      return {
        uploadUrl:process.env.VUE_APP_BASE_API+ '/ossfile/upload',
        role: this.$store.getters.roles[0],
        user: {
          avatar: "", // 头像URL
          name: "",
          diseaseName: "",
          gender: "",
          email: "",
          phone: "",
          address: "",
        },
        isEditing: false,
      };
    },
    methods: {
      ...mapMutations({
        updateAvatar: "user/SET_AVATAR", // Mutation 用于更新 Vuex 中的头像
      }),

      // 获取用户信息
      async fetchUserInfo() {
        const userId = this.$store.getters.userId;
        if (!userId) {
          this.$message.error("无法获取用户 ID！");
          return;
        }
        try {
          const response = await userApi.getUserById(userId);
          if (response && response.data) {
            this.user = response.data;
            this.$message.success("用户信息加载成功！");
          } else {
            this.$message.error("未找到用户信息！");
          }
        } catch (error) {
          this.$message.error("加载用户信息失败，请稍后重试！");
        }
      },

      // 头像上传成功回调
      handleAvatarSuccess(res) {
        this.user.avatar = res.data; // 本地预览
        this.$message.success("头像上传成功！");
      },

      // 上传前校验
      beforeAvatarUpload(file) {
        const isJPG = file.type === "image/jpeg" || file.type === "image/png";
        const isLt2M = file.size / 1024 / 1024 < 2;

        if (!isJPG) {
          this.$message.error("上传头像图片只能是 JPG/PNG 格式!");
        }
        if (!isLt2M) {
          this.$message.error("上传头像图片大小不能超过 2MB!");
        }
        return isJPG && isLt2M;
      },

      // 切换编辑模式
      toggleEditMode() {
        this.isEditing = true;
      },

      // 保存用户信息
      async saveUserInfo() {
        try {
          const response = await userApi.saveUser(this.user);
          if (response) {
            this.$message.success("用户信息保存成功！");
            this.isEditing = false;

            // 更新 Vuex store 中的头像信息
            this.updateAvatar(this.user.avatar);

            this.fetchUserInfo(); // 重新加载用户信息
          }
        } catch (error) {
          this.$message.error("保存失败，请稍后重试！");
        }
      },

      // 取消编辑
      cancelEdit() {
        this.isEditing = false;
        this.fetchUserInfo(); // 取消编辑时重新加载原始数据
      },
    },
    created() {
      this.fetchUserInfo();
    },
  };
  </script>

  <style scoped>
  /* 保持原有样式不变 */
  .user-info {
    max-width: 700px;
    margin: 50px auto;
    padding: 20px;
    background: linear-gradient(to bottom, #f0f8ff, #e6f7ff);
    border-radius: 15px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  }

  .title {
    font-size: 28px;
    font-weight: bold;
    text-align: center;
    color: #333;
    margin-bottom: 30px;
  }

  .info-card {
    background-color: #ffffff;
    border-radius: 10px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
    padding: 20px;
    margin-bottom: 20px;
  }

  .loading-card {
    text-align: center;
    padding: 50px 0;
    background-color: #fff;
    border-radius: 10px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  }

  .avatar-container {
    display: flex;
    justify-content: center;
    margin-bottom: 20px;
  }

  /* 新增头像上传样式 */
  .avatar-uploader {
    position: relative;
    display: inline-block;
  }

  .avatar-uploader .avatar {
    width: 120px;
    height: 120px;
    border-radius: 50%;
    box-shadow: 0 4px 10px rgba(0, 0, 0, 0.15);
    object-fit: cover;
    cursor: pointer;
    transition: all 0.3s;
  }

  .avatar-uploader .avatar:hover {
    opacity: 0.8;
  }

  .avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 120px;
    height: 120px;
    line-height: 120px;
    text-align: center;
    border: 1px dashed #d9d9d9;
    border-radius: 50%;
    cursor: pointer;
    transition: all 0.3s;
  }

  .avatar-uploader-icon:hover {
    border-color: #409EFF;
  }

  .avatar-edit-hint {
    position: absolute;
    bottom: -25px;
    left: 0;
    right: 0;
    text-align: center;
    font-size: 12px;
    color: #409EFF;
  }

  /* 保持原有表单和按钮样式不变 */
  .form {
    margin-top: 20px;
  }

  .info-value {
    font-size: 16px;
    font-weight: 500;
    color: #555;
  }

  .button-container {
    display: flex;
    justify-content: center;
    gap: 10px;
    margin-top: 20px;
  }

  .edit-button,
  .save-button,
  .cancel-button,
  .refresh-button {
    border-radius: 8px;
    padding: 10px 20px;
    font-weight: bold;
    transition: all 0.3s ease;
  }

  .edit-button {
    background-color: #1e90ff;
    color: #fff;
  }

  .edit-button:hover {
    background-color: #187bcd;
  }

  .save-button {
    background-color: #28a745;
    color: #fff;
  }

  .save-button:hover {
    background-color: #218838;
  }

  .cancel-button {
    background-color: #ffc107;
    color: #fff;
  }

  .cancel-button:hover {
    background-color: #e0a800;
  }

  .refresh-button {
    background-color: #17a2b8;
    color: #fff;
  }

  .refresh-button:hover {
    background-color: #138496;
  }
  </style>
