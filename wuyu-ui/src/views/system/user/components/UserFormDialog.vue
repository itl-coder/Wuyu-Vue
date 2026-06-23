<script setup lang="ts">
import { reactive, watch } from 'vue'
import { addUser, updateUser } from '@/api/user'
import type { UserInfo } from 'types/user'

const props = defineProps<{ visible: boolean; user: UserInfo | null }>()
const emit = defineEmits<{ 'update:visible': [val: boolean]; saved: [] }>()

const form = reactive({ username: '', password: '', nickname: '', email: '', phone: '', status: 1 })
const formRef = ref()
const saving = ref(false)
const isEdit = computed(() => !!props.user)

watch(() => props.visible, (val) => {
  if (val && props.user) {
    Object.assign(form, props.user, { password: '' })
  } else if (val) {
    Object.assign(form, { username: '', password: '', nickname: '', email: '', phone: '', status: 1 })
  }
})

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) {
      await updateUser(props.user!.id, form)
    } else {
      await addUser(form)
    }
    ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
    emit('saved')
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <el-dialog
    :model-value="visible"
    :title="isEdit ? '编辑用户' : '新增用户'"
    width="520px"
    @update:model-value="emit('update:visible', $event)"
  >
    <el-form ref="formRef" :model="form" label-width="80px">
      <el-form-item label="用户名" prop="username" :rules="[{ required: true, message: '请输入用户名' }]">
        <el-input v-model="form.username" :disabled="isEdit" />
      </el-form-item>
      <el-form-item label="密码" prop="password" :rules="isEdit ? [] : [{ required: true, message: '请输入密码' }]">
        <el-input v-model="form.password" :placeholder="isEdit ? '留空则不修改密码' : '请输入密码'" show-password />
      </el-form-item>
      <el-form-item label="昵称" prop="nickname" :rules="[{ required: true, message: '请输入昵称' }]">
        <el-input v-model="form.nickname" />
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model="form.email" />
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="form.phone" />
      </el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="1">启用</el-radio>
          <el-radio :value="0">禁用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="emit('update:visible', false)">取消</el-button>
      <el-button type="primary" :loading="saving" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>
