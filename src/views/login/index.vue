<template>
  <div class="login-container">
    
    <video 
      class="video-bg" 
      autoplay 
      loop 
      muted 
      playsinline
      src="../../assets/404_images/bg1.mp4" 
    ></video>

    <div class="login-card">
      
      <div class="logo-container">
       <img :src="randomLogoSrc" alt="logo" class="logo" />
      </div>
      
      <div class="header-container">
        <h2 class="title">登录账户</h2>
        <p class="subtitle">请输入您的凭据继续</p>
      </div>

      <el-form
        ref="loginForm"
        :model="loginForm"
        :rules="loginRules"
        class="login-form"
        auto-complete="on"
      >
        <div class="input-label">用户名 <span class="required">*</span></div>
        <el-form-item prop="username">
          <el-input
            ref="username"
            v-model="loginForm.username"
            placeholder="请输入用户名"
            name="username"
            type="text"
            tabindex="1"
            auto-complete="on"
            prefix-icon="el-icon-user"
          />
        </el-form-item>

        <div class="input-label">密码 <span class="required">*</span></div>
        <el-form-item prop="password">
          <el-input
            :key="passwordType"
            ref="password"
            v-model="loginForm.password"
            :type="passwordType"
            placeholder="请输入密码"
            name="password"
            tabindex="2"
            auto-complete="on"
            prefix-icon="el-icon-lock"
            @keyup.enter.native="handleLogin"
          >
            <i slot="suffix" class="el-icon-view el-input__icon show-pwd" @click="showPwd"></i>
          </el-input>
        </el-form-item>

        <div class="action-row">
          <el-checkbox v-model="rememberMe" class="remember-checkbox">记住我</el-checkbox>
          <span class="forgot-link" @click="handleForgotPwd">忘记密码？</span>
        </div>

        <el-button
          :loading="loading"
          type="primary"
          class="login-btn"
          @click.native.prevent="handleLogin"
        >
          登 录 <i class="el-icon-right" style="margin-left: 5px;"></i>
        </el-button>

        <div class="divider">
          <span class="divider-text">还没有账户？</span>
        </div>

        <el-button
          class="register-btn"
          plain
          @click.native.prevent="handleRegister"
        >
          创建账户
        </el-button>
      </el-form>
    </div>
  </div>
</template>

<script>
// 注意：确保 validUsername 的路径是正确的
import { validUsername } from "@/utils/validate";

export default {
  name: "Login",
  data() {
    const validateUsername = (rule, value, callback) => {
      if (!validUsername(value)) {
        callback(new Error("请输入正确的用户名"));
      } else {
        callback();
      }
    };
    const validatePassword = (rule, value, callback) => {
      if (value.length < 6) {
        callback(new Error("输入的密码不能少于6位"));
      } else {
        callback();
      }
    };
    
    return {
      loginForm: {
        username: "",
        password: "",
      },
      loginRules: {
        username: [{ required: true, trigger: "blur", validator: validateUsername }],
        password: [{ required: true, trigger: "blur", validator: validatePassword }],
      },
      loading: false,
      passwordType: "password",
      redirect: undefined,
      rememberMe: false, // 记住我状态
      randomLogoSrc: "",
    };
  },
  watch: {
    $route: {
      handler: function (route) {
        this.redirect = route.query && route.query.redirect;
      },
      immediate: true,
    },
  },
  created() { // <--- 新增整个 created 块
    this.generateRandomLogo();
  },
  methods: {
    //logo随机显示
    generateRandomLogo() { // <--- 新增这个方法
      const randomIndex = Math.floor(Math.random() * 6) + 1;
      this.randomLogoSrc = require(`../../assets/404_images/${randomIndex}.jpg`);
    },

    showPwd() {
      if (this.passwordType === "password") {
        this.passwordType = "";
      } else {
        this.passwordType = "password";
      }
      this.$nextTick(() => {
        this.$refs.password.focus();
      });
    },
    handleLogin() {
      this.$refs.loginForm.validate((valid) => {
        if (valid) {
          this.loading = true;
          // 如果勾选了记住我，可在此处处理缓存逻辑
          
          this.$store
            .dispatch("user/login", this.loginForm)
            .then(() => {
              this.$router.push({ path: this.redirect === undefined ? "/front/index" : this.redirect || "/front/index" });
              this.loading = false;
            })
            .catch(() => {
              this.loading = false;
            });
        } else {
          console.log("error submit!!");
          return false;
        }
      });
    },
    
    handleRegister() {
      this.$router.push({ path: "/register" });
    },
    handleForgotPwd() {
      this.$message.info("开发中：即将跳转到找回密码页面");
      // this.$router.push({ path: "/forgot-password" });
    }
  },
};
</script>

<style lang="scss" scoped>
$bg: #2d3a4b;
$theme_color: #48c7c7; /* 青色主题色 */
$text_main: #333333;
$text_sub: #999999;

.login-container {
  position: relative;
  min-height: 100vh;
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden; /* 防止视频比例超出导致滚动条 */
  background-color: $bg; /* 视频未加载时的底色 */

  /* 视频背景样式 */
  .video-bg {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    object-fit: cover; /* 让视频保持比例并铺满屏幕 */
    z-index: 0;
  }

  /* 登录卡片样式 */
  .login-card {
    position: relative;
    z-index: 1; /* 确保盖在视频上方 */
    width: 400px;
    background-color: rgba(255, 255, 255, 0.5); /* 90%透明度的白色 */
    backdrop-filter: blur(8px); /* 毛玻璃磨砂效果 */
    border-radius: 16px;
    padding: 40px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
    box-sizing: border-box;
  }

  .logo-container {
    text-align: center;
    margin-bottom: 10px;
    
    .logo {
      width: 60px;
      height: 60px;
      border-radius: 50%;
      object-fit: cover;
    }
  }

  .header-container {
    text-align: center;
    margin-bottom: 35px;

    .title {
      font-size: 24px;
      color: $text_main;
      margin: 10px 0;
      font-weight: 600;
    }

    .subtitle {
      font-size: 13px;
      color: $text_sub;
      margin: 0;
    }
  }

  .login-form {
    .input-label {
      font-size: 13px;
      color: #666;
      margin-bottom: 8px;
      
      .required {
        color: #ff4d4f;
      }
    }

    ::v-deep .el-input__inner {
      height: 44px;
      line-height: 44px;
      background-color: #f7f8fa;
      border: 1px solid #ebedf0;
      border-radius: 8px;
      color: $text_main;
      padding-left: 35px;

      &:focus {
        border-color: $theme_color;
        background-color: #ffffff;
      }
    }

    ::v-deep .el-input__prefix {
      left: 10px;
      color: #999;
      display: flex;
      align-items: center;
    }

    .show-pwd {
      cursor: pointer;
      color: #999;
      display: flex;
      align-items: center;
      height: 100%;
      padding: 0 5px;
      
      &:hover {
        color: $theme_color;
      }
    }

    .action-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-top: -10px;
      margin-bottom: 25px;

      .remember-checkbox {
        ::v-deep .el-checkbox__label {
          font-size: 13px;
          color: #666;
        }
        ::v-deep .el-checkbox__input.is-checked .el-checkbox__inner {
          background-color: $theme_color;
          border-color: $theme_color;
        }
        ::v-deep .el-checkbox__input.is-checked + .el-checkbox__label {
          color: $theme_color;
        }
      }

      .forgot-link {
        font-size: 13px;
        color: $theme_color;
        cursor: pointer;
        
        &:hover {
          opacity: 0.8;
        }
      }
    }

    .login-btn {
      width: 100%;
      height: 44px;
      border-radius: 8px;
      background-color: $theme_color;
      border-color: $theme_color;
      font-size: 16px;
      font-weight: 500;
      letter-spacing: 2px;
      
      &:hover, &:focus {
        background-color: lighten($theme_color, 5%);
        border-color: lighten($theme_color, 5%);
      }
    }

    .divider {
      position: relative;
      text-align: center;
      margin: 30px 0;
      
      &::before, &::after {
        content: '';
        position: absolute;
        top: 50%;
        width: calc(50% - 60px);
        height: 1px;
        background-color: #ebedf0;
      }
      &::before {
        left: 0;
      }
      &::after {
        right: 0;
      }
      
      .divider-text {
        font-size: 13px;
        //color: #999;
        color: #fff;
        /* 为了配合半透明卡片，给文字背景加一点颜色遮挡线条 */
        //background-color: #fafbfc; 
        padding: 0 10px;
        position: relative;
        z-index: 2;
      }
    }

    .register-btn {
      width: 100%;
      height: 44px;
      border-radius: 8px;
      font-size: 15px;
      color: #666;
      border-color: #ebedf0;
      
      &:hover, &:focus {
        color: $theme_color;
        border-color: $theme_color;
        background-color: #f2fbfb;
      }
    }
  }
}
</style>