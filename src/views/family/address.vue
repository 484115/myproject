<template>
  <div class="app-container">
    <el-card>
      <div slot="header">
        <span>家庭地址管理</span>
      </div>

      <el-form :model="addressForm" label-width="100px">
        <el-form-item label="省份">
          <el-input v-model="addressForm.province" />
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="addressForm.city" />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="addressForm.detailedAddress" type="textarea" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="saveAddress">保存地址</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { getFamilyAddress, updateFamilyAddress } from '@/api/family'

export default {
  data() {
    return {
      addressForm: {
        province: '',
        city: '',
        detail: ''
      }
    }
  },
  created() {
    this.fetchAddress()
  },
  methods: {
    async fetchAddress() {
      try {
        const response = await getFamilyAddress()
        if (response.data) {
          console.log('获取地址成功:', response.data)
          this.addressForm = response.data
        }
      } catch (error) {
        console.error('获取地址失败:', error)
      }
    },
    async saveAddress() {
      try {
        await updateFamilyAddress(this.addressForm)
        this.$message.success('地址保存成功')
      } catch (error) {
        this.$message.error('地址保存失败')
        console.error('保存地址失败:', error)
      }
    }
  }
}
</script>
