<script setup lang="ts">
import { reactive, watch } from 'vue'
import { addRole, updateRole } from '@/api/role'
import type { RoleInfo } from '@/api/role'

const props = defineProps<{ visible: boolean; role: RoleInfo | null }>()
const emit = defineEmits<{ 'update:visible': [val: boolean]; saved: [] }>()

const form = reactive({ roleName: '', roleKey: '', roleSort: 0, status: 1, remark: '' })
const formRef = ref()
const saving = ref(false)
const isEdit = computed(() => !!props.role)

watch(() => props.visible, (val) => {
  if (val && props.role) {
    Object.assign(form, props.role)
  } else if (val) {
    Object.assign(form, { roleName: '', roleKey: '', roleSort: 0, status: 1, remark: '' })
  }
})

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) {
      await updateRole(props.role!.id, form)
    } else {
      await addRole(form)
    }
    ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
    emit('saved')
  } finally { saving.value = false }
}
</script>

<template>
  <el-dialog :model-value="visible" :title="isEdit ? '编辑角色' : '新增角色'" width="480px"
    @update:model-value="emit('update:visible', $event)">
    <el-form ref="formRef" :model="form" label-width="80px">
      <el-form-item label="角色名称" prop="roleName" :rules="[{ required: true }]">
        <el-input v-model="form.roleName" />
      </el-form-item>
      <el-form-item label="角色标识" prop="roleKey" :rules="[{ required: true }]">
        <el-input v-model="form.roleKey" :disabled="isEdit" />
      </el-form-item>
      <el-form-item label="排序" prop="roleSort">
        <el-input-number v-model="form.roleSort" :min="0" />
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
