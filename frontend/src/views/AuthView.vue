<template>
  <div class="auth-layout">
    <section class="auth-hero">
      <div class="auth-badge">Textile ERP</div>
      <h1>让接单、生产、仓库、财务处在同一个视图里</h1>
      <p>使用统一工作台串起销售录单、生产跟单、缸号入库和利润核算。</p>
      <ul class="auth-points">
        <li>注册后需管理员审核并分配角色</li>
        <li>销售、跟单、仓库、财务按角色控制菜单与接口</li>
        <li>开发环境短信验证码走测试模式</li>
      </ul>
    </section>

    <section class="auth-panel">
      <el-card shadow="never" class="auth-card">
        <template #header>
          <div class="auth-card-header">
            <div>
              <h2>欢迎登录</h2>
              <p>使用手机号作为唯一账号标识</p>
            </div>
          </div>
        </template>

        <el-tabs v-model="activeTab" stretch>
          <el-tab-pane label="密码登录" name="password">
            <el-form :model="passwordForm" label-position="top" @submit.prevent="submitPasswordLogin">
              <el-form-item label="手机号">
                <el-input v-model="passwordForm.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="密码">
                <el-input v-model="passwordForm.password" show-password placeholder="请输入密码" />
              </el-form-item>
              <el-button type="primary" native-type="submit" :loading="submitting" class="auth-submit">
                登录
              </el-button>
            </el-form>
          </el-tab-pane>

          <el-tab-pane label="验证码登录" name="sms">
            <el-form :model="smsLoginForm" label-position="top" @submit.prevent="submitSmsLogin">
              <el-form-item label="手机号">
                <el-input v-model="smsLoginForm.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="验证码">
                <div class="auth-inline">
                  <el-input v-model="smsLoginForm.smsCode" placeholder="请输入验证码" />
                  <el-button native-type="button" :disabled="smsCooldown > 0" @click="sendLoginCode">
                    {{ smsCooldown > 0 ? `${smsCooldown}s 后重发` : "发送验证码" }}
                  </el-button>
                </div>
              </el-form-item>
              <el-button type="primary" native-type="submit" :loading="submitting" class="auth-submit">
                登录
              </el-button>
            </el-form>
          </el-tab-pane>

          <el-tab-pane label="手机号注册" name="register">
            <el-form :model="registerForm" label-position="top" @submit.prevent="submitRegister">
              <el-form-item label="手机号">
                <el-input v-model="registerForm.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="验证码">
                <div class="auth-inline">
                  <el-input v-model="registerForm.smsCode" placeholder="请输入验证码" />
                  <el-button native-type="button" :disabled="registerCooldown > 0" @click="sendRegisterCode">
                    {{ registerCooldown > 0 ? `${registerCooldown}s 后重发` : "发送验证码" }}
                  </el-button>
                </div>
              </el-form-item>
              <el-form-item label="密码">
                <el-input v-model="registerForm.password" show-password placeholder="至少 8 位" />
              </el-form-item>
              <el-button type="primary" native-type="submit" :loading="submitting" class="auth-submit">
                注册并提交审核
              </el-button>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ElMessage } from "element-plus";
import { computed, onBeforeUnmount, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useAuthStore } from "../stores/auth";

const authStore = useAuthStore();
const router = useRouter();
const route = useRoute();

const activeTab = ref("password");
const submitting = ref(false);
const now = ref(Date.now());
let timerId: number | null = null;

const loginCodeDeadline = ref(0);
const registerCodeDeadline = ref(0);

const passwordForm = ref({
  phone: "",
  password: ""
});

const smsLoginForm = ref({
  phone: "",
  smsCode: ""
});

const registerForm = ref({
  phone: "",
  smsCode: "",
  password: ""
});

const smsCooldown = computed(() => Math.max(0, Math.ceil((loginCodeDeadline.value - now.value) / 1000)));
const registerCooldown = computed(() => Math.max(0, Math.ceil((registerCodeDeadline.value - now.value) / 1000)));

function ensureTimer() {
  if (timerId !== null) {
    return;
  }
  timerId = window.setInterval(() => {
    now.value = Date.now();
    if (smsCooldown.value === 0 && registerCooldown.value === 0 && timerId !== null) {
      window.clearInterval(timerId);
      timerId = null;
    }
  }, 1000);
}

function resolveRedirect() {
  const redirect = route.query.redirect;
  return typeof redirect === "string" && redirect.length > 0 ? redirect : "/";
}

async function sendLoginCode() {
  try {
    const response = await authStore.sendSmsCode(smsLoginForm.value.phone, "LOGIN");
    loginCodeDeadline.value = Date.now() + response.cooldownSeconds * 1000;
    now.value = Date.now();
    ensureTimer();
    ElMessage.success("验证码已发送，开发环境可从后端日志查看测试码");
  } catch (error) {
    ElMessage.error(readError(error));
  }
}

async function sendRegisterCode() {
  try {
    const response = await authStore.sendSmsCode(registerForm.value.phone, "REGISTER");
    registerCodeDeadline.value = Date.now() + response.cooldownSeconds * 1000;
    now.value = Date.now();
    ensureTimer();
    ElMessage.success("验证码已发送，开发环境可从后端日志查看测试码");
  } catch (error) {
    ElMessage.error(readError(error));
  }
}

async function submitPasswordLogin() {
  submitting.value = true;
  try {
    await authStore.loginWithPassword(passwordForm.value.phone, passwordForm.value.password);
    ElMessage.success("登录成功");
    await router.replace(resolveRedirect());
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    submitting.value = false;
  }
}

async function submitSmsLogin() {
  submitting.value = true;
  try {
    await authStore.loginWithSms(smsLoginForm.value.phone, smsLoginForm.value.smsCode);
    ElMessage.success("登录成功");
    await router.replace(resolveRedirect());
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    submitting.value = false;
  }
}

async function submitRegister() {
  submitting.value = true;
  try {
    await authStore.register(registerForm.value.phone, registerForm.value.smsCode, registerForm.value.password);
    ElMessage.success("注册已提交，等待管理员审核");
    registerForm.value.smsCode = "";
    registerForm.value.password = "";
    activeTab.value = "password";
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    submitting.value = false;
  }
}

function readError(error: unknown) {
  if (typeof error === "object" && error !== null && "response" in error) {
    const response = (error as { response?: { data?: { message?: string } } }).response;
    return response?.data?.message ?? "请求失败";
  }
  if (error instanceof Error) {
    return error.message;
  }
  return "请求失败";
}

onBeforeUnmount(() => {
  if (timerId !== null) {
    window.clearInterval(timerId);
  }
});
</script>
