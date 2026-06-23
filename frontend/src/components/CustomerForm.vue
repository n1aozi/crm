<template>
  <el-dialog :title="title" v-model="dialogVisible" width="500px" @close="handleClose">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="客户名称" prop="customerName">
        <el-input v-model="form.customerName" placeholder="请输入客户名称" />
      </el-form-item>
      <el-form-item label="所属行业" prop="industry">
        <el-select v-model="form.industry" placeholder="请选择行业">
          <el-option label="互联网" value="互联网" />
          <el-option label="通信" value="通信" />
          <el-option label="消费电子" value="消费电子" />
          <el-option label="金融" value="金融" />
          <el-option label="教育" value="教育" />
          <el-option label="医疗" value="医疗" />
          <el-option label="制造业" value="制造业" />
          <el-option label="其他" value="其他" />
        </el-select>
      </el-form-item>
      <el-form-item label="客户来源" prop="source">
        <el-select v-model="form.source" placeholder="请选择来源">
          <el-option label="官网咨询" value="官网咨询" />
          <el-option label="电话" value="电话" />
          <el-option label="推荐" value="推荐" />
          <el-option label="校企合作" value="校企合作" />
          <el-option label="展会" value="展会" />
          <el-option label="其他" value="其他" />
        </el-select>
      </el-form-item>
      <el-form-item label="客户等级" prop="level">
        <el-select v-model="form.level" placeholder="请选择等级">
          <el-option label="L1 - 潜在客户" :value="1" />
          <el-option label="L2 - 普通客户" :value="2" />
          <el-option label="L3 - 重点客户" :value="3" />
          <el-option label="L4 - 核心客户" :value="4" />
          <el-option label="L5 - 战略客户" :value="5" />
        </el-select>
      </el-form-item>
      <el-form-item label="地区" prop="region">
        <el-input v-model="form.region" placeholder="请输入地区" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="form.status" placeholder="请选择状态">
          <el-option label="有效" :value="1" />
          <el-option label="无效" :value="0" />
          <el-option label="公海" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="loading">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import type { Customer } from '@/api/customer'
import { createCustomer, updateCustomer } from '@/api/customer'

const props = defineProps<{
  visible: boolean
  editData?: Customer | null
}>()

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'success'): void
}>()

const formRef = ref()
const loading = ref(false)

const dialogVisible = computed({
  get: () => props.visible,
  set: (value) => {
    if (!value) {
      emit('close')
    }
  }
})

const title = computed(() => props.editData ? '编辑客户' : '新增客户')

const form = ref<Customer>({
  customerName: '',
  industry: '',
  source: '',
  level: 1,
  region: '',
  status: 1,
  remark: ''
})

const rules = {
  customerName: [{ required: true, message: '请输入客户名称', trigger: 'blur' }]
}

watch(() => props.visible, (val) => {
  if (val && props.editData) {
    form.value = { ...props.editData }
  } else if (val) {
    form.value = {
      customerName: '',
      industry: '',
      source: '',
      level: 1,
      region: '',
      status: 1,
      remark: ''
    }
  }
})

const handleClose = () => {
  emit('close')
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    loading.value = true
    try {
      if (props.editData?.id) {
        await updateCustomer(props.editData.id, form.value)
      } else {
        await createCustomer(form.value)
      }
      emit('success')
      emit('close')
    } catch (error) {
      console.error('保存客户失败', error)
    } finally {
      loading.value = false
    }
  })
}
</script>